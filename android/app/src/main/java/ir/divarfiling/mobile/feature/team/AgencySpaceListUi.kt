package ir.divarfiling.mobile.feature.team

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfBadge
import ir.divarfiling.mobile.core.design.components.DfCard
import ir.divarfiling.mobile.core.design.components.DfAsyncImage
import ir.divarfiling.mobile.core.design.components.DfListingImage
import ir.divarfiling.mobile.core.design.components.DfModalBottomSheet
import ir.divarfiling.mobile.core.design.components.DfSecondaryButton
import ir.divarfiling.mobile.core.design.components.DfSheetActions
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold
import ir.divarfiling.mobile.core.design.components.DfSoftChip
import ir.divarfiling.mobile.core.design.components.DfJalaliDateField
import ir.divarfiling.mobile.core.design.components.DfTextField
import ir.divarfiling.mobile.core.design.components.DfMoneyField
import ir.divarfiling.mobile.core.image.ImageUrlFormatter
import ir.divarfiling.mobile.core.network.AgencySpaceItemDto
import ir.divarfiling.mobile.core.network.TeamMemberDto

@Composable
fun AgencySpaceContactAvatar(
    name: String,
    avatarUrl: String?,
    modifier: Modifier = Modifier,
    size: androidx.compose.ui.unit.Dp = 48.dp,
) {
    val resolved = remember(avatarUrl) { ImageUrlFormatter.normalize(avatarUrl) }
    if (resolved != null) {
        DfAsyncImage(
            url = resolved,
            contentDescription = name,
            modifier = modifier.size(size),
            shape = RoundedCornerShape(AppSpacing.sm),
        )
    } else {
        TeamAvatar(name = name, size = size, accent = teamAccentFor(name), modifier = modifier)
    }
}

@Composable
fun AgencySpaceTabRow(
    selectedTab: String,
    onTabSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
    ) {
        items(AgencySpaceTab.labels, key = { it.first }) { (key, label) ->
            DfSoftChip(
                text = label,
                selected = selectedTab == key,
                onClick = { onTabSelected(key) },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgencySpaceItemCard(
    item: AgencySpaceItemDto,
    isSubmitting: Boolean,
    selectMode: Boolean = false,
    selected: Boolean = false,
    onOpen: () -> Unit,
    onCopy: () -> Unit,
    onViewCopied: (kind: String, targetId: Long) -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    if (item.property != null) {
        AgencySpacePropertyCard(
            item = item,
            isSubmitting = isSubmitting,
            selectMode = selectMode,
            selected = selected,
            onOpen = onOpen,
            onCopy = onCopy,
            onViewCopied = onViewCopied,
            compact = compact,
            modifier = modifier,
        )
    } else {
        AgencySpaceContactCard(
            item = item,
            isSubmitting = isSubmitting,
            selectMode = selectMode,
            selected = selected,
            onOpen = onOpen,
            onCopy = onCopy,
            onViewCopied = onViewCopied,
            compact = compact,
            modifier = modifier,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AgencySpacePropertyCard(
    item: AgencySpaceItemDto,
    isSubmitting: Boolean,
    selectMode: Boolean,
    selected: Boolean,
    onOpen: () -> Unit,
    onCopy: () -> Unit,
    onViewCopied: (kind: String, targetId: Long) -> Unit,
    compact: Boolean,
    modifier: Modifier = Modifier,
) {
    val prop = item.property ?: return
    val title = prop.title.ifBlank { "فایل بدون عنوان" }
    val accent = DfThemeColors.info()
    val specs = listOfNotNull(
        prop.areaLabel.takeIf { it.isNotBlank() },
        prop.rooms.takeIf { it.isNotBlank() }?.let { "$it خواب" },
        prop.propertyType.takeIf { it.isNotBlank() },
    ).joinToString(" · ")
    AgencySpaceInventorySurface(
        item = item,
        selectMode = selectMode,
        selected = selected,
        onOpen = onOpen,
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            verticalAlignment = Alignment.Top,
        ) {
            DfListingImage(
                thumbnailUrl = prop.thumbnailUrl,
                modifier = if (compact) Modifier.size(64.dp)
                else Modifier.size(width = 100.dp, height = 104.dp),
                shape = RoundedCornerShape(AppSpacing.sm),
                contentDescription = title,
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                AgencySpaceCardTitleRow(
                    selectMode = selectMode,
                    selectionEnabled = canSelectAgencySpaceForModeration(item),
                    selected = selected,
                    onOpen = onOpen,
                    badge = "فایل",
                    badgeColor = accent,
                    title = title,
                )
                item.availability?.let { AgencyAvailabilityBadge(it) }
                if (specs.isNotBlank()) {
                    Text(specs, style = AppTypography.labelSmall,
                        color = DfThemeColors.textSecondary(),
                        maxLines = if (compact) 1 else 2, overflow = TextOverflow.Ellipsis)
                }
                val location = prop.region.ifBlank { prop.neighborhood }
                if (location.isNotBlank()) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(DfIcons.MapPin, contentDescription = null,
                            tint = DfThemeColors.textMuted(), modifier = Modifier.size(14.dp))
                        Text(location, style = AppTypography.labelSmall,
                            color = DfThemeColors.textMuted(), maxLines = 1,
                            overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
        if (prop.priceLabel.isNotBlank()) {
            AgencySpaceHighlightedValue(
                label = "قیمت",
                value = prop.priceLabel,
            )
        }
        HorizontalDivider(color = DfThemeColors.outlineSubtle())
        AgencySpaceCardFooter(item = item, isProperty = true)
        AgencySpaceInventoryActions(
            item = item,
            selectMode = selectMode,
            isSubmitting = isSubmitting,
            onOpen = onOpen,
            onCopy = onCopy,
            onViewCopied = onViewCopied,
            compact = compact,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AgencySpaceContactCard(
    item: AgencySpaceItemDto,
    isSubmitting: Boolean,
    selectMode: Boolean,
    selected: Boolean,
    onOpen: () -> Unit,
    onCopy: () -> Unit,
    onViewCopied: (kind: String, targetId: Long) -> Unit,
    compact: Boolean,
    modifier: Modifier = Modifier,
) {
    val cust = item.customer ?: return
    val title = cust.name.ifBlank { "مخاطب بدون نام" }
    AgencySpaceInventorySurface(
        item = item,
        selectMode = selectMode,
        selected = selected,
        onOpen = onOpen,
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            verticalAlignment = Alignment.Top,
        ) {
            AgencySpaceContactAvatar(name = title, avatarUrl = cust.avatarUrl,
                size = if (compact) 36.dp else 54.dp)
            Column(modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)) {
                AgencySpaceCardTitleRow(
                    selectMode = selectMode,
                    selectionEnabled = canSelectAgencySpaceForModeration(item),
                    selected = selected,
                    onOpen = onOpen,
                    badge = cust.customerType.ifBlank { "مخاطب" },
                    badgeColor = DfThemeColors.primary(),
                    title = title,
                )
            }
        }
        if (cust.needSummary.isNotBlank()) {
            Text(
                cust.needSummary,
                style = AppTypography.bodyDescription,
                color = DfThemeColors.textSecondary(),
                maxLines = if (compact) 1 else 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (cust.budgetLabel.isNotBlank()) {
            AgencySpaceHighlightedValue(label = "بودجه", value = cust.budgetLabel)
        }
        if (!compact && cust.hasPhone && cust.phone.isNotBlank()) {
            Text(
                cust.phone,
                style = AppTypography.labelSmall,
                color = DfThemeColors.textSecondary(),
                maxLines = 1,
            )
        }
        if (cust.region.isNotBlank()) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(DfIcons.MapPin, contentDescription = null,
                    tint = DfThemeColors.textMuted(), modifier = Modifier.size(14.dp))
                Text(cust.region, style = AppTypography.labelSmall,
                    color = DfThemeColors.textMuted(),
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        HorizontalDivider(color = DfThemeColors.outlineSubtle())
        AgencySpaceCardFooter(item = item, isProperty = false)
        AgencySpaceInventoryActions(
            item = item,
            selectMode = selectMode,
            isSubmitting = isSubmitting,
            onOpen = onOpen,
            onCopy = onCopy,
            onViewCopied = onViewCopied,
            compact = compact,
        )
    }
}


/** Promote long RTL budget/price values to a full-width readable line. */
@Composable
private fun AgencySpaceHighlightedValue(
    label: String,
    value: String,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = AppShapes.CardSmall,
        color = DfThemeColors.surfaceVariant().copy(alpha = 0.35f),
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = AppSpacing.sm, vertical = AppSpacing.xs),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(label, style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
            Text(
                value,
                style = AppTypography.cardTitle,
                fontWeight = FontWeight.Bold,
                color = DfThemeColors.textPrimary(),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AgencySpaceInventorySurface(
    item: AgencySpaceItemDto,
    selectMode: Boolean,
    selected: Boolean,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Surface(
        onClick = onOpen,
        enabled = !selectMode || canSelectAgencySpaceForModeration(item),
        modifier = modifier.fillMaxWidth(),
        shape = AppShapes.CardSmall,
        color = if (selected) DfThemeColors.primaryContainer().copy(alpha = 0.45f)
        else DfThemeColors.surface(),
        border = BorderStroke(1.dp,
            if (selected) DfThemeColors.primary().copy(alpha = 0.42f)
            else DfThemeColors.outlineSubtle()),
        shadowElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
                .padding(horizontal = AppSpacing.md, vertical = AppSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        ) {
            content()
        }
    }
}

@Composable
private fun AgencySpaceInventoryActions(
    item: AgencySpaceItemDto,
    selectMode: Boolean,
    isSubmitting: Boolean,
    onOpen: () -> Unit,
    onCopy: () -> Unit,
    onViewCopied: (kind: String, targetId: Long) -> Unit,
    compact: Boolean,
) {
    if (selectMode) {
        if (!canSelectAgencySpaceForModeration(item)) {
            Text("این انتشار قابل انتخاب برای مدیریت گروهی نیست.",
                style = AppTypography.labelSmall, color = DfThemeColors.textMuted())
        }
        return
    }
    Row(modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
        if (!compact) DfSecondaryButton(
            text = if (item.canEdit) "جزئیات و دسترسی" else "مشاهده پرونده",
            onClick = onOpen,
            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
            compact = true,
        )
        if (item.canCopy && !item.alreadyCopied) {
            DfSecondaryButton(
                text = if (item.property != null) "ذخیره در فایل‌های من" else "ذخیره در مخاطبین من",
                onClick = onCopy,
                enabled = !isSubmitting,
                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
            compact = true,
            )
        } else if (item.alreadyCopied) {
            item.copyTargetId?.takeIf { it > 0L }?.let { targetId ->
                DfSecondaryButton(
                    text = "مشاهده ذخیره‌شده",
                    onClick = { onViewCopied(item.sourceKind, targetId) },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
            compact = true,
                )
            }
        }
    }
}

@Composable
private fun AgencySpaceCardTitleRow(
    selectMode: Boolean,
    selected: Boolean,
    selectionEnabled: Boolean = true,
    onOpen: () -> Unit,
    badge: String,
    badgeColor: androidx.compose.ui.graphics.Color,
    title: String,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (selectMode) {
            Checkbox(checked = selected, onCheckedChange = { onOpen() }, enabled = selectionEnabled)
        }
        DfBadge(
            text = badge,
            color = badgeColor.copy(alpha = 0.12f),
            textColor = badgeColor,
        )
        Text(
            title,
            style = AppTypography.cardTitle,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AgencySpaceCardFooter(
    item: AgencySpaceItemDto,
    isProperty: Boolean,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            item.publisher.name.ifBlank { "—" },
            style = AppTypography.labelSmall,
            color = DfThemeColors.textMuted(),
            maxLines = 1,
            modifier = Modifier.weight(1f),
        )
        if (item.publishedAtDisplay.isNotBlank()) {
            Text(
                item.publishedAtDisplay,
                style = AppTypography.labelSmall,
                color = DfThemeColors.textMuted(),
            )
        }
    }
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
    ) {
        AgencySpaceVisibilityBadge(
            visibility = item.visibility,
            label = item.visibilityLabel,
        )
        if (item.statusLabel.isNotBlank()) {
            DfBadge(
                text = item.statusLabel,
                color = DfThemeColors.surfaceVariant(),
                textColor = DfThemeColors.textSecondary(),
            )
        }
        if (item.alreadyCopied) {
            DfBadge(
                text = if (isProperty) "در فایل‌های من" else "در مخاطبین من",
                color = DfThemeColors.successContainer(),
                textColor = DfThemeColors.success(),
            )
        }
    }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgencySpaceFilterSheet(
    tab: String,
    filters: AgencySpaceFilters,
    publishers: List<TeamMemberDto> = emptyList(),
    onDismiss: () -> Unit,
    onFiltersChange: (AgencySpaceFilters) -> Unit,
    onApply: () -> Unit,
    onClear: () -> Unit,
    locationOptions: Map<String, List<String>> = emptyMap(),
    locationLoading: Set<String> = emptySet(),
    locationError: String? = null,
    onLocationSearch: (String, String) -> Unit = { _, _ -> },
) {
    var activeGeo by remember { mutableStateOf<String?>(null) }
    val showProperty = tab == AgencySpaceTab.ALL || tab == AgencySpaceTab.PROPERTIES || tab == AgencySpaceTab.PUBLISHED_BY_ME
    val showContact = tab == AgencySpaceTab.ALL || tab == AgencySpaceTab.CONTACTS
    DfModalBottomSheet(onDismissRequest = onDismiss) {
        DfSheetScaffold(
            title = "فیلتر پیشرفته",
            subtitle = "جست‌وجوی دقیق در انتشارهای تیم",
            sectionLabel = "آژانس",
            icon = DfIcons.Filter,
            iconContainerColor = DfThemeColors.surfaceVariant(),
            iconTint = DfThemeColors.textSecondary(),
            bodyHeightFraction = 0.86f,
            onClose = onDismiss,
            footer = {
                DfSheetActions(
                    primaryText = "اعمال فیلتر",
                    onPrimary = onApply,
                    secondaryText = "پاک‌کردن",
                    onSecondary = onClear,
                )
            },
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                Text("ترتیب نمایش", style = AppTypography.labelLarge, fontWeight = FontWeight.SemiBold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                    items(
                        listOf(
                            "newest" to "جدیدترین",
                            "oldest" to "قدیمی‌ترین",
                            "price_asc" to "ارزان‌تر",
                            "price_desc" to "گران‌تر",
                            "area_asc" to "کوچک‌تر",
                            "area_desc" to "بزرگ‌تر",
                            "most_copied" to "بیشترین کپی",
                        ),
                    ) { (key, label) ->
                        DfSoftChip(
                            text = label,
                            selected = filters.ordering == key,
                            onClick = { onFiltersChange(filters.copy(ordering = key)) },
                        )
                    }
                }
                if (showProperty) {
                    Text("فیلتر فایل", style = AppTypography.labelLarge, fontWeight = FontWeight.SemiBold)
                    Text("وضعیت موجودی", style = AppTypography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                        (listOf("" to "همه") + agencyAvailabilityChoices).forEach { (key,label) ->
                            item(key = key) { DfSoftChip(text = label, selected = filters.availability == key, onClick = { onFiltersChange(filters.copy(availability = key)) }) }
                        }
                    }
                    AgencySpaceChoiceFilter("نوع معامله", filters.dealMode, ir.divarfiling.mobile.feature.crm.PropertyConstants.DEAL_MODES) {
                        onFiltersChange(filters.copy(dealMode = it, minPrice = "", maxPrice = "", minDeposit = "", maxDeposit = "", minRent = "", maxRent = ""))
                    }
                    AgencySpaceChoiceFilter("نوع ملک", filters.propertyType, ir.divarfiling.mobile.feature.crm.PropertyConstants.PROPERTY_TYPES) {
                        onFiltersChange(filters.copy(propertyType = it))
                    }
                    HorizontalDivider(color = DfThemeColors.outlineSubtle())
                    Text("موقعیت جغرافیایی", style = AppTypography.labelLarge, fontWeight = FontWeight.SemiBold)
                    AgencyGeoField("شهر", "city", filters.city, true, locationOptions, locationLoading, onLocationSearch, activeGeo, { activeGeo = it }) {
                        onFiltersChange(filters.copy(city = it, district = "", street = ""))
                    }
                    AgencyGeoField("محله / منطقه (اختیاری)", "district", filters.district, filters.city.isNotBlank(), locationOptions, locationLoading, onLocationSearch, activeGeo, { activeGeo = it }) {
                        onFiltersChange(filters.copy(district = it, street = ""))
                    }
                    AgencyGeoField("خیابان", "street", filters.street, filters.city.isNotBlank(), locationOptions, locationLoading, onLocationSearch, activeGeo, { activeGeo = it }) {
                        onFiltersChange(filters.copy(street = it))
                    }
                    locationError?.let { Text(it, style = AppTypography.labelSmall, color = DfThemeColors.textSecondary()) }
                    Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                        DfMoneyField(
                            value = filters.minPrice,
                            onValueChange = { onFiltersChange(filters.copy(minPrice = it)) },
                            label = "حداقل قیمت",
                            modifier = Modifier.weight(1f),
                        )
                        DfMoneyField(
                            value = filters.maxPrice,
                            onValueChange = { onFiltersChange(filters.copy(maxPrice = it)) },
                            label = "حداکثر قیمت",
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (filters.dealMode !in listOf("فروش", "پیش‌فروش")) {
                        Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                            DfMoneyField(value = filters.minDeposit, onValueChange = { onFiltersChange(filters.copy(minDeposit = it)) }, label = "حداقل رهن", modifier = Modifier.weight(1f))
                            DfMoneyField(value = filters.maxDeposit, onValueChange = { onFiltersChange(filters.copy(maxDeposit = it)) }, label = "حداکثر رهن", modifier = Modifier.weight(1f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                            DfMoneyField(value = filters.minRent, onValueChange = { onFiltersChange(filters.copy(minRent = it)) }, label = "حداقل اجاره", modifier = Modifier.weight(1f))
                            DfMoneyField(value = filters.maxRent, onValueChange = { onFiltersChange(filters.copy(maxRent = it)) }, label = "حداکثر اجاره", modifier = Modifier.weight(1f))
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                        DfTextField(
                            value = filters.minArea,
                            onValueChange = { onFiltersChange(filters.copy(minArea = it)) },
                            label = "حداقل متراژ",
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        DfTextField(
                            value = filters.maxArea,
                            onValueChange = { onFiltersChange(filters.copy(maxArea = it)) },
                            label = "حداکثر متراژ",
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    AgencySpaceChoiceFilter("تعداد خواب", filters.rooms, listOf("0", "1", "2", "3", "4", "5")) {
                        onFiltersChange(filters.copy(rooms = it))
                    }
                    HorizontalDivider(color = DfThemeColors.outlineSubtle())
                    Text("امکانات ملک", style = AppTypography.labelLarge, fontWeight = FontWeight.SemiBold)
                    AgencyAmenityDropdown("پارکینگ", filters.parking) { onFiltersChange(filters.copy(parking = it)) }
                    AgencyAmenityDropdown("انباری", filters.storage) { onFiltersChange(filters.copy(storage = it)) }
                    AgencyAmenityDropdown("آسانسور", filters.elevator) { onFiltersChange(filters.copy(elevator = it)) }
                    AgencyAmenityDropdown("کمد دیواری", filters.wardrobe) { onFiltersChange(filters.copy(wardrobe = it)) }
                    AgencyAmenityDropdown("تخلیه", filters.vacant) { onFiltersChange(filters.copy(vacant = it)) }
                    AgencyAmenityDropdown("دو نبش", filters.twoCorner) { onFiltersChange(filters.copy(twoCorner = it)) }
                    AgencyAmenityDropdown("دو معبر", filters.twoAccess) { onFiltersChange(filters.copy(twoAccess = it)) }
                    HorizontalDivider(color = DfThemeColors.outlineSubtle())
                    Text("سال ساخت و طبقه", style = AppTypography.labelLarge, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                        DfTextField(value = filters.yearMin, onValueChange = { onFiltersChange(filters.copy(yearMin = it.filter(Char::isDigit).take(4))) }, label = "سال ساخت از", singleLine = true, modifier = Modifier.weight(1f))
                        DfTextField(value = filters.yearMax, onValueChange = { onFiltersChange(filters.copy(yearMax = it.filter(Char::isDigit).take(4))) }, label = "سال ساخت تا", singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                        DfTextField(value = filters.floorMin, onValueChange = { onFiltersChange(filters.copy(floorMin = it.filter(Char::isDigit).take(4))) }, label = "طبقه از", singleLine = true, modifier = Modifier.weight(1f))
                        DfTextField(value = filters.floorMax, onValueChange = { onFiltersChange(filters.copy(floorMax = it.filter(Char::isDigit).take(4))) }, label = "طبقه تا", singleLine = true, modifier = Modifier.weight(1f))
                    }

                }
                if (showContact) {
                    Text("فیلتر مخاطب", style = AppTypography.labelLarge, fontWeight = FontWeight.SemiBold)
                    DfTextField(
                        value = filters.customerType,
                        onValueChange = { onFiltersChange(filters.copy(customerType = it)) },
                        label = "نوع مشتری",
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    DfTextField(
                        value = filters.region,
                        onValueChange = { onFiltersChange(filters.copy(region = it)) },
                        label = "محدوده",
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                        DfMoneyField(
                            value = filters.minBudget,
                            onValueChange = { onFiltersChange(filters.copy(minBudget = it)) },
                            label = "حداقل بودجه",
                            modifier = Modifier.weight(1f),
                        )
                        DfMoneyField(
                            value = filters.maxBudget,
                            onValueChange = { onFiltersChange(filters.copy(maxBudget = it)) },
                            label = "حداکثر بودجه",
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                if (publishers.isNotEmpty()) {
                    Text("منتشرکننده", style = AppTypography.labelLarge, fontWeight = FontWeight.SemiBold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                        item {
                            DfSoftChip(
                                text = "همه",
                                selected = filters.publisherId == null,
                                onClick = { onFiltersChange(filters.copy(publisherId = null)) },
                            )
                        }
                        items(publishers, key = { it.userId }) { pub ->
                            DfSoftChip(
                                text = pub.name.ifBlank { pub.phone },
                                selected = filters.publisherId == pub.userId,
                                onClick = {
                                    onFiltersChange(filters.copy(publisherId = pub.userId))
                                },
                            )
                        }
                    }
                }
                Text("تاریخ انتشار", style = AppTypography.labelLarge, fontWeight = FontWeight.SemiBold)
                DfJalaliDateField(
                    value = filters.publishedAfter,
                    onValueChange = { onFiltersChange(filters.copy(publishedAfter = it)) },
                    label = "از تاریخ",
                )
                DfJalaliDateField(
                    value = filters.publishedBefore,
                    onValueChange = { onFiltersChange(filters.copy(publishedBefore = it)) },
                    label = "تا تاریخ",
                )
                Text("دسترسی و ذخیره", style = AppTypography.labelLarge, fontWeight = FontWeight.SemiBold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                    items(
                        listOf(
                            "" to "همه سطوح",
                            "agency_public" to "عمومی آژانس",
                            "selected_members" to "اعضای منتخب",
                        ),
                    ) { (key, label) ->
                        DfSoftChip(
                            text = label,
                            selected = filters.visibility == key,
                            onClick = { onFiltersChange(filters.copy(visibility = key)) },
                        )
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                    items(
                        listOf(
                            "" to "ذخیره‌ها",
                            "copied" to "کپی شده",
                            "not_copied" to "کپی نشده",
                        ),
                    ) { (key, label) ->
                        DfSoftChip(
                            text = label,
                            selected = filters.crmCopy == key,
                            onClick = { onFiltersChange(filters.copy(crmCopy = key)) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AgencySpaceInfoTile(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    emphasize: Boolean = false,
    compact: Boolean = false,
) {
    if (value.isBlank()) return
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = AppShapes.CardSmall,
        color = if (emphasize) DfThemeColors.primaryContainer().copy(alpha = 0.24f)
            else DfThemeColors.surfaceVariant().copy(alpha = 0.22f),
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle().copy(alpha = 0.75f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = AppSpacing.xs, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(if (compact) 26.dp else 30.dp)
                    .clip(AppShapes.IconContainer)
                    .background(DfThemeColors.primary().copy(alpha = 0.08f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    icon, contentDescription = null, tint = DfThemeColors.primary(),
                    modifier = Modifier.size(if (compact) 14.dp else 16.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(1.dp),
            ) {
                Text(
                    label, style = AppTypography.labelSmall,
                    color = DfThemeColors.textMuted(),
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
                Text(
                    value,
                    style = if (emphasize) AppTypography.cardTitle else AppTypography.bodyDescription,
                    fontWeight = if (emphasize) FontWeight.Bold else FontWeight.Medium,
                    color = if (emphasize) DfThemeColors.primary() else DfThemeColors.textPrimary(),
                    maxLines = if (compact) 3 else 5,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun AgencySpaceDetailSection(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    // DfCard already applies cardPadding. A second inset made dossiers needlessly tall.
    DfCard(modifier = modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
            Text(
                title,
                style = AppTypography.cardTitle,
                fontWeight = FontWeight.Bold,
                color = DfThemeColors.textPrimary(),
            )
            HorizontalDivider(color = DfThemeColors.outlineSubtle())
            content()
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AgencySpaceChoiceFilter(label: String, value: String, options: List<String>, onChange: (String) -> Unit) {
    val choices = (listOf("") + options + value).distinct()
    val labels = choices.associateWith { if (it.isEmpty()) "همه" else if (it == "0" && label == "تعداد خواب") "بدون خواب" else it }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
        Text(label, modifier = Modifier.weight(1f), style = AppTypography.labelLarge, color = DfThemeColors.textSecondary())
        ir.divarfiling.mobile.core.design.components.DfFilterDropdown(label = labels[value] ?: "همه",
            options = labels.values.toList(), onSelect = { selected -> labels.entries.firstOrNull { it.value == selected }?.let { onChange(it.key) } })
    }
}


@Composable
private fun AgencyAmenityDropdown(label: String, value: String, onChange: (String) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
        Text(label, modifier = Modifier.weight(1f), style = AppTypography.labelLarge, color = DfThemeColors.textSecondary())
        listOf("" to "همه", "1" to "دارد", "0" to "ندارد").forEach { (key, title) ->
            DfSoftChip(text = title, selected = value == key, onClick = { onChange(key) })
        }
    }
}

@Composable
private fun AgencyGeoField(
    label: String, level: String, value: String, enabled: Boolean,
    options: Map<String, List<String>>, loading: Set<String>,
    onSearch: (String, String) -> Unit, activeGeo: String?, onActiveGeo: (String?) -> Unit, onChange: (String) -> Unit,
) {
    val expanded = activeGeo == level && enabled
    var query by remember(level, enabled) { mutableStateOf("") }
    val allLabel = when (level) { "district" -> "همه محله‌ها"; "street" -> "همه خیابان‌ها"; else -> "همه شهرها" }
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
        Text(label, style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
        Surface(onClick = { query = ""; onActiveGeo(if (expanded) null else level) }, enabled = enabled,
            shape = AppShapes.CardSmall, color = DfThemeColors.surface(),
            border = BorderStroke(1.dp, DfThemeColors.outlineSubtle())) {
            Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(if (enabled) value.ifBlank { allLabel } else "ابتدا شهر را انتخاب کنید",
                    modifier = Modifier.weight(1f), style = AppTypography.labelLarge,
                    color = if (enabled && value.isNotBlank()) DfThemeColors.textPrimary() else DfThemeColors.textMuted())
                Text(if (expanded) "⌃" else "⌄", color = DfThemeColors.textSecondary())
            }
        }
        if (expanded && enabled) {
            androidx.compose.runtime.LaunchedEffect(level, query) {
                kotlinx.coroutines.delay(250)
                onSearch(level, query)
            }
            DfTextField(value = query, onValueChange = { query = it }, label = "جستجو",
                singleLine = true, modifier = Modifier.fillMaxWidth())
            DfSoftChip(text = allLabel, selected = value.isBlank(), onClick = { onActiveGeo(null); onChange("") })
            if (level in loading) Text("در حال دریافت…", style = AppTypography.labelSmall)
            else {
                val choices = options[level].orEmpty()
                choices.forEach { choice ->
                    Surface(onClick = { onActiveGeo(null); onChange(choice) }, shape = AppShapes.CardSmall,
                        color = if (choice == value) DfThemeColors.primaryContainer() else DfThemeColors.surface()) {
                        Text(choice, modifier = Modifier.fillMaxWidth().padding(10.dp), style = AppTypography.labelLarge)
                    }
                }
                if (query.isNotBlank() && query !in choices) DfSoftChip(text = "انتخاب: " + query,
                    selected = false, onClick = { onActiveGeo(null); onChange(query.trim()) })
                if (choices.isEmpty() && level == "district") Text("محله اختیاری است؛ خیابان را مستقیم انتخاب کنید.",
                    style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
            }
        }
    }
}
