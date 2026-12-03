package ir.divarfiling.mobile.feature.team

import ir.divarfiling.mobile.core.network.AgencyUrgentBoard
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class AgencyUrgentBoardContractTest {
    @Test fun boardDecodesNeedAndOffer() {
        val board = Json { ignoreUnknownKeys = true }.decodeFromString<AgencyUrgentBoard>(
            """{"needs":[{"id":10,"title":"خریدار","urgency":3,"urgency_label":"خیلی فوری","can_offer":true,"offers":[{"id":5,"property_item_id":20,"score":92}]}],"total":1,"num_pages":1,"can_create":true}"""
        )
        assertEquals(10L, board.needs.single().id)
        assertTrue(board.needs.single().canOffer)
        assertEquals(20L, board.needs.single().offers.single().propertyItemId)
        assertEquals(92, board.needs.single().offers.single().score)
        assertTrue(board.canCreate)
    }
}
