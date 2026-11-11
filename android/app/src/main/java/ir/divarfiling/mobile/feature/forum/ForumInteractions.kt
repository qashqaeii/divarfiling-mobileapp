package ir.divarfiling.mobile.feature.forum

import kotlin.math.abs

/**
 * Gesture policy shared by the chat row and unit tests.
 * Deliberately accept either horizontal direction (also for RTL and left-handed use).
 * Vertical drags are left to the conversation list.
 */
internal fun forumSwipeShouldReply(horizontalDistancePx: Float, thresholdPx: Float): Boolean =
    thresholdPx > 0f && abs(horizontalDistancePx) >= thresholdPx

internal fun forumMessageCanReact(isDeleted: Boolean): Boolean = !isDeleted

internal fun forumCanEditMessage(isMine: Boolean, isDeleted: Boolean): Boolean =
    isMine && !isDeleted
