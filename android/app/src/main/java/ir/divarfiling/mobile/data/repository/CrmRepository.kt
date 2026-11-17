package ir.divarfiling.mobile.data.repository

import android.content.Context
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import ir.divarfiling.mobile.core.database.CachedContactEntity
import ir.divarfiling.mobile.core.database.ContactCacheDao
import ir.divarfiling.mobile.core.database.SyncQueueDao
import ir.divarfiling.mobile.core.database.SyncQueueEntity
import ir.divarfiling.mobile.core.notifications.ReminderAlarmScheduler
import ir.divarfiling.mobile.core.notifications.ReminderLocalStore
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.network.ActivityCreateRequest
import ir.divarfiling.mobile.core.network.ActivityDto
import ir.divarfiling.mobile.core.network.ContactDetailData
import ir.divarfiling.mobile.core.network.ContactDto
import ir.divarfiling.mobile.core.network.ContactMatchesData
import ir.divarfiling.mobile.core.network.ContactSuggestRequest
import ir.divarfiling.mobile.core.network.ContactSuggestResponse
import ir.divarfiling.mobile.core.network.ContactArchivePatchRequest
import ir.divarfiling.mobile.core.network.ContactBulkArchiveRequest
import ir.divarfiling.mobile.core.network.ContactBulkArchiveResultDto
import ir.divarfiling.mobile.core.network.ContactRestorePatchRequest
import ir.divarfiling.mobile.core.network.ContactUpdateRequest
import ir.divarfiling.mobile.core.network.CrmNeighborhoodsData
import ir.divarfiling.mobile.core.network.CustomerDocumentDto
import ir.divarfiling.mobile.core.network.LinkListingRequest
import ir.divarfiling.mobile.core.network.MobileApi
import ir.divarfiling.mobile.core.network.NoteCreateRequest
import ir.divarfiling.mobile.core.network.PaginatedResult
import ir.divarfiling.mobile.core.network.PropertyMatchDto
import ir.divarfiling.mobile.core.network.PostCallResolveData
import ir.divarfiling.mobile.core.network.PostCallResolveRequest
import ir.divarfiling.mobile.core.network.QuickLeadRequest
import ir.divarfiling.mobile.core.network.ReminderCreateRequest
import ir.divarfiling.mobile.core.network.ReminderDto
import ir.divarfiling.mobile.core.network.ReminderPatchRequest
import ir.divarfiling.mobile.core.network.SendListingRequest
import ir.divarfiling.mobile.core.network.SyncOperation
import ir.divarfiling.mobile.core.network.SyncPushRequest
import ir.divarfiling.mobile.core.network.TodayActionRequest
import ir.divarfiling.mobile.core.network.TodayData
import ir.divarfiling.mobile.core.network.WorkspaceBridgeData
import ir.divarfiling.mobile.core.network.WorkspaceBridgeRequest
import ir.divarfiling.mobile.core.network.requireData
import ir.divarfiling.mobile.core.network.parseData
import ir.divarfiling.mobile.core.WorkspaceBridgePaths
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CrmRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val api: MobileApi,
    private val contactCache: ContactCacheDao,
    private val syncQueue: SyncQueueDao,
    private val reminderAlarmScheduler: ReminderAlarmScheduler,
    private val reminderLocalStore: ReminderLocalStore,
    private val json: Json,
) {
    suspend fun getContacts(
        query: String? = null,
        page: Int = 1,
        pageSize: Int = 50,
        status: String? = null,
        customerType: String? = null,
        priority: String? = null,
        due: String? = null,
        sort: String? = null,
        tag: String? = null,
        archiveScope: String? = null,
        archiveDue: String? = null,
    ): ApiResult<PaginatedResult<ContactDto>> {
        val scopeAllowsActiveCache = archiveScope.isNullOrBlank() || archiveScope == "active"
        return try {
            val response = api.getContacts(
                query = query?.ifBlank { null },
                page = page,
                pageSize = pageSize,
                status = status?.ifBlank { null },
                customerType = customerType?.ifBlank { null },
                priority = priority?.ifBlank { null },
                due = due?.ifBlank { null },
                sort = sort?.ifBlank { null },
                tag = tag?.ifBlank { null },
                archiveScope = archiveScope?.ifBlank { null },
                archiveDue = archiveDue?.ifBlank { null },
            )
            if (!response.ok) {
                if (page == 1 && scopeAllowsActiveCache) {
                    val cached = contactCache.getAll().map { it.toDto() }
                    if (cached.isNotEmpty()) {
                        return ApiResult.Success(PaginatedResult(cached, 1, cached.size, false))
                    }
                }
                return ApiResult.Error(response.error ?: "خطا در دریافت مخاطبین")
            }
            val list = response.data?.let {
                json.decodeFromJsonElement(ListSerializer(ContactDto.serializer()), it)
            }.orEmpty()
            if (page == 1 && scopeAllowsActiveCache) contactCache.upsertAll(list.map { it.toEntity() })
            val total = response.meta?.total ?: list.size
            val hasMore = page * pageSize < total
            ApiResult.Success(
                PaginatedResult(
                    items = list,
                    page = page,
                    total = total,
                    hasMore = hasMore,
                    archiveKpi = response.meta?.archiveKpi,
                ),
            )
        } catch (e: Exception) {
            if (page == 1 && scopeAllowsActiveCache) {
                val cached = contactCache.getAll().map { it.toDto() }
                if (cached.isNotEmpty()) {
                    return ApiResult.Success(PaginatedResult(cached, 1, cached.size, false))
                }
            }
            ApiResult.Error(e.message ?: "خطای شبکه")
        }
    }

    suspend fun setContactArchiveReactivationDue(
        contactId: Long,
        reactivationDueJalali: String? = null,
        clear: Boolean = false,
    ): ApiResult<ContactDto> = try {
        val response = api.updateContact(
            contactId,
            ContactUpdateRequest(
                reactivationDueJalali = when {
                    clear -> ""
                    else -> reactivationDueJalali
                },
                clearArchiveReactivationDue = if (clear) true else null,
            ),
        )
        if (!response.ok) ApiResult.Error(response.error ?: "ثبت سررسید ناموفق بود")
        else ApiResult.Success(response.requireData(json))
    } catch (e: Exception) {
        ApiResult.Error(e.message ?: "خطای شبکه")
    }

    suspend fun getContactDetail(contactId: Long): ApiResult<ContactDetailData> {
        return try {
            val response = api.getContact(contactId)
            if (!response.ok) return ApiResult.Error(response.error ?: "خطا در دریافت مخاطب")
            ApiResult.Success(response.requireData(json))
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "خطای شبکه")
        }
    }

    suspend fun getContactMatches(
        contactId: Long,
        crmPage: Int = 1,
        divarPage: Int = 1,
        pageSize: Int = 24,
    ): ApiResult<ContactMatchesData> {
        return try {
            val response = api.getContactMatches(
                contactId = contactId,
                crmPage = crmPage,
                divarPage = divarPage,
                pageSize = pageSize,
            )
            if (!response.ok) return ApiResult.Error(response.error ?: "خطا در دریافت پیشنهادها")
            ApiResult.Success(response.requireData(json))
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "خطای شبکه")
        }
    }

    suspend fun suggestContactMatches(
        contactId: Long,
        matches: List<PropertyMatchDto>,
        note: String? = null,
    ): ApiResult<ContactSuggestResponse> {
        return try {
            val response = api.suggestContactMatches(
                contactId,
                ContactSuggestRequest(matches = matches, note = note),
            )
            if (!response.ok) return ApiResult.Error(response.error ?: "ثبت پیشنهاد ناموفق")
            ApiResult.Success(response.requireData(json))
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "خطای شبکه")
        }
    }

    suspend fun quickLead(
        fullName: String,
        phone: String,
        customerType: String? = null,
    ): ApiResult<ContactDto> {
        return try {
            val response = api.quickLead(QuickLeadRequest(fullName, phone, customerType = customerType))
            if (!response.ok) return ApiResult.Error(response.error ?: "ثبت سرنخ ناموفق")
            ApiResult.Success(response.requireData(json))
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "خطای شبکه")
        }
    }

    suspend fun resolvePostCall(phone: String): ApiResult<PostCallResolveData> {
        return try {
            val response = api.postCallResolve(PostCallResolveRequest(phone))
            if (!response.ok) return ApiResult.Error(response.error ?: "شناسایی شماره ناموفق")
            ApiResult.Success(response.requireData(json))
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "خطای شبکه")
        }
    }

    suspend fun getNeighborhoods(): ApiResult<List<String>> {
        return when (val catalog = getLocationCatalog()) {
            is ApiResult.Success -> ApiResult.Success(catalog.data.neighborhoods)
            is ApiResult.Error -> ApiResult.Error(catalog.message, catalog.code)
        }
    }

    suspend fun getLocationCatalog(): ApiResult<CrmNeighborhoodsData> {
        return try {
            val response = api.getCrmNeighborhoods()
            if (!response.ok) return ApiResult.Error(response.error ?: "دریافت موقعیت‌ها ناموفق")
            ApiResult.Success(response.requireData(json))
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "خطای شبکه")
        }
    }

    suspend fun createActivity(
        contactId: Long,
        type: String,
        content: String,
        title: String = "",
    ): ApiResult<ActivityDto> {
        val request = ActivityCreateRequest(activityType = type, content = content, title = title)
        return try {
            val response = api.createActivity(contactId, request)
            if (!response.ok) {
                enqueueSync("activity", "create", mapOf(
                    "contact_id" to contactId.toString(),
                    "activity_type" to type,
                    "content" to content,
                    "title" to title,
                ))
                return ApiResult.Error(response.error ?: "ثبت فعالیت ناموفق — در صف آفلاین")
            }
            ApiResult.Success(response.requireData(json))
        } catch (e: Exception) {
            enqueueSync("activity", "create", mapOf(
                "contact_id" to contactId.toString(),
                "activity_type" to type,
                "content" to content,
                "title" to title,
            ))
            ApiResult.Error(e.message ?: "خطای شبکه — در صف آفلاین")
        }
    }

    suspend fun createNote(contactId: Long, content: String): ApiResult<ActivityDto> {
        return try {
            val response = api.createNote(contactId, NoteCreateRequest(content))
            if (!response.ok) {
                enqueueSync("note", "create", mapOf(
                    "contact_id" to contactId.toString(),
                    "content" to content,
                ))
                return ApiResult.Error(response.error ?: "ثبت یادداشت ناموفق")
            }
            ApiResult.Success(response.requireData(json))
        } catch (e: Exception) {
            enqueueSync("note", "create", mapOf("contact_id" to contactId.toString(), "content" to content))
            ApiResult.Error(e.message ?: "خطای شبکه")
        }
    }

    suspend fun createReminder(
        contactId: Long,
        title: String,
        dueAt: String,
        note: String = "",
        recurrence: String = "",
    ): ApiResult<ReminderDto> {
        return try {
            val response = api.createReminder(
                contactId,
                ReminderCreateRequest(title = title, dueAt = dueAt, note = note, recurrence = recurrence),
            )
            if (!response.ok) return ApiResult.Error(response.error ?: "ثبت یادآور ناموفق")
            val dto = response.requireData<ReminderDto>(json)
            scheduleLocalReminder(dto)
            ApiResult.Success(dto)
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "خطای شبکه")
        }
    }

    suspend fun getReminders(
        dueFrom: String? = null,
        dueTo: String? = null,
        done: Boolean? = null,
    ): ApiResult<List<ReminderDto>> {
        return try {
            val response = api.getReminders(dueFrom = dueFrom, dueTo = dueTo, done = done)
            if (!response.ok) return ApiResult.Error(response.error ?: "بارگذاری یادآورها ناموفق")
            val list = response.data?.let {
                json.decodeFromJsonElement(
                    kotlinx.serialization.builtins.ListSerializer(ReminderDto.serializer()),
                    it,
                )
            }.orEmpty()
            ApiResult.Success(list)
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "خطای شبکه")
        }
    }

    suspend fun createStandaloneReminder(request: ReminderCreateRequest): ApiResult<ReminderDto> {
        return try {
            val response = api.createStandaloneReminder(request)
            if (!response.ok) return ApiResult.Error(response.error ?: "ثبت یادآور ناموفق")
            val dto = response.requireData<ReminderDto>(json)
            scheduleLocalReminder(dto)
            ApiResult.Success(dto)
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "خطای شبکه")
        }
    }

    suspend fun patchReminder(reminderId: Long, request: ReminderPatchRequest): ApiResult<ReminderDto> {
        return try {
            val response = api.patchReminder(reminderId, request)
            if (!response.ok) return ApiResult.Error(response.error ?: "به‌روزرسانی یادآور ناموفق")
            val dto = response.requireData<ReminderDto>(json)
            scheduleLocalReminder(dto)
            ApiResult.Success(dto)
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "خطای شبکه")
        }
    }

    suspend fun deleteReminder(reminderId: Long): ApiResult<Unit> {
        return try {
            val response = api.deleteReminder(reminderId)
            if (!response.ok) return ApiResult.Error(response.error ?: "حذف یادآور ناموفق")
            cancelLocalReminder(reminderId)
            ApiResult.Success(Unit)
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "خطای شبکه")
        }
    }

    suspend fun linkListing(contactId: Long, request: LinkListingRequest): ApiResult<Unit> {
        return try {
            val response = api.linkListing(contactId, request)
            if (!response.ok) return ApiResult.Error(response.error ?: "لینک آگهی ناموفق")
            ApiResult.Success(Unit)
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "خطای شبکه")
        }
    }

    suspend fun sendListing(contactId: Long, request: SendListingRequest): ApiResult<Unit> {
        return try {
            val response = api.sendListing(contactId, request)
            if (!response.ok) return ApiResult.Error(response.error ?: "ارسال فایل ناموفق")
            ApiResult.Success(Unit)
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "خطای شبکه")
        }
    }

    suspend fun uploadDocument(
        contactId: Long,
        uri: Uri,
        title: String = "",
        docType: String = "",
        note: String = "",
    ): ApiResult<CustomerDocumentDto> {
        return try {
            val resolver = context.contentResolver
            val mime = resolver.getType(uri) ?: "application/octet-stream"
            val fileName = title.ifBlank {
                resolver.query(uri, null, null, null, null)?.use { cursor ->
                    val nameIndex = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                    if (nameIndex >= 0 && cursor.moveToFirst()) cursor.getString(nameIndex) else null
                } ?: "document"
            }
            val bytes = resolver.openInputStream(uri)?.use { it.readBytes() }
                ?: return ApiResult.Error("خواندن فایل ناموفق بود")
            val requestFile = bytes.toRequestBody(mime.toMediaType())
            val filePart = MultipartBody.Part.createFormData("file", fileName, requestFile)
            val titleBody = fileName.toRequestBody("text/plain".toMediaType())
            val docTypeBody = docType.toRequestBody("text/plain".toMediaType()).takeIf { docType.isNotBlank() }
            val noteBody = note.toRequestBody("text/plain".toMediaType()).takeIf { note.isNotBlank() }
            val response = api.uploadContactDocument(
                contactId = contactId,
                title = titleBody,
                file = filePart,
                docType = docTypeBody,
                note = noteBody,
            )
            if (!response.ok) return ApiResult.Error(response.error ?: "آپلود مدرک ناموفق")
            ApiResult.Success(response.requireData(json))
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "خطای شبکه")
        }
    }

    suspend fun deleteDocument(contactId: Long, documentId: Long): ApiResult<Unit> {
        return try {
            val response = api.deleteContactDocument(contactId, documentId)
            if (!response.ok) return ApiResult.Error(response.error ?: "حذف مدرک ناموفق")
            ApiResult.Success(Unit)
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "خطای شبکه")
        }
    }

    suspend fun updateContact(contactId: Long, request: ContactUpdateRequest): ApiResult<ContactDto> {
        val payload = buildMap {
            put("contact_id", contactId.toString())
            request.fullName?.let { put("full_name", it) }
            request.phone?.let { put("phone", it) }
            request.status?.let { put("status", it) }
            request.customerType?.let { put("customer_type", it) }
            request.priority?.let { put("priority", it) }
            request.notes?.let { put("notes", it) }
            request.budget?.let { put("budget", it.toString()) }
        }
        return try {
            val response = api.updateContact(contactId, request)
            if (!response.ok) {
                enqueueSync("contact", "update", payload)
                return ApiResult.Error(response.error ?: "ویرایش ناموفق — در صف آفلاین")
            }
            ApiResult.Success(response.requireData(json))
        } catch (e: Exception) {
            enqueueSync("contact", "update", payload)
            ApiResult.Error(e.message ?: "خطای شبکه — در صف آفلاین")
        }
    }

    suspend fun archiveContact(
        contactId: Long,
        reason: String,
        note: String = "",
        reactivationDueJalali: String = "",
    ): ApiResult<ContactDto> = contactPatch {
        api.patchContactArchive(
            contactId,
            ContactArchivePatchRequest(
                archiveReason = reason,
                archiveNote = note,
                reactivationDueJalali = reactivationDueJalali,
            ),
        )
    }

    suspend fun restoreContact(
        contactId: Long,
        restoreStatus: String = "",
    ): ApiResult<ContactDto> = contactPatch {
        api.patchContactRestore(
            contactId,
            ContactRestorePatchRequest(restoreStatus = restoreStatus),
        )
    }

    suspend fun bulkArchiveContacts(
        action: String,
        contactIds: List<Long>,
        reason: String = "",
        restoreStatus: String = "",
    ): ApiResult<ContactBulkArchiveResultDto> = try {
        val response = api.bulkArchiveContacts(
            ContactBulkArchiveRequest(
                action = action,
                contactIds = contactIds,
                reason = reason,
                restoreStatus = restoreStatus,
            ),
        )
        if (!response.ok) ApiResult.Error(response.error ?: "عملیات ناموفق بود")
        else ApiResult.Success(response.requireData(json))
    } catch (e: Exception) {
        ApiResult.Error(e.message ?: "خطای شبکه")
    }

    private suspend inline fun contactPatch(
        crossinline call: suspend () -> ir.divarfiling.mobile.core.network.ApiEnvelope,
    ): ApiResult<ContactDto> = try {
        val response = call()
        if (!response.ok) ApiResult.Error(response.error ?: "عملیات ناموفق بود")
        else ApiResult.Success(response.requireData(json))
    } catch (e: Exception) {
        ApiResult.Error(e.message ?: "خطای شبکه")
    }

    suspend fun getToday(): ApiResult<TodayData> {
        return try {
            val response = api.getToday()
            if (!response.ok) return ApiResult.Error(response.error ?: "خطا در دریافت کارهای امروز")
            ApiResult.Success(response.requireData(json))
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "خطای شبکه")
        }
    }

    suspend fun completeTodayTask(
        contactId: Long? = null,
        reminderId: Long? = null,
        note: String = "",
    ): ApiResult<Unit> {
        val request = TodayActionRequest(
            contactId = contactId,
            reminderId = reminderId,
            action = "complete",
            note = note,
        )
        return try {
            val response = api.todayAction(request)
            if (!response.ok) {
                if (reminderId != null) {
                    enqueueSync("reminder", "complete", mapOf(
                        "reminder_id" to reminderId.toString(),
                        "note" to note,
                    ))
                }
                return ApiResult.Error(response.error ?: "عملیات ناموفق")
            }
            reminderId?.let { cancelLocalReminder(it) }
            ApiResult.Success(Unit)
        } catch (e: Exception) {
            if (reminderId != null) {
                enqueueSync("reminder", "complete", mapOf(
                    "reminder_id" to reminderId.toString(),
                    "note" to note,
                ))
            }
            ApiResult.Error(e.message ?: "خطای شبکه")
        }
    }

    suspend fun postponeTodayTask(
        contactId: Long? = null,
        reminderId: Long? = null,
        days: Int = 1,
    ): ApiResult<Unit> {
        val request = TodayActionRequest(
            contactId = contactId,
            reminderId = reminderId,
            action = "postpone",
            days = days,
        )
        return try {
            val response = api.todayAction(request)
            if (!response.ok) return ApiResult.Error(response.error ?: "تعویق ناموفق")
            if (reminderId != null) {
                response.parseData<ReminderDto>(json)?.let { scheduleLocalReminder(it) }
            }
            ApiResult.Success(Unit)
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "خطای شبکه")
        }
    }

    suspend fun flushSyncQueue(): Int {
        val pending = syncQueue.getPending()
        if (pending.isEmpty()) return 0
        val operations = pending.map { item ->
            val payloadElement = json.parseToJsonElement(item.payloadJson)
            val payloadObj = payloadElement as? kotlinx.serialization.json.JsonObject
                ?: kotlinx.serialization.json.JsonObject(emptyMap())
            SyncOperation(
                opId = item.opId,
                entity = item.entity,
                action = item.action,
                payload = payloadObj,
            )
        }
        return try {
            val response = api.syncPush(SyncPushRequest(operations))
            if (response.ok) {
                pending.forEach { syncQueue.delete(it.opId) }
                pending.size
            } else 0
        } catch (_: Exception) {
            0
        }
    }

    private suspend fun enqueueSync(entity: String, action: String, payload: Map<String, String>) {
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
            ),
        )
    }

    private fun scheduleLocalReminder(dto: ReminderDto) {
        reminderAlarmScheduler.syncFromDto(dto)
        val id = dto.id ?: return
        val dueAt = DateUtils.parseInstantMillis(dto.dueAt)
        if (dueAt != null && dueAt > System.currentTimeMillis() && !dto.done) {
            reminderLocalStore.saveScheduled(id, dueAt)
        } else {
            reminderLocalStore.remove(id)
        }
    }

    private fun cancelLocalReminder(reminderId: Long) {
        reminderAlarmScheduler.cancelReminder(reminderId)
        reminderLocalStore.remove(reminderId)
    }

    private fun ContactDto.toEntity() = CachedContactEntity(
        id = id,
        fullName = fullName,
        phone = phone,
        customerType = customerType,
        status = status,
        updatedAt = updatedAt,
    )

    private fun CachedContactEntity.toDto() = ContactDto(
        id = id,
        fullName = fullName,
        phone = phone,
        customerType = customerType,
        status = status,
        updatedAt = updatedAt,
    )

    suspend fun createWorkspaceBridge(destination: WorkspaceBridgePaths.Destination): ApiResult<WorkspaceBridgeData> {
        return try {
            val response = api.createWorkspaceBridge(WorkspaceBridgeRequest(path = destination.path))
            if (!response.ok) return ApiResult.Error(response.error ?: "خطا در باز کردن میزکار")
            ApiResult.Success(response.requireData(json))
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "خطای شبکه")
        }
    }
}
