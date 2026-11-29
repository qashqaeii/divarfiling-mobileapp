package ir.divarfiling.mobile.feature.filing

import ir.divarfiling.mobile.core.network.MapPointV3
import ir.divarfiling.mobile.feature.filing.map.*
import org.junit.Assert.*
import org.junit.Test

class MapResultsTest {
    private val p=MapPointV3(1,35.7,51.4,title="آپارتمان ونك",price=100.0,area=90.0,transactionMode="sale")
    @Test fun pageSearchAndMissingPrices(){
        val other=p.copy(id=2,title="ونک",price=null)
        val rent=p.copy(id=3,transactionMode="rent",price=1.0)
        assertEquals(listOf(1L,2L,3L),resultRows(listOf(other,p,rent),"ونک",MapResultOrder.SalePrice).map{it.id})
    }
    @Test fun safeHandoff(){
        val valuation=parseMapHandoff(mapPropertyHandoff(p,"valuation"))!!
        assertEquals("1",valuation.valuation["subject_id"])
        assertEquals("100",valuation.valuation["asking"])
        assertNull(valuation.valuation["property_type"])
        assertEquals(1L,parseMapHandoff(mapPropertyHandoff(p,"crm"))!!.crmId)
        assertNull(parseMapHandoff(mapAnalysisHandoff(null)))
    }
}
