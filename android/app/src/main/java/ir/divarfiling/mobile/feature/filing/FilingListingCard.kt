package ir.divarfiling.mobile.feature.filing

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.DivarFilingTheme
import ir.divarfiling.mobile.core.design.FormatUtils
import ir.divarfiling.mobile.core.design.components.DfDecorImage
import ir.divarfiling.mobile.core.design.components.DfListingImage
import ir.divarfiling.mobile.core.design.components.dfReveal
import ir.divarfiling.mobile.core.design.components.rememberDfPressScale
import ir.divarfiling.mobile.core.design.components.rememberDfReveal
import ir.divarfiling.mobile.core.filing.ListingAdvertiserUtils
import ir.divarfiling.mobile.core.filing.ListingAmenity
import ir.divarfiling.mobile.core.filing.ListingMarketTier
import ir.divarfiling.mobile.core.filing.ListingPriceUtils
import ir.divarfiling.mobile.core.filing.ListingRetentionUtils
import ir.divarfiling.mobile.core.filing.ListingValuePresentation
import ir.divarfiling.mobile.core.filing.ListingValueUtils
import ir.divarfiling.mobile.core.network.ListingDto
import ir.divarfiling.mobile.feature.filing.components.FilingChrome

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilingListingCard(
    listing: ListingDto,
    onClick: () -> Unit,
    onOpenDivar: (() -> Unit)? = null,
    onShare: (() -> Unit)? = null,
    datasetLabel: String? = null,
    entranceIndex: Int = 0,
    modifier: Modifier = Modifier,
) {
    val advertiserBadge = ListingAdvertiserUtils.badgeStyle(listing)
    val txLabel = ListingPriceUtils.transactionLabel(listing)
    val isRental = ListingPriceUtils.isRental(listing)
    val txAccent = if (isRental) DfThemeColors.info() else DfThemeColors.primary()
    val location = listing.locationSummary?.takeIf { it.isNotBlank() }
        ?: listOfNotNull(listing.district, listing.city).filter { it.isNotBlank() }.joinToString("، ")
    val primaryPrice = ListingPriceUtils.primaryPriceLine(listing)
    val secondaryPrices = ListingPriceUtils.secondaryPriceLines(listing)
    val valuePresentation = ListingValueUtils.presentationFor(listing)
    val amenityChips = remember(listing) { premiumAmenityChips(listing) }
    val interaction = remember { MutableInteractionSource() }
    val pressScale = rememberDfPressScale(interaction)
    val reveal = rememberDfReveal(index = entranceIndex.coerceIn(0, 5))

    val areaLabel = listing.area?.takeIf { it > 0 }?.let { FormatUtils.formatArea(it) } ?: "—"
    val roomsLabel = listing.rooms?.takeIf { it > 0 }?.let { FormatUtils.formatRooms(it) } ?: "—"
    val floorLabel = listing.floor?.trim()?.takeIf { it.isNotBlank() }
        ?.let { DateUtils.toPersianDigits(it) } ?: "—"
    val yearLabel = listing.yearBuilt?.trim()?.takeIf { it.isNotBlank() }
        ?.let { DateUtils.toPersianDigits(it) } ?: "—"

    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .dfReveal(reveal)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            },
        shape = FilingChrome.shape,
        color = FilingChrome.surface(),
        border = FilingChrome.border(),
        shadowElevation = FilingChrome.elevationRaised,
        tonalElevation = 0.dp,
        interactionSource = interaction,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
            ) {
                DfListingImage(
                    thumbnailUrl = listing.thumbnailUrl,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0.0f to Color.Black.copy(alpha = 0.18f),
                                    0.42f to Color.Transparent,
                                    0.72f to Color.Black.copy(alpha = 0.28f),
                                    1.0f to Color.Black.copy(alpha = 0.72f),
                                ),
                            ),
                        ),
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 12.dp)
                        .width(4.dp)
                        .height(36.dp)
                        .clip(RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp))
                        .background(txAccent),
                )

                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ListingGlassTag(text = txLabel, accent = txAccent)
                    ListingGlassTag(text = advertiserBadge.label, accent = advertiserBadge.color)
                    listing.unitStatus?.takeIf { it.isNotBlank() }?.let { status ->
                        ListingGlassTag(text = status, accent = DfThemeColors.primary())
                    }
                    valuePresentation?.let {
                        ListingGlassTag(text = it.shortLabel, accent = valueTierAccent(it.tier))
                    }
                    if (ListingRetentionUtils.isWarning(listing.retention)) {
                        ListingGlassTag(
                            text = ListingRetentionUtils.badgeText(listing.retention?.daysRemaining),
                            accent = DfThemeColors.warning(),
                        )
                    }
                    if (listing.isAddedToPersonal) {
                        ListingGlassTag(text = "فایل شخصی", accent = DfThemeColors.success())
                    }
                }

                if (primaryPrice != null) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(12.dp),
                        shape = AppShapes.Chip,
                        color = Color.Black.copy(alpha = 0.42f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = primaryPrice.label,
                                style = AppTypography.labelSmall,
                                color = Color.White.copy(alpha = 0.78f),
                                fontWeight = FontWeight.Medium,
                            )
                            Text(
                                text = primaryPrice.value,
                                style = AppTypography.cardTitle.copy(fontSize = 18.sp, lineHeight = 22.sp),
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = listing.title?.takeIf { it.isNotBlank() } ?: "بدون عنوان",
                        style = AppTypography.cardTitle,
                        fontWeight = FontWeight.Bold,
                        color = DfThemeColors.textPrimary(),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (location.isNotBlank()) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = DfIcons.MapPin,
                                contentDescription = null,
                                tint = txAccent,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = location,
                                style = AppTypography.bodyDescription,
                                color = DfThemeColors.textSecondary(),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false),
                            )
                        }
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = FilingChrome.shapeSmall,
                    color = DfThemeColors.surfaceVariant().copy(alpha = 0.42f),
                    border = FilingChrome.border(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ListingSpecCell(label = "متراژ", value = areaLabel, modifier = Modifier.weight(1f))
                        ListingSpecDivider()
                        ListingSpecCell(label = "اتاق", value = roomsLabel, modifier = Modifier.weight(1f))
                        ListingSpecDivider()
                        ListingSpecCell(label = "طبقه", value = floorLabel, modifier = Modifier.weight(1f))
                        ListingSpecDivider()
                        ListingSpecCell(label = "سال", value = yearLabel, modifier = Modifier.weight(1f))
                    }
                }

                if (amenityChips.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        amenityChips.forEach { amenity ->
                            ListingAmenityChip(amenity = amenity)
                        }
                    }
                }

                if (secondaryPrices.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        secondaryPrices.take(2).forEach { line ->
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = FilingChrome.shapeSmall,
                                color = FilingChrome.surface(),
                                border = FilingChrome.border(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Text(
                                        text = line.label,
                                        style = AppTypography.labelSmall,
                                        color = DfThemeColors.textMuted(),
                                    )
                                    Text(
                                        text = line.value,
                                        style = AppTypography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = DfThemeColors.textPrimary(),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }

                valuePresentation?.let { value ->
                    ListingValueInsightStrip(presentation = value)
                }

                datasetLabel?.takeIf { it.isNotBlank() }?.let { label ->
                    Text(
                        text = label,
                        style = AppTypography.labelSmall,
                        color = DfThemeColors.textMuted(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                HorizontalDivider(color = DfThemeColors.outlineSubtle().copy(alpha = 0.4f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        onClick = onClick,
                        shape = AppShapes.Chip,
                        color = DfThemeColors.primary().copy(alpha = 0.1f),
                        border = FilingChrome.border(emphasized = true),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "مشاهده جزئیات",
                                style = AppTypography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = DfThemeColors.primary(),
                            )
                            Icon(
                                imageVector = DfIcons.ChevronLeft,
                                contentDescription = null,
                                tint = DfThemeColors.primary(),
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (onOpenDivar != null) {
                            ListingIconAction(
                                icon = DfIcons.ExternalLink,
                                contentDescription = "مشاهده در دیوار",
                                onClick = onOpenDivar,
                            )
                        }
                        if (onShare != null) {
                            ListingIconAction(
                                icon = DfIcons.Share2,
                                contentDescription = "اشتراک",
                                onClick = onShare,
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun premiumAmenityChips(listing: ListingDto): List<ListingAmenity> {
    return buildList {
        if (listing.hasParking == true) add(ListingAmenity("پارکینگ", icon = DfIcons.Car))
        if (listing.hasStorage == true) add(ListingAmenity("انباری", icon = DfIcons.Inbox))
        if (listing.hasElevator == true) add(ListingAmenity("آسانسور", icon = DfIcons.Layers))
        listing.featureHighlights
            .asSequence()
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .filterNot { highlight ->
                highlight.contains("پارکینگ") ||
                    highlight.contains("انباری") ||
                    highlight.contains("آسانسور") ||
                    highlight.contains("متر") ||
                    highlight.contains("اتاق") ||
                    highlight.contains("طبقه") ||
                    highlight.contains("سال")
            }
            .take(3)
            .forEach { add(ListingAmenity(it, icon = DfIcons.Check)) }
    }.distinctBy { it.label }.take(5)
}

@Composable
private fun ListingSpecCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Text(
            text = label,
            style = AppTypography.labelSmall,
            color = DfThemeColors.textMuted(),
            maxLines = 1,
        )
        Text(
            text = value,
            style = AppTypography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = DfThemeColors.textPrimary(),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun ListingSpecDivider() {
    Box(
        modifier = Modifier
            .padding(horizontal = 2.dp)
            .width(1.dp)
            .height(26.dp)
            .background(DfThemeColors.outlineSubtle().copy(alpha = 0.55f)),
    )
}

@Composable
private fun ListingAmenityChip(amenity: ListingAmenity) {
    Surface(
        shape = AppShapes.Chip,
        color = DfThemeColors.success().copy(alpha = 0.1f),
        border = BorderStroke(1.dp, DfThemeColors.success().copy(alpha = 0.2f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            when {
                amenity.iconRes != null -> DfDecorImage(resId = amenity.iconRes, size = 12.dp)
                amenity.icon != null -> Icon(
                    imageVector = amenity.icon,
                    contentDescription = null,
                    tint = DfThemeColors.success(),
                    modifier = Modifier.size(12.dp),
                )
            }
            Text(
                text = amenity.label,
                style = AppTypography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = DfThemeColors.success(),
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun ListingValueInsightStrip(presentation: ListingValuePresentation) {
    val accent = valueTierAccent(presentation.tier)
    val container = valueTierContainer(presentation.tier)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = FilingChrome.shapeSmall,
        color = container.copy(alpha = if (DfThemeColors.isDark()) 0.35f else 0.72f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.22f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
            ) {
                Icon(
                    imageVector = when (presentation.tier) {
                        ListingMarketTier.Under -> DfIcons.TrendingDown
                        ListingMarketTier.Over -> DfIcons.TrendingUp
                        else -> DfIcons.Scale
                    },
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(16.dp),
                )
                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        text = "ارزش بازار",
                        style = AppTypography.labelSmall,
                        color = DfThemeColors.textMuted(),
                    )
                    Text(
                        text = presentation.detailLabel,
                        style = AppTypography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ListingIconAction(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = DfThemeColors.surfaceVariant().copy(alpha = 0.55f),
        border = FilingChrome.border(),
        modifier = Modifier
            .size(40.dp)
            .defaultMinSize(minWidth = 40.dp, minHeight = 40.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = DfThemeColors.textSecondary(),
                modifier = Modifier.size(17.dp),
            )
        }
    }
}

@Composable
private fun valueTierAccent(tier: ListingMarketTier): Color = when (tier) {
    ListingMarketTier.Under -> DfThemeColors.success()
    ListingMarketTier.Over -> DfThemeColors.error()
    ListingMarketTier.Fair -> DfThemeColors.warning()
    ListingMarketTier.Unknown -> DfThemeColors.textMuted()
}

@Composable
private fun valueTierContainer(tier: ListingMarketTier): Color = when (tier) {
    ListingMarketTier.Under -> DfThemeColors.successContainer()
    ListingMarketTier.Over -> DfThemeColors.errorContainer()
    ListingMarketTier.Fair -> DfThemeColors.warningContainer()
    ListingMarketTier.Unknown -> DfThemeColors.surfaceVariant()
}

@Composable
private fun ListingGlassTag(
    text: String,
    accent: Color,
) {
    Surface(
        shape = AppShapes.Chip,
        color = Color.Black.copy(alpha = 0.46f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
        shadowElevation = 0.dp,
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            style = AppTypography.labelSmall,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun FilingListingCardSalePreview() {
    DivarFilingTheme {
        FilingListingCard(
            listing = ListingDto(
                token = "1",
                title = "آپارتمان ۱۲۰ متری نوساز ولنجک",
                price = 28_500_000_000,
                pricePerSqm = 237_500_000,
                area = 120,
                rooms = 3,
                floor = "۴",
                district = "ولنجک",
                city = "تهران",
                advertiserType = "شخصی",
                transactionType = "فروش",
                featureHighlights = listOf("پارکینگ", "آسانسور", "انباری"),
                hasParking = true,
                hasElevator = true,
                hasStorage = true,
                valueScore = -18.5,
                marketTier = "under",
                verdict = "زیر بازار",
            ),
            onClick = {},
            onOpenDivar = {},
            onShare = {},
            modifier = Modifier.padding(AppSpacing.screenHorizontal),
        )
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun FilingListingCardRentPreview() {
    DivarFilingTheme {
        FilingListingCard(
            listing = ListingDto(
                token = "2",
                title = "واحد ۸۵ متری دو خوابه در ونک",
                deposit = 800_000_000,
                rent = 25_000_000,
                area = 85,
                rooms = 2,
                floor = "۲",
                yearBuilt = "۱۳۹۸",
                district = "ونک",
                city = "تهران",
                advertiserType = "مشاور",
                transactionType = "اجاره",
                featureHighlights = listOf("بالکن", "گرمایش: شوفاژ"),
                hasParking = true,
                hasElevator = true,
                valueScore = 22.0,
                marketTier = "over",
                verdict = "بالای بازار",
            ),
            onClick = {},
            onOpenDivar = {},
            onShare = {},
            modifier = Modifier.padding(AppSpacing.screenHorizontal),
        )
    }
}
