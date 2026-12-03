package ir.divarfiling.mobile.feature.team

import ir.divarfiling.mobile.core.network.AgencyPropertyActivityPayload
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class AgencyPropertyActivityContractTest {
    @Test fun timelineDecodes() {
        val result = Json.decodeFromString<AgencyPropertyActivityPayload>(
            """{"events":[{"id":5,"kind":"visit","kind_label":"بازدید","description":"بازدید مشترک","actor":"مشاور","date":"۱۴۰۵/۰۹/۱۲"}],"kind":"visit","total":1,"can_record":true}"""
        )
        assertEquals(5L, result.events.single().id)
        assertEquals("visit", result.kind)
        assertEquals("بازدید", result.events.single().kindLabel)
        assertTrue(result.canRecord)
    }
    @Test fun safeDefaults() {
        val result = Json.decodeFromString<AgencyPropertyActivityPayload>("{}")
        assertFalse(result.canRecord)
        assertTrue(result.events.isEmpty())
    }
}
