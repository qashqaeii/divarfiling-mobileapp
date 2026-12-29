package ir.divarfiling.mobile.feature.ai.voice

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfSecondaryButton
import ir.divarfiling.mobile.core.design.components.DfTextField
import ir.divarfiling.mobile.feature.ai.smartcommand.SmartCommandMapping
import ir.divarfiling.mobile.feature.ai.smartcommand.SmartCommandStateLogic

enum class VoiceFieldInsertPolicy {
    Append,
    Replace,
}

@Composable
fun VoiceTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    enabled: Boolean = true,
    singleLine: Boolean = false,
    minLines: Int = 1,
    maxLines: Int = Int.MAX_VALUE,
    insertPolicy: VoiceFieldInsertPolicy = VoiceFieldInsertPolicy.Append,
    speechManager: SpeechRecognizerManager? = null,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val manager = speechManager ?: remember(context) { SpeechRecognizerManager(context) }
    val latestOnValueChange by rememberUpdatedState(onValueChange)
    var voicePhase by remember { mutableStateOf(VoiceInputPhase.Idle) }
    var voiceError by remember { mutableStateOf<String?>(null) }
    var pendingStart by remember { mutableStateOf(false) }
    var sttAvailable by remember(manager) { mutableStateOf(manager.isAvailable()) }

    var showSettingsCta by remember { mutableStateOf(false) }
    var voiceSessionBaseline by remember { mutableStateOf("") }
    var committedVoice by remember { mutableStateOf("") }
    var audioLevel by remember { mutableStateOf(0f) }
    var voicePreparing by remember { mutableStateOf(false) }
    var modelLoadStage by remember { mutableStateOf("initializing") }
    var modelLoadPercent by remember { mutableStateOf(0) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            voicePhase = VoiceInputPhase.Idle
            showSettingsCta = false
            pendingStart = true
        } else {
            voicePhase = VoiceInputPhase.Error
            voiceError = SpeechErrorMapper.permissionDenied().userMessage
            val activity = context as? android.app.Activity
            showSettingsCta = activity != null &&
                !ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.RECORD_AUDIO)
        }
    }

    fun startListening() {
        if (!enabled) return
        sttAvailable = manager.isAvailable()
        if (!sttAvailable) {
            voicePhase = VoiceInputPhase.Error
            voiceError = "ورود صوتی در این دستگاه در دسترس نیست. می‌توانید متن را تایپ کنید."
            return
        }
        voiceError = null
        audioLevel = 0f
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED
        if (!granted) {
            voicePhase = VoiceInputPhase.RequestingPermission
            try {
                permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            } catch (_: RuntimeException) {
                voicePhase = VoiceInputPhase.Error
                voiceError = SpeechErrorMapper.permissionDenied().userMessage
            }
            return
        }
        showSettingsCta = false
        voiceSessionBaseline = value.trim()
        committedVoice = ""
        voicePhase = VoiceInputPhase.Listening
        voicePreparing = true
        modelLoadStage = "initializing"
        modelLoadPercent = 0
        manager.startContinuousListening(
            onPartial = { partial ->
                if (voicePhase != VoiceInputPhase.ProcessingSpeech) voicePhase = VoiceInputPhase.Listening
                val live = VoiceTranscriptMerge.appendTranscriptSegmentSafe(committedVoice, partial)
                val merged = when (insertPolicy) {
                    VoiceFieldInsertPolicy.Replace -> live
                    VoiceFieldInsertPolicy.Append -> SmartCommandStateLogic.voiceTextFromBaseline(voiceSessionBaseline, live)
                }
                latestOnValueChange(merged)
            },
            onFinal = { final ->
                committedVoice = VoiceTranscriptMerge.appendTranscriptSegmentSafe(committedVoice, final)
                voicePhase = VoiceInputPhase.Ready
                val merged = when (insertPolicy) {
                    VoiceFieldInsertPolicy.Replace -> committedVoice
                    VoiceFieldInsertPolicy.Append -> SmartCommandStateLogic.voiceTextFromBaseline(voiceSessionBaseline, committedVoice)
                }
                latestOnValueChange(merged)
            },
            onError = { err ->
                audioLevel = 0f
                voicePhase = VoiceInputPhase.Error
                voicePreparing = false
                voiceError = err.userMessage
            },
            onListeningChanged = { listening ->
                audioLevel = 0f
                if (!listening) voicePreparing = false
                if (listening) voicePhase = VoiceInputPhase.Listening
                else if (voicePhase != VoiceInputPhase.Error) voicePhase = VoiceInputPhase.Ready
            },
            onAudioLevel = { level -> audioLevel = level },
            onProcessing = { voicePreparing = false; voicePhase = VoiceInputPhase.ProcessingSpeech },
            onCaptureReady = { voicePreparing = false },
            onLoadProgress = { stage, percent -> modelLoadStage = stage; modelLoadPercent = percent },
        )
    }

    DisposableEffect(lifecycleOwner, manager, context) {
        manager.attachActivity(context)
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                manager.attachActivity(context)
                sttAvailable = manager.isAvailable()
            }
            if (event == Lifecycle.Event.ON_STOP &&
                (voicePhase == VoiceInputPhase.Listening || voicePhase == VoiceInputPhase.ProcessingSpeech)
            ) {
                manager.cancel()
                voicePhase = VoiceInputPhase.Ready
                audioLevel = 0f
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            // Do not cancel a shared manager owned by a different field.
            if (speechManager == null || voicePhase == VoiceInputPhase.Listening || voicePhase == VoiceInputPhase.ProcessingSpeech) {
                manager.cancel()
            }
        }
    }

    androidx.compose.runtime.LaunchedEffect(enabled) {
        if (!enabled && (voicePhase == VoiceInputPhase.Listening || voicePhase == VoiceInputPhase.ProcessingSpeech)) {
            manager.cancel()
            voicePhase = VoiceInputPhase.Idle
            audioLevel = 0f
        }
    }

    androidx.compose.runtime.LaunchedEffect(pendingStart) {
        if (pendingStart) {
            pendingStart = false
            startListening()
        }
    }

    Column(modifier = modifier) {
        if (voicePhase == VoiceInputPhase.RequestingPermission) {
            Text(
                "برای ثبت فرمان صوتی، دسترسی میکروفن لازم است.",
                style = ir.divarfiling.mobile.core.design.AppTypography.bodyDescription,
                color = DfThemeColors.textSecondary(),
                modifier = Modifier.padding(bottom = AppSpacing.xs),
            )
        }
    DfTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        label = label,
        placeholder = placeholder,
        enabled = enabled,
        readOnly = voicePhase == VoiceInputPhase.Listening || voicePhase == VoiceInputPhase.ProcessingSpeech,
        singleLine = singleLine,
        minLines = minLines,
        maxLines = maxLines,
        trailingIcon = if (enabled) {
            {
                VoiceMicButton(
                    phase = voicePhase,
                    preparing = voicePreparing,
                    onClick = {
                        when (voicePhase) {
                            VoiceInputPhase.Listening -> {
                                voicePhase = VoiceInputPhase.ProcessingSpeech
                                manager.stopListening()
                            }
                            VoiceInputPhase.ProcessingSpeech -> Unit
                            else -> startListening()
                        }
                    },
                    onCancel = {
                        audioLevel = 0f
                        manager.cancel()
                        voicePhase = VoiceInputPhase.Idle
                    },
                )
            }
        } else {
            null
        },
        helperText = when {
            voicePhase == VoiceInputPhase.Listening -> null
            voicePhase == VoiceInputPhase.ProcessingSpeech ->
                "در حال ثبت آخرین کلمات… متن شما حفظ می‌شود."
            voiceError != null -> voiceError
            !sttAvailable -> "ورود صوتی در دسترس نیست؛ می‌توانید تایپ کنید."
            else -> null
        },
    )
    if (voicePhase == VoiceInputPhase.Listening && voicePreparing) {
        VoicePreparationPanel(modelLoadStage, modelLoadPercent, Modifier.padding(top = AppSpacing.xs))
    } else if (voicePhase == VoiceInputPhase.Listening) {
        VoiceListeningPanel(audioLevel, Modifier.padding(top = AppSpacing.xs))
    }
    if (voicePhase == VoiceInputPhase.Error && voiceError != null && !showSettingsCta) {
        DfSecondaryButton(
            text = "تلاش دوباره",
            onClick = { voiceError = null; startListening() },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = AppSpacing.xs),
        )
    }
    if (showSettingsCta) {
        DfSecondaryButton(
            text = "رفتن به تنظیمات",
            onClick = { openAppSettingsForMic(context) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = AppSpacing.xs),
        )
    }
    }
}

@Composable
fun VoiceMicButton(
    phase: VoiceInputPhase,
    onClick: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
    preparing: Boolean = false,
) {
    val isPreparing = phase == VoiceInputPhase.Listening && preparing
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
        if ((phase == VoiceInputPhase.Listening && !isPreparing) || phase == VoiceInputPhase.ProcessingSpeech) {
            IconButton(
                onClick = onCancel,
                modifier = Modifier.semantics { contentDescription = "لغو ضبط" },
            ) {
                Icon(DfIcons.X, contentDescription = null, tint = DfThemeColors.textSecondary())
            }
        }
        IconButton(
            onClick = if (isPreparing) onCancel else onClick,
            enabled = phase != VoiceInputPhase.ProcessingSpeech && phase != VoiceInputPhase.RequestingPermission,
            modifier = Modifier.size(48.dp).semantics {
                contentDescription = when {
                    isPreparing -> "لغو آماده‌سازی"
                    phase == VoiceInputPhase.Listening -> "توقف ضبط و ثبت متن"
                    phase == VoiceInputPhase.ProcessingSpeech -> "در حال ثبت گفتار"
                    phase == VoiceInputPhase.RequestingPermission -> "در انتظار مجوز میکروفن"
                    else -> "شروع ورود صوتی"
                }
            },
        ) {
            when {
                isPreparing -> Icon(DfIcons.X, contentDescription = null, tint = DfThemeColors.textSecondary())
                phase == VoiceInputPhase.ProcessingSpeech ->
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                phase == VoiceInputPhase.Listening ->
                    Icon(DfIcons.Square, contentDescription = null, tint = DfThemeColors.error())
                else -> Icon(DfIcons.Mic, contentDescription = null, tint = DfThemeColors.primary())
            }
        }
    }
}

fun openAppSettingsForMic(context: android.content.Context) {
    val intent = Intent(
        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        Uri.fromParts("package", context.packageName, null),
    )
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    context.startActivity(intent)
}

private fun applyVoiceText(
    current: String,
    spoken: String,
    policy: VoiceFieldInsertPolicy,
    onValueChange: (String) -> Unit,
) {
    val text = spoken.trim()
    if (text.isBlank()) return
    val merged = when (policy) {
        VoiceFieldInsertPolicy.Replace -> text
        VoiceFieldInsertPolicy.Append -> {
            val base = current.trim()
            if (base.isBlank()) text else "$base $text"
        }
    }
    onValueChange(merged.take(SmartCommandMapping.MAX_INPUT_CHARS))
}

