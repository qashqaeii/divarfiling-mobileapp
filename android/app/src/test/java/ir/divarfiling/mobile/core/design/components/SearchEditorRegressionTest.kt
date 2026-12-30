package ir.divarfiling.mobile.core.design.components

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.AnnotatedString
import org.junit.Assert.*
import org.junit.Test

class SearchEditorRegressionTest {
    @Test fun persianCompositionAndCaretSurviveRecompositionAndSelectionOnlyEvents() {
        val first = TextFieldValue("علی", TextRange(3), TextRange(0, 3))
        val edit = resolveEditorEdit(TextFieldValue(""), first, KeyboardType.Text)
        assertTrue(edit.changedText)
        assertEquals(first, reconcileEditor(edit.value, "علی"))
        val selectionOnly = first.copy(selection = TextRange(1))
        val second = resolveEditorEdit(first, selectionOnly, KeyboardType.Text)
        assertFalse(second.changedText)
        assertEquals(selectionOnly, second.value)
    }

    @Test fun rapidPersianEditsAndExternalClearDoNotKeepInvalidRanges() {
        val first = TextFieldValue("علی۰۹", TextRange(5), TextRange(3, 5))
        val deleted = TextFieldValue("علی۰", TextRange(4), TextRange(3, 4))
        val edit = resolveEditorEdit(first, deleted, KeyboardType.Text)
        assertTrue(edit.changedText)
        assertEquals("علی۰", edit.value.text)
        assertEquals(deleted.composition, edit.value.composition)
        val cleared = reconcileEditor(edit.value, "")
        assertEquals("", cleared.text)
        assertEquals(TextRange(0), cleared.selection)
        assertNull(cleared.composition)
    }

    @Test fun identityOffsetMappingIsValidForMixedPersianAndLatinText() {
        val text = "علی ۰۹۱۲ abc‌"
        val transformed = VisualTransformation.None.filter(AnnotatedString(text))
        assertEquals(text, transformed.text.text)
        for (index in 0..text.length) {
            assertEquals(index, transformed.offsetMapping.originalToTransformed(index))
            assertEquals(index, transformed.offsetMapping.transformedToOriginal(index))
        }
    }
}
