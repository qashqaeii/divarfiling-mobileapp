package ir.divarfiling.mobile.feature.share

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.divarfiling.mobile.core.network.ShareContactProfile
import ir.divarfiling.mobile.data.repository.ApiResult
import ir.divarfiling.mobile.data.repository.ShareContactProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ShareProfileState(
    val base: ShareContactProfile? = null,
    val draft: ShareContactProfile? = null,
    val busy: Boolean = false,
    val error: String? = null,
    val message: String? = null,
) {
    val dirty get() = base != draft
}

@HiltViewModel
class ShareContactProfileViewModel @Inject constructor(
    private val repository: ShareContactProfileRepository,
) : ViewModel() {
    private val mutable = MutableStateFlow(ShareProfileState())
    val state = mutable.asStateFlow()

    fun load() {
        if (mutable.value.busy || mutable.value.dirty) return
        execute { repository.profile() }
    }

    fun edit(block: (ShareContactProfile) -> ShareContactProfile) {
        val current = mutable.value
        if (!current.busy) current.draft?.let {
            mutable.value = current.copy(draft = block(it), message = null)
        }
    }

    fun discard() {
        val current = mutable.value
        if (!current.busy) mutable.value = current.copy(draft = current.base, error = null, message = null)
    }

    fun save() {
        val current = mutable.value
        val base = current.base ?: return
        val draft = current.draft ?: return
        val patch = draft.changesFrom(base)
        if (patch.isEmpty()) return
        execute(message = "پروفایل ذخیره شد.") { repository.save(patch) }
    }

    fun upload(kind: String, uri: Uri) =
        execute(imageOnly = true, message = "تصویر ذخیره شد.") { repository.upload(kind, uri) }

    fun clear(kind: String) =
        execute(imageOnly = true, message = "تصویر حذف شد.") { repository.clear(kind) }

    private fun execute(
        imageOnly: Boolean = false,
        message: String? = null,
        block: suspend () -> ApiResult<ShareContactProfile>,
    ) {
        val before = mutable.value
        if (before.busy) return
        mutable.value = before.copy(busy = true, error = null, message = null)
        viewModelScope.launch {
            when (val result = block()) {
                is ApiResult.Success -> {
                    val latest = result.data
                    val draft = if (imageOnly) before.draft?.copy(
                        consultantPhotoUrl = latest.consultantPhotoUrl,
                        hasCustomPhoto = latest.hasCustomPhoto,
                        businessCardUrl = latest.businessCardUrl,
                        consultantStorefrontUrl = latest.consultantStorefrontUrl,
                        agencyStorefrontUrl = latest.agencyStorefrontUrl,
                    ) ?: latest else latest
                    val base = if (imageOnly) before.base?.copy(
                        consultantPhotoUrl = latest.consultantPhotoUrl,
                        hasCustomPhoto = latest.hasCustomPhoto,
                        businessCardUrl = latest.businessCardUrl,
                        consultantStorefrontUrl = latest.consultantStorefrontUrl,
                        agencyStorefrontUrl = latest.agencyStorefrontUrl,
                    ) ?: latest else latest
                    mutable.value = ShareProfileState(base = base, draft = draft, message = message)
                }
                is ApiResult.Error -> mutable.value = before.copy(busy = false, error = result.message, message = null)
            }
        }
    }
}
