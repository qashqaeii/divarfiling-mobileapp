package ir.divarfiling.mobile.feature.crm.divarimport

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DivarImportState(
    val url: String = "",
    val loading: Boolean = false,
    val folderId: Long? = null,
    val preview: DivarPropertyPreview? = null,
    val error: DivarImportResult.Failure? = null,
)

@HiltViewModel
class DivarImportViewModel @Inject constructor(private val repository: DivarImportRepository) : ViewModel() {
    private val mutable = MutableStateFlow(DivarImportState())
    val state = mutable.asStateFlow()

    fun reset() {
        if (!mutable.value.loading) mutable.value = DivarImportState()
    }

    fun editUrl(value: String) {
        if (!mutable.value.loading) mutable.value = DivarImportState(url = value.take(2048))
    }

    fun selectFolder(id: Long?) {
        val current = mutable.value
        if (!current.loading && (id == null || current.preview?.folders?.any { it.id == id } == true)) {
            mutable.value = current.copy(folderId = id)
        }
    }

    fun preview() {
        val current = mutable.value
        if (current.loading || current.url.isBlank()) return
        mutable.value = current.copy(loading = true, error = null, preview = null)
        viewModelScope.launch {
            when (val result = repository.preview(current.url)) {
                is DivarImportResult.Success -> mutable.value = current.copy(preview = result.value)
                is DivarImportResult.Failure -> mutable.value = current.copy(error = result)
            }
        }
    }
}
