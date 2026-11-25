package ir.divarfiling.mobile.feature.marketplace

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.divarfiling.mobile.core.network.*
import ir.divarfiling.mobile.data.repository.ApiResult
import ir.divarfiling.mobile.data.repository.MarketplacePublisherRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PublisherUiState(
    val propertyId: Long? = null,
    val property: MarketplaceState? = null,
    val selectedIds: List<Long> = emptyList(),
    val preview: MarketplacePreview? = null,
    val bulkResult: MarketplaceBulkResult? = null,
    val sheetVisible: Boolean = false,
    val loading: Boolean = false,
    val submitting: Boolean = false,
    val error: String? = null,
    val revision: Int = 0,
    val success: String? = null,
    val stats: MarketplaceStats? = null,
    val rows: List<MarketplacePublisherRow> = emptyList(),
    val page: Int = 1,
    val hasMore: Boolean = false,
    val total: Int = 0,
    val filter: String = "",
    val query: String = "",
    val dashboardLoading: Boolean = false,
    val dashboardError: String? = null,
)

@HiltViewModel
class MarketplacePublisherViewModel @Inject constructor(private val repository: MarketplacePublisherRepository) : ViewModel() {
    private val mutable = MutableStateFlow(PublisherUiState())
    val state = mutable.asStateFlow()
    private var sheetJob: Job? = null
    private var listJob: Job? = null
    private var statsJob: Job? = null

    fun openProperty(id: Long) {
        if (mutable.value.submitting) return
        sheetJob?.cancel()
        mutable.update { it.copy(propertyId = id, property = null, selectedIds = emptyList(), preview = null,
            bulkResult = null, sheetVisible = true, success = null, loading = true, error = null) }
        sheetJob = viewModelScope.launch {
            when (val result = repository.property(id)) {
                is ApiResult.Success -> mutable.update { it.copy(property = result.data.state, loading = false) }
                is ApiResult.Error -> mutable.update { it.copy(error = result.message, loading = false) }
            }
        }
    }

    fun openBulk(ids: Collection<Long>) {
        if (mutable.value.submitting || ids.isEmpty()) return
        sheetJob?.cancel()
        val unique = ids.distinct()
        mutable.update { it.copy(propertyId = null, property = null, selectedIds = unique, preview = null,
            bulkResult = null, sheetVisible = true, success = null, loading = unique.size <= 100,
            error = if (unique.size > 100) "حداکثر ۱۰۰ فایل را انتخاب کنید." else null) }
        if (unique.size > 100) return
        sheetJob = viewModelScope.launch {
            when (val result = repository.preview(unique)) {
                is ApiResult.Success -> mutable.update { it.copy(preview = result.data, loading = false) }
                is ApiResult.Error -> mutable.update { it.copy(error = result.message, loading = false) }
            }
        }
    }

    fun retry() {
        val s = mutable.value
        s.propertyId?.let { openProperty(it) } ?: openBulk(s.selectedIds)
    }

    fun close() {
        if (mutable.value.submitting) return
        sheetJob?.cancel()
        mutable.update { it.copy(sheetVisible = false, loading = false, error = null) }
    }

    fun submit(action: String, days: Int, nearby: Boolean, consent: Boolean) {
        val s = mutable.value
        if (s.loading || s.submitting || !s.sheetVisible) return
        val property = s.property
        val id = s.propertyId
        if (id != null && (property == null || property.suspended ||
                (action == "update" && (property.listingId == null || !consent)) ||
                (action != "pause" && action != "update" && (!property.eligible || !consent)))) return
        val eligibleIds = s.preview?.items.orEmpty().filter { it.eligible }.map { it.propertyId }
        if (action !in setOf("publish", "renew", "pause", "update")) return
        if (id == null && (!consent || eligibleIds.isEmpty() || s.bulkResult != null)) return
        mutable.update { it.copy(submitting = true, error = null, success = null) }
        sheetJob = viewModelScope.launch {
            if (id != null) {
                val body = MarketplaceRequest(action, days, nearby, consent)
                val result = if (action == "publish") repository.publish(id, body) else repository.manage(id, body)
                when (result) {
                    is ApiResult.Success -> mutable.update {
                        it.copy(property = result.data.state, submitting = false, revision = it.revision + 1,
                            success = when (action) { "pause" -> "انتشار متوقف شد"; "update" -> "تنظیمات ذخیره شد"; "renew" -> "اعتبار انتشار به‌روز شد"; else -> "ملک در بازار منتشر شد" })
                    }
                    is ApiResult.Error -> mutable.update { it.copy(submitting = false, error = result.message) }
                }
            } else {
                when (val result = repository.bulk(MarketplaceRequest("publish", days, nearby, consent, eligibleIds))) {
                    is ApiResult.Success -> mutable.update {
                        it.copy(bulkResult = result.data, submitting = false, revision = it.revision + 1)
                    }
                    is ApiResult.Error -> mutable.update { it.copy(submitting = false, error = result.message) }
                }
            }
        }
    }

    fun refreshDashboard() {
        statsJob?.cancel()
        statsJob = viewModelScope.launch {
            when (val result = repository.stats()) {
                is ApiResult.Success -> mutable.update { it.copy(stats = result.data.stats) }
                is ApiResult.Error -> mutable.update { it.copy(dashboardError = result.message) }
            }
        }
        loadRows(false)
    }

    fun filter(status: String) {
        mutable.update { it.copy(filter = status) }
        loadRows(false)
    }

    fun search(query: String) {
        mutable.update { it.copy(query = query) }
        loadRows(false)
    }

    fun more() = loadRows(true)

    private fun loadRows(append: Boolean) {
        val s = mutable.value
        if (append && (s.dashboardLoading || !s.hasMore)) return
        listJob?.cancel()
        val next = if (append) s.page + 1 else 1
        mutable.update { it.copy(dashboardLoading = true, dashboardError = null,
            rows = if (append) it.rows else emptyList(), hasMore = if (append) it.hasMore else false) }
        listJob = viewModelScope.launch {
            when (val result = repository.listings(next, s.filter, s.query)) {
                is ApiResult.Success -> mutable.update {
                    it.copy(rows = if (append) (it.rows + result.data.items).distinctBy { row -> row.id } else result.data.items,
                        page = result.data.page, total = result.data.total, hasMore = result.data.hasMore, dashboardLoading = false)
                }
                is ApiResult.Error -> mutable.update { it.copy(dashboardLoading = false, dashboardError = result.message) }
            }
        }
    }
}
