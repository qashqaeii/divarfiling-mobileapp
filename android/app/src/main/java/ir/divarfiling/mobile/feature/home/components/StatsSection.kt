package ir.divarfiling.mobile.feature.home.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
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
import ir.divarfiling.mobile.core.design.DfAnimation
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.DivarFilingTheme
import ir.divarfiling.mobile.core.design.components.DfShimmerBox
import ir.divarfiling.mobile.core.design.components.dfReveal
import ir.divarfiling.mobile.core.design.components.rememberDfReveal
import ir.divarfiling.mobile.feature.home.DashboardStats
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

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
            KpiLoadingPlaceholders()
            return
        }

        val progress = stats.dailyProgressPercent.coerceIn(0, 100)
        val overdue = maxOf(stats.overdueFollowups, stats.overdueCount)
        val remaining = stats.todayTasksRemaining
        val heroMeta = when {
            overdue > 0 ->
                "${DateUtils.toPersianDigits(overdue.toString())} پیگیری معوق"
            stats.todayTasksTotal > 0 ->
                "${DateUtils.toPersianDigits(stats.todayTasksDone.toString())} از ${DateUtils.toPersianDigits(stats.todayTasksTotal.toString())} انجام شده"
            else -> "برنامه کاری امروز"
        }

        HomeKpiHeroCard(
            label = "باقی‌مانده امروز",
            value = remaining,
            meta = heroMeta,
            progress = progress,
            showProgress = stats.todayTasksTotal > 0 || progress > 0,
            entranceIndex = 0,
            modifier = Modifier.fillMaxWidth(),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.cardGap),
        ) {
            HomeKpiMiniCard(
                label = "انجام‌شده",
                value = stats.todayTasksDone,
                caption = if (stats.tasksDoneDelta != 0) {
                    val sign = if (stats.tasksDoneDelta > 0) "+" else ""
                    "$sign${DateUtils.toPersianDigits(stats.tasksDoneDelta.toString())}"
                } else {
                    "امروز"
                },
                icon = DfIcons.CircleCheck,
                iconTint = DfThemeColors.success(),
                entranceIndex = 1,
                modifier = Modifier.weight(1f),
            )
            HomeKpiMiniCard(
                label = "یادآور",
                value = stats.activeReminders,
                caption = if (overdue > 0) {
                    "${DateUtils.toPersianDigits(overdue.toString())} معوق"
                } else {
                    "فعال"
                },
                icon = DfIcons.Bell,
                iconTint = if (overdue > 0) DfThemeColors.warning() else DfThemeColors.info(),
                highlighted = overdue > 0,
                entranceIndex = 2,
                modifier = Modifier.weight(1f),
            )
            HomeKpiMiniCard(
                label = "مخاطب",
                value = stats.contacts,
                caption = "دفترچه",
                icon = DfIcons.Users,
                iconTint = DfThemeColors.primary(),
                entranceIndex = 3,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun KpiLoadingPlaceholders() {
    val alphas = remember { List(4) { Animatable(0f) } }
    LaunchedEffect(Unit) {
        alphas.forEachIndexed { index, anim ->
            launch {
                delay(index * DfAnimation.Stagger.toLong())
                anim.animateTo(1f, DfAnimation.tweenMedium)
            }
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.cardGap)) {
        DfShimmerBox(
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp)
                .graphicsLayer { alpha = alphas[0].value },
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.cardGap),
        ) {
            repeat(3) { index ->
                DfShimmerBox(
                    modifier = Modifier
                        .weight(1f)
                        .height(108.dp)
                        .graphicsLayer { alpha = alphas[index + 1].value },
                )
            }
        }
    }
}

@Composable
private fun rememberKpiCount(target: Int, play: Boolean): Int {
    val anim = remember { Animatable(0f) }
    var hasEntered by remember { mutableStateOf(false) }
    LaunchedEffect(play, target) {
        if (!play) {
            anim.snapTo(0f)
            return@LaunchedEffect
        }
        if (!hasEntered) {
            anim.snapTo(0f)
            anim.animateTo(target.toFloat(), DfAnimation.tweenCount)
            hasEntered = true
        } else {
            anim.animateTo(target.toFloat(), DfAnimation.tweenMedium)
        }
    }
    return anim.value.toInt()
}

@Composable
private fun rememberKpiProgress(targetPercent: Int, play: Boolean): Float {
    val anim = remember { Animatable(0f) }
    var hasEntered by remember { mutableStateOf(false) }
    val target = (targetPercent.coerceIn(0, 100)) / 100f
    LaunchedEffect(play, target) {
        if (!play) {
            anim.snapTo(0f)
            return@LaunchedEffect
        }
        if (!hasEntered) {
            anim.snapTo(0f)
            anim.animateTo(
                targetValue = target,
                animationSpec = tween(
                    durationMillis = DfAnimation.Slow + 120,
                    delayMillis = 90,
                    easing = FastOutSlowInEasing,
                ),
            )
            hasEntered = true
        } else {
            anim.animateTo(target, DfAnimation.tweenMedium)
        }
    }
    return anim.value
}

@Composable
private fun HomeKpiHeroCard(
    label: String,
    value: Int,
    meta: String,
    progress: Int,
    showProgress: Boolean,
    entranceIndex: Int,
    modifier: Modifier = Modifier,
) {
    val entrance = rememberDfReveal(index = entranceIndex)
    val displayValue = rememberKpiCount(value, entrance.started)
    val animatedProgress = rememberKpiProgress(progress, entrance.started && showProgress)
    val displayProgress = (animatedProgress * 100f).toInt().coerceIn(0, 100)
    val gradient = Brush.linearGradient(
        listOf(
            AppColors.PurpleGradientStart,
            AppColors.Purple,
            AppColors.PurpleDark,
        ),
    )
    Surface(
        modifier = modifier
            .defaultMinSize(minHeight = 148.dp)
            .dfReveal(entrance),
        shape = AppShapes.Hero,
        shadowElevation = AppElevations.raised,
        color = Color.Transparent,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(gradient, AppShapes.Hero),
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 8.dp, end = 8.dp)
                    .size(96.dp)
                    .background(Color.White.copy(alpha = 0.10f), CircleShape),
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 18.dp, bottom = 18.dp)
                    .size(48.dp)
                    .background(Color.White.copy(alpha = 0.08f), CircleShape),
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(AppSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = label,
                        style = AppTypography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White.copy(alpha = 0.9f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Surface(
                        shape = AppShapes.Chip,
                        color = Color.White.copy(alpha = 0.16f),
                    ) {
                        Text(
                            text = "امروز",
                            style = AppTypography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }
                Text(
                    text = DateUtils.toPersianDigits(displayValue.toString()),
                    style = AppTypography.statNumber,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = meta,
                    style = AppTypography.bodyDescription,
                    color = Color.White.copy(alpha = 0.86f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (showProgress) {
                    Column(
                        modifier = Modifier.padding(top = AppSpacing.xs),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.xxs),
                    ) {
                        LinearProgressIndicator(
                            progress = { animatedProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp),
                            color = Color.White,
                            trackColor = Color.White.copy(alpha = 0.22f),
                            drawStopIndicator = {},
                            gapSize = 0.dp,
                        )
                        Text(
                            text = "${DateUtils.toPersianDigits(displayProgress.toString())}٪ پیشرفت روزانه",
                            style = AppTypography.labelSmall,
                            color = Color.White.copy(alpha = 0.8f),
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
    value: Int,
    caption: String,
    icon: ImageVector,
    iconTint: Color,
    entranceIndex: Int,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
) {
    val entrance = rememberDfReveal(index = entranceIndex)
    val displayValue = rememberKpiCount(value, entrance.started)
    Surface(
        modifier = modifier
            .defaultMinSize(minHeight = 112.dp)
            .dfReveal(entrance),
        shape = AppShapes.StatCard,
        color = DfThemeColors.surface(),
        border = BorderStroke(
            1.dp,
            if (highlighted) {
                DfThemeColors.warning().copy(alpha = 0.38f)
            } else {
                DfThemeColors.outlineSubtle()
            },
        ),
        shadowElevation = AppElevations.subtle,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(22.dp),
                )
                Text(
                    text = caption,
                    style = AppTypography.labelSmall,
                    fontWeight = FontWeight.Medium,
                    color = if (highlighted) DfThemeColors.warning() else DfThemeColors.textMuted(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = DateUtils.toPersianDigits(displayValue.toString()),
                style = AppTypography.statNumber,
                fontWeight = FontWeight.Bold,
                color = DfThemeColors.textPrimary(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = label,
                style = AppTypography.meta,
                fontWeight = FontWeight.Medium,
                color = DfThemeColors.textSecondary(),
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
