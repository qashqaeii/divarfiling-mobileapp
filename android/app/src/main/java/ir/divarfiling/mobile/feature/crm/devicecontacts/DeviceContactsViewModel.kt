package ir.divarfiling.mobile.feature.crm.devicecontacts

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

internal data class DeviceTransferState(
    val loading: Boolean = false,
    val ready: Boolean = false,
    val error: String? = null,
    val phone: List<TransferCandidate> = emptyList(),
    val crm: List<TransferCandidate> = emptyList(),
    val transferring: Boolean = false,
    val progress: Int = 0,
    val total: Int = 0,
    val report: TransferReport? = null,
    val needsRefresh: Boolean = false,
)

@HiltViewModel
internal class DeviceContactsViewModel @Inject constructor(
    @ApplicationContext context: Context,
    private val catalog: DeviceContactsCatalog,
) : ViewModel() {
    private val device = DeviceContactsRepository(context)
    private val mutable = MutableStateFlow(DeviceTransferState())
    val state = mutable.asStateFlow()
    private var job: Job? = null

    fun stopTransfer() { if (mutable.value.transferring) job?.cancel() }

    fun clear() {
        job?.cancel()
        mutable.value = DeviceTransferState()
    }

    fun transfer(fromPhone: Boolean, ids: Set<Long>, kind: String) {
        val snapshot = mutable.value
        if (!snapshot.ready || snapshot.transferring || snapshot.needsRefresh) return
        val rows = (if (fromPhone) snapshot.phone else snapshot.crm).filter { it.id in ids && it.state == ContactMatchState.New }
        if (rows.isEmpty()) return
        var created = 0
        var duplicate = 0
        var invalid = 0
        var failed = 0
        var processed = 0
        val completed = mutableSetOf<Long>()
        val saved = mutableListOf<String>()
        mutable.value = snapshot.copy(transferring = true, progress = 0, total = rows.size, report = null)
        job = viewModelScope.launch {
            var stopped = false
            try {
                if (fromPhone) {
                    // CRM supports two phone fields. Do not silently drop extra numbers.
                    rows.chunked(100).forEach { batch ->
                        val valid = batch.filter { it.phones.size in 1..2 }
                        val skipped = batch.size - valid.size
                        if (valid.isNotEmpty()) {
                            try {
                                val response = catalog.importBatch(valid, kind)
                                val byIndex = response.results.associateBy { it.index }
                                valid.forEachIndexed { index, row ->
                                    when (byIndex[index]?.status) {
                                        "created" -> { created++; completed.add(row.id); saved.add(row.name) }
                                        "duplicate" -> { duplicate++; completed.add(row.id) }
                                        "invalid" -> invalid++
                                        else -> failed++
                                    }
                                }
                            } catch (e: CancellationException) { throw e }
                            catch (e: Exception) { failed += valid.size }
                        }
                        invalid += skipped
                        processed += batch.size
                        mutable.value = mutable.value.copy(progress = processed)
                    }
                } else {
                    rows.forEach { row ->
                        try {
                            when (device.insertIfMissing(row.name, row.phones)) {
                                DeviceContactWriteResult.Created -> { created++; completed.add(row.id); saved.add(row.name) }
                                DeviceContactWriteResult.AlreadyExists -> { duplicate++; completed.add(row.id) }
                                DeviceContactWriteResult.Invalid -> invalid++
                            }
                        } catch (e: CancellationException) { throw e }
                        catch (e: Exception) { failed++ }
                        processed++
                        mutable.value = mutable.value.copy(progress = processed)
                    }
                }
            } catch (e: CancellationException) { stopped = true }
            finally {
                val current = mutable.value
                if (current.transferring) {
                    fun mark(list: List<TransferCandidate>) = list.map {
                        if (it.id in completed) it.copy(state = ContactMatchState.Shared) else it
                    }
                    mutable.value = current.copy(
                        transferring = false,
                        phone = if (fromPhone) mark(current.phone) else current.phone,
                        crm = if (fromPhone) current.crm else mark(current.crm),
                        needsRefresh = true,
                        report = TransferReport(created, duplicate, invalid, failed, rows.size - processed, stopped, fromPhone, savedNames = saved.toList()),
                    )
                }
            }
        }
    }

    fun complete(conflict: ContactConflict, toCrm: Boolean) {
        val snapshot = mutable.value
        if (!snapshot.ready || snapshot.transferring || snapshot.needsRefresh) return
        val additions = if (toCrm) conflict.toCrm else conflict.toPhone
        if (additions.isEmpty()) return
        mutable.value = snapshot.copy(transferring = true, total = 1, progress = 0, error = null)
        job = viewModelScope.launch {
            try {
                if (toCrm) catalog.complete(conflict.crm, additions) else device.complete(conflict.phone, additions)
                val phone = device.read().map { TransferCandidate(it.id, it.name, it.phones, ContactMatchState.New) }
                val crm = catalog.read().map { TransferCandidate(it.id, it.name, it.phones, ContactMatchState.New) }
                mutable.value = DeviceTransferState(ready = true, phone = compareContacts(phone, crm), crm = compareContacts(crm, phone),
                    report = TransferReport(1, 0, 0, 0, 0, false, toCrm, true, listOf(if (toCrm) conflict.crm.name else conflict.phone.name)))
            } catch (e: CancellationException) {
                if (mutable.value.transferring) mutable.value = DeviceTransferState(error = "عملیات متوقف شد؛ پیش از تلاش مجدد مقایسه کنید.")
                throw e
            } catch (e: Exception) {
                mutable.value = DeviceTransferState(error = "تکمیل اطلاعات یا بررسی مجدد ناموفق بود؛ قبل از تلاش دوباره مخاطبین را بررسی کنید.")
            }
        }
    }

    fun load() {
        job?.cancel()
        mutable.value = DeviceTransferState(loading = true)
        job = viewModelScope.launch {
            try {
                val phone = device.read().map { TransferCandidate(it.id, it.name, it.phones, ContactMatchState.New) }
                val crm = catalog.read().map { TransferCandidate(it.id, it.name, it.phones, ContactMatchState.New) }
                mutable.value = DeviceTransferState(ready = true, phone = compareContacts(phone, crm), crm = compareContacts(crm, phone))
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { mutable.value = DeviceTransferState(error = "دریافت مخاطبین ناموفق بود. دسترسی مخاطبین و اتصال اینترنت را بررسی کنید.") }
        }
    }
}

internal data class TransferReport(val created: Int, val duplicate: Int, val invalid: Int, val failed: Int, val unprocessed: Int, val stopped: Boolean, val toCrm: Boolean, val completion: Boolean = false, val savedNames: List<String> = emptyList())
