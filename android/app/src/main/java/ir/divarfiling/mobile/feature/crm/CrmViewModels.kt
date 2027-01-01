package ir.divarfiling.mobile.feature.crm

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.divarfiling.mobile.core.export.ExportFormat
import ir.divarfiling.mobile.core.export.ExportShareHelper
import ir.divarfiling.mobile.core.design.FormatUtils
import ir.divarfiling.mobile.core.network.ArchiveKpiDto
import ir.divarfiling.mobile.core.network.ContactDto
import ir.divarfiling.mobile.core.network.TodayData
import ir.divarfiling.mobile.feature.crm.components.ArchiveDueFilter
import ir.divarfiling.mobile.core.datastore.SessionStore
import ir.divarfiling.mobile.core.network.ContactUpdateRequest
import ir.divarfiling.mobile.data.repository.ApiResult
import ir.divarfiling.mobile.data.repository.CrmRepository
import ir.divarfiling.mobile.data.repository.DashboardRepository
import ir.divarfiling.mobile.data.repository.ExportRepository
import ir.divarfiling.mobile.data.repository.ExportSecurityRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import ir.divarfiling.mobile.feature.crm.components.ContactEditBuilderState
import ir.divarfiling.mobile.feature.crm.components.ContactEditMoneyState
import ir.divarfiling.mobile.feature.crm.components.ContactEditPrefsState
import ir.divarfiling.mobile.feature.crm.components.withPropertyTypes
import ir.divarfiling.mobile.core.WorkspaceBridgePaths
import javax.inject.Inject

enum class ContactArchiveScope(val apiValue: String, val label: String) {
    ACTIVE("active", "جاری"),
    ARCHIVED("archived", "بایگانی"),
    ALL("all", "همه"),
}

enum class ContactBulkConfirmAction {
    ARCHIVE,
    RESTORE,
}

data class ContactsUiState(
    val contacts: List<ContactDto> = emptyList(),
    val contactsTotal: Int = 0,
    val archiveScope: ContactArchiveScope = ContactArchiveScope.ACTIVE,
    val query: String = "",
    val statusFilter: String? = null,
    val customerTypeFilter: String? = null,
    val page: Int = 1,
    val hasMore: Boolean = false,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val isSubmitting: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null,
    val showQuickLead: Boolean = false,
    val leadName: String = "",
    val leadPhone: String = "",
    val leadCustomerType: String = "سرنخ",
    val leadGender: String = "male",
    val leadSource: String = "موبایل",
    val leadStatus: String = "جدید",
    val leadPriority: String = "متوسط",
    val leadTags: String = "",
    val leadNotes: String = "",
    val leadEmail: String = "",
    val leadCity: String = "",
    val leadDistrict: String = "",
    val leadJob: String = "",
    val leadCompanyName: String = "",
    val leadNationalId: String = "",
    val leadLeaseDeadline: String = "",
    val leadMoney: ContactEditMoneyState = ContactEditMoneyState(),
    val leadPrefs: ContactEditPrefsState = ContactEditPrefsState(),
    val leadBuilder: ContactEditBuilderState = ContactEditBuilderState(),
    val leadMatchingTolerance: Int = 20,
    val leadActiveChannels: Set<String> = emptySet(),
    val leadSocialLinks: Map<String, String> = emptyMap(),
    val leadDatasetNeighborhoods: List<String> = emptyList(),
    val leadDatasetStreets: List<String> = emptyList(),
    val isExporting: Boolean = false,
    val showExportSheet: Boolean = false,
    val showExportSecuritySheet: Boolean = false,
    val pendingExportFormat: ExportFormat? = null,
    val pendingMatchExport: Boolean = false,
    val pendingExportFilters: Map<String, String> = emptyMap(),
    val exportMessage: String? = null,
    val userName: String = "",
    val notificationBadgeCount: Int = 0,
    val savedFilters: List<ir.divarfiling.mobile.core.network.SavedFilterDto> = emptyList(),
    val activeSavedFilterId: Long? = null,
    val webBridgeUrl: String? = null,
    val selectMode: Boolean = false,
    val selectedContactIds: Set<Long> = emptySet(),
    val showBulkConfirm: Boolean = false,
    val bulkConfirmAction: ContactBulkConfirmAction? = null,
    val bulkConfirmEligibleCount: Int = 0,
    val bulkArchiveReason: String = "",
    val bulkRestoreStatus: String = "",
    val bulkSubmitting: Boolean = false,
    val archiveDueFilter: ArchiveDueFilter = ArchiveDueFilter.ALL,
    val archiveKpi: ArchiveKpiDto? = null,
    val showArchiveDueSheet: Boolean = false,
    val archiveDueTargetId: Long? = null,
    val archiveDueTargetLabel: String = "",
    val archiveDueJalali: String = "",
    val archiveDueSubmitting: Boolean = false,
)

@HiltViewModel
class ContactsViewModel @Inject constructor(
    private val crmRepository: CrmRepository,
    private val exportRepository: ExportRepository,
    private val exportSecurityRepository: ExportSecurityRepository,
    private val sessionStore: SessionStore,
    private val dashboardRepository: DashboardRepository,
    private val extrasRepository: ir.divarfiling.mobile.data.repository.WorkspaceExtrasRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val contactRequests = ContactRequestGate()
    private var listLoadJob: Job? = null
    private val initialCustomerType = savedStateHandle.get<String>("customerType")
        ?.takeIf { it.isNotBlank() }
    private val _uiState = MutableStateFlow(
        ContactsUiState(
            customerTypeFilter = initialCustomerType,
            leadCustomerType = initialCustomerType ?: "سرنخ",
        ),
    )
    val uiState: StateFlow<ContactsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            sessionStore.currentUser.collect { user ->
                _uiState.update {
                    it.copy(userName = user?.fullName?.substringBefore(" ") ?: "کاربر")
                }
            }
        }
        viewModelScope.launch {
            when (val result = dashboardRepository.getDashboard()) {
                is ApiResult.Success ->
                    _uiState.update { it.copy(notificationBadgeCount = result.data.notificationsUnread) }
                is ApiResult.Error -> Unit
            }
        }
        loadSavedFilters()
        load(reset = true)
    }

    fun loadSavedFilters() {
        viewModelScope.launch {
            when (val result = extrasRepository.getSavedFilters(entity = "contacts")) {
                is ApiResult.Success -> _uiState.update { it.copy(savedFilters = result.data) }
                is ApiResult.Error -> Unit
            }
        }
    }

    fun load(reset: Boolean = false, debounceMillis: Long = 0) {
        val state = _uiState.value
        if (!reset && !state.canLoadMoreContacts()) return
        val request = contactRequests.begin(state, reset)
        // Invalidate before canceling: even a non-cooperative old request cannot
        // append results or clear the flags for the new query.
        if (reset) listLoadJob?.cancel()
        _uiState.update {
            it.copy(
                isLoading = reset,
                isLoadingMore = !reset,
                hasMore = if (reset) false else it.hasMore,
                page = if (reset) 1 else it.page,
                error = null,
            )
        }
        listLoadJob = viewModelScope.launch {
            if (debounceMillis > 0) delay(debounceMillis)
            val apiStatus = state.statusFilter?.takeUnless { it == CrmConstants.LEGACY_ARCHIVE_STATUS }
            val archiveScopeParam = when {
                state.statusFilter == CrmConstants.LEGACY_ARCHIVE_STATUS -> ContactArchiveScope.ARCHIVED.apiValue
                state.archiveScope != ContactArchiveScope.ACTIVE -> state.archiveScope.apiValue
                else -> null
            }
            val archiveDueParam = state.archiveDueFilter.apiValue?.takeIf {
                state.archiveScope == ContactArchiveScope.ARCHIVED
            }
            val result = try {
                crmRepository.getContacts(
                    query = request.query,
                    page = request.page,
                    status = apiStatus,
                    customerType = state.customerTypeFilter,
                    archiveScope = archiveScopeParam,
                    archiveDue = archiveDueParam,
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                ApiResult.Error("خطا در دریافت مخاطبین؛ دوباره تلاش کنید")
            }
            if (!contactRequests.accepts(request, _uiState.value)) return@launch
            when (result) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            contacts = mergeContactPages(
                                if (reset) emptyList() else it.contacts, result.data.items,
                            ),
                            contactsTotal = result.data.total,
                            page = request.page,
                            hasMore = result.data.hasMore && result.data.items.isNotEmpty(),
                            archiveKpi = result.data.archiveKpi ?: it.archiveKpi,
                            isLoading = false,
                            isRefreshing = false,
                            isLoadingMore = false,
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            isLoadingMore = false,
                            error = result.message,
                        )
                    }
                }
            }
        }
    }

    fun loadMore() = load(reset = false)

    fun refresh() {
        _uiState.update { it.copy(isRefreshing = true) }
        load(reset = true)
        loadSavedFilters()
    }

    fun onQueryChange(q: String) {
        if (_uiState.value.query == q) return
        _uiState.update {
            it.copy(
                query = q,
                contacts = emptyList(),
                contactsTotal = 0,
                selectedContactIds = emptySet(),
                selectMode = false,
                showBulkConfirm = false,
                activeSavedFilterId = null,
            )
        }
        load(reset = true, debounceMillis = 300)
    }

    fun onStatusFilterChange(status: String?) {
        if (status == CrmConstants.LEGACY_ARCHIVE_STATUS) {
            _uiState.update { it.copy(statusFilter = null, activeSavedFilterId = null,
                archiveScope = ContactArchiveScope.ARCHIVED, contacts = emptyList(), contactsTotal = 0,
                selectedContactIds = emptySet(), selectMode = false, showBulkConfirm = false) }
            load(reset = true)
            return
        }
        if (_uiState.value.statusFilter == status) return
        _uiState.update {
            it.copy(statusFilter = status, activeSavedFilterId = null,
                contacts = emptyList(), contactsTotal = 0,
                selectedContactIds = emptySet(), selectMode = false, showBulkConfirm = false)
        }
        load(reset = true)
    }

    fun onCustomerTypeFilterChange(type: String?) {
        if (_uiState.value.customerTypeFilter == type) return
        _uiState.update {
            it.copy(customerTypeFilter = type, activeSavedFilterId = null,
                contacts = emptyList(), contactsTotal = 0,
                selectedContactIds = emptySet(), selectMode = false, showBulkConfirm = false)
        }
        load(reset = true)
    }

    fun applySavedFilter(filter: ir.divarfiling.mobile.core.network.SavedFilterDto) {
        val params = filter.resolvedParams
        val savedStatus = params["status"]?.ifBlank { null }
        val archiveScope = resolveContactArchiveScopeFromSavedParams(params, savedStatus)
        val archiveDue = ArchiveDueFilter.fromApiValue(params["archive_due"])
        val statusFilter = if (savedStatus == CrmConstants.LEGACY_ARCHIVE_STATUS) null else savedStatus
        _uiState.update {
            it.copy(
                query = params["q"].orEmpty(),
                statusFilter = statusFilter,
                customerTypeFilter = params["customer_type"]?.ifBlank { null },
                activeSavedFilterId = filter.id,
                archiveScope = archiveScope,
                archiveDueFilter = archiveDue,
                page = 1,
                contacts = emptyList(),
                selectedContactIds = emptySet(),
                selectMode = false,
            )
        }
        load(reset = true)
    }

    private fun resolveContactArchiveScopeFromSavedParams(
        params: Map<String, String>,
        savedStatus: String?,
    ): ContactArchiveScope {
        if (savedStatus == CrmConstants.LEGACY_ARCHIVE_STATUS) {
            return ContactArchiveScope.ARCHIVED
        }
        return when (params["archive_scope"]?.lowercase()?.trim()) {
            "archived", "بایگانی" -> ContactArchiveScope.ARCHIVED
            "all" -> ContactArchiveScope.ALL
            "active", null, "" -> ContactArchiveScope.ACTIVE
            else -> ContactArchiveScope.ACTIVE
        }
    }

    fun saveCurrentAsFilter(name: String) {
        val state = _uiState.value
        val params = buildMap {
            if (state.query.isNotBlank()) put("q", state.query.trim())
            state.statusFilter?.takeIf { it.isNotBlank() }?.let { put("status", it) }
            state.customerTypeFilter?.takeIf { it.isNotBlank() }?.let { put("customer_type", it) }
            if (state.archiveScope != ContactArchiveScope.ACTIVE) {
                put("archive_scope", state.archiveScope.apiValue)
            }
            if (state.archiveScope == ContactArchiveScope.ARCHIVED && state.archiveDueFilter != ArchiveDueFilter.ALL) {
                state.archiveDueFilter.apiValue?.let { put("archive_due", it) }
            }
        }
        if (params.isEmpty() || name.isBlank()) {
            _uiState.update { it.copy(error = "برای ذخیره، حداقل یک معیار و نام لازم است") }
            return
        }
        viewModelScope.launch {
            when (
                val result = extrasRepository.createSavedFilter(
                    ir.divarfiling.mobile.core.network.SavedFilterCreateRequest(
                        name = name.trim(),
                        scope = "contacts",
                        params = params,
                    ),
                )
            ) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(successMessage = "فیلتر ذخیره شد", activeSavedFilterId = result.data.id)
                    }
                    loadSavedFilters()
                }
                is ApiResult.Error -> _uiState.update { it.copy(error = result.message) }
            }
        }
    }

    fun pinSavedFilter(id: Long) {
        viewModelScope.launch {
            when (extrasRepository.pinSavedFilter(id)) {
                is ApiResult.Success -> loadSavedFilters()
                is ApiResult.Error -> Unit
            }
        }
    }

    fun deleteSavedFilter(id: Long) {
        viewModelScope.launch {
            when (extrasRepository.deleteSavedFilter(id)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(activeSavedFilterId = it.activeSavedFilterId.takeUnless { active -> active == id })
                    }
                    loadSavedFilters()
                }
                is ApiResult.Error -> Unit
            }
        }
    }

    fun search() {
        load(reset = true)
    }

    fun toggleQuickLead(show: Boolean, customerType: String? = null) = _uiState.update {
        val defaultType = initialCustomerType ?: "سرنخ"
        val resolvedType = when {
            !show -> defaultType
            !customerType.isNullOrBlank() -> customerType
            else -> it.leadCustomerType.ifBlank { defaultType }
        }
        val resolvedSource = if (show) it.leadSource.ifBlank { "موبایل" } else "موبایل"
        it.copy(
            showQuickLead = show,
            leadName = if (show) it.leadName else "",
            leadPhone = if (show) it.leadPhone else "",
            leadCustomerType = resolvedType,
            leadGender = when {
                !show -> "male"
                resolvedType == "اشخاص حقوقی" -> ""
                it.leadGender.isNotBlank() -> it.leadGender
                else -> "male"
            },
            leadSource = resolvedSource,
            leadStatus = if (show) it.leadStatus.ifBlank { "جدید" } else "جدید",
            leadPriority = if (show) it.leadPriority.ifBlank { "متوسط" } else "متوسط",
            leadTags = if (show) it.leadTags else "",
            leadNotes = if (show) it.leadNotes else "",
            leadEmail = if (show) it.leadEmail else "",
            leadCity = if (show) it.leadCity else "",
            leadDistrict = if (show) it.leadDistrict else "",
            leadJob = if (show) it.leadJob else "",
            leadCompanyName = if (show) it.leadCompanyName else "",
            leadNationalId = if (show) it.leadNationalId else "",
            leadLeaseDeadline = if (show) it.leadLeaseDeadline else "",
            leadMoney = if (show) it.leadMoney else ContactEditMoneyState(),
            leadPrefs = if (show) it.leadPrefs else ContactEditPrefsState(),
            leadBuilder = if (show) it.leadBuilder else ContactEditBuilderState(),
            leadMatchingTolerance = if (show) it.leadMatchingTolerance else 20,
            leadActiveChannels = if (show) {
                it.leadActiveChannels.ifEmpty {
                    CrmContactChannels.defaultActiveChannelsForSource(resolvedSource)
                }
            } else {
                emptySet()
            },
            leadSocialLinks = if (show) it.leadSocialLinks else emptyMap(),
        ).also { if (show) loadLeadNeighborhoods() }
    }

    private var leadLocationCatalogLoaded = false

    private fun loadLeadNeighborhoods() {
        if (leadLocationCatalogLoaded) return
        viewModelScope.launch {
            when (val result = crmRepository.getLocationCatalog()) {
                is ApiResult.Success -> {
                    leadLocationCatalogLoaded = true
                    _uiState.update {
                        it.copy(
                            leadDatasetNeighborhoods = result.data.neighborhoods,
                            leadDatasetStreets = result.data.streets,
                        )
                    }
                }
                is ApiResult.Error -> Unit
            }
        }
    }
    fun onLeadNameChange(v: String) = _uiState.update { it.copy(leadName = v) }
    fun onLeadPhoneChange(v: String) = _uiState.update { state ->
        state.copy(
            leadPhone = v,
            leadSocialLinks = CrmContactChannels.syncPhoneDerivedSocialLinks(
                activeChannels = state.leadActiveChannels,
                phone = v,
                currentLinks = state.leadSocialLinks,
                previousPhone = state.leadPhone,
            ),
        )
    }
    fun onLeadCustomerTypeChange(v: String) = _uiState.update { state ->
        state.copy(
            leadCustomerType = v,
            leadGender = when {
                v == "اشخاص حقوقی" -> ""
                state.leadGender.isBlank() -> "male"
                else -> state.leadGender
            },
        )
    }
    fun onLeadGenderChange(v: String?) = _uiState.update {
        it.copy(leadGender = v?.takeIf { gender -> gender.isNotBlank() }.orEmpty())
    }
    fun onLeadSourceChange(v: String) = _uiState.update {
        it.copy(
            leadSource = v,
            leadActiveChannels = CrmContactChannels.defaultActiveChannelsForSource(v),
        )
    }
    fun onLeadStatusChange(v: String) = _uiState.update { it.copy(leadStatus = v) }
    fun onLeadPriorityChange(v: String) = _uiState.update { it.copy(leadPriority = v) }
    fun onLeadTagsChange(v: String) = _uiState.update { it.copy(leadTags = v) }
    fun onLeadNotesChange(v: String) = _uiState.update { it.copy(leadNotes = v) }
    fun onLeadEmailChange(v: String) = _uiState.update { it.copy(leadEmail = v) }
    fun onLeadCityChange(v: String) = _uiState.update { it.copy(leadCity = v) }
    fun onLeadDistrictChange(v: String) = _uiState.update { it.copy(leadDistrict = v) }
    fun onLeadJobChange(v: String) = _uiState.update { it.copy(leadJob = v) }
    fun onLeadCompanyNameChange(v: String) = _uiState.update { it.copy(leadCompanyName = v) }
    fun onLeadNationalIdChange(v: String) = _uiState.update { it.copy(leadNationalId = v) }
    fun onLeadLeaseDeadlineChange(v: String) = _uiState.update { it.copy(leadLeaseDeadline = v) }

    fun onLeadBudgetMinChange(v: String) = _uiState.update { it.copy(leadMoney = it.leadMoney.copy(budgetMin = v)) }
    fun onLeadBudgetMaxChange(v: String) = _uiState.update { it.copy(leadMoney = it.leadMoney.copy(budgetMax = v)) }
    fun onLeadDepositMinChange(v: String) = _uiState.update { it.copy(leadMoney = it.leadMoney.copy(depositMin = v)) }
    fun onLeadDepositMaxChange(v: String) = _uiState.update { it.copy(leadMoney = it.leadMoney.copy(depositMax = v)) }
    fun onLeadRentMinChange(v: String) = _uiState.update { it.copy(leadMoney = it.leadMoney.copy(rentMin = v)) }
    fun onLeadRentMaxChange(v: String) = _uiState.update { it.copy(leadMoney = it.leadMoney.copy(rentMax = v)) }

    fun onLeadPropertyTypeChange(v: String) = _uiState.update {
        it.copy(leadPrefs = it.leadPrefs.withPropertyTypes(listOfNotNull(v.takeIf { type -> type.isNotBlank() })))
    }

    fun onLeadPropertyTypesChange(types: List<String>) = _uiState.update {
        it.copy(leadPrefs = it.leadPrefs.withPropertyTypes(types))
    }
    fun onLeadRoomsChange(v: String) = _uiState.update { it.copy(leadPrefs = it.leadPrefs.copy(rooms = v)) }
    fun onLeadRoomsMinChange(v: String) = _uiState.update { it.copy(leadPrefs = it.leadPrefs.copy(roomsMin = v)) }
    fun onLeadRoomsMaxChange(v: String) = _uiState.update { it.copy(leadPrefs = it.leadPrefs.copy(roomsMax = v)) }
    fun onLeadMinAreaChange(v: String) = _uiState.update { it.copy(leadPrefs = it.leadPrefs.copy(minArea = v)) }
    fun onLeadMaxAreaChange(v: String) = _uiState.update { it.copy(leadPrefs = it.leadPrefs.copy(maxArea = v)) }
    fun onLeadAreasChange(v: String) = _uiState.update { it.copy(leadPrefs = it.leadPrefs.copy(areas = v)) }
    fun onLeadStreetsChange(v: String) = _uiState.update { it.copy(leadPrefs = it.leadPrefs.copy(streets = v)) }
    fun onLeadYearMinChange(v: String) = _uiState.update { it.copy(leadPrefs = it.leadPrefs.copy(yearMin = v)) }
    fun onLeadYearMaxChange(v: String) = _uiState.update { it.copy(leadPrefs = it.leadPrefs.copy(yearMax = v)) }
    fun onLeadFloorMinChange(v: String) = _uiState.update { it.copy(leadPrefs = it.leadPrefs.copy(floorMin = v)) }
    fun onLeadFloorMaxChange(v: String) = _uiState.update { it.copy(leadPrefs = it.leadPrefs.copy(floorMax = v)) }
    fun onLeadWantParkingChange(v: Boolean) = _uiState.update { it.copy(leadPrefs = it.leadPrefs.copy(wantParking = v)) }
    fun onLeadWantStorageChange(v: Boolean) = _uiState.update { it.copy(leadPrefs = it.leadPrefs.copy(wantStorage = v)) }
    fun onLeadWantElevatorChange(v: Boolean) = _uiState.update { it.copy(leadPrefs = it.leadPrefs.copy(wantElevator = v)) }

    fun onLeadBuilderBuyBudgetMinChange(v: String) =
        _uiState.update { it.copy(leadBuilder = it.leadBuilder.copy(buyBudgetMin = v)) }
    fun onLeadBuilderBuyBudgetMaxChange(v: String) =
        _uiState.update { it.copy(leadBuilder = it.leadBuilder.copy(buyBudgetMax = v)) }
    fun onLeadBuilderBuyMinAreaChange(v: String) =
        _uiState.update { it.copy(leadBuilder = it.leadBuilder.copy(buyMinArea = v)) }
    fun onLeadBuilderBuyMaxAreaChange(v: String) =
        _uiState.update { it.copy(leadBuilder = it.leadBuilder.copy(buyMaxArea = v)) }
    fun onLeadBuilderBuyAreasChange(v: String) =
        _uiState.update { it.copy(leadBuilder = it.leadBuilder.copy(buyAreas = v)) }
    fun onLeadBuilderBuyTypesChange(v: String) =
        _uiState.update { it.copy(leadBuilder = it.leadBuilder.copy(buyPropertyTypes = v)) }

    fun onLeadMatchingToleranceChange(v: Int) = _uiState.update { it.copy(leadMatchingTolerance = v) }

    fun onLeadToggleChannel(key: String, active: Boolean) = _uiState.update { state ->
        val next = state.leadActiveChannels.toMutableSet()
        if (active) next.add(key) else next.remove(key)
        val nextLinks = state.leadSocialLinks.toMutableMap()
        if (active) {
            if (nextLinks[key].isNullOrBlank()) CrmContactChannels.autoSocialHandle(key, state.leadPhone)?.let { nextLinks[key] = it }
        } else if (CrmContactChannels.usesPhoneForSocialHandle(key) &&
            ContactLinkedListingShare.validMobile(nextLinks[key]) != null &&
            ContactLinkedListingShare.validMobile(nextLinks[key]) == ContactLinkedListingShare.validMobile(state.leadPhone)) {
            nextLinks.remove(key)
        }
        state.copy(leadActiveChannels = next, leadSocialLinks = nextLinks)
    }

    fun onLeadSocialLinkChange(key: String, value: String) = _uiState.update { state ->
        val next = state.leadSocialLinks.toMutableMap()
        if (value.isBlank()) next.remove(key) else next[key] = value
        state.copy(leadSocialLinks = next)
    }

    private fun parseMoneyInput(raw: String): Long? = FormatUtils.parseLocalizedLong(raw)

    private fun buildLeadUpdateRequest(state: ContactsUiState): ContactUpdateRequest {
        val money = state.leadMoney
        val prefs = state.leadPrefs
        val builder = state.leadBuilder
        val type = state.leadCustomerType.ifBlank { initialCustomerType ?: "سرنخ" }
        val socialLinks = state.leadSocialLinks.filterValues { it.isNotBlank() }
        return ContactUpdateRequest(
            customerType = type,
            gender = when {
                type == "اشخاص حقوقی" -> null
                state.leadGender.isBlank() -> "male"
                else -> state.leadGender
            },
            source = state.leadSource.ifBlank { "موبایل" },
            status = state.leadStatus.ifBlank { "جدید" },
            priority = state.leadPriority.ifBlank { "متوسط" },
            tags = state.leadTags.trim(),
            notes = state.leadNotes.trim().ifBlank { null },
            email = state.leadEmail.trim(),
            city = state.leadCity.trim().ifBlank { prefs.city.trim() },
            district = state.leadDistrict.trim().ifBlank { prefs.district.trim() },
            job = state.leadJob.trim(),
            companyName = state.leadCompanyName.trim(),
            nationalId = state.leadNationalId.trim(),
            leaseDeadline = state.leadLeaseDeadline.trim(),
            budgetMin = parseMoneyInput(money.budgetMin),
            budgetMax = parseMoneyInput(money.budgetMax),
            depositMin = parseMoneyInput(money.depositMin),
            depositMax = parseMoneyInput(money.depositMax),
            rentMin = parseMoneyInput(money.rentMin),
            rentMax = parseMoneyInput(money.rentMax),
            propertyType = prefs.propertyTypes.singleOrNull()
                ?: prefs.propertyType.ifBlank { if (type == "سازنده") "آپارتمان" else "" },
            propertyTypes = prefs.propertyTypes,
            rooms = prefs.rooms,
            minArea = FormatUtils.parseLocalizedInt(prefs.minArea),
            maxArea = FormatUtils.parseLocalizedInt(prefs.maxArea),
            areas = prefs.areas,
            streets = prefs.streets,
            builderBuyBudgetMin = parseMoneyInput(builder.buyBudgetMin),
            builderBuyBudgetMax = parseMoneyInput(builder.buyBudgetMax),
            builderBuyMinArea = FormatUtils.parseLocalizedInt(builder.buyMinArea),
            builderBuyMaxArea = FormatUtils.parseLocalizedInt(builder.buyMaxArea),
            builderBuyAreas = builder.buyAreas,
            builderBuyPropertyTypes = builder.buyPropertyTypes,
            roomsMin = FormatUtils.parseLocalizedInt(prefs.roomsMin),
            roomsMax = FormatUtils.parseLocalizedInt(prefs.roomsMax),
            yearMin = FormatUtils.parseLocalizedInt(prefs.yearMin),
            yearMax = FormatUtils.parseLocalizedInt(prefs.yearMax),
            floorMin = FormatUtils.parseLocalizedInt(prefs.floorMin),
            floorMax = FormatUtils.parseLocalizedInt(prefs.floorMax),
            wantParking = prefs.wantParking,
            wantStorage = prefs.wantStorage,
            wantElevator = prefs.wantElevator,
            matchingTolerancePercent = state.leadMatchingTolerance,
            socialLinks = socialLinks.ifEmpty { null },
            activeChannels = state.leadActiveChannels.filter { it in CrmContactChannels.allKeys }.toList()
                .ifEmpty { null },
        )
    }

    private fun resetLeadForm(defaultType: String) = _uiState.update {
        it.copy(
            showQuickLead = false,
            leadName = "",
            leadPhone = "",
            leadCustomerType = defaultType,
            leadGender = "male",
            leadSource = "موبایل",
            leadStatus = "جدید",
            leadPriority = "متوسط",
            leadTags = "",
            leadNotes = "",
            leadEmail = "",
            leadCity = "",
            leadDistrict = "",
            leadJob = "",
            leadCompanyName = "",
            leadNationalId = "",
            leadLeaseDeadline = "",
            leadMoney = ContactEditMoneyState(),
            leadPrefs = ContactEditPrefsState(),
            leadBuilder = ContactEditBuilderState(),
            leadMatchingTolerance = 20,
            leadActiveChannels = emptySet(),
            leadSocialLinks = emptyMap(),
            leadDatasetNeighborhoods = it.leadDatasetNeighborhoods,
            leadDatasetStreets = it.leadDatasetStreets,
            isSubmitting = false,
        )
    }

    fun submitQuickLead() {
        val state = _uiState.value
        if (state.leadName.isBlank() || state.leadPhone.isBlank()) {
            _uiState.update { it.copy(error = "نام و تلفن الزامی است") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, error = null) }
            when (val result = crmRepository.quickLead(state.leadName, state.leadPhone)) {
                is ApiResult.Success -> {
                    val defaultType = initialCustomerType ?: "سرنخ"
                    crmRepository.updateContact(
                        result.data.id,
                        buildLeadUpdateRequest(state),
                    )
                    resetLeadForm(defaultType)
                    refresh()
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isSubmitting = false, error = result.message)
                }
            }
        }
    }

    fun openExportSheet() = _uiState.update { it.copy(showExportSheet = true) }

    fun dismissExportSheet() = _uiState.update { it.copy(showExportSheet = false) }

    fun clearExportMessage() = _uiState.update { it.copy(exportMessage = null) }

    fun exportContacts(context: Context, format: ExportFormat, filters: Map<String, String>) {
        if (!exportSecurityRepository.hasValidToken()) {
            _uiState.update {
                it.copy(
                    pendingExportFormat = format,
                    pendingExportFilters = filters.toMap(),
                    showExportSecuritySheet = true,
                    showExportSheet = false,
                )
            }
            return
        }
        performExportContacts(context, format, filters.toMap())
    }

    fun exportAllMatches(context: Context) {
        if (_uiState.value.isExporting) return
        if (!exportSecurityRepository.hasValidToken()) {
            _uiState.update { it.copy(pendingMatchExport = true, showExportSecuritySheet = true, showExportSheet = false) }
            return
        }
        performAllMatchesExport(context)
    }

    private fun performAllMatchesExport(context: Context) {
        if (_uiState.value.isExporting) return
        _uiState.update { it.copy(isExporting = true) }
        viewModelScope.launch {
            when (val result = exportRepository.exportSmartMatches(context)) {
                is ApiResult.Success -> {
                    ExportShareHelper.shareFile(context, result.data, ExportFormat.XLSX.mimeType, "خروجی تمام پیشنهادها")
                    _uiState.update { it.copy(isExporting = false, exportMessage = "فایل اکسل پیشنهادها آماده شد") }
                }
                is ApiResult.Error -> _uiState.update { it.copy(isExporting = false, error = result.message) }
            }
        }
    }

    fun dismissExportSecuritySheet() = _uiState.update {
        it.copy(showExportSecuritySheet = false, pendingExportFormat = null, pendingExportFilters = emptyMap(), pendingMatchExport = false)
    }

    fun onExportSecurityCompleted(context: Context) {
        if (_uiState.value.pendingMatchExport) {
            dismissExportSecuritySheet()
            performAllMatchesExport(context)
            return
        }
        val format = _uiState.value.pendingExportFormat ?: return
        val filters = _uiState.value.pendingExportFilters
        _uiState.update { it.copy(showExportSecuritySheet = false, pendingExportFormat = null, pendingExportFilters = emptyMap()) }
        performExportContacts(context, format, filters)
    }

    private fun performExportContacts(context: Context, format: ExportFormat, filters: Map<String, String>) {
        viewModelScope.launch {
            _uiState.update { it.copy(isExporting = true) }
            when (val result = exportRepository.exportCrmFiltered(context, format, false, filters)
            ) {
                is ApiResult.Success -> {
                    ExportShareHelper.shareFile(context, result.data, format.mimeType, "خروجی مخاطبین")
                    _uiState.update {
                        it.copy(
                            isExporting = false,
                            showExportSheet = false,
                            exportMessage = "فایل ${format.label} آماده شد",
                        )
                    }
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isExporting = false, error = result.message)
                }
            }
        }
    }

    fun openContactImportBridge() = openWorkspaceBridge(WorkspaceBridgePaths.Destination.CONTACT_IMPORT)

    fun openContactImportTemplateBridge() =
        openWorkspaceBridge(WorkspaceBridgePaths.Destination.CONTACT_IMPORT_TEMPLATE)

    fun consumeWebBridge() = _uiState.update { it.copy(webBridgeUrl = null) }

    private fun openWorkspaceBridge(destination: WorkspaceBridgePaths.Destination) {
        viewModelScope.launch {
            when (val result = crmRepository.createWorkspaceBridge(destination)) {
                is ApiResult.Success ->
                    _uiState.update { it.copy(webBridgeUrl = result.data.bridgeUrl) }
                is ApiResult.Error -> _uiState.update { it.copy(error = result.message) }
            }
        }
    }

    fun onArchiveScopeChange(scope: ContactArchiveScope) {
        if (_uiState.value.archiveScope == scope) return
        _uiState.update {
            it.copy(
                archiveScope = scope,
                archiveDueFilter = if (scope == ContactArchiveScope.ARCHIVED) it.archiveDueFilter else ArchiveDueFilter.ALL,
                archiveKpi = if (scope == ContactArchiveScope.ARCHIVED) it.archiveKpi else null,
                contacts = emptyList(),
                page = 1,
                selectedContactIds = emptySet(),
                selectMode = false,
                showBulkConfirm = false,
            )
        }
        load(reset = true)
    }

    fun onArchiveDueFilterChange(filter: ArchiveDueFilter) {
        if (_uiState.value.archiveDueFilter == filter) return
        _uiState.update {
            it.copy(
                archiveDueFilter = filter,
                page = 1,
                contacts = emptyList(),
                contactsTotal = 0,
                selectedContactIds = emptySet(),
                selectMode = false,
                showBulkConfirm = false,
            )
        }
        load(reset = true)
    }

    fun openArchiveDueSheet(contact: ContactDto) {
        _uiState.update {
            it.copy(
                showArchiveDueSheet = true,
                archiveDueTargetId = contact.id,
                archiveDueTargetLabel = contact.fullName,
                archiveDueJalali = contact.archiveDueStatus?.jalali?.takeIf { j -> j.isNotBlank() }
                    ?: contact.archiveReactivationDue?.let { iso ->
                        ir.divarfiling.mobile.core.design.DateUtils.formatJalaliDate(iso).orEmpty()
                    }.orEmpty(),
            )
        }
    }

    fun dismissArchiveDueSheet() {
        _uiState.update {
            it.copy(
                showArchiveDueSheet = false,
                archiveDueTargetId = null,
                archiveDueTargetLabel = "",
                archiveDueJalali = "",
                archiveDueSubmitting = false,
            )
        }
    }

    fun onArchiveDueJalaliChange(value: String) = _uiState.update { it.copy(archiveDueJalali = value) }

    fun saveArchiveDue() {
        val state = _uiState.value
        val contactId = state.archiveDueTargetId ?: return
        if (state.archiveDueJalali.trim().isBlank()) {
            _uiState.update { it.copy(error = "تاریخ سررسید را وارد کنید یا حذف سررسید را بزنید") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(archiveDueSubmitting = true, error = null) }
            when (
                val result = crmRepository.setContactArchiveReactivationDue(
                    contactId = contactId,
                    reactivationDueJalali = state.archiveDueJalali.trim(),
                )
            ) {
                is ApiResult.Success -> {
                    dismissArchiveDueSheet()
                    _uiState.update { it.copy(successMessage = "سررسید بازبینی ثبت شد") }
                    refresh()
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(archiveDueSubmitting = false, error = result.message)
                }
            }
        }
    }

    fun clearArchiveDue() {
        val contactId = _uiState.value.archiveDueTargetId ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(archiveDueSubmitting = true, error = null) }
            when (val result = crmRepository.setContactArchiveReactivationDue(contactId = contactId, clear = true)) {
                is ApiResult.Success -> {
                    dismissArchiveDueSheet()
                    _uiState.update { it.copy(successMessage = "سررسید حذف شد") }
                    refresh()
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(archiveDueSubmitting = false, error = result.message)
                }
            }
        }
    }

    fun toggleSelectMode() {
        _uiState.update {
            it.copy(
                selectMode = !it.selectMode,
                selectedContactIds = emptySet(),
                showBulkConfirm = false,
                bulkArchiveReason = "",
                bulkRestoreStatus = "",
            )
        }
    }

    fun toggleContactSelected(contactId: Long) {
        _uiState.update { state ->
            val next = if (contactId in state.selectedContactIds) {
                state.selectedContactIds - contactId
            } else {
                if (state.selectedContactIds.size >= 100) {
                    return@update state.copy(error = "حداکثر ۱۰۰ مخاطب در هر عملیات")
                }
                state.selectedContactIds + contactId
            }
            state.copy(selectedContactIds = next)
        }
    }

    fun addTagToSelectedContacts(rawTag: String) {
        val tag = rawTag.trim().trim(',').trim()
        val state = _uiState.value
        if (state.bulkSubmitting || tag.isBlank()) return
        val contacts = state.contacts.filter { it.id in state.selectedContactIds }
        if (contacts.size != state.selectedContactIds.size) {
            _uiState.update { it.copy(error = "برای برچسب‌گذاری، مخاطبین انتخاب‌شده باید بارگذاری شده باشند") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(bulkSubmitting = true) }
            var completed = 0
            var failure: String? = null
            for (contact in contacts) {
                val existing = contact.tags.orEmpty().split(',', '،').map(String::trim).filter(String::isNotBlank)
                if (existing.any { it.equals(tag, ignoreCase = true) }) {
                    completed++
                    continue
                }
                when (val result = crmRepository.updateContact(contact.id,
                    ContactUpdateRequest(tags = (existing + tag).joinToString(", ")))) {
                    is ApiResult.Success -> completed++
                    is ApiResult.Error -> {
                        failure = result.message
                        break
                    }
                }
            }
            _uiState.update {
                it.copy(bulkSubmitting = false,
                    selectedContactIds = if (failure == null) emptySet() else it.selectedContactIds,
                    selectMode = failure != null,
                    successMessage = if (completed > 0) "برچسب برای $completed مخاطب بررسی و ثبت شد" else null,
                    error = failure?.let { message -> "عملیات کامل نشد ($completed از ${contacts.size}): $message" })
            }
            refresh()
        }
    }

    fun onBulkArchiveReasonChange(value: String) = _uiState.update { it.copy(bulkArchiveReason = value) }

    fun onBulkRestoreStatusChange(value: String) = _uiState.update { it.copy(bulkRestoreStatus = value) }

    private fun eligibleBulkArchiveIds(state: ContactsUiState = _uiState.value): List<Long> =
        state.selectedContactIds.filter { id ->
            state.contacts.find { it.id == id }?.isArchived == false
        }

    private fun eligibleBulkRestoreIds(state: ContactsUiState = _uiState.value): List<Long> =
        state.selectedContactIds.filter { id ->
            state.contacts.find { it.id == id }?.isArchived == true
        }

    private fun selectedLegacyRestoreCount(state: ContactsUiState = _uiState.value): Int =
        eligibleBulkRestoreIds(state).count { id ->
            state.contacts.find { it.id == id }?.let(CrmConstants::needsLegacyRestoreStatus) == true
        }

    fun requestBulkArchiveConfirm() {
        val ids = eligibleBulkArchiveIds()
        if (ids.isEmpty()) {
            _uiState.update { it.copy(error = "مخاطب جاری برای بایگانی انتخاب نشده") }
            return
        }
        _uiState.update {
            it.copy(
                showBulkConfirm = true,
                bulkConfirmAction = ContactBulkConfirmAction.ARCHIVE,
                bulkConfirmEligibleCount = ids.size,
            )
        }
    }

    fun requestBulkRestoreConfirm() {
        val ids = eligibleBulkRestoreIds()
        if (ids.isEmpty()) {
            _uiState.update { it.copy(error = "مخاطب بایگانی‌شده برای بازیابی انتخاب نشده") }
            return
        }
        _uiState.update {
            it.copy(
                showBulkConfirm = true,
                bulkConfirmAction = ContactBulkConfirmAction.RESTORE,
                bulkConfirmEligibleCount = ids.size,
            )
        }
    }

    fun dismissBulkConfirm() = _uiState.update {
        it.copy(
            showBulkConfirm = false,
            bulkConfirmAction = null,
            bulkConfirmEligibleCount = 0,
        )
    }

    fun confirmBulkArchive() {
        val state = _uiState.value
        val ids = eligibleBulkArchiveIds(state)
        if (ids.isEmpty()) {
            _uiState.update { it.copy(error = "مخاطب جاری برای بایگانی انتخاب نشده") }
            return
        }
        runBulkAction(action = "archive", ids = ids, reason = state.bulkArchiveReason.trim())
    }

    fun confirmBulkRestore() {
        val state = _uiState.value
        val ids = eligibleBulkRestoreIds(state)
        if (ids.isEmpty()) {
            _uiState.update { it.copy(error = "مخاطب بایگانی‌شده برای بازیابی انتخاب نشده") }
            return
        }
        val legacyCount = selectedLegacyRestoreCount(state)
        val restoreStatus = state.bulkRestoreStatus.trim()
        if (legacyCount > 0 && restoreStatus !in CrmConstants.COMMUNICATION_STATUSES) {
            _uiState.update { it.copy(error = "مرحله ارتباط برای بازیابی مخاطبین Legacy الزامی است") }
            return
        }
        runBulkAction(action = "restore", ids = ids, restoreStatus = restoreStatus)
    }

    private fun runBulkAction(
        action: String,
        ids: List<Long>,
        reason: String = "",
        restoreStatus: String = "",
    ) {
        if (_uiState.value.bulkSubmitting) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    bulkSubmitting = true,
                    showBulkConfirm = false,
                    bulkConfirmAction = null,
                    bulkConfirmEligibleCount = 0,
                )
            }
            when (
                val result = crmRepository.bulkArchiveContacts(
                    action = action,
                    contactIds = ids,
                    reason = reason,
                    restoreStatus = restoreStatus,
                )
            ) {
                is ApiResult.Success -> {
                    val msg = result.data.message.ifBlank {
                        when (action) {
                            "restore" -> "${result.data.restored} مخاطب بازیابی شد"
                            else -> "${result.data.archived} مخاطب بایگانی شد"
                        }
                    }
                    _uiState.update {
                        it.copy(
                            bulkSubmitting = false,
                            selectMode = false,
                            selectedContactIds = emptySet(),
                            bulkArchiveReason = "",
                            bulkRestoreStatus = "",
                            successMessage = msg,
                        )
                    }
                    refresh()
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(bulkSubmitting = false, error = result.message)
                }
            }
        }
    }

    fun clearSuccessMessage() = _uiState.update { it.copy(successMessage = null) }
}

data class TodayUiState(
    val data: TodayData? = null,
    val query: String = "",
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isActionRunning: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null,
    val showFilterSheet: Boolean = false,
    val showNewTaskSheet: Boolean = false,
    val contactPicker: List<ContactDto> = emptyList(),
    val newTaskContactId: Long? = null,
    val newTaskTitle: String = "",
    val newTaskDueMillis: Long = System.currentTimeMillis() + 3_600_000L,
    val isSubmittingTask: Boolean = false,
)

@HiltViewModel
class TodayViewModel @Inject constructor(
    private val crmRepository: CrmRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(TodayUiState())
    val uiState: StateFlow<TodayUiState> = _uiState.asStateFlow()

    init { load() }

    fun load() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = it.data == null && !it.isRefreshing, error = null)
            }
            when (val result = crmRepository.getToday()) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(data = result.data, isLoading = false, isRefreshing = false)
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

    fun clearMessage() = _uiState.update { it.copy(error = null, successMessage = null) }

    fun onQueryChange(value: String) = _uiState.update { it.copy(query = value) }

    fun toggleFilterSheet(show: Boolean) = _uiState.update { it.copy(showFilterSheet = show) }

    fun toggleNewTaskSheet(show: Boolean) {
        _uiState.update {
            it.copy(
                showNewTaskSheet = show,
                newTaskTitle = if (show) it.newTaskTitle else "",
                newTaskContactId = if (show) it.newTaskContactId else null,
            )
        }
        if (show) loadContactsForPicker()
    }

    fun onNewTaskContactSelect(id: Long) = _uiState.update { it.copy(newTaskContactId = id) }
    fun onNewTaskTitleChange(v: String) = _uiState.update { it.copy(newTaskTitle = v) }
    fun onNewTaskDueChange(millis: Long) = _uiState.update { it.copy(newTaskDueMillis = millis) }

    private fun loadContactsForPicker() {
        viewModelScope.launch {
            when (val result = crmRepository.getContacts(page = 1, pageSize = 100)) {
                is ApiResult.Success -> {
                    val items = result.data.items
                    _uiState.update {
                        it.copy(
                            contactPicker = items,
                            newTaskContactId = it.newTaskContactId ?: items.firstOrNull()?.id,
                        )
                    }
                }
                is ApiResult.Error -> Unit
            }
        }
    }

    fun submitNewTask() {
        val state = _uiState.value
        val contactId = state.newTaskContactId
        val title = state.newTaskTitle.trim()
        if (contactId == null || title.isBlank()) {
            _uiState.update { it.copy(error = "مخاطب و عنوان الزامی است") }
            return
        }
        val dueAt = Instant.ofEpochMilli(state.newTaskDueMillis).toString()
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingTask = true, error = null) }
            when (val result = crmRepository.createReminder(contactId, title, dueAt)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmittingTask = false,
                            showNewTaskSheet = false,
                            newTaskTitle = "",
                            successMessage = "کار جدید ثبت شد",
                        )
                    }
                    load()
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isSubmittingTask = false, error = result.message)
                }
            }
        }
    }

    fun completeTask(contactId: Long?, reminderId: Long?, note: String = "") {
        if (contactId == null && reminderId == null) {
            _uiState.update { it.copy(error = "این کار قابل تکمیل نیست") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isActionRunning = true, error = null) }
            when (val result = crmRepository.completeTodayTask(contactId, reminderId, note)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isActionRunning = false, successMessage = "انجام شد") }
                    load()
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isActionRunning = false, error = result.message)
                }
            }
        }
    }

    fun postponeTask(contactId: Long?, reminderId: Long?, days: Int = 1) {
        if (contactId == null && reminderId == null) {
            _uiState.update { it.copy(error = "این کار قابل تعویق نیست") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isActionRunning = true, error = null) }
            when (val result = crmRepository.postponeTodayTask(contactId, reminderId, days)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(isActionRunning = false, successMessage = "به ${days} روز بعد موکول شد")
                    }
                    load()
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isActionRunning = false, error = result.message)
                }
            }
        }
    }

    fun logCallActivity(contactId: Long) {
        viewModelScope.launch {
            crmRepository.createActivity(contactId, "تماس", "تماس از صفحه امروز", "تماس")
        }
    }

    fun logWhatsAppActivity(contactId: Long) {
        viewModelScope.launch {
            crmRepository.createActivity(contactId, "واتساپ", "پیام واتساپ از صفحه امروز", "واتساپ")
        }
    }
}
