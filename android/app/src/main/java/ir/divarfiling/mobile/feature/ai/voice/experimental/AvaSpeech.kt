package ir.divarfiling.mobile.feature.ai.voice.experimental

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.io.Closeable
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Pilot uses the separately installed upstream Tiny-Ava engine; never falls back to cloud TTS. */
class AvaSpeech(context: Context) : Closeable {
    enum class Status { Loading, Ready, Speaking, Unavailable, Failed }
    private val app = context.applicationContext
    private val mutableStatus = MutableStateFlow(Status.Loading)
    val status = mutableStatus.asStateFlow()
    private var engine: TextToSpeech? = null
    private var activeId: String? = null
    private var closed = false

    init {
        engine = TextToSpeech(app, { result ->
            android.os.Handler(android.os.Looper.getMainLooper()).post {
                if (!closed) {
                    val tts = engine
                    val supported = result == TextToSpeech.SUCCESS &&
                        tts?.voices?.any { it.name == "fa-IR-parisa-local" && !it.isNetworkConnectionRequired } == true
                    mutableStatus.value = if (supported) Status.Ready else Status.Unavailable
                }
            }
        }, PACKAGE)
        engine?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(id: String?) { if (id == activeId) mutableStatus.value = Status.Speaking }
            override fun onDone(id: String?) { if (id == activeId) mutableStatus.value = Status.Ready }
            @Deprecated("Deprecated in Android") override fun onError(id: String?) {
                if (id == activeId) mutableStatus.value = Status.Failed
            }
        })
    }

    fun speak(text: String, mana: Boolean = false) {
        if (closed || text.isBlank() || mutableStatus.value !in setOf(Status.Ready, Status.Speaking, Status.Failed)) return
        val tts = engine ?: return
        val name = if (mana) "fa-IR-mana-local" else "fa-IR-parisa-local"
        val voice = tts.voices?.firstOrNull { it.name == name && !it.isNetworkConnectionRequired }
        if (voice == null || tts.setVoice(voice) != TextToSpeech.SUCCESS) {
            mutableStatus.value = Status.Unavailable
            return
        }
        val id = UUID.randomUUID().toString()
        activeId = id
        mutableStatus.value = Status.Speaking
        if (tts.speak(text.take(TextToSpeech.getMaxSpeechInputLength()), TextToSpeech.QUEUE_FLUSH, null, id) != TextToSpeech.SUCCESS)
            mutableStatus.value = Status.Failed
    }

    fun stop() {
        activeId = null
        engine?.stop()
        if (mutableStatus.value == Status.Speaking) mutableStatus.value = Status.Ready
    }

    override fun close() {
        closed = true
        stop()
        engine?.shutdown()
        engine = null
    }

    companion object {
        const val PACKAGE = "com.oncillaai.tinyava"
        const val DOWNLOAD = "https://github.com/mallahyari/tiny-ava/releases/latest/download/tiny-ava-v2.1.1-arm64.apk"
    }
}
