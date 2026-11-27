package ir.divarfiling.mobile.core.design.components

import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.DfAnimation
import kotlin.math.min
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

/** Restrained motion presets: content never starts fully transparent. */
enum class DfRevealPattern(
    val durationMs: Int,
    val offsetDp: Float,
    val initialScale: Float,
    val initialAlpha: Float,
    val staggerMs: Int,
    val maxStaggerIndex: Int,
) {
    Staggered(300, 8f, 0.985f, 0.86f, 42, 3),
    Split(260, 5f, 1f, 0.87f, 42, 2),
    SoftScale(260, 3f, 0.975f, 0.92f, 25, 2),
    Progressive(280, 7f, 0.99f, 0.87f, 30, 2),
    FinalCta(280, 4f, 0.99f, 0.94f, 35, 2),
}

internal fun revealDelayMs(pattern: DfRevealPattern, index: Int): Int =
    index.coerceIn(0, pattern.maxStaggerIndex) * pattern.staggerMs

internal fun isRevealVisible(widthPx: Float, heightPx: Float, elementHeightPx: Int, thresholdPx: Float): Boolean =
    widthPx > 0f && elementHeightPx > 0 &&
        heightPx >= min(elementHeightPx * 0.2f, thresholdPx.coerceAtLeast(1f))

internal val LocalDfMotionAllowed = staticCompositionLocalOf { true }
private val LocalDfRevealNested = staticCompositionLocalOf { false }

/** One observer per theme, never per item. Respect Android's animator-scale off setting. */
@Composable
internal fun rememberDfMotionAllowed(): Boolean {
    val resolver = LocalContext.current.contentResolver
    fun readAllowed(): Boolean = runCatching {
        Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f
    }.getOrDefault(true)
    var allowed by remember(resolver) { mutableStateOf(readAllowed()) }
    DisposableEffect(resolver) {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) { allowed = readAllowed() }
        }
        val registered = runCatching {
            resolver.registerContentObserver(
                Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE), false, observer,
            )
        }.isSuccess
        allowed = readAllowed()
        onDispose { if (registered) runCatching { resolver.unregisterContentObserver(observer) } }
    }
    return allowed
}

/** Avoid multiplying transforms and opacity when shared cards contain other shared cards. */
@Composable
internal fun DfRevealContent(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalDfRevealNested provides true, content = content)
}

class DfRevealState internal constructor(
    private val progress: State<Float>,
    private val hasStarted: State<Boolean>,
    internal val active: Boolean,
    private val offsetPx: Float,
    private val initialScale: Float,
    private val initialAlpha: Float,
    internal val thresholdPx: Float,
    internal val onVisibilityChanged: (Boolean) -> Unit,
) {
    private val fraction: Float get() = if (active) progress.value.coerceIn(0f, 1f) else 1f
    val alpha: Float get() = initialAlpha + (1f - initialAlpha) * fraction
    val offsetY: Float get() = offsetPx * (1f - fraction)
    val scale: Float get() = initialScale + (1f - initialScale) * fraction
    val started: Boolean get() = !active || hasStarted.value
}

/**
 * One-shot viewport reveal. Saveable state is scoped to the navigation entry /
 * stable lazy item key, not a process-wide collection of listing IDs.
 * Existing content is never hidden; layout and interaction are not delayed.
 */
@Composable
fun rememberDfReveal(
    index: Int = 0,
    offsetY: Float = 8f,
    initialScale: Float = 0.985f,
    pattern: DfRevealPattern = DfRevealPattern.Staggered,
): DfRevealState {
    val allowed = LocalDfMotionAllowed.current && (!LocalDfRevealNested.current ||
        pattern == DfRevealPattern.Split || pattern == DfRevealPattern.FinalCta)
    var played by rememberSaveable { mutableStateOf(false) }
    val started = remember { mutableStateOf(played) }
    var completed by remember { mutableStateOf(played || !allowed) }
    var visible by remember { mutableStateOf(false) }
    val progress = remember { Animatable(if (played || !allowed) 1f else 0f) }
    LaunchedEffect(visible, allowed) {
        if (!allowed) {
            played = true
            started.value = true
            progress.snapTo(1f)
            completed = true
        } else if (visible && !played) {
            // Record before the delay, so leaving/recycling mid-animation does not replay.
            played = true
            delay(revealDelayMs(pattern, index).toLong())
            started.value = true
            progress.animateTo(1f, tween(pattern.durationMs, easing = FastOutSlowInEasing))
            completed = true
        } else if (played) {
            started.value = true
            progress.snapTo(1f)
            completed = true
        }
    }
    val density = LocalDensity.current
    return DfRevealState(
        progress = progress.asState(),
        hasStarted = started,
        active = allowed && !completed,
        offsetPx = with(density) { offsetY.dp.toPx() },
        initialScale = initialScale,
        initialAlpha = pattern.initialAlpha,
        thresholdPx = with(density) { 24.dp.toPx() },
        onVisibilityChanged = { inViewport ->
            if (allowed && visible != inViewport) visible = inViewport
        },
    )
}

fun Modifier.dfReveal(state: DfRevealState): Modifier = if (!state.active) this else this
    .onGloballyPositioned { coordinates ->
        if (coordinates.isAttached) {
            // boundsInWindow clips against parent scroll containers and the window.
            val bounds = coordinates.boundsInWindow()
            state.onVisibilityChanged(
                isRevealVisible(bounds.width, bounds.height, coordinates.size.height, state.thresholdPx),
            )
        }
    }
    .graphicsLayer {
        alpha = state.alpha
        translationY = state.offsetY
        scaleX = state.scale
        scaleY = state.scale
    }

/** Shared modifier for sections, card rows, headers and final CTA groups. */
@Composable
fun Modifier.dfMotionReveal(
    pattern: DfRevealPattern = DfRevealPattern.Progressive,
    index: Int = 0,
): Modifier = dfReveal(rememberDfReveal(index, pattern.offsetDp, pattern.initialScale, pattern))

/** Soft press scale for interactive surfaces — restrained, no bounce. */
@Composable
fun rememberDfPressScale(interactionSource: MutableInteractionSource): Float {
    val pressed by interactionSource.collectIsPressedAsState()
    val allowed = LocalDfMotionAllowed.current
    val scale by animateFloatAsState(
        targetValue = if (pressed && allowed) DfAnimation.PressedScale else 1f,
        animationSpec = DfAnimation.springPress(),
        label = "dfPressScale",
    )
    return if (allowed) scale else 1f
}

/** Progress introduction is saveable; live changes use the actual target, not fake data. */
@Composable
fun rememberDfProgressPlay(
    key: Any?,
    durationMs: Int = DfAnimation.Slow + 120,
): Float {
    val allowed = LocalDfMotionAllowed.current
    var hasPlayed by rememberSaveable { mutableStateOf(false) }
    val anim = remember { Animatable(if (hasPlayed || !allowed) 1f else 0f) }
    LaunchedEffect(key, allowed) {
        if (!hasPlayed && allowed) {
            hasPlayed = true
            anim.animateTo(1f, tween(durationMs, easing = FastOutSlowInEasing))
        } else {
            hasPlayed = true
            anim.snapTo(1f)
        }
    }
    return if (allowed) anim.value else 1f
}

/** First visible KPI introduction only; returning to a saved item starts at the actual value. */
@Composable
fun rememberDfCount(target: Int, play: Boolean): Int {
    val allowed = LocalDfMotionAllowed.current
    var hasPlayed by rememberSaveable { mutableStateOf(false) }
    val anim = remember { Animatable(if (hasPlayed || !allowed) target.toFloat() else 0f) }
    LaunchedEffect(target, play, allowed) {
        when {
            !allowed -> {
                hasPlayed = true
                anim.snapTo(target.toFloat())
            }
            !play -> anim.snapTo(if (hasPlayed) target.toFloat() else 0f)
            !hasPlayed -> {
                hasPlayed = true
                anim.animateTo(target.toFloat(), tween(420, easing = FastOutSlowInEasing))
            }
            else -> anim.animateTo(target.toFloat(), DfAnimation.tweenFast)
        }
    }
    return if (allowed) anim.value.roundToInt() else target
}
