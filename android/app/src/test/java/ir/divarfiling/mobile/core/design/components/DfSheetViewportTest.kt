package ir.divarfiling.mobile.core.design.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DfSheetViewportTest {
    @Test fun smallKeyboardViewportMakesAllFormContentReachable() {
        val policy = resolveSheetViewport(310f, 1f, keyboardVisible = true, scrollable = true)
        assertTrue(policy.compactHeader)
        assertTrue(policy.scrollEntireSheet)
    }

    @Test fun largeTextAndDisplayZoomUseScrollableChrome() {
        val policy = resolveSheetViewport(470f, 1.5f, keyboardVisible = true, scrollable = true)
        assertTrue(policy.compactHeader)
        assertTrue(policy.scrollEntireSheet)
    }

    @Test fun roomyKeyboardViewportKeepsFixedActions() {
        val policy = resolveSheetViewport(510f, 1f, keyboardVisible = true, scrollable = true)
        assertTrue(policy.compactHeader)
        assertFalse(policy.scrollEntireSheet)
    }

    @Test fun normalWindowPreservesExistingLayout() {
        val policy = resolveSheetViewport(720f, 1f, keyboardVisible = false, scrollable = true)
        assertFalse(policy.compactHeader)
        assertFalse(policy.scrollEntireSheet)
    }

    @Test fun landscapeOrUnreportedKeyboardStillFallsBack() {
        val policy = resolveSheetViewport(220f, 1f, keyboardVisible = false, scrollable = true)
        assertTrue(policy.scrollEntireSheet)
    }

    @Test fun largeAccessibilityTextWithoutKeyboardIsSupported() {
        assertTrue(resolveSheetViewport(600f, 2f, keyboardVisible = false, scrollable = true).scrollEntireSheet)
    }

    @Test fun lazyListSheetsDoNotGetNestedVerticalScrolling() {
        val policy = resolveSheetViewport(220f, 1.5f, keyboardVisible = true, scrollable = false)
        assertTrue(policy.compactHeader)
        assertFalse(policy.scrollEntireSheet)
    }

    @Test fun viewportHeightRemainsFiniteWhenParentIsUnboundedOrInsetsAreTransient() {
        for (height in listOf(Float.POSITIVE_INFINITY, Float.NaN, -1f)) {
            val result = resolveSheetHeightDp(height, 600f, 0.8f, compactHeader = true)
            assertEquals(480f, result, 0.01f)
        }
        assertEquals(0f, resolveSheetHeightDp(0f, 600f, 0.8f, true), 0.01f)
        assertEquals(180f, resolveSheetHeightDp(180f, 600f, 0.8f, true), 0.01f)
        assertEquals(480f, resolveSheetHeightDp(700f, 600f, 0.8f, false), 0.01f)
        assertTrue(resolveSheetHeightDp(Float.POSITIVE_INFINITY, Float.NaN, Float.NaN, false).isFinite())
    }

    @Test fun invalidFontScaleDoesNotBreakShortWindowPolicy() {
        assertTrue(resolveSheetViewport(220f, Float.NaN, keyboardVisible = true, scrollable = true).scrollEntireSheet)
    }
}

