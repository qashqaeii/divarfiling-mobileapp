package ir.divarfiling.mobile.core.design.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppElevations
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfThemeColors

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
        modifier = modifier.defaultMinSize(minWidth = 196.dp),
        offset = offset,
        shape = AppShapes.CardSmall,
        containerColor = DfThemeColors.surface().copy(alpha = if (isDark) 0.96f else 0.99f),
        tonalElevation = AppElevations.none,
        shadowElevation = AppElevations.floating,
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
        destructive -> DfThemeColors.error()
        selected -> DfThemeColors.primary()
        else -> DfThemeColors.textPrimary()
    }
    DropdownMenuItem(
        text = {
            Text(
                text = text,
                style = AppTypography.bodyDescription,
                fontWeight = if (selected || destructive) FontWeight.SemiBold else FontWeight.Medium,
                color = contentColor,
                maxLines = 1,
            )
        },
        onClick = onClick,
        modifier = if (selected && !destructive) {
            modifier.background(DfThemeColors.primary().copy(alpha = 0.1f))
        } else {
            modifier
        },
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
        enabled = enabled,
        colors = MenuDefaults.itemColors(
            textColor = contentColor,
            leadingIconColor = contentColor,
            disabledTextColor = DfThemeColors.textMuted(),
            disabledLeadingIconColor = DfThemeColors.textMuted(),
        ),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
    )
}
