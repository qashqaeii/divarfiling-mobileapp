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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.*

/** Content owns its padding; avoid the double inset of nested premium cards. */
@Composable
fun DfFeatureCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Surface(modifier = modifier.fillMaxWidth().dfMotionReveal(DfRevealPattern.SoftScale), shape = AppShapes.Card,
        color = DfThemeColors.surface(), border = BorderStroke(1.dp, DfThemeColors.cardOutline()),
        tonalElevation = 0.dp) { DfRevealContent(content) }
}

@Composable
fun DfFeatureAction(text: String, onClick: () -> Unit, modifier: Modifier = Modifier,
    enabled: Boolean = true, loading: Boolean = false, secondary: Boolean = false,
    icon: ImageVector? = null) {
    DfUnifiedButton(text, onClick, modifier, if (secondary) DfButtonKind.Secondary else DfButtonKind.Primary,
        enabled = enabled && !loading, loading = loading, compact = true, icon = icon)
}

@Composable
fun DfFeatureSheetActions(primaryText: String, onPrimary: () -> Unit, primaryEnabled: Boolean = true,
    isSubmitting: Boolean = false, secondaryText: String = "بستن", onSecondary: () -> Unit) {
    DfUnifiedSheetActions(primaryText, onPrimary, primaryEnabled = primaryEnabled, isSubmitting = isSubmitting,
        secondaryText = secondaryText, onSecondary = onSecondary)
}

@Composable
fun DfFeatureHeader(title: String, subtitle: String, onBack: () -> Unit, onRefresh: (() -> Unit)? = null,
    refreshing: Boolean = false, headerAction: @Composable (() -> Unit)? = null) {
    Surface(color = DfThemeColors.surface()) {
        Column(Modifier.fillMaxWidth().statusBarsPadding()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = AppSpacing.sm, vertical = AppSpacing.xxs),
                verticalAlignment = Alignment.CenterVertically) {
                DfHubBackButton(onClick = onBack, compact = true)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(title, modifier = Modifier.dfMotionReveal(DfRevealPattern.Split, 0), style = AppTypography.sectionTitle, color = DfThemeColors.textPrimary(), maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text(subtitle, modifier = Modifier.dfMotionReveal(DfRevealPattern.Split, 1), style = AppTypography.meta, color = DfThemeColors.textSecondary(), maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
                headerAction?.invoke()
                if (onRefresh != null) IconButton(onClick = onRefresh, enabled = !refreshing, modifier = Modifier.size(DfHeaderMetrics.actionTouchSize)) {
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
        danger -> DfThemeColors.onError()
        warning -> DfThemeColors.onWarning()
        positive -> DfThemeColors.onSuccess()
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
    BoxWithConstraints(Modifier.fillMaxWidth().dfMotionReveal(DfRevealPattern.Progressive)) {
        val compact = maxWidth.value / LocalDensity.current.fontScale.coerceAtLeast(1f) < 280f
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            icon?.let { Icon(it, null, Modifier.size(19.dp), tint = DfThemeColors.primary()) }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, style = AppTypography.sectionTitle, color = DfThemeColors.textPrimary())
                if (compact) detail?.let { Text(it, style = AppTypography.meta, color = DfThemeColors.textSecondary()) }
            }
            if (!compact) detail?.let {
                Text(it, Modifier.widthIn(max = 112.dp), style = AppTypography.meta, color = DfThemeColors.textSecondary())
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DfFeatureFilter(selected: Boolean, onClick: () -> Unit, label: String, modifier: Modifier = Modifier, enabled: Boolean = true) {
    FilterChip(selected = selected, onClick = onClick, enabled = enabled, modifier = modifier,
        label = { Text(label, style = AppTypography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DfThemeColors.primaryContainer(),
            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer, labelColor = DfThemeColors.textSecondary()))
}

@Composable
fun DfFeatureSearch(value: String, onValueChange: (String) -> Unit, placeholder: String, onSearch: (String) -> Unit) {
    val focus = LocalFocusManager.current
    val submit = { focus.clearFocus(); onSearch(value.trim()) }
    DfStableOutlinedTextField(value = value, onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(), singleLine = true, shape = AppShapes.CardSmall,
        placeholder = { Text(placeholder, style = AppTypography.bodyDescription) },
        leadingIcon = { Icon(DfIcons.Search, null, tint = DfThemeColors.textSecondary()) },
        trailingIcon = {
            Row {
                if (value.isNotEmpty()) IconButton(onClick = { onValueChange(""); focus.clearFocus(); onSearch("") }) { Icon(DfIcons.X, "پاک کردن") }
                IconButton(onClick = submit) { Icon(DfIcons.ArrowRight, "جست‌وجو", tint = DfThemeColors.textSecondary()) }
            }
        }, keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search), keyboardActions = KeyboardActions(onSearch = { submit() }),
        colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = DfThemeColors.surface(), unfocusedContainerColor = DfThemeColors.surface(),
            focusedBorderColor = DfThemeColors.primary(), unfocusedBorderColor = DfThemeColors.outlineSubtle()))
}
