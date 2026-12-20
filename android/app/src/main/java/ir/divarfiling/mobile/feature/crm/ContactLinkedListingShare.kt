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
            for ((key, host) in profileHosts) {
                val raw = socialLinks[key]?.trim().orEmpty()
                val handle = profileHandle(raw, host)
                val storedMobile = validMobile(raw)
                // A malformed explicit identity is not a reason to guess another recipient.
                val channelMobile = storedMobile ?: mobile.takeIf { raw.isBlank() }
                val slug = when {
                    handle != null -> handle
                    key == "telegram" && (key in activeChannels || raw.isNotBlank()) && channelMobile != null ->
                        "+${PhoneNormalizer.digitsForMessaging(channelMobile)}"
                    key == "bale" && channelMobile != null -> PhoneNormalizer.baleUserId(channelMobile)
                    else -> null
                }
                if (!slug.isNullOrBlank()) add(LinkedListingShareTarget(key, "https://$host/$slug", true))
            }
            if (mobile != null) add(LinkedListingShareTarget("sms", "smsto:$mobile", false))
        }
    }

    private fun validMobile(raw: String?): String? {
        val value = raw?.trim().orEmpty()
        if (value.isBlank() || value.any { !it.isDigit() && it !in "+- ()" }) return null
        return PhoneNormalizer.normalize(value).takeIf { PhoneNormalizer.isValidIranMobile(it) }
    }

    private fun profileHandle(raw: String, host: String): String? {
        if (raw.isBlank()) return null
        val handle = if (raw.contains("://")) {
            val uri = runCatching { URI(raw) }.getOrNull() ?: return null
            if (uri.scheme != "https" || uri.host?.lowercase() !in setOf(host, "www.$host") ||
                uri.userInfo != null || uri.port != -1 || uri.query != null || uri.fragment != null) return null
            uri.path.orEmpty().trim('/')
        } else {
            raw.removePrefix("@")
        }
        // Do not treat phone-derived social values, multi-segment URLs or generic service pages as identities.
        if (!handle.matches(Regex("[a-zA-Z0-9_.-]{2,64}")) || handle.none { it.isLetter() }) return null
        if (handle.lowercase() in setOf("share", "login", "joinchat", "explore", "accounts", "contact", "help")) return null
        return handle
    }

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

    fun open(context: Context, target: LinkedListingShareTarget, message: String): Boolean {
        if (message.isBlank()) return false
        // Very long WhatsApp messages are copied instead of creating an oversized deep link.
        val paste = target.pasteRequired || (target.key == "whatsapp" && message.length > 4000)
        return runCatching {
            val uri = Uri.parse(target.uri)
            val intent = when {
                target.key == "sms" -> Intent(Intent.ACTION_SENDTO, uri).putExtra("sms_body", message)
                target.key == "whatsapp" && !paste -> Intent(Intent.ACTION_VIEW,
                    uri.buildUpon().appendQueryParameter("text", message).build())
                else -> Intent(Intent.ACTION_VIEW, uri)
            }
            if (paste) DossierShareActions.copyToClipboard(context, message)
            context.startActivity(intent)
            if (paste) Toast.makeText(context, "متن کپی شد؛ در گفتگوی مخاطب جای‌گذاری و ارسال کنید", Toast.LENGTH_LONG).show()
            true
        }.getOrElse {
            Toast.makeText(context, "باز کردن پیام‌رسان ممکن نیست؛ دوباره امتحان کنید", Toast.LENGTH_SHORT).show()
            false
        }
    }
}
