package ir.divarfiling.mobile.feature.filing.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppColors
import ir.divarfiling.mobile.core.design.AppElevations
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DivarFilingTheme
import ir.divarfiling.mobile.core.design.components.rememberDfPressScale
import ir.divarfiling.mobile.core.design.components.rememberDfReveal
import ir.divarfiling.mobile.core.design.components.dfReveal

/**
 * Quiet Luxury CTA for Filing hub — restrained glow, crisp type, soft press.
 */
@Composable
fun FilingExtractFab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressScale = rememberDfPressScale(interaction)
    val reveal = rememberDfReveal(index = 2, offsetY = 10f, initialScale = 0.96f)
    val shape = RoundedCornerShape(18.dp)
    val gradient = Brush.linearGradient(
        listOf(
            AppColors.PurpleGradientStart,
            AppColors.Purple,
            AppColors.PurpleDark,
        ),
    )

    Surface(
        onClick = onClick,
        modifier = modifier
            .dfReveal(reveal)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .shadow(
                elevation = AppElevations.floating,
                shape = shape,
                ambientColor = AppColors.Purple.copy(alpha = 0.28f),
                spotColor = AppColors.Purple.copy(alpha = 0.38f),
            )
            .semantics {
                contentDescription = "استخراج جدید"
                role = Role.Button
            },
        shape = shape,
        color = Color.Transparent,
        shadowElevation = 0.dp,
        interactionSource = interaction,
    ) {
        Row(
            modifier = Modifier
                .defaultMinSize(minHeight = 52.dp)
                .background(gradient, shape)
                .border(1.dp, Color.White.copy(alpha = 0.18f), shape)
                .padding(start = 12.dp, end = 18.dp, top = 10.dp, bottom = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .background(Color.White.copy(alpha = 0.16f), CircleShape)
                    .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = DfIcons.Sparkles,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp),
                )
            }
            Text(
                text = "استخراج جدید",
                style = AppTypography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun FilingExtractFabPreview() {
    DivarFilingTheme {
        Box(modifier = Modifier.padding(24.dp)) {
            FilingExtractFab(onClick = {})
        }
    }
}
