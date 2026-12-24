package ir.divarfiling.mobile.feature.crm.components

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import ir.divarfiling.mobile.core.design.components.DfStableOutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfDropdown
import ir.divarfiling.mobile.feature.ai.voice.VoiceTextField
import ir.divarfiling.mobile.core.design.components.DfFilterChipRow
import ir.divarfiling.mobile.core.design.components.DfFilterOption
import ir.divarfiling.mobile.core.design.components.DfJalaliDateField
import ir.divarfiling.mobile.core.design.components.DfDateTimePresets
import ir.divarfiling.mobile.core.design.components.DfMoneyField
import ir.divarfiling.mobile.core.design.components.DfAdaptiveFieldRow
import ir.divarfiling.mobile.core.design.components.DfOccupancyVacancyDateSection
import ir.divarfiling.mobile.core.design.components.DfSheetActions
import ir.divarfiling.mobile.core.design.components.DfSheetOptionRow
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold
import ir.divarfiling.mobile.core.design.components.DfSheetSection
import ir.divarfiling.mobile.core.design.components.DfSheetExpandableSection
import androidx.compose.runtime.saveable.rememberSaveable

import ir.divarfiling.mobile.core.util.PhoneNormalizer
import ir.divarfiling.mobile.feature.crm.FeatureWidget
import ir.divarfiling.mobile.feature.crm.PropertyAmenityCatalog
import ir.divarfiling.mobile.feature.crm.PropertyConstants
import ir.divarfiling.mobile.feature.crm.PropertyFeatureIcons
import ir.divarfiling.mobile.feature.crm.PropertyFeatureSchema
import ir.divarfiling.mobile.feature.crm.PropertyFormState
import ir.divarfiling.mobile.feature.filing.ListingFeatureChoices

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PropertyFormSheet(
    mode: PropertyFormMode,
    form: PropertyFormState,
    isSubmitting: Boolean,
    isUploadingImages: Boolean = false,
    onFormChange: (PropertyFormState) -> Unit,
    onGalleryImagesSelected: (List<Uri>) -> Unit = {},
    onSubmit: () -> Unit,
    onDismiss: () -> Unit,
) {
    val profile = remember(form.dealMode, form.propertyType) {
        PropertyFeatureSchema.profileFor(form.dealMode, form.propertyType)
    }
    val context = LocalContext.current
    var showMapPicker by remember { mutableStateOf(false) }
    val floorOptions = remember { dropdownNumericOptions(max = 30, start = 1) }
    val totalFloorOptions = remember { dropdownNumericOptions(max = 30, start = 1) }
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments(),
    ) { uris ->
        if (uris.isNullOrEmpty() || isSubmitting || isUploadingImages) return@rememberLauncherForActivityResult
        val remaining = MAX_PROPERTY_FORM_IMAGES - form.images.size - form.pendingImageUris.size
        if (remaining <= 0) return@rememberLauncherForActivityResult
        val selected = uris.take(remaining)
        selected.forEach { uri ->
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            } catch (_: SecurityException) {
                // بعضی URIها قابل persist نیستند؛ همان لحظه آپلود می‌شوند.
            }
        }
        onGalleryImagesSelected(selected)
    }

    DfSheetScaffold(
        title = if (mode == PropertyFormMode.Create) "ملک جدید" else "ویرایش ملک",
        subtitle = if (mode == PropertyFormMode.Create) "مشخصات فایل جدید" else "به‌روزرسانی مشخصات فایل",
        icon = DfIcons.Building,
        iconContainerColor = DfThemeColors.surfaceVariant(),
        iconTint = DfThemeColors.textSecondary(),
        bodyHeightFraction = 0.92f,
        compactContent = true,
        scrollable = true,
        onClose = onDismiss,
        footer = {
            DfSheetActions(
                primaryText = when {
                    isSubmitting && mode == PropertyFormMode.Create -> "در حال ثبت…"
                    isSubmitting -> "در حال ذخیره…"
                    mode == PropertyFormMode.Create -> "ثبت فایل"
                    else -> "ذخیره تغییرات"
                },
                onPrimary = onSubmit,
                primaryEnabled = !isSubmitting && !isUploadingImages && form.title.isNotBlank(),
                isSubmitting = isSubmitting,
                onSecondary = onDismiss,
            )
        },
    ) {
        DfSheetSection(title = "اطلاعات پایه") {
            DfStableOutlinedTextField(
                value = form.title,
                onValueChange = { onFormChange(form.copy(title = it)) },
                label = { Text("عنوان ملک *") },
                placeholder = { Text("مثلاً آپارتمان ۱۲۰ متری ونک") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = !isSubmitting,
            )
            DfStableOutlinedTextField(
                value = form.propertyCode,
                onValueChange = { onFormChange(form.copy(propertyCode = it.take(60))) },
                label = { Text("کد ملک") },
                placeholder = { Text(if (mode == PropertyFormMode.Create) "خودکار هنگام ثبت: A101، A102، ..." else "کد ملک") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = !isSubmitting,
            )
            if (mode == PropertyFormMode.Create) {
                Text(
                    text = if (form.propertyCode.isBlank())
                        "کد ملک پس از ذخیره، به‌صورت ترتیبی و یکتا از سرور دریافت می‌شود."
                    else "کد دلخواه شما هنگام ثبت استفاده می‌شود.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            DfStableOutlinedTextField(
                value = form.acquisitionSource,
                onValueChange = { onFormChange(form.copy(acquisitionSource = it.take(100))) },
                label = { Text("منبع فایل") },
                placeholder = { Text("مثلاً دیوار یا معرفی") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = !isSubmitting,
            )
            DfFilterChipRow(
                options = listOf("دیوار", "معرف", "ورود به املاک", "تماس ورودی", "اینستاگرام", "سایر").map { DfFilterOption(it, it) },
                selected = form.acquisitionSource,
                onSelect = { if (!isSubmitting) onFormChange(form.copy(acquisitionSource = it)) },
            )
            Text("نوع ملک", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
            DfFilterChipRow(
                options = PropertyConstants.PROPERTY_TYPES.map { DfFilterOption(it, it) },
                selected = form.propertyType,
                onSelect = { onFormChange(form.copy(propertyType = it)) },
            )
            Text("نوع معامله", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
            Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                PropertyConstants.DEAL_MODES.forEach { modeOption ->
                    PropertyChoiceChip(modeOption, modeOption == form.dealMode,
                        { onFormChange(form.copy(dealMode = modeOption)) },
                        Modifier.weight(1f), enabled = !isSubmitting)
                }
            }
            DfDropdown(
                label = "وضعیت معامله",
                value = form.transactionStatus,
                options = PropertyConstants.TX_STATUSES,
                enabled = !isSubmitting,
                onSelect = { onFormChange(form.copy(transactionStatus = it)) },
            )
            DfDropdown(
                label = "وضعیت انتشار",
                value = form.publishStatus,
                options = PropertyConstants.PUBLISH_STATUSES,
                enabled = !isSubmitting,
                onSelect = { onFormChange(form.copy(publishStatus = it)) },
            )
            DfDropdown(
                label = "نوع آگهی‌دهنده",
                value = form.businessType.ifBlank { "—" },
                options = listOf("—") + PropertyConstants.BUSINESS_TYPES,
                enabled = !isSubmitting,
                onSelect = { onFormChange(form.copy(businessType = if (it == "—") "" else it)) },
            )
        }
        CrmCompactFormSection(title = "مالک و اطلاعات تماس", subtitle = form.ownerName.ifBlank { "اطلاعات ارتباطی" }) {
            DfStableOutlinedTextField(
                value = form.ownerPhone,
                onValueChange = { onFormChange(form.copy(ownerPhone = PhoneNormalizer.normalize(it))) },
                label = { Text("شماره تماس مالک") },
                placeholder = { Text("اختیاری") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = !isSubmitting,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            )
            DfStableOutlinedTextField(
                value = form.ownerName,
                onValueChange = { onFormChange(form.copy(ownerName = it)) },
                label = { Text("نام مالک") },
                placeholder = { Text("اختیاری") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = !isSubmitting,
            )
        }
        CrmCompactFormSection(title = "منبع و شناسه آگهی") {
            DfStableOutlinedTextField(
                value = form.link,
                onValueChange = { onFormChange(form.copy(link = it)) },
                label = { Text("لینک آگهی") },
                placeholder = { Text("اختیاری — دیوار یا سایت") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = !isSubmitting,
            )
            if (form.token.isNotBlank()) {
                DfStableOutlinedTextField(
                    value = form.token,
                    onValueChange = {},
                    label = { Text("شناسه آگهی") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    enabled = false,
                )
            }
        }

        DfSheetSection(title = if (form.isRentDeal) "رهن و اجاره" else "قیمت فروش") {
            if (form.isRentDeal) {
                DfAdaptiveFieldRow {
                    DfMoneyField(
                        value = form.deposit,
                        onValueChange = { onFormChange(form.copy(deposit = it)) },
                        label = "ودیعه / رهن",
                        modifier = Modifier.weight(1f),
                        enabled = !isSubmitting,
                    )
                    DfMoneyField(
                        value = form.rent,
                        onValueChange = { onFormChange(form.copy(rent = it)) },
                        label = "اجاره ماهانه",
                        modifier = Modifier.weight(1f),
                        enabled = !isSubmitting,
                    )
                }
            } else {
                DfMoneyField(
                    value = form.salePrice,
                    onValueChange = { onFormChange(form.copy(salePrice = it)) },
                    label = "قیمت فروش",
                    enabled = !isSubmitting,
                )
            }
        }

        CrmCompactFormSection(title = "موقعیت", subtitle = listOf(form.city, form.neighborhood).filter { it.isNotBlank() }.joinToString(" · ").ifBlank { "آدرس و نقشه" }) {
            DfStableOutlinedTextField(
                value = form.address,
                onValueChange = { onFormChange(form.copy(address = it)) },
                label = { Text("آدرس") },
                placeholder = { Text("اختیاری") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                enabled = !isSubmitting,
            )
            DfAdaptiveFieldRow {
                DfStableOutlinedTextField(
                    value = form.city,
                    onValueChange = { onFormChange(form.copy(city = it)) },
                    label = { Text("شهر") },
                    placeholder = { Text("اختیاری") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    enabled = !isSubmitting,
                )
                DfStableOutlinedTextField(
                    value = form.district,
                    onValueChange = { onFormChange(form.copy(district = it)) },
                    label = { Text("منطقه") },
                    placeholder = { Text("اختیاری") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    enabled = !isSubmitting,
                )
            }
            DfStableOutlinedTextField(
                value = form.neighborhood,
                onValueChange = { onFormChange(form.copy(neighborhood = it)) },
                label = { Text("محله") },
                placeholder = { Text("مثلاً نیاوران") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = !isSubmitting,
            )
            DfStableOutlinedTextField(
                value = form.street,
                onValueChange = { onFormChange(form.copy(street = it)) },
                label = { Text("خیابان") },
                placeholder = { Text("مثلاً خ ولیعصر، خ شریعتی") },
                supportingText = { Text("خیابان اصلی ملک؛ برای تطبیق و فیلتر دقیق‌تر") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = !isSubmitting,
            )
            DfStableOutlinedTextField(
                value = form.postalCode,
                onValueChange = { onFormChange(form.copy(postalCode = it)) },
                label = { Text("کد پستی") },
                placeholder = { Text("اختیاری") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = !isSubmitting,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            )
            PropertyMapLocationButton(
                latitude = form.latitude,
                longitude = form.longitude,
                enabled = !isSubmitting,
                onClick = { if (!isSubmitting) showMapPicker = true },
            )
            DfAdaptiveFieldRow {
                DfStableOutlinedTextField(
                    value = form.latitude,
                    onValueChange = {},
                    label = { Text("عرض جغرافیایی") },
                    placeholder = { Text("از نقشه") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    enabled = false,
                    readOnly = true,
                )
                DfStableOutlinedTextField(
                    value = form.longitude,
                    onValueChange = {},
                    label = { Text("طول جغرافیایی") },
                    placeholder = { Text("از نقشه") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    enabled = false,
                    readOnly = true,
                )
            }
        }

        CrmCompactFormSection(title = "مشخصات فنی") {
            DfAdaptiveFieldRow {
                DfStableOutlinedTextField(
                    value = form.area,
                    onValueChange = { onFormChange(form.copy(area = it)) },
                    label = { Text("متراژ بنا (مترمربع)") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    enabled = !isSubmitting,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
                DfStableOutlinedTextField(
                    value = form.landArea,
                    onValueChange = { onFormChange(form.copy(landArea = it)) },
                    label = { Text("متراژ زمین (مترمربع)") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    enabled = !isSubmitting,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
            }
            DfAdaptiveFieldRow {
                DfStableOutlinedTextField(
                    value = form.rooms,
                    onValueChange = { onFormChange(form.copy(rooms = it)) },
                    label = { Text("تعداد اتاق") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    enabled = !isSubmitting,
                )
                DfStableOutlinedTextField(
                    value = form.frontageWidth,
                    onValueChange = { onFormChange(form.copy(frontageWidth = it)) },
                    label = { Text("دهنه ملک (متر)") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    enabled = !isSubmitting,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
            }
            DfAdaptiveFieldRow {
                DfDropdown(
                    label = "طبقه",
                    value = dropdownDisplayValue(form.floor),
                    options = floorOptions,
                    enabled = !isSubmitting,
                    onSelect = { onFormChange(form.copy(floor = parseDropdownSelection(it))) },
                    modifier = Modifier.weight(1f),
                )
                DfDropdown(
                    label = "تعداد کل طبقات",
                    value = dropdownDisplayValue(form.totalFloors),
                    options = totalFloorOptions,
                    enabled = !isSubmitting,
                    onSelect = { onFormChange(form.copy(totalFloors = parseDropdownSelection(it))) },
                    modifier = Modifier.weight(1f),
                )
            }
            DfStableOutlinedTextField(
                value = form.buildYear,
                onValueChange = { onFormChange(form.copy(buildYear = it)) },
                label = { Text("سال ساخت") },
                placeholder = { Text("اختیاری") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = !isSubmitting,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            )
        }

        CrmCompactFormSection(title = "ویژگی‌های ملک") {
            PropertyBoolSwitchRow(
                label = "کمد دیواری",
                checked = form.hasWardrobe,
                enabled = !isSubmitting,
                onCheckedChange = { onFormChange(form.copy(hasWardrobe = it)) },
            )
            PropertyBoolSwitchRow(
                label = "دو نبش",
                checked = form.hasTwoCorner,
                enabled = !isSubmitting,
                onCheckedChange = { onFormChange(form.copy(hasTwoCorner = it)) },
            )
            PropertyBoolSwitchRow(
                label = "دو معبر",
                checked = form.hasTwoAccess,
                enabled = !isSubmitting,
                onCheckedChange = { onFormChange(form.copy(hasTwoAccess = it)) },
            )
        }

        CrmCompactFormSection(title = "رفاهی و تزئینات") {
            PropertyBoolSwitchRow(
                label = "کاغذ دیواری",
                checked = form.hasWallpaper,
                enabled = !isSubmitting,
                onCheckedChange = { onFormChange(form.copy(hasWallpaper = it)) },
            )
            PropertyBoolSwitchRow(
                label = "کناف",
                checked = form.hasKnauf,
                enabled = !isSubmitting,
                onCheckedChange = { onFormChange(form.copy(hasKnauf = it)) },
            )
            PropertyBoolSwitchRow(
                label = "نورپردازی",
                checked = form.hasLighting,
                enabled = !isSubmitting,
                onCheckedChange = { onFormChange(form.copy(hasLighting = it)) },
            )
        }

        CrmCompactFormSection(title = "امکانات سریع", subtitle = ir.divarfiling.mobile.core.design.DateUtils.toPersianDigits("${form.amenityLabels.size} انتخاب")) {
            Text(
                text = "امکانات پرکاربرد — بدون تکرار موارد مدیریت‌شده در بخش ویژگی‌ها",
                style = MaterialTheme.typography.bodySmall,
                color = DfThemeColors.textSecondary(),
            )
            PropertyAmenityCatalog.checkboxGroups().forEach { group ->
                Text(group.title, style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    group.labels.forEach { label ->
                        val selected = label in form.amenityLabels
                        PropertyAmenitySelectableChip(
                            label = label,
                            icon = PropertyAmenityCatalog.iconFor(label),
                            selected = selected,
                            enabled = !isSubmitting,
                            onClick = {
                                if (isSubmitting) return@PropertyAmenitySelectableChip
                                val next = form.amenityLabels.toMutableSet()
                                if (selected) next.remove(label) else next.add(label)
                                onFormChange(form.copy(amenityLabels = next))
                            },
                        )
                    }
                }
            }
            DfStableOutlinedTextField(
                value = form.amenitiesExtra,
                onValueChange = { onFormChange(form.copy(amenitiesExtra = it)) },
                label = { Text("سایر امکانات / جزئیات") },
                placeholder = { Text("اختیاری") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                enabled = !isSubmitting,
            )
        }

        CrmCompactFormSection(title = profile.title) {
            Text(
                text = profile.hint,
                style = MaterialTheme.typography.bodySmall,
                color = DfThemeColors.textSecondary(),
            )
            profile.groups.forEach { group ->
                Text(
                    text = group.title,
                    style = AppTypography.cardTitle,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 8.dp, bottom = 4.dp),
                )
                group.keys.forEach { key ->
                    val field = PropertyFeatureSchema.fieldDef(key)
                    val current = form.features[key].orEmpty()
                    PropertyFeatureFieldEditor(
                        field = field,
                        value = current,
                        enabled = !isSubmitting,
                        onValueChange = { value ->
                            val next = form.features.toMutableMap()
                            if (value.isBlank()) next.remove(key) else next[key] = value
                            onFormChange(form.copy(features = next))
                        },
                    )
                }
            }
        }

        CrmCompactFormSection(title = "وضعیت سکونت") {
            Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                PropertyChoiceChip(
                    label = "تخلیه است",
                    selected = form.isVacant,
                    onClick = {
                        onFormChange(form.copy(isVacant = true, tenantName = "", tenantPhone = ""))
                    },
                    modifier = Modifier.weight(1f),
                )
                PropertyChoiceChip(
                    label = "تخلیه نیست",
                    selected = !form.isVacant,
                    onClick = { onFormChange(form.copy(isVacant = false)) },
                    modifier = Modifier.weight(1f),
                )
            }
            if (!form.isVacant) {
                DfStableOutlinedTextField(
                    value = form.tenantName,
                    onValueChange = { onFormChange(form.copy(tenantName = it)) },
                    label = { Text("نام مستاجر فعلی") },
                    placeholder = { Text("اختیاری") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    enabled = !isSubmitting,
                )
                DfStableOutlinedTextField(
                    value = form.tenantPhone,
                    onValueChange = { onFormChange(form.copy(tenantPhone = PhoneNormalizer.normalize(it))) },
                    label = { Text("شماره تماس مستاجر") },
                    placeholder = { Text("اختیاری") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    enabled = !isSubmitting,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                )
            }
            DfOccupancyVacancyDateSection(
                vacancyDate = form.vacancyDate,
                enabled = !isSubmitting,
                onVacancyDateChange = { onFormChange(form.copy(vacancyDate = it)) },
            )
            VoiceTextField(
                value = form.notes,
                onValueChange = { onFormChange(form.copy(notes = it)) },
                label = "یادداشت داخلی",
                placeholder = "اختیاری",
                enabled = !isSubmitting,
                singleLine = false,
                minLines = 3,
            )
        }

        CrmCompactFormSection(title = "تصاویر", subtitle = ir.divarfiling.mobile.core.design.DateUtils.toPersianDigits("${form.images.size + form.pendingImageUris.size} تصویر")) {
            Text(
                text = "اولین تصویر به‌عنوان کاور نمایش داده می‌شود. از گالری یک یا چند عکس انتخاب کنید.",
                style = AppTypography.labelSmall,
                color = DfThemeColors.textSecondary(),
            )
            PropertyFormImageThumbnailRow(
                imageUrls = form.images,
                pendingUris = form.pendingImageUris,
                enabled = !isSubmitting,
                isUploading = isUploadingImages,
                onMoveUp = { index, isPending ->
                    if (isPending) {
                        if (index > 0) {
                            val next = form.pendingImageUris.toMutableList()
                            val item = next.removeAt(index)
                            next.add(index - 1, item)
                            onFormChange(form.copy(pendingImageUris = next))
                        }
                    } else if (index > 0) {
                        val next = form.images.toMutableList()
                        val item = next.removeAt(index)
                        next.add(index - 1, item)
                        onFormChange(form.copy(images = next))
                    }
                },
                onMoveDown = { index, isPending ->
                    if (isPending) {
                        if (index < form.pendingImageUris.lastIndex) {
                            val next = form.pendingImageUris.toMutableList()
                            val item = next.removeAt(index)
                            next.add(index + 1, item)
                            onFormChange(form.copy(pendingImageUris = next))
                        }
                    } else if (index < form.images.lastIndex) {
                        val next = form.images.toMutableList()
                        val item = next.removeAt(index)
                        next.add(index + 1, item)
                        onFormChange(form.copy(images = next))
                    }
                },
                onRemove = { index, isPending ->
                    if (isPending) {
                        onFormChange(
                            form.copy(
                                pendingImageUris = form.pendingImageUris.toMutableList().also { it.removeAt(index) },
                            ),
                        )
                    } else {
                        onFormChange(form.copy(images = form.images.toMutableList().also { it.removeAt(index) }))
                    }
                },
            )
            val canAddImages = form.images.size + form.pendingImageUris.size < MAX_PROPERTY_FORM_IMAGES
            DfSheetOptionRow(
                label = when {
                    isUploadingImages -> "در حال آپلود تصاویر…"
                    !canAddImages -> "حداکثر $MAX_PROPERTY_FORM_IMAGES تصویر"
                    else -> "انتخاب از گالری"
                },
                selected = false,
                onClick = {
                    if (!isSubmitting && !isUploadingImages && canAddImages) {
                        galleryLauncher.launch(arrayOf("image/*"))
                    }
                },
                icon = DfIcons.Upload,
            )
        }
    }

    if (showMapPicker) {
        PropertyLocationMapPickerSheet(
            initialLatitude = form.latitude.toDoubleOrNull(),
            initialLongitude = form.longitude.toDoubleOrNull(),
            onConfirm = { lat, lng ->
                onFormChange(
                    form.copy(
                        latitude = "%.6f".format(java.util.Locale.US, lat),
                        longitude = "%.6f".format(java.util.Locale.US, lng),
                    ),
                )
                showMapPicker = false
            },
            onDismiss = { showMapPicker = false },
        )
    }
}

enum class PropertyFormMode { Create, Edit }

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PropertyFeatureFieldEditor(
    field: ir.divarfiling.mobile.feature.crm.FeatureFieldDef,
    value: String,
    enabled: Boolean,
    onValueChange: (String) -> Unit,
) {
    when (field.widget) {
        FeatureWidget.Toggle -> PropertyAmenityTriRow(
            label = field.label,
            icon = PropertyFeatureIcons.iconFor(field.key),
            value = value.toTriBool(),
            enabled = enabled,
            onChange = { onValueChange(it.toTriPayload()) },
        )
        FeatureWidget.Chips -> {
            val choices = ListingFeatureChoices.choicesFor(field.key, field.choices)
            if (choices.isNotEmpty()) {
                Text(field.label, style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    choices.forEach { choice ->
                        PropertyAmenitySelectableChip(
                            label = choice,
                            icon = PropertyFeatureIcons.iconFor(field.key),
                            selected = value == choice,
                            enabled = enabled,
                            onClick = { if (enabled) onValueChange(choice) },
                        )
                    }
                }
            } else {
                DfStableOutlinedTextField(
                    value = value,
                    onValueChange = onValueChange,
                    label = { Text(field.label) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    enabled = enabled,
                )
            }
        }
        FeatureWidget.Select -> {
            val choices = ListingFeatureChoices.choicesFor(field.key, field.choices)
            if (choices.isNotEmpty()) {
                val options = if (isNumericDropdownChoices(choices)) {
                    listOf("—") + choices
                } else {
                    listOf("—") + choices
                }
                DfDropdown(
                    label = field.label,
                    value = dropdownDisplayValue(value),
                    options = options,
                    enabled = enabled,
                    onSelect = { onValueChange(parseDropdownSelection(it)) },
                )
            } else {
                DfStableOutlinedTextField(
                    value = value,
                    onValueChange = onValueChange,
                    label = { Text(field.label) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    enabled = enabled,
                )
            }
        }
        FeatureWidget.Date -> DfJalaliDateField(
            value = value,
            onValueChange = onValueChange,
            label = field.label,
            placeholder = "اختیاری — تقویم شمسی",
            enabled = enabled,
            presets = DfDateTimePresets.leaseDeadlineShortcuts(),
        )
        FeatureWidget.Number -> DfStableOutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(field.label) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            enabled = enabled,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PropertyChoiceChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selectedColor: Color = DfThemeColors.textPrimary(),
    selectedBackground: Color = DfThemeColors.surfaceVariant(),
    enabled: Boolean = true,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        shape = AppShapes.Chip,
        color = if (selected) selectedBackground else DfThemeColors.surface(),
        border = androidx.compose.foundation.BorderStroke(1.dp, if (selected) selectedColor else DfThemeColors.outlineSubtle()),
    ) {
        Text(
            text = label,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .padding(vertical = 10.dp, horizontal = 4.dp),
            style = AppTypography.labelSmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) selectedColor else DfThemeColors.textSecondary(),
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun PropertyBoolSwitchRow(
    label: String,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = AppTypography.labelSmall, fontWeight = FontWeight.Medium)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
        )
    }
}

@Composable
private fun PropertyAmenityTriRow(
    label: String,
    icon: ImageVector,
    value: Boolean?,
    enabled: Boolean,
    onChange: (Boolean?) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(bottom = 8.dp)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = DfThemeColors.textSecondary(), modifier = Modifier.size(16.dp))
            Text(label, style = AppTypography.labelSmall, fontWeight = FontWeight.SemiBold, color = DfThemeColors.textPrimary())
        }
        Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
            PropertyChoiceChip("دارد", value == true, { onChange(true) }, Modifier.weight(1f), DfThemeColors.success(), DfThemeColors.successContainer(), enabled = enabled)
            PropertyChoiceChip("ندارد", value == false, { onChange(false) }, Modifier.weight(1f), DfThemeColors.textPrimary(), DfThemeColors.surfaceVariant(), enabled = enabled)
            PropertyChoiceChip("نامشخص", value == null, { onChange(null) }, Modifier.weight(1f), enabled = enabled)
        }
    }
}

private fun String.toTriBool(): Boolean? = when (trim()) {
    "دارد", "true", "1" -> true
    "ندارد", "false", "0" -> false
    else -> null
}

private fun Boolean?.toTriPayload(): String = when (this) {
    true -> "دارد"
    false -> "ندارد"
    null -> ""
}


@Composable
internal fun CrmCompactFormSection(
    title: String,
    subtitle: String? = null,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit,
) {
    var expanded by rememberSaveable(title) { mutableStateOf(false) }
    DfSheetExpandableSection(
        title = title,
        subtitle = subtitle,
        expanded = expanded,
        onToggle = { expanded = !expanded },
        content = content,
    )
}
