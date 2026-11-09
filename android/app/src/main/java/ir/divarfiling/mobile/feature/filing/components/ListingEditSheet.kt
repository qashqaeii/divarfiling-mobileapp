package ir.divarfiling.mobile.feature.filing.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import ir.divarfiling.mobile.core.design.components.DfOccupancyVacancyDateSection
import ir.divarfiling.mobile.core.design.components.DfMoneyField
import ir.divarfiling.mobile.core.design.components.DfSheetActions
import ir.divarfiling.mobile.core.design.components.DfSheetOptionRow
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold
import ir.divarfiling.mobile.core.design.components.DfTextField
import ir.divarfiling.mobile.core.network.ListingDetailDto
import ir.divarfiling.mobile.core.network.ListingFeatureFieldDto
import ir.divarfiling.mobile.core.util.PhoneNormalizer
import ir.divarfiling.mobile.feature.filing.ListingEditForm
import ir.divarfiling.mobile.feature.filing.ListingFeatureChoices

private data class BusinessTypeOption(
    val value: String,
    val label: String,
)

private val BusinessTypeOptions = listOf(
    BusinessTypeOption("شخصی", "شخصی"),
    BusinessTypeOption("مشاور", "مشاور املاک"),
    BusinessTypeOption("business", "بنگاه"),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListingEditSheet(
    listing: ListingDetailDto,
    form: ListingEditForm,
    isSubmitting: Boolean,
    onFormChange: (ListingEditForm) -> Unit,
    onCallOwner: (() -> Unit)?,
    onSmsOwner: (() -> Unit)? = null,
    onWhatsAppOwner: (() -> Unit)? = null,
    onBaleOwner: (() -> Unit)? = null,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
) {
    val groupedFeatures = remember(listing.featureFields) {
        listing.featureFields
            .filter { it.key != "تاریخ تخلیه" && it.key != "vacancy_date" }
            .groupBy { it.groupTitle.ifBlank { "سایر جزئیات" } }
    }
    val subtitle = listing.title.orEmpty().ifBlank { "به‌روزرسانی اطلاعات آگهی" }

    DfSheetScaffold(
        title = "ویرایش آگهی",
        subtitle = subtitle,
        sectionLabel = "فایلینگ",
        icon = DfIcons.Pencil,
        onClose = onDismiss,
        bodyHeightFraction = 0.88f,
        footer = {
            DfSheetActions(
                primaryText = if (isSubmitting) "در حال ذخیره…" else "ذخیره تغییرات",
                onPrimary = onSave,
                primaryEnabled = !isSubmitting && form.title.isNotBlank(),
                isSubmitting = isSubmitting,
                onSecondary = onDismiss,
            )
        },
    ) {
        if (form.ownerPhone.isNotBlank() && onCallOwner != null) {
            ListingOwnerContactActions(
                onCall = onCallOwner,
                onSms = onSmsOwner ?: {},
                onWhatsApp = onWhatsAppOwner ?: {},
                onBale = onBaleOwner ?: {},
                modifier = Modifier.padding(bottom = AppSpacing.sm),
            )
        }

        EditPremiumSection(title = "اطلاعات اصلی") {
            DfTextField(
                value = form.title,
                onValueChange = { onFormChange(form.copy(title = it)) },
                label = "عنوان آگهی",
                enabled = !isSubmitting,
                singleLine = true,
            )
            EditFieldLabel("آگهی‌دهنده")
            Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                BusinessTypeOptions.forEach { option ->
                    ChoiceChip(
                        label = option.label,
                        selected = form.businessType == option.value,
                        onClick = { onFormChange(form.copy(businessType = option.value)) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            EditFieldLabel("وضعیت آگهی")
            Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                ChoiceChip(
                    label = "فعال",
                    selected = !form.isExpired,
                    onClick = { onFormChange(form.copy(isExpired = false)) },
                    modifier = Modifier.weight(1f),
                )
                ChoiceChip(
                    label = "منقضی",
                    selected = form.isExpired,
                    onClick = { onFormChange(form.copy(isExpired = true)) },
                    modifier = Modifier.weight(1f),
                    selectedColor = DfThemeColors.error(),
                    selectedBackground = DfThemeColors.errorContainer(),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DfTextField(
                    value = form.ownerName,
                    onValueChange = { onFormChange(form.copy(ownerName = it)) },
                    label = "نام مالک",
                    modifier = Modifier.weight(1f),
                    enabled = !isSubmitting,
                    singleLine = true,
                )
                DfTextField(
                    value = form.ownerPhone,
                    onValueChange = { onFormChange(form.copy(ownerPhone = PhoneNormalizer.normalize(it))) },
                    label = "شماره تماس مالک",
                    modifier = Modifier.weight(1f),
                    enabled = !isSubmitting,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                )
            }
            DfTextField(
                value = form.link,
                onValueChange = { onFormChange(form.copy(link = it)) },
                label = "لینک دیوار",
                placeholder = "https://divar.ir/v/…",
                enabled = !isSubmitting,
                singleLine = true,
            )
            Text(
                text = "با ذخیره شماره، مالک به مخاطبین اضافه و به این آگهی پیوند می‌شود.",
                style = AppTypography.meta,
                color = DfThemeColors.textMuted(),
            )
        }

        EditPremiumSection(title = "اطلاعات مالی") {
            DfMoneyField(
                value = form.price,
                onValueChange = { onFormChange(form.copy(price = it)) },
                label = "قیمت فروش",
                enabled = !isSubmitting,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
            EditFieldLabel("وضعیت سکونت")
            Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                ChoiceChip(
                    label = "تخلیه است",
                    selected = form.isVacant,
                    onClick = { onFormChange(form.copy(isVacant = true, tenantName = "", tenantPhone = "")) },
                    modifier = Modifier.weight(1f),
                )
                ChoiceChip(
                    label = "تخلیه نیست",
                    selected = !form.isVacant,
                    onClick = { onFormChange(form.copy(isVacant = false)) },
                    modifier = Modifier.weight(1f),
                )
            }
            if (!form.isVacant) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DfTextField(
                        value = form.tenantName,
                        onValueChange = { onFormChange(form.copy(tenantName = it)) },
                        label = "نام مستاجر فعلی",
                        modifier = Modifier.weight(1f),
                        enabled = !isSubmitting,
                        singleLine = true,
                    )
                    DfTextField(
                        value = form.tenantPhone,
                        onValueChange = { onFormChange(form.copy(tenantPhone = PhoneNormalizer.normalize(it))) },
                        label = "شماره تماس مستاجر",
                        modifier = Modifier.weight(1f),
                        enabled = !isSubmitting,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    )
                }
            }
            DfOccupancyVacancyDateSection(
                vacancyDate = form.vacancyDate,
                enabled = !isSubmitting,
                onVacancyDateChange = { onFormChange(form.copy(vacancyDate = it)) },
            )
        }

        EditPremiumSection(title = "مشخصات ملک") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DfTextField(
                    value = form.area,
                    onValueChange = { onFormChange(form.copy(area = it)) },
                    label = "متراژ (متر)",
                    modifier = Modifier.weight(1f),
                    enabled = !isSubmitting,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
                DfTextField(
                    value = form.rooms,
                    onValueChange = { onFormChange(form.copy(rooms = it)) },
                    label = "تعداد اتاق",
                    modifier = Modifier.weight(1f),
                    enabled = !isSubmitting,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DfTextField(
                    value = form.floor,
                    onValueChange = { onFormChange(form.copy(floor = it)) },
                    label = "طبقه",
                    modifier = Modifier.weight(1f),
                    enabled = !isSubmitting,
                    singleLine = true,
                )
                DfTextField(
                    value = form.totalFloors,
                    onValueChange = { onFormChange(form.copy(totalFloors = it)) },
                    label = "تعداد کل طبقات",
                    modifier = Modifier.weight(1f),
                    enabled = !isSubmitting,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
            }
            DfTextField(
                value = form.buildYear,
                onValueChange = { onFormChange(form.copy(buildYear = it)) },
                label = "سال ساخت",
                enabled = !isSubmitting,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            )
        }

        EditPremiumSection(title = "امکانات اصلی") {
            AmenityTriRow("آسانسور", DfIcons.Layers, form.elevator) {
                onFormChange(form.copy(elevator = it))
            }
            AmenityTriRow("پارکینگ", DfIcons.Car, form.parking) {
                onFormChange(form.copy(parking = it))
            }
            AmenityTriRow("انباری", DfIcons.Inbox, form.storage) {
                onFormChange(form.copy(storage = it))
            }
            AmenityTriRow("بالکن", DfIcons.Home, form.balcony) {
                onFormChange(form.copy(balcony = it))
            }
            AmenityTriRow("لابی", DfIcons.Building, form.lobby) {
                onFormChange(form.copy(lobby = it))
            }
            AmenityTriRow("استخر", DfIcons.Bath, form.pool) {
                onFormChange(form.copy(pool = it))
            }
            AmenityTriRow("روف گاردن", DfIcons.Sparkles, form.roofGarden) {
                onFormChange(form.copy(roofGarden = it))
            }
            AmenityTriRow("جکوزی", DfIcons.Bath, form.jacuzzi) {
                onFormChange(form.copy(jacuzzi = it))
            }
            AmenityTriRow("سالن ورزش", DfIcons.Trophy, form.gym) {
                onFormChange(form.copy(gym = it))
            }
        }

        if (groupedFeatures.isNotEmpty()) {
            groupedFeatures.forEach { (groupTitle, fields) ->
                EditPremiumSection(title = groupTitle) {
                    fields.forEach { field ->
                        val current = form.features[field.key] ?: field.value
                        val choices = ListingFeatureChoices.choicesFor(field.key, field.choices)
                        when {
                            field.input == "tri" -> AmenityTriRow(
                                field.label.ifBlank { field.key },
                                featureFieldIcon(field),
                                current.toTriBool(),
                            ) {
                                onFormChange(form.copy(features = form.features + (field.key to it.toTriPayload())))
                            }
                            field.input == "select" || choices.isNotEmpty() -> FeatureChoiceField(
                                label = field.label.ifBlank { field.key },
                                value = current,
                                choices = choices,
                                enabled = !isSubmitting,
                            ) { selected ->
                                onFormChange(form.copy(features = form.features + (field.key to selected)))
                            }
                            else -> DfTextField(
                                value = current,
                                onValueChange = { onFormChange(form.copy(features = form.features + (field.key to it))) },
                                label = field.label.ifBlank { field.key },
                                singleLine = true,
                                enabled = !isSubmitting,
                            )
                        }
                    }
                }
            }
        }

        EditPremiumSection(title = "موقعیت") {
            DfTextField(
                value = form.address,
                onValueChange = { onFormChange(form.copy(address = it)) },
                label = "آدرس",
                placeholder = "آدرس کامل ملک",
                enabled = !isSubmitting,
                singleLine = false,
                minLines = 2,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DfTextField(
                    value = form.city,
                    onValueChange = { onFormChange(form.copy(city = it)) },
                    label = "شهر",
                    modifier = Modifier.weight(1f),
                    enabled = !isSubmitting,
                    singleLine = true,
                )
                DfTextField(
                    value = form.region,
                    onValueChange = { onFormChange(form.copy(region = it)) },
                    label = "منطقه",
                    modifier = Modifier.weight(1f),
                    enabled = !isSubmitting,
                    singleLine = true,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DfTextField(
                    value = form.neighborhood,
                    onValueChange = { onFormChange(form.copy(neighborhood = it)) },
                    label = "محله",
                    modifier = Modifier.weight(1f),
                    enabled = !isSubmitting,
                    singleLine = true,
                )
                DfTextField(
                    value = form.street,
                    onValueChange = { onFormChange(form.copy(street = it)) },
                    label = "خیابان",
                    placeholder = "نام خیابان",
                    modifier = Modifier.weight(1f),
                    enabled = !isSubmitting,
                    singleLine = true,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DfTextField(
                    value = form.latitude,
                    onValueChange = { onFormChange(form.copy(latitude = it)) },
                    label = "عرض جغرافیایی",
                    modifier = Modifier.weight(1f),
                    enabled = !isSubmitting,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
                DfTextField(
                    value = form.longitude,
                    onValueChange = { onFormChange(form.copy(longitude = it)) },
                    label = "طول جغرافیایی",
                    modifier = Modifier.weight(1f),
                    enabled = !isSubmitting,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
            }
        }

        EditPremiumSection(title = "تصاویر") {
            Text(
                text = "لینک تصاویر دیوار را اضافه، حذف یا جابه‌جا کنید. اولین تصویر کاور است.",
                style = AppTypography.meta,
                color = DfThemeColors.textMuted(),
            )
            form.images.forEachIndexed { index, url ->
                ImageUrlRow(
                    index = index,
                    url = url,
                    isCover = index == 0,
                    canMoveUp = index > 0,
                    canMoveDown = index < form.images.lastIndex,
                    enabled = !isSubmitting,
                    onUrlChange = { updated ->
                        onFormChange(form.copy(images = form.images.toMutableList().also { it[index] = updated }))
                    },
                    onMoveUp = {
                        if (index > 0) {
                            val next = form.images.toMutableList()
                            val item = next.removeAt(index)
                            next.add(index - 1, item)
                            onFormChange(form.copy(images = next))
                        }
                    },
                    onMoveDown = {
                        if (index < form.images.lastIndex) {
                            val next = form.images.toMutableList()
                            val item = next.removeAt(index)
                            next.add(index + 1, item)
                            onFormChange(form.copy(images = next))
                        }
                    },
                    onRemove = {
                        onFormChange(form.copy(images = form.images.toMutableList().also { it.removeAt(index) }))
                    },
                )
            }
            DfSheetOptionRow(
                label = "افزودن لینک تصویر",
                selected = false,
                onClick = { onFormChange(form.copy(images = form.images + "")) },
                icon = DfIcons.Plus,
            )
        }

        EditPremiumSection(title = "توضیحات") {
            DfTextField(
                value = form.description,
                onValueChange = { onFormChange(form.copy(description = it)) },
                label = "توضیحات آگهی",
                placeholder = "متن کامل آگهی…",
                enabled = !isSubmitting,
                singleLine = false,
                minLines = 4,
            )
        }
    }
}

@Composable
private fun EditFieldLabel(text: String) {
    Text(
        text = text,
        style = AppTypography.labelSmall,
        fontWeight = FontWeight.SemiBold,
        color = DfThemeColors.textSecondary(),
    )
}

@Composable
private fun EditPremiumSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = FilingChrome.shape,
        color = FilingChrome.surface(),
        shadowElevation = FilingChrome.elevation,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            FilingSectionTitle(title = title)
            content()
        }
    }
}

@Composable
private fun AmenityTriRow(
    label: String,
    icon: ImageVector,
    value: Boolean?,
    onChange: (Boolean?) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = DfThemeColors.primary(),
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = label,
                style = AppTypography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = DfThemeColors.textPrimary(),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
            ChoiceChip(
                label = "دارد",
                selected = value == true,
                onClick = { onChange(true) },
                modifier = Modifier.weight(1f),
                selectedColor = DfThemeColors.success(),
                selectedBackground = DfThemeColors.successContainer(),
            )
            ChoiceChip(
                label = "ندارد",
                selected = value == false,
                onClick = { onChange(false) },
                modifier = Modifier.weight(1f),
                selectedColor = DfThemeColors.error(),
                selectedBackground = DfThemeColors.errorContainer(),
            )
            ChoiceChip(
                label = "نامشخص",
                selected = value == null,
                onClick = { onChange(null) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChoiceChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selectedColor: Color = DfThemeColors.primary(),
    selectedBackground: Color = DfThemeColors.primaryContainer(),
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = AppShapes.Chip,
        color = if (selected) {
            selectedBackground
        } else {
            DfThemeColors.surfaceVariant().copy(alpha = 0.42f)
        },
        shadowElevation = if (selected) 1.dp else 0.dp,
    ) {
        Text(
            text = label,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 9.dp, horizontal = 4.dp),
            style = AppTypography.labelSmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) selectedColor else DfThemeColors.textSecondary(),
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun ImageUrlRow(
    index: Int,
    url: String,
    isCover: Boolean,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    enabled: Boolean,
    onUrlChange: (String) -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onRemove: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = FilingChrome.shapeSmall,
        color = DfThemeColors.surfaceVariant().copy(alpha = 0.38f),
        shadowElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            DfTextField(
                value = url,
                onValueChange = onUrlChange,
                label = if (isCover) "کاور" else "تصویر ${index + 1}",
                enabled = enabled,
                singleLine = true,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                IconButton(onClick = onMoveUp, enabled = enabled && canMoveUp, modifier = Modifier.size(36.dp)) {
                    Icon(DfIcons.ChevronUp, contentDescription = "بالا", modifier = Modifier.size(16.dp))
                }
                IconButton(onClick = onMoveDown, enabled = enabled && canMoveDown, modifier = Modifier.size(36.dp)) {
                    Icon(DfIcons.ChevronDown, contentDescription = "پایین", modifier = Modifier.size(16.dp))
                }
                IconButton(onClick = onRemove, enabled = enabled, modifier = Modifier.size(36.dp)) {
                    Icon(
                        DfIcons.X,
                        contentDescription = "حذف",
                        tint = DfThemeColors.error(),
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun FeatureChoiceField(
    label: String,
    value: String,
    choices: List<String>,
    enabled: Boolean,
    onSelect: (String) -> Unit,
) {
    val unspecified = "نامشخص"
    val options = remember(choices, value) {
        buildList {
            add(unspecified)
            choices.filter { it.isNotBlank() && it != unspecified }.distinct().forEach { add(it) }
            if (value.isNotBlank() && value != unspecified && value !in this) {
                add(value)
            }
        }
    }
    DfDropdown(
        label = label,
        value = value.ifBlank { unspecified },
        options = options,
        enabled = enabled,
        onSelect = { selected -> onSelect(if (selected == unspecified) "" else selected) },
    )
}

private fun featureFieldIcon(field: ListingFeatureFieldDto): ImageVector {
    val key = field.key + field.groupTitle
    return when {
        "ساختمان" in key || "جهت" in key -> DfIcons.Building
        "کف" in key || "کابینت" in key || "آشپزخانه" in key -> DfIcons.LayoutGrid
        "سرمایش" in key -> DfIcons.Cloud
        "گرمایش" in key || "آب گرم" in key -> DfIcons.Zap
        "سند" in key || "مجوز" in key -> DfIcons.File
        "تعداد" in key -> DfIcons.List
        "سونا" in key || "جکوزی" in key -> DfIcons.Bath
        "نما" in key || "عرض" in key -> DfIcons.Ruler
        else -> DfIcons.CircleAlert
    }
}

private fun String.toTriBool(): Boolean? = when (trim()) {
    "دارد", "1", "true", "yes" -> true
    "ندارد", "0", "false", "no" -> false
    else -> null
}

private fun Boolean?.toTriPayload(): String = when (this) {
    true -> "دارد"
    false -> "ندارد"
    null -> ""
}
