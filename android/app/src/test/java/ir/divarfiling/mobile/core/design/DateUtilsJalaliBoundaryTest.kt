package ir.divarfiling.mobile.core.design

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DateUtilsJalaliBoundaryTest {
    @Test
    fun correctLeapYearAndLastEsfandDay() {
        assertTrue(DateUtils.isJalaliLeapYear(1403))
        assertFalse(DateUtils.isJalaliLeapYear(1404))
        assertEquals(30, DateUtils.jalaliDaysInMonth(1403, 12))
        assertEquals(29, DateUtils.jalaliDaysInMonth(1404, 12))
        assertEquals("۱۴۰۳/۱۲/۳۰", DateUtils.formatJalaliDate("2025-03-20"))
        assertEquals("۱۴۰۴/۰۱/۰۱", DateUtils.formatJalaliDate("2025-03-21"))
        assertEquals("۱۴۰۳/۱۲/۳۰", DateUtils.formatJalaliDate("۱۴۰۳/۱۲/۳۰"))
    }

    @Test
    fun roundTripBoundariesAndInvalidDays() {
        assertEquals(Triple(1403, 12, 30), DateUtils.gregorianToJalali(2025, 3, 20))
        assertEquals(Triple(2025, 3, 20), DateUtils.jalaliToGregorian(1403, 12, 30))
        assertEquals("۱۴۰۵/۰۶/۱۹", DateUtils.formatJalaliDate("2026-09-10"))
        assertNull(DateUtils.formatJalaliDate("2026-02-30"))
        assertNull(DateUtils.formatJalaliDate("۱۴۰۴/۱۲/۳۰"))
    }
}
