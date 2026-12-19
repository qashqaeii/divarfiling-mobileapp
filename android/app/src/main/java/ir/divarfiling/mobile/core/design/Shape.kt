package ir.divarfiling.mobile.core.design

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

object AppShapes {
    val Card = RoundedCornerShape(DfComponentSpec.CardCornerRadius.dp)
    val CardSmall = Card
    val Button = RoundedCornerShape(DfComponentSpec.ButtonCornerRadius.dp)
    val ButtonPill = RoundedCornerShape(24.dp)
    val Field = RoundedCornerShape(DfComponentSpec.FieldCornerRadius.dp)
    val Chip = RoundedCornerShape(DfComponentSpec.ChipCornerRadius.dp)
    val Avatar = RoundedCornerShape(50)
    val Hero = RoundedCornerShape(DfComponentSpec.HeroCornerRadius.dp)
    val BottomNav = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    val StatCard = Card
    val ListingCard = Card
    val IconContainer = RoundedCornerShape(12.dp)
    /** Glass reserved for nav / primary CTA / sheet overlays — matches Card radius. */
    val Glass = Card
    val GlassSmall = CardSmall
    val Sheet = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    val Banner = RoundedCornerShape(12.dp)
}

typealias DfShapes = AppShapes
