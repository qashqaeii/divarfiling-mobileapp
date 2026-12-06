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

    fun clear() {
        job?.cancel()
        mutable.value = DeviceTransferState()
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
            catch (e: Exception) { mutable.value = DeviceTransferState(error = "دریافت مخاطبین ناموفق بود. دسترسی، اتصال و تأیید هویت را بررسی کنید.") }
        }
    }
}
