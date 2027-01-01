package ir.divarfiling.mobile.feature.notifications

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.foundation.layout.consumeWindowInsets
import android.content.Intent
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.DivarFilingTheme
import ir.divarfiling.mobile.core.design.components.DfEmptyState
import ir.divarfiling.mobile.core.design.components.DfEmptyVariant
import ir.divarfiling.mobile.core.design.components.DfHubPageHeader
import ir.divarfiling.mobile.core.design.components.DfNotificationItem
import ir.divarfiling.mobile.core.design.components.DfNotificationListSkeleton
import ir.divarfiling.mobile.core.design.components.DfNotificationSection
import ir.divarfiling.mobile.core.design.components.DfNotificationSectionKind
import ir.divarfiling.mobile.core.design.components.DfNotificationToolbar
import ir.divarfiling.mobile.core.design.components.DfNotificationUnreadBadge
import ir.divarfiling.mobile.core.design.components.DfNotificationVisual
import ir.divarfiling.mobile.core.design.components.DfPullRefresh
import ir.divarfiling.mobile.core.design.components.DfScreenContainerColor
import ir.divarfiling.mobile.core.design.components.DfSecondaryButton
import ir.divarfiling.mobile.core.design.components.DfStatusBanner
import ir.divarfiling.mobile.core.design.components.DfStatusTone
import ir.divarfiling.mobile.core.update.UpdateDistribution
import ir.divarfiling.mobile.feature.home.HomeNotificationType
import ir.divarfiling.mobile.feature.update.AppUpdateInlineBanner
import ir.divarfiling.mobile.feature.update.AppUpdateViewModel
import ir.divarfiling.mobile.navigation.DeepLinkParser
import ir.divarfiling.mobile.navigation.DeepLinkTarget

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(
    onBack: () -> Unit,
    onDeepLink: (DeepLinkTarget) -> Unit,
    viewModel: NotificationsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var notificationFilter by rememberSaveable { mutableStateOf("all") }
    val context = LocalContext.current
    val activity = context as ComponentActivity
    val updateViewModel: AppUpdateViewModel = hiltViewModel(activity)
    val updateState by updateViewModel.uiState.collectAsStateWithLifecycle()
    val usesInAppApkUpdate = UpdateDistribution.usesInAppApkUpdate

    Scaffold(
        containerColor = DfScreenContainerColor,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { padding ->
        DfPullRefresh(
            isRefreshing = state.isRefreshing,
            onRefresh = viewModel::refresh,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding).consumeWindowInsets(padding)
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                NotificationsPageHeader(
                    unreadCount = state.unreadCount,
                    onBack = onBack,
                )

                if (usesInAppApkUpdate && !updateState.visible && updateState.updateRequired) {
                    AppUpdateInlineBanner(
                        state = updateState,
                        onPrimaryClick = updateViewModel::showUpdate,
                        onOpenStore = { url -> context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) },
                        modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal, vertical = AppSpacing.xs),
                    )
                }
                when {
                    state.isLoading && state.items.isEmpty() -> {
                        DfNotificationListSkeleton(
                            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                        )
                    }
                    state.error != null && state.items.isEmpty() -> {
                        Column(
                            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                        ) {
                            DfStatusBanner(
                                message = state.error!!,
                                tone = DfStatusTone.Error,
                            )
                            DfEmptyState(
                                title = "بارگذاری ناموفق",
                                subtitle = "اتصال را بررسی کنید و دوباره تلاش کنید.",
                                variant = DfEmptyVariant.Error,
                                actionLabel = "تلاش مجدد",
                                onAction = viewModel::refresh,
                            )
                        }
                    }
                    state.items.isEmpty() -> {
                        DfEmptyState(
                            title = "فعلاً اعلانی ندارید",
                            subtitle = "یادآورها، فایل‌ها و پیگیری‌ها همین‌جا می‌آیند.",
                            variant = DfEmptyVariant.Empty,
                            icon = DfIcons.Bell,
                            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                        )
                    }
                    else -> {
                        val actionItems = state.items.filter { it.needsAction }
                        val unreadItems = state.items.filter { !it.isRead && !it.needsAction }
                        // Action-required items own their group even when already read.
                        val olderItems = state.items.filter { it.isRead && !it.needsAction }

                        LazyColumn(
                            contentPadding = PaddingValues(
                                start = AppSpacing.screenHorizontal,
                                end = AppSpacing.screenHorizontal,
                                top = AppSpacing.xs,
                                bottom = AppSpacing.xxl,
                            ),
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                        ) {
                            if (state.error != null) {
                                item {
                                    DfStatusBanner(
                                        message = state.error!!,
                                        tone = DfStatusTone.Error,
                                    )
                                }
                            }
                            if (state.unreadCount > 0 || state.isMarkingAllRead) {
                                item {
                                    DfNotificationToolbar(
                                        unreadCount = state.unreadCount,
                                        isMarkingAllRead = state.isMarkingAllRead,
                                        onMarkAllRead = viewModel::markAllRead,
                                    )
                                }
                            }
                            item(key = "notification-filter") {
                                Surface(shape = AppShapes.CardSmall, color = DfThemeColors.surface(),
                                    border = BorderStroke(1.dp, DfThemeColors.outlineSubtle())) {
                                Column(Modifier.fillMaxWidth().padding(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("فیلتر اعلان‌ها", style = AppTypography.labelLarge,
                                    color = DfThemeColors.textPrimary(),
                                    modifier = Modifier.padding(horizontal = 4.dp))
                                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf(Triple("all", "همه", state.items.size), Triple("action", "نیاز به اقدام", actionItems.size),
                                        Triple("unread", "خوانده‌نشده", state.items.count { !it.isRead }), Triple("older", "خوانده‌شده", state.items.count { it.isRead })).forEach { (id,label,count) ->
                                        val active = notificationFilter == id
                                        Surface(onClick = { notificationFilter = id }, modifier = Modifier.heightIn(min = 40.dp).semantics { selected = active },
                                            shape = AppShapes.CardSmall, color = if(active) DfThemeColors.primaryContainer() else DfThemeColors.surfaceVariant().copy(alpha = 0.4f),
                                            border = if (active) BorderStroke(1.dp, DfThemeColors.primary().copy(alpha = 0.2f)) else null) {
                                            Row(Modifier.padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Text(label, style = AppTypography.labelSmall, color = if (active) DfThemeColors.onPrimaryContainer() else DfThemeColors.textPrimary())
                                                Text(DateUtils.toPersianDigits(count.toString()), style = AppTypography.labelSmall, color = if (active) DfThemeColors.onPrimaryContainer() else DfThemeColors.textSecondary())
                                            }
                                        }
                                    }
                                }
                                }
                                }
                            }
                            notificationGroup(
                                title = "نیاز به اقدام",
                                kind = DfNotificationSectionKind.Action,
                                groupItems = when(notificationFilter) { "unread" -> actionItems.filter { !it.isRead }; "older" -> actionItems.filter { it.isRead }; else -> actionItems },
                                viewModel = viewModel,
                                onDeepLink = onDeepLink,
                            )
                            if(notificationFilter == "all" || notificationFilter == "unread") notificationGroup(
                                title = "جدید و خوانده‌نشده",
                                kind = DfNotificationSectionKind.Unread,
                                groupItems = unreadItems,
                                viewModel = viewModel,
                                onDeepLink = onDeepLink,
                            )
                            if(notificationFilter == "all" || notificationFilter == "older") notificationGroup(
                                title = "خوانده‌شده",
                                kind = DfNotificationSectionKind.Older,
                                groupItems = olderItems,
                                viewModel = viewModel,
                                onDeepLink = onDeepLink,
                            )
                            val currentCount = when(notificationFilter) { "action" -> actionItems.size; "unread" -> state.items.count { !it.isRead }; "older" -> state.items.count { it.isRead }; else -> state.items.size }
                            if(currentCount == 0) item(key = "notification-filter-empty") {
                                Text(if(state.hasMore) "در اعلان‌های دریافت‌شده موردی نیست؛ موارد بیشتر را بارگذاری کنید." else "اعلانی در این بخش نیست.", style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary())
                            }
                            if (state.hasMore) {
                                item {
                                    DfSecondaryButton(
                                        text = if (state.isLoadingMore) "در حال بارگذاری…" else "بیشتر",
                                        onClick = viewModel::loadMore,
                                        enabled = !state.isLoadingMore && !state.isRefreshing && !state.isLoading,
                                        loading = state.isLoadingMore,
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
private fun NotificationsPageHeader(
    unreadCount: Int,
    onBack: () -> Unit,
) {
    DfHubPageHeader(
        title = "اعلان‌ها",
        subtitle = if (unreadCount > 0) "${DateUtils.toPersianDigits(unreadCount.toString())} اعلان خوانده‌نشده" else "همه اعلان‌ها خوانده شده‌اند",
        framed = false,
        showTitleIcon = false,
        showSectionLabel = false,
        onBack = onBack,
        toolbarContent = {
            // Unread count is shown in the subtitle.
        },
    )
}

private fun LazyListScope.notificationGroup(
    title: String,
    kind: DfNotificationSectionKind,
    groupItems: List<NotificationListItem>,
    viewModel: NotificationsViewModel,
    onDeepLink: (DeepLinkTarget) -> Unit,
) {
    if (groupItems.isEmpty()) return
    item(key = "section-$title") {
        DfNotificationSection(
            title = title,
            count = groupItems.size,
            kind = kind,
            modifier = Modifier.padding(top = if (kind == DfNotificationSectionKind.Action) 4.dp else 8.dp),
        )
    }
    items(groupItems, key = { "$title-${it.id}" }) { item ->
        NotificationListRow(
            item = item,
            kind = kind,
            onClick = {
                val deepLink = viewModel.markReadAndReturnDeepLink(item.id)
                deepLink?.let { link ->
                    DeepLinkParser.parse(Uri.parse(link))?.let(onDeepLink)
                }
            },
        )
    }
}

@Composable
private fun NotificationListRow(
    item: NotificationListItem,
    kind: DfNotificationSectionKind,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    DfNotificationItem(
        title = item.title,
        body = item.body,
        timeAgo = item.timeAgo,
        visual = notificationVisualFor(item.type, item.rawType, unread = !item.isRead),
        isRead = item.isRead,
        isAnnouncement = item.type == HomeNotificationType.Announcement || item.rawType?.lowercase() in setOf("announcement", "app_update", "product_update"),
        kind = kind,
        onClick = onClick,
        modifier = modifier,
    )
}

@Composable
@ReadOnlyComposable
private fun notificationVisualFor(
    type: HomeNotificationType,
    rawType: String?,
    unread: Boolean,
): DfNotificationVisual {
    val dark = DfThemeColors.isDark()
    val key = rawType?.lowercase().orEmpty()
    val teal = if (dark) Color(0xFF2DD4BF) else Color(0xFF0D9488)
    val tealContainer = if (dark) Color(0xFF134E4A) else Color(0xFFCCFBF1)
    val indigo = if (dark) Color(0xFF818CF8) else Color(0xFF4F46E5)
    val indigoContainer = if (dark) Color(0xFF312E81) else Color(0xFFEEF2FF)

    val resolvedType = when (key) {
        "support_reply" -> HomeNotificationType.Support
        "welcome", "announcement", "app_update", "product_update" -> HomeNotificationType.Announcement
        else -> type
    }

    val icon = when {
        key == "reminder_visit" -> DfIcons.Calendar
        key == "reminder_call" || resolvedType == HomeNotificationType.FollowUp -> DfIcons.Phone
        resolvedType == HomeNotificationType.ExtractSuccess -> DfIcons.Download
        resolvedType == HomeNotificationType.NewMatch -> DfIcons.Star
        resolvedType == HomeNotificationType.PriceDrop -> DfIcons.TrendingDown
        resolvedType == HomeNotificationType.License -> DfIcons.TriangleAlert
        resolvedType == HomeNotificationType.Support -> DfIcons.MessageCircle
        else -> DfIcons.Bell
    }

    return when (resolvedType) {
        HomeNotificationType.FollowUp -> DfNotificationVisual(
            icon = icon,
            accent = DfThemeColors.warning(),
            container = DfThemeColors.warningContainer(),
        )
        HomeNotificationType.NewMatch -> DfNotificationVisual(
            icon = icon,
            accent = DfThemeColors.success(),
            container = DfThemeColors.successContainer(),
        )
        HomeNotificationType.ExtractSuccess -> DfNotificationVisual(
            icon = icon,
            accent = DfThemeColors.textSecondary(),
            container = indigoContainer,
        )
        HomeNotificationType.License -> DfNotificationVisual(
            icon = icon,
            accent = if (unread) DfThemeColors.error() else DfThemeColors.warning(),
            container = if (unread) DfThemeColors.errorContainer() else DfThemeColors.warningContainer(),
        )
        HomeNotificationType.PriceDrop -> DfNotificationVisual(
            icon = icon,
            accent = DfThemeColors.warning(),
            container = DfThemeColors.warningContainer(),
        )
        HomeNotificationType.Support -> DfNotificationVisual(
            icon = icon,
            accent = DfThemeColors.textSecondary(),
            container = tealContainer,
        )
        HomeNotificationType.Announcement -> DfNotificationVisual(
            icon = icon,
            accent = DfThemeColors.primary(),
            container = DfThemeColors.primaryContainer(),
        )
        HomeNotificationType.General -> DfNotificationVisual(
            icon = icon,
            accent = DfThemeColors.textSecondary(),
            container = DfThemeColors.surfaceVariant(),
        )
    }
}

@Preview(showBackground = true, widthDp = 320, name = "Notifications 320")
@Preview(showBackground = true, widthDp = 360, name = "Notifications 360")
@Preview(showBackground = true, widthDp = 390, name = "Notifications 390")
@Preview(showBackground = true, widthDp = 430, name = "Notifications 430")
@Composable
private fun NotificationsContentPreview() {
    DivarFilingTheme {
        Column {
            NotificationsPageHeader(unreadCount = 15, onBack = {})
            Column(
                modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                DfNotificationToolbar(unreadCount = 8, isMarkingAllRead = false, onMarkAllRead = {})
                DfNotificationSection("نیاز به اقدام", 2, DfNotificationSectionKind.Action)
                NotificationListRow(
                    item = NotificationListItem(
                        id = 1,
                        title = "چند تا پیگیری مونده",
                        body = "۱ مشتری منتظر پیگیریه.",
                        timeAgo = "۲ ساعت پیش",
                        type = HomeNotificationType.FollowUp,
                        rawType = "overdue_followup",
                        isRead = false,
                        deepLink = null,
                    ),
                    kind = DfNotificationSectionKind.Action,
                    onClick = {},
                )
                DfNotificationSection("جدید و خوانده‌نشده", 1, DfNotificationSectionKind.Unread)
                NotificationListRow(
                    item = NotificationListItem(
                        id = 2,
                        title = "استخراج تمام شد",
                        body = "پوشه جردن آماده مشاهده است.",
                        timeAgo = "۴۵ دقیقه پیش",
                        type = HomeNotificationType.ExtractSuccess,
                        rawType = "extract_complete",
                        isRead = false,
                        deepLink = null,
                    ),
                    kind = DfNotificationSectionKind.Unread,
                    onClick = {},
                )
            }
        }
    }
}
