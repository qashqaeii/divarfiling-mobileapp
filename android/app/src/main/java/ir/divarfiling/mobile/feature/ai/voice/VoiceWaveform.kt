package ir.divarfiling.mobile.feature.ai.voice

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import kotlinx.coroutines.delay
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.DfThemeColors

/** Display a rolling window of measured PCM energy, not random animation. */
@Composable
internal fun VoiceWaveform(level: Float, modifier: Modifier = Modifier) {
    val safe = if (level.isFinite()) level.coerceIn(0f, 1f) else 0f
    var samples by remember { mutableStateOf(List(25) { 0f }) }
    val currentLevel by rememberUpdatedState(safe)
    LaunchedEffect(Unit) {
        while (true) {
            samples = (samples + currentLevel).takeLast(25)
            delay(100)
        }
    }
    val color = DfThemeColors.primary()
    val animated = samples.mapIndexed { index, value ->
        animateFloatAsState(value, tween(110), label = "pcm_$index").value
    }
    Canvas(modifier.height(36.dp)) {
        val step = minOf(size.width / animated.size, 8.dp.toPx())
        val offset = (size.width - step * animated.size) / 2f
        animated.forEachIndexed { index, value ->
            val h = size.height * (0.09f + value * 0.87f)
            val x = offset + step * (index + 0.5f)
            drawLine(color.copy(alpha = 0.4f + value * 0.6f),
                Offset(x, (size.height - h) / 2f), Offset(x, (size.height + h) / 2f),
                strokeWidth = step * 0.45f, cap = StrokeCap.Round)
        }
    }
}
