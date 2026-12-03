package ir.divarfiling.mobile.feature.team

import ir.divarfiling.mobile.core.network.AgencyTeamMatchesPayload
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class AgencyTeamMatchesContractTest {
    @Test fun parsesServerResponse() {
        val payload = Json { ignoreUnknownKeys = true }.decodeFromString<AgencyTeamMatchesPayload>(
            """{"matches":[{"property_item_id":12,"contact_item_id":34,"property_title":"آپارتمان","contact_title":"خریدار","property_publisher":"مشاور یک","contact_publisher":"مشاور دو","score":92,"reasons":["بودجه مناسب"],"match_tier":"strong"}],"total":25,"page":2,"num_pages":3,"truncated":false,"scope":"all","min_score":70}"""
        )
        assertEquals(12L, payload.matches.single().propertyItemId)
        assertEquals(34L, payload.matches.single().contactItemId)
        assertEquals(92, payload.matches.single().score)
        assertEquals(listOf("بودجه مناسب"), payload.matches.single().reasons)
        assertEquals(25, payload.total)
        assertEquals(2, payload.page)
        assertEquals(3, payload.numPages)
        assertEquals("all", payload.scope)
        assertEquals(70, payload.minScore)
        assertFalse(payload.truncated)
    }

    @Test fun emptyResponseIsSafe() {
        val payload = Json.decodeFromString<AgencyTeamMatchesPayload>("{}")
        assertTrue(payload.matches.isEmpty())
        assertEquals(0, payload.total)
        assertEquals(1, payload.numPages)
    }
}
