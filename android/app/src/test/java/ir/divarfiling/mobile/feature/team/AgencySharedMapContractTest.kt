package ir.divarfiling.mobile.feature.team

import ir.divarfiling.mobile.core.network.AgencySharedMapPayload
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class AgencySharedMapContractTest {
    @Test fun publicPointDecodes() {
        val p = Json.decodeFromString<AgencySharedMapPayload>("""{"markers":[{"item_id":7,"lat":35.71,"lng":51.41}],"geo_count":1,"approximate":true}""")
        assertTrue(p.approximate)
        assertEquals(7L,p.markers.single().itemId)
    }
    @Test fun filtersUseServerKeys() {
        assertEquals("published_by_me",AgencyMapFilters(ownership="mine").params()["scope"])
        assertEquals("others",AgencyMapFilters(ownership="others").params()["ownership"])
        assertEquals("تهران",AgencyMapFilters(city=" تهران ").params()["city"])
    }
}
