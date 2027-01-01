package ir.divarfiling.mobile.feature.crm.components

import ir.divarfiling.mobile.core.design.components.DfRevealPattern
import ir.divarfiling.mobile.core.design.components.dfMotionReveal

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppElevations
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfColors
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.avatar.AvatarResolver
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.AppAvatar
import ir.divarfiling.mobile.core.design.components.AppAvatarSize
import ir.divarfiling.mobile.core.design.components.AppContactAvatar
import ir.divarfiling.mobile.core.network.TodayItemDto
import kotlin.math.absoluteValue

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TodayTaskCard(
    item: TodayItemDto,
    isOverdue: Boolean,
    isActionRunning: Boolean,
    onCall: () -> Unit,
    onWhatsApp: () -> Unit,
    onViewContact: () -> Unit,
    onComplete: () -> Unit,
    onPostpone: (days: Int) -> Unit,
    modifier: Modifier = Modifier,
    isCompleted: Boolean = false,
) {
    var showMenu by remember { mutableStateOf(false) }
    LaunchedEffect(isActionRunning) { if (isActionRunning) showMenu = false }
    val contactName = TodayTaskLabels.contactName(item)
    val taskTitle = TodayTaskLabels.titleLabel(item)
    val typeLabel = TodayTaskLabels.typeLabel(item.type)
    val dueLabel = TodayTaskLabels.dueLabel(item)
    val phone = item.contact?.phone
    val accent = taskAccentColor(contactName)
    val statusColor = if (isCompleted) DfThemeColors.onSuccess() else if (isOverdue) DfThemeColors.onError() else DfThemeColors.onPrimaryContainer()
    val statusBg = if (isCompleted) DfThemeColors.successContainer() else if (isOverdue) DfThemeColors.errorContainer() else DfThemeColors.primaryContainer()

    Surface(
        modifier = modifier.fillMaxWidth().dfMotionReveal(DfRevealPattern.Progressive),
        shape = AppShapes.Card,
        color = DfThemeColors.surface(),
        border = BorderStroke(
            1.dp,
            if (isOverdue && !isCompleted) DfThemeColors.error().copy(alpha = 0.32f) else DfThemeColors.outlineSubtle(),
        ),
        shadowElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppSpacing.md),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val taskContact = item.contact
                if (taskContact != null) {
                    AppContactAvatar(contact = taskContact, size = AppAvatarSize.Medium)
                } else {
                    AppAvatar(
                        resolved = AvatarResolver.resolveContact(contactName, null),
                        size = AppAvatarSize.Medium,
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        text = contactName,
                        style = AppTypography.cardTitle,
                        fontWeight = FontWeight.Bold,
                        color = DfThemeColors.textPrimary(),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (taskTitle != contactName) {
                        Text(
                            text = taskTitle,
                            style = AppTypography.labelSmall,
                            color = DfThemeColors.textSecondary(),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    phone?.let {
                        Text(
                            text = it,
                            style = AppTypography.labelSmall,
                            color = DfThemeColors.textMuted(),
                            maxLines = 1,
                        )
                    }
                }
            }
            HorizontalDivider(color = DfThemeColors.outlineSubtle().copy(alpha = 0.6f))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.xxs),
            ) {
                    TaskTypeBadge(label = if (isCompleted) "انجام‌شده" else typeLabel, isOverdue = isOverdue && !isCompleted)
                    dueLabel?.let {
                        Surface(shape = AppShapes.Chip, color = statusBg) {
                            Text(
                                text = it,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                style = AppTypography.labelSmall,
                                color = statusColor,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 2,
                                textAlign = TextAlign.End,
                            )
                        }
                    }
            }



            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    if (!phone.isNullOrBlank()) TodayQuickAction(
                        icon = DfIcons.Phone,
                        tint = DfThemeColors.primary(),
                        contentDescription = "تماس",
                        enabled = !isActionRunning,
                        onClick = onCall,
                    )
                    if (!phone.isNullOrBlank()) TodayQuickAction(
                        icon = DfIcons.MessageCircle,
                        tint = DfThemeColors.success(),
                        contentDescription = "واتساپ",
                        enabled = !isActionRunning,
                        onClick = onWhatsApp,
                    )
                    if (!isCompleted) TodayQuickAction(
                        icon = DfIcons.CircleCheck,
                        tint = DfThemeColors.info(),
                        contentDescription = "انجام",
                        enabled = !isActionRunning,
                        onClick = onComplete,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (item.contact?.id != null) TodayQuickAction(
                        icon = DfIcons.User,
                        tint = DfThemeColors.textSecondary(),
                        contentDescription = "مشاهده مخاطب",
                        enabled = !isActionRunning,
                        onClick = onViewContact,
                    )
                    if (!isCompleted) TodayQuickAction(
                        icon = DfIcons.Calendar,
                        tint = DfThemeColors.textSecondary(),
                        contentDescription = "تعویق پیگیری",
                        enabled = !isActionRunning,
                        onClick = { showMenu = true },
                    )
                Box {
                    IconButton(
                        onClick = { showMenu = true },
                        enabled = !isActionRunning && (!isCompleted || item.contact?.id != null),
                        modifier = Modifier.size(48.dp),
                    ) {
                        Icon(
                            imageVector = DfIcons.MoreVertical,
                            contentDescription = "بیشتر",
                            tint = DfThemeColors.textMuted(),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    DropdownMenu(expanded = showMenu && !isActionRunning, onDismissRequest = { showMenu = false }) {
                        if (!isCompleted) DropdownMenuItem(
                            text = { Text("تعویق ۱ روز") },
                            onClick = { showMenu = false; onPostpone(1) },
                        )
                        if (!isCompleted) DropdownMenuItem(
                            text = { Text("تعویق ۳ روز") },
                            onClick = { showMenu = false; onPostpone(3) },
                        )
                        if (!isCompleted) DropdownMenuItem(
                            text = { Text("تعویق ۱ هفته") },
                            onClick = { showMenu = false; onPostpone(7) },
                        )
                        if (item.contact?.id != null) DropdownMenuItem(
                            text = { Text("مشاهده مخاطب") },
                            onClick = { showMenu = false; onViewContact() },
                        )
                    }
                }
                }
            }
        }
    }
}

@Composable
private fun TaskTypeBadge(label: String, isOverdue: Boolean) {
    val bg = when {
        isOverdue -> DfThemeColors.errorContainer()
        label == "انجام‌شده" -> DfThemeColors.successContainer()
        label == "یادآور" -> DfThemeColors.infoContainer()
        label == "پیگیری" -> DfThemeColors.warningContainer()
        else -> DfThemeColors.primaryContainer()
    }
    val fg = when {
        isOverdue -> DfThemeColors.onError()
        label == "انجام‌شده" -> DfThemeColors.onSuccess()
        label == "یادآور" -> DfThemeColors.onInfo()
        label == "پیگیری" -> DfThemeColors.onWarning()
        else -> DfThemeColors.onPrimaryContainer()
    }
    Surface(shape = AppShapes.Chip, color = bg) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(fg),
            )
            Text(
                text = if (isOverdue) "معوق · $label" else label,
                style = AppTypography.labelSmall,
                color = fg,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun TodayQuickAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    contentDescription: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (enabled) tint else tint.copy(alpha = 0.45f),
            modifier = Modifier.size(20.dp),
        )
    }
}

private fun taskInitials(name: String): String {
    val parts = name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    return when {
        parts.isEmpty() -> "?"
        parts.size == 1 -> parts[0].take(1)
        else -> "${parts[0].take(1)}${parts[1].take(1)}"
    }
}

private fun taskAccentColor(name: String): Color {
    val palette = listOf(DfColors.Purple, DfColors.Blue, DfColors.Green, DfColors.Amber, DfColors.Rose)
    return palette[name.hashCode().absoluteValue % palette.size]
}
