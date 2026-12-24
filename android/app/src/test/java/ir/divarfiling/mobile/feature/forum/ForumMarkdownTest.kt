package ir.divarfiling.mobile.feature.forum

import androidx.compose.ui.text.font.FontWeight
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ForumMarkdownTest {
    @Test fun boldAndPlainText() {
        val formatted = formatForumMarkdown("سلام **مدیریت**")
        assertEquals("سلام مدیریت", formatted.text)
        assertTrue(formatted.spanStyles.any { it.item.fontWeight == FontWeight.Bold })
    }

    @Test fun italicAndCode() {
        val formatted = formatForumMarkdown("*مهم* و `code`")
        assertEquals("مهم و code", formatted.text)
        assertEquals(2, formatted.spanStyles.size)
    }

    @Test fun plainHtmlIsNotExecutedOrStripped() {
        val input = "<script>alert(1)</script>"
        assertEquals(input, formatForumMarkdown(input).text)
    }
}
