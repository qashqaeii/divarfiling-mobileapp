package ir.divarfiling.mobile.feature.crm.components

import ir.divarfiling.mobile.core.design.components.DfRevealPattern
import ir.divarfiling.mobile.core.design.components.dfMotionReveal

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import ir.divarfiling.mobile.core.design.AppShapes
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
import ir.divarfiling.mobile.feature.crm.CrmContactChannels
import ir.divarfiling.mobile.feature.filing.components.FilingChrome

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
fun ContactListCard(
    contact: ContactDto,
    onClick: () -> Unit,
    onCallClick: () -> Unit,
    onWhatsAppClick: () -> Unit,
    onSocialClick: (String) -> Unit = {},
    onSmsClick: (() -> Unit)? = null,
    onSuggestClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    selectionMode: Boolean = false,
    selected: Boolean = false,
    onToggleSelect: (() -> Unit)? = null,
    onLongPressSelect: (() -> Unit)? = null,
    onArchiveDueClick: (() -> Unit)? = null,
) {
    val compact = LocalConfiguration.current.screenWidthDp < 380 || LocalDensity.current.fontScale >= 1.25f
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

    val channels = contact.activeChannels.toSet()
    val social = CrmContactChannels.socialNetworks.filter {
        it.key in channels && !contact.socialLinks[it.key].isNullOrBlank()
    }
    Surface(
        modifier = modifier.fillMaxWidth()
            .combinedClickable(
                onClick = { if (selectionMode) onToggleSelect?.invoke() else onClick() },
                onLongClick = { onLongPressSelect?.invoke() },
                onLongClickLabel = "انتخاب مخاطب",
            )
            .semantics { if (selectionMode) this.selected = selected },
        shape = AppShapes.Card,
        color = if (selected) DfThemeColors.primaryContainer() else FilingChrome.surface(),
        border = FilingChrome.border(emphasized = selected),
        shadowElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(9.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (selectionMode) ContactSelectMark(selected = selected, onClick = { onToggleSelect?.invoke() })
            AppContactAvatar(contact = contact, size = AppAvatarSize.Small)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    contact.fullName,
                    style = AppTypography.cardTitle,
                    fontWeight = FontWeight.SemiBold,
                    color = DfThemeColors.textPrimary(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                contact.customerType?.takeIf { it.isNotBlank() }?.let { type ->
                    Text(
                        type,
                        style = AppTypography.labelSmall,
                        color = DfThemeColors.textSecondary(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        contact.phone.orEmpty().ifBlank { statusText },
                        style = AppTypography.meta, color = DfThemeColors.textSecondary(),
                        maxLines = 1, modifier = Modifier.weight(1f), overflow = TextOverflow.Ellipsis,
                    )
                    if (followUpLabel != null && !compact) {
                        Text(followUpLabel, style = AppTypography.labelSmall,
                            color = DfThemeColors.warning(), maxLines = 1,
                            overflow = TextOverflow.Ellipsis)
                    }
                }
                if (compact && followUpLabel != null) Text(followUpLabel, style = AppTypography.labelSmall,
                    color = archiveDueColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (!selectionMode) {
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (!contact.phone.isNullOrBlank() && (channels.isEmpty() || "phone" in channels)) {
                        ContactCompactAction(DfIcons.Phone, "تماس", DfThemeColors.primary(), onCallClick)
                    }
                    val primarySocial = social.take(if (compact) 0 else 1)
                    primarySocial.forEach { channel ->
                        ContactCompactAction(channel.icon, channel.label, channel.accent) { onSocialClick(channel.key) }
                    }
                    if (!compact && primarySocial.isEmpty() && "whatsapp" in channels && !contact.phone.isNullOrBlank()) {
                        ContactCompactAction(DfIcons.MessageCircle, "واتساپ", DfThemeColors.success(), onWhatsAppClick)
                    }
                    if (canSuggest && !compact) {
                        ContactCompactAction(DfIcons.Sparkles, "پیشنهاد ملک", DfThemeColors.primary()) { onSuggestClick?.invoke() }
                    }
                    if (social.size > primarySocial.size || (compact && canSuggest) || "sms" in channels || (compact && "whatsapp" in channels)) {
                        ContactCompactAction(DfIcons.ChevronLeft, "جزئیات و سایر راه‌ها", DfThemeColors.textSecondary(), onClick)
                    }
                }
            }
        }
    }
}

@Composable
private fun ContactCompactAction(
    icon: ImageVector, label: String, tint: Color, onClick: () -> Unit,
) {
    Box(
        modifier = Modifier.size(48.dp).clip(RoundedCornerShape(10.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(19.dp))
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
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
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
