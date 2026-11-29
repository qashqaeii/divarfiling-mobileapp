package ir.divarfiling.mobile.core.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

@Serializable
data class DatasetCrmMatches(
    val limited: Boolean,
    @SerialName("contact_count") val contactCount: Int,
    @SerialName("contact_limit") val contactLimit: Int,
    @SerialName("match_limit") val matchLimit: Int,
    val items: List<DatasetCrmListing>,
    val scope: String,
)
@Serializable
data class DatasetCrmListing(
    @SerialName("listing_id") val listingId: Long, val title: String, val health: String,
    val matches: List<DatasetCrmContact>, @SerialName("match_count") val matchCount: Int,
    @SerialName("best_score") val bestScore: Int? = null, val eligible: Boolean, val reason: String,
)
@Serializable
data class DatasetCrmContact(
    @SerialName("customer_id") val customerId: Long, val name: String,
    @SerialName("customer_type") val customerType: String, val score: Int, val tier: String,
    val reasons: List<String> = emptyList(),
)
@Serializable
data class DatasetReminderResult(
    val ok: Boolean, val created: Boolean, @SerialName("reminder_id") val reminderId: Long,
    @SerialName("due_at") val dueAt: String,
)
@Serializable
data class EvidenceFact(
    val id: String, val topic: String, val label: String, val value: Double, val unit: String,
    val note: String, val action: String, val location: String? = null,
    @SerialName("sample_count") val sampleCount: Int? = null,
)
@Serializable
data class EvidenceRecommendation(@SerialName("fact_id") val factId: String, val section: String, val text: String)
@Serializable
data class EvidenceResponse(
    val facts: List<EvidenceFact>, val recommendations: List<EvidenceRecommendation>,
    val limitations: List<String>, val revision: String, @SerialName("generated_at") val generatedAt: String,
    val mode: String, val message: String? = null, val source: String? = null,
    @SerialName("ai_state") val aiState: String? = null, val audience: String? = null,
    @SerialName("filter_count") val filterCount: Int? = null,
    @SerialName("dataset_name") val datasetName: String? = null, val filters: JsonObject? = null,
)
