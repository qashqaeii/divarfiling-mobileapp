package ir.divarfiling.mobile.feature.filing

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class ListingLocationFiltersTest {
    @Test
    fun neighborhoodAndStreetRoundTripIndependently() {
        val state = ListingFilterState(neighborhood = "ونک", street = "ملاصدرا")
        val params = state.toQueryMap("dataset")
        assertEquals("ونک", params["neighborhood"])
        assertEquals("ملاصدرا", params["street"])
        assertEquals(2, state.activeCount())
        assertEquals(state, ListingFilterState.fromParams(params))
        assertFalse(ListingFilterState().toQueryMap().containsKey("street"))
        assertEquals(1, ListingFilterState(street = "خدامی").activeCount())
    }

    @Test
    fun searchNormalizesArabicLettersAndSpacingWithoutChangingApiValue() {
        val options = listOf("سعادت‌آباد", "خیابان کیان", "ونک", "ونک", "")
        assertEquals(listOf("سعادت‌آباد"), matchingListingLocations(options, "سعادت آباد"))
        assertEquals(listOf("خیابان کیان"), matchingListingLocations(options, "كيان"))
        assertEquals(listOf("ونک"), matchingListingLocations(options, "ونك"))
        assertEquals(emptyList<String>(), matchingListingLocations(options, "ناموجود"))
    }
}
