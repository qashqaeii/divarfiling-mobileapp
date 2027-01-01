@file:OptIn(ExperimentalMaterial3Api::class)

package ir.divarfiling.mobile.feature.forum

import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import ir.divarfiling.mobile.core.design.components.DfMaterialTextButton as TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfAsyncImage
import ir.divarfiling.mobile.core.design.components.DfScreenContainerColor
import ir.divarfiling.mobile.core.network.ForumMessageDto
import ir.divarfiling.mobile.core.network.ForumPinnedNoticeDto
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults

@Composable
fun ForumNoticeStrip(
    notices: List<ForumPinnedNoticeDto>,
    modifier: Modifier = Modifier,
) {
    if (notices.isEmpty()) return
    var expanded by rememberSaveable { mutableStateOf(false) }
    Surface(
        onClick = { expanded = !expanded },
        modifier = modifier.fillMaxWidth(),
        shape = AppShapes.CardSmall,
        color = DfThemeColors.primaryContainer().copy(alpha = 0.3f),
        border = null,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
                .padding(horizontal = AppSpacing.md, vertical = AppSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.xxs),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            ) {
                Icon(
                    DfIcons.Pin,
                    contentDescription = null,
                    tint = DfThemeColors.primary(),
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = if (notices.size > 1) "اطلاعیه‌های مدیریت" else "اطلاعیه مدیریت",
                    style = AppTypography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = DfThemeColors.textPrimary(),
                    modifier = Modifier.weight(1f),
                )
                if (notices.size > 1) {
                    Text(
                        DateUtils.toPersianDigits(notices.size.toString()),
                        style = AppTypography.labelSmall,
                        color = DfThemeColors.primary(),
                    )
                }
                Icon(
                    if (expanded) DfIcons.ChevronUp else DfIcons.ChevronDown,
                    contentDescription = if (expanded) "بستن اطلاعیه" else "مشاهده کامل اطلاعیه",
                    tint = DfThemeColors.textSecondary(),
                    modifier = Modifier.size(19.dp),
                )
            }
            notices.take(if (expanded) notices.size else 1).forEach { notice ->
                Text(
                    notice.body,
                    style = AppTypography.bodyDescription,
                    color = DfThemeColors.textSecondary(),
                    maxLines = if (expanded) 10 else 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun ForumPinnedBar(
    message: ForumMessageDto,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    onGoToMessage: () -> Unit = {},
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle),
        shape = AppShapes.Card,
        color = DfThemeColors.surface(),
        tonalElevation = 1.dp,
        shadowElevation = 0.dp,
    ) {
        Column(Modifier.padding(AppSpacing.sm)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        DfIcons.Pin,
                        contentDescription = null,
                        tint = DfThemeColors.primary(),
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = if (message.senderIsModerator && !message.isDeleted) "پیام سنجاق‌شده مدیریت" else "پیام سنجاق‌شده",
                        style = AppTypography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(start = AppSpacing.xs),
                    )
                }
                Icon(
                    if (expanded) DfIcons.ChevronUp else DfIcons.ChevronDown,
                    contentDescription = null,
                    tint = DfThemeColors.textSecondary(),
                    modifier = Modifier.size(18.dp),
                )
            }
            val preview = if (message.isDeleted) "پیام حذف شده" else message.body
            Text(
                text = if (expanded) preview else preview.take(80),
                style = AppTypography.meta,
                maxLines = if (expanded) 8 else 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = AppSpacing.xxs),
            )
            if (expanded) {
                TextButton(
                    onClick = onGoToMessage,
                    modifier = Modifier.align(Alignment.End),
                ) {
                    Icon(
                        DfIcons.ArrowRight,
                        contentDescription = null,
                        tint = DfThemeColors.primary(),
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        "مشاهده در گفتگو",
                        style = AppTypography.labelSmall,
                        color = DfThemeColors.primary(),
                    )
                }
            }
        }
    }
}

@Composable
fun ForumAvatar(url: String?, label: String, modifier: Modifier = Modifier) {
    val initial = label.firstOrNull()?.toString() ?: "?"
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(DfThemeColors.primaryContainer()),
        contentAlignment = Alignment.Center,
    ) {
        if (!url.isNullOrBlank()) {
            DfAsyncImage(
                url = url,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                shape = CircleShape,
            )
        } else {
            Text(text = initial, style = AppTypography.labelLarge, color = DfThemeColors.primary())
        }
    }
}

@Composable
fun ForumComposerBar(
    text: String,
    onTextChange: (String) -> Unit,
    placeholder: String,
    replyLabel: String?,
    onCancelReply: () -> Unit,
    editMode: Boolean,
    onCancelEdit: () -> Unit,
    onSend: () -> Unit,
    sendEnabled: Boolean,
    isSending: Boolean,
    pendingFailed: Boolean,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    replyPreview: String? = null,
    onDismissFailed: () -> Unit = {},
) {
    val focusRequester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    LaunchedEffect(replyLabel, editMode) {
        if (replyLabel != null || editMode) {
            focusRequester.requestFocus()
            keyboard?.show()
        }
    }
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = DfThemeColors.surface(),
        shadowElevation = 0.dp,
        border = null,
        shape = androidx.compose.ui.graphics.RectangleShape,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(
                start = AppSpacing.sm,
                end = AppSpacing.sm,
                top = AppSpacing.xs,
                bottom = AppSpacing.xs,
            ),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        ) {
            if (pendingFailed) {
                Surface(
                    shape = AppShapes.CardSmall,
                    color = DfThemeColors.errorContainer().copy(alpha = 0.45f),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .padding(horizontal = AppSpacing.sm, vertical = AppSpacing.xs),
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            DfIcons.CircleAlert, contentDescription = null,
                            tint = DfThemeColors.error(), modifier = Modifier.size(18.dp),
                        )
                        Text(
                            "ارسال پیام ناموفق بود",
                            style = AppTypography.labelSmall,
                            color = DfThemeColors.error(),
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(onClick = onRetry, enabled = !isSending) { Text("تلاش مجدد") }
                        IconButton(
                            onClick = onDismissFailed,
                            enabled = !isSending,
                            modifier = Modifier.size(36.dp),
                        ) {
                            Icon(DfIcons.X, contentDescription = "لغو ارسال ناموفق",
                                tint = DfThemeColors.textSecondary())
                        }
                    }
                }
            }
            if (editMode || replyLabel != null) {
                Surface(
                    shape = AppShapes.CardSmall,
                    color = DfThemeColors.primaryContainer().copy(alpha = 0.38f),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(AppSpacing.sm),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = 3.dp, height = 44.dp)
                                .background(DfThemeColors.primary()),
                        )
                        Icon(
                            if (editMode) DfIcons.Pencil else DfIcons.MessageCircle,
                            contentDescription = null,
                            tint = DfThemeColors.primary(),
                            modifier = Modifier.size(20.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                if (editMode) "ویرایش پیام" else "پاسخ به ${replyLabel.orEmpty()}",
                                style = AppTypography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = DfThemeColors.primary(),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (!editMode && !replyPreview.isNullOrBlank()) {
                                Text(
                                    replyPreview,
                                    style = AppTypography.labelSmall,
                                    color = DfThemeColors.textSecondary(),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        IconButton(
                            onClick = if (editMode) onCancelEdit else onCancelReply,
                            modifier = Modifier.size(40.dp),
                        ) {
                            Icon(
                                DfIcons.X,
                                contentDescription = if (editMode) "لغو ویرایش" else "لغو پاسخ",
                                tint = DfThemeColors.textSecondary(),
                            )
                        }
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = DfThemeColors.surfaceVariant().copy(alpha = 0.35f),
                    border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                ) {
                    BasicTextField(
                        value = text,
                        onValueChange = onTextChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester)
                            .padding(horizontal = AppSpacing.md, vertical = AppSpacing.sm),
                        textStyle = AppTypography.body.copy(color = DfThemeColors.textPrimary()),
                        enabled = !isSending,
                        minLines = 1,
                        maxLines = 5,
                        decorationBox = { innerTextField ->
                            Box(
                                modifier = Modifier.fillMaxWidth().heightIn(min = 28.dp),
                                contentAlignment = Alignment.CenterStart,
                            ) {
                                if (text.isEmpty()) {
                                    Text(
                                        placeholder,
                                        style = AppTypography.body,
                                        color = DfThemeColors.textMuted(),
                                        maxLines = 1,
                                    )
                                }
                                innerTextField()
                            }
                        },
                    )
                }
                Surface(
                    onClick = onSend,
                    enabled = sendEnabled && !isSending,
                    modifier = Modifier.size(48.dp),
                    shape = RoundedCornerShape(18.dp),
                    color = if (sendEnabled || isSending) DfThemeColors.primary()
                        else DfThemeColors.surfaceVariant(),
                    shadowElevation = 0.dp,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (isSending) {
                            androidx.compose.material3.CircularProgressIndicator(
                                modifier = Modifier.size(21.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp,
                            )
                        } else {
                            Icon(
                                if (editMode) DfIcons.Check else DfIcons.Send,
                                contentDescription = if (editMode) "ذخیره ویرایش" else "ارسال پیام",
                                tint = if (sendEnabled) MaterialTheme.colorScheme.onPrimary
                                else DfThemeColors.textSecondary(),
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ForumMessageActionBar(
    message: ForumMessageDto,
    canModerate: Boolean,
    onReply: () -> Unit,
    onReaction: () -> Unit,
    onCopy: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onReport: () -> Unit,
    onPin: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = AppShapes.BottomNav,
        color = DfThemeColors.surface(),
        tonalElevation = 2.dp,
        shadowElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = AppSpacing.sm, vertical = AppSpacing.sm),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        ) {
            ForumActionChip("پاسخ", DfIcons.MessageCircle, onReply)
            ForumActionChip("واکنش", DfIcons.Heart, onReaction)
            ForumActionChip("کپی", DfIcons.Copy, onCopy)
            if (message.isMine && !message.isDeleted) ForumActionChip("ویرایش", DfIcons.Pencil, onEdit)
            if ((message.isMine || canModerate) && !message.isDeleted) ForumActionChip("حذف", DfIcons.Trash, onDelete)
            if (!message.isMine) ForumActionChip("گزارش", DfIcons.Flag, onReport)
            if (canModerate && !message.isDeleted) {
                ForumActionChip(
                    if (message.isPinned) "برداشتن سنجاق" else "سنجاق",
                    DfIcons.Pin,
                    onPin,
                )
            }
            ForumActionChip("بستن", DfIcons.X, onDismiss)
        }
    }
}

@Composable
private fun ForumActionChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = AppShapes.Chip,
        color = DfThemeColors.surfaceVariant().copy(alpha = 0.45f),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = AppSpacing.sm, vertical = AppSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.xxs),
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(14.dp), tint = DfThemeColors.primary())
            Text(label, style = AppTypography.labelSmall, fontWeight = FontWeight.Medium)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForumReactionPicker(
    onPick: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = AppSpacing.screenHorizontal, vertical = AppSpacing.xs),
        shape = AppShapes.Card,
        color = DfThemeColors.surface(),
        tonalElevation = 2.dp,
        shadowElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppSpacing.md),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            FORUM_ALLOWED_REACTIONS.forEach { emoji ->
                Text(
                    text = emoji,
                    style = AppTypography.pageTitle,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable {
                            onPick(emoji)
                            onDismiss()
                        }
                        .padding(AppSpacing.sm),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForumTopBar(
    searchOpen: Boolean,
    onBack: () -> Unit,
    onToggleSearch: () -> Unit,
    onOpenProfile: () -> Unit,
) {
    TopAppBar(
        title = {
            Column {
                Text("تالار گفتگو", style = AppTypography.sectionTitle, fontWeight = FontWeight.Bold)
                Text(
                    "گفتگوی مشاوران املاک",
                    style = AppTypography.meta,
                    color = DfThemeColors.textSecondary(),
                )
            }
        },
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(DfIcons.ArrowRight, contentDescription = "بازگشت")
            }
        },
        actions = {
            ir.divarfiling.mobile.feature.crm.components.CrmContextHelp("تالار گفتگو", listOf(
                "گفتگو" to "پیام خود را بنویسید و ارسال کنید. برای یافتن پیام‌های قبلی از جستجو استفاده کنید.",
                "پاسخ و واکنش" to "از گزینه‌های پیام برای پاسخ، واکنش یا گزارش استفاده کنید.",
                "حریم خصوصی" to "اطلاعات محرمانه مشتریان و شماره تماس افراد را در تالار عمومی منتشر نکنید."
            ))
            IconButton(onClick = onToggleSearch) {
                Icon(
                    if (searchOpen) DfIcons.X else DfIcons.Search,
                    contentDescription = if (searchOpen) "بستن جستجو" else "جستجو",
                    tint = if (searchOpen) DfThemeColors.primary() else DfThemeColors.textPrimary(),
                )
            }
            IconButton(onClick = onOpenProfile) {
                Icon(DfIcons.User, contentDescription = "پروفایل")
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = DfScreenContainerColor),
    )
}

@Composable
fun ForumNewMessagesPill(
    count: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = AppShapes.ButtonPill,
        color = DfThemeColors.primary(),
        shadowElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = AppSpacing.md, vertical = AppSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.xxs),
        ) {
            Icon(DfIcons.ChevronDown, contentDescription = null, tint = androidx.compose.ui.graphics.Color.White, modifier = Modifier.size(16.dp))
            Text(
                text = "${DateUtils.toPersianDigits(count.toString())} پیام جدید",
                style = AppTypography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onPrimary,
            )
        }
    }
}
