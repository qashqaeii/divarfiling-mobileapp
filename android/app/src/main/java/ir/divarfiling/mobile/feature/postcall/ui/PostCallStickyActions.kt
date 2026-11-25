package ir.divarfiling.mobile.feature.postcall.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.material3.Text
import androidx.compose.ui.text.style.TextAlign
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfThemeColors
import androidx.compose.ui.Modifier
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.components.DfPrimaryButton
import ir.divarfiling.mobile.core.design.components.DfSecondaryButton
import ir.divarfiling.mobile.feature.postcall.PostCallLogic
import ir.divarfiling.mobile.feature.postcall.PostCallSessionPolicy
import ir.divarfiling.mobile.feature.postcall.PostCallUiMode
import ir.divarfiling.mobile.feature.postcall.PostCallUiState
import ir.divarfiling.mobile.feature.postcall.PostCallViewModel

@Composable
fun PostCallStickyActions(
    state: PostCallUiState,
    onDismiss: () -> Unit,
    onOpenContact: (Long) -> Unit,
    viewModel: PostCallViewModel,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
    ) {
        when {
            state.isResolving -> {
                DfSecondaryButton(
                    text = "بستن",
                    onClick = onDismiss,
                    compact = false,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            state.mode == PostCallUiMode.Invalid ||
                state.mode == PostCallUiMode.Error ||
                state.mode == PostCallUiMode.Ambiguous -> {
                DfSecondaryButton(
                    text = "بستن",
                    onClick = onDismiss,
                    compact = false,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            state.mode == PostCallUiMode.Existing -> {
                PostCallExistingFooter(state, onDismiss, onOpenContact, viewModel)
            }
            state.mode == PostCallUiMode.New -> {
                val needsFollowUp = state.leadSaved && !PostCallSessionPolicy.isSessionComplete(state)
                val isSaving = state.isSubmittingLead || state.isSubmittingSession || state.isSubmittingNote ||
                    state.isSubmittingOutcome || state.isSubmittingReminder
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                ) {
                    DfPrimaryButton(
                        text = when {
                            state.isSubmittingLead -> "در حال ثبت…"
                            needsFollowUp -> "تلاش دوباره"
                            else -> "ثبت مخاطب"
                        },
                        onClick = viewModel::submitPrimaryAction,
                        enabled = !isSaving &&
                            (needsFollowUp || (!state.leadSaved && state.leadName.isNotBlank())),
                        loading = isSaving,
                        compact = false,
                        modifier = Modifier.weight(1f),
                    )
                    DfSecondaryButton(
                        text = "بعداً",
                        onClick = onDismiss,
                        enabled = !isSaving,
                        compact = false,
                        modifier = Modifier.weight(0.60f),
                    )
                }
                if (!state.leadSaved && state.leadName.isBlank()) {
                    Text(
                        "برای ثبت، نام مخاطب را وارد کنید. «بعداً» اطلاعات واردشده را برای ادامه نگه می‌دارد.",
                        style = AppTypography.labelSmall,
                        color = DfThemeColors.textSecondary(),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun PostCallExistingFooter(
    state: PostCallUiState,
    onDismiss: () -> Unit,
    onOpenContact: (Long) -> Unit,
    viewModel: PostCallViewModel,
) {
    val contact = state.contact
    val isMissed = state.callEndKind == PostCallLogic.CallEndKind.Missed
    val hasOutcome = !isMissed && state.selectedOutcome != null
    val hasNote = state.note.isNotBlank()
    val wantsReminder = PostCallSessionPolicy.wantsReminderOnSubmit(state)
    val isSaving = state.isSubmittingSession || state.isSubmittingLead || state.isSubmittingNote ||
        state.isSubmittingOutcome || state.isSubmittingReminder
    val canSubmit = when {
        isSaving -> false
        isMissed -> (!state.reminderSaved && wantsReminder) || (hasNote && !state.noteSaved)
        hasOutcome && !state.outcomeSaved -> true
        hasNote && !state.noteSaved -> true
        state.followUpReminderEnabled -> !state.reminderSaved
        else -> false
    }
    val primaryLabel = when {
        state.isSubmittingSession -> "در حال ثبت…"
        isMissed && state.reminderSaved && hasNote && !state.noteSaved -> "ثبت یادداشت"
        isMissed && state.reminderSaved -> "یادآور ثبت شد"
        state.outcomeSaved && hasNote && !state.noteSaved -> "ثبت یادداشت"
        PostCallSessionPolicy.isSessionComplete(state) -> "ثبت شد"
        isMissed -> "ثبت یادآوری"
        hasOutcome || hasNote || state.followUpReminderEnabled -> "ثبت اطلاعات"
        else -> "بستن"
    }

    val showPrimary = canSubmit || (isMissed && !state.reminderSaved)
    if (showPrimary) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            DfPrimaryButton(
                text = primaryLabel,
                onClick = {
                    if (canSubmit) viewModel.submitCallSession() else onDismiss()
                },
                enabled = canSubmit,
                loading = isSaving,
                compact = false,
                modifier = Modifier.weight(1f),
            )
            DfSecondaryButton(
                text = "بعداً",
                onClick = onDismiss,
                enabled = !isSaving,
                compact = false,
                modifier = Modifier.weight(0.60f),
            )
        }
    } else if (!isMissed && contact?.id != null) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            DfSecondaryButton(
                text = "مشاهده پرونده",
                onClick = { contact.id.let(onOpenContact) },
                compact = false,
                modifier = Modifier.weight(1f),
            )
            DfSecondaryButton(
                text = "بستن",
                onClick = onDismiss,
                compact = false,
                modifier = Modifier.weight(0.60f),
            )
        }
    } else {
        DfSecondaryButton(
            text = "بستن",
            onClick = onDismiss,
            compact = false,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
