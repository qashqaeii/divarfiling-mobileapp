package ir.divarfiling.mobile.feature.team

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import ir.divarfiling.mobile.core.design.components.showDfMessage
import ir.divarfiling.mobile.core.design.components.DfTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.util.PhoneNormalizer
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.components.DfBadge
import ir.divarfiling.mobile.core.design.components.DfCard
import ir.divarfiling.mobile.core.design.components.DfCardListSkeleton
import ir.divarfiling.mobile.core.design.components.DfDecorIcons
import ir.divarfiling.mobile.core.design.components.DfEmptyState
import ir.divarfiling.mobile.core.design.components.DfEmptyVariant
import ir.divarfiling.mobile.core.design.components.DfConfirmBottomSheet
import ir.divarfiling.mobile.core.design.components.DfModalBottomSheet
import ir.divarfiling.mobile.core.design.components.DfPrimaryButton
import ir.divarfiling.mobile.core.design.components.DfSecondaryButton
import ir.divarfiling.mobile.core.design.components.DfPullRefresh
import ir.divarfiling.mobile.core.design.components.DfScreenContainerColor
import ir.divarfiling.mobile.core.design.components.DfSheetActions
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold
import ir.divarfiling.mobile.core.design.components.DfErrorBanner
import ir.divarfiling.mobile.core.design.components.DfSoftChip
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.network.AgencyAdvisorDto
import ir.divarfiling.mobile.core.network.AgencyInvitationDto

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeamMembersScreen(
    onBack: () -> Unit,
    onAdvisorClick: (Long) -> Unit = {},
    openInviteOnStart: Boolean = false,
    viewModel: AgencyAdvisorsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val pad = teamHorizontalPadding()
    var roleFilter by rememberSaveable { mutableStateOf(AgencyRosterRoleFilter.ALL) }
    var rosterStatsOpen by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(openInviteOnStart, state.canInvite) {
        if (openInviteOnStart && state.canInvite) viewModel.openInvite()
    }

    LifecycleResumeEffect(Unit) {
        viewModel.load()
        viewModel.refreshPermissions()
        onPauseOrDispose { }
    }

    LaunchedEffect(state.successMessage, state.error, state.showInvite) {
        state.successMessage?.let { snackbar.showDfMessage(it); viewModel.clearMessage() }
        if (!state.showInvite) {
            state.error?.let { snackbar.showDfMessage(it); viewModel.clearMessage() }
        }
    }

    if (state.pendingCancelInvitationId != null) {
        val invId = state.pendingCancelInvitationId!!
        val invPhone = state.invitations.firstOrNull { it.id == invId }?.phone ?: ""
        DfConfirmBottomSheet(
            title = "لغو دعوت همکاری",
            message = if (invPhone.isNotBlank()) {
                "دعوت شماره $invPhone لغو شود؟ برای عضویت دوباره باید دعوت جدیدی ارسال کنید."
            } else {
                "این دعوت لغو شود؟ برای عضویت دوباره باید دعوت جدیدی ارسال کنید."
            },
            onConfirm = viewModel::confirmCancelInvitation,
            onDismiss = viewModel::dismissCancelInvitation,
            destructive = true,
            isSubmitting = state.cancelInvitationSubmitting,
            confirmText = "لغو دعوت",
            sectionLabel = "آژانس",
            dismissOnScrimOrSwipe = false,
        )
    }

    if (state.showInvite && state.canInvite) {
        DfModalBottomSheet(
            onDismissRequest = viewModel::dismissInvite,
            dismissOnScrimOrSwipe = false,
        ) {
            DfSheetScaffold(
                modifier = Modifier.navigationBarsPadding().imePadding(),
                bodyHeightFraction = 0.68f,
                title = "دعوت عضو جدید",
                subtitle = "نقش همکاری و شماره موبایل را مشخص کنید",
                sectionLabel = "آژانس",
                icon = DfIcons.UserPlus,
                iconContainerColor = DfThemeColors.primaryContainer(),
                iconTint = DfThemeColors.primary(),
                onClose = viewModel::dismissInvite,
                footer = {
                    DfSheetActions(
                        primaryText = if (state.inviteSubmitting) "در حال ارسال…" else "ارسال دعوت",
                        onPrimary = viewModel::submitInvite,
                        primaryEnabled = !state.inviteSubmitting &&
                            PhoneNormalizer.isValidIranMobile(PhoneNormalizer.normalize(state.invitePhone)),
                        isSubmitting = state.inviteSubmitting,
                        onSecondary = viewModel::dismissInvite,
                    )
                },
            ) {
                state.error?.let { message ->
                    ir.divarfiling.mobile.core.design.components.DfErrorBanner(
                        message = message,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                    Text(
                        "نقش عضو در آژانس",
                        style = AppTypography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = DfThemeColors.textPrimary(),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                    ) {
                        listOf(
                            Triple(AgencyInviteRole.ADVISOR, "مشاور", "فروش و پیگیری ملک"),
                            Triple(AgencyInviteRole.SECRETARY, "منشی", "هماهنگی امور تیم"),
                        ).forEach { (role, label, description) ->
                            val selected = state.inviteRole == role
                            Surface(
                                onClick = { viewModel.onInviteRoleChange(role) },
                                modifier = Modifier.weight(1f),
                                shape = AppShapes.CardSmall,
                                color = if (selected) DfThemeColors.primaryContainer()
                                    else DfThemeColors.surface(),
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) DfThemeColors.primary().copy(alpha = 0.45f)
                                    else DfThemeColors.outlineSubtle(),
                                ),
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Icon(
                                        if (role == AgencyInviteRole.ADVISOR) DfIcons.Users
                                        else DfIcons.ListTodo,
                                        contentDescription = null,
                                        tint = if (selected) DfThemeColors.primary()
                                            else DfThemeColors.textSecondary(),
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Text(
                                        label,
                                        style = AppTypography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = DfThemeColors.textPrimary(),
                                    )
                                    Text(
                                        description,
                                        style = AppTypography.labelSmall,
                                        color = DfThemeColors.textSecondary(),
                                        maxLines = 2,
                                    )
                                }
                            }
                        }
                    }
                    Text(
                        if (state.inviteRole == AgencyInviteRole.SECRETARY)
                            "منشی برای هماهنگی و کارهای تیمی دعوت می‌شود؛ دسترسی‌ها طبق مجوز آژانس تعیین می‌شوند."
                        else
                            "مشاور پس از پذیرش دعوت به فهرست اعضای تیم اضافه می‌شود.",
                        style = AppTypography.labelSmall,
                        color = DfThemeColors.textSecondary(),
                    )
                }
                DfTextField(
                    value = state.invitePhone,
                    onValueChange = viewModel::onInvitePhoneChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = "موبایل عضو",
                    placeholder = "مثلاً ۰۹۱۲۱۲۳۴۵۶۷",
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                )
                if (state.invitePhone.isNotBlank() &&
                    !PhoneNormalizer.isValidIranMobile(PhoneNormalizer.normalize(state.invitePhone))
                ) {
                    Text(
                        "شماره باید ۱۱ رقم و با ۰۹ شروع شود.",
                        style = AppTypography.labelSmall,
                        color = DfThemeColors.error(),
                    )
                }
            }
        }
    }

    Scaffold(
        containerColor = DfScreenContainerColor,
        snackbarHost = { TeamAgencySnackbarHost(snackbar) },
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            TeamAmbientBackground()
            DfPullRefresh(
                isRefreshing = state.isRefreshing,
                onRefresh = { viewModel.load() },
                modifier = Modifier.fillMaxSize(),
            ) {
                val canInvite = state.canInvite
                val advisors = state.advisors.filter { advisor ->
                    roleFilter == AgencyRosterRoleFilter.ALL ||
                        (advisor.role.equals(AgencyInviteRole.SECRETARY, ignoreCase = true) ==
                            (roleFilter == AgencyRosterRoleFilter.SECRETARY))
                }
                val invitations = if (canInvite) state.invitations.filter { invitation ->
                    roleFilter == AgencyRosterRoleFilter.ALL ||
                        (invitation.role.equals(AgencyInviteRole.SECRETARY, ignoreCase = true) ==
                            (roleFilter == AgencyRosterRoleFilter.SECRETARY))
                } else emptyList()
                val showMembers = state.statusFilter != AgencyAdvisorFilter.INVITED
                val showInvites = canInvite &&
                    (state.statusFilter == AgencyAdvisorFilter.INVITED ||
                        state.statusFilter == AgencyAdvisorFilter.ALL)
                val hasVisibleResults = (showMembers && advisors.isNotEmpty()) ||
                    (showInvites && invitations.isNotEmpty())
                val hasFilters = state.query.isNotBlank() ||
                    state.statusFilter != AgencyAdvisorFilter.ALL ||
                    roleFilter != AgencyRosterRoleFilter.ALL

                LazyColumn(
                    contentPadding = teamListContentPadding(),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                ) {
                    item(key = "header") {
                        TeamAgencyScreenHeader(
                            title = "اعضای آژانس",
                            subtitle = if (canInvite) "اعضا، نقش‌ها و دعوت‌های همکاری"
                                else "همکاران آژانس",
                            icon = DfIcons.Users,
                            accent = AgencyHeaderAccent.Management,
                            dense = true,
                            onBack = onBack,
                        )
                    }
                    item(key = "roster-controls") {
                        Column(
                            modifier = Modifier.padding(horizontal = pad),
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    "فهرست همکاران",
                                    style = AppTypography.cardTitle,
                                    fontWeight = FontWeight.Bold,
                                    color = DfThemeColors.textPrimary(),
                                )
                                if (canInvite) {
                                    TeamRosterInviteButton(onClick = viewModel::openInvite)
                                }
                            }
                            DfTextField(
                                value = state.query,
                                onValueChange = viewModel::onQueryChange,
                                modifier = Modifier.fillMaxWidth(),
                                label = "جست‌وجوی اعضا",
                                placeholder = "نام یا شماره موبایل",
                                singleLine = true,
                            )
                        }
                    }
                    item(key = "roster-roles") {
                        Column(
                            modifier = Modifier.padding(horizontal = pad),
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                        ) {
                            Text(
                                "نوع همکاری",
                                style = AppTypography.labelSmall,
                                color = DfThemeColors.textMuted(),
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                                listOf(
                                    AgencyRosterRoleFilter.ALL to "همه اعضا",
                                    AgencyRosterRoleFilter.ADVISOR to "مشاوران",
                                    AgencyRosterRoleFilter.SECRETARY to "منشی‌ها",
                                ).forEach { (role, label) ->
                                    DfSoftChip(
                                        text = label,
                                        selected = roleFilter == role,
                                        onClick = {
                                            roleFilter = role
                                            if (role == AgencyRosterRoleFilter.SECRETARY &&
                                                state.statusFilter == AgencyAdvisorFilter.NO_SEAT
                                            ) {
                                                viewModel.setStatusFilter(AgencyAdvisorFilter.ALL)
                                            }
                                        },
                                    )
                                }
                            }
                        }
                    }
                    item(key = "roster-filters") {
                        val options = buildList {
                            add(AgencyAdvisorFilter.ALL to "همه")
                            add(AgencyAdvisorFilter.ACTIVE to "فعال")
                            if (roleFilter != AgencyRosterRoleFilter.SECRETARY) {
                                add(AgencyAdvisorFilter.NO_SEAT to "بدون صندلی")
                            }
                            add(AgencyAdvisorFilter.INACTIVE to "غیرفعال")
                            if (canInvite) add(AgencyAdvisorFilter.INVITED to "دعوت‌شده")
                        }
                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(horizontal = pad),
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                        ) {
                            items(options, key = { it.first }) { (key, label) ->
                                DfSoftChip(
                                    text = label,
                                    selected = state.statusFilter == key,
                                    onClick = { viewModel.setStatusFilter(key) },
                                )
                            }
                        }
                    }
                    if(!state.isLoading) item(key = "roster-stats-toggle") {
                        Row(Modifier.fillMaxWidth().padding(horizontal = pad), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("آمار نتایج فعلی", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                            DfSoftChip(text = if(rosterStatsOpen) "بستن آمار" else "مشاهده آمار", selected = rosterStatsOpen, onClick = { rosterStatsOpen = !rosterStatsOpen })
                        }
                    }
                    if (!state.isLoading && rosterStatsOpen) {
                        item(key = "roster-summary") {
                            Column(
                                modifier = Modifier.padding(horizontal = pad),
                                verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                            ) {
                                Text(
                                    "آمار نتایج فعلی",
                                    style = AppTypography.labelSmall,
                                    color = DfThemeColors.textMuted(),
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                                ) {
                                    TeamRosterMetric(
                                        label = "اعضا",
                                        count = advisors.size,
                                        icon = DfIcons.Users,
                                        tint = DfThemeColors.primary(),
                                        modifier = Modifier.weight(1f),
                                    )
                                    if (state.canManageSeats && roleFilter != AgencyRosterRoleFilter.SECRETARY) {
                                        TeamRosterMetric(
                                            label = "صندلی فعال",
                                            count = advisors.count { it.resolvedHasSeat() },
                                            icon = DfIcons.Building,
                                            tint = DfThemeColors.success(),
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                    if (canInvite) {
                                        TeamRosterMetric(
                                            label = "دعوت باز",
                                            count = invitations.count { it.status == "pending" },
                                            icon = DfIcons.UserPlus,
                                            tint = DfThemeColors.info(),
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                }
                            }
                        }
                    }
                    state.error?.let { err ->
                        if (!state.isLoading) {
                            item(key = "error") {
                                DfErrorBanner(
                                    message = err,
                                    modifier = Modifier.padding(horizontal = pad),
                                )
                            }
                        }
                    }
                    when {
                        state.isLoading -> item(key = "loading") {
                            DfCardListSkeleton(modifier = Modifier.padding(horizontal = pad))
                        }
                        !hasVisibleResults && state.error == null -> item(key = "empty") {
                            DfEmptyState(
                                title = if (state.statusFilter == AgencyAdvisorFilter.INVITED)
                                    "دعوتی در این بخش پیدا نشد"
                                else if (hasFilters) "عضوی مطابق جست‌وجو پیدا نشد"
                                else "هنوز عضوی به تیم اضافه نشده",
                                subtitle = if (hasFilters) "فیلترها یا عبارت جست‌وجو را تغییر دهید."
                                    else "اعضای آژانس پس از پذیرش دعوت اینجا نمایش داده می‌شوند.",
                                variant = DfEmptyVariant.Empty,
                                modifier = Modifier.padding(horizontal = pad),
                            )
                        }
                        else -> {
                            if (showMembers && advisors.isNotEmpty()) {
                                item(key = "members-title") {
                                    TeamSectionLabel(
                                        title = "اعضای تیم",
                                        subtitle = "${DateUtils.toPersianDigits(advisors.size.toString())} نفر در این نما",
                                        modifier = Modifier.padding(horizontal = pad),
                                    )
                                }
                                items(advisors, key = { it.id }) { advisor ->
                                    TeamAdvisorCompactCard(
                                        advisor = advisor,
                                        showMetrics = state.canManage,
                                        onClick = { onAdvisorClick(advisor.id) },
                                        modifier = Modifier.padding(horizontal = pad),
                                    )
                                }
                            }
                            if (showInvites && invitations.isNotEmpty()) {
                                item(key = "invites-title") {
                                    TeamSectionLabel(
                                        title = "دعوت‌های همکاری",
                                        subtitle = "${DateUtils.toPersianDigits(invitations.size.toString())} دعوت · " +
                                            "${DateUtils.toPersianDigits(invitations.count { it.status == "pending" }.toString())} در انتظار",
                                        modifier = Modifier.padding(horizontal = pad),
                                    )
                                }
                                items(invitations, key = { "inv-${it.id}" }) { inv ->
                                    TeamInvitationCompactCard(
                                        invitation = inv,
                                        onResend = { viewModel.resendInvitation(inv.id) },
                                        onCancel = { viewModel.requestCancelInvitation(inv.id) },
                                        isResending = state.resendingInvitationId == inv.id,
                                        actionsEnabled = state.canInvite &&
                                            state.resendingInvitationId == null &&
                                            !state.cancelInvitationSubmitting,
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


private object AgencyRosterRoleFilter {
    const val ALL = "all"
    const val ADVISOR = "advisor"
    const val SECRETARY = "secretary"
}

@Composable
private fun TeamRosterMetric(
    label: String,
    count: Int,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = AppShapes.CardSmall,
        color = DfThemeColors.surface(),
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    DateUtils.toPersianDigits(count.toString()),
                    style = AppTypography.cardTitle,
                    fontWeight = FontWeight.Bold,
                    color = DfThemeColors.textPrimary(),
                )
            }
            Text(
                label,
                style = AppTypography.labelSmall,
                color = DfThemeColors.textSecondary(),
                maxLines = 1,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TeamRosterInviteButton(onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = AppShapes.CardSmall,
        color = DfThemeColors.primaryContainer(),
        border = BorderStroke(1.dp, DfThemeColors.primary().copy(alpha = 0.15f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                DfIcons.UserPlus,
                contentDescription = null,
                tint = DfThemeColors.primary(),
                modifier = Modifier.size(16.dp),
            )
            Text(
                "دعوت عضو",
                style = AppTypography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = DfThemeColors.primary(),
            )
        }
    }
}
