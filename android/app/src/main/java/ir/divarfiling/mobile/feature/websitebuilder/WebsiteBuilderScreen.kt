package ir.divarfiling.mobile.feature.websitebuilder

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.divarfiling.mobile.core.WorkspaceBridgePaths
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.components.DfDecorIcons
import ir.divarfiling.mobile.core.design.components.DfEmptyState
import ir.divarfiling.mobile.core.design.components.DfEmptyVariant
import ir.divarfiling.mobile.core.design.components.DfHeaderSections
import ir.divarfiling.mobile.core.design.components.DfHubPageHeader
import ir.divarfiling.mobile.core.design.components.DfScreenContainerColor
import ir.divarfiling.mobile.data.repository.ApiResult
import ir.divarfiling.mobile.data.repository.CrmRepository
import ir.divarfiling.mobile.feature.crm.WorkspaceWebScreen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class WebsiteBuilderEntryState(
    val loading: Boolean = true,
    val bridgeUrl: String? = null,
    val error: String? = null,
)

@HiltViewModel
class WebsiteBuilderViewModel @Inject constructor(
    private val crmRepository: CrmRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(WebsiteBuilderEntryState())
    val state = _state.asStateFlow()
    private var request: kotlinx.coroutines.Job? = null

    init { openWorkspace() }

    fun openWorkspace() {
        if (request?.isActive == true) return
        _state.value = WebsiteBuilderEntryState()
        request = viewModelScope.launch {
            when (val result = crmRepository.createWorkspaceBridge(WorkspaceBridgePaths.Destination.WEBSITE_BUILDER)) {
                is ApiResult.Success -> {
                    val url = result.data.bridgeUrl
                    _state.value = if (url.isBlank()) WebsiteBuilderEntryState(loading = false, error = "مسیر ورود نامعتبر است.")
                    else WebsiteBuilderEntryState(loading = false, bridgeUrl = url)
                }
                is ApiResult.Error -> _state.value = WebsiteBuilderEntryState(loading = false, error = result.message)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WebsiteBuilderScreen(
    onBack: () -> Unit,
    viewModel: WebsiteBuilderViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val url = state.bridgeUrl
    if (url != null) {
        WorkspaceWebScreen(
            bridgeUrl = url,
            title = "سایت‌ساز املاک",
            onBack = onBack,
            onFinished = onBack,
            onRetryBridge = viewModel::openWorkspace,
        )
        return
    }
    Scaffold(
        containerColor = DfScreenContainerColor,
        topBar = {
            Column(Modifier.statusBarsPadding()) {
                DfHubPageHeader(
                    title = "سایت‌ساز املاک",
                    subtitle = "ورود به سایت اختصاصی شما",
                    sectionLabel = DfHeaderSections.CRM,
                    titleIconRes = DfDecorIcons.Building,
                    onBack = onBack,
                    showBottomDivider = true,
                )
            }
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
            if (state.loading) {
                CircularProgressIndicator()
            } else {
                DfEmptyState(
                    title = "ورود به سایت‌ساز ناموفق بود",
                    subtitle = state.error ?: "دوباره تلاش کنید.",
                    variant = DfEmptyVariant.Error,
                    actionLabel = "تلاش دوباره",
                    onAction = viewModel::openWorkspace,
                    modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                )
            }
        }
    }
}
