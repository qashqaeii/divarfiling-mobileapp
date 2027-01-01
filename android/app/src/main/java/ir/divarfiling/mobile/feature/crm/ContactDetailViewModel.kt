package ir.divarfiling.mobile.feature.crm

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.divarfiling.mobile.core.network.AiShareCopyMode
import ir.divarfiling.mobile.core.network.AiShareCopyRequest
import ir.divarfiling.mobile.core.network.ActivityDto
import ir.divarfiling.mobile.core.network.ContactDetailData
import ir.divarfiling.mobile.core.network.ContactDto
import ir.divarfiling.mobile.core.network.ContactPortfolioShareItem
import ir.divarfiling.mobile.core.network.ContactMatchesData
import ir.divarfiling.mobile.core.network.ContactUpdateRequest
import ir.divarfiling.mobile.core.network.DatasetDto
import ir.divarfiling.mobile.core.network.LinkListingRequest
import ir.divarfiling.mobile.core.network.MessageTemplateDto
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.FormatUtils
import ir.divarfiling.mobile.core.design.ListingMessageFormatter
import ir.divarfiling.mobile.core.util.PhoneNormalizer
import ir.divarfiling.mobile.core.network.ListingDto
import ir.divarfiling.mobile.core.network.PropertyMatchDto
import ir.divarfiling.mobile.core.network.SendListingRequest
import ir.divarfiling.mobile.data.repository.ApiResult
import ir.divarfiling.mobile.data.repository.CrmRepository
import ir.divarfiling.mobile.data.repository.FilingRepository
import ir.divarfiling.mobile.data.repository.WorkspaceExtrasRepository
import android.net.Uri
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import ir.divarfiling.mobile.feature.crm.components.ContactEditBuilderState
import ir.divarfiling.mobile.feature.crm.components.ContactEditMoneyState
import ir.divarfiling.mobile.feature.crm.components.ContactEditPrefsState
import ir.divarfiling.mobile.feature.crm.components.resolveContactPropertyTypes
import ir.divarfiling.mobile.feature.crm.components.withPropertyTypes
import javax.inject.Inject

data class ContactDetailUiState(
    val data: ContactDetailData? = null,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isSubmitting: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null,
    val isExportingMatches: Boolean = false,
    val showMatchExportSecurity: Boolean = false,
    val showNoteDialog: Boolean = false,
    val showReminderDialog: Boolean = false,
    val editingReminderId: Long? = null,
    val showEditSheet: Boolean = false,
    val showActivitySheet: Boolean = false,
    val noteText: String = "",
    val reminderTitle: String = "",
    val reminderNote: String = "",
    val reminderDueMillis: Long = System.currentTimeMillis() + 3_600_000L,
    val reminderRecurrence: String = "",
    val editName: String = "",
    val editPhone: String = "",
    val editPhoneAlt: String = "",
    val editEmail: String = "",
    val editJob: String = "",
    val editGender: String? = null,
    val editCompanyName: String = "",
    val editNationalId: String = "",
    val editLeaseDeadline: String = "",
    val editSource: String = "",
    val editMatchingTolerance: Int = 20,
    val editStatus: String = "",
    val editCustomerType: String = "",
    val editPriority: String = "",
    val editTags: String = "",
    val editMoney: ContactEditMoneyState = ContactEditMoneyState(),
    val editPrefs: ContactEditPrefsState = ContactEditPrefsState(),
    val editBuilder: ContactEditBuilderState = ContactEditBuilderState(),
    val editNotes: String = "",
    val editActiveChannels: Set<String> = emptySet(),
    val editSocialLinks: Map<String, String> = emptyMap(),
    val editDatasetNeighborhoods: List<String> = emptyList(),
    val editDatasetStreets: List<String> = emptyList(),
    val showDiscardEditDialog: Boolean = false,
    val activityContent: String = "",
    val selectedActivityType: String = "پیگیری",
    val selectedActivityStatus: String = "در حال پیگیری",
    val showSendFilingSheet: Boolean = false,
    val sendListingNote: String = "",
    val filingPickerStep: Int = 0,
    val filingDatasets: List<DatasetDto> = emptyList(),
    val filingListings: List<ListingDto> = emptyList(),
    val selectedDatasetId: String? = null,
    val filingDatasetQuery: String = "",
    val filingListingQuery: String = "",
    val selectedListingToken: String? = null,
    val isFilingLoading: Boolean = false,
    val messageTemplates: List<MessageTemplateDto> = emptyList(),
    val templatesLoading: Boolean = false,
    val showTemplatePicker: Boolean = false,
    val pendingSocialShare: PendingContactSocialShare? = null,
    val portfolioSharePreview: PendingContactSocialShare? = null,
    val showMatchesSheet: Boolean = false,
    val matchesData: ContactMatchesData? = null,
    val matchesLoading: Boolean = false,
    val matchesLoadingMoreCrm: Boolean = false,
    val matchesLoadingMoreDivar: Boolean = false,
    val matchesPaginationError: String? = null,
    val matchesSelectionSession: Long = 0L,
    val matchSuggestNote: String = "",
    val showMatchTemplatePicker: Boolean = false,
    val showTeamAssignSheet: Boolean = false,
    val teamAssignMode: String = "assign",
    val teamMembers: List<ir.divarfiling.mobile.core.network.TeamMemberDto> = emptyList(),
    val selectedTeamMemberId: Long? = null,
    val teamTransferNote: String = "",
    val teamMembersLoading: Boolean = false,
    val showAgencySpaceSheet: Boolean = false,
    val agencySpaceSubmitting: Boolean = false,
    val showArchiveSheet: Boolean = false,
    val archiveReason: String = CrmConstants.ARCHIVE_REASONS[1],
    val archiveNote: String = "",
    val reactivationDueJalali: String = "",
    val showRestoreSheet: Boolean = false,
    val restoreStatus: String = CrmConstants.COMMUNICATION_STATUSES[1],
    val showArchiveDueEditSheet: Boolean = false,
    val archiveDueEditJalali: String = "",
)

@HiltViewModel
class ContactDetailViewModel @Inject constructor(
    private val crmRepository: CrmRepository,
    private val exportRepository: ir.divarfiling.mobile.data.repository.ExportRepository,
    private val exportSecurityRepository: ir.divarfiling.mobile.data.repository.ExportSecurityRepository,
    private val filingRepository: FilingRepository,
    private val extrasRepository: WorkspaceExtrasRepository,
    private val teamRepository: ir.divarfiling.mobile.data.repository.TeamRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val contactId: Long = savedStateHandle.get<Long>("contactId") ?: 0L
    private val openMatchesOnLoad: Boolean = savedStateHandle.get<Boolean>("openMatches") ?: false
    private val _uiState = MutableStateFlow(ContactDetailUiState())
    val uiState: StateFlow<ContactDetailUiState> = _uiState.asStateFlow()
    private var filingListingSearchJob: kotlinx.coroutines.Job? = null
    private var matchesLoadGeneration = 0
    private var pendingContactMatchRetry: ContactMatchPageSource? = null

    private val isoFormatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME

    init {
        if (contactId > 0) load()
    }

    fun exportMatches(context: android.content.Context) {
        if (contactId <= 0L || _uiState.value.isExportingMatches) return
        if (!exportSecurityRepository.hasValidToken()) {
            _uiState.update { it.copy(showMatchExportSecurity = true, showMatchesSheet = false) }
            return
        }
        performMatchExport(context)
    }

    fun dismissMatchExportSecurity() {
        _uiState.update { it.copy(showMatchExportSecurity = false, showMatchesSheet = true) }
    }

    fun onMatchExportVerified(context: android.content.Context) {
        _uiState.update { it.copy(showMatchExportSecurity = false, showMatchesSheet = true) }
        performMatchExport(context)
    }

    private fun performMatchExport(context: android.content.Context) {
        if (_uiState.value.isExportingMatches) return
        _uiState.update { it.copy(isExportingMatches = true) }
        viewModelScope.launch {
            when (val result = exportRepository.exportSmartMatches(context, contactId)) {
                is ApiResult.Success -> {
                    ir.divarfiling.mobile.core.export.ExportShareHelper.shareFile(
                        context, result.data, ir.divarfiling.mobile.core.export.ExportFormat.XLSX.mimeType, "خروجی پیشنهادها"
                    )
                    _uiState.update { it.copy(isExportingMatches = false, successMessage = "فایل اکسل پیشنهادها آماده شد") }
                }
                is ApiResult.Error -> _uiState.update { it.copy(isExportingMatches = false, error = result.message) }
            }
        }
    }

    fun load() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = it.data == null && !it.isRefreshing,
                    error = null,
                )
            }
            when (val result = crmRepository.getContactDetail(contactId)) {
                is ApiResult.Success -> {
                    val contact = result.data.contact
                    val editFields = editFieldsFromContact(contact)
                    _uiState.update {
                        it.copy(
                            data = result.data,
                            isLoading = false,
                            isRefreshing = false,
                            editName = editFields.editName,
                            editPhone = editFields.editPhone,
                            editPhoneAlt = editFields.editPhoneAlt,
                            editEmail = editFields.editEmail,
                            editJob = editFields.editJob,
                            editGender = editFields.editGender,
                            editCompanyName = editFields.editCompanyName,
                            editNationalId = editFields.editNationalId,
                            editLeaseDeadline = editFields.editLeaseDeadline,
                            editSource = editFields.editSource,
                            editMatchingTolerance = editFields.editMatchingTolerance,
                            editStatus = editFields.editStatus,
                            editCustomerType = editFields.editCustomerType,
                            editPriority = editFields.editPriority,
                            editTags = editFields.editTags,
                            editMoney = editFields.editMoney,
                            editPrefs = editFields.editPrefs,
                            editBuilder = editFields.editBuilder,
                            editNotes = editFields.editNotes,
                            editActiveChannels = editFields.editActiveChannels,
                            editSocialLinks = editFields.editSocialLinks,
                        )
                    }
                    if (openMatchesOnLoad || _uiState.value.showMatchesSheet) {
                        loadMatches(openSheet = openMatchesOnLoad, reset = true)
                    }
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

    fun logActivity(type: String, content: String = "", title: String = "") {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, error = null) }
            when (val result = crmRepository.createActivity(contactId, type, content, title)) {
                is ApiResult.Success -> {
                    val isArchived = _uiState.value.data?.contact?.isArchived == true
                    val statusToApply = if (isArchived) {
                        null
                    } else {
                        _uiState.value.selectedActivityStatus.takeIf { it.isNotBlank() }
                    }
                    val statusResult = if (statusToApply != null) {
                        crmRepository.updateContact(
                            contactId,
                            ContactUpdateRequest(status = statusToApply),
                        )
                    } else {
                        ApiResult.Success(_uiState.value.data?.contact)
                    }
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            successMessage = when (statusResult) {
                                is ApiResult.Success ->
                                    if (statusToApply != null) "فعالیت و وضعیت مخاطب ثبت شد" else "فعالیت ثبت شد"
                                is ApiResult.Error -> "فعالیت ثبت شد، ولی وضعیت مخاطب به‌روزرسانی نشد"
                            },
                            showActivitySheet = false,
                            activityContent = "",
                            selectedActivityStatus = defaultStatusForActivityType(it.selectedActivityType),
                        )
                    }
                    if (statusResult is ApiResult.Success && statusToApply != null) {
                        maybeOpenSmartMatchAfterStatus(statusToApply)
                    }
                    load()
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isSubmitting = false, error = result.message)
                }
            }
        }
    }

    fun submitNote() {
        val note = _uiState.value.noteText.trim()
        if (note.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            when (crmRepository.createNote(contactId, note)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            showNoteDialog = false,
                            noteText = "",
                            successMessage = "یادداشت ثبت شد",
                        )
                    }
                    load()
                }
                is ApiResult.Error -> _uiState.update { it.copy(isSubmitting = false) }
            }
        }
    }

    fun submitReminder() {
        val state = _uiState.value
        val title = state.reminderTitle.trim()
        if (title.isBlank()) return
        val dueAt = millisToIso(state.reminderDueMillis)
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            val editingReminderId = state.editingReminderId
            val result = if (editingReminderId == null) {
                crmRepository.createReminder(
                    contactId,
                    title,
                    dueAt,
                    state.reminderNote,
                    state.reminderRecurrence,
                )
            } else {
                crmRepository.patchReminder(
                    editingReminderId,
                    ir.divarfiling.mobile.core.network.ReminderPatchRequest(
                        title = title,
                        note = state.reminderNote,
                        dueAt = dueAt,
                        recurrence = state.reminderRecurrence,
                    ),
                )
            }
            when (result) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            showReminderDialog = false,
                            editingReminderId = null,
                            reminderTitle = "",
                            reminderNote = "",
                            reminderRecurrence = "",
                            successMessage = if (editingReminderId == null) "یادآور ثبت شد" else "یادآور ویرایش شد",
                        )
                    }
                    load()
                }
                is ApiResult.Error -> _uiState.update { it.copy(isSubmitting = false, error = it.error) }
            }
        }
    }

    fun openReminderEditor(reminder: ir.divarfiling.mobile.core.network.ReminderDto) {
        _uiState.update {
            it.copy(
                showReminderDialog = true,
                editingReminderId = reminder.id,
                reminderTitle = reminder.title.orEmpty(),
                reminderNote = reminder.note.orEmpty(),
                reminderRecurrence = reminder.recurrence,
                reminderDueMillis = reminder.dueAt?.let(::isoToMillis) ?: it.reminderDueMillis,
            )
        }
    }

    fun deleteReminder(reminderId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            when (val result = crmRepository.deleteReminder(reminderId)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            showReminderDialog = false,
                            editingReminderId = null,
                            reminderTitle = "",
                            reminderNote = "",
                            reminderRecurrence = "",
                            successMessage = "یادآور حذف شد",
                        )
                    }
                    load()
                }
                is ApiResult.Error -> _uiState.update { it.copy(isSubmitting = false, error = result.message) }
            }
        }
    }

    fun completeReminder(reminderId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            when (crmRepository.completeTodayTask(reminderId = reminderId)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isSubmitting = false, successMessage = "یادآور انجام شد") }
                    load()
                }
                is ApiResult.Error -> _uiState.update { it.copy(isSubmitting = false, error = it.error) }
            }
        }
    }

    fun postponeReminder(reminderId: Long, days: Int = 1) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            when (crmRepository.postponeTodayTask(reminderId = reminderId, days = days)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isSubmitting = false, successMessage = "یادآور تعویق شد") }
                    load()
                }
                is ApiResult.Error -> _uiState.update { it.copy(isSubmitting = false, error = it.error) }
            }
        }
    }

    fun saveEdit() {
        if (_uiState.value.isSubmitting) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, error = null) }
            val state = _uiState.value
            val money = state.editMoney
            val prefs = state.editPrefs
            val builder = state.editBuilder
            val isArchived = state.data?.contact?.isArchived == true
            when (val result = crmRepository.updateContact(
                contactId,
                ContactUpdateRequest(
                    fullName = state.editName.trim(),
                    phone = state.editPhone.trim(),
                    status = if (isArchived) null else state.editStatus.ifBlank { null },
                    customerType = state.editCustomerType.ifBlank { null },
                    priority = state.editPriority.ifBlank { null },
                    notes = state.editNotes,
                    budgetMin = parseMoneyInput(money.budgetMin),
                    budgetMax = parseMoneyInput(money.budgetMax),
                    depositMin = parseMoneyInput(money.depositMin),
                    depositMax = parseMoneyInput(money.depositMax),
                    rentMin = parseMoneyInput(money.rentMin),
                    rentMax = parseMoneyInput(money.rentMax),
                    propertyType = prefs.propertyTypes.singleOrNull()
                        ?: prefs.propertyType.ifBlank {
                            if (state.editCustomerType == "سازنده") "آپارتمان" else ""
                        },
                    propertyTypes = prefs.propertyTypes,
                    rooms = prefs.rooms.ifBlank { "" },
                    minArea = FormatUtils.parseLocalizedInt(prefs.minArea),
                    maxArea = FormatUtils.parseLocalizedInt(prefs.maxArea),
                    areas = prefs.areas.ifBlank { "" },
                    streets = prefs.streets.ifBlank { "" },
                    builderBuyBudgetMin = parseMoneyInput(builder.buyBudgetMin),
                    builderBuyBudgetMax = parseMoneyInput(builder.buyBudgetMax),
                    builderBuyMinArea = FormatUtils.parseLocalizedInt(builder.buyMinArea),
                    builderBuyMaxArea = FormatUtils.parseLocalizedInt(builder.buyMaxArea),
                    builderBuyAreas = builder.buyAreas.ifBlank { "" },
                    builderBuyPropertyTypes = builder.buyPropertyTypes.ifBlank { "" },
                    roomsMin = FormatUtils.parseLocalizedInt(prefs.roomsMin),
                    roomsMax = FormatUtils.parseLocalizedInt(prefs.roomsMax),
                    district = prefs.district.ifBlank { "" },
                    email = state.editEmail.trim().ifBlank { "" },
                    job = state.editJob.trim(),
                    gender = state.editGender?.ifBlank { null },
                    companyName = state.editCompanyName.trim(),
                    nationalId = state.editNationalId.trim(),
                    leaseDeadline = state.editLeaseDeadline.trim(),
                    phoneAlt = state.editPhoneAlt.trim().ifBlank { "" },
                    source = state.editSource.ifBlank { "" },
                    tags = state.editTags.ifBlank { "" },
                    matchingTolerancePercent = state.editMatchingTolerance,
                    city = prefs.city.ifBlank { "" },
                    yearMin = FormatUtils.parseLocalizedInt(prefs.yearMin),
                    yearMax = FormatUtils.parseLocalizedInt(prefs.yearMax),
                    floorMin = FormatUtils.parseLocalizedInt(prefs.floorMin),
                    floorMax = FormatUtils.parseLocalizedInt(prefs.floorMax),
                    wantParking = prefs.wantParking,
                    wantStorage = prefs.wantStorage,
                    wantElevator = prefs.wantElevator,
                    socialLinks = state.editSocialLinks.filterValues { it.isNotBlank() }.ifEmpty { null },
                    activeChannels = state.editActiveChannels.filter { it in CrmContactChannels.allKeys }.toList()
                        .ifEmpty { null },
                ),
            )) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(isSubmitting = false, showEditSheet = false, successMessage = "ذخیره شد")
                    }
                    load()
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isSubmitting = false, error = result.message)
                }
            }
        }
    }

    fun changeStatus(newStatus: String) {
        if (newStatus == CrmConstants.LEGACY_ARCHIVE_STATUS) {
            toggleArchiveSheet(true)
            return
        }
        if (_uiState.value.data?.contact?.isArchived == true) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            when (val result = crmRepository.updateContact(contactId, ContactUpdateRequest(status = newStatus))) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(isSubmitting = false, successMessage = "وضعیت به‌روز شد", editStatus = newStatus)
                    }
                    maybeOpenSmartMatchAfterStatus(newStatus)
                    load()
                }
                is ApiResult.Error -> _uiState.update { it.copy(isSubmitting = false, error = result.message) }
            }
        }
    }

    fun toggleArchiveSheet(show: Boolean) {
        if (show && _uiState.value.data?.canEdit != true) return
        _uiState.update {
            it.copy(
                showArchiveSheet = show,
                archiveReason = if (show) it.archiveReason.ifBlank { CrmConstants.ARCHIVE_REASONS[1] } else it.archiveReason,
            )
        }
    }

    fun onArchiveReasonChange(value: String) = _uiState.update { it.copy(archiveReason = value) }

    fun onArchiveNoteChange(value: String) = _uiState.update { it.copy(archiveNote = value) }

    fun onReactivationDueChange(value: String) = _uiState.update { it.copy(reactivationDueJalali = value) }

    fun archiveContact() {
        if (_uiState.value.isSubmitting) return
        val state = _uiState.value
        if (state.data?.canEdit != true) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, error = null) }
            when (
                val result = crmRepository.archiveContact(
                    contactId = contactId,
                    reason = state.archiveReason.trim(),
                    note = state.archiveNote.trim(),
                    reactivationDueJalali = state.reactivationDueJalali.trim(),
                )
            ) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            showArchiveSheet = false,
                            archiveNote = "",
                            reactivationDueJalali = "",
                            successMessage = "مخاطب بایگانی شد",
                        )
                    }
                    load()
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isSubmitting = false, error = result.message)
                }
            }
        }
    }

    fun toggleRestoreSheet(show: Boolean) {
        if (show && _uiState.value.data?.canEdit != true) return
        _uiState.update { it.copy(showRestoreSheet = show) }
    }

    fun onRestoreStatusChange(value: String) = _uiState.update { it.copy(restoreStatus = value) }

    fun toggleArchiveDueEditSheet(show: Boolean) {
        if (show && _uiState.value.data?.canEdit != true) return
        val contact = _uiState.value.data?.contact
        _uiState.update {
            it.copy(
                showArchiveDueEditSheet = show,
                archiveDueEditJalali = if (show) {
                    contact?.archiveDueStatus?.jalali?.takeIf { j -> j.isNotBlank() }
                        ?: contact?.archiveReactivationDue?.let { iso ->
                            ir.divarfiling.mobile.core.design.DateUtils.formatJalaliDate(iso).orEmpty()
                        }.orEmpty()
                } else {
                    it.archiveDueEditJalali
                },
            )
        }
    }

    fun onArchiveDueEditJalaliChange(value: String) = _uiState.update { it.copy(archiveDueEditJalali = value) }

    fun saveArchiveDueEdit() {
        if (_uiState.value.isSubmitting) return
        val jalali = _uiState.value.archiveDueEditJalali.trim()
        if (jalali.isBlank()) {
            _uiState.update { it.copy(error = "تاریخ سررسید را وارد کنید") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, error = null) }
            when (val result = crmRepository.setContactArchiveReactivationDue(contactId, reactivationDueJalali = jalali)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            showArchiveDueEditSheet = false,
                            successMessage = "سررسید بازبینی ثبت شد",
                        )
                    }
                    load()
                }
                is ApiResult.Error -> _uiState.update { it.copy(isSubmitting = false, error = result.message) }
            }
        }
    }

    fun clearArchiveDueEdit() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, error = null) }
            when (val result = crmRepository.setContactArchiveReactivationDue(contactId, clear = true)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            showArchiveDueEditSheet = false,
                            successMessage = "سررسید حذف شد",
                        )
                    }
                    load()
                }
                is ApiResult.Error -> _uiState.update { it.copy(isSubmitting = false, error = result.message) }
            }
        }
    }

    fun restoreContact() {
        if (_uiState.value.isSubmitting) return
        val contact = _uiState.value.data?.contact ?: return
        if (_uiState.value.data?.canEdit != true) return
        val needsLegacy = CrmConstants.needsLegacyRestoreStatus(contact)
        val restoreStatus = _uiState.value.restoreStatus.trim()
        if (needsLegacy && restoreStatus !in CrmConstants.COMMUNICATION_STATUSES) {
            _uiState.update { it.copy(error = "مرحله ارتباط برای بازیابی الزامی است") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, error = null) }
            when (
                val result = crmRepository.restoreContact(
                    contactId = contactId,
                    restoreStatus = if (needsLegacy) restoreStatus else "",
                )
            ) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            showRestoreSheet = false,
                            successMessage = "مخاطب بازیابی شد",
                        )
                    }
                    load()
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isSubmitting = false, error = result.message)
                }
            }
        }
    }

    fun linkListing(token: String, title: String, link: String) {
        viewModelScope.launch {
            when (crmRepository.linkListing(contactId, LinkListingRequest(token, title, link = link))) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(successMessage = "آگهی لینک شد") }
                    load()
                }
                is ApiResult.Error -> _uiState.update { it.copy(error = it.error) }
            }
        }
    }

    fun toggleSendFilingSheet(show: Boolean) {
        _uiState.update {
            it.copy(
                showSendFilingSheet = show,
                filingPickerStep = 0,
                selectedDatasetId = null,
                filingListings = emptyList(),
                filingDatasetQuery = "",
                filingListingQuery = "",
                selectedListingToken = null,
                sendListingNote = if (show) it.sendListingNote else "",
                showTemplatePicker = false,
            )
        }
        if (show) {
            loadFilingDatasets()
            if (_uiState.value.messageTemplates.isEmpty()) loadMessageTemplates()
        }
    }

    fun loadMessageTemplates() {
        viewModelScope.launch {
            _uiState.update { it.copy(templatesLoading = true) }
            when (val result = extrasRepository.getMessageTemplates()) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(messageTemplates = result.data, templatesLoading = false)
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(templatesLoading = false, error = result.message)
                }
            }
        }
    }

    fun loadFilingDatasets() {
        viewModelScope.launch {
            _uiState.update { it.copy(isFilingLoading = true) }
            when (val result = filingRepository.getDatasets(pageSize = 50)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(filingDatasets = result.data.items, isFilingLoading = false)
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isFilingLoading = false, error = result.message)
                }
            }
        }
    }

    fun onFilingDatasetQueryChange(query: String) {
        _uiState.update { it.copy(filingDatasetQuery = query) }
    }

    fun onFilingListingQueryChange(query: String) {
        val datasetId = _uiState.value.selectedDatasetId ?: return
        _uiState.update { it.copy(filingListingQuery = query) }
        filingListingSearchJob?.cancel()
        filingListingSearchJob = viewModelScope.launch {
            kotlinx.coroutines.delay(300)
            loadFilingListings(datasetId, query)
        }
    }

    fun selectFilingListing(token: String) {
        _uiState.update { it.copy(selectedListingToken = token) }
    }

    fun sendSelectedListingFromFiling(shareViaWhatsApp: Boolean = false) {
        val listing = _uiState.value.filingListings.find {
            it.token == _uiState.value.selectedListingToken
        } ?: return
        sendListingFromFiling(listing, shareViaWhatsApp)
    }

    private fun loadFilingListings(datasetId: String, query: String = _uiState.value.filingListingQuery) {
        viewModelScope.launch {
            _uiState.update { it.copy(isFilingLoading = true) }
            when (val result = filingRepository.getListings(datasetId, query = query, pageSize = 50)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(
                        filingListings = result.data.items,
                        isFilingLoading = false,
                        selectedListingToken = it.selectedListingToken?.takeIf { token ->
                            result.data.items.any { listing -> listing.token == token }
                        },
                    )
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isFilingLoading = false, error = result.message)
                }
            }
        }
    }

    fun selectFilingDataset(datasetId: String) {
        _uiState.update {
            it.copy(
                selectedDatasetId = datasetId,
                filingPickerStep = 1,
                isFilingLoading = true,
                filingListings = emptyList(),
                filingListingQuery = "",
                selectedListingToken = null,
            )
        }
        loadFilingListings(datasetId)
    }

    fun backToFilingDatasets() {
        _uiState.update {
            it.copy(
                filingPickerStep = 0,
                selectedDatasetId = null,
                filingListings = emptyList(),
                filingListingQuery = "",
                selectedListingToken = null,
            )
        }
    }

    fun sendListingFromFiling(listing: ListingDto, shareViaWhatsApp: Boolean = false) {
        val note = _uiState.value.sendListingNote.trim()
        val priceText = listing.price?.toString().orEmpty()
        val areaText = listing.area?.toString().orEmpty()
        val shareMessage = ListingMessageFormatter.fromListing(listing, note)
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            when (val result = crmRepository.sendListing(
                contactId,
                SendListingRequest(
                    token = listing.token,
                    title = listing.title.orEmpty(),
                    price = priceText,
                    area = areaText,
                    link = listing.shareLink.orEmpty(),
                    note = note,
                    shareMessage = shareMessage,
                ),
            )) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            showSendFilingSheet = false,
                            sendListingNote = "",
                            successMessage = "فایل به مخاطب ارسال شد",
                            pendingSocialShare = if (shareViaWhatsApp) {
                                PendingContactSocialShare(
                                    channel = "whatsapp",
                                    message = shareMessage,
                                    phone = _uiState.value.data?.contact?.phone,
                                    socialLinks = _uiState.value.data?.contact?.socialLinks.orEmpty(),
                                )
                            } else {
                                null
                            },
                        )
                    }
                    load()
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isSubmitting = false, error = result.message)
                }
            }
        }
    }

    fun toggleMatchesSheet(show: Boolean) {
        if (show) {
            _uiState.update {
                it.copy(
                    showMatchesSheet = true,
                    matchSuggestNote = it.matchSuggestNote,
                    showMatchTemplatePicker = false,
                    matchesData = null,
                    matchesPaginationError = null,
                    matchesLoadingMoreCrm = false,
                    matchesLoadingMoreDivar = false,
                    matchesLoading = false,
                )
            }
            loadMatches(openSheet = true, reset = true)
        } else {
            matchesLoadGeneration += 1
            _uiState.update {
                it.copy(
                    showMatchesSheet = false,
                    matchSuggestNote = "",
                    showMatchTemplatePicker = false,
                    matchesData = null,
                    matchesPaginationError = null,
                    matchesLoadingMoreCrm = false,
                    matchesLoadingMoreDivar = false,
                    matchesLoading = false,
                )
            }
        }
    }

    fun loadMatches(openSheet: Boolean = false, reset: Boolean = false) {
        if (!reset && _uiState.value.matchesLoading) return
        val generation = ++matchesLoadGeneration
        pendingContactMatchRetry = null
        _uiState.update {
            it.copy(matchesLoading = true, showMatchesSheet = openSheet || it.showMatchesSheet,
                error = null, matchesPaginationError = null, matchesData = null,
                matchesLoadingMoreCrm = false, matchesLoadingMoreDivar = false)
        }
        viewModelScope.launch {
            when (
                val result = crmRepository.getContactMatches(
                    contactId = contactId,
                    crmPage = 1,
                    divarPage = 1,
                    pageSize = MATCH_PAGE_SIZE,
                )
            ) {
                is ApiResult.Success -> {
                    if (generation != matchesLoadGeneration) return@launch
                    _uiState.update {
                        it.copy(
                            matchesData = result.data,
                            matchesLoading = false,
                            matchesSelectionSession = it.matchesSelectionSession + 1,
                        )
                    }
                }
                is ApiResult.Error -> {
                    if (generation != matchesLoadGeneration) return@launch
                    _uiState.update {
                        it.copy(matchesLoading = false, error = result.message)
                    }
                }
            }
        }
    }

    fun loadMoreContactMatchesCrm() {
        loadMoreContactMatches(source = ContactMatchPageSource.CRM)
    }

    fun loadMoreContactMatchesDivar() {
        loadMoreContactMatches(source = ContactMatchPageSource.DIVAR)
    }

    fun retryContactMatchesPagination() {
        when (pendingContactMatchRetry) {
            ContactMatchPageSource.CRM -> loadMoreContactMatchesCrm()
            ContactMatchPageSource.DIVAR -> loadMoreContactMatchesDivar()
            null -> loadMatches(reset = true)
        }
    }

    private fun loadMoreContactMatches(source: ContactMatchPageSource) {
        val current = _uiState.value
        val data = current.matchesData ?: return
        val hasMore = when (source) {
            ContactMatchPageSource.CRM -> resolveContactCrmHasMore(data)
            ContactMatchPageSource.DIVAR -> resolveContactDivarHasMore(data)
        }
        if (!data.eligible || !hasMore) return
        if (current.matchesLoading || current.matchesLoadingMoreCrm || current.matchesLoadingMoreDivar) return

        val nextCrmPage = if (source == ContactMatchPageSource.CRM) {
            (data.crmPage.takeIf { it > 0 } ?: 1) + 1
        } else {
            data.crmPage.takeIf { it > 0 } ?: 1
        }
        val nextDivarPage = if (source == ContactMatchPageSource.DIVAR) {
            (data.divarPage.takeIf { it > 0 } ?: 1) + 1
        } else {
            data.divarPage.takeIf { it > 0 } ?: 1
        }
        val generation = matchesLoadGeneration

        pendingContactMatchRetry = source
        _uiState.update {
            it.copy(matchesPaginationError = null,
                matchesLoadingMoreCrm = source == ContactMatchPageSource.CRM,
                matchesLoadingMoreDivar = source == ContactMatchPageSource.DIVAR)
        }
        viewModelScope.launch {
            when (
                val result = crmRepository.getContactMatches(
                    contactId = contactId,
                    crmPage = nextCrmPage,
                    divarPage = nextDivarPage,
                    pageSize = MATCH_PAGE_SIZE,
                )
            ) {
                is ApiResult.Success -> {
                    if (generation != matchesLoadGeneration) return@launch
                    if (!result.data.eligible || (source == ContactMatchPageSource.CRM && result.data.crmPage < nextCrmPage) ||
                        (source == ContactMatchPageSource.DIVAR && result.data.divarPage < nextDivarPage)) {
                        _uiState.update { it.copy(matchesLoadingMoreCrm = false, matchesLoadingMoreDivar = false,
                            matchesPaginationError = "نتایج تغییر کرده‌اند؛ فهرست را تازه‌سازی کنید.") }
                        return@launch
                    }
                    pendingContactMatchRetry = null
                    _uiState.update { state ->
                        val merged = mergeContactMatchesPage(state.matchesData, result.data, source)
                        state.copy(
                            matchesData = merged,
                            matchesLoadingMoreCrm = false,
                            matchesLoadingMoreDivar = false,
                            matchesPaginationError = null,
                        )
                    }
                }
                is ApiResult.Error -> {
                    if (generation != matchesLoadGeneration) return@launch
                    _uiState.update {
                        it.copy(
                            matchesLoadingMoreCrm = false,
                            matchesLoadingMoreDivar = false,
                            matchesPaginationError = result.message,
                        )
                    }
                }
            }
        }
    }

    fun dismissMatch(match: PropertyMatchDto) {
        if (_uiState.value.isSubmitting || _uiState.value.matchesLoading || _uiState.value.data?.canEdit != true) return
        val current = _uiState.value.matchesData ?: return
        if (!current.eligible || (current.crmMatches + current.divarMatches + current.matchGroups.flatMap { it.crmMatches + it.divarMatches }).none { contactMatchSelectionKey(it) == contactMatchSelectionKey(match) }) return
        _uiState.update { it.copy(isSubmitting = true, error = null) }
        viewModelScope.launch {
            when (val result = crmRepository.dismissContactMatch(contactId, match.copy(requireActive = true))) {
                is ApiResult.Success -> {
                    matchesLoadGeneration += 1
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            matchesData = null,
                            matchesSelectionSession = it.matchesSelectionSession + 1,
                            successMessage = "این فایل دیگر برای این مخاطب پیشنهاد نمی‌شود",
                        )
                    }
                    if (_uiState.value.showMatchesSheet) loadMatches(reset = true)
                }
                is ApiResult.Error -> _uiState.update { it.copy(isSubmitting = false, error = result.message) }
            }
        }
    }

    fun suggestMatches(matches: List<PropertyMatchDto>, shareChannel: String? = null) {
        val uniqueMatches = matches.distinctBy { contactMatchSelectionKey(it) }
        if (uniqueMatches.isEmpty() || _uiState.value.isSubmitting || _uiState.value.matchesLoading || _uiState.value.data?.canEdit != true) return
        val current = _uiState.value.matchesData
        if (current?.eligible != true || uniqueMatches.any {
                when (it.source) {
                    "crm" -> (it.propertyId ?: 0L) <= 0L
                    "divar" -> it.token.isNullOrBlank() && (it.listingId ?: 0L) <= 0L
                    else -> true
                }
            }) {
            _uiState.update { it.copy(error = "اطلاعات پیشنهاد معتبر نیست؛ فهرست را تازه‌سازی کنید.") }
            return
        }
        val available = (current.crmMatches + current.divarMatches +
            current.matchGroups.flatMap { it.crmMatches + it.divarMatches })
            .map { contactMatchSelectionKey(it) }.toSet()
        if (uniqueMatches.any { contactMatchSelectionKey(it) !in available }) {
            _uiState.update { it.copy(error = "برخی فایل‌ها دیگر در نتایج فعلی نیستند؛ انتخاب را بررسی کنید.") }
            return
        }
        val note = _uiState.value.matchSuggestNote.trim().ifBlank { null }
        val contact = _uiState.value.data?.contact
        _uiState.update { it.copy(isSubmitting = true, error = null) }
        viewModelScope.launch {
            when (val result = crmRepository.suggestContactMatches(contactId, uniqueMatches, note, requirePublicLinks = shareChannel != null, requireAll = true)) {
                is ApiResult.Success -> {
                    if (result.data.suggestedCount != uniqueMatches.size) {
                        _uiState.update { it.copy(isSubmitting = false,
                            error = "تعداد پیشنهادهای ثبت‌شده با انتخاب شما یکسان نیست؛ فهرست را تازه‌سازی کنید.") }
                        return@launch
                    }
                    val recipient = result.data.suggestions.firstOrNull { it.customerId == contactId }
                    val shareText = (recipient?.whatsappText ?: result.data.whatsappText)?.takeIf { it.isNotBlank() }
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            showMatchesSheet = false,
                            matchesData = null,
                            matchSuggestNote = "",
                            showMatchTemplatePicker = false,
                            successMessage = if (shareChannel != null && shareText == null) "پیشنهاد ثبت شد؛ متن ارسال آماده نیست" else "${result.data.suggestedCount} ملک پیشنهاد شد",
                            pendingSocialShare = if (shareChannel != null && shareText != null) {
                                PendingContactSocialShare(
                                    channel = shareChannel,
                                    message = shareText,
                                    phone = recipient?.phone ?: contact?.phone,
                                    socialLinks = recipient?.socialLinks?.takeIf { it.isNotEmpty() } ?: contact?.socialLinks.orEmpty(),
                                )
                            } else {
                                null
                            },
                        )
                    }
                    load()
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isSubmitting = false, error = result.message)
                }
            }
        }
    }

    fun shareRelatedProperties(items: List<ContactPortfolioShareItem>, channel: String) {
        val contact = _uiState.value.data?.contact ?: return
        if (items.isEmpty() || _uiState.value.portfolioSharePreview != null || _uiState.value.isSubmitting || _uiState.value.data?.canEdit != true) return
        val unique = items.distinct()
        val detail = _uiState.value.data ?: return
        if (unique.any { item ->
                when (item.source) {
                    "crm" -> detail.properties.none { it.id == item.propertyId }
                    "divar" -> detail.linkedListings.none { it.id == item.listingId }
                    else -> true
                }
            }) {
            _uiState.update { it.copy(error = "فایل انتخاب‌شده دیگر در پرونده مخاطب موجود نیست.") }
            return
        }
        _uiState.update { it.copy(isSubmitting = true, error = null) }
        viewModelScope.launch {
            when (val result = crmRepository.shareContactPortfolio(contactId, unique)) {
                is ApiResult.Success -> {
                    if (result.data.count != unique.size || result.data.text.isBlank()) {
                        _uiState.update { it.copy(isSubmitting = false, error = "پیام کامل آماده نشد؛ فایل‌ها را بررسی کنید.") }
                        return@launch
                    }
                    _uiState.update {
                        it.copy(isSubmitting = false, portfolioSharePreview = PendingContactSocialShare(
                            channel = channel, message = result.data.text,
                            phone = contact.phone, socialLinks = contact.socialLinks,
                        ))
                    }
                }
                is ApiResult.Error -> _uiState.update { it.copy(isSubmitting = false, error = result.message) }
            }
        }
    }

    fun uploadDocument(uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            when (val result = crmRepository.uploadDocument(contactId, uri)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(isSubmitting = false, successMessage = "مدرک آپلود شد")
                    }
                    load()
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isSubmitting = false, error = result.message)
                }
            }
        }
    }

    fun deleteDocument(documentId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            when (val result = crmRepository.deleteDocument(contactId, documentId)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(isSubmitting = false, successMessage = "مدرک حذف شد")
                    }
                    load()
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isSubmitting = false, error = result.message)
                }
            }
        }
    }

    private fun buildShareMessage(title: String?, link: String?, note: String): String {
        return listOfNotNull(
            title?.takeIf { it.isNotBlank() },
            link?.takeIf { it.isNotBlank() },
            note.takeIf { it.isNotBlank() },
        ).joinToString("\n")
    }

    fun onSendListingNoteChange(v: String) = _uiState.update { it.copy(sendListingNote = v) }
    fun toggleTemplatePicker(show: Boolean) = _uiState.update { it.copy(showTemplatePicker = show) }
    fun applyMessageTemplate(template: MessageTemplateDto) = _uiState.update {
        val current = it.sendListingNote.trim()
        val next = if (current.isBlank()) {
            template.body.trim()
        } else {
            "$current\n\n${template.body.trim()}"
        }
        it.copy(sendListingNote = next, showTemplatePicker = false)
    }
    fun onMatchSuggestNoteChange(v: String) = _uiState.update { it.copy(matchSuggestNote = v) }
    fun toggleMatchTemplatePicker(show: Boolean) = _uiState.update { it.copy(showMatchTemplatePicker = show) }
    fun applyMatchMessageTemplate(template: MessageTemplateDto) = _uiState.update {
        val current = it.matchSuggestNote.trim()
        val next = if (current.isBlank()) {
            template.body.trim()
        } else {
            "$current\n\n${template.body.trim()}"
        }
        it.copy(matchSuggestNote = next, showMatchTemplatePicker = false)
    }
    fun rewritePortfolioMessage(text: String, onResult: (String?, String?) -> Unit) {
        if (text.isBlank()) return
        viewModelScope.launch {
            when (val result = extrasRepository.aiShareCopy(
                AiShareCopyRequest(AiShareCopyMode.MESSAGE, text.take(1500))
            )) {
                is ApiResult.Success -> {
                    val generated = result.data.text.trim()
                    onResult(generated.takeIf { it.isNotBlank() },
                        if (generated.isBlank()) "متن تولیدشده خالی است." else null)
                }
                is ApiResult.Error -> onResult(null, result.message)
            }
        }
    }

    fun clearPortfolioSharePreview() = _uiState.update { it.copy(portfolioSharePreview = null) }

    fun clearPendingSocialShare() = _uiState.update { it.copy(pendingSocialShare = null) }
    fun toggleNoteDialog(show: Boolean) = _uiState.update { it.copy(showNoteDialog = show) }
    fun toggleReminderDialog(show: Boolean) = _uiState.update {
        if (show) {
            it.copy(showReminderDialog = true, editingReminderId = null)
        } else {
            it.copy(
                showReminderDialog = false,
                editingReminderId = null,
                reminderTitle = "",
                reminderNote = "",
                reminderRecurrence = "",
            )
        }
    }
    fun toggleEditSheet(show: Boolean) {
        if (show) {
            _uiState.update { it.copy(showEditSheet = true, showDiscardEditDialog = false) }
            loadEditNeighborhoods()
        } else {
            requestDismissEdit()
        }
    }

    private var editLocationCatalogLoaded = false

    private fun loadEditNeighborhoods() {
        if (editLocationCatalogLoaded) return
        viewModelScope.launch {
            when (val result = crmRepository.getLocationCatalog()) {
                is ApiResult.Success -> {
                    editLocationCatalogLoaded = true
                    _uiState.update {
                        it.copy(
                            editDatasetNeighborhoods = result.data.neighborhoods,
                            editDatasetStreets = result.data.streets,
                        )
                    }
                }
                is ApiResult.Error -> Unit
            }
        }
    }

    fun requestDismissEdit() {
        val state = _uiState.value
        if (state.showEditSheet && isContactEditDirty(state)) {
            _uiState.update { it.copy(showEditSheet = false, showDiscardEditDialog = true) }
        } else {
            _uiState.update { it.copy(showEditSheet = false, showDiscardEditDialog = false) }
        }
    }

    fun cancelDiscardEdit() {
        _uiState.update { it.copy(showDiscardEditDialog = false, showEditSheet = true) }
    }

    fun confirmDiscardEdit() {
        val contact = _uiState.value.data?.contact
        _uiState.update {
            if (contact == null) {
                it.copy(showDiscardEditDialog = false, showEditSheet = false)
            } else {
                val editFields = editFieldsFromContact(contact)
                it.copy(
                    showDiscardEditDialog = false,
                    showEditSheet = false,
                    editName = editFields.editName,
                    editPhone = editFields.editPhone,
                    editPhoneAlt = editFields.editPhoneAlt,
                    editEmail = editFields.editEmail,
                    editJob = editFields.editJob,
                    editGender = editFields.editGender,
                    editCompanyName = editFields.editCompanyName,
                    editNationalId = editFields.editNationalId,
                    editLeaseDeadline = editFields.editLeaseDeadline,
                    editSource = editFields.editSource,
                    editMatchingTolerance = editFields.editMatchingTolerance,
                    editStatus = editFields.editStatus,
                    editCustomerType = editFields.editCustomerType,
                    editPriority = editFields.editPriority,
                    editTags = editFields.editTags,
                    editMoney = editFields.editMoney,
                    editPrefs = editFields.editPrefs,
                    editBuilder = editFields.editBuilder,
                    editNotes = editFields.editNotes,
                    editActiveChannels = editFields.editActiveChannels,
                    editSocialLinks = editFields.editSocialLinks,
                )
            }
        }
    }

    private fun isContactEditDirty(state: ContactDetailUiState): Boolean {
        val contact = state.data?.contact ?: return false
        val money = state.editMoney
        val prefs = state.editPrefs
        val builder = state.editBuilder
        val contactTolerance = contact.matchingTolerancePercent ?: 20
        return state.editName != contact.fullName ||
            state.editPhone != contact.phone.orEmpty() ||
            state.editPhoneAlt != contact.phoneAlt.orEmpty() ||
            state.editEmail != contact.email.orEmpty() ||
            state.editJob != contact.job.orEmpty() ||
            state.editGender != contact.gender ||
            state.editCompanyName != contact.companyName.orEmpty() ||
            state.editNationalId != contact.nationalId.orEmpty() ||
            state.editLeaseDeadline != DateUtils.formatJalaliDate(contact.leaseDeadline).orEmpty() ||
            state.editSource != contact.source.orEmpty() ||
            state.editMatchingTolerance != contactTolerance ||
            state.editStatus != contact.status.orEmpty() ||
            state.editCustomerType != contact.customerType.orEmpty() ||
            state.editPriority != contact.priority.orEmpty() ||
            state.editTags != contact.tags.orEmpty() ||
            state.editNotes != contact.notes.orEmpty() ||
            money.budgetMin != contact.budgetMin?.toString().orEmpty() ||
            money.budgetMax != contact.budgetMax?.toString().orEmpty() ||
            money.depositMin != contact.depositMin?.toString().orEmpty() ||
            money.depositMax != contact.depositMax?.toString().orEmpty() ||
            money.rentMin != contact.rentMin?.toString().orEmpty() ||
            money.rentMax != contact.rentMax?.toString().orEmpty() ||
            builder.buyBudgetMin != contact.builderBuyBudgetMin?.toString().orEmpty() ||
            builder.buyBudgetMax != contact.builderBuyBudgetMax?.toString().orEmpty() ||
            builder.buyMinArea != contact.builderBuyMinArea?.toString().orEmpty() ||
            builder.buyMaxArea != contact.builderBuyMaxArea?.toString().orEmpty() ||
            builder.buyAreas != contact.builderBuyAreas.orEmpty() ||
            builder.buyPropertyTypes != contact.builderBuyPropertyTypes.orEmpty()
                .ifBlank { "ویلا, کلنگی, زمین" } ||
            prefs.propertyTypes != resolveContactPropertyTypes(contact.propertyTypes, contact.propertyType) ||
            prefs.rooms != contact.rooms.orEmpty() ||
            prefs.roomsMin != contact.roomsMin?.toString().orEmpty() ||
            prefs.roomsMax != contact.roomsMax?.toString().orEmpty() ||
            prefs.minArea != contact.minArea?.toString().orEmpty() ||
            prefs.maxArea != contact.maxArea?.toString().orEmpty() ||
            prefs.areas != contact.areas.orEmpty() ||
            prefs.streets != contact.streets.orEmpty() ||
            prefs.city != contact.city.orEmpty() ||
            prefs.district != contact.district.orEmpty() ||
            prefs.yearMin != contact.yearMin?.toString().orEmpty() ||
            prefs.yearMax != contact.yearMax?.toString().orEmpty() ||
            prefs.floorMin != contact.floorMin?.toString().orEmpty() ||
            prefs.floorMax != contact.floorMax?.toString().orEmpty() ||
            prefs.wantParking != contact.wantParking ||
            prefs.wantStorage != contact.wantStorage ||
            prefs.wantElevator != contact.wantElevator ||
            state.editActiveChannels != contact.activeChannels.orEmpty().toSet() ||
            state.editSocialLinks != contact.socialLinks.orEmpty()
    }

    fun openActivitySheet(type: String = "پیگیری", content: String = "") = _uiState.update {
        it.copy(
            showActivitySheet = true,
            selectedActivityType = type,
            activityContent = content,
            selectedActivityStatus = defaultStatusForActivityType(type),
        )
    }

    fun toggleActivitySheet(show: Boolean) = _uiState.update {
        if (show) {
            it.copy(
                showActivitySheet = true,
                selectedActivityStatus = defaultStatusForActivityType(it.selectedActivityType),
            )
        } else {
            it.copy(showActivitySheet = false, activityContent = "")
        }
    }
    fun onNoteChange(v: String) = _uiState.update { it.copy(noteText = v) }
    fun onReminderTitleChange(v: String) = _uiState.update { it.copy(reminderTitle = v) }
    fun onReminderNoteChange(v: String) = _uiState.update { it.copy(reminderNote = v) }
    fun onReminderDueChange(millis: Long) = _uiState.update { it.copy(reminderDueMillis = millis) }
    fun onReminderRecurrenceChange(v: String) = _uiState.update { it.copy(reminderRecurrence = v) }
    fun onEditNameChange(v: String) = _uiState.update { it.copy(editName = v) }
    fun onEditPhoneChange(v: String) = _uiState.update { state ->
        state.copy(
            editPhone = PhoneNormalizer.normalize(v),
            editSocialLinks = CrmContactChannels.syncPhoneDerivedSocialLinks(
                activeChannels = state.editActiveChannels,
                phone = PhoneNormalizer.normalize(v),
                currentLinks = state.editSocialLinks,
                previousPhone = state.editPhone,
            ),
        )
    }
    fun onEditPhoneAltChange(v: String) = _uiState.update { it.copy(editPhoneAlt = v) }
    fun onEditEmailChange(v: String) = _uiState.update { it.copy(editEmail = v) }
    fun onEditJobChange(v: String) = _uiState.update { it.copy(editJob = v) }
    fun onEditGenderChange(v: String?) = _uiState.update { it.copy(editGender = v) }
    fun onEditCompanyNameChange(v: String) = _uiState.update { it.copy(editCompanyName = v) }
    fun onEditNationalIdChange(v: String) = _uiState.update { it.copy(editNationalId = v) }
    fun onEditLeaseDeadlineChange(v: String) = _uiState.update { it.copy(editLeaseDeadline = v) }
    fun onEditSourceChange(v: String) = _uiState.update { it.copy(editSource = v) }
    fun onEditMatchingToleranceChange(v: Int) = _uiState.update { it.copy(editMatchingTolerance = v) }
    fun onEditStatusChange(v: String) = _uiState.update { it.copy(editStatus = v) }
    fun onEditCustomerTypeChange(v: String) = _uiState.update { it.copy(editCustomerType = v) }
    fun onEditPriorityChange(v: String) = _uiState.update { it.copy(editPriority = v) }
    fun onEditTagsChange(v: String) = _uiState.update { it.copy(editTags = v) }
    fun onEditBudgetMinChange(v: String) = _uiState.update { it.copy(editMoney = it.editMoney.copy(budgetMin = v)) }
    fun onEditBudgetMaxChange(v: String) = _uiState.update { it.copy(editMoney = it.editMoney.copy(budgetMax = v)) }
    fun onEditDepositMinChange(v: String) = _uiState.update { it.copy(editMoney = it.editMoney.copy(depositMin = v)) }
    fun onEditDepositMaxChange(v: String) = _uiState.update { it.copy(editMoney = it.editMoney.copy(depositMax = v)) }
    fun onEditRentMinChange(v: String) = _uiState.update { it.copy(editMoney = it.editMoney.copy(rentMin = v)) }
    fun onEditRentMaxChange(v: String) = _uiState.update { it.copy(editMoney = it.editMoney.copy(rentMax = v)) }
    fun onEditPropertyTypeChange(v: String) = _uiState.update {
        it.copy(editPrefs = it.editPrefs.withPropertyTypes(listOfNotNull(v.takeIf { type -> type.isNotBlank() })))
    }

    fun onEditPropertyTypesChange(types: List<String>) = _uiState.update {
        it.copy(editPrefs = it.editPrefs.withPropertyTypes(types))
    }
    fun onEditRoomsChange(v: String) = _uiState.update { it.copy(editPrefs = it.editPrefs.copy(rooms = v)) }
    fun onEditRoomsMinChange(v: String) = _uiState.update { it.copy(editPrefs = it.editPrefs.copy(roomsMin = v)) }
    fun onEditRoomsMaxChange(v: String) = _uiState.update { it.copy(editPrefs = it.editPrefs.copy(roomsMax = v)) }
    fun onEditMinAreaChange(v: String) = _uiState.update { it.copy(editPrefs = it.editPrefs.copy(minArea = v)) }
    fun onEditMaxAreaChange(v: String) = _uiState.update { it.copy(editPrefs = it.editPrefs.copy(maxArea = v)) }
    fun onEditAreasChange(v: String) = _uiState.update { it.copy(editPrefs = it.editPrefs.copy(areas = v)) }
    fun onEditStreetsChange(v: String) = _uiState.update { it.copy(editPrefs = it.editPrefs.copy(streets = v)) }
    fun onEditCityChange(v: String) = _uiState.update { it.copy(editPrefs = it.editPrefs.copy(city = v)) }
    fun onEditDistrictChange(v: String) = _uiState.update { it.copy(editPrefs = it.editPrefs.copy(district = v)) }
    fun onEditYearMinChange(v: String) = _uiState.update { it.copy(editPrefs = it.editPrefs.copy(yearMin = v)) }
    fun onEditYearMaxChange(v: String) = _uiState.update { it.copy(editPrefs = it.editPrefs.copy(yearMax = v)) }
    fun onEditFloorMinChange(v: String) = _uiState.update { it.copy(editPrefs = it.editPrefs.copy(floorMin = v)) }
    fun onEditFloorMaxChange(v: String) = _uiState.update { it.copy(editPrefs = it.editPrefs.copy(floorMax = v)) }
    fun onEditWantParkingChange(v: Boolean) = _uiState.update { it.copy(editPrefs = it.editPrefs.copy(wantParking = v)) }
    fun onEditWantStorageChange(v: Boolean) = _uiState.update { it.copy(editPrefs = it.editPrefs.copy(wantStorage = v)) }
    fun onEditWantElevatorChange(v: Boolean) = _uiState.update { it.copy(editPrefs = it.editPrefs.copy(wantElevator = v)) }
    fun onEditBuilderBuyBudgetMinChange(v: String) = _uiState.update { it.copy(editBuilder = it.editBuilder.copy(buyBudgetMin = v)) }
    fun onEditBuilderBuyBudgetMaxChange(v: String) = _uiState.update { it.copy(editBuilder = it.editBuilder.copy(buyBudgetMax = v)) }
    fun onEditBuilderBuyMinAreaChange(v: String) = _uiState.update { it.copy(editBuilder = it.editBuilder.copy(buyMinArea = v)) }
    fun onEditBuilderBuyMaxAreaChange(v: String) = _uiState.update { it.copy(editBuilder = it.editBuilder.copy(buyMaxArea = v)) }
    fun onEditBuilderBuyAreasChange(v: String) = _uiState.update { it.copy(editBuilder = it.editBuilder.copy(buyAreas = v)) }
    fun onEditBuilderBuyTypesChange(v: String) = _uiState.update { it.copy(editBuilder = it.editBuilder.copy(buyPropertyTypes = v)) }
    fun onEditNotesChange(v: String) = _uiState.update { it.copy(editNotes = v) }

    fun onEditToggleChannel(key: String, active: Boolean) = _uiState.update { state ->
        val next = state.editActiveChannels.toMutableSet()
        if (active) next.add(key) else next.remove(key)
        val nextLinks = state.editSocialLinks.toMutableMap()
        if (active) {
            if (nextLinks[key].isNullOrBlank()) CrmContactChannels.autoSocialHandle(key, state.editPhone)?.let { nextLinks[key] = it }
        } else if (CrmContactChannels.usesPhoneForSocialHandle(key) &&
            ContactLinkedListingShare.validMobile(nextLinks[key]) != null &&
            ContactLinkedListingShare.validMobile(nextLinks[key]) == ContactLinkedListingShare.validMobile(state.editPhone)) {
            nextLinks.remove(key)
        }
        state.copy(editActiveChannels = next, editSocialLinks = nextLinks)
    }

    fun onEditSocialLinkChange(key: String, value: String) = _uiState.update { state ->
        val next = state.editSocialLinks.toMutableMap()
        if (value.isBlank()) next.remove(key) else next[key] = value
        state.copy(editSocialLinks = next)
    }
    fun onActivityContentChange(v: String) = _uiState.update { it.copy(activityContent = v) }
    fun onActivityTypeChange(v: String) = _uiState.update {
        it.copy(
            selectedActivityType = v,
            selectedActivityStatus = defaultStatusForActivityType(v),
        )
    }
    fun onActivityStatusChange(v: String) = _uiState.update { it.copy(selectedActivityStatus = v) }

    fun openTeamAssign(mode: String) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    showTeamAssignSheet = true,
                    teamAssignMode = mode,
                    teamMembersLoading = true,
                    teamTransferNote = "",
                )
            }
            when (val result = teamRepository.getMembers(excludeSelf = true)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(
                        teamMembers = result.data.members,
                        selectedTeamMemberId = result.data.members.firstOrNull()?.id,
                        teamMembersLoading = false,
                    )
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(
                        showTeamAssignSheet = false,
                        teamMembersLoading = false,
                        error = result.message,
                    )
                }
            }
        }
    }

    fun dismissTeamAssign() = _uiState.update { it.copy(showTeamAssignSheet = false) }
    fun onTeamMemberSelect(id: Long) = _uiState.update { it.copy(selectedTeamMemberId = id) }
    fun onTeamTransferNoteChange(value: String) = _uiState.update { it.copy(teamTransferNote = value) }

    fun submitTeamAssign() {
        val state = _uiState.value
        val memberId = state.selectedTeamMemberId ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, error = null) }
            val result = if (state.teamAssignMode == "transfer") {
                teamRepository.transferLead(
                    contactId,
                    memberId,
                    state.teamTransferNote.ifBlank { null },
                )
            } else {
                teamRepository.assignContact(contactId, memberId)
            }
            when (result) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            showTeamAssignSheet = false,
                            successMessage = if (state.teamAssignMode == "transfer") {
                                "پرونده منتقل شد"
                            } else {
                                "مخاطب تخصیص داده شد"
                            },
                        )
                    }
                    load()
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isSubmitting = false, error = result.message)
                }
            }
        }
    }

    fun clearMessage() = _uiState.update { it.copy(successMessage = null, error = null) }

    fun toggleAgencySpaceSheet(show: Boolean) = _uiState.update { it.copy(showAgencySpaceSheet = show) }

    fun publishAgencySpace(
        visibility: String,
        contactShareLevel: String,
        memberIds: List<Long>,
        note: String,
    ) {
        val ctx = _uiState.value.data?.agencySpace ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(agencySpaceSubmitting = true) }
            val activeId = ctx.activeItemId
            val result = if (activeId != null) {
                teamRepository.updateAgencySpaceItem(
                    activeId,
                    ir.divarfiling.mobile.core.network.AgencySpaceUpdateRequest(
                        visibility = visibility,
                        contactShareLevel = contactShareLevel,
                        memberIds = memberIds,
                        note = note,
                    ),
                )
            } else {
                teamRepository.publishAgencySpaceContact(
                    ir.divarfiling.mobile.core.network.AgencySpacePublishRequest(
                        customerId = contactId,
                        visibility = visibility,
                        contactShareLevel = contactShareLevel,
                        memberIds = memberIds,
                        note = note,
                    ),
                )
            }
            when (result) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(
                        agencySpaceSubmitting = false,
                        showAgencySpaceSheet = false,
                        successMessage = "انتشار فضای آژانس به‌روز شد",
                    )
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(agencySpaceSubmitting = false, error = result.message)
                }
            }
            load()
        }
    }

    fun unpublishAgencySpace(itemId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(agencySpaceSubmitting = true) }
            when (val result = teamRepository.unpublishAgencySpaceItem(itemId)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(
                        agencySpaceSubmitting = false,
                        showAgencySpaceSheet = false,
                        successMessage = "انتشار لغو شد",
                    )
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(agencySpaceSubmitting = false, error = result.message)
                }
            }
            load()
        }
    }

    private fun maybeOpenSmartMatchAfterStatus(status: String) {
        val customerType = _uiState.value.data?.contact?.customerType
        if (!CrmConstants.isMatchEligible(customerType)) return
        if (!CrmConstants.shouldPromptSmartMatch(status)) return
        toggleMatchesSheet(true)
    }

    private fun parseMoneyInput(raw: String): Long? = FormatUtils.parseLocalizedLong(raw)

    private fun millisToIso(millis: Long): String {
        return Instant.ofEpochMilli(millis)
            .atZone(ZoneId.systemDefault())
            .toLocalDateTime()
            .format(isoFormatter)
    }
}

private data class ContactEditFieldsSnapshot(
    val editName: String,
    val editPhone: String,
    val editPhoneAlt: String,
    val editEmail: String,
    val editJob: String,
    val editGender: String?,
    val editCompanyName: String,
    val editNationalId: String,
    val editLeaseDeadline: String,
    val editSource: String,
    val editMatchingTolerance: Int,
    val editStatus: String,
    val editCustomerType: String,
    val editPriority: String,
    val editTags: String,
    val editMoney: ContactEditMoneyState,
    val editPrefs: ContactEditPrefsState,
    val editBuilder: ContactEditBuilderState,
    val editNotes: String,
    val editActiveChannels: Set<String>,
    val editSocialLinks: Map<String, String>,
)

private fun editFieldsFromContact(contact: ContactDto): ContactEditFieldsSnapshot = ContactEditFieldsSnapshot(
    editName = contact.fullName,
    editPhone = contact.phone.orEmpty(),
    editPhoneAlt = contact.phoneAlt.orEmpty(),
    editEmail = contact.email.orEmpty(),
    editJob = contact.job.orEmpty(),
    editGender = contact.gender,
    editCompanyName = contact.companyName.orEmpty(),
    editNationalId = contact.nationalId.orEmpty(),
    editLeaseDeadline = DateUtils.formatJalaliDate(contact.leaseDeadline).orEmpty(),
    editSource = contact.source.orEmpty(),
    editMatchingTolerance = contact.matchingTolerancePercent ?: 20,
    editStatus = contact.status.orEmpty(),
    editCustomerType = contact.customerType.orEmpty(),
    editPriority = contact.priority.orEmpty(),
    editTags = contact.tags.orEmpty(),
    editMoney = ContactEditMoneyState(
        budgetMin = contact.budgetMin?.toString().orEmpty(),
        budgetMax = contact.budgetMax?.toString().orEmpty(),
        depositMin = contact.depositMin?.toString().orEmpty(),
        depositMax = contact.depositMax?.toString().orEmpty(),
        rentMin = contact.rentMin?.toString().orEmpty(),
        rentMax = contact.rentMax?.toString().orEmpty(),
    ),
    editPrefs = ContactEditPrefsState(
        propertyType = contact.propertyType.orEmpty().ifBlank {
            if (contact.customerType == "سازنده") "آپارتمان" else ""
        },
        propertyTypes = resolveContactPropertyTypes(contact.propertyTypes, contact.propertyType),
        rooms = contact.rooms.orEmpty(),
        roomsMin = contact.roomsMin?.toString().orEmpty(),
        roomsMax = contact.roomsMax?.toString().orEmpty(),
        minArea = contact.minArea?.toString().orEmpty(),
        maxArea = contact.maxArea?.toString().orEmpty(),
        areas = contact.areas.orEmpty(),
        streets = contact.streets.orEmpty(),
        city = contact.city.orEmpty(),
        district = contact.district.orEmpty(),
        yearMin = contact.yearMin?.toString().orEmpty(),
        yearMax = contact.yearMax?.toString().orEmpty(),
        floorMin = contact.floorMin?.toString().orEmpty(),
        floorMax = contact.floorMax?.toString().orEmpty(),
        wantParking = contact.wantParking,
        wantStorage = contact.wantStorage,
        wantElevator = contact.wantElevator,
    ).let { prefs ->
        if (prefs.propertyTypes.isEmpty() && prefs.propertyType.isNotBlank() && prefs.propertyType != "سایر") {
            prefs.withPropertyTypes(listOf(prefs.propertyType))
        } else {
            prefs
        }
    },
    editBuilder = ContactEditBuilderState(
        buyBudgetMin = contact.builderBuyBudgetMin?.toString().orEmpty(),
        buyBudgetMax = contact.builderBuyBudgetMax?.toString().orEmpty(),
        buyMinArea = contact.builderBuyMinArea?.toString().orEmpty(),
        buyMaxArea = contact.builderBuyMaxArea?.toString().orEmpty(),
        buyAreas = contact.builderBuyAreas.orEmpty(),
        buyPropertyTypes = contact.builderBuyPropertyTypes.orEmpty()
            .ifBlank { "ویلا, کلنگی, زمین" },
    ),
    editNotes = contact.notes.orEmpty(),
    editActiveChannels = contact.activeChannels.orEmpty().toSet(),
    editSocialLinks = contact.socialLinks.orEmpty(),
)

private fun defaultStatusForActivityType(type: String): String = when (type) {
    "بازدید" -> "بازدید انجام شد"
    "تماس", "واتساپ", "پیامک", "پیگیری", "جلسه" -> "در حال پیگیری"
    else -> ""
}

private fun isoToMillis(value: String): Long? {
    return runCatching { java.time.OffsetDateTime.parse(value).toInstant().toEpochMilli() }
        .recoverCatching { Instant.parse(value).toEpochMilli() }
        .getOrNull()
}
