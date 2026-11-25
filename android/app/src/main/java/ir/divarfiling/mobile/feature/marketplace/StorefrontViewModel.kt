package ir.divarfiling.mobile.feature.marketplace

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.divarfiling.mobile.core.network.*
import ir.divarfiling.mobile.data.repository.ApiResult
import ir.divarfiling.mobile.data.repository.StorefrontRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class StorefrontState(
    val kind: String = "consultant",
    val profile: StorefrontProfile? = null,
    val loading: Boolean = true,
    val busy: Boolean = false,
    val error: String? = null,
    val message: String? = null,
    val rows: List<StorefrontLead> = emptyList(),
    val inboxLoading: Boolean = false,
    val inboxError: String? = null,
    val page: Int = 1,
    val total: Int = 0,
    val hasMore: Boolean = false,
    val filter: String = "",
    val query: String = "",
    val leadBusy: Long? = null,
)

@HiltViewModel
class StorefrontViewModel @Inject constructor(private val repository: StorefrontRepository, savedStateHandle: SavedStateHandle) : ViewModel() {
    private val mutable = MutableStateFlow(StorefrontState())
    val state = mutable.asStateFlow()
    private var profileJob: Job? = null
    private var inboxJob: Job? = null

    init { selectKind(savedStateHandle.get<String>("kind")?.takeIf { it == "agency" } ?: "consultant") }

    fun selectKind(kind: String) {
        if (kind !in listOf("consultant", "agency") || mutable.value.busy || mutable.value.leadBusy != null) return
        profileJob?.cancel()
        inboxJob?.cancel()
        mutable.value = StorefrontState(kind = kind)
        refreshProfile()
        loadInbox()
    }

    fun refreshProfile() {
        val s = mutable.value
        if (s.busy) return
        profileJob?.cancel()
        mutable.update { it.copy(loading = true, error = null) }
        profileJob = viewModelScope.launch {
            when (val result = repository.profile(s.kind)) {
                is ApiResult.Success -> mutable.update { it.copy(profile = result.data, loading = false) }
                is ApiResult.Error -> mutable.update { it.copy(error = result.message, loading = false) }
            }
        }
    }

    fun save(body: StorefrontPatch) = mutate("تنظیمات ویترین ذخیره شد") { repository.save(it, body) }
    fun upload(uri: Uri) = mutate("تصویر کاور به‌روز شد") { repository.uploadCover(it, uri) }
    fun uploadIdentity(uri: Uri) = mutate("تصویر هویت به‌روز شد") { repository.uploadCover(it, uri, identity = true) }
    fun deleteIdentity() = mutate("تصویر اختصاصی حذف شد") { repository.deleteIdentity(it) }
    fun deleteCover() = mutate("کاور حذف شد") { repository.deleteCover(it) }

    private fun mutate(message: String, block: suspend (String) -> ApiResult<StorefrontProfile>) {
        val s = mutable.value
        if (s.busy || s.loading || s.profile == null) return
        mutable.update { it.copy(busy = true, error = null, message = null) }
        viewModelScope.launch {
            when (val result = block(s.kind)) {
                is ApiResult.Success -> mutable.update { it.copy(profile = result.data, busy = false, message = message) }
                is ApiResult.Error -> mutable.update { it.copy(error = result.message, busy = false) }
            }
        }
    }

    fun showCopied() { mutable.update { it.copy(message = "لینک ویترین کپی شد") } }

    fun clearMessage() { mutable.update { it.copy(message = null) } }

    fun filter(status: String) {
        mutable.update { it.copy(filter = status) }
        loadInbox()
    }

    fun search(query: String) {
        mutable.update { it.copy(query = query.trim()) }
        loadInbox()
    }

    fun loadInbox(append: Boolean = false) {
        val s = mutable.value
        if (append && (s.inboxLoading || !s.hasMore)) return
        inboxJob?.cancel()
        val page = if (append) s.page + 1 else 1
        mutable.update { it.copy(inboxLoading = true, inboxError = null,
            rows = if (append) it.rows else emptyList(), hasMore = append && it.hasMore) }
        inboxJob = viewModelScope.launch {
            when (val result = repository.inbox(s.kind, page, s.filter, s.query)) {
                is ApiResult.Success -> mutable.update {
                    it.copy(rows = if (append) (it.rows + result.data.items).distinctBy { row -> row.id } else result.data.items,
                        page = result.data.page, total = result.data.total, hasMore = result.data.hasMore, inboxLoading = false)
                }
                is ApiResult.Error -> mutable.update { it.copy(inboxError = result.message, inboxLoading = false) }
            }
        }
    }

    fun changeLead(lead: StorefrontLead) {
        val s = mutable.value
        if (s.leadBusy != null || s.busy) return
        mutable.update { it.copy(leadBusy = lead.id, inboxError = null) }
        viewModelScope.launch {
            val status = if (lead.status == "جدید") "پیگیری‌شده" else "جدید"
            when (val result = repository.updateLead(s.kind, lead.id, status)) {
                is ApiResult.Success -> {
                    mutable.update { it.copy(leadBusy = null, rows = it.rows.map { row -> if (row.id == lead.id) result.data else row }) }
                    loadInbox()
                    refreshProfile()
                }
                is ApiResult.Error -> mutable.update { it.copy(leadBusy = null, inboxError = result.message) }
            }
        }
    }
}
