package ir.divarfiling.mobile.feature.filing.map

data class MapViewportState(
    val north: Double,
    val south: Double,
    val east: Double,
    val west: Double,
    val zoom: Double,
    val centerLat: Double,
    val centerLon: Double,
) {
    /** V3 bbox order is south, west, north, east. Legacy CRM maps keep their old query. */
    fun toV3QueryParams(): Map<String, String> {
        require(listOf(south, west, north, east, zoom).all { it.isFinite() })
        require(south >= -90 && north <= 90 && south < north)
        require(west >= -180 && east <= 180 && west < east)
        require(zoom in 0.0..22.0)
        return mapOf("bbox" to listOf(south, west, north, east).joinToString(","),
            "zoom" to zoom.toInt().toString())
    }

    fun toQueryParams(): Map<String, String> = mapOf(
        "north" to north.toString(),
        "south" to south.toString(),
        "east" to east.toString(),
        "west" to west.toString(),
    )
}

object ViewportLoadGate {
    private const val MIN_LAT_LNG_DELTA = 0.015
    private const val MIN_ZOOM_DELTA = 0.35

    fun shouldFetch(previous: MapViewportState?, next: MapViewportState): Boolean {
        if (previous == null) return true
        if (kotlin.math.abs(previous.zoom - next.zoom) >= MIN_ZOOM_DELTA) return true
        val latSpan = kotlin.math.abs(previous.north - previous.south)
        val lngSpan = kotlin.math.abs(previous.east - previous.west)
        val minMove = kotlin.math.max(MIN_LAT_LNG_DELTA, kotlin.math.min(latSpan, lngSpan) * 0.12)
        val latMoved = kotlin.math.abs(previous.centerLat - next.centerLat)
        val lngMoved = kotlin.math.abs(previous.centerLon - next.centerLon)
        return latMoved >= minMove || lngMoved >= minMove
    }
}

fun isStaleMapResponse(requestId: Int, currentGeneration: Int): Boolean =
    requestId != currentGeneration

object FilingDatasetSelectionLabels {
    fun toolbarLabel(selectedCount: Int, toPersianDigits: (String) -> String): String {
        return if (selectedCount <= 0) {
            "همه فایل‌ها"
        } else {
            "${toPersianDigits(selectedCount.toString())} فایل انتخاب شده"
        }
    }

    fun sheetSelectedCount(selectedCount: Int, toPersianDigits: (String) -> String): String {
        return if (selectedCount <= 0) {
            "همه فایل‌ها"
        } else {
            "${toPersianDigits(selectedCount.toString())} فایل انتخاب شده"
        }
    }
}
