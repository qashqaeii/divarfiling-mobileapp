package ir.divarfiling.mobile.feature.ai.voice

import android.content.Context
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.net.URI
import java.security.MessageDigest

/**
 * Verified, atomic and private model installation for future on-device runtimes.
 * Never executes a model unless its pinned SHA-256 matches.
 * Network I/O must run on Dispatchers.IO, never the UI thread.
 */
class VoiceModelStore(private val context: Context) {
    private val directory = File(context.filesDir, "voice-models").apply { mkdirs() }

    data class Model(
        val name: String,
        val url: String,
        val sha256: String,
        val maxBytes: Long,
    ) {
        init {
            require(name.matches(Regex("[a-zA-Z0-9._-]{1,96}")) && name != "." && name != "..")
            val parsed = URI(url)
            require(parsed.scheme == "https" && parsed.host == "divarfiling.ir" && parsed.userInfo == null && parsed.port == -1 && parsed.rawQuery == null && parsed.rawFragment == null && parsed.rawPath.startsWith("/") && !parsed.rawPath.contains("..")) { "Untrusted model URL" }
            require(sha256.matches(Regex("[0-9a-fA-F]{64}")))
            require(maxBytes in 1..250_000_000)
        }
    }

    @Synchronized
    fun getVerified(model: Model): File? {
        val file = File(directory, model.name)
        return file.takeIf { it.isFile && it.length() <= model.maxBytes && digest(it).equals(model.sha256, true) }
    }

    @Synchronized
    fun install(model: Model, onProgress: (Int) -> Unit = {}): File {
        getVerified(model)?.let { onProgress(100); return it }
        val target = File(directory, model.name)
        // Native APKs can bundle verified models; this avoids network setup
        // and ensures first-run offline transcription.
        if (context.assets.list("voice-models")?.contains(model.name) == true) {
            val bundled = File.createTempFile("voice-bundled-", ".part", directory)
            try {
                context.assets.open("voice-models/" + model.name).use { input ->
                    FileOutputStream(bundled).use { output ->
                        val buffer = ByteArray(32 * 1024)
                        var total = 0L
                        while (true) {
                            val n = input.read(buffer)
                            if (n < 0) break
                            total += n
                            require(total <= model.maxBytes) { "Bundled model too large" }
                            output.write(buffer, 0, n)
                        }
                        output.fd.sync()
                    }
                }
                require(bundled.length() > 0 && digest(bundled).equals(model.sha256, true)) {
                    "Bundled model checksum mismatch"
                }
                require(bundled.renameTo(target)) { "Bundled model install failed" }
                onProgress(100)
                return target
            } finally {
                bundled.delete()
            }
        }
        val temporary = File.createTempFile("voice-", ".part", directory)
        try {
            val connection = URL(model.url).openConnection() as HttpURLConnection
            connection.connectTimeout = 15_000
            connection.readTimeout = 30_000
            connection.instanceFollowRedirects = false
            try {
                require(connection.responseCode == 200) { "Model HTTP ${connection.responseCode}" }
                val declared = connection.contentLengthLong
                require(declared < 0 || declared <= model.maxBytes) { "Model too large" }
                var received = 0L
                connection.inputStream.use { input ->
                    FileOutputStream(temporary).use { output ->
                        val buffer = ByteArray(32 * 1024)
                        while (true) {
                            val count = input.read(buffer)
                            if (count < 0) break
                            received += count
                            require(received <= model.maxBytes) { "Model size exceeded" }
                            output.write(buffer, 0, count)
                            if (declared > 0) onProgress((received * 100 / declared).toInt().coerceIn(0, 99))
                        }
                        output.fd.sync()
                    }
                }
                require(received > 0 && digest(temporary).equals(model.sha256, true)) {
                    "Model checksum mismatch"
                }
                require(temporary.renameTo(target)) { "Atomic model install failed" }
                onProgress(100)
                return target
            } finally {
                connection.disconnect()
            }
        } finally {
            temporary.delete()
        }
    }

    private fun digest(file: File): String {
        val md = MessageDigest.getInstance("SHA-256")
        file.inputStream().buffered().use { input ->
            val bytes = ByteArray(32 * 1024)
            while (true) {
                val count = input.read(bytes)
                if (count < 0) break
                md.update(bytes, 0, count)
            }
        }
        return md.digest().joinToString("") { "%02x".format(it) }
    }
}
