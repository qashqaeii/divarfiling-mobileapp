package ir.divarfiling.mobile.feature.crm.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfCard
import ir.divarfiling.mobile.core.design.components.DfEmptyState
import ir.divarfiling.mobile.core.design.components.DfFilterChipRow
import ir.divarfiling.mobile.core.design.components.DfFilterOption
import ir.divarfiling.mobile.core.design.components.DfSecondaryButton
import ir.divarfiling.mobile.core.network.DealContractItemDto
import ir.divarfiling.mobile.core.network.DealCommissionSplitsData
import ir.divarfiling.mobile.core.network.DealContractsData
import ir.divarfiling.mobile.core.design.FormatUtils
import ir.divarfiling.mobile.core.network.DealJourneyCtaDto
import ir.divarfiling.mobile.core.network.DealJourneyData

enum class DealJourneyTab(val label: String) {
    OVERVIEW("نمای کلی"),
    ACTIVITY("فعالیت‌ها"),
    FINANCE("مالی"),
    CONTRACT("قرارداد"),
    CHECKLIST("چک‌لیست"),
}

@Composable
fun DealJourneyTabRow(
    selected: DealJourneyTab,
    onSelect: (DealJourneyTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val options = DealJourneyTab.entries.map { DfFilterOption(it, it.label) }
    DfFilterChipRow(
        options = options,
        selected = selected,
        onSelect = onSelect,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = AppSpacing.screenHorizontal),
    )
}

@Composable
fun DealJourneyHeroCard(
    journey: DealJourneyData?,
    isSubmitting: Boolean,
    onPrimaryClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val primary = journey?.primary ?: DealJourneyCtaDto()
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = AppShapes.Card,
        color = DfThemeColors.primaryContainer().copy(alpha = 0.35f),
        border = BorderStroke(1.dp, DfThemeColors.primary().copy(alpha = 0.22f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(DfThemeColors.primary()),
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(AppSpacing.md),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = journey?.headline?.ifBlank { "قدم بعدی در معامله" } ?: "قدم بعدی در معامله",
                    style = AppTypography.cardTitle,
                    fontWeight = FontWeight.Bold,
                    color = DfThemeColors.textPrimary(),
                )
                journey?.subline?.takeIf { it.isNotBlank() }?.let {
                    Text(
                        text = it,
                        style = AppTypography.labelSmall,
                        color = DfThemeColors.textSecondary(),
                    )
                }
                primary.description.takeIf { it.isNotBlank() }?.let {
                    Text(
                        text = it,
                        style = AppTypography.bodyDescription,
                        color = DfThemeColors.textSecondary(),
                    )
                }
                if (primary.label.isNotBlank()) {
                    DealsSolidButton(
                        text = primary.label,
                        onClick = onPrimaryClick,
                        enabled = !isSubmitting,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
fun DealJourneyStickyBar(
    onNextAction: () -> Unit,
    onFollowUp: () -> Unit,
    onMore: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        // The parent navigation Scaffold already consumes system navigation insets.
        // Adding navigationBarsPadding() here creates an unwanted blank strip.
        modifier = modifier.fillMaxWidth(),
        shadowElevation = 8.dp,
        color = DfThemeColors.surface(),
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.screenHorizontal, vertical = AppSpacing.sm),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        ) {
            DealsSolidButton(
                text = "اقدام بعدی",
                onClick = onNextAction,
                modifier = Modifier.weight(1f),
            )
            DfSecondaryButton(
                text = "پیگیری",
                onClick = onFollowUp,
                modifier = Modifier.weight(1f),
            )
            DfSecondaryButton(
                text = "بیشتر",
                onClick = onMore,
                modifier = Modifier.weight(0.7f),
            )
        }
    }
}

@Composable
fun DealContractsTabContent(
    data: DealContractsData?,
    isSubmitting: Boolean,
    onCreateContract: () -> Unit,
    onOpenContract: (DealContractItemDto) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(horizontal = AppSpacing.screenHorizontal),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.cardGap),
    ) {
        if (data == null) {
            DfEmptyState(title = "در حال بارگذاری…", subtitle = "")
            return
        }
        if (data.locked) {
            DfEmptyState(
                title = "قرارداد دیجیتال قفل است",
                subtitle = "برای استفاده، لایسنس فعال ربات نیاز است.",
            )
            return
        }
        if (data.items.isEmpty()) {
            DfEmptyState(
                title = "قرارداد این معامله هنوز ایجاد نشده",
                subtitle = "قرارداد دیجیتال را از همینجا شروع کنید.",
            )
            DealsSolidButton(
                text = "ایجاد قرارداد",
                onClick = onCreateContract,
                enabled = !isSubmitting,
                modifier = Modifier.fillMaxWidth(),
            )
            return
        }
        data.items.forEach { item ->
            DfCard(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(AppSpacing.cardPadding), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "${item.contractTypeLabel} · ${item.internalNumber}",
                        style = AppTypography.sectionTitle,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = item.statusLabel,
                        style = AppTypography.bodyDescription,
                        color = DfThemeColors.textMuted(),
                    )
                    if (item.parties.isNotEmpty()) {
                        Text(
                            text = item.parties.joinToString(" · "),
                            style = AppTypography.bodyDescription,
                        )
                    }
                    Text(
                        text = "امضا: ${item.signatureStatus} · تحویل: ${item.handoverStatus}",
                        style = AppTypography.bodyDescription,
                        color = DfThemeColors.textMuted(),
                    )
                    val cta = when (item.cta) {
                        "continue_wizard" -> "ادامه قرارداد"
                        "view_signature" -> "مشاهده وضعیت امضا"
                        else -> "مشاهده قرارداد"
                    }
                    DealsSolidButton(
                        text = cta,
                        onClick = { onOpenContract(item) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
fun DuplicateDealBottomSheetContent(
    customerName: String,
    propertyTitle: String,
    stage: String,
    lastActivity: String,
    onViewExisting: () -> Unit,
    onForceCreate: () -> Unit,
    isSubmitting: Boolean,
) {
    ir.divarfiling.mobile.core.design.components.DfSheetScaffold(
        title = "معامله مشابه",
        subtitle = "برای این مشتری و ملک یک معامله مشابه پیدا شد.",
        compactContent = true,
        bodyHeightFraction = 0.48f,
        footer = {
            DealsSheetActions(
                primaryText = "مشاهده معامله موجود",
                onPrimary = onViewExisting,
                primaryEnabled = !isSubmitting,
                secondaryText = "ایجاد معامله جدید",
                onSecondary = { if (!isSubmitting) onForceCreate() },
                isSubmitting = isSubmitting,
            )
        },
    ) {
        Text(propertyTitle, style = AppTypography.cardTitle, color = DfThemeColors.textPrimary())
        Text(customerName, style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary())
        Text(stage, style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary())
        if (lastActivity.isNotBlank()) Text("آخرین فعالیت: $lastActivity", style = AppTypography.labelSmall,
            color = DfThemeColors.textSecondary())
    }

}

@Composable
fun DealCommissionSplitsSummary(
    data: DealCommissionSplitsData,
    modifier: Modifier = Modifier,
) {
    val alloc = data.allocatedPercent.coerceIn(0.0, 100.0)
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = AppShapes.CardSmall,
        color = DfThemeColors.surface(),
    ) {
        Column(
            Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "تقسیم کمیسیون",
                    modifier = Modifier.weight(1f),
                    style = AppTypography.cardTitle,
                    fontWeight = FontWeight.Bold,
                    color = DfThemeColors.textPrimary(),
                )
                Text(
                    ir.divarfiling.mobile.core.design.DateUtils.toPersianDigits(FormatUtils.formatPriceToman(data.totalCommission)),
                    modifier = Modifier.weight(1f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.End,
                    style = AppTypography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = DfThemeColors.textPrimary(),
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .background(DfThemeColors.surfaceVariant(), AppShapes.Chip),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(alloc.toFloat() / 100f)
                        .height(5.dp)
                        .background(
                            if (data.isComplete) DfThemeColors.success() else DfThemeColors.textMuted(),
                            AppShapes.Chip,
                        ),
                )
            }
            Text(
                text = if (data.isComplete) "۱۰۰٪ بین اعضا تخصیص داده شده" else "${(100 - alloc).toInt()}٪ هنوز تخصیص نشده",
                style = AppTypography.labelSmall,
                color = if (data.isComplete) DfThemeColors.success() else DfThemeColors.textMuted(),
            )
            data.splits.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        "${row.name} · ${row.percent.toInt()}٪",
                        style = AppTypography.bodyDescription,
                        color = DfThemeColors.textSecondary(),
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        ir.divarfiling.mobile.core.design.DateUtils.toPersianDigits(FormatUtils.formatPriceToman(row.amount ?: 0L)),
                        modifier = Modifier.weight(1f),
                        textAlign = androidx.compose.ui.text.style.TextAlign.End,
                        style = AppTypography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = DfThemeColors.textPrimary(),
                    )
                }
            }
            if (!data.canEdit && data.splits.isEmpty() && data.availableMembers.isNotEmpty()) {
                Text(
                    "تقسیم بین اعضا از میزکار تیم قابل ویرایش است.",
                    style = AppTypography.labelSmall,
                    color = DfThemeColors.textMuted(),
                )
            }
        }
    }
}
