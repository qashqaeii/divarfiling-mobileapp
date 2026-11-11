package ir.divarfiling.mobile.feature.contracts

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ContractDateDisplayTest {
    @Test
    fun bothGregorianDateOrdersDisplayTheSameJalaliDay() {
        assertEquals("۱۴۰۵/۰۶/۱۹", ContractDateDisplay.date("2026-09-10"))
        assertEquals("۱۴۰۵/۰۶/۱۹", ContractDateDisplay.date("10-09-2026"))
        assertEquals("۱۴۰۵/۰۶/۱۹", ContractDateDisplay.date("2026/9/10"))
        assertEquals("۱۴۰۵/۰۶/۱۹", ContractDateDisplay.date("۱۴۰۵/۰۶/۱۹"))
    }

    @Test
    fun preservesCalendarDatesButConvertsOffsetTimestampsToTehran() {
        assertEquals("۱۴۰۵/۰۶/۱۹، ساعت ۱۰:۲۰",
            ContractDateDisplay.dateTime("2026-09-10 10:20"))
        assertEquals("۱۴۰۵/۰۶/۱۹، ساعت ۱۰:۲۰",
            ContractDateDisplay.dateTime("۱۴۰۵/۰۶/۱۹ ۱۰:۲۰"))
        assertEquals("۱۴۰۵/۰۶/۲۰، ساعت ۰۱:۳۰",
            ContractDateDisplay.dateTime("2026-09-10T22:00:00Z"))
    }

    @Test
    fun embeddedDatesAreConvertedWithoutChangingContractIdentifiers() {
        assertEquals(
            "تحویل: ۱۴۰۵/۰۶/۱۹ · تأیید: ۱۴۰۵/۰۶/۱۹",
            ContractDateDisplay.text("تحویل: 10-09-2026 · تأیید: 2026-09-10"),
        )
        assertEquals(
            "DF-SAL-1405-000012",
            ContractDateDisplay.text("DF-SAL-1405-000012"),
        )
    }

    @Test
    fun invalidDatesAreNeverPresentedAsValid() {
        assertNull(ContractDateDisplay.date("2026-02-30"))
        assertNull(ContractDateDisplay.date("1405/13/10"))
        assertNull(ContractDateDisplay.date("1404/12/30"))
    }

    @Test
    fun validatedJalaliFiltersAreOnlyGregorianAtTheApiBoundary() {
        assertEquals("2026-09-10", ContractDateDisplay.filterIso("۱۴۰۵/۰۶/۱۹"))
        assertEquals("2026-09-10", ContractDateDisplay.filterIso("1405-6-19"))
        assertNull(ContractDateDisplay.filterIso("2026-09-10"))
        assertNull(ContractDateDisplay.filterIso("۱۴۰۵/۱۳/۱۹"))
    }
}
