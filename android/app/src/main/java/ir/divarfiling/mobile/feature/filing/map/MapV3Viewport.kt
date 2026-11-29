package ir.divarfiling.mobile.feature.filing.map

import ir.divarfiling.mobile.core.network.MapCellV3
import ir.divarfiling.mobile.core.network.MapPointV3
import ir.divarfiling.mobile.core.network.MapSellerCountsV3
import kotlin.math.roundToLong
import kotlin.math.abs
import kotlin.math.max

internal data class ViewportRequestKey(val camera: List<Long>, val filters: Map<String,String>, val page: Int?)
internal fun viewportRequestKey(v: MapViewportState, filters: Map<String,String>, page: Int?): ViewportRequestKey? {
    if (runCatching { v.toV3QueryParams() }.isFailure || !v.centerLat.isFinite() || !v.centerLon.isFinite()) return null
    val camera=if(geoFromQuery(filters["geo_shape"])!=null) listOf(v.zoom.toInt().toLong())
        else listOf(v.south,v.west,v.north,v.east).map { (it*1e6).roundToLong() } + v.zoom.toInt().toLong()
    return ViewportRequestKey(camera,
        filters.filterKeys { it !in setOf("bbox","zoom","page_points") }.toSortedMap(),page)
}
internal fun encodeMapCamera(v: MapViewportState) = doubleArrayOf(v.north,v.south,v.east,v.west,v.zoom,v.centerLat,v.centerLon)
internal fun restoreMapCamera(raw: DoubleArray?): MapViewportState? {
    if (raw == null || raw.size != 7 || raw.any { !it.isFinite() }) return null
    val v=MapViewportState(raw[0],raw[1],raw[2],raw[3],raw[4],raw[5],raw[6])
    return v.takeIf { viewportRequestKey(it,emptyMap(),null)!=null && it.centerLat in -85.0..85.0 && it.centerLon in -180.0..180.0 }
}
internal fun validMapPoint(p: MapPointV3) = p.id > 0 && p.lat.isFinite() && p.lng.isFinite() &&
    p.lat in -85.0..85.0 && p.lng in -180.0..180.0
internal fun validMapCell(c: MapCellV3) = c.count > 0 && c.lat.isFinite() && c.lng.isFinite() &&
    c.lat in -85.0..85.0 && c.lng in -180.0..180.0
internal fun sellerParts(c: MapSellerCountsV3): List<Int> =
    listOf(c.genuineCount,c.consultantCount,c.disguisedCount,c.unknownCount).map { it.coerceAtLeast(0) }
internal fun mapSellerLabel(signal:String?)=when(signal){
    "genuine_personal"->"مالک احتمالی"
    "consultant"->"مشاور"
    "disguised_consultant"->"مشاور پنهان احتمالی"
    else->"نامشخص"
}

/** Ignore pixel-scale native layout/scroll noise, not deliberate panning or zooming. */
internal fun sameStableViewport(previous:MapViewportState?,next:MapViewportState,fixedSelection:Boolean):Boolean{
    if(previous==null||previous.zoom.toInt()!=next.zoom.toInt())return false
    if(fixedSelection)return true
    val latTolerance=max((previous.north-previous.south)*.018,1e-7)
    val lonTolerance=max((previous.east-previous.west)*.018,1e-7)
    return abs(previous.north-next.north)<=latTolerance&&abs(previous.south-next.south)<=latTolerance&&
        abs(previous.east-next.east)<=lonTolerance&&abs(previous.west-next.west)<=lonTolerance
}
