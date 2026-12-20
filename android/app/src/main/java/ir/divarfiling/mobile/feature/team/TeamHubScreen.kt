package ir.divarfiling.mobile.feature.team

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Spacer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import ir.divarfiling.mobile.core.design.components.showDfMessage
import ir.divarfiling.mobile.core.design.components.DfSoftChip
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import ir.divarfiling.mobile.core.design.components.DfMaterialTextButton as TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfBadge
import ir.divarfiling.mobile.core.design.components.DfCard
import ir.divarfiling.mobile.core.design.components.DfCardListSkeleton
import ir.divarfiling.mobile.core.design.components.DfEmptyState
import ir.divarfiling.mobile.core.design.components.DfEmptyVariant
import ir.divarfiling.mobile.core.design.components.DfPullRefresh
import ir.divarfiling.mobile.core.design.components.DfScreenContainerColor
import ir.divarfiling.mobile.core.design.components.DfSecondaryButton
import ir.divarfiling.mobile.core.network.AgencyAttentionDto
import ir.divarfiling.mobile.core.network.TeamPanelNotificationDto

/**
 * Every attention row must resolve to an actionable destination.
 * The API may emit different kinds for idle members; previously these fell
 * through to null, leaving a clickable card that silently did nothing.
 * The payload does not include a member ID, so navigate to the team performance
 * list (or members for non-managers), never guess a specific advisor's identity.
 */
internal fun agencyAttentionDestination(kind: String, title: String): String {
    val normalized = kind.trim().lowercase()
    val description = title.trim().lowercase()
    return when {
        normalized == "pending_invites" -> "members"
        normalized == "members_without_seat" -> "seats"
        normalized == "inbox_leads" -> "inbox"
        normalized.contains("inactive") ||
            normalized.contains("idle") ||
            normalized.contains("without_activity") ||
            normalized.contains("no_activity") ||
            normalized.contains("low_activity") ||
            description.contains("بدون فعالیت") ||
            description.contains("عدم فعالیت") ||
            description.contains("غیرفعال") ||
            description.contains("inactive") ||
            description.contains("idle") ||
            normalized.contains("member_activity") ||
            normalized.contains("member_inactivity") -> "performance"
        // Unknown API kinds remain actionable instead of a silent no-op.
        else -> "members"
    }
}

private fun agencyAttentionAction(
    item: AgencyAttentionDto,
    perms: ir.divarfiling.mobile.core.network.TeamPermissionsDto,
    onOpenMembers: () -> Unit,
    onOpenSeats: () -> Unit,
    onOpenInbox: () -> Unit,
    onOpenPerformance: () -> Unit,
): () -> Unit = when (agencyAttentionDestination(item.kind, item.title)) {
    "seats" -> if (perms.canManageSeats) onOpenSeats else onOpenMembers
    "inbox" -> if (perms.canOperateInbox) onOpenInbox else onOpenMembers
    "performance" -> onOpenPerformance
    else -> onOpenMembers
}

private data class AgencyHubDestination(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val metric: String? = null,
    val highlighted: Boolean = false,
    val onClick: (() -> Unit)?,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeamHubScreen(
    onBack: () -> Unit,
    onOpenMessages: () -> Unit,
    onOpenMembers: () -> Unit,
    onOpenAnnouncements: () -> Unit,
    onOpenInbox: () -> Unit,
    onOpenPerformance: () -> Unit = {},
    onOpenSeats: () -> Unit = {},
    onOpenAdvanced: () -> Unit = {},
    onOpenActivity: () -> Unit = {},
    onOpenAgencyContracts: () -> Unit = {},
    onOpenAgencySpace: () -> Unit = {},
    onNavigateWebBridge: (String) -> Unit = {},
    viewModel: TeamHubViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val home = state.home
    val pad = teamHorizontalPadding()

    LaunchedEffect(state.successMessage, state.error) {
        state.successMessage?.let { snackbar.showDfMessage(it); viewModel.clearMessage() }
        state.error?.let { snackbar.showDfMessage(it); viewModel.clearMessage() }
    }

    LaunchedEffect(state.webBridgeUrl) {
        state.webBridgeUrl?.let {
            onNavigateWebBridge(it)
            viewModel.consumeWebBridge()
        }
    }

    LifecycleResumeEffect(Unit) {
        viewModel.refresh()
        onPauseOrDispose { }
    }

    Scaffold(contentWindowInsets = WindowInsets(0, 0, 0, 0), 
        containerColor = DfScreenContainerColor,
        snackbarHost = { TeamAgencySnackbarHost(snackbar) },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding).consumeWindowInsets(padding),
        ) {
            DfPullRefresh(
                isRefreshing = state.isRefreshing,
                onRefresh = { viewModel.refresh() },
                modifier = Modifier
                    .fillMaxSize(),
            ) {
                when {
                    state.isLoading -> {
                        Column(modifier = Modifier.fillMaxSize()) {
                            TeamAgencyScreenHeader(
                                title = "آژانس",
                                subtitle = "میزکار آژانس",
                                icon = DfIcons.Users,
                                accent = AgencyHeaderAccent.Dashboard,
                                onBack = onBack,
                            )
                            DfCardListSkeleton(modifier = Modifier.padding(horizontal = pad))
                        }
                    }
                    home?.hasAgency != true -> {
                        LazyColumn(
                            contentPadding = teamListContentPadding(),
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                        ) {
                            item {
                                TeamAgencyScreenHeader(
                                    title = "آژانس",
                                    subtitle = "هنوز به آژانسی وصل نیستید",
                                    icon = DfIcons.Users,
                                    accent = AgencyHeaderAccent.Dashboard,
                                    onBack = onBack,
                                )
                            }
                            item {
                                DfEmptyState(
                                    title = "آژانسی پیدا نشد",
                                    subtitle = "برای پیام داخلی، اعضا و اعلامیه‌ها باید عضو یک آژانس باشید.",
                                    variant = DfEmptyVariant.Empty,
                                    actionLabel = "باز کردن میزکار تیم",
                                    onAction = { viewModel.openTeamWorkspaceBridge() },
                                    modifier = Modifier.padding(horizontal = pad),
                                )
                            }
                        }
                    }
                    else -> {
                        val agency = home.agency
                        val membership = home.membership
                        val perms = home.permissions
                        val unread = home.unread
                        val kpis = home.kpis
                        val seats = home.seats
                        LazyColumn(
                            contentPadding = teamListContentPadding(),
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                        ) {
                            item {
                                AgencyHubHeader(
                                    agencyName = agency?.name ?: "میزکار آژانس",
                                    logoUrl = agency?.logoUrl,
                                    roleLabel = membership?.roleLabel.orEmpty(),
                                    unreadTotal = unread.messages + unread.announcements + unread.notifications,
                                    onBack = onBack,
                                )
                            }
                            if (home.capabilities.canAccessAgencySpace || home.capabilities.agencySpaceEnabled || perms.canManageAgency) {
                                item {
                                    val available = home.capabilities.canAccessAgencySpace
                                    val propertyCount = home.spaceKpis?.activeProperties
                                    Surface(
                                        onClick = onOpenAgencySpace,
                                        enabled = available,
                                        modifier = Modifier.padding(horizontal = pad).fillMaxWidth(),
                                        shape = RoundedCornerShape(14.dp),
                                        color = DfThemeColors.surfaceVariant().copy(alpha = 0.45f),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
                                    ) {
                                        Column(Modifier.padding(AppSpacing.sm), verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                                                Icon(DfIcons.Layers, contentDescription = null, tint = DfThemeColors.textPrimary(), modifier = Modifier.size(26.dp))
                                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                    Text("فضای آژانس", style = AppTypography.sectionTitle, fontWeight = FontWeight.Bold, color = DfThemeColors.textPrimary())
                                                    Text(when {
                                                        available -> "فایل‌ها و مخاطبین مشترک"
                                                        home.capabilities.agencySpaceEnabled -> "نیازمند عضویت فعال و اشتراک آژانس"
                                                        else -> "از میزکار وب فعال کنید"
                                                    }, style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                                                }
                                            }
                                            if (available) {
                                                androidx.compose.material3.HorizontalDivider(color = DfThemeColors.outlineSubtle())
                                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                                                    Text(propertyCount?.let { "${DateUtils.toPersianDigits(it.toString())} فایل فعال" }.orEmpty(), style = AppTypography.labelLarge, color = DfThemeColors.textPrimary(), modifier = Modifier.weight(1f))
                                                    Text("ورود به فضای آژانس", style = AppTypography.labelLarge, fontWeight = FontWeight.SemiBold, color = DfThemeColors.textPrimary())
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            item {
                                val primary = DfThemeColors.textSecondary()
                                val success = DfThemeColors.textSecondary()
                                val warning = DfThemeColors.textSecondary()
                                val info = DfThemeColors.textSecondary()
                                TeamMetricsRow(
                                    metrics = listOf(
                                        TeamMetric(
                                            "اعضای فعال",
                                            DateUtils.toPersianDigits(kpis.activeMembers.toString()),
                                            primary,
                                            DfIcons.Users,
                                            onClick = onOpenMembers,
                                        ),
                                        TeamMetric(
                                            "سرنخ بدون مشاور",
                                            DateUtils.toPersianDigits(kpis.unassignedLeads.toString()),
                                            success,
                                            DfIcons.UserPlus,
                                            onClick = if (perms.canOperateInbox) onOpenInbox else null,
                                        ),
                                        TeamMetric(
                                            "پیگیری امروز",
                                            DateUtils.toPersianDigits(kpis.teamFollowupsToday.toString()),
                                            warning,
                                            DfIcons.Clock,
                                        ),
                                        TeamMetric(
                                            "معاملات فعال",
                                            DateUtils.toPersianDigits(kpis.activeDeals.toString()),
                                            info,
                                            DfIcons.Handshake,
                                            onClick = if (perms.canManage) onOpenPerformance else null,
                                        ),
                                    ),
                                    modifier = Modifier.padding(horizontal = pad),
                                )
                            }
                            if (home.attention.isNotEmpty()) {
                                item {
                                    AgencyHubAttentionPanel(
                                        items = home.attention.take(4),
                                        onItemClick = { item ->
                                            agencyAttentionAction(
                                                item,
                                                perms,
                                                onOpenMembers,
                                                onOpenSeats,
                                                onOpenInbox,
                                                onOpenPerformance,
                                            ).invoke()
                                        },
                                        modifier = Modifier.padding(horizontal = pad),
                                    )
                                }
                            }
                            if (perms.canInvite || perms.canOperateInbox || perms.canManageSeats || perms.canManage) {
                                item {
                                    AgencyHubQuickActionsRow(
                                        actions = buildList {
                                            if (perms.canInvite) {
                                                add(TeamQuickAction("دعوت مشاور", DfIcons.UserPlus, onOpenMembers))
                                            }
                                            if (perms.canOperateInbox) {
                                                add(TeamQuickAction("تخصیص سرنخ", DfIcons.ListTodo, onOpenInbox))
                                            }
                                            if (perms.canManageSeats) {
                                                add(TeamQuickAction("مدیریت صندلی", DfIcons.Building, onOpenSeats))
                                            }
                                            if (perms.canManage) {
                                                add(TeamQuickAction("عملکرد", DfIcons.BarChart, onOpenPerformance))
                                            }
                                        },
                                        modifier = Modifier.padding(horizontal = pad),
                                    )
                                }
                            }
                            if (perms.canManageSeats && seats != null) {
                                item {
                                    TeamSeatsOverviewBar(
                                        seats = seats,
                                        onClick = onOpenSeats,
                                        modifier = Modifier.padding(horizontal = pad),
                                    )
                                }
                            }
                            item {
                                DfCard(modifier = Modifier.padding(horizontal = pad).fillMaxWidth()) {
                                    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text("اعضای آژانس", style = AppTypography.cardTitle, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                                            TextButton(onClick = onOpenMembers) { Text("همه اعضا", color = DfThemeColors.textSecondary()) }
                                        }
                                        if (state.members.isEmpty()) {
                                            Text(if (state.membersUnavailable) "فهرست اعضا در دسترس نیست" else "عضوی برای نمایش وجود ندارد", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                                        }
                                        state.members.forEachIndexed { index, member ->
                                            if (index > 0) androidx.compose.material3.HorizontalDivider(color = DfThemeColors.outlineSubtle())
                                            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                                                TeamAvatar(name = member.name.ifBlank { member.phone.ifBlank { "عضو آژانس" } }, size = 32.dp, accent = DfThemeColors.textSecondary())
                                                Column(Modifier.weight(1f)) {
                                                    Text(member.name.ifBlank { member.phone.ifBlank { "عضو آژانس" } }, style = AppTypography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                    Text(member.roleLabel.ifBlank { "عضو آژانس" }, style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                                                }
                                                Text(if (member.isActive) "فعال" else "غیرفعال", style = AppTypography.labelSmall, color = if (member.isActive) DfThemeColors.success() else DfThemeColors.textSecondary())
                                            }
                                        }
                                    }
                                }
                            }
                            item {
                                TeamSectionLabel(
                                    title = "بخش‌های آژانس",
                                    subtitle = "",
                                    modifier = Modifier.padding(horizontal = pad),
                                )
                            }
                            item {
                                val destinations = buildList {
                                    add(
                                        AgencyHubDestination(
                                            title = "مشاوران",
                                            subtitle = "نقش، صندلی و دعوت‌ها",
                                            icon = DfIcons.Users,
                                            onClick = onOpenMembers,
                                        ),
                                    )
                                    if (perms.canManageSeats) {
                                        add(
                                            AgencyHubDestination(
                                                title = "صندلی‌ها",
                                                subtitle = "مدیریت اشتراک",
                                                icon = DfIcons.Building,
                                                onClick = onOpenSeats,
                                            ),
                                        )
                                    }
                                    if (perms.messagesEnabled) {
                                        add(
                                            AgencyHubDestination(
                                                title = "صندوق پیام",
                                                subtitle = "${DateUtils.toPersianDigits(unread.messages.toString())} خوانده‌نشده",
                                                icon = DfIcons.MessageCircle,
                                                onClick = onOpenMessages,
                                            ),
                                        )
                                    }
                                    if (perms.canOperateInbox) {
                                        add(
                                            AgencyHubDestination(
                                                title = "صندوق سرنخ",
                                                subtitle = "${DateUtils.toPersianDigits(home.inboxLeadsCount.toString())} در صف",
                                                icon = DfIcons.ListTodo,
                                                onClick = onOpenInbox,
                                            ),
                                        )
                                    }
                                    if (perms.announcementsEnabled) {
                                        add(
                                            AgencyHubDestination(
                                                title = "اطلاعیه‌ها",
                                                subtitle = "${DateUtils.toPersianDigits(unread.announcements.toString())} جدید",
                                                icon = DfIcons.Sparkles,
                                                onClick = onOpenAnnouncements,
                                            ),
                                        )
                                    }
                                    if (perms.canManage) {
                                        add(
                                            AgencyHubDestination(
                                                title = "قراردادهای تیم",
                                                subtitle = "وضعیت امضا و پیش‌نویس‌ها",
                                                icon = DfIcons.File,
                                                onClick = onOpenAgencyContracts,
                                            ),
                                        )
                                        add(
                                            AgencyHubDestination(
                                                title = "عملکرد تیم",
                                                subtitle = "مقایسه مشاوران",
                                                icon = DfIcons.BarChart,
                                                onClick = onOpenPerformance,
                                            ),
                                        )
                                        add(
                                            AgencyHubDestination(
                                                title = "فعالیت آژانس",
                                                subtitle = "رویدادهای تیم",
                                                icon = DfIcons.Clock,
                                                onClick = onOpenActivity,
                                            ),
                                        )
                                    }
                                }
                                BoxWithConstraints(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = pad),
                                ) {
                                    val twoCol = maxWidth >= 340.dp && androidx.compose.ui.platform.LocalDensity.current.fontScale < 1.3f
                                    if (twoCol) {
                                        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                                            destinations.chunked(2).forEach { row ->
                                                Row(
                                                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                                                    modifier = Modifier.fillMaxWidth(),
                                                ) {
                                                    row.forEach { dest ->
                                                        TeamDestinationCompact(
                                                            title = dest.title,
                                                            subtitle = dest.subtitle,
                                                            icon = dest.icon,
                                                            metric = dest.metric,
                                                            highlighted = dest.highlighted,
                                                            enabled = dest.onClick != null,
                                                            onClick = dest.onClick,
                                                            modifier = Modifier.weight(1f),
                                                        )
                                                    }
                                                    if (row.size == 1) Spacer(modifier = Modifier.weight(1f))
                                                }
                                            }
                                        }
                                    } else {
                                        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                                            destinations.forEach { dest ->
                                                TeamDestinationCompact(
                                                    title = dest.title,
                                                    subtitle = dest.subtitle,
                                                    icon = dest.icon,
                                                    metric = dest.metric,
                                                    highlighted = dest.highlighted,
                                                    enabled = dest.onClick != null,
                                                    onClick = dest.onClick,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            if (home.teamActivity.isNotEmpty() && perms.canManage) {
                                item {
                                    val activityItems = home.teamActivity.take(3)
                                    AgencyHubExpandableSection(
                                        title = "فعالیت اخیر",
                                        subtitle = "رویدادهای تیم در چند روز گذشته",
                                        badge = DateUtils.toPersianDigits(activityItems.size.toString()),
                                        initiallyExpanded = true,
                                        modifier = Modifier.padding(horizontal = pad),
                                        headerAction = {
                                            TextButton(onClick = onOpenActivity) {
                                                Text("همه", color = DfThemeColors.textSecondary())
                                            }
                                        },
                                    ) {
                                        activityItems.forEachIndexed { index, ev ->
                                            val time = ev.createdAt.takeIf { it.isNotBlank() }?.let { iso ->
                                                DateUtils.parseInstantMillis(iso)?.let { ms ->
                                                    DateUtils.formatJalaliDateTimeLatinFromMillis(ms)
                                                }
                                            } ?: ""
                                            TeamActivityTimelineRow(
                                                title = ev.displayTitle(),
                                                actorName = ev.displaySubtitle(),
                                                timeLabel = time,
                                                eventType = ev.eventType,
                                                isLast = index == activityItems.lastIndex,
                                            )
                                        }
                                    }
                                }
                            }
                            if (state.notifications.isNotEmpty()) {
                                item {
                                    val unreadBadge = unread.notifications.takeIf { it > 0 }?.let {
                                        DateUtils.toPersianDigits(it.toString()) + " جدید"
                                    }
                                    AgencyHubExpandableSection(
                                        title = "اعلان‌های پنل",
                                        subtitle = if (unread.notifications > 0) {
                                            "موارد منتظر بررسی شما"
                                        } else {
                                            "آخرین رویدادهای آژانس"
                                        },
                                        badge = unreadBadge,
                                        initiallyExpanded = false,
                                        modifier = Modifier.padding(horizontal = pad),
                                        headerAction = {
                                            if (unread.notifications > 0) {
                                                TextButton(onClick = viewModel::markAllNotificationsRead) {
                                                    Text("خوانده شد", color = DfThemeColors.info())
                                                }
                                            }
                                        },
                                    ) {
                                        state.notifications.forEach { note ->
                                            TeamNotificationRow(
                                                note = note,
                                                onClick = { viewModel.markNotificationRead(note.id) },
                                            )
                                        }

                                    }
                                }
                            }
                            item {
                                if (perms.canManageAgency) {
                                    DfSecondaryButton(
                                        text = "تنظیمات پیشرفته",
                                        onClick = onOpenAdvanced,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = pad),
                                    )
                                } else {
                                    Text(
                                        text = "وب‌هوک، ممیزی و TV فقط برای مدیر آژانس در میزکار در دسترس است.",
                                        style = AppTypography.bodyDescription,
                                        color = DfThemeColors.textMuted(),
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TeamNotificationRow(
    note: TeamPanelNotificationDto,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        color = if (note.isRead) {
            DfThemeColors.surfaceVariant().copy(alpha = 0.35f)
        } else {
            DfThemeColors.surfaceVariant().copy(alpha = 0.65f)
        },
        shape = RoundedCornerShape(14.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppSpacing.sm),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(DfIcons.Bell, contentDescription = null, tint = DfThemeColors.textSecondary(), modifier = Modifier.size(20.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    note.title,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = DfThemeColors.textPrimary(),
                )
                Text(
                    note.body,
                    style = AppTypography.bodyDescription,
                    color = DfThemeColors.textSecondary(),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    DateUtils.formatRelativeFa(note.createdAt),
                    style = AppTypography.labelSmall,
                    color = DfThemeColors.textMuted(),
                )
            }
            if (!note.isRead) {
                DfBadge(text = "جدید", color = DfThemeColors.infoContainer(), textColor = DfThemeColors.info())
            }
        }
    }
}

@Composable
fun TeamWorkspaceScreen(
    onBack: () -> Unit,
    onOpenMessages: () -> Unit = {},
    onOpenMembers: () -> Unit = {},
    onOpenAnnouncements: () -> Unit = {},
    onOpenInbox: () -> Unit = {},
) {
    TeamHubScreen(
        onBack = onBack,
        onOpenMessages = onOpenMessages,
        onOpenMembers = onOpenMembers,
        onOpenAnnouncements = onOpenAnnouncements,
        onOpenInbox = onOpenInbox,
    )
}
