package ir.divarfiling.mobile.feature.filing.map

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.drawable.BitmapDrawable
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import ir.divarfiling.mobile.core.network.AgencyMapPoint
import org.osmdroid.events.MapListener
import org.osmdroid.events.ScrollEvent
import org.osmdroid.events.ZoomEvent
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.overlay.Marker
import kotlin.math.*

/** Pure world-pixel grid; independent of camera pan, never mutates source coordinates. */
internal fun agencyMapClusters(points: List<AgencyMapPoint>, zoom: Double, cell: Double = 60.0): List<List<AgencyMapPoint>> {
    val world = 256.0 * 2.0.pow(zoom.coerceIn(2.0, 19.0))
    return points.filter { it.lat.isFinite() && it.lng.isFinite() && it.lat in -85.0..85.0 && it.lng in -180.0..180.0 }
        .groupBy {
            val x = (it.lng + 180.0) / 360.0 * world
            val rad = Math.toRadians(it.lat)
            val y = (1.0 - ln(tan(rad) + 1.0 / cos(rad)) / Math.PI) / 2.0 * world
            floor(x / cell).toLong() to floor(y / cell).toLong()
        }.values.toList()
}

@Composable
internal fun AgencyClusterMap(points: List<AgencyMapPoint>, density: Boolean, selectedIds: Set<Long>,
    zoomAction: Pair<Int, String>, onSelect: (List<AgencyMapPoint>) -> Unit, modifier: Modifier = Modifier, mode: String = "points") {
    val latestPoints by rememberUpdatedState(points)
    val latestDensity by rememberUpdatedState(density)
    val latestMode by rememberUpdatedState(mode)
    val latestSelected by rememberUpdatedState(selectedIds)
    val latestSelect by rememberUpdatedState(onSelect)
    var fitted by remember { mutableStateOf<List<Long>?>(null) }
    var handledAction by remember { mutableIntStateOf(0) }

    fun fit(view: ComposeOwnedMapView) {
        val coords = latestPoints.map { GeoPoint(it.lat,it.lng) }.distinctBy { it.latitude to it.longitude }
        if (coords.size == 1) {
            view.controller.setCenter(coords.first())
            view.controller.setZoom(13.0)
        } else if (coords.size > 1) {
            view.zoomToBoundingBox(BoundingBox.fromGeoPoints(coords), false, 80)
            if (view.zoomLevelDouble > 14.0) view.controller.setZoom(14.0)
        } else {
            view.controller.setCenter(GeoPoint(32.0,53.0))
            view.controller.setZoom(5.5)
        }
    }

    fun draw(view: ComposeOwnedMapView) {
        if (view.isReleased) return
        view.overlays.removeAll { it is Marker }
        val zoom = view.zoomLevelDouble
        val clusters = agencyMapClusters(latestPoints,zoom,if(latestDensity) 90.0 else 60.0)
        val maxCount = clusters.maxOfOrNull { it.size } ?: 1
        val values = latestPoints.mapNotNull { it.metrics[latestMode]?.takeIf(Double::isFinite) }
        val low = values.minOrNull() ?: 0.0
        val high = values.maxOrNull() ?: 0.0
        val icons = mutableMapOf<String,BitmapDrawable>()
        clusters.forEach { rows ->
            val highlighted = rows.any { it.itemId in latestSelected }
            val color = if (latestDensity) {
                val ratio = rows.size.toDouble()/maxCount
                when { ratio > .66 -> 0xFFDC2626.toInt(); ratio > .33 -> 0xFFF59E0B.toInt(); else -> 0xFFFACC15.toInt() }
            } else if (rows.size > 1) 0xFF334155.toInt() else if (latestMode != "points") agencyMetricColor(rows.first(), latestMode, low, high) else if (rows.first().color == "#0d9488") 0xFF0D9488.toInt() else 0xFF2563EB.toInt()
            val key = "${rows.size}:$color:$highlighted:${latestDensity}"
            val marker = Marker(view).apply {
                position = GeoPoint(rows.map { it.lat }.average(), rows.map { it.lng }.average())
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                icon = icons.getOrPut(key) {
                    val dp = view.resources.displayMetrics.density
                    val sizeDp: Double = when {
                        latestDensity -> 44.0 + 20.0 * sqrt(rows.size.toDouble() / maxCount)
                        highlighted -> 42.0
                        rows.size > 1 -> 38.0
                        else -> 27.0
                    }
                    val size = (sizeDp * dp.toDouble()).toInt().coerceAtLeast(1)
                    val bitmap = Bitmap.createBitmap(size,size,Bitmap.Config.ARGB_8888)
                    val canvas = Canvas(bitmap)
                    val center = size/2f
                    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color; alpha = if(latestDensity) 150 else 255 }
                    canvas.drawCircle(center,center,center-2*dp,paint)
                    paint.color = Color.WHITE; paint.alpha = 255; paint.style = Paint.Style.STROKE; paint.strokeWidth = (if(highlighted) 3 else 2)*dp
                    canvas.drawCircle(center,center,center-2*dp,paint)
                    paint.style = Paint.Style.FILL
                    if(rows.size>1 || latestDensity) {
                        paint.textAlign = Paint.Align.CENTER; paint.textSize = 12*dp; paint.isFakeBoldText = true
                        canvas.drawText(rows.size.toString(),center,center-(paint.ascent()+paint.descent())/2,paint)
                    } else canvas.drawCircle(center,center,3*dp,paint)
                    BitmapDrawable(view.resources,bitmap)
                }
                setOnMarkerClickListener { _, _ ->
                    val same = rows.all { it.lat == rows.first().lat && it.lng == rows.first().lng }
                    if (!latestDensity && rows.size>1 && !same && zoom<16.0) {
                        view.controller.animateTo(position)
                        view.controller.setZoom((zoom+2).coerceAtMost(16.0))
                    } else latestSelect(rows)
                    true
                }
            }
            view.overlays.add(marker)
        }
        view.invalidate()
    }
    AndroidView(modifier = modifier, factory = { ctx ->
        ComposeOwnedMapView(ctx).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            minZoomLevel = 3.0
            maxZoomLevel = 18.0
            controller.setCenter(GeoPoint(32.0,53.0))
            controller.setZoom(5.5)
            addMapListener(object: MapListener {
                override fun onScroll(event: ScrollEvent?) = false
                override fun onZoom(event: ZoomEvent?): Boolean { draw(this@apply); return false }
            })
            setOnTouchListener { v,event ->
                when(event.actionMasked) {
                    android.view.MotionEvent.ACTION_DOWN, android.view.MotionEvent.ACTION_POINTER_DOWN -> v.parent?.requestDisallowInterceptTouchEvent(true)
                    android.view.MotionEvent.ACTION_UP, android.view.MotionEvent.ACTION_CANCEL -> v.parent?.requestDisallowInterceptTouchEvent(false)
                }
                false
            }
        }
    }, onReset = null, onRelease = { it.release() }, update = { view ->
        if (!view.isReleased) {
            val key = points.map { it.itemId }
            if (fitted != key) {
                fitted = key
                view.post { if (!view.isReleased) { fit(view); draw(view) } }
            }
            if(handledAction != zoomAction.first) {
                handledAction = zoomAction.first
                when(zoomAction.second) { "in" -> view.controller.zoomIn(); "out" -> view.controller.zoomOut(); "fit" -> fit(view) }
            }
            draw(view)
        }
    })
}

internal fun agencyMetricColor(p: AgencyMapPoint, mode: String, low: Double, high: Double): Int {
    if (mode == "ownership") return if(p.mine) 0xFF7C3AED.toInt() else 0xFF0D9488.toInt()
    if (mode == "availability") return when(p.availability) {
        "available" -> 0xFF16A34A.toInt()
        "unavailable" -> 0xFFDC2626.toInt()
        "unknown" -> 0xFFD97706.toInt()
        else -> 0xFF64748B.toInt()
    }
    val v = p.metrics[mode]?.takeIf { it.isFinite() } ?: return 0xFF94A3B8.toInt()
    if(mode in setOf("parking","elevator","storage","fresh7")) return if(v>0) 0xFF16A34A.toInt() else 0xFF64748B.toInt()
    val colors = listOf(0xFF2563EB,0xFF0D9488,0xFFEAB308,0xFFEA580C,0xFFDC2626)
    return colors[if(high<=low) 2 else (((v-low)/(high-low)*5).toInt().coerceIn(0,4))].toInt()
}
