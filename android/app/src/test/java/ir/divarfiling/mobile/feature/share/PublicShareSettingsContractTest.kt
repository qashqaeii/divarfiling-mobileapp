package ir.divarfiling.mobile.feature.share

import ir.divarfiling.mobile.core.network.ListingPublicShareDto
import ir.divarfiling.mobile.core.network.ListingPublicShareUpdateRequest
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PublicShareSettingsContractTest {
    private val json = Json { encodeDefaults = true; ignoreUnknownKeys = true }

    @Test fun visibilityAndWelcomeAreReadWithoutLosingStoredHtml() {
        val share = json.decodeFromString<ListingPublicShareDto>(
            """{"show_description":false,"show_nearby_pois":true,"welcome_message":"<b>سلام</b>","welcome_message_plain":"سلام"}""",
        )
        assertFalse(share.showDescription)
        assertTrue(share.showNearbyPois)
        assertEquals("سلام", share.editableWelcomeMessage)
        assertEquals("<b>سلام</b>", share.welcomeMessage)
    }

    @Test fun olderServerKeepsTheOriginalWelcomeAndDescriptionDefault() {
        val share = json.decodeFromString<ListingPublicShareDto>("""{"welcome_message":"سلام"}""")
        assertTrue(share.showDescription)
        assertEquals("سلام", share.editableWelcomeMessage)
    }

    @Test fun explicitVisibilityPresetDoesNotOverwriteUnchangedFields() {
        assertEquals(
            """{"show_description":false,"save_display_as_default":true}""",
            json.encodeToString(ListingPublicShareUpdateRequest(showDescription = false, saveDisplayAsDefault = true)),
        )
    }
}
