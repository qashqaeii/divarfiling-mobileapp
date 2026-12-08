package ir.divarfiling.mobile.feature.ai.voice.experimental

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import kotlin.coroutines.coroutineContext

/** Experimental model storage; never touches the legacy recognizer. */
class VoiceModelStore(context: Context) {
    private val directory = File(context.noBackupFilesDir, "voice-engine-v2")
    val lombalo = File(directory, "en-fa.tzf")
    fun isReady(): Boolean = lombalo.isFile && lombalo.length() == MODEL_BYTES &&
        runCatching { lombalo.inputStream().use { input ->
            val header = ByteArray(4)
            input.read(header) == 4 && header.contentEquals(byteArrayOf(84, 90, 70, 51))
        } }.getOrDefault(false)

    suspend fun install(onProgress: (Float) -> Unit): File = withContext(Dispatchers.IO) {
        if (isReady()) return@withContext lombalo
        check(directory.exists() || directory.mkdirs())
        val partial = File.createTempFile("lombalo-", ".part", directory)
        val connection = URL(MODEL_URL).openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = 15000
            connection.readTimeout = 30000
            check(connection.responseCode == 200) { "HTTP ${connection.responseCode}" }
            var received = 0L
            connection.inputStream.use { input ->
                partial.outputStream().use { output ->
                    val buffer = ByteArray(65536)
                    while (true) {
                        coroutineContext.ensureActive()
                        val size = input.read(buffer)
                        if (size < 0) break
                        received += size
                        check(received <= MODEL_BYTES) { "Unexpected model size" }
                        output.write(buffer, 0, size)
                        onProgress(received.toFloat() / MODEL_BYTES)
                    }
                }
            }
            check(received == MODEL_BYTES) { "Incomplete model" }
            check(partial.inputStream().use { input ->
                val header = ByteArray(4)
                input.read(header) == 4 && header.contentEquals(byteArrayOf(84, 90, 70, 51))
            }) { "Invalid TZF3 header" }
            check(partial.renameTo(lombalo)) { "Unable to install model" }
            lombalo
        } finally {
            connection.disconnect()
            partial.delete()
        }
    }

    companion object {
        const val MODEL_BYTES = 34619127L
        const val MODEL_URL = "https://huggingface.co/lombalo/persian-lombalo/resolve/main/en-fa.tzf"
    }
}
