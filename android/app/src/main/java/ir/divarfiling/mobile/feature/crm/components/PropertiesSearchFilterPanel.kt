package ir.divarfiling.mobile.feature.crm.components

import ir.divarfiling.mobile.core.design.components.DfStableOutlinedTextField

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import ir.divarfiling.mobile.core.design.components.DfMaterialTextButton as TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfFilterDropdown
import ir.divarfiling.mobile.core.design.components.DfFilterDropdownRow
import ir.divarfiling.mobile.core.design.components.DfSearchFilterPanel
import ir.divarfiling.mobile.feature.crm.PropertyConstants

private const val ALL_TX = "همه وضعیت‌ها"
private const val ALL_DEAL = "همه معاملات"
private const val ALL_TYPE = "همه انواع"

@Composable
fun PropertiesSearchFilterPanel(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    cityQuery: String,
    onCityQueryChange: (String) -> Unit,
    transactionStatus: String?,
    dealMode: String?,
    propertyType: String?,
    onTransactionStatusChange: (String?) -> Unit,
    onDealModeChange: (String?) -> Unit,
    onPropertyTypeChange: (String?) -> Unit,
    onResetFilters: () -> Unit,
    savedFiltersContent: @Composable () -> Unit = {},
    modifier: Modifier = Modifier,
    showSearch: Boolean = true,
    initiallyExpanded: Boolean = false,
) {
    var expandedFilters by remember { mutableStateOf(initiallyExpanded) }
    val txLabel = transactionStatus ?: ALL_TX
    val dealLabel = dealMode ?: ALL_DEAL
    val typeLabel = propertyType ?: ALL_TYPE
    val hasActiveFilters = transactionStatus != null ||
        dealMode != null ||
        propertyType != null ||
        cityQuery.isNotBlank() ||
        query.isNotBlank()

    DfSearchFilterPanel(
        modifier = modifier,
        query = query.takeIf { showSearch },
        onQueryChange = onQueryChange.takeIf { showSearch },
        onSearch = onSearch,
        searchPlaceholder = "عنوان، شهر، محله یا نوع ملک…",
        filters = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            ) {
                if(showSearch) TextButton(onClick = { expandedFilters = !expandedFilters }) {
                    Text(
                        text = if (expandedFilters) "بستن فیلترهای پیشرفته" else "فیلترهای پیشرفته",
                        style = AppTypography.labelSmall,
                        color = DfThemeColors.primary(),
                    )
                }
                if (expandedFilters || cityQuery.isNotBlank()) {
                    DfStableOutlinedTextField(
                        value = cityQuery,
                        onValueChange = onCityQueryChange,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("شهر") },
                        placeholder = { Text("مثلاً تهران، مشهد") },
                        singleLine = true,
                    )
                }
                if (expandedFilters || transactionStatus != null || dealMode != null || propertyType != null) DfFilterDropdownRow {
                    DfFilterDropdown(
                        label = txLabel,
                        options = listOf(ALL_TX) + PropertyConstants.TX_STATUSES,
                        onSelect = { selected ->
                            onTransactionStatusChange(
                                if (selected == ALL_TX) null else selected,
                            )
                            onSearch()
                        },
                    )
                    DfFilterDropdown(
                        label = dealLabel,
                        options = listOf(ALL_DEAL) + PropertyConstants.DEAL_MODES,
                        onSelect = { selected ->
                            onDealModeChange(if (selected == ALL_DEAL) null else selected)
                            onSearch()
                        },
                    )
                    DfFilterDropdown(
                        label = typeLabel,
                        options = listOf(ALL_TYPE) + PropertyConstants.PROPERTY_TYPES,
                        onSelect = { selected ->
                            onPropertyTypeChange(if (selected == ALL_TYPE) null else selected)
                            onSearch()
                        },
                    )
                }
                savedFiltersContent()
                if (hasActiveFilters) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TextButton(onClick = onResetFilters) {
                            Text(
                                text = "پاک‌سازی فیلترها",
                                style = AppTypography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = DfThemeColors.primary(),
                            )
                        }
                    }
                }
            }
        },
    )
}
