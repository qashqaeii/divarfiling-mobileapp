package ir.divarfiling.mobile.core.design.components

import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import ir.divarfiling.mobile.core.design.DfAnimation
import kotlinx.coroutines.delay

data class DfRevealState(
    val alpha: Float,
    val offsetY: Float,
    val scale: Float,
    val started: Boolean,
)

/**
 * One-shot Quiet Luxury entrance — fade + slight rise + soft scale.
 * Keep [index] small; large stagger stacks feel busy.
 */
@Composable
fun rememberDfReveal(
    index: Int = 0,
    offsetY: Float = 12f,
    initialScale: Float = 0.975f,
): DfRevealState {
    val progress = remember { Animatable(0f) }
    var started by remember { mutableStateOf(false) }

    // One animation per item composition. Reordering a live list must not
    // restart its entrance or leave an item partially transparent.
    LaunchedEffect(Unit) {
        delay((index.coerceIn(0, 2) * DfAnimation.Stagger).toLong())
        started = true
        progress.animateTo(1f, DfAnimation.tweenReveal)
    }

    val fraction = progress.value.coerceIn(0f, 1f)
    val offsetPx = with(LocalDensity.current) { offsetY.dp.toPx() }
    return DfRevealState(
        alpha = 0.85f + 0.15f * fraction,
        offsetY = offsetPx * (1f - fraction),
        scale = initialScale + (1f - initialScale) * fraction,
        started = started,
    )
}

fun Modifier.dfReveal(state: DfRevealState): Modifier = graphicsLayer {
    alpha = state.alpha
    translationY = state.offsetY
    scaleX = state.scale
    scaleY = state.scale
}

/** Soft press scale for interactive surfaces — restrained, no bounce. */
@Composable
fun rememberDfPressScale(
    interactionSource: MutableInteractionSource,
): Float {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) DfAnimation.PressedScale else 1f,
        animationSpec = DfAnimation.springPress(),
        label = "dfPressScale",
    )
    return scale
}

/**
 * 0→1 progress for charts/bars — plays once on first composition,
 * then eases to updates without full restart from zero when possible.
 */
@Composable
fun rememberDfProgressPlay(
    key: Any?,
    durationMs: Int = DfAnimation.Slow + 120,
): Float {
    val anim = remember { Animatable(0f) }
    var hasPlayed by remember { mutableStateOf(false) }
    LaunchedEffect(key) {
        if (!hasPlayed) {
            anim.snapTo(0f)
            anim.animateTo(
                1f,
                androidx.compose.animation.core.tween(
                    durationMillis = durationMs,
                    easing = androidx.compose.animation.core.FastOutSlowInEasing,
                ),
            )
            hasPlayed = true
        } else {
            anim.snapTo(1f)
        }
    }
    return anim.value
}
