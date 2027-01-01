package ir.divarfiling.mobile.feature.crm

import ir.divarfiling.mobile.core.network.LinkedListingDto
import ir.divarfiling.mobile.core.network.ContactPortfolioShareItem
import ir.divarfiling.mobile.core.network.ContactPortfolioShareRequest
import ir.divarfiling.mobile.core.network.PropertyMatchDto
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ContactLinkedListingShareTest {
    @Test
    fun directTargetsUseNormalizedContactPhoneAndSavedHandles() {
        val targets = ContactLinkedListingShare.targets(
            "۰۹۱۲۱۲۳۴۵۶۷", listOf("telegram", "instagram"),
            mapOf("telegram" to "https://t.me/sample_user", "instagram" to "@sample.user"),
        ).associateBy { it.key }
        assertEquals("https://wa.me/989121234567", targets["whatsapp"]?.uri)
        assertEquals("smsto:09121234567", targets["sms"]?.uri)
        assertEquals("https://t.me/sample_user", targets["telegram"]?.uri)
        assertEquals("https://instagram.com/sample.user", targets["instagram"]?.uri)
        assertTrue(targets.getValue("instagram").pasteRequired)
        assertFalse(targets.getValue("whatsapp").pasteRequired)
    }

    @Test
    fun phoneDerivedSocialValuesAreNotTreatedAsUsernames() {
        val targets = ContactLinkedListingShare.targets(
            "09121234567", listOf("telegram", "rubika"),
            mapOf("telegram" to "09121234567", "rubika" to "09121234567"),
        ).associateBy { it.key }
        assertEquals("https://t.me/+989121234567", targets["telegram"]?.uri)
        assertEquals("https://ble.ir/9121234567", targets["bale"]?.uri)
        assertFalse("rubika" in targets)
    }

    @Test
    fun invalidAndUnregisteredDestinationsAreNotOffered() {
        val targets = ContactLinkedListingShare.targets(
            null, listOf("telegram", "instagram", "whatsapp"),
            mapOf("telegram" to "https://other.example/sample", "instagram" to "https://instagram.com/accounts/login"),
        )
        assertTrue(targets.isEmpty())
    }

    @Test
    fun smsTargetUsesOnlyValidatedRecipient() {
        val valid = ContactLinkedListingShare.targets("+98 912 123 4567", emptyList(), emptyMap())
        assertEquals("smsto:09121234567", valid.single { it.key == "sms" }.uri)
        assertFalse(valid.single { it.key == "sms" }.pasteRequired)
        for (invalid in listOf("0912", "abc09121234567", "02112345678", "")) {
            assertFalse(ContactLinkedListingShare.targets(invalid, emptyList(), emptyMap()).any { it.key == "sms" })
        }
    }

    @Test
    fun portfolioRequestDistinguishesPropertyAndLinkedListingIds() {
        val json = Json.encodeToString(ContactPortfolioShareRequest(listOf(
            ContactPortfolioShareItem("crm", propertyId = 12),
            ContactPortfolioShareItem("divar", listingId = 12),
        )))
        assertTrue(json.contains("\"property_id\":12"))
        assertTrue(json.contains("\"listing_id\":12"))
        val match = Json.decodeFromString(PropertyMatchDto.serializer(),
            """{"source":"crm","internal_url":"https://example.test/workspace/12","public_share_url":"https://example.test/p/abc/"}""")
        assertEquals("https://example.test/p/abc/", match.publicShareUrl)
        assertEquals("https://example.test/workspace/12", match.internalUrl)
    }

    @Test
    fun bulkMessageKeepsOrderDeduplicatesAndPreservesRentAndDeposit() {
        val rentPrice = "رهن 170 میلیون تومان · اجاره 16 میلیون تومان"
        val first = LinkedListingDto(1, "a", "آپارتمان اول", rentPrice, "75", "https://example.com/a")
        val second = LinkedListingDto(2, "b", "آپارتمان دوم", "9,200,000,000")
        val text = ContactLinkedListingShare.message(listOf(first, second, first))
        assertTrue(text.contains(rentPrice))
        assertTrue(text.contains("9,200,000,000 تومان"))
        assertTrue(text.contains("75 متر"))
        assertTrue(text.indexOf("آپارتمان اول") < text.indexOf("آپارتمان دوم"))
        assertEquals(1, Regex("آپارتمان اول").findAll(text).count())
        assertFalse(text.contains("https://example.com/a"))
        assertEquals("", ContactLinkedListingShare.message(emptyList()))
    }
}
