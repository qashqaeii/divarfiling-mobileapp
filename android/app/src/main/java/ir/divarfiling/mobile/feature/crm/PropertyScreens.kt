package ir.divarfiling.mobile.feature.crm

import ir.divarfiling.mobile.core.design.components.DfStableOutlinedTextField

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Surface
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.style.TextOverflow
import ir.divarfiling.mobile.core.design.components.DfPanelSearchField
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold
import ir.divarfiling.mobile.feature.filing.components.FilingChrome
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import ir.divarfiling.mobile.core.design.components.DfSnackbarHost as SnackbarHost
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import ir.divarfiling.mobile.core.design.components.DfMaterialTextButton as TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.launch
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfThemeColors
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.DossierShareKind
import ir.divarfiling.mobile.core.design.DossierShareFormatter
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.components.DossierShareSheet
import ir.divarfiling.mobile.core.share.DossierShareActions
import ir.divarfiling.mobile.core.design.components.DfDecorIcons
import ir.divarfiling.mobile.core.design.components.DfConfirmBottomSheet
import ir.divarfiling.mobile.core.design.components.DfModalBottomSheet
import ir.divarfiling.mobile.core.design.components.DfCardListSkeleton
import ir.divarfiling.mobile.core.design.components.DfCard
import ir.divarfiling.mobile.core.design.components.DfExportLinkButton
import ir.divarfiling.mobile.core.design.components.DfDetailPageHeader
import ir.divarfiling.mobile.core.design.components.DfDetailSkeleton
import ir.divarfiling.mobile.core.design.components.DfHeaderSections
import ir.divarfiling.mobile.core.design.components.DfEmptyState
import ir.divarfiling.mobile.core.design.components.DfEmptyVariant
import ir.divarfiling.mobile.core.design.components.DfErrorBanner
import ir.divarfiling.mobile.core.design.components.DfExportSheet
import ir.divarfiling.mobile.core.design.components.DfExtendedFab
import ir.divarfiling.mobile.core.export.ExportFormat
import ir.divarfiling.mobile.feature.export.ExportSecurityGate
import ir.divarfiling.mobile.feature.crm.components.PropertiesHeader
import ir.divarfiling.mobile.feature.crm.components.PropertyHeaderScrollPolicy
import ir.divarfiling.mobile.core.design.components.DfPrimaryButton
import ir.divarfiling.mobile.core.design.components.DfJalaliDateField
import ir.divarfiling.mobile.core.design.components.DfSecondaryButton
import androidx.compose.material3.Switch
import ir.divarfiling.mobile.core.design.components.DfPullRefresh
import ir.divarfiling.mobile.core.design.components.DfScreenContainerColor
import ir.divarfiling.mobile.core.design.components.DfFilterChipRow
import ir.divarfiling.mobile.core.design.components.DfFilterOption
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.feature.share.PublicShareSettingsSheet
import ir.divarfiling.mobile.feature.crm.components.PropertyContactMatchesSheet
import ir.divarfiling.mobile.feature.crm.components.PropertySuggestionResultSheet
import ir.divarfiling.mobile.feature.crm.components.suggestionMessage
import ir.divarfiling.mobile.feature.crm.components.PropertyDetailTabbedContent
import ir.divarfiling.mobile.feature.crm.components.PropertyTeamShareSheet
import ir.divarfiling.mobile.feature.team.AgencySpacePublishSheet
import ir.divarfiling.mobile.feature.crm.components.PropertyLocationMapPickerSheet
import ir.divarfiling.mobile.feature.crm.components.PropertyFormMode
import ir.divarfiling.mobile.feature.crm.components.PropertyFormSheet
import ir.divarfiling.mobile.feature.crm.components.PropertyLinkContactSheet
import ir.divarfiling.mobile.feature.crm.components.PropertyFilters
import ir.divarfiling.mobile.feature.crm.components.PropertyCabinetFormSheet
import ir.divarfiling.mobile.feature.crm.components.PropertyCabinetsManageSheet
import ir.divarfiling.mobile.feature.crm.components.PropertyFilingNav
import ir.divarfiling.mobile.feature.crm.components.PropertyFolderFormSheet
import ir.divarfiling.mobile.feature.crm.components.PropertyFoldersManageSheet
import ir.divarfiling.mobile.feature.crm.components.ArchiveDueFilterStrip
import ir.divarfiling.mobile.feature.crm.components.ArchiveReactivationDueSheet
import ir.divarfiling.mobile.feature.crm.components.ArchiveSmartKpiGrid
import ir.divarfiling.mobile.feature.crm.components.PropertyListCard
import ir.divarfiling.mobile.feature.ai.smartcommand.SmartCommandHost
import ir.divarfiling.mobile.feature.ai.smartcommand.SmartCommandProfileKey
import ir.divarfiling.mobile.feature.filing.components.SavedFiltersChipRow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PropertiesScreen(
    onBack: () -> Unit = {},
    onPropertyClick: (Long) -> Unit = {},
    onContactClick: (Long) -> Unit = {},
    onPropertyDuplicated: (Long) -> Unit = {},
    onNavigateMap: () -> Unit = {},
    onNavigateNotifications: () -> Unit = {},
    onNavigateSettings: () -> Unit = {},
    onSmartCommandNavigateToday: () -> Unit = {},
    onSmartCommandNavigateContacts: () -> Unit = {},
    onNavigateMarketplace: () -> Unit = {},
    onNavigateImport: (() -> Unit)? = null,
    viewModel: PropertiesViewModel = hiltViewModel(),
    publisher: ir.divarfiling.mobile.feature.marketplace.MarketplacePublisherViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val publication by publisher.state.collectAsStateWithLifecycle()
    ir.divarfiling.mobile.feature.marketplace.MarketplacePublicationSheet(publication, publisher)
    LaunchedEffect(publication.revision) { if (publication.revision > 0) viewModel.refresh() }
    val context = LocalContext.current
    val snackbar = remember { SnackbarHostState() }
    val listState = androidx.compose.foundation.lazy.rememberLazyListState()
    // Only actual user-driven list movement changes the chrome; flings, pagination
    // and pull-to-refresh overscroll must not toggle it.
    val scrollThreshold = with(LocalDensity.current) { 24.dp.toPx() }
    val headerPolicy = remember(scrollThreshold) { PropertyHeaderScrollPolicy(scrollThreshold) }
    var controlsExpanded by remember { mutableStateOf(true) }
    val headerScroll = remember(listState, headerPolicy) {
        object : NestedScrollConnection {
            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                if (source == NestedScrollSource.UserInput) {
                    controlsExpanded = headerPolicy.onScroll(consumed.y, !listState.canScrollBackward)
                }
                return Offset.Zero
            }
        }
    }
    LaunchedEffect(listState, headerPolicy) {
        snapshotFlow { !listState.canScrollBackward }.collect { atTop ->
            if (atTop) controlsExpanded = headerPolicy.expand()
        }
    }
    var showDivarImport by remember { mutableStateOf(false) }
    if (showDivarImport) {
        ir.divarfiling.mobile.feature.crm.divarimport.DivarImportSheet(
            onDismiss = { showDivarImport = false },
            onOpenProperty = { id ->
                showDivarImport = false
                viewModel.refresh()
                onPropertyClick(id)
            },
        )
    }
    var showFilingOrganizer by rememberSaveable { mutableStateOf(false) }
    var showPropertyTools by rememberSaveable { mutableStateOf(false) }
    var showPropertyFilters by rememberSaveable { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val filterCount = listOf(state.transactionStatus != null, state.dealMode != null, state.propertyType != null,
        state.cityQuery.isNotBlank(), state.neighborhood.isNotBlank(), state.street.isNotBlank(), state.selectedCabinetId != null || state.selectedFolderId != null,
        state.archiveScope == PropertyArchiveScope.ARCHIVED && state.archiveDueFilter != ir.divarfiling.mobile.feature.crm.components.ArchiveDueFilter.ALL).count { it }
    val organizerActive = state.selectedCabinetId != null || state.selectedFolderId != null
    val hasSavableCriteria = state.query.isNotBlank() ||
        state.transactionStatus != null ||
        state.dealMode != null ||
        state.propertyType != null ||
        state.cityQuery.isNotBlank() || state.neighborhood.isNotBlank() || state.street.isNotBlank() ||
        state.selectedFolderId != null

    if (state.showDeleteFolderDialog) {
        DfConfirmBottomSheet(
            title = "حذف زونکن",
            message = "«${state.folderPendingDelete?.name.orEmpty()}» حذف شود؟ فایل‌های داخل آن حذف نمی‌شوند.",
            confirmText = "حذف",
            destructive = true,
            isSubmitting = state.isSubmittingFolder,
            onConfirm = viewModel::confirmDeleteFolder,
            onDismiss = viewModel::dismissDeleteFolderDialog,
        )
    }

    if (state.showDeleteCabinetDialog) {
        DfConfirmBottomSheet(
            title = "حذف کمد",
            message = "کمد حذف می‌شود اما زونکن‌ها و فایل‌های داخل آن حذف نمی‌شوند.",
            confirmText = "حذف",
            destructive = true,
            isSubmitting = state.isSubmittingCabinet,
            onConfirm = viewModel::confirmDeleteCabinet,
            onDismiss = viewModel::dismissDeleteCabinetDialog,
        )
    }

    if (state.showDuplicateDialog) {
        DfConfirmBottomSheet(
            title = "کپی این فایل ساخته شود؟",
            message = "یک فایل جدید با همین اطلاعات ساخته می‌شود و می‌توانید مشخصات آن را تغییر دهید.",
            confirmText = "ساخت کپی",
            cancelText = "انصراف",
            isSubmitting = state.isDuplicating,
            onConfirm = viewModel::confirmDuplicateProperty,
            onDismiss = viewModel::dismissDuplicateDialog,
        )
    }

    LaunchedEffect(state.duplicateNavigateId) {
        state.duplicateNavigateId?.let { newId ->
            onPropertyDuplicated(newId)
            viewModel.consumeDuplicateNavigate()
            snackbar.showSnackbar("فایل جدید ساخته شد")
        }
    }

    if (state.showSaveFilterDialog) {
        AlertDialog(
            onDismissRequest = viewModel::dismissSaveFilterDialog,
            title = { Text("ذخیره فیلتر املاک من") },
            text = {
                DfStableOutlinedTextField(
                    value = state.saveFilterName,
                    onValueChange = viewModel::onSaveFilterNameChange,
                    label = { Text("نام فیلتر") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                TextButton(onClick = viewModel::saveCurrentFilter) { Text("ذخیره") }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissSaveFilterDialog) { Text("انصراف") }
            },
        )
    }

    LaunchedEffect(listState, state.hasMore, state.isLoadingMore, state.isLoading) {
        snapshotFlow {
            val info = listState.layoutInfo
            val lastVisible = info.visibleItemsInfo.lastOrNull()?.index ?: 0
            lastVisible >= info.totalItemsCount - 4 && info.totalItemsCount > 0
        }.collect { nearEnd ->
            if (nearEnd && state.hasMore && !state.isLoadingMore && !state.isLoading) {
                viewModel.loadMore()
            }
        }
    }

    LaunchedEffect(state.error, state.exportMessage, state.successMessage) {
        state.error?.let {
            snackbar.showSnackbar(it)
            viewModel.clearError()
        }
        state.exportMessage?.let {
            snackbar.showSnackbar(it)
            viewModel.clearExportMessage()
        }
        state.successMessage?.let {
            snackbar.showSnackbar(it)
            viewModel.clearSuccessMessage()
        }
    }

    if (state.showArchiveDueSheet) {
        DfModalBottomSheet(onDismissRequest = viewModel::dismissArchiveDueSheet) {
            ArchiveReactivationDueSheet(
                title = "سررسید بازبینی فایل",
                subtitle = state.archiveDueTargetLabel.ifBlank { "فایل بایگانی" },
                reactivationDueJalali = state.archiveDueJalali,
                isSubmitting = state.archiveDueSubmitting,
                onDueChange = viewModel::onArchiveDueJalaliChange,
                onSave = viewModel::saveArchiveDue,
                onClear = viewModel::clearArchiveDue,
                onDismiss = viewModel::dismissArchiveDueSheet,
            )
        }
    }

    if (state.showBulkConfirm) {
        val eligibleCount = state.bulkConfirmEligibleCount
        when (state.bulkConfirmAction) {
            PropertyBulkConfirmAction.RESTORE -> {
                DfConfirmBottomSheet(
                    title = "بازیابی فایل‌های انتخاب‌شده",
                    message = "${DateUtils.toPersianDigits(eligibleCount.toString())} فایل بایگانی‌شده به فهرست جاری بازگردانده می‌شود.",
                    confirmText = "بازیابی",
                    isSubmitting = state.bulkSubmitting,
                    onConfirm = viewModel::confirmBulkRestore,
                    onDismiss = viewModel::dismissBulkConfirm,
                )
            }
            PropertyBulkConfirmAction.ARCHIVE -> {
                DfModalBottomSheet(onDismissRequest = viewModel::dismissBulkConfirm) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = AppSpacing.screenHorizontal)
                            .padding(bottom = AppSpacing.lg)
                            .navigationBarsPadding(),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                    ) {
                        Text(
                            "بایگانی ${DateUtils.toPersianDigits(eligibleCount.toString())} فایل",
                            style = AppTypography.cardTitle,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            if (state.archiveScope == PropertyArchiveScope.ALL) {
                                "فقط فایل‌های جاری (غیربایگانی) در انتخاب، بایگانی می‌شوند."
                            } else {
                                "فایل‌ها از فهرست جاری خارج می‌شوند اما اطلاعاتشان حفظ می‌شود."
                            },
                            style = AppTypography.bodyDescription,
                            color = DfThemeColors.textSecondary(),
                        )
                        DfStableOutlinedTextField(
                            value = state.bulkArchiveReason,
                            onValueChange = viewModel::onBulkArchiveReasonChange,
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("دلیل (اختیاری)") },
                            enabled = !state.bulkSubmitting,
                            singleLine = true,
                        )
                        DfPrimaryButton(
                            text = if (state.bulkSubmitting) "در حال ثبت…" else "انتقال به بایگانی",
                            onClick = viewModel::confirmBulkArchive,
                            enabled = !state.bulkSubmitting,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        DfSecondaryButton(
                            text = "انصراف",
                            onClick = viewModel::dismissBulkConfirm,
                            enabled = !state.bulkSubmitting,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
            null -> Unit
        }
    }

    Scaffold(
        containerColor = DfScreenContainerColor,
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            if (state.selectMode && state.selectedPropertyIds.isNotEmpty()) {
                Surface(color = DfThemeColors.surface(), shadowElevation = 0.dp) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = AppSpacing.md, vertical = AppSpacing.sm),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("${DateUtils.toPersianDigits(state.selectedPropertyIds.size.toString())} فایل انتخاب شده",
                            style = AppTypography.labelSmall, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        TextButton(onClick = viewModel::toggleSelectMode, enabled = !state.bulkSubmitting) { Text("لغو انتخاب") }
                    }
                    val selectedProperties = state.properties.filter { it.id in state.selectedPropertyIds }
                    TextButton(onClick = {
                        CrmBulkPrint.open(context, "املاک انتخاب‌شده", listOf("عنوان", "نوع معامله", "موقعیت", "متراژ"),
                            selectedProperties.map { listOf(it.title, it.dealMode.orEmpty(), PropertyFilters.locationLabel(it), PropertyFilters.formatArea(it.area).orEmpty()) })
                    }, enabled = !state.bulkSubmitting && selectedProperties.size == state.selectedPropertyIds.size) { Text("چاپ / PDF") }
                    Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                        DfPrimaryButton(
                            text = "اشتراک‌گذاری",
                            onClick = {
                                val message = selectedProperties.joinToString("\n\n──────────\n\n") {
                                    DossierShareFormatter.fromProperty(it)
                                }
                                if (message.isNotBlank()) DossierShareActions.shareText(context, message, "اشتراک املاک انتخاب‌شده")
                            },
                            enabled = selectedProperties.isNotEmpty() && !state.bulkSubmitting,
                            modifier = Modifier.weight(1f),
                        )
                        DfSecondaryButton(
                            text = "کپی اطلاعات",
                            onClick = {
                                val message = selectedProperties.joinToString("\n\n──────────\n\n") {
                                    DossierShareFormatter.fromProperty(it)
                                }
                                if (message.isNotBlank()) DossierShareActions.copyToClipboard(context, message, "selected_properties")
                            },
                            enabled = selectedProperties.isNotEmpty() && !state.bulkSubmitting,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (state.archiveScope != PropertyArchiveScope.ARCHIVED) {
                        ir.divarfiling.mobile.core.design.components.DfFeatureAction(text = "انتشار گروهی در بازار", icon = DfIcons.Upload, onClick = { publisher.openBulk(state.selectedPropertyIds) },
                            enabled = !state.bulkSubmitting, modifier = Modifier.fillMaxWidth())
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                        when (state.archiveScope) {
                            PropertyArchiveScope.ARCHIVED -> {
                                DfPrimaryButton(
                                    text = "بازیابی انتخاب‌شده‌ها",
                                    onClick = viewModel::requestBulkRestoreConfirm,
                                    enabled = !state.bulkSubmitting,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            PropertyArchiveScope.ALL -> {
                                DfSecondaryButton(
                                    text = "بایگانی جاری‌ها",
                                    onClick = viewModel::requestBulkArchiveConfirm,
                                    enabled = !state.bulkSubmitting,
                                    modifier = Modifier.weight(1f),
                                )
                                DfSecondaryButton(
                                    text = "بازیابی بایگانی‌ها",
                                    onClick = viewModel::requestBulkRestoreConfirm,
                                    enabled = !state.bulkSubmitting,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            else -> {
                                DfPrimaryButton(
                                    text = "بایگانی انتخاب‌شده‌ها",
                                    onClick = viewModel::requestBulkArchiveConfirm,
                                    enabled = !state.bulkSubmitting,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }

                    }
                }
                }
            }
        },
    ) { padding ->
        val listBottomPad = AppSpacing.lg
        Column(
            modifier = Modifier.fillMaxSize().padding(padding)
                .consumeWindowInsets(padding).statusBarsPadding(),
        ) {
            PropertiesHeader(
                userName = state.userName,
                notificationCount = state.notificationBadgeCount,
                onNotificationsClick = onNavigateNotifications,
                onMenuClick = { showPropertyTools = true },
                onBack = onBack,
                onAddClick = if (!state.selectMode && state.archiveScope == PropertyArchiveScope.ACTIVE) ({ viewModel.toggleCreate(true) }) else null,
                smartEntry = if (state.archiveScope == PropertyArchiveScope.ACTIVE) ({
                    SmartCommandHost(profile = SmartCommandProfileKey.PROPERTIES,
                    onNavigateContact = onContactClick, onNavigateProperty = onPropertyClick,
                    onNavigateTodayContext = onSmartCommandNavigateToday,
                    onNavigateContactsContext = onSmartCommandNavigateContacts,
                    compactEntry = true)
                }) else null,
                onSelectClick = viewModel::toggleSelectMode,
                selectionMode = state.selectMode,
                summary = if (state.selectMode) {
                    "${DateUtils.toPersianDigits(state.selectedPropertyIds.size.toString())} انتخاب"
                } else {
                    val count = state.propertiesTotal.takeIf { it > 0 } ?: state.properties.size
                    "${DateUtils.toPersianDigits(count.toString())} فایل · ${state.archiveScope.label}"
                },
                onExpandControls = if (!controlsExpanded) {
                    { controlsExpanded = headerPolicy.expand() }
                } else null,
            )
            AnimatedVisibility(
                visible = controlsExpanded,
                enter = expandVertically(expandFrom = Alignment.Top),
                exit = shrinkVertically(shrinkTowards = Alignment.Top),
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(horizontal = AppSpacing.screenHorizontal)
                        .padding(bottom = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        DfPanelSearchField(
                            query = state.query,
                            onQueryChange = viewModel::onQueryChange,
                            placeholder = "جستجوی فایل یا کد ملک",
                            onSearch = { focusManager.clearFocus(); viewModel.search() },
                            modifier = Modifier.weight(1f),
                            compact = true,
                        )
                        Surface(
                            onClick = { focusManager.clearFocus(); showPropertyFilters = true },
                            shape = FilingChrome.shapeSmall,
                            color = DfThemeColors.surface(),
                            border = FilingChrome.border(emphasized = filterCount > 0),
                        ) {
                            Row(
                                Modifier.heightIn(min = 48.dp).padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Icon(DfIcons.Filter, contentDescription = "فیلترها",
                                    tint = if (filterCount > 0) DfThemeColors.primary() else DfThemeColors.textSecondary(),
                                    modifier = Modifier.size(20.dp))
                                if (filterCount > 0) Text(DateUtils.toPersianDigits(filterCount.toString()),
                                    style = AppTypography.labelSmall, color = DfThemeColors.primary())
                            }
                        }
                        IconButton(onClick = { focusManager.clearFocus(); showFilingOrganizer = true },
                            modifier = Modifier.size(48.dp)) {
                            Icon(DfIcons.Folder, contentDescription = "کمد و زونکن",
                                tint = if (organizerActive) DfThemeColors.primary() else DfThemeColors.textSecondary(),
                                modifier = Modifier.size(20.dp))
                        }
                    }
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = FilingChrome.shapeSmall,
                            color = DfThemeColors.surface(),
                            border = FilingChrome.border(),
                        ) {
                            Row(Modifier.fillMaxWidth().selectableGroup()) {
                                PropertyArchiveScope.entries.forEach { scope ->
                                    val active = scope == state.archiveScope
                                    Surface(
                                        modifier = Modifier.weight(1f).selectable(
                                            selected = active,
                                            role = Role.Tab,
                                            onClick = { focusManager.clearFocus(); viewModel.onArchiveScopeChange(scope) },
                                        ),
                                        shape = FilingChrome.shapeSmall,
                                        color = if (active) DfThemeColors.primary().copy(alpha = 0.10f) else DfThemeColors.surface(),
                                    ) {
                                        Box(Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(horizontal = 2.dp),
                                            contentAlignment = Alignment.Center) {
                                            Text(scope.label, style = AppTypography.labelSmall,
                                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                                color = if (active) DfThemeColors.primary() else DfThemeColors.textSecondary(),
                                                maxLines = 2, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                }
                            }
                        }
                        IconButton(onClick = onNavigateMap, modifier = Modifier.size(48.dp)) {
                            Icon(DfIcons.Map, contentDescription = "نقشه املاک من",
                                tint = DfThemeColors.textSecondary(), modifier = Modifier.size(20.dp))
                        }

                    }
                    if (organizerActive) {
                        Surface(
                            onClick = { showFilingOrganizer = true },
                            shape = FilingChrome.shapeSmall,
                            color = DfThemeColors.primary().copy(alpha = 0.08f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(Modifier.heightIn(min = 48.dp).padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(DfIcons.Folder, contentDescription = null, tint = DfThemeColors.primary(),
                                    modifier = Modifier.size(16.dp))
                                Text(state.propertyFolders.firstOrNull { it.id == state.selectedFolderId }?.name
                                    ?: state.propertyCabinets.firstOrNull { it.id.toString() == state.selectedCabinetId }?.name
                                    ?: "محدوده کمد یا زونکن فعال است", Modifier.weight(1f), style = AppTypography.meta,
                                    color = DfThemeColors.primary(), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Icon(DfIcons.ChevronDown, contentDescription = "تغییر محدوده",
                                    tint = DfThemeColors.primary(), modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
            DfPullRefresh(
                isRefreshing = state.isRefreshing,
                onRefresh = viewModel::refresh,
                modifier = Modifier.weight(1f).fillMaxWidth(),
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize().nestedScroll(headerScroll),
                    contentPadding = PaddingValues(top = 4.dp, bottom = listBottomPad),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    state.error?.let {
                        item {
                            DfErrorBanner(
                                it,
                                modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                            )
                        }
                    }
                    if (state.isLoading && state.properties.isEmpty()) {
                        item {
                            DfCardListSkeleton(
                                count = 5,
                                modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                            )
                        }
                    } else if (state.properties.isEmpty()) {
                        val hasActiveFilters = state.query.isNotBlank() ||
                            state.transactionStatus != null ||
                            state.dealMode != null ||
                            state.propertyType != null ||
                            state.cityQuery.isNotBlank() || state.neighborhood.isNotBlank() || state.street.isNotBlank() ||
                            state.selectedCabinetId != null ||
                            state.selectedFolderId != null
                        val emptyTitle = when {
                            hasActiveFilters -> "نتیجه‌ای با این فیلتر نیست"
                            state.archiveScope == PropertyArchiveScope.ARCHIVED -> "هنوز فایلی بایگانی نشده"
                            else -> "اولین ملک را ثبت کنید"
                        }
                        val emptySubtitle = when {
                            hasActiveFilters -> "فیلترها یا جستجو را تغییر دهید"
                            state.archiveScope == PropertyArchiveScope.ARCHIVED ->
                                "فایل‌هایی که فعلاً به آن‌ها نیاز ندارید، می‌توانند بدون حذف اطلاعات در بایگانی نگهداری شوند."
                            else -> "با «فایل جدید» اضافه کنید یا از جزئیات آگهی تبدیل کنید"
                        }
                        item {
                            DfEmptyState(
                                title = emptyTitle,
                                subtitle = emptySubtitle,
                                variant = if (hasActiveFilters) DfEmptyVariant.NoResults else DfEmptyVariant.Empty,
                                actionLabel = if (!hasActiveFilters && state.archiveScope == PropertyArchiveScope.ACTIVE) {
                                    "فایل جدید"
                                } else {
                                    null
                                },
                                onAction = if (!hasActiveFilters && state.archiveScope == PropertyArchiveScope.ACTIVE) {
                                    { viewModel.toggleCreate(true) }
                                } else {
                                    null
                                },
                                modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                            )
                        }
                    } else {
                        items(state.properties, key = { it.id }) { prop ->
                            PropertyListCard(
                                property = prop,
                                onClick = { if (!state.selectMode) onPropertyClick(prop.id) },
                                onDuplicate = if (state.selectMode || state.archiveScope != PropertyArchiveScope.ACTIVE) {
                                    null
                                } else {
                                    { viewModel.requestDuplicateProperty(prop.id) }
                                },
                                selectionMode = state.selectMode,
                                selected = prop.id in state.selectedPropertyIds,
                                onToggleSelect = { viewModel.togglePropertySelected(prop.id) },
                                onLongSelect = {
                                    if (!state.selectMode) viewModel.toggleSelectMode()
                                    viewModel.togglePropertySelected(prop.id)
                                },
                                onArchiveDueClick = if (prop.isArchived && !state.selectMode) {
                                    { viewModel.openArchiveDueSheet(prop) }
                                } else {
                                    null
                                },
                                modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                            )
                        }
                        if (state.isLoadingMore) {
                            item {
                                DfCardListSkeleton(
                                    count = 2,
                                    modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                                )
                            }
                        } else if (state.hasMore) {
                            item {
                                DfSecondaryButton(
                                    text = "نمایش فایل‌های بیشتر",
                                    onClick = viewModel::loadMore,
                                    modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showPropertyFilters) {
        androidx.compose.runtime.LaunchedEffect(Unit) { viewModel.loadLocationOptions() }
        var city by rememberSaveable { mutableStateOf(state.cityQuery) }
        var neighborhood by rememberSaveable { mutableStateOf(state.neighborhood) }
        var street by rememberSaveable { mutableStateOf(state.street) }
        var tx by rememberSaveable { mutableStateOf(state.transactionStatus) }
        var deal by rememberSaveable { mutableStateOf(state.dealMode) }
        var type by rememberSaveable { mutableStateOf(state.propertyType) }
        val apply = {
            focusManager.clearFocus()
            viewModel.applyPropertyFilters(city, neighborhood, street, tx, deal, type)
            showPropertyFilters = false
        }
        DfModalBottomSheet(onDismissRequest = { showPropertyFilters = false }) {
            DfSheetScaffold(title = "فیلتر املاک", subtitle = "موقعیت، نوع معامله و وضعیت فایل",
                onClose = { showPropertyFilters = false }, compactContent = true, bodyHeightFraction = .88f,
                footer = {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DfSecondaryButton(text = "پاک کردن", onClick = {
                            city = ""; neighborhood = ""; street = ""; tx = null; deal = null; type = null
                        }, modifier = Modifier.weight(1f))
                        DfPrimaryButton(text = "اعمال فیلتر", onClick = apply, modifier = Modifier.weight(1f))
                    }
                }) {
                ir.divarfiling.mobile.feature.crm.components.PersonalPropertyFilterBody(
                    city = city, neighborhood = neighborhood, street = street,
                    transactionStatus = tx, dealMode = deal, propertyType = type,
                    onCity = { city = it }, onNeighborhood = { neighborhood = it }, onStreet = { street = it },
                    onTransactionStatus = { tx = it }, onDealMode = { deal = it }, onPropertyType = { type = it },
                    options = state.locationOptions, loading = state.locationsLoading,
                    error = state.locationsError, retry = viewModel::loadLocationOptions,
                )
                if (state.archiveScope == PropertyArchiveScope.ARCHIVED) {
                    ArchiveDueFilterStrip(selectedFilter = state.archiveDueFilter, onFilterSelect = viewModel::onArchiveDueFilterChange)
                }
                if (listOf(city, neighborhood, street).any { it.isNotBlank() } || tx != null || deal != null || type != null || hasSavableCriteria) {
                    TextButton(onClick = { apply(); viewModel.openSaveFilterDialog() }) {
                        Text("ذخیره فیلتر برای استفاده مجدد", style = AppTypography.labelLarge)
                    }
                }
                if (state.savedFilters.isNotEmpty()) {
                    SavedFiltersChipRow(filters = state.savedFilters, activeId = state.activeSavedFilterId,
                        onSelect = { showPropertyFilters = false; viewModel.applySavedFilter(it) },
                        onPin = viewModel::pinSavedFilter, onDelete = viewModel::deleteSavedFilter)
                }
            }
        }
    }

    if (showPropertyTools) {
        DfModalBottomSheet(onDismissRequest = { showPropertyTools = false }) {
            DfSheetScaffold(
                title = "ابزارهای املاک من",
                subtitle = "ثبت، سازمان‌دهی و مدیریت فایل‌ها",
                onClose = { showPropertyTools = false },
                compactContent = true,
                bodyHeightFraction = .78f,
            ) {
                Text(
                    "ثبت و ورود فایل",
                    style = AppTypography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = DfThemeColors.textSecondary(),
                    modifier = Modifier.padding(top = 4.dp, bottom = 2.dp),
                )
                PropertyWorkspaceAction("افزودن ملک", "ثبت فایل جدید در املاک من", DfIcons.Plus) {
                    showPropertyTools = false
                    viewModel.toggleCreate(true)
                }
                PropertyWorkspaceAction("افزودن از لینک دیوار", "ثبت سریع آگهی از لینک", DfIcons.Building) {
                    showPropertyTools = false
                    showDivarImport = true
                }
                if (onNavigateImport != null) {
                    PropertyWorkspaceAction("ورود گروهی", "وارد کردن چند فایل به‌صورت یکجا", DfIcons.Upload) {
                        showPropertyTools = false
                        onNavigateImport()
                    }
                }
                Text(
                    "سازمان‌دهی و انتشار",
                    style = AppTypography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = DfThemeColors.textSecondary(),
                    modifier = Modifier.padding(top = 10.dp, bottom = 2.dp),
                )
                PropertyWorkspaceAction("کمد و زونکن", "دسته‌بندی و مدیریت پوشه‌های املاک", DfIcons.Folder) {
                    showPropertyTools = false
                    showFilingOrganizer = true
                }
                PropertyWorkspaceAction("بازار املاک", "مدیریت فایل‌های منتشرشده", DfIcons.Building) {
                    showPropertyTools = false
                    onNavigateMarketplace()
                }
                if (state.properties.isNotEmpty() && state.archiveScope == PropertyArchiveScope.ACTIVE) {
                    Text(
                        "گزارش و خروجی",
                        style = AppTypography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = DfThemeColors.textSecondary(),
                        modifier = Modifier.padding(top = 10.dp, bottom = 2.dp),
                    )
                    PropertyWorkspaceAction("دریافت خروجی", "Excel، JSON یا CSV", DfIcons.Download) {
                        showPropertyTools = false
                        viewModel.openExportSheet()
                    }
                }
                if (state.archiveScope == PropertyArchiveScope.ARCHIVED) {
                    Text(
                        "پیگیری بایگانی",
                        style = AppTypography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = DfThemeColors.textSecondary(),
                        modifier = Modifier.padding(top = 10.dp, bottom = 2.dp),
                    )
                    state.archiveKpi?.let { kpi ->
                        ArchiveSmartKpiGrid(
                            kpi = kpi,
                            selectedFilter = state.archiveDueFilter,
                            onFilterSelect = {
                                viewModel.onArchiveDueFilterChange(it)
                                showPropertyTools = false
                            },
                        )
                    }
                    ArchiveDueFilterStrip(
                        selectedFilter = state.archiveDueFilter,
                        onFilterSelect = {
                            viewModel.onArchiveDueFilterChange(it)
                            showPropertyTools = false
                        },
                    )
                }
            }
        }
    }
    if(showFilingOrganizer) {
        DfModalBottomSheet(onDismissRequest = { showFilingOrganizer = false }) {
            DfSheetScaffold(title = "کمد و زونکن", subtitle = "مدیریت دسته‌بندی و پوشه‌های املاک", onClose = { showFilingOrganizer = false }, compactContent = true, bodyHeightFraction = .86f,
                footer = { DfPrimaryButton(text = "نمایش فایل‌ها", onClick = { showFilingOrganizer = false }, modifier = Modifier.fillMaxWidth()) }) {
                PropertyFilingNav(
                        cabinets = state.propertyCabinets,
                        folders = state.propertyFolders,
                        selectedCabinetId = state.selectedCabinetId,
                        selectedFolderId = state.selectedFolderId,
                        unassignedFolderCount = state.unassignedFolderCount,
                        totalCount = if (state.archiveScope == PropertyArchiveScope.ACTIVE) {
                            state.propertiesTotal.takeIf { it > 0 }
                                ?: state.propertyFolders.sumOf { it.propertyCount }
                        } else {
                            0
                        },
                        onSelectAllCabinets = viewModel::clearPropertyCabinetFilter,
                        onSelectCabinet = viewModel::selectPropertyCabinet,
                        onSelectUnassigned = viewModel::selectUnassignedCabinet,
                        onCreateCabinet = { showFilingOrganizer = false; viewModel.openCreateCabinetDialog() },
                        onManageCabinets = { showFilingOrganizer = false; viewModel.openManageCabinetsSheet() },
                        onSelectAllFolders = viewModel::clearPropertyFolderFilter,
                        onSelectFolder = viewModel::selectPropertyFolder,
                        onCreateFolder = { showFilingOrganizer = false; viewModel.openCreateFolderDialog() },
                        onManageFolders = { showFilingOrganizer = false; viewModel.openManageFoldersSheet() },
                        )
            }
        }
    }

    if (state.showManageCabinetsSheet) {
        DfModalBottomSheet(onDismissRequest = viewModel::dismissManageCabinetsSheet) {
            PropertyCabinetsManageSheet(
                cabinets = state.manageCabinetsOrder,
                isSavingOrder = state.isSavingCabinetOrder,
                onMoveUp = viewModel::moveManageCabinetUp,
                onMoveDown = viewModel::moveManageCabinetDown,
                onPin = viewModel::toggleCabinetPin,
                onEdit = viewModel::openEditCabinet,
                onDelete = viewModel::requestDeleteCabinet,
                onSaveOrder = viewModel::saveManageCabinetOrder,
                onClose = viewModel::dismissManageCabinetsSheet,
                onCreateNew = {
                    viewModel.dismissManageCabinetsSheet()
                    viewModel.openCreateCabinetDialog()
                },
            )
        }
    }

    if (state.showCabinetFormSheet) {
        DfModalBottomSheet(onDismissRequest = viewModel::dismissCabinetFormSheet) {
            PropertyCabinetFormSheet(
                title = if (state.editingCabinet == null) "کمد جدید" else "ویرایش کمد",
                name = state.cabinetFormName,
                description = state.cabinetFormDescription,
                selectedColor = state.cabinetFormColor,
                selectedIcon = state.cabinetFormIcon,
                isPinned = state.cabinetFormPinned,
                isSubmitting = state.isSubmittingCabinet,
                showDelete = state.editingCabinet != null,
                onNameChange = viewModel::onCabinetFormNameChange,
                onDescriptionChange = viewModel::onCabinetFormDescriptionChange,
                onColorChange = viewModel::onCabinetFormColorChange,
                onIconChange = viewModel::onCabinetFormIconChange,
                onPinnedChange = viewModel::onCabinetFormPinnedChange,
                onSubmit = viewModel::saveCabinetForm,
                onDelete = {
                    state.editingCabinet?.let(viewModel::requestDeleteCabinet)
                },
            )
        }
    }

    if (state.showManageFoldersSheet) {
        DfModalBottomSheet(onDismissRequest = viewModel::dismissManageFoldersSheet) {
            PropertyFoldersManageSheet(
                folders = state.manageFoldersOrder,
                isSavingOrder = state.isSavingFolderOrder,
                onMoveUp = viewModel::moveManageFolderUp,
                onMoveDown = viewModel::moveManageFolderDown,
                onPin = viewModel::toggleFolderPin,
                onEdit = viewModel::openEditFolder,
                onDelete = viewModel::requestDeleteFolder,
                onSaveOrder = viewModel::saveManageFolderOrder,
                onClose = viewModel::dismissManageFoldersSheet,
                onCreateNew = {
                    viewModel.dismissManageFoldersSheet()
                    viewModel.openCreateFolderDialog()
                },
            )
        }
    }

    if (state.showFolderFormSheet) {
        DfModalBottomSheet(onDismissRequest = viewModel::dismissFolderFormSheet) {
            PropertyFolderFormSheet(
                title = if (state.editingFolder == null) "زونکن جدید" else "ویرایش زونکن",
                name = state.folderFormName,
                description = state.folderFormDescription,
                selectedColor = state.folderFormColor,
                selectedIcon = state.folderFormIcon,
                isPinned = state.folderFormPinned,
                isSubmitting = state.isSubmittingFolder,
                showDelete = state.editingFolder != null,
                onNameChange = viewModel::onFolderFormNameChange,
                onDescriptionChange = viewModel::onFolderFormDescriptionChange,
                onColorChange = viewModel::onFolderFormColorChange,
                onIconChange = viewModel::onFolderFormIconChange,
                onPinnedChange = viewModel::onFolderFormPinnedChange,
                availableCabinets = state.propertyCabinets,
                selectedCabinetId = state.folderFormCabinetId,
                onCabinetChange = viewModel::onFolderFormCabinetChange,
                onSubmit = viewModel::saveFolderForm,
                onDelete = {
                    state.editingFolder?.let(viewModel::requestDeleteFolder)
                },
            )
        }
    }

    if (state.showCreateDialog) {
        DfModalBottomSheet(
            onDismissRequest = { viewModel.toggleCreate(false) },
            dismissOnScrimOrSwipe = false,
        ) {
            PropertyFormSheet(
                mode = PropertyFormMode.Create,
                form = state.createForm,
                isSubmitting = state.isSubmittingCreate,
                isUploadingImages = state.isUploadingImages,
                onFormChange = viewModel::onCreateFormReplace,
                onGalleryImagesSelected = viewModel::onCreateGalleryImagesSelected,
                onSubmit = viewModel::submitCreate,
                onDismiss = { viewModel.toggleCreate(false) },
            )
        }
    }

    if (state.showExportSheet) {
        DfModalBottomSheet(onDismissRequest = viewModel::dismissExportSheet) {
            androidx.compose.runtime.LaunchedEffect(Unit) { viewModel.loadLocationOptions() }
            var exportFilters by remember { mutableStateOf(buildMap<String, String> {
                put("archive_scope", state.archiveScope.apiValue)
                put("q", state.query)
                state.city?.let { put("city", it) }
                put("neighborhood", state.neighborhood)
                put("street", state.street)
                state.dealMode?.let { put("deal_mode", it) }
                state.propertyType?.let { put("property_type", it) }
                state.transactionStatus?.let { put("transaction_status", it) }
                state.selectedFolderId?.let { put("folder_id", it.toString()) }
                state.selectedCabinetId?.takeIf { state.selectedFolderId == null }?.let { put("cabinet_id", it) }
                if (state.archiveScope == PropertyArchiveScope.ARCHIVED) state.archiveDueFilter.apiValue?.let { put("archive_due", it) }
            }) }
            DfExportSheet(
                title = "خروجی املاک من",
                subtitle = "انتخاب فرمت و دریافت فایل",
                formats = listOf(ExportFormat.XLSX, ExportFormat.JSON, ExportFormat.CSV),
                isExporting = state.isExporting,
                onSelect = { format -> viewModel.exportProperties(context, format, exportFilters) },
                filtersContent = { ir.divarfiling.mobile.feature.crm.components.CrmExportFilters(true, exportFilters, { exportFilters = it }, state.isExporting, state.locationOptions, state.locationsLoading, viewModel::loadLocationOptions) },
                onDismiss = viewModel::dismissExportSheet,
                summaryTitle = "املاک من",
                summaryMeta = "محدوده و فیلترهای خروجی را انتخاب کنید",
                summaryHint = "خروجی از بخش املاک من ساخته می‌شود و پس از آماده‌سازی قابل اشتراک است.",
            )
        }
    }

    ExportSecurityGate(
        visible = state.showExportSecuritySheet,
        exportLabel = "املاک من",
        onVerified = { viewModel.onExportSecurityCompleted(context) },
        onDismiss = viewModel::dismissExportSecuritySheet,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PropertyDetailScreen(
    onBack: () -> Unit,
    onContactClick: (Long) -> Unit = {},
    onCreateDeal: (customerId: Long?, propertyId: Long) -> Unit = { _, _ -> },
    onDuplicated: (Long) -> Unit = {},
    onOpenAgencySpaceItem: (Long) -> Unit = {},
    onOpenContentStudio: (Long) -> Unit = {},
    onMarketplaceLeads: (Long) -> Unit = {},
    onReverseRadar: (Long) -> Unit = {},
    viewModel: PropertyDetailViewModel = hiltViewModel(),
    publisher: ir.divarfiling.mobile.feature.marketplace.MarketplacePublisherViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val detail = state.detail
    val property = detail?.property
    var editingPhoto by remember(property?.id) { mutableStateOf<String?>(null) }
    editingPhoto?.let { url ->
        ir.divarfiling.mobile.feature.crm.components.PropertyPhotoEditor(
            url = url,
            onSave = { bytes -> viewModel.replaceEditedImage(url, bytes) },
            onDismiss = { editingPhoto = null },
        )
    }
    val publication by publisher.state.collectAsStateWithLifecycle()
    ir.divarfiling.mobile.feature.marketplace.MarketplacePublicationSheet(publication, publisher,
        onEdit = { viewModel.toggleEditSheet(true) })
    LaunchedEffect(publication.revision) { if (publication.revision > 0) viewModel.refresh() }
    val snackbar = remember { SnackbarHostState() }
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    val documentPicker = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.GetContent(),
    ) { uri -> uri?.let { viewModel.uploadDocument(it) } }

    LaunchedEffect(state.pendingSocialShare) {
        val pending = state.pendingSocialShare ?: return@LaunchedEffect
        ContactSocialShare.open(context, pending)
        viewModel.clearPendingSocialShare()
    }

    LaunchedEffect(state.successMessage, state.error) {
        state.successMessage?.let { snackbar.showSnackbar(it); viewModel.clearMessage() }
        state.error?.let { snackbar.showSnackbar(it); viewModel.clearMessage() }
    }

    LaunchedEffect(state.duplicateNavigateId) {
        state.duplicateNavigateId?.let { newId ->
            onDuplicated(newId)
            viewModel.consumeDuplicateNavigate()
            snackbar.showSnackbar("فایل جدید ساخته شد")
        }
    }

    Scaffold(
        containerColor = DfScreenContainerColor,
        snackbarHost = { SnackbarHost(snackbar) },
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
            when {
                state.isLoading && detail == null -> DfDetailSkeleton()
                state.error != null && detail == null -> {
                    Column {
                        DfDetailPageHeader(
                            title = "جزئیات ملک",
                            subtitle = "بارگذاری اطلاعات ملک",
                            sectionLabel = DfHeaderSections.CRM,
                            titleIconRes = DfDecorIcons.Building,
                            onBack = onBack,
                        )
                        DfErrorBanner(
                            state.error!!,
                            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                        )
                    }
                }
                detail != null && property != null -> {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = AppSpacing.screenHorizontal, vertical = AppSpacing.xs),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        OutlinedButton(onClick = { onReverseRadar(property.id) }) {
                            Icon(DfIcons.Sparkles, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("مشتریان مناسب این ملک")
                        }
                    }
                    PropertyDetailTabbedContent(
                        detail = detail,
                        selectedTab = state.selectedTab,
                        isSubmitting = state.isSubmitting,
                        inlineNotes = state.inlineNotes,
                        onBack = onBack,
                        onTabSelect = viewModel::selectTab,
                        onEdit = { viewModel.toggleEditSheet(true) },
                        onEditImage = if (detail.canEdit) { { url -> editingPhoto = url } } else null,
                        onMarketplace = if (detail.marketplaceEnabled && detail.canEdit) { { publisher.openProperty(property.id) } } else null,
                        onMarketplaceLeads = if (detail.marketplaceEnabled && detail.canEdit) { { onMarketplaceLeads(property.id) } } else null,
                        onShare = { viewModel.toggleShareSheet(true) },
                        onTeamShare = { viewModel.openTeamShareSheet() },
                        onAgencySpace = detail.agencySpace?.takeIf {
                            it.agencySpaceEnabled && (it.canPublish || it.activeItemId != null)
                        }?.let { { viewModel.toggleAgencySpaceSheet(true) } },
                        agencySpaceProvenance = detail.agencySpaceProvenance,
                        onOpenSpaceItem = onOpenAgencySpaceItem,
                        onWhatsApp = { viewModel.toggleShareSheet(true) },
                        onCreateDeal = {
                            val primary = detail.contacts.firstOrNull { it.isPrimary }
                                ?: detail.contacts.firstOrNull()
                            onCreateDeal(primary?.customerId, property.id)
                        },
                        onCopyLink = {
                            val publicUrl = detail.publicShare?.shareUrl?.takeIf { it.isNotBlank() }
                            if (publicUrl != null) {
                                copyToClipboard(context, publicUrl)
                                scope.launch { snackbar.showSnackbar("لینک صفحه عمومی کپی شد") }
                            } else {
                                val text = property.link?.takeIf { it.isNotBlank() } ?: property.token.orEmpty()
                                if (text.isNotBlank()) {
                                    copyToClipboard(context, text)
                                    scope.launch { snackbar.showSnackbar("کپی شد") }
                                }
                            }
                        },
                        onOpenLink = property.link?.takeIf { it.isNotBlank() }?.let { link ->
                            { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link))) }
                        },
                        onStatusChange = viewModel::changeStatus,
                        onDelete = { viewModel.toggleDeleteDialog(true) },
                        onArchive = if (detail.canEdit && !property.isArchived) {
                            { viewModel.toggleArchiveSheet(true) }
                        } else {
                            null
                        },
                        onRestore = if (detail.canEdit && property.isArchived) {
                            { viewModel.toggleRestoreConfirm(true) }
                        } else {
                            null
                        },
                        onEditArchiveDue = if (detail.canEdit && property.isArchived) {
                            { viewModel.toggleArchiveDueEditSheet(true) }
                        } else {
                            null
                        },
                        archiveDueLabel = property.archiveDueStatus?.label?.takeIf { it.isNotBlank() },
                        rentalRenewal = detail.rentalRenewal,
                        onRentalRenewalSetup = if (detail.canEdit) {
                            viewModel::openRentalRenewalSheet
                        } else {
                            null
                        },
                        onDuplicate = { viewModel.toggleDuplicateDialog(true) },
                        onLinkContact = { viewModel.toggleLinkContactSheet(true) },
                        onContactMatches = { viewModel.toggleContactMatchesSheet(true) },
                        onContactClick = onContactClick,
                        onInlineNotesChange = viewModel::onInlineNotesChange,
                        onSaveNotes = viewModel::saveInlineNotes,
                        onUploadDocument = { documentPicker.launch("*/*") },
                        onDeleteDocument = viewModel::deleteDocument,
                        onToggleFolder = viewModel::togglePropertyFolder,
                        onEditLocation = { viewModel.toggleLocationMapPicker(true) },
                        onFetchNearbyPois = viewModel::fetchNearbyPois,
                        nearbyPoisPayload = state.nearbyPoisPayload,
                        nearbyPoisLoading = state.nearbyPoisLoading,
                        geoReverseLoading = state.geoReverseLoading,
                        onRetryGeoReverse = viewModel::retryGeoReverse,
                        onConfirmGeoAddress = viewModel::confirmGeoAddress,
                        aiSummary = state.aiSummary,
                        isSummarizing = state.isSummarizing,
                        aiIsFallback = state.aiIsFallback,
                        aiModelLabel = state.aiModelLabel,
                        aiSummaryHighlights = state.aiSummaryHighlights,
                        aiAccessibility = state.aiAccessibility,
                        aiNegotiationTip = state.aiNegotiationTip,
                        onGenerateSummary = viewModel::summarizeProperty,
                        onCopySummary = {
                            val text = state.aiSummary
                            if (text.isNotBlank()) {
                                copyToClipboard(context, text)
                                scope.launch { snackbar.showSnackbar("خلاصه کپی شد") }
                            }
                        },
                        // Temporarily hide Studio from personal property details; keep navigation available elsewhere.
                        onOpenContentStudio = null,
                    )
                }
            }
        }
    }

    if (state.showTeamShareSheet) {
        PropertyTeamShareSheet(
            visible = true,
            data = state.teamShares,
            loading = state.teamShareLoading,
            memberQuery = state.teamMemberQuery,
            onMemberQueryChange = viewModel::onTeamMemberQueryChange,
            onGrant = viewModel::grantTeamShare,
            onRevoke = viewModel::revokeTeamShare,
            onDismiss = viewModel::dismissTeamShareSheet,
        )
    }

    val agencyCtx = detail?.agencySpace
    if (state.showAgencySpaceSheet && agencyCtx != null) {
        DfModalBottomSheet(onDismissRequest = { viewModel.toggleAgencySpaceSheet(false) }) {
            AgencySpacePublishSheet(
                context = agencyCtx,
                isSubmitting = state.agencySpaceSubmitting,
                onDismiss = { viewModel.toggleAgencySpaceSheet(false) },
                onPublish = viewModel::publishAgencySpace,
                onManageExisting = { id ->
                    viewModel.toggleAgencySpaceSheet(false)
                    onOpenAgencySpaceItem(id)
                },
                onUnpublish = viewModel::unpublishAgencySpace,
            )
        }
    }

    if (state.showShareSheet && property != null) {
        val shareOptions = viewModel.propertyShareOptions()
        val preview = PropertyShareFormatter.buildShareText(property, shareOptions)
        val publicShare = detail?.publicShare
        DfModalBottomSheet(onDismissRequest = { viewModel.toggleShareSheet(false) }) {
            DossierShareSheet(
                previewText = preview,
                kind = DossierShareKind.PERSONAL,
                note = state.shareNote,
                includeDivarLink = state.shareIncludeLink,
                publicShareUrl = publicShare?.shareUrl,
                publicShareViewCount = publicShare?.viewCount ?: 0,
                includePublicPageLink = state.shareIncludePublicPage,
                onIncludePublicPageLinkChange = viewModel::onShareIncludePublicPageChange,
                includeAddress = state.shareIncludeAddress,
                includeInternalNotes = state.shareIncludeNotes,
                includeAmenities = state.shareIncludeAmenities,
                onNoteChange = viewModel::onShareNoteChange,
                onIncludeDivarLinkChange = viewModel::onShareIncludeLinkChange,
                onIncludeAddressChange = viewModel::onShareIncludeAddressChange,
                onIncludeInternalNotesChange = viewModel::onShareIncludeNotesChange,
                onIncludeAmenitiesChange = viewModel::onShareIncludeAmenitiesChange,
                onShare = {
                    DossierShareActions.shareText(context, preview)
                },
                onWhatsApp = {
                    DossierShareActions.openWhatsApp(context, preview)
                },
                onBale = {
                    DossierShareActions.openBale(context, preview)
                },
                onTelegram = {
                    DossierShareActions.openTelegram(context, preview)
                },
                onSms = {
                    DossierShareActions.openSms(context, preview)
                },
                onCopy = {
                    DossierShareActions.copyToClipboard(context, preview)
                    scope.launch { snackbar.showSnackbar("متن پیام کپی شد") }
                },
                onCopyPublicLink = publicShare?.shareUrl?.takeIf { it.isNotBlank() }?.let { url ->
                    {
                        copyToClipboard(context, url)
                        scope.launch { snackbar.showSnackbar("لینک صفحه عمومی کپی شد") }
                    }
                },
                onOpenPublicPreview = publicShare?.shareUrl?.takeIf { it.isNotBlank() }?.let { url ->
                    {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                    }
                },
                onManagePublicShare = if (detail?.canEdit == true) {
                    {
                        viewModel.toggleShareSheet(false)
                        viewModel.togglePublicShareSettingsSheet(true)
                    }
                } else null,
                onDismiss = { viewModel.toggleShareSheet(false) },
            )
        }
    }

    if (state.showEditSheet) {
        DfModalBottomSheet(
            onDismissRequest = { viewModel.requestDismissEdit() },
            dismissOnScrimOrSwipe = false,
        ) {
            PropertyFormSheet(
                mode = PropertyFormMode.Edit,
                form = state.editForm,
                isSubmitting = state.isSubmitting,
                isUploadingImages = state.isUploadingImages,
                onFormChange = viewModel::onEditFormReplace,
                onGalleryImagesSelected = viewModel::onEditGalleryImagesSelected,
                onSubmit = viewModel::saveEdit,
                onDismiss = { viewModel.requestDismissEdit() },
            )
        }
    }

    if (state.showDiscardEditDialog) {
        DfConfirmBottomSheet(
            title = "تغییرات ذخیره نشده",
            message = "ویرایش ملک ذخیره نشده است. از تغییرات صرف‌نظر می‌کنید؟",
            confirmText = "صرف‌نظر",
            cancelText = "ادامه ویرایش",
            destructive = true,
            onConfirm = viewModel::confirmDiscardEdit,
            onDismiss = viewModel::cancelDiscardEdit,
        )
    }

    if (state.showLocationMapPicker && property != null) {
        PropertyLocationMapPickerSheet(
            initialLatitude = property.latitude,
            initialLongitude = property.longitude,
            onConfirm = viewModel::updatePropertyLocation,
            onDismiss = { viewModel.toggleLocationMapPicker(false) },
        )
    }

    if (state.showArchiveDueEditSheet && property != null) {
        DfModalBottomSheet(onDismissRequest = { if (!state.isSubmitting) viewModel.toggleArchiveDueEditSheet(false) }) {
            ArchiveReactivationDueSheet(
                title = "سررسید بازبینی فایل",
                subtitle = property.title,
                reactivationDueJalali = state.archiveDueEditJalali,
                isSubmitting = state.isSubmitting,
                onDueChange = viewModel::onArchiveDueEditJalaliChange,
                onSave = viewModel::saveArchiveDueEdit,
                onClear = viewModel::clearArchiveDueEdit,
                onDismiss = { if (!state.isSubmitting) viewModel.toggleArchiveDueEditSheet(false) },
            )
        }
    }

    if (state.showArchiveSheet && property != null) {
        val rentalRenewal = detail?.rentalRenewal
        val isRentalArchive = rentalRenewal?.isRental == true
        DfModalBottomSheet(onDismissRequest = { if (!state.isSubmitting) viewModel.toggleArchiveSheet(false) }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AppSpacing.screenHorizontal)
                    .padding(bottom = AppSpacing.lg)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    androidx.compose.material3.Surface(
                        shape = ir.divarfiling.mobile.core.design.AppShapes.CardSmall,
                        color = DfThemeColors.primaryContainer(),
                    ) {
                        Icon(
                            DfIcons.Folder,
                            contentDescription = null,
                            tint = DfThemeColors.primary(),
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("بایگانی فایل", style = AppTypography.sectionTitle, fontWeight = FontWeight.Bold)
                        Text(
                            "فایل محفوظ می‌ماند و هر زمان قابل بازیابی است",
                            style = AppTypography.labelSmall,
                            color = DfThemeColors.textMuted(),
                        )
                    }
                }
                androidx.compose.material3.Surface(
                    shape = ir.divarfiling.mobile.core.design.AppShapes.CardSmall,
                    color = DfThemeColors.surfaceVariant(),
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(AppSpacing.md)) {
                        Text(property.title, style = AppTypography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Text(
                            "پس از تأیید، این فایل فقط از فهرست جاری خارج می‌شود.",
                            style = AppTypography.labelSmall,
                            color = DfThemeColors.textSecondary(),
                        )
                    }
                }
                DfStableOutlinedTextField(
                    value = state.archiveReason,
                    onValueChange = viewModel::onArchiveReasonChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("دلیل (اختیاری)") },
                    enabled = !state.isSubmitting,
                    singleLine = true,
                )
                ir.divarfiling.mobile.core.design.components.DfJalaliDateField(
                    value = state.archiveReactivationDueJalali,
                    onValueChange = viewModel::onArchiveReactivationDueChange,
                    label = "سررسید بازبینی",
                    placeholder = "اختیاری — تقویم شمسی",
                    enabled = !state.isSubmitting,
                )
                if (isRentalArchive) {
                    Text(
                        "پیگیری تمدید اجاره",
                        style = AppTypography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            "ثبت پیگیری همراه بایگانی",
                            style = AppTypography.bodyDescription,
                            modifier = Modifier.weight(1f),
                        )
                        Switch(
                            checked = state.archiveRentalMode == PropertyArchiveRentalMode.CONFIGURE,
                            onCheckedChange = { enabled ->
                                viewModel.onArchiveRentalModeChange(
                                    if (enabled) {
                                        PropertyArchiveRentalMode.CONFIGURE
                                    } else {
                                        PropertyArchiveRentalMode.UNCHANGED
                                    },
                                )
                            },
                            enabled = !state.isSubmitting &&
                                state.archiveRentalMode != PropertyArchiveRentalMode.SKIP,
                        )
                    }
                    if (state.archiveRentalMode == PropertyArchiveRentalMode.CONFIGURE) {
                        DfJalaliDateField(
                            value = state.archiveRentalContractEndJalali,
                            onValueChange = viewModel::onArchiveRentalContractEndChange,
                            label = "تاریخ پایان قرارداد",
                            enabled = !state.isSubmitting,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                "یادآوری یک ماه قبل از پایان قرارداد",
                                style = AppTypography.bodyDescription,
                                modifier = Modifier.weight(1f),
                            )
                            Switch(
                                checked = state.archiveRentalReminderEnabled,
                                onCheckedChange = viewModel::onArchiveRentalReminderEnabledChange,
                                enabled = !state.isSubmitting,
                            )
                        }
                        Text(
                            "تاریخ پیگیری به‌صورت خودکار، یک ماه شمسی قبل از تاریخ پایان قرارداد محاسبه می‌شود.",
                            style = AppTypography.labelSmall,
                            color = DfThemeColors.textMuted(),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            "فعلاً تنظیم نمی‌کنم",
                            style = AppTypography.bodyDescription,
                            modifier = Modifier.weight(1f),
                        )
                        Switch(
                            checked = state.archiveRentalMode == PropertyArchiveRentalMode.SKIP,
                            onCheckedChange = { skip ->
                                viewModel.onArchiveRentalModeChange(
                                    if (skip) {
                                        PropertyArchiveRentalMode.SKIP
                                    } else {
                                        PropertyArchiveRentalMode.UNCHANGED
                                    },
                                )
                            },
                            enabled = !state.isSubmitting,
                        )
                    }
                }
                DfPrimaryButton(
                    text = if (state.isSubmitting) "در حال ثبت…" else "انتقال به بایگانی",
                    onClick = viewModel::archiveProperty,
                    enabled = !state.isSubmitting,
                    modifier = Modifier.fillMaxWidth(),
                )
                DfSecondaryButton(
                    text = "انصراف",
                    onClick = { viewModel.toggleArchiveSheet(false) },
                    enabled = !state.isSubmitting,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }

    if (state.showRentalRenewalSheet && detail?.rentalRenewal != null) {
        val renewal = detail.rentalRenewal
        val followupPreview = renewal.followupJalali.takeIf {
            renewal.reminderState == "scheduled" && it.isNotBlank()
        }
        val saveLabel = if (state.rentalReminderEnabled) {
            "ذخیره تاریخ و یادآور"
        } else {
            "ذخیره تاریخ"
        }
        DfModalBottomSheet(
            onDismissRequest = {
                if (!state.rentalRenewalSubmitting) viewModel.dismissRentalRenewalSheet()
            },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AppSpacing.screenHorizontal)
                    .padding(bottom = AppSpacing.lg)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            ) {
                Text("یادآوری تمدید اجاره", style = AppTypography.cardTitle, fontWeight = FontWeight.Bold)
                Text(
                    "پیش از پایان قرارداد، زمان پیگیری را از دست ندهید.",
                    style = AppTypography.bodyDescription,
                    color = DfThemeColors.textSecondary(),
                )
                DfJalaliDateField(
                    value = state.rentalContractEndJalali,
                    onValueChange = viewModel::onRentalContractEndChange,
                    label = "تاریخ پایان قرارداد",
                    enabled = !state.rentalRenewalSubmitting,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "یادآوری یک ماه قبل از پایان قرارداد",
                        style = AppTypography.bodyDescription,
                        modifier = Modifier.weight(1f),
                    )
                    Switch(
                        checked = state.rentalReminderEnabled,
                        onCheckedChange = viewModel::onRentalReminderEnabledChange,
                        enabled = !state.rentalRenewalSubmitting,
                    )
                }
                Text(
                    "تاریخ پیگیری به‌صورت خودکار، یک ماه شمسی قبل از تاریخ پایان قرارداد محاسبه می‌شود.",
                    style = AppTypography.labelSmall,
                    color = DfThemeColors.textMuted(),
                )
                if (!followupPreview.isNullOrBlank()) {
                    Text(
                        "تاریخ پیگیری فعلی: $followupPreview",
                        style = AppTypography.labelSmall,
                        color = DfThemeColors.textSecondary(),
                    )
                }
                state.rentalRenewalError?.let { msg ->
                    DfErrorBanner(msg)
                }
                DfPrimaryButton(
                    text = if (state.rentalRenewalSubmitting) "در حال ذخیره…" else saveLabel,
                    onClick = viewModel::saveRentalRenewal,
                    enabled = !state.rentalRenewalSubmitting,
                    modifier = Modifier.fillMaxWidth(),
                )
                DfSecondaryButton(
                    text = "انصراف",
                    onClick = viewModel::dismissRentalRenewalSheet,
                    enabled = !state.rentalRenewalSubmitting,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }

    if (state.showRestoreConfirm) {
        DfConfirmBottomSheet(
            title = "بازیابی فایل",
            message = "این فایل دوباره در فهرست جاری نمایش داده می‌شود.",
            confirmText = "بازیابی فایل",
            isSubmitting = state.isSubmitting,
            onConfirm = viewModel::restoreProperty,
            onDismiss = { viewModel.toggleRestoreConfirm(false) },
        )
    }

    if (state.showDeleteDialog) {
        DfConfirmBottomSheet(
            title = "حذف ملک",
            message = "این فایل از لیست شما حذف می‌شود. ادامه می‌دهید؟",
            confirmText = "حذف فایل",
            destructive = true,
            isSubmitting = state.isSubmitting,
            onConfirm = { viewModel.deleteProperty(onBack) },
            onDismiss = { viewModel.toggleDeleteDialog(false) },
        )
    }

    if (state.showDuplicateDialog) {
        DfConfirmBottomSheet(
            title = "کپی این فایل ساخته شود؟",
            message = "یک فایل جدید با همین اطلاعات ساخته می‌شود و می‌توانید مشخصات آن را تغییر دهید.",
            confirmText = "ساخت کپی",
            cancelText = "انصراف",
            isSubmitting = state.isDuplicating,
            onConfirm = viewModel::confirmDuplicateProperty,
            onDismiss = { viewModel.toggleDuplicateDialog(false) },
        )
    }

    if (state.showPublicShareSettingsSheet) {
        DfModalBottomSheet(onDismissRequest = { viewModel.togglePublicShareSettingsSheet(false) }) {
            PublicShareSettingsSheet(
                propertyTitle = property?.title.orEmpty(),
                publicPageUrl = detail?.publicShare?.shareUrl.orEmpty(),
                publicPageActive = detail?.publicShare?.isActive == true,
                shareAi = state.shareAi,
                settingsLoading = state.shareSettingsLoading,
                settingsError = state.shareSettingsError,
                onRetrySettings = viewModel::retryPublicShareDefaults,
                showDescription = state.shareShowDescription,
                saveDisplayAsDefault = state.saveDisplayAsDefault,
                onShowDescriptionChange = viewModel::onShareShowDescriptionChange,
                onSaveDisplayAsDefaultChange = viewModel::onSaveDisplayAsDefaultChange,
                supportsPrivateDetails = true,
                onGenerateShareCopy = viewModel::generatePublicShareCopy,
                saveWelcomeAsDefault = state.saveWelcomeAsDefault,
                onSaveWelcomeAsDefaultChange = viewModel::onSaveWelcomeAsDefaultChange,
                consultantName = state.shareConsultantName,
                consultantPhone = state.shareConsultantPhone,
                welcomeMessage = state.shareWelcomeMessage,
                defaultShareMessage = state.shareDefaultShareMessage,
                isActive = state.sharePublicIsActive,
                showDivarLink = state.sharePublicShowDivarLink,
                showFullAddress = state.sharePublicShowFullAddress,
                showInternalNotes = state.sharePublicShowInternalNotes,
                approximateLocation = state.shareApproximateLocation,
                approximateLocationRadiusM = state.shareApproximateLocationRadiusM,
                showNearbyPois = state.shareShowNearbyPois,
                isSubmitting = state.isSubmitting,
                onConsultantNameChange = viewModel::onShareConsultantNameChange,
                onConsultantPhoneChange = viewModel::onShareConsultantPhoneChange,
                onWelcomeMessageChange = viewModel::onShareWelcomeMessageChange,
                onDefaultShareMessageChange = viewModel::onShareDefaultShareMessageChange,
                onIsActiveChange = viewModel::onSharePublicIsActiveChange,
                onShowDivarLinkChange = viewModel::onSharePublicShowDivarLinkChange,
                onShowFullAddressChange = viewModel::onSharePublicShowFullAddressChange,
                onShowInternalNotesChange = viewModel::onSharePublicShowInternalNotesChange,
                onApproximateLocationChange = viewModel::onShareApproximateLocationChange,
                onApproximateLocationRadiusChange = viewModel::onShareApproximateLocationRadiusChange,
                onShowNearbyPoisChange = viewModel::onShareShowNearbyPoisChange,
                onSave = viewModel::savePublicShareSettings,
                onDismiss = { viewModel.togglePublicShareSettingsSheet(false) },
            )
        }
    }

    if (state.showLinkContactSheet) {
        DfModalBottomSheet(onDismissRequest = { viewModel.toggleLinkContactSheet(false) }) {
            PropertyLinkContactSheet(
                contactName = state.linkContactName,
                contactPhone = state.linkContactPhone,
                selectedFromCrm = state.linkContactId.isNotBlank(),
                isSubmitting = state.isSubmitting,
                onNameChange = viewModel::onLinkContactNameChange,
                onPhoneChange = viewModel::onLinkContactPhoneChange,
                onPickContact = { viewModel.toggleLinkContactPicker(true) },
                onClearSelection = viewModel::clearLinkContactSelection,
                onSubmit = viewModel::linkContact,
                onDismiss = { viewModel.toggleLinkContactSheet(false) },
            )
        }
    }

    if (state.showLinkContactPicker) {
        ContactPickerSheet(
            onDismiss = { viewModel.toggleLinkContactPicker(false) },
            onContactSelected = viewModel::onLinkContactSelected,
        )
    }

    PropertyContactMatchesSheet(
        visible = state.showContactMatchesSheet,
        matches = state.contactMatchesData,
        isLoading = state.contactMatchesLoading,
        isLoadingMore = state.contactMatchesLoadingMore,
        paginationError = state.contactMatchesPaginationError,
        selectionSessionId = state.contactMatchesSelectionSession,
        isSubmitting = state.isSubmitting,
        onDismiss = { viewModel.toggleContactMatchesSheet(false) },
        onLoadMore = viewModel::loadMorePropertyContactMatches,
        onRetryPagination = viewModel::retryPropertyContactMatchesPagination,
        onSuggest = viewModel::suggestContactMatches,
    )

    state.contactSuggestionResult?.let { result ->
        PropertySuggestionResultSheet(
            result = result,
            onDismiss = viewModel::dismissContactSuggestionResult,
            onShare = { item, channel ->
                val message = suggestionMessage(item, result.publicUrl)
                ContactSocialShare.open(
                    context = context,
                    channel = channel,
                    message = message,
                    phone = item.phone,
                    socialLinks = item.socialLinks,
                )
            },
            onCopyText = { text ->
                DossierShareActions.copyToClipboard(context, text)
                scope.launch { snackbar.showSnackbar("متن پیام کپی شد") }
            },
            onOpenPublicLink = { url ->
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            },
            onCopyPublicLink = { url ->
                DossierShareActions.copyToClipboard(context, url)
                scope.launch { snackbar.showSnackbar("لینک عمومی کپی شد") }
            },
        )
    }
}

private fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("property", text))
}

@Composable
private fun PropertyWorkspaceAction(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = FilingChrome.shapeSmall,
        color = FilingChrome.surface(),
        border = FilingChrome.border(),
        shadowElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth()
                .heightIn(min = 54.dp)
                .padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Surface(
                shape = FilingChrome.shapeSmall,
                color = DfThemeColors.outlineSubtle().copy(alpha = 0.35f),
            ) {
                Box(modifier = Modifier.size(36.dp), contentAlignment = Alignment.Center) {
                    Icon(
                        icon,
                        contentDescription = null,
                        tint = DfThemeColors.textPrimary(),
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    title,
                    style = AppTypography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = DfThemeColors.textPrimary(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    subtitle,
                    style = AppTypography.meta,
                    color = DfThemeColors.textSecondary(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                DfIcons.ChevronLeft,
                contentDescription = null,
                tint = DfThemeColors.textMuted(),
                modifier = Modifier.size(16.dp),
            )
        }
    }
}
