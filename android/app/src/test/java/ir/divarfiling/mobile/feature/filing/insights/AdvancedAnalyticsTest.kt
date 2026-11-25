package ir.divarfiling.mobile.feature.filing.insights

import ir.divarfiling.mobile.core.network.DatasetInsightsData
import ir.divarfiling.mobile.core.network.GeoToolAccessibilityDto
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class AdvancedAnalyticsTest {
    private val json = Json { ignoreUnknownKeys = true }

    private fun dataset(type: String, rent: Boolean = false): DatasetInsightsData =
        json.decodeFromString("""{"meta":{"transaction_type":"$type","is_rent":$rent},
          "price_analysis":{"price":{"count":4,"median":100,"median_fmt":"100"},
          "full_deposit":{"count":5,"median":200,"median_fmt":"200"}}}""")

    @Test fun compareOnlyCompatibleTransactionAndMetric() {
        assertEquals(listOf(MarketMetric.PRICE), sharedMetrics(dataset("sale"), dataset("sale")))
        assertTrue(sharedMetrics(dataset("sale"), dataset("rent", true)).isEmpty())
        assertTrue(sharedMetrics(dataset(""), dataset("")).isEmpty())
        assertEquals(listOf(MarketMetric.FULL_DEPOSIT), sharedMetrics(dataset("rent", true), dataset("rent", true)))
    }

    @Test fun csvEscapesQuotesAndFormulaPrefixes() {
        assertEquals("\"a,b\"", csvCell("a,b"))
        assertEquals("\"a\"\"b\"", csvCell("a\"b"))
        assertEquals("\"' =1+1\"", csvCell(" =1+1"))
        assertEquals("\"'@SUM(1,2)\"", csvCell("@SUM(1,2)"))
        val report = analyticsCsv(dataset("sale"))
        assertTrue(report.startsWith("\uFEFF"))
        assertTrue(report.contains("قیمت کل"))
        assertFalse(report.contains("معادل رهن کامل"))
        assertTrue(report.endsWith("\r\n"))
    }

    @Test fun oldGeoResponsesDoNotInventScoreAndZeroIsValid() {
        assertNull(json.decodeFromString<GeoToolAccessibilityDto>("{}").accessibilityScore)
        assertEquals(0, json.decodeFromString<GeoToolAccessibilityDto>("""{"accessibility_score":0}""").accessibilityScore)
        assertEquals(82, json.decodeFromString<GeoToolAccessibilityDto>("""{"accessibility_score":82}""").accessibilityScore)
    }

    @Test fun absentOutlierDetailsAreNotReportedAsZero() {
        val data = json.decodeFromString<DatasetInsightsData>("{}")
        assertNull(data.outlierDetails.marketCount("total"))
        val present = json.decodeFromString<DatasetInsightsData>("""{"outlier_details":{"total":0,"items":[]}}""")
        assertEquals(0, present.outlierDetails.marketCount("total"))
    }
}
