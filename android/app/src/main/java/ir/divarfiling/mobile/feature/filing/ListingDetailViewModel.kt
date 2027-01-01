package ir.divarfiling.mobile.feature.filing

import ir.divarfiling.mobile.feature.share.PublicShareMessageTemplate
import ir.divarfiling.mobile.feature.share.PublicShareAiDraft
import ir.divarfiling.mobile.feature.share.PublicShareAiState
import ir.divarfiling.mobile.core.network.AiShareCopyMode
import ir.divarfiling.mobile.core.network.AiShareCopyRequest

import ir.divarfiling.mobile.core.design.FormatUtils

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.divarfiling.mobile.core.design.DossierShareFormatter
import ir.divarfiling.mobile.core.design.DossierShareOptions
import ir.divarfiling.mobile.core.network.AdvertiserAnalysisFeedbackDto
import ir.divarfiling.mobile.core.network.AdvertiserFeedbackRequest
import ir.divarfiling.mobile.core.network.DivarSessionStatusDto
import ir.divarfiling.mobile.core.network.ListingDetailDto
import ir.divarfiling.mobile.core.network.ListingPublicShareUpdateRequest
import ir.divarfiling.mobile.core.network.ListingPublicShareDto
import ir.divarfiling.mobile.core.network.ReminderCreateRequest
import ir.divarfiling.mobile.core.network.ListingMetaDto
import ir.divarfiling.mobile.core.network.ListingMetaUpdateRequest
import ir.divarfiling.mobile.core.network.AiSummarizeListingRequest
import ir.divarfiling.mobile.core.network.ListingUpdateRequest
import ir.divarfiling.mobile.core.network.PropertyCreateRequest
import ir.divarfiling.mobile.core.network.PropertyDto
import ir.divarfiling.mobile.core.network.PropertyFolderCreateRequest
import ir.divarfiling.mobile.core.network.PropertyFolderDto
import ir.divarfiling.mobile.core.network.SendListingRequest
import ir.divarfiling.mobile.core.util.PhoneNormalizer
import ir.divarfiling.mobile.data.repository.ApiResult
import ir.divarfiling.mobile.data.repository.CrmRepository
import ir.divarfiling.mobile.data.repository.DealsRepository
import ir.divarfiling.mobile.data.repository.FilingRepository
import ir.divarfiling.mobile.data.repository.WorkspaceExtrasRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import android.os.SystemClock
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import javax.inject.Inject

data class ListingEditForm(
    val title: String = "",
    val price: String = "",
    val deposit: String = "",
    val rent: String = "",
    val area: String = "",
    val rooms: String = "",
    val floor: String = "",
    val totalFloors: String = "",
    val buildYear: String = "",
    val neighborhood: String = "",
    val city: String = "",
    val region: String = "",
    val street: String = "",
    val address: String = "",
    val latitude: String = "",
    val longitude: String = "",
    val description: String = "",
    val ownerName: String = "",
    val ownerPhone: String = "",
    val tenantName: String = "",
    val tenantPhone: String = "",
    val vacancyDate: String = "",
    val businessType: String = "",
    val link: String = "",
    val isExpired: Boolean = false,
    val isVacant: Boolean = false,
    val elevator: Boolean? = null,
    val parking: Boolean? = null,
    val storage: Boolean? = null,
    val balcony: Boolean? = null,
    val lobby: Boolean? = null,
    val pool: Boolean? = null,
    val roofGarden: Boolean? = null,
    val jacuzzi: Boolean? = null,
    val gym: Boolean? = null,
    val images: List<String> = emptyList(),
    val features: Map<String, String> = emptyMap(),
)

data class ListingDetailUiState(
    val listing: ListingDetailDto? = null,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isLinking: Boolean = false,
    val isSavingProperty: Boolean = false,
    val pendingCreatedPropertyId: Long? = null,
    val isSavingPhone: Boolean = false,
    val isSavingReminder: Boolean = false,
    val isSavingEdit: Boolean = false,
    val ownerNameDraft: String = "",
    val ownerPhoneDraft: String = "",
    val showContactPicker: Boolean = false,
    val showSendDialog: Boolean = false,
    val showEditSheet: Boolean = false,
    val showOwnerPhoneSheet: Boolean = false,
    val divarContactEnabled: Boolean = false,
    val divarButtonState: String = "connect",
    val divarShowConnectedBadge: Boolean = false,
    val divarPhoneMasked: String = "",
    val divarCaptchaPostUrl: String = "",
    val divarCaptchaFallbackUrl: String = "",
    val divarDefaultPhone: String = "",
    val divarConnectStep: String = "idle",
    val divarConnectPhoneDraft: String = "",
    val divarOtpDraft: String = "",
    val divarPendingPhone: String = "",
    val divarOtpTtlSeconds: Int = 120,
    val divarOtpRemaining: Int = 0,
    val divarResendRemaining: Int = 0,
    val divarListingOutcome: String = "",
    val divarStatusFailed: Boolean = false,
    val divarReconnectPhone: String = "",
    val divarConnectionLimited: Boolean = false,
    val divarLastHealthCheck: String = "",
    val divarFetched: Boolean = false,
    val divarBusy: Boolean = false,
    val divarStatusLoading: Boolean = false,
    val divarError: String? = null,
    val showReminderSheet: Boolean = false,
    val editForm: ListingEditForm = ListingEditForm(),
    val sendNote: String = "",
    val sendPreviewOverride: String? = null,
    val sendPreviewPrevious: String? = null,
    val sendAiLoading: Boolean = false,
    val sendAiError: String? = null,
    val reminderTitle: String = "",
    val reminderNote: String = "",
    val reminderDueMillis: Long = System.currentTimeMillis() + 60 * 60 * 1000L,
    val reminderRecurrence: String = "",
    val pendingContactId: Long? = null,
    val error: String? = null,
    val successMessage: String? = null,
    val pendingWhatsAppShare: String? = null,
    val showShareSheet: Boolean = false,
    val showPublicShareSettingsSheet: Boolean = false,
    val shareNote: String = "",
    val shareIncludeLink: Boolean = false,
    val shareIncludePublicPage: Boolean = true,
    val shareIncludeAddress: Boolean = false,
    val shareIncludeAmenities: Boolean = true,
    val shareConsultantName: String = "",
    val shareConsultantPhone: String = "",
    val shareWelcomeMessage: String = "",
    val sharePublicIsActive: Boolean = true,
    val sharePublicShowDivarLink: Boolean = false,
    val sharePublicShowFullAddress: Boolean = false,
    val sharePublicShowInternalNotes: Boolean = false,
    val shareDefaultShareMessage: String = "",
    val saveWelcomeAsDefault: Boolean = false,
    val shareAi: PublicShareAiState = PublicShareAiState(),
    val shareSettingsBaseline: ListingPublicShareDto? = null,
    val shareSettingsLoading: Boolean = false,
    val shareSettingsError: String? = null,
    val shareShowDescription: Boolean = true,
    val saveDisplayAsDefault: Boolean = false,
    val shareApproximateLocation: Boolean = false,
    val shareApproximateLocationRadiusM: String = "500",
    val shareShowNearbyPois: Boolean = false,
    val showNotesSheet: Boolean = false,
    val noteDraft: String = "",
    val tagDraft: String = "",
    val isSavingMeta: Boolean = false,
    val isTogglingFavorite: Boolean = false,
    val isUnlinkingContact: Boolean = false,
    val aiSummary: String = "",
    val isSummarizing: Boolean = false,
    val aiIsFallback: Boolean = false,
    val aiModelLabel: String = "",
    val aiSummaryHighlights: List<String> = emptyList(),
    val aiNegotiationTip: String = "",
    val showDeleteDialog: Boolean = false,
    val isDeleting: Boolean = false,
    val showAdvertiserAnalysisSheet: Boolean = false,
    val isSubmittingAdvertiserFeedback: Boolean = false,
    val showPersonalFolderPicker: Boolean = false,
    val personalFolders: List<PropertyFolderDto> = emptyList(),
    val isLoadingPersonalFolders: Boolean = false,
    val personalFoldersError: String? = null,
    val selectedPersonalFolderId: Long? = null,
    val personalFolderChoiceExplicit: Boolean = false,
    val showCreatePersonalFolderForm: Boolean = false,
    val newPersonalFolderName: String = "",
    val isCreatingPersonalFolder: Boolean = false,
    val createPersonalFolderError: String? = null,
    val personalFolderSearchQuery: String = "",
    val personalTransferError: String? = null,
    val folderAssignFailed: Boolean = false,
    val pendingFolderAssignPropertyId: Long? = null,
    val pendingFolderAssignFolderId: Long? = null,
    val pendingFolderAssignFolderName: String = "",
    val pendingFolderAssignWasNewProperty: Boolean = false,
)

@HiltViewModel
class ListingDetailViewModel @Inject constructor(
    private val filingRepository: FilingRepository,
    private val crmRepository: CrmRepository,
    private val dealsRepository: DealsRepository,
    private val extrasRepository: WorkspaceExtrasRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val token: String = savedStateHandle.get<String>("token") ?: ""
    private val zone = ZoneId.systemDefault()
    private val isoFormatter = DateTimeFormatter.ISO_OFFSET_DATE_TIME
    private val _uiState = MutableStateFlow(ListingDetailUiState())
    val uiState: StateFlow<ListingDetailUiState> = _uiState.asStateFlow()
    private var personalFoldersLoadGeneration = 0
    private var divarStatusJob: Job? = null
    private var shareAiJob: Job? = null
    private var shareDefaultsJob: Job? = null
    private var shareAiRequestId = 0L
    private var divarTimer: Job? = null
    private var divarOtpDeadline = 0L
    private var divarResendDeadline = 0L
    private var fetchAfterConnect = false

    init {
        if (token.isNotBlank()) load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = it.listing == null, error = null) }
            when (val result = filingRepository.getListingDetail(token)) {
                is ApiResult.Success -> _uiState.update {
                    val publicShare = result.data.publicShare
                    it.copy(
                        listing = result.data,
                        ownerNameDraft = result.data.ownerName.orEmpty(),
                        ownerPhoneDraft = result.data.ownerPhone.orEmpty(),
                        shareConsultantName = publicShare?.consultantName.orEmpty(),
                        shareConsultantPhone = publicShare?.consultantPhone.orEmpty(),
                        shareWelcomeMessage = publicShare?.editableWelcomeMessage.orEmpty(),
                        sharePublicIsActive = publicShare?.isActive ?: true,
                        sharePublicShowDivarLink = publicShare?.showDivarLink ?: false,
                        sharePublicShowFullAddress = publicShare?.showFullAddress ?: false,
                        sharePublicShowInternalNotes = publicShare?.showInternalNotes ?: false,
                        shareDefaultShareMessage = publicShare?.defaultShareMessage.orEmpty(),
                        shareApproximateLocation = publicShare?.approximateLocation ?: false,
                        shareApproximateLocationRadiusM = (publicShare?.approximateLocationRadiusM ?: 500).toString(),
                        shareShowNearbyPois = publicShare?.showNearbyPois ?: false,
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

    fun onOwnerNameChange(name: String) = _uiState.update {
        it.copy(ownerNameDraft = name, divarError = null)
    }

    fun onOwnerPhoneChange(phone: String) = _uiState.update {
        it.copy(
            ownerPhoneDraft = PhoneNormalizer.normalize(phone),
            divarError = null,
        )
    }

    fun openOwnerPhoneSheet() {
        if (_uiState.value.showOwnerPhoneSheet) return
        val listing = _uiState.value.listing
        fetchAfterConnect = false
        _uiState.update {
            it.copy(showOwnerPhoneSheet = true, ownerNameDraft = listing?.ownerName.orEmpty(),
                ownerPhoneDraft = listing?.ownerPhone.orEmpty(), divarConnectStep = "idle",
                divarOtpDraft = "", divarPendingPhone = "", divarError = null,
                divarFetched = false, divarListingOutcome = "", divarStatusFailed = false,
                divarButtonState = "connect", divarShowConnectedBadge = false,
                divarPhoneMasked = "", divarCaptchaPostUrl = "", divarReconnectPhone = "",
                divarConnectionLimited = false, divarLastHealthCheck = "", divarContactEnabled = false,
                divarCaptchaFallbackUrl = "", divarOtpRemaining = 0, divarResendRemaining = 0)
        }
        startDivarTimer()
        refreshDivarContactStatus()
    }

    fun dismissOwnerPhoneSheet() {
        if (_uiState.value.isSavingPhone || _uiState.value.divarBusy) return
        divarStatusJob?.cancel()
        divarTimer?.cancel()
        fetchAfterConnect = false
        _uiState.update { it.copy(showOwnerPhoneSheet = false, divarConnectStep = "idle",
            divarStatusLoading = false, divarOtpDraft = "", divarPendingPhone = "", divarError = null) }
    }

    fun onDivarConnectPhoneChange(phone: String) = _uiState.update {
        it.copy(divarConnectPhoneDraft = PhoneNormalizer.normalize(phone), divarError = null)
    }

    fun onDivarOtpChange(otp: String) = _uiState.update {
        it.copy(divarOtpDraft = DivarContactPolicy.normalizeOtp(otp), divarError = null)
    }

    private fun startDivarTimer() {
        divarTimer?.cancel()
        divarTimer = viewModelScope.launch {
            do {
                val now = SystemClock.elapsedRealtime()
                val remaining = ((divarOtpDeadline - now + 999) / 1000).coerceAtLeast(0).toInt()
                val resend = ((divarResendDeadline - now + 999) / 1000).coerceAtLeast(0).toInt()
                _uiState.update { it.copy(divarOtpRemaining = remaining, divarResendRemaining = resend) }
                if (remaining == 0 && resend == 0) break
                delay(1000)
            } while (_uiState.value.showOwnerPhoneSheet)
        }
    }

    fun onDivarActionClick() {
        val state = _uiState.value
        if (state.divarBusy || state.divarStatusLoading || !state.divarContactEnabled || state.divarListingOutcome == "chat_only") return
        when (state.divarButtonState) {
            "connect", "reconnect" -> {
                fetchAfterConnect = state.ownerPhoneDraft.isBlank()
                _uiState.update {
                    it.copy(divarConnectStep = "phone",
                        divarConnectPhoneDraft = it.divarReconnectPhone.ifBlank { it.divarDefaultPhone.ifBlank { it.divarConnectPhoneDraft } },
                        divarOtpDraft = "", divarError = null)
                }
                startDivarTimer()
            }
            "fetch" -> fetchOwnerPhoneFromDivar()
            "review" -> reviewDivarAccount()
            "provider_blocked" -> refreshDivarContactStatus()
            else -> Unit
        }
    }

    fun markDivarCaptchaOpened() {
        _uiState.update { it.copy(divarError = null) }
    }

    fun onDivarOpenFailed() {
        _uiState.update { it.copy(divarError = "باز کردن صفحه رسمی دیوار ممکن نشد.") }
    }

    fun retryDivarAfterCaptcha() {
        if (_uiState.value.divarButtonState == "captcha") fetchOwnerPhoneFromDivar()
    }

    fun cancelDivarConnect() {
        if (_uiState.value.divarBusy) return
        fetchAfterConnect = false
        _uiState.update { it.copy(divarConnectStep = "idle", divarOtpDraft = "", divarPendingPhone = "", divarError = null) }
    }

    fun backToDivarPhoneStep() {
        if (_uiState.value.divarBusy) return
        _uiState.update { it.copy(divarConnectStep = "phone", divarOtpDraft = "", divarError = null) }
    }

    fun sendDivarOtp() {
        val state = _uiState.value
        if (state.divarBusy || state.divarStatusLoading || !state.divarContactEnabled || state.divarResendRemaining > 0) return
        val phone = PhoneNormalizer.normalize(state.divarConnectPhoneDraft)
        if (!PhoneNormalizer.isValidIranMobile(phone)) {
            _uiState.update { it.copy(divarError = "شماره موبایل دیوار معتبر نیست") }
            return
        }
        _uiState.update { it.copy(divarBusy = true, divarError = null) }
        viewModelScope.launch {
            when (val result = filingRepository.sendDivarContactOtp(phone)) {
                is ApiResult.Success -> {
                    val ttl = result.data.otpTtlSeconds.coerceIn(1, 600)
                    val now = SystemClock.elapsedRealtime()
                    divarOtpDeadline = now + ttl * 1000L
                    divarResendDeadline = now + 60_000L
                    _uiState.update { it.copy(divarBusy = false, divarConnectStep = "otp",
                        divarPendingPhone = result.data.phone.ifBlank { phone },
                        divarOtpTtlSeconds = ttl, divarOtpRemaining = ttl, divarResendRemaining = 60,
                        divarOtpDraft = "") }
                    startDivarTimer()
                }
                is ApiResult.Error -> {
                    if (result.code.equals("rate_limited", true)) {
                        divarResendDeadline = SystemClock.elapsedRealtime() + 60_000L
                        startDivarTimer()
                    }
                    _uiState.update { it.copy(divarBusy = false, divarError = result.message) }
                }
            }
        }
    }

    fun resendDivarOtp() {
        if (_uiState.value.divarBusy || _uiState.value.divarResendRemaining > 0) return
        _uiState.update { it.copy(divarConnectPhoneDraft = it.divarPendingPhone.ifBlank { it.divarConnectPhoneDraft }) }
        sendDivarOtp()
    }

    fun verifyDivarOtp() {
        val state = _uiState.value
        if (state.divarBusy || state.divarConnectStep != "otp") return
        if (SystemClock.elapsedRealtime() >= divarOtpDeadline) {
            _uiState.update { it.copy(divarError = "کد منقضی شده است؛ کد جدید بگیرید.", divarOtpRemaining = 0) }
            return
        }
        val phone = state.divarPendingPhone
        val otp = DivarContactPolicy.normalizeOtp(state.divarOtpDraft)
        if (otp.length < 4 || !PhoneNormalizer.isValidIranMobile(phone)) {
            _uiState.update { it.copy(divarError = "کد تأیید معتبر را وارد کنید") }
            return
        }
        _uiState.update { it.copy(divarBusy = true, divarError = null) }
        viewModelScope.launch {
            when (val result = filingRepository.verifyDivarContactOtp(phone, otp)) {
                is ApiResult.Success -> {
                    applyDivarSession(result.data.status)
                    divarOtpDeadline = 0L
                    _uiState.update { it.copy(divarBusy = false, divarConnectStep = "idle",
                        divarOtpDraft = "", divarPendingPhone = "", divarOtpRemaining = 0) }
                    val current = _uiState.value
                    val auto = DivarContactPolicy.mayFetchAfterLogin(fetchAfterConnect, current.divarButtonState,
                        current.ownerPhoneDraft, current.divarListingOutcome)
                    fetchAfterConnect = false
                    if (auto) fetchOwnerPhoneFromDivar()
                }
                is ApiResult.Error -> {
                    val expired = DivarContactPolicy.isExpiredOtp(result.code)
                    if (expired) divarOtpDeadline = 0L
                    _uiState.update { it.copy(divarBusy = false, divarError = result.message,
                        divarOtpRemaining = if (expired) 0 else it.divarOtpRemaining,
                        divarOtpDraft = if (expired) "" else it.divarOtpDraft) }
                }
            }
        }
    }

    fun disconnectDivarContact() {
        if (_uiState.value.divarBusy || _uiState.value.divarStatusLoading) return
        fetchAfterConnect = false
        _uiState.update { it.copy(divarBusy = true, divarError = null) }
        viewModelScope.launch {
            when (val result = filingRepository.disconnectDivarContact()) {
                is ApiResult.Success -> {
                    applyDivarSession(result.data.status)
                    _uiState.update { it.copy(divarBusy = false, divarConnectStep = "idle",
                        divarOtpDraft = "", divarPendingPhone = "", divarFetched = false) }
                }
                is ApiResult.Error -> _uiState.update { it.copy(divarBusy = false, divarError = result.message) }
            }
        }
    }

    fun refreshDivarContactStatus() {
        if (_uiState.value.divarBusy || !_uiState.value.showOwnerPhoneSheet) return
        divarStatusJob?.cancel()
        _uiState.update { it.copy(divarStatusLoading = true, divarStatusFailed = false, divarError = null) }
        divarStatusJob = viewModelScope.launch {
            when (val result = filingRepository.getDivarContactStatus(token)) {
                is ApiResult.Success -> {
                    val data = result.data
                    applyDivarSession(data.status, captchaFallback = data.captchaFallbackUrl)
                    _uiState.update { it.copy(divarContactEnabled = data.enabled, divarDefaultPhone = data.defaultPhone,
                        divarListingOutcome = data.listingOutcome, divarStatusLoading = false, divarStatusFailed = false) }
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(divarStatusLoading = false, divarStatusFailed = true, divarError = result.message)
                }
            }
        }
    }

    private fun reviewDivarAccount() {
        if (_uiState.value.divarBusy || _uiState.value.divarStatusLoading) return
        _uiState.update { it.copy(divarBusy = true, divarError = null) }
        viewModelScope.launch {
            when (val result = filingRepository.reviewDivarAccount()) {
                is ApiResult.Success -> {
                    applyDivarSession(result.data.status)
                    _uiState.update { it.copy(divarBusy = false,
                        divarError = when (result.data.probe.outcome) {
                            "active" -> null
                            "provider_hold" -> "بررسی زنده انجام نشد؛ رفع محدودیت تماس هنوز تأیید نشده است."
                            "session_expired", "no_session" -> "برای ادامه دوباره به دیوار متصل شوید."
                            else -> "اعتبار نشست هنوز به‌طور قطعی تأیید نشده است."
                        }) }
                }
                is ApiResult.Error -> _uiState.update { it.copy(divarBusy = false, divarError = result.message) }
            }
        }
    }

    private fun fetchOwnerPhoneFromDivar() {
        val state = _uiState.value
        if (state.divarBusy || state.divarStatusLoading || !state.divarContactEnabled || state.divarListingOutcome == "chat_only") return
        val previous = state.divarButtonState
        if (previous !in setOf("fetch", "captcha")) return
        _uiState.update { it.copy(divarBusy = true, divarError = null, divarFetched = false) }
        viewModelScope.launch {
            when (val result = filingRepository.fetchDivarContactPhone(token)) {
                is ApiResult.Success -> {
                    val data = result.data
                    data.status?.let { applyDivarSession(it, captchaUrl = data.postUrl) }
                    val code = data.code.orEmpty().lowercase()
                    val phone = DivarContactPolicy.validPhone(data.phone)
                    if (!data.ok || phone == null) {
                        _uiState.update {
                            val next = DivarContactPolicy.failureState(code, data.status?.buttonState ?: previous)
                            it.copy(divarBusy = false, divarButtonState = next,
                                divarListingOutcome = if (code == "chat_only" || data.listingOutcome == "chat_only") "chat_only" else it.divarListingOutcome,
                                divarShowConnectedBadge = if (next in setOf("reconnect", "review")) false else it.divarShowConnectedBadge,
                                divarCaptchaPostUrl = if (next == "captcha") DivarContactPolicy.officialUrl(data.postUrl) ?: it.divarCaptchaPostUrl else "",
                                divarError = when (code) {
                                    "chat_only" -> null
                                    "captcha_required" -> "تأیید امنیتی را در صفحه رسمی دیوار کامل کنید."
                                    else -> data.error ?: "شماره تماس معتبر در دسترس نیست."
                                })
                        }
                    } else {
                        _uiState.update { it.copy(divarBusy = false, divarButtonState = data.status?.let { st -> DivarContactPolicy.state(st.buttonState) } ?: "fetch",
                            ownerPhoneDraft = phone, ownerNameDraft = it.ownerNameDraft.ifBlank { data.ownerNameHint.orEmpty() },
                            divarError = null, divarFetched = true, divarListingOutcome = "") }
                    }
                }
                is ApiResult.Error -> _uiState.update {
                    val next = DivarContactPolicy.failureState(result.code, previous)
                    it.copy(divarBusy = false, divarButtonState = next,
                        divarShowConnectedBadge = if (next in setOf("reconnect", "review")) false else it.divarShowConnectedBadge,
                        divarError = result.message)
                }
            }
        }
    }

    private fun applyDivarSession(status: DivarSessionStatusDto, captchaUrl: String? = null, captchaFallback: String? = null) {
        val next = DivarContactPolicy.state(status.buttonState)
        _uiState.update {
            it.copy(divarButtonState = next, divarShowConnectedBadge = status.showConnectedBadge,
                divarPhoneMasked = status.divarPhoneMasked.orEmpty(), divarReconnectPhone = status.reconnectPhone.orEmpty(),
                divarConnectionLimited = status.connectionLimited,
                divarLastHealthCheck = status.lastHealthCheckAt.orEmpty(),
                divarCaptchaPostUrl = if (next == "captcha") DivarContactPolicy.officialUrl(captchaUrl)
                    ?: DivarContactPolicy.officialUrl(status.captchaPostUrl).orEmpty() else "",
                divarCaptchaFallbackUrl = DivarContactPolicy.officialUrl(captchaFallback) ?: it.divarCaptchaFallbackUrl)
        }
    }

    fun openReminderSheet() {
        val listing = _uiState.value.listing ?: return
        val defaultTitle = buildString {
            append("پیگیری آگهی")
            listing.title?.takeIf { it.isNotBlank() }?.let { append(" $it") }
        }
        val defaultNote = buildString {
            listing.city?.takeIf { it.isNotBlank() }?.let { append(it) }
            listing.district?.takeIf { it.isNotBlank() }?.let {
                if (isNotBlank()) append("، ")
                append(it)
            }
            listing.shareLink?.takeIf { it.isNotBlank() }?.let {
                if (isNotBlank()) append("\n")
                append(it)
            }
        }
        _uiState.update {
            it.copy(
                showReminderSheet = true,
                reminderTitle = defaultTitle,
                reminderNote = defaultNote,
                reminderDueMillis = System.currentTimeMillis() + 60 * 60 * 1000L,
                reminderRecurrence = "",
            )
        }
    }

    fun dismissReminderSheet() = _uiState.update { it.copy(showReminderSheet = false) }
    fun onReminderTitleChange(value: String) = _uiState.update { it.copy(reminderTitle = value) }
    fun onReminderNoteChange(value: String) = _uiState.update { it.copy(reminderNote = value) }
    fun onReminderDueChange(value: Long) = _uiState.update { it.copy(reminderDueMillis = value) }
    fun onReminderRecurrenceChange(value: String) = _uiState.update { it.copy(reminderRecurrence = value) }

    fun createStandaloneReminder() {
        val state = _uiState.value
        val title = state.reminderTitle.trim()
        if (title.isBlank()) {
            _uiState.update { it.copy(error = "عنوان یادآور را وارد کنید") }
            return
        }
        val dueAt = Instant.ofEpochMilli(state.reminderDueMillis).atZone(zone).format(isoFormatter)
        viewModelScope.launch {
            _uiState.update { it.copy(isSavingReminder = true) }
            when (
                val result = crmRepository.createStandaloneReminder(
                    ReminderCreateRequest(
                        title = title,
                        dueAt = dueAt,
                        note = state.reminderNote.trim(),
                        recurrence = state.reminderRecurrence,
                        token = token,
                    ),
                )
            ) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(
                        isSavingReminder = false,
                        showReminderSheet = false,
                        successMessage = "یادآور ثبت شد",
                    )
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isSavingReminder = false, error = result.message)
                }
            }
        }
    }

    fun saveOwnerPhone() {
        if (_uiState.value.isSavingPhone || _uiState.value.divarBusy) return
        val name = _uiState.value.ownerNameDraft.trim()
        val phone = PhoneNormalizer.normalize(_uiState.value.ownerPhoneDraft)
        if (name.isBlank() && phone.isBlank()) {
            _uiState.update {
                it.copy(divarError = "نام یا شماره مالک را وارد کنید")
            }
            return
        }
        if (phone.isNotBlank() && !PhoneNormalizer.isValidIranContactPhone(phone)) {
            _uiState.update {
                it.copy(divarError = "شماره تماس مالک معتبر نیست")
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSavingPhone = true, divarError = null, error = null) }
            when (val result = filingRepository.updateListing(token, ListingUpdateRequest(ownerName = name, ownerPhone = phone))) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(
                        listing = result.data,
                        ownerNameDraft = result.data.ownerName.orEmpty(),
                        ownerPhoneDraft = result.data.ownerPhone.orEmpty(),
                        isSavingPhone = false,
                        showOwnerPhoneSheet = false,
                        divarError = null,
                        successMessage = "اطلاعات مالک ذخیره شد",
                    )
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isSavingPhone = false, divarError = result.message)
                }
            }
        }
    }

    fun openEditSheet() {
        val listing = _uiState.value.listing ?: return
        _uiState.update {
            it.copy(
                showEditSheet = true,
                editForm = ListingEditForm(
                    title = listing.title.orEmpty(),
                    price = listing.price?.toString().orEmpty(),
                    deposit = listing.deposit?.toString().orEmpty(),
                    rent = listing.rent?.toString().orEmpty(),
                    area = listing.area?.toString().orEmpty(),
                    rooms = listing.rooms?.toString().orEmpty(),
                    floor = listing.floor.orEmpty(),
                    totalFloors = listing.totalFloors.orEmpty(),
                    buildYear = listing.yearBuilt.orEmpty(),
                    neighborhood = listing.neighborhood.orEmpty(),
                    city = listing.city.orEmpty(),
                    region = listing.region?.takeIf { it.isNotBlank() } ?: listing.district.orEmpty(),
                    street = listing.street.orEmpty(),
                    address = listing.address.orEmpty(),
                    latitude = listing.latitude?.toString().orEmpty(),
                    longitude = listing.longitude?.toString().orEmpty(),
                    description = listing.description.orEmpty(),
                    ownerName = listing.ownerName.orEmpty(),
                    ownerPhone = listing.ownerPhone.orEmpty(),
                    tenantName = listing.tenantName.orEmpty(),
                    tenantPhone = listing.tenantPhone.orEmpty(),
                    vacancyDate = listing.vacancyDate.orEmpty(),
                    businessType = listing.businessType?.takeIf { it.isNotBlank() } ?: "شخصی",
                    link = listing.link?.takeIf { it.isNotBlank() } ?: listing.shareLink.orEmpty(),
                    isExpired = listing.isExpired,
                    isVacant = listing.isVacant,
                    elevator = listing.hasElevator,
                    parking = listing.hasParking,
                    storage = listing.hasStorage,
                    balcony = listing.hasBalcony,
                    lobby = listing.hasLobby,
                    pool = listing.hasPool,
                    roofGarden = listing.hasRoofGarden,
                    jacuzzi = listing.hasJacuzzi,
                    gym = listing.hasGym,
                    images = listing.images.filter { it.isNotBlank() },
                    features = listing.featureFields
                        .filter { it.key != "تاریخ تخلیه" }
                        .associate { field ->
                            field.key to field.value
                        },
                ),
            )
        }
    }

    fun dismissEditSheet() = _uiState.update { it.copy(showEditSheet = false) }

    fun onEditFormChange(transform: (ListingEditForm) -> ListingEditForm) {
        _uiState.update { it.copy(editForm = transform(it.editForm)) }
    }

    fun saveEdit() {
        val form = _uiState.value.editForm
        viewModelScope.launch {
            _uiState.update { it.copy(isSavingEdit = true) }
            val request = ListingUpdateRequest(
                title = form.title.trim(),
                price = FormatUtils.parseLocalizedLong(form.price),
                deposit = FormatUtils.parseLocalizedLong(form.deposit),
                rent = FormatUtils.parseLocalizedLong(form.rent),
                area = FormatUtils.parseLocalizedDecimal(form.area),
                rooms = form.rooms.trim(),
                floor = form.floor.trim(),
                totalFloors = form.totalFloors.trim(),
                buildYear = form.buildYear.trim(),
                neighborhood = form.neighborhood.trim(),
                city = form.city.trim(),
                district = form.region.trim(),
                street = form.street.trim(),
                address = form.address.trim(),
                latitude = FormatUtils.parseLocalizedDecimal(form.latitude),
                longitude = FormatUtils.parseLocalizedDecimal(form.longitude),
                businessType = form.businessType.trim().ifBlank { "شخصی" },
                description = form.description.trim(),
                link = form.link.trim(),
                isExpired = form.isExpired,
                isVacant = form.isVacant,
                ownerName = form.ownerName.trim(),
                ownerPhone = form.ownerPhone.trim(),
                tenantName = form.tenantName.trim(),
                tenantPhone = form.tenantPhone.trim(),
                vacancyDate = form.vacancyDate.trim(),
                elevator = form.elevator.toTriPayload(),
                parking = form.parking.toTriPayload(),
                storage = form.storage.toTriPayload(),
                balcony = form.balcony.toTriPayload(),
                lobby = form.lobby.toTriPayload(),
                pool = form.pool.toTriPayload(),
                roofGarden = form.roofGarden.toTriPayload(),
                jacuzzi = form.jacuzzi.toTriPayload(),
                gym = form.gym.toTriPayload(),
                images = form.images.map { it.trim() }.filter { it.isNotBlank() },
                features = form.features.filterKeys { it != "تاریخ تخلیه" },
            )
            when (val result = filingRepository.updateListing(token, request)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(
                        listing = result.data,
                        ownerNameDraft = result.data.ownerName.orEmpty(),
                        ownerPhoneDraft = result.data.ownerPhone.orEmpty(),
                        isSavingEdit = false,
                        showEditSheet = false,
                        successMessage = "آگهی به‌روزرسانی شد",
                    )
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isSavingEdit = false, error = result.message)
                }
            }
        }
    }

    fun toggleContactPicker(show: Boolean) {
        _uiState.update { it.copy(showContactPicker = show, pendingContactId = null) }
    }

    fun onContactSelectedForSend(contactId: Long) {
        _uiState.update {
            it.copy(
                showContactPicker = false,
                showSendDialog = true,
                sendPreviewOverride = null,
                sendPreviewPrevious = null,
                sendAiError = null,
                pendingContactId = contactId,
                sendNote = "",
            )
        }
    }

    fun onSendNoteChange(note: String) = _uiState.update { it.copy(sendNote = note, sendPreviewOverride = null) }

    fun onSendPreviewChange(text: String) = _uiState.update { it.copy(sendPreviewOverride = text) }

    fun undoSendAi() = _uiState.update {
        it.copy(sendPreviewOverride = it.sendPreviewPrevious, sendPreviewPrevious = null, sendAiError = null)
    }

    fun generateSendPreview(currentText: String) {
        val before = _uiState.value
        if (!before.showSendDialog || before.sendAiLoading || before.isLinking || currentText.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(sendAiLoading = true, sendAiError = null) }
            val result = extrasRepository.aiShareCopy(
                AiShareCopyRequest(AiShareCopyMode.MESSAGE, currentText.take(1500))
            )
            _uiState.update { current ->
                if (!current.showSendDialog) current.copy(sendAiLoading = false)
                else when (result) {
                    is ApiResult.Success -> {
                        val generated = result.data.text.trim()
                        if (generated.isBlank() || (current.sendPreviewOverride ?: currentText) != currentText) {
                            current.copy(sendAiLoading = false, sendAiError = "متن تغییر کرده است؛ دوباره تلاش کنید.")
                        } else current.copy(sendAiLoading = false, sendPreviewPrevious = currentText,
                            sendPreviewOverride = generated, sendAiError = null)
                    }
                    is ApiResult.Error -> current.copy(sendAiLoading = false, sendAiError = result.message)
                }
            }
        }
    }

    fun toggleShareSheet(show: Boolean) = _uiState.update { it.copy(showShareSheet = show) }
    private fun ListingDetailUiState.withShareSettings(share: ListingPublicShareDto?) = copy(
        shareSettingsBaseline = share,
        shareConsultantName = share?.consultantName.orEmpty(),
        shareConsultantPhone = share?.consultantPhone.orEmpty(),
        shareWelcomeMessage = share?.editableWelcomeMessage.orEmpty(),
        shareDefaultShareMessage = share?.defaultShareMessage.orEmpty(),
        saveWelcomeAsDefault = false,
        saveDisplayAsDefault = false,
        shareAi = PublicShareAiState(),
        sharePublicIsActive = share?.isActive ?: true,
        sharePublicShowDivarLink = share?.showDivarLink ?: false,
        shareShowDescription = share?.showDescription ?: true,
        sharePublicShowFullAddress = share?.showFullAddress ?: false,
        sharePublicShowInternalNotes = share?.showInternalNotes ?: false,
        shareApproximateLocation = share?.approximateLocation ?: false,
        shareApproximateLocationRadiusM = (share?.approximateLocationRadiusM ?: 500).toString(),
        shareShowNearbyPois = share?.showNearbyPois ?: false,
    )

    fun togglePublicShareSettingsSheet(show: Boolean) {
        val requestId = ++shareAiRequestId
        shareAiJob?.cancel()
        shareAiJob = null
        shareDefaultsJob?.cancel()
        shareDefaultsJob = null
        if (!show) {
            _uiState.update { it.copy(
                showPublicShareSettingsSheet = false,
                shareAi = PublicShareAiState(),
                shareSettingsLoading = false,
                shareSettingsError = null,
            ) }
            return
        }
        val existing = _uiState.value.listing?.publicShare
        _uiState.update { it.withShareSettings(existing).copy(
            showPublicShareSettingsSheet = true,
            shareSettingsLoading = existing == null,
            shareSettingsError = null,
        ) }
        if (existing != null) return
        // Fetch the account preset before showing editable fields, without creating a public link.
        shareDefaultsJob = viewModelScope.launch {
            val result = extrasRepository.getPublicShareDefaults()
            if (requestId != shareAiRequestId) return@launch
            _uiState.update { state ->
                if (!state.showPublicShareSettingsSheet) return@update state
                when (result) {
                    is ApiResult.Success -> state.withShareSettings(result.data).copy(shareSettingsLoading = false)
                    is ApiResult.Error -> state.copy(shareSettingsLoading = false, shareSettingsError = result.message)
                }
            }
        }
    }

    fun retryPublicShareDefaults() = togglePublicShareSettingsSheet(true)
    fun onShareShowDescriptionChange(value: Boolean) = _uiState.update { it.copy(shareShowDescription = value) }
    fun onSaveDisplayAsDefaultChange(value: Boolean) = _uiState.update { it.copy(saveDisplayAsDefault = value) }

    fun onShareNoteChange(note: String) = _uiState.update { it.copy(shareNote = note) }
    fun onShareIncludeLinkChange(value: Boolean) = _uiState.update { it.copy(shareIncludeLink = value) }
    fun onShareIncludePublicPageChange(value: Boolean) = _uiState.update { it.copy(shareIncludePublicPage = value) }
    fun onShareIncludeAmenitiesChange(value: Boolean) = _uiState.update { it.copy(shareIncludeAmenities = value) }
    fun onShareConsultantNameChange(value: String) = _uiState.update { it.copy(shareConsultantName = value) }
    fun onShareConsultantPhoneChange(value: String) = _uiState.update { it.copy(shareConsultantPhone = value) }
    fun onShareWelcomeMessageChange(value: String) = _uiState.update { it.copy(shareWelcomeMessage = value) }

    fun generatePublicShareCopy(mode: AiShareCopyMode) {
        val state = _uiState.value
        if (!state.showPublicShareSettingsSheet || state.isSavingEdit || state.shareAi.pendingMode != null ||
            state.shareSettingsLoading || state.shareSettingsError != null) return
        val original = if (mode == AiShareCopyMode.WELCOME) state.shareWelcomeMessage else state.shareDefaultShareMessage
        val requestId = ++shareAiRequestId
        _uiState.update { it.copy(shareAi = PublicShareAiState(pendingMode = mode)) }
        shareAiJob = viewModelScope.launch {
            val result = extrasRepository.aiShareCopy(AiShareCopyRequest(mode, original.take(1500)))
            if (requestId != shareAiRequestId) return@launch
            _uiState.update { current ->
                if (!current.showPublicShareSettingsSheet) return@update current
                when (result) {
                    is ApiResult.Success -> {
                        val currentText = if (mode == AiShareCopyMode.WELCOME) current.shareWelcomeMessage else current.shareDefaultShareMessage
                        val generated = PublicShareAiDraft.replacement(mode, original, currentText, result.data)
                        when {
                            generated == null -> current.copy(shareAi = PublicShareAiState(
                                errorMode = mode,
                                error = if (original != currentText) "متن در حین تولید تغییر کرده است. دوباره تلاش کنید." else "متن تولیدشده معتبر نیست. دوباره تلاش کنید.",
                            ))
                            mode == AiShareCopyMode.WELCOME -> current.copy(shareWelcomeMessage = generated, shareAi = PublicShareAiState())
                            else -> current.copy(shareDefaultShareMessage = generated, shareAi = PublicShareAiState())
                        }
                    }
                    is ApiResult.Error -> current.copy(shareAi = PublicShareAiState(errorMode = mode, error = result.message))
                }
            }
        }
    }
    fun onSharePublicIsActiveChange(value: Boolean) = _uiState.update { it.copy(sharePublicIsActive = value) }
    fun onSharePublicShowDivarLinkChange(value: Boolean) = _uiState.update { it.copy(sharePublicShowDivarLink = value) }
    fun onSharePublicShowFullAddressChange(value: Boolean) = _uiState.update { it.copy(sharePublicShowFullAddress = value) }
    fun onSharePublicShowInternalNotesChange(value: Boolean) = _uiState.update { it.copy(sharePublicShowInternalNotes = value) }
    fun onShareDefaultShareMessageChange(value: String) = _uiState.update { it.copy(shareDefaultShareMessage = value) }
    fun onSaveWelcomeAsDefaultChange(value: Boolean) = _uiState.update { it.copy(saveWelcomeAsDefault = value) }
    fun onShareApproximateLocationChange(value: Boolean) = _uiState.update { it.copy(shareApproximateLocation = value) }
    fun onShareApproximateLocationRadiusChange(value: String) = _uiState.update { it.copy(shareApproximateLocationRadiusM = value) }
    fun onShareShowNearbyPoisChange(value: Boolean) = _uiState.update { it.copy(shareShowNearbyPois = value) }

    fun listingShareOptions(): DossierShareOptions {
        val state = _uiState.value
        val publicUrl = state.listing?.publicShare?.shareUrl.orEmpty()
        return DossierShareOptions(
            customNote = state.shareNote,
            includeDivarLink = state.shareIncludeLink,
            includePublicPageLink = state.shareIncludePublicPage && publicUrl.isNotBlank(),
            publicPageUrl = publicUrl,
            includeAmenities = state.shareIncludeAmenities,
        )
    }

    fun dismissSendDialog() {
        _uiState.update { it.copy(showSendDialog = false, pendingContactId = null, sendNote = "", sendPreviewOverride = null, sendPreviewPrevious = null) }
    }

    fun savePublicShareSettings() {
        val draft = _uiState.value
        if (draft.isSavingEdit || draft.shareAi.pendingMode != null || draft.shareSettingsLoading || draft.shareSettingsError != null) return
        val saved = draft.shareSettingsBaseline ?: return
        val changedTemplate = PublicShareMessageTemplate.changedDefault(draft.shareDefaultShareMessage, saved.defaultShareMessage)
        val editedWelcome = draft.shareWelcomeMessage.trim()
        val changedWelcome = when {
            editedWelcome != saved.editableWelcomeMessage.trim() -> editedWelcome
            draft.saveWelcomeAsDefault -> saved.welcomeMessage
            else -> null
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSavingEdit = true, error = null) }
            when (
                val result = filingRepository.updateListingPublicShare(
                    token,
                    ListingPublicShareUpdateRequest(
                        consultantName = draft.shareConsultantName.trim().takeIf { it != saved.consultantName.trim() },
                        consultantPhone = draft.shareConsultantPhone.trim().takeIf { it != saved.consultantPhone.trim() },
                        welcomeMessage = changedWelcome,
                        saveAsDefaultWelcome = true.takeIf { draft.saveWelcomeAsDefault },
                        showDivarLink = draft.sharePublicShowDivarLink.takeIf { it != saved.showDivarLink },
                        showDescription = draft.shareShowDescription.takeIf { it != saved.showDescription },
                        saveDisplayAsDefault = true.takeIf { draft.saveDisplayAsDefault },
                        isActive = draft.sharePublicIsActive.takeIf { it != saved.isActive },
                        defaultShareMessage = changedTemplate,
                        saveAsDefaultShareMessage = true.takeIf { changedTemplate != null },
                        approximateLocation = draft.shareApproximateLocation.takeIf { it != saved.approximateLocation },
                        approximateLocationRadiusM = draft.shareApproximateLocationRadiusM.trim().toIntOrNull()
                            ?.takeIf { it != saved.approximateLocationRadiusM },
                    ),
                )
            ) {
                is ApiResult.Success -> _uiState.update { state ->
                    state.copy(
                        isSavingEdit = false,
                        showPublicShareSettingsSheet = false,
                        shareDefaultShareMessage = result.data.defaultShareMessage,
                        shareWelcomeMessage = result.data.editableWelcomeMessage,
                        shareSettingsBaseline = result.data,
                        saveDisplayAsDefault = false,
                        saveWelcomeAsDefault = false,
                        listing = state.listing?.copy(publicShare = result.data),
                        successMessage = "تنظیمات صفحه عمومی ذخیره شد",
                    )
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isSavingEdit = false, error = result.message)
                }
            }
        }
    }

    fun sendToContact(shareViaWhatsApp: Boolean = false) {
        val listing = _uiState.value.listing ?: return
        val contactId = _uiState.value.pendingContactId ?: return
        val note = _uiState.value.sendNote.trim()
        if (_uiState.value.sendAiLoading) return
        val shareMessage = _uiState.value.sendPreviewOverride ?: DossierShareFormatter.fromDetail(
            listing,
            DossierShareOptions(
                customNote = note,
                includePublicPageLink = true,
                publicPageUrl = listing.publicShare?.shareUrl.orEmpty(),
            ),
        )
        viewModelScope.launch {
            _uiState.update { it.copy(isLinking = true) }
            when (val result = crmRepository.sendListing(
                contactId,
                SendListingRequest(
                    token = listing.token,
                    title = listing.title.orEmpty(),
                    price = listing.price?.toString().orEmpty(),
                    area = listing.area?.toString().orEmpty(),
                    link = listing.shareLink.orEmpty(),
                    note = note,
                    shareMessage = shareMessage,
                ),
            )) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLinking = false,
                            showSendDialog = false,
                            pendingContactId = null,
                            sendNote = "",
                            successMessage = "فایل به مخاطب ارسال شد",
                            pendingWhatsAppShare = if (shareViaWhatsApp) shareMessage else null,
                        )
                    }
                    load()
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLinking = false, error = result.message)
                }
            }
        }
    }

    fun clearPendingWhatsAppShare() = _uiState.update { it.copy(pendingWhatsAppShare = null) }

    fun clearPendingCreatedProperty() = _uiState.update { it.copy(pendingCreatedPropertyId = null) }

    fun clearMessage() = _uiState.update { it.copy(successMessage = null, error = null) }

    fun showMessage(message: String) = _uiState.update { it.copy(successMessage = message) }

    fun toggleFavorite() {
        val listing = _uiState.value.listing ?: return
        if (_uiState.value.isTogglingFavorite) return
        val current = listing.meta?.isFavorite == true
        _uiState.update {
            it.copy(
                isTogglingFavorite = true,
                listing = listing.copy(
                    meta = (listing.meta ?: ListingMetaDto()).copy(isFavorite = !current),
                ),
            )
        }
        viewModelScope.launch {
            when (val result = filingRepository.toggleListingFavorite(token)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(
                        listing = result.data,
                        isTogglingFavorite = false,
                        successMessage = if (result.data.meta?.isFavorite == true) "به علاقه‌مندی‌ها اضافه شد" else "از علاقه‌مندی‌ها حذف شد",
                    )
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(
                        listing = listing,
                        isTogglingFavorite = false,
                        error = result.message,
                    )
                }
            }
        }
    }

    fun openNotesSheet() {
        val meta = _uiState.value.listing?.meta
        _uiState.update {
            it.copy(
                showNotesSheet = true,
                noteDraft = meta?.note.orEmpty(),
                tagDraft = meta?.tag.orEmpty(),
            )
        }
    }

    fun dismissNotesSheet() = _uiState.update { it.copy(showNotesSheet = false) }
    fun onNoteDraftChange(value: String) = _uiState.update { it.copy(noteDraft = value) }
    fun onTagDraftChange(value: String) = _uiState.update { it.copy(tagDraft = value) }

    fun saveNotes() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSavingMeta = true, error = null) }
            when (
                val result = filingRepository.updateListingMeta(
                    token,
                    ListingMetaUpdateRequest(
                        note = _uiState.value.noteDraft,
                        tag = _uiState.value.tagDraft,
                    ),
                )
            ) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(
                        listing = result.data,
                        isSavingMeta = false,
                        showNotesSheet = false,
                        successMessage = "یادداشت ذخیره شد",
                    )
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isSavingMeta = false, error = result.message)
                }
            }
        }
    }

    fun unlinkContact(linkId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isUnlinkingContact = true, error = null) }
            when (val result = filingRepository.unlinkListingContact(token, linkId)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(
                        listing = result.data,
                        isUnlinkingContact = false,
                        successMessage = "پیوند مخاطب حذف شد",
                    )
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isUnlinkingContact = false, error = result.message)
                }
            }
        }
    }

    fun summarizeListing() {
        if (_uiState.value.isSummarizing) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSummarizing = true, error = null) }
            when (val result = extrasRepository.aiSummarizeListing(AiSummarizeListingRequest(listingToken = token))) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(
                        isSummarizing = false,
                        aiSummary = result.data.text,
                        aiIsFallback = result.data.isFallback,
                        aiModelLabel = result.data.modelLabel.orEmpty(),
                        aiSummaryHighlights = result.data.summaryDetail?.highlights.orEmpty(),
                        aiNegotiationTip = result.data.summaryDetail?.negotiationTip.orEmpty(),
                    )
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isSummarizing = false, error = result.message)
                }
            }
        }
    }

    fun saveAsPersonalProperty() {
        openPersonalFolderPicker()
    }

    fun openPersonalFolderPicker() {
        _uiState.update {
            it.copy(
                showPersonalFolderPicker = true,
                selectedPersonalFolderId = null,
                personalFolderChoiceExplicit = false,
                showCreatePersonalFolderForm = false,
                newPersonalFolderName = "",
                createPersonalFolderError = null,
                personalTransferError = null,
                folderAssignFailed = false,
                pendingFolderAssignPropertyId = null,
                pendingFolderAssignFolderId = null,
                pendingFolderAssignFolderName = "",
                pendingFolderAssignWasNewProperty = false,
                personalFolderSearchQuery = "",
            )
        }
        loadPersonalFolders()
    }

    fun dismissPersonalFolderPicker() {
        if (_uiState.value.isSavingProperty) return
        personalFoldersLoadGeneration += 1
        _uiState.update {
            it.copy(
                showPersonalFolderPicker = false,
                selectedPersonalFolderId = null,
                personalFolderChoiceExplicit = false,
                showCreatePersonalFolderForm = false,
                newPersonalFolderName = "",
                createPersonalFolderError = null,
                personalTransferError = null,
                folderAssignFailed = false,
                pendingFolderAssignPropertyId = null,
                pendingFolderAssignFolderId = null,
                pendingFolderAssignFolderName = "",
                pendingFolderAssignWasNewProperty = false,
                personalFolderSearchQuery = "",
            )
        }
    }

    fun loadPersonalFolders() {
        val generation = ++personalFoldersLoadGeneration
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoadingPersonalFolders = true, personalFoldersError = null)
            }
            when (val result = extrasRepository.getPropertyFolders()) {
                is ApiResult.Success -> {
                    if (generation != personalFoldersLoadGeneration) return@launch
                    _uiState.update {
                        it.copy(
                            isLoadingPersonalFolders = false,
                            personalFolders = result.data,
                        )
                    }
                }
                is ApiResult.Error -> {
                    if (generation != personalFoldersLoadGeneration) return@launch
                    _uiState.update {
                        it.copy(
                            isLoadingPersonalFolders = false,
                            personalFoldersError = result.message,
                        )
                    }
                }
            }
        }
    }

    fun onPersonalFolderSearchChange(query: String) {
        _uiState.update { it.copy(personalFolderSearchQuery = query) }
    }

    fun selectPersonalFolder(folderId: Long) {
        if (_uiState.value.pendingFolderAssignPropertyId != null) return
        _uiState.update {
            it.copy(
                selectedPersonalFolderId = folderId,
                personalFolderChoiceExplicit = true,
                personalTransferError = null,
            )
        }
    }

    fun selectWithoutFolder() {
        if (_uiState.value.pendingFolderAssignPropertyId != null) return
        _uiState.update {
            it.copy(
                selectedPersonalFolderId = null,
                personalFolderChoiceExplicit = true,
                personalTransferError = null,
            )
        }
    }

    fun openCreatePersonalFolderForm() {
        if (_uiState.value.pendingFolderAssignPropertyId != null) return
        _uiState.update {
            it.copy(
                showCreatePersonalFolderForm = true,
                createPersonalFolderError = null,
            )
        }
    }

    fun dismissCreatePersonalFolderForm() {
        _uiState.update {
            it.copy(
                showCreatePersonalFolderForm = false,
                createPersonalFolderError = null,
            )
        }
    }

    fun onNewPersonalFolderNameChange(name: String) {
        _uiState.update { it.copy(newPersonalFolderName = name) }
    }

    fun createPersonalFolder() {
        if (_uiState.value.pendingFolderAssignPropertyId != null) return
        val name = _uiState.value.newPersonalFolderName.trim()
        if (name.isBlank()) {
            _uiState.update { it.copy(createPersonalFolderError = "نام زونکن را وارد کنید") }
            return
        }
        if (_uiState.value.isCreatingPersonalFolder) return
        viewModelScope.launch {
            _uiState.update { it.copy(isCreatingPersonalFolder = true, createPersonalFolderError = null) }
            when (val result = extrasRepository.createPropertyFolder(PropertyFolderCreateRequest(name = name))) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isCreatingPersonalFolder = false,
                            showCreatePersonalFolderForm = false,
                            newPersonalFolderName = "",
                            selectedPersonalFolderId = result.data.id,
                            personalFolderChoiceExplicit = true,
                        )
                    }
                    loadPersonalFolders()
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isCreatingPersonalFolder = false,
                            createPersonalFolderError = result.message,
                        )
                    }
                }
            }
        }
    }

    fun confirmSaveAsPersonalProperty() {
        val state = _uiState.value
        if (state.isSavingProperty || state.pendingFolderAssignPropertyId != null) return
        if (!state.personalFolderChoiceExplicit) return
        val listing = state.listing ?: return
        val targetFolderId = state.selectedPersonalFolderId
        val targetFolderName = state.personalFolders.find { it.id == targetFolderId }?.name.orEmpty()
        viewModelScope.launch {
            _uiState.update {
                it.copy(isSavingProperty = true, personalTransferError = null, error = null)
            }
            when (val result = dealsRepository.createProperty(buildPropertyCreateRequest(listing, targetFolderId))) {
                is ApiResult.Success -> handlePersonalPropertyTransferResult(
                    property = result.data,
                    targetFolderId = targetFolderId,
                    targetFolderName = targetFolderName,
                )
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isSavingProperty = false,
                            personalTransferError = result.message,
                        )
                    }
                }
            }
        }
    }

    fun retryPersonalFolderAssignment() {
        val state = _uiState.value
        val propertyId = state.pendingFolderAssignPropertyId ?: return
        val folderId = state.pendingFolderAssignFolderId ?: return
        if (state.isSavingProperty) return
        val folderName = state.pendingFolderAssignFolderName.ifBlank {
            state.personalFolders.find { it.id == folderId }?.name.orEmpty()
        }
        val wasNewProperty = state.pendingFolderAssignWasNewProperty
        viewModelScope.launch {
            _uiState.update { it.copy(isSavingProperty = true, personalTransferError = null) }
            when (val result = ensurePropertyInFolder(propertyId, folderId)) {
                is ApiResult.Success -> {
                    if (result.data) {
                        val message = if (wasNewProperty) {
                            "فایل به زونکن «${folderName.ifBlank { "زونکن" }}» منتقل شد."
                        } else {
                            "فایل موجود به زونکن «${folderName.ifBlank { "زونکن" }}» اضافه شد."
                        }
                        _uiState.update {
                            it.copy(
                                isSavingProperty = false,
                                showPersonalFolderPicker = false,
                                folderAssignFailed = false,
                                pendingFolderAssignPropertyId = null,
                                pendingFolderAssignFolderId = null,
                                pendingFolderAssignFolderName = "",
                                pendingFolderAssignWasNewProperty = false,
                                pendingCreatedPropertyId = if (wasNewProperty) propertyId else null,
                                successMessage = message,
                            )
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                isSavingProperty = false,
                                personalTransferError = "ثبت در زونکن انتخاب‌شده انجام نشد.",
                            )
                        }
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isSavingProperty = false,
                            personalTransferError = result.message,
                        )
                    }
                }
            }
        }
    }

    private suspend fun handlePersonalPropertyTransferResult(
        property: PropertyDto,
        targetFolderId: Long?,
        targetFolderName: String,
    ) {
        val alreadyAdded = property.alreadyAdded
        var folderConfirmed = targetFolderId == null
        if (targetFolderId != null) {
            folderConfirmed = property.folders.any { it.id == targetFolderId }
            if (!folderConfirmed) {
                when (val ensure = ensurePropertyInFolder(property.id, targetFolderId)) {
                    is ApiResult.Success -> folderConfirmed = ensure.data
                    is ApiResult.Error -> folderConfirmed = false
                }
            }
        }
        val listingUpdate = _uiState.value.listing?.copy(
            isAddedToPersonal = true,
            personalPropertyId = property.id,
        )
        val navigateToProperty = !alreadyAdded && (targetFolderId == null || folderConfirmed)
        when {
            targetFolderId != null && !folderConfirmed -> {
                _uiState.update {
                    it.copy(
                        isSavingProperty = false,
                        listing = listingUpdate,
                        folderAssignFailed = true,
                        pendingFolderAssignPropertyId = property.id,
                        pendingFolderAssignFolderId = targetFolderId,
                        pendingFolderAssignFolderName = targetFolderName,
                        pendingFolderAssignWasNewProperty = !alreadyAdded,
                        pendingCreatedPropertyId = null,
                        successMessage = "فایل به املاک من منتقل شد، اما ثبت در زونکن انتخاب‌شده انجام نشد.",
                    )
                }
            }
            targetFolderId != null && folderConfirmed -> {
                val message = if (alreadyAdded) {
                    "فایل موجود به زونکن «${targetFolderName.ifBlank { "زونکن" }}» اضافه شد."
                } else {
                    "فایل به زونکن «${targetFolderName.ifBlank { "زونکن" }}» منتقل شد."
                }
                _uiState.update {
                    it.copy(
                        isSavingProperty = false,
                        showPersonalFolderPicker = false,
                        listing = listingUpdate,
                        pendingCreatedPropertyId = if (navigateToProperty) property.id else null,
                        successMessage = message,
                        selectedPersonalFolderId = null,
                        personalFolderChoiceExplicit = false,
                        folderAssignFailed = false,
                        pendingFolderAssignPropertyId = null,
                        pendingFolderAssignFolderId = null,
                        pendingFolderAssignFolderName = "",
                        pendingFolderAssignWasNewProperty = false,
                    )
                }
            }
            else -> {
                val message = if (alreadyAdded) {
                    "این فایل قبلاً به املاک من اضافه شده است."
                } else {
                    "فایل به املاک من اضافه شد."
                }
                _uiState.update {
                    it.copy(
                        isSavingProperty = false,
                        showPersonalFolderPicker = false,
                        listing = listingUpdate,
                        pendingCreatedPropertyId = if (navigateToProperty) property.id else null,
                        successMessage = message,
                        selectedPersonalFolderId = null,
                        personalFolderChoiceExplicit = false,
                    )
                }
            }
        }
    }

    private suspend fun ensurePropertyInFolder(propertyId: Long, folderId: Long): ApiResult<Boolean> {
        suspend fun hasFolderMembership(): Boolean {
            return when (val detail = dealsRepository.getProperty(propertyId)) {
                is ApiResult.Success -> detail.data.property.folders.any { it.id == folderId }
                is ApiResult.Error -> false
            }
        }
        if (hasFolderMembership()) return ApiResult.Success(true)
        when (val addResult = extrasRepository.togglePropertyFolderMembership(folderId, propertyId, add = true)) {
            is ApiResult.Error -> return addResult
            is ApiResult.Success -> Unit
        }
        return ApiResult.Success(hasFolderMembership())
    }

    private fun buildPropertyCreateRequest(listing: ListingDetailDto, folderId: Long?): PropertyCreateRequest {
        val dealMode = when {
            listing.rent != null || listing.deposit != null -> "رهن و اجاره"
            else -> "فروش"
        }
        val buildYear = listing.yearBuilt
            ?.filter { it.isDigit() }
            ?.take(4)
            ?.toIntOrNull()
        val images = buildList {
            listing.thumbnailUrl?.takeIf { it.isNotBlank() }?.let { add(it) }
            addAll(listing.images.filter { it.isNotBlank() })
        }.distinct()
        return PropertyCreateRequest(
            title = listing.title.orEmpty().ifBlank { "ملک" },
            dealMode = dealMode,
            city = listing.city.orEmpty(),
            district = listing.district.orEmpty(),
            salePrice = listing.price,
            deposit = listing.deposit,
            rent = listing.rent,
            area = listing.area?.toDouble(),
            rooms = listing.rooms?.toString().orEmpty(),
            floor = listing.floor?.filter { it.isDigit() }?.toIntOrNull(),
            buildYear = buildYear,
            hasParking = listing.hasParking,
            hasStorage = listing.hasStorage,
            hasElevator = listing.hasElevator,
            images = images,
            token = listing.token,
            link = listing.shareLink.orEmpty(),
            ownerPhone = listing.ownerPhone.orEmpty(),
            ownerName = listing.ownerName.orEmpty(),
            folderId = folderId,
        )
    }

    fun requestDelete() {
        _uiState.update { it.copy(showDeleteDialog = true, error = null) }
    }

    fun dismissDeleteDialog() {
        if (_uiState.value.isDeleting) return
        _uiState.update { it.copy(showDeleteDialog = false) }
    }

    fun deleteListing(onDeleted: () -> Unit) {
        if (_uiState.value.isDeleting) return
        viewModelScope.launch {
            _uiState.update { it.copy(isDeleting = true, error = null) }
            when (val result = filingRepository.deleteListing(token)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isDeleting = false, showDeleteDialog = false) }
                    onDeleted()
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(
                        isDeleting = false,
                        error = result.message,
                    )
                }
            }
        }
    }

    fun toggleAdvertiserAnalysisSheet(open: Boolean) {
        _uiState.update { it.copy(showAdvertiserAnalysisSheet = open) }
    }

    fun submitAdvertiserFeedback(feedback: String, userCorrection: String = "") {
        if (_uiState.value.isSubmittingAdvertiserFeedback) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingAdvertiserFeedback = true, error = null) }
            when (
                val result = filingRepository.submitAdvertiserFeedback(
                    token,
                    AdvertiserFeedbackRequest(feedback = feedback, userCorrection = userCorrection),
                )
            ) {
                is ApiResult.Success -> _uiState.update { state ->
                    val listing = state.listing ?: return@update state.copy(isSubmittingAdvertiserFeedback = false)
                    val analysis = listing.advertiserAnalysis ?: return@update state.copy(isSubmittingAdvertiserFeedback = false)
                    state.copy(
                        listing = listing.copy(
                            advertiserAnalysis = analysis.copy(
                                feedback = AdvertiserAnalysisFeedbackDto(
                                    submitted = result.data.feedback,
                                    userCorrection = result.data.userCorrection,
                                ),
                            ),
                        ),
                        isSubmittingAdvertiserFeedback = false,
                        successMessage = "نظر شما ثبت شد",
                    )
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isSubmittingAdvertiserFeedback = false, error = result.message)
                }
            }
        }
    }
}

private fun Boolean?.toTriPayload(): String = when (this) {
    true -> "1"
    false -> "0"
    null -> ""
}
