package ir.divarfiling.mobile.core.network

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class DivarSessionStatusPrivacyTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun legacyStatusDoesNotImplyLiveAuthorizationOrPrivacyCertification() {
        val status = json.decodeFromString(
            DivarSessionStatusDto.serializer(),
            """{"has_session":true,"button_state":"fetch"}"""
        )
        assertFalse(status.contactAccessVerifiedNow)
        assertNull(status.personalOnly)
        assertNull(status.authEvidence)
        assertNull(status.providerRestrictionRecorded)
    }

    @Test
    fun storedAuthenticationEvidenceAndRestrictionRemainIndependent() {
        val status = json.decodeFromString(
            DivarSessionStatusDto.serializer(),
            """{"button_state":"captcha","status_source":"stored","personal_only":true,"auth_evidence":"timestamp_elapsed","provider_restriction_recorded":true,"contact_access_verified_now":false}"""
        )
        assertEquals("stored", status.statusSource)
        assertEquals("timestamp_elapsed", status.authEvidence)
        assertEquals(true, status.personalOnly)
        assertEquals(true, status.providerRestrictionRecorded)
        assertEquals("captcha", status.buttonState)
        assertFalse(status.contactAccessVerifiedNow)
    }
}
