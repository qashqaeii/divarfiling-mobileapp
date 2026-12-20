package ir.divarfiling.mobile.feature.crm.components


import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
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

    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = AppShapes.CardSmall,
        color = DfThemeColors.surface(),
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
        shadowElevation = 0.dp,
    ) {
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically) {
                ir.divarfiling.mobile.core.design.components.AppAvatar(
                    resolved = ir.divarfiling.mobile.core.avatar.AvatarResolver.resolveContact(deal.customerName, null),
                    size = ir.divarfiling.mobile.core.design.components.AppAvatarSize.Small,
                )
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(deal.title.ifBlank { "معامله بدون عنوان" }, style = AppTypography.cardTitle,
                        fontWeight = FontWeight.Bold, color = DfThemeColors.textPrimary())
                    val context = listOfNotNull(deal.customerName, deal.propertyTitle)
                        .filter { it.isNotBlank() }.distinct().joinToString(" · ")
                    if (context.isNotBlank()) Text(context, style = AppTypography.bodyDescription,
                        color = DfThemeColors.textSecondary())
                }
                Icon(DfIcons.ChevronLeft, contentDescription = null,
                    tint = DfThemeColors.textMuted(), modifier = Modifier.size(20.dp))
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(Modifier.weight(0.65f)) {
                    Text("ارزش معامله", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                    Text(deal.amount?.let { FormatUtils.formatPriceShort(it) + " تومان" } ?: "تعیین نشده",
                        style = AppTypography.cardTitle, fontWeight = FontWeight.Bold, color = DfThemeColors.textPrimary())
                }
                Row(Modifier.weight(0.35f), horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(7.dp).clip(CircleShape).background(accent))
                    Text(stage, modifier = Modifier.padding(start = 4.dp), style = AppTypography.labelLarge, color = DfThemeColors.textPrimary())
                }
            }
            FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("$commissionLabel: $commission", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                Text("احتمال بستن: ${ir.divarfiling.mobile.core.design.DateUtils.toPersianDigits(progress.toString())}٪",
                    style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
            }
            HorizontalDivider(color = DfThemeColors.outlineSubtle())
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.Top) {
                val actionTint = if (deal.nextAction?.isOverdue == true) DfThemeColors.error() else DfThemeColors.primary()
                Icon(DfIcons.ListTodo, null, tint = actionTint, modifier = Modifier.size(17.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(if (deal.nextAction?.isOverdue == true) "سررسید گذشته · ${next ?: "اقدام بعدی"}" else next ?: "اقدام بعدی تعیین نشده", style = AppTypography.labelLarge,
                        color = if (deal.nextAction?.isOverdue == true) DfThemeColors.error() else DfThemeColors.textPrimary())
                    if (deal.isStale) Text("نیاز به پیگیری · ${ir.divarfiling.mobile.core.design.DateUtils.toPersianDigits(deal.daysInStage.toString())} روز",
                        style = AppTypography.labelSmall, color = DfThemeColors.warning())
                    if (date.isNotBlank()) Text("به‌روزرسانی: $date", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                }
            }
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
