package ir.divarfiling.mobile.core.design.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonElevation
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.DfComponentSpec
import ir.divarfiling.mobile.core.design.AppSpacing

@Composable
private fun actionColors(kind: DfButtonKind): ButtonColors {
    val dark = DfThemeColors.isDark()
    val palette = dfButtonPalette(kind, dark)
    val disabled = dfButtonPalette(kind, dark, false)
    return ButtonDefaults.buttonColors(
        containerColor = palette.container, contentColor = palette.content,
        disabledContainerColor = if (kind == DfButtonKind.Text) palette.container else disabled.container,
        disabledContentColor = disabled.content,
    )
}

@Composable
fun DfMaterialButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = AppShapes.Button,
    colors: ButtonColors = actionColors(DfButtonKind.Primary),
    elevation: ButtonElevation? = null,
    border: BorderStroke? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = AppSpacing.md, vertical = AppSpacing.xs),
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) {
    Button(onClick = onClick, modifier = modifier.widthIn(min = DfComponentSpec.MinTouchTargetDp.dp).heightIn(min = DfComponentSpec.MinTouchTargetDp.dp), enabled = enabled,
        shape = shape, colors = colors, elevation = elevation, border = border,
        contentPadding = contentPadding, interactionSource = interactionSource, content = content)
}

@Composable
fun DfMaterialOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = AppShapes.Button,
    colors: ButtonColors = actionColors(DfButtonKind.Secondary),
    elevation: ButtonElevation? = null,
    border: BorderStroke? = dfButtonPalette(DfButtonKind.Secondary, DfThemeColors.isDark(), enabled).border?.let { BorderStroke(1.dp, it) },
    contentPadding: PaddingValues = PaddingValues(horizontal = AppSpacing.md, vertical = AppSpacing.xs),
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) {
    DfMaterialButton(onClick, modifier, enabled, shape, colors, elevation, border, contentPadding, interactionSource, content)
}

@Composable
fun DfMaterialTextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = AppShapes.Button,
    colors: ButtonColors = actionColors(DfButtonKind.Text),
    elevation: ButtonElevation? = null,
    border: BorderStroke? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = AppSpacing.sm, vertical = AppSpacing.xs),
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) {
    DfMaterialButton(onClick, modifier, enabled, shape, colors, elevation, border, contentPadding, interactionSource, content)
}
