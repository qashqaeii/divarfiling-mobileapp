package ir.divarfiling.mobile.feature.crm.components

import ir.divarfiling.mobile.core.network.PropertyDto
import org.junit.Assert.assertEquals
import org.junit.Test

class PropertyLocationLabelTest {
    @Test fun completeLocationUsesCityNeighborhoodStreet() {
        val property = PropertyDto(id = 1, title = "ملک", city = "تهران",
            neighborhood = "ونک", district = "منطقه ۳", street = "ملاصدرا")
        assertEquals("تهران · ونک · ملاصدرا", PropertyFilters.locationLabel(property))
    }

    @Test fun legacyStreetAndDistrictFallback() {
        val property = PropertyDto(id = 1, title = "ملک", city = "دزفول",
            district = "مرکز شهر", street = " ", featureData = mapOf("مکان_خیابان" to "خیابان نبوت"))
        assertEquals("دزفول · مرکز شهر · خیابان نبوت", PropertyFilters.locationLabel(property))
    }

    @Test fun emptyAndDuplicateSegmentsAreNotDisplayed() {
        val property = PropertyDto(id = 1, title = "ملک", city = "ونک",
            neighborhood = "ونك", street = "نامشخص")
        assertEquals("ونک", PropertyFilters.locationLabel(property))
        assertEquals("—", PropertyFilters.locationLabel(PropertyDto(id = 2, title = "ملک")))
    }
}
