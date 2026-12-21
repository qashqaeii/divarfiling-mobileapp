package ir.divarfiling.mobile.feature.crm.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfDateTimePresets
import ir.divarfiling.mobile.core.design.components.DfJalaliDateField
import ir.divarfiling.mobile.core.design.components.DfSheetActions
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold
import ir.divarfiling.mobile.core.design.components.DfSheetSection

import ir.divarfiling.mobile.core.design.components.DfTextField
import ir.divarfiling.mobile.feature.ai.voice.VoiceTextField
import ir.divarfiling.mobile.core.util.PhoneNormalizer
import ir.divarfiling.mobile.feature.crm.ContactTypeVisuals
import ir.divarfiling.mobile.feature.crm.CrmConstants

data class ContactEditMoneyState(
    val budgetMin: String = "",
    val budgetMax: String = "",
    val depositMin: String = "",
    val depositMax: String = "",
    val rentMin: String = "",
    val rentMax: String = "",
)

data class ContactEditPrefsState(
    val propertyType: String = "",
    val propertyTypes: List<String> = emptyList(),
    val rooms: String = "",
    val roomsMin: String = "",
    val roomsMax: String = "",
    val minArea: String = "",
    val maxArea: String = "",
    val areas: String = "",
    val streets: String = "",
    val city: String = "",
    val district: String = "",
    val yearMin: String = "",
    val yearMax: String = "",
    val floorMin: String = "",
    val floorMax: String = "",
    val wantParking: Boolean = false,
    val wantStorage: Boolean = false,
    val wantElevator: Boolean = false,
)

fun ContactEditPrefsState.withPropertyTypes(types: List<String>): ContactEditPrefsState {
    val normalized = types.map { it.trim() }.filter { it.isNotBlank() }.distinct()
    return copy(
        propertyTypes = normalized,
        propertyType = normalized.singleOrNull().orEmpty(),
    )
}

fun resolveContactPropertyTypes(
    propertyTypes: List<String>?,
    propertyType: String?,
): List<String> {
    val multi = propertyTypes.orEmpty().map { it.trim() }.filter { it.isNotBlank() }.distinct()
    if (multi.isNotEmpty()) return multi
    val legacy = propertyType.orEmpty().trim()
    if (legacy.isNotBlank() && legacy != "سایر") return listOf(legacy)
    return emptyList()
}

data class ContactEditBuilderState(
    val buyBudgetMin: String = "",
    val buyBudgetMax: String = "",
    val buyMinArea: String = "",
    val buyMaxArea: String = "",
    val buyAreas: String = "",
    val buyPropertyTypes: String = "ویلا, کلنگی, زمین",
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactEditSheet(
    name: String,
    phone: String,
    phoneAlt: String = "",
    email: String = "",
    job: String = "",
    gender: String? = null,
    companyName: String = "",
    nationalId: String = "",
    leaseDeadline: String = "",
    source: String = "",
    status: String,
    customerType: String,
    priority: String,
    tags: String = "",
    matchingTolerancePercent: Int = 20,
    money: ContactEditMoneyState,
    prefs: ContactEditPrefsState,
    builder: ContactEditBuilderState = ContactEditBuilderState(),
    notes: String,
    activeChannels: Set<String> = emptySet(),
    socialLinks: Map<String, String> = emptyMap(),
    catalogNeighborhoods: List<String> = emptyList(),
    catalogStreets: List<String> = emptyList(),
    isSubmitting: Boolean,
    saveError: String? = null,
    statusEditable: Boolean = true,
    onNameChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onPhoneAltChange: (String) -> Unit = {},
    onEmailChange: (String) -> Unit = {},
    onJobChange: (String) -> Unit = {},
    onGenderChange: (String?) -> Unit = {},
    onCompanyNameChange: (String) -> Unit = {},
    onNationalIdChange: (String) -> Unit = {},
    onLeaseDeadlineChange: (String) -> Unit = {},
    onSourceChange: (String) -> Unit = {},
    onStatusChange: (String) -> Unit,
    onCustomerTypeChange: (String) -> Unit,
    onPriorityChange: (String) -> Unit,
    onTagsChange: (String) -> Unit = {},
    onMatchingToleranceChange: (Int) -> Unit = {},
    onBudgetMinChange: (String) -> Unit,
    onBudgetMaxChange: (String) -> Unit,
    onDepositMinChange: (String) -> Unit,
    onDepositMaxChange: (String) -> Unit,
    onRentMinChange: (String) -> Unit,
    onRentMaxChange: (String) -> Unit,
    onPropertyTypeChange: (String) -> Unit,
    onPropertyTypesChange: (List<String>) -> Unit = {},
    onRoomsChange: (String) -> Unit,
    onRoomsMinChange: (String) -> Unit = {},
    onRoomsMaxChange: (String) -> Unit = {},
    onMinAreaChange: (String) -> Unit,
    onMaxAreaChange: (String) -> Unit,
    onAreasChange: (String) -> Unit,
    onStreetsChange: (String) -> Unit = {},
    onCityChange: (String) -> Unit = {},
    onDistrictChange: (String) -> Unit = {},
    onYearMinChange: (String) -> Unit = {},
    onYearMaxChange: (String) -> Unit = {},
    onFloorMinChange: (String) -> Unit = {},
    onFloorMaxChange: (String) -> Unit = {},
    onWantParkingChange: (Boolean) -> Unit = {},
    onWantStorageChange: (Boolean) -> Unit = {},
    onWantElevatorChange: (Boolean) -> Unit = {},
    onBuilderBuyBudgetMinChange: (String) -> Unit = {},
    onBuilderBuyBudgetMaxChange: (String) -> Unit = {},
    onBuilderBuyMinAreaChange: (String) -> Unit = {},
    onBuilderBuyMaxAreaChange: (String) -> Unit = {},
    onBuilderBuyAreasChange: (String) -> Unit = {},
    onBuilderBuyTypesChange: (String) -> Unit = {},
    onToggleChannel: (String, Boolean) -> Unit = { _, _ -> },
    onSocialLinkChange: (String, String) -> Unit = { _, _ -> },
    onNotesChange: (String) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
) {
    val selectedType = customerType.ifBlank { "سرنخ" }
    val typeVisual = ContactTypeVisuals.visualFor(selectedType)
    val hasRequiredContactInfo = name.isNotBlank() && phone.isNotBlank()

    DfSheetScaffold(
        title = "ویرایش مخاطب",
        subtitle = "اطلاعات تماس و نیاز ملکی",
        icon = typeVisual.icon,
        iconContainerColor = typeVisual.container,
        iconTint = typeVisual.accent,
        bodyHeightFraction = 0.92f,
        compactContent = true,
        onClose = onDismiss,
        footer = {
            androidx.compose.foundation.layout.Column {
                if (!saveError.isNullOrBlank()) {
                    Text(
                        text = saveError,
                        color = DfThemeColors.error(),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                DfSheetActions(
                primaryText = if (isSubmitting) "در حال ذخیره…" else "ذخیره تغییرات",
                onPrimary = onSave,
                primaryEnabled = !isSubmitting && hasRequiredContactInfo,
                isSubmitting = isSubmitting,
                secondaryText = "انصراف",
                onSecondary = onDismiss,
                )
            }
        },
    ) {
        ContactTypeSelectorSection(
            selectedType = selectedType,
            enabled = !isSubmitting,
            onTypeChange = onCustomerTypeChange,
        )

        DfSheetSection(
            title = "اطلاعات اصلی",
            subtitle = "فیلدهای ستاره‌دار الزامی‌اند",
        ) {
            DfTextField(
                value = name,
                onValueChange = onNameChange,
                label = "نام و نام خانوادگی *",
                singleLine = true,
                enabled = !isSubmitting,
                leadingIcon = {
                    Icon(DfIcons.User, contentDescription = null, tint = DfThemeColors.textMuted())
                },
            )
            DfTextField(
                value = phone,
                onValueChange = { onPhoneChange(PhoneNormalizer.normalize(it)) },
                label = "شماره موبایل اصلی *",
                singleLine = true,
                enabled = !isSubmitting,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                leadingIcon = {
                    Icon(DfIcons.Phone, contentDescription = null, tint = DfThemeColors.textMuted())
                },
            )
            ContactGenderSelectorSection(
                selectedGender = gender,
                customerType = selectedType,
                enabled = !isSubmitting,
                onGenderChange = onGenderChange,
                embedded = true,
            )
            DfTextField(
                value = phoneAlt,
                onValueChange = { onPhoneAltChange(PhoneNormalizer.normalize(it)) },
                label = "شماره تماس دوم",
                singleLine = true,
                placeholder = "اختیاری",
                enabled = !isSubmitting,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            )
        }

        CrmCompactFormSection(
            title = "مشخصات تکمیلی",
            subtitle = "شهر، شغل و اطلاعات اختیاری مخاطب",
        ) {
            DfTextField(
                value = email,
                onValueChange = onEmailChange,
                label = "ایمیل",
                singleLine = true,
                placeholder = "اختیاری",
                enabled = !isSubmitting,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            ) {
                DfTextField(
                    value = prefs.city,
                    onValueChange = onCityChange,
                    label = "شهر",
                    singleLine = true,
                    placeholder = "اختیاری",
                    modifier = Modifier.weight(1f),
                    enabled = !isSubmitting,
                )
                DfTextField(
                    value = prefs.district,
                    onValueChange = onDistrictChange,
                    label = "منطقه",
                    singleLine = true,
                    placeholder = "اختیاری",
                    modifier = Modifier.weight(1f),
                    enabled = !isSubmitting,
                )
            }
            DfTextField(
                value = job,
                onValueChange = onJobChange,
                label = "شغل",
                    singleLine = true,
                placeholder = "اختیاری",
                enabled = !isSubmitting,
            )
            DfTextField(
                value = companyName,
                onValueChange = onCompanyNameChange,
                label = "نام شرکت",
                    singleLine = true,
                placeholder = "اختیاری",
                enabled = !isSubmitting,
            )
            DfTextField(
                value = nationalId,
                onValueChange = onNationalIdChange,
                label = "کد ملی",
                    singleLine = true,
                placeholder = "اختیاری",
                enabled = !isSubmitting,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            )
            if (CrmConstants.showsLeaseDeadline(selectedType)) {
                DfJalaliDateField(
                    value = leaseDeadline,
                    onValueChange = onLeaseDeadlineChange,
                    label = "مهلت اجاره",
                    placeholder = "اختیاری — تقویم شمسی",
                    hint = "تاریخ پایان قرارداد اجاره مورد نظر",
                    enabled = !isSubmitting,
                    presets = DfDateTimePresets.leaseDeadlineShortcuts(),
                )
            }
        }

        ContactCrmMetaFormSection(
            status = status,
            priority = priority,
            source = source,
            tags = tags,
            enabled = !isSubmitting,
            statusEditable = statusEditable,
            allowEmptySource = true,
            onStatusChange = onStatusChange,
            onPriorityChange = onPriorityChange,
            onSourceChange = onSourceChange,
            onTagsChange = onTagsChange,
        )

        ContactMoneyFormSection(
            customerType = selectedType,
            money = money,
            builder = builder,
            enabled = !isSubmitting,
            onBudgetMinChange = onBudgetMinChange,
            onBudgetMaxChange = onBudgetMaxChange,
            onDepositMinChange = onDepositMinChange,
            onDepositMaxChange = onDepositMaxChange,
            onRentMinChange = onRentMinChange,
            onRentMaxChange = onRentMaxChange,
            onBuilderBuyBudgetMinChange = onBuilderBuyBudgetMinChange,
            onBuilderBuyBudgetMaxChange = onBuilderBuyBudgetMaxChange,
            onBuilderBuyMinAreaChange = onBuilderBuyMinAreaChange,
            onBuilderBuyMaxAreaChange = onBuilderBuyMaxAreaChange,
            onBuilderBuyAreasChange = onBuilderBuyAreasChange,
            onBuilderBuyTypesChange = onBuilderBuyTypesChange,
            catalogNeighborhoods = catalogNeighborhoods,
        )

        ContactPropertyPrefsFormSection(
            customerType = selectedType,
            prefs = prefs,
            matchingTolerancePercent = matchingTolerancePercent,
            enabled = !isSubmitting,
            onPropertyTypeChange = onPropertyTypeChange,
            onPropertyTypesChange = onPropertyTypesChange,
            onRoomsChange = onRoomsChange,
            onRoomsMinChange = onRoomsMinChange,
            onRoomsMaxChange = onRoomsMaxChange,
            onMinAreaChange = onMinAreaChange,
            onMaxAreaChange = onMaxAreaChange,
            onAreasChange = onAreasChange,
            onStreetsChange = onStreetsChange,
            onYearMinChange = onYearMinChange,
            onYearMaxChange = onYearMaxChange,
            onFloorMinChange = onFloorMinChange,
            onFloorMaxChange = onFloorMaxChange,
            onWantParkingChange = onWantParkingChange,
            onWantStorageChange = onWantStorageChange,
            onWantElevatorChange = onWantElevatorChange,
            onMatchingToleranceChange = onMatchingToleranceChange,
            catalogNeighborhoods = catalogNeighborhoods,
            catalogStreets = catalogStreets,
        )

        ContactChannelsFormSection(
            phone = phone,
            activeChannels = activeChannels,
            socialLinks = socialLinks,
            enabled = !isSubmitting,
            onToggleChannel = onToggleChannel,
            onSocialLinkChange = onSocialLinkChange,
        )

        CrmCompactFormSection(
            title = "یادداشت و پیگیری",
            subtitle = "نکات مذاکره و محدودیت‌ها فقط برای تیم",
        ) {
            VoiceTextField(
                value = notes,
                onValueChange = onNotesChange,
                label = "یادداشت",
                placeholder = "نیازها، محدودیت‌ها، زمان‌بندی بازدید، نکات مذاکره…",
                enabled = !isSubmitting,
                singleLine = false,
                minLines = 3,
                maxLines = 6,
            )
        }
    }
}
