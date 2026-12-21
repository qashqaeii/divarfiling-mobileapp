package ir.divarfiling.mobile.feature.license

import ir.divarfiling.mobile.core.license.LicenseState
import ir.divarfiling.mobile.core.network.ShopDiscountPreviewData
import ir.divarfiling.mobile.core.network.ShopPlanDto
import org.junit.Assert.assertEquals
import org.junit.Test

class PlansPricingTest {

    private fun agencyPlan(
        id: Long = 5L,
        unitFinal: Long = 990_000L,
        min: Int = 2,
        max: Int = 25,
    ) = ShopPlanDto(
        id = id,
        name = "پلن آژانس — ماهانه",
        planType = "monthly",
        allowBulkPurchase = true,
        minQuantity = min,
        maxQuantity = max,
        unitFinalPrice = unitFinal,
        finalPrice = unitFinal,
    )

    @Test
    fun clampQuantity_respectsAgencyBounds() {
        val plan = agencyPlan()
        assertEquals(2, plan.clampQuantity(1))
        assertEquals(25, plan.clampQuantity(99))
        assertEquals(5, plan.clampQuantity(5))
    }

    @Test
    fun resolveCheckoutTotal_prefersPreviewFinalPrice() {
        val plan = agencyPlan()
        val preview = ShopDiscountPreviewData(finalPrice = 1_782_000L, quantity = 2)
        assertEquals(1_782_000L, resolveCheckoutTotal(plan, 2, preview))
    }

    @Test
    fun effectiveUnitPrice_usesPreviewWhenPresent() {
        val plan = agencyPlan(unitFinal = 990_000L)
        val preview = ShopDiscountPreviewData(effectiveUnitPrice = 891_000L)
        assertEquals(891_000L, preview.effectiveUnitPrice(plan))
    }

    @Test
    fun durationLabels_mapPlanTypes() {
        assertEquals("ماهانه", durationLabelFa("monthly"))
        assertEquals("۳۰ روز", durationMetaFa("monthly"))
        assertEquals(0, planTypeSortKey("monthly"))
        assertEquals(2, planTypeSortKey("yearly"))
    }
    @Test
    fun agencyNewPurchaseReflectsQuantityInTotal() {
        val plan = agencyPlan(unitFinal = 891_000L)
        val state = PlansUiState(
            plans = listOf(plan), selectedPlanId = plan.id,
            planMode = PlanMode.Agency, planQuantities = mapOf(plan.id to 5),
        )
        assertEquals(5, state.selectedQuantity)
        assertEquals(null, state.checkoutTotal)
        assertEquals(true, state.canChooseQuantity)
        val confirmed = state.copy(discountPreview = ShopDiscountPreviewData(planId = plan.id, quantity = 5, finalPrice = 3_465_000L))
        assertEquals(3_465_000L, confirmed.checkoutTotal)
    }

    @Test
    fun renewalDoesNotMisrepresentBulkSeatPrice() {
        val plan = agencyPlan(unitFinal = 891_000L)
        val state = PlansUiState(
            plans = listOf(plan), selectedPlanId = plan.id,
            planMode = PlanMode.Agency, planQuantities = mapOf(plan.id to 5),
            license = LicenseState(canRenew = true), renewCurrentLicense = true,
        )
        assertEquals(1, state.selectedQuantity)
        assertEquals(null, state.checkoutTotal)
        assertEquals(false, state.canChooseQuantity)
        assertEquals(false, state.isPriceReadyForCheckout)
        val confirmed = state.copy(discountPreview = ShopDiscountPreviewData(planId = plan.id, quantity = 1, finalPrice = 990_000L, forRenewal = true))
        assertEquals(990_000L, confirmed.checkoutTotal)
        assertEquals(true, confirmed.isPriceReadyForCheckout)
    }

    @Test
    fun outdatedPricePreviewDoesNotOverwriteNewSeatCount() {
        val plan = agencyPlan(unitFinal = 891_000L)
        val state = PlansUiState(
            plans = listOf(plan), selectedPlanId = plan.id,
            planMode = PlanMode.Agency, planQuantities = mapOf(plan.id to 5),
            discountPreview = ShopDiscountPreviewData(
                planId = plan.id, quantity = 2, finalPrice = 1_782_000L,
            ),
        )
        assertEquals(null, state.checkoutTotal)
    }

    @Test
    fun agencyCheckoutRequiresServerPriceForExactSeatCount() {
        val plan = agencyPlan()
        val base = PlansUiState(
            plans = listOf(plan), selectedPlanId = plan.id,
            planMode = PlanMode.Agency, planQuantities = mapOf(plan.id to 4),
        )
        assertEquals(false, base.isPriceReadyForCheckout)
        val wrongSeats = base.copy(
            discountPreview = ShopDiscountPreviewData(
                planId = plan.id, quantity = 2, finalPrice = 1_782_000L,
            ),
        )
        assertEquals(false, wrongSeats.isPriceReadyForCheckout)
        val exact = base.copy(
            discountPreview = ShopDiscountPreviewData(
                planId = plan.id, quantity = 4, finalPrice = 3_400_000L,
            ),
        )
        assertEquals(true, exact.isPriceReadyForCheckout)
        assertEquals(3_400_000L, exact.checkoutTotal)
    }

    @Test
    fun editingCouponInvalidatesPreviousQuoteUntilReapplied() {
        val plan = agencyPlan()
        val state = PlansUiState(
            plans = listOf(plan), selectedPlanId = plan.id,
            planMode = PlanMode.Agency, planQuantities = mapOf(plan.id to 2),
            discountCode = "NEW20",
            discountPreview = ShopDiscountPreviewData(
                planId = plan.id, quantity = 2, code = "OLD10",
                finalPrice = 1_400_000L,
            ),
        )
        assertEquals(true, state.needsDiscountConfirmation)
        assertEquals(false, state.isPriceReadyForCheckout)
        val confirmed = state.copy(
            discountPreview = ShopDiscountPreviewData(
                planId = plan.id, quantity = 2, code = "NEW20",
                finalPrice = 1_320_000L,
            ),
        )
        assertEquals(false, confirmed.needsDiscountConfirmation)
        assertEquals(true, confirmed.isPriceReadyForCheckout)
        assertEquals(1_320_000L, confirmed.checkoutTotal)
    }

    @Test
    fun couponWithoutServerFinalPriceCannotBePurchased() {
        val plan = agencyPlan()
        val state = PlansUiState(
            plans = listOf(plan), selectedPlanId = plan.id,
            planMode = PlanMode.Agency, planQuantities = mapOf(plan.id to 2),
            discountCode = "SAVE20",
            discountPreview = ShopDiscountPreviewData(
                planId = plan.id, quantity = 2, code = "SAVE20",
                finalPrice = null,
            ),
        )
        assertEquals(true, state.needsDiscountConfirmation)
        assertEquals(false, state.isPriceReadyForCheckout)
    }

    @Test
    fun v2BoundaryQuoteIsNotRecomputedFromNominalRate() {
        val plan = agencyPlan()
        val state = PlansUiState(
            plans = listOf(plan), selectedPlanId = plan.id, planMode = PlanMode.Agency,
            planQuantities = mapOf(plan.id to 16),
            discountPreview = ShopDiscountPreviewData(
                planId = plan.id, quantity = 16, finalPrice = 8_266_512L,
                agencyPricingVersion = 2, agencyTargetDiscountPercent = 50,
                appliedDiscountPercent = 47,
            ),
        )
        assertEquals(8_266_512L, state.checkoutTotal)
        assertEquals(true, state.isPriceReadyForCheckout)
        assertEquals(null, state.copy(renewCurrentLicense = true, license = LicenseState(canRenew = true)).checkoutTotal)
    }
}
