package ir.divarfiling.mobile.core.design.components

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HeaderAvailableWidthTest {
    @Test fun narrowContentUsesCompactHeader() {
        assertTrue(isHeaderContentConstrained(280f, 1f))
        assertTrue(isHeaderContentConstrained(320f, 1f))
        assertTrue(isHeaderContentConstrained(339f, 1f))
    }

    @Test fun comfortableContentKeepsDecorativeElements() {
        assertFalse(isHeaderContentConstrained(340f, 1f))
        assertFalse(isHeaderContentConstrained(390f, 1f))
        assertFalse(isHeaderContentConstrained(560f, 1.5f))
    }

    @Test fun accessibilityFontScaleReservesMoreSpaceForTitle() {
        assertTrue(isHeaderContentConstrained(390f, 1.3f))
        assertTrue(isHeaderContentConstrained(420f, 1.5f))
        assertFalse(isHeaderContentConstrained(340f, 0.85f))
    }
}
