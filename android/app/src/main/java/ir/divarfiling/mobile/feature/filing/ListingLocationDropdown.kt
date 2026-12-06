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
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfTextField
import ir.divarfiling.mobile.feature.filing.components.FilingChrome

// Normalize only the search term, never the original value sent to the API.
internal fun locationSearchKey(value: String): String =
    value.replace('ي', 'ی').replace('ى', 'ی').replace('ك', 'ک')
        .filterNot { it.isWhitespace() || it == '\u200c' || it == '\u200d' }
        .lowercase()

internal fun matchingListingLocations(options: List<String>, query: String): List<String> {
    val key = locationSearchKey(query)
    return options.asSequence().filter { it.isNotBlank() }.distinct()
        .filter { locationSearchKey(it).contains(key) }.toList()
}

@Composable
internal fun ListingLocationDropdown(
    label: String,
    value: String,
    options: List<String>,
    expanded: Boolean,
    onToggle: () -> Unit,
    onSelect: (String) -> Unit,
    allowCustom: Boolean = false,
    counts: Map<String, Int> = emptyMap(),
    loading: Boolean = false,
    onRetry: (() -> Unit)? = null,
    emptyMessage: String = "گزینه‌ای برای انتخاب وجود ندارد.",
) {
    val focus = LocalFocusManager.current
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
        Text(label, style = AppTypography.labelSmall, color = DfThemeColors.textSecondary(),
            fontWeight = FontWeight.SemiBold)
        Surface(
            onClick = { focus.clearFocus(); onToggle() },
            modifier = Modifier.fillMaxWidth(),
            shape = AppShapes.Field,
            color = DfThemeColors.surfaceVariant().copy(alpha = 0.35f),
            border = FilingChrome.border(emphasized = expanded || value.isNotBlank()),
        ) {
            Row(
                Modifier.fillMaxWidth().heightIn(min = 52.dp).padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(DfIcons.MapPin, contentDescription = null, modifier = Modifier.size(19.dp),
                    tint = if (value.isNotBlank()) DfThemeColors.primary() else DfThemeColors.textMuted())
                Text(
                    value.ifBlank {
                        if (options.isEmpty()) "همه ${label}‌ها"
                        else "همه ${label}‌ها (${DateUtils.toPersianDigits(options.size.toString())})"
                    },
                    modifier = Modifier.weight(1f),
                    style = AppTypography.bodyDescription,
                    color = if (value.isNotBlank()) DfThemeColors.textPrimary() else DfThemeColors.textMuted(),
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
                Icon(if (expanded) DfIcons.ChevronUp else DfIcons.ChevronDown,
                    contentDescription = if (expanded) "بستن فهرست $label" else "باز کردن فهرست $label",
                    tint = DfThemeColors.textSecondary(), modifier = Modifier.size(20.dp))
            }
        }
        if (expanded) {
            var query by remember { mutableStateOf("") }
            val matches = remember(options, query) { matchingListingLocations(options, query) }
            val pick: (String) -> Unit = { focus.clearFocus(); onSelect(it) }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = FilingChrome.shapeSmall,
                color = FilingChrome.surface(),
                border = FilingChrome.border(emphasized = true),
            ) {
                Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                    DfTextField(
                        value = query, onValueChange = { query = it },
                        placeholder = "جستجوی $label…",
                        leadingIcon = { Icon(DfIcons.Search, contentDescription = null, tint = DfThemeColors.textMuted()) },
                    )
                    LocationOptionRow("همه ${label}‌ها", value.isBlank()) { pick("") }
                    if (loading && options.isEmpty()) {
                        androidx.compose.material3.LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        Text("در حال دریافت فهرست خیابان‌ها…", style = AppTypography.meta, color = DfThemeColors.textSecondary())
                    } else if (matches.isNotEmpty()) {
                        Text(
                            "${DateUtils.toPersianDigits(matches.size.toString())} گزینه",
                            style = AppTypography.labelSmall, color = DfThemeColors.textMuted(),
                            modifier = Modifier.padding(horizontal = 8.dp),
                        )
                        LazyColumn(
                            modifier = Modifier.fillMaxWidth().heightIn(max = 224.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            items(matches, key = { it }) { name ->
                                val count = counts[name]
                                val title = if (count != null) "$name (${DateUtils.toPersianDigits(count.toString())} مورد)" else name
                                LocationOptionRow(title, value == name) { pick(name) }
                            }
                        }
                    } else {
                        Text(
                            if (query.isBlank()) emptyMessage else "نتیجه‌ای برای این جستجو یافت نشد.",
                            style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary(),
                            modifier = Modifier.padding(8.dp),
                        )
                    }
                    if (!loading && options.isEmpty() && onRetry != null) {
                        ir.divarfiling.mobile.core.design.components.DfGlassTextButton(text = "تلاش مجدد", onClick = onRetry, compact = true)
                    }
                    val custom = query.trim()
                    if (allowCustom && custom.isNotBlank() && matches.none { locationSearchKey(it) == locationSearchKey(custom) }) {
                        LocationOptionRow("جستجو با «$custom»", false) { pick(custom) }
                    }
                }
            }
        }
    }
}

@Composable
private fun LocationOptionRow(text: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = AppShapes.Field,
        color = if (selected) DfThemeColors.primary().copy(alpha = 0.10f) else FilingChrome.surface(),
    ) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 44.dp).padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text, modifier = Modifier.weight(1f), style = AppTypography.bodyDescription,
                color = if (selected) DfThemeColors.primary() else DfThemeColors.textPrimary(),
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal)
            if (selected) Icon(DfIcons.Check, contentDescription = "انتخاب شده",
                tint = DfThemeColors.primary(), modifier = Modifier.size(18.dp))
        }
    }
}
