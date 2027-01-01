package ir.divarfiling.mobile.feature.crm

import android.content.Context
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import ir.divarfiling.mobile.R
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.share.DossierShareActions

data class ContactShareChannel(
    val key: String,
    val label: String,
    val accent: Color,
    @DrawableRes val iconRes: Int? = null,
    val emoji: String? = null,
    val vectorIcon: ImageVector? = null,
)

data class PendingContactSocialShare(
    val channel: String,
    val message: String,
    val phone: String? = null,
    val socialLinks: Map<String, String> = emptyMap(),
)

object ContactSocialShare {
    private val messagingOrder = listOf(
        "whatsapp", "sms", "bale", "telegram", "rubika", "soroush", "eitaa", "instagram",
    )

    fun resolveMessagingChannels(
        phone: String?,
        activeChannels: List<String>,
        socialLinks: Map<String, String>,
    ): List<ContactShareChannel> {
        val available = ContactLinkedListingShare.targets(phone, activeChannels, socialLinks).map { it.key }.toSet()
        return messagingOrder.filter { it in available }.mapNotNull { channelButton(it) }
    }

    private fun channelButton(key: String): ContactShareChannel? = when (key) {
        "sms" -> ContactShareChannel(
            key = key, label = "پیامک", accent = Color(0xFF2563EB),
            vectorIcon = DfIcons.MessageSquare,
        )
        "whatsapp" -> ContactShareChannel(
            key = key,
            label = "واتساپ",
            accent = Color(0xFF25D366),
            iconRes = R.drawable.ic_whatsapp,
        )
        "bale" -> ContactShareChannel(
            key = key,
            label = "بله",
            accent = Color(0xFF00C2A8),
            emoji = "💬",
            vectorIcon = DfIcons.MessageCircle,
        )
        "telegram" -> ContactShareChannel(
            key = key,
            label = "تلگرام",
            accent = Color(0xFF2AABEE),
            emoji = "✈️",
            vectorIcon = DfIcons.Send,
        )
        "rubika" -> ContactShareChannel(
            key = key,
            label = "روبیکا",
            accent = Color(0xFF6C2BD9),
            emoji = "💜",
            vectorIcon = DfIcons.MessageSquare,
        )
        "soroush" -> ContactShareChannel(
            key = key,
            label = "سروش",
            accent = Color(0xFF1E6BFF),
            emoji = "📱",
            vectorIcon = DfIcons.MessageCircle,
        )
        "eitaa" -> ContactShareChannel(
            key = key,
            label = "ایتا",
            accent = Color(0xFFF7941D),
            emoji = "📨",
            vectorIcon = DfIcons.Send,
        )
        "instagram" -> ContactShareChannel(
            key = key,
            label = "اینستاگرام",
            accent = Color(0xFFE1306C),
            emoji = "📷",
            vectorIcon = DfIcons.Share2,
        )
        else -> CrmContactChannels.channelDef(key)?.let { def ->
            ContactShareChannel(
                key = def.key,
                label = def.label,
                accent = def.accent,
                vectorIcon = def.icon,
            )
        }
    }

    /**
     * Open the exact social profile saved for this contact, without sending a message.
     * Do not infer a username from a phone number: that may open the wrong account.
     */
    fun openContactProfile(context: Context, channel: String, rawHandle: String?) {
        val target = ContactLinkedListingShare.resolveTarget(channel, rawHandle)
        if (target == null) {
            Toast.makeText(context, "آیدی معتبر پیام‌رسان را در ویرایش مخاطب ثبت کنید", Toast.LENGTH_LONG).show()
            return
        }
        // Preserve the already-working Bale contact link for legacy stored mobile values.
        val legacyBale = if (channel == "bale") ContactLinkedListingShare.validMobile(rawHandle) else null
        ContactLinkedListingShare.openTarget(context,
            if (legacyBale != null) target.copy(uri = "https://ble.ir/$legacyBale") else target)
    }

    fun open(context: Context, pending: PendingContactSocialShare) {
        open(
            context = context,
            channel = pending.channel,
            message = pending.message,
            phone = pending.phone,
            socialLinks = pending.socialLinks,
        )
    }

    fun open(
        context: Context,
        channel: String,
        message: String,
        phone: String?,
        socialLinks: Map<String, String>,
    ) {
        val text = message.trim()
        if (text.isBlank()) return
        when (channel) {
            "copy" -> {
                DossierShareActions.copyToClipboard(context, text)
                Toast.makeText(context, "متن آماده ارسال کپی شد", Toast.LENGTH_SHORT).show()
            }
            in messagingOrder -> {
                val target = ContactLinkedListingShare.targets(phone, listOf(channel), socialLinks)
                    .firstOrNull { it.key == channel }
                if (target != null) {
                    ContactLinkedListingShare.open(context, target, text)
                } else {
                    Toast.makeText(context, "شماره یا آیدی معتبر مخاطب را ثبت کنید", Toast.LENGTH_LONG).show()
                }
            }
            "other" -> DossierShareActions.shareText(context, text, "ارسال پیام")
            else -> Toast.makeText(context, "روش ارسال معتبر نیست", Toast.LENGTH_SHORT).show()
        }
    }
}

