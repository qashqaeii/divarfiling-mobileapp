package ir.divarfiling.mobile.core.design

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.max
import kotlin.math.min

class TextContrastTest {
    private fun ratio(a: Color, b: Color): Float {
        val x = a.luminance()
        val y = b.luminance()
        return (max(x, y) + 0.05f) / (min(x, y) + 0.05f)
    }

    @Test fun lightTextOnStandardSurfaces() {
        val backgrounds = listOf(AppColors.Background, AppColors.Surface, AppColors.SurfaceVariant)
        for (foreground in listOf(AppColors.TextPrimary, AppColors.TextSecondary, AppColors.TextMuted)) {
            backgrounds.forEach { background ->
                assertTrue("Contrast ${ratio(foreground, background)}", ratio(foreground, background) >= 4.5f)
            }
        }
    }

    @Test fun darkTextOnStandardSurfaces() {
        val backgrounds = listOf(AppColors.Dark.Background, AppColors.Dark.Surface, AppColors.Dark.SurfaceVariant)
        for (foreground in listOf(AppColors.Dark.TextPrimary, AppColors.Dark.TextSecondary, AppColors.Dark.TextMuted)) {
            backgrounds.forEach { background ->
                assertTrue("Contrast ${ratio(foreground, background)}", ratio(foreground, background) >= 4.5f)
            }
        }
    }
}
