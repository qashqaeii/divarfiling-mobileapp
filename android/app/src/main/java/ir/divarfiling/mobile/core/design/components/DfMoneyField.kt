package ir.divarfiling.mobile.core.design.components

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import ir.divarfiling.mobile.core.design.FormatUtils

/** Format the editor's characters, not a parsed Long. Every original digit has
 * exactly one visible digit, even for leading zeros and transient large values. */
internal object PersianMoneyTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val original = FormatUtils.normalizeLocalizedDigits(text.text)
        if (original.any { it !in '0'..'9' }) {
            return TransformedText(text, OffsetMapping.Identity)
        }
        val offsets = IntArray(original.length + 1)
        val reverse = ArrayList<Int>(original.length + original.length / 3 + 1)
        reverse.add(0)
        val shown = buildString {
            original.forEachIndexed { index, digit ->
                if (index > 0 && (original.length - index) % 3 == 0) {
                    append('٫')
                    reverse.add(index)
                }
                append('۰' + (digit - '0'))
                offsets[index + 1] = length
                reverse.add(index + 1)
            }
        }
        val mapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int =
                offsets[offset.coerceIn(0, original.length)]

            override fun transformedToOriginal(offset: Int): Int =
                reverse[offset.coerceIn(0, shown.length)]
        }
        return TransformedText(AnnotatedString(shown), mapping)
    }
}

private fun moneyDigits(raw: String): String? {
    if (raw.isBlank()) return ""
    val digits = FormatUtils.normalizeLocalizedDigits(raw)
    if (digits.any { it !in '0'..'9' && it !in ",٬٫" && !it.isWhitespace() }) return null
    val ungrouped = digits.filter { it in '0'..'9' }
    return ungrouped.takeIf { it.isNotEmpty() && it.toLongOrNull() != null }
}

/** Reject overflowing or ambiguous edits without erasing the previous amount. */
internal fun resolveMoneyInput(previous: String, incoming: String): String =
    moneyDigits(incoming)?.let { if (it.isEmpty()) "" else it.toLong().toString() } ?: previous

internal fun resolveMoneyEdit(previous: TextFieldValue, incoming: TextFieldValue): TextFieldValue {
    // A rejected composing edit must not re-submit a stale composition to the IME.
    val digits = moneyDigits(incoming.text) ?: return previous.copy(composition = null)
    val normalized = if (digits.isEmpty()) "" else digits.toLong().toString()
    if (normalized == incoming.text) return incoming
    // Derive positions from the actual edited digits, not the formatted price.
    val removedLeadingZeros = digits.length - normalized.length
    val localized = FormatUtils.normalizeLocalizedDigits(incoming.text)
    fun offset(position: Int): Int =
        (localized.take(position.coerceIn(0, localized.length)).count { it in '0'..'9' } -
            removedLeadingZeros).coerceIn(0, normalized.length)
    fun range(range: TextRange) = TextRange(offset(range.start), offset(range.end))
    return TextFieldValue(
        text = normalized,
        selection = range(incoming.selection),
        composition = incoming.composition?.let(::range)?.takeUnless { it.collapsed },
    )
}

@Composable
fun DfMoneyField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String,
    enabled: Boolean = true,
    helperText: String? = "تومان",
    errorText: String? = null,
) {
    val plainDigits = FormatUtils.parseLocalizedLong(value)?.toString().orEmpty()
    DfTextField(
        value = plainDigits,
        onValueChange = onValueChange,
        modifier = modifier,
        label = label,
        helperText = helperText,
        errorText = errorText,
        enabled = enabled,
        singleLine = true,
        visualTransformation = PersianMoneyTransformation,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        editTransform = ::resolveMoneyEdit,
    )
}

