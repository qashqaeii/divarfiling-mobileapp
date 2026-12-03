package ir.divarfiling.mobile.core.network

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class AgencyMapPoint(
    @SerialName("item_id") val itemId: Long,
    val lat: Double,
    val lng: Double,
    val title: String = "",
    val city: String = "",
    val neighborhood: String = "",
    @SerialName("deal_mode") val dealMode: String = "",
    @SerialName("property_type") val propertyType: String = "",
    @SerialName("price_label") val priceLabel: String = "",
    val area: Double? = null,
    val availability: String = "",
    val mine: Boolean = false,
    val color: String = "#2563eb",
    @SerialName("thumbnail_url") val thumbnailUrl: String = "",
    val metrics: Map<String, Double?> = emptyMap(),
    val rooms: String = "",
    @SerialName("build_year") val buildYear: Int? = null,
    val floor: Int? = null,
)

@Serializable
data class AgencySharedMapPayload(
    val markers: List<AgencyMapPoint> = emptyList(),
    val total: Int = 0,
    @SerialName("geo_count") val geoCount: Int = 0,
    @SerialName("missing_count") val missingCount: Int = 0,
    @SerialName("visible_count") val visibleCount: Int = 0,
    val truncated: Boolean = false,
    val approximate: Boolean = true,
)
