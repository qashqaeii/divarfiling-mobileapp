package ir.divarfiling.mobile.core.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GeoIntelligenceV2(
    val metric: String,
    @SerialName("baseline_median") val baselineMedian: Double? = null,
    val total: Int,
    val coverage: GeoCoverageV2,
    val cells: List<GeoCellV2> = emptyList(),
    @SerialName("eligible_cells") val eligibleCells: Int,
    val neighborhoods: List<GeoGroupV2> = emptyList(),
    @SerialName("neighborhood_groups") val neighborhoodGroups: Int,
    val streets: List<GeoGroupV2> = emptyList(),
    @SerialName("street_groups") val streetGroups: Int,
    val methodology: GeoMethodologyV2,
)
@Serializable
data class GeoCoverageV2(
    @SerialName("valid_coordinate_count") val validCoordinateCount: Int,
    @SerialName("grid_eligible_count") val gridEligibleCount: Int,
    @SerialName("shown_count") val shownCount: Int,
    @SerialName("sparse_hidden_count") val sparseHiddenCount: Int,
    @SerialName("cap_hidden_count") val capHiddenCount: Int,
    val accuracy: Map<String, Int> = emptyMap(),
)
@Serializable
data class GeoCellV2(
    val id: String,
    val bounds: List<List<Double>>,
    val count: Int,
    val median: Double? = null,
    @SerialName("relative_pct") val relativePct: Double? = null,
    val insights: GeoCellInsightsV2 = GeoCellInsightsV2(),
)
@Serializable
data class GeoCellInsightsV2(
    val owner: GeoMetricV2? = null,
    val competition: GeoMetricV2? = null,
    val freshness: GeoMetricV2? = null,
    val active: GeoMetricV2? = null,
    val area: GeoMetricV2? = null,
    val age: GeoMetricV2? = null,
    val dispersion: GeoMetricV2? = null,
    @SerialName("reported_area") val reportedArea: GeoReportedAreaV2? = null,
)
@Serializable
data class GeoMetricV2(val value: Double?, val count: Int, val numerator: Int? = null)
@Serializable
data class GeoReportedAreaV2(val city: String, val neighborhood: String, val count: Int)
@Serializable
data class GeoGroupV2(
    val city: String, val neighborhood: String? = null, val street: String? = null,
    val count: Int, val median: Double? = null,
    @SerialName("relative_pct") val relativePct: Double? = null,
)
@Serializable
data class GeoMethodologyV2(
    @SerialName("grid_degrees") val gridDegrees: Double,
    @SerialName("min_density_count") val minDensityCount: Int,
    @SerialName("min_price_count") val minPriceCount: Int,
    @SerialName("min_insight_count") val minInsightCount: Int,
    @SerialName("max_radius_m") val maxRadiusM: Int,
    @SerialName("max_cells") val maxCells: Int,
    @SerialName("max_groups") val maxGroups: Int,
    val basis: String,
)
@Serializable
data class MarketTimelineV2(
    val publication: List<TimelineWeekV2> = emptyList(),
    @SerialName("publication_metric") val publicationMetric: String,
    @SerialName("history_metric") val historyMetric: String,
    @SerialName("history_limited") val historyLimited: Boolean,
    @SerialName("token_count") val tokenCount: Int,
    @SerialName("history_token_count") val historyTokenCount: Int? = null,
    val weeks: Int,
    @SerialName("min_price_count") val minPriceCount: Int,
    val history: List<TimelineWeekV2> = emptyList(),
)
@Serializable
data class TimelineWeekV2(
    val week: String, val count: Int, val median: Double? = null,
    val partial: Boolean = false,
    val increased: Int? = null, val decreased: Int? = null, val unchanged: Int? = null,
    @SerialName("compared_tokens") val comparedTokens: Int? = null,
)
@Serializable
data class DatasetHealthV2(
    val population: Int,
    @SerialName("completeness_score") val completenessScore: Int? = null,
    val completeness: List<CompletenessV2> = emptyList(),
    val freshness: Map<String, Int> = emptyMap(),
    @SerialName("check_recency") val checkRecency: Map<String, Int> = emptyMap(),
    val status: Map<String, Int> = emptyMap(),
    @SerialName("quality_counts") val qualityCounts: Map<String, Int> = emptyMap(),
    @SerialName("as_of") val asOf: String,
    val basis: String,
    @SerialName("health_basis") val healthBasis: String,
)
@Serializable
data class CompletenessV2(val key: String, val known: Int, val missing: Int, val pct: Double? = null)
