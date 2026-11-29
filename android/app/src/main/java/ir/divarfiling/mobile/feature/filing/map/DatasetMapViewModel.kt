package ir.divarfiling.mobile.feature.filing.map

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.divarfiling.mobile.core.network.DatasetMapData
import ir.divarfiling.mobile.core.network.DatasetMapV3
import ir.divarfiling.mobile.core.network.MapBootstrapV3
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.Job
import ir.divarfiling.mobile.data.repository.ApiResult
import ir.divarfiling.mobile.data.repository.FilingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DatasetMapUiState(
    val datasetId: String = "",
    val mapData: DatasetMapData? = null,
    val bootstrap: MapBootstrapV3? = null,
    val bootstrapLoading: Boolean = false,
    val bootstrapError: String? = null,
    val viewportData: DatasetMapV3? = null,
    val viewportFilters: Map<String,String> = emptyMap(),
    val viewportLoading: Boolean = false,
    val viewportExplicitPage: Boolean = false,
    val viewportError: String? = null,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class DatasetMapViewModel @Inject constructor(
    private val repository: FilingRepository,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val datasetId: String = savedStateHandle.get<String>("datasetId").orEmpty()
    private val _uiState = MutableStateFlow(DatasetMapUiState(datasetId = datasetId))
    val uiState: StateFlow<DatasetMapUiState> = _uiState.asStateFlow()

    private var viewportJob: Job? = null
    private var viewportGeneration = 0
    private var lastKey: ViewportRequestKey? = null
    private var requestedViewport:MapViewportState?=null
    private var latestViewport: MapViewportState? = restoreMapCamera(savedStateHandle.get<DoubleArray>("mapV3Camera"))
    private var latestFilters: Map<String,String> = emptyMap()
    private var latestPage: Int? = null

    init {
        if (datasetId.isNotBlank()) loadBootstrap()
    }

    fun loadBootstrap() {
        if (datasetId.isBlank() || _uiState.value.bootstrapLoading) return
        _uiState.update { it.copy(bootstrapLoading = true, bootstrapError = null) }
        viewModelScope.launch {
            when (val result = repository.getDatasetMapBootstrapV3(datasetId)) {
                is ApiResult.Success -> _uiState.update {
                    if (result.data.datasetId == datasetId)
                        it.copy(bootstrapLoading = false, bootstrap = result.data)
                    else it.copy(bootstrapLoading = false, bootstrapError = "محدوده متعلق به این فایل نیست.")
                }
                is ApiResult.Error -> _uiState.update { it.copy(bootstrapLoading = false, bootstrapError = result.message) }
            }
        }
    }

    fun restoredCamera(): MapViewportState? = latestViewport

    fun recordCamera(viewport: MapViewportState) {
        if(viewportRequestKey(viewport, emptyMap(), null)==null)return
        if(latestViewport==viewport)return
        latestViewport=viewport
        savedStateHandle["mapV3Camera"]=encodeMapCamera(viewport)
    }

    fun loadViewport(viewport: MapViewportState, filters: Map<String, String> = emptyMap()) =
        requestViewport(viewport, filters, null, false)

    fun refreshViewport(filters: Map<String,String>) {
        latestViewport?.let { requestViewport(it, filters, null, true) }
    }

    fun requestPointPage(page: Int) {
        val data = _uiState.value.viewportData ?: return
        if (page !in 0 until data.pageCount) return
        latestViewport?.let { requestViewport(it, latestFilters, page, true) }
    }

    fun returnToClusters() {
        latestViewport?.let { requestViewport(it, latestFilters, null, true) }
    }

    fun retryViewport() {
        latestViewport?.let { requestViewport(it, latestFilters, latestPage, true) }
    }

    fun suspendViewport() {
        viewportGeneration++
        viewportJob?.cancel()
        lastKey = null
        requestedViewport=null
        _uiState.update { it.copy(viewportLoading = false) }
    }

    private fun requestViewport(viewport: MapViewportState, filters: Map<String,String>, page: Int?, force: Boolean) {
        if (datasetId.isBlank()) return
        val key = viewportRequestKey(viewport, filters, page) ?: return
        val cleanFilters = filters.filterKeys { it != "bbox" && it != "zoom" && it != "page_points" }.toMap()
        val previous = lastKey
        // A fixed geographic selection is independent of pan; only grid zoom changes it.
        recordCamera(viewport)
        // Camera changes reset explicit point paging; duplicate layout/zoom callbacks do not.
        if (!force && previous != null && previous.filters == key.filters &&
            (previous.camera == key.camera || sameStableViewport(requestedViewport,viewport,geoFromQuery(cleanFilters["geo_shape"])!=null))) return
        val filterChanged = latestFilters != cleanFilters || latestPage != page
        latestFilters = cleanFilters
        latestPage = page
        lastKey = key
        requestedViewport=viewport
        val generation = ++viewportGeneration
        viewportJob?.cancel()
        _uiState.update { it.copy(viewportData = if (filterChanged) null else it.viewportData,
            viewportLoading = true, viewportError = null, viewportFilters = cleanFilters, viewportExplicitPage = page != null) }
        viewportJob = viewModelScope.launch {
            delay(120)
            val params = cleanFilters + viewport.toV3QueryParams() +
                (page?.let { mapOf("page_points" to it.toString()) } ?: emptyMap())
            val result = withTimeoutOrNull(25000L){repository.getDatasetMapV3(datasetId, params)}
                ?: ApiResult.Error("زمان دریافت محدوده به پایان رسید؛ دوباره تلاش کنید.")
            if (generation != viewportGeneration) return@launch
            _uiState.update {
                when (result) {
                    is ApiResult.Success -> if (matchesAtlasResponse(result.data, cleanFilters["atlas_layer"] ?: "markers", page,
                        geoFromQuery(cleanFilters["geo_shape"])?.kind?.wire ?: "viewport"))
                        it.copy(viewportData = result.data, viewportLoading = false)
                    else it.copy(viewportData = null, viewportLoading = false, viewportError = "پاسخ لایه نقشه با درخواست هماهنگ نیست.")
                    is ApiResult.Error -> it.copy(viewportLoading = false, viewportError = result.message)
                }
            }
        }
    }

    fun load() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = it.mapData == null && !it.isRefreshing,
                    error = null,
                )
            }
            when (val result = repository.getDatasetMap(datasetId)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(mapData = result.data, isLoading = false, isRefreshing = false)
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoading = false, isRefreshing = false, error = result.message)
                }
            }
        }
    }

    fun refresh() {
        _uiState.update { it.copy(isRefreshing = true) }
        load()
    }
}
