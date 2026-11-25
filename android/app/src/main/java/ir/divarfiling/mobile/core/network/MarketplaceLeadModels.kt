package ir.divarfiling.mobile.core.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MarketplaceLeadHistory(val id: Long, val title: String = "", val content: String = "", @SerialName("created_label") val date: String = "")

@Serializable
data class MarketplaceLead(
    val id: Long,
    val kind: String,
    val name: String = "",
    val phone: String = "",
    val message: String = "",
    val status: String = "",
    @SerialName("source_label") val source: String = "",
    @SerialName("lead_type") val type: String = "",
    @SerialName("created_label") val date: String = "",
    @SerialName("listing_title") val listingTitle: String = "",
    @SerialName("property_id") val propertyId: Long? = null,
    @SerialName("customer_id") val customerId: Long? = null,
    val converted: Boolean = false,
    @SerialName("can_convert") val canConvert: Boolean = false,
    @SerialName("can_assign") val canAssign: Boolean = false,
    @SerialName("assigned_name") val assignedName: String = "",
    @SerialName("can_follow_up") val canFollowUp: Boolean = false,
    @SerialName("next_follow_up_label") val nextFollowUp: String = "",
    val history: List<MarketplaceLeadHistory> = emptyList(),
) {
    val key: String get() = "$kind:$id"
}

@Serializable
data class MarketplaceLeadPage(
    val items: List<MarketplaceLead> = emptyList(),
    val page: Int = 1,
    val total: Int = 0,
    @SerialName("has_more") val hasMore: Boolean = false,
    @SerialName("new_count") val newCount: Int = 0,
    @SerialName("all_count") val allCount: Int = 0,
)

@Serializable
data class MarketplaceLeadAction(
    val action: String,
    val status: String? = null,
    @SerialName("member_id") val memberId: Long? = null,
    val days: Int? = null,
)

@Serializable
data class MarketplaceAdvisor(val id: Long, val name: String)
@Serializable
data class MarketplaceAdvisorChoices(val items: List<MarketplaceAdvisor> = emptyList())

@Serializable
data class MarketplaceBuyerMatch(
    val id: Long,
    val intent: String = "",
    val city: String = "",
    val districts: List<String> = emptyList(),
    @SerialName("property_type") val propertyType: String = "",
    @SerialName("budget_min") val budgetMin: Long? = null,
    @SerialName("budget_max") val budgetMax: Long? = null,
    @SerialName("deposit_max") val depositMax: Long? = null,
    @SerialName("rent_max") val rentMax: Long? = null,
    @SerialName("area_min") val areaMin: Int? = null,
    @SerialName("area_max") val areaMax: Int? = null,
    @SerialName("rooms_min") val roomsMin: Int? = null,
    @SerialName("need_parking") val needParking: Boolean = false,
    @SerialName("need_storage") val needStorage: Boolean = false,
    @SerialName("need_elevator") val needElevator: Boolean = false,
    @SerialName("created_label") val date: String = "",
)
@Serializable
data class MarketplaceBuyerMatchPage(
    val items: List<MarketplaceBuyerMatch> = emptyList(),
    val page: Int = 1,
    val total: Int = 0,
    @SerialName("has_more") val hasMore: Boolean = false,
    @SerialName("property_title") val propertyTitle: String = "",
)
