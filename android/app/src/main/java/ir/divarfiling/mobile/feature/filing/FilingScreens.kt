package ir.divarfiling.mobile.feature.filing

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import ir.divarfiling.mobile.core.design.components.DfPanelSearchField
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import ir.divarfiling.mobile.core.design.components.DfSnackbarHost as SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import ir.divarfiling.mobile.core.design.components.DfMaterialTextButton as TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.SnackbarResult
import androidx.compose.ui.Alignment
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.feature.filing.insights.ListingComparisonPanel
import ir.divarfiling.mobile.feature.filing.insights.toggleComparison
import ir.divarfiling.mobile.feature.filing.insights.MAX_COMPARE_LISTINGS
import ir.divarfiling.mobile.core.design.components.DfFeatureAction
import ir.divarfiling.mobile.core.design.components.DfPrimaryButton
import ir.divarfiling.mobile.core.design.components.DfSoftChip
import ir.divarfiling.mobile.feature.filing.components.FilingDatasetSelectorSheet
import ir.divarfiling.mobile.feature.filing.components.FilingInputSheet
import ir.divarfiling.mobile.feature.filing.map.FilingDatasetSelectionLabels
import ir.divarfiling.mobile.feature.filing.map.FilingOsmdroidMap
import ir.divarfiling.mobile.feature.filing.map.MapListingPreviewCard
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.DossierShareFormatter
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.network.ListingDto
import ir.divarfiling.mobile.core.share.DossierShareActions
import ir.divarfiling.mobile.core.design.components.DfDecorIcons
import ir.divarfiling.mobile.core.design.components.DfCardListSkeleton
import ir.divarfiling.mobile.core.design.components.DfDatasetCardSkeleton
import ir.divarfiling.mobile.core.design.components.DfEmptyState
import ir.divarfiling.mobile.core.design.components.DfEmptyVariant
import ir.divarfiling.mobile.core.design.components.DfErrorBanner
import ir.divarfiling.mobile.core.design.components.DfConfirmBottomSheet
import ir.divarfiling.mobile.core.design.components.DfExportSheet
import ir.divarfiling.mobile.core.design.components.DfHeaderSections
import ir.divarfiling.mobile.core.design.components.DfHubPageHeader
import ir.divarfiling.mobile.core.design.components.DfModalBottomSheet
import ir.divarfiling.mobile.core.export.ExportFormat
import ir.divarfiling.mobile.feature.export.ExportSecurityGate
import ir.divarfiling.mobile.core.design.components.DfPullRefresh
import ir.divarfiling.mobile.core.design.components.DfScreenContainerColor
import ir.divarfiling.mobile.core.design.components.DfSecondaryButton
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.feature.filing.components.DatasetWorkspaceNavigation
import ir.divarfiling.mobile.feature.filing.components.DatasetWorkspaceTab
import ir.divarfiling.mobile.feature.filing.components.DatasetSummaryCard
import ir.divarfiling.mobile.feature.filing.components.FilingChrome
import ir.divarfiling.mobile.feature.filing.components.FilingDatasetCard
import ir.divarfiling.mobile.feature.filing.components.FilingDatasetFilters
import ir.divarfiling.mobile.feature.filing.components.FilingDatasetsSection
import ir.divarfiling.mobile.feature.filing.components.FilingExtractFab
import ir.divarfiling.mobile.feature.filing.components.FilingHubHeader
import ir.divarfiling.mobile.feature.filing.components.FilingStatsRow
import ir.divarfiling.mobile.feature.filing.components.FilingSearchFilterPanel
import ir.divarfiling.mobile.feature.filing.components.ListingsActiveFilterChips
import ir.divarfiling.mobile.feature.filing.components.ListingsPageHeader
import ir.divarfiling.mobile.feature.filing.components.ListingsSearchFilterPanel
import ir.divarfiling.mobile.feature.filing.components.SavedFiltersChipRow
import ir.divarfiling.mobile.core.design.components.dfReveal
import ir.divarfiling.mobile.core.design.components.rememberDfReveal

private data class FilingHubStats(
    val totalAds: Int,
    val filesCount: Int,
    val estimatedSizeGb: Double,
    val datasetsThisMonth: Int,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatasetsScreen(
    onDatasetClick: (String) -> Unit,
    onGlobalSearch: (String) -> Unit = {},
    onMultiDatasetBrowse: (Set<String>, Boolean) -> Unit = { _, _ -> },
    onNavigateExtract: () -> Unit = {},
    onNavigateNotifications: () -> Unit = {},
    onNavigateSettings: () -> Unit = {},
    viewModel: DatasetsViewModel = hiltViewModel(),
    onDatasetInsights: ((String) -> Unit)? = null,
    onDatasetMap: ((String) -> Unit)? = null,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var searchDraft by rememberSaveable { mutableStateOf("") }
    var selectedDatasetIds by remember { mutableStateOf(emptySet<String>()) }
    var formatFilter by rememberSaveable { mutableStateOf(FilingDatasetFilters.ALL_FORMATS) }
    var cityFilter by rememberSaveable { mutableStateOf(FilingDatasetFilters.ALL_CITIES) }
    var transactionFilter by rememberSaveable { mutableStateOf(FilingDatasetFilters.ALL_TRANSACTIONS) }
    var datasetFiltersOpen by rememberSaveable { mutableStateOf(false) }
    var datasetStatsOpen by rememberSaveable { mutableStateOf(false) }
    var alphabetical by rememberSaveable { mutableStateOf(false) }
    var sortOpen by remember { mutableStateOf(false) }
    val focus = LocalFocusManager.current
    val datasetFilterCount = listOf(formatFilter != FilingDatasetFilters.ALL_FORMATS, cityFilter != FilingDatasetFilters.ALL_CITIES,
        transactionFilter != FilingDatasetFilters.ALL_TRANSACTIONS).count { it }

    val filingHubStats = remember(state.datasets) {
        val totalAds = FilingDatasetFilters.totalAds(state.datasets)
        FilingHubStats(
            totalAds = totalAds,
            filesCount = state.datasets.size,
            estimatedSizeGb = FilingDatasetFilters.estimatedSizeGb(totalAds),
            datasetsThisMonth = FilingDatasetFilters.datasetsThisMonth(state.datasets),
        )
    }

    val filteredDatasets = remember(
        state.datasets,
        formatFilter,
        cityFilter,
        transactionFilter,
        searchDraft,
    ) {
        FilingDatasetFilters.filterDatasets(
            datasets = state.datasets,
            categoryTabId = "all",
            favoriteIds = emptySet(),
            formatFilter = formatFilter,
            cityFilter = cityFilter,
            transactionFilter = transactionFilter,
            localQuery = searchDraft,
        )
    }

    val sortedDatasets = remember(filteredDatasets, alphabetical) {
        if (alphabetical) {
            val collator = java.text.Collator.getInstance(java.util.Locale.forLanguageTag("fa-IR"))
            filteredDatasets.sortedWith(Comparator { first, second ->
                val result = collator.compare(ir.divarfiling.mobile.core.filing.DatasetDisplayUtils.displayTitle(first), ir.divarfiling.mobile.core.filing.DatasetDisplayUtils.displayTitle(second))
                if (result != 0) result else first.id.compareTo(second.id)
            })
        } else filteredDatasets.sortedWith(compareByDescending<ir.divarfiling.mobile.core.network.DatasetDto> { it.createdAt.orEmpty().ifBlank { it.updatedAt.orEmpty() } }.thenBy { it.id })
    }

    val context = LocalContext.current
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(state.exportMessage, state.deleteMessage, state.error) {
        state.exportMessage?.let {
            snackbar.showSnackbar(it)
            viewModel.clearExportMessage()
        }
        state.deleteMessage?.let {
            snackbar.showSnackbar(it)
            viewModel.clearDeleteMessage()
        }
        state.error?.let { snackbar.showSnackbar(it) }
    }

    Scaffold(
        containerColor = DfScreenContainerColor,
        snackbarHost = { SnackbarHost(snackbar) },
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
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = listBottomPad),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item {
                    FilingHubHeader(
                        userName = state.userName,
                        notificationCount = state.notificationBadgeCount,
                        onNotificationsClick = onNavigateNotifications,
                        onMenuClick = onNavigateSettings,
                        onExtractClick = { focus.clearFocus(); onNavigateExtract() },
                        onStatsClick = { focus.clearFocus(); datasetStatsOpen = true },
                    )
                }
                item(key = "dataset-search") {
                    Row(Modifier.fillMaxWidth().padding(horizontal = AppSpacing.screenHorizontal),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        DfPanelSearchField(query = searchDraft, onQueryChange = { searchDraft = it }, placeholder = "نام فایل، شهر یا محله…",
                            onSearch = { focus.clearFocus() }, modifier = Modifier.weight(1f))
                        FilingCompactFilter(datasetFilterCount) { focus.clearFocus(); datasetFiltersOpen = true }
                    }
                }
                if (selectedDatasetIds.isNotEmpty()) {
                    item(key = "dataset-bulk-actions") {
                        Column(Modifier.fillMaxWidth().padding(horizontal = AppSpacing.screenHorizontal), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("${DateUtils.toPersianDigits(selectedDatasetIds.size.toString())} دیتاست انتخاب شده", style = AppTypography.labelLarge, color = DfThemeColors.primary())
                                TextButton(onClick = { selectedDatasetIds = emptySet() }) { Text("لغو انتخاب") }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                DfPrimaryButton(text = "نمایش آگهی‌ها", onClick = { onMultiDatasetBrowse(selectedDatasetIds, false) }, modifier = Modifier.weight(1f))
                                DfSecondaryButton(text = "نمایش روی نقشه", onClick = { onMultiDatasetBrowse(selectedDatasetIds, true) }, modifier = Modifier.weight(1f))
                            }
                            DfSecondaryButton(text = "حذف دیتاست‌های انتخاب‌شده", onClick = { viewModel.openBulkDelete(selectedDatasetIds) }, modifier = Modifier.fillMaxWidth())
                        }
                    }
                }
                item(key = "dataset-count") {
                    Row(Modifier.fillMaxWidth().padding(horizontal = AppSpacing.screenHorizontal),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${DateUtils.toPersianDigits(filteredDatasets.size.toString())} فایل در فهرست",
                            style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                        Box {
                            Surface(onClick = { sortOpen = true }, shape = AppShapes.CardSmall, color = DfThemeColors.surface()) {
                                Row(Modifier.heightIn(min = 48.dp).padding(horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(if (alphabetical) "حروف الفبا" else "جدیدترین", style = AppTypography.labelLarge, color = DfThemeColors.textPrimary())
                                    Icon(DfIcons.ChevronDown, contentDescription = "مرتب‌سازی فایل‌ها", tint = DfThemeColors.textSecondary(), modifier = Modifier.size(16.dp))
                                }
                            }
                            ir.divarfiling.mobile.core.design.components.DfPremiumDropdownMenu(expanded = sortOpen, onDismissRequest = { sortOpen = false }) {
                                listOf(false to "جدیدترین", true to "حروف الفبا").forEach { (mode, label) ->
                                    ir.divarfiling.mobile.core.design.components.DfPremiumDropdownMenuItem(
                                        text = label, selected = alphabetical == mode,
                                        onClick = { alphabetical = mode; sortOpen = false },
                                    )
                                }
                            }
                        }
                    }
                }
                state.error?.let { error ->
                    item { DfErrorBanner(error, modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal)) }
                }
                if (state.isLoading && state.datasets.isEmpty()) {
                    item { DfDatasetCardSkeleton(count = 4, modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal)) }
                } else if (!state.isLoading && filteredDatasets.isEmpty() && state.error == null) {
                    item {
                        DfEmptyState(
                            title = if (state.datasets.isEmpty()) "فایلینگ را از استخراج شروع کنید" else "نتیجه‌ای با این فیلتر نیست",
                            subtitle = if (state.datasets.isEmpty()) {
                                "استخراج سبک روی گوشی، یا استخراج حرفه‌ای با ویندوز"
                            } else {
                                "فیلترها یا جستجو را تغییر دهید"
                            },
                            variant = if (state.datasets.isEmpty()) DfEmptyVariant.Empty else DfEmptyVariant.NoResults,
                            actionLabel = if (state.datasets.isEmpty()) "استخراج جدید" else null,
                            onAction = if (state.datasets.isEmpty()) onNavigateExtract else null,
                            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                        )
                    }
                    if(state.hasMore) item {
                        TextButton(onClick = viewModel::loadMore, enabled = !state.isLoadingMore, modifier = Modifier.fillMaxWidth()) {
                            Text(if(state.isLoadingMore) "در حال بارگذاری…" else "بررسی فایل‌های بیشتر")
                        }
                    }
                } else {
                    itemsIndexed(sortedDatasets, key = { _, dataset -> "dataset-${dataset.id}" }) { index, dataset ->
                        FilingDatasetCard(
                            dataset = dataset,
                            onClick = {
                                if (selectedDatasetIds.isNotEmpty()) {
                                    selectedDatasetIds = if (dataset.id in selectedDatasetIds) selectedDatasetIds - dataset.id else selectedDatasetIds + dataset.id
                                } else onDatasetClick(dataset.id)
                            },
                            onLongClick = { selectedDatasetIds = selectedDatasetIds + dataset.id },
                            selected = dataset.id in selectedDatasetIds,
                            onExport = { viewModel.openExportSheet(dataset) },
                            onDelete = { viewModel.openDeleteSheet(dataset) },
                            onInsights = onDatasetInsights?.let { action -> { action(dataset.id) } },
                            onMap = onDatasetMap?.let { action -> { action(dataset.id) } },
                            showLocation = true,
                            entranceIndex = index,
                            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                        )
                    }
                    if (state.hasMore) {
                        item {
                            TextButton(
                                onClick = viewModel::loadMore,
                                enabled = !state.isLoadingMore,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(if (state.isLoadingMore) "در حال بارگذاری…" else "مشاهده بیشتر")
                            }
                        }
                    }
                }
            }
        }
    }

    if(datasetFiltersOpen) {
        DfModalBottomSheet(onDismissRequest = { datasetFiltersOpen = false }) {
            DfSheetScaffold(title = "فیلتر فایلینگ", subtitle = "فرمت، شهر و نوع معامله", onClose = { datasetFiltersOpen = false },
                compactContent = true, bodyHeightFraction = .68f, footer = {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DfSecondaryButton(text = "بازنشانی", onClick = { formatFilter = FilingDatasetFilters.ALL_FORMATS; cityFilter = FilingDatasetFilters.ALL_CITIES; transactionFilter = FilingDatasetFilters.ALL_TRANSACTIONS; searchDraft = "" }, modifier = Modifier.weight(1f))
                        DfPrimaryButton(text = "نمایش فایل‌ها", onClick = { datasetFiltersOpen = false }, modifier = Modifier.weight(1.4f))
                    }
                }) {
                FilingSearchFilterPanel(
                        showSearch = false,
                        query = searchDraft,
                        onQueryChange = { searchDraft = it },
                        onSearch = { onGlobalSearch(searchDraft.trim()) },
                        formats = FilingDatasetFilters.uniqueFormats(state.datasets),
                        cities = FilingDatasetFilters.uniqueCities(state.datasets),
                        transactions = FilingDatasetFilters.uniqueTransactions(state.datasets),
                        selectedFormat = formatFilter,
                        selectedCity = cityFilter,
                        selectedTransaction = transactionFilter,
                        onFormatChange = { formatFilter = it },
                        onCityChange = { cityFilter = it },
                        onTransactionChange = { transactionFilter = it },
                        onApplyFilters = { datasetFiltersOpen = false },
                    )
            }
        }
    }
    if(datasetStatsOpen) {
        DfModalBottomSheet(onDismissRequest = { datasetStatsOpen = false }) {
            DfSheetScaffold(title = "آمار فایلینگ", subtitle = "بر اساس فایل‌های بارگذاری‌شده", onClose = { datasetStatsOpen = false }, compactContent = true, bodyHeightFraction = .48f) {
                if(state.isLoading && state.datasets.isEmpty()) CircularProgressIndicator(Modifier.size(24.dp))
                else FilingStatsRow(totalAds = filingHubStats.totalAds, filesCount = filingHubStats.filesCount,
                    estimatedSizeGb = filingHubStats.estimatedSizeGb, datasetsThisMonth = filingHubStats.datasetsThisMonth)
                if(state.hasMore) Text("برای مشاهده آمار فایل‌های بیشتر، صفحه‌های بعدی فهرست را دریافت کنید.", style = AppTypography.meta, color = DfThemeColors.textSecondary())
            }
        }
    }

    if (state.showExportSheet) {
        val exportTarget = state.exportTarget
        DfModalBottomSheet(onDismissRequest = viewModel::dismissExportSheet) {
            DfExportSheet(
                title = "خروجی فایل",
                subtitle = "انتخاب فرمت و دریافت فایل",
                formats = listOf(ExportFormat.XLSX, ExportFormat.JSON, ExportFormat.CSV),
                isExporting = state.isExporting,
                onSelect = { format -> viewModel.exportDataset(context, format) },
                onDismiss = viewModel::dismissExportSheet,
                summaryTitle = exportTarget?.name ?: "فایل فایلینگ",
                summaryMeta = listOfNotNull(
                    exportTarget?.itemCount?.takeIf { it > 0 }?.let {
                        "${DateUtils.toPersianDigits(it.toString())} آگهی"
                    },
                    exportTarget?.city?.takeIf { it.isNotBlank() },
                    exportTarget?.district?.takeIf { it.isNotBlank() },
                ).joinToString(" · ").ifBlank { null },
                summaryHint = "خروجی شامل آگهی‌های همین فایل است و پس از آماده‌سازی قابل اشتراک‌گذاری خواهد بود.",
            )
        }
    }

    ExportSecurityGate(
        visible = state.showExportSecuritySheet,
        exportLabel = state.exportTarget?.name ?: "فایل فایلینگ",
        onVerified = { viewModel.onExportSecurityCompleted(context) },
        onDismiss = viewModel::dismissExportSecuritySheet,
    )

    if (state.bulkDeleteIds.isNotEmpty()) {
        DfConfirmBottomSheet(
            title = "حذف گروهی دیتاست‌ها",
            message = "${DateUtils.toPersianDigits(state.bulkDeleteIds.size.toString())} دیتاست انتخاب‌شده و آگهی‌های داخل آن‌ها به‌صورت دائمی حذف می‌شوند. املاک من/CRM حذف نمی‌شوند. این عملیات قابل بازگشت نیست.",
            confirmText = "حذف دائمی دیتاست‌ها",
            cancelText = "انصراف",
            destructive = true,
            isSubmitting = state.isDeleting,
            onConfirm = viewModel::confirmBulkDelete,
            onDismiss = viewModel::dismissBulkDelete,
        )
    }

    if (state.showDeleteSheet) {
        val target = state.deleteTarget
        if (target != null) {
            DfConfirmBottomSheet(
                title = "حذف فایل",
                message = "فایل «${target.name}» و آگهی‌های فایلینگ آن حذف می‌شوند. استخراج بعدی یک دیتاست جدید از آگهی‌های فعلی ایجاد می‌کند. املاک من/CRM شما حذف نمی‌شوند.",
                confirmText = "حذف فایل",
                cancelText = "انصراف",
                destructive = true,
                isSubmitting = state.isDeleting,
                onConfirm = viewModel::confirmDeleteDataset,
                onDismiss = viewModel::dismissDeleteSheet,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListingsScreen(
    datasetId: String,
    onBack: () -> Unit = {},
    onListingClick: (String) -> Unit = {},
    onInsights: () -> Unit = {},
    onMap: () -> Unit = {},
    viewModel: ListingsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbar = remember { SnackbarHostState() }
    var showFilters by remember { mutableStateOf(false) }
    val filterCount = activeListingFilterCount(state.filters)
    val dataset = state.dataset
    var showDatasetSummary by rememberSaveable(datasetId) { mutableStateOf(false) }
    var comparisonMode by remember(datasetId) { mutableStateOf(false) }
    var comparison by remember(datasetId) { mutableStateOf(emptyList<ListingDto>()) }
    var showComparison by remember(datasetId) { mutableStateOf(false) }
    LaunchedEffect(state.listings) {
        val latest = state.listings.associateBy { it.token }
        comparison = comparison.map { latest[it.token] ?: it }
    }
    if (showComparison) DfModalBottomSheet(onDismissRequest = { showComparison = false }) {
        ListingComparisonPanel(comparison, onRemove = { token -> comparison = comparison.filterNot { it.token == token } },
            onClose = { showComparison = false })
    }

    LaunchedEffect(datasetId) {
        viewModel.clearListingSelection()
        viewModel.load(datasetId)
    }

    LaunchedEffect(state.exportMessage, state.error, state.successMessage) {
        state.exportMessage?.let {
            snackbar.showSnackbar(it)
            viewModel.clearExportMessage()
        }
        state.successMessage?.let {
            snackbar.showSnackbar(it)
            viewModel.clearMessage()
        }
        state.error?.let {
            snackbar.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    if (state.showBulkListingDelete) {
        DfConfirmBottomSheet(
            title = "حذف آگهی‌های انتخاب‌شده",
            message = "${DateUtils.toPersianDigits(state.selectedListingTokens.size.toString())} آگهی انتخاب‌شده از فایلینگ حذف می‌شوند. این عملیات قابل بازگشت نیست و املاک من/CRM را تغییر نمی‌دهد.",
            confirmText = "حذف آگهی‌ها", cancelText = "انصراف", destructive = true,
            isSubmitting = state.isBulkListingDeleting,
            onConfirm = viewModel::confirmBulkListingDelete,
            onDismiss = viewModel::dismissBulkListingDelete,
        )
    }

    FilingInputSheet(
        visible = state.showRenameDialog,
        title = "تغییر نام فایل",
        subtitle = "نام نمایشی این فایل در فایلینگ",
        icon = DfIcons.Pencil,
        value = state.renameDraft,
        onValueChange = viewModel::onRenameDraftChange,
        label = "نام فایل",
        placeholder = "مثلاً فایل شمال تهران",
        confirmText = if (state.isDatasetActionLoading) "در حال ذخیره…" else "ذخیره نام",
        isSubmitting = state.isDatasetActionLoading,
        onConfirm = { viewModel.confirmRename(datasetId) },
        onDismiss = viewModel::dismissRenameDialog,
    )

    if (state.pendingDeleteConsultants) {
        DfConfirmBottomSheet(
            title = "حذف آگهی‌های مشاور",
            message = "آگهی‌های مشاور از این فایل حذف می‌شوند. این عمل قابل بازگشت نیست.",
            confirmText = "حذف آگهی‌ها",
            destructive = true,
            icon = DfIcons.Trash,
            onConfirm = { viewModel.confirmDeleteConsultants(datasetId) },
            onDismiss = viewModel::dismissDeleteConsultantsConfirm,
        )
    }

    if (state.pendingDeleteDisguisedConsultants) {
        DfConfirmBottomSheet(
            title = "حذف آگهی‌های مشاور پنهان",
            message = "آگهی‌های مشاور پنهان از این فایل حذف می‌شوند. این عمل قابل بازگشت نیست.",
            confirmText = "حذف آگهی‌ها",
            destructive = true,
            icon = DfIcons.Trash,
            onConfirm = { viewModel.confirmDeleteDisguisedConsultants(datasetId) },
            onDismiss = viewModel::dismissDeleteConsultantsConfirm,
        )
    }

    FilingInputSheet(
        visible = state.showSaveFilterDialog,
        title = "ذخیره فیلتر",
        subtitle = "این ترکیب فیلتر را برای استفاده بعدی نگه دارید",
        icon = DfIcons.Bookmark,
        value = state.saveFilterName,
        onValueChange = viewModel::onSaveFilterNameChange,
        label = "نام فیلتر",
        placeholder = "مثلاً زیر ارزش سعادت‌آباد",
        helperText = "نام باید کوتاه و قابل تشخیص باشد",
        confirmText = "ذخیره فیلتر",
        onConfirm = { viewModel.saveCurrentFilter(datasetId) },
        onDismiss = viewModel::dismissSaveFilterDialog,
    )

    ListingFiltersSheet(
        visible = showFilters,
        state = state.filters,
        neighborhoods = state.neighborhoods,
        showStreetFilter = true,
        streets = state.streets,
        streetCounts = state.streetCounts,
        locationLoading = state.locationLoading,
        onRetryLocations = { viewModel.loadLocations(datasetId, force = true) },
        financialMode = listingFinancialMode(dataset, state.listings),
        onDismiss = { showFilters = false },
        onApply = { viewModel.applyFilters(datasetId, it) },
        onClear = { viewModel.clearFilters(datasetId) },
        savedFiltersContent = {
            SavedFiltersChipRow(filters = state.savedFilters, activeId = state.activeSavedFilterId,
                onSelect = { showFilters = false; viewModel.applySavedFilter(datasetId, it) }, onPin = viewModel::pinSavedFilter, onDelete = viewModel::deleteSavedFilter)
            ListingsActiveFilterChips(filters = state.filters, formatPrice = ::formatFilterNumber, onClear = { viewModel.clearFilters(datasetId) })
        },
        onSaveFilter = {
            showFilters = false
            viewModel.applyFilters(datasetId, it)
            viewModel.openSaveFilterDialog()
        },
    )

    Scaffold(
        containerColor = DfScreenContainerColor,
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            if (comparisonMode) Surface(color = DfThemeColors.surface(), tonalElevation = 2.dp) {
                Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = AppSpacing.screenHorizontal, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("دو یا سه آگهی را از همین فایل انتخاب کنید.", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DfFeatureAction("مقایسه (" + DateUtils.toPersianDigits(comparison.size.toString()) + ")",
                            { showComparison = true }, Modifier.weight(1f), enabled = comparison.size >= 2)
                        DfFeatureAction("انصراف", { comparisonMode = false; comparison = emptyList() }, Modifier.weight(1f), secondary = true)
                    }
                }
            }
        },
    ) { padding ->
        DfPullRefresh(
            isRefreshing = state.isRefreshing,
            onRefresh = { viewModel.refresh(datasetId) },
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding)
                .statusBarsPadding(),
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    top = AppSpacing.xxs,
                    bottom = AppSpacing.xxl,
                ),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                item {
                    val datasetTitle = state.datasetName?.trim()?.takeIf { it.isNotBlank() }
                    val listingCountLabel = state.filteredTotal?.let { total ->
                        "${DateUtils.toPersianDigits(total.toString())} آگهی"
                    }
                    ListingsPageHeader(
                        title = datasetTitle ?: "آگهی‌های فایل",
                        subtitle = when {
                            datasetTitle != null && listingCountLabel != null ->
                                "آگهی‌های فایل · $listingCountLabel"
                            datasetTitle != null -> "آگهی‌های فایل"
                            else -> "آگهی‌های استخراج‌شده از دیوار"
                        },
                        onBack = onBack,
                        canRename = true,
                        canDeleteConsultants = (dataset?.consultantCount ?: 0) > 0,
                        canDeleteDisguised = (dataset?.disguisedConsultantCount ?: 0) > 0,
                        onRename = viewModel::openRenameDialog,
                        onDeleteConsultants = viewModel::requestDeleteConsultants,
                        onDeleteDisguised = viewModel::requestDeleteDisguisedConsultants,
                    )
                }
                item(key = "dataset-workspace-navigation") {
                    DatasetWorkspaceNavigation(
                        selected = DatasetWorkspaceTab.Listings,
                        onListings = {},
                        onInsights = onInsights,
                        onMap = onMap,
                        compact = true,
                        modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                    )
                }
                item(key = "listing-search") {
                    ListingsSearchFilterPanel(query = state.query, onQueryChange = viewModel::onQueryChange,
                        onSearch = { viewModel.load(datasetId, reset = true) }, activeFilterCount = filterCount,
                        onOpenFilters = { viewModel.loadLocations(datasetId); showFilters = true }, compact = true,
                        activeFilterChips = if (filterCount > 0) ({ ListingsActiveFilterChips(state.filters, ::formatFilterNumber, { viewModel.clearFilters(datasetId) }) }) else null)
                }
                if (state.selectedListingTokens.isNotEmpty()) {
                    item(key = "listing-bulk-actions") {
                        Column(Modifier.fillMaxWidth().padding(horizontal = AppSpacing.screenHorizontal), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("${DateUtils.toPersianDigits(state.selectedListingTokens.size.toString())} آگهی انتخاب‌شده", style = AppTypography.labelLarge, color = DfThemeColors.primary())
                                TextButton(onClick = viewModel::clearListingSelection) { Text("لغو انتخاب") }
                            }
                            val selectedListings = state.listings.filter { it.token in state.selectedListingTokens }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                DfPrimaryButton(
                                    text = "اشتراک‌گذاری",
                                    onClick = {
                                        val message = selectedListings.joinToString("\\n\\n──────────\\n\\n") { listing ->
                                            DossierShareFormatter.fromListing(listing)
                                        }.replace("\\n", "\n")
                                        if (message.isNotBlank()) DossierShareActions.shareText(context, message, "اشتراک آگهی‌های انتخاب‌شده")
                                    },
                                    modifier = Modifier.weight(1f),
                                )
                                DfSecondaryButton(
                                    text = "کپی اطلاعات",
                                    onClick = {
                                        val message = selectedListings.joinToString("\\n\\n──────────\\n\\n") { listing ->
                                            DossierShareFormatter.fromListing(listing)
                                        }.replace("\\n", "\n")
                                        if (message.isNotBlank()) DossierShareActions.copyToClipboard(context, message, "selected_listings")
                                    },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                DfSecondaryButton(
                                    text = "مقایسه انتخاب‌ها",
                                    onClick = {
                                        comparison = selectedListings.take(MAX_COMPARE_LISTINGS)
                                        showComparison = comparison.isNotEmpty()
                                    },
                                    modifier = Modifier.weight(1f),
                                )
                                DfSecondaryButton(text = "انتخاب همه", onClick = viewModel::selectAllLoadedListings, modifier = Modifier.weight(1f))
                            }
                            DfSecondaryButton(
                                text = "حذف از فایلینگ",
                                onClick = viewModel::requestBulkListingDelete,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
                item(key = "listing-actions") {
                    Row(Modifier.fillMaxWidth().padding(horizontal = AppSpacing.screenHorizontal),
                        horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(if (state.isLoading && state.listings.isEmpty()) "در حال دریافت…" else "${DateUtils.toPersianDigits((state.filteredTotal ?: state.listings.size).toString())} آگهی",
                            Modifier.weight(1f), style = AppTypography.cardTitle, fontWeight = FontWeight.Bold, color = DfThemeColors.textPrimary())
                        Surface(shape = AppShapes.Field, color = androidx.compose.ui.graphics.Color.Transparent) {
                            Row(Modifier.padding(horizontal = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                                ReferenceListingAction("نمودار", DfIcons.BarChart, dataset != null) { showDatasetSummary = true }
                                ReferenceListingActionDivider()
                                ReferenceListingAction("خروجی", DfIcons.Download, true, viewModel::openExportSheet)
                                ReferenceListingActionDivider()
                                ReferenceListingAction(if (comparisonMode) "لغو مقایسه" else "مقایسه", DfIcons.Scale,
                                    state.listings.isNotEmpty() || comparisonMode) {
                                    comparisonMode = !comparisonMode
                                    if (!comparisonMode) comparison = emptyList()
                                }
                            }
                        }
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
                if (state.isLoading && state.listings.isEmpty()) {
                    item(key = "listing-loading-message") {
                        Surface(modifier = Modifier.fillMaxWidth().padding(horizontal = AppSpacing.screenHorizontal),
                            shape = FilingChrome.shape, color = FilingChrome.surface(), border = FilingChrome.border()) {
                            Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 1.5.dp, color = DfThemeColors.textSecondary())
                                    Column(Modifier.weight(1f)) {
                                        Text("در حال دریافت آگهی‌ها", style = AppTypography.cardTitle, fontWeight = FontWeight.Bold, color = DfThemeColors.textPrimary())
                                        Text("در فایل‌های بزرگ ممکن است دریافت اطلاعات کمی طول بکشد.", style = AppTypography.meta, color = DfThemeColors.textSecondary())
                                    }
                                }
                            }
                        }
                    }
                    item {
                        DfCardListSkeleton(
                            count = 4,
                            itemHeight = 180.dp,
                            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                        )
                    }
                } else if (!state.isLoading && state.listings.isEmpty() && state.error == null) {
                    item {
                        DfEmptyState(
                            title = if (filterCount > 0 || state.query.isNotBlank()) {
                                "نتیجه‌ای یافت نشد"
                            } else {
                                "آگهی‌ای در این فایل نیست"
                            },
                            subtitle = if (filterCount > 0 || state.query.isNotBlank()) {
                                "فیلتر یا عبارت جستجو را تغییر دهید"
                            } else {
                                "پس از استخراج، آگهی‌ها اینجا نمایش داده می‌شوند"
                            },
                            variant = if (filterCount > 0 || state.query.isNotBlank()) {
                                DfEmptyVariant.NoResults
                            } else {
                                DfEmptyVariant.Empty
                            },
                            modifier = Modifier
                                .padding(horizontal = AppSpacing.screenHorizontal)
                                .padding(vertical = AppSpacing.lg),
                        )
                    }
                } else {
                    itemsIndexed(
                        items = state.listings,
                        key = { _, listing -> listing.token },
                    ) { index, listing ->
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        FilingListingCard(
                            listing = listing,
                            onClick = {
                                if (state.selectedListingTokens.isNotEmpty()) viewModel.toggleListingSelection(listing.token)
                                else onListingClick(listing.token)
                            },
                            onLongClick = { viewModel.toggleListingSelection(listing.token) },
                            selected = listing.token in state.selectedListingTokens,
                            onOpenDivar = listing.shareLink?.takeIf { it.isNotBlank() }?.let { link ->
                                {
                                    context.startActivity(
                                        Intent(Intent.ACTION_VIEW, Uri.parse(link)),
                                    )
                                }
                            },
                            onShare = {
                                shareListingDossier(context, listing)
                            },
                            entranceIndex = index,
                            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                        )
                        if (comparisonMode) {
                            val selected = comparison.any { it.token == listing.token }
                            DfFeatureAction(if (selected) "حذف از مقایسه" else "افزودن به مقایسه",
                                { comparison = toggleComparison(comparison, listing) },
                                Modifier.fillMaxWidth().padding(horizontal = AppSpacing.screenHorizontal),
                                enabled = selected || comparison.size < MAX_COMPARE_LISTINGS, secondary = !selected)
                        }
                        }
                    }
                    if (state.hasMore) {
                        item {
                            val loadMoreReveal = rememberDfReveal(index = 2)
                            Surface(
                                onClick = {
                                    if (!state.isLoadingMore) {
                                        viewModel.loadMore(datasetId)
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = AppSpacing.screenHorizontal)
                                    .padding(top = AppSpacing.xxs)
                                    .dfReveal(loadMoreReveal),
                                shape = FilingChrome.shapeSmall,
                                color = FilingChrome.surface(),
                                border = FilingChrome.border(emphasized = !state.isLoadingMore),
                                shadowElevation = 0.dp,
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
                                        color = DfThemeColors.primary().copy(
                                            alpha = if (state.isLoadingMore) 0.78f else 1f,
                                        ),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if(showDatasetSummary) {
        DfModalBottomSheet(onDismissRequest = { showDatasetSummary = false }) {
            DfSheetScaffold(title = "خلاصه دیتاست", onClose = { showDatasetSummary = false }, compactContent = true, bodyHeightFraction = .55f) {
                DatasetSummaryCard(dataset = dataset, filteredCount = state.filteredTotal)
            }
        }
    }

    if (state.showExportSheet) {
        val dataset = state.dataset
        val count = state.filteredTotal ?: dataset?.itemCount ?: state.listings.size
        DfModalBottomSheet(onDismissRequest = viewModel::dismissExportSheet) {
            DfExportSheet(
                title = "خروجی فایل",
                subtitle = "انتخاب فرمت و دریافت فایل",
                formats = listOf(ExportFormat.XLSX, ExportFormat.JSON, ExportFormat.CSV),
                isExporting = state.isExporting,
                onSelect = { format -> viewModel.exportDataset(context, format) },
                onDismiss = viewModel::dismissExportSheet,
                summaryTitle = state.datasetName ?: dataset?.name ?: "فایل فایلینگ",
                summaryMeta = listOfNotNull(
                    count.takeIf { it > 0 }?.let { "${DateUtils.toPersianDigits(it.toString())} آگهی" },
                    dataset?.city?.takeIf { it.isNotBlank() },
                    dataset?.district?.takeIf { it.isNotBlank() },
                ).joinToString(" · ").ifBlank { null },
                summaryHint = "خروجی از آگهی‌های همین فایل ساخته می‌شود و پس از آماده‌سازی قابل اشتراک است.",
            )
        }
    }

    ExportSecurityGate(
        visible = state.showExportSecuritySheet,
        exportLabel = state.datasetName ?: "فایل فایلینگ",
        onVerified = { viewModel.onExportSecurityCompleted(context) },
        onDismiss = viewModel::dismissExportSecuritySheet,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilingSearchScreen(
    initialQuery: String = "",
    initialDatasetIds: String = "",
    initialMap: Boolean = false,
    initialRetentionWarning: Boolean = false,
    onBack: () -> Unit = {},
    onListingClick: (String) -> Unit = {},
    viewModel: FilingSearchViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbar = remember { SnackbarHostState() }
    var showFilters by remember { mutableStateOf(false) }
    val filterCount = activeListingFilterCount(state.filters)
    val datasetLabel = FilingDatasetSelectionLabels.toolbarLabel(
        state.selectedDatasetIds.size,
        DateUtils::toPersianDigits,
    )
    val mapMarkers = state.mapData?.markers.orEmpty().filter {
        !it.token.isNullOrBlank() && it.lat != null && it.lng != null
    }
    val selectedMapMarker = mapMarkers.firstOrNull { it.token == state.selectedMapToken }

    LaunchedEffect(initialDatasetIds, initialMap) {
        if (initialDatasetIds.isNotBlank()) {
            viewModel.initializeDatasetBrowse(initialDatasetIds.split(',').filter { it.isNotBlank() }.toSet(), initialMap)
        }
    }
    LaunchedEffect(initialQuery) {
        if (initialQuery.isNotBlank()) viewModel.setInitialQuery(initialQuery)
    }

    LaunchedEffect(initialRetentionWarning) {
        if (initialRetentionWarning) viewModel.setInitialRetentionWarningFilter()
    }

    LaunchedEffect(state.snackbarMessage) {
        val message = state.snackbarMessage ?: return@LaunchedEffect
        val result = snackbar.showSnackbar(message = message, actionLabel = "تلاش مجدد")
        viewModel.clearSnackbar()
        if (result == SnackbarResult.ActionPerformed) {
            viewModel.retryMapLoad()
        }
    }

    FilingInputSheet(
        visible = state.showSaveFilterDialog,
        title = "ذخیره فیلتر",
        subtitle = "این ترکیب فیلتر را برای استفاده بعدی نگه دارید",
        icon = DfIcons.Bookmark,
        value = state.saveFilterName,
        onValueChange = viewModel::onSaveFilterNameChange,
        label = "نام فیلتر",
        placeholder = "مثلاً زیر ارزش سعادت‌آباد",
        helperText = "نام باید کوتاه و قابل تشخیص باشد",
        confirmText = "ذخیره فیلتر",
        onConfirm = viewModel::saveCurrentFilter,
        onDismiss = viewModel::dismissSaveFilterDialog,
    )

    ListingFiltersSheet(
        visible = showFilters,
        state = state.filters,
        onDismiss = { showFilters = false },
        onApply = viewModel::applyFilters,
        onClear = viewModel::clearFilters,
        savedFiltersContent = {
            SavedFiltersChipRow(filters = state.savedFilters, activeId = state.activeSavedFilterId,
                onSelect = { showFilters = false; viewModel.applySavedFilter(it) }, onPin = viewModel::pinSavedFilter, onDelete = viewModel::deleteSavedFilter)
            ListingsActiveFilterChips(filters = state.filters, formatPrice = ::formatFilterNumber, onClear = viewModel::clearFilters)
        },
        onSaveFilter = {
            showFilters = false
            viewModel.applyFilters(it)
            viewModel.openSaveFilterDialog()
        },
    )

    FilingDatasetSelectorSheet(
        visible = state.showDatasetSelector,
        datasets = state.datasets,
        searchQuery = state.datasetSearchQuery,
        draftSelectedIds = state.draftDatasetIds,
        onSearchChange = viewModel::onDatasetSearchChange,
        onToggleAll = viewModel::toggleDraftAllDatasets,
        onToggleDataset = viewModel::toggleDraftDataset,
        onClear = viewModel::clearDraftDatasets,
        onApply = viewModel::applyDatasetSelection,
        onDismiss = viewModel::dismissDatasetSelector,
    )

    Scaffold(
        containerColor = DfScreenContainerColor,
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        if (!initialRetentionWarning && state.browseMode == FilingBrowseMode.MAP) {
            Column(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).statusBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(6.dp)) {
                FilingCompactSearchHeader("همه آگهی‌ها", datasetLabel, onBack)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = AppSpacing.screenHorizontal),
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                    ) {
                        DfSoftChip(
                            text = "لیست",
                            selected = false,
                            onClick = { viewModel.setBrowseMode(FilingBrowseMode.LIST) },
                        )
                        DfSoftChip(
                            text = "نقشه",
                            selected = true,
                            onClick = { },
                        )
                        DfSoftChip(
                            text = datasetLabel,
                            selected = state.selectedDatasetIds.isNotEmpty(),
                            onClick = viewModel::openDatasetSelector,
                        )
                        DfSoftChip(
                            text = if (filterCount > 0) "فیلتر (${DateUtils.toPersianDigits(filterCount.toString())})" else "فیلتر",
                            selected = filterCount > 0,
                            onClick = { showFilters = true },
                        )
                    }
                Box(Modifier.weight(1f).fillMaxWidth().padding(horizontal = AppSpacing.screenHorizontal).clip(FilingChrome.shape).clipToBounds()) {
                FilingOsmdroidMap(
                    markers = mapMarkers,
                    selectedToken = state.selectedMapToken,
                    onMarkerClick = viewModel::selectMapMarker,
                    modifier = Modifier.fillMaxSize(),
                    autoFitMarkers = state.mapViewport == null && mapMarkers.isNotEmpty(),
                    restoreViewport = state.mapViewport,
                    onViewportChanged = viewModel::onMapViewportChanged,
                )

                if (state.mapLoading && mapMarkers.isEmpty()) {
                    DfCardListSkeleton(
                        count = 1,
                        itemHeight = 120.dp,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = AppSpacing.screenHorizontal),
                    )
                }
                if (!state.mapLoading && mapMarkers.isEmpty()) {
                    DfEmptyState(
                        title = "هیچ آگهی مطابق فیلترها نیست",
                        subtitle = "فیلترها یا فایل‌های انتخاب‌شده را تغییر دهید",
                        variant = DfEmptyVariant.NoResults,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = AppSpacing.screenHorizontal),
                    )
                }
                selectedMapMarker?.let { marker ->
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(AppSpacing.sm),
                    ) {
                        MapListingPreviewCard(
                            marker = marker,
                            onOpen = { marker.token?.let(onListingClick) },
                            onNavigate = {
                                val lat = marker.lat ?: return@MapListingPreviewCard
                                val lng = marker.lng ?: return@MapListingPreviewCard
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, Uri.parse("geo:$lat,$lng?q=$lat,$lng")),
                                )
                            },
                            onDismiss = { viewModel.selectMapMarker(null) },
                        )
                    }
                }
                }
            }
        } else {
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
                    contentPadding = PaddingValues(bottom = AppSpacing.xl),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.cardGap),
                ) {
                    item {
                        FilingCompactSearchHeader(if(initialRetentionWarning) "در آستانه پاک‌سازی" else "همه آگهی‌ها",
                            if(initialRetentionWarning) "فایل‌های بدون فعالیت که به‌زودی حذف می‌شوند" else datasetLabel, onBack)
                    }
                    if (!initialRetentionWarning) {
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                                    .padding(horizontal = AppSpacing.screenHorizontal),
                                horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                            ) {
                                DfSoftChip(
                                    text = "لیست",
                                    selected = state.browseMode == FilingBrowseMode.LIST,
                                    onClick = { viewModel.setBrowseMode(FilingBrowseMode.LIST) },
                                )
                                DfSoftChip(
                                    text = "نقشه",
                                    selected = state.browseMode == FilingBrowseMode.MAP,
                                    onClick = { viewModel.setBrowseMode(FilingBrowseMode.MAP) },
                                )
                                DfSoftChip(
                                    text = datasetLabel,
                                    selected = state.selectedDatasetIds.isNotEmpty(),
                                    onClick = viewModel::openDatasetSelector,
                                )
                            }
                        }
                    }
                    if (state.selectedDatasetIds.isNotEmpty()) {
                        item(key = "selected-dataset-summary") {
                            Surface(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = AppSpacing.screenHorizontal),
                                shape = FilingChrome.shape,
                                color = FilingChrome.surface(),
                                border = FilingChrome.border(),
                            ) {
                                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Icon(DfIcons.Folder, contentDescription = null, tint = DfThemeColors.primary(), modifier = Modifier.size(18.dp))
                                            Text("${DateUtils.toPersianDigits(state.selectedDatasetIds.size.toString())} دیتاست انتخاب‌شده",
                                                style = AppTypography.labelLarge, color = DfThemeColors.textPrimary(), fontWeight = FontWeight.SemiBold)
                                        }
                                        TextButton(onClick = viewModel::openDatasetSelector) { Text("تغییر انتخاب") }
                                    }
                                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        state.selectedDatasetIds.sorted().forEach { id ->
                                            val name = state.datasets.firstOrNull { it.id == id }?.let {
                                                ir.divarfiling.mobile.core.filing.DatasetDisplayUtils.displayTitle(it)
                                            } ?: "دیتاست $id"
                                            Surface(shape = AppShapes.Chip, color = DfThemeColors.surfaceVariant()) {
                                                Text(name, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                    style = AppTypography.labelSmall, color = DfThemeColors.textSecondary(), maxLines = 1)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    item(key = "global-list-search") {
                        ListingsSearchFilterPanel(query = state.query, onQueryChange = viewModel::onQueryChange,
                            onSearch = { viewModel.search(reset = true) }, activeFilterCount = filterCount,
                            onOpenFilters = { showFilters = true }, compact = true)
                    }
                    if (state.selectedDatasetIds.isNotEmpty()) {
                        item(key = "combined-results-count") {
                            Row(Modifier.fillMaxWidth().padding(horizontal = AppSpacing.screenHorizontal),
                                horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("${DateUtils.toPersianDigits(state.listings.size.toString())} آگهی بارگذاری‌شده",
                                    style = AppTypography.labelLarge, color = DfThemeColors.textPrimary())
                                Text("نتایج دیتاست‌های انتخاب‌شده", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                            }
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
                    if (state.query.isBlank() && !state.filters.retentionWarning && state.selectedDatasetIds.isEmpty()) {
                        item {
                            DfEmptyState(
                                title = "جستجو در همه فایل‌ها",
                                subtitle = "عبارت مورد نظر را وارد کنید یا به حالت نقشه بروید",
                                variant = DfEmptyVariant.Empty,
                                icon = DfIcons.Search,
                                modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                            )
                        }
                    } else if (state.isLoading && state.listings.isEmpty()) {
                        item {
                            DfCardListSkeleton(
                                count = 5,
                                itemHeight = 280.dp,
                                modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                            )
                        }
                    } else if (!state.isLoading && state.listings.isEmpty() && state.error == null) {
                        item {
                            DfEmptyState(
                                title = "نتیجه‌ای یافت نشد",
                                subtitle = "عبارت یا فیلترها را تغییر دهید",
                                variant = DfEmptyVariant.NoResults,
                                modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                            )
                        }
                    } else {
                        items(state.listings, key = { it.token }) { listing ->
                            SearchListingItem(
                                listing = listing,
                                onClick = { onListingClick(listing.token) },
                                context = context,
                            )
                        }
                        if (state.hasMore) {
                            item {
                                TextButton(
                                    onClick = viewModel::loadMore,
                                    enabled = !state.isLoadingMore,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(if (state.isLoadingMore) "در حال بارگذاری…" else "بارگذاری بیشتر")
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
private fun SearchListingItem(
    listing: ListingDto,
    onClick: () -> Unit,
    context: android.content.Context,
) {
    FilingListingCard(
        listing = listing,
        onClick = onClick,
        datasetLabel = listing.datasetName?.takeIf { it.isNotBlank() },
        onOpenDivar = listing.shareLink?.takeIf { it.isNotBlank() }?.let { link ->
            {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link)))
            }
        },
        onShare = { shareListingDossier(context, listing) },
        modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
    )
}

private fun formatFilterNumber(value: Long): String {
    return when {
        value >= 1_000_000_000 -> "${value / 1_000_000_000} میلیارد"
        value >= 1_000_000 -> "${value / 1_000_000} میلیون"
        else -> value.toString()
    }
}

private fun shareListingDossier(context: android.content.Context, listing: ListingDto) {
    val message = DossierShareFormatter.fromListing(listing)
    DossierShareActions.shareText(context, message, "اشتراک پرونده")
}

@Composable
private fun FilingCompactFilter(count: Int, onClick: () -> Unit) {
    Surface(onClick = onClick, shape = FilingChrome.shapeSmall, color = FilingChrome.surface(), border = FilingChrome.border(emphasized = count > 0)) {
        Row(Modifier.heightIn(min = 52.dp).padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(DfIcons.Filter, "فیلترها", tint = DfThemeColors.primary(), modifier = Modifier.size(20.dp))
            if(count > 0) Text(DateUtils.toPersianDigits(count.toString()), style = AppTypography.labelSmall, color = DfThemeColors.primary())
        }
    }
}
@Composable
private fun FilingCompactSearchHeader(title: String, subtitle: String, onBack: () -> Unit) {
    Surface(Modifier.fillMaxWidth().padding(horizontal = AppSpacing.screenHorizontal), shape = FilingChrome.shape,
        color = FilingChrome.surface(), border = FilingChrome.border(), shadowElevation = 0.dp) {
        Row(Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) { Icon(DfIcons.ChevronLeft, "بازگشت", tint = DfThemeColors.textSecondary()) }
            Column(Modifier.weight(1f)) {
                Text(title, style = AppTypography.sectionTitle, fontWeight = FontWeight.Bold)
                Text(subtitle, style = AppTypography.meta, color = DfThemeColors.textSecondary(), maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun ReferenceListingAction(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Surface(onClick = onClick, enabled = enabled, color = androidx.compose.ui.graphics.Color.Transparent,
        shape = AppShapes.Field, modifier = Modifier.widthIn(min = 50.dp)) {
        Column(Modifier.padding(horizontal = 7.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
            val tint = if (enabled) DfThemeColors.primary() else DfThemeColors.textMuted()
            Icon(icon, null, tint = tint, modifier = Modifier.size(19.dp))
            Text(label, style = AppTypography.labelSmall, color = DfThemeColors.textSecondary(), maxLines = 1)
        }
    }
}

@Composable
private fun ReferenceListingActionDivider() {
    Box(Modifier.size(width = 1.dp, height = 20.dp).background(DfThemeColors.cardOutline(false)))
}
