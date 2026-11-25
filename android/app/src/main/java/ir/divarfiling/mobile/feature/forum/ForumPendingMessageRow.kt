package ir.divarfiling.mobile.feature.forum

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import ir.divarfiling.mobile.core.design.components.DfMaterialTextButton as TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors

/** Temporary send state; server remains the authority for real message IDs. */
@Composable
internal fun ForumPendingMessageRow(
    pending: PendingSend,
    onRetry: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = AppSpacing.xs),
        horizontalArrangement = Arrangement.Start,
    ) {
        Surface(
            shape = AppShapes.Card,
            color = DfThemeColors.primaryContainer().copy(alpha = 0.5f),
            border = BorderStroke(
                1.dp,
                if (pending.failed) DfThemeColors.error().copy(alpha = 0.25f)
                else DfThemeColors.primary().copy(alpha = 0.12f),
            ),
            modifier = Modifier.fillMaxWidth(0.84f),
        ) {
            Column(
                modifier = Modifier.padding(AppSpacing.md),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            ) {
                Text(
                    pending.body,
                    style = AppTypography.body,
                    color = DfThemeColors.textPrimary(),
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                ) {
                    if (pending.failed) {
                        Icon(
                            DfIcons.CircleAlert,
                            contentDescription = null,
                            tint = DfThemeColors.error(),
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            "ارسال نشد",
                            style = AppTypography.labelSmall,
                            color = DfThemeColors.error(),
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(onClick = onRetry) { Text("تلاش مجدد") }
                        TextButton(onClick = onCancel) { Text("لغو") }
                    } else {
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            color = DfThemeColors.primary(),
                            strokeWidth = 2.dp,
                        )
                        Text(
                            "در حال ارسال…",
                            style = AppTypography.labelSmall,
                            color = DfThemeColors.textSecondary(),
                        )
                    }
                }
            }
        }
    }
}
