package ir.divarfiling.mobile.feature.filing.components

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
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
import androidx.compose.ui.unit.sp
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfAnimation
import ir.divarfiling.mobile.core.design.DfComponentSpec
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.DivarFilingTheme
import ir.divarfiling.mobile.core.design.components.dfReveal
import ir.divarfiling.mobile.core.design.components.rememberDfPressScale
import ir.divarfiling.mobile.core.design.components.rememberDfReveal
import ir.divarfiling.mobile.core.filing.DatasetDisplayUtils
import ir.divarfiling.mobile.core.network.DatasetDto
import kotlin.math.roundToInt

@Composable
fun DatasetSummaryCard(
    dataset: DatasetDto?,
    filteredCount: Int?,
    modifier: Modifier = Modifier,
) {
    if (dataset == null) return
    val totalCount = dataset.itemCount
    val shownCount = filteredCount ?: totalCount
    val isFiltered = shownCount != totalCount
    val updatedLabel = DateUtils.formatRelativeTimeAgo(dataset.updatedAt)
        .takeIf { dataset.updatedAt?.isNotBlank() == true }
        ?: "—"
    val contextLine = listOfNotNull(
        dataset.city?.trim()?.takeIf { it.isNotBlank() },
        dataset.district?.trim()?.takeIf { it.isNotBlank() },
        DatasetDisplayUtils.humanizeSegment(dataset.transactionType),
        DatasetDisplayUtils.humanizeSegment(dataset.subcategory)
            ?: DatasetDisplayUtils.humanizeSegment(dataset.category),
    ).joinToString(" · ")
    val reveal = rememberDfReveal(index = 1)
    val entrance = rememberDfReveal(index = 1)
    val displayCount = rememberListingsCount(
        target = if (isFiltered) shownCount else totalCount,
        play = entrance.started,
    )
    val gradient = Brush.linearGradient(
        colors = listOf(
            Color(0xFF6B5CE7),
            Color(0xFF4F3FC4),
            Color(0xFF2A1868),
        ),
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .dfReveal(reveal),
        shape = FilingChrome.shape,
        color = Color.Transparent,
        shadowElevation = FilingChrome.elevationRaised,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(gradient, RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 4.dp)
                        .size(110.dp)
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0x44C4B5FD), Color.Transparent),
                            ),
                            shape = CircleShape,
                        ),
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(100.dp),
                            color = Color.White.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                        ) {
                            Text(
                                text = if (isFiltered) "فیلتر فعال" else "پورتفوی فایل",
                                style = AppTypography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            )
                        }
                        if (contextLine.isNotBlank()) {
                            Text(
                                text = contextLine,
                                style = AppTypography.meta,
                                color = Color.White.copy(alpha = 0.78f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                    Text(
                        text = DateUtils.toPersianDigits(displayCount.toString()),
                        style = AppTypography.statNumber.copy(fontSize = 40.sp, lineHeight = 44.sp),
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                    )
                    Text(
                        text = if (isFiltered) {
                            "آگهی در حال نمایش · از ${DateUtils.toPersianDigits(totalCount.toString())} آگهی"
                        } else {
                            "آگهی در این فایل"
                        },
                        style = AppTypography.bodyDescription,
                        color = Color.White.copy(alpha = 0.82f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp),
                color = FilingChrome.surface(),
                border = FilingChrome.border(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SummaryFootStat(
                        label = "بروزرسانی",
                        value = updatedLabel,
                        modifier = Modifier.weight(1f),
                    )
                    if (dataset.genuinePersonalCount > 0) {
                        SummaryFootDivider()
                        SummaryFootStat(
                            label = "مالک واقعی",
                            value = DateUtils.toPersianDigits(dataset.genuinePersonalCount.toString()),
                            valueColor = DfThemeColors.success(),
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (dataset.disguisedConsultantCount > 0) {
                        SummaryFootDivider()
                        SummaryFootStat(
                            label = "مشاور پنهان",
                            value = DateUtils.toPersianDigits(dataset.disguisedConsultantCount.toString()),
                            valueColor = DfThemeColors.warning(),
                            modifier = Modifier.weight(1f),
                        )
                    } else if (dataset.genuinePersonalCount <= 0) {
                        SummaryFootDivider()
                        SummaryFootStat(
                            label = "کل فایل",
                            value = DateUtils.toPersianDigits(totalCount.toString()),
                            valueColor = DfThemeColors.primary(),
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryFootDivider() {
    Box(
        modifier = Modifier
            .padding(horizontal = 2.dp)
            .size(width = 1.dp, height = 28.dp)
            .background(DfThemeColors.outlineSubtle().copy(alpha = 0.55f)),
    )
}

@Composable
private fun SummaryFootStat(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color = DfThemeColors.textPrimary(),
) {
    Column(
        modifier = modifier.padding(horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Text(
            text = label,
            style = AppTypography.labelSmall,
            color = DfThemeColors.textMuted(),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = value,
            style = AppTypography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun rememberListingsCount(target: Int, play: Boolean): Int {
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
    return anim.value.roundToInt()
}

@Composable
fun DatasetQuickActionsRow(
    onInsights: () -> Unit,
    onMap: () -> Unit,
    modifier: Modifier = Modifier,
    onExport: (() -> Unit)? = null,
) {
    val reveal = rememberDfReveal(index = 2)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .dfReveal(reveal),
        shape = FilingChrome.shape,
        color = FilingChrome.surface(),
        border = FilingChrome.border(),
        shadowElevation = FilingChrome.elevation,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            DatasetQuickActionButton(
                label = "تحلیل",
                icon = DfIcons.BarChart,
                tint = DfThemeColors.primary(),
                onClick = onInsights,
                modifier = Modifier.weight(1f),
            )
            DatasetQuickActionButton(
                label = "نقشه",
                icon = DfIcons.Map,
                tint = DfThemeColors.info(),
                onClick = onMap,
                modifier = Modifier.weight(1f),
            )
            if (onExport != null) {
                DatasetQuickActionButton(
                    label = "خروجی",
                    icon = DfIcons.Download,
                    tint = DfThemeColors.success(),
                    onClick = onExport,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun DatasetQuickActionButton(
    label: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressScale = rememberDfPressScale(interaction)
    Surface(
        onClick = onClick,
        modifier = modifier.graphicsLayer {
            scaleX = pressScale
            scaleY = pressScale
        },
        shape = FilingChrome.shapeSmall,
        color = Color.Transparent,
        interactionSource = interaction,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = DfComponentSpec.MinTouchTargetDp.dp)
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = label,
                style = AppTypography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = DfThemeColors.textPrimary(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun DatasetSummaryCardPreview() {
    DivarFilingTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            DatasetSummaryCard(
                dataset = DatasetDto(
                    id = "1",
                    name = "فایل ونک",
                    itemCount = 248,
                    city = "تهران",
                    district = "ونک",
                    transactionType = "فروش",
                    category = "آپارتمان",
                    updatedAt = "2026-03-23T10:00:00Z",
                    genuinePersonalCount = 42,
                    disguisedConsultantCount = 18,
                ),
                filteredCount = 120,
            )
            DatasetQuickActionsRow(onInsights = {}, onMap = {}, onExport = {})
        }
    }
}
