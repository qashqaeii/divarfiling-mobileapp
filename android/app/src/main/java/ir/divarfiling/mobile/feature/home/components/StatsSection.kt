package ir.divarfiling.mobile.feature.home.components

import ir.divarfiling.mobile.core.design.components.LocalDfMotionAllowed

import androidx.compose.runtime.saveable.rememberSaveable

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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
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
import ir.divarfiling.mobile.core.design.components.DfAdaptiveKpiRow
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
            completed = stats.todayTasksDone,
            total = stats.todayTasksTotal,
            showProgress = stats.todayTasksTotal > 0,
            entranceIndex = 0,
            modifier = Modifier.fillMaxWidth(),
        )

        DfAdaptiveKpiRow {
            HomeKpiMiniCard(
                label = "انجام‌شده",
                value = stats.todayTasksDone,
                caption = if (stats.todayTasksTotal > 0) {
                    "از ${DateUtils.toPersianDigits(stats.todayTasksTotal.toString())}"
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
                iconTint = if (overdue > 0) DfThemeColors.warning() else AppColors.Amber,
                captionEmphasized = overdue > 0,
                entranceIndex = 2,
                modifier = Modifier.weight(1f),
            )
            HomeKpiMiniCard(
                label = "مخاطب",
                value = stats.contacts,
                caption = if (stats.contactsDelta > 0) {
                    "+${DateUtils.toPersianDigits(stats.contactsDelta.toString())} جدید"
                } else {
                    "دفترچه"
                },
                icon = DfIcons.Users,
                iconTint = DfThemeColors.primary(),
                captionPositive = stats.contactsDelta > 0,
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
        DfAdaptiveKpiRow {
            repeat(3) { index ->
                DfShimmerBox(
                    modifier = Modifier
                        .weight(1f)
                        .height(86.dp)
                        .graphicsLayer { alpha = alphas[index + 1].value },
                )
            }
        }
    }
}

@Composable
private fun rememberKpiCount(target: Int, play: Boolean): Int {
    val allowed = LocalDfMotionAllowed.current
    var hasEntered by rememberSaveable { mutableStateOf(false) }
    val anim = remember { Animatable(if (hasEntered || !allowed) target.toFloat() else 0f) }
    LaunchedEffect(play, target, allowed) {
        when {
            !allowed -> {
                hasEntered = true
                anim.snapTo(target.toFloat())
            }
            !play -> anim.snapTo(if (hasEntered) target.toFloat() else 0f)
            !hasEntered -> {
                hasEntered = true
                anim.animateTo(target.toFloat(), tween(420, easing = FastOutSlowInEasing))
            }
            else -> anim.animateTo(target.toFloat(), DfAnimation.tweenFast)
        }
    }
    return if (allowed) anim.value.toInt() else target
}

@Composable
private fun rememberKpiProgress(targetPercent: Int, play: Boolean): Float {
    val allowed = LocalDfMotionAllowed.current
    var hasEntered by rememberSaveable { mutableStateOf(false) }
    val target = targetPercent.coerceIn(0, 100) / 100f
    val anim = remember { Animatable(if (hasEntered || !allowed) target else 0f) }
    LaunchedEffect(play, target, allowed) {
        when {
            !allowed -> {
                hasEntered = true
                anim.snapTo(target)
            }
            !play -> anim.snapTo(if (hasEntered) target else 0f)
            !hasEntered -> {
                hasEntered = true
                anim.animateTo(target, tween(360, easing = FastOutSlowInEasing))
            }
            else -> anim.animateTo(target, DfAnimation.tweenFast)
        }
    }
    return if (allowed) anim.value else target
}

@Composable
private fun HomeKpiHeroCard(
    remaining: Int,
    meta: String,
    progress: Int,
    completed: Int,
    total: Int,
    showProgress: Boolean,
    entranceIndex: Int,
    modifier: Modifier = Modifier,
) {
    val entrance = rememberDfReveal(index = entranceIndex)
    val displayRemaining = rememberKpiCount(remaining, entrance.started)
    val animatedProgress = rememberKpiProgress(progress, entrance.started && showProgress)
    val displayProgress = kotlin.math.round(animatedProgress * 100f).toInt().coerceIn(0, 100)
    val compactArtwork = LocalConfiguration.current.screenWidthDp < 380 || LocalDensity.current.fontScale >= 1.2f
    val hideArtwork = LocalDensity.current.fontScale >= 1.5f
    val doneLabel = DateUtils.toPersianDigits(completed.toString())
    val totalLabel = DateUtils.toPersianDigits(total.toString())
    val gradient = Brush.linearGradient(
        colors = listOf(
            Color(0xFF6B5CE7),
            Color(0xFF4F3FC4),
            Color(0xFF2A1868),
        ),
    )
    Surface(
        modifier = modifier
            .heightIn(min = 158.dp)
            .dfReveal(entrance),
        shape = HomeChrome.shape,
        shadowElevation = HomeChrome.elevationRaised,
        color = Color.Transparent,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(gradient, HomeChrome.shape)
                .clip(HomeChrome.shape),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 0.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(0.dp),
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 2.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(100.dp),
                            color = Color.White.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                        ) {
                            Text(
                                text = "امروز",
                                style = AppTypography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                        Text(
                            text = "باقی‌مانده",
                            style = AppTypography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White.copy(alpha = 0.9f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        Icon(
                            imageVector = DfIcons.BarChart,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(15.dp),
                        )
                    }
                    Text(
                        text = DateUtils.toPersianDigits(displayRemaining.toString()),
                        style = AppTypography.statNumber.copy(fontSize = 34.sp, lineHeight = 38.sp),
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
                                .height(6.dp)
                                .clip(RoundedCornerShape(100.dp)),
                            color = Color(0xFFD4CBFF),
                            trackColor = Color.White.copy(alpha = 0.16f),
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
                                modifier = Modifier.size(12.dp),
                            )
                            Text(
                                text = if (completed == 0) "هنوز تکمیل نشده · ۰ از $totalLabel"
                                else "$doneLabel از $totalLabel کار · ${DateUtils.toPersianDigits(displayProgress.toString())}٪",
                                style = AppTypography.labelSmall,
                                fontWeight = FontWeight.Medium,
                                color = Color.White.copy(alpha = 0.86f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                if (!hideArtwork) {
                    KpiHouseVisual(
                        modifier = Modifier
                            .width(if (compactArtwork) 88.dp else 132.dp)
                            .height(if (compactArtwork) 100.dp else 132.dp),
                    )
                }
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
                .padding(bottom = 4.dp)
                .size(132.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0x66C4B5FD),
                            Color(0x338B5CF6),
                            Color.Transparent,
                        ),
                    ),
                    shape = CircleShape,
                ),
        )
        // No Screen blend — keeps house sharp and dimensional on the dark card.
        Image(
            painter = painterResource(DfDecorIcons.KpiHouse),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            // Slightly enlarge the house without shrinking the KPI text area.
            modifier = Modifier.fillMaxSize().graphicsLayer {
                scaleX = 1.20f
                scaleY = 1.20f
            },
        )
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
    captionPositive: Boolean = false,
    captionEmphasized: Boolean = false,
) {
    val entrance = rememberDfReveal(index = entranceIndex)
    val displayValue = rememberKpiCount(value, entrance.started)
    Surface(
        modifier = modifier
            .defaultMinSize(minHeight = 84.dp)
            .dfReveal(entrance),
        shape = HomeChrome.shapeSmall,
        color = HomeChrome.surface(),
        border = if (captionEmphasized) {
            BorderStroke(1.dp, DfThemeColors.warning().copy(alpha = 0.28f))
        } else {
            HomeChrome.border()
        },
        shadowElevation = HomeChrome.elevation,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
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
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = label,
                    style = AppTypography.labelSmall,
                    fontWeight = FontWeight.Medium,
                    color = DfThemeColors.textSecondary(),
                    modifier = Modifier.weight(1f, fill = false),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = DateUtils.toPersianDigits(displayValue.toString()),
                style = AppTypography.statNumber.copy(fontSize = 22.sp, lineHeight = 28.sp),
                fontWeight = FontWeight.Bold,
                color = DfThemeColors.textPrimary(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = caption,
                style = AppTypography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = when {
                    captionEmphasized -> DfThemeColors.warning()
                    captionPositive -> DfThemeColors.success()
                    else -> DfThemeColors.textSecondary()
                },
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
                todayTasksRemaining = 4,
                todayTasksTotal = 16,
                dailyProgressPercent = 75,
                activeReminders = 11,
                contacts = 80,
                contactsDelta = 3,
                overdueFollowups = 4,
            ),
            isLoading = false,
        )
    }
}
