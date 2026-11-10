package ir.divarfiling.mobile.feature.crm

import ir.divarfiling.mobile.core.design.DfColors
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.distinctUntilChanged

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.components.DfDecorIcons
import ir.divarfiling.mobile.core.design.components.DfCardListSkeleton
import ir.divarfiling.mobile.core.design.components.DfDetailSkeleton
import ir.divarfiling.mobile.core.design.components.DfEmptyState
import ir.divarfiling.mobile.core.design.components.DfEmptyVariant
import ir.divarfiling.mobile.core.design.components.DfErrorBanner
import ir.divarfiling.mobile.core.design.components.DfDetailPageHeader
import ir.divarfiling.mobile.core.design.components.DfHeaderSections
import ir.divarfiling.mobile.feature.crm.components.DealsStageSectionHeader
import ir.divarfiling.mobile.core.design.components.DfScreenContainerColor
import ir.divarfiling.mobile.core.design.components.DfPullRefresh
import ir.divarfiling.mobile.feature.crm.components.DealsSolidButton
import ir.divarfiling.mobile.feature.crm.components.DealChecklistSection
import ir.divarfiling.mobile.feature.crm.components.DealCreateSheet
import ir.divarfiling.mobile.feature.crm.components.DealEditSheet
import ir.divarfiling.mobile.feature.crm.components.DealFinanceCard
import ir.divarfiling.mobile.feature.crm.components.DealFinanceSheet
import ir.divarfiling.mobile.feature.crm.components.DealFollowUpSheet
import ir.divarfiling.mobile.feature.crm.components.DealNextActionSheet
import ir.divarfiling.mobile.feature.crm.components.DealListCard
import ir.divarfiling.mobile.feature.crm.components.DealNextActionCard
import ir.divarfiling.mobile.feature.crm.components.DealQuickActionBar
import ir.divarfiling.mobile.feature.crm.components.DealTimelineSection
import ir.divarfiling.mobile.feature.crm.components.DealUiUtils
import ir.divarfiling.mobile.feature.crm.components.DealsSearchFilterPanel
import ir.divarfiling.mobile.feature.crm.components.DealsFilters
import ir.divarfiling.mobile.feature.crm.components.DealsHeader
import ir.divarfiling.mobile.feature.crm.components.DealsStatsRow
import ir.divarfiling.mobile.core.design.components.DfConfirmBottomSheet
import ir.divarfiling.mobile.core.design.components.DfModalBottomSheet
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold
import ir.divarfiling.mobile.core.design.components.DfSheetSection
import ir.divarfiling.mobile.core.design.components.DfTextField
import ir.divarfiling.mobile.feature.crm.components.DealsSheetActions
import ir.divarfiling.mobile.feature.crm.components.DealsPipelineBar
import ir.divarfiling.mobile.feature.crm.components.DealsSortOrder
import ir.divarfiling.mobile.feature.crm.components.DealsActionBar
import ir.divarfiling.mobile.feature.crm.components.DealStagesEditorSheet
import ir.divarfiling.mobile.feature.crm.components.DealCommissionSplitsSummary
import ir.divarfiling.mobile.feature.crm.components.DealContractsTabContent
import ir.divarfiling.mobile.feature.crm.components.DealDetailHeroCard
import ir.divarfiling.mobile.feature.crm.components.DealDetailQuickActions
import ir.divarfiling.mobile.feature.crm.components.DealJourneyHeroCard
import ir.divarfiling.mobile.feature.crm.components.DealJourneyStickyBar
import ir.divarfiling.mobile.feature.crm.components.DealJourneyTab
import ir.divarfiling.mobile.feature.crm.components.DealJourneyTabRow
import ir.divarfiling.mobile.feature.crm.components.DuplicateDealBottomSheetContent
import ir.divarfiling.mobile.feature.crm.components.DealStageSection
import ir.divarfiling.mobile.feature.filing.components.SavedFiltersChipRow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DealsScreen(
    onBack: () -> Unit = {},
    onDealClick: (Long) -> Unit = {},
    onNavigateContacts: () -> Unit = {},
    onNavigateNotifications: () -> Unit = {},
    onNavigateSettings: () -> Unit = {},
    onNavigateFinance: () -> Unit = {},
    viewModel: DealsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var ownerFilter by rememberSaveable { mutableStateOf(DealsFilters.ALL_OWNERS) }
    var sortLabel by rememberSaveable { mutableStateOf(DealsFilters.NEWEST) }
    val hasSavableCriteria = state.query.isNotBlank() || state.selectedStage != null
    val hasDisplayFilters = hasSavableCriteria ||
        ownerFilter != DealsFilters.ALL_OWNERS || sortLabel != DealsFilters.NEWEST

    val sortOrder = if (sortLabel == DealsFilters.OLDEST) DealsSortOrder.Oldest else DealsSortOrder.Newest
    val displayedDeals = remember(state.deals, ownerFilter, sortOrder, state.query) {
        DealsFilters.filterAndSortDeals(
            deals = state.deals,
            ownerFilter = ownerFilter,
            sortOrder = sortOrder,
            localQuery = state.query,
        )
    }
    val groupedDeals = remember(displayedDeals, state.pipelineColumns) {
        val stageOrder = state.pipelineColumns.map { it.stage }
        val grouped = displayedDeals.groupBy { it.stage.orEmpty().ifBlank { "سایر" } }
        buildList {
            stageOrder.forEach { stage ->
                grouped[stage]?.takeIf { it.isNotEmpty() }?.let { add(stage to it) }
            }
            grouped.filterKeys { it !in stageOrder }.forEach { (stage, deals) ->
                if (deals.isNotEmpty()) add(stage to deals)
            }
        }
    }

    val snackbar = remember { SnackbarHostState() }
    val listState = androidx.compose.foundation.lazy.rememberLazyListState()

    // SnapshotFlow observes actual scroll position, not only server state changes.
    LaunchedEffect(listState, state.hasMore, state.isLoadingMore, state.isLoading) {
        snapshotFlow {
            val info = listState.layoutInfo
            val last = info.visibleItemsInfo.lastOrNull()?.index ?: -1
            info.totalItemsCount > 0 && last >= info.totalItemsCount - 3
        }.distinctUntilChanged().collect { nearEnd ->
            if (nearEnd && state.hasMore && !state.isLoadingMore && !state.isLoading) {
                viewModel.loadMore()
            }
        }
    }

    LaunchedEffect(state.error) {
        state.error?.let {
            snackbar.showSnackbar(it)
            viewModel.clearError()
        }
    }

    LaunchedEffect(state.createdDealId) {
        state.createdDealId?.let { id ->
            viewModel.consumeCreatedDeal()
            onDealClick(id)
        }
    }

    if (state.showSaveFilterDialog) {
        DfModalBottomSheet(
            onDismissRequest = viewModel::dismissSaveFilterDialog,
            dismissOnScrimOrSwipe = false,
        ) {
            DfSheetScaffold(
                title = "ذخیره فیلتر معاملات",
                subtitle = "این ترکیب جست‌وجو و مرحله را برای استفاده بعدی نگه دارید.",
                sectionLabel = "معاملات",
                icon = DfIcons.Bookmark,
                onClose = viewModel::dismissSaveFilterDialog,
                bodyHeightFraction = 0.42f,
                footer = {
                    DealsSheetActions(
                        primaryText = "ذخیره فیلتر",
                        onPrimary = viewModel::saveCurrentFilter,
                        primaryEnabled = state.saveFilterName.trim().isNotEmpty(),
                        onSecondary = viewModel::dismissSaveFilterDialog,
                    )
                },
            ) {
                DfSheetSection(title = "نام فیلتر") {
                    DfTextField(
                        value = state.saveFilterName,
                        onValueChange = viewModel::onSaveFilterNameChange,
                        label = "نام دلخواه",
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }

    Scaffold(
        // Edge-to-edge: only the scrolling content owns the status inset.
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = DfScreenContainerColor,
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButtonPosition = FabPosition.Center,
        floatingActionButton = {
            DealsSolidButton(
                text = "+ معامله جدید",
                onClick = { viewModel.toggleCreate(true) },
                modifier = Modifier.navigationBarsPadding().padding(bottom = AppSpacing.sm),
            )
        },
    ) { padding ->
        DfPullRefresh(
            isRefreshing = state.isRefreshing,
            onRefresh = viewModel::refresh,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .statusBarsPadding(),
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = AppSpacing.fabClearance + AppSpacing.xl),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.cardGap),
            ) {
                item {
                    DealsHeader(
                        userName = state.userName,
                        notificationCount = state.notificationBadgeCount,
                        onNotificationsClick = onNavigateNotifications,
                        onMenuClick = onNavigateSettings,
                        onBack = onBack,
                    )
                }
                if (state.deals.isNotEmpty() || state.pipelineColumns.isNotEmpty()) {
                    item {
                        DealsStatsRow(
                            activeCount = DealsFilters.activeCount(state.deals, state.stageDefs),
                            pipelineValueLabel = DealsFilters.formatCompactToman(
                                DealsFilters.pipelineValue(state.deals, state.pipelineColumns),
                            ),
                            weightedForecastLabel = DealsFilters.formatCompactToman(
                                DealsFilters.weightedForecast(state.deals, state.stageDefs),
                            ),
                            closedCommissionLabel = DealsFilters.formatCompactToman(
                                DealsFilters.closedCommission(state.deals, state.stageDefs),
                            ),
                            closingRate = DealsFilters.closingRate(state.deals, state.stageDefs),
                        )
                    }
                }
                item {
                    DealsActionBar(
                        onNewDeal = { viewModel.toggleCreate(true) },
                        onContactsClick = onNavigateContacts,
                        onSalesStagesClick = viewModel::openStagesEditor,
                        onFinanceClick = onNavigateFinance,
                    )
                }
                if (state.pipelineColumns.isNotEmpty()) {
                    item {
                        DealsPipelineBar(
                            columns = state.pipelineColumns,
                            selectedStage = state.selectedStage,
                            definitions = state.stageDefs,
                            onStageClick = viewModel::selectStage,
                        )
                    }
                }
                item {
                    DealsSearchFilterPanel(
                        owners = DealsFilters.uniqueOwners(state.deals),
                        selectedOwner = ownerFilter,
                        selectedSort = sortLabel,
                        onOwnerChange = { ownerFilter = it },
                        onSortChange = { sortLabel = it },
                        onResetFilters = {
                            ownerFilter = DealsFilters.ALL_OWNERS
                            sortLabel = DealsFilters.NEWEST
                            viewModel.resetSearchAndStage()
                        },
                        query = state.query,
                        onQueryChange = viewModel::onQueryChange,
                        onSearch = viewModel::search,
                    )
                }
                if (hasSavableCriteria) {
                    item {
                        TextButton(
                            onClick = viewModel::openSaveFilterDialog,
                            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                        ) {
                            Text("ذخیره فیلتر فعلی")
                        }
                    }
                }
                if (state.savedFilters.isNotEmpty()) {
                    item {
                        SavedFiltersChipRow(
                            filters = state.savedFilters,
                            activeId = state.activeSavedFilterId,
                            onSelect = viewModel::applySavedFilter,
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
                            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                        )
                    }
                }
                if (state.isLoading && state.deals.isEmpty()) {
                    item {
                        DfCardListSkeleton(
                            count = 5,
                            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                        )
                    }
                } else if (displayedDeals.isEmpty() && state.error == null) {
                    item {
                        val isTrulyEmpty = state.deals.isEmpty() && !hasDisplayFilters
                        DfEmptyState(
                            title = if (isTrulyEmpty) "هنوز معامله‌ای ثبت نشده" else "معامله‌ای با این فیلتر پیدا نشد",
                            subtitle = if (isTrulyEmpty) {
                                "با ثبت یک معامله، مسیر پیگیری فروش را شروع کنید."
                            } else {
                                "جست‌وجو، مرحله یا محدودیت مخاطب را تغییر دهید."
                            },
                            variant = if (isTrulyEmpty) DfEmptyVariant.Empty else DfEmptyVariant.NoResults,
                            actionLabel = if (isTrulyEmpty) "معامله جدید" else "پاک‌کردن فیلترها",
                            onAction = {
                                if (isTrulyEmpty) {
                                    viewModel.toggleCreate(true)
                                } else {
                                    ownerFilter = DealsFilters.ALL_OWNERS
                                    sortLabel = DealsFilters.NEWEST
                                    viewModel.resetSearchAndStage()
                                }
                            },
                            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                        )
                    }
                } else {
                    if (state.selectedStage != null || groupedDeals.size <= 1) {
                        item {
                            Box(modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal)) {
                                DealsStageSectionHeader(
                                    stage = state.selectedStage ?: groupedDeals.firstOrNull()?.first ?: "معاملات",
                                    count = displayedDeals.size,
                                    definitions = state.stageDefs,
                                )
                            }
                        }
                        items(displayedDeals, key = { it.id }) { deal ->
                            DealListCard(
                                deal = deal,
                                stageDef = DealUiUtils.defFor(deal.stage, state.stageDefs),
                                onClick = { onDealClick(deal.id) },
                                modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                            )
                        }
                    } else {
                        groupedDeals.forEach { (stage, deals) ->
                            item(key = "section-$stage") {
                                Box(modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal)) {
                                    DealsStageSectionHeader(
                                        stage = stage,
                                        count = deals.size,
                                        definitions = state.stageDefs,
                                    )
                                }
                            }
                            items(deals, key = { it.id }) { deal ->
                                DealListCard(
                                    deal = deal,
                                    stageDef = DealUiUtils.defFor(deal.stage, state.stageDefs),
                                    onClick = { onDealClick(deal.id) },
                                    modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                                )
                            }
                        }
                    }
                    if (state.isLoadingMore) {
                        item {
                            DfCardListSkeleton(
                                count = 2,
                                modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                            )
                        }
                    }
                }
            }
        }
    }

    if (state.showDuplicateSheet && state.duplicateDeal != null) {
        val dup = state.duplicateDeal!!
        DfModalBottomSheet(onDismissRequest = viewModel::dismissDuplicateSheet) {
            DuplicateDealBottomSheetContent(
                customerName = dup.customerName.orEmpty(),
                propertyTitle = dup.propertyTitle.orEmpty(),
                stage = dup.stage.orEmpty(),
                lastActivity = dup.lastFollowUp?.label.orEmpty(),
                onViewExisting = {
                    viewModel.dismissDuplicateSheet()
                    onDealClick(dup.id)
                },
                onForceCreate = viewModel::forceCreateAfterDuplicate,
                isSubmitting = state.isSubmittingCreate,
            )
        }
    }

    if (state.showCreateDialog) {
        DfModalBottomSheet(
            onDismissRequest = { viewModel.toggleCreate(false) },
            dismissOnScrimOrSwipe = false,
        ) {
            DealCreateSheet(
                contacts = state.contactPicker,
                properties = state.propertyPicker,
                stages = state.stages,
                stageDefs = state.stageDefs,
                selectedContactId = state.createCustomerId,
                selectedPropertyId = state.createPropertyId,
                selectedStage = state.createStage,
                title = state.createTitle,
                amount = state.createAmount,
                nextActionType = state.createNextActionType,
                nextActionAt = state.createNextActionAt,
                nextActionNote = state.createNextActionNote,
                expectedCloseDate = state.createExpectedCloseDate,
                notes = state.createNotes,
                isSubmitting = state.isSubmittingCreate,
                customerLocked = state.createCustomerLocked,
                onContactSelect = viewModel::onCreateCustomerSelect,
                onPropertySelect = viewModel::onCreatePropertySelect,
                onStageChange = viewModel::onCreateStageChange,
                onTitleChange = viewModel::onCreateTitleChange,
                onAmountChange = viewModel::onCreateAmountChange,
                onNextActionTypeChange = viewModel::onCreateNextActionTypeChange,
                onNextActionAtChange = viewModel::onCreateNextActionAtChange,
                onNextActionNoteChange = viewModel::onCreateNextActionNoteChange,
                onExpectedCloseDateChange = viewModel::onCreateExpectedCloseDateChange,
                onNotesChange = viewModel::onCreateNotesChange,
                onContactSearch = viewModel::onCreateContactSearch,
                onPropertySearch = viewModel::onCreatePropertySearch,
                onSubmit = viewModel::submitCreate,
                onDismiss = { viewModel.toggleCreate(false) },
            )
        }
    }

    if (state.showStagesEditor) {
        DfModalBottomSheet(
            onDismissRequest = viewModel::dismissStagesEditor,
            dismissOnScrimOrSwipe = false,
        ) {
            DealStagesEditorSheet(
                definitions = state.editorDefs,
                presets = state.stagePresets,
                counts = state.stageCounts,
                colors = state.stageColors,
                icons = state.stageIcons,
                expandedId = state.editorExpandedId,
                isSaving = state.isSavingStages,
                onPreset = viewModel::applyEditorPreset,
                onAdd = viewModel::addEditorStage,
                onReset = viewModel::resetStages,
                onExpand = viewModel::expandEditorStage,
                onNameChange = viewModel::onEditorNameChange,
                onDescriptionChange = viewModel::onEditorDescriptionChange,
                onProbabilityChange = viewModel::onEditorProbabilityChange,
                onRotDaysChange = viewModel::onEditorRotDaysChange,
                onColorChange = viewModel::onEditorColorChange,
                onIconChange = viewModel::onEditorIconChange,
                onMoveUp = { viewModel.moveEditorStage(it, -1) },
                onMoveDown = { viewModel.moveEditorStage(it, 1) },
                onRemove = viewModel::removeEditorStage,
                onSave = viewModel::saveStages,
                onDismiss = viewModel::dismissStagesEditor,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DealDetailScreen(
    onBack: () -> Unit,
    onContactClick: (Long) -> Unit = {},
    onPropertyClick: (Long) -> Unit = {},
    onNavigateWebBridge: (String) -> Unit = {},
    onOpenContractDetail: (Long) -> Unit = {},
    onOpenContractWizard: (Long) -> Unit = {},
    viewModel: DealDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val deal = state.deal
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(state.successMessage, state.error) {
        state.successMessage?.let { snackbar.showSnackbar(it); viewModel.clearMessage() }
        state.error?.let { snackbar.showSnackbar(it); viewModel.clearMessage() }
    }

    LaunchedEffect(state.webBridgeUrl) {
        state.webBridgeUrl?.let { url ->
            onNavigateWebBridge(url)
            viewModel.consumeWebBridge()
        }
    }

    LaunchedEffect(state.pendingContractDetailId) {
        state.pendingContractDetailId?.let { id ->
            onOpenContractDetail(id)
            viewModel.consumeContractDetailNavigation()
        }
    }

    LaunchedEffect(state.pendingContractWizardId) {
        state.pendingContractWizardId?.let { id ->
            onOpenContractWizard(id)
            viewModel.consumeContractWizardNavigation()
        }
    }

    Scaffold(
        // The dossier header and sticky action bar handle their own system insets.
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = DfScreenContainerColor,
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            if (
                deal != null &&
                !state.isLoading &&
                !DealsFilters.isTerminalStage(deal.stage, state.stageDefs)
            ) {
                DealJourneyStickyBar(
                    onNextAction = { viewModel.toggleNextActionSheet(true) },
                    onFollowUp = { viewModel.toggleFollowUpSheet(true) },
                    onMore = { viewModel.toggleMoreSheet(true) },
                )
            }
        },
    ) { padding ->
        DfPullRefresh(
            isRefreshing = state.isRefreshing,
            onRefresh = viewModel::refresh,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .statusBarsPadding(),
        ) {
            when {
                state.isLoading -> DfDetailSkeleton()
                deal != null -> {
                    val tab = state.selectedTab
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = AppSpacing.stickyBarClearance + AppSpacing.lg),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.cardGap),
                    ) {
                        item {
                            DfDetailPageHeader(
                                title = deal.title,
                                subtitle = listOfNotNull(deal.stage, deal.customerName, deal.propertyTitle)
                                    .filter { it.isNotBlank() }
                                    .joinToString(" · "),
                                sectionLabel = DfHeaderSections.CRM,
                                titleIconRes = DfDecorIcons.Handshake,
                                onBack = onBack,
                                showBottomDivider = true,
                            )
                        }
                        item {
                            DealDetailHeroCard(
                                deal = deal,
                                stageDef = DealUiUtils.defFor(deal.stage, state.stageDefs),
                                onContactClick = { deal.customerId?.let(onContactClick) },
                                onPropertyClick = deal.propertyId?.let { { onPropertyClick(it) } },
                                modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                            )
                        }
                        if (!DealsFilters.isTerminalStage(deal.stage, state.stageDefs)) {
                            item {
                                DealNextActionCard(
                                    nextAction = deal.nextAction,
                                    onComplete = viewModel::completeNextAction,
                                    onEdit = { viewModel.toggleNextActionSheet(true) },
                                    onSet = { viewModel.toggleNextActionSheet(true) },
                                    isSubmitting = state.isSubmitting,
                                    modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                                )
                            }
                        }
                        item {
                            DealJourneyHeroCard(
                                journey = state.journey,
                                isSubmitting = state.isSubmitting,
                                onPrimaryClick = viewModel::handleHeroPrimaryAction,
                                modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                            )
                        }
                        item {
                            DealJourneyTabRow(
                                selected = tab,
                                onSelect = viewModel::onTabSelected,
                            )
                        }
                        when (tab) {
                            DealJourneyTab.OVERVIEW -> {
                                item {
                                    DealStageSection(
                                        stages = state.stages,
                                        stageDefs = state.stageDefs,
                                        currentStage = deal.stage,
                                        isSubmitting = state.isSubmitting,
                                        onStageSelect = viewModel::requestStageChange,
                                        modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                                    )
                                }
                                item {
                                    DealFinanceCard(
                                        deal = deal,
                                        onEdit = { viewModel.toggleFinanceSheet(true) },
                                        compact = true,
                                        modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                                    )
                                }
                                item {
                                    DealDetailQuickActions(
                                        onEdit = { viewModel.toggleEditSheet(true) },
                                        onFinance = { viewModel.toggleFinanceSheet(true) },
                                        onDelete = { viewModel.toggleDeleteDialog(true) },
                                        modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                                    )
                                }
                            }
                            DealJourneyTab.ACTIVITY -> {
                                item {
                                    DealTimelineSection(
                                        items = state.timeline.ifEmpty { deal.timelinePreview },
                                        onLoadMore = if (state.timelineHasMore) viewModel::loadMoreTimeline else null,
                                        modifier = Modifier.padding(top = AppSpacing.sm),
                                    )
                                }
                            }
                            DealJourneyTab.FINANCE -> {
                                item {
                                    DealFinanceCard(
                                        deal = deal,
                                        onEdit = { viewModel.toggleFinanceSheet(true) },
                                        modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                                    )
                                }
                                state.commissionData?.let { commission ->
                                    item {
                                        DealCommissionSplitsSummary(
                                            data = commission,
                                            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                                        )
                                    }
                                    if (commission.canEdit && commission.availableMembers.isNotEmpty()) {
                                        item {
                                            ir.divarfiling.mobile.core.design.components.DfSecondaryButton(
                                                text = "ویرایش تقسیم کمیسیون",
                                                onClick = { viewModel.toggleCommissionSheet(true) },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = AppSpacing.screenHorizontal),
                                            )
                                        }
                                    }
                                }
                                item {
                                    DealDetailQuickActions(
                                        onEdit = { viewModel.toggleEditSheet(true) },
                                        onFinance = { viewModel.toggleFinanceSheet(true) },
                                        onDelete = { viewModel.toggleDeleteDialog(true) },
                                        modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                                    )
                                }
                            }
                            DealJourneyTab.CONTRACT -> {
                                item {
                                    DealContractsTabContent(
                                        data = state.contractsData,
                                        isSubmitting = state.isSubmitting,
                                        onCreateContract = viewModel::createContractAndOpen,
                                        onOpenContract = viewModel::openContractItem,
                                    )
                                }
                            }
                            DealJourneyTab.CHECKLIST -> {
                                if (deal.checklist.isNotEmpty()) {
                                    item {
                                        DealChecklistSection(
                                            items = deal.checklist,
                                            onToggle = viewModel::toggleChecklistItem,
                                            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                                        )
                                    }
                                } else {
                                    item {
                                        DfEmptyState(
                                            title = "چک‌لیست خالی است",
                                            subtitle = "با تغییر مرحله، آیتم‌ها اضافه می‌شوند.",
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

    if (state.showNextActionSheet) {
        DfModalBottomSheet(
            onDismissRequest = { viewModel.toggleNextActionSheet(false) },
            dismissOnScrimOrSwipe = false,
        ) {
            DealNextActionSheet(
                actionType = state.nextActionType,
                actionAt = state.nextActionAt,
                note = state.nextActionNote,
                isSubmitting = state.isSubmitting,
                onTypeChange = viewModel::onNextActionTypeChange,
                onAtChange = viewModel::onNextActionAtChange,
                onNoteChange = viewModel::onNextActionNoteChange,
                onSubmit = viewModel::submitNextAction,
                onDismiss = { viewModel.toggleNextActionSheet(false) },
            )
        }
    }

    if (state.showFollowUpSheet) {
        DfModalBottomSheet(
            onDismissRequest = { viewModel.toggleFollowUpSheet(false) },
            dismissOnScrimOrSwipe = false,
        ) {
            DealFollowUpSheet(
                followUpType = state.followUpType,
                note = state.followUpNote,
                nextActionType = state.followUpNextType,
                nextActionAt = state.followUpNextAt,
                nextActionNote = state.followUpNextNote,
                isSubmitting = state.isSubmitting,
                onTypeChange = viewModel::onFollowUpTypeChange,
                onNoteChange = viewModel::onFollowUpNoteChange,
                onNextTypeChange = viewModel::onFollowUpNextTypeChange,
                onNextAtChange = viewModel::onFollowUpNextAtChange,
                onNextNoteChange = viewModel::onFollowUpNextNoteChange,
                onSubmit = viewModel::submitFollowUp,
                onDismiss = { viewModel.toggleFollowUpSheet(false) },
            )
        }
    }

    if (state.showEditSheet) {
        DfModalBottomSheet(
            onDismissRequest = { viewModel.toggleEditSheet(false) },
            dismissOnScrimOrSwipe = false,
        ) {
            DealEditSheet(
                title = state.editTitle,
                amount = state.editAmount,
                commissionRate = state.editCommissionRate,
                notes = state.editNotes,
                stages = state.stages,
                stageDefs = state.stageDefs,
                selectedStage = state.editStage.ifBlank { deal?.stage.orEmpty() },
                properties = state.propertyPicker,
                selectedPropertyId = state.editPropertyId,
                expectedCloseDate = state.editExpectedCloseDate,
                listingToken = state.editListingToken,
                probability = state.editProbability,
                contractNumber = state.editContractNumber,
                contractAmount = state.editContractAmount,
                contractDate = state.editContractDate,
                contractMetadataLocked = state.contractMetadataLocked,
                isSubmitting = state.isSubmitting,
                onTitleChange = viewModel::onEditTitleChange,
                onAmountChange = viewModel::onEditAmountChange,
                onCommissionRateChange = viewModel::onEditCommissionRateChange,
                onNotesChange = viewModel::onEditNotesChange,
                onStageChange = viewModel::onEditStageChange,
                onPropertySelect = viewModel::onEditPropertySelect,
                onExpectedCloseDateChange = viewModel::onEditExpectedCloseDateChange,
                onListingTokenChange = viewModel::onEditListingTokenChange,
                onProbabilityChange = viewModel::onEditProbabilityChange,
                onContractNumberChange = viewModel::onEditContractNumberChange,
                onContractAmountChange = viewModel::onEditContractAmountChange,
                onContractDateChange = viewModel::onEditContractDateChange,
                onPropertySearch = viewModel::onEditPropertySearch,
                onSave = viewModel::saveEdit,
                onDismiss = { viewModel.toggleEditSheet(false) },
            )
        }
    }

    if (state.showFinanceSheet && deal != null) {
        DfModalBottomSheet(
            onDismissRequest = { viewModel.toggleFinanceSheet(false) },
            dismissOnScrimOrSwipe = false,
        ) {
            DealFinanceSheet(
                dealKind = state.financeDealKind,
                commissionMode = state.financeCommissionMode,
                buyerRate = state.financeBuyerRate,
                sellerRate = state.financeSellerRate,
                buyerAmount = state.financeBuyerAmount,
                sellerAmount = state.financeSellerAmount,
                advisorPercent = state.financeAdvisorPercent,
                agencyPercent = state.financeAgencyPercent,
                costs = state.financeCosts,
                received = state.financeReceived,
                payoutStatus = state.financePayoutStatus,
                notes = state.financeNotes,
                basis = deal.contractAmount ?: deal.amount ?: 0L,
                isSubmitting = state.isSubmitting,
                onDealKindChange = viewModel::onFinanceDealKindChange,
                onCommissionModeChange = viewModel::onFinanceModeChange,
                onBuyerRateChange = viewModel::onFinanceBuyerRateChange,
                onSellerRateChange = viewModel::onFinanceSellerRateChange,
                onBuyerAmountChange = viewModel::onFinanceBuyerAmountChange,
                onSellerAmountChange = viewModel::onFinanceSellerAmountChange,
                onAdvisorPercentChange = viewModel::onFinanceAdvisorPercentChange,
                onAgencyPercentChange = viewModel::onFinanceAgencyPercentChange,
                onCostsChange = viewModel::onFinanceCostsChange,
                onReceivedChange = viewModel::onFinanceReceivedChange,
                onPayoutChange = viewModel::onFinancePayoutChange,
                onNotesChange = viewModel::onFinanceNotesChange,
                onSave = viewModel::saveFinance,
                onDismiss = { viewModel.toggleFinanceSheet(false) },
            )
        }
    }

    if (state.showDeleteDialog) {
        DfConfirmBottomSheet(
            title = "حذف معامله",
            message = "این معامله از پرونده شما حذف می‌شود. ادامه می‌دهید؟",
            confirmText = "حذف معامله",
            destructive = true,
            isSubmitting = state.isSubmitting,
            onConfirm = { viewModel.deleteDeal(onBack) },
            onDismiss = { viewModel.toggleDeleteDialog(false) },
        )
    }

    if (state.showLostReasonDialog) {
        DfModalBottomSheet(
            onDismissRequest = viewModel::dismissLostReasonDialog,
            dismissOnScrimOrSwipe = false,
        ) {
            ir.divarfiling.mobile.feature.crm.components.DealLostReasonSheet(
                selectedReason = state.lostReasonInput,
                onReasonChange = viewModel::onLostReasonChange,
                onConfirm = viewModel::confirmLostReason,
                onDismiss = viewModel::dismissLostReasonDialog,
                isSubmitting = state.isSubmitting,
            )
        }
    }

    if (state.showCommissionSheet && state.commissionData != null) {
        DfModalBottomSheet(onDismissRequest = { viewModel.toggleCommissionSheet(false) }) {
            ir.divarfiling.mobile.feature.crm.components.DealCommissionSplitSheet(
                data = state.commissionData!!,
                isSubmitting = state.isSubmitting,
                onSave = viewModel::saveCommissionSplits,
                onDismiss = { viewModel.toggleCommissionSheet(false) },
            )
        }
    }

    if (state.showMoreSheet) {
        DfModalBottomSheet(onDismissRequest = { viewModel.toggleMoreSheet(false) }) {
            DealDetailQuickActions(
                onEdit = {
                    viewModel.toggleMoreSheet(false)
                    viewModel.toggleEditSheet(true)
                },
                onFinance = {
                    viewModel.toggleMoreSheet(false)
                    viewModel.toggleFinanceSheet(true)
                },
                onDelete = {
                    viewModel.toggleMoreSheet(false)
                    viewModel.toggleDeleteDialog(true)
                },
                modifier = Modifier.padding(AppSpacing.screenHorizontal),
            )
        }
    }
}
