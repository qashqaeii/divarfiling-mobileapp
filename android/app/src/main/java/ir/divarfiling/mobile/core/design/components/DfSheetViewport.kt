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
    val effectiveHeight = availableHeightDp / fontScale.coerceAtLeast(1f)
    val cramped = effectiveHeight < if (keyboardVisible) 440f else 340f
    return SheetViewportPolicy(
        compactHeader = cramped || keyboardVisible,
        scrollEntireSheet = scrollable && cramped,
    )
}
