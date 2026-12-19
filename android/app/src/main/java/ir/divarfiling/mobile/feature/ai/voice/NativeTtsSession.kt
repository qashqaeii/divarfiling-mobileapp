package ir.divarfiling.mobile.feature.ai.voice

import android.os.Handler
import android.os.Looper
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger

/**
 * Serializes local Tiny-Ava inference and PCM playback.
 * A new request cancels queued/playing output from the previous request.
 * Never performs synthesis or playback on the UI thread.
 */
class NativeTtsSession(
    private val runtime: NativeTtsRuntime,
    private val playback: NativeVoicePlayback = NativeVoicePlayback(),
) : AutoCloseable {
    private val executor = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "df-tinyava-inference").apply { isDaemon = true }
    }
    private val main = Handler(Looper.getMainLooper())
    private val closed = AtomicBoolean(false)
    private val generation = AtomicInteger(0)

    fun prepare(modelPath: String, frontendPath: String, onReady: () -> Unit, onError: (Throwable) -> Unit) {
        check(!closed.get())
        executor.execute {
            try {
                runtime.prepare(modelPath, frontendPath)
                main.post { if (!closed.get()) onReady() }
            } catch (failure: Throwable) {
                main.post { if (!closed.get()) onError(failure) }
            }
        }
    }

    fun speak(
        text: String,
        onState: (String) -> Unit,
        onError: (Throwable) -> Unit,
    ) {
        check(!closed.get())
        val normalized = text.trim().take(12_000)
        if (normalized.isEmpty()) return
        val token = generation.incrementAndGet()
        playback.stop()
        executor.execute {
            if (closed.get() || generation.get() != token) return@execute
            try {
                main.post { if (!closed.get() && generation.get() == token) onState("synthesizing") }
                val pcm = runtime.synthesize(normalized)
                if (closed.get() || generation.get() != token) return@execute
                main.post { if (!closed.get() && generation.get() == token) onState("speaking") }
                playback.play(pcm, 24_000)
                if (!closed.get() && generation.get() == token) main.post {
                    if (!closed.get() && generation.get() == token) onState("ready")
                }
            } catch (interrupted: InterruptedException) {
                Thread.interrupted()
            } catch (failure: Throwable) {
                main.post { if (!closed.get() && generation.get() == token) onError(failure) }
            }
        }
    }

    fun stop() {
        generation.incrementAndGet()
        playback.stop()
    }

    override fun close() {
        if (!closed.compareAndSet(false, true)) return
        stop()
        executor.execute { runtime.close() }
        executor.shutdown()
    }
}
