package ir.divarfiling.mobile.feature.crm.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import ir.divarfiling.mobile.core.design.components.DfMaterialTextButton as TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfFilterDropdown
import ir.divarfiling.mobile.core.design.components.DfFilterDropdownRow
import ir.divarfiling.mobile.core.design.components.DfPanelSearchField

/**
 * Search is always visible. Sorting and owner controls expand on demand,
 * avoiding the oversized form that pushed deals off the first viewport.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DealsSearchFilterPanel(
    owners: List<String>,
    selectedOwner: String,
    selectedSort: String,
    onOwnerChange: (String) -> Unit,
    onSortChange: (String) -> Unit,
    onResetFilters: () -> Unit,
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    modifier: Modifier = Modifier,
    showSearch: Boolean = true,
) {
    var expanded by rememberSaveable { mutableStateOf(!showSearch) }
    val active = selectedOwner != DealsFilters.ALL_OWNERS ||
        selectedSort != DealsFilters.NEWEST || query.isNotBlank()
    if (!showSearch) {
        Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
            Text("مرتب‌سازی", style = AppTypography.labelLarge, fontWeight = FontWeight.SemiBold)
            DfFilterDropdown(label = selectedSort, options = listOf(DealsFilters.NEWEST, DealsFilters.OLDEST), onSelect = onSortChange)
            Text("مخاطب", style = AppTypography.labelLarge, fontWeight = FontWeight.SemiBold)
            DfFilterDropdown(label = selectedOwner, options = owners.ifEmpty { listOf(DealsFilters.ALL_OWNERS) }, onSelect = onOwnerChange)
            if (active) TextButton(onClick = onResetFilters) { Text("پاک‌کردن فیلترها") }
        }
        return
    }
    Surface(
        modifier = modifier.fillMaxWidth().padding(horizontal = AppSpacing.screenHorizontal),
        shape = AppShapes.Card,
        color = DfThemeColors.surface(),
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
        shadowElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(AppSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        ) {
            if(showSearch) Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DfPanelSearchField(
                    query = query,
                    onQueryChange = onQueryChange,
                    placeholder = "عنوان، مخاطب، ملک یا مرحله...",
                    onSearch = onSearch,
                    modifier = Modifier.weight(1f),
                )
                Surface(
                    modifier = Modifier.heightIn(min = 48.dp),
                    onClick = { expanded = !expanded },
                    shape = AppShapes.CardSmall,
                    color = if (expanded || active) DfThemeColors.primaryContainer()
                        else DfThemeColors.surfaceVariant(),
                    border = BorderStroke(
                        1.dp,
                        if (expanded || active) DfThemeColors.primary().copy(alpha = 0.34f)
                        else DfThemeColors.outlineSubtle(),
                    ),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = AppSpacing.sm),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            DfIcons.SlidersHorizontal,
                            contentDescription = null,
                            tint = DfThemeColors.primary(),
                        )
                        Text(
                            "فیلتر",
                            style = AppTypography.labelSmall,
                            color = DfThemeColors.primary(),
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
            if (expanded) {
                Text(
                    "مرتب‌سازی و مخاطب",
                    style = AppTypography.labelSmall,
                    color = DfThemeColors.textSecondary(),
                    fontWeight = FontWeight.SemiBold,
                )
                DfFilterDropdownRow {
                    DfFilterDropdown(
                        label = selectedSort,
                        options = listOf(DealsFilters.NEWEST, DealsFilters.OLDEST),
                        onSelect = onSortChange,
                    )
                    DfFilterDropdown(
                        label = selectedOwner,
                        options = owners.ifEmpty { listOf(DealsFilters.ALL_OWNERS) },
                        onSelect = onOwnerChange,
                    )
                }
            } else if (selectedOwner != DealsFilters.ALL_OWNERS ||
                selectedSort != DealsFilters.NEWEST
            ) {
                Text(
                    "${selectedSort} · ${selectedOwner}",
                    style = AppTypography.labelSmall,
                    color = DfThemeColors.primary(),
                    maxLines = 1,
                )
            }
            if (active) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(onClick = onResetFilters) {
                        Text(
                            "پاک‌کردن فیلترها",
                            style = AppTypography.labelSmall,
                            color = DfThemeColors.primary(),
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }
    }
}
