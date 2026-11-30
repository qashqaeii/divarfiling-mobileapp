package ir.divarfiling.mobile.core.design.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppElevations
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.DfIcons

/**
 * Shared Quiet Luxury dropdown chrome — overflow (⋮) and filter expanders.
 */
@Composable
fun DfPremiumDropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    offset: DpOffset = DpOffset(0.dp, 6.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val isDark = DfThemeColors.isDark()
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        modifier = modifier.widthIn(min = 208.dp, max = 336.dp),
        offset = offset,
        shape = AppShapes.Card,
        containerColor = DfThemeColors.surface(),
        tonalElevation = AppElevations.none,
        shadowElevation = AppElevations.subtle,
        border = BorderStroke(
            width = 1.dp,
            color = DfThemeColors.outlineSubtle().copy(alpha = if (isDark) 0.55f else 0.72f),
        ),
        content = content,
    )
}

@Composable
fun DfPremiumDropdownMenuItem(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    destructive: Boolean = false,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
) {
    val contentColor = when {
        !enabled -> DfThemeColors.textMuted()
        destructive -> DfThemeColors.error()
        selected -> DfThemeColors.onPrimaryContainer()
        else -> DfThemeColors.textPrimary()
    }
    DropdownMenuItem(
        text = {
            Text(
                text = text,
                style = AppTypography.bodyDescription,
                fontWeight = if (selected || destructive) FontWeight.SemiBold else FontWeight.Medium,
                color = contentColor,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
        },
        onClick = onClick,
        modifier = modifier
            .padding(horizontal = 6.dp, vertical = 2.dp)
            .clip(AppShapes.Chip)
            .defaultMinSize(minHeight = 48.dp)
            .semantics { this.selected = selected }
            .then(if (selected && enabled && !destructive) {
                Modifier.background(DfThemeColors.primaryContainer())
            } else Modifier),
        leadingIcon = leadingIcon?.let { icon ->
            {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(18.dp),
                )
            }
        },
        trailingIcon = if (selected) {
            { Icon(DfIcons.Check, contentDescription = null, tint = contentColor, modifier = Modifier.size(18.dp)) }
        } else null,
        enabled = enabled,
        colors = MenuDefaults.itemColors(
            textColor = contentColor,
            leadingIconColor = contentColor,
            disabledTextColor = DfThemeColors.textMuted(),
            disabledLeadingIconColor = DfThemeColors.textMuted(),
        ),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 9.dp),
    )
}
