package ir.divarfiling.mobile.feature.team

import ir.divarfiling.mobile.core.network.AgencyNotesPayload
import ir.divarfiling.mobile.core.network.AgencyNoteRequest
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString
import org.junit.Assert.*
import org.junit.Test

class AgencyNotesContractTest {
    @Test fun permissionsAndPinDecode() {
        val result = Json.decodeFromString<AgencyNotesPayload>("""{"notes":[{"id":7,"pinned":true,"can_edit":true,"can_delete":false}],"can_create":true}""")
        assertTrue(result.canCreate)
        assertTrue(result.notes.single().pinned)
        assertTrue(result.notes.single().canEdit)
        assertFalse(result.notes.single().canDelete)
    }
    @Test fun mutationUsesSnakeCase() {
        assertTrue(Json.encodeToString(AgencyNoteRequest("delete", 7)).contains("\"note_id\":7"))
    }
}
