package ir.divarfiling.mobile.feature.crm.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
 * Two-column premium snapshot. The underlying figures are unchanged.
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
        DealStat("معاملات در جریان", fa.format(activeCount), "پرونده‌هایی که هنوز باز هستند", DfIcons.Zap,
            DfThemeColors.warning(), DfThemeColors.warningContainer()),
        DealStat("مجموع معاملات باز", pipelineValueLabel, "جمع مبلغ فرصت‌های فروش", DfIcons.Layers,
            DfThemeColors.info(), DfThemeColors.infoContainer()),
        DealStat("مبلغ احتمالی فروش", weightedForecastLabel, "برآورد با توجه به شانس هر معامله", DfIcons.TrendingUp,
            DfThemeColors.primary(), DfThemeColors.primaryContainer()),
        DealStat("کمیسیون معاملات انجام‌شده", closedCommissionLabel, "مبلغ کمیسیون معاملات بسته‌شده", DfIcons.Coins,
            DfThemeColors.success(), DfThemeColors.successContainer()),
    )
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = AppSpacing.screenHorizontal),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "وضعیت معاملات شما",
                style = AppTypography.cardTitle,
                fontWeight = FontWeight.Bold,
                color = DfThemeColors.textPrimary(),
            )
            Surface(
                shape = AppShapes.Chip,
                color = DfThemeColors.primaryContainer().copy(alpha = 0.55f),
            ) {
                Text(
                    "موفقیت فروش: ${fa.format(closingRate)}٪",
                    modifier = Modifier.padding(horizontal = AppSpacing.sm, vertical = AppSpacing.xs),
                    style = AppTypography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = DfThemeColors.primary(),
                )
            }
        }
        stats.chunked(2).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            ) {
                row.forEach { stat ->
                    DealStatCard(stat, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

private data class DealStat(
    val title: String,
    val value: String,
    val hint: String,
    val icon: ImageVector,
    val tint: Color,
    val wash: Color,
)

@Composable
private fun DealStatCard(stat: DealStat, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxHeight().heightIn(min = 132.dp),
        shape = AppShapes.Card,
        color = DfThemeColors.surface(),
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
        shadowElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(AppSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier.size(32.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(shape = AppShapes.IconContainer, color = stat.wash) {
                        Box(modifier = Modifier.size(32.dp), contentAlignment = Alignment.Center) {
                            Icon(
                                stat.icon,
                                contentDescription = null,
                                tint = stat.tint,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
                Text(
                    stat.title,
                    style = AppTypography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = DfThemeColors.textSecondary(),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
            }
            Text(
                stat.value,
                style = AppTypography.cardTitle,
                fontWeight = FontWeight.Bold,
                color = DfThemeColors.textPrimary(),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                stat.hint,
                style = AppTypography.labelSmall,
                color = DfThemeColors.textMuted(),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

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
