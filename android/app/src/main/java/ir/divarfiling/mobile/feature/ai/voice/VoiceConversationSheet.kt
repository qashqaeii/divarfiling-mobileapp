package ir.divarfiling.mobile.feature.ai.voice

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfModalBottomSheet
import ir.divarfiling.mobile.core.design.components.DfPrimaryButton
import ir.divarfiling.mobile.core.design.components.DfSecondaryButton
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold

internal fun voiceStatus(phase: String): String = when (phase) {
    "permission" -> "در انتظار مجوز میکروفن"
    "preparing" -> "در حال آماده‌سازی موتور صوتی…"
    "listening" -> "در حال گوش دادن…"
    "flushing", "processing" -> "در حال تبدیل گفتار به متن…"
    "thinking" -> "در حال دریافت پاسخ…"
    "synthesizing" -> "در حال آماده‌سازی صدا…"
    "speaking" -> "در حال پخش پاسخ…"
    else -> "آماده"
}

internal fun voiceErrorMessage(code: String): String = when (code) {
    "permission" -> VoiceSpeechError.PermissionDenied.userMessage
    "timeout" -> VoiceSpeechError.Timeout.userMessage
    "empty" -> VoiceSpeechError.NoSpeech.userMessage
    "unavailable", "engine" -> "موتور صوتی فعلاً در دسترس نیست. مدل یا اتصال اینترنت را بررسی کنید."
    else -> if (code.any { it in '\u0600'..'\u06ff' }) code.take(300)
        else "پخش یا دریافت صوت ناموفق بود. دوباره تلاش کنید."
}

@Composable
private fun rememberVoiceManager(onBackground: () -> Unit): SpeechRecognizerManager {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val manager = remember(context) { SpeechRecognizerManager(context) }
    manager.attachActivity(context)
    val latestBackground by androidx.compose.runtime.rememberUpdatedState(onBackground)
    DisposableEffect(lifecycleOwner, manager) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                manager.cancel()
                latestBackground()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            manager.destroy()
        }
    }
    return manager
}

/** Read the actual AI result aloud; stop on leaving this UI. */
@Composable
fun VoicePlaybackButton(text: String, modifier: Modifier = Modifier) {
    var phase by remember { mutableStateOf("idle") }
    var error by remember { mutableStateOf<String?>(null) }
    val manager = rememberVoiceManager { phase = "idle" }
    val busy = phase in listOf("preparing", "synthesizing", "speaking")
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(AppSpacing.xxs)) {
        DfSecondaryButton(
            text = if (busy) "توقف پخش صوتی" else "پخش پاسخ صوتی",
            onClick = {
                if (busy) { manager.cancel(); phase = "idle" }
                else {
                    error = null
                    manager.speak(text, { phase = it }, { phase = "error"; error = voiceErrorMessage(it) })
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = text.isNotBlank(),
        )
        if (busy) Text(voiceStatus(phase), style = AppTypography.meta, color = DfThemeColors.textSecondary())
        error?.let { Text(it, style = AppTypography.meta, color = DfThemeColors.error()) }
    }
}

/**
 * Public product assistant conversation with the same web backend/scope.
 * Native speech-to-text ends on the adaptive detector or manual stop;
 * only the question text is sent to the public assistant. No CRM mutations.
 */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun VoiceConversationSheet(onDismiss: () -> Unit) {
    val context = LocalContext.current
    var phase by remember { mutableStateOf("idle") }
    var transcript by remember { mutableStateOf("") }
    var answer by remember { mutableStateOf("") }
    var modelProgress by remember { mutableStateOf<Int?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    val manager = rememberVoiceManager { phase = "idle" }

    fun begin() {
        transcript = ""; answer = ""; error = null; modelProgress = null
        manager.startConversation(
            onState = { phase = it },
            onPartial = { transcript = it },
            onFinal = { transcript = it },
            onAnswer = { answer = it },
            onError = { phase = "error"; error = voiceErrorMessage(it) },
            onProgress = { stage, percent -> modelProgress = if (stage == "downloading") percent else null },
        )
    }
    val micPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) begin()
        else { phase = "error"; error = VoiceSpeechError.PermissionDenied.userMessage }
    }
    fun close() { manager.cancel(); onDismiss() }
    val busy = phase !in listOf("idle", "ready", "error")
    DfModalBottomSheet(onDismissRequest = { close() }, dismissOnScrimOrSwipe = false) {
        DfSheetScaffold(
            title = "مکالمه صوتی",
            subtitle = "دستیار عمومی فایلینگ دیوار",
            icon = DfIcons.Mic,
            onClose = { close() },
            bodyHeightFraction = 0.78f,
            compactContent = true,
            footer = {
                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                    DfPrimaryButton(
                        text = when {
                            phase == "listening" -> "پایان گفتار و دریافت پاسخ"
                            busy -> "لغو عملیات صوتی"
                            else -> "شروع گفتار"
                        },
                        onClick = {
                            when {
                                phase == "listening" -> { phase = "processing"; manager.stopListening() }
                                busy -> { manager.cancel(); phase = "idle" }
                                ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED -> begin()
                                else -> { phase = "permission"; micPermission.launch(Manifest.permission.RECORD_AUDIO) }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (busy && phase == "listening") DfSecondaryButton(
                        text = "لغو ضبط", onClick = { manager.cancel(); phase = "idle" },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    
                }
            },
        ) {
            Text("گفتار با TinyASR روی دستگاه پردازش می‌شود؛ فقط متن سؤال به دستیار عمومی ارسال می‌شود. اطلاعات خصوصی مشتریان را در این بخش وارد نکنید.",
                style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary())
            Text(voiceStatus(phase), style = AppTypography.cardTitle, color = DfThemeColors.primary())
            if (phase == "preparing" && modelProgress != null) {
                val percent = modelProgress ?: 0
                androidx.compose.material3.LinearProgressIndicator(
                    progress = { percent.coerceIn(0, 100) / 100f },
                    modifier = Modifier.fillMaxWidth(),
                )
                Text("دریافت مدل فارسی: $percent٪", style = AppTypography.meta, color = DfThemeColors.textSecondary())
            }
            if (transcript.isNotBlank()) {
                Text("گفتار شما", style = AppTypography.labelLarge, color = DfThemeColors.textSecondary())
                Text(transcript, style = AppTypography.body, color = DfThemeColors.textPrimary())
            }
            if (answer.isNotBlank()) {
                Text("پاسخ دستیار", style = AppTypography.labelLarge, color = DfThemeColors.textSecondary())
                Text(answer, style = AppTypography.body, color = DfThemeColors.textPrimary())
            }
            error?.let { Text(it, style = AppTypography.bodyDescription, color = DfThemeColors.error()) }
        }
    }
}
