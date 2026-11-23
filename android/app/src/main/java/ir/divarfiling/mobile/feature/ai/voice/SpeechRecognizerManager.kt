package ir.divarfiling.mobile.feature.ai.voice

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

enum class VoiceInputPhase {
    Idle,
    RequestingPermission,
    Listening,
    ProcessingSpeech,
    Ready,
    Error,
}

@Singleton
class SpeechRecognizerManager @Inject constructor(
    @ApplicationContext private val appContext: Context,
) {
    private var recognizer: SpeechRecognizer? = null
    private val handler = Handler(Looper.getMainLooper())
    private var generation = 0
    private var continuous = false
    private var stopping = false
    private var failures = 0
    private var silentCycles = 0
    private var restartTask: Runnable? = null
    private var stopTask: Runnable? = null
    private var lastPartial = ""
    private var recognitionActive = false
    private var cycleGeneration = 0
    private var segmentedMode = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
    private var segmentedSupported = true
    private var cycleRestarts = 0
    private var hasSpeechInCycle = false
    private var finalCallback: ((String) -> Unit)? = null
    private var listeningCallback: ((Boolean) -> Unit)? = null

    fun isAvailable(): Boolean = SpeechRecognizer.isRecognitionAvailable(appContext)

    /**
     * One user-controlled session; recognition cycles are internal and never
     * toggle the UI off between utterances. The platform recognizer may still
     * release/reacquire the microphone on silence.
     */
    fun startContinuousListening(
        onPartial: (String) -> Unit,
        onFinal: (String) -> Unit,
        onError: (VoiceSpeechError) -> Unit,
        onListeningChanged: (Boolean) -> Unit,
        onAudioLevel: (Float) -> Unit = {},
    ) {
        cancel()
        continuous = true
        stopping = false
        failures = 0
        silentCycles = 0
        cycleRestarts = 0
        segmentedMode = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && segmentedSupported
        finalCallback = onFinal
        listeningCallback = onListeningChanged
        val token = generation
        onListeningChanged(true)

        fun cycle() {
            if (!continuous || stopping || token != generation) return
            lastPartial = ""
            val cycleId = ++cycleGeneration
            recognitionActive = true
            hasSpeechInCycle = false
            val sr = recognizer ?: try {
                SpeechRecognizer.createSpeechRecognizer(appContext).also { recognizer = it }
            } catch (_: Exception) {
                continuous = false
                onListeningChanged(false)
                onError(VoiceSpeechError.Unavailable)
                return
            }
            var terminal = false
            var receivedSegments = false
            fun complete(error: VoiceSpeechError?, text: String = "") {
                if (terminal || token != generation || cycleId != cycleGeneration) return
                terminal = true
                recognitionActive = false
                if (text.isNotBlank()) {
                    hasSpeechInCycle = true
                    failures = 0
                    silentCycles = 0
                    onFinal(text)
                }
                if (stopping) {
                    finishStop()
                    return
                }
                if (!continuous) return
                if (error == VoiceSpeechError.PermissionDenied || error == VoiceSpeechError.Generic || error == VoiceSpeechError.Network) {
                    continuous = false
                    onListeningChanged(false)
                    onError(error)
                    return
                }
                if (error == VoiceSpeechError.NoSpeech || error == VoiceSpeechError.Timeout) {
                    silentCycles++
                } else if (error != null) {
                    if (error == VoiceSpeechError.Unavailable) {
                        stopInternal()
                    }
                    failures++
                    if (failures > 4) {
                        continuous = false
                        onListeningChanged(false)
                        onError(error)
                        return
                    }
                }
                // Never churn the microphone every second. A short, bounded retry is
                // allowed for a real utterance; otherwise finish with the transcript intact.
                cycleRestarts++
                if (cycleRestarts > 2 || silentCycles > 1) {
                    continuous = false
                    onListeningChanged(false)
                    if (error != null && error != VoiceSpeechError.NoSpeech && error != VoiceSpeechError.Timeout) onError(error)
                    stopInternal()
                    return
                }
                scheduleNext(token, 2_500L) { cycle() }
            }
            sr.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) = Unit
                override fun onBeginningOfSpeech() {
                    hasSpeechInCycle = true
                }
                override fun onRmsChanged(rmsdB: Float) {
                    if (!terminal && token == generation && cycleId == cycleGeneration && !stopping) {
                        onAudioLevel(((rmsdB + 2f) / 12f).coerceIn(0f, 1f))
                    }
                }
                override fun onBufferReceived(buffer: ByteArray?) = Unit
                override fun onEndOfSpeech() = Unit
                override fun onEvent(eventType: Int, params: Bundle?) = Unit
                override fun onPartialResults(results: Bundle?) {
                    if (!terminal && token == generation && cycleId == cycleGeneration && !stopping) {
                        val text = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                            ?.firstOrNull().orEmpty().trim()
                        if (text.isNotBlank()) {
                            lastPartial = text
                            onPartial(text)
                        }
                    }
                }
                override fun onSegmentResults(segmentResults: Bundle) {
                    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || terminal || token != generation || cycleId != cycleGeneration) return
                    val text = segmentResults.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull().orEmpty().trim()
                    if (text.isNotBlank()) {
                        receivedSegments = true
                        lastPartial = ""
                        hasSpeechInCycle = true
                        failures = 0
                        silentCycles = 0
                        onFinal(text)
                    }
                }
                override fun onEndOfSegmentedSession() {
                    complete(if (receivedSegments) null else VoiceSpeechError.NoSpeech)
                }
                override fun onResults(results: Bundle?) {
                    val text = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull().orEmpty().trim()
                    if (segmentedMode && !receivedSegments && text.isNotBlank()) {
                        // Provider used the regular callback: segmented mode was ignored.
                        segmentedSupported = false
                        segmentedMode = false
                    }
                    complete(if (text.isBlank() && !receivedSegments) VoiceSpeechError.NoSpeech else null, if (receivedSegments) "" else text)
                }
                override fun onError(error: Int) {
                    val mapped = SpeechErrorMapper.fromAndroidCode(error)
                    // A user-initiated stop may result in ERROR_CLIENT instead of onResults.
                    Log.d("DivarVoice", "recognizer error=$error segmented=$segmentedMode")
                    if (stopping) complete(null, lastPartial)
                    else if (segmentedMode && (error == SpeechRecognizer.ERROR_CLIENT || error == SpeechRecognizer.ERROR_RECOGNIZER_BUSY)) {
                        segmentedSupported = false
                        segmentedMode = false
                        complete(mapped, lastPartial)
                    } else complete(mapped, if (mapped == VoiceSpeechError.NoSpeech || mapped == VoiceSpeechError.Timeout) lastPartial else "")
                }
            })
            try {
                sr.startListening(buildIntent(segmentedMode))
            } catch (_: Exception) {
                complete(VoiceSpeechError.Unavailable)
            }
        }
        cycle()
    }

    private fun scheduleNext(token: Int, delay: Long, action: () -> Unit) {
        restartTask?.let(handler::removeCallbacks)
        val task = Runnable {
            restartTask = null
            if (continuous && !stopping && generation == token) action()
        }
        restartTask = task
        handler.postDelayed(task, delay)
    }

    /** Stop the session, but allow the recognizer to deliver its last final result. */
    fun stopListening() {
        if (!continuous || stopping) return
        stopping = true
        restartTask?.let(handler::removeCallbacks)
        restartTask = null
        if (!recognitionActive || recognizer == null) {
            finishStop()
            return
        }
        try {
            recognizer?.stopListening()
        } catch (_: Exception) {
            finishStop()
            return
        }
        stopTask?.let(handler::removeCallbacks)
        val token = generation
        val task = Runnable {
            if (generation == token && stopping) {
                if (lastPartial.isNotBlank()) finalCallback?.invoke(lastPartial)
                finishStop()
            }
        }
        stopTask = task
        handler.postDelayed(task, 1600L)
    }

    private fun finishStop() {
        if (!stopping) return
        listeningCallback?.invoke(false)
        invalidateSession()
        stopInternal()
    }

    fun cancel() {
        invalidateSession()
        try { recognizer?.cancel() } catch (_: Exception) { }
        stopInternal()
    }

    fun destroy() = cancel()

    private fun invalidateSession() {
        continuous = false
        stopping = false
        generation++
        restartTask?.let(handler::removeCallbacks)
        stopTask?.let(handler::removeCallbacks)
        restartTask = null
        stopTask = null
        finalCallback = null
        listeningCallback = null
        lastPartial = ""
        recognitionActive = false
        cycleGeneration++
    }

    private fun stopInternal() {
        try { recognizer?.destroy() } catch (_: Exception) { }
        recognizer = null
    }

    private fun buildIntent(segmented: Boolean): Intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        putExtra(RecognizerIntent.EXTRA_LANGUAGE, "fa-IR")
        putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        // پیش‌فرض سیستم (~۱ث) با مکث کوتاه session را می‌بندد؛ برای جمله‌های طولانی‌تر آزادتر باشد.
        putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 6_000L)
        putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 5_000L)
        putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, 0L)
        if (segmented && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            putExtra(RecognizerIntent.EXTRA_SEGMENTED_SESSION, RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS)
        }
    }
}

enum class VoiceSpeechError(val userMessage: String) {
    NoSpeech("صدایی تشخیص داده نشد، دوباره امتحان کنید."),
    Network("اتصال شبکه برای تشخیص گفتار برقرار نیست."),
    Unavailable("تشخیص گفتار روی این دستگاه در دسترس نیست."),
    PermissionDenied("برای استفاده از میکروفن، دسترسی ضبط صدا لازم است."),
    Timeout("زمان گوش دادن تمام شد. دوباره امتحان کنید."),
    Generic("خطا در تشخیص گفتار. دوباره امتحان کنید."),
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
