package ir.divarfiling.mobile.core.design

/**
 * Design system constants — single source for shared component dimensions; [AppShapes] consumes these radii.
 * Prefer AppShapes / AppElevations / AppSpacing in new code.
 */
object DfComponentSpec {
    const val CardCornerRadius = 12
    const val HeroCornerRadius = 24
    const val ChipCornerRadius = 10
    const val ButtonCornerRadius = 12
    const val FieldCornerRadius = 12
    const val NavElevation = 6
    const val MinTouchTargetDp = 48
    const val PrimaryButtonMinHeightDp = MinTouchTargetDp
    const val CompactButtonMinHeightDp = MinTouchTargetDp
    const val FieldMinHeightDp = 56
}
