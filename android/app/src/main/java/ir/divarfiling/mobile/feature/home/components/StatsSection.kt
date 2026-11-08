package ir.divarfiling.mobile.feature.home.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppColors
import ir.divarfiling.mobile.core.design.AppElevations
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.DivarFilingTheme
import ir.divarfiling.mobile.core.design.components.DfShimmerBox
import ir.divarfiling.mobile.feature.home.DashboardStats

@Composable
fun StatsSection(
    stats: DashboardStats,
    isLoading: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = AppSpacing.screenHorizontal),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.cardGap),
    ) {
        if (isLoading) {
            DfShimmerBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.cardGap),
            ) {
                repeat(3) {
                    DfShimmerBox(
                        modifier = Modifier
                            .weight(1f)
                            .height(84.dp),
                    )
                }
            }
            return
        }

        val progress = stats.dailyProgressPercent.coerceIn(0, 100)
        val overdue = maxOf(stats.overdueFollowups, stats.overdueCount)
        val remaining = stats.todayTasksRemaining
        val heroMeta = when {
            overdue > 0 ->
                "${DateUtils.toPersianDigits(overdue.toString())} پیگیری معوق — امروز را از اینجا شروع کنید"
            stats.todayTasksTotal > 0 ->
                "${DateUtils.toPersianDigits(stats.todayTasksDone.toString())} از ${DateUtils.toPersianDigits(stats.todayTasksTotal.toString())} کار انجام شده"
            else -> "برنامه کاری امروز شما"
        }

        HomeKpiHeroCard(
            label = "کارهای باقی‌مانده امروز",
            value = DateUtils.toPersianDigits(remaining.toString()),
            meta = heroMeta,
            progress = progress,
            showProgress = stats.todayTasksTotal > 0 || progress > 0,
            modifier = Modifier.fillMaxWidth(),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.cardGap),
        ) {
            HomeKpiMiniCard(
                label = "انجام‌شده",
                value = DateUtils.toPersianDigits(stats.todayTasksDone.toString()),
                icon = DfIcons.Check,
                iconTint = DfThemeColors.success(),
                iconBackground = DfThemeColors.successContainer(),
                modifier = Modifier.weight(1f),
            )
            HomeKpiMiniCard(
                label = "یادآور",
                value = DateUtils.toPersianDigits(stats.activeReminders.toString()),
                icon = DfIcons.Bell,
                iconTint = if (overdue > 0) DfThemeColors.warning() else DfThemeColors.info(),
                iconBackground = if (overdue > 0) {
                    DfThemeColors.warningContainer()
                } else {
                    DfThemeColors.infoContainer()
                },
                highlighted = overdue > 0,
                modifier = Modifier.weight(1f),
            )
            HomeKpiMiniCard(
                label = "مخاطب",
                value = DateUtils.toPersianDigits(stats.contacts.toString()),
                icon = DfIcons.Users,
                iconTint = DfThemeColors.primary(),
                iconBackground = DfThemeColors.primaryContainer(),
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun HomeKpiHeroCard(
    label: String,
    value: String,
    meta: String,
    progress: Int,
    showProgress: Boolean,
    modifier: Modifier = Modifier,
) {
    val gradient = Brush.linearGradient(
        listOf(
            AppColors.PurpleGradientStart,
            AppColors.Purple,
            AppColors.PurpleDark,
        ),
    )
    Surface(
        modifier = modifier.defaultMinSize(minHeight = 128.dp),
        shape = AppShapes.Hero,
        shadowElevation = AppElevations.raised,
        color = Color.Transparent,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(gradient, AppShapes.Hero)
                .padding(AppSpacing.lg),
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(88.dp)
                    .background(Color.White.copy(alpha = 0.10f), CircleShape),
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(bottom = 4.dp)
                    .size(40.dp)
                    .background(Color.White.copy(alpha = 0.08f), CircleShape),
            )
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            ) {
                Text(
                    text = label,
                    style = AppTypography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White.copy(alpha = 0.9f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = value,
                    style = AppTypography.statNumber,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = meta,
                    style = AppTypography.bodyDescription,
                    color = Color.White.copy(alpha = 0.84f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (showProgress) {
                    Column(
                        modifier = Modifier.padding(top = AppSpacing.xxs),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.xxs),
                    ) {
                        LinearProgressIndicator(
                            progress = { progress / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp),
                            color = Color.White,
                            trackColor = Color.White.copy(alpha = 0.22f),
                            drawStopIndicator = {},
                            gapSize = 0.dp,
                        )
                        Text(
                            text = "${DateUtils.toPersianDigits(progress.toString())}٪ پیشرفت روزانه",
                            style = AppTypography.labelSmall,
                            color = Color.White.copy(alpha = 0.78f),
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeKpiMiniCard(
    label: String,
    value: String,
    icon: ImageVector,
    iconTint: Color,
    iconBackground: Color,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
) {
    Surface(
        modifier = modifier.defaultMinSize(minHeight = 88.dp),
        shape = AppShapes.StatCard,
        color = DfThemeColors.surface(),
        border = BorderStroke(
            1.dp,
            if (highlighted) {
                DfThemeColors.warning().copy(alpha = 0.35f)
            } else {
                DfThemeColors.outlineSubtle()
            },
        ),
        shadowElevation = AppElevations.subtle,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.sm, vertical = AppSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .background(iconBackground, AppShapes.IconContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(15.dp),
                )
            }
            Text(
                text = value,
                style = AppTypography.cardTitle,
                fontWeight = FontWeight.Bold,
                color = DfThemeColors.textPrimary(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = label,
                style = AppTypography.meta,
                color = DfThemeColors.textMuted(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun StatsSectionPreview() {
    DivarFilingTheme {
        StatsSection(
            stats = DashboardStats(
                todayTasksDone = 12,
                todayTasksRemaining = 8,
                todayTasksTotal = 20,
                dailyProgressPercent = 60,
                tasksDoneDelta = 3,
                activeReminders = 4,
                contacts = 48,
                overdueFollowups = 2,
            ),
            isLoading = false,
        )
    }
}
