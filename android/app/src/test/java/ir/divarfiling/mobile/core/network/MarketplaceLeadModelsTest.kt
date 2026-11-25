package ir.divarfiling.mobile.core.network

import kotlinx.serialization.json.Json
import kotlinx.serialization.decodeFromString
import org.junit.Assert.*
import org.junit.Test

class MarketplaceLeadModelsTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test fun sourceKeysCannotCollide() {
        val listing = MarketplaceLead(id = 42, kind = "listing")
        val storefront = MarketplaceLead(id = 42, kind = "storefront")
        assertNotEquals(listing.key, storefront.key)
    }

    @Test fun inboxContractKeepsPermissionsAndPagination() {
        val page = json.decodeFromString<MarketplaceLeadPage>(
            """{"items":[{"id":8,"kind":"storefront","can_assign":true,"can_convert":true,"can_follow_up":false}],"total":31,"has_more":true,"new_count":4,"all_count":31}"""
        )
        assertEquals(31, page.total)
        assertTrue(page.hasMore)
        assertTrue(page.items.first().canAssign)
        assertTrue(page.items.first().canConvert)
        assertFalse(page.items.first().canFollowUp)
    }

    @Test fun rentalAmountsAreSeparateLongs() {
        val match = json.decodeFromString<MarketplaceBuyerMatch>(
            """{"id":12,"intent":"اجاره","deposit_max":5000000000,"rent_max":0,"budget_max":null}"""
        )
        assertEquals(5000000000L, match.depositMax)
        assertEquals(0L, match.rentMax)
        assertNull(match.budgetMax)
    }
}
