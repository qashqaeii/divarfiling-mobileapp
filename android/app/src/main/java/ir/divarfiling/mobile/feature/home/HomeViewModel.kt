package ir.divarfiling.mobile.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.divarfiling.mobile.feature.crm.components.TodayTaskLabels
import ir.divarfiling.mobile.core.datastore.SessionStore
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.license.ExtractLightLimits
import ir.divarfiling.mobile.core.license.LicenseState
import ir.divarfiling.mobile.core.network.NotificationDto
import ir.divarfiling.mobile.core.network.TodayItemDto
import ir.divarfiling.mobile.data.repository.ApiResult
import ir.divarfiling.mobile.data.repository.CrmRepository
import ir.divarfiling.mobile.data.repository.DashboardRepository
import ir.divarfiling.mobile.data.repository.SyncRepository
import ir.divarfiling.mobile.feature.postcall.PostCallController
import ir.divarfiling.mobile.feature.postcall.PostCallFeatureFlags
import ir.divarfiling.mobile.feature.postcall.PostCallPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val sessionStore: SessionStore,
    private val dashboardRepository: DashboardRepository,
    private val crmRepository: CrmRepository,
    private val syncRepository: SyncRepository,
    private val postCallController: PostCallController,
    private val postCallPreferences: PostCallPreferences,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
    private var dashboardJob: Job? = null

    init {
        viewModelScope.launch {
            combine(sessionStore.currentUser, sessionStore.licenseState) { user, license ->
                user to license
            }.collect { (user, license) ->
                _uiState.update {
                    it.copy(
                        userName = user?.fullName?.substringBefore(" ") ?: "کاربر",
                        agencyName = user?.agencyName,
                        avatarUrl = user?.avatarUrl,
                        avatarKey = user?.avatarKey,
                        hasCustomAvatar = user?.hasCustomAvatar == true,
                        license = license,
                        canExtract = license.canUseLightExtract,
                    )
                }
            }
        }
        loadDashboard(refreshing = false)
        syncInBackground()
        observePostCallPromo()
    }

    private fun observePostCallPromo() {
        if (!PostCallFeatureFlags.ENABLED) return
        viewModelScope.launch {
            sessionStore.currentUser
                .flatMapLatest { user ->
                    val userId = user?.id
                    if (userId == null) {
                        flowOf(false)
                    } else {
                        postCallPreferences.shouldShowPromoFlow(userId)
                    }
                }
                .distinctUntilChanged()
                .collect { show ->
                    _uiState.update { it.copy(showPostCallPromo = show) }
                }
        }
    }

    fun refreshPostCallPromo() {
        if (!PostCallFeatureFlags.ENABLED) return
        viewModelScope.launch {
            val show = postCallController.shouldShowPromo()
            _uiState.update { it.copy(showPostCallPromo = show) }
        }
    }

    fun dismissPostCallPromo() {
        viewModelScope.launch {
            postCallController.dismissPromo()
            _uiState.update { it.copy(showPostCallPromo = false) }
        }
    }

    suspend fun enablePostCallAfterPermissions(): Boolean {
        val ok = postCallController.setEnabled(true)
        if (ok) _uiState.update { it.copy(showPostCallPromo = false) }
        return ok
    }

    private fun syncInBackground() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSyncing = true) }
            val pending = syncRepository.getPendingCount()
            _uiState.update { it.copy(syncPendingCount = pending) }
            when (val result = syncRepository.syncAll()) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(isSyncing = false, syncPendingCount = 0)
                }
                is ApiResult.Error -> {
                    val pendingAfter = syncRepository.getPendingCount()
                    _uiState.update {
                        it.copy(isSyncing = false, syncPendingCount = pendingAfter)
                    }
                }
            }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSyncing = true) }
            crmRepository.flushSyncQueue()
            when (val result = syncRepository.syncAll()) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(isSyncing = false, syncPendingCount = 0)
                }
                is ApiResult.Error -> {
                    val pendingAfter = syncRepository.getPendingCount()
                    _uiState.update {
                        it.copy(isSyncing = false, syncPendingCount = pendingAfter)
                    }
                }
            }
            loadDashboard(refreshing = true)
        }
    }

    /** Refresh the KPI when returning from Today/CRM without running a full sync. */
    fun refreshDashboardOnResume() {
        if (dashboardJob?.isActive == true) return
        loadDashboard(refreshing = false)
    }

    private fun loadDashboard(refreshing: Boolean) {
        dashboardJob?.cancel()
        dashboardJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = !refreshing && it.stats.contacts == 0,
                    isRefreshing = refreshing,
                    error = null,
                )
            }
            when (val result = dashboardRepository.getDashboard()) {
                is ApiResult.Success -> {
                    val data = result.data
                    val stats = data.stats
                    val license = data.license
                    license?.let {
                        sessionStore.saveLicenseFromStatus(
                            valid = it.valid,
                            plan = it.plan,
                            expiresAt = it.expiresAt,
                            features = it.features,
                            daysRemaining = it.daysRemaining,
                            expiringSoon = it.expiringSoon,
                        )
                    }
                    val remainingTasks = (stats.todayTasksTotal - stats.todayTasksDone).coerceAtLeast(0)
                    val progressPercent = if (stats.todayTasksTotal > 0) {
                        (stats.todayTasksDone * 100 / stats.todayTasksTotal).coerceIn(0, 100)
                    } else {
                        0
                    }
                    val unreadInPreview = data.notifications.count { !it.isRead }
                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            isRefreshing = false,
                            error = null,
                            stats = DashboardStats(
                                newFilesToday = stats.newFilesToday,
                                properties = stats.properties,
                                propertiesDelta = stats.newFilesToday,
                                deals = stats.deals,
                                dealsDelta = stats.todayTasksTotal,
                                contacts = stats.contacts,
                                contactsDelta = stats.contactsNew,
                                overdueCount = stats.overdueCount,
                                overdueFollowups = stats.overdueFollowups,
                                todayTasksTotal = stats.todayTasksTotal,
                                todayTasksDone = stats.todayTasksDone,
                                todayTasksRemaining = remainingTasks,
                                dailyProgressPercent = progressPercent,
                                tasksDoneDelta = stats.contactsNew,
                                activeReminders = stats.activeReminders,
                            ),
                            todayTasks = mapTodayTasks(data.todayPreview).take(5),
                            notifications = data.notifications
                                .map { it.toHomeNotification() }
                                .filterNot { item ->
                                    item.type == HomeNotificationType.License &&
                                        license?.valid == true &&
                                        license.expiringSoon != true
                                }
                                .take(6),
                            recentFiles = data.latestDatasets.take(4).map { ds ->
                                RecentFileItem(
                                    id = ds.id,
                                    city = ds.city,
                                    district = ds.district,
                                    transactionType = ds.transactionType,
                                    itemCount = ds.itemCount,
                                    createdAt = ds.createdAt,
                                    thumbnailUrl = ds.thumbnailUrl,
                                    thumbnailUrls = ds.thumbnailUrls,
                                )
                            },
                            notificationBadgeCount = maxOf(data.notificationsUnread, unreadInPreview),
                            maxExtractItems = ExtractLightLimits.MAX_ITEMS,
                            canExtract = license?.features?.lightExtract ?: state.canExtract,
                            license = license?.let {
                                LicenseState(
                                    valid = it.valid,
                                    plan = it.plan,
                                    lightExtractEnabled = it.features?.lightExtract == true,
                                    crmEnabled = it.features?.crmMobile == true,
                                    filingEnabled = it.features?.filingView == true,
                                    expiresAt = it.expiresAt,
                                    daysRemaining = it.daysRemaining,
                                    expiringSoon = it.expiringSoon,
                                )
                            } ?: state.license,
                        )
                    }
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoading = false, isRefreshing = false, error = result.message)
                }
            }
        }
    }

    private fun mapTodayTasks(items: List<TodayItemDto>): List<HomeTaskItem> =
        items.mapIndexed { index, item ->
            val reminder = item.reminder
            val contact = item.contact
            val type = when (item.type?.lowercase()) {
                "call", "تماس" -> HomeTaskType.Call
                "visit", "بازدید" -> HomeTaskType.Visit
                "follow_up", "پیگیری" -> HomeTaskType.FollowUp
                else -> HomeTaskType.Reminder
            }
            HomeTaskItem(
                id = reminder?.id?.toString() ?: contact?.id?.toString() ?: index.toString(),
                contactId = contact?.id,
                reminderId = reminder?.id,
                time = TodayTaskLabels.dueLabel(item) ?: "—",
                title = reminder?.title ?: contact?.fullName ?: "کار امروز",
                subtitle = contact?.customerType ?: contact?.phone ?: "—",
                type = type,
            )
        }

    private fun NotificationDto.toHomeNotification(): HomeNotificationItem {
        val notifType = when (type?.lowercase()) {
            "extract_complete", "new_dataset" -> HomeNotificationType.ExtractSuccess
            "extract_schedule_created", "extract_schedule_due" -> HomeNotificationType.ExtractSuccess
            "price_drop" -> HomeNotificationType.PriceDrop
            "customer_match", "marketplace_match" -> HomeNotificationType.NewMatch
            "marketplace_lead" -> HomeNotificationType.FollowUp
            "license_expiry" -> HomeNotificationType.License
            "overdue_followup", "today_digest", "reminder_call", "reminder_visit" -> HomeNotificationType.FollowUp
            "support_reply" -> HomeNotificationType.Support
            "welcome", "announcement", "app_update", "product_update" -> HomeNotificationType.Announcement
            else -> HomeNotificationType.General
        }
        return HomeNotificationItem(
            id = id.toString(),
            title = title,
            timeAgo = DateUtils.formatRelativeTimeAgo(createdAt),
            type = notifType,
            deepLink = deepLink,
            body = body,
        )
    }
}
