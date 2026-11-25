package ir.divarfiling.mobile.feature.filing.components

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.drawable.BitmapDrawable
import android.view.MotionEvent
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

data class MiniMapPoint(
    val latitude: Double,
    val longitude: Double,
    val title: String,
    val subtitle: String = "",
)

@Composable
fun ListingMiniMap(
    latitude: Double,
    longitude: Double,
    title: String,
    modifier: Modifier = Modifier,
    zoom: Double = 16.0,
    additionalPoints: List<MiniMapPoint> = emptyList(),
) {
    var mapView by remember { mutableStateOf<MapView?>(null) }
    val point = remember(latitude, longitude) { GeoPoint(latitude, longitude) }
    var appliedCenter by remember { mutableStateOf<Triple<Double, Double, Double>?>(null) }

    AndroidView(
        modifier = modifier
            .fillMaxWidth()
            .height(220.dp)
            .clip(RoundedCornerShape(16.dp)),
        factory = { ctx ->
            MapView(ctx).apply {
                layoutParams = android.view.ViewGroup.LayoutParams(
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                )
                setTileSource(TileSourceFactory.MAPNIK)
                setMultiTouchControls(true)
                isClickable = true
                isFocusable = true
                controller.setZoom(zoom)
                controller.setCenter(point)
                setOnTouchListener { view, event ->
                    when (event.actionMasked) {
                        MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE ->
                            view.parent?.requestDisallowInterceptTouchEvent(true)
                        MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL ->
                            view.parent?.requestDisallowInterceptTouchEvent(false)
                    }
                    false
                }
                mapView = this
            }
        },
        update = { view ->
            view.overlays.removeAll { it is Marker }
            val overlay = Marker(view).apply {
                position = point
                this.title = title
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                icon = listingMapPinDrawable(view.context)
            }
            additionalPoints.forEach { place ->
                if (place.latitude in -90.0..90.0 && place.longitude in -180.0..180.0) {
                    view.overlays.add(Marker(view).apply {
                        position = GeoPoint(place.latitude, place.longitude)
                        this.title = place.title
                        snippet = place.subtitle
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    })
                }
            }
            view.overlays.add(overlay)
            val center = Triple(latitude, longitude, zoom)
            if (appliedCenter != center) {
                view.controller.setZoom(zoom)
                view.controller.setCenter(point)
                appliedCenter = center
            }
            view.invalidate()
        },
    )
    DisposableEffect(mapView) {
        val activeMap = mapView
        activeMap?.onResume()
        onDispose { activeMap?.onPause(); activeMap?.onDetach() }
    }
}

private fun listingMapPinDrawable(context: android.content.Context): android.graphics.drawable.Drawable {
    val density = context.resources.displayMetrics.density
    val size = (40 * density).toInt()
    val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    val cx = size / 2f
    val cy = size * 0.42f
    val radius = size * 0.28f
    val color = 0xFF5B4FCF.toInt()
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }
    canvas.drawCircle(cx, cy, radius, paint)
    val path = Path().apply {
        moveTo(cx - radius * 0.72f, cy + radius * 0.35f)
        lineTo(cx, size * 0.92f)
        lineTo(cx + radius * 0.72f, cy + radius * 0.35f)
        close()
    }
    canvas.drawPath(path, paint)
    val inner = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = android.graphics.Color.WHITE }
    canvas.drawCircle(cx, cy, radius * 0.38f, inner)
    return BitmapDrawable(context.resources, bmp)
}
