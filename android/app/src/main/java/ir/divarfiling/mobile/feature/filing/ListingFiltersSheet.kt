package ir.divarfiling.mobile.feature.filing

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.FormatUtils
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfFilterChipRow
import ir.divarfiling.mobile.core.design.components.DfFilterOption
import ir.divarfiling.mobile.core.design.components.DfModalBottomSheet
import ir.divarfiling.mobile.core.design.components.DfPrimaryButton
import ir.divarfiling.mobile.core.design.components.DfSecondaryButton
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold
import ir.divarfiling.mobile.core.design.components.DfAdaptiveFieldRow
import ir.divarfiling.mobile.core.design.components.DfGlassTextButton
import ir.divarfiling.mobile.core.design.components.DfTextField
import ir.divarfiling.mobile.core.design.components.DfMoneyField
import ir.divarfiling.mobile.feature.filing.components.FilingChrome

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListingFiltersSheet(
    visible: Boolean,
    state: ListingFilterState,
    neighborhoods: List<String> = emptyList(),
    onDismiss: () -> Unit,
    onApply: (ListingFilterState) -> Unit,
    onClear: () -> Unit,
    onSaveFilter: ((ListingFilterState) -> Unit)? = null,
    savedFiltersContent: (@Composable () -> Unit)? = null,
    showStreetFilter: Boolean = false,
    streets: List<String>? = null,
    streetCounts: Map<String, Int> = emptyMap(),
    locationLoading: Boolean = false,
    onRetryLocations: (() -> Unit)? = null,
    financialMode: ListingFinancialMode = ListingFinancialMode.Mixed,
) {
    if (!visible) return

    var draft by remember(visible, state) { mutableStateOf(state) }
    var expandedSection by remember(visible) { mutableStateOf<String?>(null) }
    var priceMinText by remember(visible, state.priceMin) {
        mutableStateOf(state.priceMin?.toString().orEmpty())
    }
    var priceMaxText by remember(visible, state.priceMax) {
        mutableStateOf(state.priceMax?.toString().orEmpty())
    }
    var depositMinText by remember(visible, state.depositMin) { mutableStateOf(state.depositMin?.toString().orEmpty()) }
    var depositMaxText by remember(visible, state.depositMax) { mutableStateOf(state.depositMax?.toString().orEmpty()) }
    var rentMinText by remember(visible, state.rentMin) { mutableStateOf(state.rentMin?.toString().orEmpty()) }
    var rentMaxText by remember(visible, state.rentMax) { mutableStateOf(state.rentMax?.toString().orEmpty()) }
    var areaMinText by remember(visible, state.areaMin) {
        mutableStateOf(state.areaMin?.toString().orEmpty())
    }
    var areaMaxText by remember(visible, state.areaMax) {
        mutableStateOf(state.areaMax?.toString().orEmpty())
    }
    var yearMinText by remember(visible, state.yearMin) {
        mutableStateOf(state.yearMin?.toString().orEmpty())
    }
    var yearMaxText by remember(visible, state.yearMax) {
        mutableStateOf(state.yearMax?.toString().orEmpty())
    }

    fun parseInt(raw: String): Int? =
        FormatUtils.parseLocalizedLong(raw)?.takeIf { it <= Int.MAX_VALUE }?.toInt()

    fun syncNumericDraft(): ListingFilterState = draft.copy(
        priceMin = if (financialMode != ListingFinancialMode.Rent) FormatUtils.parseLocalizedLong(priceMinText) else null,
        priceMax = if (financialMode != ListingFinancialMode.Rent) FormatUtils.parseLocalizedLong(priceMaxText) else null,
        depositMin = if (financialMode != ListingFinancialMode.Sale) FormatUtils.parseLocalizedLong(depositMinText) else null,
        depositMax = if (financialMode != ListingFinancialMode.Sale) FormatUtils.parseLocalizedLong(depositMaxText) else null,
        rentMin = if (financialMode != ListingFinancialMode.Sale) FormatUtils.parseLocalizedLong(rentMinText) else null,
        rentMax = if (financialMode != ListingFinancialMode.Sale) FormatUtils.parseLocalizedLong(rentMaxText) else null,
        unique = false,
        areaMin = parseInt(areaMinText),
        areaMax = parseInt(areaMaxText),
        yearMin = parseInt(yearMinText),
        yearMax = parseInt(yearMaxText),
    )

    val numeric = syncNumericDraft()
    val numericInputsValid = listOf(
        (if (financialMode != ListingFinancialMode.Rent) priceMinText else "") to numeric.priceMin,
        (if (financialMode != ListingFinancialMode.Rent) priceMaxText else "") to numeric.priceMax,
        (if (financialMode != ListingFinancialMode.Sale) depositMinText else "") to numeric.depositMin,
        (if (financialMode != ListingFinancialMode.Sale) depositMaxText else "") to numeric.depositMax,
        (if (financialMode != ListingFinancialMode.Sale) rentMinText else "") to numeric.rentMin,
        (if (financialMode != ListingFinancialMode.Sale) rentMaxText else "") to numeric.rentMax,
        areaMinText to numeric.areaMin,
        areaMaxText to numeric.areaMax,
        yearMinText to numeric.yearMin,
        yearMaxText to numeric.yearMax,
    ).all { (raw, parsed) -> raw.isBlank() || parsed != null }
    val rangesValid = (numeric.priceMin == null || numeric.priceMax == null ||
        numeric.priceMin <= numeric.priceMax) &&
        (numeric.depositMin == null || numeric.depositMax == null || numeric.depositMin <= numeric.depositMax) &&
        (numeric.rentMin == null || numeric.rentMax == null || numeric.rentMin <= numeric.rentMax) &&
        (numeric.areaMin == null || numeric.areaMax == null || numeric.areaMin <= numeric.areaMax) &&
        (numeric.yearMin == null || numeric.yearMax == null || numeric.yearMin <= numeric.yearMax)
    val canApply = numericInputsValid && rangesValid
    val draftActiveCount = numeric.activeCount(includeSort = true)

    DfModalBottomSheet(onDismissRequest = onDismiss) {
        DfSheetScaffold(
            title = "فیلتر حرفه‌ای",
            subtitle = if (draftActiveCount > 0) {
                "${DateUtils.toPersianDigits(draftActiveCount.toString())} معیار فعال · موقعیت، امکانات، آگهی‌دهنده و ارزش"
            } else {
                "موقعیت، امکانات، آگهی‌دهنده، ارزش و مرتب‌سازی"
            },
            sectionLabel = "فایلینگ",
            icon = DfIcons.SlidersHorizontal,
            onClose = onDismiss,
            bodyHeightFraction = 0.84f,
            compactContent = true,
            footer = {
                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                    if (onSaveFilter != null) {
                        DfGlassTextButton(
                            text = "ذخیره این فیلتر برای استفاده مجدد",
                            onClick = { onSaveFilter(numeric) },
                            enabled = canApply,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    DfAdaptiveFieldRow {
                        DfSecondaryButton(
                            text = "پاک کردن",
                            onClick = {
                                draft = ListingFilterState()
                                expandedSection = null
                                priceMinText = ""
                                priceMaxText = ""
                                depositMinText = ""
                                depositMaxText = ""
                                rentMinText = ""
                                rentMaxText = ""
                                areaMinText = ""
                                areaMaxText = ""
                                yearMinText = ""
                                yearMaxText = ""
                                onClear()
                            },
                            modifier = Modifier.weight(1f),
                        )
                        DfPrimaryButton(
                            text = if (draftActiveCount > 0) {
                                "اعمال (${DateUtils.toPersianDigits(draftActiveCount.toString())})"
                            } else {
                                "اعمال فیلتر"
                            },
                            onClick = {
                                if (canApply) {
                                    onApply(numeric)
                                    onDismiss()
                                }
                            },
                            enabled = canApply,
                            modifier = Modifier.weight(1.15f),
                        )
                    }
                }
            },
        ) {
            savedFiltersContent?.invoke()
            if (!canApply) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = DfThemeColors.warningContainer(),
                    shape = ir.divarfiling.mobile.core.design.AppShapes.CardSmall,
                ) {
                    Text(
                        "محدوده‌های عددی را بررسی کنید؛ حداقل نباید از حداکثر بیشتر باشد.",
                        modifier = Modifier.padding(AppSpacing.md),
                        style = AppTypography.bodyDescription,
                        color = DfThemeColors.textPrimary(),
                    )
                }
            }
            if (draftActiveCount > 0) {
                FilterActiveSummary(
                    count = draftActiveCount,
                    onClear = {
                        draft = ListingFilterState()
                        expandedSection = null
                        priceMinText = ""
                        priceMaxText = ""
                                depositMinText = ""
                                depositMaxText = ""
                                rentMinText = ""
                                rentMaxText = ""
                        areaMinText = ""
                        areaMaxText = ""
                        yearMinText = ""
                        yearMaxText = ""
                    },
                )
            }

            FilterPremiumSection(
                title = "مرتب‌سازی",
                subtitle = "ترتیب نمایش نتایج در لیست",
            ) {
                ListingSortDropdown(
                    selected = draft.sort,
                    expanded = expandedSection == "sort",
                    onToggle = { expandedSection = if (expandedSection == "sort") null else "sort" },
                    onSelect = {
                        draft = draft.copy(sort = it)
                        expandedSection = null
                    },
                )
            }

            FilterPremiumSection(
                title = "فیلترهای سریع",
                subtitle = "امکان انتخاب هم‌زمان چند معیار",
            ) {
                ListingQuickFiltersDropdown(
                    state = draft,
                    expanded = expandedSection == "quick",
                    onToggle = { expandedSection = if (expandedSection == "quick") null else "quick" },
                    onChange = { draft = it },
                    onDone = { expandedSection = null },
                )
            }

            FilterPremiumSection(
                title = "موقعیت ملک",
                subtitle = if (showStreetFilter) "محله و خیابان را جداگانه یا هم‌زمان انتخاب کنید" else "محله مورد نظر را انتخاب کنید",
            ) {
                ListingLocationDropdown(
                    label = "محله",
                    value = draft.neighborhood,
                    options = neighborhoods,
                    expanded = expandedSection == "neighborhood",
                    onToggle = { expandedSection = if (expandedSection == "neighborhood") null else "neighborhood" },
                    onSelect = {
                        draft = draft.copy(neighborhood = it)
                        expandedSection = null
                    },
                    allowCustom = true,
                )
                if (showStreetFilter || draft.street.isNotBlank()) {
                    ListingLocationDropdown(
                        label = "خیابان",
                        value = draft.street,
                        options = streets.orEmpty(),
                        counts = streetCounts,
                        expanded = expandedSection == "street",
                        onToggle = { expandedSection = if (expandedSection == "street") null else "street" },
                        onSelect = {
                            draft = draft.copy(street = it)
                            expandedSection = null
                        },
                        allowCustom = !showStreetFilter || streets == null,
                        loading = locationLoading,
                        onRetry = onRetryLocations,
                        emptyMessage = if (streets == null && showStreetFilter) {
                            "دریافت خیابان‌ها ناموفق بود. دوباره تلاش کنید."
                        } else {
                            "خیابانی در اطلاعات این فایل ثبت نشده است."
                        },
                    )
                }
            }

            FilterPremiumSection(
                title = "جستجوی دقیق",
                subtitle = "شناسه، توضیحات و برچسب آگهی",
            ) {
                DfTextField(
                    value = draft.token,
                    onValueChange = { draft = draft.copy(token = it) },
                    label = "شناسه آگهی",
                    placeholder = "شناسه یا لینک آگهی دیوار",
                )
                DfTextField(
                    value = draft.description,
                    onValueChange = { draft = draft.copy(description = it) },
                    label = "توضیحات",
                    placeholder = "کلمه‌ای در توضیحات آگهی",
                )
                ListingSingleChoiceDropdown(
                    label = "برچسب", options = ListingTagOptions,
                    selected = draft.tag, icon = DfIcons.Tag,
                    expanded = expandedSection == "tag",
                    onToggle = { expandedSection = if (expandedSection == "tag") null else "tag" },
                    onSelect = { draft = draft.copy(tag = it); expandedSection = null },
                )
            }

            FilterPremiumSection(
                title = if (financialMode == ListingFinancialMode.Rent) "محدوده رهن و اجاره" else "محدوده مالی",
                subtitle = "مبالغ به تومان",
            ) {
                if (financialMode != ListingFinancialMode.Rent) {
                    ListingMoneyRange("قیمت کل", priceMinText, priceMaxText, { priceMinText = it }, { priceMaxText = it })
                }
                if (financialMode != ListingFinancialMode.Sale) {
                    ListingMoneyRange("ودیعه (رهن)", depositMinText, depositMaxText, { depositMinText = it }, { depositMaxText = it })
                    ListingMoneyRange("اجاره ماهانه", rentMinText, rentMaxText, { rentMinText = it }, { rentMaxText = it })
                }
            }

            FilterPremiumSection(
                title = "مشخصات ملک",
                subtitle = "متراژ، اتاق و سال ساخت",
            ) {
                DfAdaptiveFieldRow {
                    DfTextField(
                        value = areaMinText,
                        onValueChange = { areaMinText = it.filter(Char::isDigit) },
                        label = "متراژ از",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                    )
                    DfTextField(
                        value = areaMaxText,
                        onValueChange = { areaMaxText = it.filter(Char::isDigit) },
                        label = "متراژ تا",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                    )
                }
                Text("تعداد اتاق خواب", style = AppTypography.labelLarge, fontWeight = FontWeight.SemiBold, color = DfThemeColors.textPrimary())
                DfFilterChipRow(
                    options = ListingRoomOptions.map { DfFilterOption(it.first, it.second) },
                    selected = draft.rooms,
                    onSelect = { draft = draft.copy(rooms = it) },
                )
                DfTextField(
                    value = if (draft.rooms == "4+") "" else draft.rooms,
                    onValueChange = { draft = draft.copy(rooms = it.filter(Char::isDigit)) },
                    label = "تعداد اتاق (اختیاری، ورود دستی)",
                    placeholder = "مثلاً ۲",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
                DfAdaptiveFieldRow {
                    DfTextField(
                        value = yearMinText,
                        onValueChange = { yearMinText = it.filter(Char::isDigit) },
                        label = "سال از",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                    )
                    DfTextField(
                        value = yearMaxText,
                        onValueChange = { yearMaxText = it.filter(Char::isDigit) },
                        label = "سال تا",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            FilterPremiumSection(
                title = "امکانات",
                subtitle = "پارکینگ، آسانسور و انباری",
            ) {
                FilterAmenitySelector(
                    label = "پارکینگ",
                    selected = draft.parking,
                    onSelect = { draft = draft.copy(parking = it) },
                )
                FilterAmenitySelector(
                    label = "آسانسور",
                    selected = draft.elevator,
                    onSelect = { draft = draft.copy(elevator = it) },
                )
                FilterAmenitySelector(
                    label = "انباری",
                    selected = draft.storage,
                    onSelect = { draft = draft.copy(storage = it) },
                )
            }

            FilterPremiumSection(
                title = "نوع آگهی‌دهنده",
                subtitle = "تفکیک مالک، مشاور و مشاور پنهان",
            ) {
                ListingSingleChoiceDropdown(
                    label = "آگهی‌دهنده", options = ListingAdvertiserOptions,
                    selected = draft.consultant, icon = DfIcons.Users,
                    expanded = expandedSection == "advertiser",
                    onToggle = { expandedSection = if (expandedSection == "advertiser") null else "advertiser" },
                    onSelect = { draft = draft.copy(consultant = it); expandedSection = null },
                )
            }

            FilterPremiumSection(
                title = "وضعیت آگهی در دیوار",
                subtitle = "بر اساس آخرین بررسی سرور؛ مستقل از وضعیت خود ملک",
            ) {
                ListingSingleChoiceDropdown(
                    label = "وضعیت دیوار", options = ListingSourceStatusOptions,
                    selected = draft.sourceStatus, icon = DfIcons.CircleCheck,
                    expanded = expandedSection == "source",
                    onToggle = { expandedSection = if (expandedSection == "source") null else "source" },
                    onSelect = { draft = draft.copy(sourceStatus = it); expandedSection = null },
                )
            }
            FilterPremiumSection(
                title = "ارزش پیشنهادی",
                subtitle = "نسبت قیمت آگهی به میانه بازار",
            ) {
                DfFilterChipRow(
                    options = ListingValueOptions.map { DfFilterOption(it.first, it.second) },
                    selected = draft.value,
                    onSelect = { draft = draft.copy(value = it) },
                )
            }
        }
    }
}

@Composable
private fun FilterActiveSummary(
    count: Int,
    onClear: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = FilingChrome.shapeSmall,
        color = DfThemeColors.primary().copy(alpha = 0.08f),
        border = FilingChrome.border(emphasized = true),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "پیش‌نمایش فیلتر",
                    style = AppTypography.labelSmall,
                    color = DfThemeColors.primary(),
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "${DateUtils.toPersianDigits(count.toString())} معیار انتخاب شده",
                    style = AppTypography.bodyDescription,
                    color = DfThemeColors.textPrimary(),
                    fontWeight = FontWeight.Medium,
                )
            }
            DfGlassTextButton(text = "بازنشانی", onClick = onClear, compact = true)
        }
    }
}

@Composable
private fun FilterPremiumSection(
    title: String,
    subtitle: String? = null,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = FilingChrome.shape,
        color = FilingChrome.surface(),
        border = FilingChrome.border(),
        shadowElevation = FilingChrome.elevation,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = title,
                    style = AppTypography.cardTitle,
                    fontWeight = FontWeight.Bold,
                    color = DfThemeColors.textPrimary(),
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = AppTypography.labelSmall,
                        color = DfThemeColors.textSecondary(),
                    )
                }
            }
            content()
        }
    }
}

@Composable
private fun FilterAmenitySelector(
    label: String,
    selected: String,
    onSelect: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = label,
            style = AppTypography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = DfThemeColors.textSecondary(),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ListingTriStateOptions.forEach { (value, optionLabel) ->
                val isSelected = selected == value
                Surface(
                    onClick = { onSelect(value) },
                    modifier = Modifier.weight(1f),
                    shape = FilingChrome.shapeSmall,
                    color = if (isSelected) {
                        DfThemeColors.primary().copy(alpha = 0.12f)
                    } else {
                        DfThemeColors.surfaceVariant().copy(alpha = 0.45f)
                    },
                    border = if (isSelected) {
                        FilingChrome.border(emphasized = true)
                    } else {
                        FilingChrome.border()
                    },
                ) {
                    Text(
                        text = optionLabel,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 11.dp),
                        style = AppTypography.labelSmall,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) {
                            DfThemeColors.primary()
                        } else {
                            DfThemeColors.textSecondary()
                        },
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

fun activeListingFilterCount(state: ListingFilterState): Int = state.activeCount()

/** سازگاری با فراخوانی‌های قدیمی. */
fun activeListingFilterCount(
    priceMin: Long?,
    priceMax: Long?,
    areaMin: Int?,
    areaMax: Int?,
    rooms: Int?,
): Int = listOf(priceMin, priceMax, areaMin, areaMax, rooms).count { it != null }

@Composable
private fun ListingMoneyRange(title: String, min: String, max: String, onMin: (String) -> Unit, onMax: (String) -> Unit) {
    Text(title, style = AppTypography.labelLarge, fontWeight = FontWeight.SemiBold, color = DfThemeColors.textPrimary())
    DfAdaptiveFieldRow {
        DfMoneyField(value = min, onValueChange = onMin, label = "حداقل $title", modifier = Modifier.weight(1f))
        DfMoneyField(value = max, onValueChange = onMax, label = "حداکثر $title", modifier = Modifier.weight(1f))
    }
}
