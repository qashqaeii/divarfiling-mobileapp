package ir.divarfiling.mobile.feature.crm.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfThemeColors

/** Opaque primary button: do not use fading glass gradients under white text. */
@Composable
fun DealsSolidButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
) {
    ir.divarfiling.mobile.core.design.components.DfUnifiedButton(text, onClick, modifier, enabled = enabled, loading = loading)
}

/** Used by create, edit, and pipeline sheets. Insets are owned by DfSheetFooter. */
@Composable
fun DealsSheetActions(
    primaryText: String,
    onPrimary: () -> Unit,
    onSecondary: () -> Unit,
    primaryEnabled: Boolean = true,
    isSubmitting: Boolean = false,
    secondaryText: String = "انصراف",
) {
    ir.divarfiling.mobile.core.design.components.DfUnifiedSheetActions(primaryText, onPrimary, primaryEnabled = primaryEnabled,
        isSubmitting = isSubmitting, secondaryText = secondaryText, onSecondary = onSecondary)
}
