package ir.divarfiling.mobile.feature.ai.voice

import android.content.Context
import android.os.Handler
import android.os.Looper
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Bridges AudioRecord and a real local TinyASR runtime on a single inference thread.
 * All ASR operations are serialized; PCM never leaves the device.
 *
 * The runtime must be supplied by a verified Android-native TinyASR implementation.
 * This controller deliberately does not substitute Android SpeechRecognizer.
 */
class NativeAsrSession(
    context: Context,
    private val runtime: NativeAsrRuntime,
) : AutoCloseable {
    private val capture = NativePcmCapture(context)
    private val executor = Executors.newSingleThreadExecutor { task ->
        Thread(task, "df-tinyasr-inference").apply { isDaemon = true }
    }
    private val main = Handler(Looper.getMainLooper())
    private val closed = AtomicBoolean(false)
    private val active = AtomicBoolean(false)
    private val sessionGeneration = java.util.concurrent.atomic.AtomicInteger(0)
    private val prepared = AtomicBoolean(false)
    private val captureStarted = AtomicBoolean(false)
    private val pendingFrames = java.util.concurrent.atomic.AtomicInteger(0)
    private val maxQueuedFrames = 30
    private val stopRequested = AtomicBoolean(false)

    fun prepare(modelPath: String, vadPath: String, onReady: () -> Unit, onError: (Throwable) -> Unit) {
        check(!closed.get())
        executor.execute {
            try {
                runtime.prepare(modelPath, vadPath)
                prepared.set(true)
                main.post { if (!closed.get()) onReady() }
            } catch (error: Throwable) {
                main.post { if (!closed.get()) onError(error) }
            }
        }
    }

    fun start(
        onLevel: (Float) -> Unit,
        onError: (Throwable) -> Unit,
    ) {
        check(!closed.get())
        check(prepared.get()) { "ASR model has not been prepared" }
        check(active.compareAndSet(false, true)) { "Recognition already active" }
        val generation = sessionGeneration.incrementAndGet()
        stopRequested.set(false)
        executor.execute {
            try {
                runtime.begin()
                if (!active.get() || stopRequested.get() || closed.get() || sessionGeneration.get() != generation) return@execute
                capture.start(
                    onFrame = { pcm, rms ->
                        if (active.get() && !stopRequested.get() && !closed.get() && sessionGeneration.get() == generation) {
                            if (pendingFrames.incrementAndGet() > maxQueuedFrames) {
                                pendingFrames.decrementAndGet()
                                active.set(false)
                                capture.stop()
                                main.post {
                                    if (!closed.get() && sessionGeneration.get() == generation) {
                                        onError(IllegalStateException("Audio inference queue overflow"))
                                    }
                                }
                            } else {
                                executor.execute {
                                    try {
                                        if (!closed.get() && active.get() && !stopRequested.get() && sessionGeneration.get() == generation) {
                                            runtime.accept(pcm)
                                        }
                                    } catch (error: Throwable) {
                                        active.set(false)
                                        capture.stop()
                                        main.post { if (!closed.get()) onError(error) }
                                    } finally {
                                        pendingFrames.decrementAndGet()
                                    }
                                }
                            }
                            main.post { if (active.get() && !closed.get() && sessionGeneration.get() == generation) onLevel(rms) }
                        }
                    },
                    onFailure = { error ->
                        active.set(false)
                        main.post { if (!closed.get()) onError(error) }
                    },
                )
                captureStarted.set(true)
                if (stopRequested.get()) capture.stop()
            } catch (error: Throwable) {
                active.set(false)
                main.post { if (!closed.get()) onError(error) }
            }
        }
    }

    fun stop(onFinal: (String) -> Unit, onError: (Throwable) -> Unit) {
        if (!active.compareAndSet(true, false)) return
        stopRequested.set(true)
        // Stop the microphone immediately if already opened. If capture.start()
        // is still starting, the start task checks stopRequested after opening.
        // Stop immediately even if capture.start() is still completing.
        if (captureStarted.getAndSet(false)) capture.stop()
        val generation = sessionGeneration.get()
        executor.execute {
            try {
                if (closed.get() || sessionGeneration.get() != generation) return@execute
                val result = runtime.finish()
                main.post {
                    if (!closed.get() && sessionGeneration.get() == generation) onFinal(result)
                }
            } catch (error: Throwable) {
                main.post {
                    if (!closed.get() && sessionGeneration.get() == generation) onError(error)
                }
            }
        }
    }

    override fun close() {
        if (!closed.compareAndSet(false, true)) return
        active.set(false)
        stopRequested.set(true)
        sessionGeneration.incrementAndGet()
        if (captureStarted.getAndSet(false)) capture.stop()
        executor.execute { runtime.close() }
        executor.shutdown()
    }
}
