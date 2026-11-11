package ir.divarfiling.mobile.feature.forum

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ForumInteractionsTest {
    @Test
    fun horizontalSwipeInEitherDirectionStartsReplyOnlyAboveThreshold() {
        assertFalse(forumSwipeShouldReply(53f, 54f))
        assertFalse(forumSwipeShouldReply(-53f, 54f))
        assertTrue(forumSwipeShouldReply(54f, 54f))
        assertTrue(forumSwipeShouldReply(-54f, 54f))
        assertFalse(forumSwipeShouldReply(300f, 0f))
    }

    @Test
    fun deletedMessagesHaveNoInteractiveReactionsOrEdit() {
        assertFalse(forumMessageCanReact(isDeleted = true))
        assertFalse(forumCanEditMessage(isMine = true, isDeleted = true))
        assertFalse(forumCanEditMessage(isMine = false, isDeleted = false))
        assertTrue(forumCanEditMessage(isMine = true, isDeleted = false))
        assertTrue(forumMessageCanReact(isDeleted = false))
    }
}
