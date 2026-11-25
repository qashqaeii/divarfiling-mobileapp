package ir.divarfiling.mobile.feature.marketplace

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.divarfiling.mobile.core.network.*
import ir.divarfiling.mobile.data.repository.ApiResult
import ir.divarfiling.mobile.data.repository.MarketplaceLeadRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LeadInboxState(
    val rows: List<MarketplaceLead> = emptyList(),
    val matches: List<MarketplaceBuyerMatch> = emptyList(),
    val total: Int = 0,
    val newCount: Int = 0,
    val allCount: Int = 0,
    val matchTotal: Int = 0,
    val propertyTitle: String = "",
    val page: Int = 1,
    val matchPage: Int = 1,
    val hasMore: Boolean = false,
    val matchesMore: Boolean = false,
    val loading: Boolean = false,
    val matching: Boolean = false,
    val busy: Boolean = false,
    val status: String = "",
    val source: String = "",
    val query: String = "",
    val error: String? = null,
    val matchError: String? = null,
    val notice: String? = null,
    val selected: MarketplaceLead? = null,
    val detailLoading: Boolean = false,
    val advisors: List<MarketplaceAdvisor> = emptyList(),
    val advisorsLoading: Boolean = false,
    val advisorError: String? = null,
)

@HiltViewModel
class MarketplaceLeadViewModel @Inject constructor(private val repository: MarketplaceLeadRepository, savedState: SavedStateHandle) : ViewModel() {
    val propertyId = savedState.get<Long>("propertyId")?.takeIf { it > 0 }
    val showMatchesInitially = propertyId != null && savedState.get<Boolean>("matches") == true
    private val mutable = MutableStateFlow(LeadInboxState())
    val state = mutable.asStateFlow()
    private var inboxJob: Job? = null
    private var matchJob: Job? = null
    private var advisorJob: Job? = null
    private var detailJob: Job? = null
    init { refresh() }

    fun refresh() { load(); if (propertyId != null) loadMatches() }

    fun filters(status: String = mutable.value.status, source: String = mutable.value.source, query: String = mutable.value.query) {
        mutable.update { it.copy(status = status, source = source, query = query.trim()) }
        load()
    }

    fun load(append: Boolean = false) {
        val s = mutable.value
        if (append && (!s.hasMore || s.loading)) return
        inboxJob?.cancel()
        val page = if (append) s.page + 1 else 1
        mutable.update { it.copy(loading = true, error = null, rows = if (append) it.rows else emptyList(), hasMore = append && it.hasMore) }
        inboxJob = viewModelScope.launch {
            when (val r = repository.inbox(page, s.status, s.source, s.query, propertyId)) {
                is ApiResult.Success -> mutable.update {
                    it.copy(rows = if (append) (it.rows + r.data.items).distinctBy { row -> row.key } else r.data.items,
                        total = r.data.total, newCount = r.data.newCount, allCount = r.data.allCount,
                        page = r.data.page, hasMore = r.data.hasMore, loading = false)
                }
                is ApiResult.Error -> mutable.update { it.copy(loading = false, error = r.message) }
            }
        }
    }

    fun loadMatches(append: Boolean = false) {
        val id = propertyId ?: return
        val s = mutable.value
        if (append && (!s.matchesMore || s.matching)) return
        matchJob?.cancel()
        val page = if (append) s.matchPage + 1 else 1
        mutable.update { it.copy(matching = true, matchError = null, matches = if (append) it.matches else emptyList(), matchesMore = append && it.matchesMore) }
        matchJob = viewModelScope.launch {
            when (val r = repository.matches(id, page)) {
                is ApiResult.Success -> mutable.update {
                    it.copy(matches = if (append) (it.matches + r.data.items).distinctBy { row -> row.id } else r.data.items,
                        matchTotal = r.data.total, matchPage = r.data.page, matchesMore = r.data.hasMore,
                        propertyTitle = r.data.propertyTitle, matching = false)
                }
                is ApiResult.Error -> mutable.update { it.copy(matching = false, matchError = r.message) }
            }
        }
    }

    fun open(lead: MarketplaceLead) {
        detailJob?.cancel()
        mutable.update { it.copy(selected = lead, advisors = emptyList(), advisorError = null, detailLoading = true) }
        detailJob = viewModelScope.launch {
            when (val r = repository.detail(lead)) {
                is ApiResult.Success -> mutable.update { if (it.selected?.key == lead.key) it.copy(selected = r.data, detailLoading = false) else it }
                is ApiResult.Error -> mutable.update { if (it.selected?.key == lead.key) it.copy(advisorError = r.message, detailLoading = false) else it }
            }
        }
    }
    fun close() {
        if (!mutable.value.busy) { advisorJob?.cancel(); detailJob?.cancel(); mutable.update { it.copy(selected = null, advisorsLoading = false, detailLoading = false) } }
    }
    fun loadAdvisors() {
        if (mutable.value.selected?.canAssign != true) return
        advisorJob?.cancel()
        mutable.update { it.copy(advisorsLoading = true, advisorError = null) }
        advisorJob = viewModelScope.launch {
            when (val r = repository.advisors()) {
                is ApiResult.Success -> mutable.update { it.copy(advisorsLoading = false, advisors = r.data.items) }
                is ApiResult.Error -> mutable.update { it.copy(advisorsLoading = false, advisorError = r.message) }
            }
        }
    }

    fun action(action: MarketplaceLeadAction) {
        val s = mutable.value
        val lead = s.selected ?: return
        if (s.busy || s.detailLoading) return
        mutable.update { it.copy(busy = true, notice = null, advisorError = null) }
        viewModelScope.launch {
            when (val r = repository.action(lead, action)) {
                is ApiResult.Success -> {
                    mutable.update { it.copy(busy = false, selected = r.data, notice = "تغییرات ثبت شد.", rows = it.rows.map { row -> if (row.key == r.data.key) r.data else row }) }
                    load()
                }
                is ApiResult.Error -> mutable.update { it.copy(busy = false, advisorError = r.message) }
            }
        }
    }
    fun clearNotice() { mutable.update { it.copy(notice = null) } }
}
