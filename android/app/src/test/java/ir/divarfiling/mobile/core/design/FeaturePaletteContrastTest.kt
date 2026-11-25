package ir.divarfiling.mobile.core.design

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertTrue
import org.junit.Test

class FeaturePaletteContrastTest {
    private fun assertReadable(foreground: Color, background: Color) {
        val a = foreground.luminance()
        val b = background.luminance()
        val contrast = (maxOf(a, b) + 0.05f) / (minOf(a, b) + 0.05f)
        assertTrue("Expected contrast >= 4.5, got $contrast", contrast >= 4.5f)
    }

    @Test fun lightFeatureActionsAndStatuses() {
        assertReadable(Color.White, AppColors.Purple)
        assertReadable(AppColors.TextSecondary, AppColors.SurfaceVariant)
        assertReadable(AppColors.OnSuccess, AppColors.SuccessContainer)
        assertReadable(AppColors.OnWarning, AppColors.WarningContainer)
        assertReadable(AppColors.OnError, AppColors.ErrorContainer)
    }

    @Test fun darkFeatureActionsAndStatuses() {
        assertReadable(Color(0xFF1E1B4B), AppColors.Dark.Purple)
        assertReadable(AppColors.Dark.TextSecondary, AppColors.Dark.SurfaceVariant)
        assertReadable(AppColors.Dark.OnSuccess, AppColors.Dark.SuccessContainer)
        assertReadable(AppColors.Dark.OnWarning, AppColors.Dark.WarningContainer)
        assertReadable(AppColors.Dark.OnError, AppColors.Dark.ErrorContainer)
    }
}
