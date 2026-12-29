package ir.divarfiling.mobile.feature.share

import ir.divarfiling.mobile.core.network.AiShareCopyMode
import ir.divarfiling.mobile.core.network.AiShareCopyResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PublicShareAiDraftTest {
    @Test fun welcomeUsesEditableText() {
        val result = AiShareCopyResult(AiShareCopyMode.WELCOME, "خوش آمدید\nبرای بازدید تماس بگیرید.")
        assertEquals(result.text, PublicShareAiDraft.replacement(AiShareCopyMode.WELCOME, "", "", result))
    }

    @Test fun ignoresStaleResponseAfterUserEdits() {
        val result = AiShareCopyResult(AiShareCopyMode.MESSAGE, "سلام {title}\n{url}")
        assertNull(PublicShareAiDraft.replacement(AiShareCopyMode.MESSAGE, "قبل", "ویرایش جدید", result))
    }

    @Test fun rejectsWrongModeAndMissingVariables() {
        assertNull(PublicShareAiDraft.replacement(AiShareCopyMode.MESSAGE, "", "", AiShareCopyResult(AiShareCopyMode.WELCOME, "سلام")))
        assertNull(PublicShareAiDraft.replacement(AiShareCopyMode.MESSAGE, "", "", AiShareCopyResult(AiShareCopyMode.MESSAGE, "بدون لینک {title}")))
        assertNull(PublicShareAiDraft.replacement(AiShareCopyMode.MESSAGE, "", "", AiShareCopyResult(AiShareCopyMode.MESSAGE, "{title} <b>{url}</b>")))
        assertEquals("سلام {title}\n{url}", PublicShareAiDraft.replacement(AiShareCopyMode.MESSAGE, "", "", AiShareCopyResult(AiShareCopyMode.MESSAGE, "سلام {title}\n{url}")))
    }
}
