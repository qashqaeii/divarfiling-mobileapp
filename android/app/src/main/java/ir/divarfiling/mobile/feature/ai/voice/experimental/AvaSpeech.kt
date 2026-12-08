package ir.divarfiling.mobile.feature.ai.voice.experimental

import android.content.Context
import java.io.Closeable
import java.util.concurrent.atomic.AtomicLong
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/** In-process synthesis. No Android TTS service binding or third-party APK. */
class AvaSpeech(context: Context) : Closeable {
    enum class Status { Loading, Ready, Speaking, Unavailable, Failed }
    private val app = context.applicationContext
    private val backend = createAvaBackend(context.applicationContext)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val mutableStatus = MutableStateFlow(if (backend == null) Status.Unavailable else Status.Loading)
    val status = mutableStatus.asStateFlow()
    private val generation = AtomicLong()
    private var task: Job? = null
    @Volatile private var closed = false

    init {
        if (backend != null) task = scope.launch {
            try {
                backend.prepare()
                if (!closed && generation.get() == 0L) mutableStatus.value = Status.Ready
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { if (!closed && generation.get() == 0L) mutableStatus.value = Status.Failed }
            catch (e: LinkageError) { if (!closed && generation.get() == 0L) mutableStatus.value = Status.Failed }
        }
    }

    @Synchronized fun speak(text: String, mana: Boolean = VoicePreferences.load(app).mana) {
        val engine = backend ?: return
        if (closed || text.isBlank()) return
        stop()
        val id = generation.incrementAndGet()
        mutableStatus.value = Status.Speaking
        task = scope.launch {
            try {
                engine.speak(text.take(4000), mana) { closed || generation.get() != id }
                if (!closed && generation.get() == id) mutableStatus.value = Status.Ready
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { if (!closed && generation.get() == id) mutableStatus.value = Status.Failed }
            catch (e: LinkageError) { if (!closed && generation.get() == id) mutableStatus.value = Status.Failed }
        }
    }

    @Synchronized fun stop() {
        if (mutableStatus.value == Status.Loading && !closed) return
        generation.incrementAndGet()
        task?.cancel()
        backend?.stop()
        if (mutableStatus.value == Status.Speaking) mutableStatus.value = Status.Ready
    }

    @Synchronized override fun close() {
        closed = true
        stop()
        scope.cancel()
    }
}

internal interface AvaBackend {
    fun prepare()
    fun speak(text: String, mana: Boolean, cancelled: () -> Boolean)
    fun stop()
}
