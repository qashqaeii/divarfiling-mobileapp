package ir.divarfiling.mobile.feature.filing

import ir.divarfiling.mobile.core.network.*
import ir.divarfiling.mobile.feature.filing.map.*
import org.junit.Assert.*
import org.junit.Test

class MapAtlasTest {
    private val meta=MapLayerMetaV3("relative","relative","٪","median",5,listOf(-12.0,12.0),10,10,"filtered_viewport")
    @Test fun matchesWebThresholdsAndMissingValues(){
        assertEquals(AtlasBand.Low,atlasBand(-13.0,meta))
        assertEquals(AtlasBand.Middle,atlasBand(-12.0,meta))
        assertEquals(AtlasBand.Middle,atlasBand(0.0,meta))
        assertEquals(AtlasBand.Middle,atlasBand(12.0,meta))
        assertEquals(AtlasBand.High,atlasBand(13.0,meta))
        assertEquals(AtlasBand.Unknown,atlasBand(null,meta))
        assertEquals(AtlasBand.Unknown,atlasBand(Double.NaN,meta))
        assertEquals(AtlasBand.Unknown,atlasBand(0.0,meta.copy(breaks=emptyList())))
        assertEquals(AtlasBand.Middle,atlasBand(0.0,meta.copy(breaks=listOf(0.0,0.0))))
    }
    @Test fun missingMetricDoesNotUseQuestionMark(){
        assertEquals("نامشخص",atlasShortValue(null,meta))
        assertEquals("نامشخص",atlasShortValue(Double.NaN,meta))
        assertEquals("۰٪",atlasShortValue(0.0,meta))
    }
    @Test fun supportsAllServerLayersAndValidBounds(){
        assertEquals(20,atlasLayers.size)
        assertEquals(20,atlasLayers.map{it.key}.distinct().size)
        val cell=MapCellV3("1:2",5,35.7,51.4,listOf(listOf(35.6,51.3),listOf(35.8,51.5)),MapSellerCountsV3(0,0,0,5,5))
        assertEquals(listOf(35.6,51.3,35.8,51.5),atlasBounds(cell))
        assertNull(atlasBounds(cell.copy(bounds=listOf(listOf(35.6,51.3),listOf(35.6,51.5)))))
    }
    @Test fun rejectsWrongLayerAndPage(){
        val data=DatasetMapV3(3,10,10,MapSellerCountsV3(0,0,0,10,10),"viewport_before_map_filters","viewport","relative","clusters",1,null,800,emptyList(),emptyList(),meta)
        assertTrue(matchesAtlasResponse(data,"relative",null))
        assertFalse(matchesAtlasResponse(data,"pps",null))
        assertFalse(matchesAtlasResponse(data,"relative",0))
        assertFalse(matchesAtlasResponse(data.copy(layerMeta=meta.copy(known=11)),"relative",null))
    }
}
