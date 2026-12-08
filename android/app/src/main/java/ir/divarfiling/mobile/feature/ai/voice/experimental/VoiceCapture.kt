package ir.divarfiling.mobile.feature.ai.voice.experimental

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import kotlin.math.sqrt

/** One continuous microphone session, independent of Android SpeechRecognizer. */
object VoiceCapture {
    const val SAMPLE_RATE = 16000
    @SuppressLint("MissingPermission")
    suspend fun record(shouldStop: () -> Boolean = { false }, onFrame: (ShortArray, Float) -> Unit) = withContext(Dispatchers.IO) {
        val minimum = AudioRecord.getMinBufferSize(SAMPLE_RATE, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT)
        check(minimum > 0) { "Microphone configuration unavailable" }
        val recorder = AudioRecord(MediaRecorder.AudioSource.VOICE_RECOGNITION, SAMPLE_RATE,
            AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, maxOf(minimum, 6400))
        try {
            check(recorder.state == AudioRecord.STATE_INITIALIZED)
            recorder.startRecording()
            check(recorder.recordingState == AudioRecord.RECORDSTATE_RECORDING)
            val samples = ShortArray(320)
            while (currentCoroutineContext().isActive && !shouldStop()) {
                val count = recorder.read(samples, 0, samples.size)
                check(count >= 0) { "Microphone read failed: $count" }
                if (count == 0) continue
                var sum = 0.0
                for (i in 0 until count) {
                    val value = samples[i] / 32768.0
                    sum += value * value
                }
                onFrame(samples.copyOf(count), sqrt(sum / count).toFloat().coerceIn(0f, 1f))
            }
        } finally {
            if (recorder.recordingState == AudioRecord.RECORDSTATE_RECORDING) runCatching { recorder.stop() }
            recorder.release()
        }
    }
}
