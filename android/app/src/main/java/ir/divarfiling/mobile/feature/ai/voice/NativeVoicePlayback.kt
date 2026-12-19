package ir.divarfiling.mobile.feature.ai.voice

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Native 24 kHz mono playback for PCM16 output produced by an on-device TTS engine.
 * Playback runs on the caller's background thread; call stop() to interrupt.
 * This class does not synthesize speech.
 */
class NativeVoicePlayback {
    private val playing = AtomicBoolean(false)
    @Volatile private var track: AudioTrack? = null
    @Volatile private var playbackThread: Thread? = null

    @Synchronized
    fun play(pcm: ShortArray, sampleRate: Int = 24_000) {
        require(sampleRate in 8_000..48_000)
        check(!playing.get() && playbackThread == null) { "Audio playback already active" }
        if (pcm.isEmpty()) return
        val minimum = AudioTrack.getMinBufferSize(
            sampleRate, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT,
        )
        check(minimum > 0) { "AudioTrack configuration unsupported" }
        val audio = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANT)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build(),
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build(),
            )
            .setBufferSizeInBytes(maxOf(minimum, 4096))
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()
        check(audio.state == AudioTrack.STATE_INITIALIZED) {
            audio.release()
            "AudioTrack initialization failed"
        }
        track = audio
        playbackThread = Thread.currentThread()
        playing.set(true)
        try {
            audio.play()
            var offset = 0
            while (playing.get() && offset < pcm.size) {
                val count = audio.write(
                    pcm, offset, minOf(2048, pcm.size - offset), AudioTrack.WRITE_BLOCKING,
                )
                if (count <= 0) error("AudioTrack write error: $count")
                offset += count
            }
            // Avoid truncating the final buffered samples during normal completion.
            if (playing.get()) {
                val durationMs = ((pcm.size.toLong() * 1000) / sampleRate).coerceAtMost(120_000)
                val deadline = android.os.SystemClock.elapsedRealtime() + durationMs + 1000
                while (playing.get() && audio.playbackHeadPosition.toLong() < pcm.size &&
                    android.os.SystemClock.elapsedRealtime() < deadline) {
                    Thread.sleep(15)
                }
            }
        } finally {
            playing.set(false)
            runCatching { audio.pause(); audio.flush(); audio.release() }
            Thread.interrupted() // Clear cancellation so a pooled inference thread can be reused.
            if (track === audio) track = null
            if (playbackThread === Thread.currentThread()) playbackThread = null
        }
    }

    fun stop() {
        playing.set(false)
        runCatching { track?.pause() }
        runCatching { track?.flush() }
        playbackThread?.interrupt()
    }

    fun isPlaying(): Boolean = playing.get()
}
