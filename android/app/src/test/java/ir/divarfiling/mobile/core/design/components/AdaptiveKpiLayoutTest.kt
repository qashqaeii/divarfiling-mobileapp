package ir.divarfiling.mobile.core.design.components

import org.junit.Assert.assertEquals
import org.junit.Test

class AdaptiveKpiLayoutTest {
    @Test fun normalPhonePreservesThreeColumnsWhenSpaceAllows() {
        assertEquals(3, adaptiveKpiColumns(350f, 1f, 3))
    }

    @Test fun narrowPhoneWrapsThreeCardsInsteadOfClipping() {
        assertEquals(2, adaptiveKpiColumns(280f, 1f, 3))
    }

    @Test fun largeFontUsesSingleColumnWhenNecessary() {
        assertEquals(1, adaptiveKpiColumns(300f, 1.5f, 3))
    }

    @Test fun fourCardsStayBalancedOnPhoneAndTablet() {
        assertEquals(2, adaptiveKpiColumns(350f, 1f, 4))
        assertEquals(4, adaptiveKpiColumns(560f, 1f, 4))
    }

    @Test fun financialGridNeverExceedsTwoColumns() {
        assertEquals(2, adaptiveKpiColumns(650f, 1f, 2))
        assertEquals(1, adaptiveKpiColumns(320f, 2f, 2))
    }
}
