package ir.divarfiling.mobile.core.network

import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString
import org.junit.Assert.*
import org.junit.Test

class StorefrontJsonTest {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    @Test fun consultantAndAgencyProfilesDecode() {
        val consultant = json.decodeFromString(StorefrontProfile.serializer(), """
            {"kind":"consultant","headline":"مشاور املاک","slug":"agent","is_public":true,
            "has_custom_identity":true,"active_listing_count":4,"views":123,"new_leads":2,
            "featured_listing_ids":[9],"choices":[{"id":9,"title":"ملک"}]}
        """.trimIndent())
        assertTrue(consultant.isPublic)
        assertTrue(consultant.hasCustomIdentity)
        assertEquals(123L, consultant.views)
        assertEquals(listOf(9L), consultant.featured)
        val agency = json.decodeFromString(StorefrontProfile.serializer(), """
            {"kind":"agency","display_name":"آژانس","show_office_phone":true,"office_phone":"02112345678"}
        """.trimIndent())
        assertTrue(agency.showOfficePhone)
        assertEquals("", agency.slug)
    }

    @Test fun explicitConsentAndHiddenContactOptionsSerialize() {
        val patch = StorefrontPatch(headline="ویترین", bio="", isPublic=true, publicConsent=true,
            accentColor="#5B4BDB", featured=listOf(4L), showWorkPhone=false)
        val body = json.encodeToString(patch)
        assertTrue(body.contains("\"public_consent\":true"))
        assertTrue(body.contains("\"show_work_phone\":false"))
        assertTrue(body.contains("\"featured_listing_ids\":[4]"))
    }

    @Test fun scopedInboxDecodesNullRelations() {
        val inbox = json.decodeFromString(StorefrontInbox.serializer(), """
            {"items":[{"id":5,"status":"جدید","lead_type":"درخواست_ملک","customer_id":null,"property_id":null}],
            "page":1,"total":26,"has_more":true}
        """.trimIndent())
        assertTrue(inbox.hasMore)
        assertEquals(26, inbox.total)
        assertNull(inbox.items.single().customerId)
        assertEquals("درخواست_ملک", inbox.items.single().type)
    }
}
