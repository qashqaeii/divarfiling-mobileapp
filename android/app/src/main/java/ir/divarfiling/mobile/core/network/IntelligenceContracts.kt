package ir.divarfiling.mobile.core.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

/** Exact shared engine envelope. Detailed section DTOs will grow alongside their native screens. */
@Serializable
data class DatasetIntelligenceV2(
    @SerialName("schema_version") val schemaVersion: Int,
    val revision: String,
    @SerialName("generated_at") val generatedAt: String,
    val dataset: IntelligenceDataset,
    val filters: JsonObject,
    val counts: IntelligenceCounts,
    val cohorts: Map<String, IntelligenceCohort>,
    val advertisers: Map<String, Int> = emptyMap(),
    val health: Map<String, Int> = emptyMap(),
    @SerialName("dataset_health") val datasetHealth: DatasetHealthV2? = null,
    @SerialName("price_history") val priceHistory: JsonObject? = null,
    val methodology: IntelligenceMethodology,
)

@Serializable
data class IntelligenceDataset(
    val id: String,
    val name: String,
    @SerialName("transaction_type") val transactionType: String? = null,
    val mode: String,
)

@Serializable
data class IntelligenceCounts(
    val dataset: Int,
    val selected: Int,
    val unique: Int,
    @SerialName("duplicates_removed") val duplicatesRemoved: Int,
    @SerialName("future_removed") val futureRemoved: Int,
    @SerialName("ambiguous_transaction") val ambiguousTransaction: Int,
    @SerialName("unclassified_transaction") val unclassifiedTransaction: Int,
)

@Serializable
data class IntelligenceCohort(
    val mode: String,
    val metric: String,
    @SerialName("input_count") val inputCount: Int,
    @SerialName("invalid_metric_count") val invalidMetricCount: Int,
    @SerialName("outlier_removed_count") val outlierRemovedCount: Int,
    @SerialName("analyzed_count") val analyzedCount: Int,
    val statistics: Map<String, IntelligenceDistribution>,
    val confidence: JsonObject,
    @SerialName("price_intelligence") val priceIntelligence: PriceIntelligence? = null,
    @SerialName("geo_intelligence") val geoIntelligence: GeoIntelligenceV2? = null,
    @SerialName("opportunity_radar") val opportunityRadar: OpportunityRadarV2? = null,
    @SerialName("market_timeline") val marketTimeline: MarketTimelineV2? = null,
)

@Serializable
data class IntelligenceDistribution(
    val count: Int = 0,
    val median: Double? = null,
    val mean: Double? = null,
    val min: Double? = null,
    val max: Double? = null,
    @SerialName("p25") val q1: Double? = null,
    @SerialName("p75") val q3: Double? = null,
    val p10: Double? = null,
    val p90: Double? = null,
    val cv: Double? = null,
)

@Serializable
data class IntelligenceMethodology(
    val currency: String,
    val prices: String,
    @SerialName("unknown_health_is_active") val unknownHealthIsActive: Boolean,
    @SerialName("rent_conversion_ratio") val rentConversionRatio: Double,
    @SerialName("cache_ttl_seconds") val cacheTtlSeconds: Int,
)

@Serializable
data class MapBootstrapV3(
    @SerialName("schema_version") val schemaVersion: Int,
    @SerialName("dataset_id") val datasetId: String,
    val name: String, val city: String,
    @SerialName("geo_count") val geoCount: Int,
    val bounds: List<List<Double>>,
)

@Serializable
data class DatasetMapV3(
    @SerialName("schema_version") val schemaVersion: Int,
    val count: Int,
    @SerialName("candidate_count") val candidateCount: Int,
    val counts: MapSellerCountsV3,
    @SerialName("comparison_scope") val comparisonScope: String,
    @SerialName("geo_scope") val geoScope: String,
    val layer: String,
    val mode: String,
    @SerialName("page_count") val pageCount: Int,
    val page: Int?,
    @SerialName("point_limit") val pointLimit: Int,
    val markers: List<MapPointV3>,
    val cells: List<MapCellV3>,
    @SerialName("layer_meta") val layerMeta: MapLayerMetaV3? = null,
)

@Serializable
data class MapSellerCountsV3(
    @SerialName("consultant_count") val consultantCount: Int,
    @SerialName("disguised_consultant_count") val disguisedCount: Int,
    @SerialName("genuine_personal_count") val genuineCount: Int,
    @SerialName("unknown_count") val unknownCount: Int,
    @SerialName("personal_count") val personalCount: Int,
)

@Serializable
data class MapPointV3(
    val id: Long,
    val lat: Double,
    val lng: Double,
    val token: String? = null,
    val title: String? = null,
    val price: Double? = null,
    val area: Double? = null,
    @SerialName("price_label") val priceLabel: String? = null,
    @SerialName("deposit_label") val depositLabel: String? = null,
    @SerialName("rent_label") val rentLabel: String? = null,
    @SerialName("advertiser_signal") val advertiserSignal: String? = null,
    @SerialName("seller_type") val sellerType: String? = null,
    @SerialName("location_kind") val locationKind: String? = null,
    @SerialName("location_radius_m") val locationRadiusM: Int? = null,
    @SerialName("location_label") val locationLabel: String? = null,
    @SerialName("market_tier") val marketTier: String? = null,
    @SerialName("value_score") val valueScore: Double? = null,
    @SerialName("layer_value") val layerValue: Double? = null,
    @SerialName("tx_mode") val transactionMode: String? = null,
    @SerialName("peer_count") val peerCount: Int? = null,
    val neighborhood: String? = null,
    val city: String? = null,
    val street: String? = null,
    val thumb: String? = null,
    val link: String? = null,
)

@Serializable
data class MapCellV3(
    val id: String,
    val count: Int,
    val lat: Double,
    val lng: Double,
    val bounds: List<List<Double>>,
    val counts: MapSellerCountsV3,
    val metric: MapCellMetricV3? = null,
)

@Serializable
data class MapCellMetricV3(val value: Double?, val known: Int, val total: Int)

@Serializable
data class MapLayerMetaV3(
    val key: String,
    val label: String,
    val unit: String,
    val statistic: String,
    val minimum: Int,
    val breaks: List<Double>,
    val known: Int,
    val total: Int,
    val scope: String,
    @SerialName("health_unavailable") val healthUnavailable: Boolean = false,
    @SerialName("displayed_cells") val displayedCells: Int? = null,
    @SerialName("total_cells") val totalCells: Int? = null,
)

fun validateContract(data: Any?): Boolean = when (data) {
    is DatasetIntelligenceV2 -> data.schemaVersion == 2 && data.revision.isNotBlank()
    is MapBootstrapV3 -> data.schemaVersion == 3 && data.geoCount >= 0 &&
        (if (data.geoCount == 0) data.bounds.isEmpty() else data.bounds.size == 2 && data.bounds.all { it.size == 2 && it.all(Double::isFinite) } &&
            data.bounds[0][0] in -90.0..90.0 && data.bounds[1][0] in data.bounds[0][0]..90.0 &&
            data.bounds[0][1] in -180.0..180.0 && data.bounds[1][1] in data.bounds[0][1]..180.0)
    is DatasetMapV3 -> data.schemaVersion == 3 && data.mode in setOf("points", "clusters") &&
        data.count >= 0 && data.pageCount >= 1 && data.pointLimit in 1..800 &&
        (if (data.mode == "points") data.page != null && data.page in 0 until data.pageCount && data.markers.size <= data.pointLimit && data.cells.isEmpty()
         else data.page == null && data.markers.isEmpty())
    is ValuationCatalog -> true
    is ValuationResult -> data.subject.mode in setOf("sale", "rent") &&
        (!data.available || (data.estimate?.let { it.low > 0 && it.low <= it.central && it.central <= it.high } == true))
    is DatasetCrmMatches -> !data.limited && data.items.all { it.listingId > 0 }
    is DatasetReminderResult -> data.ok && data.reminderId > 0 && data.dueAt.isNotBlank()
    is EvidenceResponse -> data.revision.isNotBlank() && data.mode in setOf("sale","rent")
    else -> false
}
