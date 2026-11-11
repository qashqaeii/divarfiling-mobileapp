package ir.divarfiling.mobile.feature.tools

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Core arithmetic is aligned with workspace/services/tools.py. */
class ToolsCalculationsTest {
    @Test
    fun djangoCatalogContainsEveryWebToolKeyAndStandaloneCompare() {
        assertEquals(12, djangoWorkspaceToolKeys.size)
        assertEquals(
            djangoWorkspaceToolKeys + setOf("compare"),
            smartToolsCatalog.map { it.id.key }.toSet(),
        )
        assertEquals(5, smartToolsCatalog.count { it.requiresMarketData })
    }

    @Test
    fun comparePercentIsNotAccidentallyDividedByTen() {
        val result = SmartToolsEngine.compareProperties(
            CompareInput("الف", price = 1_000_000_000L, area = 100.0),
            CompareInput("ب", price = 1_100_000_000L, area = 100.0),
        )
        assertEquals(10.0, result.diffPct ?: 0.0, 0.001)
        assertEquals("a", result.winner)
    }

    @Test
    fun rentCommissionUsesDjangoShareFormulaAndPersianDigits() {
        val result = ToolCalculations.calculate(
            SmartToolId.RentCommission,
            mapOf("rent" to "۲۰٬۰۰۰٬۰۰۰", "tenant" to "۵۰", "landlord" to "۵۰"),
        )
        assertTrue(result is ToolCalculation.Ready)
        assertEquals(
            20_000_000L,
            SmartToolsEngine.rentCommissionCalc(20_000_000L, 50.0, 50.0).totalCommission,
        )
    }

    @Test
    fun mixedRentEquivalentMatchesDjangoFormula() {
        val value = SmartToolsEngine.mixedRentCalc(
            deposit = 500_000_000L,
            rent = 10_000_000L,
            rate = 30,
        )
        assertEquals(800_000_000L, value?.fullDeposit)
        assertEquals(26_666_666L, value?.fullRent)
    }

    @Test
    fun depositConvertRejectsTwoContradictoryInputs() {
        val result = ToolCalculations.calculate(
            SmartToolId.DepositConvert,
            mapOf("deposit" to "100000000", "rent" to "2000000", "rate" to "30"),
        )
        assertTrue(result is ToolCalculation.Invalid)
    }

    @Test
    fun budgetRejectsMissingPriceAndArea() {
        val result = ToolCalculations.calculate(
            SmartToolId.Budget,
            mapOf("budget" to "5000000000"),
        )
        assertTrue(result is ToolCalculation.Invalid)
    }

    @Test
    fun comparisonRentalModeIsSupported() {
        val result = ToolCalculations.calculate(
            SmartToolId.Compare,
            mapOf(
                "a_deposit" to "300000000", "a_rent" to "10000000", "a_area" to "100",
                "b_deposit" to "400000000", "b_rent" to "10000000", "b_area" to "100",
                "rate" to "30",
            ),
            isRentCompare = true,
        )
        assertTrue(result is ToolCalculation.Ready)
        val output = (result as ToolCalculation.Ready).value
        assertEquals("مقایسه قیمت هر متر", output.title)
    }

    @Test
    fun invalidDiscountDoesNotSilentlyClampWithoutFeedback() {
        val result = ToolCalculations.calculate(
            SmartToolId.Discount,
            mapOf("price" to "1000000000", "pct" to "150"),
        )
        assertTrue(result is ToolCalculation.Invalid)
    }
    @Test
    fun depositConversionMatchesDjangoAtRateThirty() {
        val result = SmartToolsEngine.depositRentConvert(
            fullDeposit = 300_000_000L, rate = 30,
        )
        assertEquals(10_000_000L, result.monthlyRent)
        assertEquals(300_000_000L, result.fullDeposit)
    }

    @Test
    fun saleCommissionMatchesDjangoBuyerSellerSplit() {
        val result = SmartToolsEngine.commissionCalc(
            price = 5_000_000_000L, buyerPct = 1.0, sellerPct = 0.5,
        )
        assertEquals(50_000_000L, result.buyerCommission)
        assertEquals(25_000_000L, result.sellerCommission)
        assertEquals(75_000_000L, result.totalCommission)
    }

    @Test
    fun areaPriceCalculatesBothDirections() {
        val total = SmartToolsEngine.areaPriceCalc(
            pricePerSqm = 100_000_000.0, area = 80.0,
        )
        assertEquals(8_000_000_000L, total?.totalPrice)
        val perMeter = SmartToolsEngine.areaPriceCalc(
            totalPrice = 8_000_000_000L, area = 80.0,
        )
        assertEquals(100_000_000.0, perMeter?.pricePerSqm ?: 0.0, 0.01)
    }

    @Test
    fun discountCalculationMatchesDjangoAndPreservesBoundaries() {
        val result = SmartToolsEngine.discountCalc(
            listPrice = 2_000_000_000L, discountPct = 5.0,
        )
        assertEquals(100_000_000L, result.savings)
        assertEquals(1_900_000_000L, result.finalPrice)
    }

    @Test
    fun budgetCanCalculateAffordableArea() {
        val result = SmartToolsEngine.budgetCalc(
            budget = 5_000_000_000L, pricePerSqm = 100_000_000.0,
        )
        assertEquals(50.0, result.maxArea ?: 0.0, 0.01)
    }

    @Test
    fun allDjangoToolsHaveUniqueAndroidEntriesAndMarketToolsAreNotFakeNative() {
        assertEquals(smartToolsCatalog.size, smartToolsCatalog.map { it.id }.distinct().size)
        assertEquals(djangoWorkspaceToolKeys + setOf("compare"),
            smartToolsCatalog.map { it.id.key }.toSet())
        smartToolsCatalog.filter { it.requiresMarketData }.forEach { tool ->
            assertTrue(ToolCalculations.calculate(tool.id, emptyMap()) is ToolCalculation.Invalid)
        }
    }

    @Test
    fun budgetWithPricePerMeterAndAreaShowsAffordability() {
        val result = ToolCalculations.calculate(
            SmartToolId.Budget,
            mapOf(
                "budget" to "۵٬۰۰۰٬۰۰۰٬۰۰۰",
                "pps" to "۱۰۰٬۰۰۰٬۰۰۰",
                "area" to "۵۵",
            ),
        )
        assertTrue(result is ToolCalculation.Ready)
        val rows = (result as ToolCalculation.Ready).value.rows
        assertTrue(rows.any { it.first == "وضعیت" && it.second == "بالاتر از بودجه" })
        assertTrue(rows.any { it.first == "کمبود بودجه" })
    }

    @Test
    fun rentCommissionBlocksNegativeRatesAndPreservesEditableShares() {
        val invalid = ToolCalculations.calculate(
            SmartToolId.RentCommission,
            mapOf("rent" to "۲۰۰۰۰۰۰۰", "tenant" to "-۵", "landlord" to "۵۰"),
        )
        assertTrue(invalid is ToolCalculation.Invalid)
        val valid = ToolCalculations.calculate(
            SmartToolId.RentCommission,
            mapOf("rent" to "۲۰۰۰۰۰۰۰", "tenant" to "۳۰", "landlord" to "۴۰"),
        )
        assertTrue(valid is ToolCalculation.Ready)
        assertEquals(14_000_000L,
            SmartToolsEngine.rentCommissionCalc(20_000_000L, 30.0, 40.0).totalCommission)
    }

    @Test
    fun mixedRentRejectsAmountsThatWouldOverflowLong() {
        val result = ToolCalculations.calculate(
            SmartToolId.MixedRent,
            mapOf("deposit" to "1", "rent" to Long.MAX_VALUE.toString(), "rate" to "30"),
        )
        assertTrue(result is ToolCalculation.Invalid)
    }

    @Test
    fun areaPriceCanInferMissingAreaWithoutTruncatingPropertyPrice() {
        val result = ToolCalculations.calculate(
            SmartToolId.AreaPrice,
            mapOf("total" to "9000000000", "pps" to "100000000"),
        )
        assertTrue(result is ToolCalculation.Ready)
        assertTrue((result as ToolCalculation.Ready).value.rows.any {
            it.first == "متراژ" && it.second.contains("90")
        })
    }

    @Test
    fun rejectZeroConversionRatioRatherThanDivideByZero() {
        val result = ToolCalculations.calculate(
            SmartToolId.MixedRent,
            mapOf("deposit" to "300000000", "rent" to "10000000", "rate" to "0"),
        )
        assertTrue(result is ToolCalculation.Invalid)
    }

}
