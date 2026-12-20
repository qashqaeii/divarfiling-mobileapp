package ir.divarfiling.mobile.feature.crm.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfJalaliDateField
import ir.divarfiling.mobile.core.design.components.DfMoneyField
import ir.divarfiling.mobile.core.design.components.DfSearchField
import ir.divarfiling.mobile.core.design.components.DfFilterDropdown
import ir.divarfiling.mobile.core.design.components.DfSheetExpandableSection
import ir.divarfiling.mobile.core.design.components.DfSheetOptionRow
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold
import ir.divarfiling.mobile.core.design.components.DfCompactSheetSection
import ir.divarfiling.mobile.core.design.components.DfTextField
import ir.divarfiling.mobile.core.network.DealStageDefDto
import ir.divarfiling.mobile.core.network.PropertyDto

private const val NO_PROPERTY = "بدون ملک"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DealEditSheet(
    title: String,
    amount: String,
    commissionRate: String,
    notes: String,
    stages: List<String>,
    selectedStage: String,
    properties: List<PropertyDto>,
    selectedPropertyId: Long?,
    expectedCloseDate: String,
    listingToken: String,
    probability: String,
    contractNumber: String = "",
    contractAmount: String = "",
    contractDate: String = "",
    contractMetadataLocked: Boolean = false,
    isSubmitting: Boolean,
    onTitleChange: (String) -> Unit,
    onAmountChange: (String) -> Unit,
    onCommissionRateChange: (String) -> Unit,
    onNotesChange: (String) -> Unit,
    onStageChange: (String) -> Unit,
    onPropertySelect: (Long?) -> Unit,
    onExpectedCloseDateChange: (String) -> Unit,
    onListingTokenChange: (String) -> Unit,
    onProbabilityChange: (String) -> Unit,
    onContractNumberChange: (String) -> Unit = {},
    onContractAmountChange: (String) -> Unit = {},
    onContractDateChange: (String) -> Unit = {},
    onSave: () -> Unit,
    onDismiss: () -> Unit,
    stageDefs: List<DealStageDefDto> = emptyList(),
    onPropertySearch: (String) -> Unit = {},
) {
    var moreExpanded by remember {
        mutableStateOf(expectedCloseDate.isNotBlank() || listingToken.isNotBlank() || probability.isNotBlank())
    }
    val selectedPropertyLabel = properties.firstOrNull { it.id == selectedPropertyId }?.title ?: NO_PROPERTY

    DfSheetScaffold(
        compactContent = true,
        title = "ویرایش معامله",
        icon = DfIcons.Handshake,
        iconTint = DfThemeColors.textSecondary(),
        onClose = onDismiss,
        bodyHeightFraction = 0.88f,
        footer = {
            DealsSheetActions(
                primaryText = if (isSubmitting) "در حال ذخیره…" else "ذخیره تغییرات",
                onPrimary = onSave,
                primaryEnabled = !isSubmitting && title.isNotBlank(),
                isSubmitting = isSubmitting,
                onSecondary = onDismiss,
            )
        },
    ) {
        DfCompactSheetSection(title = "جزئیات") {
            DfTextField(
                value = title,
                onValueChange = onTitleChange,
                label = "عنوان معامله",
                enabled = !isSubmitting,
            )
            DfMoneyField(
                value = amount,
                onValueChange = onAmountChange,
                label = "ارزش معامله",
                enabled = !isSubmitting,
            )
            DfTextField(
                value = commissionRate,
                onValueChange = onCommissionRateChange,
                label = "نرخ کمیسیون (٪)",
                enabled = !isSubmitting,
            )
        }

        DfCompactSheetSection(title = "ملک مرتبط") {
            if (properties.isEmpty()) {
                Text(
                    text = "ملکی برای اتصال در املاک من وجود ندارد",
                    style = AppTypography.labelSmall,
                    color = DfThemeColors.textMuted(),
                )
            } else {
                DealSearchablePropertyField(
                    selectedLabel = selectedPropertyLabel,
                    properties = properties,
                    enabled = !isSubmitting,
                    onSearch = onPropertySearch,
                    onSelect = onPropertySelect,
                )
            }
        }

        DfCompactSheetSection(title = "مرحله فروش") {
            DfFilterDropdown(
                label = selectedStage,
                options = stages,
                onSelect = { if (!isSubmitting) onStageChange(it) },
            )
            Text(
                "احتمال مرحله: " + DateUtils.toPersianDigits(
                    (DealUiUtils.defFor(selectedStage, stageDefs)?.probability
                        ?: DealsFilters.stageProbability(selectedStage)).toString()
                ) + "٪",
                style = AppTypography.labelSmall,
                color = DfThemeColors.textMuted(),
            )
        }

        if (!contractMetadataLocked) {
            DfCompactSheetSection(title = "اطلاعات قرارداد") {
                DfTextField(
                    value = contractNumber,
                    onValueChange = onContractNumberChange,
                    label = "شماره قرارداد",
                    enabled = !isSubmitting,
                )
                DfMoneyField(
                    value = contractAmount,
                    onValueChange = onContractAmountChange,
                    label = "مبلغ قرارداد",
                    enabled = !isSubmitting,
                )
                DfJalaliDateField(
                    value = contractDate,
                    onValueChange = onContractDateChange,
                    label = "تاریخ قرارداد",
                    enabled = !isSubmitting,
                )
            }
        }

        DfCompactSheetSection(title = "یادداشت") {
            DfTextField(
                value = notes,
                onValueChange = onNotesChange,
                label = "یادداشت",
                singleLine = false,
                minLines = 3,
                enabled = !isSubmitting,
            )
        }

        DfSheetExpandableSection(
            compact = true,
            title = "اطلاعات بیشتر",
            subtitle = "تاریخ بستن، شناسه آگهی و احتمال",
            expanded = moreExpanded,
            onToggle = { moreExpanded = !moreExpanded },
        ) {
            DfJalaliDateField(
                value = expectedCloseDate,
                onValueChange = onExpectedCloseDateChange,
                label = "تاریخ تخمینی بستن",
                enabled = !isSubmitting,
            )
            DfTextField(
                value = listingToken,
                onValueChange = onListingTokenChange,
                label = "شناسه آگهی",
                enabled = !isSubmitting,
            )
            DfTextField(
                value = probability,
                onValueChange = onProbabilityChange,
                label = "احتمال بستن (٪)",
                enabled = !isSubmitting,
            )
        }
    }
}

@Composable
private fun DealSearchablePropertyField(
    selectedLabel: String,
    properties: List<PropertyDto>,
    enabled: Boolean,
    onSearch: (String) -> Unit,
    onSelect: (Long?) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var browsing by remember { mutableStateOf(false) }
    val items = remember(query, properties) {
        val needle = query.trim()
        val mapped = properties.map { it.id to it.title }
        if (needle.isBlank()) mapped.take(12) else mapped.filter { it.second.contains(needle, ignoreCase = true) }.take(20)
    }
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        DfSheetOptionRow(
            compact = true,
            label = selectedLabel,
            selected = selectedLabel != NO_PROPERTY,
            onClick = { if (enabled) browsing = !browsing },
            trailing = if (browsing) "بستن" else "انتخاب",
        )
        if (browsing && enabled) {
            DfSearchField(
                value = query,
                onValueChange = {
                    query = it
                    onSearch(it)
                },
                placeholder = "جستجوی ملک",
            )
            DfSheetOptionRow(
                compact = true,
                label = NO_PROPERTY,
                selected = selectedLabel == NO_PROPERTY,
                onClick = {
                    onSelect(null)
                    browsing = false
                },
            )
            items.forEach { (id, label) ->
                DfSheetOptionRow(
                    compact = true,
                    label = label,
                    selected = label == selectedLabel,
                    onClick = {
                        onSelect(id)
                        browsing = false
                    },
                )
            }
        }
    }
}
