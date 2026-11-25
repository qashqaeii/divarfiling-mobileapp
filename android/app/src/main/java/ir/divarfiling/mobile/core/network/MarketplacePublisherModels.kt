package ir.divarfiling.mobile.core.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MarketplaceCardStatus(
    @SerialName("status_label") val label: String = "",
    @SerialName("is_active") val active: Boolean = false,
    @SerialName("admin_suspended") val suspended: Boolean = false,
)

@Serializable
data class MarketplacePublishForm(
    @SerialName("default_days") val defaultDays: Int = 30,
    @SerialName("day_choices") val dayChoices: List<Int> = emptyList(),
    @SerialName("show_nearby_pois") val showNearbyPois: Boolean = false,
    @SerialName("approximate_radius") val approximateRadius: Int = 500,
)

@Serializable
data class MarketplacePublicPreview(
    val title: String = "",
    val location: String = "",
    @SerialName("deal_mode") val dealMode: String = "",
    @SerialName("property_type") val propertyType: String = "",
    val area: Double? = null,
    @SerialName("sale_price") val salePrice: Long? = null,
    val deposit: Long? = null,
    val rent: Long? = null,
    val images: List<String> = emptyList(),
)

@Serializable
data class MarketplaceState(
    val preview: MarketplacePublicPreview? = null,
    val eligible: Boolean = false,
    @SerialName("eligibility_error") val eligibilityError: String? = null,
    @SerialName("listing_id") val listingId: Long? = null,
    val status: String = "",
    @SerialName("status_label") val statusLabel: String = "",
    @SerialName("status_reason") val statusReason: String = "",
    @SerialName("expires_label") val expiresLabel: String = "",
    @SerialName("published_label") val publishedLabel: String = "",
    @SerialName("public_url") val publicUrl: String = "",
    @SerialName("is_active") val active: Boolean = false,
    @SerialName("admin_suspended") val suspended: Boolean = false,
    val impressions: Long = 0,
    @SerialName("share_views") val shareViews: Long = 0,
    @SerialName("contact_inquiry_count") val contacts: Long = 0,
    @SerialName("visit_inquiry_count") val visits: Long = 0,
    @SerialName("renewal_count") val renewalCount: Int = 0,
    @SerialName("publish_form") val form: MarketplacePublishForm = MarketplacePublishForm(),
)

@Serializable
data class MarketplaceStateResponse(val state: MarketplaceState)

@Serializable
data class MarketplaceRequest(
    val action: String,
    @SerialName("publication_days") val days: Int,
    @SerialName("show_nearby_pois") val nearby: Boolean,
    @SerialName("consent_given") val consent: Boolean,
    @SerialName("property_ids") val propertyIds: List<Long> = emptyList(),
)

@Serializable
data class MarketplacePreviewItem(
    @SerialName("property_id") val propertyId: Long,
    val title: String = "",
    val eligible: Boolean = false,
    val error: String? = null,
)

@Serializable
data class MarketplacePreview(
    @SerialName("default_days") val defaultDays: Int = 30,
    @SerialName("day_choices") val dayChoices: List<Int> = emptyList(),
    val items: List<MarketplacePreviewItem> = emptyList(),
    val total: Int = 0,
    @SerialName("eligible_count") val eligibleCount: Int = 0,
    @SerialName("blocked_count") val blockedCount: Int = 0,
)

@Serializable
data class MarketplaceBulkResult(
    @SerialName("published_ids") val publishedIds: List<Long> = emptyList(),
    @SerialName("published_count") val publishedCount: Int = 0,
    @SerialName("failed_count") val failedCount: Int = 0,
    val failed: List<MarketplacePreviewItem> = emptyList(),
)

@Serializable
data class MarketplaceStats(
    @SerialName("expiring_soon") val expiringSoon: Int = 0,
    val unpublished: Int = 0,
    val active: Int = 0,
    val paused: Int = 0,
    val expired: Int = 0,
    val removed: Int = 0,
    val suspended: Int = 0,
    val impressions: Long = 0,
    val contacts: Long = 0,
    val visits: Long = 0,
    @SerialName("share_views") val shareViews: Long = 0,
)
@Serializable
data class MarketplaceStatsResponse(val stats: MarketplaceStats)

@Serializable
data class MarketplacePublisherRow(
    val id: Long,
    @SerialName("property_id") val propertyId: Long,
    val title: String = "",
    val location: String = "",
    @SerialName("price_label") val priceLabel: String = "",
    val thumb: String = "",
    val state: MarketplaceState,
)
@Serializable
data class MarketplacePublisherPage(
    val items: List<MarketplacePublisherRow> = emptyList(),
    val page: Int = 1,
    val total: Int = 0,
    @SerialName("has_more") val hasMore: Boolean = false,
)
