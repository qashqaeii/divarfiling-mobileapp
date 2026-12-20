package ir.divarfiling.mobile.feature.team

import ir.divarfiling.mobile.core.network.AgencySpaceAnalyticsPayload
import ir.divarfiling.mobile.core.network.AgencySpaceItemDto
import ir.divarfiling.mobile.core.network.AgencySpacePropertyPreviewDto
import ir.divarfiling.mobile.core.network.AgencySpaceCustomerPreviewDto
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AgencySpaceDetailParityTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun hiddenManagerPublicationHasRestoreButNotHidePermission() {
        val item = json.decodeFromString<AgencySpaceItemDto>(
            """{"id":14,"source_kind":"property","status":"moderation_hidden",
                "can_moderate":false,"can_restore":true,
                "published_at_display":"۱۴۰۵/۰۸/۱۹","updated_at_display":"۱۴۰۵/۰۸/۲۰",
                "archived_reason_label":"مخفی‌سازی مدیریتی","copy_count":2,
                "property":{"id":8,"title":"آپارتمان تست","has_map":false}}"""
        )
        assertTrue(item.canRestore)
        assertFalse(item.canModerate)
        assertEquals(2, item.copyCount)
        assertEquals("مخفی‌سازی مدیریتی", item.archivedReasonLabel)
    }

    @Test
    fun separateHideAndRestoreEligibilityMatchesServerFlags() {
        val active = AgencySpaceItemDto(id = 3, canModerate = true, canRestore = false)
        val hidden = AgencySpaceItemDto(id = 4, canModerate = false, canRestore = true)
        val unmoderatable = AgencySpaceItemDto(id = 5)

        assertTrue(canSelectAgencySpaceForModeration(active))
        assertTrue(canSelectAgencySpaceForModeration(hidden))
        assertFalse(canSelectAgencySpaceForModeration(unmoderatable))

        assertTrue(canApplyAgencySpaceModeration(active, "hide"))
        assertFalse(canApplyAgencySpaceModeration(active, "restore"))
        assertTrue(canApplyAgencySpaceModeration(hidden, "restore"))
        assertFalse(canApplyAgencySpaceModeration(hidden, "hide"))
        assertFalse(canApplyAgencySpaceModeration(hidden, "invalid"))
    }

    @Test
    fun summarySharedContactHasNoContactDetails() {
        val item = json.decodeFromString<AgencySpaceItemDto>(
            """{"id":15,"source_kind":"customer","can_copy":true,
                "customer":{"id":4,"name":"مخاطب","has_phone":false,
                "contact_share_level_label":"فقط اطلاعات کاری"}}"""
        )
        assertEquals("", item.customer?.phone)
        assertEquals("", item.customer?.phoneAlt)
        assertEquals("", item.customer?.email)
        assertFalse(item.customer?.hasPhone ?: true)
        assertTrue(item.canCopy)
        assertTrue(agencySpaceContactActions(item).isEmpty())
    }

    @Test
    fun coreFactsKeepGroundFloorAndOmitUnspecifiedValues() {
        val property = AgencySpacePropertyPreviewDto(areaLabel = "۱۲۵ متر", floor = 0, buildYear = 1398)
        assertEquals(listOf("متراژ" to "۱۲۵ متر", "طبقه" to "۰", "سال ساخت" to "۱۳۹۸"),
            agencySpacePropertyCoreFacts(property))
        assertTrue(agencySpacePropertyCoreFacts(AgencySpacePropertyPreviewDto()).isEmpty())
    }

    @Test
    fun mapRequiresServerPermissionAndValidCoordinates() {
        val valid = AgencySpacePropertyPreviewDto(hasMap = true, latitude = 35.7, longitude = 51.4)
        assertTrue(agencySpaceHasMap(valid))
        assertFalse(agencySpaceHasMap(valid.copy(hasMap = false)))
        assertFalse(agencySpaceHasMap(valid.copy(latitude = null)))
        assertFalse(agencySpaceHasMap(valid.copy(longitude = Double.NaN)))
        assertFalse(agencySpaceHasMap(valid.copy(latitude = 91.0)))
    }

    @Test
    fun quickContactUsesOnlyNonBlankServerFields() {
        val item = AgencySpaceItemDto(id = 20, customer = AgencySpaceCustomerPreviewDto(
            phone = " ", phoneAlt = "09000000000", email = "test@example.invalid"))
        assertEquals(listOf("tel", "mailto"), agencySpaceContactActions(item).map { it.scheme })
        assertEquals(listOf("09000000000", "test@example.invalid"), agencySpaceContactActions(item).map { it.value })
    }

    @Test
    fun serverWeeklyAnalyticsFieldsDeserializeWithoutSyntheticGrowth() {
        val payload = json.decodeFromString<AgencySpaceAnalyticsPayload>(
            """{"analytics":{"active_properties":18,"active_contacts":9,
                "active_publishers":3,"total_copies":7,
                "copies_last_7_days":4,"publications_last_7_days":5}}"""
        )
        assertEquals(4, payload.analytics.copiesLast7Days)
        assertEquals(5, payload.analytics.publicationsLast7Days)
        assertEquals(3, payload.analytics.activePublishers)
    }
}

