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
}
