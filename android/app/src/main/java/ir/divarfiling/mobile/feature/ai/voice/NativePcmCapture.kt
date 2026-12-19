package ir.divarfiling.mobile.feature.ai.voice

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.Process
import androidx.core.content.ContextCompat
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.sqrt

/**
 * Native, browser-independent microphone capture for on-device Persian ASR.
 * 16 kHz / mono / signed 16-bit PCM, converted to normalized Float32 frames.
 *
 * The consumer must hand frames to a native ASR runtime off the UI thread.
 * This class does not upload, persist or log raw microphone samples.
 */
class NativePcmCapture(private val context: Context) {
    private val running = AtomicBoolean(false)
    @Volatile private var recorder: AudioRecord? = null
    @Volatile private var worker: Thread? = null
    @Volatile private var captureStopping = false

    @SuppressLint("MissingPermission")
    @Synchronized
    fun start(onFrame: (FloatArray, Float) -> Unit, onFailure: (Throwable) -> Unit) {
        check(!running.get() && worker?.isAlive != true && !captureStopping) { "Audio capture already active" }
        check(ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED) { "Microphone permission required" }
        val rate = 16_000
        val minBuffer = AudioRecord.getMinBufferSize(
            rate, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT,
        )
        check(minBuffer > 0) { "16 kHz PCM recording unsupported" }
        val record = AudioRecord(
            MediaRecorder.AudioSource.VOICE_RECOGNITION,
            rate, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT,
            maxOf(minBuffer * 2, rate),
        )
        if (record.state != AudioRecord.STATE_INITIALIZED) {
            record.release()
            error("AudioRecord initialization failed")
        }
        recorder = record
        try {
            record.startRecording()
            check(record.recordingState == AudioRecord.RECORDSTATE_RECORDING) {
                "Microphone did not start"
            }
        } catch (failure: Throwable) {
            recorder = null
            record.release()
            throw failure
        }
        running.set(true)
        captureStopping = false
        worker = Thread({
            Process.setThreadPriority(Process.THREAD_PRIORITY_AUDIO)
            val samples = ShortArray(1600) // 100 ms; stable frames for streaming ASR.
            try {
                while (running.get()) {
                    val count = record.read(samples, 0, samples.size, AudioRecord.READ_BLOCKING)
                    if (count < 0) error("AudioRecord read error: $count")
                    if (count == 0 || !running.get()) continue
                    val pcm = FloatArray(count)
                    var energy = 0.0
                    for (i in 0 until count) {
                        val value = samples[i] / 32768f
                        pcm[i] = value
                        energy += value * value
                    }
                    onFrame(pcm, sqrt(energy / count).toFloat().coerceIn(0f, 1f))
                }
            } catch (failure: Throwable) {
                if (running.get()) onFailure(failure)
            } finally {
                running.set(false)
                runCatching { record.stop() }
                record.release()
                if (recorder === record) recorder = null
                captureStopping = false
            }
        }, "df-native-pcm-capture").apply { isDaemon = true; start() }
    }

    fun stop() {
        captureStopping = true
        running.set(false)
        // stop() releases blocking read; the worker owns release().
        runCatching { recorder?.stop() }
    }

    fun isRecording(): Boolean = running.get()
}
