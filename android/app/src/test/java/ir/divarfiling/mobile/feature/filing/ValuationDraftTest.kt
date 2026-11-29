package ir.divarfiling.mobile.feature.filing

import ir.divarfiling.mobile.feature.filing.insights.*
import org.junit.Assert.*
import org.junit.Test

class ValuationDraftTest {
    private val draft=mapOf("mode" to "sale","city" to "تهران","neighborhood" to "ونک","property_type" to "آپارتمان","area" to "۱۲۰٫۵")
    @Test fun numericNormalizationAndValidation(){
        assertNull(valuationError(draft))
        assertEquals("120.5",valuationRequest(draft)["area"])
        assertNotNull(valuationError(draft+("area" to "0")))
        assertNotNull(valuationError(draft+("rooms" to "1.5")))
        assertNull(valuationError(draft+("floor" to "-1")))
        assertNotNull(valuationError(draft-"property_type"))
        assertNull(valuationError((draft-"neighborhood")+("street" to "شیراز")))
    }
}
