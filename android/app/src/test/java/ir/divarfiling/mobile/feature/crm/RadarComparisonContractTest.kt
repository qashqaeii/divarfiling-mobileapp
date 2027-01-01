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

    @Test
    fun describesActualAndWantedWithoutAssumingMissingFacts() {
        fun row(label: String, actual: String, wanted: String, status: String = "match") =
            RadarComparisonRow(label, wanted, actual, status, "").sentence()
        assertTrue(row("قیمت فروش", "۱۲ میلیارد", "۱۰ تا ۱۵ میلیارد").contains("بودجهٔ مشتری (۱۰ تا ۱۵ میلیارد)"))
        assertEquals("ملک در پونک است و مشتری هم این محله را می‌خواهد.",
            row("موقعیت", "پونک", "پونک، تهرانسر"))
        assertEquals("ملک آسانسور دارد و مشتری آسانسور می‌خواهد.", row("آسانسور", "دارد", "ضروری"))
        assertEquals("مساحت ملک ۲۰۰ متر است اما مشتری ۲۲۰ تا ۲۵۰ متر می‌خواهد.",
            row("متراژ", "۲۰۰ متر", "۲۲۰ تا ۲۵۰ متر", "review"))
        assertTrue(row("رهن", "نامشخص", "۳۰۰ میلیون", "unknown").contains("مشخص نیست"))
    }

    @Test
    fun captionsUseScoreBoundaries() {
        assertEquals("برای کریمی عالیه", radarVerdict(90, "کریمی"))
        assertEquals("برای کریمی خوبه", radarVerdict(75, "کریمی"))
        assertEquals("برای کریمی بد نیست", radarVerdict(60, "کریمی"))
        assertEquals("برای این مشتری نیاز به بررسی داره", radarVerdict(50, ""))
    }
}
