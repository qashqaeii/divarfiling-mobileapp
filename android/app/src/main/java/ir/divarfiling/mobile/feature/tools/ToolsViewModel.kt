package ir.divarfiling.mobile.feature.tools

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.divarfiling.mobile.core.datastore.SessionStore
import ir.divarfiling.mobile.data.repository.ApiResult
import ir.divarfiling.mobile.data.repository.DashboardRepository
import ir.divarfiling.mobile.data.repository.TeamRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ToolsUiState(
    val userName: String = "",
    val notificationBadgeCount: Int = 0,
    val tools: List<SmartTool> = smartToolsCatalog,
    val isRefreshing: Boolean = false,
    val isOpeningMarketTool: Boolean = false,
    val marketBridgeUrl: String? = null,
    val marketToolError: String? = null,
)

@HiltViewModel
class ToolsViewModel @Inject constructor(
    sessionStore: SessionStore,
    private val dashboardRepository: DashboardRepository,
    private val teamRepository: TeamRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(ToolsUiState())
    val uiState: StateFlow<ToolsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            sessionStore.currentUser.collect { user ->
                _uiState.update {
                    it.copy(userName = user?.fullName?.substringBefore(" ") ?: "کاربر")
                }
            }
        }
        viewModelScope.launch {
            refresh()
        }
    }

    /**
     * Django is the source of truth for tools tied to live market datasets.
     * Request the one-time authenticated WebView bridge: never navigate to an
     * unauthenticated URL or replace real market data with made-up calculations.
     */
    fun openMarketTool(id: SmartToolId) {
        if (id.key !in djangoWorkspaceToolKeys ||
            !smartToolsCatalog.any { it.id == id && it.requiresMarketData }
        ) return
        openWorkspaceTool("/workspace/tools/?tool=${id.key}")
    }

    /** Django dataset compare is separate from the 12 tools panel. */
    fun openAdvancedCompare() {
        openWorkspaceTool("/workspace/compare/")
    }

    private fun openWorkspaceTool(path: String) {
        if (_uiState.value.isOpeningMarketTool) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(isOpeningMarketTool = true, marketToolError = null, marketBridgeUrl = null)
            }
            when (val result = teamRepository.createWorkspaceBridge(path)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(isOpeningMarketTool = false, marketBridgeUrl = result.data.bridgeUrl)
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isOpeningMarketTool = false, marketToolError = result.message)
                }
            }
        }
    }

    fun consumeMarketToolNavigation() {
        _uiState.update { it.copy(marketBridgeUrl = null) }
    }

    fun dismissMarketToolError() {
        _uiState.update { it.copy(marketToolError = null) }
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true) }
            when (val result = dashboardRepository.getDashboard()) {
                is ApiResult.Success ->
                    _uiState.update {
                        it.copy(
                            notificationBadgeCount = result.data.notificationsUnread,
                            isRefreshing = false,
                        )
                    }
                is ApiResult.Error -> _uiState.update { it.copy(isRefreshing = false) }
            }
        }
    }
}
