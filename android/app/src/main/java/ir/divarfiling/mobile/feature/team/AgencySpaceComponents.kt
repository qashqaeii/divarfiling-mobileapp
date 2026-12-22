package ir.divarfiling.mobile.feature.team

import ir.divarfiling.mobile.core.design.components.DfStableOutlinedTextField



import androidx.compose.foundation.layout.Arrangement

import androidx.compose.foundation.layout.Column

import androidx.compose.foundation.layout.Row

import androidx.compose.foundation.layout.fillMaxWidth

import androidx.compose.foundation.layout.padding

import androidx.compose.foundation.lazy.LazyColumn

import androidx.compose.foundation.lazy.items

import androidx.compose.material3.Checkbox


import androidx.compose.material3.Text

import androidx.compose.runtime.Composable

import androidx.compose.runtime.getValue

import androidx.compose.runtime.mutableStateOf

import androidx.compose.runtime.remember

import androidx.compose.runtime.setValue

import androidx.compose.ui.Alignment

import androidx.compose.ui.Modifier

import androidx.compose.ui.text.font.FontWeight

import androidx.compose.ui.text.style.TextOverflow

import androidx.compose.ui.unit.dp

import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.DateUtils

import ir.divarfiling.mobile.core.design.AppTypography

import ir.divarfiling.mobile.core.design.DfIcons

import ir.divarfiling.mobile.core.design.DfThemeColors

import ir.divarfiling.mobile.core.design.components.DfBadge

import ir.divarfiling.mobile.core.design.components.DfPrimaryButton

import ir.divarfiling.mobile.core.design.components.DfSearchField

import ir.divarfiling.mobile.core.design.components.DfSecondaryButton

import ir.divarfiling.mobile.core.design.components.DfSheetActions

import ir.divarfiling.mobile.core.design.components.DfSheetScaffold

import ir.divarfiling.mobile.core.design.components.DfSheetSection

import ir.divarfiling.mobile.core.design.components.DfSoftChip
import ir.divarfiling.mobile.core.network.AgencySpaceItemDto

import ir.divarfiling.mobile.core.network.AgencySpaceProvenanceDto

import ir.divarfiling.mobile.core.network.AgencySpaceSourceContextDto

import ir.divarfiling.mobile.core.network.AgencySpaceTeamMemberDto



@Composable

fun AgencySpaceVisibilityBadge(

    visibility: String,

    label: String,

    modifier: Modifier = Modifier,

) {

    val isConfidential = visibility == "selected_members" ||

        label.contains("محرمان") ||

        label.contains("منتخب")

    androidx.compose.foundation.layout.Box(modifier = modifier) {
        DfBadge(
            text = if (isConfidential) "🔒 ${label.ifBlank { "محرمانه" }}" else "🌐 ${label.ifBlank { "عمومی" }}",
            color = if (isConfidential) DfThemeColors.warningContainer() else DfThemeColors.infoContainer(),
            textColor = if (isConfidential) DfThemeColors.warning() else DfThemeColors.info(),
        )
    }

}



@Composable

fun AgencySpacePublisherRow(

    name: String,

    roleLabel: String = "",

    modifier: Modifier = Modifier,

) {

    Row(

        modifier = modifier.fillMaxWidth(),

        horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),

        verticalAlignment = Alignment.CenterVertically,

    ) {

        DfBadge(

            text = name.take(1).ifBlank { "?" },

            color = DfThemeColors.primaryContainer(),

            textColor = DfThemeColors.primary(),

        )

        Column(modifier = Modifier.weight(1f)) {

            Text(name, style = AppTypography.labelLarge, fontWeight = FontWeight.Medium)

            Text(

                roleLabel.ifBlank { "منتشرکننده" },

                style = AppTypography.labelSmall,

                color = DfThemeColors.textMuted(),

            )

        }

    }

}



@Composable

fun AgencySpaceProvenanceBadge(

    provenance: AgencySpaceProvenanceDto?,

    onOpenSpaceItem: ((Long) -> Unit)? = null,

    modifier: Modifier = Modifier,

) {

    val itemId = provenance?.spaceItemId ?: return

    if (provenance.publisherName.isBlank()) return

    androidx.compose.material3.Surface(

        modifier = modifier.fillMaxWidth(),

        shape = ir.divarfiling.mobile.core.design.AppShapes.CardSmall,

        color = DfThemeColors.primaryContainer().copy(alpha = 0.35f),

    ) {

        Row(

            modifier = Modifier

                .fillMaxWidth()

                .padding(horizontal = AppSpacing.sm, vertical = AppSpacing.xs),

            horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),

            verticalAlignment = Alignment.CenterVertically,

        ) {

            DfBadge(

                text = provenance.label.ifBlank { "فضای آژانس" },

                color = DfThemeColors.primaryContainer(),

                textColor = DfThemeColors.primary(),

            )

            Text(

                text = "از ${provenance.publisherName}",

                style = AppTypography.labelSmall,

                color = DfThemeColors.textSecondary(),

                modifier = Modifier.weight(1f),

                maxLines = 1,

                overflow = TextOverflow.Ellipsis,

            )

            if (onOpenSpaceItem != null) {

                ir.divarfiling.mobile.core.design.components.DfMaterialTextButton(

                    onClick = { onOpenSpaceItem(itemId) },

                    contentPadding = androidx.compose.foundation.layout.PaddingValues(

                        horizontal = AppSpacing.xs,

                        vertical = 0.dp,

                    ),

                ) {

                    Text(

                        "مشاهده",

                        style = AppTypography.labelLarge,

                        fontWeight = FontWeight.SemiBold,

                        color = DfThemeColors.primary(),

                    )

                }

            }

        }

    }

}



@Composable

fun AgencySpacePublishSheet(

    context: AgencySpaceSourceContextDto,

    isSubmitting: Boolean,

    onDismiss: () -> Unit,

    onPublish: (visibility: String, contactShareLevel: String, memberIds: List<Long>, note: String) -> Unit,

    onManageExisting: (Long) -> Unit,

    onUnpublish: (Long) -> Unit,

) {

    var visibility by remember(context) {

        mutableStateOf(context.activeItem?.visibility ?: "agency_public")

    }

    var shareLevel by remember { mutableStateOf("summary") }

    var note by remember { mutableStateOf("") }

    var selectedMembers by remember { mutableStateOf(setOf<Long>()) }

    var memberQuery by remember { mutableStateOf("") }

    val activeId = context.activeItemId
    val showDuplicates = activeId == null && context.sourceKind == "property" && visibility == "agency_public" && context.duplicateCandidates.isNotEmpty()
    val exactDuplicate = showDuplicates && context.duplicateCandidates.any { it.exact }

    val filteredMembers = remember(context.teamMembers, memberQuery) {

        val q = memberQuery.trim()

        if (q.isBlank()) context.teamMembers

        else context.teamMembers.filter {

            it.name.contains(q, ignoreCase = true) ||

                it.role.contains(q, ignoreCase = true)

        }

    }



    DfSheetScaffold(

        title = if (activeId != null) "مدیریت انتشار" else "انتشار در فضای آژانس",

        subtitle = "هم‌تیمی‌ها می‌توانند این مورد را در فضای آژانس ببینند",

        sectionLabel = "تیم",

        icon = DfIcons.Layers,

        iconContainerColor = DfThemeColors.primaryContainer(),

        iconTint = DfThemeColors.textSecondary(),

        onClose = onDismiss,

        footer = {

            if (activeId == null) {

                DfSheetActions(

                    primaryText = when {
                        isSubmitting -> "در حال انتشار…"
                        exactDuplicate -> "آگهی قبلاً منتشر شده است"
                        else -> "انتشار در فضای آژانس"
                    },

                    onPrimary = {

                        onPublish(visibility, shareLevel, selectedMembers.toList(), note.trim())

                    },

                    primaryEnabled = !isSubmitting && !exactDuplicate &&

                        (visibility != "selected_members" || selectedMembers.isNotEmpty()),

                    isSubmitting = isSubmitting,

                    secondaryText = "انصراف",

                    onSecondary = onDismiss,

                )

            }

        },

    ) {

        DfSheetSection(title = "محدوده دید") {

            Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {

                DfSoftChip(

                    text = "عمومی برای آژانس",

                    selected = visibility == "agency_public",

                    onClick = { if (!isSubmitting) visibility = "agency_public" },

                )

                DfSoftChip(

                    text = "فقط افراد منتخب",

                    selected = visibility == "selected_members",

                    onClick = { if (!isSubmitting) visibility = "selected_members" },

                )

            }

            Text(

                "اعضای خارج از محدوده، این مورد را نمی‌بینند.",

                style = AppTypography.labelSmall,

                color = DfThemeColors.textMuted(),

                modifier = Modifier.padding(top = AppSpacing.xs),

            )

        }

        if (showDuplicates) {
            DfSheetSection(title = "بررسی فایل‌های مشابه") {
                Text(
                    if (exactDuplicate) "این آگهی قبلاً در فضای عمومی آژانس منتشر شده است. فایل موجود را بررسی کنید."
                    else "فایل‌های زیر ممکن است مربوط به همین ملک باشند. پیش از انتشار آن‌ها را بررسی کنید.",
                    style = AppTypography.labelLarge,
                    color = DfThemeColors.warning(),
                )
                context.duplicateCandidates.forEach { candidate ->
                    androidx.compose.material3.Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = ir.divarfiling.mobile.core.design.AppShapes.CardSmall,
                        color = DfThemeColors.surface(),
                        border = androidx.compose.foundation.BorderStroke(1.dp, if (candidate.exact) DfThemeColors.warning() else DfThemeColors.outlineSubtle()),
                    ) {
                        Column(Modifier.fillMaxWidth().padding(AppSpacing.sm),
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                                Text(candidate.title.ifBlank { "فایل ملک" }, modifier = Modifier.weight(1f),
                                    style = AppTypography.cardTitle, fontWeight = FontWeight.SemiBold)
                                DfBadge(
                                    text = if (candidate.exact) "آگهی یکسان" else DateUtils.toPersianDigits(candidate.score.toString()) + "٪ شباهت",
                                    color = DfThemeColors.warningContainer(),
                                    textColor = DfThemeColors.warning(),
                                )
                            }
                            Text(candidate.publisher, style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                            if (candidate.reasons.isNotEmpty()) Text(candidate.reasons.joinToString(" · "),
                                style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                            DfSecondaryButton(text = "مشاهده فایل موجود", enabled = !isSubmitting,
                                modifier = Modifier.fillMaxWidth(), onClick = { onManageExisting(candidate.itemId) })
                        }
                    }
                }
            }
        }

        if (context.sourceKind == "customer") {

            DfSheetSection(title = "اطلاعات قابل اشتراک") {

                Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {

                    DfSoftChip(

                        text = "فقط اطلاعات کاری",

                        selected = shareLevel == "summary",

                        onClick = { if (!isSubmitting) shareLevel = "summary" },

                    )

                    DfSoftChip(

                        text = "همراه اطلاعات تماس",

                        selected = shareLevel == "full",

                        onClick = { if (!isSubmitting) shareLevel = "full" },

                    )

                }

                Text(

                    if (shareLevel == "full") {
                        "با این انتخاب، اطلاعات تماس برای اعضای دارای دسترسی به این انتشار قابل مشاهده می‌شود."
                    } else {
                        "در حالت فقط اطلاعات کاری، شماره و راه‌های تماس به اشتراک گذاشته نمی‌شود."
                    },

                    style = AppTypography.labelSmall,

                    color = DfThemeColors.textMuted(),

                    modifier = Modifier.padding(top = AppSpacing.xs),

                )

            }

        }

        if (visibility == "selected_members" && context.teamMembers.isNotEmpty()) {

            DfSheetSection(title = "انتخاب اعضا") {

                if (context.teamMembers.size > 6) {

                    DfSearchField(

                        value = memberQuery,

                        onValueChange = { memberQuery = it },

                        placeholder = "جستجو در اعضای تیم…",

                        modifier = Modifier.padding(bottom = AppSpacing.sm),

                    )

                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    filteredMembers.forEach { member ->
                        AgencySpaceMemberRow(
                            member = member,
                            selected = member.id in selectedMembers,
                            enabled = !isSubmitting,
                            onToggle = {
                                selectedMembers = if (member.id in selectedMembers) {
                                    selectedMembers - member.id
                                } else {
                                    selectedMembers + member.id
                                }
                            },
                        )
                    }
                }

                Text(

                    "${DateUtils.toPersianDigits(selectedMembers.size.toString())} عضو انتخاب شده‌اند",

                    style = AppTypography.labelSmall,

                    color = DfThemeColors.textSecondary(),

                    modifier = Modifier.padding(top = AppSpacing.sm),

                )

            }

        }

        DfSheetSection(title = "یادداشت (اختیاری)") {

            DfStableOutlinedTextField(

                value = note,

                onValueChange = { if (!isSubmitting) note = it },

                modifier = Modifier.fillMaxWidth(),

                placeholder = { Text("برای هم‌تیمی‌ها") },

                minLines = 2,

            )

        }

        if (activeId != null) {

            Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {

                DfPrimaryButton(

                    text = if (isSubmitting) "در حال ذخیره…" else "ذخیره تغییرات",

                    onClick = {

                        onPublish(visibility, shareLevel, selectedMembers.toList(), note.trim())

                    },

                    enabled = !isSubmitting &&

                        (visibility != "selected_members" || selectedMembers.isNotEmpty()),

                    modifier = Modifier.fillMaxWidth(),

                )

                DfSecondaryButton(

                    text = "مشاهده در فضای آژانس",

                    onClick = { onManageExisting(activeId) },

                    modifier = Modifier.fillMaxWidth(),

                )

                DfSecondaryButton(

                    text = "لغو انتشار",

                    onClick = { onUnpublish(activeId) },

                    modifier = Modifier.fillMaxWidth(),

                )

            }

        }

    }

}



@Composable
fun AgencySpaceEditAccessSheet(
    item: AgencySpaceItemDto,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSave: (visibility: String, contactShareLevel: String, memberIds: List<Long>, note: String) -> Unit,
) {
    val isCustomer = item.sourceKind == "customer" || item.customer != null
    var visibility by remember(item.id) { mutableStateOf(item.visibility.ifBlank { "agency_public" }) }
    var shareLevel by remember(item.id) {
        mutableStateOf(item.contactShareLevel.ifBlank { "summary" })
    }
    var note by remember(item.id) { mutableStateOf(item.note) }
    var selectedMembers by remember(item.id) {
        mutableStateOf(item.audienceMemberIds.toSet())
    }
    var memberQuery by remember { mutableStateOf("") }
    val teamMembers = item.editTeamMembers
    val filteredMembers = remember(teamMembers, memberQuery) {
        val q = memberQuery.trim()
        if (q.isBlank()) teamMembers
        else teamMembers.filter {
            it.name.contains(q, ignoreCase = true) || it.role.contains(q, ignoreCase = true)
        }
    }

    DfSheetScaffold(
        title = "ویرایش دسترسی انتشار",
        subtitle = "تنظیم دقیق اعضای مجاز و اطلاعات مشترک",
        sectionLabel = "آژانس",
        icon = DfIcons.Lock,
        iconContainerColor = DfThemeColors.primaryContainer(),
        iconTint = DfThemeColors.textSecondary(),
        bodyHeightFraction = 0.84f,
        onClose = onDismiss,
        footer = {
            DfSheetActions(
                primaryText = if (isSubmitting) "در حال ذخیره…" else "ذخیره تغییرات",
                onPrimary = {
                    onSave(visibility, shareLevel, selectedMembers.toList(), note.trim())
                },
                primaryEnabled = !isSubmitting &&
                    (visibility != "selected_members" || selectedMembers.isNotEmpty()),
                isSubmitting = isSubmitting,
                secondaryText = "انصراف",
                onSecondary = onDismiss,
            )
        },
    ) {
        DfSheetSection(title = "محدوده دید") {
            Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                DfSoftChip(
                    text = "عمومی برای آژانس",
                    selected = visibility == "agency_public",
                    onClick = { visibility = "agency_public" },
                )
                DfSoftChip(
                    text = "فقط افراد منتخب",
                    selected = visibility == "selected_members",
                    onClick = { visibility = "selected_members" },
                )
            }
            Text(
                "اعضای خارج از محدوده، این مورد را نمی‌بینند.",
                style = AppTypography.labelSmall,
                color = DfThemeColors.textMuted(),
                modifier = Modifier.padding(top = AppSpacing.xs),
            )
        }
        if (isCustomer) {
            DfSheetSection(title = "اطلاعات قابل اشتراک") {
                Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                    DfSoftChip(
                        text = "فقط اطلاعات کاری",
                        selected = shareLevel == "summary",
                        onClick = { shareLevel = "summary" },
                    )
                    DfSoftChip(
                        text = "همراه اطلاعات تماس",
                        selected = shareLevel == "full",
                        onClick = { shareLevel = "full" },
                    )
                }
                Text(
                    "شماره و راه‌های تماس فقط در حالت دوم در فضای آژانس دیده می‌شود.",
                    style = AppTypography.labelSmall,
                    color = DfThemeColors.textMuted(),
                    modifier = Modifier.padding(top = AppSpacing.xs),
                )
            }
        }
        if (visibility == "selected_members" && teamMembers.isNotEmpty()) {
            DfSheetSection(title = "انتخاب اعضا") {
                if (teamMembers.size > 6) {
                    DfSearchField(
                        value = memberQuery,
                        onValueChange = { memberQuery = it },
                        placeholder = "جستجو در اعضای تیم…",
                        modifier = Modifier.padding(bottom = AppSpacing.sm),
                    )
                }
                Column(
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    filteredMembers.forEach { member ->
                        AgencySpaceMemberRow(
                            member = member,
                            selected = member.id in selectedMembers,
                            enabled = !isSubmitting,
                            onToggle = {
                                selectedMembers = if (member.id in selectedMembers) {
                                    selectedMembers - member.id
                                } else {
                                    selectedMembers + member.id
                                }
                            },
                        )
                    }
                }
                Text(
                    "${selectedMembers.size} نفر انتخاب شده‌اند",
                    style = AppTypography.labelSmall,
                    color = DfThemeColors.textSecondary(),
                    modifier = Modifier.padding(top = AppSpacing.sm),
                )
            }
        }
        DfSheetSection(title = "یادداشت (اختیاری)") {
            DfStableOutlinedTextField(
                value = note,
                onValueChange = { note = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("برای هم‌تیمی‌ها") },
                minLines = 2,
            )
        }
    }
}



@Composable

private fun AgencySpaceMemberRow(

    member: AgencySpaceTeamMemberDto,

    selected: Boolean,

    enabled: Boolean,

    onToggle: () -> Unit,

) {

    Row(

        modifier = Modifier

            .fillMaxWidth()

            .padding(vertical = AppSpacing.xxs),

        verticalAlignment = Alignment.CenterVertically,

        horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),

    ) {

        DfBadge(

            text = member.name.take(1).ifBlank { "?" },

            color = DfThemeColors.primaryContainer(),

            textColor = DfThemeColors.primary(),

        )

        Column(modifier = Modifier.weight(1f)) {

            Text(member.name, style = AppTypography.labelLarge)

            if (member.role.isNotBlank()) {

                Text(member.role, style = AppTypography.labelSmall, color = DfThemeColors.textMuted())

            }

        }

        Checkbox(
            checked = selected,
            onCheckedChange = { if (enabled) onToggle() },
            enabled = enabled,
        )

    }

}


