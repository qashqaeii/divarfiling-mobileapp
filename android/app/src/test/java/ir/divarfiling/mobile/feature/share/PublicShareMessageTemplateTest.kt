package ir.divarfiling.mobile.feature.share

import ir.divarfiling.mobile.core.network.ListingPublicShareUpdateRequest
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PublicShareMessageTemplateTest {
    @Test fun resolvesPublicVariablesAndPreservesPersianText() {
        assertEquals(
            "سلام، آپارتمان ۱۲۰ متری\nhttps://example.test/p/f/token/",
            PublicShareMessageTemplate.render("سلام، {title}\n{URL}", "آپارتمان ۱۲۰ متری", "https://example.test/p/f/token/"),
        )
    }

    @Test fun doesNotExpandTokensInsidePropertyTitle() {
        assertEquals("ملک {url} — /p/x/", PublicShareMessageTemplate.render("{title} — {url}", "ملک {url}", "/p/x/"))
    }

    @Test fun blankDraftUsesTheWebFallback() {
        assertEquals(
            "سلام،\nجزئیات «ملک» را در این لینک ببینید:\n/p/x/\nبا تشکر مشاور شما",
            PublicShareMessageTemplate.render(" ", "", "/p/x/"),
        )
    }

    @Test fun insertionNeverDeletesOrTrimsExistingText() {
        assertEquals("سلام {title}", PublicShareMessageTemplate.appendVariable("سلام", "{title}"))
        assertEquals("سلام\n{url}", PublicShareMessageTemplate.appendVariable("سلام\n", "{url}"))
    }

    @Test fun onlyExplicitChangesWriteTheAccountDefault() {
        assertNull(PublicShareMessageTemplate.changedDefault("", null))
        assertNull(PublicShareMessageTemplate.changedDefault(" {title} ", "{title}"))
        assertEquals("", PublicShareMessageTemplate.changedDefault("", "{title}"))
        assertEquals("{url}", PublicShareMessageTemplate.changedDefault("{url}", "{title}"))
    }
    @Test fun patchOmitsUnchangedFieldsEvenWithEncodeDefaultsEnabled() {
        val json = Json { encodeDefaults = true }
        assertEquals(
            """{"default_share_message":"","save_as_default_share_message":true}""",
            json.encodeToString(ListingPublicShareUpdateRequest(defaultShareMessage = "", saveAsDefaultShareMessage = true)),
        )
        assertEquals("{}", json.encodeToString(ListingPublicShareUpdateRequest()))
    }
}
