package ir.divarfiling.mobile.feature.crm.calendar

import ir.divarfiling.mobile.core.design.DateUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class CrmCalendarMonthTest {
    @Test fun monthStartsOnFirstJalaliDayAndEndsOnLastDay() {
        val month = jalaliMonthWindow(LocalDate.of(2026, 11, 11))
        val (startYear, startMonth, startDay) = DateUtils.gregorianToJalali(
            month.firstDay.year, month.firstDay.monthValue, month.firstDay.dayOfMonth,
        )
        val (_, endMonth, endDay) = DateUtils.gregorianToJalali(
            month.lastDay.year, month.lastDay.monthValue, month.lastDay.dayOfMonth,
        )
        assertEquals(month.year, startYear)
        assertEquals(month.month, startMonth)
        assertEquals(1, startDay)
        assertEquals(month.month, endMonth)
        assertEquals(DateUtils.jalaliDaysInMonth(month.year, month.month), endDay)
        assertTrue(month.firstDay.monthValue != month.lastDay.monthValue)
    }

    @Test fun monthNavigationHandlesJalaliYearBoundary() {
        val (y, m, d) = DateUtils.jalaliToGregorian(1405, 12, 1)
        val esfan = LocalDate.of(y, m, d)
        val next = shiftJalaliMonth(esfan, 1)
        val prev = shiftJalaliMonth(next, -1)
        assertEquals(Triple(1406, 1, 1), DateUtils.gregorianToJalali(next.year, next.monthValue, next.dayOfMonth))
        assertEquals(esfan, prev)
    }

    @Test fun switchingMonthKeepsSelectedDayOrClamps() {
        val (y, m, d) = DateUtils.jalaliToGregorian(1405, 6, 31)
        val selected = LocalDate.of(y, m, d)
        val moved = shiftSelectedJalaliMonth(selected, 1)
        assertEquals(
            Triple(1405, 7, 30),
            DateUtils.gregorianToJalali(moved.year, moved.monthValue, moved.dayOfMonth),
        )
        assertEquals(selected, shiftSelectedJalaliMonth(moved, -1).plusDays(1))
    }

    @Test fun jalaliMonthTitleUsesActualDateNotFirstGregorianDay() {
        val (gy, gm, gd) = DateUtils.jalaliToGregorian(1405, 8, 1)
        val firstDay = LocalDate.of(gy, gm, gd)
        val title = firstDay.toJalaliMonthTitle()
        assertEquals(
            "${DateUtils.jalaliMonthName(8)} ${DateUtils.toPersianDigits("1405")}",
            title,
        )
        // The first Gregorian day of this month is still in the previous Jalali month.
        assertTrue(gd > 1)
    }

    @Test fun leapEsfandRetainsThirtyDays() {
        val (y, m, d) = DateUtils.jalaliToGregorian(1403, 12, 1)
        val window = jalaliMonthWindow(LocalDate.of(y, m, d))
        assertEquals(30L, window.lastDay.toEpochDay() - window.firstDay.toEpochDay() + 1L)
    }
}
