package ir.divarfiling.mobile.feature.ai.voice

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import android.os.SystemClock
import ir.divarfiling.mobile.core.design.AppTypography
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
    val color = DfThemeColors.error()
    val animated = samples.mapIndexed { index, value ->
        animateFloatAsState(value, tween(110), label = "pcm_$index").value
    }
    Canvas(modifier.height(24.dp)) {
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

private fun persianVoiceNumber(value: String): String =
    value.map { if (it in '0'..'9') "۰۱۲۳۴۵۶۷۸۹"[it - '0'] else it }.joinToString("")

/** One shared, compact preparation state. No technical model name is exposed. */
@Composable
internal fun VoicePreparationPanel(stage: String, percent: Int?, modifier: Modifier = Modifier) {
    val downloading = stage == "downloading" && percent != null
    val progress = (percent ?: 0).coerceIn(0, 100)
    Surface(modifier = modifier.fillMaxWidth(), color = DfThemeColors.primaryContainer(),
        shape = RoundedCornerShape(10.dp)) {
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = DfThemeColors.primary())
                Text(
                    if (downloading) "آماده‌سازی اولیه · ${persianVoiceNumber(progress.toString())}٪"
                    else "آماده‌سازی دستیار صوتی…",
                    style = AppTypography.labelSmall, color = DfThemeColors.textPrimary(),
                )
            }
            if (downloading) {
                LinearProgressIndicator(progress = { progress / 100f }, modifier = Modifier.fillMaxWidth(),
                    color = DfThemeColors.primary())
                Text("این مرحله فقط برای استفاده اولیه است.", style = AppTypography.labelSmall,
                    color = DfThemeColors.textSecondary())
            }
        }
    }
}

/** Real audio levels with an elapsed recording timer, reset on each session. */
@Composable
internal fun VoiceListeningPanel(level: Float, modifier: Modifier = Modifier) {
    var elapsed by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) {
        val start = SystemClock.elapsedRealtime()
        while (true) {
            elapsed = ((SystemClock.elapsedRealtime() - start) / 1000).toInt()
            delay(200)
        }
    }
    val time = persianVoiceNumber("%02d:%02d".format(java.util.Locale.US, elapsed / 60, elapsed % 60))
    Surface(modifier = modifier.fillMaxWidth(), color = DfThemeColors.error().copy(alpha = 0.06f),
        shape = RoundedCornerShape(10.dp)) {
        Row(Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("در حال گوش دادن", style = AppTypography.labelSmall, color = DfThemeColors.error())
            VoiceWaveform(level, Modifier.weight(1f))
            Text(time, style = AppTypography.labelSmall, color = DfThemeColors.error())
        }
    }
}
