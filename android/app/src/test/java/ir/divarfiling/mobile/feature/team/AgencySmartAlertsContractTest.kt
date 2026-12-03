package ir.divarfiling.mobile.feature.team

import ir.divarfiling.mobile.core.network.AgencySmartAlertsPayload
import ir.divarfiling.mobile.core.network.AgencySmartAlertRequest
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString
import org.junit.Assert.*
import org.junit.Test

class AgencySmartAlertsContractTest {
    @Test fun alertPayloadDecodes() {
        val p = Json.decodeFromString<AgencySmartAlertsPayload>("""{"alerts":[{"key":"availability:4:1","item_id":4,"priority":3,"is_read":false}],"unread_count":1,"unread_only":true}""")
        assertEquals(1,p.unreadCount)
        assertTrue(p.unreadOnly)
        assertEquals(4L,p.alerts.single().itemId)
        assertFalse(p.alerts.single().isRead)
    }
    @Test fun readRequestUsesEventKey() {
        val s = Json.encodeToString(AgencySmartAlertRequest("read","note:2"))
        assertTrue(s.contains("note:2"))
    }
}
