package ir.divarfiling.mobile.data.repository

import ir.divarfiling.mobile.core.database.SyncQueueDao
import ir.divarfiling.mobile.core.network.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject

/** One acknowledgement path for every caller. Never delete unacknowledged operations. */
internal object SyncQueuePush {
    private val mutex = Mutex()
    suspend fun send(api: MobileApi, queue: SyncQueueDao, json: Json): Pair<Int, Int> = mutex.withLock {
        val pending = queue.getPending()
        if (pending.isEmpty()) return@withLock 0 to 0
        val operations = pending.mapNotNull { row ->
            val payload = runCatching { json.parseToJsonElement(row.payloadJson) as? JsonObject }.getOrNull()
            if (payload == null) {
                queue.incrementRetry(row.opId)
                null
            } else SyncOperation(row.opId, row.entity, row.action, payload)
        }
        if (operations.isEmpty()) return@withLock 0 to pending.size
        val response = api.syncPush(SyncPushRequest(operations))
        check(response.ok) { response.error ?: "ارسال صف ناموفق بود" }
        val result = response.requireData<SyncPushResultData>(json)
        val submitted = operations.map { it.opId }.toSet()
        val acknowledged = acknowledgedIds(submitted, result)
        acknowledged.forEach { queue.delete(it) }
        val unresolved = submitted - acknowledged
        unresolved.forEach { queue.incrementRetry(it) }
        acknowledged.size to (unresolved.size + pending.size - operations.size)
    }
}

internal fun acknowledgedIds(submitted: Set<String>, result: SyncPushResultData): Set<String> {
    val conflicts = result.conflicts.map { it.opId }.toSet()
    return result.mapped.map { it.opId }.filter { it in submitted && it !in conflicts }.toSet()
}
