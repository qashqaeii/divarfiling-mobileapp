package ir.divarfiling.mobile.feature.contracts

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.divarfiling.mobile.core.network.ContractAttachmentDto
import ir.divarfiling.mobile.core.network.ContractDetailDto
import ir.divarfiling.mobile.core.network.ContractListItemDto
import ir.divarfiling.mobile.core.network.ContractListStatsDto
import ir.divarfiling.mobile.core.network.ContractTimelineItemDto
import ir.divarfiling.mobile.data.repository.ApiResult
import ir.divarfiling.mobile.data.repository.ContractsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

enum class ContractSummaryTab {
    ALL,
    DRAFT,
    NEEDS_ACTION,
    AWAITING,
    FINALIZED,
}

data class ContractsHomeUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val locked: Boolean = false,
    val stats: ContractListStatsDto = ContractListStatsDto(),
    val items: List<ContractListItemDto> = emptyList(),
    val query: String = "",
    val selectedTab: ContractSummaryTab = ContractSummaryTab.ALL,
    val appliedFilters: ContractSheetFilters = ContractSheetFilters(),
    val draftFilters: ContractSheetFilters = ContractSheetFilters(),
    val showFilterSheet: Boolean = false,
    val error: String? = null,
    val snackbarMessage: String? = null,
    val page: Int = 1,
    val hasMore: Boolean = false,
    val isLoadingMore: Boolean = false,
    val isFilteredEmpty: Boolean = false,
    val resumeContract: ContractListItemDto? = null,
)

@HiltViewModel
class ContractsHomeViewModel @Inject constructor(
    private val repository: ContractsRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(ContractsHomeUiState())
    val uiState: StateFlow<ContractsHomeUiState> = _uiState.asStateFlow()
    private var searchJob: Job? = null
    private var loadJob: Job? = null
    private var moreJob: Job? = null

    init {
        load(refresh = true)
    }

    fun load(refresh: Boolean = false) {
        loadJob?.cancel()
        moreJob?.cancel()
        val state = _uiState.value
        loadJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    // A refresh with no cached items is still a loading state.
                    // Otherwise a fresh contract list briefly looks empty.
                    isLoading = it.items.isEmpty(),
                    isRefreshing = refresh && it.items.isNotEmpty(),
                    error = null,
                    isLoadingMore = false,
                )
            }
            val needsAction = state.selectedTab == ContractSummaryTab.NEEDS_ACTION
            val status = when (state.selectedTab) {
                ContractSummaryTab.DRAFT -> "draft"
                ContractSummaryTab.FINALIZED -> "finalized"
                ContractSummaryTab.AWAITING -> "sent"
                else -> null
            }
            val filters = state.appliedFilters
            when (
                val result = repository.listContracts(
                    query = state.query,
                    status = if (needsAction) null else status,
                    type = filters.contractType,
                    dealLinked = filters.dealLinked,
                    dateFrom = filters.dateFrom.takeIf { it.isNotBlank() }?.let(ContractDateDisplay::filterIso),
                    dateTo = filters.dateTo.takeIf { it.isNotBlank() }?.let(ContractDateDisplay::filterIso),
                    sort = if (needsAction) "needs_action" else filters.sort,
                    needsAction = needsAction,
                    page = 1,
                )
            ) {
                is ApiResult.Success -> {
                    val (data, page) = result.data
                    val filteredEmpty = data.items.isEmpty() &&
                        (state.query.isNotBlank() || filters.activeCount() > 0 || state.selectedTab != ContractSummaryTab.ALL)
                    val resume = data.items.firstOrNull { c ->
                        c.status == "draft" && c.nextAction.nativeTarget.isNotBlank()
                    } ?: data.items.firstOrNull { it.status == "draft" }
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            locked = false,
                            stats = data.stats,
                            items = data.items,
                            page = page.page,
                            hasMore = page.hasMore,
                            isFilteredEmpty = filteredEmpty,
                            resumeContract = if (state.selectedTab == ContractSummaryTab.ALL) resume else null,
                        )
                    }
                }
                is ApiResult.Error -> {
                    val locked = result.code == "CONTRACTS_LICENSE_REQUIRED"
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            locked = locked,
                            error = result.message,
                            items = if (locked) emptyList() else it.items,
                        )
                    }
                }
            }
        }
    }

    /** Same server query parameters for pagination; pages cannot mix across filters. */
    fun loadMore() {
        val state = _uiState.value
        if (state.isLoading || state.isRefreshing || state.isLoadingMore || !state.hasMore) return
        moreJob?.cancel()
        moreJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMore = true) }
            val needsAction = state.selectedTab == ContractSummaryTab.NEEDS_ACTION
            val status = when (state.selectedTab) {
                ContractSummaryTab.DRAFT -> "draft"
                ContractSummaryTab.FINALIZED -> "finalized"
                ContractSummaryTab.AWAITING -> "sent"
                else -> null
            }
            val filters = state.appliedFilters
            when (val result = repository.listContracts(
                query = state.query,
                status = if (needsAction) null else status,
                type = filters.contractType,
                dealLinked = filters.dealLinked,
                dateFrom = filters.dateFrom.takeIf { it.isNotBlank() }?.let(ContractDateDisplay::filterIso),
                dateTo = filters.dateTo.takeIf { it.isNotBlank() }?.let(ContractDateDisplay::filterIso),
                sort = if (needsAction) "needs_action" else filters.sort,
                needsAction = needsAction,
                page = state.page + 1,
            )) {
                is ApiResult.Success -> {
                    val (data, page) = result.data
                    _uiState.update {
                        it.copy(
                            isLoadingMore = false,
                            items = (it.items + data.items).distinctBy { contract -> contract.id },
                            page = page.page,
                            hasMore = page.hasMore,
                        )
                    }
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(
                        isLoadingMore = false,
                        snackbarMessage = "نمایش قراردادهای بیشتر ناموفق بود. دوباره تلاش کنید.",
                    )
                }
            }
        }
    }

    fun resetFiltersAndSearch() {
        searchJob?.cancel()
        _uiState.update {
            it.copy(
                query = "",
                selectedTab = ContractSummaryTab.ALL,
                appliedFilters = ContractSheetFilters(),
                draftFilters = ContractSheetFilters(),
                showFilterSheet = false,
            )
        }
        load(refresh = true)
    }

    fun onQueryChange(value: String) {
        _uiState.update { it.copy(query = value) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(400)
            load(refresh = true)
        }
    }

    fun onTabSelected(tab: ContractSummaryTab) {
        if (_uiState.value.selectedTab == tab) return
        searchJob?.cancel()
        _uiState.update { it.copy(selectedTab = tab) }
        load(refresh = true)
    }

    fun search() = load(refresh = true)

    fun openFilterSheet() {
        _uiState.update { it.copy(showFilterSheet = true, draftFilters = it.appliedFilters) }
    }

    fun closeFilterSheet() = _uiState.update { it.copy(showFilterSheet = false) }

    fun onDraftFiltersChange(value: ContractSheetFilters) = _uiState.update { it.copy(draftFilters = value) }

    fun clearDraftFilters() = _uiState.update { it.copy(draftFilters = ContractSheetFilters()) }

    fun applyFilters() {
        val filters = _uiState.value.draftFilters
        val from = filters.dateFrom.takeIf { it.isNotBlank() }?.let(ContractDateDisplay::filterIso)
        val to = filters.dateTo.takeIf { it.isNotBlank() }?.let(ContractDateDisplay::filterIso)
        if ((filters.dateFrom.isNotBlank() && from == null) ||
            (filters.dateTo.isNotBlank() && to == null) ||
            (from != null && to != null && from > to)
        ) {
            _uiState.update {
                it.copy(snackbarMessage = "بازه تاریخ شمسی معتبر وارد کنید.")
            }
            return
        }
        _uiState.update {
            it.copy(
                appliedFilters = it.draftFilters,
                showFilterSheet = false,
                snackbarMessage = "فیلتر اعمال شد",
            )
        }
        load(refresh = true)
    }

    fun consumeSnackbar() = _uiState.update { it.copy(snackbarMessage = null) }
}

data class ContractDetailUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val detail: ContractDetailDto? = null,
    val timeline: List<ContractTimelineItemDto> = emptyList(),
    val attachments: List<ContractAttachmentDto> = emptyList(),
    val error: String? = null,
    val snackbarMessage: String? = null,
    val snackbarError: String? = null,
    val webBridgeUrl: String? = null,
    val openNativeWizard: Boolean = false,
    val openPdf: Boolean = false,
    val isUploadingAttachment: Boolean = false,
    val attachmentBusyId: Long? = null,
    val isContractActionLoading: Boolean = false,
    val showCancelDialog: Boolean = false,
    val navigateCopiedContractId: Long? = null,
    val openHandover: HandoverNav? = null,
    val openHandoverPdf: HandoverNav? = null,
)

data class HandoverNav(
    val contractId: Long,
    val handoverId: Long,
)

@HiltViewModel
class ContractDetailViewModel @Inject constructor(
    private val repository: ContractsRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val contractId: Long = savedStateHandle.get<Long>("contractId") ?: 0L
    private val _uiState = MutableStateFlow(ContractDetailUiState())
    val uiState: StateFlow<ContractDetailUiState> = _uiState.asStateFlow()

    init {
        if (contractId > 0) refresh(initial = true)
    }

    fun refresh(initial: Boolean = false) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = initial && it.detail == null,
                    isRefreshing = !initial && it.detail != null,
                    error = if (initial) null else it.error,
                )
            }
            loadDetail(replaceError = initial)
        }
    }

    fun refreshInBackground() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true, snackbarError = null) }
            loadDetail(replaceError = false)
        }
    }

    private suspend fun loadDetail(replaceError: Boolean) {
        when (val detail = repository.getDetail(contractId)) {
            is ApiResult.Success -> {
                val timeline = when (val t = repository.getTimeline(contractId)) {
                    is ApiResult.Success -> t.data
                    else -> _uiState.value.timeline
                }
                val attachments = when (val a = repository.getAttachments(contractId)) {
                    is ApiResult.Success -> a.data
                    else -> _uiState.value.attachments
                }
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        detail = detail.data,
                        timeline = timeline,
                        attachments = attachments,
                        error = null,
                    )
                }
            }
            is ApiResult.Error -> _uiState.update {
                it.copy(
                    isLoading = false,
                    isRefreshing = false,
                    error = if (replaceError || it.detail == null) detail.message else it.error,
                    snackbarError = if (it.detail != null) detail.message else null,
                )
            }
        }
    }

    fun onPrimaryAction() {
        val detail = _uiState.value.detail ?: return
        val action = detail.nextAction
        when (action.nativeTarget) {
            "pdf" -> _uiState.update { it.copy(openPdf = true) }
            "wizard" -> _uiState.update { it.copy(openNativeWizard = true) }
            "handover_create" -> startHandover(create = true)
            "handover_wizard" -> {
                val hoId = action.handoverId ?: detail.handover.id
                if (hoId != null && hoId > 0) {
                    _uiState.update { it.copy(openHandover = HandoverNav(contractId, hoId)) }
                } else {
                    startHandover(create = true)
                }
            }
            "bridge" -> openBridge(action.webPath.ifBlank { detail.workspacePaths.wizard })
            else -> {
                if (action.action == "OPEN_WIZARD") {
                    _uiState.update { it.copy(openNativeWizard = true) }
                } else {
                    openBridge(detail.workspacePaths.manage)
                }
            }
        }
    }

    /** Follow the handover's OWN next action, not the contract's unrelated CTA. */
    fun onHandoverAction() {
        val detail = _uiState.value.detail ?: return
        val handover = detail.handover
        val target = handover.nextAction
        val id = handover.id?.takeIf { it > 0 }
        when (target?.nativeTarget) {
            "handover_create" -> startHandover(create = true)
            "pdf" -> {
                if (id != null) {
                    _uiState.update { it.copy(openHandoverPdf = HandoverNav(contractId, id)) }
                } else {
                    _uiState.update { it.copy(snackbarError = "شناسه صورت‌جلسه تحویل مشخص نیست.") }
                }
            }
            "handover_wizard" -> {
                if (id != null) {
                    _uiState.update { it.copy(openHandover = HandoverNav(contractId, id)) }
                } else startHandover(create = true)
            }
            "bridge" -> openBridge(target.webPath)
            else -> {
                if (!handover.exists) startHandover(create = true)
                else if (id != null) {
                    _uiState.update { it.copy(openHandover = HandoverNav(contractId, id)) }
                } else {
                    _uiState.update { it.copy(snackbarError = "شناسه صورت‌جلسه تحویل مشخص نیست.") }
                }
            }
        }
    }

    fun consumeOpenHandoverPdf() = _uiState.update { it.copy(openHandoverPdf = null) }

    fun openClausesEditor() {
        val detail = _uiState.value.detail ?: return
        if (detail.status == "draft" && detail.canEditClauses) {
            _uiState.update { it.copy(openNativeWizard = true) }
            return
        }
        val path = detail.clausesEditPath.ifBlank { detail.workspacePaths.wizard }
        openBridge(path)
    }

    fun openBridge(path: String) {
        if (path.isBlank()) return
        viewModelScope.launch {
            when (val bridge = repository.createWorkspaceBridge(path)) {
                is ApiResult.Success -> _uiState.update { it.copy(webBridgeUrl = bridge.data.bridgeUrl) }
                is ApiResult.Error -> _uiState.update { it.copy(snackbarError = bridge.message) }
            }
        }
    }

    fun consumeWebBridge() = _uiState.update { it.copy(webBridgeUrl = null) }

    fun consumeOpenNativeWizard() = _uiState.update { it.copy(openNativeWizard = false) }

    fun consumeOpenPdf() = _uiState.update { it.copy(openPdf = false) }

    fun consumeSnackbar() = _uiState.update { it.copy(snackbarMessage = null, snackbarError = null) }

    fun uploadAttachment(uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(isUploadingAttachment = true, snackbarError = null) }
            when (val result = repository.uploadAttachment(contractId, uri, title = "")) {
                is ApiResult.Success -> {
                    refreshInBackground()
                    _uiState.update { it.copy(snackbarMessage = "پیوست آپلود شد") }
                }
                is ApiResult.Error -> _uiState.update { it.copy(snackbarError = result.message) }
            }
            _uiState.update { it.copy(isUploadingAttachment = false) }
        }
    }

    fun showMessage(message: String) = _uiState.update { it.copy(snackbarMessage = message) }

    fun showCancelDialog() = _uiState.update { it.copy(showCancelDialog = true) }

    fun dismissCancelDialog() = _uiState.update { it.copy(showCancelDialog = false) }

    fun cancelContract(reason: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isContractActionLoading = true, showCancelDialog = false) }
            when (val result = repository.contractAction(contractId, "cancel", reason = reason)) {
                is ApiResult.Success -> {
                    refreshInBackground()
                    _uiState.update {
                        it.copy(
                            isContractActionLoading = false,
                            snackbarMessage = "قرارداد لغو شد",
                        )
                    }
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isContractActionLoading = false, snackbarError = result.message)
                }
            }
        }
    }

    fun resendInvitation(invitationId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isContractActionLoading = true) }
            when (val result = repository.contractAction(contractId, "resend_invitation", invitationId = invitationId)) {
                is ApiResult.Success -> {
                    refreshInBackground()
                    _uiState.update {
                        it.copy(isContractActionLoading = false, snackbarMessage = "پیامک مجدداً ارسال شد")
                    }
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isContractActionLoading = false, snackbarError = result.message)
                }
            }
        }
    }

    fun createNewVersion() {
        viewModelScope.launch {
            _uiState.update { it.copy(isContractActionLoading = true) }
            when (val result = repository.contractAction(contractId, "new_version")) {
                is ApiResult.Success -> {
                    refreshInBackground()
                    _uiState.update {
                        it.copy(
                            isContractActionLoading = false,
                            openNativeWizard = true,
                            snackbarMessage = "نسخه جدید ایجاد شد — ویزارد را تکمیل کنید",
                        )
                    }
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isContractActionLoading = false, snackbarError = result.message)
                }
            }
        }
    }

    fun startHandover(create: Boolean) {
        viewModelScope.launch {
            _uiState.update { it.copy(isContractActionLoading = true) }
            val handoverId = if (create) {
                when (val created = repository.createHandover(contractId)) {
                    is ApiResult.Success -> created.data
                    is ApiResult.Error -> {
                        _uiState.update {
                            it.copy(isContractActionLoading = false, snackbarError = created.message)
                        }
                        return@launch
                    }
                }
            } else {
                _uiState.value.detail?.handover?.id ?: 0L
            }
            _uiState.update {
                it.copy(
                    isContractActionLoading = false,
                    openHandover = HandoverNav(contractId, handoverId),
                )
            }
        }
    }

    fun consumeOpenHandover() = _uiState.update { it.copy(openHandover = null) }

    fun copyContract() {
        viewModelScope.launch {
            _uiState.update { it.copy(isContractActionLoading = true) }
            when (val result = repository.contractAction(contractId, "copy")) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isContractActionLoading = false,
                            navigateCopiedContractId = result.data.contractId,
                            snackbarMessage = "کپی قرارداد ایجاد شد",
                        )
                    }
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isContractActionLoading = false, snackbarError = result.message)
                }
            }
        }
    }

    fun consumeNavigateCopied() = _uiState.update { it.copy(navigateCopiedContractId = null) }

    fun openAttachment(att: ContractAttachmentDto, onFile: (File, String) -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(attachmentBusyId = att.id) }
            val name = att.title.ifBlank { "attachment_${att.id}" }
            when (val result = repository.downloadAttachment(contractId, att.id, name)) {
                is ApiResult.Success -> onFile(result.data, att.mimeType.ifBlank { "application/octet-stream" })
                is ApiResult.Error -> _uiState.update { it.copy(snackbarError = result.message) }
            }
            _uiState.update { it.copy(attachmentBusyId = null) }
        }
    }
}

data class ContractCreateUiState(
    val contractType: String = "",
    val isSubmitting: Boolean = false,
    val error: String? = null,
    val webBridgeUrl: String? = null,
    val navigateWizardContractId: Long? = null,
)

@HiltViewModel
class ContractCreateViewModel @Inject constructor(
    private val repository: ContractsRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val dealId: Long? = savedStateHandle.get<Long>("dealId")?.takeIf { it > 0 }
    private val _uiState = MutableStateFlow(ContractCreateUiState())
    val uiState: StateFlow<ContractCreateUiState> = _uiState.asStateFlow()

    fun onTypeSelected(type: String) = _uiState.update { it.copy(contractType = type) }

    fun submit() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, error = null) }
            when (val created = repository.createContract(_uiState.value.contractType, dealId)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            navigateWizardContractId = created.data.id,
                        )
                    }
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isSubmitting = false, error = created.message)
                }
            }
        }
    }

    fun consumeWebBridge() = _uiState.update { it.copy(webBridgeUrl = null) }

    fun consumeNavigateWizard() = _uiState.update { it.copy(navigateWizardContractId = null) }
}

data class ContractPdfUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val filePath: String? = null,
    val title: String = "PDF قرارداد",
    val pageCount: Int = 0,
    val snackbarMessage: String? = null,
)

@HiltViewModel
class ContractPdfViewModel @Inject constructor(
    private val repository: ContractsRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val contractId: Long = savedStateHandle.get<Long>("contractId") ?: 0L
    private val handoverId: Long = savedStateHandle.get<Long>("handoverId") ?: 0L
    private val _uiState = MutableStateFlow(
        ContractPdfUiState(title = savedStateHandle.get<String>("title").orEmpty().ifBlank { "PDF قرارداد" }),
    )
    val uiState: StateFlow<ContractPdfUiState> = _uiState.asStateFlow()
    private var cachedFile: File? = null

    init {
        load()
    }

    fun load() {
        if (cachedFile?.exists() == true) {
            _uiState.update { it.copy(isLoading = false, filePath = cachedFile!!.absolutePath) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = if (handoverId > 0) {
                repository.downloadHandoverPdf(contractId, handoverId)
            } else {
                repository.downloadPdf(contractId)
            }
            when (result) {
                is ApiResult.Success -> {
                    cachedFile = result.data
                    _uiState.update {
                        it.copy(isLoading = false, filePath = result.data.absolutePath)
                    }
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoading = false, error = result.message)
                }
            }
        }
    }

    fun pdfFile(): File? = cachedFile

    fun onSaved() = _uiState.update { it.copy(snackbarMessage = "فایل قرارداد ذخیره شد") }

    fun consumeSnackbar() = _uiState.update { it.copy(snackbarMessage = null) }

    fun setPageCount(count: Int) = _uiState.update { it.copy(pageCount = count) }
}
