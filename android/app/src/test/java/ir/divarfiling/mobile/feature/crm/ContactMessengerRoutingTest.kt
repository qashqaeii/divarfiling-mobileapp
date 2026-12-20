package ir.divarfiling.mobile.feature.crm

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ContactMessengerRoutingTest {
    @Test fun telegramUsesChatDeepLinkForPhoneOrUsername() {
        val phone = ContactLinkedListingShare.resolveTarget("telegram", "۰۹۱۲۱۲۳۴۵۶۷")!!
        assertEquals("https://t.me/+989121234567", phone.uri)
        assertEquals("tg://resolve?phone=989121234567", ContactLinkedListingShare.telegramNativeUri(phone))
        val user = ContactLinkedListingShare.resolveTarget("telegram", "https://t.me/sample_user")!!
        assertEquals("tg://resolve?domain=sample_user", ContactLinkedListingShare.telegramNativeUri(user))
        assertEquals(phone.uri, ContactLinkedListingShare.resolveTarget("telegram", "https://t.me/+989121234567")?.uri)
    }

    @Test fun domesticSocialLinksAcceptRealHandlesAndRejectPhoneGuesses() {
        for ((channel, host) in mapOf("rubika" to "rubika.ir", "eitaa" to "eitaa.com", "soroush" to "splus.ir")) {
            val target = ContactLinkedListingShare.resolveTarget(channel, "@sample_user")!!
            assertEquals("https://$host/sample_user", target.uri)
            assertTrue(target.pasteRequired)
            assertEquals(target, ContactLinkedListingShare.resolveTarget(channel, "$host/sample_user"))
            assertEquals(target, ContactLinkedListingShare.resolveTarget(channel, "http://$host/sample_user"))
            assertNull(ContactLinkedListingShare.resolveTarget(channel, "09121234567"))
            assertNull(ContactLinkedListingShare.resolveTarget(channel, null, "09121234567"))
            assertNull(ContactLinkedListingShare.resolveTarget(channel, "https://other.example/sample_user"))
            assertNull(ContactLinkedListingShare.resolveTarget(channel, "https://$host/joinchat/invite"))
        }
    }

    @Test fun malformedTelegramLinkDoesNotFallbackToAnotherIdentity() {
        assertNull(ContactLinkedListingShare.resolveTarget("telegram", "https://other.example/sample_user", "09121234567"))
        assertNull(ContactLinkedListingShare.resolveTarget("telegram", "https://t.me", "09121234567"))
        assertNull(ContactLinkedListingShare.resolveTarget("telegram", "t.me", "09121234567"))
    }

    @Test fun editingPhonePreservesExplicitSocialIdentities() {
        val saved = mapOf("telegram" to "@sample_user", "bale" to "09121234567", "rubika" to "rubika_user")
        val updated = CrmContactChannels.syncPhoneDerivedSocialLinks(saved.keys, "09351234567", saved, "09121234567")
        assertEquals("@sample_user", updated["telegram"])
        assertEquals("09351234567", updated["bale"])
        assertEquals("rubika_user", updated["rubika"])
        assertNull(CrmContactChannels.autoSocialHandle("eitaa", "09121234567"))
    }
}
