package ir.divarfiling.mobile.feature.filing

import ir.divarfiling.mobile.core.util.PhoneNormalizer
import java.net.URI
import java.util.Locale

/** Account state and listing contact outcome are independent. */
internal object DivarContactPolicy {
    fun state(value: String?): String = when (value?.lowercase(Locale.ROOT)) {
        "connect" -> "connect"
        "reconnect" -> "reconnect"
        "fetch" -> "fetch"
        "review" -> "review"
        "captcha" -> "captcha"
        "provider_blocked" -> "provider_blocked"
        else -> "review"
    }

    fun failureState(code: String?, previous: String): String = when (code?.lowercase(Locale.ROOT)) {
        "no_session", "session_expired", "auth_expired" -> "reconnect"
        "session_unverified" -> "review"
        "captcha_required" -> "captcha"
        "provider_blocked" -> "provider_blocked"
        else -> state(previous)
    }

    fun isExpiredOtp(code: String?): Boolean = code.equals("otp_expired", ignoreCase = true)

    fun mayFetchAfterLogin(requested: Boolean, accountState: String, existingPhone: String, outcome: String): Boolean =
        requested && accountState == "fetch" && existingPhone.isBlank() && outcome != "chat_only"

    fun normalizeOtp(input: String): String = input.mapNotNull { ch ->
        when (ch) {
            in '0'..'9' -> ch
            in '۰'..'۹' -> '0' + (ch - '۰')
            in '٠'..'٩' -> '0' + (ch - '٠')
            else -> null
        }
    }.joinToString("").take(8)

    fun validPhone(value: String?): String? = PhoneNormalizer.normalize(value).takeIf {
        PhoneNormalizer.isValidIranContactPhone(it)
    }

    /** Never launch a provider challenge on a third-party origin. */
    fun officialUrl(value: String?): String? {
        val url = value?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        val uri = runCatching { URI(url) }.getOrNull() ?: return null
        return url.takeIf {
            uri.scheme.equals("https", true) &&
                uri.host?.lowercase(Locale.ROOT) in setOf("divar.ir", "www.divar.ir") &&
                uri.rawUserInfo == null && uri.port in setOf(-1, 443)
        }
    }
}
