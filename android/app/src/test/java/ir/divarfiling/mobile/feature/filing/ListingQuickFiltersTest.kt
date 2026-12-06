package ir.divarfiling.mobile.feature.filing

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ListingQuickFiltersTest {
    @Test
    fun newQuickFiltersUseSupportedParamsAndRestore() {
        val state = ListingFilterState(favoritesOnly = true, duplicatesOnly = true, hasGeo = true)
        val params = state.toQueryMap()
        assertEquals(mapOf("favorites" to "1", "duplicates" to "1", "has_geo" to "1"), params)
        assertEquals(state, ListingFilterState.fromParams(params))
        assertEquals(3, state.activeCount())
        assertTrue(ListingFilterState().toQueryMap().isEmpty())
    }

    @Test
    fun duplicateModesAreMutuallyExclusiveButOtherChoicesRemain() {
        val initial = ListingFilterState(unique = true, newOnly = true, favoritesOnly = true)
        val duplicates = ListingQuickFilter.DUPLICATES.toggle(initial)
        assertFalse(duplicates.unique)
        assertTrue(duplicates.duplicatesOnly)
        assertTrue(duplicates.newOnly)
        assertTrue(duplicates.favoritesOnly)
        val unique = ListingQuickFilter.UNIQUE.toggle(duplicates)
        assertTrue(unique.unique)
        assertFalse(unique.duplicatesOnly)
        assertFalse(ListingQuickFilter.UNIQUE.toggle(unique).unique)
    }

    @Test
    fun sortKeysAreUniqueAndRentalAndPublicationSortsArePresent() {
        val keys = ListingSortOptions.map { it.first }
        assertEquals(keys.size, keys.distinct().size)
        assertTrue(keys.containsAll(listOf("rent", "-rent", "published_at", "-published_at")))
        assertEquals("-rent", ListingFilterState.fromParams(mapOf("sort" to "-rent")).sort)
    }
}
