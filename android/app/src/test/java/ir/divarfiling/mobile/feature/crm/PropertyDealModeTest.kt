package ir.divarfiling.mobile.feature.crm

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class PropertyDealModeTest {
    @Test
    fun legacyRentalCategoryIsCanonical() {
        assertEquals(listOf("فروش", "رهن و اجاره", "پیش‌فروش"), PropertyConstants.DEAL_MODES)
        assertEquals(PropertyConstants.DEAL_MODES, CrmConstants.PROPERTY_DEAL_MODES)
        assertEquals("رهن و اجاره", PropertyConstants.normalizeDealMode(" اجاره "))
        assertEquals("رهن و اجاره", PropertyConstants.normalizeDealMode("رهن و اجاره"))
        assertEquals("پیش‌فروش", PropertyConstants.normalizeDealMode("پیش‌فروش"))
        assertEquals("", PropertyConstants.normalizeDealMode(""))
        assertFalse(PropertyConstants.DEAL_MODES.contains("اجاره"))
    }
}
