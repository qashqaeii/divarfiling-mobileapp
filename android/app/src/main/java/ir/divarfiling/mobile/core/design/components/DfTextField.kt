package ir.divarfiling.mobile.core.design.components

import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import ir.divarfiling.mobile.core.design.AppShapes
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfComponentSpec
import ir.divarfiling.mobile.core.design.DfThemeColors

/**
 * Unified outlined text field — RTL-friendly, consistent shape/colors.
 */
@Composable
fun DfTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    helperText: String? = null,
    errorText: String? = null,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    singleLine: Boolean = true,
    minLines: Int = 1,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    textStyle: TextStyle = AppTypography.body,
    editTransform: ((TextFieldValue, TextFieldValue) -> TextFieldValue)? = null,
) {
    val isError = !errorText.isNullOrBlank()
    val caption = errorText?.takeIf { it.isNotBlank() } ?: helperText
    DfStableOutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        textStyle = textStyle,
        modifier = modifier.fillMaxWidth().heightIn(min = DfComponentSpec.FieldMinHeightDp.dp),
        enabled = enabled,
        readOnly = readOnly,
        singleLine = singleLine,
        minLines = minLines,
        maxLines = maxLines,
        label = label?.let { { Text(it, maxLines = 2, overflow = TextOverflow.Ellipsis) } },
        placeholder = placeholder?.let {
            {
                Text(
                    it,
                    style = AppTypography.bodyDescription,
                    color = DfThemeColors.textSecondary(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        },
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        isError = isError,
        supportingText = caption?.takeIf { it.isNotBlank() }?.let { message ->
            {
                Text(message, style = AppTypography.meta, color = if (isError) DfThemeColors.error() else DfThemeColors.textSecondary())
            }
        },
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        visualTransformation = visualTransformation,
        editTransform = editTransform,
        shape = AppShapes.Field,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = DfThemeColors.primary(),
            unfocusedBorderColor = DfThemeColors.controlOutline(),
            errorBorderColor = DfThemeColors.error(),
            focusedLabelColor = DfThemeColors.primary(),
            unfocusedLabelColor = DfThemeColors.textSecondary(),
            errorLabelColor = DfThemeColors.error(),
            errorCursorColor = DfThemeColors.error(),
            errorTextColor = DfThemeColors.textPrimary(),
            errorContainerColor = DfThemeColors.surface(),
            disabledContainerColor = DfThemeColors.surfaceVariant(),
            disabledTextColor = DfThemeColors.textSecondary(),
            disabledLabelColor = DfThemeColors.textSecondary(),
            cursorColor = DfThemeColors.primary(),
            focusedTextColor = DfThemeColors.textPrimary(),
            unfocusedTextColor = DfThemeColors.textPrimary(),
            focusedContainerColor = DfThemeColors.surface(),
            unfocusedContainerColor = DfThemeColors.surface(),
        ),
    )
}
