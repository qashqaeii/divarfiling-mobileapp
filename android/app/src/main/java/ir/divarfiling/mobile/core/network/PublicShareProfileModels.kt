package ir.divarfiling.mobile.core.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.*

@Serializable
data class ShareOfficeLocation(val latitude: Double? = null, val longitude: Double? = null)

@Serializable
data class ShareContactProfile(
    @SerialName("agency_name") val agencyName: String = "",
    @SerialName("agency_address") val agencyAddress: String = "",
    @SerialName("agency_city") val agencyCity: String = "",
    @SerialName("agency_landline") val agencyLandline: String = "",
    @SerialName("agency_landline_alt") val agencyLandlineAlt: String = "",
    @SerialName("agency_website") val agencyWebsite: String = "",
    @SerialName("social_links") val socialLinks: Map<String, String> = emptyMap(),
    @SerialName("agency_social_links") val agencySocialLinks: Map<String, String> = emptyMap(),
    @SerialName("office_location") val officeLocation: ShareOfficeLocation = ShareOfficeLocation(),
    @SerialName("consultant_photo_url") val consultantPhotoUrl: String? = null,
    @SerialName("has_custom_photo") val hasCustomPhoto: Boolean = false,
    @SerialName("business_card_url") val businessCardUrl: String? = null,
    @SerialName("consultant_storefront_url") val consultantStorefrontUrl: String? = null,
    @SerialName("agency_storefront_url") val agencyStorefrontUrl: String? = null,
) {
    fun changesFrom(base: ShareContactProfile): JsonObject = buildJsonObject {
        if (agencyName != base.agencyName) put("agency_name", agencyName)
        if (agencyAddress != base.agencyAddress) put("agency_address", agencyAddress)
        if (agencyCity != base.agencyCity) put("agency_city", agencyCity)
        if (agencyLandline != base.agencyLandline) put("agency_landline", agencyLandline)
        if (agencyLandlineAlt != base.agencyLandlineAlt) put("agency_landline_alt", agencyLandlineAlt)
        if (agencyWebsite != base.agencyWebsite) put("agency_website", agencyWebsite)
        if (socialLinks != base.socialLinks) putJsonObject("social_links") {
            socialLinks.forEach { (key, value) -> put(key, value) }
        }
        if (agencySocialLinks != base.agencySocialLinks) putJsonObject("agency_social_links") {
            agencySocialLinks.forEach { (key, value) -> put(key, value) }
        }
        if (officeLocation != base.officeLocation) putJsonObject("office_location") {
            put("latitude", officeLocation.latitude?.let { JsonPrimitive(it) } ?: JsonNull)
            put("longitude", officeLocation.longitude?.let { JsonPrimitive(it) } ?: JsonNull)
        }
    }
}
