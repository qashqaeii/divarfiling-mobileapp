package ir.divarfiling.mobile.core.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class StorefrontChoice(val id: Long, val title: String = "")

@Serializable
data class StorefrontProfile(
    val kind: String,
    @SerialName("display_name") val displayName: String = "",
    val headline: String = "",
    val bio: String = "",
    val slug: String = "",
    @SerialName("is_public") val isPublic: Boolean = false,
    @SerialName("public_url") val publicUrl: String = "",
    @SerialName("cover_url") val coverUrl: String = "",
    @SerialName("identity_url") val identityUrl: String = "",
    @SerialName("has_custom_identity") val hasCustomIdentity: Boolean = false,
    @SerialName("accent_color") val accentColor: String = "#5B4BDB",
    val specialties: List<String> = emptyList(),
    @SerialName("coverage_cities") val cities: List<String> = emptyList(),
    @SerialName("coverage_districts") val districts: List<String> = emptyList(),
    @SerialName("deal_modes") val dealModes: List<String> = emptyList(),
    @SerialName("experience_years") val years: Int = 0,
    @SerialName("work_phone") val workPhone: String = "",
    @SerialName("show_work_phone") val showWorkPhone: Boolean = false,
    @SerialName("show_social_links") val showSocialLinks: Boolean = true,
    @SerialName("office_phone") val officePhone: String = "",
    @SerialName("show_office_phone") val showOfficePhone: Boolean = false,
    @SerialName("show_office_map") val showOfficeMap: Boolean = false,
    @SerialName("accept_cooperation_requests") val acceptCooperation: Boolean = true,
    @SerialName("featured_listing_ids") val featured: List<Long> = emptyList(),
    val choices: List<StorefrontChoice> = emptyList(),
    @SerialName("active_listing_count") val activeListings: Int = 0,
    val views: Long = 0,
    @SerialName("leads_count") val leads: Int = 0,
    @SerialName("new_leads") val newLeads: Int = 0,
    @SerialName("recent_leads") val recentLeads: Int = 0,
    val completion: Int = 0,
)

@Serializable
data class StorefrontPatch(
    val headline: String,
    val bio: String,
    @SerialName("is_public") val isPublic: Boolean,
    @SerialName("public_consent") val publicConsent: Boolean,
    @SerialName("accent_color") val accentColor: String,
    @SerialName("featured_listing_ids") val featured: List<Long>,
    val slug: String? = null,
    val specialties: List<String>? = null,
    @SerialName("coverage_cities") val cities: List<String>? = null,
    @SerialName("coverage_districts") val districts: List<String>? = null,
    @SerialName("deal_modes") val dealModes: List<String>? = null,
    @SerialName("experience_years") val years: Int? = null,
    @SerialName("work_phone") val workPhone: String? = null,
    @SerialName("show_work_phone") val showWorkPhone: Boolean? = null,
    @SerialName("show_social_links") val showSocialLinks: Boolean? = null,
    @SerialName("office_phone") val officePhone: String? = null,
    @SerialName("show_office_phone") val showOfficePhone: Boolean? = null,
    @SerialName("show_office_map") val showOfficeMap: Boolean? = null,
    @SerialName("accept_cooperation_requests") val acceptCooperation: Boolean? = null,
)

@Serializable
data class StorefrontLead(
    val id: Long,
    val name: String = "",
    val phone: String = "",
    val message: String = "",
    val status: String = "",
    @SerialName("lead_type") val type: String = "",
    @SerialName("source_label") val source: String = "",
    @SerialName("created_label") val date: String = "",
    @SerialName("listing_title") val listingTitle: String = "",
    @SerialName("property_id") val propertyId: Long? = null,
    @SerialName("customer_id") val customerId: Long? = null,
)

@Serializable
data class StorefrontInbox(
    val items: List<StorefrontLead> = emptyList(),
    val page: Int = 1,
    val total: Int = 0,
    @SerialName("has_more") val hasMore: Boolean = false,
)

@Serializable
data class StorefrontLeadPatch(val status: String)
