package ir.divarfiling.mobile.feature.ai.message

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.divarfiling.mobile.core.network.AiShareCopyMode
import ir.divarfiling.mobile.core.network.AiShareCopyRequest
import ir.divarfiling.mobile.data.repository.ApiResult
import ir.divarfiling.mobile.data.repository.WorkspaceExtrasRepository
import javax.inject.Inject

@HiltViewModel
class ShareCopyAiViewModel @Inject constructor(
    private val repository: WorkspaceExtrasRepository,
) : ViewModel() {
    suspend fun rewrite(original: String): ApiResult<String> {
        if (original.isBlank()) return ApiResult.Error("متنی برای بازنویسی وجود ندارد.")
        return when (val result = repository.aiShareCopy(
            AiShareCopyRequest(AiShareCopyMode.MESSAGE, original.take(1500))
        )) {
            is ApiResult.Success -> {
                val text = result.data.text.trim()
                if (text.isBlank()) ApiResult.Error("متن تولیدشده خالی است.")
                else if (!preservesReferences(original, text)) {
                    ApiResult.Error("لینک‌ها یا متغیرهای پیام تغییر کرده‌اند؛ متن اصلی حفظ شد.")
                } else ApiResult.Success(text)
            }
            is ApiResult.Error -> ApiResult.Error(result.message)
        }
    }
    private fun preservesReferences(original: String, generated: String): Boolean {
        val links = Regex("""(?:https?://|www\\.)[^\\s<>]+""", RegexOption.IGNORE_CASE)
        val variables = Regex("""\\{\\{[^{}]+\\}\\}|\\{[A-Za-z_][A-Za-z0-9_]*\\}""")
        return links.findAll(original).map { it.value }.toList() ==
            links.findAll(generated).map { it.value }.toList() &&
            variables.findAll(original).map { it.value }.toList() ==
            variables.findAll(generated).map { it.value }.toList()
    }
}
