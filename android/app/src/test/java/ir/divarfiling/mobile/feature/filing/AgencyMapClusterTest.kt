package ir.divarfiling.mobile.feature.filing

import ir.divarfiling.mobile.core.network.AgencyMapPoint
import ir.divarfiling.mobile.feature.filing.map.agencyMapClusters
import org.junit.Assert.*
import org.junit.Test

class AgencyMapClusterTest {
    @Test fun identicalCoordinatesStaySelectableTogether() {
        val points = listOf(AgencyMapPoint(1,35.71,51.41),AgencyMapPoint(2,35.71,51.41))
        assertEquals(2,agencyMapClusters(points,18.0).single().size)
    }
    @Test fun zoomSeparatesDistinctLocations() {
        val points = listOf(AgencyMapPoint(1,35.71,51.41),AgencyMapPoint(2,35.72,51.42))
        assertEquals(1,agencyMapClusters(points,5.0).size)
        assertEquals(2,agencyMapClusters(points,16.0).size)
    }
}
