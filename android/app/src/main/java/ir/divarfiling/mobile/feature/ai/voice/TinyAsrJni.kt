package ir.divarfiling.mobile.feature.ai.voice

import org.json.JSONArray

/**
 * JNI entry points backed by upstream dkaraush/tinyasr C API.
 * The shared library must be built and packaged for the device ABI.
 */
internal object TinyAsrJni {
    init { System.loadLibrary("df_tinyasr") }

    external fun open(asrPath: String, vadPath: String): Long
    external fun begin(pointer: Long)
    external fun push(pointer: Long, samples: FloatArray): String?
    external fun finish(pointer: Long): String?
    external fun release(pointer: Long)
}

/**
 * Model and session access is serialized by NativeAsrSession's executor.
 * TinyASR emits event arrays; committed words are accumulated and replaced
 * only when a final replacement event is received.
 */
class TinyAsrNativeRuntime : NativeAsrRuntime {
    private var handle = 0L
    private val committed = StringBuilder()

    override fun prepare(modelPath: String, vadPath: String) {
        check(handle == 0L) { "TinyASR already prepared" }
        require(java.io.File(modelPath).isFile && java.io.File(vadPath).isFile)
        handle = TinyAsrJni.open(modelPath, vadPath)
        check(handle != 0L) { "TinyASR initialization failed" }
    }

    override fun begin() {
        check(handle != 0L) { "TinyASR not prepared" }
        committed.clear()
        TinyAsrJni.begin(handle)
    }

    override fun accept(pcm: FloatArray) {
        check(handle != 0L)
        consume(TinyAsrJni.push(handle, pcm))
    }

    override fun finish(): String {
        check(handle != 0L)
        consume(TinyAsrJni.finish(handle))
        return committed.toString().trim()
    }

    private fun consume(json: String?) {
        if (json.isNullOrBlank()) return
        val events = JSONArray(json)
        for (i in 0 until events.length()) {
            val event = events.optJSONObject(i) ?: continue
            when (event.optString("type")) {
                "commit", "replace" -> {
                    val words = event.optJSONArray("words") ?: continue
                    val phrase = buildString {
                        for (j in 0 until words.length()) {
                            val word = words.optJSONObject(j)?.optString("text").orEmpty()
                            if (word.isNotBlank()) {
                                if (isNotEmpty()) append(' ')
                                append(word)
                            }
                        }
                    }
                    if (event.optString("type") == "replace") committed.clear()
                    if (phrase.isNotBlank()) {
                        if (committed.isNotEmpty()) committed.append(' ')
                        committed.append(phrase)
                    }
                }
            }
        }
    }

    override fun close() {
        val previous = handle
        handle = 0L
        if (previous != 0L) TinyAsrJni.release(previous)
    }
}
