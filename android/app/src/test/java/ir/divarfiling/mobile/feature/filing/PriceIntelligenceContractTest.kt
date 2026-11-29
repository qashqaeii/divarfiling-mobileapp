package ir.divarfiling.mobile.feature.filing

import ir.divarfiling.mobile.core.network.*
import ir.divarfiling.mobile.feature.filing.insights.*
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class PriceIntelligenceContractTest {
    @Test fun actualServerFieldsAndZeroRent() {
        val raw = """{"metrics":{"rent":{"count":5,"summary":{"count":5,"median":0,"p25":0,"p75":100},"histogram":[{"low":0,"high":100,"count":5}],"box":null,"density":null,"segments":{},"amenities":[]}},"minimum_group":5,"basis":"cleaned_asking_price_cohort","comparisons":"descriptive_not_causal"}"""
        val result = Json.decodeFromString<PriceIntelligence>(raw)
        assertEquals(0.0, result.metrics.getValue("rent").summary.median!!, 0.0)
        assertNull(result.metrics.getValue("rent").box)
        assertEquals(5,result.minimumGroup)
    }
    @Test fun densityValidationAndEmptyCells() {
        val grid = PriceDensity(5,listOf(0.0,10.0,20.0),listOf(0.0,100.0),listOf(PriceDensityCell(1,0,5)))
        assertTrue(validDensity(grid))
        assertFalse(validDensity(grid.copy(cells=listOf(PriceDensityCell(2,0,5)))))
        assertFalse(validDensity(grid.copy(count=6)))
        assertFalse(validDensity(grid.copy(xEdges=listOf(0.0,0.0,20.0))))
    }
    @Test fun equalValuesAndInvalidBox() {
        val box = PriceBox(50.0,50.0,50.0,50.0,50.0,50.0,50.0,0,5)
        assertTrue(validBox(box))
        assertEquals(.5f,chartPosition(50.0,50.0,50.0),0f)
        assertFalse(validBox(box.copy(median=100.0)))
    }
}
