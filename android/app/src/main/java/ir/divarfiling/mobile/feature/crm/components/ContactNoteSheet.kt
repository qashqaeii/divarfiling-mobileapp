package ir.divarfiling.mobile.feature.crm.components

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfSheetActions
import ir.divarfiling.mobile.core.design.components.DfSheetNotice
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold
import ir.divarfiling.mobile.core.design.components.DfSheetSection
import ir.divarfiling.mobile.core.design.components.DfStatusTone
import ir.divarfiling.mobile.feature.ai.voice.VoiceTextField

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactNoteSheet(
    note: String,
    isSubmitting: Boolean,
    onNoteChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onDismiss: () -> Unit,
) {
    DfSheetScaffold(
        title = "یادداشت جدید",
        subtitle = "یادداشت را به پرونده مخاطب اضافه کنید",
        sectionLabel = "CRM",
        icon = DfIcons.StickyNote,
        iconContainerColor = DfThemeColors.primaryContainer(),
        iconTint = DfThemeColors.primary(),
        onClose = if (isSubmitting) null else onDismiss,
        bodyHeightFraction = 0.60f,
        compactContent = true,
        footer = {
            DfSheetActions(
                primaryText = if (isSubmitting) "در حال ثبت…" else "ثبت یادداشت",
                onPrimary = onSubmit,
                primaryEnabled = !isSubmitting && note.isNotBlank(),
                isSubmitting = isSubmitting,
                secondaryText = "انصراف",
                onSecondary = onDismiss,
            )
        },
    ) {
        DfSheetNotice(
            text = "این یادداشت فقط داخل فایلینگ دیده می‌شود و به مخاطب ارسال نمی‌شود.",
            tone = DfStatusTone.Info,
            icon = DfIcons.StickyNote,
        )
        DfSheetSection(
            title = "متن یادداشت",
            subtitle = "نکتهٔ داخلی برای تیم — قابل جستجو در پرونده",
        ) {
            VoiceTextField(
                value = note,
                onValueChange = onNoteChange,
                placeholder = "متن یادداشت…",
                enabled = !isSubmitting,
                singleLine = false,
                minLines = 3,
                maxLines = 8,
            )
        }
    }
}
