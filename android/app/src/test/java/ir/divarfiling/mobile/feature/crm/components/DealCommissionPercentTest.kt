package ir.divarfiling.mobile.feature.crm.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DealCommissionPercentTest {
    @Test fun acceptsPersianDigits() {
        assertEquals(35.5, parseCommissionPercent("۳۵٫۵")!!, 0.0001)
        assertEquals(64.5, parseCommissionPercent("٦٤,٥")!!, 0.0001)
    }

    @Test fun acceptsZeroAndOneHundred() {
        assertEquals(0.0, parseCommissionPercent("۰")!!, 0.0001)
        assertEquals(100.0, parseCommissionPercent("100")!!, 0.0001)
    }

    @Test fun rejectsInvalidShares() {
        assertNull(parseCommissionPercent("-10"))
        assertNull(parseCommissionPercent("110"))
        assertNull(parseCommissionPercent("NaN"))
        assertNull(parseCommissionPercent(""))
        assertNull(parseCommissionPercent("ten"))
    }
}
