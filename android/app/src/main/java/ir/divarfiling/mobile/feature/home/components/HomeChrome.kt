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
        return BorderStroke(1.dp, DfThemeColors.cardOutline(emphasized))
    }

    @Composable
    fun surface(): Color = DfThemeColors.workspaceCardSurface()
}
