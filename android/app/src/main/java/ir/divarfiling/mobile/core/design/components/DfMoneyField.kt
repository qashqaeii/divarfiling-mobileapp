package ir.divarfiling.mobile.core.design.components

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import ir.divarfiling.mobile.core.design.FormatUtils

/**
 * Keep the actual value plain (ASCII digits) for APIs and calculations; visually
 * group it as Persian digits while editing without changing the cursor offsets.
 */
internal object PersianMoneyTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val original = text.text
        val shown = FormatUtils.formatGroupedInput(original)
        val offsets = IntArray(original.length + 1)
        var passed = 0
        for (index in shown.indices) {
            if (shown[index] in '۰'..'۹') {
                passed++
                if (passed <= original.length) offsets[passed] = index + 1
            }
        }
        val mapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int =
                offsets[offset.coerceIn(0, original.length)].coerceAtMost(shown.length)

            override fun transformedToOriginal(offset: Int): Int =
                shown.take(offset.coerceIn(0, shown.length))
                    .count { it in '۰'..'۹' }
                    .coerceAtMost(original.length)
        }
        return TransformedText(AnnotatedString(shown), mapping)
    }
}

/** Reject overflowing or nonnumeric edits without erasing the previously entered amount. */
internal fun resolveMoneyInput(previous: String, incoming: String): String {
    if (incoming.isBlank()) return ""
    return FormatUtils.parseLocalizedLong(incoming)?.toString() ?: previous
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
    // Existing records may carry Persian digits or legacy commas; normalize the
    // editor model before applying offset mapping so the caret remains stable.
    val plainDigits = FormatUtils.parseLocalizedLong(value)?.toString().orEmpty()
    DfTextField(
        value = plainDigits,
        onValueChange = { incoming ->
            onValueChange(resolveMoneyInput(plainDigits, incoming))
        },
        modifier = modifier,
        label = label,
        helperText = helperText,
        errorText = errorText,
        enabled = enabled,
        singleLine = true,
        visualTransformation = PersianMoneyTransformation,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
    )
}
