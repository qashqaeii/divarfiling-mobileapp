package ir.divarfiling.mobile.core.design.components

import androidx.compose.ui.text.AnnotatedString
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FormRefinementTest {
    @Test fun sheetActionsStackForNarrowOrScaledContent() {
        assertTrue(shouldStackSheetActions(260f, 1f, 4, 6))
        assertTrue(shouldStackSheetActions(340f, 1.5f, 4, 6))
        assertTrue(shouldStackSheetActions(320f, 1f, 20, 6))
        assertTrue(shouldStackSheetActions(320f, 1f, 5, 12))
        assertFalse(shouldStackSheetActions(320f, 1f, 4, 6))
        assertFalse(shouldStackSheetActions(420f, 1f, 20, 12))
    }

    @Test fun currencyEditsPreserveValidValueAndAcceptLocalizedDigits() {
        assertEquals("12500000", resolveMoneyInput("1", "۱۲٫۵۰۰٫۰۰۰"))
        assertEquals("123", resolveMoneyInput("1", "١٢٣"))
        assertEquals("123", resolveMoneyInput("123", "999999999999999999999999"))
        assertEquals("123", resolveMoneyInput("123", "abc"))
        assertEquals("", resolveMoneyInput("123", ""))
    }

    @Test fun moneyVisualOffsetsRemainValidAcrossSeparators() {
        val result = PersianMoneyTransformation.filter(AnnotatedString("1234567"))
        assertEquals("۱٫۲۳۴٫۵۶۷", result.text.text)
        for (offset in 0..7) {
            val mapped = result.offsetMapping.originalToTransformed(offset)
            assertTrue(mapped in 0..result.text.length)
            assertEquals(offset, result.offsetMapping.transformedToOriginal(mapped))
        }
    }
}
