package ir.divarfiling.mobile.feature.team

import org.junit.Assert.*
import org.junit.Test

class AgencySpaceAmenitiesTest {
    @Test fun streetAndNegativeAmenitiesDoNotRequireDistrict() {
        val filters = AgencySpaceFilters(city = "آبادان", street = "امیری", parking = "1", storage = "0")
        val params = mutableMapOf<String, String>()
        filters.appendQueryParams(AgencySpaceTab.PROPERTIES, params)
        assertEquals("امیری", params["street"])
        assertFalse(params.containsKey("district"))
        assertEquals("1", params["parking"])
        assertEquals("0", params["storage"])
        assertEquals(4, filters.activeCount())
        filters.appendQueryParams(AgencySpaceTab.CONTACTS, params)
        assertFalse(params.containsKey("parking"))
        assertFalse(params.containsKey("street"))
    }
}
