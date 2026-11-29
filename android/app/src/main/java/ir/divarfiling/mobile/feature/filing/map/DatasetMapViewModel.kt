package ir.divarfiling.mobile.feature.filing.map

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.divarfiling.mobile.core.network.DatasetMapData
import ir.divarfiling.mobile.core.network.DatasetMapV3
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
    val viewportData: DatasetMapV3? = null,
    val viewportLoading: Boolean = false,
    val viewportError: String? = null,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class DatasetMapViewModel @Inject constructor(
    private val repository: FilingRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val datasetId: String = savedStateHandle.get<String>("datasetId").orEmpty()
    private val _uiState = MutableStateFlow(DatasetMapUiState(datasetId = datasetId))
    val uiState: StateFlow<DatasetMapUiState> = _uiState.asStateFlow()

    private var viewportJob: Job? = null
    private var viewportGeneration = 0

    init {
        if (datasetId.isNotBlank()) load()
    }

    // V3 state is ready for the native renderer. The legacy map is not fed
    // partial pages of points or cells until the renderer supports both modes.
    fun loadViewport(viewport: MapViewportState, filters: Map<String, String> = emptyMap()) {
        if (datasetId.isBlank()) return
        val params = try {
            filters + viewport.toV3QueryParams()
        } catch (_: IllegalArgumentException) {
            viewportGeneration++
            viewportJob?.cancel()
            _uiState.update { it.copy(viewportLoading = false, viewportError = "محدوده نقشه نامعتبر است.") }
            return
        }
        val generation = ++viewportGeneration
        viewportJob?.cancel()
        _uiState.update { it.copy(viewportLoading = true, viewportError = null) }
        viewportJob = viewModelScope.launch {
            val result = repository.getDatasetMapV3(datasetId, params)
            if (generation != viewportGeneration) return@launch
            _uiState.update {
                when (result) {
                    is ApiResult.Success -> it.copy(viewportData = result.data, viewportLoading = false)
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
