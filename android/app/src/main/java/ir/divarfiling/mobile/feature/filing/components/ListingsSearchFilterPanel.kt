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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfSoftChip
import ir.divarfiling.mobile.core.design.components.DfTextButton
import ir.divarfiling.mobile.core.design.components.dfReveal
import ir.divarfiling.mobile.core.design.components.rememberDfPressScale
import ir.divarfiling.mobile.core.design.components.rememberDfReveal
import ir.divarfiling.mobile.core.network.SavedFilterDto
import ir.divarfiling.mobile.feature.filing.ListingFilterState
import ir.divarfiling.mobile.feature.filing.ListingSortOptions
import ir.divarfiling.mobile.feature.filing.ListingQuickFilter
import ir.divarfiling.mobile.feature.filing.ListingSourceStatusOptions

@Composable
fun ListingsSearchFilterPanel(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    activeFilterCount: Int,
    onOpenFilters: () -> Unit,
    activeFilterChips: @Composable (() -> Unit)? = null,
    savedFiltersSlot: @Composable (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val reveal = rememberDfReveal(index = 3)
    val hasActive = query.isNotBlank() || activeFilterCount > 0
    val focus = LocalFocusManager.current
    if (compact) {
        Column(Modifier.fillMaxWidth().padding(horizontal = AppSpacing.screenHorizontal),
            verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                ListingsSearchField(query, onQueryChange, "عنوان، محله، خیابان، کد آگهی…", onSearch, Modifier.weight(1f))
                ListingsFilterCta(activeFilterCount) { focus.clearFocus(); onOpenFilters() }
            }
            activeFilterChips?.invoke()
            savedFiltersSlot?.invoke()
        }
        return
    }
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = AppSpacing.screenHorizontal)
            .dfReveal(reveal),
        shape = FilingChrome.shape,
        color = FilingChrome.surface(),
        border = FilingChrome.border(emphasized = hasActive),
        shadowElevation = if (hasActive) FilingChrome.elevationRaised else FilingChrome.elevation,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "جستجو و فیلتر",
                        style = AppTypography.cardTitle,
                        fontWeight = FontWeight.Bold,
                        color = DfThemeColors.textPrimary(),
                    )
                    Text(
                        text = if (activeFilterCount > 0) {
                            "${DateUtils.toPersianDigits(activeFilterCount.toString())} فیلتر فعال"
                        } else {
                            "جستجوی سریع یا فیلتر حرفه‌ای"
                        },
                        style = AppTypography.labelSmall,
                        color = DfThemeColors.textMuted(),
                    )
                }
                if (activeFilterCount > 0) {
                    Surface(
                        shape = AppShapes.Chip,
                        color = DfThemeColors.primary().copy(alpha = 0.12f),
                        border = FilingChrome.border(emphasized = true),
                    ) {
                        Text(
                            text = DateUtils.toPersianDigits(activeFilterCount.toString()),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            style = AppTypography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = DfThemeColors.primary(),
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ListingsSearchField(
                    query = query,
                    onQueryChange = onQueryChange,
                    placeholder = "عنوان، محله، خیابان…",
                    onSearch = onSearch,
                    modifier = Modifier.weight(1f),
                )
                ListingsFilterCta(
                    activeFilterCount = activeFilterCount,
                    onClick = onOpenFilters,
                )
            }
            savedFiltersSlot?.invoke()
            activeFilterChips?.invoke()
        }
    }
}

@Composable
private fun ListingsFilterCta(
    activeFilterCount: Int,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val press = rememberDfPressScale(interaction)
    val active = activeFilterCount > 0
    Surface(
        onClick = onClick,
        shape = AppShapes.Field,
        color = if (active) DfThemeColors.primary() else FilingChrome.surface(),
        border = if (active) null else FilingChrome.border(emphasized = true),
        shadowElevation = if (active) FilingChrome.elevation else 0.dp,
        interactionSource = interaction,
        modifier = Modifier
            .defaultMinSize(minWidth = 52.dp, minHeight = 50.dp)
            .graphicsLayer {
                scaleX = press
                scaleY = press
            },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = DfIcons.SlidersHorizontal,
                contentDescription = "فیلتر حرفه‌ای",
                tint = if (active) Color.White else DfThemeColors.primary(),
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = if (active) {
                    DateUtils.toPersianDigits(activeFilterCount.toString())
                } else {
                    "فیلتر"
                },
                style = AppTypography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (active) Color.White else DfThemeColors.primary(),
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun ListingsSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    onSearch: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val focusManager = LocalFocusManager.current
    val borderColor by animateColorAsState(
        targetValue = when {
            focused -> DfThemeColors.primary().copy(alpha = 0.42f)
            query.isNotBlank() -> DfThemeColors.primary().copy(alpha = 0.26f)
            else -> DfThemeColors.outlineSubtle().copy(
                alpha = if (DfThemeColors.isDark()) 0.55f else 0.7f,
            )
        },
        animationSpec = tween(200, easing = FastOutSlowInEasing),
        label = "listingsSearchBorder",
    )
    val fieldBg by animateColorAsState(
        targetValue = if (focused) {
            DfThemeColors.surfaceVariant().copy(alpha = 0.58f)
        } else {
            DfThemeColors.surfaceVariant().copy(alpha = 0.4f)
        },
        animationSpec = tween(200, easing = FastOutSlowInEasing),
        label = "listingsSearchBg",
    )
    Row(
        modifier = modifier
            .defaultMinSize(minHeight = 50.dp)
            .border(1.dp, borderColor, AppShapes.Field)
            .background(fieldBg, AppShapes.Field)
            .padding(horizontal = 12.dp, vertical = 12.dp),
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
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(
                onSearch = {
                    focusManager.clearFocus()
                    onSearch()
                },
            ),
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
            Icon(
                imageVector = DfIcons.X,
                contentDescription = "پاک کردن",
                tint = DfThemeColors.textMuted(),
                modifier = Modifier
                    .size(16.dp)
                    .clickable {
                        onQueryChange("")
                        onSearch()
                    },
            )
        }
    }
}

@Composable
fun ListingsActiveFilterChips(
    filters: ListingFilterState,
    formatPrice: (Long) -> String,
    onClear: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    if (filters.activeCount(includeSort = true) == 0) return

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            filters.priceMin?.let { ActiveFilterChip("از ${formatPrice(it)}") }
            filters.priceMax?.let { ActiveFilterChip("تا ${formatPrice(it)}") }
            filters.areaMin?.let { ActiveFilterChip("متراژ از ${DateUtils.toPersianDigits(it.toString())}") }
            filters.areaMax?.let { ActiveFilterChip("متراژ تا ${DateUtils.toPersianDigits(it.toString())}") }
            if (filters.rooms.isNotBlank()) {
                ActiveFilterChip("${DateUtils.toPersianDigits(filters.rooms)} اتاق")
            }
            if (filters.neighborhood.isNotBlank()) ActiveFilterChip("محله: ${filters.neighborhood}")
            if (filters.street.isNotBlank()) ActiveFilterChip("خیابان: ${filters.street}")
            if (filters.token.isNotBlank()) ActiveFilterChip("شناسه: ${filters.token}")
            if (filters.description.isNotBlank()) ActiveFilterChip("توضیحات: ${filters.description}")
            if (filters.tag.isNotBlank()) ActiveFilterChip("برچسب: ${filters.tag}")
            if (filters.sourceStatus.isNotBlank()) {
                val status = ListingSourceStatusOptions.firstOrNull { it.first == filters.sourceStatus }?.second
                if (status != null) ActiveFilterChip(status)
            }
            filters.yearMin?.let { ActiveFilterChip("سال از ${DateUtils.toPersianDigits(it.toString())}") }
            filters.yearMax?.let { ActiveFilterChip("سال تا ${DateUtils.toPersianDigits(it.toString())}") }
            if (filters.parking == "1") ActiveFilterChip("پارکینگ")
            if (filters.elevator == "1") ActiveFilterChip("آسانسور")
            if (filters.storage == "1") ActiveFilterChip("انباری")
            when (filters.consultant) {
                "1" -> ActiveFilterChip("مشاور")
                "0" -> ActiveFilterChip("شخصی")
                "genuine_personal" -> ActiveFilterChip("مالک واقعی")
                "disguised", "disguised_consultant" -> ActiveFilterChip("مشاور پنهان")
            }
            when (filters.value) {
                "below" -> ActiveFilterChip("زیر ارزش")
                "fair" -> ActiveFilterChip("منصفانه")
                "above" -> ActiveFilterChip("بالای ارزش")
            }
            ListingQuickFilter.values().filter { it != ListingQuickFilter.UNIQUE && it.isSelected(filters) }.forEach { ActiveFilterChip(it.label) }
            filters.depositMin?.let { ActiveFilterChip("ودیعه از ${formatPrice(it)}") }
            filters.depositMax?.let { ActiveFilterChip("ودیعه تا ${formatPrice(it)}") }
            filters.rentMin?.let { ActiveFilterChip("اجاره از ${formatPrice(it)}") }
            filters.rentMax?.let { ActiveFilterChip("اجاره تا ${formatPrice(it)}") }
            if (filters.sort.isNotBlank()) {
                val label = ListingSortOptions.firstOrNull { it.first == filters.sort }?.second ?: filters.sort
                ActiveFilterChip("مرتب: $label")
            }
        }
        if (onClear != null) {
            DfTextButton(text = "پاک‌سازی فیلترها", onClick = onClear, compact = true)
        }
    }
}

@Composable
private fun ActiveFilterChip(text: String) {
    Surface(
        shape = AppShapes.Chip,
        color = DfThemeColors.primary().copy(alpha = 0.1f),
        border = FilingChrome.border(emphasized = true),
    ) {
        Text(
            text = text,
            style = AppTypography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = DfThemeColors.primary(),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            maxLines = 1,
        )
    }
}

@Composable
fun SavedFiltersChipRow(
    filters: List<SavedFilterDto>,
    activeId: Long?,
    onSelect: (SavedFilterDto) -> Unit,
    onPin: (Long) -> Unit,
    onDelete: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (filters.isEmpty()) return
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
    ) {
        Text(
            "فیلترهای ذخیره‌شده",
            style = AppTypography.labelSmall,
            color = DfThemeColors.textSecondary(),
            fontWeight = FontWeight.SemiBold,
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            filters.forEach { filter ->
                val selected = filter.id == activeId
                val label = buildString {
                    if (filter.isPinned) append("★ ")
                    append(filter.name)
                    if (filter.newCount > 0) {
                        append(" +")
                        append(DateUtils.toPersianDigits(filter.newCount.toString()))
                    }
                }
                DfSoftChip(
                    text = label,
                    selected = selected,
                    onClick = { onSelect(filter) },
                )
            }
        }
        if (activeId != null) {
            Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                DfTextButton(text = "سنجاق", onClick = { onPin(activeId) }, compact = true)
                DfTextButton(text = "حذف", onClick = { onDelete(activeId) }, compact = true)
            }
        }
    }
}
