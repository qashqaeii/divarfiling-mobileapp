package ir.divarfiling.mobile.core.design

import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CardOutlineTest {
    @Test fun neutralOutlineIsOpaqueAndBetweenExistingThemeTokens() {
        for (dark in listOf(false, true)) {
            val subtle = if (dark) AppColors.Dark.OutlineSubtle else AppColors.OutlineSubtle
            val outline = if (dark) AppColors.Dark.Outline else AppColors.Outline
            val result = dfCardOutline(dark)
            assertEquals(1f, result.alpha, 0.001f)
            assertTrue(result.luminance() in minOf(subtle.luminance(), outline.luminance())..maxOf(subtle.luminance(), outline.luminance()))
            assertNotEquals(subtle, result)
            assertNotEquals(outline, result)
        }
    }

    @Test fun emphasisIsDistinctAndDoesNotDependOnBackdropOpacity() {
        for (dark in listOf(false, true)) {
            val surface = if (dark) AppColors.Dark.Surface else AppColors.Surface
            val primary = if (dark) AppColors.Dark.Purple else AppColors.Purple
            val emphasis = dfCardOutline(dark, emphasized = true)
            assertEquals(1f, emphasis.alpha, 0.001f)
            assertNotEquals(dfCardOutline(dark), emphasis)
            assertNotEquals(surface, emphasis)
            assertNotEquals(primary, emphasis)
        }
        assertNotEquals(dfCardOutline(false), dfCardOutline(true))
    }
}
