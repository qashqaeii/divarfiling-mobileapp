package ir.divarfiling.mobile.data.repository

import ir.divarfiling.mobile.core.database.ContactCacheDao
import ir.divarfiling.mobile.core.database.CachedContactEntity
import ir.divarfiling.mobile.core.database.CachedDealEntity
import ir.divarfiling.mobile.core.database.CachedPropertyEntity
import ir.divarfiling.mobile.core.database.CachedReminderEntity
import ir.divarfiling.mobile.core.database.DealCacheDao
import ir.divarfiling.mobile.core.database.PropertyCacheDao
import ir.divarfiling.mobile.core.database.ReminderCacheDao
import ir.divarfiling.mobile.core.database.SyncQueueDao
import ir.divarfiling.mobile.core.database.SyncQueueEntity
import ir.divarfiling.mobile.core.datastore.SessionStore
import ir.divarfiling.mobile.core.session.SessionTransitionGuard
import ir.divarfiling.mobile.core.notifications.ReminderSyncManager
import ir.divarfiling.mobile.core.network.ContactDto
import ir.divarfiling.mobile.core.network.DealDto
import ir.divarfiling.mobile.core.network.MobileApi
import ir.divarfiling.mobile.core.network.PropertyDto
import ir.divarfiling.mobile.core.network.ReminderDto
import ir.divarfiling.mobile.core.network.SyncOperation
import ir.divarfiling.mobile.core.network.SyncPullData
import ir.divarfiling.mobile.core.network.SyncPushRequest
import ir.divarfiling.mobile.core.network.requireData
import kotlinx.serialization.json.Json
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.withLock
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

data class SyncResult(
    val pushedCount: Int = 0,
    val conflictCount: Int = 0,
    val contactsPulled: Int = 0,
    val dealsPulled: Int = 0,
    val propertiesPulled: Int = 0,
    val remindersPulled: Int = 0,
    val serverTime: String? = null,
)

@Singleton
class SyncRepository @Inject constructor(
    private val api: MobileApi,
    private val sessionStore: SessionStore,
    private val contactCache: ContactCacheDao,
    private val dealCache: DealCacheDao,
    private val propertyCache: PropertyCacheDao,
    private val reminderCache: ReminderCacheDao,
    private val syncQueue: SyncQueueDao,
    private val reminderSyncManager: ReminderSyncManager,
    private val json: Json,
    private val sessionGuard: SessionTransitionGuard,
) {
    suspend fun getPendingCount(): Int = sessionGuard.mutex.withLock {
        val userId = sessionStore.getUser()?.id ?: return@withLock 0
        syncQueue.adoptUnowned(userId)
        syncQueue.countPending(userId)
    }

    suspend fun getConflictCount(): Int = sessionGuard.mutex.withLock {
        val userId = sessionStore.getUser()?.id ?: return@withLock 0
        syncQueue.adoptUnowned(userId)
        syncQueue.countConflicts(userId)
    }

    suspend fun getConflicts(): List<SyncQueueEntity> = sessionGuard.mutex.withLock {
        val userId = sessionStore.getUser()?.id ?: return@withLock emptyList()
        syncQueue.adoptUnowned(userId)
        syncQueue.getConflicts(userId)
    }

    suspend fun discardConflict(opId: String): Boolean = sessionGuard.mutex.withLock {
        val userId = sessionStore.getUser()?.id ?: return@withLock false
        syncQueue.discardConflict(opId, userId) > 0
    }

    private val syncMutex = kotlinx.coroutines.sync.Mutex()

    suspend fun syncAll(): ApiResult<SyncResult> = sessionGuard.mutex.withLock session@ {
        syncMutex.withLock sync@ {
        try {
            val userId = sessionStore.getUser()?.id
                ?: return@sync ApiResult.Error("نشست فعال نیست؛ برای همگام‌سازی دوباره وارد شوید.", "AUTH_REQUIRED")
            syncQueue.adoptUnowned(userId)
            val pushed = pushPending(userId)
            val since = sessionStore.getLastSyncAt()
            var cursor: String? = null
            val seenCursors = mutableSetOf<String>()
            var lastData: SyncPullData? = null
            var contactsPulled = 0
            var dealsPulled = 0
            var propertiesPulled = 0
            var remindersPulled = 0
            do {
                val response = api.syncPull(
                    since = if (cursor == null) since else null,
                    cursor = cursor,
                )
                if (!response.ok) {
                    return@sync ApiResult.Error(response.error ?: "خطا در دریافت sync")
                }
                val data = response.requireData<SyncPullData>(json)
                if (sessionStore.getUser()?.id != userId) {
                    return@sync ApiResult.Error("حساب کاربری هنگام همگام‌سازی تغییر کرد؛ دوباره تلاش کنید.", "SESSION_CHANGED")
                }
                mergePull(data)
                data.reminders?.let { batch ->
                    batch.deletedIds.forEach { reminderSyncManager.cancelReminder(it) }
                    if (batch.upserted.isNotEmpty()) {
                        reminderSyncManager.applyReminders(batch.upserted)
                    }
                }
                contactsPulled += data.contacts?.upserted?.size ?: 0
                dealsPulled += data.deals?.upserted?.size ?: 0
                propertiesPulled += data.properties?.upserted?.size ?: 0
                remindersPulled += data.reminders?.upserted?.size ?: 0
                lastData = data
                cursor = if (data.hasMore) {
                    val next = data.nextCursor
                    if (next.isNullOrBlank() || !seenCursors.add(next))
                        return@sync ApiResult.Error("صفحه‌بندی همگام‌سازی ناقص است؛ دوباره تلاش کنید.")
                    next
                } else null
            } while (cursor != null)
            lastData?.serverTime?.let { sessionStore.setLastSyncAt(it) }
            ApiResult.Success(
                SyncResult(
                    pushedCount = pushed.first,
                    conflictCount = pushed.second,
                    contactsPulled = contactsPulled,
                    dealsPulled = dealsPulled,
                    propertiesPulled = propertiesPulled,
                    remindersPulled = remindersPulled,
                    serverTime = lastData?.serverTime,
                ),
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "خطای sync")
        }
        }
    }

    private suspend fun mergePull(data: SyncPullData) {
        data.contacts?.let { batch ->
            if (batch.upserted.isNotEmpty()) {
                contactCache.upsertAll(batch.upserted.map { it.toEntity() })
            }
            if (batch.deletedIds.isNotEmpty()) contactCache.deleteByIds(batch.deletedIds)
        }
        data.deals?.let { batch ->
            if (batch.upserted.isNotEmpty()) {
                dealCache.upsertAll(batch.upserted.map { it.toEntity() })
            }
            if (batch.deletedIds.isNotEmpty()) dealCache.deleteByIds(batch.deletedIds)
        }
        data.properties?.let { batch ->
            if (batch.upserted.isNotEmpty()) {
                propertyCache.upsertAll(batch.upserted.map { it.toEntity() })
            }
            if (batch.deletedIds.isNotEmpty()) {
                propertyCache.deleteByIds(batch.deletedIds)
            }
        }
        data.reminders?.let { batch ->
            if (batch.upserted.isNotEmpty()) {
                reminderCache.upsertAll(batch.upserted.mapNotNull { it.toEntity() })
            }
            if (batch.deletedIds.isNotEmpty()) {
                reminderCache.deleteByIds(batch.deletedIds)
            }
        }
    }

    suspend fun pushPending(): Pair<Int, Int> = sessionGuard.mutex.withLock {
        val userId = sessionStore.getUser()?.id ?: return@withLock 0 to 0
        syncQueue.adoptUnowned(userId)
        pushPending(userId)
    }

    private suspend fun pushPending(userId: Long): Pair<Int, Int> =
        SyncQueuePush.send(api, syncQueue, json, userId)

    suspend fun enqueue(entity: String, action: String, payload: Map<String, String>) = sessionGuard.mutex.withLock {
        val userId = sessionStore.getUser()?.id ?: return@withLock
        val jsonPayload = json.encodeToString(
            kotlinx.serialization.serializer<Map<String, String>>(),
            payload,
        )
        syncQueue.insert(
            SyncQueueEntity(
                opId = UUID.randomUUID().toString(),
                entity = entity,
                action = action,
                payloadJson = jsonPayload,
                createdAt = System.currentTimeMillis(),
                ownerUserId = userId,
            ),
        )
    }

    private fun ContactDto.toEntity() = CachedContactEntity(
        id = id,
        fullName = fullName,
        phone = phone,
        customerType = customerType,
        status = status,
        updatedAt = updatedAt,
    )

    private fun DealDto.toEntity() = CachedDealEntity(
        id = id,
        title = title,
        stage = stage,
        amount = amount,
        customerId = customerId,
        updatedAt = updatedAt,
    )

    private fun PropertyDto.toEntity() = CachedPropertyEntity(
        id = id,
        title = title,
        city = city,
        district = district,
        transactionStatus = transactionStatus,
        salePrice = salePrice,
        updatedAt = updatedAt,
    )

    private fun ReminderDto.toEntity(): CachedReminderEntity? {
        val reminderId = id ?: return null
        return CachedReminderEntity(
            id = reminderId,
            title = title,
            contactId = contactId,
            dueAt = dueAt,
            done = done,
        )
    }

    private fun SyncQueueEntity.toSyncOperation(json: Json): SyncOperation {
        val payloadElement = json.parseToJsonElement(payloadJson)
        val payloadObj = payloadElement as? kotlinx.serialization.json.JsonObject
            ?: kotlinx.serialization.json.JsonObject(emptyMap())
        return SyncOperation(
            opId = opId,
            entity = entity,
            action = action,
            payload = payloadObj,
        )
    }
}
