package ir.divarfiling.mobile.feature.crm.components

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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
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
import ir.divarfiling.mobile.core.design.components.DfPremiumDropdownMenu
import ir.divarfiling.mobile.core.design.components.DfPremiumDropdownMenuItem
import ir.divarfiling.mobile.core.design.components.DfTextButton
import ir.divarfiling.mobile.core.design.components.dfReveal
import ir.divarfiling.mobile.core.design.components.rememberDfPressScale
import ir.divarfiling.mobile.core.design.components.rememberDfReveal
import ir.divarfiling.mobile.feature.filing.components.FilingChrome

@Composable
fun ContactsSearchFilterPanel(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    priorities: List<String>,
    statuses: List<String>,
    types: List<String>,
    selectedPriority: String,
    selectedStatus: String,
    selectedType: String,
    onPriorityChange: (String) -> Unit,
    onStatusChange: (String) -> Unit,
    onTypeChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val reveal = rememberDfReveal(index = 4)
    val filterActiveCount = listOf(
        selectedType != ContactsFilters.ALL_TYPES,
        selectedStatus != ContactsFilters.ALL_STATUSES,
        selectedPriority != ContactsFilters.ALL_PRIORITIES,
    ).count { it }
    val activeCount = filterActiveCount + if (query.isNotBlank()) 1 else 0
    val hasActive = activeCount > 0

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = AppSpacing.screenHorizontal)
            .dfReveal(reveal),
        shape = FilingChrome.shape,
        color = FilingChrome.surface(),
        shadowElevation = FilingChrome.elevation,
        border = androidx.compose.foundation.BorderStroke(
            0.7.dp,
            if (hasActive) DfThemeColors.primary().copy(alpha = 0.20f)
            else DfThemeColors.outlineSubtle().copy(alpha = 0.35f),
        ),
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
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = "جستجو و فیلتر",
                        style = AppTypography.cardTitle,
                        fontWeight = FontWeight.Bold,
                        color = DfThemeColors.textPrimary(),
                    )
                    Text(
                        text = if (hasActive) {
                            "${DateUtils.toPersianDigits(activeCount.toString())} معیار فعال"
                        } else {
                            "جستجوی سریع یا فیلتر حرفه‌ای"
                        },
                        style = AppTypography.meta,
                        color = DfThemeColors.textMuted(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (hasActive) {
                    Surface(
                        shape = AppShapes.Chip,
                        color = DfThemeColors.primary().copy(alpha = 0.12f),
                        shadowElevation = 0.dp,
                    ) {
                        Text(
                            text = DateUtils.toPersianDigits(activeCount.toString()),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            style = AppTypography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = DfThemeColors.primary(),
                        )
                    }
                }
            }

            ContactsSearchField(
                query = query,
                onQueryChange = onQueryChange,
                placeholder = "نام، تلفن، شرکت…",
                onSearch = onSearch,
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "فیلتر سریع",
                    style = AppTypography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = DfThemeColors.textSecondary(),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ContactsFilterChip(
                        category = "نقش",
                        value = selectedType,
                        allValue = ContactsFilters.ALL_TYPES,
                        selected = selectedType != ContactsFilters.ALL_TYPES,
                        onSelect = onTypeChange,
                        options = types,
                    )
                    ContactsFilterChip(
                        category = "وضعیت",
                        value = selectedStatus,
                        allValue = ContactsFilters.ALL_STATUSES,
                        selected = selectedStatus != ContactsFilters.ALL_STATUSES,
                        onSelect = onStatusChange,
                        options = statuses,
                    )
                    ContactsFilterChip(
                        category = "اولویت",
                        value = selectedPriority,
                        allValue = ContactsFilters.ALL_PRIORITIES,
                        selected = selectedPriority != ContactsFilters.ALL_PRIORITIES,
                        onSelect = onPriorityChange,
                        options = priorities,
                    )
                }
                if (filterActiveCount > 0 || query.isNotBlank()) {
                    DfTextButton(
                        text = "پاک‌سازی فیلترها",
                        onClick = {
                            if (query.isNotBlank()) {
                                onQueryChange("")
                                onSearch()
                            }
                            if (selectedType != ContactsFilters.ALL_TYPES) {
                                onTypeChange(ContactsFilters.ALL_TYPES)
                            }
                            if (selectedStatus != ContactsFilters.ALL_STATUSES) {
                                onStatusChange(ContactsFilters.ALL_STATUSES)
                            }
                            if (selectedPriority != ContactsFilters.ALL_PRIORITIES) {
                                onPriorityChange(ContactsFilters.ALL_PRIORITIES)
                            }
                        },
                        compact = true,
                    )
                }
            }
        }
    }
}

@Composable
private fun ContactsSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    onSearch: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val focusManager = LocalFocusManager.current
    val borderColor by animateColorAsState(
        targetValue = when {
            focused -> DfThemeColors.primary().copy(alpha = 0.42f)
            query.isNotBlank() -> DfThemeColors.primary().copy(alpha = 0.26f)
            else -> DfThemeColors.outlineSubtle().copy(
                alpha = if (DfThemeColors.isDark()) 0.45f else 0.55f,
            )
        },
        animationSpec = tween(200, easing = FastOutSlowInEasing),
        label = "contactsSearchBorder",
    )
    val fieldBg by animateColorAsState(
        targetValue = if (focused) {
            DfThemeColors.surfaceVariant().copy(alpha = 0.58f)
        } else {
            DfThemeColors.surfaceVariant().copy(alpha = 0.40f)
        },
        animationSpec = tween(200, easing = FastOutSlowInEasing),
        label = "contactsSearchBg",
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 50.dp)
            .border(0.7.dp, borderColor, AppShapes.Field)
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
private fun ContactsFilterChip(
    category: String,
    value: String,
    allValue: String,
    options: List<String>,
    selected: Boolean,
    onSelect: (String) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val interaction = remember { MutableInteractionSource() }
    val pressScale = rememberDfPressScale(interaction)
    val label = if (selected) value else category
    val bg by animateColorAsState(
        targetValue = if (selected) {
            DfThemeColors.primary().copy(alpha = 0.12f)
        } else {
            DfThemeColors.surfaceVariant().copy(alpha = 0.48f)
        },
        animationSpec = tween(200, easing = FastOutSlowInEasing),
        label = "contactsFilterChipBg",
    )
    val content by animateColorAsState(
        targetValue = if (selected) DfThemeColors.primary() else DfThemeColors.textSecondary(),
        animationSpec = tween(200, easing = FastOutSlowInEasing),
        label = "contactsFilterChipContent",
    )

    Box {
        Surface(
            onClick = { expanded = true },
            shape = AppShapes.Chip,
            color = bg,
            shadowElevation = 0.dp,
            border = androidx.compose.foundation.BorderStroke(
                0.7.dp,
                if (selected) DfThemeColors.primary().copy(alpha = 0.20f)
                else DfThemeColors.outlineSubtle().copy(alpha = 0.40f),
            ),
            interactionSource = interaction,
            modifier = Modifier
                .defaultMinSize(minHeight = 40.dp)
                .graphicsLayer {
                    scaleX = pressScale
                    scaleY = pressScale
                },
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = label,
                    style = AppTypography.labelSmall,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = content,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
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
                val optionLabel = if (option == allValue) "همه · $category" else option
                DfPremiumDropdownMenuItem(
                    text = optionLabel,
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
