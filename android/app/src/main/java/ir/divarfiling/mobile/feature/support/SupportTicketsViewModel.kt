package ir.divarfiling.mobile.feature.support

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.divarfiling.mobile.core.network.SupportTicketCreateRequest
import ir.divarfiling.mobile.core.network.SupportTicketDto
import ir.divarfiling.mobile.core.network.SupportTicketStatsDto
import ir.divarfiling.mobile.data.repository.ApiResult
import ir.divarfiling.mobile.data.repository.WorkspaceExtrasRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SupportTicketsUiState(
    val tickets: List<SupportTicketDto> = emptyList(),
    val stats: SupportTicketStatsDto = SupportTicketStatsDto(),
    val total: Int = 0,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isSubmitting: Boolean = false,
    val showCreateDialog: Boolean = false,
    val searchQuery: String = "",
    val statusFilter: SupportTicketFilter = SupportTicketFilter.All,
    val subject: String = "",
    val body: String = "",
    val category: String = "other",
    val priority: String = "normal",
    val error: String? = null,
    val successMessage: String? = null,
    val navigateToTicketId: Long? = null,
)

@HiltViewModel
class SupportTicketsViewModel @Inject constructor(
    private val repository: WorkspaceExtrasRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(SupportTicketsUiState())
    val uiState: StateFlow<SupportTicketsUiState> = _uiState.asStateFlow()
    private var searchJob: Job? = null
    private var loadJob: Job? = null

    init { load() }

    fun load() {
        loadJob?.cancel()
        val state = _uiState.value
        loadJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = !it.isRefreshing,
                    error = null,
                )
            }
            when (
                val result = repository.getSupportTickets(
                    status = state.statusFilter.apiStatusParam(),
                    query = state.searchQuery.trim().ifBlank { null },
                )
            ) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(
                        tickets = result.data.tickets,
                        stats = result.data.stats,
                        total = result.data.total,
                        isLoading = false,
                        isRefreshing = false,
                    )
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

    fun onSearchChange(value: String) {
        searchJob?.cancel()
        // Cancel in-flight results immediately, not after the debounce window.
        loadJob?.cancel()
        _uiState.update {
            it.copy(searchQuery = value, isLoading = true, error = null)
        }
        searchJob = viewModelScope.launch {
            delay(400)
            load()
        }
    }

    fun onStatusFilterChange(filter: SupportTicketFilter) {
        if (_uiState.value.statusFilter == filter) return
        searchJob?.cancel()
        _uiState.update { it.copy(statusFilter = filter) }
        load()
    }

    fun toggleCreateDialog(show: Boolean) = _uiState.update {
        if (it.isSubmitting) it else it.copy(
            showCreateDialog = show,
            subject = if (!show) "" else it.subject,
            body = if (!show) "" else it.body,
            category = if (!show) "other" else it.category,
            priority = if (!show) "normal" else it.priority,
            error = null,
        )
    }

    fun onSubjectChange(value: String) = _uiState.update { it.copy(subject = value) }
    fun onBodyChange(value: String) = _uiState.update { it.copy(body = value) }
    fun onCategoryChange(value: String) = _uiState.update { it.copy(category = value) }
    fun onPriorityChange(value: String) = _uiState.update { it.copy(priority = value) }

    fun createTicket() {
        if (_uiState.value.isSubmitting) return
        val subject = _uiState.value.subject.trim()
        val body = _uiState.value.body.trim()
        if (subject.isBlank() || body.isBlank()) {
            _uiState.update { it.copy(error = "موضوع و متن الزامی است") }
            return
        }
        if (body.length < 10) {
            _uiState.update { it.copy(error = "متن درخواست باید حداقل ۱۰ کاراکتر باشد") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, error = null) }
            when (
                val result = repository.createSupportTicket(
                    SupportTicketCreateRequest(
                        subject = subject,
                        body = body,
                        category = _uiState.value.category,
                        priority = _uiState.value.priority,
                    ),
                )
            ) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        showCreateDialog = false,
                        subject = "",
                        body = "",
                        category = "other",
                        priority = "normal",
                        navigateToTicketId = result.data.id,
                    )
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isSubmitting = false, error = result.message)
                }
            }
            if (_uiState.value.error == null) load()
        }
    }

    fun consumeNavigation() = _uiState.update { it.copy(navigateToTicketId = null) }

    fun clearMessage() = _uiState.update { it.copy(error = null, successMessage = null) }
}
