package ir.divarfiling.mobile.feature.crm.components

import ir.divarfiling.mobile.core.network.PropertyDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PropertyLocationDossierRowsTest {
    @Test fun unifiedLocationRetainsAllSixAddressFields() {
        val property = PropertyDto(
            id = 1, title = "ملک", city = "تهران", district = "منطقه ۳",
            neighborhood = "ونک", street = "ملاصدرا",
            postalCode = "1234567890", address = "پلاک ۱۰",
        )
        assertEquals(listOf(
            "شهر" to "تهران", "منطقه" to "منطقه ۳", "محله" to "ونک",
            "خیابان" to "ملاصدرا", "کد پستی" to "1234567890", "آدرس" to "پلاک ۱۰",
        ), propertyLocationDossierRows(property))
    }

    @Test fun legacyStreetRemainsAvailableWithoutModernStreetField() {
        val property = PropertyDto(id = 2, title = "ملک",
            street = " ", featureData = mapOf("مکان_خیابان" to "خیابان نبوت"))
        assertEquals(listOf("خیابان" to "خیابان نبوت"), propertyLocationDossierRows(property))
    }

    @Test fun absentFieldsDoNotCreateEmptyRows() {
        val property = PropertyDto(id = 3, title = "ملک", city = "", address = " ")
        assertTrue(propertyLocationDossierRows(property).isEmpty())
    }
}
