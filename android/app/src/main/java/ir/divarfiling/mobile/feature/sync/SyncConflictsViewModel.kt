package ir.divarfiling.mobile.feature.sync

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.CancellationException
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.divarfiling.mobile.core.database.SyncQueueEntity
import ir.divarfiling.mobile.data.repository.SyncRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SyncConflictsUiState(
    val conflicts: List<SyncQueueEntity> = emptyList(),
    val isLoading: Boolean = false,
    val removingId: String? = null,
    val error: String? = null,
    val message: String? = null,
)

@HiltViewModel
class SyncConflictsViewModel @Inject constructor(
    private val repository: SyncRepository,
) : ViewModel() {
    private val mutable = MutableStateFlow(SyncConflictsUiState())
    val state = mutable.asStateFlow()

    init { refresh() }

    fun refresh() {
        if (mutable.value.isLoading || mutable.value.removingId != null) return
        mutable.update { it.copy(isLoading = true, error = null, message = null) }
        viewModelScope.launch {
            try {
                mutable.update { it.copy(conflicts = repository.getConflicts()) }
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) {
                mutable.update { it.copy(error = "بارگذاری عملیات نیازمند بررسی انجام نشد.") }
            } finally {
                mutable.update { it.copy(isLoading = false) }
            }
        }
    }

    fun discard(opId: String) {
        if (mutable.value.removingId != null) return
        mutable.update { it.copy(removingId = opId, error = null, message = null) }
        viewModelScope.launch {
            try {
                if (repository.discardConflict(opId)) {
                    mutable.update { it.copy(message = "عملیات از صف این دستگاه حذف شد.") }
                    mutable.update { it.copy(conflicts = repository.getConflicts()) }
                } else {
                    mutable.update { it.copy(error = "عملیات پیدا نشد؛ فهرست را تازه کنید.") }
                }
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) {
                mutable.update { it.copy(error = "حذف عملیات ناموفق بود.") }
            } finally {
                mutable.update { it.copy(removingId = null) }
            }
        }
    }
}
