package ir.divarfiling.mobile.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.tooling.preview.Preview
import android.content.Intent
import android.net.Uri
import androidx.activity.ComponentActivity
import ir.divarfiling.mobile.feature.postcall.ui.PostCallOnboardingCard
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DivarFilingTheme
import ir.divarfiling.mobile.core.design.components.DfErrorBanner
import ir.divarfiling.mobile.core.design.components.DfPullRefresh
import ir.divarfiling.mobile.core.design.components.DfSectionTitle
import ir.divarfiling.mobile.feature.home.components.HomeDashboardCard
import ir.divarfiling.mobile.feature.home.components.HomeHeader
import ir.divarfiling.mobile.feature.home.components.HomePerformanceChartSection
import ir.divarfiling.mobile.feature.home.components.HomePrioritySection
import ir.divarfiling.mobile.feature.home.components.NotificationsSectionContent
import ir.divarfiling.mobile.feature.home.components.QuickAction
import ir.divarfiling.mobile.feature.home.components.QuickActionsRow
import ir.divarfiling.mobile.feature.home.components.RecentListingsSection
import ir.divarfiling.mobile.feature.home.components.StatsSection
import ir.divarfiling.mobile.feature.home.components.SyncStatusBanner
import ir.divarfiling.mobile.feature.home.components.TodayTasksSectionContent
import ir.divarfiling.mobile.core.update.UpdateDistribution
import ir.divarfiling.mobile.feature.update.AppUpdateDashboardBanner
import ir.divarfiling.mobile.feature.update.AppUpdateInlineBanner
import ir.divarfiling.mobile.feature.update.AppUpdatePhase
import ir.divarfiling.mobile.feature.update.AppUpdateViewModel
import ir.divarfiling.mobile.navigation.DeepLinkParser
import ir.divarfiling.mobile.navigation.DeepLinkTarget

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToday: () -> Unit,
    onNavigateNotifications: () -> Unit = onNavigateToday,
    onNavigateContacts: () -> Unit,
    onNavigateFiling: () -> Unit = {},
    onNavigateFilingSearch: () -> Unit = {},
    onNavigateExtract: () -> Unit = {},
    onNavigateCrm: () -> Unit = {},
    onNavigateProperties: () -> Unit = {},
    onNavigateSettings: () -> Unit = {},
    onNavigatePostCallSetup: () -> Unit = {},
    onNavigateTools: () -> Unit = {},
    onNavigateMore: () -> Unit = {},
    onNavigateTeam: () -> Unit = {},
    onDatasetClick: (String) -> Unit = {},
    onNotificationDeepLink: (DeepLinkTarget) -> Unit = {},
    onNavigateSyncConflicts: () -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activity = context as ComponentActivity
    val updateViewModel: AppUpdateViewModel = hiltViewModel(activity)
    val updateState by updateViewModel.uiState.collectAsStateWithLifecycle()
    val usesInAppApkUpdate = UpdateDistribution.usesInAppApkUpdate
    var todayExpanded by remember { mutableStateOf(true) }
    var notificationsExpanded by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        updateViewModel.refreshForDashboard()
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshPostCallPromo()
                viewModel.refreshDashboardOnResume()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    DfPullRefresh(
        isRefreshing = state.isRefreshing,
        onRefresh = {
            viewModel.refresh()
            updateViewModel.refreshForDashboard()
        },
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = AppSpacing.xxs,
                // Scaffold already clears the bottom bar; keep a calm end inset for the last section.
                bottom = AppSpacing.xxl,
            ),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.md),
        ) {
            item {
                HomeHeader(
                    userName = state.userName,
                    agencyName = state.agencyName,
                    onAgencyClick = onNavigateTeam,
                    avatarUrl = state.avatarUrl,
                    avatarKey = state.avatarKey,
                    hasCustomAvatar = state.hasCustomAvatar,
                    notificationCount = state.notificationBadgeCount,
                    onNotificationsClick = onNavigateNotifications,
                    onMenuClick = onNavigateSettings,
                )
            }

            if (updateState.updateRequired) {
                item {
                    AppUpdateDashboardBanner(
                        state = updateState,
                        onDownloadClick = {
                            context.startActivity(updateViewModel.openDownloadPage())
                        },
                        onInAppUpdateClick = if (usesInAppApkUpdate) {
                            { updateViewModel.startUpdate() }
                        } else {
                            null
                        },
                        modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                    )
                }
            }

            state.error?.let { error ->
                item {
                    DfErrorBanner(
                        message = error,
                        onRetry = viewModel::refresh,
                        modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                    )
                }
            }

            if (state.showPostCallPromo) {
                item {
                    PostCallOnboardingCard(
                        onEnable = onNavigatePostCallSetup,
                        onDismiss = viewModel::dismissPostCallPromo,
                        modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                    )
                }
            }

            if (state.isSyncing || state.syncPendingCount > 0 || state.syncConflictCount > 0) {
                item {
                    SyncStatusBanner(
                        isSyncing = state.isSyncing,
                        pendingCount = state.syncPendingCount,
                        conflictCount = state.syncConflictCount,
                        onOpenConflicts = onNavigateSyncConflicts,
                        modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                    )
                }
            }

            if (usesInAppApkUpdate &&
                updateState.visible &&
                updateState.phase != AppUpdatePhase.UpToDate &&
                !updateState.updateRequired
            ) {
                item {
                    AppUpdateInlineBanner(
                        state = updateState,
                        onPrimaryClick = {
                            when (updateState.phase) {
                                AppUpdatePhase.Available, AppUpdatePhase.Error -> updateViewModel.startUpdate()
                                AppUpdatePhase.ReadyToInstall -> updateViewModel.installNow()
                                AppUpdatePhase.AwaitingInstallPermission -> {
                                    context.startActivity(updateViewModel.openInstallPermissionSettings())
                                }
                                else -> Unit
                            }
                        },
                        onOpenStore = { url ->
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                        },
                        modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                    )
                }
            }

            if (state.isLoading) {
                item {
                    StatsSection(stats = state.stats, isLoading = true)
                }
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                    ) {
                        DfSectionTitle(title = "دسترسی سریع")
                        QuickActionsRow(
                            actions = buildQuickActions(
                                hasAgency = !state.agencyName.isNullOrBlank(),
                                onNavigateExtract = onNavigateExtract,
                                onNavigateFiling = onNavigateFiling,
                                onNavigateTeam = onNavigateTeam,
                                onNavigateProperties = onNavigateProperties,
                                onNavigateContacts = onNavigateContacts,
                            ),
                        )
                    }
                }
                item {
                    HomePrioritySection(
                        stats = state.stats,
                        tasks = emptyList(),
                        notifications = emptyList(),
                        recentFilesCount = 0,
                        onToday = onNavigateToday,
                        onNotifications = onNavigateNotifications,
                        onFiling = onNavigateFiling,
                        onContacts = onNavigateContacts,
                        onNotificationDeepLink = onNotificationDeepLink,
                    )
                }
                item { RecentListingsSection(files = emptyList(), isLoading = true, onFileClick = {}) }
            } else {
                item {
                    StatsSection(stats = state.stats, isLoading = false)
                }
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                    ) {
                        DfSectionTitle(title = "دسترسی سریع")
                        QuickActionsRow(
                            actions = buildQuickActions(
                                hasAgency = !state.agencyName.isNullOrBlank(),
                                onNavigateExtract = onNavigateExtract,
                                onNavigateFiling = onNavigateFiling,
                                onNavigateTeam = onNavigateTeam,
                                onNavigateProperties = onNavigateProperties,
                                onNavigateContacts = onNavigateContacts,
                            ),
                        )
                    }
                }
                item {
                    HomePrioritySection(
                        stats = state.stats,
                        tasks = state.todayTasks,
                        notifications = state.notifications,
                        recentFilesCount = state.recentFiles.size,
                        onToday = onNavigateToday,
                        onNotifications = onNavigateNotifications,
                        onFiling = onNavigateFiling,
                        onContacts = onNavigateContacts,
                        onNotificationDeepLink = onNotificationDeepLink,
                    )
                }
                if (state.todayTasks.isNotEmpty()) {
                    item {
                        HomeDashboardCard(
                            title = "کارهای امروز",
                            icon = DfIcons.ListTodo,
                            expanded = todayExpanded,
                            onToggle = { todayExpanded = !todayExpanded },
                            footerLabel = "مشاهده همه کارها (${state.stats.todayTasksTotal.coerceAtLeast(state.todayTasks.size)})",
                            onFooterClick = onNavigateToday,
                        ) {
                            TodayTasksSectionContent(
                                tasks = state.todayTasks,
                                onViewAll = onNavigateToday,
                            )
                        }
                    }
                }
                if (state.notifications.isNotEmpty()) {
                    item {
                        HomeDashboardCard(
                            title = "اعلان‌ها",
                            icon = DfIcons.Bell,
                            expanded = notificationsExpanded,
                            onToggle = { notificationsExpanded = !notificationsExpanded },
                            footerLabel = "مشاهده همه اعلان‌ها (${state.notificationBadgeCount.coerceAtLeast(state.notifications.size)})",
                            onFooterClick = onNavigateNotifications,
                        ) {
                            NotificationsSectionContent(
                                notifications = state.notifications,
                                onNotificationClick = { item ->
                                    item.deepLink?.let { link ->
                                        DeepLinkParser.parse(Uri.parse(link))?.let(onNotificationDeepLink)
                                    } ?: onNavigateNotifications()
                                },
                            )
                        }
                    }
                }
                item {
                    RecentListingsSection(
                        files = state.recentFiles,
                        isLoading = false,
                        onFileClick = onDatasetClick,
                        onViewAll = onNavigateFiling,
                    )
                }
                item {
                    HomePerformanceChartSection(stats = state.stats)
                }
            }
        }
    }
}

private fun buildQuickActions(
    hasAgency: Boolean,
    onNavigateExtract: () -> Unit,
    onNavigateFiling: () -> Unit,
    onNavigateTeam: () -> Unit,
    onNavigateProperties: () -> Unit,
    onNavigateContacts: () -> Unit,
): List<QuickAction> {
    val second = if (hasAgency) {
        QuickAction("آژانس", onNavigateTeam, icon = DfIcons.Users)
    } else {
        QuickAction("فایلینگ", onNavigateFiling, icon = DfIcons.Folder)
    }
    return listOf(
        QuickAction("استخراج جدید", onNavigateExtract, icon = DfIcons.Sparkles),
        second,
        QuickAction("فایل شخصی جدید", onNavigateProperties, icon = DfIcons.Building),
        QuickAction("مخاطب جدید", onNavigateContacts, icon = DfIcons.UserPlus),
    )
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800, name = "Home 360×800")
@Preview(showBackground = true, widthDp = 390, heightDp = 844, name = "Home 390×844")
@Preview(showBackground = true, widthDp = 412, heightDp = 915, name = "Home 412×915")
@Composable
private fun HomeScreenPreview() {
    DivarFilingTheme {
        HomeScreenContentPreview()
    }
}

@Composable
internal fun HomeScreenContentPreview() {
    DfPullRefresh(
        isRefreshing = false,
        onRefresh = {},
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
    ) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = AppSpacing.xxs,
            bottom = AppSpacing.xxl,
        ),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.md),
    ) {
        item {
            HomeHeader(
                userName = "حسین",
                agencyName = "آژانس نمونه",
                notificationCount = 9,
                onNotificationsClick = {},
                onMenuClick = {},
            )
        }
        item {
            StatsSection(
                stats = DashboardStats(
                    todayTasksDone = 12,
                    todayTasksRemaining = 8,
                    todayTasksTotal = 20,
                    dailyProgressPercent = 65,
                    tasksDoneDelta = 3,
                    activeReminders = 4,
                    contacts = 48,
                    overdueFollowups = 2,
                ),
                isLoading = false,
            )
        }
        item {
            Column(
                modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            ) {
                DfSectionTitle(title = "دسترسی سریع")
                QuickActionsRow(
                    actions = buildQuickActions(
                        hasAgency = true,
                        onNavigateExtract = {},
                        onNavigateFiling = {},
                        onNavigateTeam = {},
                        onNavigateProperties = {},
                        onNavigateContacts = {},
                    ),
                )
            }
        }
        item {
            HomePrioritySection(
                stats = DashboardStats(
                    todayTasksDone = 12,
                    todayTasksRemaining = 8,
                    overdueFollowups = 2,
                ),
                tasks = emptyList(),
                notifications = emptyList(),
                recentFilesCount = 2,
                onToday = {},
                onNotifications = {},
                onFiling = {},
                onContacts = {},
                onNotificationDeepLink = {},
            )
        }
        item {
            HomeDashboardCard(
                title = "کارهای امروز",
                icon = DfIcons.ListTodo,
                expanded = true,
                onToggle = {},
                footerLabel = "مشاهده همه کارها (8)",
                onFooterClick = {},
            ) {
                TodayTasksSectionContent(
                    tasks = listOf(
                        HomeTaskItem(
                            id = "1",
                            time = "09:00",
                            title = "پیگیری مشتریان جدید",
                            subtitle = "خریدار — منطقه ونک",
                            type = HomeTaskType.Call,
                        ),
                    ),
                    onViewAll = {},
                )
            }
        }
        item {
            RecentListingsSection(
                files = listOf(
                    RecentFileItem("1", "تهران", "جردن", "فروش", 528, "1404/03/20"),
                    RecentFileItem("2", "تهران", "ونک", "اجاره", 120, "1405/03/28"),
                ),
                isLoading = false,
                onFileClick = {},
            )
        }
        item {
            HomePerformanceChartSection(
                stats = DashboardStats(
                    todayTasksDone = 12,
                    todayTasksRemaining = 8,
                    todayTasksTotal = 20,
                    dailyProgressPercent = 65,
                    overdueFollowups = 2,
                    contacts = 48,
                    properties = 19,
                    deals = 7,
                    activeReminders = 4,
                ),
            )
        }
    }
    }
}
