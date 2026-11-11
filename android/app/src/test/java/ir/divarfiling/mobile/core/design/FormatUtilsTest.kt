package ir.divarfiling.mobile.core.design

import org.junit.Assert.assertEquals
import org.junit.Test

class FormatUtilsTest {

    @Test
    fun formatPriceToman_usesPersianSeparators() {
        assertEquals("1٬500٬000٬000 تومان", FormatUtils.formatPriceToman(1_500_000_000L))
    }

    @Test
    fun formatPriceShort_millions() {
        assertEquals("850 میلیون", FormatUtils.formatPriceShort(850_000_000L))
    }

    @Test
    fun parseLocalizedLong_acceptsPersianDigits() {
        assertEquals(1_500_000_000L, FormatUtils.parseLocalizedLong("۱٬۵۰۰٬۰۰۰٬۰۰۰"))
    }

    @Test
    fun parseLocalizedLong_acceptsAsciiDigits() {
        assertEquals(120L, FormatUtils.parseLocalizedLong("120"))
    }

    @Test
    fun parseLocalizedLong_returnsNullForEmpty() {
        assertEquals(null, FormatUtils.parseLocalizedLong(""))
    }
    @Test
    fun groupedInput_formatsPersianDigitsLive() {
        assertEquals("۱۲٫۰۰۰٫۰۰۰٫۰۰۰", FormatUtils.formatGroupedInput("12000000000"))
        assertEquals("۱٫۲۳۴", FormatUtils.formatGroupedInput("1234"))
        assertEquals("۱۲", FormatUtils.formatGroupedInput("12"))
        assertEquals("", FormatUtils.formatGroupedInput(""))
        assertEquals("۰", FormatUtils.formatGroupedInput("0"))
    }

    @Test
    fun groupedInput_roundTripsToApiSafeNumber() {
        val display = FormatUtils.formatGroupedInput("12000000000")
        assertEquals(12_000_000_000L, FormatUtils.parseLocalizedLong(display))
        assertEquals(12_000_000_000L, FormatUtils.parseLocalizedLong("۱۲٬۰۰۰٬۰۰۰٬۰۰۰"))
    }

}
