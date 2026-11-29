package ir.divarfiling.mobile.feature.filing

import ir.divarfiling.mobile.feature.filing.insights.analysisFilterError
import ir.divarfiling.mobile.feature.filing.insights.analysisActiveCount
import ir.divarfiling.mobile.feature.filing.insights.normalizedAnalysisNumber
import ir.divarfiling.mobile.core.network.IntelligenceDistribution
import kotlinx.serialization.json.Json
import kotlinx.serialization.decodeFromString
import org.junit.Assert.*
import org.junit.Test

class IntelligenceFilterTest {
    @Test fun normalizedPersianBoundsAndPrecision() {
        assertEquals("12000000000", normalizedAnalysisNumber("۱۲٬۰۰۰٬۰۰۰٬۰۰۰"))
        assertNull(analysisFilterError(mapOf("price_min" to "۱۲٬۰۰۰", "price_max" to "۱۳۰۰۰")))
        assertNotNull(analysisFilterError(mapOf("price_min" to "۱۴۰۰۰", "price_max" to "۱۳۰۰۰")))
        assertNotNull(analysisFilterError(mapOf("price_min" to "1.5")))
        assertNull(analysisFilterError(mapOf("area_min" to "۱۲۰٫۵")))
        assertNotNull(analysisFilterError(mapOf("year_min" to "2026")))
    }
    @Test fun defaultsAreNotActiveFilters() {
        assertEquals(0, analysisActiveCount(mapOf("health" to "all", "clean" to "1")))
        assertEquals(2, analysisActiveCount(mapOf("clean" to "0", "price_min" to "0")))
    }
    @Test fun readsServerQuartiles() {
        val value = Json.decodeFromString<IntelligenceDistribution>("""{"count":5,"p25":12.0,"p75":25.0}""")
        assertEquals(12.0, value.q1!!, 0.0)
        assertEquals(25.0, value.q3!!, 0.0)
    }
}
