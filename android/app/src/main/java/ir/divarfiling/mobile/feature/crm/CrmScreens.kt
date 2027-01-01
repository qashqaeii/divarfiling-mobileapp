package ir.divarfiling.mobile.feature.crm

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material3.IconButton
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.graphics.vector.ImageVector
import ir.divarfiling.mobile.core.design.components.DfPanelSearchField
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
    var priorityFilter by rememberSaveable { mutableStateOf(ContactsFilters.ALL_PRIORITIES) }
    var statusFilter by remember { mutableStateOf(ContactsFilters.ALL_STATUSES) }
    var typeFilter by remember(state.customerTypeFilter) {
        mutableStateOf(state.customerTypeFilter ?: ContactsFilters.ALL_TYPES)
    }
    var quickFilter by rememberSaveable { mutableStateOf(ContactsFilters.QuickFilter.ALL) }
    var showSaveFilterDialog by remember { mutableStateOf(false) }
    var saveFilterName by remember { mutableStateOf("") }
    var showCreateMenu by remember { mutableStateOf(false) }
    var showBulkTagDialog by remember { mutableStateOf(false) }
    var bulkTagDraft by remember { mutableStateOf("") }
    var showContactFilters by rememberSaveable { mutableStateOf(false) }
    var showContactTools by rememberSaveable { mutableStateOf(false) }
    var showDeviceContacts by remember { mutableStateOf(false) }
    val contactFocus = LocalFocusManager.current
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
        if(state.archiveScope != ContactArchiveScope.ACTIVE) quickFilter = ContactsFilters.QuickFilter.ALL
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
            localQuery = "", // Server search already matched all searchable fields.
            quickFilter = quickFilter,
        )
    }

    val hasActiveListFilters = state.query.isNotBlank() ||
        quickFilter != ContactsFilters.QuickFilter.ALL ||
        priorityFilter != ContactsFilters.ALL_PRIORITIES ||
        statusFilter != ContactsFilters.ALL_STATUSES ||
        typeFilter != ContactsFilters.ALL_TYPES
    val contactFilterCount = listOf(quickFilter != ContactsFilters.QuickFilter.ALL,
        priorityFilter != ContactsFilters.ALL_PRIORITIES, statusFilter != ContactsFilters.ALL_STATUSES,
        typeFilter != ContactsFilters.ALL_TYPES, state.archiveScope == ContactArchiveScope.ARCHIVED &&
            state.archiveDueFilter != ir.divarfiling.mobile.feature.crm.components.ArchiveDueFilter.ALL).count { it }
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

    LaunchedEffect(listState, state.canLoadMoreContacts()) {
        snapshotFlow {
            val info = listState.layoutInfo
            val lastVisible = info.visibleItemsInfo.lastOrNull()?.index ?: 0
            info.totalItemsCount > 0 && lastVisible >= info.totalItemsCount - 4
        }.collect { nearEnd ->
            if (nearEnd && state.canLoadMoreContacts()) {
                viewModel.loadMore()
            }
        }
    }

    if (showBulkTagDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { if (!state.bulkSubmitting) showBulkTagDialog = false },
            title = { Text("افزودن برچسب گروهی") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                    Text("برچسب جدید به مخاطبین انتخاب‌شده اضافه می‌شود و برچسب‌های قبلی حفظ خواهند شد.")
                    androidx.compose.material3.OutlinedTextField(
                        value = bulkTagDraft,
                        onValueChange = { bulkTagDraft = it.take(80) },
                        label = { Text("نام برچسب") },
                        singleLine = true,
                    )
                }
            },
            confirmButton = {
                androidx.compose.material3.TextButton(
                    onClick = {
                        viewModel.addTagToSelectedContacts(bulkTagDraft)
                        showBulkTagDialog = false
                        bulkTagDraft = ""
                    },
                    enabled = !state.bulkSubmitting && bulkTagDraft.isNotBlank(),
                ) { Text("افزودن برچسب") }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { showBulkTagDialog = false }) {
                    Text("انصراف")
                }
            },
        )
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
                val printableContacts = state.contacts.filter { it.id in state.selectedContactIds }
                val printContacts: (() -> Unit)? = if (printableContacts.size == selectedCount) ({
                    CrmBulkPrint.open(context, "مخاطبین انتخاب‌شده", listOf("نام", "شماره تماس", "نوع مخاطب", "وضعیت"),
                        printableContacts.map { listOf(it.fullName, it.phone.orEmpty(), it.customerType.orEmpty(), it.status.orEmpty()) })
                }) else null
                when (state.archiveScope) {
                    ContactArchiveScope.ARCHIVED -> {
                        ContactsSelectionBar(
                            selectedCount = selectedCount,
                            onPrint = printContacts,
                            onAddTag = { showBulkTagDialog = true },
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
                            onPrint = printContacts,
                            onAddTag = { showBulkTagDialog = true },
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
                            onPrint = printContacts,
                            onAddTag = { showBulkTagDialog = true },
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
                        onMenuClick = { showContactTools = true },
                        onAddContact = if (!state.selectMode && state.archiveScope == ContactArchiveScope.ACTIVE) ({ showCreateMenu = true }) else null,
                        voiceAssistant = if (!state.selectMode && state.archiveScope == ContactArchiveScope.ACTIVE) ({
                            SmartCommandHost(profile = SmartCommandProfileKey.CONTACTS,
                                onNavigateContact = onContactClick, onNavigateProperty = onPropertyClick,
                                onNavigateTodayContext = onSmartCommandNavigateToday,
                                onNavigatePropertiesContext = onSmartCommandNavigateProperties,
                                compactEntry = true)
                        }) else null,
                        onBack = onBack,
                        title = if (ownerMode) "مالکین" else "مخاطبین",
                        subtitle = buildString {
                            val totalLabel = if (hasActiveListFilters) filteredContacts.size else state.contactsTotal.takeIf { it > 0 } ?: filteredContacts.size
                            append(DateUtils.toPersianDigits(totalLabel.toString()))
                            append(if(ownerMode) " مالک" else " مخاطب")
                            when (state.archiveScope) {
                                ContactArchiveScope.ARCHIVED -> append(" بایگانی")
                                ContactArchiveScope.ALL -> append(" (همه)")
                                else -> append(" جاری")
                            }
                            if (hasActiveListFilters) append(" · در فهرست دریافت‌شده")
                        },
                    )
                }
                item(key = "contact_search") {
                    Row(Modifier.fillMaxWidth().padding(horizontal = AppSpacing.screenHorizontal),
                        horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        DfPanelSearchField(query = state.query, onQueryChange = viewModel::onQueryChange,
                            placeholder = "نام، شماره یا شرکت…", onSearch = { contactFocus.clearFocus(); viewModel.search() },
                            modifier = Modifier.weight(1f), compact = true)
                        Surface(onClick = { contactFocus.clearFocus(); showContactFilters = true },
                            shape = FilingChrome.shapeSmall, color = FilingChrome.surface(), border = FilingChrome.border(emphasized = contactFilterCount > 0)) {
                            Row(Modifier.heightIn(min = 48.dp).padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(DfIcons.Filter, contentDescription = "فیلتر مخاطبین", tint = if (contactFilterCount > 0) DfThemeColors.primary() else DfThemeColors.textSecondary(), modifier = Modifier.size(20.dp))
                                if(contactFilterCount > 0) Text(DateUtils.toPersianDigits(contactFilterCount.toString()), style = AppTypography.labelSmall, color = DfThemeColors.primary())
                            }
                        }
                    }
                }
                item(key = "contact_compact_filters") {
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .padding(horizontal = AppSpacing.screenHorizontal)
                            .horizontalScroll(androidx.compose.foundation.rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ContactArchiveScope.entries.forEach { scope ->
                            val selected = state.archiveScope == scope
                            Surface(
                                onClick = { viewModel.onArchiveScopeChange(scope) },
                                shape = FilingChrome.shapeSmall,
                                color = if (selected) DfThemeColors.surfaceVariant() else FilingChrome.surface(),
                                border = FilingChrome.border(emphasized = selected),
                            ) {
                                Text(
                                    scope.label,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    style = AppTypography.labelSmall,
                                    color = if (selected) DfThemeColors.textPrimary() else DfThemeColors.textSecondary(),
                                    maxLines = 1,
                                )
                            }
                        }
                        if (state.archiveScope == ContactArchiveScope.ACTIVE) {
                            listOf(
                                ContactsFilters.QuickFilter.ALL to "همه",
                                ContactsFilters.QuickFilter.FOLLOW_UP to "پیگیری",
                                ContactsFilters.QuickFilter.NEW to "جدید",
                                ContactsFilters.QuickFilter.TODAY to "امروز",
                            ).forEach { (filter, label) ->
                                val selected = quickFilter == filter
                                Surface(
                                    onClick = { quickFilter = filter },
                                    shape = FilingChrome.shapeSmall,
                                    color = if (selected) DfThemeColors.surfaceVariant() else FilingChrome.surface(),
                                    border = FilingChrome.border(emphasized = selected),
                                ) {
                                    Text(
                                        label,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                        style = AppTypography.labelSmall,
                                        color = if (selected) DfThemeColors.textPrimary() else DfThemeColors.textSecondary(),
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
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
                                title = if (state.contacts.isEmpty() && !hasActiveListFilters) {
                                    when (state.archiveScope) {
                                        ContactArchiveScope.ARCHIVED -> "هنوز مخاطبی بایگانی نشده"
                                        ContactArchiveScope.ALL -> if (ownerMode) "مالکی ثبت نشده" else "مخاطبی ثبت نشده"
                                        else -> if (ownerMode) "اولین مالک را ثبت کنید" else "اولین مخاطب را ثبت کنید"
                                    }
                                } else {
                                    "نتیجه‌ای با این فیلتر نیست"
                                },
                                subtitle = if (state.contacts.isEmpty() && !hasActiveListFilters) {
                                    when (state.archiveScope) {
                                        ContactArchiveScope.ARCHIVED ->
                                            "مخاطبین بایگانی‌شده اینجا نمایش داده می‌شوند"
                                        ContactArchiveScope.ALL ->
                                            "فهرست کامل مخاطبین جاری و بایگانی"
                                        else -> if (ownerMode) {
                                            "مالک را برای اتصال به ملک اضافه کنید"
                                        } else {
                                            "با دکمه مخاطب جدید شروع کنید"
                                        }
                                    }
                                } else {
                                    "فیلترها یا جستجو را تغییر دهید"
                                },
                                variant = if (state.contacts.isEmpty() && !hasActiveListFilters) DfEmptyVariant.Empty else DfEmptyVariant.NoResults,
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
                    if(state.hasMore) item {
                        DfSecondaryButton(text = if(state.isLoadingMore) "در حال دریافت…" else "بررسی مخاطبین بیشتر",
                            onClick = viewModel::loadMore, enabled = !state.isLoadingMore,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = AppSpacing.screenHorizontal))
                    }
                } else if (filteredContacts.isNotEmpty()) {
                    item {
                        ContactsListSectionHeader(
                            count = if(hasActiveListFilters) filteredContacts.size else state.contactsTotal.takeIf { it > 0 } ?: filteredContacts.size,
                            selectMode = state.selectMode,
                            onToggleSelectMode = viewModel::toggleSelectMode,
                        )
                    }
                    items(
                        items = filteredContacts.distinctBy { it.id },
                        key = { it.id },
                    ) { contact ->
                        ContactListCard(
                            contact = contact,
                            onClick = {
                                if (!state.selectMode) onContactClick(contact.id)
                            },
                            onSuggestClick = if (
                                !state.selectMode && !contact.isArchived &&
                                CrmConstants.isMatchEligible(contact.customerType)
                            ) {
                                { onContactSuggest(contact.id) }
                            } else {
                                null
                            },
                            onSocialClick = { channel ->
                                haptics.tick()
                                ContactSocialShare.openContactProfile(
                                    context, channel, contact.socialLinks[channel],
                                )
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
                            onLongPressSelect = {
                                haptics.tick()
                                if (!state.selectMode) viewModel.toggleSelectMode()
                                if (!state.selectMode || contact.id !in state.selectedContactIds) {
                                    viewModel.toggleContactSelected(contact.id)
                                }
                            },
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

    if(showContactFilters) {
        DfModalBottomSheet(onDismissRequest = { showContactFilters = false }) {
            DfSheetScaffold(title = "فیلتر مخاطبین", subtitle = "نقش، وضعیت، اولویت و جستجوهای ذخیره‌شده",
                onClose = { showContactFilters = false }, compactContent = true, bodyHeightFraction = .86f,
                footer = { DfPrimaryButton(text = "نمایش مخاطبین", onClick = { showContactFilters = false }, modifier = Modifier.fillMaxWidth()) }) {
                ContactsSearchFilterPanel(
                        showSearch = false,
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
                            }
                        },
                        onTypeChange = { type ->
                            typeFilter = type
                            viewModel.onCustomerTypeFilterChange(
                                if (type == ContactsFilters.ALL_TYPES) null else type,
                            )
                        },
                    )
                if(state.archiveScope == ContactArchiveScope.ACTIVE) {
                    Text("فیلتر سریع · مخاطبین بارگذاری‌شده", style = AppTypography.labelLarge, fontWeight = FontWeight.Bold)
                    ContactsStatsRow(todayCount = ContactsFilters.todayCount(state.contacts), newCount = ContactsFilters.newCount(state.contacts),
                        followUpCount = ContactsFilters.followUpCount(state.contacts), totalCount = ContactsFilters.totalCount(state.contacts),
                        selectedFilter = quickFilter, onFilterSelect = { quickFilter = it })
                    if(quickFilter != ContactsFilters.QuickFilter.ALL) TextButton(onClick = { quickFilter = ContactsFilters.QuickFilter.ALL }) { Text("پاک‌سازی فیلتر سریع") }
                }
                if(state.archiveScope == ContactArchiveScope.ARCHIVED) {
                    ArchiveDueFilterStrip(selectedFilter = state.archiveDueFilter, onFilterSelect = viewModel::onArchiveDueFilterChange)
                }
                if(hasSavableCriteria) TextButton(onClick = { showContactFilters = false; showSaveFilterDialog = true }) { Text("ذخیره فیلتر فعلی") }
                if(state.savedFilters.isNotEmpty()) {
                    Text("فیلترهای ذخیره‌شده", style = AppTypography.labelLarge, fontWeight = FontWeight.Bold)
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
        }
    }
    if (showDeviceContacts) {
        ir.divarfiling.mobile.feature.crm.devicecontacts.DeviceContactsSheet(onDismiss = { showDeviceContacts = false })
    }
    if(showContactTools) {
        DfModalBottomSheet(onDismissRequest = { showContactTools = false }) {
            DfSheetScaffold(title = "ابزارهای مخاطبین",
 headerAction = { ir.divarfiling.mobile.feature.crm.components.CrmContextHelp("مخاطبین", listOf(
                    "ثبت مخاطب" to "مخاطب را دستی، هوشمند، از دفترچه تلفن یا فایل ورودی ثبت کنید.",
                    "نیازهای مشتری" to "بودجه و مشخصات ملک مورد نظر را در پرونده مخاطب تکمیل کنید تا پیشنهادهای مناسب را بررسی کنید.",
                    "پیگیری و عملیات گروهی" to "از پرونده مخاطب برای پیگیری و بررسی املاک مرتبط استفاده کنید. برای چاپ چند مخاطب، آن‌ها را انتخاب و ستون‌های خروجی را مشخص کنید."
                )) }, onClose = { showContactTools = false }, compactContent = true, bodyHeightFraction = .86f) {
                CrmWorkspaceRow("مخاطبین گوشی", "بررسی و انتقال مخاطبین دفترچه تلفن", DfIcons.Users) {
                    showContactTools = false; showDeviceContacts = true
                }
                CrmWorkspaceRow("قالب اکسل", "ساختار استاندارد ورود اطلاعات", DfIcons.File) {
                    showContactTools = false
                    if(onNavigateImport != null) onNavigateImport() else viewModel.openContactImportTemplateBridge()
                }
                CrmWorkspaceRow("ورود گروهی", "بارگذاری مخاطبین از فایل", DfIcons.Upload) {
                    showContactTools = false
                    if(onNavigateImport != null) onNavigateImport() else viewModel.openContactImportBridge()
                }
                CrmWorkspaceRow("خروجی فهرست", "انتخاب فرمت و تأیید هویت", DfIcons.Download) {
                    showContactTools = false; viewModel.openExportSheet()
                }
                CrmWorkspaceRow("خروجی همه پیشنهادها", "تمام پیشنهادهای هوشمند در Excel", DfIcons.Download) {
                    showContactTools = false; viewModel.exportAllMatches(context)
                }
                onNavigateDuplicates?.let { action ->
                    CrmWorkspaceRow("مخاطبین تکراری", "بررسی و ادغام سوابق", DfIcons.Copy) { showContactTools = false; action() }
                }
                if(state.archiveScope == ContactArchiveScope.ARCHIVED) {
                    state.archiveKpi?.let { kpi -> ArchiveSmartKpiGrid(kpi = kpi, selectedFilter = state.archiveDueFilter,
                        onFilterSelect = { viewModel.onArchiveDueFilterChange(it); showContactTools = false }) }
                    ArchiveDueFilterStrip(selectedFilter = state.archiveDueFilter,
                        onFilterSelect = { viewModel.onArchiveDueFilterChange(it); showContactTools = false })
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
            var exportFilters by remember { mutableStateOf(buildMap<String, String> {
                put("archive_scope", state.archiveScope.apiValue)
                put("q", state.query)
                state.statusFilter?.let { put("status", it) }
                state.customerTypeFilter?.let { put("customer_type", it) }
                if (state.archiveScope == ContactArchiveScope.ARCHIVED) state.archiveDueFilter.apiValue?.let { put("archive_due", it) }
            }) }
            ContactsExportSheet(
                exportCount = state.contactsTotal,
                hasActiveFilters = hasActiveListFilters,
                filterSummary = exportFilterSummary,
                isExporting = state.isExporting,
                onSelect = { format -> viewModel.exportContacts(context, format, exportFilters) },
                filtersContent = { ir.divarfiling.mobile.feature.crm.components.CrmExportFilters(false, exportFilters, { exportFilters = it }, state.isExporting) },
                onDismiss = viewModel::dismissExportSheet,
            )
        }
    }

    ExportSecurityGate(
        visible = state.showExportSecuritySheet,
        exportLabel = if (state.pendingMatchExport) "تمام پیشنهادهای هوشمند" else "مخاطبین",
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
    var selectedTab by rememberSaveable { mutableStateOf(TodayFilterTab.All) }
    val todayFocus = LocalFocusManager.current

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
            if (TodayFilters.canFilterByDone(today) || TodayFilters.doneCount(today) > 0) {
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
            !TodayFilters.canFilterByDone(today) && TodayFilters.doneCount(today) == 0 -> TodayFilterTab.All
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
                contentPadding = PaddingValues(bottom = AppSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            ) {
                item {
                    TodayHeader(onBack = onBack)
                }
                item(key = "today-actions") {
                    Row(Modifier.fillMaxWidth().padding(horizontal = AppSpacing.screenHorizontal),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        DfPrimaryButton(text = "یادآور جدید", onClick = { todayFocus.clearFocus(); viewModel.toggleNewTaskSheet(true) }, modifier = Modifier.weight(1f))
                        SmartCommandHost(profile = SmartCommandProfileKey.TODAY, onNavigateContact = onContactClick,
                            onNavigateProperty = onPropertyClick, onNavigateTodayContext = {},
                            onNavigateContactsContext = onSmartCommandNavigateContacts,
                            onNavigatePropertiesContext = onSmartCommandNavigateProperties, compactEntry = true)
                    }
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
                    item(key = "today-filters") {
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = AppSpacing.screenHorizontal),
                            shape = AppShapes.CardSmall,
                            color = DfThemeColors.surface(),
                            border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
                        ) {
                            Column(Modifier.fillMaxWidth().padding(vertical = AppSpacing.sm),
                                verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                                Text("فیلتر کارها", style = AppTypography.labelLarge,
                                    fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = AppSpacing.md),
                                    color = DfThemeColors.textPrimary())
                                ir.divarfiling.mobile.feature.crm.components.TodayFilterTabsRow(
                                    chips = filterChips, selectedTab = activeTab,
                                    onTabSelected = { selectedTab = it },
                                )
                            }
                        }
                    }
                    item(key = "today-search") {
                        DfPanelSearchField(query = state.query, onQueryChange = viewModel::onQueryChange,
                            placeholder = "نام، تلفن یا عنوان کار…", onSearch = { todayFocus.clearFocus() },
                            modifier = Modifier.fillMaxWidth().padding(horizontal = AppSpacing.screenHorizontal))
                    }
                    if (implicitDoneSummary) {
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
    onRadar: (() -> Unit)? = null,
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
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            item {
                CrmHubHeader(userName = state.userName, onBack = onBack)
            }

            item {
                Row(Modifier.fillMaxWidth().padding(horizontal = AppSpacing.screenHorizontal),
                    horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    DfPrimaryButton(text = "ثبت مخاطب جدید", onClick = onQuickContact, modifier = Modifier.weight(1f))
                    IconButton(onClick = onCalendar, modifier = Modifier.size(48.dp)) {
                        Icon(DfIcons.Calendar, contentDescription = "تقویم", tint = DfThemeColors.textSecondary())
                    }
                    IconButton(onClick = onOwners, modifier = Modifier.size(48.dp)) {
                        Icon(DfIcons.KeyRound, contentDescription = "مالکین", tint = DfThemeColors.textSecondary())
                    }
                }
            }
            item {
                val known = !state.isLoading
                val today = if(known) "${DateUtils.toPersianDigits(state.todayTasksCount.toString())} کار امروز" else "پیگیری‌های امروز"
                val overdue = if(known) "${DateUtils.toPersianDigits(state.overdueCount.toString())} معوق" else "در حال دریافت آمار"
                CrmWorkspaceRow("کارهای امروز", "$today · $overdue", DfIcons.ListTodo, onClick = onToday,
                    modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal))
            }
            item {
                val known = !state.isLoading
                Column(Modifier.fillMaxWidth().padding(horizontal = AppSpacing.screenHorizontal), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("نمای کلی", style = AppTypography.cardTitle, color = DfThemeColors.textPrimary())
                    Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CrmWorkspaceTile("مخاطبین", if(known) DateUtils.toPersianDigits(state.contactsCount.toString()) else "—",
                            if(known) "${DateUtils.toPersianDigits(state.newLeadsCount.toString())} سرنخ جدید" else "مدیریت مشتریان",
                            DfIcons.Users, onContacts, Modifier.weight(1f))
                        CrmWorkspaceTile("املاک من", if(known) DateUtils.toPersianDigits(state.propertiesCount.toString()) else "—",
                            if(known) "${DateUtils.toPersianDigits(state.openCasesCount.toString())} پرونده باز" else "بانک املاک",
                            DfIcons.Building, onProperties, Modifier.weight(1f))
                    }
                    Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CrmWorkspaceTile("معاملات", if(known) DateUtils.toPersianDigits(state.activeDealsCount.toString()) else "—",
                            if(known) DateUtils.toPersianDigits(dealsValueLabel) else "فروش و اجاره", DfIcons.Handshake, onDeals, Modifier.weight(1f))
                        CrmWorkspaceTile("مالی معاملات", if(known) DateUtils.toPersianDigits(advisorIncomeLabel) else "—",
                            "درآمد این ماه", DfIcons.Coins, onFinance, Modifier.weight(1f))
                    }
                }
            }
            item {
                Column(Modifier.fillMaxWidth().padding(horizontal = AppSpacing.screenHorizontal), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("ابزارهای مدیریت", style = AppTypography.cardTitle, color = DfThemeColors.textPrimary())
                    CrmWorkspaceRow("قالب‌ها", "متن‌ها و پیام‌های آماده", DfIcons.StickyNote, onClick = onTemplates)
                    onRadar?.let { CrmWorkspaceRow("رادار هوشمند", "تطبیق‌های فایل و مشتری", DfIcons.Sparkles, onClick = it) }
                    onAutomation?.let { CrmWorkspaceRow("اتوماسیون", "گردش کار و پیگیری خودکار", DfIcons.Clock, onClick = it) }
                    onImport?.let { CrmWorkspaceRow("ورود اطلاعات", "ثبت گروهی مخاطبین و فایل‌ها", DfIcons.Upload, onClick = it) }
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
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = AppSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
        item { CrmHubHeader(userName = "") }
        item { CrmWorkspaceRow("کارهای امروز", "۳ کار امروز · ۲ معوق", DfIcons.ListTodo,
            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal), onClick = {}) }
        item {
            Column(Modifier.fillMaxWidth().padding(horizontal = AppSpacing.screenHorizontal), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CrmWorkspaceTile("مخاطبین", "۲۴۸", "۳۲ سرنخ جدید", DfIcons.Users, {}, Modifier.weight(1f))
                    CrmWorkspaceTile("املاک من", "۱۲۸", "۴ پرونده باز", DfIcons.Building, {}, Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CrmWorkspaceTile("معاملات", "۱۲", "ارزش کل معاملات", DfIcons.Handshake, {}, Modifier.weight(1f))
                    CrmWorkspaceTile("مالی معاملات", "—", "درآمد این ماه", DfIcons.Coins, {}, Modifier.weight(1f))
                }
            }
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

@Composable
private fun CrmWorkspaceRow(title: String, subtitle: String, icon: ImageVector, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(onClick = onClick, modifier = modifier.fillMaxWidth(), shape = AppShapes.CardSmall, color = DfThemeColors.surfaceVariant().copy(alpha = 0.35f),
        border = null, shadowElevation = 0.dp) {
        Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(icon, null, tint = DfThemeColors.textSecondary(), modifier = Modifier.size(22.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = AppTypography.labelLarge, fontWeight = FontWeight.Bold)
                Text(subtitle, style = AppTypography.meta, color = DfThemeColors.textSecondary())
            }
            Icon(DfIcons.ChevronLeft, null, tint = DfThemeColors.textSecondary(), modifier = Modifier.size(18.dp))
        }
    }
}
@Composable
private fun CrmWorkspaceTile(title: String, value: String, subtitle: String, icon: ImageVector, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(onClick = onClick, modifier = modifier.fillMaxHeight(), shape = AppShapes.CardSmall, color = DfThemeColors.surfaceVariant().copy(alpha = 0.32f), border = null, shadowElevation = 0.dp) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(icon, null, tint = DfThemeColors.textSecondary(), modifier = Modifier.size(18.dp))
                Text(title, Modifier.weight(1f), style = AppTypography.labelLarge, fontWeight = FontWeight.SemiBold, color = DfThemeColors.textPrimary())
            }
            Text(value, style = AppTypography.cardTitle, fontWeight = FontWeight.Bold, color = DfThemeColors.textPrimary())
            Text(subtitle, style = AppTypography.meta, color = DfThemeColors.textSecondary())
        }
    }
}
