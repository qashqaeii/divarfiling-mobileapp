package ir.divarfiling.mobile.feature.crm

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import ir.divarfiling.mobile.core.network.LinkedListingDto
import ir.divarfiling.mobile.core.share.DossierShareActions
import ir.divarfiling.mobile.core.util.PhoneNormalizer
import java.net.URI

/** Only routes with a known recipient; never infer a social username from a telephone number. */
internal data class LinkedListingShareTarget(val key: String, val uri: String, val pasteRequired: Boolean)

internal object ContactLinkedListingShare {
    private val profileHosts = linkedMapOf(
        "telegram" to "t.me",
        "bale" to "ble.ir",
        "rubika" to "rubika.ir",
        "eitaa" to "eitaa.com",
        "soroush" to "splus.ir",
        "instagram" to "instagram.com",
    )

    fun targets(phone: String?, activeChannels: List<String>, socialLinks: Map<String, String>): List<LinkedListingShareTarget> {
        val mobile = validMobile(phone)
        val digits = mobile?.let(PhoneNormalizer::digitsForMessaging)
        return buildList {
            if (digits != null) add(LinkedListingShareTarget("whatsapp", "https://wa.me/$digits", false))
            for (key in profileHosts.keys) {
                if (key == "bale" || key in activeChannels || !socialLinks[key].isNullOrBlank()) {
                    resolveTarget(key, socialLinks[key], phone)?.let { add(it) }
                }
            }
            if (mobile != null) add(LinkedListingShareTarget("sms", "smsto:$mobile", false))
        }
    }

    internal fun resolveTarget(key: String, rawValue: String?, phone: String? = null): LinkedListingShareTarget? {
        val host = profileHosts[key] ?: return null
        val raw = rawValue?.trim().orEmpty()
        val identity = profileIdentity(raw, host) ?: return null
        val mobile = validMobile(identity) ?: validMobile(phone).takeIf { raw.isBlank() }
        val handle = identity.takeIf {
            it.matches(if (key == "telegram") Regex("[a-zA-Z][a-zA-Z0-9_]{1,31}") else Regex("[a-zA-Z0-9_.-]{2,64}")) &&
                it.any(Char::isLetter) &&
                it.lowercase() !in setOf("share", "login", "joinchat", "explore", "accounts", "contact", "help", "s", "joinc")
        }
        val slug = when {
            handle != null -> handle
            key == "telegram" && mobile != null -> "+${PhoneNormalizer.digitsForMessaging(mobile)}"
            key == "bale" && mobile != null -> PhoneNormalizer.baleUserId(mobile)
            else -> return null
        }
        return LinkedListingShareTarget(key, "https://$host/$slug", key != "telegram")
    }

    internal fun validMobile(raw: String?): String? {
        val value = raw?.trim().orEmpty()
        if (value.isBlank() || value.any { !it.isDigit() && it !in "+- ()" }) return null
        return PhoneNormalizer.normalize(value).takeIf { PhoneNormalizer.isValidIranMobile(it) }
    }

    private fun profileIdentity(raw: String, host: String): String? {
        if (raw.isBlank()) return ""
        val candidate = if (raw.startsWith("$host/", ignoreCase = true) ||
            raw.startsWith("www.$host/", ignoreCase = true)) "https://$raw" else raw
        if (!candidate.contains("://")) return candidate.removePrefix("@").trim()
        val uri = runCatching { URI(candidate) }.getOrNull() ?: return null
        if (uri.scheme?.lowercase() !in setOf("http", "https") ||
            uri.host?.lowercase() !in setOf(host, "www.$host") || uri.userInfo != null ||
            uri.port != -1 || uri.query != null || uri.fragment != null) return null
        return uri.path.orEmpty().trim('/').takeIf { it.isNotBlank() && '/' !in it }
    }

    internal fun telegramNativeUri(target: LinkedListingShareTarget): String? {
        if (target.key != "telegram") return null
        val slug = target.uri.substringAfterLast('/')
        return if (slug.startsWith("+")) "tg://resolve?phone=${slug.drop(1)}"
            else "tg://resolve?domain=$slug"
    }

    private val preferredPackages = mapOf(
        "whatsapp" to listOf("com.whatsapp", "com.whatsapp.w4b"),
        "bale" to listOf("ir.nasim"),
        "telegram" to listOf("org.telegram.messenger", "org.telegram.messenger.web", "org.thunderdog.challegram"),
        "rubika" to listOf("ir.resaneh1.iptv"),
        "eitaa" to listOf("ir.eitaa.messenger"),
        "soroush" to listOf("mobi.mmdt.ottplus", "mobi.mmdt.ott"),
    )

    /** Preserve descriptive deposit/rent prices; bare amounts follow the CRM toman convention. */
    fun priceLabel(raw: String): String {
        val value = raw.trim()
        return if (value.matches(Regex("[0-9۰-۹٠-٩,٬]+"))) "$value تومان" else value
    }

    /** Keep each stored price and area, particularly separate deposit and rent amounts. */
    fun message(listings: List<LinkedListingDto>): String = listings.distinctBy { it.id }
        .joinToString("\n\n──────────\n\n") { listing ->
            buildList {
                add("🏠 " + (listing.title?.trim()?.takeIf { it.isNotEmpty() } ?: listing.token))
                listing.price?.trim()?.takeIf { it.isNotEmpty() }?.let { add("💰 قیمت: ${priceLabel(it)}") }
                listing.area?.trim()?.takeIf { it.isNotEmpty() }?.let { area ->
                    add("📐 متراژ: " + if (area.all(Char::isDigit)) "$area متر" else area)
                }
                listing.notes?.trim()?.takeIf { it.isNotEmpty() }?.let { add("✍️ $it") }
            }.joinToString("\n")
        }.takeIf { it.isNotEmpty() }?.plus("\n\n— پیشنهاد ویژه مشاور شما").orEmpty()

    fun open(context: Context, target: LinkedListingShareTarget, message: String): Boolean =
        message.takeIf { it.isNotBlank() }?.let { openTarget(context, target, it) } ?: false

    /** Prefer a recipient-specific app intent; fall back to that same verified HTTPS target. */
    internal fun openTarget(context: Context, target: LinkedListingShareTarget, message: String? = null): Boolean {
        val text = message.orEmpty()
        val paste = text.isNotBlank() && (target.pasteRequired ||
            (target.key in setOf("whatsapp", "telegram") && text.length > 4000))
        fun withDraft(uri: Uri): Uri = if (text.isNotBlank() && !paste &&
            target.key in setOf("whatsapp", "telegram")) uri.buildUpon().appendQueryParameter("text", text).build() else uri
        fun launch(intent: Intent): Boolean = runCatching {
            context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }.isSuccess
        val web = withDraft(Uri.parse(target.uri))
        if (paste) DossierShareActions.copyToClipboard(context, text)
        val native = telegramNativeUri(target)?.let { withDraft(Uri.parse(it)) } ?: web
        val opened = if (target.key == "sms") {
            launch(Intent(Intent.ACTION_SENDTO, web).putExtra("sms_body", text).putExtra(Intent.EXTRA_TEXT, text))
        } else {
            preferredPackages[target.key].orEmpty().any { pkg ->
                launch(Intent(Intent.ACTION_VIEW, native).setPackage(pkg))
            } || (target.key == "telegram" && launch(Intent(Intent.ACTION_VIEW, native))) ||
                launch(Intent(Intent.ACTION_VIEW, web))
        }
        if (opened && paste) {
            Toast.makeText(context, "متن کپی شد؛ در گفتگوی مخاطب جای‌گذاری کنید", Toast.LENGTH_LONG).show()
        } else if (!opened) {
            if (text.isNotBlank()) DossierShareActions.copyToClipboard(context, text)
            Toast.makeText(context, if (text.isNotBlank()) "باز کردن پیام‌رسان ممکن نیست؛ متن کپی شد" else "باز کردن پیام‌رسان ممکن نیست", Toast.LENGTH_LONG).show()
        }
        return opened
    }
}
