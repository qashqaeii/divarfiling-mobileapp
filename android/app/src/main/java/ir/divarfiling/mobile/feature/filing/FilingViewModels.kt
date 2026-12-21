package ir.divarfiling.mobile.feature.filing

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import android.content.Context
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.divarfiling.mobile.core.export.ExportFormat
import ir.divarfiling.mobile.core.export.ExportShareHelper
import ir.divarfiling.mobile.core.network.DatasetDto
import ir.divarfiling.mobile.core.network.ListingDto
import ir.divarfiling.mobile.core.filing.ListingAdvertiserUtils
import ir.divarfiling.mobile.core.network.SavedFilterCreateRequest
import ir.divarfiling.mobile.core.network.SavedFilterDto
import ir.divarfiling.mobile.data.repository.WorkspaceExtrasRepository
import ir.divarfiling.mobile.data.repository.ApiResult
import ir.divarfiling.mobile.core.datastore.SessionStore
import ir.divarfiling.mobile.data.repository.DashboardRepository
import ir.divarfiling.mobile.data.repository.ExportRepository
import ir.divarfiling.mobile.data.repository.ExportSecurityRepository
import ir.divarfiling.mobile.data.repository.FilingRepository
import ir.divarfiling.mobile.feature.filing.map.MapViewportState
import ir.divarfiling.mobile.feature.filing.map.ViewportLoadGate
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DatasetsUiState(
    val datasets: List<DatasetDto> = emptyList(),
    val page: Int = 1,
    val hasMore: Boolean = false,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val isExporting: Boolean = false,
    val showExportSheet: Boolean = false,
    val showExportSecuritySheet: Boolean = false,
    val pendingExportFormat: ExportFormat? = null,
    val exportTarget: DatasetDto? = null,
    val exportMessage: String? = null,
    val showDeleteSheet: Boolean = false,
    val deleteTarget: DatasetDto? = null,
    val bulkDeleteIds: Set<String> = emptySet(),
    val isDeleting: Boolean = false,
    val deleteMessage: String? = null,
    val error: String? = null,
    val userName: String = "",
    val notificationBadgeCount: Int = 0,
)

@HiltViewModel
class DatasetsViewModel @Inject constructor(
    private val filingRepository: FilingRepository,
    private val exportRepository: ExportRepository,
    private val exportSecurityRepository: ExportSecurityRepository,
    private val sessionStore: SessionStore,
    private val dashboardRepository: DashboardRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(DatasetsUiState())
    val uiState: StateFlow<DatasetsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            sessionStore.currentUser.collect { user ->
                _uiState.update {
                    it.copy(userName = user?.fullName?.substringBefore(" ") ?: "کاربر")
                }
            }
        }
        viewModelScope.launch {
            when (val result = dashboardRepository.getDashboard()) {
                is ApiResult.Success ->
                    _uiState.update { it.copy(notificationBadgeCount = result.data.notificationsUnread) }
                is ApiResult.Error -> Unit
            }
        }
        load(reset = true)
    }

    fun load(reset: Boolean = false) {
        viewModelScope.launch {
            val page = if (reset) 1 else _uiState.value.page
            _uiState.update {
                it.copy(
                    isLoading = reset && it.datasets.isEmpty(),
                    isLoadingMore = !reset,
                    error = null,
                )
            }
            when (val result = filingRepository.getDatasets(page = page)) {
                is ApiResult.Success -> {
                    val merged = if (reset) result.data.items else _uiState.value.datasets + result.data.items
                    _uiState.update {
                        it.copy(
                            datasets = merged,
                            page = page,
                            hasMore = result.data.hasMore,
                            isLoading = false,
                            isRefreshing = false,
                            isLoadingMore = false,
                        )
                    }
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoading = false, isRefreshing = false, isLoadingMore = false, error = result.message)
                }
            }
        }
    }

    fun loadMore() {
        if (!_uiState.value.hasMore || _uiState.value.isLoadingMore) return
        _uiState.update { it.copy(page = it.page + 1) }
        load(reset = false)
    }

    fun refresh() {
        _uiState.update { it.copy(isRefreshing = true, page = 1) }
        load(reset = true)
    }

    fun openExportSheet(dataset: DatasetDto) {
        _uiState.update { it.copy(showExportSheet = true, exportTarget = dataset) }
    }

    fun dismissExportSheet() {
        _uiState.update { it.copy(showExportSheet = false, exportTarget = null) }
    }

    fun clearExportMessage() = _uiState.update { it.copy(exportMessage = null) }

    fun openDeleteSheet(dataset: DatasetDto) {
        _uiState.update { it.copy(showDeleteSheet = true, deleteTarget = dataset, error = null) }
    }

    fun dismissDeleteSheet() {
        if (_uiState.value.isDeleting) return
        _uiState.update { it.copy(showDeleteSheet = false, deleteTarget = null) }
    }

    fun openBulkDelete(ids: Set<String>) {
        if (ids.isEmpty() || _uiState.value.isDeleting) return
        _uiState.update { it.copy(bulkDeleteIds = ids, error = null) }
    }

    fun dismissBulkDelete() {
        if (_uiState.value.isDeleting) return
        _uiState.update { it.copy(bulkDeleteIds = emptySet()) }
    }

    fun confirmBulkDelete() {
        val ids = _uiState.value.bulkDeleteIds
        if (ids.isEmpty() || _uiState.value.isDeleting) return
        viewModelScope.launch {
            _uiState.update { it.copy(isDeleting = true, error = null) }
            val deleted = mutableSetOf<String>()
            var failure: String? = null
            for (id in ids) {
                when (val result = filingRepository.deleteDataset(id)) {
                    is ApiResult.Success -> deleted.add(id)
                    is ApiResult.Error -> {
                        failure = result.message
                        break
                    }
                }
            }
            _uiState.update {
                it.copy(
                    datasets = it.datasets.filterNot { dataset -> dataset.id in deleted },
                    isDeleting = false,
                    bulkDeleteIds = if (failure == null) emptySet() else ids - deleted,
                    deleteMessage = if (deleted.isNotEmpty()) "${deleted.size} دیتاست حذف شد" else null,
                    error = failure,
                )
            }
        }
    }

    fun clearDeleteMessage() = _uiState.update { it.copy(deleteMessage = null) }

    fun confirmDeleteDataset() {
        val target = _uiState.value.deleteTarget ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isDeleting = true, error = null) }
            when (val result = filingRepository.deleteDataset(target.id)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            datasets = it.datasets.filter { ds -> ds.id != target.id },
                            isDeleting = false,
                            showDeleteSheet = false,
                            deleteTarget = null,
                            deleteMessage = "فایل «${target.name}» حذف شد",
                        )
                    }
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isDeleting = false, error = result.message)
                }
            }
        }
    }

    fun exportDataset(context: Context, format: ExportFormat) {
        val target = _uiState.value.exportTarget ?: return
        if (!exportSecurityRepository.hasValidToken()) {
            _uiState.update {
                it.copy(
                    pendingExportFormat = format,
                    showExportSecuritySheet = true,
                    showExportSheet = false,
                )
            }
            return
        }
        performExportDataset(context, target, format)
    }

    fun dismissExportSecuritySheet() = _uiState.update {
        it.copy(showExportSecuritySheet = false, pendingExportFormat = null)
    }

    fun onExportSecurityCompleted(context: Context) {
        val target = _uiState.value.exportTarget ?: return
        val format = _uiState.value.pendingExportFormat ?: return
        _uiState.update { it.copy(showExportSecuritySheet = false, pendingExportFormat = null) }
        performExportDataset(context, target, format)
    }

    private fun performExportDataset(context: Context, target: DatasetDto, format: ExportFormat) {
        viewModelScope.launch {
            _uiState.update { it.copy(isExporting = true, exportMessage = null) }
            when (val result = exportRepository.exportDataset(context, target.id, target.name, format)) {
                is ApiResult.Success -> {
                    ExportShareHelper.shareFile(context, result.data, format.mimeType, "خروجی ${target.name}")
                    _uiState.update {
                        it.copy(
                            isExporting = false,
                            showExportSheet = false,
                            exportTarget = null,
                            exportMessage = "فایل ${format.label} آماده شد",
                        )
                    }
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isExporting = false, error = result.message)
                }
            }
        }
    }
}

data class ListingsUiState(
    val listings: List<ListingDto> = emptyList(),
    val selectedListingTokens: Set<String> = emptySet(),
    val showBulkListingDelete: Boolean = false,
    val isBulkListingDeleting: Boolean = false,
    val dataset: DatasetDto? = null,
    val datasetId: String? = null,
    val datasetName: String? = null,
    val filteredTotal: Int? = null,
    val page: Int = 1,
    val hasMore: Boolean = false,
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val isExporting: Boolean = false,
    val isDatasetActionLoading: Boolean = false,
    val showExportSheet: Boolean = false,
    val showExportSecuritySheet: Boolean = false,
    val pendingExportFormat: ExportFormat? = null,
    val showRenameDialog: Boolean = false,
    val renameDraft: String = "",
    val pendingDeleteConsultants: Boolean = false,
    val pendingDeleteDisguisedConsultants: Boolean = false,
    val exportMessage: String? = null,
    val error: String? = null,
    val successMessage: String? = null,
    val query: String = "",
    val filters: ListingFilterState = ListingFilterState(),
    val neighborhoods: List<String> = emptyList(),
    val streets: List<String>? = null,
    val streetCounts: Map<String, Int> = emptyMap(),
    val locationLoading: Boolean = false,
    val savedFilters: List<SavedFilterDto> = emptyList(),
    val activeSavedFilterId: Long? = null,
    val showSaveFilterDialog: Boolean = false,
    val saveFilterName: String = "",
)

@HiltViewModel
class ListingsViewModel @Inject constructor(
    private val filingRepository: FilingRepository,
    private val exportRepository: ExportRepository,
    private val exportSecurityRepository: ExportSecurityRepository,
    private val extrasRepository: WorkspaceExtrasRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val _uiState = MutableStateFlow(ListingsUiState())
    val uiState: StateFlow<ListingsUiState> = _uiState.asStateFlow()

    fun toggleListingSelection(token: String) {
        _uiState.update {
            it.copy(selectedListingTokens = if (token in it.selectedListingTokens) it.selectedListingTokens - token else it.selectedListingTokens + token)
        }
    }

    fun clearListingSelection() = _uiState.update { it.copy(selectedListingTokens = emptySet()) }

    fun selectAllLoadedListings() = _uiState.update {
        it.copy(selectedListingTokens = it.selectedListingTokens + it.listings.map { listing -> listing.token })
    }

    fun requestBulkListingDelete() {
        if (_uiState.value.selectedListingTokens.isNotEmpty()) _uiState.update { it.copy(showBulkListingDelete = true) }
    }

    fun dismissBulkListingDelete() {
        if (!_uiState.value.isBulkListingDeleting) _uiState.update { it.copy(showBulkListingDelete = false) }
    }

    fun confirmBulkListingDelete() {
        val tokens = _uiState.value.selectedListingTokens
        if (tokens.isEmpty() || _uiState.value.isBulkListingDeleting) return
        viewModelScope.launch {
            _uiState.update { it.copy(isBulkListingDeleting = true, error = null) }
            val removed = mutableSetOf<String>()
            var failure: String? = null
            for (token in tokens) {
                when (val result = filingRepository.deleteListing(token)) {
                    is ApiResult.Success -> removed.add(token)
                    is ApiResult.Error -> { failure = result.message; break }
                }
            }
            _uiState.update {
                it.copy(
                    listings = it.listings.filterNot { listing -> listing.token in removed },
                    selectedListingTokens = tokens - removed,
                    filteredTotal = it.filteredTotal?.let { total -> (total - removed.size).coerceAtLeast(0) },
                    showBulkListingDelete = failure != null && removed.size < tokens.size,
                    isBulkListingDeleting = false,
                    successMessage = if (removed.isNotEmpty()) "${removed.size} آگهی از دیتاست حذف شد" else null,
                    error = failure,
                )
            }
        }
    }

    private val routeDatasetId: String? = savedStateHandle.get<String>("datasetId")

    init {
        routeDatasetId?.let { loadDataset(it) }
        loadSavedFilters()
    }

    private fun loadDataset(datasetId: String) {
        viewModelScope.launch {
            when (val result = filingRepository.getDataset(datasetId)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(
                        datasetId = datasetId,
                        dataset = result.data,
                        datasetName = result.data.name,
                    )
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(datasetId = datasetId, error = result.message)
                }
            }
        }
    }

    fun loadSavedFilters() {
        viewModelScope.launch {
            when (val result = extrasRepository.getSavedFilters(entity = "listings", includeNewCount = true)) {
                is ApiResult.Success -> _uiState.update { it.copy(savedFilters = result.data) }
                is ApiResult.Error -> Unit
            }
        }
    }

    private var locationJob: Job? = null

    fun loadLocations(datasetId: String, force: Boolean = false) {
        if (locationJob?.isActive == true) return
        if (!force && _uiState.value.streets != null) return
        _uiState.update { it.copy(locationLoading = true) }
        locationJob = viewModelScope.launch {
            when (val result = filingRepository.getDatasetLocationOptions(datasetId)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(neighborhoods = result.data.neighborhoods, streets = result.data.streets,
                        streetCounts = result.data.streetCounts, locationLoading = false)
                }
                is ApiResult.Error -> _uiState.update { it.copy(locationLoading = false) }
            }
        }
    }

    fun load(datasetId: String, reset: Boolean = true) {
        if (reset) loadLocations(datasetId)
        viewModelScope.launch {
            val page = if (reset) 1 else _uiState.value.page
            val state = _uiState.value
            _uiState.update {
                it.copy(
                    datasetId = datasetId,
                    isLoading = reset && it.listings.isEmpty(),
                    isLoadingMore = !reset,
                    isRefreshing = reset && it.listings.isNotEmpty(),
                    error = null,
                )
            }
            val filterMap = state.filters.toQueryMap(datasetId = datasetId).toMutableMap().apply {
                if (reset && state.streets == null) put("location_options", "1")
            }
            when (val result = filingRepository.getListings(
                datasetId,
                query = state.query,
                page = page,
                filters = filterMap,
            )) {
                is ApiResult.Success -> {
                    val merged = if (reset) result.data.items else state.listings + result.data.items
                    val sorted = if (state.filters.sort.isBlank()) {
                        ListingAdvertiserUtils.sortPersonalFirst(merged)
                    } else {
                        merged
                    }
                    _uiState.update {
                        it.copy(
                            listings = sorted,
                            page = page,
                            hasMore = result.data.hasMore,
                            filteredTotal = result.data.total,
                            neighborhoods = if (reset && it.streets == null) result.data.neighborhoods else it.neighborhoods,
                            streets = it.streets ?: result.data.streets,
                            streetCounts = if (it.streets == null) result.data.streetCounts else it.streetCounts,
                            isLoading = false,
                            isRefreshing = false,
                            isLoadingMore = false,
                        )
                    }
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoading = false, isRefreshing = false, isLoadingMore = false, error = result.message)
                }
            }
        }
    }

    fun loadMore(datasetId: String) {
        if (!_uiState.value.hasMore || _uiState.value.isLoadingMore) return
        _uiState.update { it.copy(page = it.page + 1) }
        load(datasetId, reset = false)
    }

    fun refresh(datasetId: String) {
        _uiState.update { it.copy(page = 1) }
        loadDataset(datasetId)
        loadLocations(datasetId, force = true)
        load(datasetId, reset = true)
        loadSavedFilters()
    }

    fun onQueryChange(q: String) = _uiState.update { it.copy(query = q) }

    fun applyFilters(datasetId: String, filters: ListingFilterState) {
        _uiState.update {
            it.copy(filters = filters, page = 1, activeSavedFilterId = null)
        }
        load(datasetId, reset = true)
    }

    fun clearFilters(datasetId: String) {
        applyFilters(datasetId, ListingFilterState())
    }

    fun applySavedFilter(datasetId: String, filter: SavedFilterDto) {
        val params = filter.resolvedParams.toMutableMap()
        val q = params.remove("q").orEmpty()
        _uiState.update {
            it.copy(
                query = q.ifBlank { it.query },
                filters = ListingFilterState.fromParams(params),
                activeSavedFilterId = filter.id,
                page = 1,
            )
        }
        load(datasetId, reset = true)
    }

    fun openSaveFilterDialog() = _uiState.update {
        it.copy(showSaveFilterDialog = true, saveFilterName = "")
    }

    fun dismissSaveFilterDialog() = _uiState.update { it.copy(showSaveFilterDialog = false) }

    fun onSaveFilterNameChange(v: String) = _uiState.update { it.copy(saveFilterName = v) }

    fun saveCurrentFilter(datasetId: String) {
        val state = _uiState.value
        val name = state.saveFilterName.trim()
        if (name.isBlank()) {
            _uiState.update { it.copy(error = "نام فیلتر الزامی است") }
            return
        }
        val params = state.filters.toQueryMap(datasetId = datasetId).toMutableMap()
        if (state.query.isNotBlank()) params["q"] = state.query.trim()
        viewModelScope.launch {
            when (
                val result = extrasRepository.createSavedFilter(
                    SavedFilterCreateRequest(
                        name = name,
                        scope = "listings",
                        params = params,
                    ),
                )
            ) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            showSaveFilterDialog = false,
                            successMessage = "فیلتر ذخیره شد",
                            activeSavedFilterId = result.data.id,
                        )
                    }
                    loadSavedFilters()
                }
                is ApiResult.Error -> _uiState.update { it.copy(error = result.message) }
            }
        }
    }

    fun pinSavedFilter(id: Long) {
        viewModelScope.launch {
            when (extrasRepository.pinSavedFilter(id)) {
                is ApiResult.Success -> loadSavedFilters()
                is ApiResult.Error -> Unit
            }
        }
    }

    fun deleteSavedFilter(id: Long) {
        viewModelScope.launch {
            when (extrasRepository.deleteSavedFilter(id)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(activeSavedFilterId = it.activeSavedFilterId.takeUnless { active -> active == id })
                    }
                    loadSavedFilters()
                }
                is ApiResult.Error -> Unit
            }
        }
    }

    fun clearMessage() = _uiState.update { it.copy(error = null, successMessage = null, exportMessage = null) }

    fun openRenameDialog() {
        val currentName = _uiState.value.dataset?.name ?: _uiState.value.datasetName.orEmpty()
        _uiState.update { it.copy(showRenameDialog = true, renameDraft = currentName) }
    }

    fun dismissRenameDialog() = _uiState.update { it.copy(showRenameDialog = false) }

    fun onRenameDraftChange(value: String) = _uiState.update { it.copy(renameDraft = value) }

    fun confirmRename(datasetId: String) {
        val name = _uiState.value.renameDraft.trim()
        if (name.isBlank()) {
            _uiState.update { it.copy(error = "نام فایل الزامی است") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isDatasetActionLoading = true, error = null) }
            when (val result = filingRepository.renameDataset(datasetId, name)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(
                        dataset = result.data,
                        datasetName = result.data.name,
                        showRenameDialog = false,
                        isDatasetActionLoading = false,
                        successMessage = "نام فایل تغییر کرد",
                    )
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isDatasetActionLoading = false, error = result.message)
                }
            }
        }
    }

    fun requestDeleteConsultants() = _uiState.update { it.copy(pendingDeleteConsultants = true) }

    fun requestDeleteDisguisedConsultants() = _uiState.update {
        it.copy(pendingDeleteDisguisedConsultants = true)
    }

    fun dismissDeleteConsultantsConfirm() = _uiState.update {
        it.copy(pendingDeleteConsultants = false, pendingDeleteDisguisedConsultants = false)
    }

    fun confirmDeleteConsultants(datasetId: String) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isDatasetActionLoading = true, pendingDeleteConsultants = false, error = null)
            }
            when (val result = filingRepository.deleteDatasetConsultants(datasetId)) {
                is ApiResult.Success -> {
                    val deleted = result.data.deletedCount
                    _uiState.update {
                        it.copy(
                            dataset = result.data.dataset ?: it.dataset,
                            datasetName = result.data.dataset?.name ?: it.datasetName,
                            isDatasetActionLoading = false,
                            successMessage = if (deleted > 0) {
                                "${deleted} آگهی مشاور حذف شد"
                            } else {
                                "آگهی مشاوری برای حذف یافت نشد"
                            },
                        )
                    }
                    load(datasetId, reset = true)
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isDatasetActionLoading = false, error = result.message)
                }
            }
        }
    }

    fun confirmDeleteDisguisedConsultants(datasetId: String) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isDatasetActionLoading = true, pendingDeleteDisguisedConsultants = false, error = null)
            }
            when (val result = filingRepository.deleteDatasetDisguisedConsultants(datasetId)) {
                is ApiResult.Success -> {
                    val deleted = result.data.deletedCount
                    _uiState.update {
                        it.copy(
                            dataset = result.data.dataset ?: it.dataset,
                            datasetName = result.data.dataset?.name ?: it.datasetName,
                            isDatasetActionLoading = false,
                            successMessage = if (deleted > 0) {
                                "${deleted} آگهی مشاور پنهان حذف شد"
                            } else {
                                "آگهی مشاور پنهانی برای حذف یافت نشد"
                            },
                        )
                    }
                    load(datasetId, reset = true)
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isDatasetActionLoading = false, error = result.message)
                }
            }
        }
    }

    fun openExportSheet() = _uiState.update { it.copy(showExportSheet = true) }

    fun dismissExportSheet() = _uiState.update { it.copy(showExportSheet = false) }

    fun clearExportMessage() = _uiState.update { it.copy(exportMessage = null) }

    fun exportDataset(context: Context, format: ExportFormat) {
        val datasetId = _uiState.value.datasetId ?: return
        if (!exportSecurityRepository.hasValidToken()) {
            _uiState.update {
                it.copy(
                    pendingExportFormat = format,
                    showExportSecuritySheet = true,
                    showExportSheet = false,
                )
            }
            return
        }
        performExportDataset(context, datasetId, format)
    }

    fun dismissExportSecuritySheet() = _uiState.update {
        it.copy(showExportSecuritySheet = false, pendingExportFormat = null)
    }

    fun onExportSecurityCompleted(context: Context) {
        val datasetId = _uiState.value.datasetId ?: return
        val format = _uiState.value.pendingExportFormat ?: return
        _uiState.update { it.copy(showExportSecuritySheet = false, pendingExportFormat = null) }
        performExportDataset(context, datasetId, format)
    }

    private fun performExportDataset(context: Context, datasetId: String, format: ExportFormat) {
        val datasetName = _uiState.value.datasetName ?: "dataset"
        viewModelScope.launch {
            _uiState.update { it.copy(isExporting = true) }
            when (val result = exportRepository.exportDataset(context, datasetId, datasetName, format)) {
                is ApiResult.Success -> {
                    ExportShareHelper.shareFile(context, result.data, format.mimeType, "خروجی $datasetName")
                    _uiState.update {
                        it.copy(
                            isExporting = false,
                            showExportSheet = false,
                            exportMessage = "فایل ${format.label} آماده شد",
                        )
                    }
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isExporting = false, error = result.message)
                }
            }
        }
    }
}

data class FilingSearchUiState(
    val listings: List<ListingDto> = emptyList(),
    val page: Int = 1,
    val hasMore: Boolean = false,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val error: String? = null,
    val query: String = "",
    val filters: ListingFilterState = ListingFilterState(),
    val savedFilters: List<SavedFilterDto> = emptyList(),
    val activeSavedFilterId: Long? = null,
    val showSaveFilterDialog: Boolean = false,
    val saveFilterName: String = "",
    val datasets: List<DatasetDto> = emptyList(),
    val selectedDatasetIds: Set<String> = emptySet(),
    val draftDatasetIds: Set<String> = emptySet(),
    val showDatasetSelector: Boolean = false,
    val datasetSearchQuery: String = "",
    val browseMode: FilingBrowseMode = FilingBrowseMode.LIST,
    val mapData: ir.divarfiling.mobile.core.network.FilingListingsMapData? = null,
    val mapLoading: Boolean = false,
    val mapViewport: MapViewportState? = null,
    val selectedMapToken: String? = null,
    val snackbarMessage: String? = null,
)

enum class FilingBrowseMode { LIST, MAP }

@HiltViewModel
class FilingSearchViewModel @Inject constructor(
    private val filingRepository: FilingRepository,
    private val extrasRepository: WorkspaceExtrasRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(FilingSearchUiState())
    val uiState: StateFlow<FilingSearchUiState> = _uiState.asStateFlow()

    private var mapLoadJob: Job? = null
    private var mapLoadGeneration = 0
    private var mapDebounceJob: Job? = null
    private var lastMapFetchViewport: MapViewportState? = null

    init {
        loadSavedFilters()
        loadDatasetChoices()
    }

    private fun loadDatasetChoices() {
        viewModelScope.launch {
            when (val result = filingRepository.getDatasets(page = 1, pageSize = 100)) {
                is ApiResult.Success -> _uiState.update { it.copy(datasets = result.data.items) }
                is ApiResult.Error -> Unit
            }
        }
    }

    fun initializeDatasetBrowse(ids: Set<String>, showMap: Boolean) {
        if (ids.isEmpty()) return
        _uiState.update { it.copy(selectedDatasetIds = ids, draftDatasetIds = ids, query = "", page = 1) }
        if (showMap) setBrowseMode(FilingBrowseMode.MAP) else search(reset = true)
    }

    private fun datasetIdsParam(state: FilingSearchUiState): String? =
        state.selectedDatasetIds.takeIf { it.isNotEmpty() }?.joinToString(",")

    fun loadSavedFilters() {
        viewModelScope.launch {
            when (val result = extrasRepository.getSavedFilters(entity = "listings", includeNewCount = true)) {
                is ApiResult.Success -> _uiState.update { it.copy(savedFilters = result.data) }
                is ApiResult.Error -> Unit
            }
        }
    }

    fun onQueryChange(q: String) = _uiState.update { it.copy(query = q) }

    fun search(reset: Boolean = true) {
        viewModelScope.launch {
            val state = _uiState.value
            val hasRetentionFilter = state.filters.retentionWarning
            if (state.query.isBlank() && !hasRetentionFilter && state.selectedDatasetIds.isEmpty()) {
                _uiState.update { it.copy(listings = emptyList(), hasMore = false, error = null) }
                return@launch
            }
            val page = if (reset) 1 else state.page
            _uiState.update {
                it.copy(
                    isLoading = reset && it.listings.isEmpty(),
                    isLoadingMore = !reset,
                    isRefreshing = reset && it.listings.isNotEmpty(),
                    error = null,
                )
            }
            when (val result = filingRepository.searchListings(
                query = state.query,
                datasetIds = datasetIdsParam(state),
                page = page,
                filters = state.filters.toQueryMap(),
            )) {
                is ApiResult.Success -> {
                    val merged = if (reset) result.data.items else state.listings + result.data.items
                    val sorted = if (state.filters.sort.isBlank()) {
                        ListingAdvertiserUtils.sortPersonalFirst(merged)
                    } else {
                        merged
                    }
                    _uiState.update {
                        it.copy(
                            listings = sorted,
                            page = page,
                            hasMore = result.data.hasMore,
                            isLoading = false,
                            isRefreshing = false,
                            isLoadingMore = false,
                        )
                    }
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoading = false, isRefreshing = false, isLoadingMore = false, error = result.message)
                }
            }
        }
    }

    fun loadMore() {
        val state = _uiState.value
        if (!state.hasMore || state.isLoadingMore) return
        if (state.query.isBlank() && !state.filters.retentionWarning && state.selectedDatasetIds.isEmpty()) return
        _uiState.update { it.copy(page = it.page + 1) }
        search(reset = false)
    }

    fun refresh() {
        _uiState.update { it.copy(page = 1) }
        if (_uiState.value.browseMode == FilingBrowseMode.MAP) {
            loadMap(force = true)
        } else {
            search(reset = true)
        }
        loadSavedFilters()
    }

    fun applyFilters(filters: ListingFilterState) {
        _uiState.update { it.copy(filters = filters, page = 1, activeSavedFilterId = null) }
        reloadResults()
    }

    private fun reloadResults() {
        if (_uiState.value.browseMode == FilingBrowseMode.MAP) {
            lastMapFetchViewport = null
            loadMap(force = true)
        } else {
            search(reset = true)
        }
    }

    fun clearFilters() {
        applyFilters(ListingFilterState())
    }

    fun setInitialQuery(query: String) {
        if (query.isNotBlank() && _uiState.value.query.isBlank()) {
            _uiState.update { it.copy(query = query) }
            search(reset = true)
        }
    }

    fun setInitialRetentionWarningFilter() {
        if (!_uiState.value.filters.retentionWarning) {
            _uiState.update {
                it.copy(
                    filters = it.filters.copy(retentionWarning = true),
                    page = 1,
                )
            }
            search(reset = true)
        }
    }

    fun applySavedFilter(filter: SavedFilterDto) {
        val params = filter.resolvedParams.toMutableMap()
        val q = params.remove("q").orEmpty()
        _uiState.update {
            it.copy(
                query = q.ifBlank { it.query },
                filters = ListingFilterState.fromParams(params),
                activeSavedFilterId = filter.id,
                page = 1,
            )
        }
        reloadResults()
    }

    fun openSaveFilterDialog() = _uiState.update { it.copy(showSaveFilterDialog = true, saveFilterName = "") }
    fun dismissSaveFilterDialog() = _uiState.update { it.copy(showSaveFilterDialog = false) }
    fun onSaveFilterNameChange(v: String) = _uiState.update { it.copy(saveFilterName = v) }

    fun saveCurrentFilter() {
        val state = _uiState.value
        val name = state.saveFilterName.trim()
        if (name.isBlank()) {
            _uiState.update { it.copy(error = "نام فیلتر الزامی است") }
            return
        }
        val params = state.filters.toQueryMap().toMutableMap()
        if (state.query.isNotBlank()) params["q"] = state.query.trim()
        if (state.selectedDatasetIds.isNotEmpty()) {
            params["dataset_ids"] = state.selectedDatasetIds.joinToString(",")
        }
        viewModelScope.launch {
            when (
                val result = extrasRepository.createSavedFilter(
                    SavedFilterCreateRequest(
                        name = name,
                        scope = "listings",
                        params = params,
                    ),
                )
            ) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            showSaveFilterDialog = false,
                            activeSavedFilterId = result.data.id,
                        )
                    }
                    loadSavedFilters()
                }
                is ApiResult.Error -> _uiState.update { it.copy(error = result.message) }
            }
        }
    }

    fun pinSavedFilter(id: Long) {
        viewModelScope.launch {
            when (extrasRepository.pinSavedFilter(id)) {
                is ApiResult.Success -> loadSavedFilters()
                is ApiResult.Error -> Unit
            }
        }
    }

    fun deleteSavedFilter(id: Long) {
        viewModelScope.launch {
            when (extrasRepository.deleteSavedFilter(id)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(activeSavedFilterId = it.activeSavedFilterId.takeUnless { active -> active == id })
                    }
                    loadSavedFilters()
                }
                is ApiResult.Error -> Unit
            }
        }
    }

    fun setBrowseMode(mode: FilingBrowseMode) {
        _uiState.update { it.copy(browseMode = mode, selectedMapToken = null) }
        if (mode == FilingBrowseMode.MAP) {
            loadMap(force = true)
        } else {
            search(reset = true)
        }
    }

    fun openDatasetSelector() {
        _uiState.update {
            it.copy(
                showDatasetSelector = true,
                draftDatasetIds = it.selectedDatasetIds,
                datasetSearchQuery = "",
            )
        }
    }

    fun dismissDatasetSelector() = _uiState.update { it.copy(showDatasetSelector = false) }

    fun onDatasetSearchChange(query: String) = _uiState.update { it.copy(datasetSearchQuery = query) }

    fun toggleDraftAllDatasets() = _uiState.update { it.copy(draftDatasetIds = emptySet()) }

    fun toggleDraftDataset(datasetId: String) {
        _uiState.update {
            val next = it.draftDatasetIds.toMutableSet()
            if (next.contains(datasetId)) next.remove(datasetId) else next.add(datasetId)
            it.copy(draftDatasetIds = next)
        }
    }

    fun clearDraftDatasets() = _uiState.update { it.copy(draftDatasetIds = emptySet()) }

    fun applyDatasetSelection() {
        _uiState.update {
            it.copy(
                selectedDatasetIds = it.draftDatasetIds,
                showDatasetSelector = false,
                page = 1,
            )
        }
        reloadResults()
    }

    fun selectMapMarker(token: String?) = _uiState.update { it.copy(selectedMapToken = token) }

    fun onMapViewportChanged(viewport: MapViewportState) {
        _uiState.update { it.copy(mapViewport = viewport) }
        if (_uiState.value.browseMode != FilingBrowseMode.MAP) return
        if (!ViewportLoadGate.shouldFetch(lastMapFetchViewport, viewport)) return
        mapDebounceJob?.cancel()
        mapDebounceJob = viewModelScope.launch {
            delay(450)
            val latest = _uiState.value.mapViewport ?: return@launch
            if (!ViewportLoadGate.shouldFetch(lastMapFetchViewport, latest)) return@launch
            loadMap(force = false, viewport = latest)
        }
    }

    fun loadMap(force: Boolean = false, viewport: MapViewportState? = _uiState.value.mapViewport) {
        mapLoadJob?.cancel()
        val generation = ++mapLoadGeneration
        mapLoadJob = viewModelScope.launch {
            val state = _uiState.value
            val params = state.filters.toQueryMap().toMutableMap()
            if (state.query.isNotBlank()) params["q"] = state.query
            datasetIdsParam(state)?.let { params["dataset_ids"] = it }
            viewport?.toQueryParams()?.let { params.putAll(it) }
            _uiState.update { it.copy(mapLoading = it.mapData == null || force, error = null) }
            when (val result = filingRepository.getFilingListingsMap(params)) {
                is ApiResult.Success -> {
                    if (generation != mapLoadGeneration) return@launch
                    lastMapFetchViewport = viewport
                    _uiState.update {
                        it.copy(
                            mapData = result.data,
                            mapLoading = false,
                            isRefreshing = false,
                        )
                    }
                }
                is ApiResult.Error -> {
                    if (generation != mapLoadGeneration) return@launch
                    _uiState.update {
                        it.copy(
                            mapLoading = false,
                            isRefreshing = false,
                            snackbarMessage = result.message,
                            error = if (it.mapData == null) result.message else it.error,
                        )
                    }
                }
            }
        }
    }

    fun clearSnackbar() = _uiState.update { it.copy(snackbarMessage = null) }

    fun retryMapLoad() {
        clearSnackbar()
        loadMap(force = true)
    }
}
