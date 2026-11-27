package ir.divarfiling.mobile.feature.crm

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.components.DfDecorIcons
import ir.divarfiling.mobile.core.design.FormatUtils
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import ir.divarfiling.mobile.core.share.DossierShareActions
import ir.divarfiling.mobile.feature.crm.components.ContactListCard
import androidx.compose.foundation.lazy.rememberLazyListState
import ir.divarfiling.mobile.core.design.components.DfConfirmBottomSheet
import ir.divarfiling.mobile.core.design.components.DfFilterChipRow
import ir.divarfiling.mobile.core.design.components.DfFilterOption
import ir.divarfiling.mobile.core.design.components.DfModalBottomSheet
import ir.divarfiling.mobile.core.design.components.DfPrimaryButton
import ir.divarfiling.mobile.core.design.components.DfSecondaryButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import ir.divarfiling.mobile.core.design.components.DfDropdown
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import ir.divarfiling.mobile.feature.crm.components.ContactBulkArchiveSheet
import ir.divarfiling.mobile.feature.crm.components.ContactBulkRestoreSheet
import ir.divarfiling.mobile.feature.crm.components.ContactQuickLeadSheet
import ir.divarfiling.mobile.feature.crm.components.ContactsSelectionBar
import ir.divarfiling.mobile.feature.crm.components.TodayNewTaskSheet
import androidx.compose.material3.CircularProgressIndicator
import ir.divarfiling.mobile.core.design.components.DfSnackbarHost as SnackbarHost
import androidx.compose.material3.SnackbarHostState
import ir.divarfiling.mobile.core.design.components.DfExtendedFab
import ir.divarfiling.mobile.core.design.components.DfMoreAction
import ir.divarfiling.mobile.core.design.components.DfMoreActionsSheet
import ir.divarfiling.mobile.feature.crm.components.ContactsHeader
import ir.divarfiling.mobile.feature.crm.components.ContactsSearchFilterPanel
import ir.divarfiling.mobile.feature.crm.components.ContactsFilters
import ir.divarfiling.mobile.feature.crm.components.ArchiveDueFilterStrip
import ir.divarfiling.mobile.feature.crm.components.ArchiveReactivationDueSheet
import ir.divarfiling.mobile.feature.crm.components.ArchiveSmartKpiGrid
import ir.divarfiling.mobile.feature.crm.components.ContactsArchiveScopeBar
import ir.divarfiling.mobile.feature.crm.components.ContactsListSectionHeader
import ir.divarfiling.mobile.feature.crm.components.ContactsStatsRow
import ir.divarfiling.mobile.feature.crm.components.ContactsToolsPanel
import ir.divarfiling.mobile.feature.crm.components.ContactsExportSheet
import ir.divarfiling.mobile.feature.export.ExportSecurityGate
import ir.divarfiling.mobile.feature.filing.components.FilingChrome
import ir.divarfiling.mobile.feature.filing.components.SavedFiltersChipRow
import ir.divarfiling.mobile.feature.extract.components.ExtractSectionCard
import ir.divarfiling.mobile.core.design.components.DfSheetActions
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold
import ir.divarfiling.mobile.core.design.components.DfTextField
import ir.divarfiling.mobile.feature.crm.components.TodayFilterChip
import ir.divarfiling.mobile.feature.crm.components.TodayFilterTab
import ir.divarfiling.mobile.feature.crm.components.TodayFilters
import ir.divarfiling.mobile.feature.crm.components.TodayHeader
import ir.divarfiling.mobile.feature.ai.smartcommand.SmartCommandHost
import ir.divarfiling.mobile.feature.ai.smartcommand.SmartCommandProfileKey
import ir.divarfiling.mobile.feature.crm.components.TodayNewTaskFab
import ir.divarfiling.mobile.feature.crm.components.TodaySearchFilterPanel
import ir.divarfiling.mobile.feature.crm.components.TodayStatsRow
import ir.divarfiling.mobile.feature.crm.components.TodayTaskCard
import ir.divarfiling.mobile.feature.crm.components.CrmDealsIllustration
import ir.divarfiling.mobile.feature.crm.components.CrmHubFeatureCard
import ir.divarfiling.mobile.feature.crm.components.CrmHubFeatureCardSkeleton
import ir.divarfiling.mobile.feature.crm.components.CrmHubHeader
import ir.divarfiling.mobile.feature.crm.components.CrmHubStatChip
import ir.divarfiling.mobile.feature.crm.components.CrmPropertiesIllustration
import ir.divarfiling.mobile.feature.crm.components.CrmQuickAction
import ir.divarfiling.mobile.feature.crm.components.CrmQuickActionsBar
import ir.divarfiling.mobile.feature.crm.components.CrmTodayIllustration
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfColors
import ir.divarfiling.mobile.core.design.DfHaptics
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.DivarFilingTheme
import ir.divarfiling.mobile.feature.crm.components.CrmContactsIllustration
import ir.divarfiling.mobile.core.design.components.DfCardListSkeleton
import ir.divarfiling.mobile.core.design.components.DfCard
import ir.divarfiling.mobile.core.design.components.DfContactListSkeleton
import ir.divarfiling.mobile.core.design.components.DfEmptyState
import ir.divarfiling.mobile.core.design.components.DfEmptyVariant
import ir.divarfiling.mobile.core.design.components.DfErrorBanner
import ir.divarfiling.mobile.core.design.components.DfPullRefresh
import ir.divarfiling.mobile.core.design.components.DfScreenContainerColor
import ir.divarfiling.mobile.core.design.components.DfStatChip
import ir.divarfiling.mobile.core.design.components.DfTopBar
import ir.divarfiling.mobile.core.network.ContactDto
import ir.divarfiling.mobile.core.network.ReminderDto
import ir.divarfiling.mobile.core.network.TodayItemDto

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactsScreen(
    onBack: (() -> Unit)? = null,
    onContactClick: (Long) -> Unit = {},
    onPropertyClick: (Long) -> Unit = {},
    onContactSuggest: (Long) -> Unit = {},
    onNavigateNotifications: () -> Unit = {},
    onNavigateSettings: () -> Unit = {},
    onNavigateWebBridge: (String) -> Unit = {},
    onNavigateImport: (() -> Unit)? = null,
    onNavigateDuplicates: (() -> Unit)? = null,
    onSmartCommandNavigateToday: () -> Unit = {},
    onSmartCommandNavigateProperties: () -> Unit = {},
    viewModel: ContactsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var priorityFilter by remember { mutableStateOf(ContactsFilters.ALL_PRIORITIES) }
    var statusFilter by remember { mutableStateOf(ContactsFilters.ALL_STATUSES) }
    var typeFilter by remember(state.customerTypeFilter) {
        mutableStateOf(state.customerTypeFilter ?: ContactsFilters.ALL_TYPES)
    }
    var quickFilter by remember { mutableStateOf(ContactsFilters.QuickFilter.ALL) }
    var showSaveFilterDialog by remember { mutableStateOf(false) }
    var saveFilterName by remember { mutableStateOf("") }
    var showCreateMenu by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val snackbar = remember { SnackbarHostState() }
    val haptics = DfHaptics.rememberPerformer()
    val ownerMode = state.customerTypeFilter == "مالک"
    val hasSavableCriteria = state.query.isNotBlank() ||
        (state.statusFilter?.isNotBlank() == true) ||
        (state.customerTypeFilter?.isNotBlank() == true)

    LaunchedEffect(state.exportMessage, state.error, state.successMessage) {
        state.exportMessage?.let {
            snackbar.showSnackbar(it)
            viewModel.clearExportMessage()
        }
        state.error?.let { snackbar.showSnackbar(it) }
        state.successMessage?.let {
            snackbar.showSnackbar(it)
            viewModel.clearSuccessMessage()
        }
    }

    LaunchedEffect(state.webBridgeUrl) {
        state.webBridgeUrl?.let {
            onNavigateWebBridge(it)
            viewModel.consumeWebBridge()
        }
    }

    LaunchedEffect(state.customerTypeFilter, state.statusFilter) {
        typeFilter = state.customerTypeFilter ?: ContactsFilters.ALL_TYPES
        statusFilter = state.statusFilter ?: ContactsFilters.ALL_STATUSES
    }

    LaunchedEffect(state.archiveScope) {
        quickFilter = ContactsFilters.QuickFilter.ALL
    }

    val statusForFilter = remember(statusFilter) {
        if (statusFilter == ContactsFilters.ALL_STATUSES) null else statusFilter
    }

    val filteredContacts = remember(
        state.contacts,
        priorityFilter,
        statusFilter,
        typeFilter,
        state.query,
        quickFilter,
    ) {
        ContactsFilters.filterContacts(
            contacts = state.contacts,
            priorityFilter = priorityFilter,
            statusFilter = statusForFilter,
            typeFilter = typeFilter,
            localQuery = state.query,
            quickFilter = quickFilter,
        )
    }

    val hasActiveListFilters = state.query.isNotBlank() ||
        quickFilter != ContactsFilters.QuickFilter.ALL ||
        priorityFilter != ContactsFilters.ALL_PRIORITIES ||
        statusFilter != ContactsFilters.ALL_STATUSES ||
        typeFilter != ContactsFilters.ALL_TYPES
    val exportFilterSummary = remember(
        state.query,
        quickFilter,
        priorityFilter,
        statusFilter,
        typeFilter,
    ) {
        buildList {
            if (state.query.isNotBlank()) add("جستجو")
            when (quickFilter) {
                ContactsFilters.QuickFilter.FOLLOW_UP -> add("در پیگیری")
                ContactsFilters.QuickFilter.NEW -> add("سرنخ جدید")
                ContactsFilters.QuickFilter.TODAY -> add("به‌روز امروز")
                ContactsFilters.QuickFilter.ALL -> Unit
            }
            if (statusFilter != ContactsFilters.ALL_STATUSES) add(statusFilter)
            if (typeFilter != ContactsFilters.ALL_TYPES) add(typeFilter)
            if (priorityFilter != ContactsFilters.ALL_PRIORITIES) add(priorityFilter)
        }.joinToString(" · ").ifBlank { null }
    }

    if (showSaveFilterDialog) {
        DfModalBottomSheet(
            onDismissRequest = {
                showSaveFilterDialog = false
                saveFilterName = ""
            },
        ) {
            DfSheetScaffold(
                title = "ذخیره فیلتر",
                subtitle = "این ترکیب جستجو و فیلتر را برای استفاده بعدی نگه دارید",
                sectionLabel = "CRM",
                icon = DfIcons.Filter,
                onClose = {
                    showSaveFilterDialog = false
                    saveFilterName = ""
                },
                bodyHeightFraction = 0.42f,
                footer = {
                    DfSheetActions(
                        primaryText = "ذخیره فیلتر",
                        onPrimary = {
                            viewModel.saveCurrentAsFilter(saveFilterName)
                            showSaveFilterDialog = false
                            saveFilterName = ""
                        },
                        primaryEnabled = saveFilterName.trim().isNotBlank(),
                        onSecondary = {
                            showSaveFilterDialog = false
                            saveFilterName = ""
                        },
                    )
                },
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = FilingChrome.shape,
                    color = FilingChrome.surface(),
                    border = FilingChrome.border(),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                    ) {
                        Text(
                            text = "نام فیلتر",
                            style = AppTypography.cardTitle,
                            fontWeight = FontWeight.Bold,
                            color = DfThemeColors.textPrimary(),
                        )
                        DfTextField(
                            value = saveFilterName,
                            onValueChange = { saveFilterName = it },
                            label = null,
                            placeholder = "مثلاً خریداران سعادت‌آباد",
                            singleLine = true,
                        )
                        exportFilterSummary?.let { summary ->
                            Text(
                                text = "شامل: $summary",
                                style = AppTypography.meta,
                                color = DfThemeColors.textMuted(),
                            )
                        }
                    }
                }
            }
        }
    }

    LaunchedEffect(listState, state.hasMore, state.isLoadingMore, state.isLoading) {
        snapshotFlow {
            val info = listState.layoutInfo
            val lastVisible = info.visibleItemsInfo.lastOrNull()?.index ?: 0
            lastVisible >= info.totalItemsCount - 4
        }.collect { nearEnd ->
            if (nearEnd && state.hasMore && !state.isLoadingMore && !state.isLoading) {
                viewModel.loadMore()
            }
        }
    }

    if (state.showBulkConfirm) {
        val eligibleCount = state.bulkConfirmEligibleCount
        val legacyRestoreCount = state.selectedContactIds.count { id ->
            state.contacts.find { it.id == id }?.let(CrmConstants::needsLegacyRestoreStatus) == true
        }
        when (state.bulkConfirmAction) {
            ContactBulkConfirmAction.RESTORE -> {
                ContactBulkRestoreSheet(
                    eligibleCount = eligibleCount,
                    legacyCount = legacyRestoreCount,
                    restoreStatus = state.bulkRestoreStatus,
                    isSubmitting = state.bulkSubmitting,
                    onStatusChange = viewModel::onBulkRestoreStatusChange,
                    onConfirm = viewModel::confirmBulkRestore,
                    onDismiss = viewModel::dismissBulkConfirm,
                )
            }
            ContactBulkConfirmAction.ARCHIVE -> {
                ContactBulkArchiveSheet(
                    eligibleCount = eligibleCount,
                    reason = state.bulkArchiveReason,
                    scopeHint = if (state.archiveScope == ContactArchiveScope.ALL) {
                        "فقط مخاطبین جاری (غیربایگانی) در انتخاب، بایگانی می‌شوند."
                    } else {
                        "مخاطبین از فهرست جاری خارج می‌شوند اما اطلاعاتشان حفظ می‌شود."
                    },
                    isSubmitting = state.bulkSubmitting,
                    onReasonChange = viewModel::onBulkArchiveReasonChange,
                    onConfirm = viewModel::confirmBulkArchive,
                    onDismiss = viewModel::dismissBulkConfirm,
                )
            }
            null -> Unit
        }
    }

    if (state.showArchiveDueSheet) {
        DfModalBottomSheet(onDismissRequest = viewModel::dismissArchiveDueSheet) {
            ArchiveReactivationDueSheet(
                title = "سررسید بازبینی",
                subtitle = state.archiveDueTargetLabel.ifBlank { "مخاطب بایگانی" },
                reactivationDueJalali = state.archiveDueJalali,
                isSubmitting = state.archiveDueSubmitting,
                onDueChange = viewModel::onArchiveDueJalaliChange,
                onSave = viewModel::saveArchiveDue,
                onClear = viewModel::clearArchiveDue,
                onDismiss = viewModel::dismissArchiveDueSheet,
            )
        }
    }

    Scaffold(
        containerColor = DfScreenContainerColor,
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            if (state.selectMode && state.selectedContactIds.isNotEmpty()) {
                val selectedCount = state.selectedContactIds.size
                when (state.archiveScope) {
                    ContactArchiveScope.ARCHIVED -> {
                        ContactsSelectionBar(
                            selectedCount = selectedCount,
                            primaryText = "بازیابی انتخاب‌شده‌ها",
                            onPrimary = viewModel::requestBulkRestoreConfirm,
                            onCancel = viewModel::toggleSelectMode,
                            enabled = !state.bulkSubmitting,
                            modifier = Modifier
                                .navigationBarsPadding()
                                .padding(AppSpacing.md),
                        )
                    }
                    ContactArchiveScope.ALL -> {
                        ContactsSelectionBar(
                            selectedCount = selectedCount,
                            primaryText = "بازیابی بایگانی‌ها",
                            onPrimary = viewModel::requestBulkRestoreConfirm,
                            secondaryText = "بایگانی جاری‌ها",
                            onSecondary = viewModel::requestBulkArchiveConfirm,
                            onCancel = viewModel::toggleSelectMode,
                            enabled = !state.bulkSubmitting,
                            modifier = Modifier
                                .navigationBarsPadding()
                                .padding(AppSpacing.md),
                        )
                    }
                    else -> {
                        ContactsSelectionBar(
                            selectedCount = selectedCount,
                            primaryText = "بایگانی انتخاب‌شده‌ها",
                            onPrimary = viewModel::requestBulkArchiveConfirm,
                            onCancel = viewModel::toggleSelectMode,
                            enabled = !state.bulkSubmitting,
                            modifier = Modifier
                                .navigationBarsPadding()
                                .padding(AppSpacing.md),
                        )
                    }
                }
            }
        },

    ) { padding ->
        val listBottomPad = AppSpacing.lg
        DfPullRefresh(
            isRefreshing = state.isRefreshing,
            onRefresh = viewModel::refresh,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding)
                .statusBarsPadding(),
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = listBottomPad),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.cardGap),
            ) {
                item {
                    ContactsHeader(
                        userName = state.userName,
                        notificationCount = state.notificationBadgeCount,
                        onNotificationsClick = onNavigateNotifications,
                        onMenuClick = onNavigateSettings,
                        onBack = onBack,
                        subtitle = buildString {
                            val totalLabel = state.contactsTotal.takeIf { it > 0 } ?: filteredContacts.size
                            append(DateUtils.toPersianDigits(totalLabel.toString()))
                            append(" مخاطب")
                            when (state.archiveScope) {
                                ContactArchiveScope.ARCHIVED -> append(" بایگانی")
                                ContactArchiveScope.ALL -> append(" (همه)")
                                else -> append(" جاری")
                            }
                            if (hasActiveListFilters) append(" · فیلترشده")
                        },
                    )
                }
                item {
                    SmartCommandHost(
                        profile = SmartCommandProfileKey.CONTACTS,
                        onNavigateContact = onContactClick,
                        onNavigateProperty = onPropertyClick,
                        onNavigateTodayContext = onSmartCommandNavigateToday,
                        onNavigatePropertiesContext = onSmartCommandNavigateProperties,
                    )
                }
                if (ownerMode) {
                    item {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = AppSpacing.screenHorizontal),
                            shape = FilingChrome.shape,
                            color = DfThemeColors.info().copy(alpha = 0.08f),
                            border = BorderStroke(0.7.dp, DfThemeColors.info().copy(alpha = 0.20f)),
                            shadowElevation = 0.dp,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = DfIcons.KeyRound,
                                    contentDescription = null,
                                    tint = DfThemeColors.info(),
                                    modifier = Modifier.size(18.dp),
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(
                                        "نمای مالکین",
                                        style = AppTypography.cardTitle,
                                        fontWeight = FontWeight.Bold,
                                        color = DfThemeColors.textPrimary(),
                                    )
                                    Text(
                                        "فقط مخاطب‌هایی با نقش مالک در این فهرست نمایش داده می‌شوند.",
                                        style = AppTypography.meta,
                                        color = DfThemeColors.textMuted(),
                                    )
                                }
                            }
                        }
                    }
                }
                item {
                    ContactsArchiveScopeBar(
                        selected = state.archiveScope,
                        onSelect = viewModel::onArchiveScopeChange,
                    )
                }
                if (state.archiveScope == ContactArchiveScope.ARCHIVED) {
                    state.archiveKpi?.let { kpi ->
                        item {
                            ArchiveSmartKpiGrid(
                                kpi = kpi,
                                selectedFilter = state.archiveDueFilter,
                                onFilterSelect = viewModel::onArchiveDueFilterChange,
                            )
                        }
                    }
                    item {
                        ArchiveDueFilterStrip(
                            selectedFilter = state.archiveDueFilter,
                            onFilterSelect = viewModel::onArchiveDueFilterChange,
                        )
                    }
                }
                if (state.archiveScope == ContactArchiveScope.ACTIVE) {
                    item {
                        ContactsStatsRow(
                            todayCount = ContactsFilters.todayCount(state.contacts),
                            newCount = ContactsFilters.newCount(state.contacts),
                            followUpCount = ContactsFilters.followUpCount(state.contacts),
                            totalCount = ContactsFilters.totalCount(state.contacts),
                            selectedFilter = quickFilter,
                            onFilterSelect = { quickFilter = it },
                        )
                    }
                }
                item {
                    ContactsSearchFilterPanel(
                        query = state.query,
                        onQueryChange = viewModel::onQueryChange,
                        onSearch = viewModel::search,
                        priorities = ContactsFilters.uniquePriorities(state.contacts),
                        statuses = ContactsFilters.uniqueStatuses(state.contacts),
                        types = ContactsFilters.uniqueTypes(state.contacts),
                        selectedPriority = priorityFilter,
                        selectedStatus = statusFilter,
                        selectedType = typeFilter,
                        onPriorityChange = { priorityFilter = it },
                        onStatusChange = { status ->
                            if (status == CrmConstants.LEGACY_ARCHIVE_STATUS) {
                                statusFilter = ContactsFilters.ALL_STATUSES
                                quickFilter = ContactsFilters.QuickFilter.ALL
                                viewModel.onArchiveScopeChange(ContactArchiveScope.ARCHIVED)
                            } else {
                                statusFilter = status
                                quickFilter = ContactsFilters.QuickFilter.ALL
                                viewModel.onStatusFilterChange(
                                    if (status == ContactsFilters.ALL_STATUSES) null else status,
                                )
                                viewModel.search()
                            }
                        },
                        onTypeChange = { type ->
                            typeFilter = type
                            viewModel.onCustomerTypeFilterChange(
                                if (type == ContactsFilters.ALL_TYPES) null else type,
                            )
                        },
                    )
                }
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = AppSpacing.screenHorizontal),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        DfExtendedFab(
                            text = if (ownerMode) "مالک جدید" else "مخاطب جدید",
                            icon = DfIcons.UserPlus,
                            onClick = { showCreateMenu = true },
                        )
                    }
                }
                if (hasSavableCriteria) {
                    item {
                        Surface(
                            onClick = { showSaveFilterDialog = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = AppSpacing.screenHorizontal),
                            shape = FilingChrome.shapeSmall,
                            color = DfThemeColors.primary().copy(alpha = 0.08f),
                            border = BorderStroke(0.7.dp, DfThemeColors.primary().copy(alpha = 0.18f)),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = DfIcons.Filter,
                                    contentDescription = null,
                                    tint = DfThemeColors.primary(),
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = "ذخیره فیلتر فعلی",
                                    style = AppTypography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = DfThemeColors.primary(),
                                )
                            }
                        }
                    }
                }
                item {
                    ContactsToolsPanel(
                        onDownloadTemplate = { if (onNavigateImport != null) onNavigateImport() else viewModel.openContactImportTemplateBridge() },
                        onBulkImport = { if (onNavigateImport != null) onNavigateImport() else viewModel.openContactImportBridge() },
                        onExportClick = viewModel::openExportSheet,
                        exportPreviewCount = filteredContacts.size,
                        hasActiveFilters = hasActiveListFilters,
                        onDuplicatesClick = onNavigateDuplicates,
                    )
                }
                if (state.savedFilters.isNotEmpty()) {
                    item {
                        SavedFiltersChipRow(
                            filters = state.savedFilters,
                            activeId = state.activeSavedFilterId,
                            onSelect = { filter ->
                                viewModel.applySavedFilter(filter)
                                statusFilter = filter.resolvedParams["status"]
                                    ?: ContactsFilters.ALL_STATUSES
                                typeFilter = filter.resolvedParams["customer_type"]
                                    ?: ContactsFilters.ALL_TYPES
                                quickFilter = ContactsFilters.QuickFilter.ALL
                            },
                            onPin = viewModel::pinSavedFilter,
                            onDelete = viewModel::deleteSavedFilter,
                            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                        )
                    }
                }
                state.error?.let { error ->
                    item {
                        DfErrorBanner(
                            error,
                            onRetry = viewModel::refresh,
                            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                        )
                    }
                }
                if (state.isLoading && state.contacts.isEmpty()) {
                    item {
                        DfContactListSkeleton(
                            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                        )
                    }
                } else if (!state.isLoading && filteredContacts.isEmpty() && state.error == null) {
                    item {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = AppSpacing.screenHorizontal),
                            shape = FilingChrome.shape,
                            color = FilingChrome.surface(),
                            border = FilingChrome.border(),
                            shadowElevation = FilingChrome.elevation,
                        ) {
                            DfEmptyState(
                                title = if (state.contacts.isEmpty()) {
                                    when (state.archiveScope) {
                                        ContactArchiveScope.ARCHIVED -> "هنوز مخاطبی بایگانی نشده"
                                        ContactArchiveScope.ALL -> if (ownerMode) "مالکی ثبت نشده" else "مخاطبی ثبت نشده"
                                        else -> if (ownerMode) "اولین مالک را ثبت کنید" else "اولین مخاطب را ثبت کنید"
                                    }
                                } else {
                                    "نتیجه‌ای با این فیلتر نیست"
                                },
                                subtitle = if (state.contacts.isEmpty()) {
                                    when (state.archiveScope) {
                                        ContactArchiveScope.ARCHIVED ->
                                            "مخاطبین بایگانی‌شده اینجا نمایش داده می‌شوند"
                                        ContactArchiveScope.ALL ->
                                            "فهرست کامل مخاطبین جاری و بایگانی"
                                        else -> if (ownerMode) {
                                            "مالک را برای اتصال به فایل شخصی اضافه کنید"
                                        } else {
                                            "با دکمه پایین صفحه شروع کنید"
                                        }
                                    }
                                } else {
                                    "فیلترها یا جستجو را تغییر دهید"
                                },
                                variant = if (state.contacts.isEmpty()) DfEmptyVariant.Empty else DfEmptyVariant.NoResults,
                                actionLabel = if (
                                    !hasActiveListFilters &&
                                    state.archiveScope == ContactArchiveScope.ACTIVE
                                ) {
                                    if (ownerMode) "مالک جدید" else "مخاطب جدید"
                                } else {
                                    null
                                },
                                onAction = if (
                                    !hasActiveListFilters &&
                                    state.archiveScope == ContactArchiveScope.ACTIVE
                                ) {
                                    { showCreateMenu = true }
                                } else {
                                    null
                                },
                                modifier = Modifier.padding(vertical = AppSpacing.sm),
                            )
                        }
                    }
                } else if (filteredContacts.isNotEmpty()) {
                    item {
                        ContactsListSectionHeader(
                            count = state.contactsTotal.takeIf { it > 0 } ?: filteredContacts.size,
                            selectMode = state.selectMode,
                            onToggleSelectMode = viewModel::toggleSelectMode,
                        )
                    }
                    items(
                        items = filteredContacts,
                        key = { it.id },
                    ) { contact ->
                        ContactListCard(
                            contact = contact,
                            onClick = {
                                if (!state.selectMode) onContactClick(contact.id)
                            },
                            onSuggestClick = if (
                                !contact.isArchived &&
                                CrmConstants.isMatchEligible(contact.customerType)
                            ) {
                                { onContactSuggest(contact.id) }
                            } else {
                                null
                            },
                            onCallClick = {
                                contact.phone?.let { phone ->
                                    haptics.tick()
                                    runCatching {
                                        context.startActivity(
                                            Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone")),
                                        )
                                    }
                                }
                            },
                            onSmsClick = {
                                contact.phone?.let { phone ->
                                    DossierShareActions.openSms(
                                        context,
                                        DossierShareActions.greetingForContact(contact.fullName),
                                        phone,
                                    )
                                }
                            },
                            onWhatsAppClick = {
                                contact.phone?.let { phone ->
                                    DossierShareActions.openWhatsApp(
                                        context,
                                        DossierShareActions.greetingForContact(contact.fullName),
                                        phone,
                                    )
                                }
                            },
                            selectionMode = state.selectMode,
                            selected = contact.id in state.selectedContactIds,
                            onToggleSelect = { viewModel.toggleContactSelected(contact.id) },
                            onArchiveDueClick = if (contact.isArchived && !state.selectMode) {
                                { viewModel.openArchiveDueSheet(contact) }
                            } else {
                                null
                            },
                            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                        )
                    }
                    if (state.isLoadingMore || state.hasMore) {
                        item {
                            Surface(
                                onClick = {
                                    if (!state.isLoadingMore && state.hasMore) {
                                        viewModel.loadMore()
                                    }
                                },
                                enabled = !state.isLoadingMore && state.hasMore,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = AppSpacing.screenHorizontal)
                                    .padding(top = AppSpacing.xxs),
                                shape = FilingChrome.shapeSmall,
                                color = FilingChrome.surface(),
                                border = FilingChrome.border(emphasized = !state.isLoadingMore),
                                shadowElevation = FilingChrome.elevation,
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 13.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    if (state.isLoadingMore) {
                                        CircularProgressIndicator(
                                            modifier = Modifier
                                                .padding(end = 8.dp)
                                                .size(16.dp),
                                            strokeWidth = 2.dp,
                                            color = DfThemeColors.primary(),
                                        )
                                    }
                                    Text(
                                        text = if (state.isLoadingMore) {
                                            "در حال بارگذاری…"
                                        } else {
                                            "بارگذاری بیشتر"
                                        },
                                        style = AppTypography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = DfThemeColors.primary(),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    DfMoreActionsSheet(
        visible = showCreateMenu,
        onDismiss = { showCreateMenu = false },
        title = if (ownerMode) "مالک جدید" else "مخاطب جدید",
        subtitle = "نقش مخاطب را انتخاب کنید یا ثبت سریع را شروع کنید",
        sectionLabel = "CRM",
        icon = DfIcons.UserPlus,
        actions = buildList {
            add(
                DfMoreAction(
                    label = "ثبت سریع",
                    onClick = {
                        viewModel.toggleQuickLead(true, if (ownerMode) "مالک" else "سرنخ")
                    },
                    icon = DfIcons.UserPlus,
                ),
            )
            add(DfMoreAction("خریدار", { viewModel.toggleQuickLead(true, "خریدار") }, DfIcons.Handshake))
            add(DfMoreAction("فروشنده", { viewModel.toggleQuickLead(true, "فروشنده") }, DfIcons.Tag))
            add(DfMoreAction("مالک", { viewModel.toggleQuickLead(true, "مالک") }, DfIcons.KeyRound))
            add(DfMoreAction("مستاجر", { viewModel.toggleQuickLead(true, "مستاجر") }, DfIcons.Bed))
            add(DfMoreAction("موجر", { viewModel.toggleQuickLead(true, "موجر") }, DfIcons.Home))
            add(DfMoreAction("سازنده", { viewModel.toggleQuickLead(true, "سازنده") }, DfIcons.Building))
            add(DfMoreAction("سرمایه‌گذار", { viewModel.toggleQuickLead(true, "سرمایه‌گذار") }, DfIcons.Coins))
            add(DfMoreAction("سرنخ", { viewModel.toggleQuickLead(true, "سرنخ") }, DfIcons.Sparkles))
            add(DfMoreAction("متقاضی خرید", { viewModel.toggleQuickLead(true, "متقاضی خرید") }, DfIcons.Handshake))
            add(DfMoreAction("متقاضی اجاره", { viewModel.toggleQuickLead(true, "متقاضی اجاره") }, DfIcons.Bed))
            add(DfMoreAction("فروشنده ملک", { viewModel.toggleQuickLead(true, "فروشنده ملک") }, DfIcons.Tag))
            add(DfMoreAction("اشخاص حقوقی", { viewModel.toggleQuickLead(true, "اشخاص حقوقی") }, DfIcons.Briefcase))
            add(
                DfMoreAction(
                    label = "ورود گروهی از فایل",
                    onClick = { if (onNavigateImport != null) onNavigateImport() else viewModel.openContactImportBridge() },
                    icon = DfIcons.Upload,
                ),
            )
        },
    )

    if (state.showQuickLead) {
        DfModalBottomSheet(
            onDismissRequest = { viewModel.toggleQuickLead(false) },
            dismissOnScrimOrSwipe = false,
        ) {
            ContactQuickLeadSheet(
                name = state.leadName,
                phone = state.leadPhone,
                customerType = state.leadCustomerType,
                gender = state.leadGender.ifBlank { "male" },
                source = state.leadSource,
                status = state.leadStatus,
                priority = state.leadPriority,
                tags = state.leadTags,
                notes = state.leadNotes,
                email = state.leadEmail,
                city = state.leadCity,
                district = state.leadDistrict,
                job = state.leadJob,
                companyName = state.leadCompanyName,
                nationalId = state.leadNationalId,
                leaseDeadline = state.leadLeaseDeadline,
                money = state.leadMoney,
                prefs = state.leadPrefs,
                builder = state.leadBuilder,
                matchingTolerancePercent = state.leadMatchingTolerance,
                activeChannels = state.leadActiveChannels,
                socialLinks = state.leadSocialLinks,
                catalogNeighborhoods = state.leadDatasetNeighborhoods,
                catalogStreets = state.leadDatasetStreets,
                isSubmitting = state.isSubmitting,
                onNameChange = viewModel::onLeadNameChange,
                onPhoneChange = viewModel::onLeadPhoneChange,
                onCustomerTypeChange = viewModel::onLeadCustomerTypeChange,
                onGenderChange = viewModel::onLeadGenderChange,
                onSourceChange = viewModel::onLeadSourceChange,
                onStatusChange = viewModel::onLeadStatusChange,
                onPriorityChange = viewModel::onLeadPriorityChange,
                onTagsChange = viewModel::onLeadTagsChange,
                onNotesChange = viewModel::onLeadNotesChange,
                onEmailChange = viewModel::onLeadEmailChange,
                onCityChange = viewModel::onLeadCityChange,
                onDistrictChange = viewModel::onLeadDistrictChange,
                onJobChange = viewModel::onLeadJobChange,
                onCompanyNameChange = viewModel::onLeadCompanyNameChange,
                onNationalIdChange = viewModel::onLeadNationalIdChange,
                onLeaseDeadlineChange = viewModel::onLeadLeaseDeadlineChange,
                onBudgetMinChange = viewModel::onLeadBudgetMinChange,
                onBudgetMaxChange = viewModel::onLeadBudgetMaxChange,
                onDepositMinChange = viewModel::onLeadDepositMinChange,
                onDepositMaxChange = viewModel::onLeadDepositMaxChange,
                onRentMinChange = viewModel::onLeadRentMinChange,
                onRentMaxChange = viewModel::onLeadRentMaxChange,
                onPropertyTypeChange = viewModel::onLeadPropertyTypeChange,
                onPropertyTypesChange = viewModel::onLeadPropertyTypesChange,
                onRoomsChange = viewModel::onLeadRoomsChange,
                onRoomsMinChange = viewModel::onLeadRoomsMinChange,
                onRoomsMaxChange = viewModel::onLeadRoomsMaxChange,
                onMinAreaChange = viewModel::onLeadMinAreaChange,
                onMaxAreaChange = viewModel::onLeadMaxAreaChange,
                onAreasChange = viewModel::onLeadAreasChange,
                onStreetsChange = viewModel::onLeadStreetsChange,
                onYearMinChange = viewModel::onLeadYearMinChange,
                onYearMaxChange = viewModel::onLeadYearMaxChange,
                onFloorMinChange = viewModel::onLeadFloorMinChange,
                onFloorMaxChange = viewModel::onLeadFloorMaxChange,
                onWantParkingChange = viewModel::onLeadWantParkingChange,
                onWantStorageChange = viewModel::onLeadWantStorageChange,
                onWantElevatorChange = viewModel::onLeadWantElevatorChange,
                onBuilderBuyBudgetMinChange = viewModel::onLeadBuilderBuyBudgetMinChange,
                onBuilderBuyBudgetMaxChange = viewModel::onLeadBuilderBuyBudgetMaxChange,
                onBuilderBuyMinAreaChange = viewModel::onLeadBuilderBuyMinAreaChange,
                onBuilderBuyMaxAreaChange = viewModel::onLeadBuilderBuyMaxAreaChange,
                onBuilderBuyAreasChange = viewModel::onLeadBuilderBuyAreasChange,
                onBuilderBuyTypesChange = viewModel::onLeadBuilderBuyTypesChange,
                onMatchingToleranceChange = viewModel::onLeadMatchingToleranceChange,
                onToggleChannel = viewModel::onLeadToggleChannel,
                onSocialLinkChange = viewModel::onLeadSocialLinkChange,
                onSubmit = viewModel::submitQuickLead,
                onDismiss = { viewModel.toggleQuickLead(false) },
            )
        }
    }

    if (state.showExportSheet) {
        DfModalBottomSheet(onDismissRequest = viewModel::dismissExportSheet) {
            ContactsExportSheet(
                exportCount = filteredContacts.size,
                hasActiveFilters = hasActiveListFilters,
                filterSummary = exportFilterSummary,
                isExporting = state.isExporting,
                onSelect = { format -> viewModel.exportContacts(context, format) },
                onDismiss = viewModel::dismissExportSheet,
            )
        }
    }

    ExportSecurityGate(
        visible = state.showExportSecuritySheet,
        exportLabel = "مخاطبین",
        onVerified = { viewModel.onExportSecurityCompleted(context) },
        onDismiss = viewModel::dismissExportSecuritySheet,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayScreen(
    onBack: (() -> Unit)? = null,
    onContactClick: (Long) -> Unit = {},
    onPropertyClick: (Long) -> Unit = {},
    onSmartCommandNavigateContacts: () -> Unit = {},
    onSmartCommandNavigateProperties: () -> Unit = {},
    viewModel: TodayViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val haptics = DfHaptics.rememberPerformer()
    var selectedTab by remember { mutableStateOf(TodayFilterTab.All) }
    var showDoneSummary by remember { mutableStateOf(false) }

    LaunchedEffect(state.successMessage, state.error) {
        state.successMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessage()
        }
        state.error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    val filterChips = state.data?.let { today ->
        buildList {
            add(
                TodayFilterChip(
                    TodayFilterTab.All,
                    "همه",
                    TodayFilters.todayCount(today),
                    DfIcons.ListTodo,
                ),
            )
            add(
                TodayFilterChip(
                    TodayFilterTab.Overdue,
                    "معوق",
                    TodayFilters.overdueCount(today),
                    DfIcons.Clock,
                ),
            )
            if (TodayFilters.canFilterByDone(today)) {
                add(
                    TodayFilterChip(
                        TodayFilterTab.Done,
                        "انجام‌شده",
                        TodayFilters.doneCount(today),
                        DfIcons.CircleCheck,
                    ),
                )
            }
            add(
                TodayFilterChip(
                    TodayFilterTab.Reminders,
                    "یادآورها",
                    TodayFilters.remindersCount(today),
                    DfIcons.Bell,
                ),
            )
        }
    } ?: emptyList()

    val today = state.data
    val activeTab = when {
        today != null &&
            selectedTab == TodayFilterTab.Done &&
            !TodayFilters.canFilterByDone(today) -> TodayFilterTab.All
        else -> selectedTab
    }
    val implicitDoneSummary = today != null &&
        selectedTab == TodayFilterTab.Done &&
        !TodayFilters.canFilterByDone(today) &&
        TodayFilters.doneCount(today) > 0

    val displayedEntries = today?.let { data ->
        TodayFilters.filterEntries(data, activeTab, state.query)
    } ?: emptyList()

    Scaffold(
        containerColor = DfScreenContainerColor,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            TodayNewTaskFab(onClick = { viewModel.toggleNewTaskSheet(true) })
        },
    ) { padding ->
        DfPullRefresh(
            isRefreshing = state.isRefreshing,
            onRefresh = viewModel::refresh,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding)
                .statusBarsPadding(),
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = AppSpacing.listScrollBelowExtendedFab),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.cardGap),
            ) {
                item {
                    TodayHeader(onBack = onBack)
                }
                item {
                    SmartCommandHost(
                        profile = SmartCommandProfileKey.TODAY,
                        onNavigateContact = onContactClick,
                        onNavigateProperty = onPropertyClick,
                        onNavigateTodayContext = { },
                        onNavigateContactsContext = onSmartCommandNavigateContacts,
                        onNavigatePropertiesContext = onSmartCommandNavigateProperties,
                    )
                }
                state.error?.let { error ->
                    item {
                        DfErrorBanner(
                            error,
                            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                        )
                    }
                }
                if (state.isLoading && state.data == null) {
                    item {
                        DfCardListSkeleton(
                            count = 4,
                            itemHeight = 120.dp,
                            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                        )
                    }
                }
                state.data?.let { today ->
                    item {
                        TodayStatsRow(
                            todayCount = TodayFilters.todayCount(today),
                            doneCount = TodayFilters.doneCount(today),
                            overdueCount = TodayFilters.overdueCount(today),
                            selectedTab = activeTab,
                            onTodayClick = {
                                showDoneSummary = false
                                selectedTab = TodayFilterTab.All
                            },
                            onDoneClick = {
                                if (TodayFilters.canFilterByDone(today)) {
                                    showDoneSummary = false
                                    selectedTab = TodayFilterTab.Done
                                } else if (TodayFilters.doneCount(today) > 0) {
                                    showDoneSummary = true
                                    selectedTab = TodayFilterTab.All
                                }
                            },
                            onOverdueClick = {
                                showDoneSummary = false
                                selectedTab = TodayFilterTab.Overdue
                            },
                        )
                    }
                    item {
                        TodaySearchFilterPanel(
                            query = state.query,
                            onQueryChange = viewModel::onQueryChange,
                            chips = filterChips,
                            selectedTab = activeTab,
                            onTabSelected = {
                                showDoneSummary = false
                                selectedTab = it
                            },
                        )
                    }
                    if (showDoneSummary || implicitDoneSummary) {
                        item {
                            val doneCount = TodayFilters.doneCount(today)
                            DfEmptyState(
                                title = "${DateUtils.toPersianDigits(doneCount.toString())} کار امروز انجام شده",
                                subtitle = "کارهای تکمیل‌شده از صف امروز حذف می‌شوند و در این لیست نمایش داده نمی‌شوند.",
                                variant = DfEmptyVariant.Empty,
                                modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                            )
                        }
                    } else if (displayedEntries.isEmpty()) {
                        item {
                            DfEmptyState(
                                title = when {
                                    state.query.isNotBlank() -> "نتیجه‌ای یافت نشد"
                                    activeTab == TodayFilterTab.Overdue -> "کار معوقی ندارید"
                                    activeTab == TodayFilterTab.Done -> "کار تکمیل‌شده‌ای نیست"
                                    activeTab == TodayFilterTab.Reminders -> "یادآوری برای امروز نیست"
                                    else -> "امروز کاری ندارید"
                                },
                                subtitle = when {
                                    state.query.isNotBlank() -> "عبارت جستجو یا فیلتر را تغییر دهید"
                                    activeTab == TodayFilterTab.Overdue -> "برای مشاهده سایر پیگیری‌ها به همه کارها برگردید."
                                    activeTab == TodayFilterTab.Done -> "با انجام پیگیری‌ها، کارهای تکمیل‌شده اینجا نمایش داده می‌شوند."
                                    activeTab == TodayFilterTab.Reminders -> "یک یادآور برای پیگیری جدید ثبت کنید."
                                    else -> "پیگیری جدیدی برای امروز ثبت نشده"
                                },
                                variant = if (state.query.isNotBlank()) DfEmptyVariant.NoResults else DfEmptyVariant.Empty,
                                actionLabel = when {
                                    state.query.isNotBlank() -> "پاک کردن جستجو"
                                    activeTab == TodayFilterTab.Overdue || activeTab == TodayFilterTab.Done -> "همه کارها"
                                    else -> "ثبت یادآور"
                                },
                                onAction = {
                                    when {
                                        state.query.isNotBlank() -> viewModel.onQueryChange("")
                                        activeTab == TodayFilterTab.Overdue || activeTab == TodayFilterTab.Done -> {
                                            showDoneSummary = false
                                            selectedTab = TodayFilterTab.All
                                        }
                                        else -> viewModel.toggleNewTaskSheet(true)
                                    }
                                },
                                modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                            )
                        }
                    } else {
                        itemsIndexed(
                            items = displayedEntries,
                            key = { index, entry -> TodayFilters.entryStableKey(entry, index) },
                        ) { _, entry ->
                            TodayTaskCard(
                                item = entry.item,
                                isOverdue = entry.isOverdue,
                                isActionRunning = state.isActionRunning,
                                isCompleted = activeTab == TodayFilterTab.Done || entry.item.reminder?.done == true,
                                onCall = {
                                    entry.item.contact?.phone?.let { phone ->
                                        haptics.tick()
                                        runCatching {
                                            context.startActivity(
                                                Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone")),
                                            )
                                        }
                                    }
                                    entry.item.contact?.id?.let { viewModel.logCallActivity(it) }
                                },
                                onWhatsApp = {
                                    entry.item.contact?.phone?.let { phone ->
                                        val wa = phone.removePrefix("0")
                                        runCatching {
                                            context.startActivity(
                                                Intent(
                                                    Intent.ACTION_VIEW,
                                                    Uri.parse("https://wa.me/98$wa"),
                                                ),
                                            )
                                        }
                                    }
                                    entry.item.contact?.id?.let { viewModel.logWhatsAppActivity(it) }
                                },
                                onViewContact = { entry.item.contact?.id?.let(onContactClick) },
                                onComplete = {
                                    viewModel.completeTask(
                                        contactId = entry.item.contact?.id,
                                        reminderId = entry.item.reminder?.id,
                                    )
                                },
                                onPostpone = { days ->
                                    viewModel.postponeTask(
                                        contactId = entry.item.contact?.id,
                                        reminderId = entry.item.reminder?.id,
                                        days = days,
                                    )
                                },
                                modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                            )
                        }
                    }
                }
                if (state.data == null && !state.isLoading && state.error == null) {
                    item {
                        DfEmptyState(
                            title = "داده‌ای نیست",
                            subtitle = "با کشیدن صفحه به‌روزرسانی کنید",
                            variant = DfEmptyVariant.Empty,
                            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                        )
                    }
                }
            }
        }
    }

    if (state.showNewTaskSheet) {
        DfModalBottomSheet(onDismissRequest = { if (!state.isSubmittingTask) viewModel.toggleNewTaskSheet(false) },
            dismissOnScrimOrSwipe = !state.isSubmittingTask) {
            TodayNewTaskSheet(
                contacts = state.contactPicker,
                selectedContactId = state.newTaskContactId,
                title = state.newTaskTitle,
                dueMillis = state.newTaskDueMillis,
                isSubmitting = state.isSubmittingTask,
                onContactSelect = viewModel::onNewTaskContactSelect,
                onTitleChange = viewModel::onNewTaskTitleChange,
                onDueChange = viewModel::onNewTaskDueChange,
                onSubmit = viewModel::submitNewTask,
                onDismiss = { viewModel.toggleNewTaskSheet(false) },
            )
        }
    }
}

@Composable
fun CrmHubScreen(
    onBack: (() -> Unit)? = null,
    onContacts: () -> Unit,
    onToday: () -> Unit,
    onDeals: () -> Unit = {},
    onFinance: () -> Unit = onDeals,
    onProperties: () -> Unit = {},
    onOwners: () -> Unit = onContacts,
    onTemplates: () -> Unit = onContacts,
    onCalendar: () -> Unit = onToday,
    onQuickContact: () -> Unit = onContacts,
    onAutomation: (() -> Unit)? = null,
    onImport: (() -> Unit)? = null,
    viewModel: CrmHubViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val dealsValueLabel = if (state.dealsTotalValue > 0) {
        FormatUtils.formatPriceShort(state.dealsTotalValue) + " تومان"
    } else {
        "—"
    }
    val advisorIncomeLabel = if (state.advisorIncome > 0) {
        FormatUtils.formatPriceShort(state.advisorIncome) + " تومان"
    } else {
        "—"
    }

    DfPullRefresh(
        isRefreshing = state.isRefreshing,
        onRefresh = viewModel::refresh,
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = AppSpacing.xxl),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.cardGap),
        ) {
            item {
                CrmHubHeader(userName = state.userName, onBack = onBack)
            }

            item {
                CrmQuickActionsBar(
                    actions = listOf(
                        CrmQuickAction(
                            title = "مالکین",
                            iconRes = DfDecorIcons.Building,
                            onClick = onOwners,
                            tint = DfColors.Purple,
                            background = DfColors.PurpleContainer,
                        ),
                        CrmQuickAction(
                            title = "قالب‌ها",
                            iconRes = DfDecorIcons.StickyNote,
                            onClick = onTemplates,
                            tint = DfColors.Blue,
                            background = DfColors.BlueLight,
                        ),
                        CrmQuickAction(
                            title = "تقویم",
                            iconRes = DfDecorIcons.Calendar,
                            onClick = onCalendar,
                            tint = DfColors.Amber,
                            background = DfColors.AmberLight,
                        ),
                        CrmQuickAction(
                            title = "مخاطب",
                            iconRes = DfDecorIcons.ClipboardList,
                            onClick = onQuickContact,
                            tint = DfColors.Green,
                            background = DfColors.GreenLight,
                        ),
                    ),
                    modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                )
            }

            if (onAutomation != null || onImport != null) item {
                Row(Modifier.fillMaxWidth().padding(horizontal = AppSpacing.screenHorizontal), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    onAutomation?.let { action -> ir.divarfiling.mobile.core.design.components.DfFeatureAction("اتوماسیون", action,
                        Modifier.weight(1f), secondary = true, icon = DfIcons.Clock) }
                    onImport?.let { action -> ir.divarfiling.mobile.core.design.components.DfFeatureAction("ورود اطلاعات", action,
                        Modifier.weight(1f), secondary = true) }
                }
            }
            if (state.isLoading) {
                items(4) {
                    CrmHubFeatureCardSkeleton(
                        modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                    )
                }
            } else {
                item {
                    CrmHubFeatureCard(
                        title = "مخاطبین",
                        subtitle = "لیست کامل مشتریان و سرنخ‌های جدید",
                        iconRes = DfDecorIcons.Users,
                        tint = DfColors.Purple,
                        background = DfColors.PurpleContainer,
                        stats = listOf(
                            CrmHubStatChip("مخاطبین", state.contactsCount.toString(), iconRes = DfDecorIcons.Users),
                            CrmHubStatChip("سرنخ‌های جدید", state.newLeadsCount.toString(), icon = DfIcons.UserPlus),
                        ),
                        onClick = onContacts,
                        modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                        illustration = {
                            CrmContactsIllustration(
                                tint = DfColors.Purple,
                                background = DfColors.PurpleContainer,
                            )
                        },
                    )
                }
                item {
                    CrmHubFeatureCard(
                        title = "کارهای امروز",
                        subtitle = "پیگیری‌های امروز و معوق",
                        iconRes = DfDecorIcons.ListTodo,
                        tint = DfColors.Blue,
                        background = DfColors.BlueLight,
                        stats = listOf(
                            CrmHubStatChip("کارهای امروز", state.todayTasksCount.toString(), iconRes = DfDecorIcons.ListTodo),
                            CrmHubStatChip("معوق", state.overdueCount.toString(), icon = DfIcons.Clock),
                        ),
                        onClick = onToday,
                        modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                        illustration = {
                            CrmTodayIllustration(
                                tint = DfColors.Blue,
                                background = DfColors.BlueLight,
                            )
                        },
                    )
                }
                item {
                    CrmHubFeatureCard(
                        title = "معاملات",
                        subtitle = "پایپ‌لاین فروش و اجاره",
                        iconRes = DfDecorIcons.Handshake,
                        tint = DfColors.Green,
                        background = DfColors.GreenLight,
                        stats = listOf(
                            CrmHubStatChip("معاملات فعال", state.activeDealsCount.toString(), iconRes = DfDecorIcons.Handshake),
                            CrmHubStatChip("ارزش کل", dealsValueLabel, iconRes = DfDecorIcons.BarChart),
                        ),
                        onClick = onDeals,
                        modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                        illustration = {
                            CrmDealsIllustration(
                                tint = DfColors.Green,
                                background = DfColors.GreenLight,
                            )
                        },
                    )
                }
                item {
                    CrmHubFeatureCard(
                        title = "مالی معاملات",
                        subtitle = "کمیسیون مشاور، سهم املاک و وصول",
                        iconRes = DfDecorIcons.Coins,
                        tint = DfColors.Green,
                        background = DfColors.GreenLight,
                        stats = listOf(
                            CrmHubStatChip("درآمد این ماه", advisorIncomeLabel, iconRes = DfDecorIcons.Coins),
                            CrmHubStatChip("معاملات فعال", state.activeDealsCount.toString(), iconRes = DfDecorIcons.Handshake),
                        ),
                        onClick = onFinance,
                        modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                        illustration = {
                            CrmDealsIllustration(
                                tint = DfColors.Green,
                                background = DfColors.GreenLight,
                            )
                        },
                    )
                }
                item {
                    CrmHubFeatureCard(
                        title = "فایل‌های شخصی",
                        subtitle = "مدیریت فایل‌های ملکی و پرونده‌ها",
                        iconRes = DfDecorIcons.Building,
                        tint = DfColors.Amber,
                        background = DfColors.AmberLight,
                        stats = listOf(
                            CrmHubStatChip("ملک‌های ثبت‌شده", state.propertiesCount.toString(), iconRes = DfDecorIcons.Building),
                            CrmHubStatChip("پرونده‌های باز", state.openCasesCount.toString(), iconRes = DfDecorIcons.Folder),
                        ),
                        onClick = onProperties,
                        modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                        illustration = {
                            CrmPropertiesIllustration(
                                tint = DfColors.Amber,
                                background = DfColors.AmberLight,
                            )
                        },
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800, name = "CRM Hub 360×800")
@Preview(showBackground = true, widthDp = 390, heightDp = 844, name = "CRM Hub 390×844")
@Preview(showBackground = true, widthDp = 412, heightDp = 915, name = "CRM Hub 412×915")
@Composable
private fun CrmHubScreenPreview() {
    DivarFilingTheme {
        CrmHubScreenContentPreview()
    }
}

@Composable
internal fun CrmHubScreenContentPreview() {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize(),
        contentPadding = PaddingValues(
            horizontal = AppSpacing.screenHorizontal,
            vertical = AppSpacing.md,
        ),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.cardGap),
    ) {
        item { CrmHubHeader(userName = "حسین") }
        item {
            CrmQuickActionsBar(
                actions = listOf(
                    CrmQuickAction("فیلتر", iconRes = DfDecorIcons.Filter, onClick = {}, tint = DfColors.Purple, background = DfColors.PurpleContainer),
                    CrmQuickAction("یادداشت", iconRes = DfDecorIcons.StickyNote, onClick = {}, tint = DfColors.Blue, background = DfColors.BlueLight),
                    CrmQuickAction("یادآور", iconRes = DfDecorIcons.Upload, onClick = {}, tint = DfColors.Amber, background = DfColors.AmberLight),
                    CrmQuickAction("مخاطب", iconRes = DfDecorIcons.ClipboardList, onClick = {}, tint = DfColors.Green, background = DfColors.GreenLight),
                ),
            )
        }
        item {
            CrmHubFeatureCard(
                title = "مخاطبین",
                subtitle = "لیست کامل مشتریان و سرنخ‌های جدید",
                iconRes = DfDecorIcons.Users,
                tint = DfColors.Purple,
                background = DfColors.PurpleContainer,
                stats = listOf(
                    CrmHubStatChip("مخاطبین", "248", iconRes = DfDecorIcons.Users),
                    CrmHubStatChip("سرنخ‌های جدید", "32", icon = DfIcons.UserPlus),
                ),
                onClick = {},
                illustration = {
                    CrmContactsIllustration(
                        tint = DfColors.Purple,
                        background = DfColors.PurpleContainer,
                    )
                },
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800, name = "Today 360×800")
@Composable
private fun TodayScreenPreview() {
    DivarFilingTheme {
        Column(
            modifier = Modifier
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.cardGap),
        ) {
            TodayHeader(onBack = {})
            TodayStatsRow(
                todayCount = 33,
                doneCount = 0,
                overdueCount = 32,
                selectedTab = TodayFilterTab.All,
                onTodayClick = {},
                onDoneClick = {},
                onOverdueClick = {},
            )
            TodayTaskCard(
                item = TodayItemDto(
                    type = "follow_up",
                    contact = ContactDto(id = 1, fullName = "آرش ستوده", phone = "09121110010"),
                    reminder = ReminderDto(id = 1, title = "پیگیری", dueAt = "09:00"),
                ),
                isOverdue = true,
                isActionRunning = false,
                onCall = {},
                onWhatsApp = {},
                onViewContact = {},
                onComplete = {},
                onPostpone = { _ -> },
                modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
            )
        }
    }
}
