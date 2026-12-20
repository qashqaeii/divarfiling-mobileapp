package ir.divarfiling.mobile.feature.filing.map

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import android.view.ViewOutlineProvider
import org.osmdroid.views.CustomZoomButtonsController
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.doOnLayout
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.network.*
import org.osmdroid.events.MapListener
import org.osmdroid.events.ScrollEvent
import org.osmdroid.events.ZoomEvent
import org.osmdroid.tileprovider.tilesource.ITileSource
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polygon
import org.osmdroid.views.overlay.Polyline
import org.osmdroid.views.overlay.Overlay
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.events.MapEventsReceiver
import java.text.NumberFormat
import java.util.Locale

internal class V3CameraControl {
    var view: ComposeOwnedMapView? = null
    var rendered: DatasetMapV3? = null
    var initialized = false
    var pendingViewport:Runnable?=null
    var appliedTileSource:ITileSource?=null
    var renderedGeometry: GeoDraft? = null
    var renderedDrawing = false
    var renderedHighlight:Long?=null
    var selectionOverlay:Marker?=null
    fun focusPoint(point:MapPointV3){view?.takeUnless{it.isReleased}?.let{map->map.post{
        if(!map.isReleased){
            if(map.zoomLevelDouble<15.0)map.controller.setZoom(15.0)
            map.controller.animateTo(GeoPoint(point.lat,point.lng))
        }
    }}}
    val dataOverlays=mutableListOf<Overlay>()
    val geometryOverlays=mutableListOf<Overlay>()
    fun zoomBy(delta: Double) {
        view?.takeUnless{it.isReleased}?.let{it.controller.setZoom((it.zoomLevelDouble+delta).coerceIn(4.0,21.0))}
    }
    fun focus(cell: MapCellV3) {
        view?.takeUnless{it.isReleased}?.let{
            it.controller.setCenter(GeoPoint(cell.lat,cell.lng))
            it.controller.setZoom((it.zoomLevelDouble+2).coerceAtMost(21.0))
        }
    }
    fun fit(bootstrap: MapBootstrapV3) {
        val v=view?.takeUnless{it.isReleased} ?: return
        val b=bootstrap.bounds
        if(b.size!=2)return
        val south=b[0][0];val west=b[0][1];val north=b[1][0];val east=b[1][1]
        if(north-south<.0005 && east-west<.0005){
            v.controller.setCenter(GeoPoint((north+south)/2,(east+west)/2))
            v.controller.setZoom(16.0)
        }else{
            val latPad=((north-south)*.04).coerceAtLeast(.001)
            val lonPad=((east-west)*.04).coerceAtLeast(.001)
            v.zoomToBoundingBox(BoundingBox((north+latPad).coerceAtMost(85.0),(east+lonPad).coerceAtMost(180.0),
                (south-latPad).coerceAtLeast(-85.0),(west-lonPad).coerceAtLeast(-180.0)),false,32)
        }
    }
}

private val sellerColors=intArrayOf(0xFF10B981.toInt(),0xFF2563EB.toInt(),0xFFF59E0B.toInt(),0xFF64748B.toInt())
private fun pointColor(signal:String?)=when(signal){
    "genuine_personal"->sellerColors[0];"consultant"->sellerColors[1];"disguised_consultant"->sellerColors[2];else->sellerColors[3]
}
private fun compactPrice(n:Double):String{
    val (scale,suffix)=when{n>=1e9->1e9 to "میلیارد";n>=1e6->1e6 to "میلیون";else->1.0 to ""}
    return DateUtils.toPersianDigits(NumberFormat.getNumberInstance(Locale.US).apply{maximumFractionDigits=1}.format(n/scale))+" "+suffix
}
private fun pointBadge(ctx:Context, color:Int, label:String?):Drawable{
    val d=ctx.resources.displayMetrics.density
    val width=((if(label==null)28 else 84)*d).toInt().coerceAtLeast(1)
    val height=((if(label==null)28 else 36)*d).toInt().coerceAtLeast(1)
    val bitmap=Bitmap.createBitmap(width,height,Bitmap.Config.ARGB_8888)
    val canvas=Canvas(bitmap);val p=Paint(Paint.ANTI_ALIAS_FLAG)
    val x=width/2f;val y=height/2f
    p.color=android.graphics.Color.WHITE
    if(label==null){
        p.color=0x330F172A;canvas.drawCircle(x,y,11*d,p);p.color=android.graphics.Color.WHITE;canvas.drawCircle(x,y,9*d,p);p.color=color;canvas.drawCircle(x,y,6.5f*d,p)
    }else{
        canvas.drawRoundRect(RectF(2*d,4*d,width-2*d,height-4*d),12*d,12*d,p)
        p.color=color
        canvas.drawRoundRect(RectF(3*d,5*d,width-3*d,height-5*d),11*d,11*d,p)
        p.color=android.graphics.Color.WHITE;p.textAlign=Paint.Align.CENTER;p.textSize=11*d;p.isFakeBoldText=true
        val measured=p.measureText(label)
        if(measured>width-12*d) p.textSize=(p.textSize*(width-12*d)/measured).coerceAtLeast(7*d)
        canvas.drawText(label,x,y-(p.ascent()+p.descent())/2,p)
    }
    return BitmapDrawable(ctx.resources,bitmap)
}
private fun clusterBadge(ctx:Context, cell:MapCellV3):Drawable{
    val d=ctx.resources.displayMetrics.density
    val s=(58*d).toInt().coerceAtLeast(1);val b=Bitmap.createBitmap(s,s,Bitmap.Config.ARGB_8888)
    val canvas=Canvas(b);val p=Paint(Paint.ANTI_ALIAS_FLAG);val center=s/2f
    p.color=0x330F172A;canvas.drawCircle(center,center,26*d,p);p.color=android.graphics.Color.WHITE;canvas.drawCircle(center,center,24*d,p)
    val parts=sellerParts(cell.counts);val total=parts.sumOf{it.toLong()}.coerceAtLeast(1)
    p.style=Paint.Style.STROKE;p.strokeWidth=3.5f*d
    p.color=sellerColors[3];canvas.drawCircle(center,center,20*d,p)
    var angle=-90f
    parts.forEachIndexed{i,n->
        if(n>0){val sweep=(360.0*n/total).toFloat();p.color=sellerColors[i]
            canvas.drawArc(RectF(center-20*d,center-20*d,center+20*d,center+20*d),angle,sweep,false,p);angle+=sweep}
    }
    p.style=Paint.Style.FILL;p.color=0xFF172033.toInt();p.textAlign=Paint.Align.CENTER;p.textSize=(if(cell.count>=10000)11 else 14)*d;p.isFakeBoldText=true
    canvas.drawText(DateUtils.toPersianDigits(cell.count.toString()),center,center-(p.ascent()+p.descent())/2,p)
    return BitmapDrawable(ctx.resources,b)
}

@Composable
internal fun DatasetV3NativeMap(bootstrap:MapBootstrapV3,restore:MapViewportState?,data:DatasetMapV3?,
    tileSource:ITileSource,control:V3CameraControl,onViewport:(MapViewportState)->Unit,
    onPoint:(MapPointV3)->Unit,onCell:(MapCellV3)->Unit,geometry:GeoDraft?=null,drawing:Boolean=false,
    onGeoTap:(GeoVertex)->Unit={},highlightedId:Long?=null,modifier:Modifier=Modifier){
    val viewportCallback by rememberUpdatedState(onViewport)
    val pointCallback by rememberUpdatedState(onPoint)
    val cellCallback by rememberUpdatedState(onCell)
    val initialCamera=remember{restore}
    val drawingNow by rememberUpdatedState(drawing)
    val geoTap by rememberUpdatedState(onGeoTap)
    AndroidView(modifier=modifier.clipToBounds(),factory={ctx->
        ComposeOwnedMapView(ctx).apply{
            control.view=this;control.initialized=false;control.rendered=null;control.renderedGeometry=null
            control.dataOverlays.clear();control.geometryOverlays.clear()
            setTileSource(tileSource);control.appliedTileSource=tileSource
            clipChildren=true;clipToPadding=true;outlineProvider=ViewOutlineProvider.BOUNDS;clipToOutline=true
            zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
            setMultiTouchControls(true)
            overlays.add(MapEventsOverlay(object:MapEventsReceiver{
                override fun singleTapConfirmedHelper(p:GeoPoint):Boolean {
                    if(!drawingNow)return false
                    geoTap(GeoVertex(p.latitude,p.longitude));return true
                }
                override fun longPressHelper(p:GeoPoint):Boolean=false
            }))
            minZoomLevel=4.0;maxZoomLevel=21.0
            setHorizontalMapRepetitionEnabled(false);setVerticalMapRepetitionEnabled(false)
            controller.setCenter(GeoPoint(32.0,53.0));controller.setZoom(5.5)
            val publishTask=Runnable{
                if(!isReleased&&control.initialized&&width>0&&height>0) viewportCallback(readMapViewport(this))
            }
            control.pendingViewport=publishTask
            fun publish(){
                removeCallbacks(publishTask)
                if(!isReleased&&control.initialized)postDelayed(publishTask,350L)
            }
            addMapListener(object:MapListener{
                override fun onScroll(event:ScrollEvent?):Boolean{publish();return false}
                override fun onZoom(event:ZoomEvent?):Boolean{publish();return false}
            })
            doOnLayout{
                if(!isReleased){
                    if(initialCamera!=null){controller.setCenter(GeoPoint(initialCamera.centerLat,initialCamera.centerLon));controller.setZoom(initialCamera.zoom.coerceIn(4.0,21.0))}
                    else control.fit(bootstrap)
                    control.initialized=true
                    post{publish()}
                }
            }
            addOnLayoutChangeListener{_,l,t,r,b,ol,ot,or,ob->if(r-l!=or-ol||b-t!=ob-ot)post{publish()}}
        }
    },onReset=null,onRelease={view->if(control.view===view){control.pendingViewport?.let{view.removeCallbacks(it)};control.pendingViewport=null;control.appliedTileSource=null;control.view=null;control.rendered=null;control.renderedGeometry=null;control.dataOverlays.clear();control.geometryOverlays.clear();control.selectionOverlay=null;control.renderedHighlight=null;control.initialized=false};view.release()},
    update={view->
        if(view.isReleased)return@AndroidView
        if(control.appliedTileSource!=tileSource){control.appliedTileSource=tileSource;view.setTileSource(tileSource)}
        // Do not regenerate overlays on every Compose state update or camera event.
        if(control.rendered!==data){
            control.renderedHighlight=null
            control.selectionOverlay?.let{view.overlays.remove(it)};control.selectionOverlay=null
            control.rendered=data
            view.overlays.removeAll(control.dataOverlays.toSet());control.dataOverlays.clear()
            // Keep geometry above property overlays, and keep the tap receiver intact.
            view.overlays.removeAll(control.geometryOverlays.toSet())
            val cache=mutableMapOf<Pair<Int,String?>,Drawable>()
            data?.markers?.filter(::validMapPoint)?.forEach{p->
                val meta=data.layerMeta
                val color=if(meta==null)pointColor(p.advertiserSignal) else atlasColor(atlasBand(p.layerValue,meta))
                val label=if(data.markers.size<=12 && meta==null && p.transactionMode=="sale")p.price?.takeIf{it.isFinite()&&it>0}?.let(::compactPrice)else null
                val drawable=cache.getOrPut(color to label){pointBadge(view.context,color,label)}
                control.dataOverlays.add(Marker(view).apply{
                    position=GeoPoint(p.lat,p.lng)
                    setAnchor(Marker.ANCHOR_CENTER,Marker.ANCHOR_CENTER)
                    icon=drawable.constantState?.newDrawable()?.mutate()?:drawable
                    setOnMarkerClickListener{_,_->pointCallback(p);true}
                })
            }
            data?.cells?.filter(::validMapCell)?.forEach{cell->
                val meta=data.layerMeta
                val bounds=atlasBounds(cell)
                if(meta!=null && bounds!=null){
                    val (south,west,north,east)=bounds
                    val color=atlasColor(atlasBand(cell.metric?.value,meta))
                    control.dataOverlays.add(Polygon(view).apply{
                        setPoints(listOf(GeoPoint(north,west),GeoPoint(north,east),GeoPoint(south,east),GeoPoint(south,west),GeoPoint(north,west)))
                        fillPaint.color=(color and 0x00FFFFFF) or 0x59000000
                        outlinePaint.color=color
                        outlinePaint.strokeWidth=1.25f*view.resources.displayMetrics.density
                        setOnClickListener{_,_,_->cellCallback(cell);true}
                    })
                }
                // Dense analytic grids remain unobstructed and each polygon is tappable.
                if(meta!=null && bounds!=null)return@forEach
                control.dataOverlays.add(Marker(view).apply{
                    position=GeoPoint(cell.lat,cell.lng);setAnchor(Marker.ANCHOR_CENTER,Marker.ANCHOR_CENTER)
                    icon=if(meta==null)clusterBadge(view.context,cell) else pointBadge(view.context,atlasColor(atlasBand(cell.metric?.value,meta)),cell.metric?.value?.takeIf{it.isFinite() && data.cells.size<=8}?.let{atlasShortValue(it,meta)})
                    setOnMarkerClickListener{_,_->cellCallback(cell);true}
                })
            }
            view.overlays.addAll(control.dataOverlays)
            view.overlays.addAll(control.geometryOverlays)
            view.invalidate()
        }
        if(control.renderedHighlight!=highlightedId){
            control.selectionOverlay?.let{view.overlays.remove(it)};control.selectionOverlay=null
            control.renderedHighlight=highlightedId
            data?.markers?.firstOrNull{it.id==highlightedId&&validMapPoint(it)}?.let{p->
                val color=data?.layerMeta?.let{atlasColor(atlasBand(p.layerValue,it))}?:pointColor(p.advertiserSignal)
                control.selectionOverlay=Marker(view).apply{
                    position=GeoPoint(p.lat,p.lng);setAnchor(Marker.ANCHOR_CENTER,Marker.ANCHOR_CENTER)
                    icon=pointBadge(view.context,color,"انتخاب‌شده");setOnMarkerClickListener{_,_->pointCallback(p);true}
                }.also{view.overlays.add(it)}
            };view.invalidate()
        }
        if(control.renderedGeometry!=geometry||control.renderedDrawing!=drawing){
            control.renderedGeometry=geometry;control.renderedDrawing=drawing
            view.overlays.removeAll(control.geometryOverlays.toSet());control.geometryOverlays.clear()
            geometry?.let{control.geometryOverlays.addAll(buildGeoOverlays(view,it,drawing))}
            view.overlays.addAll(control.geometryOverlays);view.invalidate()
        }
    })
}
