package ir.divarfiling.mobile.feature.contracts

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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

/** Readable primary action shared by list, wizard, and contract detail flows. */
@Composable
internal fun ContractPremiumButton(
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
        contentPadding = PaddingValues(horizontal = AppSpacing.sm),
        colors = ButtonDefaults.buttonColors(
            containerColor = DfThemeColors.primary(),
            contentColor = Color.White,
            disabledContainerColor = DfThemeColors.surfaceVariant(),
            disabledContentColor = DfThemeColors.textMuted(),
        ),
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = DfThemeColors.primary(),
                strokeWidth = 2.dp,
            )
        } else {
            Text(
                text,
                style = AppTypography.button,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
