package ir.divarfiling.mobile.core.design

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CompactFoundationTest {
    private fun contrast(a: Color, b: Color): Float {
        val x = a.luminance()
        val y = b.luminance()
        return (maxOf(x, y) + 0.05f) / (minOf(x, y) + 0.05f)
    }

    @Test fun compactSpacingPreservesTouchTargetsAndClearances() {
        assertEquals(12.dp, AppSpacing.cardPadding)
        assertEquals(8.dp, AppSpacing.cardGap)
        assertEquals(16.dp, AppSpacing.sectionGap)
        assertEquals(16.dp, AppSpacing.screenHorizontal)
        assertEquals(48, DfComponentSpec.MinTouchTargetDp)
        assertTrue(DfComponentSpec.PrimaryButtonMinHeightDp >= DfComponentSpec.MinTouchTargetDp)
        assertTrue(DfComponentSpec.CompactButtonMinHeightDp >= DfComponentSpec.MinTouchTargetDp)
        assertTrue(DfComponentSpec.FieldMinHeightDp >= DfComponentSpec.MinTouchTargetDp)
        assertTrue(AppSpacing.listRowMinHeight >= 48.dp)
        assertTrue(AppSpacing.listScrollBelowExtendedFab >= AppSpacing.fabClearance)
    }

    @Test fun semanticTextAndControlBoundariesMeetContrastTargets() {
        for (dark in listOf(false, true)) {
            val surface = if (dark) AppColors.Dark.Surface else AppColors.Surface
            val background = if (dark) AppColors.Dark.Background else AppColors.Background
            val outline = if (dark) AppColors.Dark.ControlOutline else AppColors.ControlOutline
            val text = if (dark) AppColors.Dark.TextPrimary else AppColors.TextPrimary
            val meta = if (dark) AppColors.Dark.TextSecondary else AppColors.TextSecondary
            val primary = if (dark) AppColors.Dark.Purple else AppColors.Purple
            for (base in listOf(surface, background)) {
                assertTrue(contrast(outline, base) >= 3f)
                assertTrue(contrast(text, base) >= 4.5f)
                assertTrue(contrast(meta, base) >= 4.5f)
                assertTrue(contrast(primary, base) >= 4.5f)
            }
            val pairs = if (dark) listOf(
                AppColors.Dark.OnSuccess to AppColors.Dark.SuccessContainer,
                AppColors.Dark.OnWarning to AppColors.Dark.WarningContainer,
                AppColors.Dark.OnError to AppColors.Dark.ErrorContainer,
                AppColors.Dark.OnInfo to AppColors.Dark.InfoContainer,
                AppColors.Dark.OnLocked to AppColors.Dark.LockedContainer,
            ) else listOf(
                AppColors.OnSuccess to AppColors.SuccessContainer,
                AppColors.OnWarning to AppColors.WarningContainer,
                AppColors.OnError to AppColors.ErrorContainer,
                AppColors.OnInfo to AppColors.InfoContainer,
                AppColors.OnLocked to AppColors.LockedContainer,
            )
            for ((foreground, container) in pairs) {
                assertTrue(contrast(foreground, container) >= 4.5f)
            }
        }
    }
}
