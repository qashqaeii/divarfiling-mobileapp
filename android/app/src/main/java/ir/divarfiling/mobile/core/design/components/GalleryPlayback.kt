package ir.divarfiling.mobile.core.design.components

internal object GalleryPlayback {
    const val INTERVAL_MILLIS = 2_000L

    fun adjacent(current: Int, step: Int, count: Int): Int =
        if (count <= 1) 0 else Math.floorMod(current.coerceIn(0, count - 1) + step, count)
}
