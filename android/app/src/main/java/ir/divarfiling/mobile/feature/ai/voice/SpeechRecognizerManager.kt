package ir.divarfiling.mobile.feature.ai.voice

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.speech.SpeechRecognizer
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.webkit.PermissionRequest
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import org.json.JSONObject
import org.json.JSONTokener
import javax.inject.Inject
import java.io.ByteArrayInputStream

enum class VoiceInputPhase {
    Idle, RequestingPermission, Listening, ProcessingSpeech, Ready, Error,
}

/**
 * Native lifecycle/controller for the first-party Lombalo + TinyAva runtime.
 * The old name is retained for all existing callers. No Android SpeechRecognizer
 * cycle, JavascriptInterface, raw audio upload, or access to CRM tokens.
 */
class SpeechRecognizerManager @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val handler = Handler(Looper.getMainLooper())
    private var web: WebView? = null
    private var nativeRecognizer: SpeechRecognizer? = null
    private var localAsrSession: NativeAsrSession? = null
    private var nativeFinal: ((String) -> Unit)? = null
    private var nativeError: ((VoiceSpeechError) -> Unit)? = null
    private var nativeState: ((Boolean) -> Unit)? = null
    private var nativePartial = ""
    var lastLocalFailureMessage: String? = null
        private set

    private fun reportLocalFailure(stage: String, error: Throwable): VoiceSpeechError {
        val detail = generateSequence(error) { it.cause }.lastOrNull()?.message
            ?.take(180)?.replace(Regex("[\\r\\n]+"), " ") ?: error.javaClass.simpleName
        lastLocalFailureMessage = "خطای موتور آفلاین ($stage): $detail"
        android.util.Log.e("DfVoiceASR", "Offline ASR failure at $stage", error)
        return VoiceSpeechError.LocalEngineFailure
    }
    private var activityContext: Context? = null

    /** Attach the foreground Compose Activity; injected managers may hold only app context. */
    fun attachActivity(context: Context) { activityContext = context }
    private var generation = 0
    private var task: Runnable? = null
    private var startedAt = 0L
    private var lastModelProgressAt = 0L
    private var modelDownloading = false
    private var commandSent = false
    private var microphoneAllowed = false
    private var lastPartial = ""
    private var lastState = ""
    private var stopping = false
    private var stopRequestedAt = 0L
    private var finalReceived = false
    private var notifyState: ((String) -> Unit)? = null

    companion object {
        private const val ENGINE = VoiceEnginePolicy.URL
        private const val MAX_SESSION_MS = 360_000L
        private const val ENGINE_START_TIMEOUT_MS = 240_000L
        private const val DOWNLOAD_STALL_TIMEOUT_MS = 60_000L
        private var active: SpeechRecognizerManager? = null

        internal fun trustedOrigin(uri: Uri): Boolean =
            VoiceEnginePolicy.trustedOrigin(uri.toString())
    }

    fun hasLocalModels(): Boolean = localModelPaths() != null

    fun isAvailable(): Boolean = if (ir.divarfiling.mobile.BuildConfig.ENABLE_LOCAL_ASR) {
        android.os.Build.SUPPORTED_ABIS.contains("arm64-v8a")
    } else SpeechRecognizer.isRecognitionAvailable(context)

    /** Only SHA-256 verified private models are eligible for local inference. */
    private fun localModelPaths(): Pair<String, String>? {
        if (!ir.divarfiling.mobile.BuildConfig.ENABLE_LOCAL_ASR) return null
        return runCatching {
            val store = VoiceModelStore(context)
            val asr = store.getVerified(VoiceModelStore.Model(
                "lombalo.tzf", "https://divarfiling.ir/voice/models/lombalo.tzf",
                ir.divarfiling.mobile.BuildConfig.LOCAL_ASR_SHA256, 100_000_000,
            )) ?: return null
            val vad = store.getVerified(VoiceModelStore.Model(
                "silero_vad.onnx", "https://divarfiling.ir/voice/models/silero_vad.onnx",
                ir.divarfiling.mobile.BuildConfig.LOCAL_VAD_SHA256, 20_000_000,
            )) ?: return null
            asr.absolutePath to vad.absolutePath
        }.getOrNull()
    }

    fun startContinuousListening(
        onPartial: (String) -> Unit,
        onFinal: (String) -> Unit,
        onError: (VoiceSpeechError) -> Unit,
        onListeningChanged: (Boolean) -> Unit,
        onAudioLevel: (Float) -> Unit = {},
    ) = startContinuousListening(onPartial, onFinal, onError, onListeningChanged, onAudioLevel, {})

    fun startContinuousListening(
        onPartial: (String) -> Unit,
        onFinal: (String) -> Unit,
        onError: (VoiceSpeechError) -> Unit,
        onListeningChanged: (Boolean) -> Unit,
        onAudioLevel: (Float) -> Unit,
        onProcessing: () -> Unit,
        onCaptureReady: () -> Unit = {},
        onLoadProgress: (String, Int) -> Unit = { _, _ -> },
    ) {
        startNativeDictation(
            onPartial, onFinal, onError, onListeningChanged, onAudioLevel,
            onProcessing, onCaptureReady,
        )
    }

    private fun startNativeDictation(
        onPartial: (String) -> Unit,
        onFinal: (String) -> Unit,
        onError: (VoiceSpeechError) -> Unit,
        onListeningChanged: (Boolean) -> Unit,
        onAudioLevel: (Float) -> Unit,
        onProcessing: () -> Unit,
        onCaptureReady: () -> Unit,
    ) {
        cancel()
        lastLocalFailureMessage = null
        val local = localModelPaths()
        if (local != null) {
            startLocalDictation(local, onFinal, onError, onListeningChanged, onAudioLevel, onProcessing, onCaptureReady)
            return
        }
        // Never silently send audio to a platform recognizer after opting into
        // the explicitly local-only inference mode.
        if (ir.divarfiling.mobile.BuildConfig.ENABLE_LOCAL_ASR) {
            lastLocalFailureMessage = "مدل‌های آفلاین تأیید نشده‌اند یا در حافظه برنامه نصب نیستند."
            onError(VoiceSpeechError.LocalEngineFailure)
            return
        }
        val activity = findActivity(activityContext ?: context)
        if (activity == null || activity.isFinishing || activity.isDestroyed ||
            !SpeechRecognizer.isRecognitionAvailable(context)) {
            onError(VoiceSpeechError.Unavailable); return
        }
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED) {
            onError(VoiceSpeechError.PermissionDenied); return
        }
        val token = ++generation
        nativePartial = ""
        try {
            val recognizer = SpeechRecognizer.createSpeechRecognizer(activity)
            nativeRecognizer = recognizer
            nativeFinal = onFinal
            nativeError = onError
            nativeState = onListeningChanged
            recognizer.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    if (token != generation) return
                    onListeningChanged(true)
                    onCaptureReady()
                }
                override fun onBeginningOfSpeech() = Unit
                override fun onRmsChanged(rmsdB: Float) {
                    if (token == generation) onAudioLevel(((rmsdB + 2f) / 12f).coerceIn(0f, 1f))
                }
                override fun onBufferReceived(buffer: ByteArray?) = Unit
                override fun onEndOfSpeech() {
                    if (token == generation) onProcessing()
                }
                override fun onError(error: Int) {
                    if (token != generation) return
                    val mapped = SpeechErrorMapper.fromAndroidCode(error)
                    cancel()
                    onError(mapped)
                }
                override fun onResults(results: Bundle?) {
                    if (token != generation) return
                    val text = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull().orEmpty().trim().ifBlank { nativePartial }
                    cancel()
                    if (text.isNotBlank()) onFinal(text)
                    else onError(VoiceSpeechError.NoSpeech)
                    onListeningChanged(false)
                }
                override fun onPartialResults(partialResults: Bundle?) {
                    if (token != generation) return
                    val text = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull().orEmpty().trim()
                    if (text.isNotBlank()) {
                        nativePartial = text
                        onPartial(text)
                    }
                }
                override fun onEvent(eventType: Int, params: Bundle?) = Unit
            })
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "fa-IR")
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "fa-IR")
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            }
            onListeningChanged(true)
            recognizer.startListening(intent)
        } catch (_: Exception) {
            cancel()
            onError(VoiceSpeechError.Unavailable)
        }
    }

    private fun startLocalDictation(
        models: Pair<String, String>,
        onFinal: (String) -> Unit,
        onError: (VoiceSpeechError) -> Unit,
        onListeningChanged: (Boolean) -> Unit,
        onAudioLevel: (Float) -> Unit,
        onProcessing: () -> Unit,
        onCaptureReady: () -> Unit,
    ) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) !=
            PackageManager.PERMISSION_GRANTED) {
            onError(VoiceSpeechError.PermissionDenied)
            return
        }
        val token = ++generation
        val session = NativeAsrSession(context, TinyAsrNativeRuntime())
        localAsrSession = session
        session.prepare(models.first, models.second,
            onReady = {
                if (token == generation && localAsrSession === session) {
                    try {
                        session.start(
                            onLevel = { if (token == generation) onAudioLevel(it) },
                            onError = {
                                if (token == generation) {
                                    cancel()
                                    onListeningChanged(false)
                                    onError(reportLocalFailure("capture", it))
                                }
                            },
                        )
                        onListeningChanged(true)
                        onCaptureReady()
                    } catch (error: Throwable) {
                        cancel()
                        onListeningChanged(false)
                        onError(reportLocalFailure("start", error))
                    }
                }
            },
            onError = { error ->
                if (token == generation) {
                    cancel()
                    onError(reportLocalFailure("prepare", error))
                }
            },
        )
        nativeFinal = onFinal
        nativeError = onError
        nativeState = onListeningChanged
        localProcessing = onProcessing
    }

    /** Run from a background thread; only SHA-256 verified model files are installed. */
    fun installLocalModels(onProgress: (String, Int) -> Unit = { _, _ -> }): Boolean {
        if (!ir.divarfiling.mobile.BuildConfig.ENABLE_LOCAL_ASR) return false
        val store = VoiceModelStore(context)
        val specs = listOf(
            VoiceModelStore.Model("lombalo.tzf", "https://divarfiling.ir/voice/models/lombalo.tzf",
                ir.divarfiling.mobile.BuildConfig.LOCAL_ASR_SHA256, 100_000_000),
            VoiceModelStore.Model("silero_vad.onnx", "https://divarfiling.ir/voice/models/silero_vad.onnx",
                ir.divarfiling.mobile.BuildConfig.LOCAL_VAD_SHA256, 20_000_000),
        )
        specs.forEach { model -> store.install(model) { onProgress(model.name, it) } }
        return localModelPaths() != null
    }

    private var localProcessing: (() -> Unit)? = null

    /** Text-to-speech is intentionally not supported in the Android voice feature. */
    fun speak(text: String, onState: (String) -> Unit, onError: (String) -> Unit) {
        onError("tts_disabled")
    }

    fun startConversation(
        onState: (String) -> Unit,
        onPartial: (String) -> Unit,
        onFinal: (String) -> Unit,
        onAnswer: (String) -> Unit,
        onError: (String) -> Unit,
    ) {
        open("start('chat')", true, onState, onPartial = onPartial,
            onFinal = onFinal, onAnswer = onAnswer, onError = onError)
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun open(
        command: String,
        mic: Boolean,
        onState: (String) -> Unit,
        onPartial: (String) -> Unit = {},
        onLevel: (Float) -> Unit = {},
        onLoadProgress: (String, Int) -> Unit = { _, _ -> },
        onFinal: (String) -> Unit = {},
        onAnswer: (String) -> Unit = {},
        onError: (String) -> Unit,
    ) {
        cancel()
        active?.interrupt()
        val activity = findActivity(activityContext ?: context)
        if (mic && ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED) {
            onError("permission")
            return
        }
        if (activity == null || activity.isFinishing || activity.isDestroyed) {
            onError("unavailable")
            return
        }
        val root = activity.findViewById<ViewGroup>(android.R.id.content)
        if (root == null) { onError("unavailable"); return }
        val token = ++generation
        active = this
        microphoneAllowed = mic
        notifyState = onState
        startedAt = SystemClock.elapsedRealtime()
        lastModelProgressAt = startedAt
        modelDownloading = false
        onState("preparing")

        fun fail(code: String) {
            if (generation != token) return
            // A previously displayed partial transcript remains in the native field.
            cancel()
            onError(code)
        }
        try {
            val view = WebView(activity)
            web = view
            view.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
            view.isFocusable = false
            view.isClickable = false
            view.alpha = 0.01f
            view.settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                mediaPlaybackRequiresUserGesture = false
                allowFileAccess = false
                allowContentAccess = false
                mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW
                javaScriptCanOpenWindowsAutomatically = false
                setSupportMultipleWindows(false)
            }
            view.webChromeClient = object : WebChromeClient() {
                override fun onPermissionRequest(request: PermissionRequest) {
                    val allowed = generation == token && microphoneAllowed &&
                        trustedOrigin(request.origin) && view.url == ENGINE &&
                        ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                        PackageManager.PERMISSION_GRANTED &&
                        request.resources.contains(PermissionRequest.RESOURCE_AUDIO_CAPTURE)
                    if (allowed) request.grant(arrayOf(PermissionRequest.RESOURCE_AUDIO_CAPTURE))
                    else request.deny()
                }
            }
            view.webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean =
                    !VoiceEnginePolicy.trustedNavigation(request.url.toString(), request.isForMainFrame)

                override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? =
                    if (trustedOrigin(request.url)) null
                    else WebResourceResponse("text/plain", "UTF-8", ByteArrayInputStream(ByteArray(0)))

                override fun onPageStarted(view: WebView, url: String?, favicon: android.graphics.Bitmap?) {
                    if (url != ENGINE) fail("unavailable")
                }

                override fun onReceivedError(view: WebView, request: WebResourceRequest, error: WebResourceError) {
                    if (request.isForMainFrame) fail("unavailable")
                }

                override fun onReceivedHttpError(view: WebView, request: WebResourceRequest, errorResponse: WebResourceResponse) {
                    if (request.isForMainFrame) fail("unavailable")
                }

                override fun onRenderProcessGone(view: WebView, detail: RenderProcessGoneDetail): Boolean {
                    fail("engine")
                    return true
                }
            }
            root.addView(view, ViewGroup.LayoutParams(1, 1))
            view.loadUrl(ENGINE)
            fun poll() {
                if (generation != token || web !== view) return
                if (stopping && SystemClock.elapsedRealtime() - stopRequestedAt > 20_000L) {
                    if (lastPartial.isNotBlank() && !finalReceived) onFinal(lastPartial)
                    if (lastPartial.isBlank() && !finalReceived) fail("empty")
                    else { cancel(); onState("ready") }
                    return
                }
                if (commandSent && lastState == "preparing") {
                    val elapsed = SystemClock.elapsedRealtime()
                    if (modelDownloading && elapsed - lastModelProgressAt > DOWNLOAD_STALL_TIMEOUT_MS) {
                        fail("network"); return
                    }
                    if (elapsed - startedAt > ENGINE_START_TIMEOUT_MS) {
                        fail("timeout"); return
                    }
                }
                if (!commandSent && SystemClock.elapsedRealtime() - startedAt > 30_000L) {
                    fail("unavailable"); return
                }
                if (SystemClock.elapsedRealtime() - startedAt > MAX_SESSION_MS) {
                    fail("timeout"); return
                }
                if (view.url != ENGINE) {
                    schedule(token) { poll() }; return
                }
                val js = if (!commandSent)
                    "window.dfNativeVoice ? (window.dfNativeVoice.$command, true) : false"
                else "window.dfNativeVoice ? JSON.stringify(window.dfNativeVoice.drain()) : null"
                view.evaluateJavascript(js) { raw ->
                    if (generation != token || web !== view) return@evaluateJavascript
                    if (!commandSent) {
                        if (raw == "true") commandSent = true
                        schedule(token) { poll() }
                        return@evaluateJavascript
                    }
                    val payload = runCatching { JSONTokener(raw ?: "null").nextValue() as? String }.getOrNull()
                    val data = payload?.let { runCatching { JSONObject(it) }.getOrNull() }
                    if (data != null) {
                        val partial = data.optString("partial")
                        if (partial.isNotBlank() && partial != lastPartial) {
                            lastPartial = partial
                            onPartial(partial)
                        }
                        onLevel(data.optDouble("level", 0.0).toFloat().coerceIn(0f, 1f))
                        val events = data.optJSONArray("events")
                        if (events != null) for (i in 0 until events.length()) {
                            val event = events.optJSONObject(i) ?: continue
                            val value = event.optString("value")
                            when (event.optString("type")) {
                                "load_progress" -> {
                                    val progress = runCatching { JSONObject(value) }.getOrNull()
                                    if (progress != null) {
                                        val stage = progress.optString("stage")
                                        modelDownloading = stage == "downloading"
                                        lastModelProgressAt = SystemClock.elapsedRealtime()
                                        onLoadProgress(stage, progress.optInt("percent", 0).coerceIn(0, 100))
                                    }
                                }
                                "final" -> { finalReceived = true; onFinal(value) }
                                "answer" -> onAnswer(value)
                                "empty" -> { fail("empty"); return@evaluateJavascript }
                                "error" -> { fail(value); return@evaluateJavascript }
                                "chat_error" -> { fail(value); return@evaluateJavascript }
                            }
                        }
                        val state = data.optString("state")
                        if (state != lastState) {
                            lastState = state
                            if (state in setOf("flushing", "processing", "thinking", "synthesizing", "speaking", "ready", "error")) {
                                microphoneAllowed = false
                            }
                            if (state == "ready") {
                                cancel()
                                onState("ready")
                                return@evaluateJavascript
                            }
                            if (state == "error") { fail("engine"); return@evaluateJavascript }
                            onState(state)
                        }
                    }
                    schedule(token) { poll() }
                }
            }
            schedule(token) { poll() }
        } catch (_: Exception) { fail("unavailable") }
    }

    private fun schedule(token: Int, block: () -> Unit) {
        if (generation != token) return
        task?.let(handler::removeCallbacks)
        task = Runnable { if (generation == token) block() }
        handler.postDelayed(requireNotNull(task), 180L)
    }

    fun stopListening() {
        val session = localAsrSession
        if (session != null) {
            localProcessing?.invoke()
            session.stop(
                onFinal = { result ->
                    val callback = nativeFinal
                    val error = nativeError
                    val state = nativeState
                    cancel()
                    state?.invoke(false)
                    if (result.isNotBlank()) callback?.invoke(result)
                    else error?.invoke(VoiceSpeechError.NoSpeech)
                },
                onError = {
                    val error = nativeError
                    val state = nativeState
                    cancel()
                    state?.invoke(false)
                    error?.invoke(reportLocalFailure("finish", it))
                },
            )
            return
        }
        if (nativeRecognizer != null) {
            nativeRecognizer?.stopListening()
            return
        }
        if (stopping) return
        stopping = true
        stopRequestedAt = SystemClock.elapsedRealtime()
        microphoneAllowed = false
        if (!commandSent) {
            // The engine has not started; do not report a successful transcription.
            val callback = notifyState
            cancel(); callback?.invoke("ready")
        } else web?.evaluateJavascript("window.dfNativeVoice?.stop()", null)
    }

    private fun interrupt() {
        val callback = notifyState
        cancel()
        callback?.invoke("ready")
    }

    fun cancel() {
        generation++
        localAsrSession?.close()
        localAsrSession = null
        localProcessing = null
        nativeRecognizer?.let { recognizer ->
            runCatching { recognizer.cancel(); recognizer.destroy() }
        }
        nativeRecognizer = null
        nativeFinal = null
        nativeError = null
        nativeState = null
        nativePartial = ""
        task?.let(handler::removeCallbacks);task = null
        microphoneAllowed = false
        commandSent = false
        stopping = false
        stopRequestedAt = 0L
        finalReceived = false
        lastPartial = ""
        lastState = ""
        modelDownloading = false
        lastModelProgressAt = 0L
        notifyState = null
        val view = web
        web = null
        if (active === this) active = null
        if (view != null) {
            // Destroy immediately on exit/background; do not rely on JS timers.
            (view.parent as? ViewGroup)?.removeView(view)
            runCatching { view.stopLoading(); view.destroy() }
        }
    }

    fun destroy() = cancel()

    private fun findActivity(value: Context): Activity? = when (value) {
        is Activity -> value
        is ContextWrapper -> if (value.baseContext === value) null else findActivity(value.baseContext)
        else -> null
    }
}

enum class VoiceSpeechError(val userMessage: String) {
    NoSpeech("صدایی تشخیص داده نشد، دوباره امتحان کنید."),
    Network("اتصال شبکه برای تشخیص گفتار برقرار نیست."),
    Unavailable("تشخیص گفتار روی این دستگاه در دسترس نیست."),
    PermissionDenied("برای استفاده از میکروفن، دسترسی ضبط صدا لازم است."),
    Timeout("زمان گوش دادن تمام شد. دوباره امتحان کنید."),
    Generic("خطا در تشخیص گفتار. دوباره امتحان کنید."),
    LocalEngineFailure("موتور آفلاین گفتار فارسی راه‌اندازی نشد. گزارش خطای DfVoiceASR را بررسی کنید."),
}

object SpeechErrorMapper {
    fun fromAndroidCode(code: Int): VoiceSpeechError = when (code) {
        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> VoiceSpeechError.Timeout
        SpeechRecognizer.ERROR_NO_MATCH -> VoiceSpeechError.NoSpeech
        SpeechRecognizer.ERROR_NETWORK,
        SpeechRecognizer.ERROR_NETWORK_TIMEOUT,
        -> VoiceSpeechError.Network
        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> VoiceSpeechError.PermissionDenied
        SpeechRecognizer.ERROR_CLIENT,
        SpeechRecognizer.ERROR_RECOGNIZER_BUSY,
        SpeechRecognizer.ERROR_SERVER,
        -> VoiceSpeechError.Unavailable
        else -> VoiceSpeechError.Generic
    }

    fun permissionDenied(): VoiceSpeechError = VoiceSpeechError.PermissionDenied
}
