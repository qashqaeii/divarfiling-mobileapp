package ir.divarfiling.mobile.feature.filing.map

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.divarfiling.mobile.core.network.CrmPropertyMapData
import ir.divarfiling.mobile.data.repository.ApiResult
import ir.divarfiling.mobile.data.repository.DealsRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CrmPropertyMapUiState(
    val mapData: CrmPropertyMapData? = null,
    val mapViewport: MapViewportState? = null,
    val selectedPropertyId: Long? = null,
    val isInitialLoading: Boolean = false,
    val isMapLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val error: String? = null,
    val snackbarMessage: String? = null,
)

@HiltViewModel
class CrmPropertyMapViewModel @Inject constructor(
    private val repository: DealsRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(CrmPropertyMapUiState())
    val uiState: StateFlow<CrmPropertyMapUiState> = _uiState.asStateFlow()

    private var debounceJob: Job? = null
    private var loadJob: Job? = null
    private var loadGeneration = 0
    private var lastFetchedViewport: MapViewportState? = null
    private var initialBoundsLoaded = false
    private val dealModes = mutableMapOf<Long, String>()

    init {
        // Discover the user's actual property coordinates before requesting a viewport.
        // The native map defaults to (0, 0), in the Atlantic Ocean.
        loadInitialProperties()
    }

    private fun loadInitialProperties() {
        loadJob?.cancel()
        val requestId = ++loadGeneration
        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(isInitialLoading = true, error = null) }
            when (val result = repository.getCrmPropertyMap(emptyMap())) {
                is ApiResult.Success -> {
                    val enriched = enrichDealModes(result.data)
                    if (requestId != loadGeneration) return@launch
                    initialBoundsLoaded = true
                    _uiState.update {
                        it.copy(mapData = enriched, isInitialLoading = false, error = null)
                    }
                }
                is ApiResult.Error -> {
                    if (requestId != loadGeneration) return@launch
                    _uiState.update { it.copy(isInitialLoading = false, error = "بارگذاری نقشه املاک من ناموفق بود. دوباره تلاش کنید.") }
                }
            }
        }
    }

    fun onViewportChanged(viewport: MapViewportState) {
        if (!initialBoundsLoaded) return
        _uiState.update { it.copy(mapViewport = viewport) }
        if (!ViewportLoadGate.shouldFetch(lastFetchedViewport, viewport)) return
        debounceJob?.cancel()
        debounceJob = viewModelScope.launch {
            delay(450)
            val latest = _uiState.value.mapViewport ?: return@launch
            if (!ViewportLoadGate.shouldFetch(lastFetchedViewport, latest)) return@launch
            fetchForViewport(latest, refreshing = false)
        }
    }

    fun refresh() {
        dealModes.clear()
        val viewport = _uiState.value.mapViewport
        if (viewport == null) {
            loadInitialProperties()
            return
        }
        fetchForViewport(viewport, refreshing = true)
    }

    fun retryAfterError() {
        _uiState.update { it.copy(snackbarMessage = null) }
        val viewport = _uiState.value.mapViewport
        if (viewport == null) loadInitialProperties() else fetchForViewport(viewport, refreshing = false)
    }

    fun selectProperty(propertyId: Long?) {
        _uiState.update { it.copy(selectedPropertyId = propertyId) }
    }

    fun clearSnackbar() = _uiState.update { it.copy(snackbarMessage = null) }

    // Older map responses omit deal_mode. Resolve it from the CRM property list,
    // never from transaction_status (active, negotiated, sold, etc.).
    private suspend fun enrichDealModes(data: CrmPropertyMapData): CrmPropertyMapData {
        val missing = data.markers.filter { it.dealMode.isNullOrBlank() }
            .mapNotNull { it.propertyId }.filterNot { dealModes.containsKey(it) }.toMutableSet()
        if (missing.isNotEmpty()) {
            var page = 1
            while (missing.isNotEmpty()) {
                when (val result = repository.getProperties(archiveScope = "all", page = page, pageSize = 100)) {
                    is ApiResult.Success -> {
                        result.data.items.forEach { property ->
                            property.dealMode?.takeIf { it.isNotBlank() }?.let { dealModes[property.id] = it }
                        }
                        missing.removeAll(dealModes.keys)
                        if (!result.data.hasMore || result.data.items.isEmpty()) break
                        page++
                    }
                    is ApiResult.Error -> break
                }
            }
        }
        return data.copy(markers = data.markers.map { marker ->
            if (!marker.dealMode.isNullOrBlank()) marker
            else marker.copy(dealMode = marker.propertyId?.let { dealModes[it] })
        })
    }

    private fun fetchForViewport(viewport: MapViewportState, refreshing: Boolean) {
        loadJob?.cancel()
        val requestId = ++loadGeneration
        loadJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isInitialLoading = it.mapData == null && !refreshing,
                    isMapLoading = it.mapData != null || refreshing,
                    isRefreshing = refreshing,
                    error = if (it.mapData == null) null else it.error,
                )
            }
            val params = viewport.toQueryParams()
            when (val result = repository.getCrmPropertyMap(params)) {
                is ApiResult.Success -> {
                    val enriched = enrichDealModes(result.data)
                    if (requestId != loadGeneration) return@launch
                    lastFetchedViewport = viewport
                    _uiState.update {
                        it.copy(
                            mapData = enriched,
                            isInitialLoading = false,
                            isMapLoading = false,
                            isRefreshing = false,
                            error = null,
                        )
                    }
                }
                is ApiResult.Error -> {
                    if (requestId != loadGeneration) return@launch
                    _uiState.update {
                        it.copy(
                            isInitialLoading = false,
                            isMapLoading = false,
                            isRefreshing = false,
                            error = if (it.mapData == null) "بارگذاری نقشه املاک من ناموفق بود. دوباره تلاش کنید." else it.error,
                            snackbarMessage = if (it.mapData != null) "به‌روزرسانی نقشه ناموفق بود." else it.snackbarMessage,
                        )
                    }
                }
            }
        }
    }
}
