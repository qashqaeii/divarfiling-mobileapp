package ir.divarfiling.mobile.feature.filing

import ir.divarfiling.mobile.feature.filing.map.*
import org.junit.Assert.*
import org.junit.Test

class StableMapViewportTest {
    private val v=MapViewportState(35.71,35.69,51.41,51.39,14.0,35.7,51.4)
    @Test fun tinyNativeLayoutNoiseDoesNotFetch(){
        assertTrue(sameStableViewport(v,v.copy(north=35.71001,south=35.68999),false))
        assertFalse(sameStableViewport(v,v.copy(north=35.712,south=35.692),false))
        assertFalse(sameStableViewport(v,v.copy(zoom=15.0),false))
        assertFalse(sameStableViewport(null,v,false))
    }
    @Test fun fixedGeometryIgnoresPanButNotZoom(){
        assertTrue(sameStableViewport(v,v.copy(west=50.0),true))
        assertFalse(sameStableViewport(v,v.copy(zoom=15.0),true))
    }
}
