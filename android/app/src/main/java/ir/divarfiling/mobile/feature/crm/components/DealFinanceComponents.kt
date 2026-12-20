package ir.divarfiling.mobile.feature.crm.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import ir.divarfiling.mobile.core.design.DivarFilingTheme
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.FormatUtils
import ir.divarfiling.mobile.core.design.components.DfDropdown
import ir.divarfiling.mobile.core.design.components.DfAdaptiveFieldRow
import ir.divarfiling.mobile.core.design.components.DfTextField
import ir.divarfiling.mobile.core.design.components.DfSecondaryButton
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold
import ir.divarfiling.mobile.core.design.components.DfCompactSheetSection
import ir.divarfiling.mobile.core.design.components.DfMoneyField
import ir.divarfiling.mobile.core.network.DealDto

private val KindOptions = listOf("فروش", "اجاره")
private val ModeOptions = listOf("درصد از ارزش", "مبلغ ثابت")
private val PayoutOptions = listOf("وصول نشده", "نیمه‌وصول", "وصول شده", "بخشوده")

fun dealKindLabel(kind: String?): String = if (kind == "rent") "اجاره" else "فروش"
fun dealKindValue(label: String): String = if (label == "اجاره") "rent" else "sale"
fun commissionModeLabel(mode: String?): String = if (mode == "fixed") "مبلغ ثابت" else "درصد از ارزش"
fun commissionModeValue(label: String): String = if (label == "مبلغ ثابت") "fixed" else "percent"
fun payoutLabel(status: String?): String = when (status) {
    "paid" -> "وصول شده"
    "partial" -> "نیمه‌وصول"
    "waived" -> "بخشوده"
    else -> "وصول نشده"
}
fun payoutValue(label: String): String = when (label) {
    "وصول شده" -> "paid"
    "نیمه‌وصول" -> "partial"
    "بخشوده" -> "waived"
    else -> "unpaid"
}

@Composable
fun DealFinanceCard(
    deal: DealDto,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val advisor = deal.advisorCommission ?: 0L
    val agency = deal.agencyCommission ?: 0L
    val totalSplit = (advisor + agency).coerceAtLeast(1L)
    val dealValue = deal.contractAmount ?: deal.amount
    val displayCommission = deal.displayCommissionTotal()
    val hasCommission = deal.hasCommissionDisplay()

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = AppShapes.Card,
        color = DfThemeColors.surface(),
        shadowElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = if (compact) "خلاصه مالی" else "جزئیات مالی معامله",
                        style = AppTypography.cardTitle,
                        fontWeight = FontWeight.Bold,
                        color = DfThemeColors.textPrimary(),
                    )
                    Text(
                        text = "کمیسیون کل معامله",
                        style = AppTypography.labelSmall,
                        color = DfThemeColors.textSecondary(),
                    )
                }
                deal.payoutStatusLabel?.takeIf { it.isNotBlank() }?.let { payout ->
                    Text(payout, modifier = Modifier.weight(0.6f), style = AppTypography.labelSmall,
                        color = DfThemeColors.textSecondary(), textAlign = TextAlign.End)

                }
            }
            // Keep large values on their own line so the payout badge cannot
            // squeeze a 9-12 digit amount on narrow devices or large fonts.
            Text(
                text = if (hasCommission) {
                    financeAmount(displayCommission)
                } else {
                    "کمیسیون ثبت نشده"
                },
                style = AppTypography.sectionTitle,
                fontWeight = FontWeight.Bold,
                color = if (hasCommission) DfThemeColors.textPrimary()
                    else DfThemeColors.textMuted(),
            )

            if (dealValue != null && dealValue > 0L) {
                Text(
                    text = "ارزش معامله: ${financeAmount(dealValue)}",
                    style = AppTypography.labelSmall,
                    color = DfThemeColors.textSecondary(),
                )
            }

            val metaLine = listOfNotNull(deal.dealKindLabel?.takeIf { it.isNotBlank() })
                .joinToString(" · ")
            if (metaLine.isNotBlank()) {
                Text(text = metaLine, style = AppTypography.labelSmall, color = DfThemeColors.textMuted())
            }

            if (hasCommission && (advisor > 0L || agency > 0L)) {
                Row(Modifier.fillMaxWidth().clip(AppShapes.Chip).height(5.dp)) {
                    if (advisor > 0L) Box(Modifier.weight(advisor.toFloat() / totalSplit.toFloat())
                        .height(5.dp).background(DfThemeColors.success()))
                    if (agency > 0L) Box(Modifier.weight(agency.toFloat() / totalSplit.toFloat())
                        .height(5.dp).background(DfThemeColors.textMuted()))
                }
                DfAdaptiveFieldRow {
                    FinanceMiniStat("سهم شما", advisor, DfThemeColors.textPrimary(), Modifier.weight(1f))
                    FinanceMiniStat("سهم املاک", agency, DfThemeColors.textPrimary(), Modifier.weight(1f))
                }
            }

            if (!compact) {
                HorizontalDivider(color = DfThemeColors.outlineSubtle())
                DfAdaptiveFieldRow {
                    FinanceMiniStat("خریدار", deal.buyerCommissionAmount ?: 0L, DfThemeColors.textPrimary(), Modifier.weight(1f))
                    FinanceMiniStat("فروشنده", deal.sellerCommissionAmount ?: 0L, DfThemeColors.textPrimary(), Modifier.weight(1f))
                }
                deal.receivedAmount?.takeIf { it > 0L }?.let { received ->
                    Text(
                        text = "وصول‌شده: ${financeAmount(received)}",
                        style = AppTypography.labelSmall,
                        color = DfThemeColors.textSecondary(),
                    )
                }
                deal.dealCosts?.takeIf { it > 0L }?.let { costs ->
                    Text(
                        text = "هزینه‌ها: ${financeAmount(costs)}",
                        style = AppTypography.labelSmall,
                        color = DfThemeColors.textMuted(),
                    )
                }
            }

            deal.netAdvisor?.let { net ->
                Text(
                    text = "خالص شما: ${financeAmount(net)}",
                    style = AppTypography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = if (net >= 0) DfThemeColors.success() else DfThemeColors.error(),
                )
            }

            DfSecondaryButton(
                text = if (compact) "مشاهده و ویرایش مالی" else "تنظیمات کامل مالی",
                onClick = onEdit,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun FinanceMiniStat(label: String, amount: Long, color: Color, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(text = label, modifier = Modifier.weight(0.9f), style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
        Text(
            text = financeAmount(amount),
            style = AppTypography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = color,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DealFinanceSheet(
    dealKind: String,
    commissionMode: String,
    buyerRate: String,
    sellerRate: String,
    buyerAmount: String,
    sellerAmount: String,
    advisorPercent: String,
    agencyPercent: String,
    costs: String,
    received: String,
    payoutStatus: String,
    notes: String,
    basis: Long,
    isSubmitting: Boolean,
    onDealKindChange: (String) -> Unit,
    onCommissionModeChange: (String) -> Unit,
    onBuyerRateChange: (String) -> Unit,
    onSellerRateChange: (String) -> Unit,
    onBuyerAmountChange: (String) -> Unit,
    onSellerAmountChange: (String) -> Unit,
    onAdvisorPercentChange: (String) -> Unit,
    onAgencyPercentChange: (String) -> Unit,
    onCostsChange: (String) -> Unit,
    onReceivedChange: (String) -> Unit,
    onPayoutChange: (String) -> Unit,
    onNotesChange: (String) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
) {
    val preview = remember(
        dealKind, commissionMode, buyerRate, sellerRate, buyerAmount, sellerAmount,
        advisorPercent, agencyPercent, costs, basis,
    ) {
        computeFinancePreview(
            basis = basis,
            mode = commissionMode,
            buyerRate = buyerRate.toDoubleOrNull() ?: 0.0,
            sellerRate = sellerRate.toDoubleOrNull() ?: 0.0,
            buyerAmount = buyerAmount.toLongOrNull() ?: 0L,
            sellerAmount = sellerAmount.toLongOrNull() ?: 0L,
            advisorPercent = advisorPercent.toDoubleOrNull() ?: 70.0,
            agencyPercent = agencyPercent.toDoubleOrNull() ?: 30.0,
            costs = costs.toLongOrNull() ?: 0L,
        )
    }

    DfSheetScaffold(
        compactContent = true,
        title = "تنظیمات مالی معامله",
        icon = DfIcons.Coins,
        iconTint = DfThemeColors.textSecondary(),
        onClose = onDismiss,
        bodyHeightFraction = 0.88f,
        footer = {
            DealsSheetActions(
                primaryText = if (isSubmitting) "در حال ذخیره…" else "ذخیره مالی",
                onPrimary = onSave,
                primaryEnabled = !isSubmitting,
                isSubmitting = isSubmitting,
                onSecondary = onDismiss,
            )
        },
    ) {
        DfCompactSheetSection(title = "خلاصه محاسبه") {
            if (basis > 0L) {
                Text(
                    "مبنای محاسبه: ${financeAmount(basis)}",
                    style = AppTypography.labelSmall,
                    color = DfThemeColors.textMuted(),
                )
            }
            Text("کمیسیون کل", style = AppTypography.labelLarge, color = DfThemeColors.textSecondary())
            Text(financeAmount(preview.total), style = AppTypography.statNumber, color = DfThemeColors.textPrimary())
            DfAdaptiveFieldRow {
                FinanceMiniStat("سهم مشاور", preview.advisor, DfThemeColors.textPrimary(), Modifier.weight(1f))
                FinanceMiniStat("سهم املاک", preview.agency, DfThemeColors.textPrimary(), Modifier.weight(1f))
            }
            HorizontalDivider(color = DfThemeColors.outlineSubtle())
            FinancePreviewRow("خالص مشاور (پس از هزینه)", preview.net,
                valueColor = if (preview.net >= 0) DfThemeColors.success() else DfThemeColors.error())
        }
        DfCompactSheetSection(title = "نحوه محاسبه") {
            DfDropdown(
                label = "نوع معامله",
                value = dealKindLabel(dealKind),
                options = KindOptions,
                enabled = !isSubmitting,
                onSelect = { onDealKindChange(dealKindValue(it)) },
            )
            DfDropdown(
                label = "مدل کمیسیون",
                value = commissionModeLabel(commissionMode),
                options = ModeOptions,
                enabled = !isSubmitting,
                onSelect = { onCommissionModeChange(commissionModeValue(it)) },
            )
        }
        DfCompactSheetSection(title = "کمیسیون طرفین") {
            DfAdaptiveFieldRow {
                DfTextField(value = buyerRate, onValueChange = onBuyerRateChange, label = "نرخ خریدار / مستأجر (٪)",
                    modifier = Modifier.weight(1f), enabled = !isSubmitting,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                DfTextField(value = sellerRate, onValueChange = onSellerRateChange, label = "نرخ فروشنده / مالک (٪)",
                    modifier = Modifier.weight(1f), enabled = !isSubmitting,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
            }
            if (commissionMode == "fixed") {
                DfMoneyField(
                    value = buyerAmount,
                    onValueChange = onBuyerAmountChange,
                    label = "مبلغ کمیسیون خریدار",
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isSubmitting,
                )
                DfMoneyField(
                    value = sellerAmount,
                    onValueChange = onSellerAmountChange,
                    label = "مبلغ کمیسیون فروشنده",
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isSubmitting,
                )
            }
        }
        DfCompactSheetSection(title = "تقسیم دفتر") {
            DfAdaptiveFieldRow {
                DfTextField(value = advisorPercent, onValueChange = onAdvisorPercentChange, label = "سهم مشاور (٪)",
                    modifier = Modifier.weight(1f), enabled = !isSubmitting,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                DfTextField(value = agencyPercent, onValueChange = onAgencyPercentChange, label = "سهم املاک (٪)",
                    modifier = Modifier.weight(1f), enabled = !isSubmitting,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
            }
        }
        DfCompactSheetSection(title = "وصول") {
            DfMoneyField(
                value = costs,
                onValueChange = onCostsChange,
                label = "هزینه‌های معامله",
                modifier = Modifier.fillMaxWidth(),
                enabled = !isSubmitting,
            )
            DfMoneyField(
                value = received,
                onValueChange = onReceivedChange,
                label = "مبلغ وصول‌شده",
                modifier = Modifier.fillMaxWidth(),
                enabled = !isSubmitting,
            )
            DfDropdown(
                label = "وضعیت وصول",
                value = payoutLabel(payoutStatus),
                options = PayoutOptions,
                enabled = !isSubmitting,
                onSelect = { onPayoutChange(payoutValue(it)) },
            )
            DfTextField(
                value = notes,
                onValueChange = onNotesChange,
                label = "یادداشت مالی",
                singleLine = false,
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                enabled = !isSubmitting,
            )
        }
    }
}

@Composable
private fun FinancePreviewRow(
    label: String,
    amount: Long,
    valueColor: Color = DfThemeColors.textPrimary(),
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = label, modifier = Modifier.weight(0.9f), style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
        Text(
            text = financeAmount(amount),
            modifier = Modifier.weight(1.1f),
            textAlign = TextAlign.End,
            style = AppTypography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = valueColor,
        )
    }
}

private fun financeAmount(amount: Long): String = DateUtils.toPersianDigits(FormatUtils.formatPriceToman(amount))

data class FinancePreview(
    val total: Long,
    val advisor: Long,
    val agency: Long,
    val net: Long,
)

fun computeFinancePreview(
    basis: Long,
    mode: String,
    buyerRate: Double,
    sellerRate: Double,
    buyerAmount: Long,
    sellerAmount: Long,
    advisorPercent: Double,
    agencyPercent: Double,
    costs: Long,
): FinancePreview {
    val buyer = if (mode == "fixed") buyerAmount else if (basis > 0) kotlin.math.round(basis * buyerRate / 100.0).toLong() else buyerAmount
    val seller = if (mode == "fixed") sellerAmount else if (basis > 0) kotlin.math.round(basis * sellerRate / 100.0).toLong() else sellerAmount
    val total = buyer + seller
    var adv = advisorPercent.coerceAtLeast(0.0)
    var ag = agencyPercent.coerceAtLeast(0.0)
    val share = adv + ag
    if (share <= 0) {
        adv = 70.0
        ag = 30.0
    } else if (kotlin.math.abs(share - 100.0) > 0.01) {
        adv = adv / share * 100.0
        ag = 100.0 - adv
    }
    val advisor = kotlin.math.round(total * adv / 100.0).toLong()
    val agency = (total - advisor).coerceAtLeast(0)
    return FinancePreview(total = total, advisor = advisor, agency = agency, net = advisor - costs)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740, name = "Deal finance edit compact")
@Preview(showBackground = true, widthDp = 393, heightDp = 852,
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES, name = "Deal finance edit dark")
@Composable
private fun DealFinanceSheetPreview() {
    DivarFilingTheme {
        Surface(color = DfThemeColors.surface()) {
            DealFinanceSheet(
                dealKind = "sale", commissionMode = "percent", buyerRate = "0.5", sellerRate = "0.5",
                buyerAmount = "", sellerAmount = "", advisorPercent = "70", agencyPercent = "30",
                costs = "2500000", received = "0", payoutStatus = "unpaid", notes = "",
                basis = 12_500_000_000L, isSubmitting = false,
                onDealKindChange = {}, onCommissionModeChange = {}, onBuyerRateChange = {}, onSellerRateChange = {},
                onBuyerAmountChange = {}, onSellerAmountChange = {}, onAdvisorPercentChange = {}, onAgencyPercentChange = {},
                onCostsChange = {}, onReceivedChange = {}, onPayoutChange = {}, onNotesChange = {},
                onSave = {}, onDismiss = {},
            )
        }
    }
}
