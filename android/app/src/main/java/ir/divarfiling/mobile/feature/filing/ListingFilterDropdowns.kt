package ir.divarfiling.mobile.feature.filing

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfGlassTextButton
import ir.divarfiling.mobile.feature.filing.components.FilingChrome

@Composable
internal fun ListingSortDropdown(
    selected: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    onSelect: (String) -> Unit,
) {
    val label = ListingSortOptions.firstOrNull { it.first == selected }?.second ?: "پیش‌فرض"
    ListingChoiceDropdown(
        label = "مرتب‌سازی", summary = label, icon = DfIcons.List,
        active = selected.isNotBlank(), expanded = expanded, onToggle = onToggle,
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth().heightIn(max = 288.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            items(ListingSortOptions, key = { it.first }) { (key, title) ->
                ListingChoiceRow(title, selected = selected == key, multiple = false) { onSelect(key) }
            }
        }
    }
}

@Composable
internal fun ListingSingleChoiceDropdown(
    label: String,
    options: List<Pair<String, String>>,
    selected: String,
    icon: ImageVector,
    expanded: Boolean,
    onToggle: () -> Unit,
    onSelect: (String) -> Unit,
) {
    val summary = options.firstOrNull { it.first == selected }?.second ?: options.first().second
    ListingChoiceDropdown(
        label = label, summary = summary, icon = icon, active = selected.isNotBlank(),
        expanded = expanded, onToggle = onToggle,
    ) {
        options.forEach { (key, title) ->
            ListingChoiceRow(title, selected = selected == key, multiple = false) { onSelect(key) }
        }
    }
}

@Composable
internal fun ListingQuickFiltersDropdown(
    state: ListingFilterState,
    expanded: Boolean,
    onToggle: () -> Unit,
    onChange: (ListingFilterState) -> Unit,
    onDone: () -> Unit,
) {
    val options = ListingQuickFilter.values().filterNot { it == ListingQuickFilter.UNIQUE }
    val selected = options.filter { it.isSelected(state) }
    val summary = when (selected.size) {
        0 -> "انتخاب فیلترهای سریع"
        1 -> selected.first().label
        else -> "${DateUtils.toPersianDigits(selected.size.toString())} فیلتر انتخاب شده"
    }
    ListingChoiceDropdown(
        label = "فیلترهای سریع", summary = summary, icon = DfIcons.Filter,
        active = selected.isNotEmpty(), expanded = expanded, onToggle = onToggle,
        supporting = if (selected.size > 1) selected.joinToString("، ") { it.label } else null,
    ) {
        options.forEach { option ->
            ListingChoiceRow(
                title = option.label,
                description = option.description,
                selected = option.isSelected(state),
                multiple = true,
                onClick = { onChange(option.toggle(state)) },
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DfGlassTextButton(
                text = "پاک کردن انتخاب‌ها",
                enabled = selected.isNotEmpty(),
                onClick = { onChange(state.copy(unique = false, newOnly = false, retentionWarning = false,
                    favoritesOnly = false, duplicatesOnly = false, hasGeo = false)) },
                compact = true,
            )
            DfGlassTextButton(text = "تأیید انتخاب‌ها", onClick = onDone, compact = true)
        }
    }
}

@Composable
private fun ListingChoiceDropdown(
    label: String,
    summary: String,
    icon: ImageVector,
    active: Boolean,
    expanded: Boolean,
    onToggle: () -> Unit,
    supporting: String? = null,
    content: @Composable () -> Unit,
) {
    val focus = LocalFocusManager.current
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
        Surface(
            onClick = { focus.clearFocus(); onToggle() },
            modifier = Modifier.fillMaxWidth(),
            shape = AppShapes.Field,
            color = DfThemeColors.surfaceVariant().copy(alpha = 0.35f),
            border = FilingChrome.border(emphasized = active || expanded),
        ) {
            Row(
                Modifier.fillMaxWidth().heightIn(min = 52.dp).padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(19.dp),
                    tint = if (active) DfThemeColors.primary() else DfThemeColors.textMuted())
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(summary, style = AppTypography.bodyDescription,
                        color = if (active) DfThemeColors.textPrimary() else DfThemeColors.textMuted(),
                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal)
                    if (supporting != null) Text(supporting, style = AppTypography.labelSmall,
                        color = DfThemeColors.textSecondary(), maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
                Icon(if (expanded) DfIcons.ChevronUp else DfIcons.ChevronDown,
                    contentDescription = if (expanded) "بستن $label" else "باز کردن $label",
                    tint = DfThemeColors.textSecondary(), modifier = Modifier.size(20.dp))
            }
        }
        if (expanded) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = FilingChrome.shapeSmall,
                color = FilingChrome.surface(),
                border = FilingChrome.border(emphasized = true),
            ) {
                Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    content()
                }
            }
        }
    }
}

@Composable
private fun ListingChoiceRow(
    title: String,
    selected: Boolean,
    multiple: Boolean,
    description: String? = null,
    onClick: () -> Unit,
) {
    val selection = if (multiple) {
        Modifier.toggleable(value = selected, role = Role.Checkbox, onValueChange = { onClick() })
    } else {
        Modifier.selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = AppShapes.Field,
        color = if (selected) DfThemeColors.primary().copy(alpha = 0.10f) else FilingChrome.surface(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().then(selection).heightIn(min = 48.dp)
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (multiple) {
                Checkbox(checked = selected, onCheckedChange = null,
                    colors = CheckboxDefaults.colors(checkedColor = DfThemeColors.primary(),
                        uncheckedColor = DfThemeColors.textMuted()))
            } else {
                RadioButton(selected = selected, onClick = null,
                    colors = RadioButtonDefaults.colors(selectedColor = DfThemeColors.primary(),
                        unselectedColor = DfThemeColors.textMuted()))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, style = AppTypography.bodyDescription,
                    color = if (selected) DfThemeColors.primary() else DfThemeColors.textPrimary(),
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal)
                if (description != null) Text(description, style = AppTypography.labelSmall,
                    color = DfThemeColors.textSecondary())
            }
        }
    }
}
