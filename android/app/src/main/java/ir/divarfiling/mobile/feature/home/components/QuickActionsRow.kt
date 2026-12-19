package ir.divarfiling.mobile.feature.home.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.DivarFilingTheme
import ir.divarfiling.mobile.core.design.components.DfDecorImage

data class QuickAction(
    val label: String,
    val onClick: () -> Unit,
    val icon: ImageVector? = null,
    @DrawableRes val iconRes: Int? = null,
    /** Optional semantic icon tint; Unspecified uses the theme primary. */
    val tint: Color = Color.Unspecified,
)

@Composable
fun QuickActionsRow(
    actions: List<QuickAction>,
    modifier: Modifier = Modifier,
) {
    if (actions.isEmpty()) return
    val largeText = LocalDensity.current.fontScale >= 1.3f
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        // Two columns at narrow widths or with accessibility font scaling.
        val columns = if (maxWidth < 340.dp || largeText) 2 else 4
        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
            actions.chunked(columns).forEach { rowActions ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                ) {
                    rowActions.forEach { action ->
                        QuickActionItem(
                            action = action,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    repeat(columns - rowActions.size) {
                        androidx.compose.foundation.layout.Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionItem(
    action: QuickAction,
    modifier: Modifier = Modifier,
) {
    val tint = if (action.tint == Color.Unspecified) DfThemeColors.primary() else action.tint
    Surface(
        onClick = action.onClick,
        modifier = modifier.heightIn(min = 82.dp),
        shape = AppShapes.CardSmall,
        color = DfThemeColors.surface(),
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
        shadowElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(
                horizontal = AppSpacing.xs,
                vertical = AppSpacing.sm,
            ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        ) {
            when {
                action.icon != null -> Icon(
                    imageVector = action.icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(24.dp),
                )
                action.iconRes != null -> DfDecorImage(
                    resId = action.iconRes,
                    size = 24.dp,
                    contentDescription = null,
                )
            }
            Text(
                text = if (action.label == "استخراج جدید") "استخراج" else action.label,
                style = AppTypography.labelSmall,
                color = DfThemeColors.textPrimary(),
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 360)
@Preview(showBackground = true, widthDp = 320)
@Preview(showBackground = true, widthDp = 390, fontScale = 1.4f)
@Preview(showBackground = true, widthDp = 390, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun QuickActionsRowPreview() {
    DivarFilingTheme {
        QuickActionsRow(
            actions = listOf(
                QuickAction("استخراج جدید", {}, icon = DfIcons.Sparkles),
                QuickAction("فایلینگ", {}, icon = DfIcons.Folder, tint = Color(0xFFE0A52C)),
                QuickAction("ملک جدید", {}, icon = DfIcons.Building),
                QuickAction("مخاطب جدید", {}, icon = DfIcons.UserPlus),
            ),
            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
        )
    }
}
