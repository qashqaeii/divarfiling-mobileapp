package ir.divarfiling.mobile.feature.filing

import ir.divarfiling.mobile.core.network.DatasetIntelligenceV2
import ir.divarfiling.mobile.core.network.DatasetMapV3
import ir.divarfiling.mobile.core.network.validateContract
import ir.divarfiling.mobile.feature.filing.map.MapViewportState
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class IntelligenceContractTest {
    private val json = Json { ignoreUnknownKeys = true }
    private val counts = """{"consultant_count":1,"disguised_consultant_count":0,"genuine_personal_count":0,"unknown_count":0,"personal_count":0}"""

    @Test fun viewportUsesV3OrderWithoutChangingLegacy() {
        val state = MapViewportState(36.0, 35.0, 52.0, 51.0, 14.8, 35.5, 51.5)
        assertEquals("35.0,51.0,36.0,52.0", state.toV3QueryParams()["bbox"])
        assertEquals("14", state.toV3QueryParams()["zoom"])
        assertEquals("36.0", state.toQueryParams()["north"])
        assertFalse(state.toQueryParams().containsKey("bbox"))
    }

    @Test fun unknownMapSchemaIsRejected() {
        val payload = """{"schema_version":4,"count":1,"candidate_count":1,"counts":$counts,
            "comparison_scope":"viewport_before_map_filters","geo_scope":"viewport",
            "layer":"markers","mode":"points","page_count":1,"page":0,"point_limit":800,
            "markers":[{"id":1,"lat":35.7,"lng":51.4,"price":10000000000.0,"location_radius_m":500}],"cells":[]}"""
        val data = json.decodeFromString<DatasetMapV3>(payload)
        assertFalse(validateContract(data))
        assertTrue(validateContract(data.copy(schemaVersion = 3)))
        assertNull(data.markers.first().valueScore)
        assertEquals(500, data.markers.first().locationRadiusM)
    }

    @Test fun nullAnalyticMetricIsNotZero() {
        val payload = """{"schema_version":3,"count":1,"candidate_count":1,"counts":$counts,
            "comparison_scope":"viewport_before_map_filters","geo_scope":"viewport","layer":"pps",
            "mode":"clusters","page_count":1,"page":null,"point_limit":800,"markers":[],
            "cells":[{"id":"1:2","count":1,"lat":35.7,"lng":51.4,"bounds":[[35.0,51.0],[36.0,52.0]],
            "counts":$counts,"metric":{"value":null,"known":1,"total":1}}]}"""
        val result = json.decodeFromString<DatasetMapV3>(payload)
        assertTrue(validateContract(result))
        assertNull(result.cells.single().metric?.value)
        assertNull(result.page)
    }

    @Test fun intelligencePreservesMissingPricesAndRevision() {
        val payload = """{"schema_version":2,"revision":"r1","generated_at":"2026-11-29T00:00:00Z",
            "dataset":{"id":"abc","name":"test","mode":"sale"},"filters":{},
            "counts":{"dataset":1,"selected":1,"unique":1,"duplicates_removed":0,"future_removed":0,
            "ambiguous_transaction":0,"unclassified_transaction":0},
            "cohorts":{"sale":{"mode":"sale","metric":"price_per_sqm","input_count":1,
            "invalid_metric_count":1,"outlier_removed_count":0,"analyzed_count":0,
            "statistics":{"price_per_sqm":{"count":0,"median":null}},"confidence":{}}},
            "methodology":{"currency":"toman","prices":"asking_prices","unknown_health_is_active":false,
            "rent_conversion_ratio":0.03,"cache_ttl_seconds":300}}"""
        val result = json.decodeFromString<DatasetIntelligenceV2>(payload)
        assertTrue(validateContract(result))
        assertEquals("r1", result.revision)
        assertNull(result.cohorts["sale"]?.statistics?.get("price_per_sqm")?.median)
        assertFalse(validateContract(result.copy(schemaVersion = 3)))
    }
}
