package ir.divarfiling.mobile.feature.team

import ir.divarfiling.mobile.core.design.AppShapes
import androidx.compose.material3.Icon
import androidx.compose.foundation.layout.size
import ir.divarfiling.mobile.core.design.components.DfErrorBanner
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import ir.divarfiling.mobile.core.design.components.showDfMessage
import ir.divarfiling.mobile.core.design.components.DfConfirmBottomSheet
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import ir.divarfiling.mobile.core.design.DfThemeColors
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.divarfiling.mobile.core.AppLinks
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.PresentationLabels
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.components.DfCard
import ir.divarfiling.mobile.core.design.components.DfCardListSkeleton
import ir.divarfiling.mobile.core.design.components.DfDecorIcons
import ir.divarfiling.mobile.core.design.components.DfEmptyState
import ir.divarfiling.mobile.core.design.components.DfEmptyVariant
import ir.divarfiling.mobile.core.design.components.DfHeaderSections
import ir.divarfiling.mobile.core.design.components.DfModalBottomSheet
import ir.divarfiling.mobile.core.design.components.DfPrimaryButton
import ir.divarfiling.mobile.core.design.components.DfPullRefresh
import ir.divarfiling.mobile.core.design.components.DfScreenContainerColor
import ir.divarfiling.mobile.core.design.components.DfSecondaryButton
import ir.divarfiling.mobile.core.design.components.DfSheetActions
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold
import ir.divarfiling.mobile.core.design.components.DfSoftChip
import ir.divarfiling.mobile.core.network.AgencyAdvisorDetailPayload
import ir.divarfiling.mobile.core.network.TeamMemberDto
import ir.divarfiling.mobile.core.network.AgencyAdvisorDto
import ir.divarfiling.mobile.core.network.AgencyInvitationDto
import ir.divarfiling.mobile.core.network.AgencyPerformanceMemberDto
import ir.divarfiling.mobile.core.network.AgencySeatsPayload
import ir.divarfiling.mobile.data.repository.ApiResult
import ir.divarfiling.mobile.data.repository.TeamRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Public role values accepted by the agency invitation API. */
object AgencyInviteRole {
    const val ADVISOR = "advisor"
    const val SECRETARY = "secretary"
    fun isSupported(role: String) = role == ADVISOR || role == SECRETARY
}

internal fun canOperateAgencyInvitation(status: String, canInvite: Boolean): Boolean =
    canInvite && status.trim().equals("pending", ignoreCase = true)

/** Secretary access does not imply an advisor license seat. */
internal fun showAgencyAdvisorSeat(role: String): Boolean =
    !role.trim().equals(AgencyInviteRole.SECRETARY, ignoreCase = true) &&
        !role.trim().equals("owner", ignoreCase = true)

object AgencyAdvisorFilter {
    const val ALL = ""
    const val ACTIVE = "active"
    const val INACTIVE = "inactive"
    const val INVITED = "invited"
    const val NO_SEAT = "no_seat"
}

object AgencyPerformanceRange {
    fun daysFor(key: String): Int = when (key) {
        "today" -> 1
        "month" -> 30
        else -> 7
    }
}

object AgencyInboxFilter {
    const val ALL = "all"
    const val FRESH = "fresh"
    const val STALE = "stale"
}

data class AgencyAdvisorsUiState(
    val advisors: List<AgencyAdvisorDto> = emptyList(),
    val invitations: List<AgencyInvitationDto> = emptyList(),
    val query: String = "",
    val statusFilter: String = AgencyAdvisorFilter.ALL,
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val error: String? = null,
    val showInvite: Boolean = false,
    val invitePhone: String = "",
    val inviteRole: String = AgencyInviteRole.ADVISOR,
    val canInvite: Boolean = false,
    val canManage: Boolean = false,
    val canManageSeats: Boolean = false,
    val inviteSubmitting: Boolean = false,
    val successMessage: String? = null,
    val pendingCancelInvitationId: Long? = null,
    val cancelInvitationSubmitting: Boolean = false,
    val resendingInvitationId: Long? = null,
)

@HiltViewModel
class AgencyAdvisorsViewModel @Inject constructor(
    private val repository: TeamRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(AgencyAdvisorsUiState())
    val uiState: StateFlow<AgencyAdvisorsUiState> = _uiState.asStateFlow()
    private var searchJob: Job? = null
    private var permissionsJob: Job? = null
    private var rosterJob: Job? = null
    private var lastRosterVersion = 0

    init {
        load(initial = true)
        refreshPermissions()
    }

    /** The agency home endpoint is the authority for role-scoped actions. */
    fun refreshPermissions() {
        if (permissionsJob?.isActive == true) return
        permissionsJob = viewModelScope.launch {
            when (val result = repository.getAgencyHome()) {
                is ApiResult.Success -> _uiState.update {
                    val canInvite = result.data.permissions.canInvite
                    it.copy(
                        canInvite = canInvite,
                        canManage = result.data.permissions.canManage,
                        canManageSeats = result.data.permissions.canManageSeats,
                        showInvite = it.showInvite && canInvite,
                    )
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(
                        canInvite = false,
                        canManage = false,
                        canManageSeats = false,
                        showInvite = false,
                    )
                }
            }
        }
    }

    fun load(initial: Boolean = false) {
        rosterJob?.cancel()
        val version = repository.agencyRosterInvalidation
        val rosterChanged = lastRosterVersion != version
        lastRosterVersion = version
        val requested = _uiState.value
        val search = requested.query
        val status = requested.statusFilter
        rosterJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = (initial || rosterChanged || it.advisors.isEmpty()) && it.advisors.isEmpty(),
                    isRefreshing = !initial || rosterChanged || it.advisors.isNotEmpty(),
                    error = null,
                )
            }
            when (val result = repository.getAgencyAdvisors(search, status)) {
                is ApiResult.Success -> _uiState.update {
                    if (it.query != search || it.statusFilter != status) it
                    else it.copy(
                        advisors = result.data.advisors,
                        invitations = result.data.invitations,
                        isLoading = false,
                        isRefreshing = false,
                    )
                }
                is ApiResult.Error -> _uiState.update {
                    if (it.query != search || it.statusFilter != status) it
                    else it.copy(isLoading = false, isRefreshing = false, error = result.message)
                }
            }
        }
    }

    fun onQueryChange(value: String) {
        searchJob?.cancel()
        rosterJob?.cancel()
        _uiState.update {
            it.copy(query = value, advisors = emptyList(), invitations = emptyList(), isLoading = true)
        }
        searchJob = viewModelScope.launch {
            delay(350)
            load(initial = true)
        }
    }

    fun setStatusFilter(filter: String) {
        if (_uiState.value.statusFilter == filter) return
        searchJob?.cancel()
        rosterJob?.cancel()
        _uiState.update {
            it.copy(statusFilter = filter, advisors = emptyList(), invitations = emptyList(), isLoading = true)
        }
        load(initial = true)
    }

    fun openInvite() = _uiState.update {
        if (it.canInvite && !it.inviteSubmitting) {
            it.copy(showInvite = true, invitePhone = "", inviteRole = AgencyInviteRole.ADVISOR)
        } else it
    }
    fun dismissInvite() = _uiState.update {
        if (it.inviteSubmitting) it else it.copy(showInvite = false)
    }
    fun onInvitePhoneChange(v: String) = _uiState.update {
        if (it.inviteSubmitting) it else it.copy(invitePhone = v)
    }
    fun onInviteRoleChange(role: String) {
        if (AgencyInviteRole.isSupported(role)) {
            _uiState.update { it.copy(inviteRole = role) }
        }
    }

    fun submitInvite() {
        val state = _uiState.value
        if (!state.canInvite || !state.showInvite || state.inviteSubmitting ||
            !AgencyInviteRole.isSupported(state.inviteRole)
        ) return
        val phone = ir.divarfiling.mobile.core.util.PhoneNormalizer.normalize(state.invitePhone)
        if (!ir.divarfiling.mobile.core.util.PhoneNormalizer.isValidIranMobile(phone)) {
            _uiState.update { it.copy(error = "شماره موبایل ایران معتبر وارد کنید (مثلاً ۰۹۱۲۱۲۳۴۵۶۷)") }
            return
        }
        // Mark busy before the coroutine is scheduled to prevent duplicate taps.
        _uiState.update { it.copy(inviteSubmitting = true, error = null) }
        val role = state.inviteRole
        viewModelScope.launch {
            when (val result = repository.createInvitation(phone, role)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            inviteSubmitting = false,
                            showInvite = false,
                            successMessage = "دعوت ارسال شد",
                        )
                    }
                    load()
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(inviteSubmitting = false, error = result.message)
                }
            }
        }
    }

    fun clearMessage() = _uiState.update { it.copy(error = null, successMessage = null) }

    fun resendInvitation(id: Long) {
        val state = _uiState.value
        if (state.resendingInvitationId != null || state.cancelInvitationSubmitting ||
            !state.invitations.any { it.id == id && canOperateAgencyInvitation(it.status, state.canInvite) }
        ) return
        _uiState.update { it.copy(resendingInvitationId = id) }
        viewModelScope.launch {
            when (val result = repository.invitationAction(id, "resend")) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(resendingInvitationId = null, successMessage = "پیامک دوباره ارسال شد")
                    }
                    load()
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(resendingInvitationId = null, error = result.message)
                }
            }
        }
    }

    fun requestCancelInvitation(id: Long) {
        val state = _uiState.value
        if (state.resendingInvitationId != null || state.cancelInvitationSubmitting ||
            !state.invitations.any { it.id == id && canOperateAgencyInvitation(it.status, state.canInvite) }
        ) return
        _uiState.update { it.copy(pendingCancelInvitationId = id) }
    }

    fun dismissCancelInvitation() {
        if (!_uiState.value.cancelInvitationSubmitting) {
            _uiState.update { it.copy(pendingCancelInvitationId = null) }
        }
    }

    fun confirmCancelInvitation() {
        val state = _uiState.value
        val id = state.pendingCancelInvitationId ?: return
        if (state.cancelInvitationSubmitting || state.resendingInvitationId != null ||
            !state.invitations.any { it.id == id && canOperateAgencyInvitation(it.status, state.canInvite) }
        ) return
        _uiState.update { it.copy(cancelInvitationSubmitting = true) }
        viewModelScope.launch {
            when (val result = repository.invitationAction(id, "cancel")) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(
                        cancelInvitationSubmitting = false,
                        pendingCancelInvitationId = null,
                        invitations = it.invitations.filter { inv -> inv.id != id },
                        successMessage = "دعوت لغو شد",
                    )
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(
                        cancelInvitationSubmitting = false,
                        error = result.message,
                    )
                }
            }
            // Preserve server errors: refresh only after successful cancellation.
            if (_uiState.value.pendingCancelInvitationId == null) load()
        }
    }
}

data class AgencyAdvisorDetailUiState(
    val detail: AgencyAdvisorDetailPayload? = null,
    val isLoading: Boolean = true,
    val isSubmitting: Boolean = false,
    val showRoleSheet: Boolean = false,
    val showDeactivateConfirm: Boolean = false,
    val pendingRole: String? = null,
    /** خطای بارگذاری پروفایل مشاور */
    val detailError: String? = null,
    /** خطای عملیات مدیریتی (نقش، غیرفعال‌سازی) */
    val error: String? = null,
    val successMessage: String? = null,
    val workspaceTab: Advisor360Tab = Advisor360Tab.OVERVIEW,
    val workspace: ir.divarfiling.mobile.core.network.AgencyAdvisorWorkspacePayload? = null,
    val workspaceLoading: Boolean = false,
    val workspaceError: String? = null,
    val workspaceForbidden: Boolean = false,
    val workspaceQuery: String = "",
    val workspacePage: Int = 1,
    val periodDays: Int = 30,
    val filingDatasetId: String? = null,
    val memberId: Long = 0L,
    val showManageActions: Boolean = false,
)

@HiltViewModel
class AgencyAdvisorDetailViewModel @Inject constructor(
    private val repository: TeamRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(AgencyAdvisorDetailUiState())
    val uiState: StateFlow<AgencyAdvisorDetailUiState> = _uiState.asStateFlow()
    private var workspaceSearchJob: Job? = null
    private var detailJob: Job? = null
    private var workspaceJob: Job? = null

    fun load(memberId: Long) {
        if (memberId <= 0L) return
        detailJob?.cancel()
        val memberChanged = _uiState.value.memberId != memberId
        if (memberChanged) {
            workspaceSearchJob?.cancel()
            workspaceJob?.cancel()
        }
        _uiState.update {
            it.copy(
                isLoading = memberChanged || it.detail == null,
                detail = if (memberChanged) null else it.detail,
                detailError = null,
                workspaceError = if (memberChanged) null else it.workspaceError,
                workspaceForbidden = if (memberChanged) false else it.workspaceForbidden,
                memberId = memberId,
                workspacePage = if (memberChanged) 1 else it.workspacePage,
                workspaceTab = if (memberChanged) Advisor360Tab.OVERVIEW else it.workspaceTab,
                filingDatasetId = if (memberChanged) null else it.filingDatasetId,
                workspace = if (memberChanged) null else it.workspace,
                workspaceLoading = if (memberChanged) false else it.workspaceLoading,
            )
        }
        detailJob = viewModelScope.launch {
            when (val result = repository.getAgencyAdvisorDetail(memberId)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        if (it.memberId != memberId) it else it.copy(
                            detail = result.data,
                            isLoading = false,
                            detailError = null,
                        )
                    }
                    if (_uiState.value.memberId == memberId && result.data.canViewWorkspace) {
                        loadWorkspace(memberId, reset = true)
                    } else if (_uiState.value.memberId == memberId) {
                        workspaceJob?.cancel()
                        _uiState.update {
                            it.copy(workspace = null, workspaceLoading = false, workspaceForbidden = true)
                        }
                    }
                }
                is ApiResult.Error -> _uiState.update {
                    if (it.memberId != memberId) it
                    else it.copy(
                        isLoading = false,
                        detailError = result.message,
                        workspaceLoading = false,
                    )
                }
            }
        }
    }

    fun selectWorkspaceTab(tab: Advisor360Tab) {
        if (_uiState.value.workspaceTab == tab) return
        workspaceSearchJob?.cancel()
        _uiState.update {
            it.copy(
                workspaceTab = tab,
                workspacePage = 1,
                filingDatasetId = if (tab == Advisor360Tab.FILING) it.filingDatasetId else null,
            )
        }
        loadWorkspace(_uiState.value.memberId, reset = true)
    }

    fun onWorkspaceQueryChange(query: String) {
        _uiState.update { it.copy(workspaceQuery = query, workspacePage = 1) }
        workspaceSearchJob?.cancel()
        workspaceSearchJob = viewModelScope.launch {
            kotlinx.coroutines.delay(350)
            loadWorkspace(_uiState.value.memberId, reset = true)
        }
    }

    fun setPeriodDays(days: Int) {
        if (days !in setOf(7, 30, 90) || _uiState.value.periodDays == days) return
        _uiState.update { it.copy(periodDays = days, workspacePage = 1) }
        loadWorkspace(_uiState.value.memberId, reset = true)
    }

    fun openFilingDataset(id: String) {
        if (id.isBlank()) return
        _uiState.update {
            it.copy(filingDatasetId = id, workspacePage = 1, workspaceError = null, workspaceForbidden = false)
        }
        loadWorkspace(_uiState.value.memberId, reset = true)
    }

    fun closeFilingDataset() {
        _uiState.update { it.copy(filingDatasetId = null, workspacePage = 1) }
        loadWorkspace(_uiState.value.memberId, reset = true)
    }

    fun loadMoreWorkspace() {
        val state = _uiState.value
        if (state.workspaceLoading || state.workspace == null ||
            state.workspacePage >= state.workspace.numPages
        ) return
        _uiState.update { it.copy(workspacePage = it.workspacePage + 1) }
        loadWorkspace(state.memberId, reset = false)
    }

    private fun paramsForWorkspace(state: AgencyAdvisorDetailUiState): Map<String, String> = buildMap {
        put("tab", state.workspaceTab.apiValue)
        put("page", state.workspacePage.coerceAtLeast(1).toString())
        put("period", state.periodDays.toString())
        if (state.workspaceQuery.isNotBlank()) put("q", state.workspaceQuery.trim())
        state.filingDatasetId?.let { put("dataset_id", it) }
    }

    private fun loadWorkspace(memberId: Long, reset: Boolean) {
        val state = _uiState.value
        if (memberId <= 0L || state.memberId != memberId ||
            state.detail?.canViewWorkspace != true
        ) return
        workspaceJob?.cancel()
        val params = paramsForWorkspace(state)
        val oldWorkspace = if (reset) null else state.workspace
        workspaceJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    workspaceLoading = true,
                    workspace = if (reset) null else it.workspace,
                    workspaceError = null,
                    workspaceForbidden = false,
                )
            }
            when (val result = repository.getAgencyAdvisorWorkspace(memberId, params)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        if (it.memberId != memberId || paramsForWorkspace(it) != params ||
                            it.detail?.canViewWorkspace != true
                        ) it else {
                            val merged = if (oldWorkspace == null) result.data else result.data.copy(
                                items = oldWorkspace.items + result.data.items,
                                datasets = oldWorkspace.datasets + result.data.datasets,
                                listings = oldWorkspace.listings + result.data.listings,
                            )
                            it.copy(
                                workspace = merged,
                                workspaceLoading = false,
                                workspaceError = null,
                                workspaceForbidden = false,
                            )
                        }
                    }
                }
                is ApiResult.Error -> {
                    val forbidden = result.code == "FORBIDDEN" ||
                        (result.code != "PARSE_ERROR" && result.code != "NETWORK_ERROR" &&
                            result.message.contains("مجاز نیست"))
                    val message = if (forbidden) result.message.ifBlank {
                        "دسترسی به داده این مشاور مجاز نیست. رضایت‌نامه دیداری داده یا اشتراک آژانس را بررسی کنید."
                    } else result.message
                    _uiState.update {
                        if (it.memberId != memberId || paramsForWorkspace(it) != params) it
                        else it.copy(
                            workspaceLoading = false,
                            workspaceError = message,
                            workspaceForbidden = forbidden,
                            workspacePage = if (reset) 1 else (it.workspacePage - 1).coerceAtLeast(1),
                        )
                    }
                }
            }
        }
    }

    fun retryWorkspace() = loadWorkspace(_uiState.value.memberId, reset = true)

    fun openRoleSheet() = _uiState.update {
        if (it.isSubmitting || it.detail?.permissions?.canSetRole != true) it
        else it.copy(showRoleSheet = true, pendingRole = null)
    }

    fun dismissRoleSheet() = _uiState.update {
        if (it.isSubmitting) it else it.copy(showRoleSheet = false, pendingRole = null)
    }

    fun selectPendingRole(role: String) = _uiState.update {
        if (it.isSubmitting || it.detail?.assignableRoles?.none { option -> option.value == role } != false) it
        else it.copy(pendingRole = role)
    }

    fun confirmSetRole(memberId: Long) {
        val state = _uiState.value
        val role = state.pendingRole ?: return
        val current = state.detail ?: return
        if (state.isSubmitting || !state.showRoleSheet ||
            state.memberId != memberId || current.member.id != memberId ||
            !current.permissions.canSetRole ||
            current.assignableRoles.none { it.value == role }
        ) return
        _uiState.update { it.copy(isSubmitting = true, error = null) }
        viewModelScope.launch {
            when (val result = repository.advisorAction(memberId, "set_role", role)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            showRoleSheet = false,
                            pendingRole = null,
                            successMessage = "نقش به‌روزرسانی شد",
                        )
                    }
                    repository.invalidateAgencyRoster()
                    load(memberId)
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isSubmitting = false, error = result.message)
                }
            }
        }
    }

    fun openDeactivateConfirm() = _uiState.update {
        if (it.isSubmitting || it.detail?.permissions?.canManageMember != true ||
            it.detail?.member?.isActive != true
        ) it else it.copy(showDeactivateConfirm = true)
    }

    fun dismissDeactivateConfirm() = _uiState.update {
        if (it.isSubmitting) it else it.copy(showDeactivateConfirm = false)
    }

    fun deactivateMember(memberId: Long) {
        val state = _uiState.value
        val current = state.detail ?: return
        if (state.isSubmitting || !state.showDeactivateConfirm ||
            state.memberId != memberId || current.member.id != memberId ||
            !current.permissions.canManageMember || !current.member.isActive
        ) return
        _uiState.update { it.copy(isSubmitting = true, error = null) }
        viewModelScope.launch {
            when (val result = repository.advisorAction(memberId, "deactivate")) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            showDeactivateConfirm = false,
                            successMessage = "عضو غیرفعال شد",
                        )
                    }
                    repository.invalidateAgencyRoster()
                    load(memberId)
                }
                is ApiResult.Error -> _uiState.update {
                    // Keep confirmation open on failure so management can retry or cancel.
                    it.copy(isSubmitting = false, error = result.message)
                }
            }
        }
    }

    fun clearMessage() = _uiState.update { it.copy(error = null, successMessage = null) }

    fun openManageActions() = _uiState.update {
        val permissions = it.detail?.permissions
        if (it.isSubmitting || permissions == null ||
            !(permissions.canManageMember || permissions.canSetRole || permissions.canManageSeat)
        ) it else it.copy(showManageActions = true)
    }

    fun dismissManageActions() = _uiState.update { it.copy(showManageActions = false) }
}

data class AgencyPerformanceUiState(
    val rangeKey: String = "week",
    val members: List<AgencyPerformanceMemberDto> = emptyList(),
    val totals: Map<String, Int> = emptyMap(),
    val goals: List<ir.divarfiling.mobile.core.network.AgencyTeamGoalDto> = emptyList(),
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class AgencyPerformanceViewModel @Inject constructor(
    private val repository: TeamRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(AgencyPerformanceUiState())
    val uiState: StateFlow<AgencyPerformanceUiState> = _uiState.asStateFlow()
    private var refreshJob: Job? = null

    init { refresh(initial = true) }

    fun setRange(key: String) {
        if (key !in setOf("today", "week", "month") || _uiState.value.rangeKey == key) return
        _uiState.update {
            it.copy(rangeKey = key, members = emptyList(), totals = emptyMap(), goals = emptyList())
        }
        refresh(initial = true)
    }

    fun refresh(initial: Boolean = false) {
        refreshJob?.cancel()
        val range = _uiState.value.rangeKey
        val days = AgencyPerformanceRange.daysFor(range)
        refreshJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = initial || (it.members.isEmpty() && it.totals.isEmpty()),
                    isRefreshing = !initial && (it.members.isNotEmpty() || it.totals.isNotEmpty()),
                    error = null,
                )
            }
            when (val result = repository.getAgencyPerformance(days)) {
                is ApiResult.Success -> _uiState.update {
                    if (it.rangeKey != range) it else it.copy(
                        members = result.data.members,
                        totals = result.data.totals,
                        goals = result.data.goals,
                        isLoading = false,
                        isRefreshing = false,
                    )
                }
                is ApiResult.Error -> _uiState.update {
                    if (it.rangeKey != range) it
                    else it.copy(isLoading = false, isRefreshing = false, error = result.message)
                }
            }
        }
    }
}

data class AgencyPendingSeatAssignment(
    val licenseId: Long,
    val memberUserId: Long,
    val seatLabel: String,
    val memberName: String,
)

data class AgencySeatsUiState(
    val payload: AgencySeatsPayload? = null,
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null,
    /** تخصیص: عضو انتخاب‌شده → انتخاب صندلی */
    val assignMember: AgencyAdvisorDto? = null,
    /** تخصیص: صندلی آزاد انتخاب‌شده → انتخاب عضو */
    val assignLicense: ir.divarfiling.mobile.core.network.AgencyAvailableLicenseDto? = null,
    val showAssign: Boolean = false,
    val pendingAssignment: AgencyPendingSeatAssignment? = null,
    val releaseTarget: AgencyAdvisorDto? = null,
    val showReleaseConfirm: Boolean = false,
    val isSubmitting: Boolean = false,
)

@HiltViewModel
class AgencySeatsViewModel @Inject constructor(
    private val repository: TeamRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(AgencySeatsUiState())
    val uiState: StateFlow<AgencySeatsUiState> = _uiState.asStateFlow()
    private var refreshJob: Job? = null

    init { refresh(true) }

    fun refresh(initial: Boolean = false) {
        if (_uiState.value.isSubmitting || refreshJob?.isActive == true) return
        refreshJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = initial && it.payload == null,
                    isRefreshing = !initial || it.payload != null,
                    error = null,
                )
            }
            when (val result = repository.getAgencySeats()) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(payload = result.data, isLoading = false, isRefreshing = false)
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoading = false, isRefreshing = false, error = result.message)
                }
            }
        }
    }

    fun openAssignForMember(member: AgencyAdvisorDto) {
        val state = _uiState.value
        if (state.isSubmitting || state.isRefreshing) return
        val current = state.payload?.members?.firstOrNull {
            it.id == member.id && it.userId == member.userId
        }
        when {
            current == null || !current.eligibleForSeatAssignment() ->
                _uiState.update { it.copy(error = "این مشاور دیگر برای تخصیص صندلی واجد شرایط نیست") }
            state.payload?.availableLicenses?.isEmpty() != false ->
                _uiState.update { it.copy(error = "صندلی آزادی برای تخصیص وجود ندارد") }
            else -> _uiState.update {
                it.copy(showAssign = true, assignMember = current, assignLicense = null)
            }
        }
    }

    fun openAssignForLicense(license: ir.divarfiling.mobile.core.network.AgencyAvailableLicenseDto) {
        val state = _uiState.value
        if (state.isSubmitting || state.isRefreshing) return
        val current = state.payload?.availableLicenses?.firstOrNull { it.id == license.id }
        when {
            current == null -> _uiState.update { it.copy(error = "این صندلی دیگر آزاد نیست") }
            state.payload?.members?.none { it.eligibleForSeatAssignment() } != false ->
                _uiState.update { it.copy(error = "مشاور واجد شرایطی برای تخصیص وجود ندارد") }
            else -> _uiState.update {
                it.copy(showAssign = true, assignLicense = current, assignMember = null)
            }
        }
    }

    fun dismissAssign() {
        if (_uiState.value.isSubmitting) return
        _uiState.update { it.copy(showAssign = false, assignMember = null, assignLicense = null) }
    }

    /** Selection only prepares a confirmation, never mutates a license. */
    fun requestAssignSeat(licenseId: Long, memberUserId: Long) {
        val state = _uiState.value
        if (state.isSubmitting || state.isRefreshing || !state.showAssign) return
        val license = state.payload?.availableLicenses?.firstOrNull { it.id == licenseId }
        val member = state.payload?.members?.firstOrNull { it.userId == memberUserId }
        if (license == null || member == null || !member.eligibleForSeatAssignment()) {
            _uiState.update { it.copy(error = "صندلی یا مشاور انتخاب‌شده دیگر در دسترس نیست") }
            return
        }
        val displayName = ir.divarfiling.mobile.core.design.PresentationLabels.memberDisplayName(member.name, member.phone)
        _uiState.update {
            it.copy(
                showAssign = false,
                pendingAssignment = AgencyPendingSeatAssignment(
                    licenseId = licenseId,
                    memberUserId = memberUserId,
                    seatLabel = DateUtils.toPersianDigits(license.sequence.toString()),
                    memberName = displayName,
                ),
            )
        }
    }

    fun dismissAssignConfirm() {
        if (_uiState.value.isSubmitting) return
        _uiState.update { it.copy(pendingAssignment = null) }
    }

    fun confirmAssignSeat() {
        val state = _uiState.value
        val assignment = state.pendingAssignment ?: return
        if (state.isSubmitting || state.isRefreshing) return
        val licenseAvailable = state.payload?.availableLicenses?.any { it.id == assignment.licenseId } == true
        val eligibleMember = state.payload?.members?.any {
            it.userId == assignment.memberUserId && it.eligibleForSeatAssignment()
        } == true
        if (!licenseAvailable || !eligibleMember) {
            _uiState.update { it.copy(pendingAssignment = null, error = "ظرفیت یا وضعیت مشاور تغییر کرده است؛ دوباره بررسی کنید") }
            refresh()
            return
        }
        _uiState.update { it.copy(isSubmitting = true) }
        viewModelScope.launch {
            when (val result = repository.mutateAgencySeat(
                assignment.licenseId,
                "assign",
                assignment.memberUserId,
            )) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            showAssign = false,
                            assignMember = null,
                            assignLicense = null,
                            pendingAssignment = null,
                            successMessage = "صندلی با موفقیت تخصیص یافت",
                        )
                    }
                    repository.invalidateAgencyRoster()
                    refresh()
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isSubmitting = false, error = result.message)
                }
            }
        }
    }

    fun openReleaseConfirm(member: AgencyAdvisorDto) {
        val state = _uiState.value
        if (state.isSubmitting || state.isRefreshing) return
        val current = state.payload?.members?.firstOrNull { it.id == member.id }
        if (current == null || !current.hasSeatAssignment() ||
            current.licenseId == null || current.licenseId <= 0L
        ) {
            _uiState.update { it.copy(error = "صندلی این مشاور برای آزادسازی در دسترس نیست") }
            return
        }
        _uiState.update { it.copy(showReleaseConfirm = true, releaseTarget = current) }
    }

    fun dismissReleaseConfirm() {
        if (_uiState.value.isSubmitting) return
        _uiState.update { it.copy(showReleaseConfirm = false, releaseTarget = null) }
    }

    fun confirmReleaseSeat() {
        val state = _uiState.value
        val target = state.releaseTarget ?: return
        val licenseId = target.licenseId ?: return
        if (state.isSubmitting || state.isRefreshing || !state.showReleaseConfirm || licenseId <= 0L) return
        val stillAssigned = state.payload?.members?.any {
            it.id == target.id && it.licenseId == licenseId && it.hasSeatAssignment()
        } == true
        if (!stillAssigned) {
            _uiState.update { it.copy(showReleaseConfirm = false, releaseTarget = null, error = "وضعیت صندلی تغییر کرده است؛ دوباره بررسی کنید") }
            refresh()
            return
        }
        _uiState.update { it.copy(isSubmitting = true) }
        viewModelScope.launch {
            when (val result = repository.mutateAgencySeat(licenseId, "unassign")) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            showReleaseConfirm = false,
                            releaseTarget = null,
                            successMessage = "صندلی با موفقیت آزاد شد",
                        )
                    }
                    repository.invalidateAgencyRoster()
                    refresh()
                }
                is ApiResult.Error -> _uiState.update {
                    // Keep confirmation visible so the manager can retry or cancel.
                    it.copy(isSubmitting = false, error = result.message)
                }
            }
        }
    }

    fun clearMessage() = _uiState.update { it.copy(error = null, successMessage = null) }
}

@HiltViewModel
class AgencyAdvancedSettingsViewModel @Inject constructor(
    private val repository: TeamRepository,
) : ViewModel() {
    fun openWorkspace(path: String, onBridge: (String) -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            when (val result = repository.createWorkspaceBridge(path)) {
                is ApiResult.Success -> onBridge(result.data.bridgeUrl)
                is ApiResult.Error -> onError(result.message)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgencyAdvisorDetailScreen(
    memberId: Long,
    onBack: () -> Unit,
    onOpenPerformance: () -> Unit = {},
    onOpenSeats: () -> Unit = {},
    onOpenContact: (Long) -> Unit = {},
    onOpenProperty: (Long) -> Unit = {},
    onOpenDeal: (Long) -> Unit = {},
    onOpenContract: (Long) -> Unit = {},
    onOpenListing: (String) -> Unit = {},
    viewModel: AgencyAdvisorDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    // LifecycleResumeEffect handles both first display and return navigation.
    // Avoid issuing two simultaneous detail requests on initial composition.
    LifecycleResumeEffect(memberId) {
        viewModel.load(memberId)
        onPauseOrDispose { }
    }
    LaunchedEffect(state.successMessage, state.error) {
        state.successMessage?.let { snackbar.showDfMessage(it); viewModel.clearMessage() }
        state.error?.let { snackbar.showDfMessage(it); viewModel.clearMessage() }
    }
    val pad = teamHorizontalPadding()
    Scaffold(contentWindowInsets = WindowInsets(0, 0, 0, 0), 
        containerColor = DfScreenContainerColor,
        snackbarHost = { TeamAgencySnackbarHost(snackbar) },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = teamListContentPadding(),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            ) {
            item {
                TeamAgencyScreenHeader(
                    title = when (state.detail?.member?.role) {
                        AgencyInviteRole.SECRETARY -> "پرونده منشی"
                        AgencyInviteRole.ADVISOR -> "پرونده مشاور"
                        else -> "پرونده عضو آژانس"
                    },
                    subtitle = if (state.isLoading) "در حال بارگذاری…" else "پروندهٔ ۳۶۰ درجه، عملکرد و دسترسی‌ها",
                    icon = DfIcons.User,
                    accent = AgencyHeaderAccent.Detail,
                    onBack = onBack,
                )
            }
            when {
                state.isLoading -> item { DfCardListSkeleton(modifier = Modifier.padding(horizontal = pad)) }
                state.detailError != null && state.detail == null -> item {
                    DfEmptyState(
                        title = "خطا",
                        subtitle = state.detailError ?: "",
                        variant = DfEmptyVariant.Error,
                        actionLabel = "تلاش مجدد",
                        onAction = { viewModel.load(memberId) },
                        modifier = Modifier.padding(horizontal = pad),
                    )
                }
                state.detail != null -> {
                    val d = state.detail!!
                    val tabCounts = mapOf(
                        Advisor360Tab.CONTACTS to d.sectionCounts.contacts,
                        Advisor360Tab.PROPERTIES to d.sectionCounts.properties,
                        Advisor360Tab.FILING to d.sectionCounts.datasets,
                        Advisor360Tab.DEALS to d.sectionCounts.deals,
                        Advisor360Tab.CONTRACTS to d.sectionCounts.contracts,
                    )
                    item {
                        AgencyAdvisorProfileHero(
                            name = d.member.name,
                            phone = d.member.phone,
                            roleLabel = d.member.roleLabel.ifBlank { d.member.role },
                            isActive = d.member.isActive,
                            seatSummary = d.seat.seatSummaryLabel(),
                            seatExpiry = d.seat.seatExpiryLabel(),
                            scorePct = d.performance.scorePct,
                            rank = d.performance.rank,
                            activeLeads = d.stats.activeLeads,
                            activeDeals = d.stats.activeDeals,
                            showPerformance = d.canViewWorkspace,
                            showSeat = showAgencyAdvisorSeat(d.member.role),
                            modifier = Modifier.padding(horizontal = pad),
                        )
                    }
                    if (d.permissions.canManageMember ||
                        d.permissions.canSetRole || d.permissions.canManageSeat
                    ) {
                        item {
                            TeamSectionLabel(
                                title = "ابزارهای مدیریت عضو",
                                subtitle = "عملیات متناسب با سطح دسترسی مدیر",
                                modifier = Modifier.padding(horizontal = pad),
                            )
                        }
                        item {
                            AgencyAdvisorManagementAction(
                                title = "مدیریت عضو",
                                subtitle = "نقش، صندلی و وضعیت همکاری",
                                icon = DfIcons.Settings,
                                onClick = viewModel::openManageActions,
                                enabled = !state.isSubmitting,
                                modifier = Modifier.padding(horizontal = pad),
                            )
                        }
                    }
                    if (d.canViewWorkspace) {
                    item {
                        AgencyAdvisorWorkspaceSnapshot(
                            sectionCounts = d.sectionCounts,
                            calls = d.performance.calls,
                            visits = d.performance.visits,
                            modifier = Modifier.padding(horizontal = pad),
                        )
                    }
                    item {
                        AgencyAdvisor360Tabs(
                            selected = state.workspaceTab,
                            counts = tabCounts,
                            onSelect = viewModel::selectWorkspaceTab,
                            modifier = Modifier.padding(horizontal = pad),
                        )
                    }
                    item {
                        AgencyAdvisor360WorkspaceBody(
                            tab = state.workspaceTab,
                            detail = d,
                            workspace = state.workspace,
                            workspaceLoading = state.workspaceLoading,
                            workspaceError = state.workspaceError,
                            workspaceForbidden = state.workspaceForbidden,
                            workspaceQuery = state.workspaceQuery,
                            periodDays = state.periodDays,
                            filingDatasetId = state.filingDatasetId,
                            onQueryChange = viewModel::onWorkspaceQueryChange,
                            onPeriodChange = viewModel::setPeriodDays,
                            onOpenDataset = viewModel::openFilingDataset,
                            onBackFromDataset = viewModel::closeFilingDataset,
                            onLoadMore = viewModel::loadMoreWorkspace,
                            onRetryWorkspace = viewModel::retryWorkspace,
                            onOpenContact = onOpenContact,
                            onOpenProperty = onOpenProperty,
                            onOpenDeal = onOpenDeal,
                            onOpenContract = onOpenContract,
                            onOpenListing = onOpenListing,
                            modifier = Modifier.padding(horizontal = pad),
                        )
                    }
                    if (state.workspaceTab == Advisor360Tab.OVERVIEW) {
                        item(key = "advisor-activity-mix") {
                            AgencyAdvisorActivityMix(
                                performance = d.performance,
                                modifier = Modifier.padding(horizontal = pad),
                            )
                        }
                        if (d.recentActivity.isNotEmpty()) {
                            item(key = "advisor-recent-timeline") {
                                AgencyAdvisorRecentActivityPanel(
                                    activities = d.recentActivity,
                                    modifier = Modifier.padding(horizontal = pad),
                                )
                            }
                        }
                    }
                    } else {
                        item {
                            DfEmptyState(
                                title = "دسترسی به پرونده محدود است",
                                subtitle = "مشاهدهٔ اطلاعات کاری این عضو به مجوز آژانس و رضایت‌نامهٔ دسترسی به داده‌ها نیاز دارد.",
                                variant = DfEmptyVariant.Empty,
                                modifier = Modifier.padding(horizontal = pad),
                            )
                        }
                    }
                }
            }
            }
        }
    }

    if (state.showRoleSheet && state.detail != null) {
        val d = state.detail!!
        DfModalBottomSheet(
            onDismissRequest = viewModel::dismissRoleSheet,
            dismissOnScrimOrSwipe = false,
        ) {
            DfSheetScaffold(
                title = "تغییر نقش",
                subtitle = "نقش فعلی: ${d.member.roleLabel.ifBlank { d.member.role }}",
                sectionLabel = "آژانس",
                icon = DfIcons.Users,
                bodyHeightFraction = 0.74f,
                onClose = viewModel::dismissRoleSheet,
                footer = {
                    DfSheetActions(
                        primaryText = if (state.isSubmitting) "در حال ذخیره…" else "ذخیره نقش",
                        onPrimary = { viewModel.confirmSetRole(memberId) },
                        primaryEnabled = !state.isSubmitting && state.pendingRole != null &&
                            state.pendingRole != d.member.role,
                        isSubmitting = state.isSubmitting,
                        secondaryText = "انصراف",
                        onSecondary = viewModel::dismissRoleSheet,
                    )
                },
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                ) {
                    Text(
                        "نقش جدید عضو",
                        style = AppTypography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = DfThemeColors.textPrimary(),
                    )
                    d.assignableRoles.forEach { role ->
                        AgencyAdvisorRoleChoice(
                            title = role.label,
                            selected = (state.pendingRole ?: d.member.role) == role.value,
                            onClick = { viewModel.selectPendingRole(role.value) },
                            enabled = !state.isSubmitting,
                        )
                    }
                }
            }
        }
    }

    if (state.showDeactivateConfirm) {
        DfConfirmBottomSheet(
            title = "غیرفعال کردن عضو",
            message = "انتشارهای فعال این عضو بایگانی می‌شود. ادامه می‌دهید؟",
            sectionLabel = "آژانس",
            confirmText = "تأیید غیرفعال‌سازی",
            dismissOnScrimOrSwipe = false,
            onConfirm = { viewModel.deactivateMember(memberId) },
            onDismiss = viewModel::dismissDeactivateConfirm,
            destructive = true,
            isSubmitting = state.isSubmitting,
        )
    }

    if (state.showManageActions && state.detail != null) {
        val d = state.detail!!
        DfModalBottomSheet(onDismissRequest = viewModel::dismissManageActions) {
            DfSheetScaffold(
                title = "مدیریت عضو",
                subtitle = d.member.name,
                sectionLabel = "آژانس",
                icon = DfIcons.Settings,
                bodyHeightFraction = 0.76f,
                onClose = viewModel::dismissManageActions,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                    if (d.permissions.canSetRole) {
                        AgencyAdvisorManagementAction(
                            title = "تغییر نقش",
                            subtitle = "انتخاب نقش جدید و سطح همکاری",
                            icon = DfIcons.Users,
                            onClick = {
                                viewModel.dismissManageActions()
                                viewModel.openRoleSheet()
                            },
                            enabled = !state.isSubmitting,
                        )
                    }
                    if (d.permissions.canManageSeat) {
                        AgencyAdvisorManagementAction(
                            title = "مدیریت صندلی",
                            subtitle = "تخصیص یا آزادسازی لایسنس مشاور",
                            icon = DfIcons.Building,
                            onClick = {
                                viewModel.dismissManageActions()
                                onOpenSeats()
                            },
                            enabled = !state.isSubmitting,
                        )
                    }
                    if (d.canViewWorkspace) {
                        AgencyAdvisorManagementAction(
                            title = "عملکرد در تیم",
                            subtitle = "مشاهده عملکرد و مقایسه دوره‌ای",
                            icon = DfIcons.BarChart,
                            onClick = {
                                viewModel.dismissManageActions()
                                onOpenPerformance()
                            },
                            enabled = !state.isSubmitting,
                        )
                    }
                    if (d.permissions.canManageMember && d.member.isActive) {
                        AgencyAdvisorManagementAction(
                            title = "غیرفعال کردن عضو",
                            subtitle = "توقف عضویت و بایگانی انتشارهای فعال",
                            icon = DfIcons.User,
                            onClick = {
                                viewModel.dismissManageActions()
                                viewModel.openDeactivateConfirm()
                            },
                            enabled = !state.isSubmitting,
                            destructive = true,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgencyPerformanceScreen(
    onBack: () -> Unit,
    onAdvisorClick: (Long) -> Unit = {},
    viewModel: AgencyPerformanceViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val pad = teamHorizontalPadding()
    var showAnalysis by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
    var sortKey by remember { mutableStateOf("score") }
    val sortedMembers = remember(state.members, sortKey) {
        sortAgencyPerformanceMembers(state.members, sortKey)
    }
    Scaffold(contentWindowInsets = WindowInsets(0, 0, 0, 0), containerColor = DfScreenContainerColor) { padding ->
        Box(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)) {
            DfPullRefresh(
                isRefreshing = state.isRefreshing,
                onRefresh = { viewModel.refresh() },
                modifier = Modifier.fillMaxSize(),
            ) {
                LazyColumn(
                contentPadding = teamListContentPadding(),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            ) {
                item {
                    TeamAgencyScreenHeader(
                        title = "عملکرد تیم",
                        subtitle = "نمای کلی عملکرد",
                        icon = DfIcons.BarChart,
                        accent = AgencyHeaderAccent.Management,
                        onBack = onBack,
                    )
                }
                item {
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = pad),
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                    ) {
                        items(listOf("today" to "امروز", "week" to "این هفته", "month" to "این ماه"), key = { it.first }) { (key, label) ->
                            DfSoftChip(
                                text = label,
                                selected = state.rangeKey == key,
                                onClick = { viewModel.setRange(key) },
                            )
                        }
                    }
                }
                if (!state.isLoading && state.totals.isNotEmpty()) item(key = "performance-summary") {
                    val rangeLabel = when (state.rangeKey) {
                        "today" -> "امروز"
                        "month" -> "این ماه"
                        else -> "این هفته"
                    }
                    if (!state.isLoading && state.totals.isNotEmpty()) {
                        AgencyPerformanceHero(
                            rangeLabel = rangeLabel,
                            totals = state.totals,
                            memberCount = state.members.size,
                            modifier = Modifier.padding(horizontal = pad),
                        )
                    }
                }
                if (!state.isLoading && (state.totals.isNotEmpty() || state.members.isNotEmpty() || state.goals.isNotEmpty())) {
                    item {
                        androidx.compose.material3.TextButton(onClick = { showAnalysis = !showAnalysis }, modifier = Modifier.padding(horizontal = pad)) {
                            Text(if (showAnalysis) "بستن تحلیل و اهداف" else "تحلیل و اهداف تیم")
                        }
                    }
                }
                if (showAnalysis) {
                if (state.totals.isNotEmpty() && !state.isLoading) {
                    item(key = "activity-chart-title") {
                        TeamSectionLabel(
                            title = "تحلیل شاخص‌های تیم",
                            subtitle = "مقایسهٔ حجم فعالیت ثبت‌شده",
                            modifier = Modifier.padding(horizontal = pad),
                        )
                    }
                    item(key = "activity-chart") {
                        AgencyPerformanceActivityChart(
                            totals = state.totals,
                            modifier = Modifier.padding(horizontal = pad),
                        )
                    }
                }
                if (state.members.size >= 2 && !state.isLoading) {
                    item {
                        TeamSectionLabel(
                            title = "رتبه‌بندی عملکرد",
                            subtitle = "مقایسهٔ مشاوران در بازهٔ انتخاب‌شده",
                            modifier = Modifier.padding(horizontal = pad),
                        )
                    }
                    item {
                        AgencyPerformanceScoreChart(
                            members = state.members,
                            modifier = Modifier.padding(horizontal = pad),
                        )
                    }
                }
                if (state.totals.isNotEmpty() && !state.isLoading) {
                    item {
                        AgencyPerformanceKpiStrip(
                            totals = state.totals,
                            modifier = Modifier.padding(horizontal = pad),
                        )
                    }
                }
                if (state.members.isNotEmpty() && !state.isLoading) {
                    item(key = "leaders-panel") {
                        AgencyPerformanceLeaders(
                            members = state.members,
                            onAdvisorClick = onAdvisorClick,
                            modifier = Modifier.padding(horizontal = pad),
                        )
                    }
                }
                if (state.goals.isNotEmpty() && !state.isLoading) {
                    item {
                        TeamSectionLabel(
                            title = "اهداف تیم",
                            subtitle = "پیشرفت نسبت به اهداف ثبت‌شده",
                            modifier = Modifier.padding(horizontal = pad),
                        )
                    }
                    item {
                        AgencyPerformanceGoalsPanel(
                            goals = state.goals,
                            modifier = Modifier.padding(horizontal = pad),
                        )
                    }
                }
                }
                if (state.error != null && state.members.isNotEmpty()) item(key = "performance-refresh-error") {
                    DfErrorBanner(message = state.error.orEmpty(), modifier = Modifier.padding(horizontal = pad))
                }
                when {
                    state.isLoading -> item { DfCardListSkeleton(modifier = Modifier.padding(horizontal = pad)) }
                    state.error != null && state.members.isEmpty() -> item {
                        DfEmptyState(
                            title = "بارگذاری ناموفق",
                            subtitle = state.error ?: "",
                            variant = DfEmptyVariant.Error,
                            actionLabel = "تلاش مجدد",
                            onAction = { viewModel.refresh() },
                            modifier = Modifier.padding(horizontal = pad),
                        )
                    }
                    state.members.isEmpty() -> item {
                        DfEmptyState(
                            title = "در این بازه داده‌ای ثبت نشده",
                            subtitle = "فعالیت تیم را در روزهای آینده بررسی کنید.",
                            variant = DfEmptyVariant.Empty,
                            modifier = Modifier.padding(horizontal = pad),
                        )
                    }
                    else -> {
                        item(key = "member-results") {
                            TeamSectionLabel(
                                title = "جزئیات عملکرد اعضا",
                                subtitle = "مرتب‌سازی و ورود به پروندهٔ هر عضو",
                                modifier = Modifier.padding(horizontal = pad),
                            )
                        }
                        item(key = "member-sort") {
                            LazyRow(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = pad),
                                horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                            ) {
                                items(
                                    listOf(
                                        "score" to "امتیاز",
                                        "closed" to "معاملات بسته",
                                        "calls" to "تماس",
                                        "visits" to "بازدید",
                                    ),
                                    key = { it.first },
                                ) { (key, label) ->
                                    DfSoftChip(
                                        text = label,
                                        selected = sortKey == key,
                                        onClick = { sortKey = key },
                                    )
                                }
                            }
                        }
                        itemsIndexed(
                            sortedMembers,
                            key = { index, row -> "performance-${row.memberId ?: "unknown"}-$index" },
                        ) { _, row ->
                            AgencyPerformanceMemberCard(
                                rank = if (sortKey == "score") row.rank else null,
                                name = row.name,
                                scorePct = row.scorePct,
                                calls = row.calls,
                                visits = row.visits,
                                activeDeals = row.activeDeals,
                                contacts = row.contacts,
                                dealsClosed = row.dealsClosed,
                                role = row.role,
                                modifier = Modifier.padding(horizontal = pad),
                                onClick = row.memberId?.let { id -> { onAdvisorClick(id) } },
                            )
                        }
                    }
                }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgencySeatsScreen(
    onBack: () -> Unit,
    viewModel: AgencySeatsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val pad = teamHorizontalPadding()
    var query by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf("") }
    var filter by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf("all") }
    var filtersOpen by remember { mutableStateOf(false) }
    var firstResumeHandled by remember { mutableStateOf(false) }

    LaunchedEffect(state.error, state.successMessage) {
        state.successMessage?.let { snackbar.showDfMessage(it); viewModel.clearMessage() }
        state.error?.let { snackbar.showDfMessage(it); viewModel.clearMessage() }
    }
    LifecycleResumeEffect(Unit) {
        // The ViewModel already requests initial data; refresh only on return.
        if (firstResumeHandled) viewModel.refresh() else firstResumeHandled = true
        onPauseOrDispose { }
    }

    if (filtersOpen) {
        DfModalBottomSheet(onDismissRequest = { filtersOpen = false }) {
            DfSheetScaffold(title = "فیلتر صندلی‌ها", onClose = { filtersOpen = false }, bodyHeightFraction = 0.42f) {
                listOf("all" to "همه", "free" to "آزاد", "assigned" to "تخصیص‌یافته", "eligible" to "مشاوران بدون صندلی").forEach { (key, label) ->
                    DfSoftChip(text = label, selected = filter == key, onClick = { filter = key; filtersOpen = false })
                }
            }
        }
    }
    if (state.showAssign) {
        val available = state.payload?.availableLicenses.orEmpty()
        val eligible = state.payload?.members.orEmpty().filter { it.eligibleForSeatAssignment() }
        DfModalBottomSheet(onDismissRequest = viewModel::dismissAssign) {
            when {
                state.assignMember != null -> {
                    val target = state.assignMember!!
                    DfSheetScaffold(
                        title = "انتخاب صندلی",
                        subtitle = "تخصیص لایسنس به ${PresentationLabels.memberDisplayName(target.name, target.phone)}",
                        icon = DfIcons.Lock,
                        onClose = viewModel::dismissAssign,
                        bodyHeightFraction = 0.58f,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                            Text(
                                "صندلی‌های آزاد",
                                style = AppTypography.cardTitle,
                                fontWeight = FontWeight.Bold,
                                color = DfThemeColors.textPrimary(),
                            )
                            Text(
                                "یک صندلی را انتخاب کنید. تخصیص نهایی پس از تأیید شما انجام می‌شود.",
                                style = AppTypography.labelSmall,
                                color = DfThemeColors.textSecondary(),
                            )
                            if (available.isEmpty()) {
                                DfEmptyState(
                                    title = "صندلی آزادی موجود نیست",
                                    subtitle = "برای تخصیص باید صندلی آزاد داشته باشید.",
                                    variant = DfEmptyVariant.Empty,
                                )
                            } else {
                                available.forEach { license ->
                                    AgencySeatLicensePickCard(
                                        license = license,
                                        enabled = !state.isSubmitting && !state.isRefreshing,
                                        onClick = { viewModel.requestAssignSeat(license.id, target.userId) },
                                    )
                                }
                            }
                        }
                    }
                }
                state.assignLicense != null -> {
                    val license = state.assignLicense!!
                    DfSheetScaffold(
                        title = "انتخاب مشاور",
                        subtitle = "صندلی شماره ${DateUtils.toPersianDigits(license.sequence.toString())}",
                        icon = DfIcons.UserPlus,
                        onClose = viewModel::dismissAssign,
                        bodyHeightFraction = 0.58f,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                            Text(
                                "مشاوران آمادهٔ تخصیص",
                                style = AppTypography.cardTitle,
                                fontWeight = FontWeight.Bold,
                                color = DfThemeColors.textPrimary(),
                            )
                            Text(
                                "فقط مشاوران فعال و بدون صندلی نمایش داده می‌شوند. برای ادامه یک مشاور انتخاب کنید.",
                                style = AppTypography.labelSmall,
                                color = DfThemeColors.textSecondary(),
                            )
                            if (eligible.isEmpty()) {
                                DfEmptyState(
                                    title = "مشاور بدون صندلی وجود ندارد",
                                    subtitle = "پس از اضافه‌شدن مشاور واجد شرایط، امکان تخصیص فراهم می‌شود.",
                                    variant = DfEmptyVariant.Empty,
                                )
                            } else {
                                eligible.forEach { member ->
                                    AgencySeatMemberPickCard(
                                        member = member,
                                        enabled = !state.isSubmitting && !state.isRefreshing,
                                        onClick = { viewModel.requestAssignSeat(license.id, member.userId) },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    state.pendingAssignment?.let { assignment ->
        DfConfirmBottomSheet(
            title = "تأیید تخصیص صندلی",
            message = "صندلی شماره ${assignment.seatLabel} به ${assignment.memberName} تخصیص یابد؟ لایسنس این صندلی به حساب مشاور متصل می‌شود.",
            sectionLabel = "آژانس",
            icon = DfIcons.CircleCheck,
            onConfirm = viewModel::confirmAssignSeat,
            onDismiss = viewModel::dismissAssignConfirm,
            confirmText = "تأیید تخصیص",
            isSubmitting = state.isSubmitting,
            dismissOnScrimOrSwipe = false,
        )
    }
    if (state.showReleaseConfirm && state.releaseTarget != null) {
        val member = state.releaseTarget!!
        DfConfirmBottomSheet(
            title = "آزادسازی صندلی",
            message = "صندلی ${member.seatSummaryLabel()} از ${PresentationLabels.memberDisplayName(member.name, member.phone)} جدا می‌شود و دسترسی مرتبط با این صندلی تغییر می‌کند. ادامه می‌دهید؟",
            sectionLabel = "آژانس",
            icon = DfIcons.LogOut,
            onConfirm = viewModel::confirmReleaseSeat,
            onDismiss = viewModel::dismissReleaseConfirm,
            confirmText = "تأیید آزادسازی",
            destructive = true,
            isSubmitting = state.isSubmitting,
            dismissOnScrimOrSwipe = false,
        )
    }

    Scaffold(contentWindowInsets = WindowInsets(0, 0, 0, 0), 
        containerColor = DfScreenContainerColor,
        snackbarHost = { TeamAgencySnackbarHost(snackbar) },
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)) {
            DfPullRefresh(
                isRefreshing = state.isRefreshing,
                onRefresh = { viewModel.refresh() },
                modifier = Modifier.fillMaxSize(),
            ) {
                LazyColumn(
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(top = 4.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                ) {
                    item(key = "header") {
                        Row(Modifier.fillMaxWidth().padding(horizontal = pad), verticalAlignment = Alignment.CenterVertically) {
                            androidx.compose.material3.IconButton(onClick = onBack) {
                                Icon(DfIcons.ArrowRight, contentDescription = "بازگشت")
                            }
                            Text("صندلی‌ها و لایسنس‌ها", style = AppTypography.sectionTitle, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            androidx.compose.material3.IconButton(onClick = { viewModel.refresh() }, enabled = !state.isRefreshing && !state.isSubmitting) {
                                Icon(DfIcons.RefreshCw, contentDescription = "به‌روزرسانی", tint = DfThemeColors.textSecondary())
                            }
                        }
                    }
                    when {
                        state.isLoading -> item(key = "loading") {
                            DfCardListSkeleton(modifier = Modifier.padding(horizontal = pad))
                        }
                        state.payload == null -> item(key = "error") {
                            DfEmptyState(
                                title = "دریافت اطلاعات صندلی ناموفق بود",
                                subtitle = state.error ?: "برای بررسی وضعیت لایسنس‌ها دوباره تلاش کنید.",
                                variant = DfEmptyVariant.Error,
                                actionLabel = "تلاش مجدد",
                                onAction = { viewModel.refresh() },
                                modifier = Modifier.padding(horizontal = pad),
                            )
                        }
                        else -> {
                            val payload = state.payload!!
                            val assigned = payload.members
                                .filter { it.hasSeatAssignment() }
                                .sortedBy { it.sequence ?: Int.MAX_VALUE }
                            val eligible = payload.members.filter { it.eligibleForSeatAssignment() }
                            val available = payload.availableLicenses
                            payload.seats?.let { seats ->
                                item(key = "dashboard") {
                                    AgencySeatsDashboard(
                                        seats = seats,
                                        eligibleCount = eligible.size,
                                        modifier = Modifier.padding(horizontal = pad),
                                    )
                                }
                            }
                            val term = query.trim()
                            val shownAssigned = assigned.filter { member ->
                                (filter == "all" || filter == "assigned") && (term.isEmpty() ||
                                    listOf(member.name, member.phone, member.plan, member.sequence?.toString().orEmpty(), DateUtils.toPersianDigits(member.sequence?.toString().orEmpty())).any { it.contains(term, ignoreCase = true) })
                            }
                            val shownAvailable = available.filter { license ->
                                (filter == "all" || filter == "free") && (term.isEmpty() ||
                                    listOf(license.plan, license.sequence.toString(), DateUtils.toPersianDigits(license.sequence.toString())).any { it.contains(term, ignoreCase = true) })
                            }
                            val shownEligible = eligible.filter { member ->
                                (filter == "all" || filter == "eligible") && (term.isEmpty() || member.name.contains(term, ignoreCase = true) || member.phone.contains(term))
                            }
                            item(key = "seat-controls") {
                                Row(Modifier.fillMaxWidth().padding(horizontal = pad), verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                                    androidx.compose.material3.Surface(modifier = Modifier.weight(1f), shape = AppShapes.CardSmall, color = DfThemeColors.surface()) {
                                        Row(Modifier.padding(horizontal = 10.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Icon(DfIcons.Search, contentDescription = null, tint = DfThemeColors.textSecondary(), modifier = Modifier.size(18.dp))
                                            androidx.compose.foundation.text.BasicTextField(value = query, onValueChange = { query = it }, singleLine = true, modifier = Modifier.weight(1f),
                                                textStyle = AppTypography.labelLarge.copy(color = DfThemeColors.textPrimary()),
                                                cursorBrush = androidx.compose.ui.graphics.SolidColor(DfThemeColors.primary()),
                                                decorationBox = { inner -> Box { if (query.isEmpty()) Text("نام مشاور یا شماره صندلی", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary()); inner() } })
                                        }
                                    }
                                    androidx.compose.material3.IconButton(onClick = { filtersOpen = true }) {
                                        Icon(DfIcons.SlidersHorizontal, contentDescription = if (filter == "all") "فیلتر" else "فیلتر فعال", tint = if (filter == "all") DfThemeColors.textSecondary() else DfThemeColors.primary())
                                    }
                                }
                            }
                            if ((term.isNotEmpty() || filter != "all") && shownAssigned.isEmpty() && shownAvailable.isEmpty() && shownEligible.isEmpty()) {
                                item(key = "no-results") {
                                    DfEmptyState(title = "نتیجه‌ای یافت نشد", subtitle = "جست‌وجو یا فیلتر را تغییر دهید.", variant = DfEmptyVariant.Empty,
                                        actionLabel = "پاک کردن فیلترها", onAction = { query = ""; filter = "all" }, modifier = Modifier.padding(horizontal = pad))
                                }
                            }
                            if (assigned.isEmpty() && eligible.isEmpty() && available.isEmpty()) {
                                item(key = "empty") {
                                    DfEmptyState(
                                        title = "هنوز صندلی یا مشاوری برای مدیریت نیست",
                                        subtitle = "پس از خرید صندلی یا فعال‌شدن مشاوران، اطلاعات در این بخش نمایش داده می‌شود.",
                                        variant = DfEmptyVariant.Empty,
                                        modifier = Modifier.padding(horizontal = pad),
                                    )
                                }
                            }
                            if (shownAvailable.isNotEmpty()) {
                                item(key = "available-title") {
                                    TeamSectionLabel(
                                        title = "صندلی‌های آزاد (${DateUtils.toPersianDigits(shownAvailable.size.toString())})",
                                        subtitle = "",
                                        modifier = Modifier.padding(horizontal = pad),
                                    )
                                }
                                items(shownAvailable, key = { "free-${it.id}" }) { license ->
                                    AgencySeatFreeRow(
                                        license = license,
                                        unassignedCount = eligible.size,
                                        enabled = !state.isSubmitting && !state.isRefreshing,
                                        onAssign = { viewModel.openAssignForLicense(license) },
                                        modifier = Modifier.padding(horizontal = pad),
                                    )
                                }
                            }
                            if (shownAssigned.isNotEmpty()) {
                                item(key = "occupied-title") {
                                    TeamSectionLabel(
                                        title = "صندلی‌های تخصیص‌یافته (${DateUtils.toPersianDigits(shownAssigned.size.toString())})",
                                        subtitle = "",
                                        modifier = Modifier.padding(horizontal = pad),
                                    )
                                }
                                items(shownAssigned, key = { "assigned-${it.id}" }) { member ->
                                    AgencySeatOccupiedRow(
                                        member = member,
                                        enabled = !state.isSubmitting && !state.isRefreshing,
                                        onRelease = { viewModel.openReleaseConfirm(member) },
                                        modifier = Modifier.padding(horizontal = pad),
                                    )
                                }
                            }
                            if (shownEligible.isNotEmpty()) {
                                item(key = "eligible-title") {
                                    TeamSectionLabel(
                                        title = "مشاوران بدون صندلی",
                                        subtitle = "${DateUtils.toPersianDigits(shownEligible.size.toString())} مشاور واجد شرایط",
                                        modifier = Modifier.padding(horizontal = pad),
                                    )
                                }
                                items(shownEligible, key = { "candidate-${it.id}" }) { member ->
                                    AgencyMemberWithoutSeatRow(
                                        member = member,
                                        enabled = !state.isSubmitting && !state.isRefreshing && available.isNotEmpty(),
                                        onAssign = { viewModel.openAssignForMember(member) },
                                        modifier = Modifier.padding(horizontal = pad),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AgencyAdvancedSettingsScreen(
    onBack: () -> Unit,
    onOpenActivity: () -> Unit = {},
    onOpenProfile: () -> Unit = {},
    onOpenStorefront: () -> Unit = {},
    onOpenAudit: () -> Unit = {},
    onOpenBridge: (String) -> Unit,
    viewModel: AgencyAdvancedSettingsViewModel = hiltViewModel(),
) {
    val pad = teamHorizontalPadding()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val webRows = listOf(
        Triple("اتصال وب‌هوک", "تنظیم آدرس و کلید امنیتی", AppLinks.WORKSPACE_AGENCY_WEBHOOKS),
        Triple("همگام‌سازی داده", "انتقال و یکپارچه‌سازی اطلاعات", AppLinks.WORKSPACE_AGENCY_SYNC),
        Triple("تابلوی نمایش", "نمای زنده عملکرد آژانس", "/workspace/crm/team/tv/"),
    )
    Scaffold(contentWindowInsets = WindowInsets(0, 0, 0, 0), 
        containerColor = DfScreenContainerColor,
        snackbarHost = { TeamAgencySnackbarHost(snackbar) },
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = teamListContentPadding(),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        ) {
            item {
                TeamAgencyScreenHeader(
                    title = "تنظیمات آژانس",
                    subtitle = "مدیریت آژانس",
                    icon = DfIcons.Settings,
                    accent = AgencyHeaderAccent.Management,
                    onBack = onBack,
                )
            }
            item {
                TeamSectionLabel(title = "مدیریت و هویت", modifier = Modifier.padding(horizontal = pad))
            }
            item {
                TeamSettingsNavRow(
                    title = "فعالیت آژانس",
                    subtitle = "تاریخچهٔ رویدادها و فیلتر مشاور",
                    icon = DfIcons.Clock,
                    onClick = onOpenActivity,
                    modifier = Modifier.padding(horizontal = pad),
                )
            }
            item {
                TeamSettingsNavRow(
                    title = "پروفایل آژانس",
                    subtitle = "نام آژانس و مسیر سرنخ",
                    icon = DfIcons.Building,
                    onClick = onOpenProfile,
                    modifier = Modifier.padding(horizontal = pad),
                )
            }
            item {
                TeamSettingsNavRow(
                    title = "ویترین عمومی آژانس",
                    subtitle = "لینک اختصاصی، املاک منتخب و درخواست‌ها",
                    icon = DfIcons.ExternalLink,
                    onClick = onOpenStorefront,
                    modifier = Modifier.padding(horizontal = pad),
                )
            }
            item {
                TeamSettingsNavRow(
                    title = "گزارش ممیزی",
                    subtitle = "خلاصه فعالیت‌های حساس",
                    icon = DfIcons.ListTodo,
                    onClick = onOpenAudit,
                    modifier = Modifier.padding(horizontal = pad),
                )
            }
            item {
                TeamSectionLabel(
                    title = "تنظیمات پیشرفته",
                    subtitle = "برای این قابلیت‌ها صفحهٔ امن میزکار باز می‌شود",
                    modifier = Modifier.padding(horizontal = pad),
                )
            }
            items(webRows.size) { index ->
                val (title, subtitle, path) = webRows[index]
                TeamSettingsNavRow(
                    title = title,
                    subtitle = subtitle,
                    icon = DfIcons.ExternalLink,
                    onClick = {
                        viewModel.openWorkspace(path, onOpenBridge) { error ->
                            scope.launch { snackbar.showDfMessage(error) }
                        }
                    },
                    modifier = Modifier.padding(horizontal = pad),
                )
            }
        }
        }
    }
}
