package ir.divarfiling.mobile.feature.crm.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Checkbox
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
import ir.divarfiling.mobile.feature.crm.CrmConstants
import ir.divarfiling.mobile.feature.filing.components.FilingChrome

@OptIn(ExperimentalMaterial3Api::class)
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
) {
    val archived = contact.isArchived
    val statusText = if (archived) contact.displayStatus.orEmpty() else contact.status.orEmpty()
    val statusStyle = statusColors(statusText)
    val followUpLabel = if (archived) {
        contact.archivedAt?.let {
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
    val metaLine = listOfNotNull(
        contact.customerType?.takeIf { it.isNotBlank() },
        contact.budget?.let { FormatUtils.formatPriceShort(it) },
        contact.source?.takeIf { it.isNotBlank() },
    ).joinToString(" · ")

    Surface(
        onClick = {
            if (selectionMode) {
                onToggleSelect?.invoke()
            } else {
                onClick()
            }
        },
        modifier = modifier.fillMaxWidth(),
        shape = FilingChrome.shape,
        color = FilingChrome.surface(),
        border = FilingChrome.border(emphasized = selected),
        shadowElevation = if (selected) FilingChrome.elevationRaised else FilingChrome.elevation,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(statusStyle.first, statusStyle.first.copy(alpha = 0.18f)),
                        ),
                    ),
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (selectionMode) {
                        Checkbox(
                            checked = selected,
                            onCheckedChange = { onToggleSelect?.invoke() },
                        )
                    }
                    AppContactAvatar(contact = contact, size = AppAvatarSize.Medium)
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Text(
                            text = contact.fullName,
                            style = AppTypography.cardTitle,
                            fontWeight = FontWeight.Bold,
                            color = DfThemeColors.textPrimary(),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        contact.phone?.takeIf { it.isNotBlank() }?.let { phone ->
                            Text(
                                text = phone,
                                style = AppTypography.bodyDescription,
                                fontWeight = FontWeight.SemiBold,
                                color = DfThemeColors.textSecondary(),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (metaLine.isNotBlank()) {
                            Text(
                                text = metaLine,
                                style = AppTypography.meta,
                                color = DfThemeColors.textMuted(),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (archived) {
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

                if (!selectionMode) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        ContactActionButton(
                            label = "تماس",
                            icon = DfIcons.Phone,
                            tint = DfThemeColors.primary(),
                            onClick = onCallClick,
                            modifier = Modifier.weight(1f),
                            emphasized = true,
                        )
                        if (onSmsClick != null) {
                            ContactActionButton(
                                label = "پیامک",
                                icon = DfIcons.MessageSquare,
                                tint = DfThemeColors.textSecondary(),
                                onClick = onSmsClick,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        ContactActionButton(
                            label = "واتساپ",
                            icon = DfIcons.MessageCircle,
                            tint = DfColors.Green,
                            onClick = onWhatsAppClick,
                            modifier = Modifier.weight(1f),
                        )
                        if (canSuggest && onSuggestClick != null) {
                            ContactActionButton(
                                label = "پیشنهاد",
                                icon = DfIcons.WandSparkles,
                                tint = DfThemeColors.warning(),
                                onClick = onSuggestClick,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    followUpLabel?.let { label ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = DfIcons.Clock,
                                contentDescription = null,
                                tint = DfThemeColors.warning(),
                                modifier = Modifier.size(13.dp),
                            )
                            Text(
                                text = label,
                                style = AppTypography.meta,
                                fontWeight = FontWeight.SemiBold,
                                color = DfThemeColors.warning(),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    ContactUpdatedLabel(updatedAt = contact.updatedAt)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ContactActionButton(
    label: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    emphasized: Boolean = false,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 46.dp),
        shape = FilingChrome.shapeSmall,
        color = if (emphasized) tint.copy(alpha = 0.10f) else Color.Transparent,
        border = BorderStroke(
            width = 1.dp,
            color = if (emphasized) tint.copy(alpha = 0.22f) else DfThemeColors.outlineSubtle().copy(alpha = 0.5f),
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(17.dp),
            )
            Text(
                text = label,
                style = AppTypography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = tint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ContactSoftBadge(
    text: String,
    color: Color,
    background: Color,
    showDot: Boolean = false,
    dotColor: Color = color,
) {
    Surface(
        shape = FilingChrome.shapeSmall,
        color = background.copy(alpha = 0.92f),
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
        color = DfThemeColors.textMuted(),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

private fun statusColors(status: String): Triple<Color, Color, Color> = when {
    status.contains("پیگیری") -> Triple(DfColors.Amber, DfColors.Amber, DfColors.AmberLight)
    status.contains("بازدید") -> Triple(DfColors.Green, DfColors.Green, DfColors.GreenLight)
    status == "جدید" -> Triple(DfColors.Blue, DfColors.Blue, DfColors.BlueLight)
    status.contains("قرارداد") -> Triple(DfColors.Purple, DfColors.Purple, DfColors.PurpleContainer)
    else -> Triple(DfColors.TextMuted, DfColors.TextSecondary, DfColors.SurfaceVariant)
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
