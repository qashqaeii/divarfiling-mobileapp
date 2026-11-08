package ir.divarfiling.mobile.feature.filing.components

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = AppSpacing.screenHorizontal),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.cardGap),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.cardGap),
        ) {
            FilingStatMiniCard(
                label = "کل آگهی‌ها",
                valueInt = totalAds,
                caption = "از همه فایل‌ها",
                icon = DfIcons.ClipboardList,
                iconTint = DfThemeColors.primary(),
                entranceIndex = 1,
                modifier = Modifier.weight(1f),
            )
            FilingStatMiniCard(
                label = "فایل‌ها",
                valueInt = filesCount,
                caption = "پوشه استخراج",
                icon = DfIcons.Folder,
                iconTint = DfThemeColors.success(),
                entranceIndex = 2,
                modifier = Modifier.weight(1f),
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.cardGap),
        ) {
            FilingStatMiniCard(
                label = "حجم کل",
                valueText = String.format(Locale.US, "%.1f", estimatedSizeGb),
                caption = "گیگابایت تخمینی",
                icon = DfIcons.Database,
                iconTint = DfThemeColors.info(),
                entranceIndex = 3,
                modifier = Modifier.weight(1f),
            )
            FilingStatMiniCard(
                label = "ماه جاری",
                valueInt = datasetsThisMonth,
                caption = "پوشه جدید",
                icon = DfIcons.Calendar,
                iconTint = DfThemeColors.warning(),
                entranceIndex = 4,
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
            .defaultMinSize(minHeight = 84.dp)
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
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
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
                fontWeight = FontWeight.Medium,
                color = DfThemeColors.textMuted(),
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
            totalAds = 1840,
            filesCount = 12,
            estimatedSizeGb = 1.4,
            datasetsThisMonth = 3,
        )
    }
}
