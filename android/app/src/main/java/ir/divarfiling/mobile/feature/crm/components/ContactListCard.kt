package ir.divarfiling.mobile.feature.crm.components

import ir.divarfiling.mobile.core.design.components.DfRevealPattern
import ir.divarfiling.mobile.core.design.components.dfMotionReveal

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfColors
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.DivarFilingTheme
import ir.divarfiling.mobile.core.design.FormatUtils
import ir.divarfiling.mobile.core.design.components.AppAvatarSize
import ir.divarfiling.mobile.core.design.components.AppContactAvatar
import ir.divarfiling.mobile.core.network.ContactDto
import ir.divarfiling.mobile.feature.crm.ContactTypeVisuals
import ir.divarfiling.mobile.feature.crm.CrmConstants
import ir.divarfiling.mobile.feature.filing.components.FilingChrome

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ContactListCard(
    contact: ContactDto,
    onClick: () -> Unit,
    onCallClick: () -> Unit,
    onWhatsAppClick: () -> Unit,
    onSmsClick: (() -> Unit)? = null,
    onSuggestClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    selectionMode: Boolean = false,
    selected: Boolean = false,
    onToggleSelect: (() -> Unit)? = null,
    onArchiveDueClick: (() -> Unit)? = null,
) {
    val archived = contact.isArchived
    val statusText = if (archived) contact.displayStatus.orEmpty() else contact.status.orEmpty()
    val statusStyle = statusColors(statusText)
    val archiveDueColor = if (archived) archiveDueColorFromStatus(contact.archiveDueStatus) else statusStyle.first
    val typeVisual = ContactTypeVisuals.visualFor(contact.customerType)
    val followUpLabel = if (archived) {
        contact.archiveDueStatus?.label?.takeIf { it.isNotBlank() }
            ?: contact.archivedAt?.let {
                DateUtils.formatJalaliDateTime(it) ?: DateUtils.formatJalaliDate(it)
            }?.let { "بایگانی $it" }
    } else {
        contact.nextFollowUpAt?.let { next ->
            DateUtils.formatRelativeTimeUntil(next)
                ?: DateUtils.formatJalaliDateTime(next)
        }?.let { "پیگیری $it" }
    }
    val canSuggest = !archived &&
        CrmConstants.isMatchEligible(contact.customerType) &&
        onSuggestClick != null
    val budgetLabel = contact.budget?.takeIf { it > 0 }?.let { FormatUtils.formatPriceShort(it) }
    val priorityLabel = contact.priority?.takeIf {
        it.isNotBlank() && it != "عادی" && it != "متوسط"
    }
    val sourceLabel = contact.source?.takeIf { it.isNotBlank() }
    val tagsLabel = contact.tags?.takeIf { it.isNotBlank() }
        ?.let { parseContactAreas(it).take(2).joinToString("، ").takeIf { joined -> joined.isNotBlank() } }

    Surface(
        onClick = {
            if (selectionMode) {
                onToggleSelect?.invoke()
            } else {
                onClick()
            }
        },
        modifier = modifier.fillMaxWidth().dfMotionReveal(DfRevealPattern.SoftScale).semantics { if (selectionMode) this.selected = selected },
        shape = FilingChrome.shape,
        color = if (selected) {
            androidx.compose.ui.graphics.lerp(DfThemeColors.surface(), DfThemeColors.primary(), 0.08f)
        } else {
            FilingChrome.surface()
        },
        shadowElevation = 0.dp,
        border = androidx.compose.foundation.BorderStroke(
            if (selected) 1.5.dp else 1.dp,
            if (selected) DfThemeColors.primary() else DfThemeColors.cardOutline(),
        ),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                archiveDueColor,
                                archiveDueColor.copy(alpha = 0.12f),
                                Color.Transparent,
                            ),
                        ),
                    ),
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AppSpacing.sm, vertical = AppSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (selectionMode) {
                        ContactSelectMark(
                            selected = selected,
                            onClick = { onToggleSelect?.invoke() },
                        )
                    }
                    AppContactAvatar(contact = contact, size = AppAvatarSize.Medium)
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = contact.fullName,
                            style = AppTypography.cardTitle,
                            fontWeight = FontWeight.Bold,
                            color = DfThemeColors.textPrimary(),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        contact.phone?.takeIf { it.isNotBlank() }?.let { phone ->
                            Text(
                                text = phone,
                                style = AppTypography.meta,
                                fontWeight = FontWeight.SemiBold,
                                color = DfThemeColors.textSecondary(),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (archived) {
                            contact.archiveReason?.takeIf { it.isNotBlank() }?.let { reason ->
                                Text(
                                    text = reason,
                                    style = AppTypography.meta,
                                    color = DfThemeColors.textSecondary(),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            contact.customerType?.takeIf { it.isNotBlank() }?.let { type ->
                                ContactMetaChip(
                                    text = type,
                                    color = typeVisual.accent,
                                    background = typeVisual.container.copy(alpha = 0.55f),
                                    icon = typeVisual.icon,
                                )
                            }
                            priorityLabel?.let { priority ->
                                ContactMetaChip(
                                    text = priority,
                                    color = DfThemeColors.onWarning(),
                                    background = DfThemeColors.warningContainer(),
                                )
                            }
                        }
                    }
                }
                if (archived || statusText.isNotBlank()) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.xxs),
                    ) {
                        if (archived && !statusText.contains("بایگانی")) {
                            ContactSoftBadge(
                                text = "بایگانی",
                                color = DfThemeColors.textSecondary(),
                                background = DfThemeColors.surfaceVariant(),
                            )
                        }
                        if (statusText.isNotBlank()) {
                            ContactSoftBadge(
                                text = statusText,
                                color = statusStyle.second,
                                background = statusStyle.third,
                                showDot = true,
                                dotColor = statusStyle.first,
                            )
                        }
                    }
                }

                val detailChips = buildList {
                    budgetLabel?.let { add("بودجه $it") }
                    sourceLabel?.let { add(it) }
                    tagsLabel?.let { add(it) }
                }
                if (detailChips.isNotEmpty()) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        detailChips.forEach { chip ->
                            ContactMetaChip(
                                text = chip,
                                color = DfThemeColors.textSecondary(),
                                background = DfThemeColors.surfaceVariant().copy(alpha = 0.55f),
                            )
                        }
                    }
                }

                if (!selectionMode) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = FilingChrome.shapeSmall,
                        color = DfThemeColors.surfaceVariant().copy(
                            alpha = if (DfThemeColors.isDark()) 0.22f else 0.30f,
                        ),
                        shadowElevation = 0.dp,
                    ) {
                        FlowRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 6.dp, vertical = 5.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            ContactActionWell(
                                label = "تماس",
                                icon = DfIcons.Phone,
                                tint = DfThemeColors.primary(),
                                onClick = onCallClick,
                                emphasized = true,
                            )
                            if (onSmsClick != null) {
                                ContactActionWell(
                                    label = "پیامک",
                                    icon = DfIcons.MessageSquare,
                                    tint = DfThemeColors.textSecondary(),
                                    onClick = onSmsClick,
                                )
                            }
                            ContactActionWell(
                                label = "واتساپ",
                                icon = DfIcons.MessageCircle,
                                tint = DfThemeColors.success(),
                                onClick = onWhatsAppClick,
                            )
                            if (canSuggest && onSuggestClick != null) {
                                ContactActionWell(
                                    label = "پیشنهاد",
                                    icon = DfIcons.WandSparkles,
                                    tint = DfThemeColors.warning(),
                                    onClick = onSuggestClick,
                                )
                            }
                        }
                    }
                }

                when {
                    followUpLabel != null -> {
                        val followTint = if (archived) archiveDueColor else DfThemeColors.warning()
                        Surface(
                            onClick = { if (archived) onArchiveDueClick?.invoke() },
                            enabled = archived && onArchiveDueClick != null,
                            shape = RoundedCornerShape(100.dp),
                            color = followTint.copy(alpha = 0.10f),
                            shadowElevation = 0.dp,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = DfIcons.Clock,
                                    contentDescription = null,
                                    tint = followTint,
                                    modifier = Modifier.size(13.dp),
                                )
                                Text(
                                    text = followUpLabel,
                                    style = AppTypography.meta,
                                    fontWeight = FontWeight.SemiBold,
                                    color = followTint,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (archived) {
                                    contact.archiveDueStatus?.jalali?.takeIf { it.isNotBlank() }?.let { jalali ->
                                        Text(
                                            text = "· $jalali",
                                            style = AppTypography.labelSmall,
                                            color = DfThemeColors.textSecondary(),
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }
                    }
                    else -> ContactUpdatedLabel(updatedAt = contact.updatedAt)
                }
            }
        }
    }
}

@Composable
private fun ContactSelectMark(
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (selected) {
            DfThemeColors.primary()
        } else {
            Color.Transparent
        },
        border = androidx.compose.foundation.BorderStroke(0.7.dp, if (selected) DfThemeColors.primary().copy(alpha = 0.35f) else DfThemeColors.outlineSubtle()),
        modifier = Modifier.size(48.dp).semantics { this.selected = selected },
        shadowElevation = 0.dp,
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (selected) {
                Icon(
                    imageVector = DfIcons.Check,
                    contentDescription = null,
                    tint = DfThemeColors.surface(),
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
internal fun ContactActionWell(
    label: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit,
    emphasized: Boolean = false,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
        modifier = Modifier
            .widthIn(min = 48.dp)
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 3.dp),
    ) {
        Surface(
            shape = CircleShape,
            color = if (emphasized) {
                tint.copy(alpha = 0.14f)
            } else {
                DfThemeColors.surface().copy(alpha = 0.72f)
            },
            shadowElevation = 0.dp,
            modifier = Modifier.size(36.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(17.dp),
                )
            }
        }
        Text(
            text = label,
            style = AppTypography.labelSmall,
            fontWeight = if (emphasized) FontWeight.Bold else FontWeight.Medium,
            color = DfThemeColors.textSecondary(),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
internal fun ContactMetaChip(
    text: String,
    color: Color,
    background: Color,
    icon: ImageVector? = null,
) {
    Surface(
        shape = RoundedCornerShape(100.dp),
        color = background,
        shadowElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(11.dp),
                )
            }
            Text(
                text = text,
                style = AppTypography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = color,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
internal fun ContactSoftBadge(
    text: String,
    color: Color,
    background: Color,
    showDot: Boolean = false,
    dotColor: Color = color,
) {
    Surface(
        shape = RoundedCornerShape(100.dp),
        color = background,
        shadowElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (showDot) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(dotColor),
                )
            }
            Text(
                text = text,
                style = AppTypography.labelSmall,
                color = color,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ContactUpdatedLabel(updatedAt: String?) {
    val (jalaliDate, jalaliTime) = ContactsFilters.splitUpdatedAt(updatedAt)
    if (jalaliDate == "—") return
    val relative = ContactsFilters.relativeUpdatedLabel(updatedAt)
    val display = when {
        relative != null && jalaliTime.isNotBlank() -> "$relative · $jalaliTime"
        relative != null -> relative
        jalaliTime.isNotBlank() -> "$jalaliDate · $jalaliTime"
        else -> jalaliDate
    }
    Text(
        text = "آخرین فعالیت $display",
        style = AppTypography.meta,
        color = DfThemeColors.textSecondary(),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
private fun statusColors(status: String): Triple<Color, Color, Color> = when {
    status.contains("پیگیری") -> Triple(DfThemeColors.warning(), DfThemeColors.onWarning(), DfThemeColors.warningContainer())
    status.contains("بازدید") -> Triple(DfThemeColors.success(), DfThemeColors.onSuccess(), DfThemeColors.successContainer())
    status == "جدید" -> Triple(DfThemeColors.info(), DfThemeColors.onInfo(), DfThemeColors.infoContainer())
    status.contains("قرارداد") -> Triple(DfThemeColors.primary(), DfThemeColors.onPrimaryContainer(), DfThemeColors.primaryContainer())
    else -> Triple(DfThemeColors.textSecondary(), DfThemeColors.textSecondary(), DfThemeColors.surfaceVariant())
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun ContactListCardPreview() {
    DivarFilingTheme {
        Column(
            modifier = Modifier.padding(AppSpacing.screenHorizontal),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            ContactListCard(
                contact = ContactDto(
                    id = 1,
                    fullName = "علی رضایی",
                    phone = "۰۹۱۲۱۲۳۴۵۶۷",
                    customerType = "خریدار",
                    status = "در حال پیگیری",
                    priority = "بالا",
                    budget = 5_000_000_000,
                    source = "دیوار",
                    nextFollowUpAt = "2026-07-02T10:00:00Z",
                    updatedAt = "2026-06-28T10:00:00Z",
                ),
                onClick = {},
                onCallClick = {},
                onWhatsAppClick = {},
                onSmsClick = {},
                onSuggestClick = {},
            )
        }
    }
}
