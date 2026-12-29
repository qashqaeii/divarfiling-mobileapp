package ir.divarfiling.mobile.feature.ai.voice

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import androidx.annotation.Keep
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.IOException
import java.util.concurrent.Executors
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference
import kotlin.math.log10
import kotlin.math.sqrt

@Keep
internal object TinyAsrNative {
    val session = Mutex()
    val inference = Executors.newSingleThreadExecutor { Thread(it, "df-tinyasr").apply { isDaemon = true } }
        .asCoroutineDispatcher()
    val isAvailable: Boolean by lazy {
        try {
            System.loadLibrary("divarfiling_tinyasr")
            true
        } catch (_: LinkageError) {
            false
        } catch (_: SecurityException) {
            false
        }
    }

    external fun stream(modelPath: String, vadPath: String, bridge: TinyAsrStreamBridge): String
}

/** One cumulative transcript per session. The queue is bounded by the 30s PCM capture cap. */
@Keep
internal class TinyAsrStreamBridge(private val preview: (String) -> Unit) {
    private val queue = LinkedBlockingQueue<ShortArray>()
    private val closed = AtomicBoolean(false)
    private val cancelled = AtomicBoolean(false)
    val initialized = CompletableDeferred<Boolean>()

    @Synchronized fun offer(chunk: ShortArray) {
        if (!closed.get()) queue.offer(chunk)
    }

    @Synchronized fun finish() {
        if (closed.compareAndSet(false, true)) queue.offer(ShortArray(0))
    }

    @Synchronized fun cancel() {
        cancelled.set(true)
        closed.set(true)
        queue.clear()
        queue.offer(ShortArray(0))
        initialized.cancel()
    }

    @Keep fun nextChunk(): ShortArray = queue.take()
    @Keep fun publish(text: String) {
        if (!cancelled.get()) preview(text)
    }
    @Keep fun ready() { initialized.complete(true) }
    @Keep fun isCancelled(): Boolean = cancelled.get()
}

/** Main-thread callbacks; neither the microphone nor raw PCM leaves the device. */
internal class TinyAsrSession(
    private val context: Context,
    private val autoEndpoint: Boolean,
    private val onPartial: (String) -> Unit,
    private val onFinal: (String) -> Unit,
    private val onError: (VoiceSpeechError) -> Unit,
    private val onCaptureReady: () -> Unit,
    private val onLevel: (Float) -> Unit,
    private val onProcessing: () -> Unit,
    private val onLoadProgress: (String, Int) -> Unit,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val stopped = AtomicBoolean(false)
    private val cancelled = AtomicBoolean(false)
    private val recorder = AtomicReference<AudioRecord?>(null)
    private var capturing = false
    private var job: Job? = null
    private val bridge = TinyAsrStreamBridge { text ->
        scope.launch { if (!cancelled.get()) onPartial(text) }
    }

    fun start() {
        job = scope.launch {
            try {
                TinyAsrNative.session.withLock {
                    if (cancelled.get()) return@withLock
                    onLoadProgress("downloading", 0)
                    val ready = try {
                        withContext(Dispatchers.IO) {
                            TinyAsrAssets.ensure(context, cancelled::get) { percent ->
                                scope.launch { if (!cancelled.get() && !capturing) onLoadProgress("downloading", percent) }
                            }
                        }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: IOException) {
                        onError(VoiceSpeechError.ModelDownload)
                        return@withLock
                    } catch (_: Exception) {
                        onError(VoiceSpeechError.ModelInvalid)
                        return@withLock
                    }
                    if (cancelled.get()) return@withLock
                    onLoadProgress("initializing", 100)
                    val text = coroutineScope {
                        val inference = async(TinyAsrNative.inference) {
                            try {
                                TinyAsrNative.stream(ready.model, ready.vad, bridge)
                            } finally {
                                // Loading failure must unblock startup before recording begins.
                                bridge.initialized.complete(false)
                            }
                        }
                        inference.invokeOnCompletion {
                            stopped.set(true)
                            stopRecorder()
                        }
                        try {
                            if (!bridge.initialized.await()) return@coroutineScope inference.await()
                            if (cancelled.get()) throw CancellationException()
                            capturing = true
                            withContext(Dispatchers.IO) { capturePcm() }
                            capturing = false
                            onLevel(0f)
                            onProcessing()
                            bridge.finish()
                            inference.await()
                        } finally {
                            bridge.finish()
                        }
                    }
                    if (!cancelled.get()) {
                        when {
                            text.startsWith("TINYASR_ERROR:") -> onError(VoiceSpeechError.ModelInvalid)
                            text.isBlank() -> onError(VoiceSpeechError.NoSpeech)
                            else -> onFinal(text.trim())
                        }
                    }
                }
            } catch (_: CancellationException) {
                // User cancellation/lifecycle changes suppress all late callbacks.
            } catch (_: SecurityException) {
                if (!cancelled.get()) onError(VoiceSpeechError.PermissionDenied)
            } catch (_: LinkageError) {
                if (!cancelled.get()) onError(VoiceSpeechError.Unavailable)
            } catch (_: Exception) {
                if (!cancelled.get()) onError(VoiceSpeechError.Generic)
            } finally {
                bridge.finish()
                capturing = false
                stopRecorder()
                scope.coroutineContext[Job]?.cancel()
            }
        }
    }

    /** Returns false if the model was still preparing; no unrecorded result is emitted. */
    fun stop(): Boolean {
        if (!capturing) {
            cancel()
            return false
        }
        stopped.set(true)
        stopRecorder()
        return true
    }

    fun cancel() {
        cancelled.set(true)
        stopped.set(true)
        bridge.cancel()
        stopRecorder()
        job?.cancel()
        scope.coroutineContext[Job]?.cancel()
    }

    private fun stopRecorder() {
        runCatching { recorder.get()?.stop() }
    }

    @SuppressLint("MissingPermission")
    private fun capturePcm() {
        val rate = 16_000
        val limit = rate * 30
        val min = AudioRecord.getMinBufferSize(rate, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT)
        check(min > 0) { "16kHz mono capture unavailable" }
        val record = AudioRecord(MediaRecorder.AudioSource.MIC, rate, AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT, maxOf(4096, min))
        var total = 0
        var voiced = 0
        var silence = 0
        try {
            check(record.state == AudioRecord.STATE_INITIALIZED)
            recorder.set(record)
            if (stopped.get() || cancelled.get()) return
            record.startRecording()
            if (stopped.get() || cancelled.get()) return
            check(record.recordingState == AudioRecord.RECORDSTATE_RECORDING)
            scope.launch { if (!cancelled.get() && !stopped.get()) onCaptureReady() }
            val buffer = ShortArray(2048)
            while (!stopped.get() && !cancelled.get() && total < limit) {
                val n = record.read(buffer, 0, minOf(buffer.size, limit - total))
                if (cancelled.get()) break
                if (n <= 0) {
                    if (stopped.get()) break
                    check(n == 0) { "AudioRecord read failed" }
                    continue
                }
                bridge.offer(buffer.copyOf(n))
                total += n
                val rms = sqrt((0 until n).sumOf { buffer[it].toDouble() * buffer[it] } / n) / 32768.0
                val level = ((20.0 * log10(rms.coerceAtLeast(0.00001)) + 55.0) / 45.0).toFloat().coerceIn(0f, 1f)
                scope.launch { if (!cancelled.get() && !stopped.get()) onLevel(level) }
                if (autoEndpoint) {
                    if (rms > 0.012) { voiced += n; silence = 0 } else silence += n
                    if (voiced >= 8000 && silence >= 32000) break
                }
            }
        } finally {
            recorder.compareAndSet(record, null)
            runCatching { record.stop() }
            record.release()
        }
    }
}
