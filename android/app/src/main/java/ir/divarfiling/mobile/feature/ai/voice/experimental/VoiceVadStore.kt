package ir.divarfiling.mobile.feature.ai.voice.experimental

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.zip.GZIPInputStream
import kotlin.coroutines.coroutineContext

class VoiceVadStore(context: Context) {
    private val directory = File(context.noBackupFilesDir, "voice-engine-v2")
    val file = File(directory, "silero-vad-v8.onnx")
    fun isReady() = file.isFile && file.length() in 100_000L..8_000_000L

    suspend fun install(): File = withContext(Dispatchers.IO) {
        if (isReady()) return@withContext file
        check(directory.isDirectory || directory.mkdirs())
        val partial = File.createTempFile("vad-", ".part", directory)
        val connection = URL(URL_PINNED).openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = 15000
            connection.readTimeout = 30000
            check(connection.responseCode == 200) { "VAD HTTP ${connection.responseCode}" }
            connection.inputStream.buffered().use { raw ->
                raw.mark(2)
                val gzip = raw.read() == 0x1f && raw.read() == 0x8b
                raw.reset()
                val input = if (gzip) GZIPInputStream(raw) else raw
                input.use {
                    partial.outputStream().use { output ->
                        val buffer = ByteArray(32768)
                        var total = 0L
                        while (true) {
                            coroutineContext.ensureActive()
                            val n = it.read(buffer)
                            if (n < 0) break
                            total += n
                            check(total <= 8_000_000L) { "VAD file too large" }
                            output.write(buffer, 0, n)
                        }
                        check(total >= 100_000L) { "Incomplete VAD file" }
                    }
                }
            }
            check(partial.renameTo(file)) { "Unable to install VAD" }
            file
        } finally {
            connection.disconnect()
            partial.delete()
        }
    }

    companion object {
        const val URL_PINNED = "https://raw.githubusercontent.com/dkaraush/tinyasr/4171b3adb0b5fbeb99864435910d21cc40057652/models/silero_vad.onnx.gz"
    }
}
