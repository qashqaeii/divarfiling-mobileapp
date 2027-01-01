package ir.divarfiling.mobile.feature.crm.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import ir.divarfiling.mobile.core.design.AppShapes
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.R
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.network.LinkedListingDto
import ir.divarfiling.mobile.feature.crm.ContactLinkedListingShare
import ir.divarfiling.mobile.feature.crm.CrmContactChannels
import ir.divarfiling.mobile.feature.crm.LinkedListingShareTarget

@Composable
internal fun ContactLinkedListingsHeader(count: Int, allSelected: Boolean, onToggleAll: () -> Unit, canSelect: Boolean = true) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = AppSpacing.screenHorizontal),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("فایل‌های ارسال‌شده (${DateUtils.toPersianDigits(count.toString())})",
            style = AppTypography.sectionTitle, color = DfThemeColors.textPrimary(),
            modifier = Modifier.weight(1f))
        if (canSelect) TextButton(onClick = onToggleAll, modifier = Modifier.heightIn(min = 48.dp)) {
            Text(if (allSelected) "لغو انتخاب همه" else "انتخاب همه", style = AppTypography.labelSmall)
        }
    }
}

@Composable
internal fun ContactLinkedListingCard(
    listing: LinkedListingDto,
    selected: Boolean,
    selectionMode: Boolean,
    targets: List<LinkedListingShareTarget>,
    onToggle: () -> Unit,
    onOpenLink: (String) -> Unit,
    onShare: (LinkedListingShareTarget) -> Unit,
    onCopy: () -> Unit,
    canShare: Boolean = true,
    isSubmitting: Boolean = false,
) {
    val title = listing.title?.takeIf { it.isNotBlank() } ?: listing.token
    Surface(
        modifier = Modifier.fillMaxWidth().padding(horizontal = AppSpacing.screenHorizontal),
        shape = AppShapes.Card,
        color = if (selected) DfThemeColors.primaryContainer().copy(alpha = 0.35f) else DfThemeColors.surface(),
        border = BorderStroke(1.dp, if (selected) DfThemeColors.primary() else DfThemeColors.outlineSubtle()),
        shadowElevation = 0.dp,
    ) {
        Column(Modifier.fillMaxWidth().padding(start = 4.dp, end = 8.dp, top = 6.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                if (canShare) Checkbox(
                    checked = selected,
                    onCheckedChange = { onToggle() },
                    enabled = !isSubmitting,
                    modifier = Modifier.size(48.dp).semantics { contentDescription = "انتخاب $title" },
                )
                Column(Modifier.weight(1f).padding(top = 6.dp, end = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(title, style = AppTypography.cardTitle, color = DfThemeColors.textPrimary(), maxLines = 2, overflow = TextOverflow.Ellipsis)
                    listing.price?.takeIf { it.isNotBlank() }?.let {
                        Text(ContactLinkedListingShare.priceLabel(it), style = AppTypography.bodyDescription, fontWeight = FontWeight.SemiBold,
                            color = DfThemeColors.textPrimary(), maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically) {
                val role = listing.role?.takeIf { it.isNotBlank() }
                if (role != null) {
                    Text(role, style = AppTypography.meta, color = DfThemeColors.textSecondary(),
                        modifier = Modifier.weight(1f).padding(start = 12.dp))
                } else {
                    androidx.compose.foundation.layout.Spacer(Modifier.weight(1f))
                }
                val link = listing.link?.takeIf { it.isNotBlank() }
                if (link != null) TextButton(onClick = { onOpenLink(link) }, enabled = !isSubmitting) {
                    Icon(DfIcons.ExternalLink, contentDescription = "مشاهده فایل $title", modifier = Modifier.size(20.dp),
                        tint = DfThemeColors.textSecondary())
                    Text("مشاهده فایل", modifier = Modifier.padding(start = 4.dp), style = AppTypography.labelSmall)
                }
                if (canShare && !selectionMode) LinkedListingShareIcons(targets, "فایل $title", onShare, onCopy, enabled = !isSubmitting, directActions = false)
            }
        }
    }
}

@Composable
internal fun LinkedListingSelectionBar(
    count: Int,
    targets: List<LinkedListingShareTarget>,
    onClear: () -> Unit,
    onShare: (LinkedListingShareTarget) -> Unit,
    onCopy: () -> Unit,
    onChooseChannel: (() -> Unit)? = null,
    isSubmitting: Boolean = false,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = DfThemeColors.surface(),
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
        shadowElevation = 0.dp,
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = AppSpacing.xs, vertical = AppSpacing.xxs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onClear, enabled = !isSubmitting, modifier = Modifier.size(48.dp)) {
                Icon(DfIcons.X, "لغو انتخاب", tint = DfThemeColors.textSecondary())
            }
            Text("${DateUtils.toPersianDigits(count.toString())} فایل انتخاب شد",
                style = AppTypography.bodyDescription, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f), color = DfThemeColors.primary())
            if (onChooseChannel != null) {
                TextButton(onClick = onChooseChannel, enabled = !isSubmitting) {
                    Icon(DfIcons.Share2, contentDescription = null, modifier = Modifier.size(20.dp))
                    Text(if (isSubmitting) "در حال آماده‌سازی…" else "ارسال به مخاطب", modifier = Modifier.padding(start = 4.dp))
                }
            } else {
                LinkedListingShareIcons(targets, "فایل‌های انتخاب‌شده", onShare, onCopy, enabled = !isSubmitting)
            }
        }
    }
}

@Composable
private fun LinkedListingShareIcons(
    targets: List<LinkedListingShareTarget>,
    subject: String,
    onShare: (LinkedListingShareTarget) -> Unit,
    onCopy: () -> Unit,
    enabled: Boolean = true,
    directActions: Boolean = true,
) {
    // At most two direct actions, so the row fits a narrow screen in RTL.
    val direct = targets.sortedBy { when (it.key) { "whatsapp" -> 0; "telegram" -> 1; "bale" -> 2; else -> 3 } }.take(2)
    if (directActions) direct.forEach { target ->
        val label = CrmContactChannels.channelDef(target.key)?.label ?: target.key
        IconButton(onClick = { onShare(target) }, enabled = enabled, modifier = Modifier.size(48.dp)) {
            LinkedListingChannelIcon(target.key, "ارسال $subject با $label")
        }
    }
    var expanded by remember { mutableStateOf(false) }
    androidx.compose.foundation.layout.Box {
        IconButton(onClick = { expanded = true }, enabled = enabled, modifier = Modifier.size(48.dp)) {
            Icon(DfIcons.Share2, "روش‌های دیگر ارسال $subject", tint = DfThemeColors.primary(), modifier = Modifier.size(20.dp))
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            targets.forEach { target ->
                val label = CrmContactChannels.channelDef(target.key)?.label ?: target.key
                DropdownMenuItem(
                    text = { Text(label, style = AppTypography.bodyDescription) },
                    leadingIcon = { LinkedListingChannelIcon(target.key, null) },
                    enabled = enabled,
                    onClick = { expanded = false; onShare(target) },
                )
            }
            DropdownMenuItem(
                text = { Text("کپی متن فایل", style = AppTypography.bodyDescription) },
                leadingIcon = { Icon(DfIcons.Copy, null, tint = DfThemeColors.textSecondary()) },
                enabled = enabled,
                onClick = { expanded = false; onCopy() },
            )
        }
    }
}

@Composable
private fun LinkedListingChannelIcon(key: String, description: String?) {
    val def = CrmContactChannels.channelDef(key)
    if (key == "whatsapp") {
        Icon(painterResource(R.drawable.ic_whatsapp), description, tint = DfThemeColors.success(), modifier = Modifier.size(22.dp))
    } else {
        Icon(def?.icon ?: DfIcons.Share2, description,
            tint = def?.accent ?: DfThemeColors.primary(), modifier = Modifier.size(21.dp))
    }
}

@androidx.compose.ui.tooling.preview.Preview(name = "Linked listings · light", widthDp = 360, showBackground = true)
@Composable
private fun LinkedListingsLightPreview() = LinkedListingsPreview(false)

@androidx.compose.ui.tooling.preview.Preview(name = "Linked listings · dark", widthDp = 393, showBackground = true)
@Composable
private fun LinkedListingsDarkPreview() = LinkedListingsPreview(true)

@Composable
private fun LinkedListingsPreview(dark: Boolean) {
    ir.divarfiling.mobile.core.design.DivarFilingTheme(darkTheme = dark) {
        val targets = listOf(
            LinkedListingShareTarget("whatsapp", "https://wa.me/989120000000", false),
            LinkedListingShareTarget("telegram", "https://t.me/example", true),
            LinkedListingShareTarget("bale", "https://ble.ir/example", true),
        )
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            ContactLinkedListingsHeader(3, false, {})
            ContactLinkedListingCard(
                LinkedListingDto(1, "sample1", "اجاره آپارتمان تک واحدی",
                    "رهن ۱۷۰ میلیون تومان · اجاره ۱۶ میلیون تومان", link = "https://example.com", role = "پیشنهادی"),
                true, true, targets, {}, {}, {}, {},
            )
            ContactLinkedListingCard(
                LinkedListingDto(2, "sample2", "آپارتمان ۶۰ متری یک‌خوابه",
                    "رهن ۲۰۰ میلیون تومان · اجاره ۱۸ میلیون تومان", link = "https://example.com", role = "پیشنهادی"),
                false, true, targets, {}, {}, {}, {},
            )
            LinkedListingSelectionBar(1, targets, {}, {}, {})
        }
    }
}
