package ir.divarfiling.mobile.feature.postcall.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.DfIcons
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfCard
import ir.divarfiling.mobile.core.design.components.DfPrimaryButton
import ir.divarfiling.mobile.core.design.components.DfSecondaryButton

@Composable
fun PostCallOnboardingCard(
    onEnable: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    DfCard(modifier = modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                Icon(DfIcons.Phone, contentDescription = null, tint = DfThemeColors.textSecondary(), modifier = Modifier.size(22.dp))
                Text(
                "دستیار پس از تماس",
                style = AppTypography.cardTitle,
                fontWeight = FontWeight.SemiBold,
                color = DfThemeColors.textPrimary(),
                )
            }
            Text(
                "بعد از تماس، مخاطب را شناسایی کن و یادداشت یا پیگیری بعدی را همان‌جا ثبت کن؛ شماره‌های جدید را هم سریع ذخیره کن.",
                style = AppTypography.bodyDescription,
                color = DfThemeColors.textSecondary(),
                lineHeight = AppTypography.bodyDescription.lineHeight,
            )
            Text(
                "بدون ضبط مکالمه · فقط ثبت نتیجه و پیگیری",
                style = AppTypography.labelSmall,
                color = DfThemeColors.textMuted(),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            ) {
                DfPrimaryButton(
                    text = "فعال‌سازی",
                    onClick = onEnable,
                    modifier = Modifier.weight(1f),
                )
                DfSecondaryButton(
                    text = "فعلاً نه",
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
