package ir.divarfiling.mobile.feature.team

import org.junit.Assert.assertEquals
import ir.divarfiling.mobile.core.network.AgencyInvitePreviewPayload
import ir.divarfiling.mobile.core.network.AgencyPerformanceMemberDto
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
    fun performanceSortUsesServerMetricsWithoutChangingScoreRank() {
        val members = listOf(
            AgencyPerformanceMemberDto(memberId = 1L, name = "الف", scorePct = 80, calls = 3, dealsClosed = 1),
            AgencyPerformanceMemberDto(memberId = 2L, name = "ب", scorePct = 50, calls = 10, dealsClosed = 5),
        )
        assertEquals(listOf(1L, 2L), sortAgencyPerformanceMembers(members, "score").map { it.memberId })
        assertEquals(listOf(2L, 1L), sortAgencyPerformanceMembers(members, "calls").map { it.memberId })
        assertEquals(listOf(2L, 1L), sortAgencyPerformanceMembers(members, "closed").map { it.memberId })
        assertEquals(listOf(1L, 2L), sortAgencyPerformanceMembers(members, "unknown").map { it.memberId })
    }

    @Test
    fun agencySpaceAnalyticsShareHasSafeZeroAndLargeValueBehavior() {
        assertEquals(0, agencySpaceFileSharePercent(0, 0))
        assertEquals(40, agencySpaceFileSharePercent(4, 6))
        assertEquals(100, agencySpaceFileSharePercent(13, 0))
        assertEquals(0, agencySpaceFileSharePercent(-4, 8))
        assertEquals(50, agencySpaceFileSharePercent(Int.MAX_VALUE, Int.MAX_VALUE))
    }

    @Test
    fun sharedSpaceSortFilterRespectsBackendQueryContract() {
        val filters = AgencySpaceFilters(
            ordering = "most_copied",
            dealMode = "sale",
            customerType = "buyer",
            visibility = "selected_members",
        )
        val propertyParams = mutableMapOf<String, String>()
        filters.appendQueryParams(AgencySpaceTab.PROPERTIES, propertyParams)
        assertEquals("most_copied", propertyParams["ordering"])
        assertEquals("sale", propertyParams["deal_mode"])
        assertEquals(null, propertyParams["customer_type"])
        assertEquals("selected_members", propertyParams["visibility"])

        val contactParams = mutableMapOf<String, String>()
        filters.appendQueryParams(AgencySpaceTab.CONTACTS, contactParams)
        assertEquals(null, contactParams["deal_mode"])
        assertEquals("buyer", contactParams["customer_type"])
    }

    @Test
    fun attentionWithoutActivityNavigatesToPerformance() {
        assertEquals("performance", agencyAttentionDestination("inactive_members", "عضو بدون فعالیت: Fa"))
        assertEquals("performance", agencyAttentionDestination("member_inactivity", "مشاور"))
        assertEquals("performance", agencyAttentionDestination("unknown", "عضو بدون فعالیت: Fa"))
        assertEquals("performance", agencyAttentionDestination("idle_members", "اعضا"))
    }

    @Test
    fun attentionDestinationsRetainExistingRoutesAndNeverBecomeNoOp() {
        assertEquals("members", agencyAttentionDestination("pending_invites", "دعوت‌ها"))
        assertEquals("seats", agencyAttentionDestination("members_without_seat", "بدون صندلی"))
        assertEquals("inbox", agencyAttentionDestination("inbox_leads", "سرنخ‌ها"))
        assertEquals("members", agencyAttentionDestination("future_kind", "هشدار جدید"))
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
