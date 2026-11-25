package ir.divarfiling.mobile.feature.filing.insights

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.divarfiling.mobile.core.network.GeoToolsRequest
import ir.divarfiling.mobile.core.network.ListingDto
import ir.divarfiling.mobile.data.repository.ApiResult
import ir.divarfiling.mobile.data.repository.DealsRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ListingGeoComparisonResult(val score: Int? = null, val grade: String? = null,
    val points: Int? = null, val error: String? = null)

@HiltViewModel
class ListingGeoComparisonViewModel @Inject constructor(private val repository: DealsRepository) : ViewModel() {
    private val mutable = MutableStateFlow<Map<String, ListingGeoComparisonResult>>(emptyMap())
    val results = mutable.asStateFlow()
    private val loading = MutableStateFlow(false)
    val busy = loading.asStateFlow()
    private var job: Job? = null
    private var generation = 0

    fun analyze(listings: List<ListingDto>) {
        if (loading.value) return
        val version = ++generation
        val selected = listings.distinctBy { it.token }.take(3)
        mutable.value = emptyMap()
        loading.value = true
        job = viewModelScope.launch {
            try {
                for (listing in selected) {
                    val lat = listing.latitude
                    val lng = listing.longitude
                    val result = if (lat == null || lng == null || lat !in -90.0..90.0 ||
                        lng !in -180.0..180.0 || (lat == 0.0 && lng == 0.0)) {
                        ListingGeoComparisonResult(error = "موقعیت معتبر ندارد")
                    } else when (val response = repository.geoToolAccessibility(GeoToolsRequest(lat, lng, 1000))) {
                        is ApiResult.Success -> ListingGeoComparisonResult(
                            score = response.data.accessibilityScore?.takeIf { it in 0..100 },
                            grade = response.data.accessibilityGradeLabel, points = response.data.totalPois)
                        is ApiResult.Error -> ListingGeoComparisonResult(error = response.message)
                    }
                    if (version != generation) return@launch
                    mutable.update { it + (listing.token to result) }
                }
            } finally {
                if (version == generation) loading.value = false
            }
        }
    }

    fun reset() {
        generation++
        job?.cancel()
        mutable.value = emptyMap()
        loading.value = false
    }
}
