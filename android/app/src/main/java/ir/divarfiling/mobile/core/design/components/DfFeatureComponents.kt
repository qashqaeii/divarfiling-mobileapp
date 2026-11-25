package ir.divarfiling.mobile.core.design.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.*

/** Content owns its padding; avoid the double inset of nested premium cards. */
@Composable
fun DfFeatureCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Surface(modifier = modifier.fillMaxWidth(), shape = AppShapes.Card,
        color = DfThemeColors.surface(), border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
        tonalElevation = 0.dp) { content() }
}

@Composable
fun DfFeatureAction(text: String, onClick: () -> Unit, modifier: Modifier = Modifier,
    enabled: Boolean = true, loading: Boolean = false, secondary: Boolean = false,
    icon: ImageVector? = null) {
    val dark = DfThemeColors.isDark()
    val foreground = if (dark) Color(0xFF17112B) else Color.White
    val content: @Composable RowScope.() -> Unit = {
        if (loading) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp,
            color = if (secondary) DfThemeColors.primary() else foreground)
        else {
            icon?.let { Icon(it, null, Modifier.size(17.dp)); Spacer(Modifier.width(6.dp)) }
            Text(text, style = AppTypography.labelLarge, fontWeight = FontWeight.SemiBold)
        }
    }
    if (secondary) OutlinedButton(onClick = onClick, modifier = modifier.defaultMinSize(minHeight = 48.dp),
        enabled = enabled && !loading, shape = AppShapes.Button,
        border = BorderStroke(1.dp, DfThemeColors.outline()),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = DfThemeColors.textPrimary()),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp), content = content)
    else Button(onClick = onClick, modifier = modifier.defaultMinSize(minHeight = 48.dp),
        enabled = enabled && !loading, shape = AppShapes.Button,
        colors = ButtonDefaults.buttonColors(containerColor = DfThemeColors.primary(), contentColor = foreground,
            disabledContainerColor = DfThemeColors.surfaceVariant(), disabledContentColor = DfThemeColors.textSecondary()),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp), content = content)
}

@Composable
fun DfFeatureSheetActions(primaryText: String, onPrimary: () -> Unit, primaryEnabled: Boolean = true,
    isSubmitting: Boolean = false, secondaryText: String = "بستن", onSecondary: () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        DfFeatureAction(primaryText, onPrimary, Modifier.weight(1f), enabled = primaryEnabled, loading = isSubmitting)
        DfFeatureAction(secondaryText, onSecondary, enabled = !isSubmitting, secondary = true)
    }
}

@Composable
fun DfFeatureHeader(title: String, subtitle: String, onBack: () -> Unit, onRefresh: (() -> Unit)? = null,
    refreshing: Boolean = false) {
    Surface(color = DfThemeColors.surface()) {
        Column(Modifier.fillMaxWidth().statusBarsPadding()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(DfIcons.ArrowRight, "بازگشت", tint = DfThemeColors.textPrimary()) }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(title, style = AppTypography.pageTitle, color = DfThemeColors.textPrimary(), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(subtitle, style = AppTypography.labelSmall, color = DfThemeColors.textSecondary(), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                if (onRefresh != null) IconButton(onClick = onRefresh, enabled = !refreshing) {
                    if (refreshing) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                    else Icon(DfIcons.RefreshCw, "تازه‌سازی", tint = DfThemeColors.primary())
                }
            }
            HorizontalDivider(color = DfThemeColors.outlineSubtle())
        }
    }
}

@Composable
fun DfFeatureStatus(label: String, positive: Boolean = false, danger: Boolean = false, warning: Boolean = false) {
    val color = when {
        danger -> DfThemeColors.error()
        warning -> if (DfThemeColors.isDark()) DfThemeColors.warning() else Color(0xFF8A5300)
        positive -> if (DfThemeColors.isDark()) DfThemeColors.success() else Color(0xFF12634A)
        else -> DfThemeColors.textSecondary()
    }
    val bg = when {
        danger -> DfThemeColors.errorContainer()
        warning -> DfThemeColors.warningContainer()
        positive -> DfThemeColors.successContainer()
        else -> DfThemeColors.surfaceVariant()
    }
    Surface(shape = AppShapes.Chip, color = bg) {
        Row(Modifier.padding(horizontal = 9.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Surface(Modifier.size(6.dp), shape = CircleShape, color = color) {}
            Text(label, style = AppTypography.labelSmall, color = color, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun DfFeatureSection(title: String, detail: String? = null, icon: ImageVector? = null) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        icon?.let { Icon(it, null, Modifier.size(19.dp), tint = DfThemeColors.primary()) }
        Text(title, Modifier.weight(1f), style = AppTypography.sectionTitle, color = DfThemeColors.textPrimary())
        detail?.let { Text(it, style = AppTypography.labelSmall, color = DfThemeColors.textSecondary()) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DfFeatureFilter(selected: Boolean, onClick: () -> Unit, label: String, modifier: Modifier = Modifier, enabled: Boolean = true) {
    FilterChip(selected = selected, onClick = onClick, enabled = enabled, modifier = modifier,
        label = { Text(label, style = AppTypography.labelLarge) },
        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DfThemeColors.primaryContainer(),
            selectedLabelColor = DfThemeColors.onPrimaryContainer(), labelColor = DfThemeColors.textSecondary()))
}

@Composable
fun DfFeatureSearch(value: String, onValueChange: (String) -> Unit, placeholder: String, onSearch: (String) -> Unit) {
    val focus = LocalFocusManager.current
    val submit = { focus.clearFocus(); onSearch(value.trim()) }
    OutlinedTextField(value = value, onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(), singleLine = true, shape = AppShapes.CardSmall,
        placeholder = { Text(placeholder, style = AppTypography.bodyDescription) },
        leadingIcon = { Icon(DfIcons.Search, null, tint = DfThemeColors.textSecondary()) },
        trailingIcon = {
            Row {
                if (value.isNotEmpty()) IconButton(onClick = { onValueChange(""); focus.clearFocus(); onSearch("") }) { Icon(DfIcons.X, "پاک کردن") }
                IconButton(onClick = submit) { Icon(DfIcons.ArrowRight, "جست‌وجو", tint = DfThemeColors.primary()) }
            }
        }, keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search), keyboardActions = KeyboardActions(onSearch = { submit() }),
        colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = DfThemeColors.surface(), unfocusedContainerColor = DfThemeColors.surface(),
            focusedBorderColor = DfThemeColors.primary(), unfocusedBorderColor = DfThemeColors.outlineSubtle()))
}
