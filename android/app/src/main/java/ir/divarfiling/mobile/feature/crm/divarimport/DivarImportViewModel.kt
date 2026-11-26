package ir.divarfiling.mobile.feature.crm.divarimport

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import android.os.SystemClock
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

data class DivarImportState(
    val url: String = "",
    val loading: Boolean = false,
    val folderId: Long? = null,
    val title: String = "",
    val notes: String = "",
    val expiresAt: Long = 0,
    val savedId: Long? = null,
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

    fun editTitle(value: String) {
        if (!mutable.value.loading) mutable.value = mutable.value.copy(title = value.take(300))
    }

    fun editNotes(value: String) {
        if (!mutable.value.loading) mutable.value = mutable.value.copy(notes = value.take(5000))
    }

    fun save() {
        val current = mutable.value
        val preview = current.preview ?: return
        if (current.loading || current.savedId != null || !preview.canSave || current.title.isBlank()) return
        if (SystemClock.elapsedRealtime() >= current.expiresAt) {
            mutable.value = current.copy(error = DivarImportResult.Failure("مهلت پیش‌نمایش پایان یافته است. دوباره آگهی را بررسی کنید.", "PREVIEW_EXPIRED"))
            return
        }
        mutable.value = current.copy(loading = true, error = null)
        viewModelScope.launch {
            when (val result = repository.save(DivarSaveRequest(preview.previewId, current.title.trim(), current.notes.trim(), current.folderId))) {
                is DivarImportResult.Success -> mutable.value = current.copy(savedId = result.value.propertyId, error = null)
                is DivarImportResult.Failure -> mutable.value = current.copy(error = result)
            }
        }
    }

    fun preview() {
        val current = mutable.value
        if (current.loading || current.url.isBlank()) return
        mutable.value = current.copy(loading = true, error = null, preview = null)
        viewModelScope.launch {
            when (val result = repository.preview(current.url)) {
                is DivarImportResult.Success -> mutable.value = current.copy(preview = result.value, title = (result.value.property["title"] as? JsonPrimitive)?.contentOrNull.orEmpty(), expiresAt = SystemClock.elapsedRealtime() + result.value.expiresIn.coerceAtLeast(0).toLong() * 1000L, error = null, folderId = null, notes = "")
                is DivarImportResult.Failure -> mutable.value = current.copy(error = result)
            }
        }
    }
}
