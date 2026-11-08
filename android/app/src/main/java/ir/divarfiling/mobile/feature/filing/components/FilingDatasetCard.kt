package ir.divarfiling.mobile.feature.filing.components

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppColors
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfListingImage
import ir.divarfiling.mobile.core.design.components.dfReveal
import ir.divarfiling.mobile.core.design.components.rememberDfPressScale
import ir.divarfiling.mobile.core.design.components.rememberDfReveal
import ir.divarfiling.mobile.core.filing.DatasetDisplayUtils
import ir.divarfiling.mobile.core.filing.ListingImageUtils
import ir.divarfiling.mobile.core.network.DatasetDto

@Composable
fun FilingDatasetsSection(
    title: String,
    count: Int,
    modifier: Modifier = Modifier,
    entranceIndex: Int = 7,
    content: @Composable () -> Unit,
) {
    val reveal = rememberDfReveal(index = entranceIndex)
    Column(
        modifier = modifier
            .padding(horizontal = AppSpacing.screenHorizontal)
            .dfReveal(reveal),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                style = AppTypography.sectionTitle,
                fontWeight = FontWeight.SemiBold,
                color = DfThemeColors.textPrimary(),
            )
            Surface(
                shape = AppShapes.Chip,
                color = DfThemeColors.primary().copy(alpha = 0.12f),
            ) {
                Text(
                    text = "${DateUtils.toPersianDigits(count.toString())} فایل",
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    style = AppTypography.labelSmall,
                    color = DfThemeColors.primary(),
                    fontWeight = FontWeight.Bold,
                )
            }
        }
        content()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilingDatasetCard(
    dataset: DatasetDto,
    onClick: () -> Unit,
    onExport: () -> Unit = {},
    onDelete: () -> Unit = {},
    showLocation: Boolean = true,
    entranceIndex: Int = 0,
    modifier: Modifier = Modifier,
) {
    var showMenu by remember { mutableStateOf(false) }
    val interaction = remember { MutableInteractionSource() }
    val pressScale = rememberDfPressScale(interaction)
    val reveal = rememberDfReveal(index = (8 + entranceIndex.coerceIn(0, 5)))
    val location = listOfNotNull(dataset.district, dataset.city).joinToString("، ")
    val format = dataset.fileFormat?.uppercase() ?: "JSON"
    val cardTitle = datasetDisplayTitle(dataset)
    val transaction = dataset.transactionType?.trim().orEmpty()
    val accent = when {
        transaction.contains("اجاره") -> AppColors.Blue
        transaction.contains("رهن") -> AppColors.Amber
        else -> DfThemeColors.primary()
    }
    val coverUrls = remember(dataset.id, dataset.thumbnailUrl, dataset.thumbnailUrls) {
        ListingImageUtils.buildGalleryUrls(
            dataset.thumbnailUrl,
            datasetCoverFallbackUrls(dataset),
        )
    }
    val dateLabel = (dataset.updatedAt ?: dataset.createdAt)?.let { timestamp ->
        DateUtils.formatJalaliDateTime(timestamp) ?: DateUtils.formatJalaliDate(timestamp)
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
        interactionSource = interaction,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(FilingChrome.shape),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(108.dp)
                    .background(accent.copy(alpha = 0.9f)),
            )
            Column(modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (coverUrls.isEmpty()) 56.dp else 88.dp)
                        .clip(RoundedCornerShape(topEnd = 16.dp)),
                ) {
                    if (coverUrls.isEmpty()) {
                        FilingDatasetCoverPlaceholder(
                            itemCount = dataset.itemCount,
                            format = format,
                            accent = accent,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        DfListingImage(
                            thumbnailUrl = dataset.thumbnailUrl,
                            images = datasetCoverFallbackUrls(dataset),
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop,
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.28f)),
                                    ),
                                ),
                        )
                    }
                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(8.dp),
                        shape = AppShapes.Chip,
                        color = Color.Black.copy(alpha = 0.45f),
                    ) {
                        Text(
                            text = "${DateUtils.toPersianDigits(dataset.itemCount.toString())} آگهی",
                            style = AppTypography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }

                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Text(
                            text = cardTitle,
                            modifier = Modifier.weight(1f),
                            style = AppTypography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = DfThemeColors.textPrimary(),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(0.dp)) {
                            IconButton(onClick = onExport, modifier = Modifier.size(32.dp)) {
                                Icon(
                                    imageVector = DfIcons.Download,
                                    contentDescription = "خروجی",
                                    tint = DfThemeColors.textSecondary(),
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                            Box {
                                IconButton(
                                    onClick = { showMenu = true },
                                    modifier = Modifier.size(32.dp),
                                ) {
                                    Icon(
                                        imageVector = DfIcons.MoreVertical,
                                        contentDescription = "بیشتر",
                                        tint = DfThemeColors.textSecondary(),
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                                DropdownMenu(
                                    expanded = showMenu,
                                    onDismissRequest = { showMenu = false },
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("مشاهده آگهی‌ها") },
                                        onClick = { showMenu = false; onClick() },
                                    )
                                    DropdownMenuItem(
                                        text = { Text("خروجی Excel / JSON") },
                                        onClick = { showMenu = false; onExport() },
                                    )
                                    DropdownMenuItem(
                                        text = {
                                            Text("حذف فایل", color = DfThemeColors.error())
                                        },
                                        onClick = { showMenu = false; onDelete() },
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        FormatBadge(format)
                        if (transaction.isNotBlank()) {
                            Surface(
                                shape = AppShapes.Chip,
                                color = accent.copy(alpha = 0.12f),
                            ) {
                                Text(
                                    text = transaction,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    style = AppTypography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = accent,
                                    maxLines = 1,
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (showLocation && location.isNotBlank()) {
                            Row(
                                modifier = Modifier.weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = DfIcons.MapPin,
                                    contentDescription = null,
                                    tint = DfThemeColors.primary(),
                                    modifier = Modifier.size(12.dp),
                                )
                                Text(
                                    text = location,
                                    style = AppTypography.meta,
                                    color = DfThemeColors.textSecondary(),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        } else {
                            Box(modifier = Modifier.weight(1f))
                        }
                        dateLabel?.let { jalaliDate ->
                            Text(
                                text = jalaliDate,
                                style = AppTypography.labelSmall,
                                color = DfThemeColors.textMuted(),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilingDatasetCoverPlaceholder(
    itemCount: Int,
    format: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.background(
            Brush.linearGradient(
                listOf(
                    accent.copy(alpha = 0.18f),
                    DfThemeColors.surfaceVariant(),
                ),
            ),
        ),
        contentAlignment = Alignment.CenterStart,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = DfIcons.Folder,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(22.dp),
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "پوشه استخراج",
                    style = AppTypography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = DfThemeColors.textPrimary(),
                )
                Text(
                    text = "${DateUtils.toPersianDigits(itemCount.toString())} آگهی · $format",
                    style = AppTypography.labelSmall,
                    color = DfThemeColors.textSecondary(),
                )
            }
        }
    }
}

internal fun datasetCoverFallbackUrls(dataset: DatasetDto): List<String> =
    ListingImageUtils.datasetCoverFallbackUrls(dataset.thumbnailUrl, dataset.thumbnailUrls)

internal fun datasetDisplayTitle(dataset: DatasetDto): String =
    DatasetDisplayUtils.displayTitle(dataset)

@Composable
private fun FormatBadge(format: String) {
    val (bg, fg) = when (format.uppercase()) {
        "CSV" -> AppColors.GreenLight to AppColors.OnSuccess
        "XLSX", "XLS" -> AppColors.SuccessContainer to AppColors.OnSuccess
        else -> DfThemeColors.primary().copy(alpha = 0.12f) to DfThemeColors.primary()
    }
    Surface(shape = AppShapes.Chip, color = bg) {
        Text(
            text = format,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            style = AppTypography.labelSmall,
            color = fg,
            fontWeight = FontWeight.Bold,
        )
    }
}
