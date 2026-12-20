package ir.divarfiling.mobile.feature.crm.components


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.DivarFilingTheme
import ir.divarfiling.mobile.core.design.FormatUtils
import ir.divarfiling.mobile.core.network.DealDto

/** A decision-focused row: identity, stage, value and next action, without nested KPI cards. */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DealListCard(
    deal: DealDto,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    stageDef: ir.divarfiling.mobile.core.network.DealStageDefDto? = null,
    showStage: Boolean = true,
    firstInGroup: Boolean = true,
    lastInGroup: Boolean = true,
) {
    val stage = deal.stage?.takeIf { it.isNotBlank() } ?: "سرنخ"
    val accent = DealUiUtils.dealStageColors(stage, stageDef).first
    val progress = (deal.probability ?: stageDef?.probability ?: DealsFilters.progressPercent(deal)).coerceIn(0, 100)
    val (jalaliDate, jalaliTime) = DealsFilters.splitDateTime(deal.updatedAt)
    val next = nextActionCompactLabel(deal)
    val date = listOf(jalaliDate, jalaliTime).filter { it.isNotBlank() && it != "—" }.joinToString(" · ")
    val commission = if (deal.hasCommissionDisplay()) {
        FormatUtils.formatPriceShort(deal.advisorCommission?.takeIf { it > 0 } ?: deal.displayCommissionTotal()) + " تومان"
    } else "تعیین نشده"
    val commissionLabel = if (deal.advisorCommission?.takeIf { it > 0 } != null) "سهم شما" else "کمیسیون"

    val shape = when {
        firstInGroup && lastInGroup -> AppShapes.CardSmall
        firstInGroup -> AppShapes.CardSmall.copy(bottomStart = CornerSize(0.dp), bottomEnd = CornerSize(0.dp))
        lastInGroup -> AppShapes.CardSmall.copy(topStart = CornerSize(0.dp), topEnd = CornerSize(0.dp))
        else -> RectangleShape
    }
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = DfThemeColors.surface(),
        shadowElevation = 0.dp,
    ) {
        Column(Modifier.fillMaxWidth()) {
            Column(
                Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(deal.title.ifBlank { "معامله بدون عنوان" }, style = AppTypography.cardTitle,
                            color = DfThemeColors.textPrimary())
                        val context = listOfNotNull(deal.customerName, deal.propertyTitle)
                            .filter { it.isNotBlank() }.distinct().joinToString(" · ")
                        if (context.isNotBlank()) Text(context, style = AppTypography.bodyDescription,
                            color = DfThemeColors.textSecondary())
                    }
                    Icon(DfIcons.ChevronLeft, contentDescription = null,
                        tint = DfThemeColors.textMuted(), modifier = Modifier.size(18.dp))
                }
                FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(deal.amount?.let { FormatUtils.formatPriceShort(it) + " تومان" } ?: "ارزش تعیین نشده",
                        style = AppTypography.sectionTitle, color = DfThemeColors.textPrimary())
                    Text("$commissionLabel: $commission", style = AppTypography.meta,
                        color = DfThemeColors.textSecondary())
                }
                FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    if (showStage) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(Modifier.size(6.dp).clip(CircleShape).background(accent))
                        Text(stage, style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                    }
                    Text("احتمال بستن: ${ir.divarfiling.mobile.core.design.DateUtils.toPersianDigits(progress.toString())}٪",
                        style = AppTypography.meta, color = DfThemeColors.textSecondary())
                    if (date.isNotBlank()) Text(date, style = AppTypography.meta, color = DfThemeColors.textSecondary())
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.Top) {
                    val overdue = deal.nextAction?.isOverdue == true
                    val actionTint = when {
                        overdue -> DfThemeColors.error()
                        deal.isStale -> DfThemeColors.warning()
                        next != null -> DfThemeColors.primary()
                        else -> DfThemeColors.textSecondary()
                    }
                    Icon(DfIcons.ListTodo, null, tint = actionTint,
                        modifier = Modifier.padding(top = 1.dp).size(16.dp))
                    FlowRow(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(when {
                            overdue -> "سررسید گذشته · ${next ?: "اقدام بعدی"}"
                            next != null -> next
                            deal.isStale -> "اقدام بعدی تعیین نشده"
                            else -> "بدون اقدام بعدی"
                        }, style = AppTypography.labelLarge, color = actionTint)
                        if (deal.isStale) Text("نیاز به پیگیری · ${ir.divarfiling.mobile.core.design.DateUtils.toPersianDigits(deal.daysInStage.toString())} روز",
                            style = AppTypography.labelSmall, color = DfThemeColors.warning())
                    }
                }
            }
            if (!lastInGroup) HorizontalDivider(
                modifier = Modifier.padding(horizontal = 12.dp), color = DfThemeColors.outlineSubtle())
        }
    }
}

@Preview(showBackground = true, widthDp = 360, name = "Compact deal 360")
@Preview(showBackground = true, widthDp = 393, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES, name = "Compact deal dark")
@Composable
private fun DealListCardPreview() {
    DivarFilingTheme {
        DealListCard(
            deal = DealDto(
                id = 1,
                title = "فروش آپارتمان ۱۲۰ متری",
                stage = "مذاکره",
                amount = 12_500_000_000,
                customerName = "رضا محمدی",
                propertyTitle = "ولنجک — ۱۲۰ متر",
                probability = 40,
                commissionAmount = 125_000_000,
                updatedAt = "2026-06-28T14:30:00Z",
            ),
            onClick = {},
            modifier = Modifier.padding(AppSpacing.screenHorizontal),
        )
    }
}
