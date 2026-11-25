package ir.divarfiling.mobile.feature.marketplace

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.text.KeyboardOptions
import ir.divarfiling.mobile.core.design.*
import ir.divarfiling.mobile.core.design.components.*
import ir.divarfiling.mobile.core.network.StorefrontPatch
import ir.divarfiling.mobile.core.network.StorefrontProfile

private fun splitEntries(value: String): List<String> = value.split(',', '،', '\n', '|').map { it.trim() }.filter { it.isNotBlank() }.distinct().take(30)
private fun asciiDigits(value: String) = value.map { c ->
    when (c) { in '۰'..'۹' -> '0' + (c - '۰'); in '٠'..'٩' -> '0' + (c - '٠'); else -> c }
}.joinToString("")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StorefrontEditorSheet(profile: StorefrontProfile, busy: Boolean, error: String?, onSave: (StorefrontPatch) -> Unit, onDismiss: () -> Unit) {
    val agency = profile.kind == "agency"
    var headline by rememberSaveable(profile.kind) { mutableStateOf(profile.headline) }
    var bio by rememberSaveable(profile.kind) { mutableStateOf(profile.bio) }
    var slug by rememberSaveable(profile.kind) { mutableStateOf(profile.slug) }
    var public by rememberSaveable(profile.kind) { mutableStateOf(profile.isPublic) }
    var consent by rememberSaveable(profile.kind) { mutableStateOf(false) }
    var specialties by rememberSaveable(profile.kind) { mutableStateOf(profile.specialties.joinToString("، ")) }
    var cities by rememberSaveable(profile.kind) { mutableStateOf(profile.cities.joinToString("، ")) }
    var districts by rememberSaveable(profile.kind) { mutableStateOf(profile.districts.joinToString("، ")) }
    var modes by rememberSaveable(profile.kind) { mutableStateOf(profile.dealModes.joinToString("|")) }
    var years by rememberSaveable(profile.kind) { mutableStateOf(profile.years.toString()) }
    var phone by rememberSaveable(profile.kind) { mutableStateOf(if (agency) profile.officePhone else profile.workPhone) }
    var showPhone by rememberSaveable(profile.kind) { mutableStateOf(if (agency) profile.showOfficePhone else profile.showWorkPhone) }
    var showSocial by rememberSaveable(profile.kind) { mutableStateOf(profile.showSocialLinks) }
    var showMap by rememberSaveable(profile.kind) { mutableStateOf(profile.showOfficeMap) }
    var cooperation by rememberSaveable(profile.kind) { mutableStateOf(profile.acceptCooperation) }
    var accent by rememberSaveable(profile.kind) { mutableStateOf(profile.accentColor) }
    var selected by rememberSaveable(profile.kind) { mutableStateOf(profile.featured.joinToString(",")) }
    var featuredQuery by rememberSaveable { mutableStateOf("") }
    var section by rememberSaveable(profile.kind) { mutableStateOf(0) }
    val ids = selected.split(',').mapNotNull { it.toLongOrNull() }.distinct()
    val validYears = asciiDigits(years).toIntOrNull()?.let { it in 0..80 } == true
    val valid = headline.length <= 200 && bio.length <= 5000 &&
        (agency || (slug.isNotBlank() && validYears)) && (!showPhone || phone.isNotBlank()) &&
        (!public || (headline.isNotBlank() && (profile.isPublic || consent)))
    DfModalBottomSheet(onDismissRequest = onDismiss, dismissOnScrimOrSwipe = !busy) {
        DfSheetScaffold(
            title = if (agency) "ویرایش ویترین آژانس" else "ویرایش ویترین مشاور",
            subtitle = "اطلاعات عمومی و نحوه نمایش ویترین",
            sectionLabel = "ویترین اختصاصی",
            icon = DfIcons.Building,
            onClose = onDismiss,
            bodyHeightFraction = 0.9f,
            compactContent = true,
            contentScrollKey = section,
            footer = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (!valid && !busy) Text("عنوان، شناسه، اطلاعات تماس و تأیید انتشار را بررسی کنید.", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                    DfFeatureSheetActions(
                    primaryText = "ذخیره تغییرات",
                    primaryEnabled = valid,
                    isSubmitting = busy,
                    onPrimary = {
                        onSave(StorefrontPatch(
                            headline = headline.trim(), bio = bio.trim(), isPublic = public, publicConsent = consent, accentColor = accent, featured = ids,
                            slug = if (agency) null else slug.trim(), specialties = if (agency) null else splitEntries(specialties),
                            cities = if (agency) null else splitEntries(cities), districts = if (agency) null else splitEntries(districts),
                            dealModes = if (agency) null else splitEntries(modes), years = if (agency) null else asciiDigits(years).toIntOrNull(),
                            workPhone = if (agency) null else asciiDigits(phone).trim(), showWorkPhone = if (agency) null else showPhone,
                            showSocialLinks = if (agency) null else showSocial, officePhone = if (agency) asciiDigits(phone).trim() else null,
                            showOfficePhone = if (agency) showPhone else null, showOfficeMap = if (agency) showMap else null,
                            acceptCooperation = if (agency) cooperation else null,
                        ))
                    },
                    onSecondary = onDismiss,
                )
                }
            },
        ) {
            error?.let { DfStatusBanner(message = it) }
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("هویت", "ارتباط", "ظاهر و املاک", "انتشار").forEachIndexed { index, label ->
                    DfFeatureFilter(section == index, { section = index }, label, enabled = !busy)
                }
            }
            if (section == 0) {
            DfFeatureSection("هویت عمومی", icon = DfIcons.User)
            StorefrontField("عنوان ویترین", headline, { headline = it.take(200) }, busy)
            StorefrontField("معرفی و درباره ما", bio, { bio = it.take(5000) }, busy, multiline = true)
            if (!agency) {
                StorefrontField("شناسه لینک اختصاصی", slug, { slug = it.take(80) }, busy)
                Text("تغییر شناسه ممکن است لینک قبلی را از دسترس خارج کند.", style = AppTypography.labelSmall, color = DfThemeColors.textMuted())
                StorefrontField("تخصص‌ها (با ویرگول جدا کنید)", specialties, { specialties = it }, busy)
                StorefrontField("شهرهای تحت پوشش", cities, { cities = it }, busy)
                StorefrontField("محله‌ها و مناطق", districts, { districts = it }, busy)
                OutlinedTextField(value = years, onValueChange = { years = asciiDigits(it).filter(Char::isDigit).take(2) }, label = { Text("سابقه فعالیت (سال)") },
                    modifier = Modifier.fillMaxWidth(), enabled = !busy, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), isError = !validYears)
                Text("حوزه‌های فعالیت", style = AppTypography.cardTitle)
                listOf(listOf("فروش", "رهن و اجاره"), listOf("اجاره", "پیش‌فروش")).forEach { row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                        row.forEach { mode ->
                            FilterChip(selected = mode in splitEntries(modes), onClick = {
                                val current = splitEntries(modes)
                                modes = (if (mode in current) current - mode else current + mode).joinToString("|")
                            }, enabled = !busy, modifier = Modifier.weight(1f), label = { Text(mode) })
                        }
                    }
                }
            }
            }
            if (section == 1) {
            DfFeatureSection("ارتباط و حریم خصوصی", icon = DfIcons.Lock)
            OutlinedTextField(value = phone, onValueChange = { phone = it.take(if (agency) 32 else 20) }, label = { Text(if (agency) "شماره دفتر" else "شماره کاری") },
                modifier = Modifier.fillMaxWidth(), enabled = !busy, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
            StorefrontSwitch("نمایش عمومی شماره تماس", "فقط شماره واردشده در این بخش نمایش داده می‌شود.", showPhone, !busy) { showPhone = it }
            if (agency) {
                StorefrontSwitch("نمایش موقعیت دفتر", "موقعیت ثبت‌شده دفتر در تنظیمات آژانس", showMap, !busy) { showMap = it }
                StorefrontSwitch("پذیرش درخواست همکاری", "امکان ارسال درخواست همکاری از ویترین", cooperation, !busy) { cooperation = it }
            } else StorefrontSwitch("نمایش شبکه‌های اجتماعی", "شبکه‌های ثبت‌شده در پروفایل", showSocial, !busy) { showSocial = it }
            }
            if (section == 2) {
            DfFeatureSection("رنگ برند ویترین", icon = DfIcons.Sparkles)
            listOf(listOf("#5B4BDB" to "بنفش", "#2563EB" to "آبی"), listOf("#0F766E" to "سبزآبی", "#334155" to "خاکستری")).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                    row.forEach { (hex, label) ->
                        FilterChip(selected = accent.equals(hex, ignoreCase = true), onClick = { accent = hex }, enabled = !busy, modifier = Modifier.weight(1f), label = {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Surface(Modifier.size(14.dp), shape = CircleShape, color = Color(android.graphics.Color.parseColor(hex))) {}
                                Text(label, color = DfThemeColors.textPrimary())
                            }
                        })
                    }
                }
            }
            DfFeatureSection("املاک منتخب", "${DateUtils.toPersianDigits(ids.size.toString())} از ۲۴", DfIcons.Star)
            if (profile.choices.isEmpty()) Text("ابتدا آگهی فعال در بازار منتشر کنید.", style = AppTypography.bodyDescription)
            else {
                StorefrontField("جست‌وجوی آگهی", featuredQuery, { featuredQuery = it }, busy)
                val filtered = profile.choices.filter { featuredQuery.isBlank() || it.title.contains(featuredQuery, ignoreCase = true) }
                    .sortedByDescending { it.id in ids }
                filtered.take(40).forEach { choice ->
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = choice.id in ids, onCheckedChange = { checked ->
                            if (!checked || ids.size < 24) selected = (if (checked) ids + choice.id else ids - choice.id).joinToString(",")
                        }, enabled = !busy && (choice.id in ids || ids.size < 24))
                        Text(choice.title, modifier = Modifier.weight(1f), maxLines = 2)
                    }
                }
                if (filtered.size > 40) Text("برای یافتن سایر آگهی‌ها، عنوان را جست‌وجو کنید.", style = AppTypography.labelSmall)
            }
            }
            if (section == 3) {
            DfFeatureSection("وضعیت انتشار", icon = DfIcons.Building)
            StorefrontSwitch("ویترین عمومی", "نمایش ویترین و امکان دریافت درخواست از بازدیدکنندگان", public, !busy) { public = it; consent = false }
            if (public && !profile.isPublic) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = consent, onCheckedChange = { consent = it }, enabled = !busy)
                    Text("نمایش عمومی اطلاعات انتخاب‌شده را تأیید می‌کنم.", modifier = Modifier.weight(1f), style = AppTypography.bodyDescription)
                }
            }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (section > 0) DfFeatureAction("قبلی", { section-- }, Modifier.weight(1f), secondary = true, enabled = !busy)
                if (section < 3) DfFeatureAction("بخش بعدی", { section++ }, Modifier.weight(1f), secondary = true, enabled = !busy)
            }
        }
    }
}

@Composable
private fun StorefrontField(label: String, value: String, onChange: (String) -> Unit, busy: Boolean, multiline: Boolean = false) {
    OutlinedTextField(value = value, onValueChange = onChange, label = { Text(label) }, modifier = Modifier.fillMaxWidth(),
        enabled = !busy, singleLine = !multiline, minLines = if (multiline) 3 else 1, maxLines = if (multiline) 7 else 1, shape = AppShapes.CardSmall)
}

@Composable
private fun StorefrontSwitch(title: String, subtitle: String, checked: Boolean, enabled: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Medium)
            Text(subtitle, style = AppTypography.labelSmall, color = DfThemeColors.textMuted())
        }
        Switch(checked = checked, onCheckedChange = onChange, enabled = enabled)
    }
}
