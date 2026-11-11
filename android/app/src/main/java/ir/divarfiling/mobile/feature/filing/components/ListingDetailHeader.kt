package ir.divarfiling.mobile.feature.filing.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.FormatUtils
import ir.divarfiling.mobile.core.filing.ListingAdvertiserUtils
import ir.divarfiling.mobile.core.filing.ListingLocationUtils
import ir.divarfiling.mobile.core.filing.ListingMarketTier
import ir.divarfiling.mobile.core.filing.ListingValuePresentation
import ir.divarfiling.mobile.core.filing.ListingValueUtils
import ir.divarfiling.mobile.core.network.ListingDetailDto

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ListingDetailHeader(
    listing: ListingDetailDto,
    onCopyAdCode: () -> Unit,
    onAdvertiserAnalysisClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val advertiserBadge = ListingAdvertiserUtils.badgeStyle(listing)
    val hasAnalysis = ListingAdvertiserUtils.hasInteractiveAnalysis(listing)
    val locationParts = remember(listing) { ListingLocationUtils.parts(listing) }
    val location = remember(locationParts) { ListingLocationUtils.headline(locationParts) }
    val isRent = listing.rent != null || listing.deposit != null
    val marketPresentation = ListingValueUtils.presentationFor(listing.market)
    val floorLabel = when {
        !listing.floor.isNullOrBlank() && !listing.totalFloors.isNullOrBlank() ->
            "${listing.floor} از ${listing.totalFloors}"
        !listing.floor.isNullOrBlank() -> listing.floor
        else -> "—"
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = AppSpacing.screenHorizontal),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.cardGap),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = FilingChrome.shape,
            color = FilingChrome.surface(),
            border = FilingChrome.border(),
            shadowElevation = FilingChrome.elevationRaised,
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = listing.title ?: "—",
                    style = AppTypography.pageTitle,
                    fontWeight = FontWeight.Bold,
                    color = DfThemeColors.textPrimary(),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )

                if (location.isNotBlank()) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = DfIcons.MapPin,
                            contentDescription = null,
                            tint = DfThemeColors.error(),
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = location,
                            style = AppTypography.bodyDescription,
                            color = DfThemeColors.textSecondary(),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (hasAnalysis && onAdvertiserAnalysisClick != null) {
                        AdvertiserAnalysisChip(
                            label = ListingAdvertiserUtils.compactBadgeLabel(listing),
                            color = advertiserBadge.color,
                            background = advertiserBadge.background,
                            onClick = onAdvertiserAnalysisClick,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                    } else {
                        StatusChip(
                            label = advertiserBadge.label,
                            color = advertiserBadge.color,
                            background = advertiserBadge.background,
                        )
                    }
                    StatusChip(
                        label = if (listing.isExpired) "منقضی" else "فعال",
                        color = if (listing.isExpired) DfThemeColors.error() else DfThemeColors.success(),
                        background = if (listing.isExpired) {
                            DfThemeColors.errorContainer()
                        } else {
                            DfThemeColors.successContainer()
                        },
                    )
                }

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    listing.unitStatus?.takeIf { it.isNotBlank() }?.let { status ->
                        StatusChip(
                            label = status,
                            color = DfThemeColors.primary(),
                            background = DfThemeColors.primary().copy(alpha = 0.12f),
                        )
                    }
                    Surface(
                        onClick = onCopyAdCode,
                        shape = AppShapes.Chip,
                        color = DfThemeColors.surfaceVariant().copy(alpha = 0.55f),
                        shadowElevation = 0.dp,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "شناسه",
                                style = AppTypography.labelSmall,
                                color = DfThemeColors.textMuted(),
                                maxLines = 1,
                            )
                            Text(
                                text = listing.token.takeLast(8),
                                style = AppTypography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = DfThemeColors.textSecondary(),
                                maxLines = 1,
                            )
                            Icon(
                                imageVector = DfIcons.Copy,
                                contentDescription = "کپی کد آگهی",
                                tint = DfThemeColors.textMuted(),
                                modifier = Modifier.size(12.dp),
                            )
                        }
                    }
                }

                marketPresentation?.let { presentation ->
                    ListingMarketValueRow(presentation = presentation)
                }
            }
        }

        if (isRent) {
            // Match both rental price cards to the taller card even when the
            // amount wraps to a second line or the user increases font size.
            Row(
                modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.cardGap),
            ) {
                PriceHeroCard(
                    label = "ودیعه / رهن",
                    value = listing.deposit?.takeIf { it > 0 }?.let(FormatUtils::formatPriceToman) ?: "—",
                    hint = listing.deposit?.takeIf { it > 0 }?.let(FormatUtils::formatPriceShort),
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                PriceHeroCard(
                    label = "اجاره ماهانه",
                    value = listing.rent?.takeIf { it > 0 }?.let(FormatUtils::formatPriceToman) ?: "—",
                    hint = listing.rent?.takeIf { it > 0 }?.let(FormatUtils::formatPriceShort),
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
            }
        } else {
            PriceHeroCard(
                label = "قیمت فروش",
                value = listing.price?.takeIf { it > 0 }?.let(FormatUtils::formatPriceToman) ?: "—",
                hint = buildList {
                    listing.price?.takeIf { it > 0 }?.let { add(FormatUtils.formatPriceShort(it)) }
                    listing.pricePerSqm?.let { add("هر متر ${FormatUtils.formatPriceToman(it)}") }
                }.joinToString(" · ").ifBlank { null },
                modifier = Modifier.fillMaxWidth(),
                featured = true,
            )
        }

        ListingKeyStatsGrid(
            area = listing.area?.let { FormatUtils.formatArea(it) } ?: "—",
            rooms = listing.rooms?.let { FormatUtils.formatRooms(it) } ?: "—",
            floor = floorLabel,
            yearBuilt = listing.yearBuilt?.takeIf { it.isNotBlank() } ?: "—",
        )

        ListingCoreAmenityRow(listing = listing)
    }
}

@Composable
private fun ListingMarketValueRow(presentation: ListingValuePresentation) {
    val accent = when (presentation.tier) {
        ListingMarketTier.Under -> DfThemeColors.success()
        ListingMarketTier.Over -> DfThemeColors.error()
        ListingMarketTier.Fair -> DfThemeColors.warning()
        ListingMarketTier.Unknown -> DfThemeColors.textMuted()
    }
    val icon = when (presentation.tier) {
        ListingMarketTier.Under -> DfIcons.TrendingDown
        ListingMarketTier.Over -> DfIcons.TrendingUp
        else -> DfIcons.Scale
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = FilingChrome.shapeSmall,
        color = accent.copy(alpha = 0.08f),
        shadowElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(16.dp),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = "نسبت به بازار",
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdvertiserAnalysisChip(
    label: String,
    color: Color,
    background: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = AppShapes.Chip,
        color = background,
        shadowElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = DfIcons.WandSparkles,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(13.dp),
            )
            Text(
                text = label,
                style = AppTypography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = color,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
            Icon(
                imageVector = DfIcons.ChevronDown,
                contentDescription = "مشاهده تحلیل",
                tint = color.copy(alpha = 0.75f),
                modifier = Modifier.size(12.dp),
            )
        }
    }
}

@Composable
private fun StatusChip(
    label: String,
    color: Color,
    background: Color,
    icon: ImageVector? = null,
    onClick: (() -> Unit)? = null,
) {
    val chipModifier = if (onClick != null) {
        Modifier.clickable(onClick = onClick)
    } else {
        Modifier
    }
    Surface(
        shape = AppShapes.Chip,
        color = background,
        shadowElevation = 0.dp,
        modifier = chipModifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(12.dp),
                )
            }
            Text(
                text = label,
                style = AppTypography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = color,
            )
        }
    }
}

@Composable
private fun PriceHeroCard(
    label: String,
    value: String,
    hint: String?,
    modifier: Modifier = Modifier,
    featured: Boolean = false,
) {
    val gradient = Brush.linearGradient(
        colors = listOf(
            Color(0xFF6B5CE7),
            Color(0xFF4F3FC4),
            Color(0xFF2A1868),
        ),
    )
    if (featured) {
        Surface(
            modifier = modifier,
            shape = FilingChrome.shape,
            color = Color.Transparent,
            shadowElevation = FilingChrome.elevationRaised,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(gradient, FilingChrome.shape),
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 4.dp)
                        .size(88.dp)
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0x44C4B5FD), Color.Transparent),
                            ),
                            shape = CircleShape,
                        ),
                )
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = label,
                        style = AppTypography.labelSmall,
                        color = Color.White.copy(alpha = 0.82f),
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = value,
                        style = AppTypography.statNumber.copy(fontSize = 26.sp, lineHeight = 30.sp),
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (!hint.isNullOrBlank()) {
                        Text(
                            text = hint,
                            style = AppTypography.meta,
                            color = Color.White.copy(alpha = 0.78f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    } else {
        Surface(
            modifier = modifier,
            shape = FilingChrome.shape,
            color = FilingChrome.surface(),
            border = FilingChrome.border(emphasized = true),
            shadowElevation = FilingChrome.elevation,
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = label,
                    style = AppTypography.labelSmall,
                    color = DfThemeColors.primary(),
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = value,
                    style = AppTypography.sectionTitle,
                    fontWeight = FontWeight.Bold,
                    color = DfThemeColors.textPrimary(),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!hint.isNullOrBlank()) {
                    Text(
                        text = hint,
                        style = AppTypography.labelSmall,
                        color = DfThemeColors.textSecondary(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun ListingKeyStatsGrid(
    area: String,
    rooms: String,
    floor: String,
    yearBuilt: String,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = FilingChrome.shape,
        color = FilingChrome.surface(),
        border = FilingChrome.border(),
        shadowElevation = FilingChrome.elevation,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            KeyStatCell(label = "متراژ", value = area, modifier = Modifier.weight(1f))
            KeyStatDivider()
            KeyStatCell(label = "اتاق", value = rooms, modifier = Modifier.weight(1f))
            KeyStatDivider()
            KeyStatCell(label = "طبقه", value = floor, modifier = Modifier.weight(1f))
            KeyStatDivider()
            KeyStatCell(label = "سال", value = yearBuilt, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun KeyStatDivider() {
    Box(
        modifier = Modifier
            .padding(horizontal = 2.dp)
            .size(width = 1.dp, height = 28.dp)
            .background(DfThemeColors.outlineSubtle().copy(alpha = 0.55f)),
    )
}

@Composable
private fun KeyStatCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(horizontal = 6.dp),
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ListingCoreAmenityRow(listing: ListingDetailDto) {
    val chips = listOf(
        AmenityChipSpec("پارکینگ", listing.hasParking, DfIcons.Car),
        AmenityChipSpec("انباری", listing.hasStorage, DfIcons.Inbox),
        AmenityChipSpec("آسانسور", listing.hasElevator, DfIcons.Layers),
        AmenityChipSpec("بالکن", listing.hasBalcony, DfIcons.Home),
        AmenityChipSpec("لابی", listing.hasLobby, DfIcons.Building),
        AmenityChipSpec("استخر", listing.hasPool, DfIcons.Bath),
        AmenityChipSpec("روف گاردن", listing.hasRoofGarden, DfIcons.Sparkles),
        AmenityChipSpec("جکوزی", listing.hasJacuzzi, DfIcons.Bath),
        AmenityChipSpec("سالن ورزش", listing.hasGym, DfIcons.Trophy),
    ).filter { it.value == true }
    if (chips.isEmpty()) return

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = FilingChrome.shape,
        color = FilingChrome.surface(),
        border = FilingChrome.border(),
        shadowElevation = FilingChrome.elevation,
    ) {
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            chips.forEach { spec ->
                Surface(
                    shape = AppShapes.Chip,
                    color = DfThemeColors.success().copy(alpha = 0.1f),
                    border = BorderStroke(1.dp, DfThemeColors.success().copy(alpha = 0.2f)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = spec.icon,
                            contentDescription = null,
                            tint = DfThemeColors.success(),
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = spec.label,
                            style = AppTypography.labelSmall,
                            color = DfThemeColors.success(),
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }
    }
}

private data class AmenityChipSpec(
    val label: String,
    val value: Boolean?,
    val icon: ImageVector,
)
