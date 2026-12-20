package ir.divarfiling.mobile.feature.crm.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.ui.Alignment
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.feature.crm.CrmContactChannels
import ir.divarfiling.mobile.feature.crm.ContactLinkedListingShare
import ir.divarfiling.mobile.feature.filing.components.FilingChrome
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfColors
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.FormatUtils
import ir.divarfiling.mobile.core.design.components.DossierGroupPanel
import ir.divarfiling.mobile.core.network.ContactDto
import ir.divarfiling.mobile.feature.crm.CrmTypeProfiles
import ir.divarfiling.mobile.feature.crm.MoneyMode

@Composable
fun ContactProfileDossier(
    contact: ContactDto,
    modifier: Modifier = Modifier,
    onCommunicationClick: (String, String) -> Unit = { _, _ -> },
) {
    val profile = CrmTypeProfiles.profileFor(contact.customerType)
    val sections = buildContactDossierSections(contact, profile.moneyMode)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.cardGap),
    ) {
        ContactCommunicationPanel(contact, onCommunicationClick)
        sections.forEach { section ->
            if (section.title == "راه‌های ارتباطی") {
                return@forEach
            }
            DossierGroupPanel(
                title = section.title,
                rows = section.rows,
                icon = section.icon,
                accent = DfThemeColors.textSecondary(),
                initiallyExpanded = false,
                modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
            )
        }
    }
}

@Composable
private fun ContactCommunicationPanel(
    contact: ContactDto,
    onClick: (String, String) -> Unit,
) {
    val rows = buildList {
        contact.phone?.takeIf { it.isNotBlank() }?.let { add(Triple("تلفن اصلی", it, "phone")) }
        contact.phoneAlt?.takeIf { it.isNotBlank() }?.let { add(Triple("تلفن دوم", it, "phone")) }
        contact.email?.takeIf { it.isNotBlank() }?.let { add(Triple("ایمیل", it, "email")) }
        CrmContactChannels.socialNetworks.forEach { network ->
            val saved = contact.socialLinks[network.key]?.takeIf { it.isNotBlank() }
            if (saved != null || network.key in contact.activeChannels) {
                val value = saved ?: contact.phone.takeIf { CrmContactChannels.usesPhoneForSocialHandle(network.key) }.orEmpty()
                add(Triple(network.label, value, network.key))
            }
        }
        if ("whatsapp" in contact.activeChannels && !contact.phone.isNullOrBlank()) {
            add(Triple("واتساپ", contact.phone.orEmpty(), "whatsapp"))
        }
        if ("sms" in contact.activeChannels && !contact.phone.isNullOrBlank()) {
            add(Triple("پیامک", contact.phone.orEmpty(), "sms"))
        }
    }
    if (rows.isEmpty()) return
    var expanded by remember(contact.id) { mutableStateOf(false) }
    Surface(
        modifier = Modifier.fillMaxWidth().padding(horizontal = AppSpacing.screenHorizontal),
        shape = FilingChrome.shapeSmall,
        color = FilingChrome.surface(),
        border = FilingChrome.border(),
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(0.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable { expanded = !expanded },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(DfIcons.Phone, null, tint = DfThemeColors.textSecondary(), modifier = Modifier.size(16.dp))
                Text("راه‌های ارتباطی", style = AppTypography.cardTitle, modifier = Modifier.weight(1f),
                    color = DfThemeColors.textPrimary())
                Text("${DateUtils.toPersianDigits(rows.distinctBy { it.third to it.second }.size.toString())} مورد", style = AppTypography.labelSmall,
                    color = DfThemeColors.textSecondary())
                Icon(if (expanded) DfIcons.ChevronUp else DfIcons.ChevronDown,
                    contentDescription = if (expanded) "بستن راه‌های ارتباطی" else "باز کردن راه‌های ارتباطی",
                    tint = DfThemeColors.textSecondary(), modifier = Modifier.size(18.dp))
            }
            if (expanded) rows.distinctBy { it.third to it.second }.forEach { (label, value, channel) ->
                val definition = CrmContactChannels.channelDef(channel)
                Row(
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        .clickable { onClick(channel, value) }.padding(horizontal = 4.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(definition?.icon ?: DfIcons.Send, contentDescription = null,
                        modifier = Modifier.size(20.dp), tint = DfThemeColors.textSecondary())
                    Text(label, style = AppTypography.labelSmall, color = DfThemeColors.textPrimary(),
                        modifier = Modifier.weight(1f))
                    val validSocial = channel !in CrmContactChannels.socialNetworks.map { it.key } ||
                        ContactLinkedListingShare.resolveTarget(channel, value) != null
                    if (!validSocial || channel == "phone" || channel == "email" || value != contact.phone) {
                        Text(if (validSocial) value.ifBlank { "آیدی ثبت نشده" } else "آیدی معتبر لازم است", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary(),
                            modifier = Modifier.weight(1.4f), maxLines = 1)
                    }
                    Icon(DfIcons.ChevronLeft, contentDescription = null,
                        modifier = Modifier.size(16.dp).rotate(if (LocalLayoutDirection.current == LayoutDirection.Rtl) 0f else 180f),
                        tint = DfThemeColors.textMuted())
                }
            }
        }
    }
}

private data class ContactDossierSection(
    val title: String,
    val rows: List<Pair<String, String>>,
    val icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    val accent: androidx.compose.ui.graphics.Color = DfColors.Purple,
)

private fun buildContactDossierSections(
    contact: ContactDto,
    moneyMode: MoneyMode,
): List<ContactDossierSection> {
    val sections = mutableListOf<ContactDossierSection>()

    val identityRows = buildList {
        contact.customerType?.takeIf { it.isNotBlank() }?.let { add("نوع مخاطب" to it) }
        contact.status?.takeIf { it.isNotBlank() }?.let { add("وضعیت" to it) }
        contact.priority?.takeIf { it.isNotBlank() }?.let { add("اولویت" to it) }
        contact.source?.takeIf { it.isNotBlank() }?.let { add("منبع جذب" to it) }
        contact.tags?.takeIf { it.isNotBlank() }?.let { add("برچسب‌ها" to it) }
        contact.city?.takeIf { it.isNotBlank() }?.let { add("شهر" to it) }
        contact.district?.takeIf { it.isNotBlank() }?.let { add("منطقه" to it) }
        contact.job?.takeIf { it.isNotBlank() }?.let { add("شغل" to it) }
        contact.companyName?.takeIf { it.isNotBlank() }?.let { add("نام شرکت" to it) }
        contact.nationalId?.takeIf { it.isNotBlank() }?.let { add("کد ملی" to it) }
        contact.leaseDeadline?.takeIf { it.isNotBlank() }?.let { raw ->
            DateUtils.formatJalaliDate(raw)?.let { add("مهلت اجاره" to it) }
        }
    }
    if (identityRows.isNotEmpty()) {
        sections.add(
            ContactDossierSection(
                title = "اطلاعات پایه",
                rows = identityRows,
                icon = DfIcons.User,
                accent = DfColors.Blue,
            ),
        )
    }

    val communicationRows = buildList {
        contact.phone?.takeIf { it.isNotBlank() }?.let { add("تلفن اصلی" to it) }
        contact.phoneAlt?.takeIf { it.isNotBlank() }?.let { add("تلفن دوم" to it) }
        contact.email?.takeIf { it.isNotBlank() }?.let { add("ایمیل" to it) }
    }
    if (communicationRows.isNotEmpty()) {
        sections.add(
            ContactDossierSection(
                title = "راه‌های ارتباطی",
                rows = communicationRows,
                icon = DfIcons.Phone,
                accent = DfColors.Green,
            ),
        )
    }

    val moneyRows = buildList {
        if (contact.isBuilder || contact.customerType == "سازنده") {
            formatMoneyRange(contact.budgetMin, contact.budgetMax)?.let { add("بودجه فروش آپارتمان" to it) }
            formatMoneyRange(contact.builderBuyBudgetMin, contact.builderBuyBudgetMax)?.let {
                add("بودجه خرید پروژه" to it)
            }
        } else if (CrmTypeProfiles.showsBudget(moneyMode)) {
            formatMoneyRange(contact.budgetMin, contact.budgetMax)?.let {
                add(profileBudgetLabel(contact.customerType) to it)
            }
        }
        if (CrmTypeProfiles.showsRent(moneyMode)) {
            formatMoneyRange(contact.depositMin, contact.depositMax)?.let { add("رهن" to it) }
            formatMoneyRange(contact.rentMin, contact.rentMax)?.let { add("اجاره" to it) }
        }
    }
    if (moneyRows.isNotEmpty()) {
        sections.add(
            ContactDossierSection(
                title = "محدوده مالی",
                rows = moneyRows,
                icon = DfIcons.Coins,
                accent = DfColors.Green,
            ),
        )
    }

    val preferenceRows = buildList {
        val types = contact.propertyTypes.filter { it.isNotBlank() }
        when {
            types.isNotEmpty() -> add("نوع ملک" to types.joinToString("، "))
            !contact.propertyType.isNullOrBlank() -> add("نوع ملک" to contact.propertyType)
        }
        formatAreaRange(contact.minArea, contact.maxArea)?.let { add("متراژ" to it) }
        val roomsRange = formatIntRange(contact.roomsMin, contact.roomsMax, suffix = " اتاق")
        when {
            roomsRange != null -> add("اتاق" to roomsRange)
            !contact.rooms.isNullOrBlank() -> add("اتاق" to contact.rooms)
        }
        formatIntRange(contact.yearMin, contact.yearMax)?.let { add("سال ساخت" to it) }
        formatIntRange(contact.floorMin, contact.floorMax, suffix = " طبقه")?.let { add("طبقه" to it) }
        contact.areas?.takeIf { it.isNotBlank() }?.let { add("محله‌ها" to it) }
        contact.streets?.takeIf { it.isNotBlank() }?.let { add("خیابان‌ها" to it) }
        val amenityWants = buildList {
            if (contact.wantParking) add("پارکینگ")
            if (contact.wantStorage) add("انباری")
            if (contact.wantElevator) add("آسانسور")
        }
        if (amenityWants.isNotEmpty()) add("امکانات ضروری" to amenityWants.joinToString("، "))
    }
    if (preferenceRows.isNotEmpty()) {
        sections.add(
            ContactDossierSection(
                title = "ترجیحات ملک",
                rows = preferenceRows,
                icon = DfIcons.Building,
                accent = DfColors.Purple,
            ),
        )
    }

    if (contact.isBuilder || contact.customerType == "سازنده") {
        val builderRows = buildList {
            contact.builderBuyPropertyTypes?.takeIf { it.isNotBlank() }?.let { add("نوع پروژه خرید" to it) }
            formatAreaRange(contact.builderBuyMinArea, contact.builderBuyMaxArea)?.let { add("متراژ خرید" to it) }
            contact.builderBuyAreas?.takeIf { it.isNotBlank() }?.let { add("مناطق خرید" to it) }
        }
        if (builderRows.isNotEmpty()) {
            sections.add(
                ContactDossierSection(
                    title = "پروفایل سازنده",
                    rows = builderRows,
                    icon = DfIcons.Building,
                    accent = DfColors.Amber,
                ),
            )
        }
    }

    val followUpRows = buildList {
        contact.nextFollowUpAt?.let { ts ->
            DateUtils.formatJalaliDateTime(ts)?.let { add("پیگیری بعدی" to it) }
        }
        if (contact.matchEligible) add("تطبیق هوشمند" to "فعال")
        contact.matchingTolerancePercent?.takeIf { it > 0 }?.let {
            add("تحمل تطبیق" to "${DateUtils.toPersianDigits(it.toString())}٪")
        }
        contact.createdAt?.let { ts ->
            DateUtils.formatJalaliDateTime(ts)?.let { add("تاریخ ثبت" to it) }
        }
        contact.updatedAt?.let { ts ->
            DateUtils.formatJalaliDateTime(ts)?.let { add("آخرین بروزرسانی" to it) }
        }
    }
    if (followUpRows.isNotEmpty()) {
        sections.add(
            ContactDossierSection(
                title = "پیگیری و سوابق",
                rows = followUpRows,
                icon = DfIcons.Clock,
                accent = DfColors.Blue,
            ),
        )
    }

    return sections
}

private fun profileBudgetLabel(customerType: String?): String {
    return when (customerType) {
        "خریدار", "متقاضی خرید", "سرمایه‌گذار" -> "بودجه خرید"
        "فروشنده", "فروشنده ملک", "مالک", "موجر" -> "قیمت فروش"
        else -> "بودجه"
    }
}

private fun formatMoneyRange(min: Long?, max: Long?): String? {
    val lo = min?.takeIf { it > 0 }
    val hi = max?.takeIf { it > 0 }
    return when {
        lo != null && hi != null -> "${FormatUtils.formatPriceShort(lo)} — ${FormatUtils.formatPriceShort(hi)}"
        lo != null -> "از ${FormatUtils.formatPriceShort(lo)}"
        hi != null -> "تا ${FormatUtils.formatPriceShort(hi)}"
        else -> null
    }
}

private fun formatAreaRange(min: Int?, max: Int?): String? =
    formatIntRange(min, max, suffix = " متر")

private fun formatIntRange(min: Int?, max: Int?, suffix: String = ""): String? {
    val lo = min?.takeIf { it > 0 }
    val hi = max?.takeIf { it > 0 }
    return when {
        lo != null && hi != null -> "${lo}$suffix — ${hi}$suffix"
        lo != null -> "از ${lo}$suffix"
        hi != null -> "تا ${hi}$suffix"
        else -> null
    }
}
