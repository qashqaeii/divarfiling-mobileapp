package ir.divarfiling.mobile.feature.filing.components

import ir.divarfiling.mobile.core.design.components.rememberDfCount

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
    val sizeLabel = DateUtils.toPersianDigits(String.format(Locale.US, "%.2f", estimatedSizeGb))
    val number: (Int) -> String = { DateUtils.toPersianDigits(String.format(Locale.US, "%,d", it)) }
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Surface(shape = FilingChrome.shape, color = DfThemeColors.primaryContainer(), shadowElevation = 0.dp) {
            Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Icon(DfIcons.ClipboardList, null, tint = DfThemeColors.primary(), modifier = Modifier.size(28.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("کل آگهی‌ها", style = AppTypography.labelLarge, color = DfThemeColors.textPrimary())
                    Text(number(totalAds), style = AppTypography.statNumber.copy(fontSize = 30.sp, lineHeight = 36.sp),
                        color = DfThemeColors.primary(), fontWeight = FontWeight.Bold)
                }
            }
        }
        Surface(shape = FilingChrome.shape, color = FilingChrome.surface(), border = FilingChrome.border(), shadowElevation = 0.dp) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
                FilingMetricLine("تعداد فایل‌ها", number(filesCount), DfIcons.Folder)
                androidx.compose.material3.HorizontalDivider(color = DfThemeColors.outlineSubtle())
                FilingMetricLine("فایل‌های ماه جاری", number(datasetsThisMonth), DfIcons.Calendar)
                androidx.compose.material3.HorizontalDivider(color = DfThemeColors.outlineSubtle())
                FilingMetricLine("حجم تخمینی", "$sizeLabel گیگابایت", DfIcons.Database)
            }
        }
        Text("حجم داده تخمینی است و اندازه واقعی فایل‌ها نیست.", style = AppTypography.meta, color = DfThemeColors.textSecondary())
    }
}

@Composable
private fun FilingMetricLine(label: String, value: String, icon: ImageVector) {
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(icon, null, tint = DfThemeColors.textSecondary(), modifier = Modifier.size(20.dp))
        Text(label, modifier = Modifier.weight(1f), style = AppTypography.labelLarge, color = DfThemeColors.textSecondary())
        Text(value, style = AppTypography.cardTitle, color = DfThemeColors.textPrimary(), fontWeight = FontWeight.SemiBold)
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
