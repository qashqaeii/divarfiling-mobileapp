package ir.divarfiling.mobile.feature.license

import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import ir.divarfiling.mobile.core.design.components.DfSnackbarHost as SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.divarfiling.mobile.core.AppLinks
import ir.divarfiling.mobile.core.ExternalBrowser
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.FormatUtils
import ir.divarfiling.mobile.core.design.components.DfContinueOnWebRow
import ir.divarfiling.mobile.core.design.components.DfDecorIcons
import ir.divarfiling.mobile.core.design.components.DfHeaderSections
import ir.divarfiling.mobile.core.design.components.DfHubPageHeader
import ir.divarfiling.mobile.core.design.components.DfScreenContainerColor
import ir.divarfiling.mobile.core.design.components.DfGlassTextButton
import ir.divarfiling.mobile.core.design.components.DfStatusBanner
import ir.divarfiling.mobile.core.design.components.DfStatusTone
import ir.divarfiling.mobile.core.network.ShopPlanDto
import ir.divarfiling.mobile.feature.license.components.AgencyPlanPanel
import ir.divarfiling.mobile.feature.license.components.LicenseRenewalModeToggle
import ir.divarfiling.mobile.feature.license.components.LicenseStatusHero
import ir.divarfiling.mobile.feature.license.components.PersonalPlanCard
import ir.divarfiling.mobile.feature.license.components.PlanModeTabs
import ir.divarfiling.mobile.feature.license.components.PlansCheckoutBottomBar
import ir.divarfiling.mobile.feature.license.components.PlansDiscountSection
import ir.divarfiling.mobile.feature.license.components.PlansSectionHeader

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlansScreen(
    onBack: () -> Unit,
    onStartUsing: () -> Unit = {},
    viewModel: PlansViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.consumePendingOrder()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(state.successMessage) {
        state.successMessage?.let {
            snackbar.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    val selectedPlan = state.selectedPlan
    val selectedQuantity = state.selectedQuantity
    val checkoutTotal = state.checkoutTotal
    val showAgencyPanel = state.planMode == PlanMode.Agency && state.agencyPlans.isNotEmpty()

    Scaffold(
        modifier = Modifier.imePadding(),
        containerColor = DfScreenContainerColor,
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            Column(modifier = Modifier.navigationBarsPadding()) {
                PlansCheckoutBottomBar(
                    selectedPlan = selectedPlan,
                    quantity = selectedQuantity,
                    total = checkoutTotal,
                    discountPreview = state.effectivePricingPreview,
                    isCheckingOut = state.isCheckingOut,
                    isVerifying = state.isVerifying,
                    canCheckout = state.selectedPlanId != null &&
                        state.phoneVerified && state.isPriceReadyForCheckout &&
                        !state.isCheckingOut && !state.isVerifying && state.selectedPlan?.purchaseBlocked != true,
                    showStartUsing = state.license.valid,
                    checkoutLabel = buildCheckoutButtonLabel(selectedPlan, selectedQuantity, checkoutTotal),
                    onCheckout = { viewModel.startCheckout { url -> ExternalBrowser.open(context, url) } },
                    onVerify = viewModel::consumePendingOrder,
                    onStartUsing = onStartUsing,
                )
            }
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding).consumeWindowInsets(padding)
                .statusBarsPadding(),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        ) {
            item {
                DfHubPageHeader(
                    title = "مدیریت لایسنس",
                    subtitle = "",
                    framed = false,
                    sectionLabel = DfHeaderSections.LICENSE,
                    titleIconRes = DfDecorIcons.Sparkles,
                    showTitleIcon = false,
                    showSectionLabel = false,
                    onBack = onBack,
                )
            }

            item {
                LicenseStatusHero(
                    license = state.license,
                    modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                )
            }

            if (!state.phoneVerified) {
                item {
                    DfStatusBanner(
                        message = "برای خرید، شماره موبایل حساب باید تأیید شده باشد. از تنظیمات پروفایل اقدام کنید.",
                        tone = DfStatusTone.Warning,
                        title = "تأیید موبایل لازم است",
                        modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                    )
                }
            }

            state.orderStatusMessage?.takeIf { it.isNotBlank() }?.let { statusText ->
                item {
                    DfStatusBanner(
                        message = statusText,
                        tone = when (state.orderStatus) {
                            "paid" -> DfStatusTone.Success
                            "failed", "cancelled" -> DfStatusTone.Error
                            else -> DfStatusTone.Info
                        },
                        title = "وضعیت پرداخت",
                        modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                    )
                }
            }

            state.error?.takeIf { it.isNotBlank() }?.let { err ->
                item {
                    DfStatusBanner(
                        title = "مشکل در فرآیند خرید",
                        message = err,
                        tone = DfStatusTone.Error,
                        modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                    )
                }
            }

            if (state.isLoading) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(AppSpacing.sm),
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = DfThemeColors.textSecondary(), strokeWidth = 1.5.dp)
                    }
                }
            }

            if (state.license.canRenew) {
                item {
                    LicenseRenewalModeToggle(
                        renewCurrentLicense = state.renewCurrentLicense,
                        onRenewCurrentLicenseChange = viewModel::setRenewCurrentLicense,
                        modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                    )
                }
            }

            if (state.personalPlans.isNotEmpty() && state.agencyPlans.isNotEmpty()) {
                item {
                    PlanModeTabs(
                        mode = state.planMode,
                        onModeChange = viewModel::setPlanMode,
                        modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                    )
                }
            }

            if (showAgencyPanel) {
                if (state.isRenewalCheckout) {
                    item {
                        DfStatusBanner(
                            message = "تمدید فقط برای لایسنس فعلی شما انجام می‌شود. برای خرید چند لایسنس جدید، حالت «خرید لایسنس جدید» را انتخاب کنید.",
                            tone = DfStatusTone.Info,
                            title = "تمدید آژانس",
                            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                        )
                    }
                }
                item {
                    AgencyPlanPanel(
                        plans = state.agencyPlans,
                        selectedPlanId = state.selectedPlanId,
                        quantity = selectedQuantity,
                        pricingPreview = state.effectivePricingPreview,
                        isPricingLoading = state.isPricingLoading,
                        onSelectPlan = viewModel::selectPlan,
                        onQuantityChange = { qty ->
                            state.selectedPlanId?.let { viewModel.setQuantity(it, qty) }
                        },
                        onEnableBulkPurchase = { viewModel.setRenewCurrentLicense(false) },
                        showQuantity = state.canChooseQuantity,
                        enabled = !state.isCheckingOut,
                        modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                    )
                }
                if (state.selectedPlan?.isAgencyPlan() == true && !state.isPricingLoading &&
                    !state.isAgencyPriceVerified) {
                    item {
                        Column(
                            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                        ) {
                            DfStatusBanner(
                                title = if (state.needsDiscountConfirmation)
                                    "کد تخفیف را اعمال کنید" else "قیمت نهایی نیاز به تأیید دارد",
                                message = if (state.needsDiscountConfirmation)
                                    "تعداد مشاوران یا کد تغییر کرده است؛ برای اطمینان از مبلغ نهایی، کد را دوباره اعمال کنید."
                                else "مبلغ انتخاب‌شده از سرور دریافت نشد. تعداد مشاورها حفظ شده است.",
                                tone = DfStatusTone.Warning,
                            )
                            DfGlassTextButton(
                                text = if (state.needsDiscountConfirmation)
                                    "اعمال و محاسبه تخفیف" else "دریافت دوباره قیمت",
                                onClick = viewModel::retrySelectedPrice,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            } else if (state.personalPlans.isNotEmpty()) {
                item {
                    PlansSectionHeader(
                        title = "پلن‌های شخصی",
                        subtitle = "یک لایسنس برای مشاور مستقل",
                        modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                    )
                }
                items(state.personalPlans, key = { "personal-${it.id}" }) { plan ->
                    PersonalPlanCard(
                        plan = plan,
                        selected = plan.id == state.selectedPlanId,
                        onSelect = { viewModel.selectPlan(plan.id) },
                        modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                    )
                }
            }

            item {
                PlansDiscountSection(
                    discountCode = state.discountCode,
                    onDiscountCodeChange = viewModel::onDiscountCodeChange,
                    onApply = viewModel::applyDiscount,
                    onClear = viewModel::clearDiscount,
                    isApplying = state.isApplyingDiscount,
                    canApply = state.discountCode.isNotBlank() &&
                        state.selectedPlanId != null &&
                        !state.isApplyingDiscount &&
                        !state.isCheckingOut,
                    preview = state.effectivePricingPreview?.takeIf {
                        !it.code.isNullOrBlank()
                    },
                    modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                )
            }

            item {
                DfContinueOnWebRow(
                    title = "مدیریت کامل اشتراک در وب",
                    subtitle = "داشبورد لایسنس، تخصیص کلید آژانس و فاکتور",
                    url = AppLinks.DASHBOARD_LICENSES,
                    modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                )
            }
        }
    }
}

/** The price lives in the summary above; keep the CTA readable on narrow phones. */
private fun buildCheckoutButtonLabel(
    plan: ShopPlanDto?,
    quantity: Int,
    total: Long?,
): String = when {
    plan == null -> "ابتدا یک پلن انتخاب کنید"
    plan.isAgencyPlan() && quantity > 1 -> "خرید لایسنس‌های آژانس"
    else -> "ادامه و پرداخت امن"
}
