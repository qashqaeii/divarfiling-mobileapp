package ir.divarfiling.mobile.feature.filing.insights

import ir.divarfiling.mobile.core.network.DatasetInsightsData
import ir.divarfiling.mobile.core.network.ListingDto
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import org.junit.Assert.*
import org.junit.Test

class MarketAnalyticsPresentationTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test fun legacyPayloadIsSafeAndDoesNotInventStatistics() {
        val data = json.decodeFromString<DatasetInsightsData>("{}")
        assertTrue(data.availableMetrics().isEmpty())
        assertNull(data.marketDepth.depth())
        assertTrue(data.amenities().isEmpty())
    }

    @Test fun saleAndRentNeverMixMetrics() {
        val raw = """{"meta":{"is_rent":true},"price_analysis":{
            "price_per_sqm":{"count":5,"median":500,"median_fmt":"500"},
            "full_deposit":{"count":8,"median":900,"median_fmt":"900","mean_fmt":"920"},
            "rent":{"count":1,"median":50,"median_fmt":"50"}
        }}"""
        val data = json.decodeFromString<DatasetInsightsData>(raw)
        assertEquals(listOf(MarketMetric.FULL_DEPOSIT), data.availableMetrics())
        assertEquals(8, data.priceAnalysis.marketObject("full_deposit")?.distribution()?.count)
    }

    @Test fun groupComparisonUsesSameMetricAndValidSampleCount() {
        val data = json.decodeFromString<DatasetInsightsData>("""{"neighborhoods":[
            {"neighborhood":"الف","price_per_sqm":{"count":3,"median":20,"median_fmt":"20"}},
            {"neighborhood":"ب","price":{"count":6,"median":200,"median_fmt":"200"}},
            {"neighborhood":"ج","price_per_sqm":{"count":1,"median":10,"median_fmt":"10"}}
        ],"area_segments":[{"bucket":"۵۰ تا ۷۰ متر","pps_dist":{"count":4,"median":12,"median_fmt":"12"}}]}""")
        assertEquals(listOf("الف"), data.groups(MarketMetric.PER_SQM, false).map { it.name })
        assertEquals(listOf("ب"), data.groups(MarketMetric.PRICE, false).map { it.name })
        assertEquals(4, data.groups(MarketMetric.PER_SQM, true).single().distribution.count)
    }

    @Test fun inconsistentDepthAndInvalidDistributionAreRejected() {
        fun obj(raw: String) = json.decodeFromString<JsonObject>(raw)
        assertNull(obj("""{"total":10,"under_market":2,"fair_market":4,"overpriced":5}""").depth())
        assertEquals(10, obj("""{"total":10,"under_market":2,"fair_market":3,"overpriced":5}""").depth()?.total)
        assertNull(obj("""{"count":3,"median":"NaN","median_fmt":"x"}""").distribution())
        assertNull(obj("""{"count":3,"median":-1,"median_fmt":"x"}""").distribution())
    }

    @Test fun amenityUnknownIsNotAbsenceAndSelectionIsBounded() {
        val data = json.decodeFromString<DatasetInsightsData>("""{"amenities_coverage":[
            {"label":"پارکینگ","coverage_pct":30,"known_pct":60},
            {"label":"خراب","coverage_pct":80,"known_pct":20}
        ]}""")
        assertEquals(1, data.amenities().size)
        assertEquals("نامشخص", comparisonAmenity(null))
        assertEquals("ندارد", comparisonAmenity(false))
        val entries = (1..4).map { ListingDto(token = it.toString()) }
        val selection = entries.fold(emptyList<ListingDto>(), ::toggleComparison)
        assertEquals(3, selection.size)
        assertEquals(listOf("2","3"), toggleComparison(selection, entries[0]).map { it.token })
    }
}
