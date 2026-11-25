package ir.divarfiling.mobile.feature.tools

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.divarfiling.mobile.core.network.GeoToolAccessibilityDto
import ir.divarfiling.mobile.core.network.GeoToolsRequest
import ir.divarfiling.mobile.core.network.PropertyGeoReverseResultDto
import ir.divarfiling.mobile.data.repository.ApiResult
import ir.divarfiling.mobile.data.repository.DealsRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class GeoToolsState(
    val latitude: Double? = null,
    val longitude: Double? = null,
    val radiusM: Int = 1000,
    val access: GeoToolAccessibilityDto? = null,
    val address: PropertyGeoReverseResultDto? = null,
    val accessLoading: Boolean = false,
    val addressLoading: Boolean = false,
    val accessError: String? = null,
    val addressError: String? = null,
)

@HiltViewModel
class GeoToolsViewModel @Inject constructor(
    private val repository: DealsRepository,
) : ViewModel() {
    private val mutable = MutableStateFlow(GeoToolsState())
    val state = mutable.asStateFlow()
    private var accessJob: Job? = null
    private var addressJob: Job? = null
    private var selectionGeneration = 0
    private var accessGeneration = 0

    fun selectLocation(lat: Double, lng: Double) {
        if (lat !in -90.0..90.0 || lng !in -180.0..180.0 || (lat == 0.0 && lng == 0.0)) return
        selectionGeneration++
        accessGeneration++
        accessJob?.cancel()
        addressJob?.cancel()
        mutable.update { GeoToolsState(latitude = lat, longitude = lng, radiusM = it.radiusM) }
        analyzeAccess()
        analyzeAddress()
    }

    fun selectRadius(radius: Int) {
        if (radius !in listOf(500, 1000, 2000, 3000) || radius == mutable.value.radiusM) return
        accessGeneration++
        accessJob?.cancel()
        mutable.update { it.copy(radiusM = radius, access = null, accessLoading = false, accessError = null) }
        analyzeAccess()
    }

    private fun request(): GeoToolsRequest? {
        val s = mutable.value
        return GeoToolsRequest(s.latitude ?: return null, s.longitude ?: return null, s.radiusM)
    }

    fun analyzeAccess() {
        val request = request() ?: return
        if (mutable.value.accessLoading) return
        val generation = ++accessGeneration
        mutable.update { it.copy(accessLoading = true, accessError = null) }
        accessJob = viewModelScope.launch {
            val result = repository.geoToolAccessibility(request)
            if (generation != accessGeneration) return@launch
            when (result) {
                is ApiResult.Success -> mutable.update { it.copy(access = result.data, accessLoading = false) }
                is ApiResult.Error -> mutable.update { it.copy(accessLoading = false, accessError = result.message) }
            }
        }
    }

    fun analyzeAddress() {
        val request = request() ?: return
        if (mutable.value.addressLoading) return
        val generation = selectionGeneration
        mutable.update { it.copy(addressLoading = true, addressError = null) }
        addressJob = viewModelScope.launch {
            val result = repository.geoToolReverse(request)
            if (generation != selectionGeneration) return@launch
            when (result) {
                is ApiResult.Success -> mutable.update { it.copy(address = result.data, addressLoading = false) }
                is ApiResult.Error -> mutable.update { it.copy(addressLoading = false, addressError = result.message) }
            }
        }
    }
}
