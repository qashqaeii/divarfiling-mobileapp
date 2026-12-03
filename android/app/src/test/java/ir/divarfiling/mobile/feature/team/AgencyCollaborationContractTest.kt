package ir.divarfiling.mobile.feature.team

import ir.divarfiling.mobile.core.network.AgencyCollaborationBoard
import ir.divarfiling.mobile.core.network.AgencySpaceItemDto
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class AgencyCollaborationContractTest {
    @Test fun boardDecodesActions() {
        val board = Json.decodeFromString<AgencyCollaborationBoard>("""{"rows":[{"id":1,"item_id":2,"status":"pending","actions":["accept","reject"]}],"total":1}""")
        assertEquals(2L, board.rows.single().itemId)
        assertEquals(listOf("accept","reject"), board.rows.single().actions)
    }
    @Test fun oldServerDisablesRequest() {
        assertFalse(Json.decodeFromString<AgencySpaceItemDto>("""{"id":1}""").canRequestCollaboration)
        assertTrue(Json.decodeFromString<AgencySpaceItemDto>("""{"id":1,"can_request_collaboration":true}""").canRequestCollaboration)
    }
}
