package ir.divarfiling.mobile.feature.crm

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RadarComparisonContractTest {
    @Test
    fun readsIndependentFinancialRowsAndUnknownStatus() {
        val rows = parseRadarComparisonRows(Json.parseToJsonElement("""
            [
              {"label":"رهن","wanted":"۲۰۰ تا ۳۵۰","actual":"۳۰۰","status":"match","explanation":"مطابق"},
              {"label":"اجاره","wanted":"۱۵ تا ۲۲","actual":"نامشخص","status":"unknown","explanation":"نیازمند بررسی"}
            ]
        """.trimIndent()))
        assertEquals(2, rows.size)
        assertEquals("match", rows.first().status)
        assertEquals("unknown", rows.last().status)
        assertEquals("نامشخص", rows.last().actual)
    }

    @Test
    fun supportsLegacyResponsesAndIgnoresMalformedRows() {
        assertTrue(parseRadarComparisonRows(null).isEmpty())
        val rows = parseRadarComparisonRows(Json.parseToJsonElement("""[null,{},{"label":"پارکینگ","status":"future"}]"""))
        assertEquals(1, rows.size)
        assertEquals("unknown", rows.single().status)
    }
}
