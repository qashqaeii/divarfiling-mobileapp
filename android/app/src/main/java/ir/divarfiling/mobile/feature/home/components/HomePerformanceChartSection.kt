package ir.divarfiling.mobile.feature.home.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppColors
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.DivarFilingTheme
import ir.divarfiling.mobile.core.design.components.DfSectionTitle
import ir.divarfiling.mobile.core.design.components.dfReveal
import ir.divarfiling.mobile.core.design.components.rememberDfProgressPlay
import ir.divarfiling.mobile.core.design.components.rememberDfReveal
import ir.divarfiling.mobile.feature.home.DashboardStats
import kotlin.math.max

private data class DonutSlice(
    val label: String,
    val value: Int,
    val color: Color,
)

private data class PortfolioBar(
    val label: String,
    val value: Int,
    val color: Color,
)

@Composable
fun HomePerformanceChartSection(
    stats: DashboardStats,
    modifier: Modifier = Modifier,
) {
    val overdue = maxOf(stats.overdueFollowups, stats.overdueCount)
    val remainingClean = (stats.todayTasksRemaining - overdue).coerceAtLeast(0)
    val done = stats.todayTasksDone.coerceAtLeast(0)

    val slices = remember(done, remainingClean, overdue) {
        listOf(
            DonutSlice("انجام‌شده", done, AppColors.Green),
            DonutSlice("باقی‌مانده", remainingClean, AppColors.Purple),
            DonutSlice("معوق", overdue, AppColors.Amber),
        ).filter { it.value > 0 }
    }
    val totalTasks = slices.sumOf { it.value }.coerceAtLeast(0)
    val progressPercent = stats.dailyProgressPercent.coerceIn(0, 100)

    val bars = remember(stats.contacts, stats.properties, stats.deals, stats.activeReminders) {
        listOf(
            PortfolioBar("مخاطب", stats.contacts, AppColors.Purple),
            PortfolioBar("ملک", stats.properties, AppColors.Blue),
            PortfolioBar("معامله", stats.deals, AppColors.Green),
            PortfolioBar("یادآور", stats.activeReminders, AppColors.Amber),
        )
    }
    val maxBar = bars.maxOfOrNull { it.value }?.coerceAtLeast(1) ?: 1
    val reveal = rememberDfReveal(index = 0)
    val chartKey = remember(
        done,
        remainingClean,
        overdue,
        stats.contacts,
        stats.properties,
        stats.deals,
        stats.activeReminders,
    ) {
        "$done|$remainingClean|$overdue|${stats.contacts}|${stats.properties}|${stats.deals}|${stats.activeReminders}"
    }
    val play = rememberDfProgressPlay(key = chartKey)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = AppSpacing.screenHorizontal)
            .dfReveal(reveal),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
    ) {
        DfSectionTitle(title = "عملکرد امروز")
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = HomeChrome.shape,
            color = HomeChrome.surface(),
            border = HomeChrome.border(),
            shadowElevation = HomeChrome.elevation,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(AppSpacing.md),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.md),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier.size(104.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        PremiumDonutChart(
                            slices = slices,
                            trackColor = DfThemeColors.surfaceVariant(),
                            progress = play,
                            modifier = Modifier.size(104.dp),
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${DateUtils.toPersianDigits(((progressPercent * play).toInt()).toString())}٪",
                                style = AppTypography.sectionTitle,
                                fontWeight = FontWeight.Bold,
                                color = DfThemeColors.textPrimary(),
                                maxLines = 1,
                            )
                            Text(
                                text = "پیشرفت",
                                style = AppTypography.labelSmall,
                                color = DfThemeColors.textMuted(),
                                maxLines = 1,
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                    ) {
                        if (slices.isEmpty()) {
                            Text(
                                text = "هنوز کاری برای امروز ثبت نشده",
                                style = AppTypography.bodyDescription,
                                color = DfThemeColors.textSecondary(),
                            )
                        } else {
                            slices.forEach { slice ->
                                DonutLegendRow(
                                    label = slice.label,
                                    value = slice.value,
                                    color = slice.color,
                                    total = totalTasks,
                                    progress = play,
                                )
                            }
                        }
                    }
                }

                Spacer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(DfThemeColors.outlineSubtle()),
                )

                Text(
                    text = "پورتفوی",
                    style = AppTypography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = DfThemeColors.textSecondary(),
                )
                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                    bars.forEachIndexed { index, bar ->
                        val barPlay = (play - index * 0.08f).coerceIn(0f, 1f)
                        PortfolioBarRow(
                            label = bar.label,
                            value = bar.value,
                            color = bar.color,
                            fraction = (bar.value.toFloat() / maxBar.toFloat()) * barPlay,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PremiumDonutChart(
    slices: List<DonutSlice>,
    trackColor: Color,
    progress: Float,
    modifier: Modifier = Modifier,
) {
    val total = slices.sumOf { it.value }.toFloat().coerceAtLeast(1f)
    val play = progress.coerceIn(0f, 1f)
    Canvas(modifier = modifier) {
        val stroke = 12.dp.toPx()
        val diameter = size.minDimension - stroke
        val topLeft = Offset(
            (size.width - diameter) / 2f,
            (size.height - diameter) / 2f,
        )
        val arcSize = Size(diameter, diameter)
        drawArc(
            color = trackColor,
            startAngle = -90f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Round),
        )
        if (slices.isEmpty() || play <= 0f) return@Canvas
        var start = -90f
        slices.forEach { slice ->
            val sweep = (slice.value / total) * 360f * play
            drawArc(
                color = slice.color,
                startAngle = start,
                sweepAngle = max(sweep - 1.2f, 0.5f),
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
            start += sweep
        }
    }
}

@Composable
private fun DonutLegendRow(
    label: String,
    value: Int,
    color: Color,
    total: Int,
    progress: Float,
) {
    val shown = (value * progress).toInt().coerceAtMost(value)
    val percent = if (total > 0) ((value * 100f) / total).toInt() else 0
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(color, CircleShape),
        )
        Text(
            text = label,
            style = AppTypography.meta,
            color = DfThemeColors.textSecondary(),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = DateUtils.toPersianDigits(shown.toString()),
            style = AppTypography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = DfThemeColors.textPrimary(),
            maxLines = 1,
        )
        Text(
            text = "${DateUtils.toPersianDigits(percent.toString())}٪",
            style = AppTypography.meta,
            color = DfThemeColors.textMuted(),
            maxLines = 1,
            modifier = Modifier.width(34.dp),
        )
    }
}

@Composable
private fun PortfolioBarRow(
    label: String,
    value: Int,
    color: Color,
    fraction: Float,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = AppTypography.meta,
            fontWeight = FontWeight.Medium,
            color = DfThemeColors.textSecondary(),
            maxLines = 1,
            modifier = Modifier.width(52.dp),
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(7.dp)
                .background(DfThemeColors.surfaceVariant(), AppShapes.Chip),
        ) {
            if (value > 0 && fraction > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction.coerceIn(0.04f, 1f))
                        .height(7.dp)
                        .background(color, AppShapes.Chip),
                )
            }
        }
        Text(
            text = DateUtils.toPersianDigits(value.toString()),
            style = AppTypography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = DfThemeColors.textPrimary(),
            maxLines = 1,
            modifier = Modifier.width(36.dp),
        )
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun HomePerformanceChartSectionPreview() {
    DivarFilingTheme {
        HomePerformanceChartSection(
            stats = DashboardStats(
                todayTasksDone = 12,
                todayTasksRemaining = 8,
                todayTasksTotal = 20,
                dailyProgressPercent = 60,
                overdueFollowups = 2,
                contacts = 48,
                properties = 19,
                deals = 7,
                activeReminders = 4,
            ),
        )
    }
}
