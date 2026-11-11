package ir.divarfiling.mobile.feature.contracts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfModalBottomSheet
import ir.divarfiling.mobile.core.design.components.DfSecondaryButton
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold
import ir.divarfiling.mobile.core.design.components.DfSheetSection
import ir.divarfiling.mobile.core.design.components.DfSoftChip
import ir.divarfiling.mobile.core.design.components.DfTextField

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ContractFiltersBottomSheet(
    draft: ContractSheetFilters,
    onDraftChange: (ContractSheetFilters) -> Unit,
    onDismiss: () -> Unit,
    onClear: () -> Unit,
    onApply: () -> Unit,
) {
    // The API consumes ISO Gregorian dates. Do not silently send Jalali dates.
    val datePattern = Regex("""\d{4}-\d{2}-\d{2}""")
    val datesValid = listOf(draft.dateFrom, draft.dateTo).all {
        it.isBlank() || (datePattern.matches(it) && runCatching {
            java.time.LocalDate.parse(it)
        }.isSuccess)
    }
    val rangeValid = !datesValid || draft.dateFrom.isBlank() || draft.dateTo.isBlank() ||
        draft.dateFrom <= draft.dateTo
    DfModalBottomSheet(onDismissRequest = onDismiss) {
        DfSheetScaffold(
            title = "فیلتر قراردادها",
            subtitle = "نتیجه‌ها را بر اساس نوع، وضعیت و تاریخ محدود کنید.",
            icon = DfIcons.SlidersHorizontal,
            sectionLabel = "قراردادها",
            onClose = onDismiss,
            bodyHeightFraction = 0.82f,
            footer = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                ) {
                    ContractPremiumButton(
                        text = "نمایش قراردادها",
                        onClick = onApply,
                        enabled = datesValid && rangeValid,
                        modifier = Modifier.weight(1f),
                    )
                    DfSecondaryButton(
                        text = "پاک‌کردن",
                        onClick = onClear,
                        modifier = Modifier.weight(0.62f),
                    )
                }
            },
        ) {
            DfSheetSection(title = "نوع قرارداد") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                ) {
                    listOf(
                        null to "همه",
                        "sale" to "فروش",
                        "lease" to "رهن و اجاره",
                        "jv" to "مشارکت",
                    ).forEach { (key, label) ->
                        DfSoftChip(
                            text = label,
                            selected = draft.contractType == key,
                            onClick = { onDraftChange(draft.copy(contractType = key)) },
                        )
                    }
                }
            }
            DfSheetSection(title = "ارتباط با معامله") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                ) {
                    listOf(
                        null to "همه",
                        "true" to "متصل به معامله",
                        "false" to "مستقل",
                    ).forEach { (key, label) ->
                        DfSoftChip(
                            text = label,
                            selected = draft.dealLinked == key,
                            onClick = { onDraftChange(draft.copy(dealLinked = key)) },
                        )
                    }
                }
            }
            DfSheetSection(title = "بازه تاریخ") {
                Text(
                    "در حال حاضر تاریخ‌ها به‌صورت میلادی و با قالب 2026-11-11 وارد می‌شوند.",
                    style = AppTypography.labelSmall,
                    color = DfThemeColors.textSecondary(),
                )
                DfTextField(
                    value = draft.dateFrom,
                    onValueChange = { onDraftChange(draft.copy(dateFrom = it)) },
                    label = "از تاریخ میلادی",
                    placeholder = "YYYY-MM-DD",
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                DfTextField(
                    value = draft.dateTo,
                    onValueChange = { onDraftChange(draft.copy(dateTo = it)) },
                    label = "تا تاریخ میلادی",
                    placeholder = "YYYY-MM-DD",
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (!datesValid || !rangeValid) {
                    Text(
                        "تاریخ معتبر وارد کنید؛ تاریخ شروع نباید بعد از پایان باشد.",
                        style = AppTypography.labelSmall,
                        color = DfThemeColors.error(),
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
            DfSheetSection(title = "مرتب‌سازی") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                ) {
                    ContractSortOption.entries.forEach { option ->
                        DfSoftChip(
                            text = option.label,
                            selected = draft.sort == option.apiValue,
                            onClick = { onDraftChange(draft.copy(sort = option.apiValue)) },
                        )
                    }
                }
            }
        }
    }
}
