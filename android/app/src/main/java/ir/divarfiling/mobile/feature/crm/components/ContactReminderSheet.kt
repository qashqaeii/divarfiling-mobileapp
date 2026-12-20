package ir.divarfiling.mobile.feature.crm.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfDateTimeSelector
import ir.divarfiling.mobile.core.design.components.DfGlassTextButton
import ir.divarfiling.mobile.core.design.components.DfSheetActions
import ir.divarfiling.mobile.core.design.components.DfSheetNotice
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold
import ir.divarfiling.mobile.core.design.components.DfSheetSection
import ir.divarfiling.mobile.core.design.components.DfSoftChip
import ir.divarfiling.mobile.core.design.components.DfStatusTone
import ir.divarfiling.mobile.feature.ai.voice.VoiceTextField

val ReminderRecurrenceOptions = listOf(
    "" to "یک‌بار",
    "daily" to "روزانه",
    "weekly" to "هفتگی",
    "biweekly" to "دو هفته‌ای",
    "monthly" to "ماهانه",
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ContactReminderSheet(
    title: String,
    note: String,
    dueMillis: Long,
    recurrence: String = "",
    isSubmitting: Boolean,
    sheetTitle: String = "یادآور جدید",
    primaryText: String = "ثبت یادآور",
    errorMessage: String? = null,
    onDelete: (() -> Unit)? = null,
    onTitleChange: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    onDueChange: (Long) -> Unit,
    onRecurrenceChange: (String) -> Unit = {},
    onDismiss: () -> Unit,
    onSubmit: () -> Unit,
) {
    DfSheetScaffold(
        title = sheetTitle,
        subtitle = null,
        icon = DfIcons.AlarmClock,
        iconContainerColor = DfThemeColors.primaryContainer(),
        iconTint = DfThemeColors.onPrimaryContainer(),
        onClose = if (isSubmitting) null else onDismiss,
        bodyHeightFraction = 0.74f,
        compactContent = true,
        footer = {
            DfSheetActions(
                primaryText = if (isSubmitting) "در حال ثبت…" else primaryText,
                onPrimary = onSubmit,
                primaryEnabled = !isSubmitting && title.isNotBlank(),
                isSubmitting = isSubmitting,
                secondaryText = "انصراف",
                onSecondary = { if (!isSubmitting) onDismiss() },
            )
        },
    ) {
        errorMessage?.takeIf { it.isNotBlank() }?.let { message ->
            DfSheetNotice(
                text = message,
                tone = DfStatusTone.Error,
                icon = DfIcons.CircleAlert,
            )
        }
        DfSheetSection(
            title = "عنوان و زمان",
        ) {
            VoiceTextField(
                value = title,
                onValueChange = onTitleChange,
                label = "عنوان",
                enabled = !isSubmitting,
            )
            DfDateTimeSelector(
                millis = dueMillis,
                onChange = onDueChange,
                enabled = !isSubmitting,
            )
        }
        DfSheetSection(
            title = "تکرار",
            subtitle = ReminderRecurrenceOptions.firstOrNull { it.first == recurrence }?.second,
        ) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                ReminderRecurrenceOptions.forEach { (value, label) ->
                    DfSoftChip(
                        text = label,
                        selected = recurrence == value,
                        onClick = { if (!isSubmitting) onRecurrenceChange(value) },
                    )
                }
            }
            if (recurrence.isNotBlank()) Text(
                text = "پس از انجام، نوبت بعدی خودکار ساخته می‌شود.",
                style = AppTypography.meta,
                color = DfThemeColors.textMuted(),
            )
        }
        DfSheetSection(title = "یادداشت (اختیاری)") {
            VoiceTextField(
                value = note,
                onValueChange = onNoteChange,
                label = "یادداشت",
                enabled = !isSubmitting,
                singleLine = false,
                minLines = 2,
            )
            onDelete?.takeIf { !isSubmitting }?.let { delete ->
                DfGlassTextButton(
                    text = "حذف یادآور",
                    onClick = delete,
                    accent = DfThemeColors.error(),
                )
            }
        }
    }
}
