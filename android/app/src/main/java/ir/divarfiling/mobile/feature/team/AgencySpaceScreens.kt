package ir.divarfiling.mobile.feature.team

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.layout.ContentScale
import ir.divarfiling.mobile.core.design.components.showDfMessage
import ir.divarfiling.mobile.core.design.components.DfBadge
import ir.divarfiling.mobile.core.design.components.DfListingImage
import ir.divarfiling.mobile.core.design.components.DfSearchField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import ir.divarfiling.mobile.core.design.AppShapes
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.components.DfImageGallery
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfCard
import ir.divarfiling.mobile.core.design.components.DfCardListSkeleton
import ir.divarfiling.mobile.core.design.components.DfDecorIcons
import ir.divarfiling.mobile.core.design.components.DfErrorBanner
import ir.divarfiling.mobile.core.design.components.DfEmptyState
import ir.divarfiling.mobile.core.design.components.DfEmptyVariant
import ir.divarfiling.mobile.core.design.components.DfHeaderSections
import ir.divarfiling.mobile.core.design.components.DfPullRefresh
import ir.divarfiling.mobile.core.design.components.DfScreenContainerColor
import ir.divarfiling.mobile.core.design.components.DfSecondaryButton
import ir.divarfiling.mobile.core.design.components.DfConfirmBottomSheet
import ir.divarfiling.mobile.core.design.components.DfModalBottomSheet
import ir.divarfiling.mobile.core.design.components.DfSoftChip
import ir.divarfiling.mobile.core.network.AgencyHomeDto
import ir.divarfiling.mobile.core.network.AgencySpaceHeaderKpisDto
import ir.divarfiling.mobile.core.network.AgencySpaceItemDto
import ir.divarfiling.mobile.core.network.AgencySpacePublishRequest
import ir.divarfiling.mobile.core.network.AgencySpaceUpdateRequest
import ir.divarfiling.mobile.data.repository.ApiResult
import ir.divarfiling.mobile.data.repository.TeamRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AgencySpaceListUiState(
    val tab: String = AgencySpaceTab.ALL,
    val collaborations: ir.divarfiling.mobile.core.network.AgencyCollaborationBoard? = null,
    val collabLoading: Boolean = false,
    val collabSaving: Boolean = false,
    val collabError: String? = null,
    val collabScope: String = "received",
    val urgentBoard: ir.divarfiling.mobile.core.network.AgencyUrgentBoard? = null,
    val urgentLoading: Boolean = false,
    val urgentSaving: Boolean = false,
    val urgentError: String? = null,
    val urgentScope: String = "active",
    val urgentOfferFor: Long? = null,
    val teamMatches: ir.divarfiling.mobile.core.network.AgencyTeamMatchesPayload? = null,
    val matchesLoading: Boolean = false,
    val matchesError: String? = null,
    val matchScope: String = "mine",
    val matchMinScore: Int = 0,
    val matchPage: Int = 1,
    val cabinets: List<ir.divarfiling.mobile.core.network.AgencyCabinetDto> = emptyList(),
    val cabinetId: Long? = null,
    val canManageCabinets: Boolean = false,
    val cabinetError: String? = null,
    val locationOptions: Map<String, List<String>> = emptyMap(),
    val locationLoading: Set<String> = emptySet(),
    val locationError: String? = null,
    val query: String = "",
    val publicationStatus: String = "active",
    val filters: AgencySpaceFilters = AgencySpaceFilters(),
    val draftFilters: AgencySpaceFilters = AgencySpaceFilters(),
    val showFilterSheet: Boolean = false,
    val canModerateSpace: Boolean = false,
    val items: List<AgencySpaceItemDto> = emptyList(),
    val kpis: AgencySpaceHeaderKpisDto? = null,
    val showAnalytics: Boolean = false,
    val page: Int = 1,
    val numPages: Int = 1,
    val total: Int = 0,
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isSubmitting: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null,
    val selectMode: Boolean = false,
    val selectedIds: Set<Long> = emptySet(),
    val bulkSubmitting: Boolean = false,
    val pendingBulkAction: String? = null,
    val isLoadingMore: Boolean = false,
    val publisherOptions: List<ir.divarfiling.mobile.core.network.TeamMemberDto> = emptyList(),
)

@HiltViewModel
class AgencySpaceListViewModel @Inject constructor(
    private val repository: TeamRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val _uiState = MutableStateFlow(
        AgencySpaceListUiState(
            tab = savedStateHandle.get<String>("tab")
                ?.takeIf { key -> AgencySpaceTab.labels.any { it.first == key } }
                ?: AgencySpaceTab.ALL,
        ),
    )
    val uiState: StateFlow<AgencySpaceListUiState> = _uiState.asStateFlow()
    private var collaborationJob: Job? = null

    fun loadCollaborations(scope: String = _uiState.value.collabScope, page: Int = 1) {
        if (_uiState.value.collabSaving) return
        collaborationJob?.cancel()
        _uiState.update { it.copy(collabLoading = true, collabError = null, collabScope = scope) }
        collaborationJob = viewModelScope.launch {
            when (val result = repository.getAgencyCollaborations(mapOf("scope" to scope, "page" to page.toString()))) {
                is ApiResult.Success -> _uiState.update { it.copy(collabLoading = false, collaborations = result.data) }
                is ApiResult.Error -> _uiState.update { it.copy(collabLoading = false, collabError = result.message) }
            }
        }
    }

    fun mutateCollaboration(action: String, id: Long) {
        if (_uiState.value.collabSaving || _uiState.value.collabLoading) return
        _uiState.update { it.copy(collabSaving = true, collabError = null) }
        viewModelScope.launch {
            when (val result = repository.mutateAgencyCollaboration(ir.divarfiling.mobile.core.network.AgencyCollaborationMutation(action, id = id))) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(collabSaving = false) }
                    loadCollaborations()
                }
                is ApiResult.Error -> _uiState.update { it.copy(collabSaving = false, collabError = result.message) }
            }
        }
    }

    private var urgentJob: Job? = null

    fun loadUrgentNeeds(scope: String = _uiState.value.urgentScope, page: Int = 1, offerFor: Long? = null, query: String = "") {
        if (_uiState.value.urgentSaving) return
        urgentJob?.cancel()
        _uiState.update { it.copy(urgentLoading = true, urgentError = null, urgentScope = scope, urgentOfferFor = offerFor) }
        urgentJob = viewModelScope.launch {
            val params = mutableMapOf("scope" to scope, "page" to page.toString(), "q" to query)
            offerFor?.let { params["need_id"] = it.toString() }
            when (val result = repository.getAgencyUrgentNeeds(params)) {
                is ApiResult.Success -> _uiState.update { it.copy(urgentLoading = false, urgentBoard = result.data) }
                is ApiResult.Error -> _uiState.update { it.copy(urgentLoading = false, urgentError = result.message) }
            }
        }
    }

    fun mutateUrgentNeed(request: ir.divarfiling.mobile.core.network.AgencyUrgentMutation, onSuccess: () -> Unit) {
        if (_uiState.value.urgentSaving) return
        urgentJob?.cancel()
        _uiState.update { it.copy(urgentSaving = true, urgentLoading = false, urgentError = null) }
        viewModelScope.launch {
            when (val result = repository.mutateAgencyUrgentNeed(request)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(urgentSaving = false, urgentOfferFor = null) }
                    onSuccess()
                    loadUrgentNeeds()
                }
                is ApiResult.Error -> _uiState.update { it.copy(urgentSaving = false, urgentError = result.message) }
            }
        }
    }

    private var matchesJob: Job? = null
    fun loadTeamMatches(scope: String = _uiState.value.matchScope, minScore: Int = _uiState.value.matchMinScore, page: Int = 1) {
        matchesJob?.cancel()
        _uiState.update { it.copy(matchesLoading = true, matchesError = null, teamMatches = null,
            matchScope = scope, matchMinScore = minScore, matchPage = page) }
        matchesJob = viewModelScope.launch {
            when (val result = repository.getAgencyTeamMatches(mapOf("scope" to scope, "min_score" to minScore.toString(), "page" to page.toString()))) {
                is ApiResult.Success -> _uiState.update { it.copy(matchesLoading = false, teamMatches = result.data, matchPage = result.data.page) }
                is ApiResult.Error -> _uiState.update { it.copy(matchesLoading = false, matchesError = result.message) }
            }
        }
    }

    private var searchJob: Job? = null
    private var refreshJob: Job? = null
    private var loadMoreJob: Job? = null
    private val locationJobs = mutableMapOf<String, Job>()

    init {
        viewModelScope.launch {
            when (val home = repository.getAgencyHome()) {
                is ApiResult.Success -> {
                    val caps = home.data.capabilities
                    _uiState.update {
                        it.copy(
                            showAnalytics = caps.canViewSpaceAnalytics,
                            canModerateSpace = caps.canModerateAgencySpace,
                            kpis = home.data.spaceKpis,
                        )
                    }
                }
                is ApiResult.Error -> Unit
            }
            when (val advisors = repository.getAgencyAdvisors()) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(publisherOptions = advisors.data.advisors.map { a ->
                        ir.divarfiling.mobile.core.network.TeamMemberDto(
                            id = a.id,
                            userId = a.userId,
                            name = a.name,
                            phone = a.phone,
                            role = a.role,
                            roleLabel = a.roleLabel,
                            title = a.title,
                            isActive = a.isActive,
                        )
                    })
                }
                is ApiResult.Error -> Unit
            }
            loadCabinets()
            refresh(true)
        }
    }

    fun loadCabinets() {
        viewModelScope.launch {
            when (val result = repository.getAgencyCabinets()) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(cabinets = result.data.folders, canManageCabinets = result.data.canManage, cabinetError = null)
                }
                is ApiResult.Error -> _uiState.update { it.copy(cabinetError = result.message) }
            }
        }
    }

    fun selectCabinet(id: Long?) {
        val state = _uiState.value
        if (state.bulkSubmitting || state.isSubmitting || (id != null && state.cabinets.none { it.id == id })) return
        searchJob?.cancel()
        _uiState.update {
            it.copy(cabinetId = id, tab = AgencySpaceTab.PROPERTIES, query = "", publicationStatus = "active",
                filters = AgencySpaceFilters(), draftFilters = AgencySpaceFilters(),
                items = emptyList(), page = 1, selectMode = false, selectedIds = emptySet())
        }
        refresh(true)
    }

    fun mutateCabinet(action: String, id: Long?, name: String = "", appearance: ir.divarfiling.mobile.core.network.AgencyCabinetNameRequest = ir.divarfiling.mobile.core.network.AgencyCabinetNameRequest(name), onSaved: () -> Unit = {}) {
        val state = _uiState.value
        if (!state.canManageCabinets || state.bulkSubmitting || state.isSubmitting) return
        val ids = state.selectedIds.toList()
        if (action in setOf("add", "remove") &&
            (ids.isEmpty() || ids.size > 200 || !ids.all { selected ->
                state.items.any { it.id == selected && it.property != null && it.status == "active" }
            })) {
            _uiState.update { it.copy(error = "فقط فایل‌های فعال را انتخاب کنید (حداکثر ۲۰۰ فایل).") }
            return
        }
        _uiState.update { it.copy(bulkSubmitting = true) }
        viewModelScope.launch {
            when (val result = repository.mutateAgencyCabinet(action, id, name, ids, appearance)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(bulkSubmitting = false, selectedIds = emptySet(), selectMode = false,
                            cabinetId = if (action == "delete" && it.cabinetId == id) null else it.cabinetId,
                            successMessage = "تغییرات زونکن ثبت شد")
                    }
                    onSaved()
                    loadCabinets()
                    refresh(true)
                }
                is ApiResult.Error -> _uiState.update { it.copy(bulkSubmitting = false, error = result.message) }
            }
        }
    }

    fun setTab(tab: String) {
        if (_uiState.value.tab == tab || _uiState.value.bulkSubmitting) return
        _uiState.update { it.copy(tab = tab, cabinetId = null, items = emptyList(), page = 1, selectMode = false, selectedIds = emptySet()) }
        refresh(true)
    }

    fun setPublicationStatus(status: String) {
        if (_uiState.value.publicationStatus == status || _uiState.value.bulkSubmitting) return
        _uiState.update { it.copy(publicationStatus = status, cabinetId = null, items = emptyList(), page = 1, selectMode = false, selectedIds = emptySet()) }
        refresh(true)
    }

    fun setQuery(q: String) {
        if (_uiState.value.query == q || _uiState.value.bulkSubmitting || _uiState.value.isSubmitting) return
        searchJob?.cancel()
        refreshJob?.cancel()
        loadMoreJob?.cancel()
        _uiState.update {
            it.copy(
                query = q, items = emptyList(), page = 1, isLoading = true,
                isRefreshing = false, isLoadingMore = false,
                selectMode = false, selectedIds = emptySet(),
            )
        }
        searchJob = viewModelScope.launch {
            delay(350)
            refresh(true)
        }
    }

    fun setQuickDealMode(mode: String) {
        if (_uiState.value.bulkSubmitting || _uiState.value.isSubmitting) return
        searchJob?.cancel()
        refreshJob?.cancel()
        loadMoreJob?.cancel()
        _uiState.update {
            val next = it.filters.copy(dealMode = mode, minPrice = "", maxPrice = "", minDeposit = "", maxDeposit = "", minRent = "", maxRent = "")
            it.copy(tab = AgencySpaceTab.PROPERTIES, filters = next, draftFilters = next,
                items = emptyList(), page = 1, total = 0, isLoading = true,
                isRefreshing = false, isLoadingMore = false,
                selectMode = false, selectedIds = emptySet())
        }
        refresh(true)
    }

    fun setQuickPropertyType(type: String) {
        if (_uiState.value.bulkSubmitting || _uiState.value.isSubmitting) return
        if (type.isNotBlank() && type !in ir.divarfiling.mobile.feature.crm.PropertyConstants.PROPERTY_TYPES) return
        searchJob?.cancel()
        refreshJob?.cancel()
        loadMoreJob?.cancel()
        _uiState.update {
            val next = it.filters.copy(propertyType = type)
            it.copy(tab = AgencySpaceTab.PROPERTIES, filters = next, draftFilters = next,
                items = emptyList(), page = 1, total = 0, numPages = 1, isLoading = true,
                isRefreshing = false, isLoadingMore = false,
                selectMode = false, selectedIds = emptySet())
        }
        refresh(true)
    }

    fun setQuickOrdering(ordering: String) {
        if (ordering !in setOf("newest", "oldest", "most_copied") ||
            _uiState.value.filters.ordering == ordering || _uiState.value.bulkSubmitting
        ) return
        searchJob?.cancel()
        _uiState.update {
            val next = it.filters.copy(ordering = ordering)
            it.copy(
                filters = next, draftFilters = next, items = emptyList(),
                page = 1, isLoading = true,
                selectMode = false, selectedIds = emptySet(),
            )
        }
        refresh(true)
    }

    fun clearSearchAndFilters() = resetFilters(resetStatus = false)

    /** One atomic reset for an empty filtered result; avoids two overlapping requests. */
    fun resetAllFilters() = resetFilters(resetStatus = true)

    private fun resetFilters(resetStatus: Boolean) {
        if (_uiState.value.bulkSubmitting || _uiState.value.isSubmitting) return
        searchJob?.cancel()
        refreshJob?.cancel()
        loadMoreJob?.cancel()
        _uiState.update {
            it.copy(
                query = "",
                filters = AgencySpaceFilters(),
                draftFilters = AgencySpaceFilters(),
                publicationStatus = if (resetStatus) "active" else it.publicationStatus,
                items = emptyList(), page = 1, isLoading = true, isRefreshing = false,
                isLoadingMore = false, selectMode = false, selectedIds = emptySet(),
            )
        }
        refresh(true)
    }

    fun searchLocation(level: String, q: String) {
        val state = _uiState.value
        val f = state.draftFilters
        if (level !in setOf("city", "district", "street")) return
        if (level != "city" && f.city.isBlank()) return
        locationJobs[level]?.cancel()
        val params = buildMap {
            put("level", level)
            put("q", q.trim())
            if (level != "city") put("city", f.city.trim())
            if (level == "street") put("district", f.district.trim())
            state.cabinetId?.let { put("folder", it.toString()) }
        }
        _uiState.update { it.copy(locationLoading = it.locationLoading + level, locationError = null) }
        locationJobs[level] = viewModelScope.launch {
            when (val result = repository.getAgencyLocationOptions(params)) {
                is ApiResult.Success -> _uiState.update {
                    if (it.cabinetId != state.cabinetId ||
                        (level != "city" && it.draftFilters.city != f.city) ||
                        (level == "street" && it.draftFilters.district != f.district)) it
                    else it.copy(locationOptions = it.locationOptions + (level to result.data.options),
                        locationLoading = it.locationLoading - level)
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(locationLoading = it.locationLoading - level, locationError = result.message)
                }
            }
        }
    }

    fun openFilters() {
        _uiState.update { it.copy(showFilterSheet = true, draftFilters = it.filters, locationOptions = emptyMap(), locationLoading = emptySet(), locationError = null) }
    }

    fun dismissFilters() {
        _uiState.update { it.copy(showFilterSheet = false) }
    }

    fun updateDraftFilters(transform: (AgencySpaceFilters) -> AgencySpaceFilters) {
        val old = _uiState.value.draftFilters
        val next = transform(old)
        val invalid = if (old.city != next.city) setOf("district", "street")
            else if (old.district != next.district) setOf("street") else emptySet()
        invalid.forEach { locationJobs.remove(it)?.cancel() }
        _uiState.update { it.copy(draftFilters = next, locationOptions = it.locationOptions - invalid,
            locationLoading = it.locationLoading - invalid) }
    }

    fun applyFilters() {
        searchJob?.cancel()
        refreshJob?.cancel()
        loadMoreJob?.cancel()
        _uiState.update {
            it.copy(
                filters = it.draftFilters,
                showFilterSheet = false,
                items = emptyList(),
                page = 1,
                total = 0, numPages = 1, isLoading = true,
                isRefreshing = false, isLoadingMore = false,
                selectMode = false,
                selectedIds = emptySet(),
            )
        }
        refresh(true)
    }

    fun clearFilters() {
        _uiState.update {
            it.copy(
                filters = AgencySpaceFilters(),
                draftFilters = AgencySpaceFilters(),
                items = emptyList(),
                page = 1,
                selectMode = false,
                selectedIds = emptySet(),
            )
        }
        refresh(true)
    }

    private fun queryParamsFor(state: AgencySpaceListUiState, page: Int): Map<String, String> =
        buildMap {
            put("tab", state.tab)
            state.cabinetId?.let { put("cabinet_id", it.toString()) }
            if (state.query.isNotBlank()) put("q", state.query.trim())
            put("page", page.coerceAtLeast(1).toString())
            if (state.canModerateSpace && state.publicationStatus != "active") {
                put("publication_status", state.publicationStatus)
            }
            state.filters.appendQueryParams(state.tab, this)
        }

    fun refresh(initial: Boolean = false) {
        if (_uiState.value.bulkSubmitting || _uiState.value.isSubmitting) return
        refreshJob?.cancel()
        loadMoreJob?.cancel()
        val requested = _uiState.value
        // Refresh always restarts at page one; loadMore handles later pages.
        val page = 1
        val params = queryParamsFor(requested, page)
        refreshJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    page = page,
                    isLoading = initial && it.items.isEmpty(),
                    isRefreshing = !initial || it.items.isNotEmpty(),
                    isLoadingMore = false,
                    error = null,
                )
            }
            when (val result = params["cabinet_id"]?.toLongOrNull()?.let { repository.getAgencyCabinetItems(it, params - "cabinet_id") } ?: repository.getAgencySpaceItems(params)) {
                is ApiResult.Success -> _uiState.update {
                    if (queryParamsFor(it, page) != params) it
                    else {
                        val allowed = result.data.items.filter { item -> item.canModerate }.map { item -> item.id }.toSet()
                        it.copy(
                            items = result.data.items,
                            selectedIds = it.selectedIds.intersect(allowed),
                            total = result.data.total,
                            page = result.data.page,
                            numPages = result.data.numPages,
                            isLoading = false,
                            isRefreshing = false,
                            isLoadingMore = false,
                        )
                    }
                }
                is ApiResult.Error -> _uiState.update {
                    if (queryParamsFor(it, page) != params) it
                    else it.copy(isLoading = false, isRefreshing = false, isLoadingMore = false, error = result.message)
                }
            }
        }
    }

    fun loadMore() {
        val state = _uiState.value
        if (state.isLoading || state.isRefreshing || state.isLoadingMore ||
            state.bulkSubmitting || state.page >= state.numPages
        ) return
        val nextPage = state.page + 1
        val params = queryParamsFor(state, nextPage)
        _uiState.update { it.copy(isLoadingMore = true, error = null) }
        loadMoreJob = viewModelScope.launch {
            when (val result = params["cabinet_id"]?.toLongOrNull()?.let { repository.getAgencyCabinetItems(it, params - "cabinet_id") } ?: repository.getAgencySpaceItems(params)) {
                is ApiResult.Success -> _uiState.update {
                    if (queryParamsFor(it, nextPage) != params || it.page + 1 != nextPage) it
                    else it.copy(
                        items = (it.items + result.data.items).distinctBy { item -> item.id },
                        total = result.data.total,
                        page = result.data.page,
                        numPages = result.data.numPages,
                        isLoadingMore = false,
                    )
                }
                is ApiResult.Error -> _uiState.update {
                    if (queryParamsFor(it, nextPage) != params) it
                    else it.copy(isLoadingMore = false, error = result.message)
                }
            }
        }
    }

    fun copyItem(itemId: Long, onCopied: (kind: String, targetId: Long) -> Unit) {
        val state = _uiState.value
        if (state.isSubmitting || state.bulkSubmitting ||
            state.items.none { it.id == itemId && it.canCopy && !it.alreadyCopied }
        ) return
        _uiState.update { it.copy(isSubmitting = true) }
        viewModelScope.launch {
            when (val result = repository.copyAgencySpaceItem(itemId)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(isSubmitting = false, successMessage = "با موفقیت در CRM شما ثبت شد")
                    }
                    onCopied(result.data.kind, result.data.targetId)
                    refresh()
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isSubmitting = false, error = result.message)
                }
            }
        }
    }

    fun toggleSelectMode() = _uiState.update {
        if (!it.canModerateSpace || it.bulkSubmitting || it.isSubmitting) it
        else it.copy(selectMode = !it.selectMode, selectedIds = emptySet(), pendingBulkAction = null)
    }

    fun toggleSelected(itemId: Long) = _uiState.update { state ->
        if (!state.canModerateSpace || !state.selectMode || state.bulkSubmitting ||
            state.items.none { it.id == itemId && canSelectAgencySpaceForModeration(it) }
        ) state
        else {
            val next = if (itemId in state.selectedIds) state.selectedIds - itemId else state.selectedIds + itemId
            state.copy(selectedIds = next)
        }
    }

    fun requestBulkAction(action: String) = _uiState.update {
        if (!it.canModerateSpace || !it.selectMode || it.selectedIds.isEmpty() ||
            it.bulkSubmitting || action !in setOf("hide", "restore")
        ) it else it.copy(pendingBulkAction = action)
    }

    fun dismissBulkConfirm() = _uiState.update {
        if (it.bulkSubmitting) it else it.copy(pendingBulkAction = null)
    }

    fun confirmBulkModerate() {
        val state = _uiState.value
        val action = state.pendingBulkAction ?: return
        if (!state.canModerateSpace || state.bulkSubmitting || state.isSubmitting ||
            action !in setOf("hide", "restore") || state.selectedIds.isEmpty()
        ) return
        val allowed = state.items.filter {
            canApplyAgencySpaceModeration(it, action)
        }.map { it.id }.toSet()
        if (!allowed.containsAll(state.selectedIds)) {
            _uiState.update { it.copy(error = "بعضی موارد دیگر قابل مدیریت نیستند. فهرست را تازه‌سازی کنید.") }
            return
        }
        val ids = state.selectedIds.toList()
        _uiState.update { it.copy(bulkSubmitting = true) }
        viewModelScope.launch {
            when (val result = repository.bulkModerateAgencySpace(action, ids)) {
                is ApiResult.Success -> {
                    val msg = "${result.data.succeeded} موفق · ${result.data.failed} ناموفق"
                    _uiState.update {
                        it.copy(
                            bulkSubmitting = false,
                            pendingBulkAction = null,
                            selectMode = false,
                            selectedIds = emptySet(),
                            successMessage = msg,
                        )
                    }
                    refresh(true)
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(bulkSubmitting = false, error = result.message)
                }
            }
        }
    }

    fun clearMessage() = _uiState.update { it.copy(error = null, successMessage = null) }


}

data class AgencySpaceHubUiState(
    val home: AgencyHomeDto? = null,
    val analytics: ir.divarfiling.mobile.core.network.AgencySpaceAnalyticsDto? = null,
    val analyticsError: String? = null,
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class AgencySpaceHubViewModel @Inject constructor(
    private val repository: TeamRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(AgencySpaceHubUiState())
    val uiState: StateFlow<AgencySpaceHubUiState> = _uiState.asStateFlow()
    private var refreshJob: Job? = null

    init { refresh(initial = true) }

    fun refresh(initial: Boolean = false) {
        refreshJob?.cancel()
        refreshJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = initial && it.home == null,
                    isRefreshing = !initial || it.home != null,
                    error = null,
                    analyticsError = null,
                )
            }
            when (val result = repository.getAgencyHome()) {
                is ApiResult.Success -> {
                    val home = result.data
                    _uiState.update {
                        it.copy(
                            home = home,
                            analytics = if (home.capabilities.canViewSpaceAnalytics) it.analytics else null,
                            isLoading = false,
                            isRefreshing = home.capabilities.canViewSpaceAnalytics,
                        )
                    }
                    if (home.capabilities.canViewSpaceAnalytics) {
                        when (val analytics = repository.getAgencySpaceAnalytics()) {
                            is ApiResult.Success -> _uiState.update {
                                it.copy(
                                    analytics = analytics.data.analytics,
                                    analyticsError = null,
                                    isRefreshing = false,
                                )
                            }
                            is ApiResult.Error -> _uiState.update {
                                it.copy(analyticsError = analytics.message, isRefreshing = false)
                            }
                        }
                    }
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoading = false, isRefreshing = false, error = result.message)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgencySpaceHubScreen(
    onBack: () -> Unit,
    onOpenBrowse: (tab: String) -> Unit,
    viewModel: AgencySpaceHubViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val pad = teamHorizontalPadding()
    val home = state.home
    val caps = home?.capabilities
    val canAccess = caps?.canAccessAgencySpace == true
    val agencyName = home?.agency?.name?.ifBlank { "فضای آژانس" } ?: "فضای آژانس"
    val roleLabel = home?.membership?.roleLabel?.ifBlank {
        home.membership?.title.orEmpty()
    }.orEmpty()
    val subtitle = when {
        roleLabel.isNotBlank() -> roleLabel
        canAccess -> "اشتراک فایل و مخاطب با تیم"
        caps?.agencySpaceEnabled == true -> "برای دسترسی، عضویت و اشتراک آژانس لازم است"
        else -> "قابلیت فضای آژانس در آژانس شما فعال نیست"
    }
    val kpis = home?.spaceKpis

    LifecycleResumeEffect(Unit) {
        viewModel.refresh()
        onPauseOrDispose { }
    }

    Scaffold(contentWindowInsets = WindowInsets(0, 0, 0, 0), containerColor = DfScreenContainerColor) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding).consumeWindowInsets(padding),
        ) {
            DfPullRefresh(
                isRefreshing = state.isRefreshing,
                onRefresh = { viewModel.refresh(initial = false) },
                modifier = Modifier.fillMaxSize(),
            ) {
                LazyColumn(
                    contentPadding = teamListContentPadding(),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                ) {
                    item {
                        AgencyDashboardHeader(
                            title = agencyName,
                            roleLabel = roleLabel.ifBlank { subtitle },
                            logoUrl = home?.agency?.logoUrl?.takeIf { it.isNotBlank() },
                            statusChips = buildList {
                                if (canAccess) add("دسترسی فعال")
                                if (caps?.canPublishAgencySpace == true) add("انتشار")
                            },
                            onBack = onBack,
                        )
                    }
                    state.error?.let { err ->
                        if (!state.isLoading && home == null) {
                            item {
                                DfErrorBanner(message = err, modifier = Modifier.padding(horizontal = pad))
                            }
                        }
                    }
                    when {
                        state.isLoading -> item {
                            DfCardListSkeleton(modifier = Modifier.padding(horizontal = pad))
                        }
                        !canAccess -> item {
                            DfEmptyState(
                                title = "دسترسی به فضای آژانس",
                                subtitle = subtitle,
                                variant = DfEmptyVariant.Empty,
                                modifier = Modifier.padding(horizontal = pad),
                            )
                        }
                        else -> {
                            if (kpis != null) {
                                item(key = "space-management-metrics") {
                                    if (caps?.canViewSpaceAnalytics == true) {
                                        AgencySpaceAnalyticsPanel(
                                            kpis = kpis,
                                            onOpenBrowse = onOpenBrowse,
                                            modifier = Modifier.padding(horizontal = pad),
                                        )
                                    } else {
                                        TeamMetricsRow(
                                            metrics = listOf(
                                                TeamMetric(
                                                    "فایل‌های فعال",
                                                    DateUtils.toPersianDigits(kpis.activeProperties.toString()),
                                                    DfThemeColors.info(),
                                                    DfIcons.Building,
                                                    onClick = { onOpenBrowse(AgencySpaceTab.PROPERTIES) },
                                                ),
                                                TeamMetric(
                                                    "مخاطبین فعال",
                                                    DateUtils.toPersianDigits(kpis.activeContacts.toString()),
                                                    DfThemeColors.success(),
                                                    DfIcons.Users,
                                                    onClick = { onOpenBrowse(AgencySpaceTab.CONTACTS) },
                                                ),
                                            ),
                                            modifier = Modifier.padding(horizontal = pad),
                                        )
                                    }
                                }
                            }
                            if (caps?.canViewSpaceAnalytics == true) {
                                state.analytics?.let { analytics ->
                                    item(key = "space-last-seven-days") {
                                        AgencySpaceWeeklyAnalytics(
                                            analytics = analytics,
                                            modifier = Modifier.padding(horizontal = pad),
                                        )
                                    }
                                }
                                state.analyticsError?.takeIf { it.isNotBlank() }?.let { error ->
                                    item(key = "space-analytics-error") {
                                        DfErrorBanner(
                                            message = "آمار تحلیلی قابل دریافت نبود: $error",
                                            modifier = Modifier.padding(horizontal = pad),
                                        )
                                    }
                                }
                            }
                            item {
                                AgencySpaceAccessStrip(
                                    canPublish = caps?.canPublishAgencySpace == true,
                                    canModerate = caps?.canModerateAgencySpace == true,
                                    modifier = Modifier.padding(horizontal = pad),
                                )
                            }
                            item {
                                TeamSectionLabel(
                                    title = "مرور سریع",
                                    subtitle = "فیلترهای پرکاربرد",
                                    modifier = Modifier.padding(horizontal = pad),
                                )
                            }
                            item {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = pad),
                                    verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                                ) {
                                    TeamDestinationCompact(
                                        title = "همه انتشارها",
                                        subtitle = "فایل و مخاطب در یک فهرست",
                                        icon = DfIcons.Layers,
                                        onClick = { onOpenBrowse(AgencySpaceTab.ALL) },
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                                    ) {
                                        TeamDestinationCompact(
                                            title = "فایل‌ها",
                                            subtitle = kpis?.let {
                                                "${DateUtils.toPersianDigits(it.activeProperties.toString())} فعال"
                                            } ?: "فایل‌های اشتراکی",
                                            icon = DfIcons.Building,
                                            onClick = { onOpenBrowse(AgencySpaceTab.PROPERTIES) },
                                            modifier = Modifier.weight(1f),
                                        )
                                        TeamDestinationCompact(
                                            title = "مخاطبین",
                                            subtitle = kpis?.let {
                                                "${DateUtils.toPersianDigits(it.activeContacts.toString())} فعال"
                                            } ?: "مخاطبین اشتراکی",
                                            icon = DfIcons.Users,
                                            onClick = { onOpenBrowse(AgencySpaceTab.CONTACTS) },
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                                    ) {
                                        TeamDestinationCompact(
                                            title = "منتشرشده من",
                                            subtitle = "انتشارهای شما",
                                            icon = DfIcons.Upload,
                                            onClick = { onOpenBrowse(AgencySpaceTab.PUBLISHED_BY_ME) },
                                            modifier = Modifier.weight(1f),
                                        )
                                        TeamDestinationCompact(
                                            title = "ذخیره‌های من",
                                            subtitle = "کپی‌های CRM",
                                            icon = DfIcons.Sparkles,
                                            onClick = { onOpenBrowse(AgencySpaceTab.SAVED_BY_ME) },
                                            modifier = Modifier.weight(1f),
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
}

@Composable
private fun AgencySpaceAccessStrip(
    canPublish: Boolean,
    canModerate: Boolean,
    modifier: Modifier = Modifier,
) {
    val parts = buildList {
        add("دسترسی فعال")
        if (canPublish) add("امکان انتشار")
        if (canModerate) add("مدیریت فضا")
    }
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        parts.forEach { label ->
            DfBadge(
                text = label,
                color = DfThemeColors.primaryContainer(),
                textColor = DfThemeColors.primary(),
            )
        }
    }
}

data class AgencySpaceDetailUiState(
    val item: AgencySpaceItemDto? = null,
    val activity: ir.divarfiling.mobile.core.network.AgencyPropertyActivityPayload? = null,
    val activityLoading: Boolean = false,
    val activitySaving: Boolean = false,
    val activityError: String? = null,
    val activityKind: String = "",
    val isLoading: Boolean = true,
    val isSubmitting: Boolean = false,
    val showEditSheet: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null,
)

@HiltViewModel
class AgencySpaceDetailViewModel @Inject constructor(
    private val repository: TeamRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(AgencySpaceDetailUiState())
    val uiState: StateFlow<AgencySpaceDetailUiState> = _uiState.asStateFlow()
    private var itemId: Long = 0
    private var detailJob: Job? = null
    private var activityJob: Job? = null

    fun confirmAvailability(status: String, reviewDays: Int, note: String, onSaved: () -> Unit) {
        val state = _uiState.value
        val current = state.item ?: return
        if (itemId != current.id || state.isSubmitting || current.availability?.canConfirm != true) return
        val targetId = current.id
        _uiState.update { it.copy(isSubmitting = true, error = null) }
        viewModelScope.launch {
            val request = ir.divarfiling.mobile.core.network.AgencyPropertyAvailabilityRequest(status, reviewDays, note)
            when (val result = repository.confirmAgencyPropertyAvailability(targetId, request)) {
                is ApiResult.Success -> {
                    if (itemId != targetId) return@launch
                    _uiState.update { it.copy(item = it.item?.copy(availability = result.data.availability), isSubmitting = false, successMessage = "موجودی فایل ثبت شد") }
                    onSaved()
                    load()
                    loadActivity("", 1)
                }
                is ApiResult.Error -> _uiState.update {
                    if (itemId != targetId) it else it.copy(isSubmitting = false, error = result.message)
                }
            }
        }
    }

    fun loadActivity(kind: String = _uiState.value.activityKind, page: Int = 1) {
        val current = _uiState.value.item ?: return
        if (itemId != current.id || current.property == null || current.visibility != "agency_public" || _uiState.value.activitySaving) return
        activityJob?.cancel()
        val targetId = current.id
        _uiState.update { it.copy(activityLoading = true, activityError = null, activityKind = kind) }
        activityJob = viewModelScope.launch {
            when (val result = repository.getAgencyPropertyActivity(targetId, mapOf("kind" to kind, "page" to page.toString()))) {
                is ApiResult.Success -> _uiState.update {
                    if (itemId != targetId) it else it.copy(activityLoading = false, activity = result.data)
                }
                is ApiResult.Error -> _uiState.update {
                    if (itemId != targetId) it else it.copy(activityLoading = false, activityError = result.message, activity = null)
                }
            }
        }
    }

    fun addActivity(kind: String, description: String, onSaved: () -> Unit) {
        val state = _uiState.value
        val current = state.item ?: return
        if (itemId != current.id || state.activitySaving || state.activityLoading || state.activity?.canRecord != true) return
        val targetId = current.id
        _uiState.update { it.copy(activitySaving = true, activityError = null) }
        viewModelScope.launch {
            val request = ir.divarfiling.mobile.core.network.AgencyPropertyActivityRequest(kind, description)
            when (val result = repository.addAgencyPropertyActivity(targetId, request)) {
                is ApiResult.Success -> {
                    if (itemId != targetId) return@launch
                    _uiState.update { it.copy(activitySaving = false, successMessage = "فعالیت ثبت شد") }
                    onSaved()
                    loadActivity("", 1)
                }
                is ApiResult.Error -> _uiState.update {
                    if (itemId != targetId) it else it.copy(activitySaving = false, activityError = result.message)
                }
            }
        }
    }

    fun bind(itemId: Long) {
        if (itemId <= 0L) return
        if (this.itemId == itemId && _uiState.value.item != null) return
        if (this.itemId != itemId) {
            detailJob?.cancel()
            activityJob?.cancel()
            // Never show the previous shared contact/property while navigating to a new one.
            _uiState.value = AgencySpaceDetailUiState()
        }
        this.itemId = itemId
        load()
    }

    fun load() {
        if (itemId <= 0L || _uiState.value.isSubmitting) return
        detailJob?.cancel()
        val requestedId = itemId
        detailJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = it.item == null, error = null) }
            when (val result = repository.getAgencySpaceItem(requestedId)) {
                is ApiResult.Success -> _uiState.update {
                    if (itemId != requestedId) it
                    else it.copy(item = result.data.item, isLoading = false)
                }
                is ApiResult.Error -> _uiState.update {
                    if (itemId != requestedId) it
                    else it.copy(isLoading = false, error = result.message)
                }
            }
        }
    }

    fun requestCollaboration(message: String, onSuccess: () -> Unit) {
        val state = _uiState.value
        val current = state.item ?: return
        if (itemId != current.id || state.isSubmitting || !current.canRequestCollaboration) return
        val targetId = current.id
        _uiState.update { it.copy(isSubmitting = true, error = null) }
        viewModelScope.launch {
            val request = ir.divarfiling.mobile.core.network.AgencyCollaborationMutation("create", itemId = targetId, message = message)
            when (val result = repository.mutateAgencyCollaboration(request)) {
                is ApiResult.Success -> {
                    if (itemId != targetId) return@launch
                    _uiState.update { it.copy(isSubmitting = false, successMessage = "درخواست همکاری ارسال شد") }
                    onSuccess()
                    load()
                }
                is ApiResult.Error -> _uiState.update {
                    if (itemId != targetId) it else it.copy(isSubmitting = false, error = result.message)
                }
            }
        }
    }

    fun copy(onCopied: (kind: String, targetId: Long) -> Unit) {
        val state = _uiState.value
        val current = state.item ?: return
        if (itemId != current.id || state.isSubmitting || !current.canCopy || current.alreadyCopied) return
        val targetId = current.id
        _uiState.update { it.copy(isSubmitting = true) }
        viewModelScope.launch {
            when (val result = repository.copyAgencySpaceItem(targetId)) {
                is ApiResult.Success -> {
                    if (itemId != targetId) return@launch
                    _uiState.update { it.copy(isSubmitting = false, successMessage = "کپی شد") }
                    onCopied(result.data.kind, result.data.targetId)
                    load()
                }
                is ApiResult.Error -> _uiState.update {
                    if (itemId != targetId) it else
                    it.copy(isSubmitting = false, error = result.message)
                }
            }
        }
    }

    fun unpublish() {
        val state = _uiState.value
        val current = state.item ?: return
        if (itemId != current.id || state.isSubmitting || !current.canUnpublish) return
        val targetId = current.id
        _uiState.update { it.copy(isSubmitting = true) }
        viewModelScope.launch {
            when (val result = repository.unpublishAgencySpaceItem(targetId)) {
                is ApiResult.Success -> {
                    if (itemId != targetId) return@launch
                    _uiState.update { it.copy(isSubmitting = false, successMessage = "انتشار لغو شد") }
                    load()
                }
                is ApiResult.Error -> _uiState.update {
                    if (itemId != targetId) it else
                    it.copy(isSubmitting = false, error = result.message)
                }
            }
        }
    }

    fun moderate(action: String, reason: String = "") {
        val state = _uiState.value
        val current = state.item ?: return
        if (itemId != current.id || state.isSubmitting ||
            !canApplyAgencySpaceModeration(current, action)
        ) return
        val targetId = current.id
        _uiState.update { it.copy(isSubmitting = true) }
        viewModelScope.launch {
            when (val result = repository.moderateAgencySpaceItem(targetId, action, reason)) {
                is ApiResult.Success -> {
                    if (itemId != targetId) return@launch
                    _uiState.update {
                        it.copy(isSubmitting = false, successMessage = if (action == "hide") "مورد مخفی شد" else "بازگردانی شد")
                    }
                    load()
                }
                is ApiResult.Error -> _uiState.update {
                    if (itemId != targetId) it else
                    it.copy(isSubmitting = false, error = result.message)
                }
            }
        }
    }

    fun openEditSheet() = _uiState.update {
        if (it.isSubmitting || it.item?.canEdit != true) it else it.copy(showEditSheet = true)
    }

    fun dismissEditSheet() = _uiState.update {
        if (it.isSubmitting) it else it.copy(showEditSheet = false)
    }

    fun saveAccessEdit(
        visibility: String,
        contactShareLevel: String,
        memberIds: List<Long>,
        note: String,
    ) {
        val state = _uiState.value
        val current = state.item ?: return
        if (itemId != current.id || state.isSubmitting || !current.canEdit) return
        val targetId = current.id
        _uiState.update { it.copy(isSubmitting = true, error = null) }
        viewModelScope.launch {
            val isCustomer = current.customer != null
            val request = AgencySpaceUpdateRequest(
                visibility = visibility,
                contactShareLevel = contactShareLevel.takeIf { isCustomer },
                memberIds = memberIds.takeIf { visibility == "selected_members" },
                note = note,
            )
            when (val result = repository.updateAgencySpaceItem(targetId, request)) {
                is ApiResult.Success -> _uiState.update {
                    if (itemId != targetId) it else
                    it.copy(
                        item = result.data.item,
                        isSubmitting = false,
                        showEditSheet = false,
                        successMessage = "تغییرات ذخیره شد",
                    )
                }
                is ApiResult.Error -> _uiState.update {
                    if (itemId != targetId) it else
                    it.copy(isSubmitting = false, error = result.message)
                }
            }
        }
    }

    fun clearMessage() = _uiState.update { it.copy(error = null, successMessage = null) }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgencySpaceListScreen(
    onBack: () -> Unit,
    onOpenItem: (Long) -> Unit,
    onOpenCopiedTarget: (kind: String, targetId: Long) -> Unit,
    viewModel: AgencySpaceListViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val pad = teamHorizontalPadding()
    var compactView by rememberSaveable { mutableStateOf(true) }
    var showKpis by rememberSaveable { mutableStateOf(false) }
    var showTools by rememberSaveable { mutableStateOf(false) }
    var showCollaborations by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(showCollaborations) { if (showCollaborations) viewModel.loadCollaborations() }
    var showUrgentNeeds by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(showUrgentNeeds) { if (showUrgentNeeds) viewModel.loadUrgentNeeds() }
    var showSharedMap by rememberSaveable { mutableStateOf(false) }
    var showSmartAlerts by rememberSaveable { mutableStateOf(false) }
    var showTeamMatches by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(showTeamMatches) {
        if (showTeamMatches) viewModel.loadTeamMatches(page = state.matchPage)
    }
    var cabinetDialog by remember { mutableStateOf<String?>(null) }
    var cabinetName by remember { mutableStateOf("") }
    var cabinetDescription by remember { mutableStateOf("") }
    var cabinetColor by remember { mutableStateOf("#6366f1") }
    var cabinetIcon by remember { mutableStateOf("fa-folder") }
    var cabinetPinned by remember { mutableStateOf(false) }

    LaunchedEffect(state.successMessage, state.error) {
        state.successMessage?.let { snackbar.showDfMessage(it); viewModel.clearMessage() }
        state.error?.let { snackbar.showDfMessage(it); viewModel.clearMessage() }
    }

    LifecycleResumeEffect(Unit) {
        viewModel.refresh()
        onPauseOrDispose { }
    }

    // The header owns the status-bar inset; the sticky bar owns the navigation inset.
    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = DfScreenContainerColor,
        snackbarHost = { TeamAgencySnackbarHost(snackbar) },
        bottomBar = {
            if (state.selectMode && state.selectedIds.isNotEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth().navigationBarsPadding(),
                    color = DfThemeColors.surface(),
                    shadowElevation = 0.dp,
                    border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(
                            horizontal = AppSpacing.md, vertical = AppSpacing.sm,
                        ),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                    ) {
                        Text(
                            "${DateUtils.toPersianDigits(state.selectedIds.size.toString())} انتشار انتخاب‌شده",
                            style = AppTypography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = DfThemeColors.textPrimary(),
                        )
                        if (state.canManageCabinets && state.selectedIds.all { id ->
                                state.items.any { it.id == id && it.property != null && it.status == "active" }
                            }) {
                            Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                                DfSecondaryButton(text = "افزودن به زونکن", enabled = !state.bulkSubmitting && state.cabinets.isNotEmpty(),
                                    onClick = { cabinetDialog = "add" }, modifier = Modifier.weight(1f))
                                if (state.cabinetId != null) DfSecondaryButton(text = "خارج کردن از زونکن",
                                    enabled = !state.bulkSubmitting, onClick = { viewModel.mutateCabinet("remove", state.cabinetId) },
                                    modifier = Modifier.weight(1f))
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                            DfSecondaryButton(
                                text = "مخفی‌سازی",
                                onClick = { viewModel.requestBulkAction("hide") },
                                enabled = !state.bulkSubmitting,
                                modifier = Modifier.weight(1f),
                            )
                            DfSecondaryButton(
                                text = "بازگردانی",
                                onClick = { viewModel.requestBulkAction("restore") },
                                enabled = !state.bulkSubmitting,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        },
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Keep back navigation and the status-bar inset stable during long scrolls.
                TeamAgencyScreenHeader(
                    title = "فضای آژانس",
                    subtitle = "فایل‌ها و مخاطبین مشترک تیم",
                    icon = DfIcons.Layers,
                    accent = AgencyHeaderAccent.Management,
                    dense = true,
                    onBack = onBack,
                )
                DfPullRefresh(
                    isRefreshing = state.isRefreshing,
                    onRefresh = { viewModel.refresh(initial = true) },
                    modifier = Modifier.weight(1f),
                ) {
                    LazyColumn(
                        contentPadding = teamListContentPadding(),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                    ) {
                item(key = "space-tabs") {
                    AgencySpaceTabRow(
                        selectedTab = state.tab,
                        onTabSelected = viewModel::setTab,
                        modifier = Modifier.padding(horizontal = pad),
                    )
                }
                item(key = "space-search-toolbar") {
                    AgencySpaceSearchToolbar(
                        query = state.query,
                        ordering = state.filters.ordering,
                        filterCount = state.filters.activeCount(),
                        tab = state.tab,
                        onQueryChange = viewModel::setQuery,
                        onOrderingChange = viewModel::setQuickOrdering,
                        onOpenFilters = viewModel::openFilters,
                        onReset = viewModel::clearSearchAndFilters,
                        modifier = Modifier.padding(horizontal = pad),
                    )
                }
                item(key = "agency-tools-toggle") {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = pad),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("ابزارهای همکاری تیم", style = AppTypography.labelLarge,
                            color = DfThemeColors.textPrimary(), modifier = Modifier.weight(1f))
                        DfSoftChip(text = if (showTools) "بستن ابزارها" else "نمایش ابزارها",
                            selected = showTools, onClick = { showTools = !showTools })
                    }
                }
                if (showTools) {
                item(key = "agency-team-tools") {
                    AgencyTeamToolsRail(
                        onMatches = { showTeamMatches = true },
                        onUrgent = { showUrgentNeeds = true },
                        onCollaboration = { showCollaborations = true },
                        onMap = { showSharedMap = true },
                        onAlerts = { showSmartAlerts = true },
                        modifier = Modifier.padding(horizontal = pad),
                    )
                }
                }
                if (state.tab == AgencySpaceTab.PROPERTIES || state.tab == AgencySpaceTab.ALL) {
                    item(key = "space-deal-quick-categories") {
                        Column(Modifier.fillMaxWidth().padding(horizontal = pad),
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                            Text("نوع معامله", style = AppTypography.labelSmall,
                                color = DfThemeColors.textSecondary())
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                                items(listOf("") + ir.divarfiling.mobile.feature.crm.PropertyConstants.DEAL_MODES,
                                    key = { it }) { mode ->
                                    DfSoftChip(
                                        text = mode.ifBlank { "همه معاملات" },
                                        selected = state.tab == AgencySpaceTab.PROPERTIES && state.filters.dealMode == mode,
                                        onClick = { viewModel.setQuickDealMode(mode) },
                                    )
                                }
                            }
                        }
                    }
                }
                if (state.tab == AgencySpaceTab.PROPERTIES || state.tab == AgencySpaceTab.ALL) {
                    item(key = "space-property-quick-categories") {
                        Column(Modifier.fillMaxWidth().padding(horizontal = pad),
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                            Text("نوع ملک", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                                items(listOf("") + ir.divarfiling.mobile.feature.crm.PropertyConstants.PROPERTY_TYPES,
                                    key = { it }) { type ->
                                    DfSoftChip(
                                        text = type.ifBlank { "همه املاک" },
                                        selected = state.tab == AgencySpaceTab.PROPERTIES && state.filters.propertyType == type,
                                        onClick = { viewModel.setQuickPropertyType(type) },
                                    )
                                }
                            }
                        }
                    }
                }
                if (state.tab == AgencySpaceTab.PROPERTIES || state.tab == AgencySpaceTab.ALL) {
                    item(key = "agency-cabinets") {
                        AgencyCabinetRail(
                            state = state,
                            onSelect = viewModel::selectCabinet,
                            onCreate = { cabinetName = ""; cabinetDescription = ""; cabinetColor = "#6366f1"; cabinetIcon = "fa-folder"; cabinetPinned = false; cabinetDialog = "create" },
                            onRename = {
                                val folder = state.cabinets.find { it.id == state.cabinetId }
                                cabinetName = folder?.name.orEmpty()
                                cabinetDescription = folder?.description.orEmpty()
                                cabinetColor = folder?.color ?: "#6366f1"
                                cabinetIcon = folder?.icon ?: "fa-folder"
                                cabinetPinned = folder?.isPinned ?: false
                                cabinetDialog = "rename"
                            },
                            onDelete = { cabinetDialog = "delete" },
                            modifier = Modifier.padding(horizontal = pad),
                        )
                    }
                }
                if (state.canModerateSpace) {
                    item(key = "space-moderation-controls") {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = pad),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                        ) {
                            LazyRow(
                                modifier = Modifier.weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                            ) {
                                items(
                                    listOf(
                                        "active" to "فعال",
                                        "archived" to "مخفی/بایگانی",
                                        "all" to "همه",
                                    ),
                                ) { (key, label) ->
                                    DfSoftChip(
                                        text = label,
                                        selected = state.publicationStatus == key,
                                        onClick = { viewModel.setPublicationStatus(key) },
                                    )
                                }
                            }
                            if (!state.isSubmitting && !state.bulkSubmitting) {
                                DfSoftChip(
                                    text = if (state.selectMode) "پایان انتخاب" else "انتخاب گروهی",
                                    selected = state.selectMode,
                                    onClick = viewModel::toggleSelectMode,
                                )
                            }
                        }
                    }
                }
                if (state.showAnalytics && state.kpis != null) {
                    item(key = "space-kpi-toggle") {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = pad),
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                "نمای کلی فضای اشتراکی",
                                style = AppTypography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = DfThemeColors.textSecondary(),
                                modifier = Modifier.weight(1f),
                            )
                            DfSoftChip(
                                text = if (showKpis) "بستن آمار" else "مشاهده آمار",
                                selected = showKpis,
                                onClick = { showKpis = !showKpis },
                            )
                        }
                    }
                    if (showKpis) {
                        item(key = "space-kpis") {
                            AgencySpaceKpiRow(
                                kpis = state.kpis!!,
                                modifier = Modifier.padding(horizontal = pad),
                            )
                        }
                    }
                }
                item(key = "space-view-style") {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = pad),
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            "نمایش نتایج",
                            style = AppTypography.labelSmall,
                            color = DfThemeColors.textSecondary(),
                            modifier = Modifier.weight(1f),
                        )
                        DfSoftChip(
                            text = "کارت کامل",
                            selected = !compactView,
                            onClick = { compactView = false },
                        )
                        DfSoftChip(
                            text = "فشرده",
                            selected = compactView,
                            onClick = { compactView = true },
                        )
                    }
                }
                if (!state.isLoading) {
                    item(key = "space-results") {
                        TeamSectionLabel(
                            title = "نتایج جستجو",
                            subtitle = "${DateUtils.toPersianDigits(state.total.toString())} نتیجه",
                            modifier = Modifier.padding(horizontal = pad),
                        )
                    }
                }
                state.error?.let { err ->
                    if (!state.isLoading) {
                        item(key = "space-load-error") {
                            DfErrorBanner(message = err, modifier = Modifier.padding(horizontal = pad))
                        }
                    }
                }
                when {
                    state.isLoading -> item { DfCardListSkeleton(modifier = Modifier.padding(horizontal = pad)) }
                    state.items.isEmpty() && state.error == null -> item {
                        val hasFilters = state.query.isNotBlank() ||
                            state.filters.activeCount() > 0 ||
                            state.publicationStatus != "active"
                        val (title, desc) = if (hasFilters) {
                            "نتیجه‌ای پیدا نشد" to "جست‌وجو یا فیلترها را تغییر دهید تا انتشارهای بیشتری ببینید."
                        } else agencySpaceEmptyCopy(state.tab)
                        DfEmptyState(
                            title = title,
                            subtitle = desc,
                            variant = if (hasFilters) DfEmptyVariant.NoResults else DfEmptyVariant.Empty,
                            actionLabel = if (hasFilters) "پاک‌کردن جست‌وجو و فیلترها" else null,
                            onAction = if (hasFilters) {
                                viewModel::resetAllFilters
                            } else null,
                            modifier = Modifier.padding(horizontal = pad),
                        )
                    }
                    else -> {
                        items(state.items, key = { it.id }) { item ->
                            AgencySpaceItemCard(
                                item = item,
                                isSubmitting = state.isSubmitting,
                                selectMode = state.selectMode,
                                compact = compactView,
                                selected = item.id in state.selectedIds,
                                onOpen = {
                                    if (state.selectMode) {
                                        if (canSelectAgencySpaceForModeration(item)) viewModel.toggleSelected(item.id)
                                    } else onOpenItem(item.id)
                                },
                                onCopy = {
                                    viewModel.copyItem(item.id, onOpenCopiedTarget)
                                },
                                onViewCopied = onOpenCopiedTarget,
                                modifier = Modifier.padding(horizontal = pad),
                            )
                        }
                        if (state.page < state.numPages) {
                            item {
                                DfSecondaryButton(
                                    text = if (state.isLoadingMore) "در حال بارگذاری…" else "نمایش بیشتر",
                                    onClick = viewModel::loadMore,
                                    enabled = !state.isLoadingMore && !state.isRefreshing && !state.isLoading,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = pad),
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

    if (showCollaborations) {
        AgencyCollaborationSheet(state = state,
            onClose = { if (!state.collabSaving) showCollaborations = false },
            onLoad = viewModel::loadCollaborations, onAction = viewModel::mutateCollaboration,
            onOpenItem = { showCollaborations = false; onOpenItem(it) })
    }
    if (showUrgentNeeds) {
        AgencyUrgentSheet(state = state,
            onClose = { if (!state.urgentSaving) showUrgentNeeds = false },
            onLoad = viewModel::loadUrgentNeeds, onMutate = viewModel::mutateUrgentNeed,
            onOpenItem = { showUrgentNeeds = false; onOpenItem(it) })
    }
    if (showSharedMap) {
        AgencySharedMapSheet(onClose = { showSharedMap = false }, onOpen = { id ->
            showSharedMap = false
            onOpenItem(id)
        })
    }
    if (showSmartAlerts) {
        AgencySmartAlertsSheet(onClose = { showSmartAlerts = false }, onOpen = { alert ->
            showSmartAlerts = false
            when (alert.target) {
                "match" -> showTeamMatches = true
                "urgent" -> showUrgentNeeds = true
                "collaboration" -> showCollaborations = true
                else -> alert.itemId?.let(onOpenItem)
            }
        })
    }
    if (showTeamMatches) {
        AgencyTeamMatchesSheet(state = state,
            onClose = { showTeamMatches = false },
            onLoad = viewModel::loadTeamMatches,
            onOpenItem = { showTeamMatches = false; onOpenItem(it) })
    }
    if (cabinetDialog == "create" || cabinetDialog == "rename") {
        DfModalBottomSheet(onDismissRequest = { if (!state.bulkSubmitting) cabinetDialog = null }) {
            AgencyCabinetEditor(
                editing = cabinetDialog == "rename",
                name = cabinetName, description = cabinetDescription,
                color = cabinetColor, icon = cabinetIcon, pinned = cabinetPinned,
                saving = state.bulkSubmitting, error = state.error,
                onName = { cabinetName = it.take(100) },
                onDescription = { cabinetDescription = it.take(240) },
                onColor = { cabinetColor = it }, onIcon = { cabinetIcon = it },
                onPinned = { cabinetPinned = it },
                onClose = { if (!state.bulkSubmitting) cabinetDialog = null },
                onSave = {
                    viewModel.mutateCabinet(cabinetDialog.orEmpty(), state.cabinetId, cabinetName.trim(),
                        ir.divarfiling.mobile.core.network.AgencyCabinetNameRequest(
                            cabinetName.trim(), cabinetDescription.trim(), cabinetColor, cabinetIcon, cabinetPinned),
                        onSaved = { cabinetDialog = null })
                },
            )
        }
    }
    if (cabinetDialog == "delete") {
        DfConfirmBottomSheet(
            title = "حذف زونکن", message = "فایل‌های اصلی حذف نمی‌شوند.", sectionLabel = "آژانس",
            confirmText = "حذف", onConfirm = { viewModel.mutateCabinet("delete", state.cabinetId); cabinetDialog = null },
            onDismiss = { cabinetDialog = null }, destructive = true,
        )
    }
    if (cabinetDialog == "add") {
        DfModalBottomSheet(onDismissRequest = { cabinetDialog = null }) {
            ir.divarfiling.mobile.core.design.components.DfSheetScaffold(
                title = "انتخاب زونکن مقصد",
                subtitle = "فایل‌های منتخب بدون تغییر مالکیت دسته‌بندی می‌شوند",
                icon = DfIcons.Folder,
                sectionLabel = "آژانس",
                onClose = { cabinetDialog = null },
                bodyHeightFraction = 0.65f,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                    state.cabinets.forEach { cabinet ->
                        AgencyCabinetTile(
                            name = cabinet.name,
                            detail = DateUtils.toPersianDigits(cabinet.visibleCount.toString()) + " فایل",
                            selected = false,
                            onClick = { viewModel.mutateCabinet("add", cabinet.id); cabinetDialog = null },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }
    if (state.showFilterSheet) {
        AgencySpaceFilterSheet(
            tab = state.tab,
            filters = state.draftFilters,
            publishers = state.publisherOptions,
            locationOptions = state.locationOptions,
            locationLoading = state.locationLoading,
            locationError = state.locationError,
            onLocationSearch = viewModel::searchLocation,
            onDismiss = viewModel::dismissFilters,
            onFiltersChange = { next -> viewModel.updateDraftFilters { _ -> next } },
            onApply = viewModel::applyFilters,
            onClear = {
                viewModel.updateDraftFilters { AgencySpaceFilters() }
                viewModel.clearFilters()
            },
        )
    }

    state.pendingBulkAction?.let { action ->
        val label = if (action == "hide") "مخفی‌سازی گروهی" else "بازگردانی گروهی"
        DfConfirmBottomSheet(
            title = label,
            message = "این عملیات روی ${DateUtils.toPersianDigits(state.selectedIds.size.toString())} انتشار اعمال می‌شود. فقط مواردی که اجازه مدیریت آن‌ها را دارید تغییر خواهند کرد.",
            sectionLabel = "آژانس",
            confirmText = if (action == "hide") "تأیید مخفی‌سازی" else "تأیید بازگردانی",
            dismissOnScrimOrSwipe = false,
            onConfirm = viewModel::confirmBulkModerate,
            onDismiss = viewModel::dismissBulkConfirm,
            isSubmitting = state.bulkSubmitting,
            destructive = action == "hide",
        )
    }
}

@Composable
private fun AgencySpaceKpiRow(
    kpis: AgencySpaceHeaderKpisDto,
    modifier: Modifier = Modifier,
) {
    TeamMetricsRow(
        metrics = listOf(
            TeamMetric("فایل‌ها", DateUtils.toPersianDigits(kpis.activeProperties.toString()), DfThemeColors.info(), DfIcons.Building),
            TeamMetric("مخاطبین", DateUtils.toPersianDigits(kpis.activeContacts.toString()), DfThemeColors.success(), DfIcons.Users),
            TeamMetric("ناشران", DateUtils.toPersianDigits(kpis.activePublishers.toString()), DfThemeColors.primary(), DfIcons.User),
            TeamMetric("کپی CRM", DateUtils.toPersianDigits(kpis.totalCopies.toString()), DfThemeColors.warning(), DfIcons.Sparkles),
        ),
        modifier = modifier,
    )
}

private fun agencySpaceEmptyCopy(tab: String): Pair<String, String> = when (tab) {
    AgencySpaceTab.PROPERTIES -> "فایلی نیست" to "هنوز ملکی در فضای آژانس منتشر نشده."
    AgencySpaceTab.CONTACTS -> "مخاطبی نیست" to "هنوز مخاطبی در فضای آژانس منتشر نشده."
    AgencySpaceTab.PUBLISHED_BY_ME -> "هنوز منتشر نکرده‌اید" to "انتشارهای شما اینجا نمایش داده می‌شود."
    AgencySpaceTab.SAVED_BY_ME -> "هنوز ذخیره نکرده‌اید" to "مواردی که به CRM شخصی اضافه کنید اینجا هست."
    else -> "فضای آژانس خالی است" to "هنوز چیزی در فضای آژانس منتشر نشده."
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgencySpaceDetailScreen(
    itemId: Long,
    onBack: () -> Unit,
    onOpenCopiedTarget: (kind: String, targetId: Long) -> Unit,
    viewModel: AgencySpaceDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val pad = teamHorizontalPadding()
    var firstResumeHandled by remember(itemId) { mutableStateOf(false) }
    var showCollabRequest by remember(itemId) { mutableStateOf(false) }
    var showAvailability by remember(itemId) { mutableStateOf(false) }
    var showActivity by remember(itemId) { mutableStateOf(false) }
    var showNotes by remember(itemId) { mutableStateOf(false) }
    var pendingManagementAction by remember(itemId) { mutableStateOf<String?>(null) }

    LaunchedEffect(itemId) { viewModel.bind(itemId) }
    LaunchedEffect(state.successMessage, state.error) {
        state.successMessage?.let { snackbar.showDfMessage(it); viewModel.clearMessage() }
        state.error?.let { snackbar.showDfMessage(it); viewModel.clearMessage() }
    }

    LifecycleResumeEffect(itemId) {
        if (firstResumeHandled) viewModel.load() else firstResumeHandled = true
        onPauseOrDispose { }
    }

    // No implicit Scaffold insets: header and conditional CTA handle them once.
    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = DfScreenContainerColor,
        snackbarHost = { TeamAgencySnackbarHost(snackbar) },
        bottomBar = {
            state.item?.let { current ->
                AgencySpaceCopyActionBar(
                    item = current,
                    isSubmitting = state.isSubmitting,
                    onCopy = { viewModel.copy(onOpenCopiedTarget) },
                    onOpenTarget = onOpenCopiedTarget,
                )
            }
        },
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)) {
            Column(modifier = Modifier.fillMaxSize()) {
                TeamAgencyScreenHeader(
                    title = when {
                        state.item?.property != null -> "پروندهٔ فایل اشتراکی"
                        state.item?.customer != null -> "پروندهٔ مخاطب مشترک"
                        else -> "جزئیات فضای آژانس"
                    },
                    subtitle = state.item?.visibilityLabel?.takeIf { it.isNotBlank() }
                        ?: "اطلاعات انتشار و دسترسی‌های تیم",
                    icon = if (state.item?.property != null) DfIcons.Building else DfIcons.Users,
                    accent = AgencyHeaderAccent.Detail,
                    dense = true,
                    onBack = onBack,
                )
                when {
                    state.isLoading && state.item == null -> {
                        DfCardListSkeleton(modifier = Modifier.padding(horizontal = pad))
                    }
                    state.item == null -> {
                        DfEmptyState(
                            title = "پرونده در دسترس نیست",
                            subtitle = state.error ?: "این انتشار یافت نشد یا مجوز مشاهدهٔ آن را ندارید.",
                            variant = DfEmptyVariant.Error,
                            actionLabel = "تلاش مجدد",
                            onAction = viewModel::load,
                            modifier = Modifier.padding(horizontal = pad),
                        )
                    }
                    else -> {
                        val current = state.item!!
                        LazyColumn(
                            contentPadding = teamListContentPadding(),
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            item(key = "premium-space-hero") {
                                AgencySpacePremiumHero(
                                    item = current,
                                    modifier = Modifier.padding(horizontal = pad),
                                )
                            }
                            current.property?.let { property ->
                                val gallery = property.images.ifEmpty {
                                    listOfNotNull(property.thumbnailUrl.takeIf { it.isNotBlank() })
                                }
                                if (gallery.isNotEmpty()) {
                                    item(key = "space-gallery") {
                                        DfImageGallery(
                                            images = gallery,
                                            modifier = Modifier.fillMaxWidth().padding(horizontal = pad),
                                            heroHeight = 224.dp,
                                        )
                                    }
                                }
                            }
                            if (current.canRequestCollaboration) {
                                item(key = "request-collaboration") {
                                    DfSecondaryButton(text = "درخواست همکاری روی فایل",
                                        enabled = !state.isSubmitting, modifier = Modifier.fillMaxWidth().padding(horizontal = pad),
                                        onClick = { showCollabRequest = true })
                                }
                            }
                            current.availability?.let { availability ->
                                item(key = "property-availability") {
                                    AgencyAvailabilityCard(availability = availability,
                                        modifier = Modifier.padding(horizontal = pad),
                                        onEdit = { showAvailability = true }, enabled = !state.isSubmitting)
                                }
                            }
                            if (current.property != null && current.visibility == "agency_public") {
                                item(key = "property-notes") {
                                    AgencyPropertyNotesEntry(
                                        modifier = Modifier.padding(horizontal = pad),
                                        onClick = { showNotes = true },
                                    )
                                }
                                item(key = "property-activity") {
                                    AgencyPropertyActivityEntry(
                                        modifier = Modifier.padding(horizontal = pad),
                                        onClick = { showActivity = true; viewModel.loadActivity("", 1) },
                                    )
                                }
                            }
                            item(key = "space-source-specs") {
                                AgencySpaceDetailSection(
                                    title = if (current.property != null) "مشخصات و امکانات ملک"
                                    else "نیاز، ترجیحات و اطلاعات مخاطب",
                                    modifier = Modifier.padding(horizontal = pad),
                                ) {
                                    current.property?.let { property ->
                                        AgencySpacePropertySpecsBlock(prop = property)
                                        AgencySpaceMapAction(property = property)
                                        AgencySpaceSourceAction(property = property)
                                    }
                                    current.customer?.let { customer ->
                                        AgencySpaceContactSpecsBlock(customer = customer)
                                    }
                                }
                            }
                            current.property?.let { property ->
                                if (property.phone.isNotBlank() || property.tenantPhone.isNotBlank()) {
                                    item(key = "space-property-communication") {
                                        AgencySpaceCommunicationActions(
                                            primaryPhone = property.phone,
                                            secondaryPhone = property.tenantPhone,
                                            primaryLabel = "تماس مالک",
                                            secondaryLabel = "تماس مستأجر",
                                            modifier = Modifier.padding(horizontal = pad),
                                        )
                                    }
                                }
                            }
                            current.customer?.let { customer ->
                                if (customer.phone.isNotBlank() || customer.phoneAlt.isNotBlank() ||
                                    customer.email.isNotBlank()
                                ) {
                                    item(key = "space-contact-communication") {
                                        AgencySpaceCommunicationActions(
                                            primaryPhone = customer.phone,
                                            secondaryPhone = customer.phoneAlt,
                                            email = customer.email,
                                            primaryLabel = "تماس با مخاطب",
                                            modifier = Modifier.padding(horizontal = pad),
                                        )
                                    }
                                }
                            }
                            item(key = "space-access") {
                                AgencySpaceAccessSummary(
                                    item = current,
                                    modifier = Modifier.padding(horizontal = pad),
                                )
                            }
                            item(key = "space-provenance") {
                                AgencySpacePublicationRecord(
                                    item = current,
                                    modifier = Modifier.padding(horizontal = pad),
                                )
                            }
                            if (current.alreadyCopied || current.ownsSourceInCrm) {
                                item(key = "space-personal-crm") {
                                    AgencySpacePersonalCrmStatus(
                                        item = current,
                                        onOpenTarget = onOpenCopiedTarget,
                                        modifier = Modifier.padding(horizontal = pad),
                                    )
                                }
                            }
                            if (current.canEdit || current.canUnpublish ||
                                current.canModerate || current.canRestore
                            ) {
                                item(key = "space-management") {
                                    AgencySpaceDetailManagement(
                                        item = current,
                                        isSubmitting = state.isSubmitting,
                                        onEdit = viewModel::openEditSheet,
                                        onUnpublish = { pendingManagementAction = "unpublish" },
                                        onHide = { pendingManagementAction = "hide" },
                                        onRestore = { pendingManagementAction = "restore" },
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

    if (showCollabRequest && state.item?.canRequestCollaboration == true) {
        AgencyCollaborationRequestSheet(isSubmitting = state.isSubmitting,
            onClose = { if (!state.isSubmitting) showCollabRequest = false },
            onSend = { message -> viewModel.requestCollaboration(message) { showCollabRequest = false } })
    }

    val availability = state.item?.availability
    if (showAvailability && availability?.canConfirm == true) {
        AgencyAvailabilitySheet(availability = availability, isSubmitting = state.isSubmitting,
            onClose = { if (!state.isSubmitting) showAvailability = false },
            onSave = { status, days, note -> viewModel.confirmAvailability(status, days, note) { showAvailability = false } })
    }

    if (showNotes && state.item?.id == itemId && state.item?.property != null && state.item?.visibility == "agency_public") {
        AgencyPropertyNotesSheet(itemId = itemId, onClose = { showNotes = false },
            onChanged = { viewModel.loadActivity("", 1) })
    }

    if (showActivity && state.item?.property != null && state.item?.visibility == "agency_public") {
        AgencyPropertyActivitySheet(state = state,
            onClose = { if (!state.activitySaving) showActivity = false },
            onLoad = viewModel::loadActivity, onAdd = viewModel::addActivity)
    }

    pendingManagementAction?.let { action ->
        val current = state.item
        val authorized = current != null && when (action) {
            "unpublish" -> current.canUnpublish
            "hide" -> current.canModerate
            "restore" -> current.canRestore
            else -> false
        }
        if (!authorized) {
            LaunchedEffect(action, current?.id) { pendingManagementAction = null }
        } else {
            DfConfirmBottomSheet(
                title = when (action) {
                    "unpublish" -> "تأیید لغو انتشار"
                    "hide" -> "تأیید مخفی‌سازی مدیریتی"
                    else -> "تأیید بازگردانی انتشار"
                },
                message = when (action) {
                    "unpublish" -> "این پرونده از فضای مشترک خارج می‌شود؛ نسخهٔ اصلی شما حذف نخواهد شد."
                    "hide" -> "این انتشار برای سایر اعضای آژانس مخفی خواهد شد."
                    else -> "این انتشار دوباره در فضای عمومی آژانس قابل مشاهده می‌شود."
                },
                sectionLabel = "فضای آژانس",
                destructive = action != "restore",
                confirmText = when (action) {
                    "unpublish" -> "لغو انتشار"
                    "hide" -> "مخفی‌سازی"
                    else -> "بازگردانی"
                },
                dismissOnScrimOrSwipe = false,
                isSubmitting = state.isSubmitting,
                onDismiss = { if (!state.isSubmitting) pendingManagementAction = null },
                onConfirm = {
                    if (!state.isSubmitting) {
                        pendingManagementAction = null
                        if (action == "unpublish") viewModel.unpublish()
                        else viewModel.moderate(action)
                    }
                },
            )
        }
    }

    val editable = state.item
    if (state.showEditSheet && editable != null && editable.canEdit) {
        DfModalBottomSheet(
            onDismissRequest = viewModel::dismissEditSheet,
            dismissOnScrimOrSwipe = false,
        ) {
            AgencySpaceEditAccessSheet(
                item = editable,
                isSubmitting = state.isSubmitting,
                onDismiss = viewModel::dismissEditSheet,
                onSave = viewModel::saveAccessEdit,
            )
        }
    }
}

/**
 * Show two short property/contact facts on one row, but give a lone or long
 * value the full width. No presentation-only placeholders or fabricated data.
 */
@Composable
private fun AgencySpaceSpecPair(
    firstLabel: String,
    firstValue: String,
    firstIcon: androidx.compose.ui.graphics.vector.ImageVector,
    secondLabel: String,
    secondValue: String,
    secondIcon: androidx.compose.ui.graphics.vector.ImageVector,
) {
    val first = firstValue.isNotBlank()
    val second = secondValue.isNotBlank()
    if (!first && !second) return
    if (first && second) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        ) {
            AgencySpaceInfoTile(
                firstLabel, firstValue, firstIcon,
                modifier = Modifier.weight(1f), compact = true,
            )
            AgencySpaceInfoTile(
                secondLabel, secondValue, secondIcon,
                modifier = Modifier.weight(1f), compact = true,
            )
        }
    } else if (first) {
        AgencySpaceInfoTile(firstLabel, firstValue, firstIcon)
    } else {
        AgencySpaceInfoTile(secondLabel, secondValue, secondIcon)
    }
}

@Composable
private fun AgencySpaceSpecsGroupTitle(title: String) {
    Text(
        title,
        style = AppTypography.labelLarge,
        fontWeight = FontWeight.SemiBold,
        color = DfThemeColors.textSecondary(),
        modifier = Modifier.padding(top = AppSpacing.xs),
    )
}

@Composable
private fun AgencySpacePropertySpecsBlock(
    prop: ir.divarfiling.mobile.core.network.AgencySpacePropertyPreviewDto,
) {
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
        val primaryPrice = prop.priceRows.firstOrNull()?.value?.takeIf { it.isNotBlank() } ?: prop.priceLabel
        AgencySpaceInfoTile("قیمت / معامله", primaryPrice, DfIcons.Calculator, emphasize = true)
        prop.priceRows.drop(1).forEach { row ->
            AgencySpaceInfoTile(row.label, row.value, DfIcons.Calculator)
        }

        val floorLabel = prop.floor?.let { DateUtils.toPersianDigits(it.toString()) }.orEmpty()
        val totalFloorsLabel = prop.totalFloors?.let { DateUtils.toPersianDigits(it.toString()) }.orEmpty()
        val yearLabel = prop.buildYear?.let { DateUtils.toPersianDigits(it.toString()) }.orEmpty()
        val hasCoreFacts = listOf(prop.areaLabel, prop.rooms, floorLabel, totalFloorsLabel,
            yearLabel, prop.propertyType, prop.dealMode, prop.region, prop.transactionStatus,
            prop.landAreaLabel, prop.pricePerMeterLabel).any { it.isNotBlank() }
        if (hasCoreFacts) AgencySpaceSpecsGroupTitle("مشخصات اصلی")
        AgencySpaceSpecPair("متراژ", prop.areaLabel, DfIcons.Building,
            "خواب", prop.rooms, DfIcons.Users)
        AgencySpaceSpecPair("طبقه", floorLabel, DfIcons.Layers,
            "تعداد طبقات", totalFloorsLabel, DfIcons.Layers)
        AgencySpaceSpecPair("سال ساخت", yearLabel, DfIcons.Clock,
            "نوع ملک", prop.propertyType, DfIcons.Building)
        AgencySpaceSpecPair("معامله", prop.dealMode, DfIcons.Handshake,
            "وضعیت", prop.transactionStatus, DfIcons.Sparkles)
        AgencySpaceSpecPair("منطقه", prop.region, DfIcons.MapPin,
            "زمین", prop.landAreaLabel, DfIcons.Building)
        AgencySpaceInfoTile("قیمت هر متر", prop.pricePerMeterLabel, DfIcons.Calculator)

        if (prop.featureDataRows.isNotEmpty() || prop.amenityFlags.isNotEmpty() ||
            prop.amenities.isNotBlank() || prop.frontageWidth != null ||
            prop.businessType.isNotBlank()
        ) {
            AgencySpaceSpecsGroupTitle("ویژگی‌ها و امکانات")
        }
        prop.featureDataRows.chunked(2).forEach { pair ->
            val first = pair.first()
            val second = pair.getOrNull(1)
            if (second == null) {
                AgencySpaceInfoTile(first.label, first.value, DfIcons.Layers)
            } else {
                AgencySpaceSpecPair(first.label, first.value, DfIcons.Layers,
                    second.label, second.value, DfIcons.Layers)
            }
        }
        if (prop.amenityFlags.isNotEmpty()) {
            AgencySpaceInfoTile(
                "امکانات",
                prop.amenityFlags.map { it.label }.filter { it.isNotBlank() }.joinToString(" · "),
                DfIcons.Check,
            )
        } else {
            AgencySpaceInfoTile("توضیحات امکانات", prop.amenities, DfIcons.Check)
        }
        prop.frontageWidth?.toString()?.trim('"')?.takeIf {
            it.isNotBlank() && it != "null"
        }?.let { AgencySpaceInfoTile("عرض بر ملک", it, DfIcons.Building) }
        AgencySpaceInfoTile("کاربری", prop.businessType, DfIcons.Building)

        if (listOf(prop.address, prop.street, prop.postalCode).any { it.isNotBlank() }) {
            AgencySpaceSpecsGroupTitle("موقعیت")
        }
        AgencySpaceInfoTile("آدرس", prop.address, DfIcons.MapPin)
        AgencySpaceSpecPair("خیابان", prop.street, DfIcons.MapPin,
            "کد پستی", prop.postalCode, DfIcons.File)

        if (listOf(prop.sourcePlatform, prop.publishStatus, prop.ownerName,
                prop.phone, prop.tenantPhone, prop.notes).any { it.isNotBlank() }
        ) {
            AgencySpaceSpecsGroupTitle("منبع و اطلاعات تکمیلی")
        }
        AgencySpaceSpecPair("منبع فایل", prop.sourcePlatform, DfIcons.File,
            "وضعیت انتشار منبع", prop.publishStatus, DfIcons.Clock)
        AgencySpaceInfoTile("مالک", prop.ownerName, DfIcons.User)
        AgencySpaceInfoTile("تماس مالک", prop.phone, DfIcons.Phone)
        AgencySpaceInfoTile("تماس مستأجر", prop.tenantPhone, DfIcons.Phone)
        AgencySpaceInfoTile("یادداشت فایل", prop.notes, DfIcons.File)
    }
}

@Composable
private fun AgencySpaceContactSpecsBlock(
    customer: ir.divarfiling.mobile.core.network.AgencySpaceCustomerPreviewDto,
) {
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
        AgencySpaceSpecPair("نوع مشتری", customer.customerType, DfIcons.Users,
            "منبع مخاطب", customer.source, DfIcons.File)
        AgencySpaceSpecPair("وضعیت", customer.status, DfIcons.CircleCheck,
            "اولویت", customer.priority, DfIcons.Flag)

        if (customer.needSummary.isNotBlank() || customer.budgetRows.isNotEmpty() ||
            customer.budgetLabel.isNotBlank() || customer.rentDepositLabel.isNotBlank()
        ) {
            AgencySpaceSpecsGroupTitle("نیاز و بودجه")
        }
        AgencySpaceInfoTile("نیاز", customer.needSummary, DfIcons.File, emphasize = true)
        customer.budgetRows.forEach { row ->
            AgencySpaceInfoTile(row.label, row.value, DfIcons.Calculator,
                emphasize = true)
        }
        if (customer.budgetLabel.isNotBlank() && customer.budgetRows.isEmpty()) {
            AgencySpaceInfoTile("بودجه", customer.budgetLabel, DfIcons.Calculator, emphasize = true)
        }
        AgencySpaceInfoTile("رهن و اجاره", customer.rentDepositLabel, DfIcons.Handshake)

        if (listOf(customer.areaLabel, customer.roomsLabel, customer.propertyType,
                customer.region, customer.areasDisplay).any { it.isNotBlank() } ||
            customer.amenityTags.isNotEmpty()
        ) {
            AgencySpaceSpecsGroupTitle("ترجیحات و محدوده")
        }
        AgencySpaceSpecPair("متراژ", customer.areaLabel, DfIcons.Ruler,
            "خواب", customer.roomsLabel, DfIcons.Bed)
        AgencySpaceSpecPair("نوع ملک", customer.propertyType, DfIcons.Building,
            "محدوده", customer.region, DfIcons.MapPin)
        AgencySpaceInfoTile("مناطق موردنظر", customer.areasDisplay, DfIcons.MapPin)
        if (customer.amenityTags.isNotEmpty()) {
            AgencySpaceInfoTile("امکانات", customer.amenityTags.joinToString(" · "), DfIcons.Check)
        }

        if (customer.phone.isNotBlank() || customer.phoneAlt.isNotBlank() ||
            customer.email.isNotBlank() || customer.notes.isNotBlank()
        ) {
            AgencySpaceSpecsGroupTitle("ارتباط و یادداشت")
        }
        AgencySpaceInfoTile("تماس", customer.phone, DfIcons.Phone)
        AgencySpaceInfoTile("تماس دوم", customer.phoneAlt, DfIcons.Phone)
        AgencySpaceInfoTile("ایمیل", customer.email, DfIcons.MessageCircle)
        AgencySpaceInfoTile("یادداشت", customer.notes, DfIcons.StickyNote)
    }
}

@Composable
private fun detailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
    ) {
        Text(label, style = AppTypography.labelSmall, color = DfThemeColors.textMuted())
        Spacer(modifier = Modifier.size(AppSpacing.sm))
        Text(
            value,
            style = AppTypography.bodyDescription,
            modifier = Modifier.weight(1f),
            maxLines = 4,
            overflow = TextOverflow.Ellipsis,
        )
    }
}


/** Fraction of active shared publications that are properties, based on server counts. */
internal fun agencySpaceFileSharePercent(properties: Int, contacts: Int): Int {
    val p = properties.coerceAtLeast(0).toLong()
    val c = contacts.coerceAtLeast(0).toLong()
    return if (p + c == 0L) 0 else ((p * 100L) / (p + c)).toInt()
}

/** Server-grounded publication mix: active files vs contacts (not a historical growth chart). */
@Composable
fun AgencySpaceAnalyticsPanel(
    kpis: AgencySpaceHeaderKpisDto,
    onOpenBrowse: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val properties = kpis.activeProperties.coerceAtLeast(0)
    val contacts = kpis.activeContacts.coerceAtLeast(0)
    val total = properties.toLong() + contacts.toLong()
    val share = agencySpaceFileSharePercent(properties, contacts)
    val fileTint = DfThemeColors.info()
    val contactTint = DfThemeColors.success()
    val track = DfThemeColors.surfaceVariant()
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
        TeamMetricsRow(
            metrics = listOf(
                TeamMetric("فایل فعال", DateUtils.toPersianDigits(properties.toString()),
                    fileTint, DfIcons.Building, onClick = { onOpenBrowse(AgencySpaceTab.PROPERTIES) }),
                TeamMetric("مخاطب فعال", DateUtils.toPersianDigits(contacts.toString()),
                    contactTint, DfIcons.Users, onClick = { onOpenBrowse(AgencySpaceTab.CONTACTS) }),
                TeamMetric("ناشر فعال", DateUtils.toPersianDigits(kpis.activePublishers.coerceAtLeast(0).toString()),
                    DfThemeColors.primary(), DfIcons.User),
                TeamMetric("کپی در CRM", DateUtils.toPersianDigits(kpis.totalCopies.coerceAtLeast(0).toString()),
                    DfThemeColors.warning(), DfIcons.Sparkles),
            ),
        )
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = AppShapes.Hero,
            color = DfThemeColors.surface(),
            border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
            shadowElevation = 2.dp,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth()
                    .background(androidx.compose.ui.graphics.Brush.verticalGradient(
                        listOf(DfThemeColors.primary().copy(alpha = 0.10f),
                            DfThemeColors.surface())
                    ))
                    .padding(AppSpacing.md),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.md),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                    Icon(DfIcons.BarChart, contentDescription = null,
                        tint = DfThemeColors.primary(), modifier = Modifier.size(23.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("ترکیب انتشارهای فعال", style = AppTypography.cardTitle,
                            fontWeight = FontWeight.Bold, color = DfThemeColors.textPrimary())
                        Text("سهم فایل و مخاطب از موجودی اشتراکی فعلی",
                            style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.md),
                ) {
                    Box(modifier = Modifier.size(126.dp), contentAlignment = Alignment.Center) {
                        Canvas(modifier = Modifier.size(110.dp)) {
                            val thickness = 14.dp.toPx()
                            val arcStyle = Stroke(width = thickness, cap = StrokeCap.Round)
                            drawArc(color = track, startAngle = -90f, sweepAngle = 360f,
                                useCenter = false, style = arcStyle)
                            if (total > 0L) {
                                val sweep = 360f * (properties.toFloat() / total.toFloat())
                                if (properties > 0) {
                                    drawArc(color = fileTint, startAngle = -90f,
                                        sweepAngle = sweep.coerceAtMost(359.9f),
                                        useCenter = false, style = arcStyle)
                                }
                                if (contacts > 0) {
                                    drawArc(color = contactTint, startAngle = -90f + sweep,
                                        sweepAngle = (360f - sweep).coerceAtMost(359.9f),
                                        useCenter = false, style = arcStyle)
                                }
                            }
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(DateUtils.toPersianDigits(total.toString()),
                                style = AppTypography.sectionTitle,
                                fontWeight = FontWeight.Bold, color = DfThemeColors.textPrimary())
                            Text("انتشار فعال", style = AppTypography.labelSmall,
                                color = DfThemeColors.textMuted())
                        }
                    }
                    Column(modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
                        AgencySpaceChartLegend("فایل‌های اشتراکی", properties,
                            fileTint, if (total > 0L) share else null)
                        AgencySpaceChartLegend("مخاطبین مشترک", contacts,
                            contactTint, if (total > 0L) 100 - share else null)
                    }
                }
                Text("این نمودار سهم موجودی فعال را نشان می‌دهد، نه روند رشد یا تعداد انتشار روزانه.",
                    style = AppTypography.labelSmall, color = DfThemeColors.textMuted())
            }
        }
    }
}

@Composable
private fun AgencySpaceChartLegend(
    label: String,
    count: Int,
    tint: androidx.compose.ui.graphics.Color,
    percentage: Int?,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        verticalAlignment = Alignment.CenterVertically) {
        Surface(modifier = Modifier.size(10.dp), shape = AppShapes.ButtonPill, color = tint) {}
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(label, style = AppTypography.labelSmall, color = DfThemeColors.textSecondary(),
                maxLines = 2)
            Text(DateUtils.toPersianDigits(count.toString()),
                style = AppTypography.cardTitle, fontWeight = FontWeight.Bold,
                color = DfThemeColors.textPrimary())
        }
        if (percentage != null) {
            Text("${DateUtils.toPersianDigits(percentage.toString())}٪",
                style = AppTypography.labelLarge, fontWeight = FontWeight.SemiBold, color = tint)
        }
    }
}


@Composable
private fun AgencySpaceSearchToolbar(
    query: String,
    ordering: String,
    filterCount: Int,
    tab: String,
    onQueryChange: (String) -> Unit,
    onOrderingChange: (String) -> Unit,
    onOpenFilters: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
        Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs), verticalAlignment = Alignment.CenterVertically) {
            DfSearchField(value = query, onValueChange = onQueryChange,
                placeholder = if (tab == AgencySpaceTab.PROPERTIES) "عنوان، شهر، محله…" else "جستجو در فضای آژانس…",
                modifier = Modifier.weight(1f))
            Surface(onClick = onOpenFilters, shape = AppShapes.CardSmall,
                color = if (filterCount > 0) DfThemeColors.primaryContainer() else DfThemeColors.surface(),
                border = BorderStroke(1.dp, if (filterCount > 0) DfThemeColors.primary() else DfThemeColors.outlineSubtle())) {
                Row(Modifier.padding(horizontal = 10.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(DfIcons.Filter, contentDescription = "فیلترهای پیشرفته", tint = DfThemeColors.primary(), modifier = Modifier.size(19.dp))
                    if (filterCount > 0) Text(DateUtils.toPersianDigits(filterCount.toString()), style = AppTypography.labelSmall, color = DfThemeColors.primary())
                }
            }
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
            val sorts = linkedMapOf("newest" to "جدیدترین", "oldest" to "قدیمی‌ترین",
                "most_copied" to "بیشترین کپی", "price_asc" to "ارزان‌تر", "price_desc" to "گران‌تر",
                "area_asc" to "کوچک‌تر", "area_desc" to "بزرگ‌تر")
            ir.divarfiling.mobile.core.design.components.DfFilterDropdown(
                label = sorts[ordering] ?: "جدیدترین", options = sorts.values.toList(),
                onSelect = { label -> sorts.entries.firstOrNull { it.value == label }?.let { onOrderingChange(it.key) } })
            if (filterCount > 0 || query.isNotBlank()) {
                DfSoftChip(text = "بازنشانی", selected = false, onClick = onReset)
            }
        }
    }
}


@Composable
private fun AgencySpaceWeeklyAnalytics(
    analytics: ir.divarfiling.mobile.core.network.AgencySpaceAnalyticsDto,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = AppShapes.Hero,
        color = DfThemeColors.surface(),
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
    ) {
        Column(
            modifier = Modifier.padding(AppSpacing.md),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    DfIcons.Clock, contentDescription = null,
                    tint = DfThemeColors.primary(), modifier = Modifier.size(22.dp),
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "فعالیت ۷ روز اخیر", style = AppTypography.cardTitle,
                        fontWeight = FontWeight.Bold, color = DfThemeColors.textPrimary(),
                    )
                    Text(
                        "تعداد واقعی انتشارها و استفاده از CRM تیم",
                        style = AppTypography.labelSmall, color = DfThemeColors.textSecondary(),
                    )
                }
            }
            TeamMetricsRow(
                metrics = listOf(
                    TeamMetric(
                        "انتشار ۷ روز",
                        DateUtils.toPersianDigits(analytics.publicationsLast7Days.toString()),
                        DfThemeColors.info(), DfIcons.Upload,
                    ),
                    TeamMetric(
                        "کپی ۷ روز",
                        DateUtils.toPersianDigits(analytics.copiesLast7Days.toString()),
                        DfThemeColors.success(), DfIcons.Sparkles,
                    ),
                ),
            )
            Text(
                "این دو شاخص شمارش هفت‌روزه هستند و نرخ رشد یا مقایسهٔ دوره‌ای نیستند.",
                style = AppTypography.labelSmall, color = DfThemeColors.textMuted(),
            )
        }
    }
}
