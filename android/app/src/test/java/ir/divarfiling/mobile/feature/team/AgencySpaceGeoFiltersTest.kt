package ir.divarfiling.mobile.feature.team

import org.junit.Assert.*
import org.junit.Test

class AgencySpaceGeoFiltersTest {
    @Test fun streetIsSentForPropertyAndNotContact() {
        val filters = AgencySpaceFilters(city = "تهران", district = "ونک", street = "ملاصدرا")
        val params = mutableMapOf<String, String>()
        filters.appendQueryParams(AgencySpaceTab.PROPERTIES, params)
        assertEquals("ملاصدرا", params["street"])
        assertEquals(3, filters.activeCount())
        filters.appendQueryParams(AgencySpaceTab.CONTACTS, params)
        assertFalse(params.containsKey("street"))
        assertFalse(params.containsKey("city"))
    }
}
