package ir.divarfiling.mobile.feature.filing.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.HorizontalDivider
import ir.divarfiling.mobile.core.design.components.DfBadge
import ir.divarfiling.mobile.core.design.components.DfPrimaryButton
import ir.divarfiling.mobile.core.design.components.DfSheetActions
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold
import ir.divarfiling.mobile.core.design.components.DfTextField
import ir.divarfiling.mobile.core.filing.ListingOccupancyContacts
import ir.divarfiling.mobile.core.filing.ListingOccupancyPerson
import ir.divarfiling.mobile.core.network.ListingLinkedContactDto
import ir.divarfiling.mobile.core.network.ListingMetaDto

@Composable
fun ListingNotesSection(
    meta: ListingMetaDto?,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val note = meta?.note.orEmpty()
    val tag = meta?.tag.orEmpty()
    FilingSectionCard(modifier = modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FilingSectionTitle(
                    title = "یادداشت آگهی",
                    icon = DfIcons.StickyNote,
                    modifier = Modifier.weight(1f),
                )
                FilingSectionActionChip(
                    text = if (note.isBlank() && tag.isBlank()) "افزودن" else "ویرایش",
                    onClick = onEdit,
                )
            }
            if (tag.isNotBlank()) {
                DfBadge(text = tag)
            }
            if (note.isBlank()) {
                Text(
                    text = "یادداشت داخلی این آگهی فقط برای شماست؛ مثلاً نتیجه تماس یا زمان بازدید.",
                    style = AppTypography.bodyDescription,
                    color = DfThemeColors.textMuted(),
                )
            } else {
                Text(
                    text = note,
                    style = AppTypography.bodyDescription,
                    color = DfThemeColors.textPrimary(),
                    maxLines = 6,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ListingNotesSheet(
    note: String,
    tag: String,
    tagOptions: List<String>,
    isSubmitting: Boolean,
    onNoteChange: (String) -> Unit,
    onTagChange: (String) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
) {
    DfSheetScaffold(
        title = "یادداشت آگهی",
        subtitle = "برچسب و یادداشت فقط برای فایلینگ شما ذخیره می‌شود",
        sectionLabel = "فایلینگ",
        icon = DfIcons.StickyNote,
        iconContainerColor = DfThemeColors.warningContainer(),
        iconTint = DfThemeColors.warning(),
        onClose = onDismiss,
        bodyHeightFraction = 0.62f,
        footer = {
            DfSheetActions(
                primaryText = if (isSubmitting) "در حال ذخیره…" else "ذخیره یادداشت",
                onPrimary = onSave,
                primaryEnabled = !isSubmitting,
                isSubmitting = isSubmitting,
                onSecondary = onDismiss,
            )
        },
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = FilingChrome.shape,
            color = FilingChrome.surface(),
            border = FilingChrome.border(),
            shadowElevation = FilingChrome.elevation,
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            ) {
                Text(
                    text = "برچسب",
                    style = AppTypography.cardTitle,
                    fontWeight = FontWeight.Bold,
                    color = DfThemeColors.textPrimary(),
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                ) {
                    (listOf("") + tagOptions).distinct().forEach { option ->
                        val label = option.ifBlank { "بدون برچسب" }
                        val selected = tag == option
                        Surface(
                            onClick = { onTagChange(option) },
                            shape = AppShapes.Chip,
                            color = if (selected) {
                                DfThemeColors.primary().copy(alpha = 0.12f)
                            } else {
                                DfThemeColors.surfaceVariant().copy(alpha = 0.5f)
                            },
                            border = FilingChrome.border(emphasized = selected),
                        ) {
                            Text(
                                text = label,
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 12.dp),
                                style = AppTypography.labelSmall,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) DfThemeColors.primary() else DfThemeColors.textSecondary(),
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = FilingChrome.shape,
            color = FilingChrome.surface(),
            border = FilingChrome.border(),
            shadowElevation = FilingChrome.elevation,
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            ) {
                Text(
                    text = "یادداشت",
                    style = AppTypography.cardTitle,
                    fontWeight = FontWeight.Bold,
                    color = DfThemeColors.textPrimary(),
                )
                DfTextField(
                    value = note,
                    onValueChange = onNoteChange,
                    label = "یادداشت داخلی",
                    placeholder = "نتیجه تماس، زمان بازدید، نکته مالک…",
                    singleLine = false,
                    minLines = 4,
                    enabled = !isSubmitting,
                )
            }
        }
    }
}

@Composable
fun ListingContactsSection(
    contacts: List<ListingLinkedContactDto>,
    ownerName: String,
    ownerPhone: String,
    tenantName: String,
    tenantPhone: String,
    isVacant: Boolean,
    onAdd: () -> Unit,
    onContactClick: (Long) -> Unit,
    onCall: (String) -> Unit,
    onSms: (String) -> Unit,
    onWhatsApp: (String) -> Unit,
    onBale: (String) -> Unit,
    onUnlink: (Long) -> Unit,
    onEditOwner: () -> Unit,
    onEditTenant: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val presentation = remember(contacts, ownerName, ownerPhone, tenantName, tenantPhone, isVacant) {
        ListingOccupancyContacts.build(
            ownerName = ownerName,
            ownerPhone = ownerPhone,
            tenantName = tenantName,
            tenantPhone = tenantPhone,
            isVacant = isVacant,
            contacts = contacts,
        )
    }
    FilingSectionCard(modifier = modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val total = presentation.occupancy.size + presentation.others.size
                FilingSectionTitle(
                    title = "مخاطبین این ملک",
                    subtitle = if (total > 0) {
                        "${DateUtils.toPersianDigits(total.toString())} نفر"
                    } else {
                        null
                    },
                    icon = DfIcons.Users,
                    modifier = Modifier.weight(1f),
                )
                FilingSectionActionChip(text = "ارسال به مخاطب", onClick = onAdd)
            }
            if (presentation.occupancy.isEmpty() && presentation.others.isEmpty()) {
                Text(
                    text = "مالک یا مستاجر ثبت نشده و هنوز مخاطبی به این آگهی پیوند نشده است.",
                    style = AppTypography.bodyDescription,
                    color = DfThemeColors.textMuted(),
                )
            } else {
                presentation.occupancy.forEach { person ->
                    ListingOccupancyRow(
                        person = person,
                        onClick = person.customerId?.let { id -> { onContactClick(id) } },
                        onCall = person.phone.takeIf { it.isNotBlank() }?.let { phone -> { onCall(phone) } },
                        onSms = person.phone.takeIf { it.isNotBlank() }?.let { phone -> { onSms(phone) } },
                        onWhatsApp = person.phone.takeIf { it.isNotBlank() }?.let { phone -> { onWhatsApp(phone) } },
                        onBale = person.phone.takeIf { it.isNotBlank() }?.let { phone -> { onBale(phone) } },
                        onEdit = if (person.role == ListingOccupancyContacts.ROLE_OWNER) onEditOwner else onEditTenant,
                    )
                }
                presentation.others.forEach { contact ->
                    ListingContactRow(
                        contact = contact,
                        onClick = { onContactClick(contact.customerId) },
                        onCall = contact.phone.takeIf { it.isNotBlank() }?.let { { onCall(it) } },
                        onUnlink = { onUnlink(contact.id) },
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ListingOccupancyRow(
    person: ListingOccupancyPerson,
    onClick: (() -> Unit)?,
    onCall: (() -> Unit)?,
    onSms: (() -> Unit)?,
    onWhatsApp: (() -> Unit)?,
    onBale: (() -> Unit)?,
    onEdit: () -> Unit,
) {
    val isOwner = person.role == ListingOccupancyContacts.ROLE_OWNER
    val accent = if (isOwner) DfThemeColors.success() else DfThemeColors.info()
    val badgeColor = if (isOwner) DfThemeColors.successContainer() else DfThemeColors.infoContainer()
    val badgeText = accent
    val content: @Composable () -> Unit = {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 88.dp),
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(accent, AppShapes.Chip),
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(AppSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = person.name,
                        style = AppTypography.cardTitle,
                        fontWeight = FontWeight.Bold,
                        color = DfThemeColors.textPrimary(),
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    DfBadge(text = person.role, color = badgeColor, textColor = badgeText)
                }
                person.phone.takeIf { it.isNotBlank() }?.let { phone ->
                    Text(phone, style = AppTypography.labelLarge, fontWeight = FontWeight.Medium, color = DfThemeColors.textSecondary())
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (onCall != null || onSms != null || onWhatsApp != null || onBale != null) {
                        ListingOwnerContactActions(
                            onCall = onCall ?: {},
                            onSms = onSms ?: {},
                            onWhatsApp = onWhatsApp ?: {},
                            onBale = onBale ?: {},
                        )
                    }
                    FilingSectionActionChip(text = "ویرایش", onClick = onEdit, emphasized = false)
                }
            }
        }
    }
    if (onClick != null) {
        Surface(
            onClick = onClick,
            shape = FilingChrome.shapeSmall,
            color = FilingChrome.surface(),
            border = FilingChrome.border(),
            shadowElevation = FilingChrome.elevation,
            content = { content() },
        )
    } else {
        Surface(
            shape = FilingChrome.shapeSmall,
            color = FilingChrome.surface(),
            border = FilingChrome.border(),
            shadowElevation = FilingChrome.elevation,
            content = { content() },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ListingContactRow(
    contact: ListingLinkedContactDto,
    onClick: () -> Unit,
    onCall: (() -> Unit)?,
    onUnlink: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = FilingChrome.shapeSmall,
        color = FilingChrome.surface(),
        border = FilingChrome.border(),
        shadowElevation = FilingChrome.elevation,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = contact.fullName.ifBlank { "مخاطب بدون نام" },
                    style = AppTypography.cardTitle,
                    fontWeight = FontWeight.Bold,
                    color = DfThemeColors.textPrimary(),
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            contact.phone.takeIf { it.isNotBlank() }?.let {
                Text(it, style = AppTypography.labelLarge, fontWeight = FontWeight.Medium, color = DfThemeColors.textSecondary())
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val roleColor = when (contact.role) {
                    ListingOccupancyContacts.ROLE_OWNER -> DfThemeColors.successContainer()
                    ListingOccupancyContacts.ROLE_TENANT -> DfThemeColors.infoContainer()
                    else -> DfThemeColors.primaryContainer()
                }
                val roleText = when (contact.role) {
                    ListingOccupancyContacts.ROLE_OWNER -> DfThemeColors.success()
                    ListingOccupancyContacts.ROLE_TENANT -> DfThemeColors.info()
                    else -> DfThemeColors.onPrimaryContainer()
                }
                if (contact.role.isNotBlank()) DfBadge(text = contact.role, color = roleColor, textColor = roleText)
                if (contact.dealType.isNotBlank()) DfBadge(text = contact.dealType)
                if (contact.status.isNotBlank()) DfBadge(text = contact.status)
            }
            contact.notes.takeIf { it.isNotBlank() }?.let {
                Text(it, style = AppTypography.labelSmall, color = DfThemeColors.textMuted(), maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                if (onCall != null) {
                    FilingSectionActionChip(text = "تماس", onClick = onCall, emphasized = false)
                }
                Surface(
                    onClick = onUnlink,
                    shape = AppShapes.Chip,
                    color = DfThemeColors.error().copy(alpha = 0.1f),
                    border = BorderStroke(1.dp, DfThemeColors.error().copy(alpha = 0.22f)),
                ) {
                    Text(
                        text = "حذف پیوند",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        style = AppTypography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = DfThemeColors.error(),
                    )
                }
            }
        }
    }
}

@Composable
fun ListingAiSummarySection(
    summary: String,
    isLoading: Boolean,
    isFallback: Boolean,
    onGenerate: () -> Unit,
    onCopy: () -> Unit,
    onOpenAssistant: () -> Unit,
    modifier: Modifier = Modifier,
    title: String = "خلاصه هوشمند",
    modelLabel: String? = null,
    highlights: List<String> = emptyList(),
    negotiationTip: String = "",
    emptyHint: String = "نکات کلیدی این آگهی را برای تماس و پیشنهاد به مشتری خلاصه کنید.",
) {
    FilingSectionCard(modifier = modifier) {
        Column(
            verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    FilingSectionTitle(
                        title = title,
                        subtitle = "خلاصه حرفه‌ای برای تماس، پیشنهاد و مذاکره",
                        icon = DfIcons.Sparkles,
                        modifier = Modifier.weight(1f),
                    )
                    val badgeLabel = modelLabel?.takeIf { it.isNotBlank() }
                        ?: if (isFallback && summary.isNotBlank()) "مدل داخلی" else null
                    badgeLabel?.let {
                        DfBadge(text = it, color = DfThemeColors.surfaceVariant(), textColor = DfThemeColors.textMuted())
                    }
                }
            }

            when {
                isLoading -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = DfThemeColors.primary(),
                                strokeWidth = 2.dp,
                            )
                            Text(
                                text = "در حال تولید خلاصه…",
                                style = AppTypography.labelLarge,
                                fontWeight = FontWeight.Medium,
                                color = DfThemeColors.textSecondary(),
                            )
                        }
                        Text(
                            text = "چند لحظه — نتیجه بر اساس مشخصات واقعی فایل تهیه می‌شود",
                            style = AppTypography.labelSmall,
                            color = DfThemeColors.textMuted(),
                        )
                    }
                }
                summary.isBlank() -> {
                    Text(
                        text = emptyHint,
                        style = AppTypography.bodyDescription,
                        color = DfThemeColors.textSecondary(),
                    )
                    DfPrimaryButton(
                        text = "تولید خلاصه هوشمند",
                        onClick = onGenerate,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                else -> {
                    AiSummaryStructuredBody(
                        summary = summary,
                        highlights = highlights,
                        negotiationTip = negotiationTip,
                        isFallback = isFallback,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                    ) {
                        FilingSectionActionChip(text = "کپی", onClick = onCopy, emphasized = false)
                        FilingSectionActionChip(text = "تولید مجدد", onClick = onGenerate)
                        FilingSectionActionChip(text = "دستیار", onClick = onOpenAssistant)
                    }
                }
            }
        }
    }
}

@Composable
private fun AiSummaryStructuredBody(
    summary: String,
    highlights: List<String>,
    negotiationTip: String,
    isFallback: Boolean,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
    ) {
        summary.lines().filter { it.isNotBlank() }.forEachIndexed { index, line ->
            if (index > 0) Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = line.trim(),
                style = if (index == 0) AppTypography.labelLarge else AppTypography.bodyDescription,
                fontWeight = if (index == 0) FontWeight.SemiBold else FontWeight.Normal,
                color = if (index == 0) DfThemeColors.textPrimary() else DfThemeColors.textSecondary(),
            )
        }

        if (highlights.isNotEmpty()) {
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 4.dp),
                color = DfThemeColors.outlineSubtle(),
            )
            Text(
                "نکات کلیدی",
                style = AppTypography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = DfThemeColors.textMuted(),
            )
            highlights.forEach { item ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text("•", style = AppTypography.bodyDescription, color = DfThemeColors.primary())
                    Text(
                        item,
                        style = AppTypography.bodyDescription,
                        color = DfThemeColors.textSecondary(),
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        negotiationTip.takeIf { it.isNotBlank() }?.let { tip ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = AppShapes.CardSmall,
                color = if (isFallback) DfThemeColors.warningContainer().copy(alpha = 0.65f) else DfThemeColors.primaryContainer().copy(alpha = 0.55f),
                border = BorderStroke(0.5.dp, if (isFallback) DfThemeColors.warning().copy(alpha = 0.25f) else DfThemeColors.primary().copy(alpha = 0.18f)),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        "نکته مذاکره",
                        style = AppTypography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isFallback) DfThemeColors.warning() else DfThemeColors.primary(),
                    )
                    Text(
                        tip,
                        style = AppTypography.bodyDescription,
                        color = DfThemeColors.textSecondary(),
                    )
                }
            }
        }
    }
}
