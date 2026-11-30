package ir.divarfiling.mobile.feature.filing.insights

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.doOnLayout
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.network.GeoCellV2
import ir.divarfiling.mobile.feature.filing.components.FilingChrome
import ir.divarfiling.mobile.feature.filing.map.ComposeOwnedMapView
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.overlay.Polygon

/** Same native map lifecycle and free base tiles as the dataset map. Cells retain
 * the analysis response geometry and privacy rules, not viewport map filters. */
@Composable
internal fun GeoAnalysisNativeMap(cells: List<GeoCellV2>, layer: AtlasLayer, selectedId: String?,
    onSelect: (String) -> Unit, modifier: Modifier = Modifier) {
    val valid = remember(cells) { cells.filter(::validGeoCell).filter {
        it.bounds[0][0] >= -85.0 && it.bounds[1][0] <= 85.0
    } }
    if (valid.isEmpty()) {
        Text("مختصات قابل نمایش روی نقشه نیست.", style = AppTypography.bodyDescription)
        return
    }
    val callback by rememberUpdatedState(onSelect)
    val accent = DfThemeColors.primary()
    val neutral = 0xFF94A3B8.toInt()
    val values = remember(valid, layer) { valid.mapNotNull { atlasValue(it, layer) } }
    val lo = values.minOrNull()
    val hi = values.maxOrNull()
    Column {
        key(valid) {
            AndroidView(modifier = modifier.clip(FilingChrome.shapeSmall), factory = { context ->
                ComposeOwnedMapView(context).apply {
                    setTileSource(TileSourceFactory.MAPNIK)
                    zoomController.setVisibility(CustomZoomButtonsController.Visibility.SHOW_AND_FADEOUT)
                    setMultiTouchControls(true)
                    setHorizontalMapRepetitionEnabled(false)
                    setVerticalMapRepetitionEnabled(false)
                    minZoomLevel = 4.0
                    maxZoomLevel = 19.0
                    val south = valid.minOf { it.bounds[0][0] }
                    val north = valid.maxOf { it.bounds[1][0] }
                    val west = valid.minOf { it.bounds[0][1] }
                    val east = valid.maxOf { it.bounds[1][1] }
                    controller.setCenter(GeoPoint((south+north)/2,(west+east)/2))
                    controller.setZoom(13.0)
                    doOnLayout {
                        if (!isReleased) {
                            val latPad = ((north-south)*.08).coerceAtLeast(.0005)
                            val lonPad = ((east-west)*.08).coerceAtLeast(.0005)
                            zoomToBoundingBox(BoundingBox((north+latPad).coerceAtMost(85.0),
                                (east+lonPad).coerceAtMost(180.0),(south-latPad).coerceAtLeast(-85.0),
                                (west-lonPad).coerceAtLeast(-180.0)),false,24)
                        }
                    }
                }
            }, onReset = null, onRelease = { it.release() }, update = { map ->
                if (!map.isReleased) {
                    map.overlays.clear()
                    val density = map.resources.displayMetrics.density
                    valid.forEach { cell ->
                        val value = atlasValue(cell, layer)
                        val fraction = if(value==null || lo==null || hi==null) 0f else if(lo==hi) .7f
                            else ((value-lo)/(hi-lo)).coerceIn(0.0,1.0).toFloat()
                        val color = if(value==null) neutral else accent.toArgb()
                        val alpha = if(value==null) 0x38 else (70 + 150*fraction).toInt()
                        val south=cell.bounds[0][0]; val west=cell.bounds[0][1]
                        val north=cell.bounds[1][0]; val east=cell.bounds[1][1]
                        map.overlays.add(Polygon(map).apply {
                            setPoints(listOf(GeoPoint(north,west),GeoPoint(north,east),GeoPoint(south,east),GeoPoint(south,west),GeoPoint(north,west)))
                            fillPaint.color=(color and 0x00FFFFFF) or (alpha shl 24)
                            outlinePaint.color=if(cell.id==selectedId) accent.toArgb() else (color and 0x00FFFFFF) or 0x88000000.toInt()
                            outlinePaint.strokeWidth=(if(cell.id==selectedId) 2.5f else .7f)*density
                            setOnClickListener { _,_,_ -> callback(cell.id); true }
                        })
                    }
                    map.invalidate()
                }
            })
        }
        Text("© OpenStreetMap contributors", style = AppTypography.meta, color = DfThemeColors.textSecondary())
    }
}
