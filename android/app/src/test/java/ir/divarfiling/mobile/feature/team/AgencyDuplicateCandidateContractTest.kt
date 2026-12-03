package ir.divarfiling.mobile.feature.team

import ir.divarfiling.mobile.core.network.AgencySpaceSourceContextDto
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class AgencyDuplicateCandidateContractTest {
    @Test fun exactAndAdvisoryCandidatesDecode() {
        val result = Json { ignoreUnknownKeys = true }.decodeFromString<AgencySpaceSourceContextDto>(
            """{"source_kind":"property","duplicate_candidates":[{"item_id":12,"title":"آپارتمان","publisher":"مشاور","score":100,"exact":true,"reasons":["شناسه یکسان"]},{"item_id":13,"score":75,"exact":false}]}"""
        )
        assertEquals(2, result.duplicateCandidates.size)
        assertEquals(12L, result.duplicateCandidates.first().itemId)
        assertTrue(result.duplicateCandidates.first().exact)
        assertFalse(result.duplicateCandidates.last().exact)
        assertEquals(75, result.duplicateCandidates.last().score)
    }
    @Test fun oldServerResponseRemainsCompatible() {
        assertTrue(Json.decodeFromString<AgencySpaceSourceContextDto>("{}").duplicateCandidates.isEmpty())
    }
}
