package ir.divarfiling.mobile.core.design.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DfMotionPolicyTest {
    @Test fun revealWaitsForMeaningfulClippedVisibility() {
        assertFalse(isRevealVisible(0f, 80f, 100, 24f))
        assertFalse(isRevealVisible(100f, 0f, 100, 24f))
        assertFalse(isRevealVisible(100f, 19f, 100, 24f))
        assertTrue(isRevealVisible(100f, 20f, 100, 24f))
        assertFalse(isRevealVisible(100f, 23f, 300, 24f))
        assertTrue(isRevealVisible(100f, 24f, 300, 24f))
        assertTrue(isRevealVisible(10f, 3f, 10, 24f))
    }

    @Test fun staggerIsBoundedEvenForLongLists() {
        DfRevealPattern.entries.forEach { pattern ->
            assertEquals(0, revealDelayMs(pattern, -1))
            assertEquals(0, revealDelayMs(pattern, 0))
            assertEquals(revealDelayMs(pattern, pattern.maxStaggerIndex), revealDelayMs(pattern, 10000))
            assertTrue(pattern.durationMs + revealDelayMs(pattern, 10000) <= 450)
        }
    }

    @Test fun presetsKeepContentVisibleAndAvoidLargeTransforms() {
        DfRevealPattern.entries.forEach { pattern ->
            assertTrue(pattern.initialAlpha >= 0.85f)
            assertTrue(pattern.initialScale in 0.975f..1f)
            assertTrue(pattern.offsetDp in 0f..8f)
        }
        assertTrue(DfRevealPattern.FinalCta.initialAlpha >= 0.94f)
    }
}
