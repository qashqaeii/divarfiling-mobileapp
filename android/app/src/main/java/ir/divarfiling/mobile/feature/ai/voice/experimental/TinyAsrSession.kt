package ir.divarfiling.mobile.feature.ai.voice.experimental

import org.json.JSONArray
import java.io.Closeable

/** JNI contract for tinyasr C API v8. All operations are serialized. */
class TinyAsrSession(modelPath: String, vadPath: String) : Closeable {
    private var handle = 0L
    private val committed = mutableListOf<String>()
    private var partial = emptyList<String>()
    var endOfTurn = false
        private set
    init {
        check(nativeAvailable) { "موتور بومی لومبالو در این بیلد موجود نیست." }
        handle = nativeOpen(modelPath, vadPath)
        check(handle != 0L) { "مدل تشخیص گفتار بارگذاری نشد." }
    }

    @Synchronized fun push(samples: ShortArray): String {
        check(handle != 0L)
        endOfTurn = false
        return consume(nativePush(handle, samples))
    }

    @Synchronized fun finish(): String {
        check(handle != 0L)
        return consume(nativeFinish(handle))
    }

    private fun words(array: JSONArray?): List<String> {
        if (array == null) return emptyList()
        return (0 until array.length()).mapNotNull { index ->
            array.optJSONObject(index)?.optString("text")?.takeIf { it.isNotBlank() }
        }
    }

    private fun consume(raw: String): String {
        val events = JSONArray(raw)
        for (i in 0 until events.length()) {
            val event = events.getJSONObject(i)
            when (event.optString("type")) {
                "commit" -> { committed.addAll(words(event.optJSONArray("words"))); partial = emptyList() }
                "replace" -> { committed.clear(); committed.addAll(words(event.optJSONArray("words"))); partial = emptyList() }
                "eou" -> if (event.optDouble("p", 0.0) > 0.5) endOfTurn = true
                "partial" -> partial = words(event.optJSONArray("open")) + words(event.optJSONArray("tail"))
            }
        }
        return cleanVoiceTranscript((committed + partial).joinToString(" "))
    }

    @Synchronized override fun close() {
        if (handle != 0L) { nativeClose(handle); handle = 0 }
    }

    private external fun nativeOpen(model: String, vad: String): Long
    private external fun nativePush(handle: Long, pcm: ShortArray): String
    private external fun nativeFinish(handle: Long): String
    private external fun nativeClose(handle: Long)

    companion object {
        val nativeAvailable: Boolean = runCatching { System.loadLibrary("df_tinyasr") }.isSuccess
    }
}
