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
        val prefs = VoicePreferences.load(context)
        val settings = SettingsState(
            persianVoice = if (mana) AvaPersianVoice.MANA else AvaPersianVoice.PARISA,
            speed = prefs.speed, pitchSemitones = prefs.pitch, enablePhraseCache = false
        )
        val prepared = PersianSpeechText.prepare(text, prefs.smartPronunciation,
            PersianSpeechText.parseDictionary(prefs.pronunciationDictionary))
        for (sentence in PersianTextNormalizer.splitSentences(prepared)) {
            if (cancelled()) return
            val wave = engine.synthesizeSentence(sentence, settings, isCancelled = cancelled)
            if (cancelled()) return
            if (wave.isNotEmpty()) {
                // Keep the final phoneme ahead of the streaming AudioTrack drain boundary.
                val padded = wave.copyOf(wave.size + TinyAvaEngine.SAMPLE_RATE * 300 / 1000)
                player.playBlocking(engine.floatToPcm16Bytes(padded), cancelled)
            }
        }
    }
    override fun stop() = player.stop()
}
