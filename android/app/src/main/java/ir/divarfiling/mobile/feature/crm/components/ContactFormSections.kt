package ir.divarfiling.mobile.feature.crm.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfColors
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfFilterChipRow
import ir.divarfiling.mobile.core.design.components.DfFilterOption
import ir.divarfiling.mobile.core.design.components.DfMoneyField
import ir.divarfiling.mobile.core.design.components.DfSheetSection
import ir.divarfiling.mobile.core.util.PhoneNormalizer
import ir.divarfiling.mobile.feature.crm.ContactTypeVisuals
import ir.divarfiling.mobile.feature.crm.CrmConstants
import ir.divarfiling.mobile.feature.crm.CrmContactChannels
import ir.divarfiling.mobile.feature.ai.voice.VoiceTextField
import ir.divarfiling.mobile.feature.crm.CrmTypeProfiles
import ir.divarfiling.mobile.feature.filing.components.FilingChrome

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ContactTypeSelectorSection(
    selectedType: String,
    enabled: Boolean,
    onTypeChange: (String) -> Unit,
) {
    val type = selectedType.ifBlank { "سرنخ" }
    val selectedVisual = ContactTypeVisuals.visualFor(type)

    DfSheetSection(title = "نوع مخاطب", subtitle = "نقش مخاطب را برای نمایش اطلاعات مرتبط انتخاب کنید") {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            CrmConstants.CUSTOMER_TYPES.forEach { customerType ->
                val visual = ContactTypeVisuals.visualFor(customerType)
                val selected = type == customerType
                Surface(
                    onClick = { onTypeChange(customerType) },
                    enabled = enabled,
                    shape = AppShapes.Chip,
                    color = if (selected) {
                        visual.container.copy(alpha = 0.72f)
                    } else {
                        DfThemeColors.surfaceVariant().copy(alpha = 0.48f)
                    },
                    shadowElevation = 0.dp,
                    border = if (selected) {
                        BorderStroke(0.7.dp, visual.accent.copy(alpha = 0.20f))
                    } else {
                        null
                    },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = visual.icon,
                            contentDescription = null,
                            tint = if (selected) visual.accent else DfThemeColors.textMuted(),
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = customerType,
                            style = AppTypography.labelSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) visual.accent else DfThemeColors.textSecondary(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ContactMoneyFormSection(
    customerType: String,
    money: ContactEditMoneyState,
    builder: ContactEditBuilderState,
    enabled: Boolean,
    onBudgetMinChange: (String) -> Unit,
    onBudgetMaxChange: (String) -> Unit,
    onDepositMinChange: (String) -> Unit,
    onDepositMaxChange: (String) -> Unit,
    onRentMinChange: (String) -> Unit,
    onRentMaxChange: (String) -> Unit,
    onBuilderBuyBudgetMinChange: (String) -> Unit,
    onBuilderBuyBudgetMaxChange: (String) -> Unit,
    onBuilderBuyMinAreaChange: (String) -> Unit,
    onBuilderBuyMaxAreaChange: (String) -> Unit,
    onBuilderBuyAreasChange: (String) -> Unit,
    onBuilderBuyTypesChange: (String) -> Unit,
    catalogNeighborhoods: List<String> = emptyList(),
) {
    val profile = CrmTypeProfiles.profileFor(customerType.ifBlank { "سرنخ" })
    val showBudget = CrmTypeProfiles.showsBudget(profile.moneyMode)
    val showRent = CrmTypeProfiles.showsRent(profile.moneyMode)
    val showBuilderBuy = CrmTypeProfiles.showsBuilderBuy(profile.moneyMode)

    if (showBudget || showRent) {
        DfSheetSection(title = if (showBuilderBuy) "خط فروش — آپارتمان" else "بودجه و مالی") {
            Text(
                text = profile.sectionHint,
                style = MaterialTheme.typography.bodySmall,
                color = DfThemeColors.textMuted(),
            )
            if (showBudget) {
                ContactMoneyRangeRow(
                    minValue = money.budgetMin,
                    maxValue = money.budgetMax,
                    minLabel = profile.budgetLabels.first,
                    maxLabel = profile.budgetLabels.second,
                    enabled = enabled,
                    money = true,
                    onMinChange = onBudgetMinChange,
                    onMaxChange = onBudgetMaxChange,
                )
            }
            if (showRent) {
                ContactMoneyRangeRow(
                    minValue = money.depositMin,
                    maxValue = money.depositMax,
                    minLabel = profile.depositLabels.first,
                    maxLabel = profile.depositLabels.second,
                    enabled = enabled,
                    money = true,
                    onMinChange = onDepositMinChange,
                    onMaxChange = onDepositMaxChange,
                )
                ContactMoneyRangeRow(
                    minValue = money.rentMin,
                    maxValue = money.rentMax,
                    minLabel = profile.rentLabels.first,
                    maxLabel = profile.rentLabels.second,
                    enabled = enabled,
                    money = true,
                    onMinChange = onRentMinChange,
                    onMaxChange = onRentMaxChange,
                )
            }
        }
    }

    if (showBuilderBuy) {
        DfSheetSection(title = "تأمین پروژه — خرید زمین و کلنگی") {
            Text(
                text = "بودجه و منطقه خرید ویلا، کلنگی و زمین برای توسعه پروژه",
                style = MaterialTheme.typography.bodySmall,
                color = DfThemeColors.textMuted(),
            )
            ContactMoneyRangeRow(
                minValue = builder.buyBudgetMin,
                maxValue = builder.buyBudgetMax,
                minLabel = "بودجه خرید از",
                maxLabel = "بودجه خرید تا",
                enabled = enabled,
                money = true,
                onMinChange = onBuilderBuyBudgetMinChange,
                onMaxChange = onBuilderBuyBudgetMaxChange,
            )
            ContactMoneyRangeRow(
                minValue = builder.buyMinArea,
                maxValue = builder.buyMaxArea,
                minLabel = "متراژ خرید از",
                maxLabel = "متراژ خرید تا",
                enabled = enabled,
                onMinChange = onBuilderBuyMinAreaChange,
                onMaxChange = onBuilderBuyMaxAreaChange,
            )
            ContactAreasPickerField(
                label = "محله‌های هدف خرید",
                value = builder.buyAreas,
                catalogNeighborhoods = catalogNeighborhoods,
                enabled = enabled,
                onValueChange = onBuilderBuyAreasChange,
            )
            OutlinedTextField(
                value = builder.buyPropertyTypes,
                onValueChange = onBuilderBuyTypesChange,
                label = { Text("انواع ملک هدف خرید") },
                modifier = Modifier.fillMaxWidth(),
                enabled = enabled,
                placeholder = { Text("ویلا, کلنگی, زمین") },
            )
        }
    }
}

@Composable
fun ContactPropertyPrefsFormSection(
    customerType: String,
    prefs: ContactEditPrefsState,
    matchingTolerancePercent: Int,
    enabled: Boolean,
    onPropertyTypeChange: (String) -> Unit = {},
    onPropertyTypesChange: (List<String>) -> Unit = {},
    onRoomsChange: (String) -> Unit,
    onRoomsMinChange: (String) -> Unit,
    onRoomsMaxChange: (String) -> Unit,
    onMinAreaChange: (String) -> Unit,
    onMaxAreaChange: (String) -> Unit,
    onAreasChange: (String) -> Unit,
    onStreetsChange: (String) -> Unit = {},
    onYearMinChange: (String) -> Unit,
    onYearMaxChange: (String) -> Unit,
    onFloorMinChange: (String) -> Unit,
    onFloorMaxChange: (String) -> Unit,
    onWantParkingChange: (Boolean) -> Unit,
    onWantStorageChange: (Boolean) -> Unit,
    onWantElevatorChange: (Boolean) -> Unit,
    onMatchingToleranceChange: (Int) -> Unit,
    catalogNeighborhoods: List<String> = emptyList(),
    catalogStreets: List<String> = emptyList(),
) {
    val showBuilderBuy = CrmTypeProfiles.showsBuilderBuy(
        CrmTypeProfiles.profileFor(customerType).moneyMode,
    )
    val matchEligible = CrmConstants.isMatchEligible(customerType)
    val selectedTypes = prefs.propertyTypes.ifEmpty {
        listOfNotNull(prefs.propertyType.takeIf { it.isNotBlank() })
    }
    val landLike = selectedTypes.isNotEmpty() && selectedTypes.all { it in setOf("زمین", "کلنگی") }

    DfSheetSection(
        title = if (showBuilderBuy) "ترجیحات — واحد فروش" else "ترجیحات ملک",
        subtitle = "نوع ملک، متراژ و اولویت محله (پیشنهادها را محدود نمی‌کند)",
    ) {
        ContactPropertyTypesMultiSelect(
            selected = selectedTypes,
            enabled = enabled,
            // The multi-select callback is the single source of truth. The legacy
            // single-value callback would clear the list when 2+ types are selected.
            onChange = onPropertyTypesChange,
        )

        // ترتیب دقیقاً مطابق Django: اتاق → متراژ → سال ساخت → طبقه → محله → خیابان
        if (!landLike) {
            ContactMoneyRangeRow(
                minValue = prefs.roomsMin,
                maxValue = prefs.roomsMax,
                minLabel = "اتاق از",
                maxLabel = "اتاق تا",
                enabled = enabled,
                onMinChange = onRoomsMinChange,
                onMaxChange = onRoomsMaxChange,
            )
        }

        ContactMoneyRangeRow(
            minValue = prefs.minArea,
            maxValue = prefs.maxArea,
            minLabel = "متراژ از",
            maxLabel = "متراژ تا",
            enabled = enabled,
            onMinChange = onMinAreaChange,
            onMaxChange = onMaxAreaChange,
        )

        if (!landLike) {
            ContactMoneyRangeRow(
                minValue = prefs.yearMin,
                maxValue = prefs.yearMax,
                minLabel = "سال ساخت از",
                maxLabel = "سال ساخت تا",
                enabled = enabled,
                onMinChange = onYearMinChange,
                onMaxChange = onYearMaxChange,
            )
            ContactMoneyRangeRow(
                minValue = prefs.floorMin,
                maxValue = prefs.floorMax,
                minLabel = "طبقه از",
                maxLabel = "طبقه تا",
                enabled = enabled,
                onMinChange = onFloorMinChange,
                onMaxChange = onFloorMaxChange,
            )
        }

        ContactAreasPickerField(
            label = if (showBuilderBuy) "محله‌های فروش / پروژه" else "اولویت محله‌ها / مناطق",
            value = prefs.areas,
            catalogNeighborhoods = catalogNeighborhoods,
            enabled = enabled,
            onValueChange = onAreasChange,
        )

        ContactStreetsPickerField(
            label = "اولویت خیابان‌ها",
            value = prefs.streets,
            catalogStreets = catalogStreets,
            enabled = enabled,
            onValueChange = onStreetsChange,
        )

        if (!landLike) {
            Text(
                text = "امکانات ضروری",
                style = AppTypography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = DfThemeColors.textPrimary(),
            )
            Text(
                text = "فقط مواردی که حتماً باید داشته باشد را تیک بزنید",
                style = AppTypography.labelSmall,
                color = DfThemeColors.textMuted(),
            )
            ContactAmenityToggleRow("پارکینگ", prefs.wantParking, enabled, onWantParkingChange)
            ContactAmenityToggleRow("انباری", prefs.wantStorage, enabled, onWantStorageChange)
            ContactAmenityToggleRow("آسانسور", prefs.wantElevator, enabled, onWantElevatorChange)
        }
    }

    if (matchEligible) {
        DfSheetSection(title = "تنظیمات تطبیق هوشمند") {
            ContactMatchingToleranceSlider(
                value = matchingTolerancePercent,
                enabled = enabled,
                onValueChange = onMatchingToleranceChange,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ContactChannelsFormSection(
    phone: String,
    activeChannels: Set<String>,
    socialLinks: Map<String, String>,
    enabled: Boolean,
    onToggleChannel: (String, Boolean) -> Unit,
    onSocialLinkChange: (String, String) -> Unit,
) {
    val phoneReady = CrmContactChannels.phoneReady(phone)
    val normalizedPhone = PhoneNormalizer.normalize(phone)

    DfSheetSection(title = "راه‌های ارتباطی") {
        Text(
            text = "روش‌هایی که می‌توانید با این مخاطب در ارتباط باشید",
            style = MaterialTheme.typography.bodySmall,
            color = DfThemeColors.textMuted(),
        )
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            CrmContactChannels.builtinChannels.forEach { channel ->
                val active = channel.key in activeChannels
                ContactChannelToggleRow(
                    label = channel.label,
                    icon = channel.icon,
                    accent = channel.accent,
                    checked = active,
                    enabled = enabled && (!channel.usesPhone || phoneReady),
                    hint = if (channel.usesPhone) "از شماره موبایل" else null,
                    onCheckedChange = { onToggleChannel(channel.key, it) },
                )
            }
        }
        if (!phoneReady) {
            Text(
                text = "شماره موبایل را وارد کنید تا واتساپ، پیامک و تماس فعال شوند.",
                style = MaterialTheme.typography.bodySmall,
                color = DfThemeColors.textMuted(),
            )
        }
    }

    DfSheetSection(title = "پیام‌رسان‌ها و شبکه‌های اجتماعی") {
        Text(
            text = "برای تلگرام، بله و… از شماره موبایل استفاده می‌شود؛ اینستاگرام نیاز به آیدی دارد.",
            style = MaterialTheme.typography.bodySmall,
            color = DfThemeColors.textMuted(),
        )
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            CrmContactChannels.socialNetworks.forEach { network ->
                val active = network.key in activeChannels
                val linkValue = socialLinks[network.key].orEmpty()
                val usesPhone = CrmContactChannels.usesPhoneForSocialHandle(network.key)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = AppShapes.Card,
                    color = if (active) network.accent.copy(alpha = 0.08f) else DfThemeColors.surfaceVariant().copy(alpha = 0.55f),
                    border = BorderStroke(
                        0.7.dp,
                        if (active) network.accent.copy(alpha = 0.18f) else DfThemeColors.outlineSubtle().copy(alpha = 0.45f),
                    ),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = network.icon,
                                    contentDescription = null,
                                    tint = network.accent,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = network.label,
                                    style = AppTypography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                            Switch(
                                checked = active,
                                onCheckedChange = {
                                    onToggleChannel(network.key, it)
                                    if (it && usesPhone && normalizedPhone.isNotBlank() && linkValue.isBlank()) {
                                        onSocialLinkChange(network.key, normalizedPhone)
                                    }
                                },
                                enabled = enabled && (!usesPhone || phoneReady || CrmContactChannels.requiresManualSocialHandle(network.key)),
                            )
                        }
                        AnimatedVisibility(
                            visible = active,
                            enter = expandVertically(),
                            exit = shrinkVertically(),
                        ) {
                            if (CrmContactChannels.requiresManualSocialHandle(network.key)) {
                                VoiceTextField(
                                    value = linkValue,
                                    onValueChange = { onSocialLinkChange(network.key, it) },
                                    label = "آیدی ${network.label}",
                                    placeholder = network.placeholder,
                                    enabled = enabled,
                                    singleLine = true,
                                )
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = if (normalizedPhone.isNotBlank()) {
                                            "شناسه: $normalizedPhone"
                                        } else {
                                            "پس از وارد کردن موبایل، شناسه خودکار ساخته می‌شود."
                                        },
                                        style = AppTypography.bodyDescription,
                                        color = DfThemeColors.textSecondary(),
                                    )
                                    VoiceTextField(
                                        value = linkValue,
                                        onValueChange = { onSocialLinkChange(network.key, it) },
                                        label = "شناسه سفارشی (اختیاری)",
                                        placeholder = network.placeholder,
                                        enabled = enabled && normalizedPhone.isNotBlank(),
                                        singleLine = true,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ContactChannelToggleRow(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: androidx.compose.ui.graphics.Color,
    checked: Boolean,
    enabled: Boolean,
    hint: String?,
    onCheckedChange: (Boolean) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = AppShapes.Card,
        color = if (checked) accent.copy(alpha = 0.08f) else DfThemeColors.surfaceVariant().copy(alpha = 0.55f),
        border = BorderStroke(
            0.7.dp,
            if (checked) accent.copy(alpha = 0.18f) else DfThemeColors.outlineSubtle().copy(alpha = 0.45f),
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (checked) accent else DfThemeColors.textMuted(),
                    modifier = Modifier.size(18.dp),
                )
                Column {
                    Text(
                        text = label,
                        style = AppTypography.labelLarge,
                        fontWeight = if (checked) FontWeight.SemiBold else FontWeight.Medium,
                    )
                    hint?.let {
                        Text(
                            text = it,
                            style = AppTypography.labelSmall,
                            color = DfThemeColors.textMuted(),
                        )
                    }
                }
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                enabled = enabled,
            )
        }
    }
}

@Composable
fun ContactMoneyRangeRow(
    minValue: String,
    maxValue: String,
    minLabel: String,
    maxLabel: String,
    enabled: Boolean,
    onMinChange: (String) -> Unit,
    onMaxChange: (String) -> Unit,
    money: Boolean = false,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (money) {
            DfMoneyField(
                value = minValue,
                onValueChange = onMinChange,
                label = minLabel,
                modifier = Modifier.weight(1f),
                enabled = enabled,
            )
            DfMoneyField(
                value = maxValue,
                onValueChange = onMaxChange,
                label = maxLabel,
                modifier = Modifier.weight(1f),
                enabled = enabled,
            )
        } else {
            OutlinedTextField(
                value = minValue,
                onValueChange = onMinChange,
                label = { Text(minLabel) },
                modifier = Modifier.weight(1f),
                shape = AppShapes.Field,
                singleLine = true,
                enabled = enabled,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                placeholder = { Text("از", color = DfThemeColors.textMuted()) },
            )
            OutlinedTextField(
                value = maxValue,
                onValueChange = onMaxChange,
                label = { Text(maxLabel) },
                modifier = Modifier.weight(1f),
                shape = AppShapes.Field,
                singleLine = true,
                enabled = enabled,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                placeholder = { Text("تا", color = DfThemeColors.textMuted()) },
            )
        }
    }
}

@Composable
fun ContactAmenityToggleRow(
    label: String,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Surface(
        onClick = { onCheckedChange(!checked) },
        enabled = enabled,
        modifier = Modifier.fillMaxWidth(),
        shape = AppShapes.Card,
        color = if (checked) DfThemeColors.primary().copy(alpha = 0.08f)
            else DfThemeColors.surfaceVariant().copy(alpha = 0.45f),
        border = BorderStroke(
            0.7.dp,
            if (checked) DfThemeColors.primary().copy(alpha = 0.18f)
            else DfThemeColors.outlineSubtle().copy(alpha = 0.45f),
        ),
        shadowElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = AppTypography.labelLarge,
                fontWeight = if (checked) FontWeight.SemiBold else FontWeight.Medium,
                color = if (checked) DfThemeColors.primary() else DfThemeColors.textSecondary(),
            )
            Surface(
                shape = CircleShape,
                color = if (checked) DfThemeColors.primary() else DfThemeColors.surface(),
                border = if (checked) null else BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
                modifier = Modifier.size(24.dp),
                shadowElevation = 0.dp,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (checked) {
                        Icon(
                            imageVector = DfIcons.Check,
                            contentDescription = null,
                            tint = androidx.compose.ui.graphics.Color.White,
                            modifier = Modifier.size(15.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ContactMatchingToleranceSlider(
    value: Int,
    enabled: Boolean,
    onValueChange: (Int) -> Unit,
) {
    val coerced = value.coerceIn(0, 50)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "انعطاف تطبیق",
                style = AppTypography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = DfThemeColors.textPrimary(),
            )
            Text(
                text = "$coerced٪",
                style = AppTypography.labelLarge,
                color = DfThemeColors.primary(),
                fontWeight = FontWeight.Bold,
            )
        }
        androidx.compose.material3.Slider(
            value = coerced.toFloat(),
            onValueChange = { onValueChange(it.toInt()) },
            valueRange = 0f..50f,
            steps = 9,
            enabled = enabled,
        )
        Text(
            text = "هرچه بیشتر باشد، پیشنهادهای بیشتری (با فاصله از معیارها) نمایش داده می‌شود.",
            style = AppTypography.labelSmall,
            color = DfThemeColors.textMuted(),
        )
    }
}

private fun contactPropertyTypeDisplayLabel(value: String): String = when (value) {
    "ویلا" -> "خانه و ویلا"
    else -> value
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ContactPropertyTypesMultiSelect(
    selected: List<String>,
    enabled: Boolean,
    onChange: (List<String>) -> Unit,
    modifier: Modifier = Modifier,
) {
    val selectedSet = selected.toSet()
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "نوع ملک",
                style = AppTypography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = DfThemeColors.textSecondary(),
            )
            Text(
                text = if (selected.isEmpty()) {
                    "چند انتخاب · خالی = همه"
                } else {
                    "${selected.size} مورد انتخاب‌شده"
                },
                style = AppTypography.meta,
                color = DfThemeColors.textMuted(),
            )
        }
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = FilingChrome.shapeSmall,
            color = DfThemeColors.surfaceVariant().copy(
                alpha = if (DfThemeColors.isDark()) 0.28f else 0.38f,
            ),
            shadowElevation = 0.dp,
        ) {
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CrmConstants.PROPERTY_TYPES.forEach { type ->
                    val isSelected = type in selectedSet
                    ContactPropertyTypeOption(
                        label = contactPropertyTypeDisplayLabel(type),
                        icon = PropertyFilters.propertyTypeIcon(type),
                        selected = isSelected,
                        enabled = enabled,
                        onClick = {
                            val next = selected.toMutableList()
                            if (isSelected) next.remove(type) else next.add(type)
                            onChange(next.distinct())
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun ContactPropertyTypeOption(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = AppShapes.Chip,
        color = if (selected) {
            DfThemeColors.primary().copy(alpha = 0.12f)
        } else {
            DfThemeColors.surface().copy(alpha = 0.72f)
        },
        shadowElevation = 0.dp,
        border = BorderStroke(
            0.7.dp,
            if (selected) DfThemeColors.primary().copy(alpha = 0.16f)
            else DfThemeColors.outlineSubtle().copy(alpha = 0.35f),
        ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = CircleShape,
                color = if (selected) {
                    DfThemeColors.primary().copy(alpha = 0.16f)
                } else {
                    DfThemeColors.surfaceVariant().copy(alpha = 0.55f)
                },
                modifier = Modifier.size(28.dp),
                shadowElevation = 0.dp,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (selected) DfThemeColors.primary() else DfThemeColors.textMuted(),
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
            Text(
                text = label,
                style = AppTypography.labelSmall,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) DfThemeColors.primary() else DfThemeColors.textSecondary(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Surface(
                shape = CircleShape,
                color = if (selected) DfThemeColors.primary() else androidx.compose.ui.graphics.Color.Transparent,
                border = if (selected) null else BorderStroke(0.7.dp, DfThemeColors.outlineSubtle().copy(alpha = 0.6f)),
                modifier = Modifier.size(18.dp),
                shadowElevation = 0.dp,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (selected) {
                        Icon(
                            imageVector = DfIcons.Check,
                            contentDescription = null,
                            tint = androidx.compose.ui.graphics.Color.White,
                            modifier = Modifier.size(11.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ContactGenderSelectorSection(
    selectedGender: String?,
    customerType: String,
    enabled: Boolean,
    onGenderChange: (String?) -> Unit,
    allowUnspecified: Boolean = true,
    embedded: Boolean = false,
) {
    if (customerType == "اشخاص حقوقی") return
    val selected = selectedGender.orEmpty().ifBlank {
        if (allowUnspecified) "" else "male"
    }
    val body: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (embedded) {
                Text(
                    text = "جنسیت",
                    style = AppTypography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = DfThemeColors.textSecondary(),
                )
            }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = AppShapes.Field,
                color = DfThemeColors.surfaceVariant().copy(
                    alpha = if (DfThemeColors.isDark()) 0.42f else 0.55f,
                ),
                shadowElevation = 0.dp,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    if (allowUnspecified) {
                        ContactGenderSegment(
                            label = "نامشخص",
                            selected = selected.isBlank(),
                            enabled = enabled,
                            accent = DfThemeColors.textSecondary(),
                            onClick = { onGenderChange(null) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    ContactGenderSegment(
                        label = "آقا",
                        selected = selected == "male",
                        enabled = enabled,
                        accent = DfThemeColors.primary(),
                        onClick = { onGenderChange("male") },
                        modifier = Modifier.weight(1f),
                    )
                    ContactGenderSegment(
                        label = "خانم",
                        selected = selected == "female",
                        enabled = enabled,
                        accent = DfColors.Purple,
                        onClick = { onGenderChange("female") },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
    if (embedded) {
        body()
    } else {
        DfSheetSection(
            title = "جنسیت",
            subtitle = if (allowUnspecified) null else "پیش‌فرض: آقا",
        ) {
            body()
        }
    }
}

@Composable
private fun ContactGenderSegment(
    label: String,
    selected: Boolean,
    enabled: Boolean,
    accent: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        shape = AppShapes.Chip,
        color = if (selected) accent.copy(alpha = 0.10f) else DfThemeColors.surface().copy(alpha = 0f),
        shadowElevation = 0.dp,
        border = if (selected) BorderStroke(0.7.dp, accent.copy(alpha = 0.18f)) else null,
    ) {
        Text(
            text = label,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 4.dp),
            style = AppTypography.labelSmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) accent else DfThemeColors.textSecondary(),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            maxLines = 1,
        )
    }
}
