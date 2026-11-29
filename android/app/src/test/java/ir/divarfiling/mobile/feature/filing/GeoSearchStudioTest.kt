package ir.divarfiling.mobile.feature.filing

import ir.divarfiling.mobile.feature.filing.map.*
import org.junit.Assert.*
import org.junit.Test

class GeoSearchStudioTest{
    private val a=GeoVertex(35.7,51.4)
    private val b=GeoVertex(35.72,51.42)
    private val c=GeoVertex(35.7,51.42)
    private val d=GeoVertex(35.72,51.4)
    @Test fun validRectangleCircleAndPolygonRoundTrip(){
        listOf(GeoDraft(GeoKind.Rectangle,listOf(a,b)),GeoDraft(GeoKind.Circle,listOf(a),500),
            GeoDraft(GeoKind.Polygon,listOf(a,c,b,d))).forEach{
            assertNull(it.error());assertEquals(it,geoFromQuery(it.toQuery()))
        }
        assertEquals(64,geoOutline(GeoDraft(GeoKind.Circle,listOf(a),500)).size)
    }
    @Test fun rejectsCrossingDuplicateAndOutsideIran(){
        assertNotNull(GeoDraft(GeoKind.Polygon,listOf(a,b,c,d)).error())
        assertNotNull(GeoDraft(GeoKind.Rectangle,listOf(a,a)).error())
        assertNotNull(GeoDraft(GeoKind.Circle,listOf(GeoVertex(0.0,0.0)),500).error())
        assertNotNull(GeoDraft(GeoKind.Circle,listOf(a),49).error())
        assertNull(geoFromQuery("""{"type":"circle","center":["35.7",51.4],"radius":1000}"""))
        assertEquals(GeoDraft(GeoKind.Circle),GeoDraft(GeoKind.Circle).add(a).undo())
    }
    @Test fun fixedSelectionDoesNotReloadForPanButDoesForZoom(){
        val v=MapViewportState(36.0,35.0,52.0,51.0,14.0,35.5,51.5)
        val filters=mapOf("geo_shape" to GeoDraft(GeoKind.Circle,listOf(a),500).toQuery()!!)
        assertEquals(viewportRequestKey(v,filters,null),viewportRequestKey(v.copy(west=50.9),filters,null))
        assertNotEquals(viewportRequestKey(v,filters,null),viewportRequestKey(v.copy(zoom=15.0),filters,null))
    }
}
