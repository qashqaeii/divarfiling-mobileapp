package ir.divarfiling.mobile.data.repository

import ir.divarfiling.mobile.core.network.SyncPushResultData
import ir.divarfiling.mobile.core.network.SyncMappedOp
import ir.divarfiling.mobile.core.network.SyncConflictOp
import org.junit.Assert.*
import org.junit.Test

class SyncAcknowledgementTest {
    @Test fun onlySubmittedAndUnambiguousAcknowledgementsCanBeRemoved() {
        val result = SyncPushResultData(mapped = listOf(SyncMappedOp("a", 1), SyncMappedOp("b", 2), SyncMappedOp("foreign", 3)),
            conflicts = listOf(SyncConflictOp("b", "conflict")))
        assertEquals(setOf("a"), acknowledgedIds(setOf("a", "b", "c"), result))
        assertTrue(acknowledgedIds(setOf("a"), SyncPushResultData()).isEmpty())
    }

    @Test fun timeoutAndServerRejectionAreNotOfflineReplayPermission() {
        assertTrue(java.net.UnknownHostException().isDefinitelyOffline())
        assertTrue(java.net.ConnectException().isDefinitelyOffline())
        assertFalse(java.net.SocketTimeoutException().isDefinitelyOffline())
        assertFalse(IllegalArgumentException().isDefinitelyOffline())
    }
}
