package ir.divarfiling.mobile.core.design.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

/** Transparent scaffold color — use with [DfScreenBackground] so the shared neutral background shows through. */
val DfScreenContainerColor: Color = Color.Transparent

private val LocalDfWorkspaceBackground = staticCompositionLocalOf { false }

/**
 * Unified screen backdrop: single opaque, theme-aware surface behind all app content.
 * Wrap screen bodies (inside Scaffold `padding` when present) for a consistent premium look.
 */
@Composable
fun DfScreenBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(modifier = modifier.fillMaxSize()) {
        if (!LocalDfWorkspaceBackground.current) DfLiquidBackground()
        CompositionLocalProvider(LocalDfWorkspaceBackground provides true) { content() }
    }
}
