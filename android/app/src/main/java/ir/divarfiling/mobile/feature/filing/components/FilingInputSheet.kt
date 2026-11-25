package ir.divarfiling.mobile.feature.filing.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.components.DfModalBottomSheet
import ir.divarfiling.mobile.core.design.components.DfSheetActions
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold
import ir.divarfiling.mobile.core.design.components.DfTextField

/**
 * مودال ورودی پریمیوم فایلینگ — جایگزینی AlertDialogهای متنی.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilingInputSheet(
    visible: Boolean,
    title: String,
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    sectionLabel: String? = "فایلینگ",
    icon: ImageVector? = null,
    placeholder: String? = null,
    helperText: String? = null,
    confirmEnabled: Boolean = true,
    isSubmitting: Boolean = false,
    cancelText: String = "انصراف",
) {
    if (!visible) return
    val focusManager = LocalFocusManager.current

    DfModalBottomSheet(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        modifier = modifier,
        dismissOnScrimOrSwipe = !isSubmitting,
    ) {
        DfSheetScaffold(
            title = title,
            subtitle = subtitle,
            sectionLabel = sectionLabel,
            icon = icon,
            onClose = if (isSubmitting) null else onDismiss,
            scrollable = true,
            compactContent = true,
            bodyHeightFraction = 0.82f,
            footer = {
                DfSheetActions(
                    primaryText = confirmText,
                    onPrimary = {
                        if (confirmEnabled && value.isNotBlank() && !isSubmitting) {
                            focusManager.clearFocus()
                            onConfirm()
                        }
                    },
                    primaryEnabled = confirmEnabled && value.isNotBlank() && !isSubmitting,
                    isSubmitting = isSubmitting,
                    secondaryText = cancelText,
                    onSecondary = { if (!isSubmitting) onDismiss() },
                )
            },
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            ) {
                DfTextField(
                    value = value,
                    onValueChange = onValueChange,
                    label = label,
                    placeholder = placeholder,
                    helperText = helperText,
                    enabled = !isSubmitting,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            if (confirmEnabled && value.isNotBlank() && !isSubmitting) {
                                focusManager.clearFocus()
                                onConfirm()
                            }
                        },
                    ),
                )
            }
        }
    }
}
