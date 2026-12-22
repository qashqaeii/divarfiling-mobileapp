package ir.divarfiling.mobile.core.design.components

import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDirection
import ir.divarfiling.mobile.core.design.FormatUtils

/** Reconcile the editor with an authoritative form value without resetting selection
 * for normal edits. A real external replacement ends the old IME composition. */
internal fun reconcileEditor(editor: TextFieldValue, value: String): TextFieldValue {
    if (editor.text == value) return editor
    val old = editor.text
    val prefix = old.commonPrefixWith(value).length
    val suffix = old.drop(prefix).commonSuffixWith(value.drop(prefix)).length
    val oldEnd = old.length - suffix
    val newEnd = value.length - suffix
    fun offset(position: Int): Int = when {
        position <= prefix -> position
        position >= oldEnd -> position + value.length - old.length
        else -> prefix + (position - prefix).coerceAtMost(newEnd - prefix)
    }.coerceIn(0, value.length)
    return TextFieldValue(value, TextRange(offset(editor.selection.start), offset(editor.selection.end)))
}

internal fun isNumericKeyboard(type: KeyboardType): Boolean =
    type == KeyboardType.Number || type == KeyboardType.Decimal || type == KeyboardType.Phone

internal fun normalizeKeyboardEdit(edit: TextFieldValue, type: KeyboardType): TextFieldValue {
    if (!isNumericKeyboard(type)) return edit
    val normalized = FormatUtils.normalizeLocalizedDigits(edit.text, decimal = type == KeyboardType.Decimal)
    // This conversion is one-to-one, so both selection and composing range remain valid.
    return if (normalized == edit.text) edit else edit.copy(text = normalized)
}

/** The form owns the String; the editor owns selection and composition. Never key
 * remembered editor state on the text or notify the form for caret-only edits. */
@Composable
internal fun DfStableOutlinedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    textStyle: TextStyle = LocalTextStyle.current,
    label: @Composable (() -> Unit)? = null,
    placeholder: @Composable (() -> Unit)? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    supportingText: @Composable (() -> Unit)? = null,
    isError: Boolean = false,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
    shape: Shape = OutlinedTextFieldDefaults.shape,
    colors: TextFieldColors = OutlinedTextFieldDefaults.colors(),
    editTransform: ((TextFieldValue, TextFieldValue) -> TextFieldValue)? = null,
) {
    var editor by remember { mutableStateOf(TextFieldValue(value)) }
    val current = reconcileEditor(editor, value)
    SideEffect { if (editor != current) editor = current }

    OutlinedTextField(
        value = current,
        onValueChange = { incoming ->
            val next = editTransform?.invoke(current, incoming)
                ?: normalizeKeyboardEdit(incoming, keyboardOptions.keyboardType)
            editor = next
            if (next.text != value) onValueChange(next.text)
        },
        modifier = modifier,
        enabled = enabled,
        readOnly = readOnly,
        textStyle = if (isNumericKeyboard(keyboardOptions.keyboardType)) {
            textStyle.copy(textDirection = TextDirection.Ltr)
        } else textStyle,
        label = label,
        placeholder = placeholder,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        supportingText = supportingText,
        isError = isError,
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        singleLine = singleLine,
        maxLines = maxLines,
        minLines = minLines,
        shape = shape,
        colors = colors,
    )
}
