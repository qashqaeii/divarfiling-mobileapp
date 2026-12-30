package ir.divarfiling.mobile.core.design.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppElevations
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.components.DfGlassTextButton

@Composable
fun DfSearchFilterPanel(
    modifier: Modifier = Modifier,
    title: String = "",
    query: String? = null,
    onQueryChange: ((String) -> Unit)? = null,
    onSearch: (() -> Unit)? = null,
    searchPlaceholder: String = "جستجو…",
    footer: @Composable (() -> Unit)? = null,
    filters: (@Composable () -> Unit)? = null,
) {
    val showSearch = query != null && onQueryChange != null
    val showFilters = filters != null

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = AppSpacing.screenHorizontal),
        shape = AppShapes.Card,
        color = DfThemeColors.surface(),
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
        shadowElevation = AppElevations.none,
        tonalElevation = AppElevations.none,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.sm, vertical = AppSpacing.xs),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        ) {
            if (title.isNotBlank()) {
                Text(
                    text = title,
                    style = AppTypography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = DfThemeColors.textSecondary(),
                )
            }

            if (query != null && onQueryChange != null) {
                DfPanelSearchField(
                    query = query.orEmpty(),
                    onQueryChange = onQueryChange,
                    placeholder = searchPlaceholder,
                    onSearch = onSearch,
                )
            }

            if (showSearch && showFilters) {
                HorizontalDivider(color = DfThemeColors.outlineSubtle())
            }

            filters?.invoke()

            if (footer != null) {
                if (showFilters || showSearch || title.isNotBlank()) {
                    HorizontalDivider(color = DfThemeColors.outlineSubtle())
                }
                footer()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DfPanelSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    onSearch: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    var focused by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    var editor by remember { mutableStateOf(TextFieldValue(query, TextRange(query.length))) }
    val observedEditor = editor
    val current = reconcileEditor(observedEditor, query)
    SideEffect {
        if (editor == observedEditor && observedEditor != current) editor = current
    }
    val submitSearch: () -> Unit = {
        onSearch?.invoke()
        focusManager.clearFocus()
    }
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = AppShapes.Field,
        color = DfThemeColors.surfaceVariant(),
        shadowElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = if (compact) 48.dp else 52.dp)
                .border(1.dp, if (focused) DfThemeColors.primary() else DfThemeColors.outline(), AppShapes.Field)
                .padding(horizontal = if (compact) 2.dp else AppSpacing.sm, vertical = if (compact) 0.dp else 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        ) {
            if (compact && onSearch != null) {
                IconButton(onClick = submitSearch, modifier = Modifier.size(48.dp)) {
                    Icon(DfIcons.Search, contentDescription = "جستجو",
                        tint = DfThemeColors.textSecondary(), modifier = Modifier.size(20.dp))
                }
            } else {
                Icon(
                    imageVector = DfIcons.Search,
                    contentDescription = null,
                    tint = DfThemeColors.textSecondary(),
                    modifier = Modifier.size(18.dp),
                )
            }
            BasicTextField(
                value = current,
                onValueChange = { incoming ->
                    val edit = resolveEditorEdit(editor, incoming, KeyboardType.Text)
                    editor = edit.value
                    if (edit.changedText) onQueryChange(edit.value.text)
                },
                visualTransformation = VisualTransformation.None,
                modifier = Modifier.weight(1f)
                    .onFocusChanged { focused = it.isFocused }
                    .semantics { contentDescription = placeholder },
                textStyle = AppTypography.bodyDescription.copy(color = DfThemeColors.textPrimary()),
                singleLine = true,
                cursorBrush = SolidColor(DfThemeColors.primary()),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { submitSearch() }),
                decorationBox = { inner ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (query.isEmpty()) {
                            Text(
                                text = placeholder,
                                style = AppTypography.bodyDescription,
                                color = DfThemeColors.textSecondary(),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        inner()
                    }
                },
            )
            if (query.isNotEmpty()) {
                IconButton(onClick = { editor = TextFieldValue(""); onQueryChange("") }, modifier = Modifier.size(48.dp)) {
                    Icon(DfIcons.X, contentDescription = "پاک کردن جستجو", tint = DfThemeColors.textSecondary(), modifier = Modifier.size(18.dp))
                }
            }
            if (!compact && query.isNotBlank() && onSearch != null) {
                DfGlassTextButton(
                    text = "جستجو",
                    onClick = submitSearch,
                    compact = true,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DfFilterDropdown(
    label: String,
    options: List<String>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                .clip(AppShapes.CardSmall)
                .border(1.dp, DfThemeColors.outline(), AppShapes.CardSmall)
                .defaultMinSize(minHeight = 48.dp)
                .clickable(role = Role.Button) { expanded = !expanded }
                .semantics { stateDescription = if (expanded) "باز" else "بسته" }
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
                Text(
                    text = label,
                    style = AppTypography.labelSmall,
                    color = DfThemeColors.textPrimary(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Icon(
                    imageVector = if (expanded) DfIcons.ChevronUp else DfIcons.ChevronDown,
                    contentDescription = null,
                    tint = DfThemeColors.textSecondary(),
                modifier = Modifier.size(14.dp),
            )
        }
        DfPremiumDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DfPremiumDropdownMenuItem(
                    text = option,
                    selected = option == label,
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
fun DfFilterDropdownRow(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        content = { content() },
    )
}

@Composable
fun DfFilterChipSection(
    label: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.xxs),
    ) {
        Text(
            text = label,
            style = AppTypography.labelSmall,
            color = DfThemeColors.textSecondary(),
            fontWeight = FontWeight.Medium,
        )
        content()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DfFilterApplyButton(
    label: String = "اعمال فیلتر",
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    DfUnifiedButton(label, onClick, modifier, compact = true, icon = DfIcons.SlidersHorizontal)
}
