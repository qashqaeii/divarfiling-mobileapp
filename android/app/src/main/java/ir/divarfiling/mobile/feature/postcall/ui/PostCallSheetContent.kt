package ir.divarfiling.mobile.feature.postcall.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import ir.divarfiling.mobile.core.design.components.DfSheetExpandableSection
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfColors
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfSecondaryButton
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold
import ir.divarfiling.mobile.core.design.components.DfTextField
import ir.divarfiling.mobile.core.design.components.DfSheetSection
import ir.divarfiling.mobile.core.design.components.DfStatusBanner
import ir.divarfiling.mobile.core.design.components.DfStatusTone
import ir.divarfiling.mobile.feature.ai.voice.VoiceTextField
import ir.divarfiling.mobile.feature.postcall.POST_CALL_LEAD_TYPES
import ir.divarfiling.mobile.feature.postcall.POST_CALL_OUTCOMES
import ir.divarfiling.mobile.feature.postcall.POST_CALL_OUTCOMES_OUTGOING
import ir.divarfiling.mobile.feature.postcall.PostCallUiState
import ir.divarfiling.mobile.feature.postcall.PostCallCallMetadata
import ir.divarfiling.mobile.feature.postcall.PostCallLogic
import ir.divarfiling.mobile.feature.postcall.PostCallUiMode
import ir.divarfiling.mobile.feature.postcall.PostCallUiCopy
import ir.divarfiling.mobile.feature.postcall.PostCallViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PostCallSheetContent(
    metadata: PostCallCallMetadata,
    onDismiss: () -> Unit,
    onOpenContact: (Long) -> Unit,
    viewModel: PostCallViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(metadata) {
        viewModel.load(metadata)
    }

    val callVisual = PostCallCallKindVisuals.forKind(metadata.callEndKind)
    val headerSubtitle = state.contact?.fullName?.takeIf { it.isNotBlank() } ?: ""
    val isMissed = metadata.callEndKind == PostCallLogic.CallEndKind.Missed
    val isOutgoing = metadata.callEndKind == PostCallLogic.CallEndKind.Outgoing
    val isAnswered = metadata.callEndKind == PostCallLogic.CallEndKind.Answered
    val saving = state.isSubmittingLead || state.isSubmittingSession || state.isSubmittingNote ||
        state.isSubmittingOutcome || state.isSubmittingReminder
    DfSheetScaffold(
        title = PostCallUiCopy.sheetTitle(state.mode, metadata.callEndKind),
        subtitle = headerSubtitle,
        compactContent = true,
        icon = callVisual.icon,
        iconContainerColor = androidx.compose.ui.graphics.Color.Transparent,
        iconTint = callVisual.accent,
        onClose = if (saving) null else onDismiss,
        bodyHeightFraction = when {
            state.isResolving -> 0.48f
            state.mode == PostCallUiMode.Invalid || state.mode == PostCallUiMode.Error -> 0.54f
            state.mode == PostCallUiMode.Ambiguous -> 0.78f
            else -> 0.82f
        },
        footer = {
            PostCallStickyActions(
                state = state,
                onDismiss = onDismiss,
                onOpenContact = onOpenContact,
                viewModel = viewModel,
            )
        },
    ) {
        PostCallKindBanner(
            metadata = metadata,
            phone = metadata.phone,
            modifier = Modifier.padding(bottom = AppSpacing.xs),
        )
        when {
            state.isResolving -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = AppSpacing.lg),
                    horizontalArrangement = Arrangement.Center,
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 1.5.dp, color = DfThemeColors.textSecondary())
                    Text("  در حال بررسی اطلاعات مخاطب…", style = AppTypography.bodyDescription,
                        color = DfThemeColors.textSecondary(), modifier = Modifier.padding(top = 3.dp))
                }
            }
            state.mode == PostCallUiMode.Invalid -> {
                DfSheetSection("شماره نامعتبر") {
                    Text(
                        "شماره تماس قابل شناسایی نیست.",
                        style = AppTypography.bodyDescription,
                        color = DfThemeColors.textSecondary(),
                    )
                }
            }
            state.mode == PostCallUiMode.Ambiguous -> {
                DfSheetSection("چند مخاطب با این شماره") {
                    Text(
                        "مخاطب موردنظر را انتخاب کنید.",
                        style = AppTypography.bodyDescription,
                        color = DfThemeColors.textSecondary(),
                    )
                    state.ambiguousContacts.forEach { c ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = AppSpacing.sm)
                                .clickable(enabled = !saving) { viewModel.selectAmbiguousContact(c) },
                            shape = RoundedCornerShape(14.dp),
                            color = DfThemeColors.surfaceVariant().copy(alpha = 0.45f),
                        ) {
                            Column(modifier = Modifier.padding(AppSpacing.sm)) {
                                Text(
                                    c.fullName,
                                    style = AppTypography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    listOfNotNull(
                                        c.customerType.takeIf { it.isNotBlank() },
                                        c.status.takeIf { it.isNotBlank() },
                                    ).joinToString(" · "),
                                    style = AppTypography.labelSmall,
                                    color = DfThemeColors.textSecondary(),
                                    modifier = Modifier.padding(top = AppSpacing.xxs),
                                )
                                Text(
                                    "انتخاب این مخاطب",
                                    style = AppTypography.labelSmall,
                                    color = DfThemeColors.textPrimary(),
                                    modifier = Modifier.padding(top = AppSpacing.xs),
                                )
                            }
                        }
                    }
                }
            }
            state.mode == PostCallUiMode.Error -> {
                DfStatusBanner(
                    title = "بررسی مخاطب انجام نشد",
                    message = state.error ?: "اتصال اینترنت را بررسی کنید و دوباره تلاش کنید.",
                    tone = DfStatusTone.Error,
                )
                DfSecondaryButton("تلاش دوباره", onClick = viewModel::retryResolve, modifier = Modifier.fillMaxWidth())
            }
            state.mode == PostCallUiMode.Existing -> {
                val contact = state.contact
                DfSheetSection(title = "مخاطب") {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.md),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            modifier = Modifier
                                .size(26.dp),
                            color = androidx.compose.ui.graphics.Color.Transparent,
                        ) {
                            Icon(
                                DfIcons.User,
                                contentDescription = null,
                                tint = callVisual.accent,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                contact?.fullName ?: "—",
                                style = AppTypography.cardTitle,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                "مخاطب شما",
                                style = AppTypography.labelSmall,
                                color = callVisual.accent,
                                modifier = Modifier.padding(top = AppSpacing.xxs),
                            )
                        }
                    }
                    contact?.customerType?.takeIf { it.isNotBlank() }?.let {
                        MetaLine("نوع", it)
                    }
                    contact?.status?.takeIf { it.isNotBlank() }?.let {
                        MetaLine("وضعیت", it)
                    }
                    var detailsExpanded by rememberSaveable(metadata.phone) { mutableStateOf(false) }
                    DfSheetExpandableSection(
                        title = "اطلاعات مخاطب",
                        expanded = detailsExpanded,
                        onToggle = { detailsExpanded = !detailsExpanded },
                    ) {
                        MetaLine("نام", contact?.fullName?.takeIf { it.isNotBlank() } ?: "ثبت نشده")
                        MetaLine("شماره تماس", metadata.phone)
                        MetaLine("نوع مخاطب", contact?.customerType?.takeIf { it.isNotBlank() } ?: "ثبت نشده")
                        MetaLine("وضعیت", contact?.status?.takeIf { it.isNotBlank() } ?: "ثبت نشده")
                        MetaLine("آخرین پیگیری", contact?.lastFollowUp?.summary?.takeIf { it.isNotBlank() } ?: "ثبت نشده")
                        MetaLine("محله", contact?.areasSummary?.takeIf { it.isNotBlank() } ?: "ثبت نشده")
                        MetaLine("بودجه", contact?.budgetSummary?.takeIf { it.isNotBlank() } ?: "ثبت نشده")
                    }
                }
                val showOutcomeSection = !isMissed && (isOutgoing || state.expanded || isAnswered)
                if (showOutcomeSection) {
                    val outcomes = if (isOutgoing) POST_CALL_OUTCOMES_OUTGOING else POST_CALL_OUTCOMES
                    DfSheetSection(
                        "تماس چطور پیش رفت؟",
                        
                    ) {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                        ) {
                            outcomes.forEach { outcome ->
                                FilterChip(
                                    selected = state.selectedOutcome == outcome,
                                    onClick = { viewModel.onOutcomeSelected(outcome) },
                                    label = { Text(outcome, style = AppTypography.labelSmall) },
                                    enabled = !state.outcomeSaved && !state.isSubmittingSession,
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = DfThemeColors.surfaceVariant(),
                                        selectedLabelColor = DfThemeColors.textPrimary(),
                                    ),
                                )
                            }
                        }
                    }
                }
                if (isMissed || (!isMissed && (showOutcomeSection || state.expanded))) {
                    val reminderEnabled = !state.reminderSaved && !state.isSubmittingReminder
                    var reminderExpanded by rememberSaveable(metadata.phone, isMissed) { mutableStateOf(isMissed || state.followUpReminderEnabled) }
                    DfSheetExpandableSection(
                        title = if (isMissed) "یادآوری تماس مجدد" else "یادآوری تماس بعدی",
                        subtitle = if (state.reminderSaved) "ذخیره شد" else "انتخاب زمان",
                        expanded = reminderExpanded,
                        onToggle = { reminderExpanded = !reminderExpanded },
                    ) {
                        if (isMissed) {
                            Text(
                                "چه زمانی دوباره تماس بگیرید؟",
                                style = AppTypography.bodyDescription,
                                color = DfThemeColors.textSecondary(),
                                modifier = Modifier.padding(bottom = AppSpacing.xs),
                            )
                        }
                        PostCallReminderPicker(
                            selectedMillis = state.reminderDueAtMillis
                                ?: PostCallLogic.ReminderScheduling.tomorrowMorning().toEpochMilli(),
                            enabled = reminderEnabled,
                            savedAtMillis = state.savedReminderAtMillis,
                            onQuickOneHour = viewModel::selectQuickReminderOneHour,
                            onQuickTomorrow = viewModel::selectQuickReminderTomorrow,
                            onReminderTimeChange = viewModel::onReminderTimeChange,
                        )
                    }
                }
                PostCallNoteSections(
                    noteHeader = state.noteHeader,
                    note = state.note,
                    onNoteChange = viewModel::onNoteChange,
                    enabled = state.canEditNoteField(),
                    placeholder = if (isMissed) "یادداشت اختیاری…" else "توضیحات این تماس…",
                )
                state.error?.let {
                    DfStatusBanner(message = it, tone = DfStatusTone.Error)
                }
                state.partialSuccessMessage?.let {
                    DfStatusBanner(message = it, tone = DfStatusTone.Error)
                }
                state.successMessage?.let {
                    DfStatusBanner(message = it, tone = DfStatusTone.Success)
                }
            }
            state.mode == PostCallUiMode.New -> {
                DfSheetSection(
                    title = if (isMissed) "افزودن مخاطب" else "افزودن مخاطب",
                    
                ) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                    ) {
                        POST_CALL_LEAD_TYPES.forEach { type ->
                            FilterChip(
                                selected = state.leadCustomerType == type,
                                onClick = { viewModel.onLeadTypeChange(type) },
                                enabled = !state.leadSaved && !state.isSubmittingLead,
                                label = { Text(type, style = AppTypography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = DfThemeColors.surfaceVariant(),
                                    selectedLabelColor = DfThemeColors.textPrimary(),
                                ),
                            )
                        }
                    }
                    DfTextField(
                        value = state.leadName,
                        onValueChange = viewModel::onLeadNameChange,
                        label = "نام مخاطب",
                        placeholder = "مثلاً علی محمدی",
                        singleLine = true,
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                        ),
                        enabled = !state.isSubmittingLead && !state.leadSaved,
                        modifier = Modifier.padding(top = AppSpacing.sm),
                    )
                }
                PostCallNoteSections(
                    noteHeader = state.noteHeader,
                    note = state.note,
                    onNoteChange = viewModel::onNoteChange,
                    enabled = state.canEditNoteField(),
                    placeholder = "یادداشت کوتاه",
                )
                PostCallQuickLeadExtras(
                        expanded = state.leadExtrasExpanded,
                        budgetMin = state.leadBudgetMin,
                        budgetMax = state.leadBudgetMax,
                        propertyType = state.leadPropertyType,
                        areas = state.leadAreas,
                        enabled = !state.isSubmittingLead && !state.leadSaved,
                        onExpandedChange = viewModel::onLeadExtrasExpandedChange,
                        onBudgetMinChange = viewModel::onLeadBudgetMinChange,
                        onBudgetMaxChange = viewModel::onLeadBudgetMaxChange,
                        onPropertyTypeChange = viewModel::onLeadPropertyTypeChange,
                        onAreasChange = viewModel::onLeadAreasChange,
                    )
                state.error?.let {
                    DfStatusBanner(message = it, tone = DfStatusTone.Error)
                }
                state.partialSuccessMessage?.let {
                    DfStatusBanner(message = it, tone = DfStatusTone.Error)
                }
                state.successMessage?.let {
                    DfStatusBanner(message = it, tone = DfStatusTone.Success)
                }
            }
        }
    }
}

private fun PostCallUiState.canEditNoteField(): Boolean =
    !isSubmittingSession && !isSubmittingNote && !isSubmittingOutcome && !isSubmittingLead &&
        !noteSaved

@Composable
private fun MetaLine(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = AppSpacing.xs),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
        Text(value, style = AppTypography.labelSmall, fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f).padding(start = 12.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.End)
    }
}

@Composable
private fun PostCallNoteSections(
    noteHeader: String,
    note: String,
    onNoteChange: (String) -> Unit,
    enabled: Boolean,
    placeholder: String,
) {
    if (noteHeader.isNotBlank()) {
        var headerExpanded by rememberSaveable(noteHeader) { mutableStateOf(false) }
        DfSheetExpandableSection(
            title = "جزئیات تماس",
            expanded = headerExpanded,
            onToggle = { headerExpanded = !headerExpanded },
        ) {
            Text(noteHeader, style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary())
        }
    }
    DfSheetSection("یادداشت", subtitle = "اختیاری · نوشتن یا گفتن") {
        VoiceTextField(
            value = note,
            onValueChange = onNoteChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = placeholder,
            enabled = enabled,
            minLines = 2,
        )
    }
}
