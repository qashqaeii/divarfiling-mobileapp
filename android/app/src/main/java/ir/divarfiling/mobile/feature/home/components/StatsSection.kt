package ir.divarfiling.mobile.feature.home.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.DivarFilingTheme
import ir.divarfiling.mobile.core.design.components.DfAdaptiveKpiRow
import ir.divarfiling.mobile.core.design.components.DfShimmerBox
import ir.divarfiling.mobile.feature.home.DashboardStats

@Composable
fun StatsSection(
    stats: DashboardStats,
    isLoading: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = AppSpacing.screenHorizontal),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
    ) {
        if (isLoading) {
            DfShimmerBox(modifier = Modifier.fillMaxWidth().height(136.dp))
            DfAdaptiveKpiRow {
                repeat(3) {
                    DfShimmerBox(modifier = Modifier.weight(1f).height(96.dp))
                }
            }
        } else {
            val overdue = maxOf(stats.overdueFollowups, stats.overdueCount)
            val total = stats.todayTasksTotal.coerceAtLeast(0)
            val done = stats.todayTasksDone.coerceAtLeast(0)
            val remaining = stats.todayTasksRemaining.coerceAtLeast(0)
            val progress = if (total > 0) (done.toFloat() / total).coerceIn(0f, 1f) else 0f
            Surface(
                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 136.dp),
                shape = HomeChrome.shape,
                color = HomeChrome.surface(),
                border = HomeChrome.border(),
                shadowElevation = 0.dp,
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(AppSpacing.md),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = DfIcons.ListTodo,
                            contentDescription = null,
                            tint = DfThemeColors.primary(),
                            modifier = Modifier.size(22.dp),
                        )
                        Text(
                            text = "کارهای باقی‌مانده امروز",
                            style = AppTypography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = DfThemeColors.textPrimary(),
                            modifier = Modifier.weight(1f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = DateUtils.toPersianDigits(remaining.toString()),
                            style = AppTypography.statNumber.copy(fontSize = 30.sp, lineHeight = 36.sp),
                            color = DfThemeColors.textPrimary(),
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Text(
                        text = when {
                            overdue > 0 -> "${DateUtils.toPersianDigits(overdue.toString())} پیگیری معوق"
                            total > 0 -> "${DateUtils.toPersianDigits(done.toString())} از ${DateUtils.toPersianDigits(total.toString())} کار انجام‌شده"
                            else -> "هنوز کاری برای امروز ثبت نشده",
                        },
                        style = AppTypography.meta,
                        color = if (overdue > 0) DfThemeColors.warning() else DfThemeColors.textSecondary(),
                    )
                    if (total > 0) {
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth().height(6.dp),
                            color = DfThemeColors.primary(),
                            trackColor = DfThemeColors.surfaceVariant(),
                            drawStopIndicator = {},
                            gapSize = 0.dp,
                        )
                        Text(
                            text = "${DateUtils.toPersianDigits((progress * 100).toInt().toString())}٪ پیشرفت امروز",
                            style = AppTypography.labelSmall,
                            color = DfThemeColors.textSecondary(),
                        )
                    }
                }
            }
            DfAdaptiveKpiRow {
                CompactKpi("انجام‌شده", done, if (total > 0) "از ${DateUtils.toPersianDigits(total.toString())}" else "امروز",
                    DfIcons.CircleCheck, DfThemeColors.success(), Modifier.weight(1f))
                CompactKpi("یادآور", stats.activeReminders, if (overdue > 0) "${DateUtils.toPersianDigits(overdue.toString())} معوق" else "فعال",
                    DfIcons.Bell, if (overdue > 0) DfThemeColors.warning() else DfThemeColors.primary(), Modifier.weight(1f))
                CompactKpi("مخاطب", stats.contacts, if (stats.contactsDelta > 0) "+${DateUtils.toPersianDigits(stats.contactsDelta.toString())} جدید" else "دفترچه",
                    DfIcons.Users, DfThemeColors.primary(), Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun CompactKpi(
    label: String,
    value: Int,
    caption: String,
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.defaultMinSize(minHeight = 96.dp),
        shape = HomeChrome.shapeSmall,
        color = HomeChrome.surface(),
        border = HomeChrome.border(),
        shadowElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = AppSpacing.xs, vertical = AppSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.xxs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
                Text(label, style = AppTypography.labelSmall, color = DfThemeColors.textSecondary(),
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Text(
                text = DateUtils.toPersianDigits(value.coerceAtLeast(0).toString()),
                style = AppTypography.statNumber.copy(fontSize = 23.sp, lineHeight = 28.sp),
                fontWeight = FontWeight.Bold,
                color = DfThemeColors.textPrimary(),
                maxLines = 1,
            )
            Text(caption, style = AppTypography.labelSmall, color = tint,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Preview(showBackground = true, widthDp = 360)
@Preview(showBackground = true, widthDp = 320, fontScale = 1.3f)
@Preview(showBackground = true, widthDp = 390, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun StatsSectionPreview() {
    DivarFilingTheme {
        StatsSection(
            stats = DashboardStats(todayTasksDone = 12, todayTasksRemaining = 4,
                todayTasksTotal = 16, activeReminders = 11, contacts = 80,
                contactsDelta = 3, overdueFollowups = 4),
            isLoading = false,
        )
    }
}
