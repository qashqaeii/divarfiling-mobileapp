package ir.divarfiling.mobile.feature.ai.voice.experimental

import android.content.Context
import com.oncillaai.tinyava.data.AvaPersianVoice
import com.oncillaai.tinyava.data.SettingsState
import com.oncillaai.tinyava.engine.TinyAvaEngine
import com.oncillaai.tinyava.engine.SimpleAudioPlayer
import com.oncillaai.tinyava.engine.PersianTextNormalizer

internal fun createAvaBackend(context: Context): AvaBackend = object : AvaBackend {
    private val engine = TinyAvaEngine.getInstance(context)
    private val player = SimpleAudioPlayer()
    override fun prepare() = engine.ensureLoaded()
    override fun speak(text: String, mana: Boolean, cancelled: () -> Boolean) {
        val settings = SettingsState(
            persianVoice = if (mana) AvaPersianVoice.MANA else AvaPersianVoice.PARISA,
            speed = 1.4f, pitchSemitones = 0f, enablePhraseCache = false
        )
        for (sentence in PersianTextNormalizer.splitSentences(text)) {
            if (cancelled()) return
            val wave = engine.synthesizeSentence(sentence, settings, isCancelled = cancelled)
            if (cancelled()) return
            if (wave.isNotEmpty()) player.playBlocking(engine.floatToPcm16Bytes(wave), cancelled)
        }
    }
    override fun stop() = player.stop()
}
