package ir.divarfiling.mobile.feature.crm.devicecontacts

import org.junit.Assert.*
import org.junit.Test

class ContactPhoneKeyTest {
    @Test fun iranianVariantsMatch() {
        listOf("09121234567", "+989121234567", "00989121234567", "۰۹۱۲۱۲۳۴۵۶۷", "0912-123-4567").forEach {
            assertEquals("+989121234567", contactPhoneKey(it))
        }
    }
    @Test fun differentCountriesDoNotMatchBySuffix() {
        assertNotEquals(contactPhoneKey("+491234567890"), contactPhoneKey("+981234567890"))
    }
    @Test fun invalidValuesAreRejected() {
        assertNull(contactPhoneKey("123"))
        assertNull(contactPhoneKey("09121234567 ext 2"))
        assertNull(contactPhoneKey(null))
    }
}
