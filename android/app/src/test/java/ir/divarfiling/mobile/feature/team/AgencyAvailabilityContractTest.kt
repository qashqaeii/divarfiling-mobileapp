package ir.divarfiling.mobile.feature.team

import ir.divarfiling.mobile.core.network.AgencySpaceItemDto
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class AgencyAvailabilityContractTest {
    @Test fun decodesAvailability() {
        val item = Json.decodeFromString<AgencySpaceItemDto>(
            """{"id":2,"availability":{"status":"available","label":"موجود","can_confirm":true,"needs_review":false}}"""
        )
        assertEquals("available",item.availability?.status)
        assertTrue(item.availability?.canConfirm == true)
        assertFalse(item.availability?.needsReview ?: true)
    }
    @Test fun oldServerAndFilterCompatibility() {
        assertNull(Json.decodeFromString<AgencySpaceItemDto>("""{"id":2}""").availability)
        val filters = AgencySpaceFilters(availability = "unknown")
        val params = mutableMapOf<String,String>()
        filters.appendQueryParams(AgencySpaceTab.PROPERTIES,params)
        assertEquals("unknown",params["availability"])
        assertEquals(1,filters.activeCount())
        filters.appendQueryParams(AgencySpaceTab.CONTACTS,params)
        assertFalse(params.containsKey("availability"))
    }
}
