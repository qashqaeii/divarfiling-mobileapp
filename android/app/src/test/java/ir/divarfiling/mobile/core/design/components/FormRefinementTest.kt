package ir.divarfiling.mobile.core.design.components

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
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
    @Test fun everyOriginalAndDisplayedBoundaryIsMonotonicAndRoundTrips() {
        val samples = listOf("", "0", "0000", "145000000000", Long.MAX_VALUE.toString(),
            "999999999999999999999999", "۰۰۱۲", "12,34", "abc", "-1")
        for (raw in samples + (1..25).map { "9".repeat(it) }) {
            val result = PersianMoneyTransformation.filter(AnnotatedString(raw))
            val mapping = result.offsetMapping
            var last = 0
            for (offset in 0..raw.length) {
                val mapped = mapping.originalToTransformed(offset)
                assertTrue(mapped in last..result.text.length)
                assertEquals(offset, mapping.transformedToOriginal(mapped))
                last = mapped
            }
            assertEquals(result.text.length, last)
            last = 0
            for (offset in 0..result.text.length) {
                val mapped = mapping.transformedToOriginal(offset)
                assertTrue(mapped in last..raw.length)
                last = mapped
            }
            assertEquals(raw.length, last)
        }
    }

    @Test fun moneyEditsKeepSelectionDuringPasteReplacementAndDeletion() {
        val old = TextFieldValue("145000000000", TextRange(3, 6))
        val pasted = TextFieldValue("۱۴۵٬۲۵۰٬۰۰۰٬۰۰۰", TextRange(7, 4))
        val next = resolveMoneyEdit(old, pasted)
        assertEquals("145250000000", next.text)
        assertEquals(TextRange(6, 3), next.selection)
        val middle = TextFieldValue("14500000000", TextRange(4))
        assertEquals(middle, resolveMoneyEdit(old, middle))
        val leadingZero = TextFieldValue("۰۰۱۲", TextRange(3))
        assertEquals(TextFieldValue("12", TextRange(1)), resolveMoneyEdit(old, leadingZero))
        assertEquals(TextFieldValue(""), resolveMoneyEdit(old, TextFieldValue("")))
    }

    @Test fun invalidMoneyPreservesLastAcceptedTextAndSelection() {
        val old = TextFieldValue("145000000000", TextRange(2, 5))
        for (raw in listOf("99999999999999999999", "abc123", "-12", "٬")) {
            assertEquals(old, resolveMoneyEdit(old, TextFieldValue(raw)))
        }
        assertEquals("9223372036854775807", resolveMoneyInput("", "۹۲۲۳۳۷۲۰۳۶۸۵۴۷۷۵۸۰۷"))
        assertEquals(old.text, resolveMoneyInput(old.text, "9223372036854775808"))
    }

    @Test fun numericKeyboardNormalizesDigitsWithoutLosingSelectionOrComposition() {
        val edit = TextFieldValue("۱۲٫٣", TextRange(4, 1), TextRange(0, 4))
        val normalized = normalizeKeyboardEdit(edit, KeyboardType.Decimal)
        assertEquals("12.3", normalized.text)
        assertEquals(edit.selection, normalized.selection)
        assertEquals(edit.composition, normalized.composition)
        assertEquals(edit, normalizeKeyboardEdit(edit, KeyboardType.Text))
        val phone = TextFieldValue("۰۹۱۲", TextRange(2))
        assertEquals(TextFieldValue("0912", TextRange(2)), normalizeKeyboardEdit(phone, KeyboardType.Phone))
    }

    @Test fun parentReconciliationPreservesOrdinaryCompositionAndClampsReplacements() {
        val edit = TextFieldValue("سلام", TextRange(1, 3), TextRange(0, 4))
        assertEquals(edit, reconcileEditor(edit, edit.text))
        val filtered = reconcileEditor(TextFieldValue("00145", TextRange(5)), "145")
        assertEquals(TextFieldValue("145", TextRange(3)), filtered)
        assertEquals(TextFieldValue(""), reconcileEditor(edit, ""))
        val localized = resolveMoneyEdit(TextFieldValue("1"), TextFieldValue("۱۲", TextRange(2), TextRange(0, 2)))
        assertEquals(TextFieldValue("12", TextRange(2), TextRange(0, 2)), localized)
    }

    @Test fun rapidInsertAndBackspaceBothReachTheFormBeforeRecomposition() {
        val original = TextFieldValue("123", TextRange(3))
        val inserted = resolveEditorEdit(original, TextFieldValue("1234", TextRange(4)), KeyboardType.Number)
        assertTrue(inserted.changedText)
        // The parent can still be rendering "123": compare against the latest edit.
        val removed = resolveEditorEdit(inserted.value, original, KeyboardType.Number)
        assertTrue(removed.changedText)
        assertEquals("123", removed.value.text)
        val caret = resolveEditorEdit(removed.value, original.copy(selection = TextRange(1)), KeyboardType.Number)
        assertFalse(caret.changedText)
        assertEquals(TextRange(1), caret.value.selection)
    }

    @Test fun invalidMoneyAfterRapidEditKeepsLatestAmountNotOldFrame() {
        val initial = TextFieldValue("12", TextRange(2))
        val accepted = resolveEditorEdit(initial, TextFieldValue("123", TextRange(3)), KeyboardType.Number, ::resolveMoneyEdit)
        val rejected = resolveEditorEdit(accepted.value, TextFieldValue("123abc"), KeyboardType.Number, ::resolveMoneyEdit)
        assertFalse(rejected.changedText)
        assertEquals(accepted.value, rejected.value)
        val undone = resolveEditorEdit(rejected.value, initial, KeyboardType.Number, ::resolveMoneyEdit)
        assertTrue(undone.changedText)
        assertEquals(initial, undone.value)
    }

    @Test fun rejectedComposingMoneyEditDoesNotRestoreStaleComposition() {
        val previous = TextFieldValue("123", TextRange(2), TextRange(0, 3))
        val rejected = resolveMoneyEdit(previous, TextFieldValue("123x", TextRange(4), TextRange(0, 4)))
        assertEquals(previous.copy(composition = null), rejected)
    }

    @Test fun localizedMoneyVisualTransformationKeepsEveryCaretBoundary() {
        val result = PersianMoneyTransformation.filter(AnnotatedString("۰۰١٢۳۴"))
        assertEquals("۰۰۱٫۲۳۴", result.text.text)
        for (i in 0..6) {
            assertEquals(i, result.offsetMapping.transformedToOriginal(result.offsetMapping.originalToTransformed(i)))
        }
    }
}

