package ir.divarfiling.mobile.feature.crm.components

/**
 * Hysteresis for list chrome. Input is consumed vertical movement (pixels),
 * negative when moving deeper into the list. This policy never consumes scroll.
 */
internal class PropertyHeaderScrollPolicy(private val threshold: Float) {
    private var expanded = true
    private var distance = 0f

    init { require(threshold > 0f) }

    fun expand(): Boolean {
        expanded = true
        distance = 0f
        return expanded
    }

    fun onScroll(delta: Float, atTop: Boolean): Boolean {
        if (atTop) return expand()
        if (delta == 0f) return expanded

        val movingTowardToggle = if (expanded) delta < 0f else delta > 0f
        if (!movingTowardToggle) {
            distance = 0f
            return expanded
        }

        distance += kotlin.math.abs(delta)
        if (distance >= threshold) {
            expanded = !expanded
            distance = 0f
        }
        return expanded
    }
}
