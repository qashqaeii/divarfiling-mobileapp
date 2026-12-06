package ir.divarfiling.mobile.feature.filing

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ListingWebFilterParityTest {
    @Test
    fun exactSearchAndSourceStatusRoundTrip() {
        val state = ListingFilterState(token = "ABC123", description = "بازسازی", tag = "بازدید",
            sourceStatus = "not_found", rooms = "4+", sort = "title")
        val params = state.toQueryMap()
        assertEquals("ABC123", params["token"])
        assertEquals("بازسازی", params["desc"])
        assertEquals("بازدید", params["tag"])
        assertEquals("4+", params["rooms"])
        assertEquals(state, ListingFilterState.fromParams(params))
        assertEquals(6, state.activeCount(includeSort = true))
    }

    @Test
    fun sourceStatusesMatchWebAndApi() {
        val labels = ListingSourceStatusOptions.toMap()
        assertEquals("حذف‌شده از دیوار", labels["removed"])
        assertEquals("در انتظار تأیید", labels["not_found"])
        assertEquals("فعال در آخرین بررسی", labels["active"])
        assertTrue(labels.keys.containsAll(listOf("review", "unchecked", "temporary_error")))
        assertTrue(ListingSortOptions.any { it.first == "title" })
    }
}
