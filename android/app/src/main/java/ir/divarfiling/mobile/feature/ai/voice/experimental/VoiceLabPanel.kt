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
    var mana by remember { mutableStateOf(false) }
    var autoSubmit by remember { mutableStateOf(true) }
    DisposableEffect(ava) { onDispose { ava.close() } }
    var job by remember { mutableStateOf<Job?>(null) }
    fun stop() { job?.cancel() }
    fun start() {
        if (job?.isActive == true || flow.value.busy) return
        ava.stop()
        val automatic = autoSubmit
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
                                if (level >= 0.035f) {
                                    quietFrames = 0
                                    lastSpeechFrame = frames
                                    detectedEndpoint = false
                                } else quietFrames++
                                if (session.endOfTurn) detectedEndpoint = true
                                endpoint = automatic && transcript.isNotBlank() && lastSpeechFrame > 0 &&
                                    (quietFrames >= 90 || (detectedEndpoint && quietFrames >= 65))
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
    LaunchedEffect(startAutomatically) {
        if (startAutomatically && lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED) &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) start()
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
    Column(Modifier.fillMaxWidth().heightIn(max = 620.dp).verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text("آزمایشگاه صدای فارسی", style = MaterialTheme.typography.titleLarge)
            TextButton(onClick = { stop(); onClose() }) { Text("بستن") }
        }
        Text("لومبالو · پردازش محلی · نسخه آزمایشی", style = MaterialTheme.typography.bodySmall)
        Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.primaryContainer) {
            Column(Modifier.fillMaxWidth().padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Canvas(Modifier.fillMaxWidth().height(120.dp)) {
                    drawCircle(brush = Brush.radialGradient(listOf(color.copy(alpha = 0.18f), color.copy(alpha = 0f)), center, size.height / 2), radius = size.height / 2)
                    for (i in 0..24) {
                        val x = size.width * (i + 1) / 26f
                        val envelope = 1f - kotlin.math.abs(i - 12) / 13f
                        val h = size.height * (0.08f + smoothLevel * 2f * envelope).coerceIn(0.08f, 0.95f)
                        drawLine(if (isSpeaking) accent else color, Offset(x, (size.height-h)/2), Offset(x, (size.height+h)/2), 3.dp.toPx(), StrokeCap.Round)
                    }
                }
                Text(if (isSpeaking) "دستیار در حال صحبت است" else state.status, style = MaterialTheme.typography.titleMedium)
                if (state.busy && state.status == "آماده‌سازی مدل‌ها…" && state.progress < 1f) LinearProgressIndicator(progress = { state.progress }, modifier = Modifier.fillMaxWidth().padding(top = 12.dp))
            }
        }
        OutlinedTextField(value = state.text, onValueChange = { value -> flow.update { it.copy(text = value) } },
            readOnly = state.busy, label = { Text("متن گفت‌وگو") }, placeholder = { Text("صحبت کنید؛ متن شما اینجا ظاهر می‌شود") }, minLines = 3, modifier = Modifier.fillMaxWidth())
        Button(modifier = Modifier.fillMaxWidth(), onClick = {
            if (state.busy) stop()
            else if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) start()
            else permission.launch(Manifest.permission.RECORD_AUDIO)
        }) { Text(if (state.busy) "پایان صحبت" else if (isSpeaking) "قطع پاسخ و شروع صحبت" else "شروع صحبت") }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Column(Modifier.weight(1f)) {
                Text("ارسال خودکار فرمان")
                Text("پس از مکث کافی ارسال می‌شود؛ ثبت اطلاعات همچنان نیاز به تأیید دارد.", style = MaterialTheme.typography.bodySmall)
            }
            Switch(checked = autoSubmit, onCheckedChange = { autoSubmit = it }, enabled = !state.busy)
        }
        Text("صدای دستیار", style = MaterialTheme.typography.titleMedium)
        Text("موتور داخلی · پردازش آفلاین · بدون نیاز به نصب برنامه دیگر", style = MaterialTheme.typography.bodySmall)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = !mana, onClick = { ava.stop(); mana = false }, label = { Text("پریسا") })
            FilterChip(selected = mana, onClick = { ava.stop(); mana = true }, label = { Text("مانا") })
        }
        Text("سرعت: ۱٫۲۵× · زیر و بمی: صفر",
            style = MaterialTheme.typography.bodySmall)
        Text(when (avaStatus) {
            AvaSpeech.Status.Loading -> "در حال آماده‌سازی مدل داخلی…"
            AvaSpeech.Status.Ready -> "آوا آماده پخش است"
            AvaSpeech.Status.Speaking -> "در حال صحبت…"
            AvaSpeech.Status.Unavailable -> "موتور صوتی داخلی در این نسخه موجود نیست."
            AvaSpeech.Status.Failed -> "پخش ناموفق بود؛ دوباره امتحان کنید."
        }, style = MaterialTheme.typography.bodySmall)
        OutlinedButton(modifier = Modifier.fillMaxWidth(),
            enabled = !state.busy && (avaStatus == AvaSpeech.Status.Speaking ||
                (state.text.isNotBlank() && avaStatus in setOf(AvaSpeech.Status.Ready, AvaSpeech.Status.Failed))),
            onClick = {
                if (avaStatus == AvaSpeech.Status.Speaking) ava.stop()
                else ava.speak(state.text, mana)
            }) { Text(if (avaStatus == AvaSpeech.Status.Speaking) "قطع پخش" else "آزمایش صدای دستیار با متن بالا") }
        OutlinedButton(modifier = Modifier.fillMaxWidth(), enabled = !state.busy && state.text.isNotBlank(),
            onClick = { ava.stop(); onUseText(state.text) }) { Text("ارسال فرمان به دستیار") }
    }
}
