package ir.divarfiling.mobile.feature.filing

import ir.divarfiling.mobile.feature.filing.insights.*
import ir.divarfiling.mobile.core.network.*
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class EvidenceCrmContractTest {
    @Test fun encodesFiltersAndDisablesAiForReport(){
        val fields=evidenceFields("r","sale",mapOf("q" to "a&b + c"),"test","auto",true,"customer")
        assertEquals("q=a%26b+%2B+c",fields["filters"])
        assertEquals("0",fields["use_ai"])
        assertEquals("report",fields["action"])
    }
    @Test fun preservesExistingReminder(){
        val result=Json.decodeFromString<DatasetReminderResult>("""{"ok":true,"created":false,"reminder_id":8,"due_at":"2026-11-30T12:00:00Z"}""")
        assertTrue(validateContract(result))
        assertFalse(result.created)
    }
}
