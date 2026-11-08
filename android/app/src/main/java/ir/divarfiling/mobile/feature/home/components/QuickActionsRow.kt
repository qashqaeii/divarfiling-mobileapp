package ir.divarfiling.mobile.feature.home.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.DivarFilingTheme
import ir.divarfiling.mobile.core.design.components.DfDecorImage
import ir.divarfiling.mobile.core.design.components.dfReveal
import ir.divarfiling.mobile.core.design.components.rememberDfPressScale
import ir.divarfiling.mobile.core.design.components.rememberDfReveal

data class QuickAction(
    val label: String,
    val onClick: () -> Unit,
    val icon: ImageVector? = null,
    @DrawableRes val iconRes: Int? = null,
    /** Kept for call-site compatibility; icons use a unified premium tint. */
    val tint: Color = Color.Unspecified,
)

@Composable
fun QuickActionsRow(
    actions: List<QuickAction>,
    modifier: Modifier = Modifier,
) {
    val rows = actions.chunked(2)
    val iconTint = DfThemeColors.primary()
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.cardGap),
    ) {
        rows.forEachIndexed { rowIndex, rowActions ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.cardGap),
            ) {
                rowActions.forEachIndexed { colIndex, action ->
                    QuickActionItem(
                        action = action,
                        iconTint = iconTint,
                        entranceIndex = rowIndex * 2 + colIndex,
                        modifier = Modifier.weight(1f),
                    )
                }
                if (rowActions.size == 1) {
                    Box(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuickActionItem(
    action: QuickAction,
    iconTint: Color,
    entranceIndex: Int,
    modifier: Modifier = Modifier,
) {
    val reveal = rememberDfReveal(index = entranceIndex)
    val interaction = remember { MutableInteractionSource() }
    val pressScale = rememberDfPressScale(interaction)
    Surface(
        onClick = action.onClick,
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .dfReveal(reveal)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            },
        shape = HomeChrome.shapeSmall,
        color = HomeChrome.surface(),
        border = HomeChrome.border(),
        shadowElevation = HomeChrome.elevation,
        interactionSource = interaction,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(
                        color = iconTint.copy(alpha = 0.10f),
                        shape = RoundedCornerShape(10.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                when {
                    action.icon != null -> Icon(
                        imageVector = action.icon,
                        contentDescription = action.label,
                        tint = iconTint,
                        modifier = Modifier.size(17.dp),
                    )
                    action.iconRes != null -> DfDecorImage(
                        resId = action.iconRes,
                        size = 17.dp,
                        contentDescription = action.label,
                    )
                }
            }
            Text(
                text = action.label,
                style = AppTypography.labelLarge,
                color = DfThemeColors.textPrimary(),
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun QuickActionsRowPreview() {
    DivarFilingTheme {
        QuickActionsRow(
            actions = listOf(
                QuickAction("استخراج جدید", {}, icon = DfIcons.Sparkles),
                QuickAction("فایلینگ", {}, icon = DfIcons.Folder),
                QuickAction("فایل شخصی", {}, icon = DfIcons.Building),
                QuickAction("مخاطب جدید", {}, icon = DfIcons.UserPlus),
            ),
            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
        )
    }
}
