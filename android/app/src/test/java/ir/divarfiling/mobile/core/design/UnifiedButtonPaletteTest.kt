package ir.divarfiling.mobile.core.design

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import ir.divarfiling.mobile.core.design.components.DfButtonKind
import ir.divarfiling.mobile.core.design.components.dfButtonPalette
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UnifiedButtonPaletteTest {
    private fun contrast(a: Color, b: Color): Float {
        val x = a.luminance()
        val y = b.luminance()
        return (maxOf(x, y) + 0.05f) / (minOf(x, y) + 0.05f)
    }

    @Test fun everyActionStateHasReadableText() {
        for (dark in listOf(false, true)) {
            for (kind in DfButtonKind.entries) {
                for (enabled in listOf(false, true)) {
                    val p = dfButtonPalette(kind, dark, enabled)
                    val surface = if (dark) AppColors.Dark.Surface else AppColors.Surface
                    val bg = if (kind == DfButtonKind.Text) surface else p.container
                    assertEquals("Opaque action $kind dark=$dark enabled=$enabled", 1f, bg.alpha, 0.001f)
                    assertEquals(1f, p.content.alpha, 0.001f)
                    assertTrue("$kind dark=$dark enabled=$enabled contrast=${contrast(p.content, bg)}",
                        contrast(p.content, bg) >= 4.5f)
                }
            }
        }
    }

    @Test fun primarySecondaryAndDestructiveHaveDistinctRoles() {
        for (dark in listOf(false, true)) {
            val primary = dfButtonPalette(DfButtonKind.Primary, dark)
            val secondary = dfButtonPalette(DfButtonKind.Secondary, dark)
            val destructive = dfButtonPalette(DfButtonKind.DestructiveFilled, dark)
            assertNotEquals(primary.container, secondary.container)
            assertNotEquals(primary.container, destructive.container)
            assertNotEquals(primary.container, dfButtonPalette(DfButtonKind.Primary, dark, false).container)
            assertTrue(secondary.border != null)
            assertTrue(contrast(requireNotNull(secondary.border), secondary.container) >= 3f)
        }
    }
}
