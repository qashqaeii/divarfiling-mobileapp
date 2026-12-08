package ir.divarfiling.mobile.feature.ai.smartcommand

import androidx.compose.material.icons.filled.Mic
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

@OptIn(ExperimentalMaterial3Api::class)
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
    voiceLabEntryOnly: Boolean = false,
) {
    LaunchedEffect(profile) { viewModel.bindProfile(profile) }
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    var showVoiceLab by remember { mutableStateOf(false) }
    var resumeVoiceLab by remember { mutableStateOf(false) }
    var voiceReplyEnabled by remember { mutableStateOf(false) }
    if (ir.divarfiling.mobile.BuildConfig.VOICE_LAB_NATIVE &&
        profile == SmartCommandProfileKey.TODAY && voiceLabEntryOnly) {
        androidx.compose.material3.Surface(
            onClick = { resumeVoiceLab = false; showVoiceLab = true },
            modifier = modifier.fillMaxWidth(),
            shape = androidx.compose.foundation.shape.RoundedCornerShape(18.dp),
            color = androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer,
        ) {
            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Icon(androidx.compose.material.icons.Icons.Filled.Mic, contentDescription = null,
                    tint = androidx.compose.material3.MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(28.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("دستیار صوتی هوشمند", style = androidx.compose.material3.MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("شروع گفت‌وگو · نسخه آزمایشی", style = androidx.compose.material3.MaterialTheme.typography.bodySmall)
                }
                Icon(DfIcons.ChevronLeft, contentDescription = null, modifier = Modifier.size(20.dp))
            }
        }
    }
    if (showVoiceLab) {
        DfModalBottomSheet(onDismissRequest = { showVoiceLab = false }, dismissOnScrimOrSwipe = false) {
            ir.divarfiling.mobile.feature.ai.voice.experimental.VoiceLabPanel(
                onUseText = { text ->
                    viewModel.clearPreviewKeepInput()
                    viewModel.onInputChange(text)
                    voiceReplyEnabled = true
                    showVoiceLab = false
                    viewModel.openSheet()
                    viewModel.parse(voiceResponse = true)
                },
                onClose = { showVoiceLab = false; resumeVoiceLab = false },
                startAutomatically = resumeVoiceLab,
            )
        }
    }

    val blockMessage = blockReasonMessage(state)
    val showDisabled = state.blockReason != null

    if (!voiceLabEntryOnly && compactEntry) {
        androidx.compose.material3.IconButton(onClick = viewModel::openSheet, modifier = modifier.size(48.dp)) {
            androidx.compose.material3.Icon(DfIcons.Sparkles, contentDescription = "دستیار هوشمند", tint = DfThemeColors.primary(), modifier = Modifier.size(22.dp))
        }
    } else if (!voiceLabEntryOnly) SmartCommandEntryHero(
        title = state.profile?.title?.ifBlank { "دستیار هوشمند" } ?: "دستیار هوشمند",
        subtitle = SmartCommandMapping.entrySubtitle(state.profile, profile),
        placeholder = SmartCommandMapping.entryPlaceholder(state.profile, profile),
        quotaHint = state.quotaHint,
        enabled = !showDisabled,
        disabledMessage = blockMessage,
        onOpen = viewModel::openSheet,
        modifier = modifier,
    )

    if (state.isSheetOpen) {
        SmartCommandSheet(
            state = state,
            viewModel = viewModel,
            onDismiss = { voiceReplyEnabled = false; viewModel.dismissSheet() },
            voiceReplyEnabled = voiceReplyEnabled,
            onReturnToVoiceLab = { viewModel.dismissSheet(); resumeVoiceLab = true; showVoiceLab = true },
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
    voiceReplyEnabled: Boolean = false,
    onReturnToVoiceLab: () -> Unit = {},
) {
    val context = LocalContext.current
    val speechManager = remember { SpeechRecognizerManager(context.applicationContext) }
    val lifecycleOwner = LocalLifecycleOwner.current
    val sttAvailable = remember { speechManager.isAvailable() }
    var pendingMic by remember { mutableStateOf(false) }
    var voiceAudioLevel by remember { mutableStateOf(0f) }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) pendingMic = true
        else viewModel.onVoiceError(SpeechErrorMapper.permissionDenied())
    }

    DisposableEffect(lifecycleOwner, speechManager, state.voicePhase) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP && state.voicePhase == VoiceInputPhase.Listening) {
                speechManager.stopListening()
                viewModel.onVoicePhase(VoiceInputPhase.ProcessingSpeech)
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

    if (pendingMic) {
        pendingMic = false
        startSmartCommandVoice(speechManager, viewModel) { voiceAudioLevel = it }
    }

    DfModalBottomSheet(onDismissRequest = onDismiss, dismissOnScrimOrSwipe = false) {
        if (voiceReplyEnabled) {
            SpokenCommandFeedback(state, onReturnToVoiceLab)
        }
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
                    val granted = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.RECORD_AUDIO,
                    ) == PackageManager.PERMISSION_GRANTED
                    if (!granted) {
                        viewModel.onVoicePhase(VoiceInputPhase.RequestingPermission)
                        permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    } else {
                        startSmartCommandVoice(speechManager, viewModel) { voiceAudioLevel = it }
                    }
                },
                onMicStop = {
                    viewModel.onVoicePhase(VoiceInputPhase.ProcessingSpeech)
                    voiceAudioLevel = 0f
                    speechManager.stopListening()
                },
                onMicCancel = {
                    voiceAudioLevel = 0f
                    speechManager.cancel()
                    viewModel.onVoicePhase(VoiceInputPhase.Idle)
                },
                onOpenSettings = { openAppSettingsForMic(context) },
                onClearPreview = viewModel::clearPreviewKeepInput,
            )
        }
    }
}

@Composable
private fun InputAndPreviewStep(
    state: SmartCommandUiState,
    sttAvailable: Boolean,
    audioLevel: Float,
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
        icon = DfIcons.Sparkles,
        iconContainerColor = DfThemeColors.primaryContainer().copy(alpha = 0.45f),
        iconTint = DfThemeColors.primary(),
        onClose = onDismiss,
        bodyHeightFraction = sheetHeightFraction,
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
            onValueChange = onInputChange,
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
            sttAvailable = sttAvailable,
            onMicClick = onMicClick,
            onMicStop = onMicStop,
            onMicCancel = onMicCancel,
            helperText = when {
                state.voicePhase == VoiceInputPhase.Listening ->
                    "در حال گوش دادن… برای پایان دکمه توقف را بزنید."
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
            examplesContent = if (exampleChips.isNotEmpty() && state.parseResult == null) {
                {
                    SmartCommandExampleSuggestions(
                        chips = exampleChips,
                        onSelect = onExampleSelect,
                        modifier = Modifier.padding(horizontal = AppSpacing.xs),
                    )
                }
            } else {
                null
            },
        )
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
                modifier = Modifier.fillMaxWidth().padding(top = AppSpacing.sm),
            )
        }
        if (!showWrongIntent && state.ambiguousMessages.isNotEmpty() && state.phase != SmartCommandPhase.ResolvingContact) {
            SmartCommandAmbiguousBanner(
                messages = state.ambiguousMessages,
                modifier = Modifier.fillMaxWidth().padding(top = AppSpacing.sm),
            )
        }
        if (!showWrongIntent && state.previewLines.isNotEmpty() && state.showStructuredPreview) {
            SmartCommandPreviewSection(
                lines = state.previewLines,
                modifier = Modifier.fillMaxWidth().padding(top = AppSpacing.sm),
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
        modifier = Modifier.fillMaxWidth().padding(top = AppSpacing.sm),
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
    var showEdit by remember(edit.name, edit.phone, edit.customerType) {
        mutableStateOf(needsCompletion)
    }
    SmartCommandDetailGroup(
        title = "ثبت مخاطب جدید",
        modifier = Modifier.fillMaxWidth().padding(top = AppSpacing.sm),
        accent = if (needsCompletion) "نیاز به تکمیل" else null,
    ) {
        SmartCommandPreviewRow("نام", edit.name)
        SmartCommandPreviewRow("شماره", edit.phone)
        SmartCommandPreviewRow("نوع", edit.customerType)
        SmartCommandPreviewRow("شرکت", edit.companyName)
        SmartCommandPreviewRow("محدوده", edit.areas)
        SmartCommandPreviewRow("توضیحات", edit.notes)
    }
    DfSheetExpandableSection(
        title = if (needsCompletion) "تکمیل اطلاعات مخاطب" else "ویرایش جزئیات",
        expanded = showEdit,
        onToggle = { showEdit = !showEdit },
    ) {
        DfTextField(edit.name, { onChange(edit.copy(name = it)) }, label = "نام و نام خانوادگی")
        DfTextField(edit.phone, { onChange(edit.copy(phone = it)) }, label = "شماره تماس")
        DfTextField(
            edit.customerType,
            { onChange(edit.copy(customerType = it)) },
            label = "نوع مخاطب",
            placeholder = "مثلاً خریدار، مالک، مستأجر",
        )
        DfTextField(edit.companyName, { onChange(edit.copy(companyName = it)) }, label = "شرکت (اختیاری)")
        DfTextField(edit.areas, { onChange(edit.copy(areas = it)) }, label = "مناطق / محدوده")
        VoiceTextField(
            value = edit.notes,
            onValueChange = { onChange(edit.copy(notes = it)) },
            label = "توضیحات",
            placeholder = "نیاز، بودجه، یادداشت…",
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
        title = "ثبت فایل شخصی",
        modifier = Modifier.fillMaxWidth().padding(top = AppSpacing.sm),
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
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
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
        "property" -> "فایل شخصی ثبت شد"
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
    onAudioLevel: (Float) -> Unit,
) {
    if (!manager.isAvailable()) return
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


@Composable
private fun SpokenCommandFeedback(state: SmartCommandUiState, onReturnToVoiceLab: () -> Unit) {
    val context = LocalContext.current.applicationContext
    val ava = remember { ir.divarfiling.mobile.feature.ai.voice.experimental.AvaSpeech(context) }
    val status by ava.status.collectAsStateWithLifecycle()
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(ava, lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) ava.stop()
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer); ava.close() }
    }
    val response = when (state.phase) {
        SmartCommandPhase.Success -> state.successMessage
        SmartCommandPhase.Preview -> state.errorMessage ?: state.statusMessage
            ?: state.parseResult?.message ?: state.parseResult?.hint
            ?: state.parseResult?.takeIf { it.canConfirm && state.wrongIntent == null }?.let {
                val canonical = "اطلاعات آماده است. برای ثبت، لطفاً تأیید کنید."
                val marks = Regex("[\\u064B-\\u065F\\u0670]")
                it.speechText?.takeIf { speech -> speech.length <= 240 && speech.replace(marks, "").trim() == canonical.replace(marks, "") } ?: canonical
            }
        SmartCommandPhase.ResolvingContact -> "لطفاً مخاطب مورد نظر را انتخاب کنید."
        else -> state.errorMessage
    }
    var spoken by remember { mutableStateOf<String?>(null) }
    var muted by remember { mutableStateOf(false) }
    var continueAfterReply by remember { mutableStateOf(false) }
    var observedPlayback by remember(response) { mutableStateOf(false) }
    val readyStatus = ir.divarfiling.mobile.feature.ai.voice.experimental.AvaSpeech.Status.Ready
    val speakingStatus = ir.divarfiling.mobile.feature.ai.voice.experimental.AvaSpeech.Status.Speaking
    LaunchedEffect(status, continueAfterReply, state.phase, muted) {
        if (status == speakingStatus) observedPlayback = true
        if (observedPlayback && status == readyStatus && continueAfterReply && !muted &&
            state.phase == SmartCommandPhase.Success && lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            observedPlayback = false
            onReturnToVoiceLab()
        }
    }
    LaunchedEffect(response, status, state.voicePhase, state.phase, muted) {
        if (muted || state.voicePhase == VoiceInputPhase.Listening || state.voicePhase == VoiceInputPhase.RequestingPermission || state.phase == SmartCommandPhase.Parsing) {
            ava.stop()
        } else if (!response.isNullOrBlank() && response != spoken &&
            status == ir.divarfiling.mobile.feature.ai.voice.experimental.AvaSpeech.Status.Ready) {
            spoken = response
            ava.speak(response)
        }
    }
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween) {
        androidx.compose.material3.TextButton(onClick = {
            continueAfterReply = !continueAfterReply
        }) { Text(if (continueAfterReply) "ادامه خودکار روشن" else "ادامه خودکار خاموش") }
        androidx.compose.material3.TextButton(onClick = {
            muted = !muted
            if (muted) ava.stop() else spoken = null
        }) { Text(if (muted) "فعال‌کردن صدا" else "قطع صدای دستیار") }
        androidx.compose.material3.TextButton(
            enabled = state.phase != SmartCommandPhase.Parsing && !state.confirmInFlight,
            onClick = { ava.stop(); onReturnToVoiceLab() }
        ) { Text("فرمان صوتی بعدی") }
    }

}
