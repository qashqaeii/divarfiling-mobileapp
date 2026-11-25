package ir.divarfiling.mobile.feature.crm.duplicates

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.divarfiling.mobile.core.network.ContactDuplicateGroupDto
import ir.divarfiling.mobile.data.repository.ApiResult
import ir.divarfiling.mobile.data.repository.CrmRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ContactDuplicatesUiState(
    val groups: List<ContactDuplicateGroupDto> = emptyList(),
    val isLoading: Boolean = false,
    val isMerging: Boolean = false,
    val error: String? = null,
    val message: String? = null,
) {
    val duplicateContacts: Int get() = groups.flatMap { it.contacts }.map { it.id }.distinct().size
}

@HiltViewModel
class ContactDuplicatesViewModel @Inject constructor(
    private val repository: CrmRepository,
) : ViewModel() {
    private val mutable = MutableStateFlow(ContactDuplicatesUiState())
    val state = mutable.asStateFlow()

    init { refresh() }

    fun refresh() {
        if (mutable.value.isLoading || mutable.value.isMerging) return
        mutable.update { it.copy(isLoading = true, error = null, message = null) }
        viewModelScope.launch {
            try {
                when (val result = repository.getContactDuplicateGroups()) {
                    is ApiResult.Success -> mutable.update { it.copy(groups = result.data.groups, error = null) }
                    is ApiResult.Error -> mutable.update { it.copy(error = result.message) }
                }
            } finally {
                mutable.update { it.copy(isLoading = false) }
            }
        }
    }

    fun merge(primaryId: Long, secondaryId: Long) {
        if (primaryId <= 0L || secondaryId <= 0L || primaryId == secondaryId || mutable.value.isMerging) return
        mutable.update { it.copy(isMerging = true, error = null, message = null) }
        viewModelScope.launch {
            try {
                when (val result = repository.mergeContacts(primaryId, secondaryId)) {
                    is ApiResult.Success -> {
                        mutable.update { it.copy(message = "مخاطب تکراری ادغام شد؛ سوابق در پرونده اصلی حفظ شدند.") }
                        when (val reload = repository.getContactDuplicateGroups()) {
                            is ApiResult.Success -> mutable.update { it.copy(groups = reload.data.groups) }
                            is ApiResult.Error -> mutable.update { it.copy(error = reload.message) }
                        }
                    }
                    is ApiResult.Error -> mutable.update { it.copy(error = result.message) }
                }
            } finally {
                mutable.update { it.copy(isMerging = false) }
            }
        }
    }
}
