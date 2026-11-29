package ir.divarfiling.mobile.feature.filing

import ir.divarfiling.mobile.feature.filing.map.*
import ir.divarfiling.mobile.core.network.*
import org.junit.Assert.*
import org.junit.Test

class MapV3ViewportTest {
    private val view=MapViewportState(36.0,35.0,52.0,51.0,14.5,35.5,51.5)
    @Test fun keyChangesOnSmallPanAndFilters(){
        val key=viewportRequestKey(view,emptyMap(),null)
        assertNotNull(key)
        assertNotEquals(key,viewportRequestKey(view.copy(west=51.0002),emptyMap(),null))
        assertNotEquals(key,viewportRequestKey(view,mapOf("m_seller" to "genuine"),null))
        assertNotEquals(key,viewportRequestKey(view,emptyMap(),0))
        assertNull(viewportRequestKey(view.copy(west=52.1),emptyMap(),null))
    }
    @Test fun restoresCameraAndRejectsMalformedState(){
        assertEquals(view,restoreMapCamera(encodeMapCamera(view)))
        assertNull(restoreMapCamera(doubleArrayOf(Double.NaN)))
        assertNull(restoreMapCamera(encodeMapCamera(view.copy(centerLon=190.0))))
    }
    @Test fun sellerCountsDoNotDoubleCountPersonalTotal(){
        assertEquals(listOf(3,2,1,4),sellerParts(MapSellerCountsV3(2,1,3,4,8)))
        assertEquals("نامشخص",mapSellerLabel(null))
    }
}
