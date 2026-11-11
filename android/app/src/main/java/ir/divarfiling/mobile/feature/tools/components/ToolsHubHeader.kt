package ir.divarfiling.mobile.feature.tools.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.DivarFilingTheme

/** Quiet-luxury responsive tools header: title is never squeezed by avatar/badges. */
@Composable
fun ToolsHubHeader(
    userName: String,
    notificationCount: Int,
    onNotificationsClick: () -> Unit,
    onMenuClick: () -> Unit,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
) {
    Surface(
        modifier = modifier.fillMaxWidth().padding(horizontal = AppSpacing.screenHorizontal),
        shape = AppShapes.Hero,
        color = DfThemeColors.surface().copy(alpha = 0.96f),
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
        shadowElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(AppSpacing.md),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = AppShapes.IconContainer,
                    color = DfThemeColors.primaryContainer(),
                ) {
                    Box(modifier = Modifier.size(44.dp), contentAlignment = Alignment.Center) {
                        Icon(
                            DfIcons.Calculator,
                            contentDescription = null,
                            tint = DfThemeColors.primary(),
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        "ابزارهای هوشمند",
                        style = AppTypography.pageTitle,
                        fontWeight = FontWeight.Bold,
                        color = DfThemeColors.textPrimary(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        "محاسبه، مذاکره و تحلیل بازار ملک",
                        style = AppTypography.labelSmall,
                        color = DfThemeColors.textSecondary(),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                onBack?.let { back ->
                    IconButton(onClick = back, modifier = Modifier.size(44.dp)) {
                        Icon(
                            DfIcons.ArrowRight,
                            contentDescription = "بازگشت",
                            tint = DfThemeColors.textPrimary(),
                        )
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "جعبه ابزار مشاور",
                    style = AppTypography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = DfThemeColors.primary(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    IconButton(
                        onClick = onNotificationsClick,
                        modifier = Modifier.size(44.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                DfIcons.Bell, contentDescription = "اعلان‌ها",
                                tint = DfThemeColors.textSecondary(),
                                modifier = Modifier.size(20.dp),
                            )
                            if (notificationCount > 0) {
                                Text(
                                    DateUtils.toPersianDigits(notificationCount.coerceAtMost(99).toString()),
                                    style = AppTypography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = DfThemeColors.primary(),
                                )
                            }
                        }
                    }
                    IconButton(onClick = onMenuClick, modifier = Modifier.size(44.dp)) {
                        Icon(
                            DfIcons.MoreVertical,
                            contentDescription = "تنظیمات",
                            tint = DfThemeColors.textSecondary(),
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360)
@Preview(showBackground = true, widthDp = 412)
@Composable
private fun ToolsHubHeaderPreview() {
    DivarFilingTheme {
        ToolsHubHeader("مشاور املاک", 9, {}, {}, onBack = {})
    }
}
