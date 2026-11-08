package ir.divarfiling.mobile.feature.home.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.divarfiling.mobile.core.design.AppColors
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfAnimation
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.DivarFilingTheme
import ir.divarfiling.mobile.core.design.components.DfDecorIcons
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
                "${DateUtils.toPersianDigits(stats.todayTasksDone.toString())} از ${DateUtils.toPersianDigits(stats.todayTasksTotal.toString())} انجام‌شده"
            else -> "برنامه کاری امروز"
        }

        HomeKpiHeroCard(
            remaining = remaining,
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
                trend = formatTrendCaption(stats.tasksDoneDelta) ?: "امروز",
                icon = DfIcons.CircleCheck,
                iconTint = DfThemeColors.success(),
                entranceIndex = 1,
                modifier = Modifier.weight(1f),
            )
            HomeKpiMiniCard(
                label = "یادآور",
                value = stats.activeReminders,
                trend = if (overdue > 0) {
                    "${DateUtils.toPersianDigits(overdue.toString())} معوق"
                } else {
                    "فعال"
                },
                icon = DfIcons.Bell,
                iconTint = if (overdue > 0) DfThemeColors.warning() else AppColors.Amber,
                trendPositive = false,
                highlighted = overdue > 0,
                entranceIndex = 2,
                modifier = Modifier.weight(1f),
            )
            HomeKpiMiniCard(
                label = "مخاطب",
                value = stats.contacts,
                trend = formatTrendCaption(stats.contactsDelta) ?: "دفترچه",
                icon = DfIcons.Users,
                iconTint = DfThemeColors.primary(),
                entranceIndex = 3,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

private fun formatTrendCaption(delta: Int): String? {
    if (delta == 0) return null
    val sign = if (delta > 0) "+" else ""
    return "$sign${DateUtils.toPersianDigits(delta.toString())}٪"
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
                .height(152.dp)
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
    remaining: Int,
    meta: String,
    progress: Int,
    showProgress: Boolean,
    entranceIndex: Int,
    modifier: Modifier = Modifier,
) {
    val entrance = rememberDfReveal(index = entranceIndex)
    val displayRemaining = rememberKpiCount(remaining, entrance.started)
    val animatedProgress = rememberKpiProgress(progress, entrance.started && showProgress)
    val displayProgress = (animatedProgress * 100f).toInt().coerceIn(0, 100)
    val gradient = Brush.linearGradient(
        colors = listOf(
            Color(0xFF6B5CE7),
            Color(0xFF4F3FC4),
            Color(0xFF2E1F7A),
        ),
    )
    Surface(
        modifier = modifier
            .heightIn(min = 148.dp)
            .dfReveal(entrance),
        shape = HomeChrome.shape,
        shadowElevation = HomeChrome.elevationRaised,
        color = Color.Transparent,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(gradient, HomeChrome.shape)
                .clip(HomeChrome.shape)
                .padding(start = 14.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 124.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                // RTL: first child → راست (متن)، second → چپ (خانه) — مطابق نمونه
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "باقی‌مانده امروز",
                            style = AppTypography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White.copy(alpha = 0.92f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        Icon(
                            imageVector = DfIcons.BarChart,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.88f),
                            modifier = Modifier.size(16.dp),
                        )
                    }
                    Text(
                        text = DateUtils.toPersianDigits(displayRemaining.toString()),
                        style = AppTypography.statNumber.copy(fontSize = 36.sp, lineHeight = 40.sp),
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                    )
                    Text(
                        text = meta,
                        style = AppTypography.meta,
                        color = Color.White.copy(alpha = 0.78f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (showProgress) {
                        Spacer(modifier = Modifier.height(2.dp))
                        LinearProgressIndicator(
                            progress = { animatedProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(100.dp)),
                            color = Color(0xFFB8A9FF),
                            trackColor = Color.White.copy(alpha = 0.18f),
                            drawStopIndicator = {},
                            gapSize = 0.dp,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = DfIcons.TrendingUp,
                                contentDescription = null,
                                tint = Color(0xFFC4B5FD),
                                modifier = Modifier.size(13.dp),
                            )
                            Text(
                                text = "${DateUtils.toPersianDigits(displayProgress.toString())}٪ پیشرفت روزانه",
                                style = AppTypography.labelSmall,
                                fontWeight = FontWeight.Medium,
                                color = Color.White.copy(alpha = 0.86f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                KpiHouseVisual(
                    modifier = Modifier
                        .width(132.dp)
                        .height(128.dp),
                )
            }
        }
    }
}

@Composable
private fun KpiHouseVisual(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 8.dp)
                .size(96.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xAAB8A9FF),
                            Color(0x558B5CF6),
                            Color.Transparent,
                        ),
                    ),
                    shape = CircleShape,
                ),
        )
        Image(
            painter = painterResource(DfDecorIcons.KpiHouse),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 12.dp, bottom = 0.dp)
                // Black-key webp: Screen composite removes the black plate on the purple card.
                .drawWithCache {
                    val layerPaint = Paint().apply { blendMode = BlendMode.Screen }
                    onDrawWithContent {
                        drawIntoCanvas { canvas ->
                            val bounds = Rect(Offset.Zero, size)
                            canvas.saveLayer(bounds, layerPaint)
                            drawContent()
                            canvas.restore()
                        }
                    }
                },
        )
        Surface(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 2.dp, end = 2.dp),
            shape = RoundedCornerShape(100.dp),
            color = Color.White.copy(alpha = 0.16f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
            shadowElevation = 0.dp,
        ) {
            Text(
                text = "امروز",
                style = AppTypography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
        }
    }
}

@Composable
private fun HomeKpiMiniCard(
    label: String,
    value: Int,
    trend: String,
    icon: ImageVector,
    iconTint: Color,
    entranceIndex: Int,
    modifier: Modifier = Modifier,
    trendPositive: Boolean = true,
    highlighted: Boolean = false,
) {
    val entrance = rememberDfReveal(index = entranceIndex)
    val displayValue = rememberKpiCount(value, entrance.started)
    val trendLooksPositive = trendPositive && trend.startsWith("+")
    Surface(
        modifier = modifier
            .defaultMinSize(minHeight = 104.dp)
            .dfReveal(entrance),
        shape = HomeChrome.shapeSmall,
        color = HomeChrome.surface(),
        border = if (highlighted) {
            BorderStroke(1.dp, DfThemeColors.warning().copy(alpha = 0.28f))
        } else {
            HomeChrome.border()
        },
        shadowElevation = HomeChrome.elevation,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.sm, vertical = AppSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = label,
                style = AppTypography.meta,
                fontWeight = FontWeight.Medium,
                color = DfThemeColors.textSecondary(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = DateUtils.toPersianDigits(displayValue.toString()),
                style = AppTypography.statNumber,
                fontWeight = FontWeight.Bold,
                color = DfThemeColors.textPrimary(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Surface(
                shape = RoundedCornerShape(100.dp),
                color = when {
                    highlighted -> DfThemeColors.warning().copy(alpha = 0.12f)
                    trendLooksPositive -> DfThemeColors.success().copy(alpha = 0.12f)
                    else -> DfThemeColors.surfaceVariant()
                },
            ) {
                Text(
                    text = trend,
                    style = AppTypography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = when {
                        highlighted -> DfThemeColors.warning()
                        trendLooksPositive -> DfThemeColors.success()
                        else -> DfThemeColors.textMuted()
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun StatsSectionPreview() {
    DivarFilingTheme {
        StatsSection(
            stats = DashboardStats(
                todayTasksDone = 52,
                todayTasksRemaining = 4,
                todayTasksTotal = 16,
                dailyProgressPercent = 75,
                tasksDoneDelta = 18,
                activeReminders = 11,
                contacts = 80,
                contactsDelta = 12,
                overdueFollowups = 4,
            ),
            isLoading = false,
        )
    }
}
