package ir.divarfiling.mobile.feature.license

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.divarfiling.mobile.core.datastore.SessionStore
import ir.divarfiling.mobile.core.license.LicenseState
import ir.divarfiling.mobile.core.network.ShopCheckoutData
import ir.divarfiling.mobile.core.network.ShopDiscountPreviewData
import ir.divarfiling.mobile.core.network.ShopPlanDto
import ir.divarfiling.mobile.core.network.ShopPlansData
import ir.divarfiling.mobile.data.repository.ApiResult
import ir.divarfiling.mobile.data.repository.LicenseRepository
import ir.divarfiling.mobile.data.repository.ShopRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job
import javax.inject.Inject

data class PlansUiState(
    val plans: List<ShopPlanDto> = emptyList(),
    val renewableLicenseId: Long? = null,
    val phoneVerified: Boolean = true,
    val selectedPlanId: Long? = null,
    val planMode: PlanMode = PlanMode.Personal,
    val planQuantities: Map<Long, Int> = emptyMap(),
    val checkout: ShopCheckoutData? = null,
    val license: LicenseState = LicenseState(),
    val isLoading: Boolean = false,
    val isPricingLoading: Boolean = false,
    val isCheckingOut: Boolean = false,
    val isVerifying: Boolean = false,
    val isApplyingDiscount: Boolean = false,
    val discountCode: String = "",
    val discountPreview: ShopDiscountPreviewData? = null,
    val error: String? = null,
    val successMessage: String? = null,
    val orderStatus: String? = null,
    val orderStatusMessage: String? = null,
    val renewCurrentLicense: Boolean = false,
) {
    val selectedPlan: ShopPlanDto?
        get() = plans.firstOrNull { it.id == selectedPlanId }

    val selectedQuantity: Int
        get() {
            val plan = selectedPlan ?: return 1
            return if (isRenewalCheckout) 1
            else plan.clampQuantity(planQuantities[plan.id] ?: plan.defaultQuantity())
        }

    val isRenewalCheckout: Boolean
        get() = renewCurrentLicense && license.canRenew

    val canChooseQuantity: Boolean
        get() {
            val plan = selectedPlan ?: return false
            return plan.isAgencyPlan() && !isRenewalCheckout
        }

    /** A quote is only current for the selected plan, seat count and entered coupon. */
    val effectivePricingPreview: ShopDiscountPreviewData?
        get() {
            val plan = selectedPlan ?: return null
            return discountPreview?.takeIf { quote ->
                (quote.planId == null || quote.planId == plan.id) &&
                    quote.quantity == selectedQuantity &&
                    quote.forRenewal == isRenewalCheckout &&
                    quote.code.orEmpty().trim().uppercase() == discountCode.trim().uppercase()
            }
        }

    val needsDiscountConfirmation: Boolean
        get() = discountCode.isNotBlank() &&
            (effectivePricingPreview?.code.isNullOrBlank() ||
                effectivePricingPreview?.finalPrice == null)

    val isAgencyPriceVerified: Boolean
        get() = selectedPlan?.isAgencyPlan() != true || effectivePricingPreview?.finalPrice != null

    val isPriceReadyForCheckout: Boolean
        get() = !isPricingLoading && !isApplyingDiscount &&
            isAgencyPriceVerified && !needsDiscountConfirmation

    val checkoutTotal: Long?
        get() {
            val plan = selectedPlan ?: return null
            if (plan.isAgencyPlan()) return effectivePricingPreview?.finalPrice
            if (isRenewalCheckout) return effectivePricingPreview?.finalPrice ?: plan.unitFinalPrice()
            return resolveCheckoutTotal(plan, selectedQuantity, effectivePricingPreview)
        }

    val personalPlans: List<ShopPlanDto>
        get() = plans.filter { !it.isAgencyPlan() }

    val agencyPlans: List<ShopPlanDto>
        get() = plans.filter { it.isAgencyPlan() }.sortedBy { planTypeSortKey(it.planType) }
}

@HiltViewModel
class PlansViewModel @Inject constructor(
    private val shopRepository: ShopRepository,
    private val licenseRepository: LicenseRepository,
    private val sessionStore: SessionStore,
) : ViewModel() {
    private val _uiState = MutableStateFlow(PlansUiState())
    val uiState: StateFlow<PlansUiState> = _uiState.asStateFlow()
    private var pricingJob: Job? = null
    private var pricingGeneration = 0L

    init {
        viewModelScope.launch {
            sessionStore.licenseState.collect { license ->
                val wasRenewal = _uiState.value.isRenewalCheckout
                _uiState.update { it.copy(license = license) }
                val current = _uiState.value
                if (wasRenewal != current.isRenewalCheckout) {
                    current.selectedPlan?.takeIf { it.isAgencyPlan() && !it.purchaseBlocked }?.let {
                        refreshPricingPreview(it.id, current.selectedQuantity)
                    }
                }
            }
        }
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            licenseRepository.syncDeviceAndRefresh()
            when (val result = shopRepository.getPlans()) {
                is ApiResult.Success -> {
                    val data: ShopPlansData = result.data
                    val visiblePlans = data.plans.filterNot { plan ->
                        plan.planType == "daily" && plan.purchaseBlockReason == "daily_used"
                    }
                    val recommended = visiblePlans.firstOrNull { it.isFeatured && !it.purchaseBlocked }
                        ?: visiblePlans.firstOrNull { !it.purchaseBlocked }
                    val selectedStillVisible = visiblePlans.any { it.id == _uiState.value.selectedPlanId }
                    val defaultQuantities = visiblePlans.associate { it.id to it.defaultQuantity() }
                    val nextSelectedId = when {
                        selectedStillVisible -> _uiState.value.selectedPlanId
                        else -> recommended?.id
                    }
                    val nextSelectedPlan = visiblePlans.firstOrNull { it.id == nextSelectedId }
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            plans = visiblePlans,
                            renewableLicenseId = data.renewableLicense?.licenseId,
                            phoneVerified = data.phoneVerified,
                            planQuantities = defaultQuantities + it.planQuantities.filterKeys { id ->
                                visiblePlans.any { plan -> plan.id == id }
                            },
                            selectedPlanId = nextSelectedId,
                            planMode = when {
                                nextSelectedPlan?.isAgencyPlan() == true -> PlanMode.Agency
                                else -> PlanMode.Personal
                            },
                        )
                    }
                    pricingJob?.cancel()
                    pricingGeneration++
                    _uiState.update { it.copy(isPricingLoading = false, discountPreview = null) }
                    nextSelectedPlan?.takeIf { it.isAgencyPlan() && !it.purchaseBlocked }?.let { plan ->
                        refreshPricingPreview(plan.id, _uiState.value.selectedQuantity)
                    }
                }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, error = result.message) }
            }
        }
    }

    fun onDiscountCodeChange(value: String) {
        _uiState.update { it.copy(discountCode = value, error = null) }
    }

    fun clearDiscount() {
        _uiState.update { it.copy(discountPreview = null, discountCode = "", error = null) }
        _uiState.value.selectedPlan?.takeIf { it.isAgencyPlan() }
            ?.let { refreshPricingPreview(it.id, _uiState.value.selectedQuantity) }
    }

    fun applyDiscount() {
        val state = _uiState.value
        val planId = state.selectedPlanId ?: return
        val code = state.discountCode.trim()
        if (code.isBlank() || state.isApplyingDiscount || state.isCheckingOut) return
        pricingJob?.cancel()
        pricingGeneration++
        _uiState.update { it.copy(isApplyingDiscount = true, isPricingLoading = false, error = null) }
        viewModelScope.launch {
            val quantity = checkoutQuantity(state)
            when (val result = shopRepository.previewDiscount(planId, code, quantity, state.isRenewalCheckout)) {
                is ApiResult.Success -> _uiState.update {
                    if (it.selectedPlanId != planId || checkoutQuantity(it) != quantity ||
                        it.isRenewalCheckout != state.isRenewalCheckout ||
                        it.discountCode.trim() != code) {
                        it.copy(isApplyingDiscount = false)
                    } else it.copy(
                        isApplyingDiscount = false,
                        discountPreview = result.data.takeIf { quote ->
                            quote.quantity == quantity && quote.forRenewal == state.isRenewalCheckout &&
                                (quote.planId == null || quote.planId == planId) &&
                                quote.code.orEmpty().equals(code, ignoreCase = true)
                        },
                        error = null,
                    )
                }
                is ApiResult.Error -> _uiState.update {
                    if (it.selectedPlanId != planId || checkoutQuantity(it) != quantity || it.isRenewalCheckout != state.isRenewalCheckout) {
                        it.copy(isApplyingDiscount = false)
                    } else it.copy(isApplyingDiscount = false, discountPreview = null, error = result.message)
                }
            }
        }
    }

    fun setRenewCurrentLicense(enabled: Boolean) {
        pricingJob?.cancel()
        pricingGeneration++
        _uiState.update {
            it.copy(
                renewCurrentLicense = enabled && it.license.canRenew,
                discountPreview = null,
                isPricingLoading = false,
                error = null,
            )
        }
        _uiState.value.selectedPlan?.takeIf { it.isAgencyPlan() }?.let { plan ->
            refreshPricingPreview(plan.id, _uiState.value.selectedQuantity)
        }
    }

    fun setPlanMode(mode: PlanMode) {
        val state = _uiState.value
        if (state.planMode == mode && !(mode == PlanMode.Agency && state.isRenewalCheckout)) return
        // Selecting the agency purchasing flow must reveal its seat selector.
        // A one-license renewal is still available through the explicit renewal toggle.
        _uiState.update {
            it.copy(
                planMode = mode,
                renewCurrentLicense = if (mode == PlanMode.Agency) false else it.renewCurrentLicense,
                discountPreview = null,
                isPricingLoading = false,
                error = null,
            )
        }
        val current = state.selectedPlan
        val alreadyInMode = current != null && when (mode) {
            PlanMode.Personal -> !current.isAgencyPlan()
            PlanMode.Agency -> current.isAgencyPlan()
        }
        if (alreadyInMode) {
            if (mode == PlanMode.Agency && current != null && !_uiState.value.isRenewalCheckout) {
                refreshPricingPreview(current.id, _uiState.value.selectedQuantity)
            }
            return
        }
        val targetPlans = when (mode) {
            PlanMode.Personal -> state.personalPlans
            PlanMode.Agency -> state.agencyPlans
        }
        val plan = targetPlans.firstOrNull { !it.purchaseBlocked } ?: targetPlans.firstOrNull() ?: return
        selectPlan(plan.id)
    }

    fun selectPlan(id: Long) {
        val plan = _uiState.value.plans.firstOrNull { it.id == id } ?: return
        if (plan.purchaseBlocked) return
        val qty = plan.clampQuantity(_uiState.value.planQuantities[id] ?: plan.defaultQuantity())
        pricingJob?.cancel()
        pricingGeneration++
        _uiState.update {
            it.copy(
                selectedPlanId = id,
                planMode = if (plan.isAgencyPlan()) PlanMode.Agency else PlanMode.Personal,
                planQuantities = it.planQuantities + (id to qty),
                error = null,
                discountPreview = null,
                isPricingLoading = false,
            )
        }
        if (plan.isAgencyPlan()) {
            refreshPricingPreview(id, _uiState.value.selectedQuantity)
        }
    }

    fun retrySelectedPrice() {
        val state = _uiState.value
        val plan = state.selectedPlan ?: return
        if (state.isCheckingOut || state.isApplyingDiscount ||
            !plan.isAgencyPlan() || plan.purchaseBlocked) return
        if (state.discountCode.isNotBlank()) {
            applyDiscount()
        } else {
            refreshPricingPreview(plan.id, state.selectedQuantity)
        }
    }

    fun setQuantity(planId: Long, quantity: Int) {
        val state = _uiState.value
        val plan = state.plans.firstOrNull { it.id == planId } ?: return
        if (!plan.isAgencyPlan() || plan.purchaseBlocked || state.isCheckingOut || state.isRenewalCheckout) return
        val clamped = plan.clampQuantity(quantity)
        if (state.planQuantities[planId] == clamped) return
        _uiState.update {
            it.copy(
                planQuantities = it.planQuantities + (planId to clamped),
                discountPreview = null,
                error = null,
            )
        }
        refreshPricingPreview(planId, clamped)
    }

    private fun refreshPricingPreview(planId: Long, quantity: Int) {
        pricingJob?.cancel()
        pricingGeneration++
        val renewal = _uiState.value.isRenewalCheckout
        val generation = pricingGeneration
        _uiState.update { it.copy(isPricingLoading = true, discountPreview = null) }
        pricingJob = viewModelScope.launch {
            val result = shopRepository.previewPricing(planId, quantity, renewal)
            if (generation != pricingGeneration) return@launch
            _uiState.update { current ->
                val stillSelected = current.selectedPlanId == planId &&
                    current.selectedQuantity == quantity && current.isRenewalCheckout == renewal
                if (!stillSelected) current
                else when (result) {
                    is ApiResult.Success -> current.copy(
                        isPricingLoading = false,
                        discountPreview = result.data.takeIf {
                            (it.planId == null || it.planId == planId) && it.quantity == quantity && it.forRenewal == renewal
                        },
                    )
                    is ApiResult.Error -> current.copy(isPricingLoading = false)
                }
            }
        }
    }

    fun startCheckout(onPayUrl: (String) -> Unit) {
        val state = _uiState.value
        val planId = state.selectedPlanId ?: return
        val plan = state.plans.firstOrNull { it.id == planId } ?: return
        if (plan.purchaseBlocked || state.isCheckingOut) return
        if (!state.isPriceReadyForCheckout) {
            _uiState.update { it.copy(error = if (state.needsDiscountConfirmation)
                "برای نمایش مبلغ نهایی، کد تخفیف را اعمال کنید."
            else "قیمت نهایی تعداد انتخاب‌شده هنوز تأیید نشده است؛ دوباره قیمت را دریافت کنید.") }
            return
        }
        if (!state.phoneVerified) {
            _uiState.update { it.copy(error = "برای خرید، ابتدا شماره موبایل حساب را تأیید کنید") }
            return
        }
        val renewId = if (state.renewCurrentLicense && state.license.canRenew) {
            state.renewableLicenseId ?: state.license.licenseId
        } else {
            null
        }
        val quantity = checkoutQuantity(state)
        // Lock synchronously: repeated taps must never create duplicate orders.
        _uiState.update { it.copy(isCheckingOut = true, error = null) }
        viewModelScope.launch {
            when (
                val result = shopRepository.checkout(
                    planId,
                    renewId,
                    state.effectivePricingPreview?.code?.takeIf { it.isNotBlank() },
                    quantity,
                    expectedAmount = if (plan.isAgencyPlan()) state.checkoutTotal else null,
                )
            ) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isCheckingOut = false, checkout = result.data) }
                    val url = result.data.payUrl
                    when {
                        result.data.status == "paid" -> {
                            licenseRepository.syncDeviceAndRefresh()
                            refresh()
                            _uiState.update { it.copy(successMessage = "لایسنس فعال شد") }
                        }
                        !url.isNullOrBlank() -> onPayUrl(url)
                        else -> _uiState.update {
                            it.copy(error = "لینک پرداخت دریافت نشد. وضعیت سفارش را بررسی کنید.")
                        }
                    }
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isCheckingOut = false, error = result.message,
                        discountPreview = if (result.code == "PRICE_CHANGED") null else it.discountPreview)
                }
            }
        }
    }

    fun consumePendingOrder() {
        if (_uiState.value.isVerifying) return
        viewModelScope.launch {
            _uiState.update { it.copy(isVerifying = true) }
            when (val result = shopRepository.verifyPendingAndRefreshLicense()) {
                is ApiResult.Success -> {
                    licenseRepository.syncDeviceAndRefresh()
                    val status = result.data
                    val message = orderStatusMessageFa(status?.status, missing = status == null)
                    _uiState.update {
                        it.copy(
                            isVerifying = false,
                            orderStatus = status?.status ?: "missing",
                            orderStatusMessage = message,
                            successMessage = if (status?.status == "paid") "لایسنس فعال شد" else it.successMessage,
                            error = when (status?.status) {
                                "failed" -> "پرداخت ناموفق بود"
                                "cancelled" -> "پرداخت لغو شد"
                                else -> null
                            },
                        )
                    }
                    if (status?.status == "paid") refresh()
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(
                        isVerifying = false,
                        error = if (result.code == "NETWORK_ERROR" || result.message.contains("اتصال")) {
                            "بررسی پرداخت ناموفق بود. پس از اتصال «بررسی وضعیت» را بزنید."
                        } else {
                            result.message
                        },
                    )
                }
            }
        }
    }

    fun clearMessage() = _uiState.update { it.copy(error = null, successMessage = null) }

    private fun checkoutQuantity(state: PlansUiState): Int {
        if (state.isRenewalCheckout) return 1
        val plan = state.selectedPlan ?: return 1
        return plan.clampQuantity(state.planQuantities[plan.id] ?: plan.defaultQuantity())
    }

    companion object {
        fun orderStatusMessageFa(status: String?, missing: Boolean = false): String = when {
            missing -> "سفارش در انتظار یافت نشد. اگر پرداخت کرده‌اید کمی بعد دوباره تلاش کنید."
            status == "paid" -> "پرداخت تأیید شد و لایسنس به‌روز شد"
            status == "pending" -> "پرداخت هنوز در انتظار تأیید است"
            status == "failed" -> "پرداخت ناموفق بود"
            status == "cancelled" -> "پرداخت لغو شد"
            else -> "وضعیت سفارش مشخص نیست"
        }
    }
}
