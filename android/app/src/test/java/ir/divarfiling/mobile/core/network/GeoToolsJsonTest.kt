package ir.divarfiling.mobile.core.network

import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GeoToolsJsonTest {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = false }

    @Test
    fun zeroScoreIsNotMissingAndPendingHasNoScore() {
        val zero = json.decodeFromString(NearbyPoisPayloadDto.serializer(),
            """{"access_score":{"score":0,"grade":"D","groups":[{"key":"health","label":"درمان","score":0}]}}""")
        assertEquals(0, zero.accessScore?.score)
        assertEquals(0, zero.accessScore?.groups?.single()?.score)
        val pending = json.decodeFromString(NearbyPoisPayloadDto.serializer(), """{"status":"pending"}""")
        assertEquals("pending", pending.status)
        assertNull(pending.accessScore)
        assertTrue(pending.groups.isEmpty())
    }

    @Test
    fun legacyDetailAndNewReverseContextDecode() {
        val old = json.decodeFromString(PropertyDetailData.serializer(), """{"property":{"id":7,"title":"ملک"}}""")
        assertNull(old.geoReverseCtx)
        val detail = json.decodeFromString(PropertyDetailData.serializer(), """
            {"property":{"id":7,"title":"ملک"},"geo_reverse_ctx":{
                "has_coords":true,"has_stored":true,"formatted_address":"آدرس",
                "location_precision":"approximate","result":{"confidence_level":"low",
                "street_distance_m":12.5,"field_sources":{"street_suggested":"خیابان نمونه"}}
            },"nearby_pois_ctx":{"pending":true,"processing":true}}
        """.trimIndent())
        assertTrue(detail.geoReverseCtx?.hasStored == true)
        assertEquals("خیابان نمونه", detail.geoReverseCtx?.result?.fieldSources?.get("street_suggested"))
        assertTrue(detail.nearbyPoisCtx?.processing == true)
    }

    @Test
    fun explicitConfirmationActionIsSerializedWithDefaultsDisabled() {
        val body = json.encodeToString(PropertyGeoReverseConfirmRequest("آدرس", "confirm_address"))
        assertTrue(body.contains("\"action\":\"confirm_address\""))
        assertFalse(body.contains("refresh"))
    }

    @Test
    fun nativeToolCatalogAndSummarySnapshotDecode() {
        val data = json.decodeFromString(GeoToolAccessibilityDto.serializer(), """
            {"total_pois":3,"categories_found":1,"categories":[{"key":"park","label":"پارک","count":3,
            "nearest":[{"name":"پارک","distance_m":100,"distance_label":"۱۰۰ متر"}]}]}
        """.trimIndent())
        assertEquals(3, data.totalPois)
        assertEquals(100, data.categories.single().nearest.single().distanceM)
        val summary = json.decodeFromString(AiSummaryDetail.serializer(),
            """{"summary":"ملک","accessibility":{"score":81,"grade_label":"دسترسی عالی","nearest":["پارک — ۱۰۰ متر"]}}""")
        assertEquals(81, summary.accessibility?.score)
        assertEquals(1, summary.accessibility?.nearest?.size)
    }
}
