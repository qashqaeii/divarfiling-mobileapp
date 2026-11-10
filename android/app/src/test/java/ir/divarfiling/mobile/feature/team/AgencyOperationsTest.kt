package ir.divarfiling.mobile.feature.team

import org.junit.Assert.assertEquals
import ir.divarfiling.mobile.core.network.AgencyInvitePreviewPayload
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import ir.divarfiling.mobile.core.network.TeamLeadDto
import ir.divarfiling.mobile.core.network.TeamMemberDto
import org.junit.Test

class AgencyOperationsTest {
    @Test
    fun agencyInvitationRolesFollowApiContract() {
        assertEquals(true, AgencyInviteRole.isSupported(AgencyInviteRole.ADVISOR))
        assertEquals(true, AgencyInviteRole.isSupported(AgencyInviteRole.SECRETARY))
        assertEquals(false, AgencyInviteRole.isSupported("owner"))
    }

    @Test
    fun invitationActionsOnlyAvailableForPendingAuthorizedManager() {
        assertEquals(true, canOperateAgencyInvitation("pending", true))
        assertEquals(true, canOperateAgencyInvitation(" PENDING ", true))
        assertEquals(false, canOperateAgencyInvitation("pending", false))
        assertEquals(false, canOperateAgencyInvitation("accepted", true))
        assertEquals(false, canOperateAgencyInvitation("expired", true))
        assertEquals(false, canOperateAgencyInvitation("canceled", true))
        assertEquals(false, canOperateAgencyInvitation("cancelled", true))
    }

    @Test
    fun inboxLeadSelectionExcludesAlreadyAssignedContacts() {
        assertTrue(canAssignInboxLead(TeamLeadDto(id = 5L)))
        assertFalse(canAssignInboxLead(TeamLeadDto(id = 6L, assignedTo = 10L)))
    }

    @Test
    fun inboxAssigneeSelectionExcludesInactiveMembers() {
        assertTrue(canReceiveInboxLead(TeamMemberDto(id = 1L, role = "advisor", isActive = true)))
        assertFalse(canReceiveInboxLead(TeamMemberDto(id = 2L, role = "advisor", isActive = false)))
    }

    @Test
    fun inviteAcceptanceRequiresValidPreviewMatchingPhoneAndConsent() {
        val valid = AgencyInvitePreviewPayload(
            valid = true,
            canAccept = true,
            userPhoneMatches = true,
        )
        assertTrue(canAcceptAgencyInvite(valid, true))
        assertFalse(canAcceptAgencyInvite(valid, false))
        assertFalse(canAcceptAgencyInvite(valid.copy(valid = false), true))
        assertFalse(canAcceptAgencyInvite(valid.copy(canAccept = false), true))
        assertFalse(canAcceptAgencyInvite(valid.copy(userPhoneMatches = false), true))
        assertFalse(canAcceptAgencyInvite(null, true))
    }

    @Test
    fun performanceRangeDays() {
        assertEquals(1, AgencyPerformanceRange.daysFor("today"))
        assertEquals(7, AgencyPerformanceRange.daysFor("week"))
        assertEquals(30, AgencyPerformanceRange.daysFor("month"))
    }

    @Test
    fun inboxFilterConstants() {
        assertEquals("all", AgencyInboxFilter.ALL)
        assertEquals("fresh", AgencyInboxFilter.FRESH)
        assertEquals("stale", AgencyInboxFilter.STALE)
    }

    @Test
    fun advisorFilterConstants() {
        assertEquals("invited", AgencyAdvisorFilter.INVITED)
        assertEquals("no_seat", AgencyAdvisorFilter.NO_SEAT)
    }
}
