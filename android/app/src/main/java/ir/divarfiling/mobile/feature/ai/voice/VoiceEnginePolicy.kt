package ir.divarfiling.mobile.feature.ai.voice

import java.net.URI

internal object VoiceEnginePolicy {
    const val URL = "https://divarfiling.ir/api/public-assistant/voice/android/"
    fun trustedOrigin(raw: String): Boolean = runCatching {
        val uri = URI(raw)
        uri.scheme == "https" && uri.host == "divarfiling.ir" &&
            uri.userInfo == null && (uri.port == -1 || uri.port == 443)
    }.getOrDefault(false)

    fun trustedNavigation(raw: String, mainFrame: Boolean): Boolean = mainFrame && raw == URL
}
