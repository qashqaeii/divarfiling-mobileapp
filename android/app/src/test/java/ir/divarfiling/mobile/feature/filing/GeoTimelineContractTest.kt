package ir.divarfiling.mobile.feature.filing

import ir.divarfiling.mobile.core.network.*
import ir.divarfiling.mobile.feature.filing.insights.*
import org.junit.Assert.*
import org.junit.Test

class GeoTimelineContractTest {
    @Test fun mapGeometryPreservesNorthAndEast(){
        val a=GeoCellV2("1750:2550",listOf(listOf(35.0,51.0),listOf(35.02,51.02)),5)
        val b=GeoCellV2("1751:2551",listOf(listOf(35.02,51.02),listOf(35.04,51.04)),6)
        val rects=atlasRects(listOf(a,b),300f,240f)
        assertEquals(2,rects.size)
        assertTrue(rects[1].top<rects[0].top)
        assertTrue(rects[1].left>rects[0].left)
        assertFalse(validGeoCell(a.copy(bounds=emptyList())))
        assertNull(atlasValue(a,AtlasLayer.Price))
        assertEquals(5.0,atlasValue(a,AtlasLayer.Density)!!,0.0)
    }
    @Test fun missingWeeksNeverBridge(){
        val rows=listOf(TimelineWeekV2("2026-01-03",5,100.0),TimelineWeekV2("2026-01-10",0,null),
            TimelineWeekV2("2026-01-17",6,120.0),TimelineWeekV2("2026-01-24",6,130.0))
        assertEquals(listOf(2 to 3),timelineSegments(rows))
        assertTrue(timelineSegments(emptyList()).isEmpty())
    }
}
