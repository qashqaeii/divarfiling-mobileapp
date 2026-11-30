package ir.divarfiling.mobile.feature.crm.calendar

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class CalendarWorkspaceRangeTest {
    @Test fun weekIsStableAcrossSaturdayToFriday() {
        val saturday = LocalDate.of(2026, 11, 28)
        val expected = saturday to saturday.plusDays(6)
        (0L..6L).forEach { assertEquals(expected, calendarRange(CalendarMode.Week, saturday.plusDays(it))) }
        assertEquals(saturday.plusWeeks(1) to saturday.plusDays(13), calendarRange(CalendarMode.Week, saturday.plusWeeks(1)))
    }
    @Test fun dayAndMonthRetainCivilScope() {
        val date = LocalDate.of(2026, 11, 30)
        assertEquals(date to date, calendarRange(CalendarMode.Day, date))
        val window = jalaliMonthWindow(date)
        assertEquals(window.firstDay to window.lastDay, calendarRange(CalendarMode.Month, date))
    }
}
