package ir.divarfiling.mobile.feature.filing.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfPremiumDropdownMenu
import ir.divarfiling.mobile.core.design.components.DfPremiumDropdownMenuItem
import ir.divarfiling.mobile.core.design.components.dfReveal
import ir.divarfiling.mobile.core.design.components.rememberDfPressScale
import ir.divarfiling.mobile.core.design.components.rememberDfReveal

@Composable
fun FilingSearchFilterPanel(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    formats: List<String>,
    cities: List<String>,
    transactions: List<String>,
    selectedFormat: String,
    selectedCity: String,
    selectedTransaction: String,
    onFormatChange: (String) -> Unit,
    onCityChange: (String) -> Unit,
    onTransactionChange: (String) -> Unit,
    onApplyFilters: () -> Unit,
    modifier: Modifier = Modifier,
    showSearch: Boolean = true,
) {
    if (!showSearch) {
        Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            FilingFilterSheetRow("نوع معامله", selectedTransaction, transactions, FilingDatasetFilters.ALL_TRANSACTIONS, onTransactionChange)
            FilingFilterSheetRow("شهر", selectedCity, cities, FilingDatasetFilters.ALL_CITIES, onCityChange)
            FilingFilterSheetRow("فرمت فایل", selectedFormat, formats, FilingDatasetFilters.ALL_FORMATS, onFormatChange, FilingDatasetFilters::formatDisplayLabel)
        }
        return
    }
    val reveal = rememberDfReveal(index = 5)
    val hasActiveFilters = selectedFormat != FilingDatasetFilters.ALL_FORMATS ||
        selectedCity != FilingDatasetFilters.ALL_CITIES ||
        selectedTransaction != FilingDatasetFilters.ALL_TRANSACTIONS ||
        query.isNotBlank()

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = AppSpacing.screenHorizontal)
            .dfReveal(reveal),
        shape = FilingChrome.shape,
        color = FilingChrome.surface(),
        border = FilingChrome.border(emphasized = hasActiveFilters),
        shadowElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if(showSearch) FilingSearchField(
                query = query,
                onQueryChange = onQueryChange,
                placeholder = "جستجوی سریع در فایل‌ها…",
                onSearch = onSearch,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if(showSearch) FilingFilterApplyButton(
                    active = hasActiveFilters,
                    onClick = onApplyFilters,
                )
                FilingFilterChip(
                    value = selectedTransaction,
                    selected = selectedTransaction != FilingDatasetFilters.ALL_TRANSACTIONS,
                    onSelect = onTransactionChange,
                    options = transactions,
                )
                FilingFilterChip(
                    value = selectedCity,
                    selected = selectedCity != FilingDatasetFilters.ALL_CITIES,
                    onSelect = onCityChange,
                    options = cities,
                )
                FilingFilterChip(
                    value = selectedFormat,
                    selected = selectedFormat != FilingDatasetFilters.ALL_FORMATS,
                    onSelect = onFormatChange,
                    options = formats,
                    optionLabel = FilingDatasetFilters::formatDisplayLabel,
                )
            }
        }
    }
}

@Composable
private fun FilingSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    onSearch: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val borderColor by animateColorAsState(
        targetValue = when {
            focused -> DfThemeColors.primary().copy(alpha = 0.42f)
            query.isNotBlank() -> DfThemeColors.primary().copy(alpha = 0.28f)
            else -> DfThemeColors.outlineSubtle().copy(
                alpha = if (DfThemeColors.isDark()) 0.55f else 0.72f,
            )
        },
        animationSpec = tween(200, easing = FastOutSlowInEasing),
        label = "filingSearchBorder",
    )
    val fieldBg by animateColorAsState(
        targetValue = if (focused) {
            DfThemeColors.surfaceVariant().copy(alpha = 0.58f)
        } else {
            DfThemeColors.surfaceVariant().copy(alpha = 0.42f)
        },
        animationSpec = tween(200, easing = FastOutSlowInEasing),
        label = "filingSearchBg",
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 46.dp)
            .border(1.dp, borderColor, AppShapes.Field)
            .background(fieldBg, AppShapes.Field)
            .padding(horizontal = 12.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            imageVector = DfIcons.Search,
            contentDescription = null,
            tint = if (focused || query.isNotBlank()) {
                DfThemeColors.primary()
            } else {
                DfThemeColors.textMuted()
            },
            modifier = Modifier.size(18.dp),
        )
        BasicTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier.weight(1f),
            textStyle = AppTypography.bodyDescription.copy(color = DfThemeColors.textPrimary()),
            singleLine = true,
            cursorBrush = SolidColor(DfThemeColors.primary()),
            interactionSource = interaction,
            decorationBox = { inner ->
                if (query.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = AppTypography.bodyDescription,
                        color = DfThemeColors.textMuted(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                inner()
            },
        )
        if (query.isNotBlank()) {
            Text(
                text = "جستجو",
                style = AppTypography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = DfThemeColors.primary(),
                modifier = Modifier.clickable(onClick = onSearch),
            )
        }
    }
}

@Composable
private fun FilingFilterApplyButton(
    active: Boolean,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressScale = rememberDfPressScale(interaction)
    Surface(
        onClick = onClick,
        shape = AppShapes.Chip,
        color = if (active) {
            DfThemeColors.primary()
        } else {
            DfThemeColors.primary().copy(alpha = 0.12f)
        },
        border = if (active) {
            null
        } else {
            FilingChrome.border(emphasized = true)
        },
        interactionSource = interaction,
        modifier = Modifier
            .defaultMinSize(minWidth = 40.dp, minHeight = 40.dp)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            },
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
        ) {
            Icon(
                imageVector = DfIcons.SlidersHorizontal,
                contentDescription = "اعمال فیلترها",
                tint = if (active) Color.White else DfThemeColors.primary(),
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
private fun FilingFilterChip(
    value: String,
    options: List<String>,
    selected: Boolean,
    onSelect: (String) -> Unit,
    optionLabel: (String) -> String = { it },
) {
    var expanded by remember { mutableStateOf(false) }
    val interaction = remember { MutableInteractionSource() }
    val pressScale = rememberDfPressScale(interaction)
    val displayLabel = optionLabel(value)
    val bg by animateColorAsState(
        targetValue = if (selected) {
            DfThemeColors.primary().copy(alpha = 0.12f)
        } else {
            DfThemeColors.surfaceVariant().copy(alpha = 0.5f)
        },
        animationSpec = tween(200, easing = FastOutSlowInEasing),
        label = "filingFilterChipBg",
    )
    val content by animateColorAsState(
        targetValue = if (selected) DfThemeColors.primary() else DfThemeColors.textPrimary(),
        animationSpec = tween(200, easing = FastOutSlowInEasing),
        label = "filingFilterChipContent",
    )
    Box {
        Surface(
            onClick = { expanded = true },
            shape = AppShapes.Chip,
            color = bg,
            border = FilingChrome.border(emphasized = selected),
            interactionSource = interaction,
            modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .graphicsLayer {
                    scaleX = pressScale
                    scaleY = pressScale
                },
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = displayLabel,
                    style = AppTypography.labelSmall,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = content,
                    maxLines = 1,
                )
                Icon(
                    imageVector = DfIcons.ChevronDown,
                    contentDescription = null,
                    tint = if (selected) DfThemeColors.primary() else DfThemeColors.textMuted(),
                    modifier = Modifier.size(14.dp),
                )
            }
        }
        DfPremiumDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            options.forEach { option ->
                DfPremiumDropdownMenuItem(
                    text = optionLabel(option),
                    selected = option == value,
                    onClick = {
                        onSelect(option)
                        expanded = false
                    },
                )
            }
        }
    }
}

@Composable
private fun FilingFilterSheetRow(label: String, value: String, options: List<String>, defaultValue: String, onSelect: (String) -> Unit, optionLabel: (String) -> String = { it }) {
    Surface(shape = FilingChrome.shapeSmall, color = FilingChrome.surface(), border = FilingChrome.border()) {
        Row(Modifier.fillMaxWidth().defaultMinSize(minHeight = 56.dp).padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(label, modifier = Modifier.weight(1f), style = AppTypography.labelLarge, color = DfThemeColors.textPrimary())
            FilingFilterChip(value, options, value != defaultValue, onSelect, optionLabel)
        }
    }
}
