package ir.divarfiling.mobile.feature.forum

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfModalBottomSheet
import ir.divarfiling.mobile.core.network.ForumMessageDto

/** Full set of message actions, deliberately secondary to one-tap inline reactions. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForumMessageContextSheet(
    message: ForumMessageDto,
    canModerate: Boolean,
    onDismiss: () -> Unit,
    onReply: () -> Unit,
    onCopy: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onReport: () -> Unit,
    onPin: () -> Unit,
    onReaction: (String) -> Unit,
) {
    val actions = buildList {
        if (!message.isDeleted) {
            add(ForumContextAction("پاسخ", DfIcons.MessageCircle) { onReply(); onDismiss() })
        }
        if (!message.isDeleted && message.body.isNotBlank()) {
            add(ForumContextAction("کپی متن", DfIcons.Copy) { onCopy(); onDismiss() })
        }
        if (forumCanEditMessage(message.isMine, message.isDeleted)) {
            add(ForumContextAction("ویرایش", DfIcons.Pencil) { onEdit(); onDismiss() })
        }
        if (!message.isMine && !message.isDeleted) {
            add(ForumContextAction("گزارش", DfIcons.Flag) { onReport(); onDismiss() })
        }
        if (canModerate && !message.isDeleted) {
            add(
                ForumContextAction(
                    if (message.isPinned) "برداشتن سنجاق" else "سنجاق پیام",
                    DfIcons.Pin,
                ) { onPin(); onDismiss() },
            )
        }
        if ((message.isMine || canModerate) && !message.isDeleted) {
            add(ForumContextAction("حذف پیام", DfIcons.Trash, destructive = true) {
                onDelete(); onDismiss()
            })
        }
    }

    DfModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = (LocalConfiguration.current.screenHeightDp * 0.72f).dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AppSpacing.md, vertical = AppSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.md),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = AppShapes.IconContainer,
                    color = DfThemeColors.primaryContainer(),
                ) {
                    Box(modifier = Modifier.size(42.dp), contentAlignment = Alignment.Center) {
                        Icon(
                            DfIcons.MessageCircle,
                            contentDescription = null,
                            tint = DfThemeColors.primary(),
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "اقدامات پیام",
                        style = AppTypography.cardTitle,
                        fontWeight = FontWeight.Bold,
                        color = DfThemeColors.textPrimary(),
                    )
                    Text(
                        message.senderLabel,
                        style = AppTypography.labelSmall,
                        color = DfThemeColors.textSecondary(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(DfIcons.X, contentDescription = "بستن", tint = DfThemeColors.textSecondary())
                }
            }

            ForumContextMessagePreview(message)

            if (!message.isDeleted) {
                Text(
                    "واکنش سریع",
                    style = AppTypography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = DfThemeColors.textSecondary(),
                )
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                ) {
                    FORUM_ALLOWED_REACTIONS.forEach { emoji ->
                        Surface(
                            modifier = Modifier.size(48.dp),
                            onClick = { onReaction(emoji); onDismiss() },
                            shape = RoundedCornerShape(14.dp),
                            color = if (message.myReaction == emoji) DfThemeColors.primaryContainer()
                                else DfThemeColors.surfaceVariant().copy(alpha = 0.55f),
                            border = BorderStroke(
                                1.dp,
                                if (message.myReaction == emoji) DfThemeColors.primary().copy(alpha = 0.38f)
                                else DfThemeColors.outlineSubtle(),
                            ),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(emoji, style = AppTypography.cardTitle)
                            }
                        }
                    }
                }
            }

            if (actions.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                    actions.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                        ) {
                            pair.forEach { action ->
                                ForumContextActionTile(action, Modifier.weight(1f))
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

private data class ForumContextAction(
    val label: String,
    val icon: ImageVector,
    val destructive: Boolean = false,
    val onClick: () -> Unit,
)

@Composable
private fun ForumContextActionTile(action: ForumContextAction, modifier: Modifier = Modifier) {
    val tint = if (action.destructive) DfThemeColors.error() else DfThemeColors.textPrimary()
    Surface(
        modifier = modifier.heightIn(min = 58.dp),
        onClick = action.onClick,
        shape = AppShapes.CardSmall,
        color = if (action.destructive) DfThemeColors.errorContainer().copy(alpha = 0.45f)
            else DfThemeColors.surfaceVariant().copy(alpha = 0.38f),
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = AppSpacing.sm, vertical = AppSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        ) {
            Icon(action.icon, contentDescription = null, tint = tint, modifier = Modifier.size(19.dp))
            Text(
                action.label,
                style = AppTypography.labelLarge,
                color = tint,
                fontWeight = FontWeight.Medium,
                maxLines = 2,
            )
        }
    }
}

@Composable
private fun ForumContextMessagePreview(message: ForumMessageDto) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = AppShapes.CardSmall,
        color = DfThemeColors.surfaceVariant().copy(alpha = 0.42f),
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
    ) {
        Column(
            modifier = Modifier.padding(AppSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.xxs),
        ) {
            Text(
                text = message.senderLabel,
                style = AppTypography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = DfThemeColors.primary(),
            )
            Text(
                text = if (message.isDeleted) "این پیام حذف شده است" else message.body,
                style = AppTypography.bodyDescription,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                color = DfThemeColors.textPrimary(),
            )
        }
    }
}

@Composable
fun ForumChatDaySeparator(label: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxWidth().padding(vertical = AppSpacing.md),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = AppShapes.ButtonPill,
            color = DfThemeColors.surfaceVariant().copy(alpha = 0.68f),
            border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
        ) {
            Text(
                text = label,
                style = AppTypography.labelSmall,
                fontWeight = FontWeight.Medium,
                color = DfThemeColors.textSecondary(),
                modifier = Modifier.padding(horizontal = AppSpacing.md, vertical = AppSpacing.xs),
            )
        }
    }
}
