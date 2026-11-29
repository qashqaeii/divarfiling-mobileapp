package ir.divarfiling.mobile.core.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ValuationCatalog(val cities: List<ValuationCity>)
@Serializable
data class ValuationCity(val name: String, val count: Int, val neighborhoods: List<ValuationNeighborhood>, val streets: List<ValuationLocation>)
@Serializable
data class ValuationNeighborhood(val name: String, val count: Int, val streets: List<ValuationLocation>)
@Serializable
data class ValuationLocation(val name: String, val count: Int)

@Serializable
data class ValuationSubject(
    val mode: String, val city: String, val neighborhood: String, val street: String,
    @SerialName("property_type") val propertyType: String, val area: Double,
    val rooms: Int? = null, @SerialName("build_year") val buildYear: Int? = null,
    val floor: Int? = null, val asking: Long? = null,
    @SerialName("subject_id") val subjectId: Long? = null,
    val parking: Boolean? = null, val elevator: Boolean? = null, val storage: Boolean? = null,
)
@Serializable
data class ValuationRange(val low: Long, val central: Long, val high: Long)
@Serializable
data class ValuationPeer(
    @SerialName("listing_id") val listingId: Long, val title: String, val area: Double,
    val price: Double, val normalized: Double, @SerialName("age_days") val ageDays: Int,
    @SerialName("build_year") val buildYear: Int? = null, val rooms: Int? = null,
    val floor: Int? = null, val health: String, val street: String, val neighborhood: String,
    val distance: Double, val url: String,
)
@Serializable
data class ValuationNeighborhoodReference(
    @SerialName("eligible_count") val eligibleCount: Int, val estimate: ValuationRange? = null,
    @SerialName("used_count") val usedCount: Int = 0,
)
@Serializable
data class ValuationStreet(
    val street: String, val neighborhood: String, val count: Int,
    @SerialName("eligible_count") val eligibleCount: Int,
    val low: Long, val central: Long, val high: Long,
)
@Serializable
data class ValuationMethodology(
    val basis: String, @SerialName("max_age_days") val maxAgeDays: Int,
    @SerialName("area_tolerance_pct") val areaTolerancePct: Int,
    @SerialName("minimum_peers") val minimumPeers: Int,
    @SerialName("maximum_peers") val maximumPeers: Int,
    @SerialName("rent_conversion_ratio") val rentConversionRatio: Double,
    @SerialName("global_price_filters_applied") val globalPriceFiltersApplied: Boolean,
    @SerialName("street_exact") val streetExact: Boolean, val range: String,
)
@Serializable
data class ValuationResult(
    val available: Boolean, @SerialName("eligible_count") val eligibleCount: Int,
    val minimum: Int? = null, @SerialName("used_count") val usedCount: Int? = null,
    val peers: List<ValuationPeer> = emptyList(), val estimate: ValuationRange? = null,
    @SerialName("evidence_score") val evidenceScore: Int? = null,
    @SerialName("evidence_level") val evidenceLevel: String? = null,
    @SerialName("dispersion_pct") val dispersionPct: Double? = null,
    @SerialName("last_known_active_count") val lastKnownActiveCount: Int? = null,
    @SerialName("asking_difference_pct") val askingDifferencePct: Double? = null,
    val scenarios: Map<String, Long> = emptyMap(),
    @SerialName("location_scope") val locationScope: String,
    @SerialName("neighborhood_reference") val neighborhoodReference: ValuationNeighborhoodReference? = null,
    @SerialName("street_comparison") val streetComparison: List<ValuationStreet> = emptyList(),
    val subject: ValuationSubject, @SerialName("as_of") val asOf: String,
    @SerialName("source_count") val sourceCount: Int, val methodology: ValuationMethodology,
)
