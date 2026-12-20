package ir.divarfiling.mobile.data.repository

import ir.divarfiling.mobile.core.network.ContactTeamAssignRequest
import ir.divarfiling.mobile.core.network.ContactTeamTransferRequest
import ir.divarfiling.mobile.core.network.MobileApi
import ir.divarfiling.mobile.core.network.TeamActionRequest
import ir.divarfiling.mobile.core.network.TeamAnnouncementDetailPayload
import ir.divarfiling.mobile.core.network.TeamAnnouncementDto
import ir.divarfiling.mobile.core.network.TeamAnnouncementsPayload
import ir.divarfiling.mobile.core.network.TeamAssignLeadsRequest
import ir.divarfiling.mobile.core.network.TeamLeadsPayload
import ir.divarfiling.mobile.core.network.TeamMembersPayload
import ir.divarfiling.mobile.core.network.TeamOverviewDto
import ir.divarfiling.mobile.core.network.TeamPanelNotificationsPayload
import ir.divarfiling.mobile.core.network.TeamReplyRequest
import ir.divarfiling.mobile.core.network.TeamSendMessageRequest
import ir.divarfiling.mobile.core.network.TeamThreadDetailDto
import ir.divarfiling.mobile.core.network.TeamThreadStateRequest
import ir.divarfiling.mobile.core.network.TeamThreadsPayload
import ir.divarfiling.mobile.core.network.TeamUnreadDto
import ir.divarfiling.mobile.core.network.requireData
import ir.divarfiling.mobile.core.network.toApiFailure
import ir.divarfiling.mobile.core.network.toUserMessage
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TeamRepository @Inject constructor(
    private val api: MobileApi,
    private val json: Json,
) {
    @Volatile
    var agencyRosterInvalidation: Int = 0

    fun invalidateAgencyRoster() {
        agencyRosterInvalidation++
    }
    suspend fun getOverview(): ApiResult<TeamOverviewDto> = single { api.getTeamOverview() }

    suspend fun getMembers(excludeSelf: Boolean = false): ApiResult<TeamMembersPayload> =
        single { api.getTeamMembers(excludeSelf = if (excludeSelf) 1 else null) }

    suspend fun getUnread(): ApiResult<TeamUnreadDto> = single { api.getTeamUnread() }

    suspend fun getMessages(folder: String = "inbox", page: Int = 1): ApiResult<TeamThreadsPayload> =
        single { api.getTeamMessages(folder = folder, page = page) }

    suspend fun sendMessage(request: TeamSendMessageRequest): ApiResult<TeamThreadDetailDto> =
        single { api.sendTeamMessage(request) }

    suspend fun getThread(threadId: Long): ApiResult<TeamThreadDetailDto> =
        single { api.getTeamThread(threadId) }

    suspend fun reply(threadId: Long, body: String): ApiResult<TeamThreadDetailDto> =
        single { api.replyTeamThread(threadId, TeamReplyRequest(body = body)) }

    suspend fun patchThread(
        threadId: Long,
        isStarred: Boolean? = null,
        isArchived: Boolean? = null,
    ): ApiResult<Unit> = try {
        val response = api.patchTeamThread(
            threadId,
            TeamThreadStateRequest(isStarred = isStarred, isArchived = isArchived),
        )
        if (!response.ok) ApiResult.Error(response.error ?: "به‌روزرسانی ناموفق")
        else ApiResult.Success(Unit)
    } catch (e: Exception) {
        ApiResult.Error(e.toUserMessage("خطای شبکه"))
    }

    suspend fun getAnnouncements(
        unreadOnly: Boolean = false,
        importantOnly: Boolean = false,
    ): ApiResult<TeamAnnouncementsPayload> = single {
        api.getTeamAnnouncements(
            unread = if (unreadOnly) 1 else null,
            important = if (importantOnly) 1 else null,
        )
    }

    suspend fun getAnnouncement(id: Long): ApiResult<TeamAnnouncementDto> = try {
        val response = api.getTeamAnnouncement(id)
        if (!response.ok) ApiResult.Error(response.error ?: "اطلاعیه یافت نشد")
        else {
            val payload = response.requireData<TeamAnnouncementDetailPayload>(json)
            val item = payload.announcement
            if (item == null) ApiResult.Error("اطلاعیه یافت نشد")
            else ApiResult.Success(item)
        }
    } catch (e: Exception) {
        ApiResult.Error(e.toUserMessage("خطای شبکه"))
    }

    suspend fun markAnnouncementRead(id: Long): ApiResult<Unit> = try {
        val response = api.markTeamAnnouncementRead(id)
        if (!response.ok) ApiResult.Error(response.error ?: "خطا")
        else ApiResult.Success(Unit)
    } catch (e: Exception) {
        ApiResult.Error(e.toUserMessage("خطای شبکه"))
    }

    suspend fun createAnnouncement(
        title: String,
        body: String,
        importance: String = "normal",
        isPinned: Boolean = false,
    ): ApiResult<Unit> = try {
        val response = api.createTeamAnnouncement(
            ir.divarfiling.mobile.core.network.TeamCreateAnnouncementRequest(
                title = title.trim(),
                body = body.trim(),
                importance = importance,
                isPinned = isPinned,
            ),
        )
        if (!response.ok) ApiResult.Error(response.error ?: "ثبت اطلاعیه ناموفق بود")
        else ApiResult.Success(Unit)
    } catch (e: Exception) {
        ApiResult.Error(e.toUserMessage("خطای شبکه"))
    }

    suspend fun markAllAnnouncementsRead(): ApiResult<Int> {
        return when (val unread = getAnnouncements(unreadOnly = true)) {
            is ApiResult.Error -> unread
            is ApiResult.Success -> {
                var marked = 0
                var lastError: String? = null
                for (item in unread.data.announcements) {
                    when (val result = markAnnouncementRead(item.id)) {
                        is ApiResult.Success -> marked++
                        is ApiResult.Error -> lastError = result.message
                    }
                }
                if (marked == 0 && lastError != null) ApiResult.Error(lastError)
                else ApiResult.Success(marked)
            }
        }
    }

    suspend fun getPanelNotifications(unreadOnly: Boolean = false): ApiResult<TeamPanelNotificationsPayload> =
        single { api.getTeamPanelNotifications(unread = if (unreadOnly) 1 else null) }

    suspend fun markPanelReadAll(): ApiResult<Unit> = try {
        val response = api.markTeamPanelNotifications(TeamActionRequest(action = "read_all"))
        if (!response.ok) ApiResult.Error(response.error ?: "خطا")
        else ApiResult.Success(Unit)
    } catch (e: Exception) {
        ApiResult.Error(e.toUserMessage("خطای شبکه"))
    }

    suspend fun markPanelRead(notificationId: Long): ApiResult<Unit> = try {
        val response = api.markTeamPanelNotifications(
            TeamActionRequest(action = "read", notificationId = notificationId),
        )
        if (!response.ok) ApiResult.Error(response.error ?: "خطا")
        else ApiResult.Success(Unit)
    } catch (e: Exception) {
        ApiResult.Error(e.toUserMessage("خطای شبکه"))
    }

    suspend fun getLeadInbox(filter: String? = null): ApiResult<TeamLeadsPayload> =
        single { api.getTeamLeadInbox(filter = filter) }

    suspend fun createLead(name: String, phone: String, source: String, notes: String): ApiResult<Unit> = try {
        val response = api.createTeamLead(ir.divarfiling.mobile.core.network.TeamCreateLeadRequest("create", name, phone, source, notes))
        if (!response.ok) ApiResult.Error(response.error ?: "ثبت سرنخ ناموفق")
        else ApiResult.Success(Unit)
    } catch (e: Exception) {
        ApiResult.Error(e.toUserMessage("خطای ثبت سرنخ"))
    }

    suspend fun assignLeads(memberId: Long, customerIds: List<Long>): ApiResult<Unit> = try {
        val response = api.assignTeamLeads(TeamAssignLeadsRequest(memberId, customerIds))
        if (!response.ok) ApiResult.Error(response.error ?: "تخصیص ناموفق")
        else ApiResult.Success(Unit)
    } catch (e: Exception) {
        ApiResult.Error(e.toUserMessage("خطای شبکه"))
    }

    suspend fun assignContact(contactId: Long, memberId: Long): ApiResult<Unit> = try {
        val response = api.assignContact(contactId, ContactTeamAssignRequest(memberId))
        if (!response.ok) ApiResult.Error(response.error ?: "تخصیص ناموفق")
        else ApiResult.Success(Unit)
    } catch (e: Exception) {
        ApiResult.Error(e.toUserMessage("خطای شبکه"))
    }

    suspend fun transferContact(contactId: Long, memberId: Long, note: String?): ApiResult<Unit> = try {
        val response = api.transferContact(contactId, ContactTeamTransferRequest(memberId, note))
        if (!response.ok) ApiResult.Error(response.error ?: "انتقال ناموفق")
        else ApiResult.Success(Unit)
    } catch (e: Exception) {
        ApiResult.Error(e.toUserMessage("خطای شبکه"))
    }

    suspend fun getAgencyHome(): ApiResult<ir.divarfiling.mobile.core.network.AgencyHomeDto> =
        single { api.getAgencyHome() }

    suspend fun getAgencyAdvisors(
        query: String = "",
        status: String = "",
    ): ApiResult<ir.divarfiling.mobile.core.network.AgencyAdvisorsPayload> = single {
        api.getAgencyAdvisors(
            query = query.takeIf { it.isNotBlank() },
            status = status.takeIf { it.isNotBlank() },
        )
    }

    suspend fun getAgencyAdvisorDetail(
        memberId: Long,
    ): ApiResult<ir.divarfiling.mobile.core.network.AgencyAdvisorDetailPayload> =
        single { api.getAgencyAdvisorDetail(memberId) }

    suspend fun getAgencyAdvisorWorkspace(
        memberId: Long,
        params: Map<String, String>,
    ): ApiResult<ir.divarfiling.mobile.core.network.AgencyAdvisorWorkspacePayload> =
        single { api.getAgencyAdvisorWorkspace(memberId, params) }

    suspend fun createInvitation(phone: String, role: String = "advisor"): ApiResult<Unit> = try {
        val response = api.createAgencyInvitation(
            ir.divarfiling.mobile.core.network.AgencyInviteRequest(phone = phone, role = role),
        )
        if (!response.ok) ApiResult.Error(response.error ?: "دعوت ناموفق")
        else ApiResult.Success(Unit)
    } catch (e: Exception) {
        ApiResult.Error(e.toUserMessage("خطای شبکه"))
    }

    suspend fun invitationAction(invitationId: Long, action: String): ApiResult<Unit> = try {
        val response = api.agencyInvitationAction(
            invitationId,
            ir.divarfiling.mobile.core.network.AgencyInvitationActionRequest(action = action),
        )
        if (!response.ok) ApiResult.Error(response.error ?: "خطا")
        else ApiResult.Success(Unit)
    } catch (e: Exception) {
        ApiResult.Error(e.toUserMessage("خطای شبکه"))
    }

    suspend fun getAgencySeats(): ApiResult<ir.divarfiling.mobile.core.network.AgencySeatsPayload> =
        single { api.getAgencySeats() }

    suspend fun mutateAgencySeat(
        licenseId: Long,
        action: String,
        memberUserId: Long? = null,
    ): ApiResult<Unit> = try {
        val response = api.mutateAgencySeat(
            ir.divarfiling.mobile.core.network.AgencySeatMutationRequest(
                action = action,
                licenseId = licenseId,
                memberUserId = memberUserId,
            ),
        )
        if (!response.ok) ApiResult.Error(response.error ?: "عملیات ناموفق")
        else ApiResult.Success(Unit)
    } catch (e: Exception) {
        ApiResult.Error(e.toUserMessage("خطای شبکه"))
    }

    suspend fun getAgencyPerformance(days: Int): ApiResult<ir.divarfiling.mobile.core.network.AgencyPerformancePayload> =
        single { api.getAgencyPerformance(days = days) }

    suspend fun listAgencyContracts(
        query: String = "",
        status: String? = null,
        type: String? = null,
        advisorMemberId: Long? = null,
        dealLinked: String? = null,
        dateFrom: String? = null,
        dateTo: String? = null,
        sort: String = "updated",
        needsAction: Boolean = false,
        page: Int = 1,
    ): ApiResult<Pair<ir.divarfiling.mobile.core.network.AgencyContractsListPayload, ir.divarfiling.mobile.core.network.PaginatedResult<ir.divarfiling.mobile.core.network.AgencyContractListItemDto>>> {
        return try {
            val response = api.getAgencyContracts(
                query = query.ifBlank { null },
                status = status?.ifBlank { null },
                type = type?.ifBlank { null },
                advisorMemberId = advisorMemberId,
                dealLinked = dealLinked?.ifBlank { null },
                dateFrom = dateFrom?.ifBlank { null },
                dateTo = dateTo?.ifBlank { null },
                sort = sort.ifBlank { null },
                needsAction = if (needsAction) "true" else null,
                page = page,
            )
            if (!response.ok) {
                return ApiResult.Error(response.error ?: "خطا", response.code)
            }
            val data = response.requireData<ir.divarfiling.mobile.core.network.AgencyContractsListPayload>(json)
            val pageSize = response.meta?.pageSize ?: 20
            val total = response.meta?.total ?: data.items.size
            val hasMore = data.items.isNotEmpty() && page * pageSize < total
            ApiResult.Success(
                data to ir.divarfiling.mobile.core.network.PaginatedResult(data.items, page, total, hasMore),
            )
        } catch (e: Exception) {
            ApiResult.Error(e.toUserMessage("خطای شبکه"))
        }
    }

    suspend fun getAgencyActivity(
        advisorMemberId: Long? = null,
        eventType: String? = null,
    ): ApiResult<ir.divarfiling.mobile.core.network.AgencyActivityFeedPayload> =
        single { api.getAgencyActivity(advisorMemberId = advisorMemberId, eventType = eventType) }

    suspend fun getAgencyInvitePreview(
        token: String,
    ): ApiResult<ir.divarfiling.mobile.core.network.AgencyInvitePreviewPayload> =
        single { api.getAgencyInvitePreview(token) }

    suspend fun respondAgencyInvite(
        token: String,
        action: String,
        consentAcknowledged: Boolean = false,
    ): ApiResult<ir.divarfiling.mobile.core.network.AgencyInviteRespondPayload> =
        single {
            api.respondAgencyInvite(
                ir.divarfiling.mobile.core.network.AgencyInviteRespondRequest(
                    token = token,
                    action = action,
                    consentAcknowledged = consentAcknowledged,
                ),
            )
        }

    suspend fun getAgencySettings(): ApiResult<ir.divarfiling.mobile.core.network.AgencySettingsPayload> =
        single { api.getAgencySettings() }

    suspend fun patchAgencySettings(
        name: String?,
        leadRoutingPolicy: String?,
    ): ApiResult<ir.divarfiling.mobile.core.network.AgencySettingsPayload> =
        single {
            api.patchAgencySettings(
                ir.divarfiling.mobile.core.network.AgencySettingsPatchRequest(
                    name = name,
                    leadRoutingPolicy = leadRoutingPolicy,
                ),
            )
        }

    suspend fun getAgencyAudit(
        limit: Int = 50,
    ): ApiResult<ir.divarfiling.mobile.core.network.AgencyAuditPayload> =
        single { api.getAgencyAudit(limit = limit) }

    suspend fun bulkModerateAgencySpace(
        action: String,
        itemIds: List<Long>,
        reason: String = "",
    ): ApiResult<ir.divarfiling.mobile.core.network.AgencySpaceBulkModeratePayload> =
        single {
            api.bulkModerateAgencySpace(
                ir.divarfiling.mobile.core.network.AgencySpaceBulkModerateRequest(
                    action = action,
                    itemIds = itemIds,
                    reason = reason,
                ),
            )
        }

    suspend fun getAgencyLocationOptions(params: Map<String, String>):
        ApiResult<ir.divarfiling.mobile.core.network.AgencyLocationOptionsPayload> =
        single { api.getAgencyLocationOptions(params) }

    suspend fun getAgencyCabinets(): ApiResult<ir.divarfiling.mobile.core.network.AgencyCabinetsPayload> =
        single { api.getAgencyCabinets() }

    suspend fun getAgencyCabinetItems(id: Long, params: Map<String, String>):
        ApiResult<ir.divarfiling.mobile.core.network.AgencySpaceListPayload> =
        single { api.getAgencyCabinetItems(id, params) }

    suspend fun mutateAgencyCabinet(action: String, id: Long?, name: String = "", ids: List<Long> = emptyList(), appearance: ir.divarfiling.mobile.core.network.AgencyCabinetNameRequest = ir.divarfiling.mobile.core.network.AgencyCabinetNameRequest(name)): ApiResult<Unit> = try {
        val response = when (action) {
            "create" -> api.createAgencyCabinet(appearance)
            "rename" -> api.renameAgencyCabinet(requireNotNull(id), appearance)
            "delete" -> api.deleteAgencyCabinet(requireNotNull(id))
            "add", "remove" -> api.changeAgencyCabinetItems(requireNotNull(id), ir.divarfiling.mobile.core.network.AgencyCabinetItemsRequest(action, ids))
            else -> error("Invalid cabinet action")
        }
        if (response.ok) ApiResult.Success(Unit) else ApiResult.Error(response.error ?: "خطا")
    } catch (e: kotlinx.coroutines.CancellationException) {
        throw e
    } catch (e: Exception) {
        ApiResult.Error(e.toUserMessage("خطای شبکه"))
    }

    suspend fun getAgencyCollaborations(params: Map<String, String>): ApiResult<ir.divarfiling.mobile.core.network.AgencyCollaborationBoard> =
        single { api.getAgencyCollaborations(params) }

    suspend fun mutateAgencyCollaboration(request: ir.divarfiling.mobile.core.network.AgencyCollaborationMutation): ApiResult<ir.divarfiling.mobile.core.network.AgencyCollaborationResult> =
        single { api.mutateAgencyCollaboration(request) }

    suspend fun getAgencyUrgentNeeds(params: Map<String, String>): ApiResult<ir.divarfiling.mobile.core.network.AgencyUrgentBoard> =
        single { api.getAgencyUrgentNeeds(params) }

    suspend fun mutateAgencyUrgentNeed(request: ir.divarfiling.mobile.core.network.AgencyUrgentMutation): ApiResult<ir.divarfiling.mobile.core.network.AgencyUrgentMutationResult> =
        single { api.mutateAgencyUrgentNeed(request) }

    suspend fun getAgencySharedMap(params: Map<String, String>): ApiResult<ir.divarfiling.mobile.core.network.AgencySharedMapPayload> =
        single { api.getAgencySharedMap(params) }

    suspend fun getAgencySmartAlerts(params: Map<String, String>): ApiResult<ir.divarfiling.mobile.core.network.AgencySmartAlertsPayload> =
        single { api.getAgencySmartAlerts(params) }

    suspend fun markAgencySmartAlerts(request: ir.divarfiling.mobile.core.network.AgencySmartAlertRequest): ApiResult<ir.divarfiling.mobile.core.network.AgencySmartAlertsPayload> =
        single { api.markAgencySmartAlerts(request) }

    suspend fun getAgencyTeamMatches(params: Map<String, String>): ApiResult<ir.divarfiling.mobile.core.network.AgencyTeamMatchesPayload> =
        single { api.getAgencyTeamMatches(params) }

    suspend fun getAgencySpaceItems(
        params: Map<String, String>,
    ): ApiResult<ir.divarfiling.mobile.core.network.AgencySpaceListPayload> =
        single { api.getAgencySpaceItems(params) }

    suspend fun getAgencySpaceAnalytics():
        ApiResult<ir.divarfiling.mobile.core.network.AgencySpaceAnalyticsPayload> =
        single { api.getAgencySpaceAnalytics() }

    suspend fun confirmAgencyPropertyAvailability(itemId: Long, request: ir.divarfiling.mobile.core.network.AgencyPropertyAvailabilityRequest): ApiResult<ir.divarfiling.mobile.core.network.AgencyPropertyAvailabilityResult> =
        single { api.confirmAgencyPropertyAvailability(itemId, request) }

    suspend fun getAgencyPropertyNotes(itemId: Long, params: Map<String, String>): ApiResult<ir.divarfiling.mobile.core.network.AgencyNotesPayload> =
        single { api.getAgencyPropertyNotes(itemId, params) }

    suspend fun mutateAgencyPropertyNote(itemId: Long, request: ir.divarfiling.mobile.core.network.AgencyNoteRequest): ApiResult<ir.divarfiling.mobile.core.network.AgencyNotesPayload> =
        single { api.mutateAgencyPropertyNote(itemId, request) }

    suspend fun getAgencyPropertyActivity(itemId: Long, params: Map<String, String>): ApiResult<ir.divarfiling.mobile.core.network.AgencyPropertyActivityPayload> =
        single { api.getAgencyPropertyActivity(itemId, params) }

    suspend fun addAgencyPropertyActivity(itemId: Long, request: ir.divarfiling.mobile.core.network.AgencyPropertyActivityRequest): ApiResult<ir.divarfiling.mobile.core.network.AgencyPropertyActivityResult> =
        single { api.addAgencyPropertyActivity(itemId, request) }

    suspend fun getAgencySpaceItem(
        itemId: Long,
    ): ApiResult<ir.divarfiling.mobile.core.network.AgencySpaceItemDetailPayload> =
        single { api.getAgencySpaceItem(itemId) }

    suspend fun publishAgencySpaceProperty(
        request: ir.divarfiling.mobile.core.network.AgencySpacePublishRequest,
    ): ApiResult<ir.divarfiling.mobile.core.network.AgencySpaceItemDetailPayload> =
        single { api.publishAgencySpaceProperty(request) }

    suspend fun publishAgencySpaceContact(
        request: ir.divarfiling.mobile.core.network.AgencySpacePublishRequest,
    ): ApiResult<ir.divarfiling.mobile.core.network.AgencySpaceItemDetailPayload> =
        single { api.publishAgencySpaceContact(request) }

    suspend fun copyAgencySpaceItem(
        itemId: Long,
    ): ApiResult<ir.divarfiling.mobile.core.network.AgencySpaceCopyResultDto> =
        single { api.copyAgencySpaceItem(itemId) }

    suspend fun unpublishAgencySpaceItem(itemId: Long): ApiResult<Unit> = try {
        val response = api.unpublishAgencySpaceItem(itemId)
        if (!response.ok) ApiResult.Error(response.error ?: "خطا")
        else ApiResult.Success(Unit)
    } catch (e: Exception) {
        ApiResult.Error(e.toUserMessage("خطای شبکه"))
    }

    suspend fun updateAgencySpaceItem(
        itemId: Long,
        request: ir.divarfiling.mobile.core.network.AgencySpaceUpdateRequest,
    ): ApiResult<ir.divarfiling.mobile.core.network.AgencySpaceItemDetailPayload> =
        single { api.updateAgencySpaceItem(itemId, request) }

    suspend fun moderateAgencySpaceItem(
        itemId: Long,
        action: String,
        reason: String = "",
    ): ApiResult<Unit> = try {
        val response = api.moderateAgencySpaceItem(
            itemId,
            ir.divarfiling.mobile.core.network.AgencySpaceModerateRequest(action = action, reason = reason),
        )
        if (!response.ok) ApiResult.Error(response.error ?: "خطا")
        else ApiResult.Success(Unit)
    } catch (e: Exception) {
        ApiResult.Error(e.toUserMessage("خطای شبکه"))
    }

    suspend fun assignLead(customerId: Long, memberId: Long): ApiResult<Unit> = try {
        val response = api.assignTeamLead(customerId, ir.divarfiling.mobile.core.network.TeamLeadAssignRequest(memberId))
        if (!response.ok) ApiResult.Error(response.error ?: "تخصیص ناموفق")
        else ApiResult.Success(Unit)
    } catch (e: Exception) {
        ApiResult.Error(e.toUserMessage("خطای شبکه"))
    }

    suspend fun transferLead(customerId: Long, memberId: Long, note: String?): ApiResult<Unit> = try {
        val response = api.transferTeamLead(
            customerId,
            ir.divarfiling.mobile.core.network.TeamLeadTransferRequest(memberId, note),
        )
        if (!response.ok) ApiResult.Error(response.error ?: "انتقال ناموفق")
        else ApiResult.Success(Unit)
    } catch (e: Exception) {
        ApiResult.Error(e.toUserMessage("خطای شبکه"))
    }

    suspend fun advisorAction(memberId: Long, action: String, role: String? = null): ApiResult<Unit> = try {
        val response = api.agencyAdvisorAction(
            memberId,
            ir.divarfiling.mobile.core.network.AgencyAdvisorActionRequest(action = action, role = role),
        )
        if (!response.ok) ApiResult.Error(response.error ?: "خطا")
        else ApiResult.Success(Unit)
    } catch (e: Exception) {
        ApiResult.Error(e.toUserMessage("خطای شبکه"))
    }

    suspend fun createWorkspaceBridge(path: String): ApiResult<ir.divarfiling.mobile.core.network.WorkspaceBridgeData> =
        single { api.createWorkspaceBridge(ir.divarfiling.mobile.core.network.WorkspaceBridgeRequest(path)) }

    private suspend inline fun <reified T> single(
        crossinline call: suspend () -> ir.divarfiling.mobile.core.network.ApiEnvelope,
    ): ApiResult<T> = try {
        val response = call()
        if (!response.ok) ApiResult.Error(response.error ?: "خطا", response.code)
        else ApiResult.Success(response.requireData(json))
    } catch (e: Exception) {
        val failure = e.toApiFailure("خطا در دریافت داده")
        ApiResult.Error(failure.message, failure.code)
    }
}
