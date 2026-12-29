package ir.divarfiling.mobile.core.design.components

/** A short-window policy shared by all scrollable modal forms. */
internal data class SheetViewportPolicy(
    val compactHeader: Boolean,
    val scrollEntireSheet: Boolean,
)

internal fun resolveSheetViewport(
    availableHeightDp: Float,
    fontScale: Float,
    keyboardVisible: Boolean,
    scrollable: Boolean,
): SheetViewportPolicy {
    // Measured height is already inset-aware. Font scale is used only to choose
    // a layout; user-selected accessibility text sizes are never overridden.
    val safeFontScale = fontScale.takeIf { it.isFinite() && it >= 1f } ?: 1f
    val effectiveHeight = availableHeightDp / safeFontScale
    val cramped = effectiveHeight < if (keyboardVisible) 440f else 340f
    return SheetViewportPolicy(
        compactHeader = cramped || keyboardVisible,
        scrollEntireSheet = scrollable && cramped,
    )
}


/** Compose scroll containers must never receive infinite or invalid height constraints. */
internal fun resolveSheetHeightDp(
    availableHeightDp: Float,
    screenHeightDp: Float,
    bodyHeightFraction: Float,
    compactHeader: Boolean,
): Float {
    val screen = screenHeightDp.takeIf { it.isFinite() && it > 0f } ?: 480f
    val fraction = bodyHeightFraction.takeIf { it.isFinite() }?.coerceIn(0.35f, 0.92f) ?: 0.82f
    val available = availableHeightDp.takeIf { it.isFinite() && it >= 0f }
    val preferred = screen * fraction
    return if (available == null) preferred
    else if (compactHeader) available
    else minOf(available, preferred)
}
