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
    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        modifier = modifier.heightIn(min = 52.dp),
        shape = AppShapes.Button,
        colors = ButtonDefaults.buttonColors(
            containerColor = DfThemeColors.primary(),
            contentColor = Color.White,
            disabledContainerColor = DfThemeColors.surfaceVariant(),
            disabledContentColor = DfThemeColors.textMuted(),
        ),
        contentPadding = PaddingValues(horizontal = AppSpacing.sm, vertical = AppSpacing.xs),
    ) {
        if (loading) {
            CircularProgressIndicator(
                strokeWidth = 2.dp,
                modifier = Modifier.heightIn(min = 20.dp),
                color = DfThemeColors.primary(),
            )
        } else {
            Text(
                text,
                style = AppTypography.button,
                color = if (enabled && !loading) Color.White else DfThemeColors.textMuted(),
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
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
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
    ) {
        DealsSolidButton(
            text = primaryText,
            onClick = onPrimary,
            enabled = primaryEnabled,
            loading = isSubmitting,
            modifier = Modifier.weight(1f),
        )
        OutlinedButton(
            onClick = onSecondary,
            enabled = !isSubmitting,
            modifier = Modifier.weight(0.55f).heightIn(min = 52.dp),
            shape = AppShapes.Button,
            contentPadding = PaddingValues(horizontal = AppSpacing.xs),
        ) {
            Text(
                secondaryText,
                style = AppTypography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = if (!isSubmitting) DfThemeColors.primary()
                    else DfThemeColors.textMuted(),
                maxLines = 1,
            )
        }
    }
}
