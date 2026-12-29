package ir.divarfiling.mobile.feature.share

import ir.divarfiling.mobile.core.network.AiShareCopyMode
import ir.divarfiling.mobile.core.network.AiShareCopyResult

data class PublicShareAiState(
    val pendingMode: AiShareCopyMode? = null,
    val errorMode: AiShareCopyMode? = null,
    val error: String? = null,
)

internal object PublicShareAiDraft {
    fun replacement(
        mode: AiShareCopyMode,
        original: String,
        current: String,
        result: AiShareCopyResult,
    ): String? {
        if (original != current || result.mode != mode) return null
        val text = result.text.trim()
        if (text.isBlank() || text.length > 1500 || '<' in text || '>' in text) return null
        if (mode == AiShareCopyMode.MESSAGE &&
            (!text.contains(PublicShareMessageTemplate.TITLE) || !text.contains(PublicShareMessageTemplate.URL))) return null
        return text
    }
}
