package ir.divarfiling.mobile.feature.more

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.divarfiling.mobile.core.datastore.SessionStore
import ir.divarfiling.mobile.data.repository.ApiResult
import ir.divarfiling.mobile.data.repository.AuthRepository
import ir.divarfiling.mobile.data.repository.DashboardRepository
import ir.divarfiling.mobile.feature.team.hasActiveAgencySubscription
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job
import javax.inject.Inject

data class MoreHubUiState(
    val userName: String = "",
    val notificationBadgeCount: Int = 0,
    val teamUnreadCount: Int = 0,
    val forumUnreadCount: Int = 0,
    val agencyFeaturedName: String? = null,
    val agencyFeaturedSubtitle: String = "",
    val showAgencyFeatured: Boolean = false,
    val showAgencyInToolsSection: Boolean = true,
    val isRefreshing: Boolean = false,
    val isLoggingOut: Boolean = false,
)

@HiltViewModel
class MoreHubViewModel @Inject constructor(
    sessionStore: SessionStore,
    private val authRepository: AuthRepository,
    private val dashboardRepository: DashboardRepository,
    private val teamRepository: ir.divarfiling.mobile.data.repository.TeamRepository,
    private val forumRepository: ir.divarfiling.mobile.data.repository.ForumRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(MoreHubUiState())
    val uiState: StateFlow<MoreHubUiState> = _uiState.asStateFlow()

    private var refreshJob: Job? = null

    init {
        viewModelScope.launch {
            sessionStore.currentUser.collect { user ->
                _uiState.update {
                    it.copy(userName = user?.fullName?.substringBefore(" ") ?: "کاربر")
                }
            }
        }
        refresh()
    }

    fun refresh() {
        if (refreshJob?.isActive == true) return
        refreshJob = viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true) }
            val dashboard = dashboardRepository.getDashboard()
            val teamUnread = when (val unread = teamRepository.getUnread()) {
                is ApiResult.Success -> unread.data.total
                is ApiResult.Error -> _uiState.value.teamUnreadCount
            }
            val forumUnread = when (val unread = forumRepository.unread()) {
                is ApiResult.Success -> unread.data.unread
                is ApiResult.Error -> _uiState.value.forumUnreadCount
            }
            val agencyHome = when (val home = teamRepository.getAgencyHome()) {
                is ApiResult.Success -> home.data
                is ApiResult.Error -> null
            }
            val featured = agencyHome?.hasActiveAgencySubscription() == true
            val agencyName = agencyHome?.agency?.name?.takeIf { it.isNotBlank() }
            val agencySubtitle = agencyHome?.membership?.roleLabel?.takeIf { it.isNotBlank() }
                ?: if (featured) "میزکار آژانس" else ""
            when (dashboard) {
                is ApiResult.Success ->
                    _uiState.update {
                        it.copy(
                            notificationBadgeCount = dashboard.data.notificationsUnread,
                            teamUnreadCount = teamUnread,
                            forumUnreadCount = forumUnread,
                            showAgencyFeatured = featured,
                            agencyFeaturedName = if (featured) agencyName else null,
                            agencyFeaturedSubtitle = agencySubtitle,
                            showAgencyInToolsSection = !featured && agencyHome?.hasAgency == true,
                            isRefreshing = false,
                        )
                    }
                is ApiResult.Error -> _uiState.update {
                    it.copy(
                        teamUnreadCount = teamUnread,
                        forumUnreadCount = forumUnread,
                        showAgencyFeatured = featured,
                        agencyFeaturedName = if (featured) agencyName else null,
                        agencyFeaturedSubtitle = agencySubtitle,
                        showAgencyInToolsSection = !featured && agencyHome?.hasAgency == true,
                        isRefreshing = false,
                    )
                }
            }
        }
    }

    fun logout(onDone: () -> Unit) {
        if (_uiState.value.isLoggingOut) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoggingOut = true) }
            authRepository.logout()
            onDone()
        }
    }
}
