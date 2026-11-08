package ir.divarfiling.mobile.feature.home.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppElevations
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.DfThemeColors

/**
 * Shared Quiet Luxury chrome for Home — one border, one elevation language.
 */
object HomeChrome {
    val shape: Shape = AppShapes.Card
    val shapeSmall: Shape = AppShapes.CardSmall
    val elevation: Dp = AppElevations.subtle
    val elevationRaised: Dp = AppElevations.card

    @Composable
    fun border(emphasized: Boolean = false): BorderStroke {
        val base = DfThemeColors.outlineSubtle()
        return BorderStroke(
            width = 1.dp,
            color = if (emphasized) {
                DfThemeColors.primary().copy(alpha = 0.22f)
            } else {
                base.copy(alpha = if (DfThemeColors.isDark()) 0.55f else 0.72f)
            },
        )
    }

    @Composable
    fun surface(): Color = DfThemeColors.surface().copy(
        alpha = if (DfThemeColors.isDark()) 0.92f else 0.96f,
    )
}
