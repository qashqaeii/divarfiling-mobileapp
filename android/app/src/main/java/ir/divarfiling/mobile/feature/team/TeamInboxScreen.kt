package ir.divarfiling.mobile.feature.team

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.showDfMessage
import ir.divarfiling.mobile.core.design.components.DfSearchField
import ir.divarfiling.mobile.core.design.components.DfSecondaryButton
import ir.divarfiling.mobile.core.design.components.DfErrorBanner
import ir.divarfiling.mobile.core.design.components.DfCardListSkeleton
import ir.divarfiling.mobile.core.design.components.DfDecorIcons
import ir.divarfiling.mobile.core.design.components.DfEmptyState
import ir.divarfiling.mobile.core.design.components.DfEmptyVariant
import ir.divarfiling.mobile.core.design.components.DfHeaderSections
import ir.divarfiling.mobile.core.design.components.DfConfirmBottomSheet
import ir.divarfiling.mobile.core.design.components.DfModalBottomSheet
import ir.divarfiling.mobile.core.design.components.DfPullRefresh
import ir.divarfiling.mobile.core.design.components.DfScreenContainerColor
import ir.divarfiling.mobile.core.design.components.DfSheetActions
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold
import ir.divarfiling.mobile.core.design.components.DfSheetSection
import ir.divarfiling.mobile.core.design.components.DfBadge
import ir.divarfiling.mobile.core.network.TeamLeadDto
import ir.divarfiling.mobile.core.network.TeamMemberDto
import ir.divarfiling.mobile.data.repository.ApiResult
import ir.divarfiling.mobile.data.repository.TeamRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

internal fun canAssignInboxLead(lead: TeamLeadDto): Boolean = lead.assignedTo == null

internal fun canReceiveInboxLead(member: TeamMemberDto): Boolean = member.isActive

data class TeamInboxUiState(
    val leads: List<TeamLeadDto> = emptyList(),
    val members: List<TeamMemberDto> = emptyList(),
    val filter: String = AgencyInboxFilter.ALL,
    val query: String = "",
    val selectMode: Boolean = false,
    val selectedIds: Set<Long> = emptySet(),
    val assignLeadId: Long? = null,
    val assigneeId: Long? = null,
    val showAssign: Boolean = false,
    val showAssignConfirm: Boolean = false,
    val bulkAssign: Boolean = false,
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isSubmitting: Boolean = false,
    val isLoadingAssignees: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null,
)

@HiltViewModel
class TeamInboxViewModel @Inject constructor(
    private val repository: TeamRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(TeamInboxUiState())
    val uiState: StateFlow<TeamInboxUiState> = _uiState.asStateFlow()
    private var refreshJob: Job? = null

    init { refresh(true) }

    fun refresh(initial: Boolean = false) {
        if (_uiState.value.isSubmitting || refreshJob?.isActive == true) return
        val requestedFilter = _uiState.value.filter
        refreshJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = initial && it.leads.isEmpty(),
                    isRefreshing = !initial || it.leads.isNotEmpty(),
                    error = null,
                )
            }
            when (val result = repository.getLeadInbox(requestedFilter)) {
                is ApiResult.Success -> _uiState.update {
                    if (it.filter != requestedFilter) it
                    else {
                        val selectableIds = result.data.leads.filter(::canAssignInboxLead).map { row -> row.id }.toSet()
                        it.copy(
                            leads = result.data.leads,
                            selectedIds = it.selectedIds.intersect(selectableIds),
                            isLoading = false,
                            isRefreshing = false,
                        )
                    }
                }
                is ApiResult.Error -> _uiState.update {
                    if (it.filter != requestedFilter) it
                    else it.copy(isLoading = false, isRefreshing = false, error = result.message)
                }
            }
        }
    }

    fun setFilter(filter: String) {
        if (_uiState.value.filter == filter || _uiState.value.isSubmitting) return
        refreshJob?.cancel()
        _uiState.update { it.copy(filter = filter, leads = emptyList(), selectedIds = emptySet(), selectMode = false) }
        refresh(true)
    }

    fun setQuery(value: String) = _uiState.update { it.copy(query = value) }

    fun toggleSelectMode() = _uiState.update {
        if (it.isSubmitting || it.isLoadingAssignees) it
        else it.copy(selectMode = !it.selectMode, selectedIds = emptySet(), bulkAssign = false)
    }

    fun toggleSelected(leadId: Long) = _uiState.update { state ->
        if (!state.selectMode || state.isSubmitting ||
            state.leads.none { it.id == leadId && canAssignInboxLead(it) }
        ) state
        else {
            val next = if (leadId in state.selectedIds) state.selectedIds - leadId else state.selectedIds + leadId
            state.copy(selectedIds = next)
        }
    }

    fun openBulkAssign() {
        val state = _uiState.value
        if (state.isSubmitting || state.isLoadingAssignees || !state.selectMode || state.selectedIds.isEmpty()) return
        val allowedIds = state.leads.filter(::canAssignInboxLead).map { it.id }.toSet()
        if (!allowedIds.containsAll(state.selectedIds)) {
            _uiState.update { it.copy(error = "بعضی سرنخ‌ها دیگر قابل واگذاری نیستند. فهرست را تازه‌سازی کنید.") }
            return
        }
        _uiState.update { it.copy(isLoadingAssignees = true) }
        viewModelScope.launch {
            when (val result = repository.getMembers(excludeSelf = false)) {
                is ApiResult.Success -> _uiState.update {
                    val activeMembers = result.data.members.filter(::canReceiveInboxLead)
                    it.copy(
                        isLoadingAssignees = false,
                        showAssign = activeMembers.isNotEmpty(),
                        bulkAssign = true,
                        assignLeadId = null,
                        members = activeMembers,
                        assigneeId = null,
                        error = if (activeMembers.isEmpty()) "همکار فعالی برای دریافت سرنخ وجود ندارد" else null,
                    )
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoadingAssignees = false, error = result.message)
                }
            }
        }
    }

    fun openAssignLead(leadId: Long) {
        val state = _uiState.value
        if (state.isSubmitting || state.isLoadingAssignees || !state.leads.any {
            it.id == leadId && canAssignInboxLead(it)
        }) return
        _uiState.update { it.copy(isLoadingAssignees = true) }
        viewModelScope.launch {
            when (val result = repository.getMembers(excludeSelf = false)) {
                is ApiResult.Success -> _uiState.update {
                    val activeMembers = result.data.members.filter(::canReceiveInboxLead)
                    it.copy(
                        isLoadingAssignees = false,
                        showAssign = activeMembers.isNotEmpty(),
                        bulkAssign = false,
                        assignLeadId = leadId,
                        members = activeMembers,
                        assigneeId = null,
                        error = if (activeMembers.isEmpty()) "همکار فعالی برای دریافت سرنخ وجود ندارد" else null,
                    )
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoadingAssignees = false, error = result.message)
                }
            }
        }
    }

    fun dismissAssign() = _uiState.update {
        if (it.isSubmitting) it
        else it.copy(
            showAssign = false,
            showAssignConfirm = false,
            assignLeadId = null,
            assigneeId = null,
            bulkAssign = false,
        )
    }
    fun onAssigneeSelect(id: Long) = _uiState.update {
        if (it.isSubmitting || it.members.none { member -> member.id == id && canReceiveInboxLead(member) }) it
        else it.copy(assigneeId = id, error = null)
    }

    fun requestAssignConfirm() {
        val state = _uiState.value
        if (!state.showAssign || state.isSubmitting || state.isLoadingAssignees) return
        if (state.assigneeId == null ||
            state.members.none { it.id == state.assigneeId && canReceiveInboxLead(it) }
        ) {
            _uiState.update { it.copy(error = "همکار فعال را انتخاب کنید") }
            return
        }
        val allowed = state.leads.filter(::canAssignInboxLead).map { it.id }.toSet()
        if ((state.bulkAssign && (state.selectedIds.isEmpty() || !allowed.containsAll(state.selectedIds))) ||
            (!state.bulkAssign && state.assignLeadId !in allowed)
        ) {
            _uiState.update { it.copy(error = "سرنخ انتخاب‌شده دیگر قابل واگذاری نیست") }
            return
        }
        _uiState.update { it.copy(showAssign = false, showAssignConfirm = true) }
    }

    fun dismissAssignConfirm() = _uiState.update {
        if (it.isSubmitting) it else it.copy(showAssignConfirm = false, showAssign = true)
    }

    fun confirmAssign() {
        val state = _uiState.value
        if (!state.showAssignConfirm || state.isSubmitting) return
        val memberId = state.assigneeId
        if (memberId == null || state.members.none {
            it.id == memberId && canReceiveInboxLead(it)
        }) {
            _uiState.update { it.copy(error = "همکار انتخاب‌شده در دسترس نیست") }
            return
        }
        val allowed = state.leads.filter(::canAssignInboxLead).map { it.id }.toSet()
        val ids = if (state.bulkAssign) state.selectedIds.toList() else listOfNotNull(state.assignLeadId)
        if (ids.isEmpty() || !allowed.containsAll(ids)) {
            _uiState.update { it.copy(error = "لیست سرنخ‌ها تغییر کرده است؛ دوباره بررسی کنید") }
            return
        }
        // Set synchronously so rapid taps cannot start duplicate mutation requests.
        _uiState.update { it.copy(isSubmitting = true) }
        viewModelScope.launch {
            val memberName = state.members.firstOrNull { it.id == memberId }?.name?.ifBlank { "همکار" } ?: "همکار"
            val result = if (state.bulkAssign) {
                repository.assignLeads(memberId, ids)
            } else {
                repository.assignLead(ids.first(), memberId)
            }
            when (result) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            showAssign = false,
                            showAssignConfirm = false,
                            assignLeadId = null,
                            assigneeId = null,
                            bulkAssign = false,
                            selectMode = false,
                            selectedIds = emptySet(),
                            successMessage = if (state.bulkAssign) {
                                "سرنخ‌ها به $memberName واگذار شدند"
                            } else {
                                "سرنخ به $memberName واگذار شد"
                            },
                        )
                    }
                    refresh()
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isSubmitting = false, error = result.message)
                }
            }
        }
    }

    fun clearMessage() = _uiState.update { it.copy(error = null, successMessage = null) }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeamInboxScreen(
    onBack: () -> Unit,
    onOpenContact: (Long) -> Unit = {},
    viewModel: TeamInboxViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val pad = teamHorizontalPadding()

    LaunchedEffect(state.successMessage, state.error, state.showAssign) {
        state.successMessage?.let { snackbar.showDfMessage(it); viewModel.clearMessage() }
        if (!state.showAssign) {
            state.error?.let { snackbar.showDfMessage(it); viewModel.clearMessage() }
        }
    }

    val assignLead = state.leads.firstOrNull { it.id == state.assignLeadId }

    if (state.showAssignConfirm) {
        val memberName = state.members.firstOrNull { it.id == state.assigneeId }?.name ?: "مشاور"
        val message = if (state.bulkAssign) {
            "${DateUtils.toPersianDigits(state.selectedIds.size.toString())} سرنخ به $memberName واگذار شود؟"
        } else {
            "سرنخ به $memberName واگذار شود؟"
        }
        DfConfirmBottomSheet(
            title = "تأیید واگذاری",
            message = message,
            onConfirm = viewModel::confirmAssign,
            onDismiss = viewModel::dismissAssignConfirm,
            isSubmitting = state.isSubmitting,
            sectionLabel = "آژانس",
            dismissOnScrimOrSwipe = false,
        )
    }

    var assignMemberQuery by remember { mutableStateOf("") }

    LaunchedEffect(state.showAssign, state.assignLeadId, state.bulkAssign) {
        if (state.showAssign) assignMemberQuery = ""
    }

    if (state.showAssign) {
        DfModalBottomSheet(
            onDismissRequest = viewModel::dismissAssign,
            dismissOnScrimOrSwipe = !state.isSubmitting,
        ) {
            DfSheetScaffold(
                title = if (state.bulkAssign) "تخصیص گروهی سرنخ‌ها" else "تخصیص سرنخ",
                subtitle = when {
                    state.bulkAssign -> "انتخاب مشاور برای ${DateUtils.toPersianDigits(state.selectedIds.size.toString())} سرنخ"
                    assignLead != null -> assignLead.name.ifBlank { assignLead.phone }
                    else -> "انتخاب مشاور مقصد"
                },
                sectionLabel = "آژانس",
                icon = DfIcons.UserPlus,
                iconContainerColor = DfThemeColors.primaryContainer(),
                iconTint = DfThemeColors.primary(),
                onClose = viewModel::dismissAssign,
                bodyHeightFraction = 0.74f,
                footer = {
                    DfSheetActions(
                        primaryText = "ادامه",
                        onPrimary = viewModel::requestAssignConfirm,
                        primaryEnabled = !state.isSubmitting && state.assigneeId != null &&
                            state.members.any { it.id == state.assigneeId && canReceiveInboxLead(it) },
                        isSubmitting = state.isSubmitting,
                        onSecondary = viewModel::dismissAssign,
                    )
                },
            ) {
                state.error?.let { message ->
                    DfErrorBanner(
                        message = message,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Text(
                    "انتخاب همکار مسئول",
                    style = AppTypography.cardTitle,
                    fontWeight = FontWeight.Bold,
                    color = DfThemeColors.textPrimary(),
                )
                Text(
                    "سرنخ‌ها فقط پس از تأیید نهایی به همکار انتخاب‌شده واگذار می‌شوند.",
                    style = AppTypography.labelSmall,
                    color = DfThemeColors.textSecondary(),
                )
                TeamMessagesComposeSheetContent(
                    members = state.members,
                    query = assignMemberQuery,
                    onQueryChange = { assignMemberQuery = it },
                    selectedMemberId = state.assigneeId,
                    onMemberSelect = viewModel::onAssigneeSelect,
                    body = "",
                    onBodyChange = {},
                    modifier = Modifier.fillMaxWidth(),
                    showMessageField = false,
                )
            }
        }
    }

    val filteredLeads = remember(state.leads, state.query) {
        val q = state.query.trim()
        if (q.isBlank()) {
            state.leads
        } else {
            state.leads.filter { lead ->
                lead.name.contains(q, ignoreCase = true) ||
                    lead.phone.contains(q) ||
                    lead.needSummary.contains(q, ignoreCase = true)
            }
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = DfScreenContainerColor,
        snackbarHost = { TeamAgencySnackbarHost(snackbar) },
        bottomBar = {
            if (state.selectMode && state.selectedIds.isNotEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth().navigationBarsPadding(),
                    color = DfThemeColors.surface(),
                    shadowElevation = 8.dp,
                    border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(AppSpacing.md),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                DfIcons.CircleCheck,
                                contentDescription = null,
                                tint = DfThemeColors.primary(),
                                modifier = Modifier.padding(2.dp),
                            )
                            Text(
                                "${DateUtils.toPersianDigits(state.selectedIds.size.toString())} سرنخ آمادهٔ واگذاری",
                                style = AppTypography.labelLarge,
                                color = DfThemeColors.textPrimary(),
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                        AgencySolidPrimaryButton(
                            text = if (state.isLoadingAssignees) "در حال دریافت همکاران…" else "ادامه و انتخاب مشاور",
                            onClick = viewModel::openBulkAssign,
                            enabled = !state.isSubmitting && !state.isLoadingAssignees,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        },
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            TeamAmbientBackground()
            DfPullRefresh(
                isRefreshing = state.isRefreshing,
                onRefresh = { viewModel.refresh() },
                modifier = Modifier.fillMaxSize(),
            ) {
                LazyColumn(
                    contentPadding = teamListContentPadding(),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.cardGap),
                ) {
                    item {
                        TeamAgencyScreenHeader(
                            title = "صندوق سرنخ",
                            subtitle = "بررسی و واگذاری سرنخ‌های ورودی تیم",
                            icon = DfIcons.UserPlus,
                            accent = AgencyHeaderAccent.Management,
                            onBack = onBack,
                        )
                    }
                    if (!state.isLoading) {
                        item(key = "inbox-dashboard") {
                            TeamInboxOverview(
                                total = state.leads.size,
                                waiting = state.leads.count(::canAssignInboxLead),
                                assigned = state.leads.count { !canAssignInboxLead(it) },
                                modifier = Modifier.padding(horizontal = pad),
                            )
                        }
                    }
                    item {
                        DfSearchField(
                            value = state.query,
                            onValueChange = viewModel::setQuery,
                            placeholder = "نام، شماره یا نیاز مشتری",
                            modifier = Modifier.padding(horizontal = pad),
                        )
                    }
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = pad),
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                        ) {
                            listOf(
                                AgencyInboxFilter.ALL to "همه",
                                AgencyInboxFilter.FRESH to "تازه",
                                AgencyInboxFilter.STALE to "نیازمند پیگیری",
                            ).forEach { (key, label) ->
                                ir.divarfiling.mobile.core.design.components.DfSoftChip(
                                    text = label,
                                    selected = state.filter == key,
                                    onClick = { viewModel.setFilter(key) },
                                )
                            }
                        }
                    }
                    item {
                        DfSecondaryButton(
                            text = if (state.selectMode) "لغو انتخاب گروهی" else "انتخاب گروهی",
                            onClick = viewModel::toggleSelectMode,
                            enabled = !state.isSubmitting && !state.isLoadingAssignees,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = pad),
                        )
                    }
                    item(key = "inbox-count") {
                        TeamSectionLabel(
                            title = "سرنخ‌های ورودی",
                            subtitle = "${DateUtils.toPersianDigits(filteredLeads.size.toString())} مورد در این نما",
                            modifier = Modifier.padding(horizontal = pad),
                        )
                    }
                    state.error?.let { err ->
                        if (!state.isLoading) {
                            item {
                                DfErrorBanner(
                                    message = err,
                                    modifier = Modifier.padding(horizontal = pad),
                                )
                            }
                        }
                    }
                    when {
                        state.isLoading -> item {
                            DfCardListSkeleton(modifier = Modifier.padding(horizontal = pad))
                        }
                        filteredLeads.isEmpty() && state.error == null -> item {
                            DfEmptyState(
                                title = if (state.query.isNotBlank()) "نتیجه‌ای نیست" else "سرنخ جدیدی وجود ندارد",
                                subtitle = if (state.query.isNotBlank()) {
                                    "عبارت جستجو را تغییر دهید."
                                } else {
                                    "در این وضعیت سرنخی برای نمایش وجود ندارد."
                                },
                                variant = DfEmptyVariant.Empty,
                                modifier = Modifier.padding(horizontal = pad),
                            )
                        }
                        else -> items(filteredLeads, key = { it.id }) { lead ->
                            TeamLeadListCard(
                                lead = lead,
                                selected = lead.id in state.selectedIds,
                                selectable = state.selectMode,
                                onToggle = { viewModel.toggleSelected(lead.id) },
                                enabled = !state.isSubmitting && !state.isLoadingAssignees,
                                modifier = Modifier.padding(horizontal = pad),
                                onAssign = if (!state.selectMode && canAssignInboxLead(lead)) {
                                    { viewModel.openAssignLead(lead.id) }
                                } else {
                                    null
                                },
                                onOpenContact = if (!state.selectMode) {
                                    { onOpenContact(lead.id) }
                                } else {
                                    null
                                },
                                assigneeHint = if (lead.assignedTo != null) "دارای مسئول" else null,
                            )
                        }
                    }
                }
            }
        }
    }
}


@Composable
private fun TeamInboxOverview(
    total: Int,
    waiting: Int,
    assigned: Int,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = DfThemeColors.surface(),
        shape = AppShapes.Hero,
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(AppSpacing.md),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    DfIcons.Sparkles,
                    contentDescription = null,
                    tint = DfThemeColors.primary(),
                    modifier = Modifier.padding(2.dp),
                )
                Text(
                    "وضعیت صندوق سرنخ",
                    style = AppTypography.cardTitle,
                    fontWeight = FontWeight.Bold,
                    color = DfThemeColors.textPrimary(),
                )
            }
            Text(
                "آمار بر اساس سرنخ‌های همین فیلتر",
                style = AppTypography.labelSmall,
                color = DfThemeColors.textMuted(),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            ) {
                TeamInboxMetric("مجموع", total, DfThemeColors.primary(), Modifier.weight(1f))
                TeamInboxMetric("بدون مسئول", waiting, DfThemeColors.warning(), Modifier.weight(1f))
                TeamInboxMetric("واگذارشده", assigned, DfThemeColors.success(), Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun TeamInboxMetric(
    label: String,
    value: Int,
    tint: androidx.compose.ui.graphics.Color,
    modifier: Modifier,
) {
    Surface(
        modifier = modifier,
        color = tint.copy(alpha = if (DfThemeColors.isDark()) 0.14f else 0.07f),
        shape = AppShapes.CardSmall,
        border = BorderStroke(1.dp, tint.copy(alpha = 0.12f)),
    ) {
        Column(
            modifier = Modifier.padding(vertical = AppSpacing.sm, horizontal = AppSpacing.xs),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                DateUtils.toPersianDigits(value.toString()),
                style = AppTypography.sectionTitle,
                fontWeight = FontWeight.Bold,
                color = tint,
            )
            Text(
                label,
                style = AppTypography.labelSmall,
                color = DfThemeColors.textSecondary(),
                maxLines = 1,
            )
        }
    }
}
