package ir.divarfiling.mobile.feature.crm

import ir.divarfiling.mobile.core.network.ContactDto
import org.junit.Assert.*
import org.junit.Test

class ContactSearchSupportTest {
    @Test fun overlappingAndRepeatedPagesKeepUniqueStableIdsAndLatestData() {
        val first = listOf(ContactDto(1, "علی"), ContactDto(2, "رضا"))
        val next = listOf(ContactDto(2, "رضا جدید"), ContactDto(3, "مریم"), ContactDto(3, "مریم جدید"))
        val merged = mergeContactPages(first, next)
        assertEquals(listOf(1L, 2L, 3L), merged.map { it.id })
        assertEquals("رضا جدید", merged[1].fullName)
        assertEquals("مریم جدید", merged[2].fullName)
        assertEquals(merged, mergeContactPages(merged, next))
        assertEquals(listOf(2L, 3L), mergeContactPages(emptyList(), next).map { it.id })
    }

    @Test fun persianAndArabicDigitsAreNormalizedOnlyForTheApi() {
        assertEquals("09123456789", contactApiQuery(" ۰۹۱۲٣٤۵۶۷۸۹ "))
        assertEquals("علی‌رضا", contactApiQuery(" علی‌رضا "))
        assertEquals("", contactApiQuery("  "))
    }

    @Test fun oldPageAndOldSearchCannotMutateNewSearchEvenIfTheyCompleteLate() {
        val gate = ContactRequestGate()
        val original = ContactsUiState(query = "", page = 2, hasMore = true)
        val oldPage = gate.begin(original, reset = false)
        assertEquals(3, oldPage.page)
        val newSearch = original.copy(query = "علی", page = 1)
        val fresh = gate.begin(newSearch, reset = true)
        assertEquals(1, fresh.page)
        assertFalse(gate.accepts(oldPage, newSearch))
        assertTrue(gate.accepts(fresh, newSearch))
        val cleared = newSearch.copy(query = "")
        val clear = gate.begin(cleared, reset = true)
        assertFalse(gate.accepts(fresh, cleared))
        assertTrue(gate.accepts(clear, cleared))
    }

    @Test fun sameQueryRefreshInvalidatesInFlightPaginationAndFilterChangeRejectsResults() {
        val gate = ContactRequestGate()
        val state = ContactsUiState(query = "مریم", page = 2, hasMore = true)
        val old = gate.begin(state, reset = false)
        val reset = gate.begin(state, reset = true)
        assertFalse(gate.accepts(old, state))
        assertTrue(gate.accepts(reset, state))
        assertFalse(gate.accepts(reset, state.copy(customerTypeFilter = "مالک")))
        assertFalse(gate.accepts(reset, state.copy(archiveScope = ContactArchiveScope.ARCHIVED)))
    }

    @Test fun paginationCannotStartWhileLoadingRefreshingOrAfterAnError() {
        val ready = ContactsUiState(page = 2, hasMore = true)
        assertTrue(ready.canLoadMoreContacts())
        assertFalse(ready.copy(isLoading = true).canLoadMoreContacts())
        assertFalse(ready.copy(isLoadingMore = true).canLoadMoreContacts())
        assertFalse(ready.copy(isRefreshing = true).canLoadMoreContacts())
        assertFalse(ready.copy(error = "خطای شبکه").canLoadMoreContacts())
        assertFalse(ready.copy(hasMore = false).canLoadMoreContacts())
        val gate = ContactRequestGate()
        assertEquals(3, gate.begin(ready, reset = false).page)
        // The committed page remains 2 until a successful response.
        assertEquals(3, gate.begin(ready, reset = false).page)
    }
}
