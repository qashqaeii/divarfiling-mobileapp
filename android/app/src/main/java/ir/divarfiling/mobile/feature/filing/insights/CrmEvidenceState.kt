package ir.divarfiling.mobile.feature.filing.insights

import ir.divarfiling.mobile.core.network.*
import java.net.URLEncoder

data class CrmIntelligenceState(
    val selectedIds: List<Long> = emptyList(), val loading: Boolean = false,
    val matches: DatasetCrmMatches? = null, val error: String? = null,
    val reminderLoading: Boolean = false, val reminder: DatasetReminderResult? = null,
    val reminderError: String? = null,
)
data class EvidenceState(val loading: Boolean = false, val mode: String? = null,
    val response: EvidenceResponse? = null, val error: String? = null)

internal fun evidenceFields(revision: String, mode: String, filters: Map<String,String>, question: String,
    topic: String, ai: Boolean, audience: String?): Map<String,String> {
    fun encode(s:String) = URLEncoder.encode(s,"UTF-8")
    return mapOf("revision" to revision, "mode" to mode, "question" to question.trim().take(500),
        "topic" to topic, "use_ai" to if(ai && audience==null) "1" else "0",
        "action" to if(audience==null) "answer" else "report", "audience" to (audience ?: "manager"),
        "filters" to filters.entries.joinToString("&") { encode(it.key)+"="+encode(it.value) })
}
