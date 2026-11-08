package ir.divarfiling.mobile.feature.home.components

import androidx.compose.foundation.BorderStroke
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
import ir.divarfiling.mobile.core.design.AppElevations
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

/**
 * نمودار عملکرد میزکار از داده واقعی داشبورد:
 * - دونات وضعیت کارهای امروز (انجام‌شده / باقی‌مانده / معوق)
 * - میله‌های پورتفوی CRM (مخاطب / ملک / معامله / یادآور)
 */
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
            DonutSlice("انجام‌شده", done, Color(0xFF10B981)),
            DonutSlice("باقی‌مانده", remainingClean, Color(0xFF5B4FCF)),
            DonutSlice("معوق", overdue, Color(0xFFF59E0B)),
        ).filter { it.value > 0 }
    }
    val totalTasks = slices.sumOf { it.value }.coerceAtLeast(0)
    val progressPercent = stats.dailyProgressPercent.coerceIn(0, 100)

    val bars = remember(stats.contacts, stats.properties, stats.deals, stats.activeReminders) {
        listOf(
            PortfolioBar("مخاطب", stats.contacts, Color(0xFF5B4FCF)),
            PortfolioBar("ملک", stats.properties, Color(0xFF2563EB)),
            PortfolioBar("معامله", stats.deals, Color(0xFF10B981)),
            PortfolioBar("یادآور", stats.activeReminders, Color(0xFFF59E0B)),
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
            shape = AppShapes.Card,
            color = DfThemeColors.surface(),
            border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
            shadowElevation = AppElevations.card,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(AppSpacing.md),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.md),
            ) {
                Text(
                    text = "ترکیب کارهای امروز",
                    style = AppTypography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = DfThemeColors.textSecondary(),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.md),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier.size(132.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        PremiumDonutChart(
                            slices = slices,
                            trackColor = DfThemeColors.surfaceVariant(),
                            progress = play,
                            modifier = Modifier.size(132.dp),
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${DateUtils.toPersianDigits(((progressPercent * play).toInt()).toString())}٪",
                                style = AppTypography.statNumber,
                                fontWeight = FontWeight.Bold,
                                color = DfThemeColors.textPrimary(),
                                maxLines = 1,
                            )
                            Text(
                                text = "پیشرفت",
                                style = AppTypography.meta,
                                color = DfThemeColors.textMuted(),
                                maxLines = 1,
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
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
                    text = "پورتفوی شما",
                    style = AppTypography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = DfThemeColors.textSecondary(),
                )
                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                    bars.forEach { bar ->
                        PortfolioBarRow(
                            label = bar.label,
                            value = bar.value,
                            color = bar.color,
                            fraction = (bar.value.toFloat() / maxBar.toFloat()) * play,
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
        val stroke = 18.dp.toPx()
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
) {
    val percent = if (total > 0) ((value * 100f) / total).toInt() else 0
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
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
            text = DateUtils.toPersianDigits(value.toString()),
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
            modifier = Modifier.width(36.dp),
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
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = AppTypography.meta,
                fontWeight = FontWeight.Medium,
                color = DfThemeColors.textSecondary(),
                maxLines = 1,
            )
            Text(
                text = DateUtils.toPersianDigits(value.toString()),
                style = AppTypography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = DfThemeColors.textPrimary(),
                maxLines = 1,
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .background(DfThemeColors.surfaceVariant(), AppShapes.Chip),
        ) {
            if (value > 0) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction.coerceIn(0.04f, 1f))
                        .height(8.dp)
                        .background(color, AppShapes.Chip),
                )
            }
        }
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
