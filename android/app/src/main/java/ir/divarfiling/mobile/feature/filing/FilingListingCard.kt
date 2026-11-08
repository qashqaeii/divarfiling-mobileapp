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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.divarfiling.mobile.core.design.AppColors
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.DivarFilingTheme
import ir.divarfiling.mobile.core.design.components.DfListingImage
import ir.divarfiling.mobile.core.design.components.dfReveal
import ir.divarfiling.mobile.core.design.components.rememberDfPressScale
import ir.divarfiling.mobile.core.design.components.rememberDfReveal
import ir.divarfiling.mobile.core.filing.ListingAdvertiserUtils
import ir.divarfiling.mobile.core.filing.ListingAmenityUtils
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
    val txColor = if (isRental) DfThemeColors.info() else DfThemeColors.primary()
    val accent = when {
        isRental -> AppColors.Blue
        txLabel.contains("رهن") -> AppColors.Amber
        else -> DfThemeColors.primary()
    }
    val location = listing.locationSummary?.takeIf { it.isNotBlank() }
        ?: listOfNotNull(listing.district, listing.city).filter { it.isNotBlank() }.joinToString("، ")
    val amenities = ListingAmenityUtils.buildAmenities(listing)
    val primaryPrice = ListingPriceUtils.primaryPriceLine(listing)
    val secondaryPrices = ListingPriceUtils.secondaryPriceLines(listing)
    val valuePresentation = ListingValueUtils.presentationFor(listing)
    val interaction = remember { MutableInteractionSource() }
    val pressScale = rememberDfPressScale(interaction)
    val reveal = rememberDfReveal(index = entranceIndex.coerceIn(0, 5))

    val specsLine = buildList {
        listing.area?.takeIf { it > 0 }?.let {
            add("${DateUtils.toPersianDigits(it.toString())} متر")
        }
        listing.rooms?.takeIf { it > 0 }?.let {
            add("${DateUtils.toPersianDigits(it.toString())} خواب")
        }
        listing.floor?.trim()?.takeIf { it.isNotBlank() }?.let { floor ->
            add("طبقه ${DateUtils.toPersianDigits(floor)}")
        }
        listing.yearBuilt?.trim()?.takeIf { it.isNotBlank() }?.let { year ->
            add("سال ${DateUtils.toPersianDigits(year)}")
        }
    }.joinToString(" · ")

    val amenitiesLine = amenities.take(3).joinToString(" · ") { it.label }

    val primaryTag = advertiserBadge
    val secondaryTag = valuePresentation?.let {
        ListingGlassTagData(it.shortLabel, valueTierAccent(it.tier))
    } ?: ListingGlassTagData(txLabel, txColor)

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
                    .height(148.dp)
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
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.08f),
                                    Color.Black.copy(alpha = 0.55f),
                                ),
                            ),
                        ),
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    ListingGlassTag(text = primaryTag.label, accent = primaryTag.color)
                    ListingGlassTag(text = secondaryTag.text, accent = secondaryTag.accent)
                    if (ListingRetentionUtils.isWarning(listing.retention)) {
                        ListingGlassTag(
                            text = ListingRetentionUtils.badgeText(listing.retention?.daysRemaining),
                            accent = DfThemeColors.warning(),
                        )
                    }
                }
                if (primaryPrice != null) {
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = primaryPrice.label,
                            style = AppTypography.labelSmall,
                            color = Color.White.copy(alpha = 0.78f),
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

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(
                        text = listing.title?.takeIf { it.isNotBlank() } ?: "بدون عنوان",
                        style = AppTypography.labelLarge,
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
                                tint = accent,
                                modifier = Modifier.size(13.dp),
                            )
                            Text(
                                text = location,
                                style = AppTypography.meta,
                                color = DfThemeColors.textSecondary(),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                if (specsLine.isNotBlank() || amenitiesLine.isNotBlank()) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (specsLine.isNotBlank()) {
                            Text(
                                text = specsLine,
                                style = AppTypography.bodyDescription,
                                fontWeight = FontWeight.Medium,
                                color = DfThemeColors.textPrimary(),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (amenitiesLine.isNotBlank()) {
                            Text(
                                text = amenitiesLine,
                                style = AppTypography.meta,
                                color = DfThemeColors.textMuted(),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                secondaryPrices.take(1).forEach { line ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = line.label,
                            style = AppTypography.labelSmall,
                            color = DfThemeColors.textMuted(),
                        )
                        Text(
                            text = line.value,
                            style = AppTypography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = DfThemeColors.textSecondary(),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                valuePresentation?.let { value ->
                    ListingValueInsightRow(presentation = value)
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
                    TextButton(
                        onClick = onClick,
                        modifier = Modifier.defaultMinSize(minHeight = 40.dp),
                    ) {
                        Text(
                            text = "مشاهده جزئیات",
                            style = AppTypography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = DfThemeColors.primary(),
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        if (onOpenDivar != null) {
                            TextButton(
                                onClick = onOpenDivar,
                                modifier = Modifier.defaultMinSize(minHeight = 40.dp),
                            ) {
                                Text(
                                    text = "دیوار",
                                    style = AppTypography.labelLarge,
                                    fontWeight = FontWeight.Medium,
                                    color = DfThemeColors.textSecondary(),
                                )
                            }
                        }
                        if (onShare != null) {
                            TextButton(
                                onClick = onShare,
                                modifier = Modifier.defaultMinSize(minHeight = 40.dp),
                            ) {
                                Text(
                                    text = "اشتراک",
                                    style = AppTypography.labelLarge,
                                    fontWeight = FontWeight.Medium,
                                    color = DfThemeColors.textSecondary(),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class ListingGlassTagData(val text: String, val accent: Color)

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
private fun ListingValueInsightRow(
    presentation: ListingValuePresentation,
) {
    val accent = valueTierAccent(presentation.tier)
    val container = valueTierContainer(presentation.tier)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f, fill = false),
        ) {
            Icon(
                imageVector = when (presentation.tier) {
                    ListingMarketTier.Under -> DfIcons.TrendingDown
                    ListingMarketTier.Over -> DfIcons.TrendingUp
                    else -> DfIcons.Scale
                },
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(15.dp),
            )
            Text(
                text = "ارزش بازار",
                style = AppTypography.labelSmall,
                color = DfThemeColors.textMuted(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Surface(
            shape = AppShapes.Chip,
            color = container.copy(alpha = if (DfThemeColors.isDark()) 0.42f else 0.82f),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.28f)),
        ) {
            Text(
                text = presentation.detailLabel,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                style = AppTypography.labelSmall,
                color = accent,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ListingGlassTag(
    text: String,
    accent: Color,
) {
    Surface(
        shape = AppShapes.Chip,
        color = Color.Black.copy(alpha = 0.4f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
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
                district = "ونک",
                city = "تهران",
                advertiserType = "مشاور",
                transactionType = "اجاره",
                featureHighlights = listOf("بالکن", "گرمایش: شوفاژ"),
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
