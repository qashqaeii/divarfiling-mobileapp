package ir.divarfiling.mobile.feature.forum

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.network.ForumMessageDto
import ir.divarfiling.mobile.core.network.ForumReplyPreviewDto
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

/**
 * Message gestures:
 * - tap: nearby, one-tap reactions (never a screen-height action sheet)
 * - long-press: full contextual actions
 * - horizontal swipe, either direction: reply, without stealing vertical scrolling
 */
@OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
fun ForumMessageRow(
    message: ForumMessageDto,
    showSenderName: Boolean = true,
    showAvatar: Boolean = true,
    isContextTarget: Boolean = false,
    showQuickActions: Boolean = false,
    onTap: () -> Unit = {},
    onLongPress: () -> Unit,
    onSwipeReply: () -> Unit = {},
    onReply: () -> Unit = {},
    onMore: () -> Unit = {},
    onQuoteClick: (Long) -> Unit = {},
    onReactionClick: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val isMine = message.isMine
    val deleted = message.isDeleted
    val isModerator = message.senderIsModerator && !deleted
    val highlighted = isContextTarget || showQuickActions
    val bubbleColor = when {
        deleted -> DfThemeColors.surfaceVariant().copy(alpha = 0.45f)
        isModerator -> DfThemeColors.primaryContainer().copy(alpha = 0.55f)
        isMine -> DfThemeColors.primaryContainer().copy(alpha = 0.75f)
        else -> DfThemeColors.surface()
    }
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val replyAction by rememberUpdatedState(onSwipeReply)
    val swipeOffset = remember(message.id) { Animatable(0f) }
    val thresholdPx = with(LocalDensity.current) { 54.dp.toPx() }
    val maxDragPx = with(LocalDensity.current) { 82.dp.toPx() }
    val gestureModifier = if (deleted) Modifier else Modifier.pointerInput(message.id) {
        var distance = 0f
        var notified = false
        detectHorizontalDragGestures(
            onDragStart = {
                distance = 0f
                notified = false
            },
            onHorizontalDrag = { change, drag ->
                change.consume()
                distance = (distance + drag).coerceIn(-maxDragPx, maxDragPx)
                if (!notified && forumSwipeShouldReply(distance, thresholdPx)) {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    notified = true
                }
                scope.launch { swipeOffset.snapTo(distance) }
            },
            onDragCancel = {
                scope.launch { swipeOffset.animateTo(0f, spring()) }
            },
            onDragEnd = {
                if (forumSwipeShouldReply(distance, thresholdPx)) replyAction()
                scope.launch { swipeOffset.animateTo(0f, spring()) }
            },
        )
    }

    Box(modifier = modifier.fillMaxWidth()) {
        if (!deleted && kotlin.math.abs(swipeOffset.value) >= 8f) {
            Icon(
                DfIcons.MessageCircle,
                contentDescription = null,
                tint = DfThemeColors.primary().copy(alpha = 0.65f),
                modifier = Modifier
                    .align(if (isMine) Alignment.CenterEnd else Alignment.CenterStart)
                    .padding(horizontal = AppSpacing.xs)
                    .size(22.dp),
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(swipeOffset.value.roundToInt(), 0) }
                .then(gestureModifier)
                .padding(vertical = if (showSenderName) AppSpacing.xxs else 1.dp),
            horizontalArrangement = if (isMine) Arrangement.Start else Arrangement.End,
            verticalAlignment = Alignment.Bottom,
        ) {
            if (!isMine) {
                if (showAvatar) {
                    ForumAvatar(
                        url = message.avatarUrl,
                        label = message.senderLabel,
                        modifier = Modifier
                            .size(34.dp)
                            .padding(end = AppSpacing.xxs),
                    )
                } else {
                    Box(Modifier.size(34.dp).padding(end = AppSpacing.xxs))
                }
            }
            Column(
                horizontalAlignment = if (isMine) Alignment.Start else Alignment.End,
                modifier = Modifier.fillMaxWidth(if (isMine) 0.87f else 0.9f),
            ) {
                if (!isMine && showSenderName && !isModerator) {
                    Text(
                        text = message.senderLabel,
                        style = AppTypography.labelSmall,
                        fontWeight = if (message.senderIsModerator) FontWeight.Bold else FontWeight.SemiBold,
                        color = if (message.senderIsModerator) DfThemeColors.primary() else DfThemeColors.textSecondary(),
                        modifier = Modifier.padding(bottom = AppSpacing.xxs, start = AppSpacing.xxs),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Surface(
                    shape = bubbleShapeFor(isMine, showAvatar || isMine),
                    color = bubbleColor,
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp,
                    border = when {
                        highlighted -> BorderStroke(1.5.dp, DfThemeColors.primary().copy(alpha = 0.55f))
                        isModerator -> BorderStroke(1.dp, DfThemeColors.primary().copy(alpha = 0.4f))
                        else -> null
                    },
                    modifier = Modifier.combinedClickable(
                        enabled = !deleted,
                        onClick = onTap,
                        onLongClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onLongPress()
                        },
                    ),
                ) {
                    Column(
                        modifier = Modifier.padding(
                            horizontal = AppSpacing.sm,
                            vertical = AppSpacing.sm,
                        ),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        if (isModerator) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(DfIcons.Users, null, tint = DfThemeColors.primary(), modifier = Modifier.size(15.dp))
                                Text("مدیریت تالار", style = AppTypography.labelSmall,
                                    fontWeight = FontWeight.Bold, color = DfThemeColors.primary())
                                Text(message.senderLabel, style = AppTypography.labelSmall,
                                    color = DfThemeColors.textSecondary(), maxLines = 1,
                                    overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                            }
                        }
                        message.replyTo?.let { reply ->
                            ForumReplyQuote(
                                reply = reply,
                                onClick = { onQuoteClick(reply.id) },
                            )
                        }
                        Text(
                            text = if (deleted) AnnotatedString("این پیام حذف شده است") else remember(message.body) { formatForumMarkdown(message.body) },
                            style = AppTypography.body,
                            color = if (deleted) DfThemeColors.textSecondary()
                                else DfThemeColors.textPrimary(),
                        )
                        Row(
                            modifier = Modifier.align(Alignment.End),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                        ) {
                            if (!deleted && message.viewCount > 0) {
                                Text(
                                    text = "بازدید نمایشی (×۵): " + DateUtils.toPersianDigits((message.viewCount.toLong() * 5L).toString()),
                                    style = AppTypography.labelSmall,
                                    color = DfThemeColors.textSecondary(),
                                )
                            }
                            if (message.isEdited && !deleted) {
                                Text(
                                    text = "ویرایش‌شده",
                                    style = AppTypography.labelSmall,
                                    color = DfThemeColors.textSecondary(),
                                )
                            }
                            Text(
                                text = ForumChatTimeline.messageClock(message.createdAt),
                                style = AppTypography.labelSmall,
                                color = DfThemeColors.textSecondary(),
                            )
                        }
                    }
                }
                if (message.reactions.isNotEmpty() && !deleted) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xxs),
                        modifier = Modifier.padding(top = 3.dp),
                    ) {
                        message.reactions.forEach { reaction ->
                            val selected = message.myReaction == reaction.emoji
                            Surface(
                                onClick = { onReactionClick?.invoke(reaction.emoji) },
                                enabled = onReactionClick != null,
                                shape = CircleShape,
                                color = if (selected) DfThemeColors.primaryContainer()
                                    else DfThemeColors.surface(),
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) DfThemeColors.primary().copy(alpha = 0.32f)
                                    else DfThemeColors.outlineSubtle(),
                                ),
                            ) {
                                Text(
                                    text = "${reaction.emoji}  ${DateUtils.toPersianDigits(reaction.count.toString())}",
                                    style = AppTypography.labelSmall,
                                    color = DfThemeColors.textPrimary(),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                )
                            }
                        }
                    }
                }
                if (showQuickActions && !deleted) {
                    ForumQuickActions(
                        selectedReaction = message.myReaction,
                        onReact = { onReactionClick?.invoke(it) },
                        onReply = onReply,
                        onMore = onMore,
                        modifier = Modifier.padding(top = AppSpacing.xs),
                    )
                }
            }
        }
    }
}

@Composable
private fun ForumQuickActions(
    selectedReaction: String,
    onReact: (String) -> Unit,
    onReply: () -> Unit,
    onMore: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = DfThemeColors.surface(),
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
        shadowElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState())
                .padding(horizontal = AppSpacing.xs, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(1.dp),
        ) {
            FORUM_ALLOWED_REACTIONS.forEach { emoji ->
                Surface(
                    onClick = { onReact(emoji) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (emoji == selectedReaction) DfThemeColors.primaryContainer()
                        else DfThemeColors.surface(),
                    modifier = Modifier.size(48.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(emoji, style = AppTypography.cardTitle)
                    }
                }
            }
            ForumQuickActionIcon(DfIcons.MessageCircle, "پاسخ", onReply)
            ForumQuickActionIcon(DfIcons.MoreVertical, "اقدامات بیشتر", onMore)
        }
    }
}

@Composable
private fun ForumQuickActionIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = DfThemeColors.surfaceVariant().copy(alpha = 0.48f),
        modifier = Modifier.size(48.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = label, tint = DfThemeColors.primary(),
                modifier = Modifier.size(20.dp))
        }
    }
}

private fun bubbleShapeFor(isMine: Boolean, tail: Boolean): RoundedCornerShape =
    if (isMine) {
        RoundedCornerShape(
            topStart = 17.dp,
            topEnd = if (tail) 5.dp else 17.dp,
            bottomEnd = 17.dp,
            bottomStart = 17.dp,
        )
    } else {
        RoundedCornerShape(
            topStart = if (tail) 5.dp else 17.dp,
            topEnd = 17.dp,
            bottomEnd = 17.dp,
            bottomStart = 17.dp,
        )
    }

@Composable
private fun ForumReplyQuote(reply: ForumReplyPreviewDto, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = AppSpacing.xs)
            .clip(RoundedCornerShape(10.dp))
            .background(DfThemeColors.primary().copy(alpha = 0.1f))
            .clickable(enabled = !reply.unavailable, onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .size(width = 3.dp, height = 46.dp)
                .background(DfThemeColors.primary()),
        )
        Column(
            modifier = Modifier.padding(horizontal = AppSpacing.sm, vertical = AppSpacing.xxs),
        ) {
            Text(
                text = if (reply.unavailable) "پیام در دسترس نیست" else reply.senderLabel,
                style = AppTypography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = DfThemeColors.primary(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!reply.unavailable) {
                Text(
                    text = reply.bodyPreview.orEmpty(),
                    style = AppTypography.meta,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}


/** Safe, dependency-free inline Markdown for forum messages. Never renders HTML. */
internal fun formatForumMarkdown(source: String): AnnotatedString = buildAnnotatedString {
    val tokens = Regex("""(\*\*[^*\n]+\*\*|__[^_\n]+__|\*[^*\n]+\*|_[^_\n]+_|`[^`\n]+`)""")
    var offset = 0
    for (match in tokens.findAll(source)) {
        append(source.substring(offset, match.range.first))
        val token = match.value
        when {
            token.startsWith("**") || token.startsWith("__") ->
                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(token.substring(2, token.length - 2)) }
            token.startsWith("*") || token.startsWith("_") ->
                withStyle(SpanStyle(fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)) { append(token.substring(1, token.length - 1)) }
            else -> withStyle(SpanStyle(fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)) {
                append(token.substring(1, token.length - 1))
            }
        }
        offset = match.range.last + 1
    }
    append(source.substring(offset))
}
