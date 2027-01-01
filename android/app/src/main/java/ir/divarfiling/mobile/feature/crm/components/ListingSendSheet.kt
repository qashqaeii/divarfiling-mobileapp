package ir.divarfiling.mobile.feature.crm.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Alignment
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfGlassTextButton
import ir.divarfiling.mobile.core.design.components.DfSheetActions
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold
import ir.divarfiling.mobile.core.design.components.DfSheetSection
import ir.divarfiling.mobile.core.design.components.DfTextField

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListingSendSheet(
    note: String,
    previewText: String,
    isSubmitting: Boolean,
    isGenerating: Boolean = false,
    aiError: String? = null,
    canUndoAi: Boolean = false,
    onGenerateAi: () -> Unit = {},
    onUndoAi: () -> Unit = {},
    onPreviewChange: (String) -> Unit = {},
    onNoteChange: (String) -> Unit,
    onSend: () -> Unit,
    onSendWhatsApp: () -> Unit,
    onSendBale: () -> Unit = {},
    onDismiss: () -> Unit,
) {
    DfSheetScaffold(
        title = "ارسال به مخاطب",
        subtitle = "پیام حرفه‌ای بدون لینک دیوار برای مخاطب CRM ثبت می‌شود",
        sectionLabel = "فایلینگ",
        icon = DfIcons.UserPlus,
        iconContainerColor = DfThemeColors.primaryContainer(),
        iconTint = DfThemeColors.primary(),
        onClose = onDismiss,
        bodyHeightFraction = 0.64f,
        footer = {
            DfSheetActions(
                primaryText = if (isSubmitting) "در حال ارسال…" else "ارسال به مخاطب",
                onPrimary = onSend,
                primaryEnabled = !isSubmitting && !isGenerating,
                isSubmitting = isSubmitting,
                secondaryText = "انصراف",
                onSecondary = onDismiss,
            )
        },
    ) {
        DfSheetSection(
            title = "پیش‌نمایش پیام",
            subtitle = "همان متنی که برای مخاطب ذخیره می‌شود",
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End) {
                if (canUndoAi) {
                    IconButton(onClick = onUndoAi, enabled = !isSubmitting && !isGenerating) {
                        Icon(DfIcons.RotateCcw, contentDescription = "بازگردانی متن قبلی",
                            modifier = Modifier.size(20.dp))
                    }
                }
                IconButton(onClick = onGenerateAi, enabled = !isSubmitting && !isGenerating) {
                    if (isGenerating) CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    else Icon(DfIcons.Sparkles, contentDescription = "تولید پیام با هوش مصنوعی",
                        tint = DfThemeColors.primary(), modifier = Modifier.size(20.dp))
                }
            }
            if (aiError != null) Text(aiError, style = AppTypography.bodyDescription,
                color = DfThemeColors.error())
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = AppShapes.CardSmall,
                color = DfThemeColors.surfaceVariant().copy(alpha = 0.42f),
            ) {
                DfTextField(
                    value = previewText,
                    onValueChange = onPreviewChange,
                    label = "متن پیام",
                    singleLine = false,
                    minLines = 4,
                    enabled = !isSubmitting && !isGenerating,
                )
            }
        }

        DfSheetSection(
            title = "یادداشت همراه",
            subtitle = "اختیاری — همراه پیام برای مخاطب ثبت می‌شود",
        ) {
            DfTextField(
                value = note,
                onValueChange = onNoteChange,
                label = "یادداشت",
                placeholder = "مثلاً: بازدید فردا ساعت ۱۶",
                singleLine = false,
                minLines = 3,
                enabled = !isSubmitting,
            )
            Text(
                text = "می‌توانید همزمان از واتساپ یا بله هم ارسال کنید",
                style = AppTypography.meta,
                color = DfThemeColors.textMuted(),
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                DfGlassTextButton(
                    text = "ارسال + واتساپ",
                    onClick = onSendWhatsApp,
                    modifier = Modifier.fillMaxWidth(),
                )
                DfGlassTextButton(
                    text = "ارسال + بله",
                    onClick = onSendBale,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
