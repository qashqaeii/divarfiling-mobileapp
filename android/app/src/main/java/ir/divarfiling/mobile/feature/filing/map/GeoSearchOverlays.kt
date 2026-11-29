package ir.divarfiling.mobile.feature.filing.map

import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Overlay
import org.osmdroid.views.overlay.Polygon
import org.osmdroid.views.overlay.Polyline
import org.osmdroid.views.overlay.Marker
import android.graphics.Color
import android.graphics.drawable.GradientDrawable

internal fun buildGeoOverlays(view:MapView,draft:GeoDraft,drawing:Boolean):List<Overlay>{
    val accent=0xFF7C3AED.toInt()
    val density=view.resources.displayMetrics.density
    val outline=geoOutline(draft).map{GeoPoint(it.lat,it.lng)}
    val result=mutableListOf<Overlay>()
    if(outline.size>=3&&draft.error()==null){
        result.add(Polygon(view).apply{
            setPoints(outline+outline.first())
            fillPaint.color=0x297C3AED
            outlinePaint.color=accent;outlinePaint.strokeWidth=3*density
            setOnClickListener{_,_,_->false}
        })
    }else if(outline.size>=2){
        result.add(Polyline(view).apply{
            setPoints(outline)
            outlinePaint.color=accent;outlinePaint.strokeWidth=3*density
            setOnClickListener{_,_,_->false}
        })
    }
    if(drawing||draft.kind==GeoKind.Circle)draft.points.forEach{p->
        result.add(Marker(view).apply{
            position=GeoPoint(p.lat,p.lng);setAnchor(Marker.ANCHOR_CENTER,Marker.ANCHOR_CENTER)
            icon=GradientDrawable().apply{
                shape=GradientDrawable.OVAL;setColor(accent)
                setStroke((2*density).toInt().coerceAtLeast(1),Color.WHITE)
                setSize((16*density).toInt(),(16*density).toInt())
            }
            setOnMarkerClickListener{_,_->false}
        })
    }
    return result
}
