package ir.divarfiling.mobile.feature.filing

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.sp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.DivarFilingTheme
import ir.divarfiling.mobile.core.design.FormatUtils
import ir.divarfiling.mobile.core.design.components.DfListingImage
import ir.divarfiling.mobile.core.design.components.dfReveal
import ir.divarfiling.mobile.core.design.components.rememberDfPressScale
import ir.divarfiling.mobile.core.design.components.rememberDfReveal
import ir.divarfiling.mobile.core.filing.ListingAdvertiserUtils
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
    val healthReporter: ListingImageHealthViewModel = androidx.hilt.navigation.compose.hiltViewModel()
    val advertiserBadge = ListingAdvertiserUtils.badgeStyle(listing)
    val txLabel = ListingPriceUtils.transactionLabel(listing)
    val isRental = ListingPriceUtils.isRental(listing)
    val txAccent = if (isRental) DfThemeColors.info() else DfThemeColors.primary()
    val location = listing.locationSummary?.takeIf { it.isNotBlank() }
        ?: listOfNotNull(listing.district, listing.city).filter { it.isNotBlank() }.joinToString("، ")
    val primaryPrice = ListingPriceUtils.primaryPriceLine(listing)
    val secondaryPrices = ListingPriceUtils.secondaryPriceLines(listing)
    val valuePresentation = ListingValueUtils.presentationFor(listing)
    val amenityLabels = remember(listing) { premiumAmenityLabels(listing) }
    val interaction = remember { MutableInteractionSource() }
    val pressScale = rememberDfPressScale(interaction)
    val reveal = rememberDfReveal(index = entranceIndex.coerceIn(0, 5))

    val areaLabel = listing.area?.takeIf { it > 0 }?.let { FormatUtils.formatArea(it) }
    val roomsLabel = listing.rooms?.takeIf { it > 0 }?.let { FormatUtils.formatRooms(it) }
    val floorLabel = listing.floor?.trim()?.takeIf { it.isNotBlank() }
        ?.let { DateUtils.toPersianDigits(it) }
    val yearLabel = listing.yearBuilt?.trim()?.takeIf { it.isNotBlank() }
        ?.let { DateUtils.toPersianDigits(it) }
    val specs = listOfNotNull(
        areaLabel?.let { "متراژ $it" },
        roomsLabel,
        floorLabel?.let { "طبقه $it" },
        yearLabel?.let { "سال $it" },
    )
    val secondaryTag = when {
        ListingRetentionUtils.isWarning(listing.retention) ->
            ListingRetentionUtils.badgeText(listing.retention?.daysRemaining) to DfThemeColors.warning()
        listing.isAddedToPersonal -> "فایل شخصی" to DfThemeColors.success()
        valuePresentation != null ->
            valuePresentation.shortLabel to valueTierAccent(valuePresentation.tier)
        else -> advertiserBadge.label to advertiserBadge.color
    }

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
                    .height(168.dp * LocalDensity.current.fontScale.coerceIn(1f, 1.5f))
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
            ) {
                DfListingImage(
                    thumbnailUrl = listing.thumbnailUrl,
                    onRemoteImageFailure = { healthReporter.report(listing.token) },
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0.0f to Color.Black.copy(alpha = 0.12f),
                                    0.45f to Color.Transparent,
                                    1.0f to Color.Black.copy(alpha = 0.76f),
                                ),
                            ),
                        ),
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 14.dp)
                        .width(3.dp)
                        .height(28.dp)
                        .clip(RoundedCornerShape(topStart = 3.dp, bottomStart = 3.dp))
                        .background(txAccent),
                )

                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ListingGlassTag(text = txLabel, accent = txAccent)
                    ListingGlassTag(text = secondaryTag.first, accent = secondaryTag.second)
                }

                if (primaryPrice != null) {
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(horizontal = AppSpacing.sm, vertical = AppSpacing.sm),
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
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AppSpacing.md, vertical = AppSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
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
                                tint = DfThemeColors.primary(),
                                modifier = Modifier.size(13.dp),
                            )
                            Text(
                                text = location,
                                style = AppTypography.meta,
                                color = DfThemeColors.textSecondary(),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false),
                            )
                        }
                    }
                }

                ListingSourceHealthBadge(listing.sourceHealth)

                if (specs.isNotEmpty()) {
                    Text(
                        text = specs.joinToString("  ·  "),
                        style = AppTypography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = DfThemeColors.textPrimary(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                if (secondaryPrices.isNotEmpty()) {
                    Text(
                        text = secondaryPrices.take(2).joinToString("  ·  ") { "${it.label} ${it.value}" },
                        style = AppTypography.bodyDescription,
                        color = DfThemeColors.textSecondary(),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                if (amenityLabels.isNotEmpty()) {
                    Text(
                        text = amenityLabels.joinToString("  ·  "),
                        style = AppTypography.meta,
                        color = DfThemeColors.textMuted(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                valuePresentation?.let { value ->
                    ListingValueInline(presentation = value)
                }

                val metaLine = buildList {
                    datasetLabel?.takeIf { it.isNotBlank() }?.let(::add)
                    if (secondaryTag.first != advertiserBadge.label) {
                        add(advertiserBadge.label)
                    }
                    listing.unitStatus?.takeIf { it.isNotBlank() }?.let(::add)
                }.distinct().joinToString(" · ")
                if (metaLine.isNotBlank()) {
                    Text(
                        text = metaLine,
                        style = AppTypography.labelSmall,
                        color = DfThemeColors.textMuted(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "جزئیات",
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
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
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

private fun premiumAmenityLabels(listing: ListingDto): List<String> {
    return buildList {
        if (listing.hasParking == true) add("پارکینگ")
        if (listing.hasStorage == true) add("انباری")
        if (listing.hasElevator == true) add("آسانسور")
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
            .take(2)
            .forEach(::add)
    }.distinct().take(4)
}

@Composable
private fun ListingValueInline(presentation: ListingValuePresentation) {
    val accent = valueTierAccent(presentation.tier)
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = when (presentation.tier) {
                ListingMarketTier.Under -> DfIcons.TrendingDown
                ListingMarketTier.Over -> DfIcons.TrendingUp
                else -> DfIcons.Scale
            },
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(14.dp),
        )
        Text(
            text = presentation.detailLabel,
            style = AppTypography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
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
        color = DfThemeColors.surfaceVariant().copy(alpha = 0.45f),
        border = FilingChrome.border(),
        modifier = Modifier
            .size(48.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = DfThemeColors.textSecondary(),
                modifier = Modifier.size(18.dp),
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
private fun ListingGlassTag(
    text: String,
    accent: Color,
) {
    Surface(
        shape = AppShapes.Chip,
        color = Color.Black.copy(alpha = 0.68f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.42f)),
        shadowElevation = 0.dp,
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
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
