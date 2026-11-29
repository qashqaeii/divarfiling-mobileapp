package ir.divarfiling.mobile.core.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class OpportunityRadarV2(
    val metric: String,
    val population: Int,
    val actionable: Int,
    @SerialName("excluded_health") val excludedHealth: Int,
    @SerialName("candidate_count") val candidateCount: Int,
    val counts: Map<String, Int>,
    val views: Map<String, List<OpportunityV2>>,
    val competition: NeighborhoodCompetitionV2,
    val methodology: RadarMethodologyV2,
)

@Serializable
data class OpportunityV2(
    @SerialName("listing_id") val listingId: Long,
    val url: String,
    val title: String,
    val city: String,
    val neighborhood: String,
    val street: String = "",
    val area: Double? = null,
    @SerialName("asking_metric") val askingMetric: Double,
    @SerialName("peer_median") val peerMedian: Double? = null,
    @SerialName("peer_count") val peerCount: Int,
    @SerialName("discount_pct") val discountPct: Double? = null,
    @SerialName("asking_total") val askingTotal: Double? = null,
    @SerialName("recorded_drop_pct") val recordedDropPct: Double? = null,
    @SerialName("advertiser_signal") val advertiserSignal: String,
    val health: String,
    val score: Int,
    val components: Map<String, Int>,
    val reasons: List<String>,
    val flags: Map<String, Boolean>,
)

@Serializable
data class NeighborhoodCompetitionV2(
    val groups: List<CompetitionGroupV2>,
    @SerialName("eligible_groups") val eligibleGroups: Int,
    @SerialName("minimum_group") val minimumGroup: Int,
    val basis: String,
)

@Serializable
data class CompetitionGroupV2(
    val city: String,
    val neighborhood: String,
    val count: Int,
    val official: Int,
    val disguised: Int,
    val owner: Int,
    val other: Int,
    @SerialName("consultant_share") val consultantShare: Double,
    @SerialName("owner_share") val ownerShare: Double,
)

@Serializable
data class RadarMethodologyV2(
    @SerialName("min_peers") val minPeers: Int,
    @SerialName("area_band_ratio") val areaBandRatio: Double,
    @SerialName("result_limit") val resultLimit: Int,
    @SerialName("score_basis") val scoreBasis: String,
    @SerialName("peer_basis") val peerBasis: String,
    val weights: Map<String, Int>,
)
