package ir.divarfiling.mobile.feature.team

import org.junit.Assert.*
import org.junit.Test

class AgencyPropertyTypeFiltersTest {
    @Test fun apartmentSaleSendsBothIndependentFilters() {
        val filters = AgencySpaceFilters(dealMode = "فروش", propertyType = "آپارتمان")
        for (tab in listOf(AgencySpaceTab.PROPERTIES, AgencySpaceTab.ALL, AgencySpaceTab.PUBLISHED_BY_ME)) {
            val params = mutableMapOf<String, String>()
            filters.appendQueryParams(tab, params)
            assertEquals("فروش", params["deal_mode"])
            assertEquals("آپارتمان", params["property_type"])
        }
    }

    @Test fun switchingToContactTabRemovesPropertyFilters() {
        val filters = AgencySpaceFilters(dealMode = "فروش", propertyType = "مغازه")
        val params = mutableMapOf<String, String>()
        filters.appendQueryParams(AgencySpaceTab.CONTACTS, params)
        assertFalse(params.containsKey("deal_mode"))
        assertFalse(params.containsKey("property_type"))
    }
}
