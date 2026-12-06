package ir.divarfiling.mobile.feature.crm.devicecontacts

import ir.divarfiling.mobile.core.network.MobileApi
import ir.divarfiling.mobile.core.network.requireData
import ir.divarfiling.mobile.data.repository.ExportSecurityRepository
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import javax.inject.Inject

@Serializable
internal data class CrmDeviceContact(
    val id: Long,
    @SerialName("full_name") val name: String,
    val phones: List<String> = emptyList(),
) {
    val keys: Set<String> get() = phones.mapNotNull(::contactPhoneKey).toSet()
}

internal class DeviceContactsCatalog @Inject constructor(
    private val api: MobileApi,
    private val security: ExportSecurityRepository,
    private val json: Json,
) {
    suspend fun importBatch(rows: List<TransferCandidate>, kind: String): ImportBatchResult {
        val body = kotlinx.serialization.json.buildJsonObject {
            put("customer_type", kotlinx.serialization.json.JsonPrimitive(kind))
            put("contacts", kotlinx.serialization.json.JsonArray(rows.map { row ->
                kotlinx.serialization.json.buildJsonObject {
                    put("full_name", kotlinx.serialization.json.JsonPrimitive(row.name))
                    put("phones", kotlinx.serialization.json.JsonArray(row.phones.map { kotlinx.serialization.json.JsonPrimitive(it) }))
                }
            }))
        }
        val response = api.importDeviceContacts(body)
        check(response.ok) { response.error ?: "ثبت مخاطبین ناموفق بود." }
        return response.requireData(json)
    }

    suspend fun complete(target: TransferCandidate, additions: List<String>) {
        val body = kotlinx.serialization.json.buildJsonObject {
            put("expected_phones", kotlinx.serialization.json.JsonArray(target.phones.map { kotlinx.serialization.json.JsonPrimitive(it) }))
            put("add_phones", kotlinx.serialization.json.JsonArray(additions.map { kotlinx.serialization.json.JsonPrimitive(it) }))
        }
        val response = api.completeDeviceContact(target.id, body)
        check(response.ok) { response.error ?: "تکمیل شماره ناموفق بود." }
    }

    suspend fun read(): List<CrmDeviceContact> {
        val token = security.getToken() ?: error("تأیید هویت لازم است.")
        val result = mutableListOf<CrmDeviceContact>()
        var page = 1
        while (true) {
            val response = api.getDeviceContactCatalog(token, page)
            check(response.ok) { response.error ?: "دریافت مخاطبین CRM ناموفق بود." }
            val rows = response.requireData<List<CrmDeviceContact>>(json)
            result.addAll(rows)
            val total = response.meta?.total ?: error("پاسخ ناقص سرور")
            if (result.size >= total) break
            check(rows.isNotEmpty()) { "فهرست مخاطبین ناقص است." }
            page++
        }
        return result.distinctBy { it.id }
    }
}

internal enum class ContactMatchState { New, Shared, Conflict, Invalid }

internal data class TransferCandidate(val id: Long, val name: String, val phones: List<String>, val state: ContactMatchState)

internal fun compareContacts(source: List<TransferCandidate>, destination: List<TransferCandidate>): List<TransferCandidate> {
    val index = mutableMapOf<String, MutableList<TransferCandidate>>()
    destination.forEach { row ->
        row.phones.mapNotNull(::contactPhoneKey).distinct().forEach { key -> index.getOrPut(key) { mutableListOf() }.add(row) }
    }
    val frequencies = source.flatMap { it.phones.mapNotNull(::contactPhoneKey).distinct() }.groupingBy { it }.eachCount()
    return source.map { row ->
        val keys = row.phones.mapNotNull(::contactPhoneKey).toSet()
        val matches = keys.flatMap { index[it].orEmpty() }.distinctBy { it.id }
        val repeated = keys.any { (frequencies[it] ?: 0) > 1 }
        val state = when {
            keys.isEmpty() -> ContactMatchState.Invalid
            repeated || matches.size > 1 -> ContactMatchState.Conflict
            matches.isEmpty() -> ContactMatchState.New
            matches.first().name.trim() == row.name.trim() &&
                matches.first().phones.mapNotNull(::contactPhoneKey).toSet() == keys -> ContactMatchState.Shared
            else -> ContactMatchState.Conflict
        }
        row.copy(state = state)
    }
}

@Serializable
internal data class ImportBatchResult(val results: List<ImportRowResult> = emptyList())

@Serializable
internal data class ImportRowResult(val index: Int, val status: String)

internal data class ContactConflict(val phone: TransferCandidate, val crm: TransferCandidate,
    val toCrm: List<String>, val toPhone: List<String>)

internal fun conflictFor(row: TransferCandidate, fromPhone: Boolean,
    phone: List<TransferCandidate>, crm: List<TransferCandidate>): ContactConflict? {
    fun keys(row: TransferCandidate) = row.phones.mapNotNull(::contactPhoneKey).toSet()
    val own = if (fromPhone) phone else crm
    val other = if (fromPhone) crm else phone
    val match = other.filter { keys(it).intersect(keys(row)).isNotEmpty() }.singleOrNull() ?: return null
    if (own.count { keys(it).intersect(keys(row) + keys(match)).isNotEmpty() } != 1) return null
    val p = if (fromPhone) row else match
    val c = if (fromPhone) match else row
    if (other.count { keys(it).intersect(keys(p) + keys(c)).isNotEmpty() } != 1) return null
    return ContactConflict(p, c,
        p.phones.filter { contactPhoneKey(it) !in keys(c) }.takeIf { it.size + c.phones.size <= 2 }.orEmpty(),
        c.phones.filter { contactPhoneKey(it) !in keys(p) })
}
