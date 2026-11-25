package ir.divarfiling.mobile.data.repository

import ir.divarfiling.mobile.core.database.SyncQueueDao
import ir.divarfiling.mobile.core.network.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject

/** Only server-acknowledged operations are removed. Permanent conflicts are quarantined per account. */
internal object SyncQueuePush {
    private val mutex = Mutex()
    private const val MAX_BATCHES_PER_SYNC = 10

    suspend fun send(api: MobileApi, queue: SyncQueueDao, json: Json, userId: Long): Pair<Int, Int> = mutex.withLock {
        if (userId <= 0L) return@withLock 0 to 0
        var totalAcknowledged = 0
        var totalConflicts = 0

        repeat(MAX_BATCHES_PER_SYNC) {
            val pending = queue.getPending(userId)
            if (pending.isEmpty()) return@withLock totalAcknowledged to totalConflicts

            val malformed = mutableSetOf<String>()
            val operations = pending.mapNotNull { row ->
                val payload = runCatching { json.parseToJsonElement(row.payloadJson) as? JsonObject }.getOrNull()
                if (payload == null) {
                    malformed += row.opId
                    queue.markConflict(
                        row.opId, userId, "invalid_local_payload",
                        "ساختار عملیات ذخیره‌شده قابل خواندن نیست؛ برای جلوگیری از ارسال ناقص متوقف شد.",
                    )
                    null
                } else SyncOperation(row.opId, row.entity, row.action, payload)
            }
            totalConflicts += malformed.size
            if (operations.isEmpty()) return@repeat

            val response = api.syncPush(SyncPushRequest(operations))
            check(response.ok) { response.error ?: "ارسال صف ناموفق بود" }
            val result = response.requireData<SyncPushResultData>(json)
            val submitted = operations.map { it.opId }.toSet()
            val acknowledged = acknowledgedIds(submitted, result)
            acknowledged.forEach { queue.delete(it, userId) }

            val conflicts = result.conflicts.filter { it.opId in submitted }.associateBy { it.opId }
            var permanentConflicts = 0
            for ((opId, conflict) in conflicts) {
                if (opId in acknowledged) continue
                if (conflict.reason == "in_progress") {
                    queue.incrementRetry(opId, userId)
                } else {
                    queue.markConflict(opId, userId, conflict.reason.ifBlank { "conflict" }, conflictMessage(conflict.reason))
                    permanentConflicts++
                }
            }
            val transientOrUnresolved = submitted - acknowledged - conflicts.keys
            transientOrUnresolved.forEach { queue.incrementRetry(it, userId) }

            totalAcknowledged += acknowledged.size
            totalConflicts += permanentConflicts
            // Stop when this batch made no durable progress (e.g. server still processing).
            if (acknowledged.isEmpty() && permanentConflicts == 0 && malformed.isEmpty()) {
                return@withLock totalAcknowledged to totalConflicts
            }
        }
        totalAcknowledged to totalConflicts
    }

    private fun conflictMessage(reason: String): String = when (reason) {
        "invalid_payload" -> "ساختار اطلاعات ارسالی معتبر نبود."
        "payload_mismatch" -> "شناسه این عملیات قبلاً با اطلاعات متفاوت استفاده شده است."
        "not_found" -> "مخاطب یا یادآور مرتبط دیگر در دسترس نیست."
        "unsupported" -> "این نوع عملیات در نسخه فعلی سرور پشتیبانی نمی‌شود."
        "invalid_local_payload" -> "اطلاعات ذخیره‌شده در دستگاه قابل خواندن نیست."
        else -> "سرور این عملیات را نپذیرفت؛ پیش از ثبت دوباره، پرونده را بررسی کنید."
    }
}

internal fun acknowledgedIds(submitted: Set<String>, result: SyncPushResultData): Set<String> {
    val conflicts = result.conflicts.map { it.opId }.toSet()
    return result.mapped.map { it.opId }.filter { it in submitted && it !in conflicts }.toSet()
}
