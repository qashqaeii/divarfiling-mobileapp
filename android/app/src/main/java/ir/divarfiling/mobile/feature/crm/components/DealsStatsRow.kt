package ir.divarfiling.mobile.feature.crm.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.DivarFilingTheme
import java.text.NumberFormat
import java.util.Locale

/**
 * Flat financial snapshot. The underlying figures are unchanged.
 * Weighted forecast is a deal-value estimate, NOT predicted commission.
 */
@Composable
fun DealsStatsRow(
    activeCount: Int,
    pipelineValueLabel: String,
    weightedForecastLabel: String,
    closedCommissionLabel: String,
    closingRate: Int,
    modifier: Modifier = Modifier,
) {
    val fa = NumberFormat.getNumberInstance(Locale("fa", "IR"))
    val stats = listOf(
        DealStat("معاملات در جریان", fa.format(activeCount), DfIcons.Zap),
        DealStat("مجموع معاملات باز", pipelineValueLabel, DfIcons.Layers),
        DealStat("مبلغ احتمالی فروش", weightedForecastLabel, DfIcons.TrendingUp),
        DealStat("کمیسیون معاملات انجام‌شده", closedCommissionLabel, DfIcons.Coins),
    )
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
        Surface(shape = AppShapes.CardSmall, color = DfThemeColors.surface()) {
            Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                stats.forEachIndexed { index, stat ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Icon(stat.icon, null, tint = DfThemeColors.textSecondary(), modifier = Modifier.size(18.dp))
                        Text(stat.title, style = AppTypography.labelLarge, color = DfThemeColors.textSecondary(),
                            modifier = Modifier.weight(1f))
                        Text(stat.value, style = AppTypography.cardTitle, color = DfThemeColors.textPrimary(),
                            modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.End)
                    }
                    if (index < stats.lastIndex) androidx.compose.material3.HorizontalDivider(color = DfThemeColors.outlineSubtle())
                }
                androidx.compose.material3.HorizontalDivider(color = DfThemeColors.outlineSubtle())
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("موفقیت فروش", style = AppTypography.labelLarge, color = DfThemeColors.textSecondary())
                    Text("${fa.format(closingRate)}٪", style = AppTypography.cardTitle, color = DfThemeColors.textPrimary())
                }
            }
        }
    }
}

private data class DealStat(val title: String, val value: String, val icon: ImageVector)

@Preview(showBackground = true, widthDp = 360, name = "Deals KPIs 360")
@Preview(showBackground = true, widthDp = 412, name = "Deals KPIs 412")
@Composable
private fun DealsStatsRowPreview() {
    DivarFilingTheme {
        DealsStatsRow(
            activeCount = 2,
            pipelineValueLabel = "۹۴ میلیارد تومان",
            weightedForecastLabel = "۵۶ میلیارد تومان",
            closedCommissionLabel = "۴۴۰ میلیون تومان",
            closingRate = 50,
        )
    }
}
