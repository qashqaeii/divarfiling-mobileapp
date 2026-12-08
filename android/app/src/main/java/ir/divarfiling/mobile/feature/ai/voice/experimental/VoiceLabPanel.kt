package ir.divarfiling.mobile.feature.ai.voice.experimental

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Mic
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.collect

private data class LabState(
    val text: String = "",
    val level: Float = 0f,
    val progress: Float = 0f,
    val status: String = "آماده آزمایش",
    val busy: Boolean = false,
)

@Composable
fun VoiceLabPanel(onUseText: (String) -> Unit, onClose: () -> Unit, startAutomatically: Boolean = false) {
    val context = LocalContext.current.applicationContext
    val scope = rememberCoroutineScope()
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val model = remember { VoiceModelStore(context) }
    val vad = remember { VoiceVadStore(context) }
    val flow = remember { MutableStateFlow(LabState()) }
    val state by flow.collectAsState()
    val ava = remember { AvaSpeech(context) }
    val avaStatus by ava.status.collectAsState()
    var prefs by remember { mutableStateOf(VoicePreferences.load(context)) }
    var showSettings by remember { mutableStateOf(false) }
    var welcomed by remember { mutableStateOf(startAutomatically) }
    var initialActionDone by remember { mutableStateOf(false) }
    var greetingStarted by remember { mutableStateOf(false) }
    var greetingPending by remember { mutableStateOf(false) }
    DisposableEffect(ava) { onDispose { ava.close() } }
    var job by remember { mutableStateOf<Job?>(null) }
    fun stop() { job?.cancel() }
    fun start() {
        if (job?.isActive == true || flow.value.busy) return
        ava.stop()
        val automatic = prefs.autoSubmit
        val capturePrefs = prefs
        if (!TinyAsrSession.nativeAvailable) {
            flow.update { it.copy(status = "کتابخانه بومی در این نسخه موجود نیست.") }
            return
        }
        flow.value = LabState(status = "آماده‌سازی مدل‌ها…", busy = true)
        job = scope.launch {
            try {
                model.install { progress -> flow.update { it.copy(progress = progress) } }
                flow.update { it.copy(progress = 1f, status = "آماده‌سازی موتور تشخیص سکوت…") }
                vad.install()
                val completed = withContext(Dispatchers.IO) {
                    TinyAsrSession(model.lombalo.absolutePath, vad.file.absolutePath).use { session ->
                        flow.update { it.copy(status = "در حال شنیدن…") }
                        var endpoint = false
                        var frames = 0
                        var quietFrames = 0
                        var lastSpeechFrame = 0
                        var detectedEndpoint = false
                        try {
                            VoiceCapture.record(shouldStop = { endpoint || frames >= 6000 }) { frame, level ->
                                frames++
                                val transcript = session.push(frame)
                                if (level >= capturePrefs.sensitivity) {
                                    quietFrames = 0
                                    lastSpeechFrame = frames
                                    detectedEndpoint = false
                                } else quietFrames++
                                if (session.endOfTurn) detectedEndpoint = true
                                endpoint = automatic && transcript.isNotBlank() && lastSpeechFrame > 0 &&
                                    (quietFrames >= capturePrefs.silenceMs / 20 || (detectedEndpoint && quietFrames >= maxOf(50, capturePrefs.silenceMs / 20 - 20)))
                                flow.update { it.copy(text = transcript, level = level) }
                            }
                        } finally {
                            val transcript = session.finish()
                            flow.update { it.copy(text = transcript, level = 0f) }
                        }
                        endpoint
                    }
                }
                flow.update { it.copy(status = "ضبط پایان یافت", busy = false) }
                if (completed && automatic && flow.value.text.isNotBlank() && lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
                    onUseText(flow.value.text)
                }
            } catch (cancelled: CancellationException) {
                flow.update { it.copy(status = "متوقف شد") }
                throw cancelled
            } catch (e: Exception) {
                flow.update { it.copy(status = "خطا: " + (e.message ?: "موتور در دسترس نیست")) }
            } finally {
                flow.update { it.copy(busy = false, level = 0f) }
            }
        }
    }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) start() else flow.update { it.copy(status = "دسترسی میکروفون داده نشده است.") }
    }
    LaunchedEffect(avaStatus, showSettings) {
        if (showSettings || initialActionDone || !lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) return@LaunchedEffect
        if (!welcomed && prefs.greeting && avaStatus == AvaSpeech.Status.Ready && !flow.value.busy) {
            welcomed = true
            greetingPending = true
            ava.speak("سلام، به دستیار صوتی فایلینگ دیوار خوش آمدید. چطور می‌توانم کمکتان کنم؟", prefs.mana)
            return@LaunchedEffect
        }
        if (greetingPending && avaStatus == AvaSpeech.Status.Speaking) greetingStarted = true
        if (greetingPending && !greetingStarted && avaStatus == AvaSpeech.Status.Ready) return@LaunchedEffect
        if (avaStatus == AvaSpeech.Status.Loading || avaStatus == AvaSpeech.Status.Speaking) return@LaunchedEffect
        greetingPending = false
        initialActionDone = true
        if (prefs.autoListen || startAutomatically) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) start()
            else permission.launch(Manifest.permission.RECORD_AUDIO)
        }
    }
    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, event -> if (event == Lifecycle.Event.ON_STOP) { stop(); ava.stop() } }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer); stop() }
    }
    val color = MaterialTheme.colorScheme.primary
    val accent = MaterialTheme.colorScheme.tertiary
    val smoothLevel by animateFloatAsState(state.level, animationSpec = tween(120), label = "audio-level")
    val isSpeaking = avaStatus == AvaSpeech.Status.Speaking
    val preparing = avaStatus == AvaSpeech.Status.Loading || (state.busy && state.status != "در حال شنیدن…")
    val phase by rememberInfiniteTransition(label = "voice-orb").animateFloat(0f, 6.283185f,
        animationSpec = infiniteRepeatable(tween(1900, easing = LinearEasing), RepeatMode.Restart), label = "phase")
    Column(Modifier.fillMaxWidth().heightIn(max = 700.dp).verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text("دستیار صوتی", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
            IconButton(onClick = { initialActionDone = true; stop(); ava.stop(); showSettings = !showSettings }) { Icon(Icons.Filled.Settings, "تنظیمات صدا") }
            IconButton(onClick = { stop(); ava.stop(); onClose() }) { Icon(Icons.Filled.Close, "بستن") }
        }
        if (showSettings) {
            VoiceSettingsPanel(prefs, { prefs = it; it.save(context) },
                { ava.speak("سلام، یادآوری با موفقیت ثبت شد. چطور می‌توانم کمکتان کنم؟", prefs.mana) },
                { ava.stop(); showSettings = false }, !state.busy && avaStatus in setOf(AvaSpeech.Status.Ready, AvaSpeech.Status.Failed))
        } else {
        Text("همراه هوشمند شما · صدای فارسی و پردازش محلی", style = MaterialTheme.typography.bodySmall)
        Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.primaryContainer) {
            Column(Modifier.fillMaxWidth().padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Canvas(Modifier.fillMaxWidth().height(180.dp)) {
                    val pulse = (kotlin.math.sin(phase.toDouble()).toFloat()+1f)/2f
                    val radius = size.height * (0.32f + pulse * 0.05f)
                    drawCircle(brush = Brush.radialGradient(listOf(color.copy(alpha = 0.30f), color.copy(alpha = 0.05f), color.copy(alpha = 0f)), center, size.height/2), radius = size.height/2)
                    drawCircle(color.copy(alpha = 0.12f), radius = radius)
                    drawCircle(color.copy(alpha = 0.16f), radius = radius * 0.78f)
                    drawCircle(brush = Brush.radialGradient(listOf(color.copy(alpha = 0.18f), color.copy(alpha = 0f)), center, size.height / 2), radius = size.height / 2)
                    for (i in 0..24) {
                        val x = size.width * (i + 1) / 26f
                        val envelope = 1f - kotlin.math.abs(i - 12) / 13f
                        val motion = if (isSpeaking || preparing) (kotlin.math.sin((phase + i * 0.65f).toDouble()).toFloat()+1f)*0.13f else 0f
                        val h = size.height * (0.035f + (smoothLevel * 1.5f + motion) * envelope).coerceIn(0.035f, 0.60f)
                        drawLine(if (isSpeaking) accent else color, Offset(x, (size.height-h)/2), Offset(x, (size.height+h)/2), 3.dp.toPx(), StrokeCap.Round)
                    }
                }
                Text(when { isSpeaking -> "در حال صحبت"; preparing -> "در حال آماده‌سازی دستیار"; state.busy -> "دارم گوش می‌دهم"; else -> "چطور می‌توانم کمکتان کنم؟" }, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
                if (preparing) { LinearProgressIndicator(modifier = Modifier.fillMaxWidth().padding(top = 12.dp)); Text(state.status, style = MaterialTheme.typography.bodySmall) }
                if (state.busy && state.status == "آماده‌سازی مدل‌ها…" && state.progress < 1f) LinearProgressIndicator(progress = { state.progress }, modifier = Modifier.fillMaxWidth().padding(top = 12.dp))
            }
        }
        OutlinedTextField(value = state.text, onValueChange = { value -> flow.update { it.copy(text = value) } },
            readOnly = state.busy, label = { Text("متن گفت‌وگو") }, placeholder = { Text("صحبت کنید؛ متن شما اینجا ظاهر می‌شود") }, minLines = 3, modifier = Modifier.fillMaxWidth())
        Button(modifier = Modifier.fillMaxWidth(), onClick = {
            if (state.busy) stop()
            else if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) start()
            else permission.launch(Manifest.permission.RECORD_AUDIO)
        }) { Icon(Icons.Filled.Mic, null); Spacer(Modifier.width(8.dp)); Text(if (state.busy) "پایان صحبت" else if (isSpeaking) "قطع پاسخ و شروع صحبت" else "شروع صحبت") }
        OutlinedButton(modifier = Modifier.fillMaxWidth(),
            enabled = !state.busy && (avaStatus == AvaSpeech.Status.Speaking ||
                (state.text.isNotBlank() && avaStatus in setOf(AvaSpeech.Status.Ready, AvaSpeech.Status.Failed))),
            onClick = {
                if (avaStatus == AvaSpeech.Status.Speaking) ava.stop()
                else ava.speak(state.text, prefs.mana)
            }) { Text(if (avaStatus == AvaSpeech.Status.Speaking) "قطع پخش" else "آزمایش صدای دستیار با متن بالا") }
        OutlinedButton(modifier = Modifier.fillMaxWidth(), enabled = !state.busy && state.text.isNotBlank(),
            onClick = { ava.stop(); onUseText(state.text) }) { Text("ارسال فرمان به دستیار") }
        if (avaStatus == AvaSpeech.Status.Failed || avaStatus == AvaSpeech.Status.Unavailable || state.status.startsWith("خطا")) Text(state.status.takeIf { it.startsWith("خطا") } ?: "موتور تولید صدا در دسترس نیست؛ می‌توانید گفتار را ارسال کنید.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
    }
}
