package ir.divarfiling.mobile.feature.home

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfModalBottomSheet
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold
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
    onNavigateRadar: () -> Unit = {},
    onNavigateSettings: () -> Unit = {},
    onNavigatePostCallSetup: () -> Unit = {},
    onNavigateTools: () -> Unit = {},
    onNavigateMore: () -> Unit = {},
    onNavigateTeam: () -> Unit = {},
    onNavigateWebsiteBuilder: () -> Unit = {},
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
    var todayExpanded by rememberSaveable { mutableStateOf(false) }
    var notificationsExpanded by rememberSaveable { mutableStateOf(false) }
    var statsOpen by rememberSaveable { mutableStateOf(false) }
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
                bottom = AppSpacing.lg,
            ),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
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
                    onContactsClick = onNavigateContacts,
                    onTodayClick = onNavigateToday,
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
                            { updateViewModel.showUpdate() }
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

            item(key = "today-summary") {
                HomeTodaySummary(
                    stats = state.stats,
                    isLoading = state.isLoading,
                    onClick = onNavigateToday,
                )
            }
            if (!state.isLoading && state.error == null) item(key = "priority") {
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
                    excludeToday = true,
                    hideEmpty = true,
                )
            }
            if(state.todayTasks.isNotEmpty()) item(key = "today-preview") {
                HomeDashboardCard(title = "برنامه امروز", icon = DfIcons.Clock, expanded = todayExpanded,
                    onToggle = { todayExpanded = !todayExpanded },
                    footerLabel = "همه کارها (${DateUtils.toPersianDigits(state.stats.todayTasksTotal.coerceAtLeast(state.todayTasks.size).toString())})",
                    onFooterClick = onNavigateToday) {
                    TodayTasksSectionContent(tasks = state.todayTasks.take(3), onViewAll = onNavigateToday)
                }
            }
            item(key = "quick-work") {
                Column(Modifier.padding(horizontal = AppSpacing.screenHorizontal), verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                    DfSectionTitle(title = "دسترسی سریع")
                    QuickActionsRow(actions = buildQuickActions(hasAgency = !state.agencyName.isNullOrBlank(),
                        onNavigateExtract = onNavigateExtract, onNavigateFiling = onNavigateFiling, onNavigateTeam = onNavigateTeam,
                        onNavigateProperties = onNavigateProperties, onNavigateContacts = onNavigateContacts))
                    Surface(
                        onClick = onNavigateRadar,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp),
                        shape = AppShapes.CardSmall,
                        color = DfThemeColors.primary().copy(alpha = 0.065f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, DfThemeColors.primary().copy(alpha = 0.22f)),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = AppSpacing.sm, vertical = AppSpacing.xs),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                        ) {
                            Surface(shape = AppShapes.CardSmall, color = DfThemeColors.primary().copy(alpha = 0.12f)) {
                                androidx.compose.foundation.layout.Box(
                                    modifier = Modifier.size(34.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(DfIcons.LocateFixed, contentDescription = null,
                                        tint = DfThemeColors.primary(), modifier = Modifier.size(20.dp))
                                }
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("رادار هوشمند", style = AppTypography.labelLarge,
                                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                                    color = DfThemeColors.textPrimary())
                                Text("تطبیق هوشمند فایل و مشتری", style = AppTypography.labelSmall,
                                    color = DfThemeColors.textSecondary())
                            }
                            Icon(DfIcons.ChevronLeft, contentDescription = null, tint = DfThemeColors.textSecondary(), modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
            item(key = "recent-files") {
                RecentListingsSection(files = state.recentFiles, isLoading = state.isLoading && state.recentFiles.isEmpty(),
                    onFileClick = onDatasetClick, onViewAll = onNavigateFiling)
            }
            if(state.notifications.isNotEmpty()) item(key = "notifications") {
                HomeDashboardCard(title = "اعلان‌ها", icon = DfIcons.Bell, expanded = notificationsExpanded,
                    onToggle = { notificationsExpanded = !notificationsExpanded },
                    footerLabel = "همه اعلان‌ها (${DateUtils.toPersianDigits(state.notificationBadgeCount.coerceAtLeast(state.notifications.size).toString())})",
                    onFooterClick = onNavigateNotifications) {
                    NotificationsSectionContent(notifications = state.notifications, onNotificationClick = { item ->
                        val target = item.deepLink?.let { runCatching { DeepLinkParser.parse(Uri.parse(it)) }.getOrNull() }
                        if(target != null) onNotificationDeepLink(target) else onNavigateNotifications()
                    })
                }
            }
            item(key = "dashboard-stats") {
                HomeWorkRow("آمار و عملکرد", "شاخص‌ها و نمودار فعالیت", DfIcons.BarChart, { statsOpen = true })
            }
            item(key = "website-builder-entry") {
                HomeWebsiteBuilderCard(onClick = onNavigateWebsiteBuilder)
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



        }
    }
    if(statsOpen) {
        DfModalBottomSheet(onDismissRequest = { statsOpen = false }) {
            DfSheetScaffold(title = "آمار و عملکرد", onClose = { statsOpen = false }, compactContent = true, bodyHeightFraction = .72f) {
                HomeCompactStats(stats = state.stats)
                if(state.error != null) DfErrorBanner(message = state.error.orEmpty(), onRetry = viewModel::refresh)
            }
        }
    }
}

@Composable
private fun HomeTodaySummary(
    stats: DashboardStats,
    isLoading: Boolean,
    onClick: () -> Unit,
) {
    val done = stats.todayTasksDone.coerceAtLeast(0)
    val remaining = stats.todayTasksRemaining.coerceAtLeast(0)
    val total = stats.todayTasksTotal.coerceAtLeast(done + remaining)
    val overdue = maxOf(stats.overdueFollowups, stats.overdueCount).coerceAtLeast(0)
    val percent = if (total > 0) (done * 100 / total).coerceIn(0, 100) else 0
    val digits: (Int) -> String = { DateUtils.toPersianDigits(it.toString()) }
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(horizontal = AppSpacing.screenHorizontal),
        shape = AppShapes.CardSmall,
        color = DfThemeColors.surface(),
        border = androidx.compose.foundation.BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
    ) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(DfIcons.ListTodo, null, tint = DfThemeColors.textSecondary(), modifier = Modifier.size(20.dp))
                Text("برنامه کاری امروز", style = AppTypography.labelLarge, fontWeight = FontWeight.SemiBold,
                    color = DfThemeColors.textPrimary(), modifier = Modifier.weight(1f))
                Text(if (isLoading) "—" else "${digits(percent)}٪", style = AppTypography.labelSmall,
                    color = DfThemeColors.textSecondary())
                Icon(DfIcons.ChevronLeft, null, tint = DfThemeColors.textSecondary(), modifier = Modifier.size(16.dp))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                HomeTodayMetric("کل برنامه", if (isLoading) "—" else digits(total), DfThemeColors.textPrimary(), Modifier.weight(1f))
                HomeTodayMetric("انجام‌شده", if (isLoading) "—" else digits(done), DfThemeColors.textPrimary(), Modifier.weight(1f))
                HomeTodayMetric("معوق", if (isLoading) "—" else digits(overdue),
                    if (overdue > 0 && !isLoading) DfThemeColors.warning() else DfThemeColors.textSecondary(), Modifier.weight(1f))
            }
            if (!isLoading && total > 0) {
                androidx.compose.material3.LinearProgressIndicator(
                    progress = { percent / 100f },
                    modifier = Modifier.fillMaxWidth().height(3.dp),
                    color = DfThemeColors.textSecondary(),
                    trackColor = DfThemeColors.surfaceVariant(),
                )
            }
        }
    }
}

@Composable
private fun HomeTodayMetric(label: String, value: String, tint: androidx.compose.ui.graphics.Color, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(value, style = AppTypography.sectionTitle, fontWeight = FontWeight.SemiBold, color = tint)
        Text(label, style = AppTypography.meta, color = DfThemeColors.textSecondary())
    }
}

@Composable
private fun HomeCompactStats(stats: DashboardStats) {
    val done = stats.todayTasksDone.coerceAtLeast(0)
    val remaining = stats.todayTasksRemaining.coerceAtLeast(0)
    val total = stats.todayTasksTotal.coerceAtLeast(done + remaining)
    val overdue = maxOf(stats.overdueFollowups, stats.overdueCount)
    val progress = if (total > 0) (done.toFloat() / total).coerceIn(0f, 1f) else 0f
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = AppSpacing.screenHorizontal),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = AppShapes.CardSmall,
            color = DfThemeColors.surface(),
            border = androidx.compose.foundation.BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
        ) {
            Column(Modifier.padding(AppSpacing.sm), verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                    Icon(DfIcons.ListTodo, null, tint = DfThemeColors.primary(), modifier = Modifier.size(22.dp))
                    Text("کارهای امروز", style = AppTypography.labelLarge, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    Text("${DateUtils.toPersianDigits((progress * 100).toInt().toString())}٪", style = AppTypography.sectionTitle, color = DfThemeColors.primary(), fontWeight = FontWeight.Bold)
                }
                androidx.compose.material3.LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth(),
                    color = DfThemeColors.primary(),
                    trackColor = DfThemeColors.surfaceVariant(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                    Text("${DateUtils.toPersianDigits(done.toString())} انجام‌شده", style = AppTypography.meta, color = DfThemeColors.success())
                    Text("${DateUtils.toPersianDigits(remaining.toString())} باقی‌مانده", style = AppTypography.meta, color = DfThemeColors.textSecondary())
                    if (overdue > 0) Text("${DateUtils.toPersianDigits(overdue.toString())} معوق", style = AppTypography.meta, color = DfThemeColors.warning())
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
            HomeCompactMetric("یادآورها", stats.activeReminders, DfIcons.Bell, Modifier.weight(1f))
            HomeCompactMetric("مخاطبین", stats.contacts, DfIcons.Users, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
            HomeCompactMetric("املاک", stats.properties, DfIcons.Building, Modifier.weight(1f))
            HomeCompactMetric("معاملات", stats.deals, DfIcons.Handshake, Modifier.weight(1f))
        }
    }
}

@Composable
private fun HomeCompactMetric(
    title: String,
    value: Int,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = AppShapes.CardSmall,
        color = DfThemeColors.surface(),
        border = androidx.compose.foundation.BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = AppSpacing.sm, vertical = AppSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        ) {
            Icon(icon, null, tint = DfThemeColors.primary(), modifier = Modifier.size(19.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = AppTypography.meta, color = DfThemeColors.textSecondary(), maxLines = 1)
                Text(DateUtils.toPersianDigits(value.coerceAtLeast(0).toString()), style = AppTypography.sectionTitle, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun HomeWebsiteBuilderCard(onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = AppSpacing.screenHorizontal)
            .heightIn(min = 68.dp),
        shape = AppShapes.CardSmall,
        color = DfThemeColors.surface(),
        border = androidx.compose.foundation.BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
        shadowElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.sm, vertical = AppSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            Icon(
                imageVector = DfIcons.LayoutGrid,
                contentDescription = null,
                tint = DfThemeColors.primary(),
                modifier = Modifier.size(24.dp),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.xxs),
            ) {
                Text(
                    text = "سایت‌ساز املاک",
                    style = AppTypography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = DfThemeColors.textPrimary(),
                    maxLines = 2,
                )
                Text(
                    text = "ساخت و مدیریت وب‌سایت اختصاصی",
                    style = AppTypography.meta,
                    color = DfThemeColors.textSecondary(),
                    maxLines = 2,
                )
            }
            Icon(
                imageVector = DfIcons.ChevronLeft,
                contentDescription = null,
                tint = DfThemeColors.textSecondary(),
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 320, fontScale = 1.4f, name = "Website builder narrow")
@Preview(showBackground = true, widthDp = 390, name = "Website builder light")
@Preview(showBackground = true, widthDp = 390, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES, name = "Website builder dark")
@Composable
private fun HomeWebsiteBuilderCardPreview() {
    DivarFilingTheme {
        HomeWebsiteBuilderCard(onClick = {})
    }
}

@Composable
private fun HomeWorkRow(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit, accent: androidx.compose.ui.graphics.Color = DfThemeColors.primary()) {
    Surface(onClick = onClick, modifier = Modifier.fillMaxWidth().padding(horizontal = AppSpacing.screenHorizontal),
        shape = AppShapes.CardSmall, color = DfThemeColors.surface(), border = androidx.compose.foundation.BorderStroke(1.dp, DfThemeColors.outlineSubtle()), shadowElevation = 0.dp) {
        Row(Modifier.fillMaxWidth().heightIn(min = 58.dp).padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(icon, null, tint = accent, modifier = Modifier.size(22.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = AppTypography.labelLarge, fontWeight = FontWeight.Bold)
                Text(subtitle, style = AppTypography.meta, color = accent)
            }
            Icon(DfIcons.ChevronLeft, null, tint = DfThemeColors.textSecondary(), modifier = Modifier.size(18.dp))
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
        QuickAction("فایلینگ", onNavigateFiling, icon = DfIcons.Folder, tint = androidx.compose.ui.graphics.Color(0xFFE0A52C))
    }
    return listOf(
        QuickAction("استخراج جدید", onNavigateExtract, icon = DfIcons.Sparkles),
        second,
        QuickAction("ملک جدید", onNavigateProperties, icon = DfIcons.Building),
        QuickAction("مخاطب جدید", onNavigateContacts, icon = DfIcons.UserPlus),
    )
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800, name = "Home 360×800")
@Preview(showBackground = true, widthDp = 390, heightDp = 844, name = "Home 390×844")
@Preview(showBackground = true, widthDp = 412, heightDp = 915, name = "Home 412×915")
@Preview(showBackground = true, widthDp = 320, heightDp = 900, fontScale = 1.5f, name = "Home compact large text")
@Preview(showBackground = true, widthDp = 390, heightDp = 844, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES, name = "Home dark")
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
            bottom = AppSpacing.lg,
        ),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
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
            HomeTodaySummary(stats = DashboardStats(todayTasksRemaining = 8, overdueCount = 2, todayTasksTotal = 12, todayTasksDone = 4), isLoading = false, onClick = {})
        }
        item {
            HomeDashboardCard(
                title = "برنامه امروز",
                icon = DfIcons.Clock,
                expanded = false,
                onToggle = {},
                footerLabel = "همه کارها (۲۰)",
                onFooterClick = {},
            ) {
                TodayTasksSectionContent(tasks = emptyList(), onViewAll = {})
            }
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
        item { HomeWebsiteBuilderCard(onClick = {}) }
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
                excludeToday = true,
                hideEmpty = true,
            )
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
