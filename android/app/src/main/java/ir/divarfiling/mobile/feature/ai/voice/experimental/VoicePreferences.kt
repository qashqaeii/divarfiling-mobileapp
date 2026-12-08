package ir.divarfiling.mobile.feature.ai.voice.experimental

import android.content.Context

internal data class VoicePreferences(
    val mana: Boolean = false,
    val speed: Float = 1.25f,
    val pitch: Float = 0f,
    val silenceMs: Int = 1800,
    val sensitivity: Float = 0.035f,
    val greeting: Boolean = true,
    val autoListen: Boolean = true,
    val autoSubmit: Boolean = true,
    val smartPronunciation: Boolean = true,
    val pronunciationDictionary: String = "",
) {
    fun save(context: Context) {
        context.getSharedPreferences("df_voice_lab", Context.MODE_PRIVATE).edit()
            .putBoolean("mana", mana).putFloat("speed", speed).putFloat("pitch", pitch)
            .putInt("silence", silenceMs).putFloat("sensitivity", sensitivity)
            .putBoolean("greeting", greeting).putBoolean("autoListen", autoListen)
            .putBoolean("autoSubmit", autoSubmit)
            .putBoolean("smartPronunciation", smartPronunciation)
            .putString("pronunciationDictionary", pronunciationDictionary.take(16000)).apply()
    }
    companion object {
        fun load(context: Context): VoicePreferences {
            val p = context.getSharedPreferences("df_voice_lab", Context.MODE_PRIVATE)
            return VoicePreferences(p.getBoolean("mana", false), p.getFloat("speed", 1.25f).coerceIn(0.8f,1.5f),
                p.getFloat("pitch",0f).coerceIn(-3f,3f), p.getInt("silence",1800).coerceIn(1000,3500),
                p.getFloat("sensitivity",0.035f).coerceIn(0.01f,0.08f),
                p.getBoolean("greeting",true), p.getBoolean("autoListen",true), p.getBoolean("autoSubmit",true),
                p.getBoolean("smartPronunciation",true), p.getString("pronunciationDictionary", "").orEmpty())
        }
    }
}
