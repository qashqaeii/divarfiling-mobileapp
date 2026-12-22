package ir.divarfiling.mobile.feature.crm.components

import ir.divarfiling.mobile.core.design.components.DfStableOutlinedTextField

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import ir.divarfiling.mobile.core.design.components.DfMaterialTextButton as TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfColors
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors

fun parseContactAreas(raw: String): LinkedHashSet<String> =
    raw.split(",", "،", "\n", ";")
        .map { it.trim() }
        .filter { it.isNotBlank() }
        .toCollection(LinkedHashSet())

fun serializeContactAreas(areas: Collection<String>): String =
    areas.map { it.trim() }.filter { it.isNotBlank() }.joinToString("، ")

@Composable
fun ContactAreasPickerField(
    label: String,
    value: String,
    catalogNeighborhoods: List<String>,
    enabled: Boolean,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    ContactLocationCatalogPicker(
        label = label,
        value = value,
        catalog = catalogNeighborhoods,
        enabled = enabled,
        onValueChange = onValueChange,
        unitLabel = "محله",
        hint = "از محله‌ها و مناطق فایلینگ و املاک من تیک بزنید یا محله دلخواه را به‌صورت تگ اضافه کنید.",
        searchPlaceholder = "جستجو در محله‌ها و مناطق…",
        customPlaceholder = "محله یا منطقه دلخواه…",
        emptyCatalogHint = "هنوز محله‌ای در فایلینگ یا املاک من ثبت نشده — محله دلخواه را با «افزودن» وارد کنید.",
        emptySelectedHint = "هنوز محله‌ای انتخاب نشده",
        modifier = modifier,
    )
}

@Composable
fun ContactStreetsPickerField(
    label: String = "اولویت خیابان‌ها",
    value: String,
    catalogStreets: List<String>,
    enabled: Boolean,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    ContactLocationCatalogPicker(
        label = label,
        value = value,
        catalog = catalogStreets,
        enabled = enabled,
        onValueChange = onValueChange,
        unitLabel = "خیابان",
        hint = "با انتخاب خیابان، پیشنهادها به همان خیابان‌ها محدود می‌شود. از لیست تیک بزنید یا خیابان دلخواه اضافه کنید.",
        searchPlaceholder = "جستجو در خیابان‌ها…",
        customPlaceholder = "خیابان دلخواه…",
        emptyCatalogHint = "هنوز خیابانی در فایلینگ یا املاک من ثبت نشده — خیابان دلخواه را با «افزودن» وارد کنید.",
        emptySelectedHint = "هنوز خیابانی انتخاب نشده",
        modifier = modifier,
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ContactLocationCatalogPicker(
    label: String,
    value: String,
    catalog: List<String>,
    enabled: Boolean,
    onValueChange: (String) -> Unit,
    unitLabel: String,
    hint: String,
    searchPlaceholder: String,
    customPlaceholder: String,
    emptyCatalogHint: String,
    emptySelectedHint: String,
    modifier: Modifier = Modifier,
) {
    val selected = remember(value) { parseContactAreas(value) }
    fun commit(next: Collection<String>) {
        onValueChange(serializeContactAreas(next))
    }

    var expanded by remember { mutableStateOf(false) }
    var search by remember { mutableStateOf("") }
    var customDraft by remember { mutableStateOf("") }
    val filteredCatalog = remember(search, catalog) {
        val q = search.trim()
        if (q.isBlank()) catalog
        else catalog.filter { it.contains(q, ignoreCase = true) }
    }
    val catalogScroll = rememberScrollState()

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = AppShapes.Card,
        color = DfThemeColors.surfaceVariant().copy(alpha = 0.45f),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        border = BorderStroke(0.7.dp, DfThemeColors.outlineSubtle().copy(alpha = 0.45f)),
    ) {
        Column(
            modifier = Modifier.padding(AppSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = label,
                        style = AppTypography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = DfThemeColors.textPrimary(),
                    )
                    Text(
                        text = if (selected.isEmpty()) emptySelectedHint else "${selected.size} $unitLabel انتخاب‌شده",
                        style = AppTypography.labelSmall,
                        color = if (selected.isEmpty()) DfThemeColors.textMuted() else DfColors.Purple,
                    )
                }
                Surface(
                    onClick = { expanded = !expanded },
                    enabled = enabled,
                    shape = AppShapes.Chip,
                    color = DfThemeColors.surface(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = if (expanded) DfIcons.ChevronUp else DfIcons.ChevronDown,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = DfThemeColors.textSecondary(),
                        )
                        Text(
                            text = if (expanded) "بستن" else "انتخاب",
                            style = AppTypography.labelSmall,
                            color = DfThemeColors.textSecondary(),
                        )
                    }
                }
            }

            Text(
                text = hint,
                style = MaterialTheme.typography.bodySmall,
                color = DfThemeColors.textMuted(),
            )

            if (selected.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    selected.forEach { item ->
                        Surface(
                            shape = AppShapes.Chip,
                            color = DfColors.Purple.copy(alpha = 0.10f),
                            border = BorderStroke(
                                0.7.dp,
                                DfColors.Purple.copy(alpha = 0.22f),
                            ),
                        ) {
                            Row(
                                modifier = Modifier.padding(start = 10.dp, end = 4.dp, top = 5.dp, bottom = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = item,
                                    style = AppTypography.labelSmall,
                                    color = DfColors.Purple,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .clickable(enabled = enabled) {
                                            commit(selected.filterNot { it == item })
                                        },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = DfIcons.X,
                                        contentDescription = "حذف",
                                        modifier = Modifier.size(12.dp),
                                        tint = DfColors.Purple,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut(),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                    DfStableOutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        enabled = enabled,
                        placeholder = { Text(searchPlaceholder) },
                        leadingIcon = {
                            Icon(
                                imageVector = DfIcons.Search,
                                contentDescription = null,
                                tint = DfThemeColors.textMuted(),
                            )
                        },
                        trailingIcon = {
                            if (search.isNotBlank()) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .clickable(enabled = enabled) { search = "" },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = DfIcons.X,
                                        contentDescription = "پاک کردن جستجو",
                                        modifier = Modifier.size(14.dp),
                                        tint = DfThemeColors.textMuted(),
                                    )
                                }
                            }
                        },
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        DfStableOutlinedTextField(
                            value = customDraft,
                            onValueChange = { customDraft = it },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            enabled = enabled,
                            placeholder = { Text(customPlaceholder) },
                        )
                        TextButton(
                            onClick = {
                                val custom = customDraft.trim()
                                if (custom.isBlank() || !enabled) return@TextButton
                                commit(selected + custom)
                                customDraft = ""
                            },
                            enabled = enabled && customDraft.trim().isNotBlank(),
                        ) {
                            Icon(
                                imageVector = DfIcons.Plus,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "افزودن",
                                modifier = Modifier.padding(start = 4.dp),
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = AppShapes.Card,
                        color = DfThemeColors.surface(),
                    ) {
                        when {
                            filteredCatalog.isEmpty() -> {
                                Text(
                                    text = if (catalog.isEmpty()) emptyCatalogHint else "$unitLabel‌ای با این جستجو یافت نشد.",
                                    modifier = Modifier.padding(AppSpacing.md),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = DfThemeColors.textMuted(),
                                )
                            }
                            else -> {
                                Column(
                                    modifier = Modifier
                                        .heightIn(max = 260.dp)
                                        .verticalScroll(catalogScroll),
                                ) {
                                    filteredCatalog.take(80).forEachIndexed { index, item ->
                                        val picked = item in selected
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable(enabled = enabled) {
                                                    commit(
                                                        if (picked) selected.filterNot { it == item }
                                                        else selected + item,
                                                    )
                                                }
                                                .padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Checkbox(
                                                checked = picked,
                                                onCheckedChange = {
                                                    if (!enabled) return@Checkbox
                                                    commit(
                                                        if (picked) selected.filterNot { it == item }
                                                        else selected + item,
                                                    )
                                                },
                                                enabled = enabled,
                                                colors = CheckboxDefaults.colors(
                                                    checkedColor = DfColors.Purple,
                                                    uncheckedColor = DfThemeColors.textMuted(),
                                                ),
                                            )
                                            Text(
                                                text = item,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = if (picked) FontWeight.SemiBold else FontWeight.Normal,
                                                color = if (picked) DfColors.Purple else DfThemeColors.textPrimary(),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f),
                                            )
                                        }
                                        if (index < filteredCatalog.take(80).lastIndex) {
                                            HorizontalDivider(
                                                color = DfThemeColors.outlineSubtle().copy(alpha = 0.55f),
                                                thickness = 0.5.dp,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
