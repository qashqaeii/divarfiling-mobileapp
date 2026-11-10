package ir.divarfiling.mobile.feature.team

import ir.divarfiling.mobile.core.network.AgencyAdvisorDto
import ir.divarfiling.mobile.core.network.AgencyAdvisorSeatDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AgencySeatDisplayTest {

    @Test
    fun resolvedHasSeat_whenApiSaysHasSeat() {
        val advisor = AgencyAdvisorDto(id = 1, hasSeat = true, status = "active")
        assertTrue(advisor.resolvedHasSeat())
    }

    @Test
    fun resolvedHasSeat_falseWhenExpired() {
        val advisor = AgencyAdvisorDto(id = 1, hasSeat = true, licenseId = 3L, status = "expired")
        assertFalse(advisor.resolvedHasSeat())
        assertTrue(advisor.hasSeatAssignment())
    }

    @Test
    fun hasSeatAssignment_fromLicenseId() {
        val advisor = AgencyAdvisorDto(id = 1, hasSeat = false, licenseId = 7L, status = "active")
        assertTrue(advisor.hasSeatAssignment())
        assertTrue(advisor.resolvedHasSeat())
    }

    @Test
    fun seatDashboardStatusUsesOnlyKnownServerValues() {
        assertEquals("فعال", agencyLicenseStatusLabel("active"))
        assertEquals("فعال", agencyLicenseStatusLabel("valid"))
        assertEquals("منقضی‌شده", agencyLicenseStatusLabel("expired"))
        assertEquals("غیرفعال", agencyLicenseStatusLabel("revoked"))
        assertEquals(null, agencyLicenseStatusLabel(""))
        assertEquals(null, agencyLicenseStatusLabel("mystery"))
    }

    @Test
    fun seatStatusMissingIsUnknownNotGreenActive() {
        val advisor = AgencyAdvisorDto(id = 1, hasSeat = true, licenseId = 9L, status = "")
        assertEquals(AgencySeatAssignmentState.Unknown, advisor.seatAssignmentState())
        assertTrue(advisor.resolvedHasSeat())
        assertEquals("صندلی", advisor.seatStatusBadgeLabel())
    }

    @Test
    fun sequenceAlone_doesNotGrantSeat() {
        val advisor = AgencyAdvisorDto(id = 1, hasSeat = false, sequence = 2)
        assertFalse(advisor.resolvedHasSeat())
        assertFalse(advisor.hasSeatAssignment())
    }

    @Test
    fun seatDto_resolvedHasSeat_requiresHasSeatOrLicense() {
        val seat = AgencyAdvisorSeatDto(hasSeat = true, licenseId = 1L)
        assertTrue(seat.resolvedHasSeat())
    }

    @Test
    fun seatSummaryLabel_doesNotEmbedRawIsoExpiry() {
        val seat = AgencyAdvisorSeatDto(
            hasSeat = true,
            licenseId = 1L,
            status = "active",
            sequence = 2,
            expiresAt = "2026-12-01T00:00:00Z",
        )
        val summary = seat.seatSummaryLabel()
        assertFalse(summary.contains('T'))
        assertFalse(summary.contains('Z'))
    }

    @Test
    fun seatExpiryLabel_isPersianPrefix() {
        val label = formatAgencySeatExpiry("2026-12-01T00:00:00Z")
        assertTrue(label?.startsWith("اعتبار تا") == true)
    }

    @Test
    fun secretaryProfileHidesAdvisorSeatButAdvisorKeepsIt() {
        assertFalse(showAgencyAdvisorSeat("secretary"))
        assertFalse(showAgencyAdvisorSeat(" SECRETARY "))
        assertTrue(showAgencyAdvisorSeat("advisor"))
        assertFalse(showAgencyAdvisorSeat("owner"))
    }

    @Test
    fun eligibleForSeatAssignment_excludesOwnerAndAssigned() {
        val owner = AgencyAdvisorDto(id = 1, role = "owner", isActive = true)
        assertFalse(owner.eligibleForSeatAssignment())
        val withSeat = AgencyAdvisorDto(id = 2, role = "advisor", hasSeat = true, status = "active")
        assertFalse(withSeat.eligibleForSeatAssignment())
        val ready = AgencyAdvisorDto(id = 3, userId = 3, role = "advisor", isActive = true)
        assertTrue(ready.eligibleForSeatAssignment())
        val secretary = AgencyAdvisorDto(id = 4, userId = 4, role = "secretary", isActive = true)
        assertFalse(secretary.eligibleForSeatAssignment())
        val inactive = AgencyAdvisorDto(id = 5, userId = 5, role = "advisor", isActive = false)
        assertFalse(inactive.eligibleForSeatAssignment())
        val missingUserId = AgencyAdvisorDto(id = 6, role = "advisor", isActive = true)
        assertFalse(missingUserId.eligibleForSeatAssignment())
    }
}
