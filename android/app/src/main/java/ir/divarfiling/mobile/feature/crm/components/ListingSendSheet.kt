package ir.divarfiling.mobile.feature.crm.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppElevations
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfGlassTextButton
import ir.divarfiling.mobile.core.design.components.DfSheetActions
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold
import ir.divarfiling.mobile.core.design.components.DfTextField

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListingSendSheet(
    note: String,
    previewText: String,
    isSubmitting: Boolean,
    onNoteChange: (String) -> Unit,
    onSend: () -> Unit,
    onSendWhatsApp: () -> Unit,
    onSendBale: () -> Unit = {},
    onDismiss: () -> Unit,
) {
    val quietBorder = BorderStroke(
        1.dp,
        DfThemeColors.outlineSubtle().copy(
            alpha = if (DfThemeColors.isDark()) 0.55f else 0.72f,
        ),
    )
    val quietSurface = DfThemeColors.surface().copy(
        alpha = if (DfThemeColors.isDark()) 0.92f else 0.96f,
    )

    DfSheetScaffold(
        title = "ارسال به مخاطب CRM",
        subtitle = "پیام حرفه‌ای بدون لینک دیوار ثبت و برای مخاطب ذخیره می‌شود",
        sectionLabel = "فایلینگ",
        icon = DfIcons.UserPlus,
        iconContainerColor = DfThemeColors.primaryContainer(),
        iconTint = DfThemeColors.primary(),
        onClose = onDismiss,
        bodyHeightFraction = 0.62f,
        footer = {
            DfSheetActions(
                primaryText = if (isSubmitting) "در حال ارسال…" else "ارسال به مخاطب",
                onPrimary = onSend,
                primaryEnabled = !isSubmitting,
                isSubmitting = isSubmitting,
                secondaryText = "انصراف",
                onSecondary = onDismiss,
            )
        },
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = AppShapes.Card,
            color = quietSurface,
            border = quietBorder,
            shadowElevation = AppElevations.subtle,
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            ) {
                Text(
                    text = "پیش‌نمایش پیام",
                    style = AppTypography.cardTitle,
                    fontWeight = FontWeight.Bold,
                    color = DfThemeColors.textPrimary(),
                )
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = AppShapes.CardSmall,
                    color = DfThemeColors.surfaceVariant().copy(alpha = 0.45f),
                    border = quietBorder,
                ) {
                    Text(
                        text = previewText,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 100.dp, max = 180.dp)
                            .verticalScroll(rememberScrollState())
                            .padding(12.dp),
                        style = AppTypography.bodyDescription,
                        color = DfThemeColors.textPrimary(),
                    )
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = AppShapes.Card,
            color = quietSurface,
            border = quietBorder,
            shadowElevation = AppElevations.subtle,
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            ) {
                Text(
                    text = "یادداشت همراه",
                    style = AppTypography.cardTitle,
                    fontWeight = FontWeight.Bold,
                    color = DfThemeColors.textPrimary(),
                )
                DfTextField(
                    value = note,
                    onValueChange = onNoteChange,
                    label = "یادداشت (اختیاری)",
                    placeholder = "مثلاً: بازدید فردا ساعت ۱۶",
                    singleLine = false,
                    minLines = 3,
                    enabled = !isSubmitting,
                )
                Text(
                    text = "می‌توانید همزمان از واتساپ یا بله هم ارسال کنید",
                    style = AppTypography.labelSmall,
                    color = DfThemeColors.textMuted(),
                )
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
