package ir.divarfiling.mobile.feature.ai.voice

/**
 * Platform-independent contract for an on-device ASR/TTS implementation.
 *
 * Implementations must run model inference off the main thread and must not
 * silently fall back to a WebView, a remote recognizer, or Android SpeechRecognizer.
 */
interface NativeAsrRuntime : AutoCloseable {
    /** Load and validate the pinned Lombalo model and Silero VAD assets. */
    fun prepare(modelPath: String, vadPath: String)
    fun begin()
    /** 16 kHz mono normalized PCM; called in capture order. */
    fun accept(pcm: FloatArray)
    /** Flush the utterance and return its final recognized Persian text. */
    fun finish(): String
    override fun close()
}

interface NativeTtsRuntime : AutoCloseable {
    /** Load a verified Tiny-Ava voice model and its Persian text frontend. */
    fun prepare(modelPath: String, frontendPath: String)
    /** Generate 24 kHz mono PCM16. */
    fun synthesize(text: String): ShortArray
    override fun close()
}

/**
 * Fail closed until actual native inference is linked. This avoids reporting
 * an installed/downloaded model as a working recognizer or synthesizer.
 */
class NativeVoiceRuntimeUnavailable(message: String) : IllegalStateException(message)

object NativeVoiceRuntimeStatus {
    const val ASR_LINKED = false
    const val TTS_LINKED = false

    fun requireAsr() {
        if (!ASR_LINKED) throw NativeVoiceRuntimeUnavailable(
            "TinyASR Android native inference library is not linked",
        )
    }

    fun requireTts() {
        if (!TTS_LINKED) throw NativeVoiceRuntimeUnavailable(
            "Tiny-Ava Android ONNX inference runtime is not linked",
        )
    }
}
