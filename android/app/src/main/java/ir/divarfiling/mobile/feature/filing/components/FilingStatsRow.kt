package ir.divarfiling.mobile.feature.filing.components

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.DivarFilingTheme
import ir.divarfiling.mobile.core.design.components.DfAdaptiveKpiRow
import ir.divarfiling.mobile.core.design.components.dfReveal
import ir.divarfiling.mobile.core.design.components.rememberDfReveal
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun FilingStatsRow(
    totalAds: Int,
    filesCount: Int,
    estimatedSizeGb: Double,
    datasetsThisMonth: Int,
    modifier: Modifier = Modifier,
) {
    val sizeLabel = DateUtils.toPersianDigits(
        String.format(Locale.US, "%.1f", estimatedSizeGb),
    )
    val heroMeta = if (filesCount > 0) {
        "در ${DateUtils.toPersianDigits(filesCount.toString())} پوشه استخراج"
    } else {
        "از همه فایل‌های شما"
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = AppSpacing.screenHorizontal),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.cardGap),
    ) {
        FilingKpiHeroCard(
            totalAds = totalAds,
            meta = heroMeta,
            entranceIndex = 0,
            modifier = Modifier.fillMaxWidth(),
        )
        DfAdaptiveKpiRow {
            FilingStatMiniCard(
                label = "فایل‌ها",
                valueInt = filesCount,
                caption = "پوشه استخراج",
                icon = DfIcons.Folder,
                iconTint = DfThemeColors.success(),
                entranceIndex = 1,
                modifier = Modifier.weight(1f),
            )
            FilingStatMiniCard(
                label = "ماه جاری",
                valueInt = datasetsThisMonth,
                caption = "پوشه جدید",
                icon = DfIcons.Calendar,
                iconTint = DfThemeColors.warning(),
                entranceIndex = 2,
                modifier = Modifier.weight(1f),
            )
            FilingStatMiniCard(
                label = "حجم کل",
                valueText = sizeLabel,
                caption = "گیگابایت",
                icon = DfIcons.Database,
                iconTint = DfThemeColors.info(),
                entranceIndex = 3,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun rememberFilingCount(target: Int, play: Boolean): Int {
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
private fun FilingKpiHeroCard(
    totalAds: Int,
    meta: String,
    entranceIndex: Int,
    modifier: Modifier = Modifier,
) {
    val entrance = rememberDfReveal(index = entranceIndex)
    val displayAds = rememberFilingCount(totalAds, entrance.started)
    val gradient = Brush.linearGradient(
        colors = listOf(
            Color(0xFF6B5CE7),
            Color(0xFF4F3FC4),
            Color(0xFF2A1868),
        ),
    )
    Surface(
        modifier = modifier
            .heightIn(min = 118.dp)
            .dfReveal(entrance),
        shape = FilingChrome.shape,
        shadowElevation = FilingChrome.elevationRaised,
        color = Color.Transparent,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(gradient, FilingChrome.shape),
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 8.dp, bottom = 4.dp)
                    .size(96.dp)
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0x55C4B5FD),
                                Color.Transparent,
                            ),
                        ),
                        shape = CircleShape,
                    ),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(
                    modifier = Modifier.weight(1f),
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
                                text = "پورتفوی",
                                style = AppTypography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                        Text(
                            text = "کل آگهی‌ها",
                            style = AppTypography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White.copy(alpha = 0.9f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Text(
                        text = DateUtils.toPersianDigits(displayAds.toString()),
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
                }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
                    modifier = Modifier.size(52.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = DfIcons.ClipboardList,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.92f),
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FilingStatMiniCard(
    label: String,
    caption: String,
    icon: ImageVector,
    iconTint: Color,
    entranceIndex: Int,
    modifier: Modifier = Modifier,
    valueInt: Int? = null,
    valueText: String? = null,
) {
    val entrance = rememberDfReveal(index = entranceIndex)
    val displayValue = if (valueInt != null) {
        DateUtils.toPersianDigits(rememberFilingCount(valueInt, entrance.started).toString())
    } else {
        valueText.orEmpty()
    }
    Surface(
        modifier = modifier
            .defaultMinSize(minHeight = 88.dp)
            .dfReveal(entrance),
        shape = FilingChrome.shapeSmall,
        color = FilingChrome.surface(),
        border = FilingChrome.border(),
        shadowElevation = FilingChrome.elevation,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = iconTint.copy(alpha = 0.12f),
                    modifier = Modifier.size(28.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = iconTint,
                            modifier = Modifier.size(15.dp),
                        )
                    }
                }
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
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = displayValue,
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
                color = DfThemeColors.textSecondary(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun FilingStatsRowPreview() {
    DivarFilingTheme {
        FilingStatsRow(
            totalAds = 1003,
            filesCount = 20,
            estimatedSizeGb = 0.1,
            datasetsThisMonth = 3,
        )
    }
}
