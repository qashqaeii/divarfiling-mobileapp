package ir.divarfiling.mobile.feature.home

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import ir.divarfiling.mobile.core.license.LicenseState

data class HomeUiState(
    val userName: String = "",
    val agencyName: String? = null,
    val avatarUrl: String? = null,
    val avatarKey: String? = null,
    val hasCustomAvatar: Boolean = false,
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val error: String? = null,
    val stats: DashboardStats = DashboardStats(),
    val todayTasks: List<HomeTaskItem> = emptyList(),
    val notifications: List<HomeNotificationItem> = emptyList(),
    val recentFiles: List<RecentFileItem> = emptyList(),
    val license: LicenseState = LicenseState(),
    val notificationBadgeCount: Int = 0,
    val maxExtractItems: Int = 500,
    val canExtract: Boolean = false,
    val syncPendingCount: Int = 0,
    val syncConflictCount: Int = 0,
    val isSyncing: Boolean = false,
    val showPostCallPromo: Boolean = false,
)

data class DashboardStats(
    val newFilesToday: Int = 0,
    val properties: Int = 0,
    val propertiesDelta: Int = 0,
    val deals: Int = 0,
    val dealsDelta: Int = 0,
    val contacts: Int = 0,
    val contactsDelta: Int = 0,
    val overdueCount: Int = 0,
    val overdueFollowups: Int = 0,
    val todayTasksTotal: Int = 0,
    val todayTasksDone: Int = 0,
    val todayTasksRemaining: Int = 0,
    val dailyProgressPercent: Int = 0,
    val tasksDoneDelta: Int = 0,
    val activeReminders: Int = 0,
)

enum class HomeTaskType {
    Call,
    Visit,
    FollowUp,
    Reminder,
}

data class HomeTaskItem(
    val id: String,
    val contactId: Long? = null,
    val reminderId: Long? = null,
    val time: String,
    val title: String,
    val subtitle: String,
    val type: HomeTaskType,
)

enum class HomeNotificationType {
    ExtractSuccess,
    NewMatch,
    PriceDrop,
    License,
    FollowUp,
    Support,
    Announcement,
    General,
}

data class HomeNotificationItem(
    val id: String,
    val title: String,
    val timeAgo: String,
    val type: HomeNotificationType,
    val deepLink: String? = null,
    val body: String? = null,
)

data class RecentFileItem(
    val id: String,
    val city: String?,
    val district: String?,
    val transactionType: String?,
    val itemCount: Int,
    val createdAt: String?,
    val thumbnailUrl: String? = null,
    val thumbnailUrls: List<String> = emptyList(),
)

data class StatCardData(
    val value: Int,
    val label: String,
    val delta: Int,
    val deltaLabel: String,
    val icon: ImageVector,
    val tint: Color,
    val background: Color,
)
