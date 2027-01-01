package ir.divarfiling.mobile.feature.ai.smartcommand

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfColors
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfBadge
import ir.divarfiling.mobile.core.design.components.DfErrorBanner
import ir.divarfiling.mobile.core.design.components.DfModalBottomSheet
import ir.divarfiling.mobile.core.design.components.DfSecondaryButton
import ir.divarfiling.mobile.core.design.components.DfSheetActions
import ir.divarfiling.mobile.core.design.components.DfSheetExpandableSection
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold
import ir.divarfiling.mobile.core.design.components.DfTextField
import ir.divarfiling.mobile.core.network.NlContactCandidateDto
import ir.divarfiling.mobile.feature.ai.voice.SpeechErrorMapper
import ir.divarfiling.mobile.feature.ai.voice.SpeechRecognizerManager
import ir.divarfiling.mobile.feature.ai.voice.VoiceInputPhase
import ir.divarfiling.mobile.feature.ai.voice.VoiceTextField
import ir.divarfiling.mobile.feature.ai.voice.openAppSettingsForMic

private const val SMART_COMMAND_SHEET_HEIGHT_DEFAULT = 0.78f
private const val SMART_COMMAND_SHEET_HEIGHT_PREVIEW = 0.90f
private const val SMART_COMMAND_SHEET_HEIGHT_COMPACT = 0.72f

@Composable
fun SmartCommandHost(
    profile: SmartCommandProfileKey,
    modifier: Modifier = Modifier,
    onNavigateContact: (Long) -> Unit,
    onNavigateProperty: (Long) -> Unit,
    onNavigateToday: () -> Unit = {},
    onNavigateContactsContext: () -> Unit = {},
    onNavigatePropertiesContext: () -> Unit = {},
    onNavigateTodayContext: () -> Unit = {},
    viewModel: SmartCommandViewModel = hiltViewModel(key = "smart_command_${profile.name}"),
    compactEntry: Boolean = false,
    showQuotaHint: Boolean = true,
) {
    LaunchedEffect(profile) { viewModel.bindProfile(profile) }
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val blockMessage = blockReasonMessage(state)
    val showDisabled = state.blockReason != null

    if (compactEntry) {
        androidx.compose.material3.IconButton(onClick = viewModel::openSheet, modifier = modifier.size(48.dp)) {
            androidx.compose.material3.Icon(DfIcons.Sparkles, contentDescription = "دستیار هوشمند", tint = DfThemeColors.primary(), modifier = Modifier.size(22.dp))
        }
    } else SmartCommandEntryHero(
        title = state.profile?.title?.ifBlank { "دستیار هوشمند" } ?: "دستیار هوشمند",
        subtitle = SmartCommandMapping.entrySubtitle(state.profile, profile),
        placeholder = SmartCommandMapping.entryPlaceholder(state.profile, profile),
        quotaHint = state.quotaHint.takeIf { showQuotaHint },
        enabled = !showDisabled,
        disabledMessage = blockMessage,
        onOpen = viewModel::openSheet,
        modifier = modifier,
    )

    if (state.isSheetOpen) {
        SmartCommandSheet(
            state = state,
            viewModel = viewModel,
            onDismiss = viewModel::dismissSheet,
            onNavigateContact = onNavigateContact,
            onNavigateProperty = onNavigateProperty,
            onNavigateToday = onNavigateToday,
            onNavigateContactsContext = onNavigateContactsContext,
            onNavigatePropertiesContext = onNavigatePropertiesContext,
            onNavigateTodayContext = onNavigateTodayContext,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SmartCommandSheet(
    state: SmartCommandUiState,
    viewModel: SmartCommandViewModel,
    onDismiss: () -> Unit,
    onNavigateContact: (Long) -> Unit,
    onNavigateProperty: (Long) -> Unit,
    onNavigateToday: () -> Unit,
    onNavigateContactsContext: () -> Unit,
    onNavigatePropertiesContext: () -> Unit,
    onNavigateTodayContext: () -> Unit,
) {
    val context = LocalContext.current
    val speechManager = remember(context) { SpeechRecognizerManager(context) }
    speechManager.attachActivity(context)
    val lifecycleOwner = LocalLifecycleOwner.current
    val sttAvailable = remember { speechManager.isAvailable() }
    var pendingMic by remember { mutableStateOf(false) }
    var voiceAudioLevel by remember { mutableStateOf(0f) }
    var voicePreparing by remember { mutableStateOf(false) }
    var modelLoadStage by remember { mutableStateOf("initializing") }
    var modelLoadPercent by remember { mutableStateOf<Int?>(null) }
    var voiceReply by remember { mutableStateOf(false) }
    var playbackPhase by remember { mutableStateOf("idle") }
    var playbackError by remember { mutableStateOf<String?>(null) }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) pendingMic = true
        else viewModel.onVoiceError(SpeechErrorMapper.permissionDenied())
    }

    DisposableEffect(lifecycleOwner, speechManager, state.voicePhase) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                speechManager.cancel()
                voiceReply = false
                playbackPhase = "idle"
                if (state.voicePhase == VoiceInputPhase.Listening || state.voicePhase == VoiceInputPhase.ProcessingSpeech) {
                    viewModel.onVoicePhase(VoiceInputPhase.Ready)
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
    DisposableEffect(speechManager) {
        onDispose { speechManager.destroy() }
    }

    LaunchedEffect(pendingMic) {
        if (pendingMic) {
            pendingMic = false
            playbackPhase = "idle"
            voiceReply = true
            voicePreparing = true
            modelLoadPercent = null
            modelLoadStage = "initializing"
            startSmartCommandVoice(speechManager, viewModel, onCaptureReady = { voicePreparing = false }, onProgress = { stage, percent -> modelLoadStage = stage; modelLoadPercent = percent }) { voiceAudioLevel = it }
        }
    }
    // Speech input only; confirmation remains explicit and visual.
    DfModalBottomSheet(onDismissRequest = onDismiss, dismissOnScrimOrSwipe = false) {
        when (state.phase) {
            SmartCommandPhase.Success -> SuccessStep(
                state = state,
                onNavigateContact = onNavigateContact,
                onNavigateProperty = onNavigateProperty,
                onNavigateToday = onNavigateToday,
                onClose = {
                    viewModel.resetFlow()
                    onDismiss()
                },
            )
            SmartCommandPhase.ResolvingContact -> ContactResolveStep(
                candidates = state.parseResult?.contactCandidates.orEmpty(),
                resolveInFlight = state.contactResolveInFlight,
                onSelect = viewModel::selectContactCandidate,
                onCancel = { viewModel.resetFlow() },
            )
            else -> InputAndPreviewStep(
                state = state,
                sttAvailable = sttAvailable,
                audioLevel = voiceAudioLevel,
                voicePreparing = voicePreparing,
                modelLoadStage = modelLoadStage,
                modelLoadPercent = modelLoadPercent,
                playbackPhase = playbackPhase,
                playbackError = playbackError,
                onStopPlayback = { speechManager.cancel(); playbackPhase = "idle" },
                onDismiss = onDismiss,
                onInputChange = viewModel::onInputChange,
                onParse = { viewModel.parse() },
                onConfirm = viewModel::confirm,
                onReminderChange = viewModel::updateReminderEdit,
                onContactChange = viewModel::updateContactEdit,
                onPropertyChange = viewModel::updatePropertyEdit,
                onExampleSelect = viewModel::onInputChange,
                onWrongIntentNavigate = { destination ->
                    when (destination) {
                        WrongIntentDestination.Today -> onNavigateTodayContext()
                        WrongIntentDestination.Contacts -> onNavigateContactsContext()
                        WrongIntentDestination.Properties -> onNavigatePropertiesContext()
                    }
                    viewModel.dismissSheet()
                },
                onMicClick = {
                    playbackPhase = "idle"
                    playbackError = null
                    speechManager.cancel()
                    val granted = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.RECORD_AUDIO,
                    ) == PackageManager.PERMISSION_GRANTED
                    if (!granted) {
                        viewModel.onVoicePhase(VoiceInputPhase.RequestingPermission)
                        permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    } else {
                        voiceReply = true
                        voicePreparing = true
                        modelLoadPercent = null
                        modelLoadStage = "initializing"
                        startSmartCommandVoice(speechManager, viewModel, onCaptureReady = { voicePreparing = false }, onProgress = { stage, percent -> modelLoadStage = stage; modelLoadPercent = percent }) { voiceAudioLevel = it }
                    }
                },
                onMicStop = {
                    viewModel.onVoicePhase(VoiceInputPhase.ProcessingSpeech)
                    voiceAudioLevel = 0f
                    speechManager.stopListening()
                },
                onMicCancel = {
                    voiceAudioLevel = 0f
                    voiceReply = false
                    speechManager.cancel()
                    viewModel.onVoicePhase(VoiceInputPhase.Idle)
                },
                onOpenSettings = { openAppSettingsForMic(context) },
                onClearPreview = viewModel::clearPreviewKeepInput,
                onClearHistory = viewModel::clearRecentCommands,
            )
        }
    }
}

@Composable
private fun InputAndPreviewStep(
    state: SmartCommandUiState,
    sttAvailable: Boolean,
    audioLevel: Float,
    voicePreparing: Boolean,
    modelLoadStage: String,
    modelLoadPercent: Int?,
    playbackPhase: String,
    playbackError: String?,
    onStopPlayback: () -> Unit,
    onDismiss: () -> Unit,
    onInputChange: (String) -> Unit,
    onParse: () -> Unit,
    onConfirm: () -> Unit,
    onReminderChange: (ReminderPreviewEdit) -> Unit,
    onContactChange: (ContactPreviewEdit) -> Unit,
    onPropertyChange: (PropertyPreviewEdit) -> Unit,
    onExampleSelect: (String) -> Unit,
    onWrongIntentNavigate: (WrongIntentDestination) -> Unit,
    onMicClick: () -> Unit,
    onMicStop: () -> Unit,
    onMicCancel: () -> Unit,
    onOpenSettings: () -> Unit,
    onClearPreview: () -> Unit,
    onClearHistory: () -> Unit,
) {
    val showWrongIntent = state.wrongIntent != null
    val showConfirm = state.phase == SmartCommandPhase.Preview &&
        state.parseResult?.intent != SmartCommandMapping.INTENT_UNKNOWN &&
        state.parseResult?.canConfirm == true &&
        !showWrongIntent &&
        state.showStructuredPreview
    val showUnknown = state.phase == SmartCommandPhase.Preview &&
        state.parseResult?.intent == SmartCommandMapping.INTENT_UNKNOWN
    val exampleChips = SmartCommandMapping.profileExamplesForChips(state.profile?.examples.orEmpty())
    val hasStructuredPreview = state.parseResult != null && !showUnknown && !showWrongIntent &&
        (state.showStructuredPreview || state.previewLines.isNotEmpty())
    val sheetHeightFraction = when {
        hasStructuredPreview || showConfirm -> SMART_COMMAND_SHEET_HEIGHT_PREVIEW
        state.phase == SmartCommandPhase.Parsing -> SMART_COMMAND_SHEET_HEIGHT_DEFAULT
        else -> SMART_COMMAND_SHEET_HEIGHT_DEFAULT
    }
    val sheetSubtitle = when {
        showConfirm -> "جزئیات را بررسی کنید؛ در صورت تأیید ثبت می‌شود"
        state.parseResult != null && !showUnknown -> "درخواست تحلیل شد — متن و جزئیات را مرور کنید"
        else -> state.profile?.subtitle?.ifBlank { "درخواست خود را بگویید یا بنویسید" }
            ?: "درخواست خود را بگویید یا بنویسید"
    }
    DfSheetScaffold(
        title = state.profile?.title?.ifBlank { "دستیار هوشمند" } ?: "دستیار هوشمند",
        subtitle = sheetSubtitle,
        headerAction = { ir.divarfiling.mobile.feature.crm.components.CrmContextHelp("ثبت هوشمند", listOf(
            "درخواست خود را وارد کنید" to "اطلاعات ملک یا مخاطب را با زبان ساده بنویسید یا با میکروفن بیان کنید.",
            "بررسی درخواست" to "دستیار اطلاعات را استخراج می‌کند. جزئیات و موارد ضروری را بررسی و اصلاح کنید.",
            "تأیید نهایی" to "اطلاعات فقط پس از تأیید شما ثبت می‌شود. برای تغییر متن، ویرایش درخواست را انتخاب کنید."
        )) },
        icon = DfIcons.Sparkles,
        iconContainerColor = DfThemeColors.primaryContainer().copy(alpha = 0.45f),
        iconTint = DfThemeColors.primary(),
        onClose = onDismiss,
        bodyHeightFraction = sheetHeightFraction,
        compactContent = true,
        footer = {
            DfSheetActions(
                primaryText = when {
                    state.confirmInFlight -> "در حال ثبت…"
                    showConfirm -> "تأیید و ثبت"
                    state.phase == SmartCommandPhase.Parsing -> "در حال بررسی…"
                    else -> "بررسی درخواست"
                },
                onPrimary = if (showConfirm) onConfirm else onParse,
                primaryEnabled = !state.confirmInFlight &&
                    state.phase != SmartCommandPhase.Parsing &&
                    state.blockReason == null &&
                    state.inputText.isNotBlank() &&
                    state.voicePhase !in listOf(VoiceInputPhase.Listening, VoiceInputPhase.ProcessingSpeech, VoiceInputPhase.RequestingPermission) &&
                    !showUnknown &&
                    !showWrongIntent,
                isSubmitting = state.phase == SmartCommandPhase.Parsing || state.confirmInFlight,
                secondaryText = if (showConfirm || showUnknown) "ویرایش درخواست" else "انصراف",
                onSecondary = if (showConfirm || showUnknown) onClearPreview else onDismiss,
            )
        },
    ) {
        SmartCommandFlowStepper(
            activeStep = smartCommandFlowStep(state.phase, showConfirm),
            modifier = Modifier.padding(bottom = AppSpacing.xs),
        )
        state.quotaHint?.let { SmartCommandQuotaPill(text = it) }
        state.blockReason?.let { reason ->
            SmartCommandMessagePanel(
                title = when (reason) {
                    SmartCommandBlockReason.QuotaExhausted -> "سهمیه امروز تمام شده"
                    SmartCommandBlockReason.NoLicense -> "لایسنس فعال لازم است"
                    SmartCommandBlockReason.AiDisabled -> "دستیار غیرفعال است"
                    SmartCommandBlockReason.FeatureDisabled -> "این قابلیت فعال نیست"
                },
                body = blockReasonMessage(state).orEmpty(),
            )
        }
        state.errorMessage?.let { DfErrorBanner(it, modifier = Modifier.fillMaxWidth()) }
        playbackError?.let { Text(it, style = AppTypography.meta, color = DfThemeColors.error()) }
        if (playbackPhase in listOf("preparing", "synthesizing", "speaking")) {
            DfSecondaryButton(text = "توقف پخش پاسخ", onClick = onStopPlayback)
        }
        if (state.voicePhase == VoiceInputPhase.RequestingPermission) {
            SmartCommandStatusRow(
                message = "برای ثبت فرمان صوتی، دسترسی میکروفن لازم است.",
            )
        }
        if (state.phase == SmartCommandPhase.Parsing) {
            SmartCommandStatusRow(
                message = if (state.parseSlowHint) {
                    "کمی بیشتر زمان می‌بره، هنوز در حال بررسی هستم…"
                } else {
                    "در حال بررسی درخواست…"
                },
                showSpinner = true,
            )
        }
        if (!sttAvailable) {
            Text(
                "ورود صوتی روی این دستگاه در دسترس نیست.",
                style = AppTypography.labelSmall,
                color = DfThemeColors.textMuted(),
            )
        }
        SmartCommandComposer(
            value = state.inputText,
            onValueChange = { if (state.phase != SmartCommandPhase.Parsing && !state.confirmInFlight) onInputChange(it) },
            placeholder = state.profile?.placeholder?.ifBlank {
                SmartCommandMapping.defaultPlaceholder(state.profileKey)
            } ?: SmartCommandMapping.defaultPlaceholder(state.profileKey),
            fieldTitle = if (state.parseResult != null && !showUnknown) "ویرایش درخواست" else "درخواست شما",
            fieldHint = if (state.parseResult == null) {
                "یک جمله طبیعی بنویسید یا با میکروفن بگویید"
            } else {
                "در صورت نیاز متن را اصلاح کنید"
            },
            minLines = if (hasStructuredPreview) 2 else 3,
            voicePhase = state.voicePhase,
            audioLevel = audioLevel,
            voicePreparing = voicePreparing,
            modelLoadStage = modelLoadStage,
            modelLoadPercent = modelLoadPercent,
            sttAvailable = sttAvailable && state.phase != SmartCommandPhase.Parsing && !state.confirmInFlight,
            onMicClick = onMicClick,
            onMicStop = onMicStop,
            onMicCancel = onMicCancel,
            helperText = when {
                state.voicePhase == VoiceInputPhase.Listening -> null
                state.voicePhase == VoiceInputPhase.ProcessingSpeech ->
                    "در حال ثبت آخرین کلمات… متن شما حفظ می‌شود."
                state.voicePhase == VoiceInputPhase.Error && state.voiceError != null -> state.voiceError
                else -> null
            },
            charCounter = if (state.inputText.length > 40) {
                "${state.inputText.length} / ${SmartCommandMapping.MAX_INPUT_CHARS}"
            } else {
                null
            },
            examplesContent = null,
        )
        if (state.phase == SmartCommandPhase.Idle && state.recentCommands.isNotEmpty() && state.voicePhase != VoiceInputPhase.Listening) {
            var historyExpanded by remember { mutableStateOf(false) }
            DfSheetExpandableSection(title = "درخواست‌های اخیر (این نشست)", expanded = historyExpanded,
                onToggle = { historyExpanded = !historyExpanded }) {
                state.recentCommands.forEach { command ->
                    Text(command, modifier = Modifier.fillMaxWidth().clickable { onInputChange(command) }.padding(vertical = 12.dp),
                        style = AppTypography.bodyDescription, color = DfThemeColors.textPrimary())
                }
                DfSecondaryButton(text = "پاک کردن تاریخچه", onClick = onClearHistory)
            }
        }
        if (showWrongIntent) {
            val wrong = state.wrongIntent!!
            SmartCommandMessagePanel(
                title = "این بخش برای این درخواست نیست",
                body = wrong.message,
            )
            Text(
                "می‌توانید در بخش مربوطه دوباره بنویسید.",
                style = AppTypography.labelSmall,
                color = DfThemeColors.textMuted(),
            )
            wrong.navigation?.let { dest ->
                DfSecondaryButton(
                    text = SmartCommandMapping.wrongIntentCtaLabel(dest),
                    onClick = { onWrongIntentNavigate(dest) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        if (showUnknown) {
            SmartCommandMessagePanel(
                title = "درخواستت رو کامل متوجه نشدم",
                body = state.statusMessage ?: "مثلاً: فردا ساعت ۱۰ یادم بنداز با احمدی تماس بگیرم.",
            )
            DfSecondaryButton(
                text = "دوباره امتحان می‌کنم",
                onClick = onClearPreview,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (!showWrongIntent && state.missingMessages.isNotEmpty() && !showConfirm) {
            SmartCommandIncompleteBanner(
                messages = state.missingMessages,
                modifier = Modifier.fillMaxWidth().padding(top = AppSpacing.xs),
            )
        }
        if (!showWrongIntent && state.ambiguousMessages.isNotEmpty() && state.phase != SmartCommandPhase.ResolvingContact) {
            SmartCommandAmbiguousBanner(
                messages = state.ambiguousMessages,
                modifier = Modifier.fillMaxWidth().padding(top = AppSpacing.xs),
            )
        }
        if (!showWrongIntent && state.previewLines.isNotEmpty() && state.showStructuredPreview && state.reminderEdit == null && state.contactEdit == null && state.propertyEdit == null) {
            SmartCommandPreviewSection(
                lines = state.previewLines,
                modifier = Modifier.fillMaxWidth().padding(top = AppSpacing.xs),
            )
        }
        when (state.parseResult?.intent) {
            SmartCommandMapping.INTENT_REMINDER -> if (state.showStructuredPreview) {
                state.reminderEdit?.let { edit ->
                    ReminderPreviewSection(edit, onReminderChange)
                }
            }
            SmartCommandMapping.INTENT_CONTACT -> if (state.showStructuredPreview) {
                state.contactEdit?.let { edit ->
                    ContactPreviewSection(edit, onContactChange)
                }
            }
            SmartCommandMapping.INTENT_PROPERTY -> if (state.showStructuredPreview) {
                state.propertyEdit?.let { edit ->
                    PropertyPreviewSection(edit, onPropertyChange)
                }
            }
        }
        if (state.voicePhase == VoiceInputPhase.Error && state.voiceError?.contains("دسترسی") == true) {
            DfSecondaryButton(text = "رفتن به تنظیمات", onClick = onOpenSettings, modifier = Modifier.fillMaxWidth())
        } else if (state.voicePhase == VoiceInputPhase.Error && !state.voiceError.isNullOrBlank()) {
            DfSecondaryButton(
                text = "تلاش دوباره",
                onClick = onMicClick,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun ReminderPreviewSection(edit: ReminderPreviewEdit, onChange: (ReminderPreviewEdit) -> Unit) {
    var showEdit by remember { mutableStateOf(false) }
    SmartCommandDetailGroup(
        title = "یادآوری",
        modifier = Modifier.fillMaxWidth().padding(top = AppSpacing.xs),
    ) {
        SmartCommandPreviewRow("مخاطب", edit.contactName)
        SmartCommandPreviewRow("زمان", edit.dueAtDisplay.ifBlank { "${edit.dateText} ${edit.timeText}".trim() })
        SmartCommandPreviewRow("موضوع", edit.title)
    }
    DfSheetExpandableSection(
        title = "ویرایش جزئیات",
        expanded = showEdit,
        onToggle = { showEdit = !showEdit },
    ) {
        DfTextField(edit.contactName, { onChange(edit.copy(contactName = it)) }, label = "مخاطب")
        DfTextField(edit.title, { onChange(edit.copy(title = it)) }, label = "موضوع")
        DfTextField(edit.dateText, { onChange(edit.copy(dateText = it)) }, label = "تاریخ")
        DfTextField(edit.timeText, { onChange(edit.copy(timeText = it)) }, label = "ساعت")
        VoiceTextField(
            value = edit.note,
            onValueChange = { onChange(edit.copy(note = it)) },
            label = "توضیح",
            singleLine = false,
            minLines = 2,
        )
    }
}

@Composable
private fun ContactPreviewSection(edit: ContactPreviewEdit, onChange: (ContactPreviewEdit) -> Unit) {
    val needsCompletion = edit.name.isBlank() || edit.phone.isBlank()
    var showEdit by remember(needsCompletion) {
        mutableStateOf(needsCompletion)
    }
    SmartCommandDetailGroup(
        title = "ثبت مخاطب جدید",
        modifier = Modifier.fillMaxWidth().padding(top = AppSpacing.xs),
        accent = if (needsCompletion) "نیاز به تکمیل" else null,
    ) {
        SmartCommandPreviewRow("نام", edit.name)
        SmartCommandPreviewRow("شماره تماس", edit.phone)
        SmartCommandPreviewRow("نوع مخاطب", edit.customerType.ifBlank { "سرنخ" })
        if (edit.areas.isNotBlank()) SmartCommandPreviewRow("محدوده", edit.areas)
        if (edit.notes.isNotBlank()) SmartCommandPreviewRow("یادداشت", edit.notes)
    }
    DfSheetExpandableSection(
        title = if (needsCompletion) "تکمیل اطلاعات ضروری" else "ویرایش جزئیات",
        expanded = showEdit,
        onToggle = { showEdit = !showEdit },
    ) {
        Text(
            "نام و شماره تماس ضروری هستند؛ سایر اطلاعات را می‌توانید بعداً تکمیل کنید.",
            style = AppTypography.labelSmall,
            color = DfThemeColors.textSecondary(),
        )
        DfTextField(
            edit.name,
            { onChange(edit.copy(name = it)) },
            label = "نام و نام خانوادگی *",
            singleLine = true,
        )
        DfTextField(
            edit.phone,
            { onChange(edit.copy(phone = it)) },
            label = "شماره تماس *",
            singleLine = true,
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                keyboardType = androidx.compose.ui.text.input.KeyboardType.Phone,
            ),
        )
        ir.divarfiling.mobile.core.design.components.DfDropdown(
            label = "نوع مخاطب",
            value = edit.customerType.ifBlank { "سرنخ" },
            options = ir.divarfiling.mobile.feature.crm.CrmConstants.CUSTOMER_TYPES,
            enabled = true,
            onSelect = { onChange(edit.copy(customerType = it)) },
        )
        DfTextField(
            edit.areas,
            { onChange(edit.copy(areas = it)) },
            label = "محدوده موردنظر (اختیاری)",
            singleLine = true,
        )
        VoiceTextField(
            value = edit.notes,
            onValueChange = { onChange(edit.copy(notes = it)) },
            label = "یادداشت (اختیاری)",
            placeholder = "نیاز یا نکات مهم مکالمه…",
            singleLine = false,
            minLines = 2,
        )
    }
}

@Composable
private fun PropertyPreviewSection(edit: PropertyPreviewEdit, onChange: (PropertyPreviewEdit) -> Unit) {
    val needsCompletion = edit.propertyType.isBlank() || edit.dealMode.isBlank() || edit.area.isBlank()
    var showEdit by remember { mutableStateOf(needsCompletion) }
    SmartCommandDetailGroup(
        title = "ثبت ملک",
        modifier = Modifier.fillMaxWidth().padding(top = AppSpacing.xs),
        accent = if (needsCompletion) "نیاز به تکمیل" else null,
    ) {
        SmartCommandPreviewRow("نوع ملک", edit.propertyType)
        SmartCommandPreviewRow("معامله", edit.dealMode)
        SmartCommandPreviewRow("محله", edit.neighborhood)
        SmartCommandPreviewRow("شهر", edit.city)
        SmartCommandPreviewRow("متراژ", edit.area.let { if (it.isBlank()) "" else "$it متر" })
        SmartCommandPreviewRow("اتاق", edit.rooms.let { if (it.isBlank()) "" else "$it خواب" })
        if (edit.isSale) SmartCommandPreviewRow("قیمت فروش (تومان)", edit.salePrice)
        if (edit.isRent) {
            SmartCommandPreviewRow("ودیعه (تومان)", edit.deposit)
            SmartCommandPreviewRow("اجاره ماهانه (تومان)", edit.monthlyRent)
        }
        SmartCommandPreviewRow("توضیحات", edit.notes)
    }
    DfSheetExpandableSection(
        title = if (needsCompletion) "تکمیل اطلاعات فایل" else "ویرایش جزئیات",
        expanded = showEdit,
        onToggle = { showEdit = !showEdit },
    ) {
        SmartCommandDetailGroup(title = "نوع ملک و معامله") {
            ir.divarfiling.mobile.core.design.components.DfDropdown(
                label = "نوع ملک", value = edit.propertyType.ifBlank { "انتخاب نوع ملک" },
                options = ir.divarfiling.mobile.feature.crm.PropertyConstants.PROPERTY_TYPES,
                enabled = true,
                onSelect = { onChange(edit.copy(propertyType = it)) },
            )
            ir.divarfiling.mobile.core.design.components.DfDropdown(
                label = "نوع معامله", value = edit.dealMode.ifBlank { "انتخاب نوع معامله" },
                options = ir.divarfiling.mobile.feature.crm.PropertyConstants.DEAL_MODES,
                enabled = true,
                onSelect = { onChange(edit.copy(dealMode = it)) },
            )
        }
        SmartCommandDetailGroup(title = "موقعیت ملک") {
            DfTextField(edit.city, { onChange(edit.copy(city = it)) }, label = "شهر")
            DfTextField(edit.neighborhood, { onChange(edit.copy(neighborhood = it)) }, label = "محله")
        }
        SmartCommandDetailGroup(title = "مشخصات ملک") {
            DfTextField(edit.area, { onChange(edit.copy(area = it)) }, label = "متراژ (متر مربع)",
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal))
            if (edit.propertyType !in setOf("زمین", "کلنگی")) {
                DfTextField(edit.rooms, { onChange(edit.copy(rooms = it)) }, label = "تعداد اتاق خواب",
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number))
            }
        }
        SmartCommandDetailGroup(title = "اطلاعات مالی") {
            when {
                edit.isSale -> PropertyPreviewMoneyField(edit.salePrice, "قیمت کل فروش") { onChange(edit.copy(salePrice = it)) }
                edit.isRent -> {
                    PropertyPreviewMoneyField(edit.deposit, "ودیعه (رهن)") { onChange(edit.copy(deposit = it)) }
                    PropertyPreviewMoneyField(edit.monthlyRent, "اجاره ماهانه") { onChange(edit.copy(monthlyRent = it)) }
                }
                else -> Text("ابتدا نوع معامله را انتخاب کنید تا فیلدهای مالی مرتبط نمایش داده شوند.",
                    style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary())
            }
        }
        VoiceTextField(
            value = edit.notes,
            onValueChange = { onChange(edit.copy(notes = it)) },
            label = "توضیحات",
            singleLine = false,
            minLines = 2,
        )
    }
}

@Composable
private fun PropertyPreviewMoneyField(value: String, label: String, onChange: (String) -> Unit) {
    // Older servers return a human-readable amount; retain it until the user replaces it.
    if (value.isNotBlank() && ir.divarfiling.mobile.core.design.FormatUtils.parseLocalizedLong(value) == null) {
        DfTextField(value, onChange, label = "$label (تومان)")
    } else {
        ir.divarfiling.mobile.core.design.components.DfMoneyField(value = value, onValueChange = onChange, label = label)
    }
}

@Composable
private fun SmartCommandPreviewRow(label: String, value: String) {
    SmartCommandKeyValueRow(label = label, value = value)
}

@Composable
private fun ContactResolveStep(
    candidates: List<NlContactCandidateDto>,
    resolveInFlight: Boolean,
    onSelect: (Long) -> Unit,
    onCancel: () -> Unit,
) {
    DfSheetScaffold(
        title = "کدام مخاطب منظورتان است؟",
        subtitle = "یکی را انتخاب کنید",
        icon = DfIcons.Users,
        onClose = onCancel,
        bodyHeightFraction = SMART_COMMAND_SHEET_HEIGHT_DEFAULT,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = AppSpacing.xl),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        ) {
            if (resolveInFlight) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = AppSpacing.md),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.dp,
                        color = DfColors.Purple,
                    )
                    Text(
                        text = "در حال ثبت انتخاب…",
                        style = AppTypography.bodyDescription,
                        color = DfColors.TextSecondary,
                        modifier = Modifier.padding(start = AppSpacing.sm),
                    )
                }
            }
            candidates.forEach { candidate ->
                SmartCommandInsetPanel(
                    modifier = Modifier.clickable(enabled = !resolveInFlight) { onSelect(candidate.id) },
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        DfBadge(text = candidate.name.take(1).ifBlank { "?" })
                        Column(Modifier.weight(1f)) {
                            Text(candidate.name, style = AppTypography.labelLarge, fontWeight = FontWeight.SemiBold)
                            if (candidate.phone.isNotBlank()) {
                                Text(
                                    maskPhone(candidate.phone),
                                    style = AppTypography.bodyDescription,
                                    color = DfColors.TextSecondary,
                                )
                            }
                        }
                        Icon(
                            DfIcons.ChevronLeft,
                            contentDescription = null,
                            tint = DfThemeColors.textMuted(),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SuccessStep(
    state: SmartCommandUiState,
    onNavigateContact: (Long) -> Unit,
    onNavigateProperty: (Long) -> Unit,
    onNavigateToday: () -> Unit,
    onClose: () -> Unit,
) {
    val successTitle = when (state.successEntityType) {
        "contact" -> "مخاطب با موفقیت ثبت شد"
        "property" -> "ملک ثبت شد"
        "reminder" -> "یادآوری ثبت شد"
        else -> "با موفقیت ثبت شد"
    }
    DfSheetScaffold(
        title = successTitle,
        subtitle = state.successMessage ?: "",
        icon = DfIcons.CircleCheck,
        iconContainerColor = DfColors.SuccessContainer,
        iconTint = DfColors.Success,
        onClose = onClose,
        bodyHeightFraction = SMART_COMMAND_SHEET_HEIGHT_COMPACT,
        footer = {
            val id = state.successEntityId
            DfSheetActions(
                primaryText = when (state.successEntityType) {
                    "contact" -> "مشاهده مخاطب"
                    "property" -> "مشاهده فایل"
                    "reminder" -> "مشاهده"
                    else -> "تمام"
                },
                onPrimary = {
                    when (state.successEntityType) {
                        "contact" -> id?.let(onNavigateContact)
                        "property" -> id?.let(onNavigateProperty)
                        "reminder" -> onNavigateToday()
                    }
                    onClose()
                },
                secondaryText = "تمام",
                onSecondary = onClose,
            )
        },
    ) {
        SmartCommandSuccessBody()
    }
}

private fun maskPhone(phone: String): String {
    val digits = phone.filter { it.isDigit() }
    if (digits.length < 4) return phone
    val tail = digits.takeLast(4)
    return "••• ${digits.take(3)} ••• $tail"
}

private fun startSmartCommandVoice(
    manager: SpeechRecognizerManager,
    viewModel: SmartCommandViewModel,
    onCaptureReady: () -> Unit,
    onProgress: (String, Int) -> Unit,
    onAudioLevel: (Float) -> Unit,
) {
    if (!manager.isAvailable()) {
        viewModel.onVoiceError(ir.divarfiling.mobile.feature.ai.voice.VoiceSpeechError.Unavailable)
        return
    }
    viewModel.beginVoiceInputSession()
    viewModel.onVoicePhase(VoiceInputPhase.Listening)
    manager.startContinuousListening(
        onPartial = { partial -> viewModel.updateVoicePartial(partial) },
        onFinal = { final -> viewModel.finalizeVoiceInput(final) },
        onError = { err -> viewModel.onVoiceError(err) },
        onListeningChanged = { listening ->
            if (!listening) onAudioLevel(0f)
            viewModel.onVoicePhase(
                if (listening) VoiceInputPhase.Listening else VoiceInputPhase.Ready,
            )
        },
        onAudioLevel = onAudioLevel,
        onProcessing = { viewModel.onVoicePhase(VoiceInputPhase.ProcessingSpeech) },
        onCaptureReady = onCaptureReady,
        onLoadProgress = onProgress,
    )

}

private fun blockReasonMessage(state: SmartCommandUiState): String? {
    val caps = state.capabilities ?: return null
    return when (state.blockReason) {
        SmartCommandBlockReason.AiDisabled ->
            caps.messages.aiDisabled.ifBlank { "دستیار هوشمند در دسترس نیست." }
        SmartCommandBlockReason.NoLicense ->
            caps.messages.noLicense.ifBlank { "برای استفاده از دستیار هوشمند، لایسنس فعال لازم است." }
        SmartCommandBlockReason.QuotaExhausted ->
            caps.messages.quotaExhausted.ifBlank { "سهمیه فرمان‌های امروز تمام شده." }
        SmartCommandBlockReason.FeatureDisabled -> "دستیار هوشمند فعال نیست."
        null -> null
    }
}
