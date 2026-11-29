package ir.divarfiling.mobile.core.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PriceIntelligence(
    val metrics: Map<String, PriceMetric> = emptyMap(),
    @SerialName("minimum_group") val minimumGroup: Int = 5,
    val basis: String = "",
    val comparisons: String = "",
)

@Serializable
data class PriceMetric(
    val count: Int,
    val summary: IntelligenceDistribution,
    val histogram: List<PriceHistogramBin> = emptyList(),
    val box: PriceBox? = null,
    val density: PriceDensity? = null,
    val segments: Map<String, List<PriceSegment>> = emptyMap(),
    val amenities: List<PriceAmenity> = emptyList(),
)

@Serializable
data class PriceHistogramBin(val low: Double, val high: Double, val count: Int)

@Serializable
data class PriceBox(
    val min: Double, val max: Double, val p25: Double, val median: Double, val p75: Double,
    @SerialName("whisker_low") val whiskerLow: Double,
    @SerialName("whisker_high") val whiskerHigh: Double,
    @SerialName("outside_count") val outsideCount: Int,
    val count: Int,
)

@Serializable
data class PriceDensity(
    val count: Int,
    @SerialName("x_edges") val xEdges: List<Double>,
    @SerialName("y_edges") val yEdges: List<Double>,
    val cells: List<PriceDensityCell>,
)

@Serializable
data class PriceDensityCell(val x: Int, val y: Int, val count: Int)

@Serializable
data class PriceSegment(val label: String, val count: Int, val median: Double? = null,
    val p25: Double? = null, val p75: Double? = null)

@Serializable
data class PriceAmenity(
    val key: String,
    val label: String,
    @SerialName("with") val withAmenity: IntelligenceDistribution,
    @SerialName("without") val withoutAmenity: IntelligenceDistribution,
    @SerialName("difference_pct") val differencePct: Double? = null,
)
