package ir.divarfiling.mobile.core.network

import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString
import org.junit.Assert.*
import org.junit.Test

class MarketplacePublisherJsonTest {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = false }

    @Test fun legacyPropertyRemainsCompatible() {
        val p = json.decodeFromString(PropertyDto.serializer(), """{"id":1,"title":"ملک"}""")
        assertNull(p.marketplaceStatus)
    }

    @Test fun ownerStateAndPreviewDecode() {
        val s = json.decodeFromString(MarketplaceStateResponse.serializer(), """
            {"state":{"eligible":true,"listing_id":15,"status":"فعال","is_active":true,
            "expires_label":"۱۴۰۵/۱۰/۰۱","publish_form":{"default_days":60,"day_choices":[30,60,90]},
            "preview":{"title":"آپارتمان","sale_price":12000000000,"images":["https://example.com/1.jpg"]}}}
        """.trimIndent()).state
        assertTrue(s.active)
        assertEquals(60,s.form.defaultDays)
        assertEquals(12000000000L,s.preview?.salePrice)
        assertEquals(1,s.preview?.images?.size)
    }

    @Test fun batchPreviewAndFailureDecode() {
        val p = json.decodeFromString(MarketplacePreview.serializer(), """
            {"total":2,"eligible_count":1,"blocked_count":1,"items":[{"property_id":9,"eligible":true},{"property_id":10,"eligible":false,"error":"تصویر لازم است"}]}
        """.trimIndent())
        assertEquals(listOf(9L),p.items.filter { it.eligible }.map { it.propertyId })
        val r = json.decodeFromString(MarketplaceBulkResult.serializer(), """{"published_ids":[9],"published_count":1,"failed_count":1,"failed":[{"property_id":10,"error":"خطا"}]}""")
        assertEquals(1,r.failedCount)
    }

    @Test fun publicationRequestKeepsActionAndConsent() {
        val body = json.encodeToString(MarketplaceRequest("update",30,false,true))
        assertTrue(body.contains("\"action\":\"update\""))
        assertTrue(body.contains("\"consent_given\":true"))
        assertFalse(body.contains("show_full_address"))
        assertFalse(body.contains("show_divar_link"))
    }

    @Test fun dashboardPaginationAndExpiryDecode() {
        val s = json.decodeFromString(MarketplaceStatsResponse.serializer(), """{"stats":{"expiring_soon":3,"unpublished":12,"active":8}}""")
        assertEquals(3,s.stats.expiringSoon)
        assertEquals(12,s.stats.unpublished)
        val page = json.decodeFromString(MarketplacePublisherPage.serializer(), """{"items":[],"page":2,"total":30,"has_more":false}""")
        assertEquals(2,page.page)
        assertFalse(page.hasMore)
    }
}
