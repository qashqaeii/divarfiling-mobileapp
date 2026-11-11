package ir.divarfiling.mobile.feature.contracts

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

/** UI-only metadata: never change or translate the keys written to Django. */
internal data class HandoverStepInfo(val key: String, val title: String)

internal fun handoverStepTitle(key: String): String = when (key) {
    "basic" -> "تحویل و طرفین"
    "keys" -> "کلیدها"
    "meters" -> "کنتورها"
    "conditions" -> "وضعیت ملک"
    "equipment" -> "تجهیزات"
    "review" -> "بازبینی نهایی"
    else -> key.replace('_', ' ').ifBlank { "صورت‌جلسه تحویل" }
}

internal fun JsonObject?.handoverSteps(): List<HandoverStepInfo> {
    val elements = this?.get("display_steps") as? JsonArray ?: return emptyList()
    return elements.mapNotNull { element ->
        val obj = element as? JsonObject
        val pair = element as? JsonArray
        val key = (obj?.get("key") as? JsonPrimitive)?.contentOrNull
            ?: (pair?.getOrNull(0) as? JsonPrimitive)?.contentOrNull
        if (key.isNullOrBlank()) return@mapNotNull null
        val title = (obj?.get("label") as? JsonPrimitive)?.contentOrNull
            ?: (pair?.getOrNull(1) as? JsonPrimitive)?.contentOrNull
        HandoverStepInfo(key, title?.takeIf { it.isNotBlank() && it != key } ?: handoverStepTitle(key))
    }.distinctBy { it.key }
}

internal fun handoverCompletionPercent(
    wizard: JsonObject?,
    currentStep: String,
): Int {
    val fromServer = (wizard?.get("progress_pct") as? JsonPrimitive)
        ?.contentOrNull?.toFloatOrNull()
    if (fromServer != null) return fromServer.toInt().coerceIn(0, 100)
    val steps = wizard.handoverSteps()
    val index = steps.indexOfFirst { it.key == currentStep }
    return if (index >= 0 && steps.isNotEmpty()) {
        ((index + 1) * 100 / steps.size).coerceIn(0, 100)
    } else 0
}

/** Existing published records are not publish successes for the current screen. */
internal fun handoverPublishedNow(submittedHere: Boolean, isPublished: Boolean): Boolean =
    submittedHere && isPublished

internal fun handoverStatusTone(status: String): String = when (status.lowercase()) {
    "ok", "accepted", "confirmed", "published", "finalized" -> "success"
    "minor", "unchecked", "pending", "draft" -> "warning"
    "repair", "damaged", "rejected", "failed" -> "error"
    else -> "neutral"
}
