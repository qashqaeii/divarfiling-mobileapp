package ir.divarfiling.mobile.feature.crm.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfJalaliDateField
import ir.divarfiling.mobile.core.design.components.DfDateTimePresets
import ir.divarfiling.mobile.core.design.components.DfSheetActions
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold
import ir.divarfiling.mobile.core.design.components.DfSheetSection
import ir.divarfiling.mobile.core.design.components.DfTextField
import ir.divarfiling.mobile.feature.ai.voice.VoiceTextField
import ir.divarfiling.mobile.core.util.PhoneNormalizer
import ir.divarfiling.mobile.feature.crm.ContactTypeVisuals
import ir.divarfiling.mobile.feature.crm.CrmConstants

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactQuickLeadSheet(
    name: String,
    phone: String,
    customerType: String,
    source: String,
    status: String = "جدید",
    priority: String = "متوسط",
    tags: String = "",
    notes: String,
    email: String = "",
    city: String = "",
    district: String = "",
    job: String = "",
    companyName: String = "",
    nationalId: String = "",
    leaseDeadline: String = "",
    gender: String = "male",
    money: ContactEditMoneyState = ContactEditMoneyState(),
    prefs: ContactEditPrefsState = ContactEditPrefsState(),
    builder: ContactEditBuilderState = ContactEditBuilderState(),
    matchingTolerancePercent: Int = 20,
    activeChannels: Set<String> = emptySet(),
    socialLinks: Map<String, String> = emptyMap(),
    catalogNeighborhoods: List<String> = emptyList(),
    catalogStreets: List<String> = emptyList(),
    isSubmitting: Boolean,
    onNameChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onCustomerTypeChange: (String) -> Unit,
    onSourceChange: (String) -> Unit,
    onStatusChange: (String) -> Unit = {},
    onPriorityChange: (String) -> Unit = {},
    onTagsChange: (String) -> Unit = {},
    onNotesChange: (String) -> Unit,
    onEmailChange: (String) -> Unit = {},
    onCityChange: (String) -> Unit = {},
    onDistrictChange: (String) -> Unit = {},
    onJobChange: (String) -> Unit = {},
    onCompanyNameChange: (String) -> Unit = {},
    onNationalIdChange: (String) -> Unit = {},
    onLeaseDeadlineChange: (String) -> Unit = {},
    onGenderChange: (String?) -> Unit = {},
    onBudgetMinChange: (String) -> Unit = {},
    onBudgetMaxChange: (String) -> Unit = {},
    onDepositMinChange: (String) -> Unit = {},
    onDepositMaxChange: (String) -> Unit = {},
    onRentMinChange: (String) -> Unit = {},
    onRentMaxChange: (String) -> Unit = {},
    onPropertyTypeChange: (String) -> Unit = {},
    onPropertyTypesChange: (List<String>) -> Unit = {},
    onRoomsChange: (String) -> Unit = {},
    onRoomsMinChange: (String) -> Unit = {},
    onRoomsMaxChange: (String) -> Unit = {},
    onMinAreaChange: (String) -> Unit = {},
    onMaxAreaChange: (String) -> Unit = {},
    onAreasChange: (String) -> Unit = {},
    onStreetsChange: (String) -> Unit = {},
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
    onMatchingToleranceChange: (Int) -> Unit = {},
    onToggleChannel: (String, Boolean) -> Unit = { _, _ -> },
    onSocialLinkChange: (String, String) -> Unit = { _, _ -> },
    onSubmit: () -> Unit,
    onDismiss: () -> Unit,
) {
    val selectedType = customerType.ifBlank { "سرنخ" }
    val typeVisual = ContactTypeVisuals.visualFor(selectedType)

    DfSheetScaffold(
        title = "مخاطب جدید",
        subtitle = "نقش، هویت و نیاز را در یک ثبت حرفه‌ای کامل کنید",
        sectionLabel = "CRM",
        icon = typeVisual.icon,
        iconContainerColor = typeVisual.container,
        iconTint = typeVisual.accent,
        bodyHeightFraction = 0.90f,
        onClose = onDismiss,
        footer = {
            DfSheetActions(
                primaryText = if (isSubmitting) "در حال ثبت…" else "ثبت مخاطب",
                onPrimary = onSubmit,
                primaryEnabled = !isSubmitting && name.isNotBlank() && phone.isNotBlank(),
                isSubmitting = isSubmitting,
                secondaryText = "انصراف",
                onSecondary = onDismiss,
            )
        },
    ) {
        ContactTypeSelectorSection(
            selectedType = selectedType,
            enabled = !isSubmitting,
            onTypeChange = onCustomerTypeChange,
        )

        DfSheetSection(
            title = "اطلاعات اصلی",
            subtitle = "نام، شماره تماس و مشخصات هویتی",
        ) {
            DfTextField(
                value = name,
                onValueChange = onNameChange,
                label = "نام و نام خانوادگی",
                enabled = !isSubmitting,
                singleLine = true,
                leadingIcon = {
                    Icon(
                        imageVector = DfIcons.User,
                        contentDescription = null,
                        tint = DfThemeColors.textMuted(),
                        modifier = Modifier.size(18.dp),
                    )
                },
            )
            DfTextField(
                value = phone,
                onValueChange = { onPhoneChange(PhoneNormalizer.normalize(it)) },
                label = "شماره موبایل اصلی",
                enabled = !isSubmitting,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                leadingIcon = {
                    Icon(
                        imageVector = DfIcons.Phone,
                        contentDescription = null,
                        tint = DfThemeColors.textMuted(),
                        modifier = Modifier.size(18.dp),
                    )
                },
            )
            ContactGenderSelectorSection(
                selectedGender = gender.ifBlank { "male" },
                customerType = selectedType,
                enabled = !isSubmitting,
                onGenderChange = onGenderChange,
                allowUnspecified = false,
                embedded = true,
            )
        }

        ContactCrmMetaFormSection(
            status = status,
            priority = priority,
            source = source.ifBlank { "موبایل" },
            tags = tags,
            enabled = !isSubmitting,
            allowEmptySource = false,
            onStatusChange = onStatusChange,
            onPriorityChange = onPriorityChange,
            onSourceChange = onSourceChange,
            onTagsChange = onTagsChange,
        )

        DfSheetSection(
            title = "مشخصات تکمیلی",
            subtitle = "شهر، شغل و اطلاعات اختیاری مخاطب",
        ) {
            DfTextField(
                value = email,
                onValueChange = onEmailChange,
                label = "ایمیل",
                placeholder = "اختیاری",
                enabled = !isSubmitting,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            ) {
                DfTextField(
                    value = city,
                    onValueChange = onCityChange,
                    label = "شهر",
                    placeholder = "اختیاری",
                    enabled = !isSubmitting,
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                DfTextField(
                    value = district,
                    onValueChange = onDistrictChange,
                    label = "منطقه",
                    placeholder = "اختیاری",
                    enabled = !isSubmitting,
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
            }
            DfTextField(
                value = job,
                onValueChange = onJobChange,
                label = "شغل",
                placeholder = "اختیاری",
                enabled = !isSubmitting,
                singleLine = true,
            )
            DfTextField(
                value = companyName,
                onValueChange = onCompanyNameChange,
                label = "نام شرکت",
                placeholder = "اختیاری",
                enabled = !isSubmitting,
                singleLine = true,
            )
            DfTextField(
                value = nationalId,
                onValueChange = onNationalIdChange,
                label = "کد ملی",
                placeholder = "اختیاری",
                enabled = !isSubmitting,
                singleLine = true,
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

        DfSheetSection(
            title = "یادداشت و پیگیری",
            subtitle = "نکته کوتاه برای پیگیری بعدی",
        ) {
            VoiceTextField(
                value = notes,
                onValueChange = onNotesChange,
                label = "یادداشت",
                placeholder = "نیاز مشتری، زمان پیگیری و نکات مکالمه…",
                enabled = !isSubmitting,
                singleLine = false,
                minLines = 3,
                maxLines = 5,
            )
        }
    }
}
