package ir.divarfiling.mobile.feature.filing.components

import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.divarfiling.mobile.core.design.AppColors
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfListingImage
import ir.divarfiling.mobile.core.design.components.DfPremiumDropdownMenu
import ir.divarfiling.mobile.core.design.components.DfPremiumDropdownMenuItem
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
                modifier = Modifier.weight(1f).padding(end = AppSpacing.xs),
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
fun FilingDatasetCard(
    dataset: DatasetDto,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    selected: Boolean = false,
    onExport: () -> Unit = {},
    onDelete: () -> Unit = {},
    showLocation: Boolean = true,
    entranceIndex: Int = 0,
    modifier: Modifier = Modifier,
    onInsights: (() -> Unit)? = null,
    onMap: (() -> Unit)? = null,
) {
    var showMenu by remember { mutableStateOf(false) }
    val interaction = remember { MutableInteractionSource() }
    val pressScale = rememberDfPressScale(interaction)
    val reveal = rememberDfReveal(index = (8 + entranceIndex.coerceIn(0, 5)))
    val location = listOfNotNull(
        dataset.city?.takeIf { it.isNotBlank() },
        dataset.district?.takeIf { it.isNotBlank() },
    ).distinct().joinToString(" · ")
    val cardTitle = datasetDisplayTitle(dataset)
    val transaction = dataset.transactionType?.trim().orEmpty()
    val dealBadge = when {
        transaction.contains("اجاره") -> "رهن و اجاره"
        transaction.contains("رهن") -> "رهن"
        transaction.contains("پیش") && transaction.contains("فروش") -> "پیش‌فروش"
        transaction.contains("فروش") -> "فروش"
        transaction.isNotBlank() -> transaction
        else -> ""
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
    val compact = LocalConfiguration.current.screenWidthDp < 360 || LocalDensity.current.fontScale >= 1.3f
    val adsLabel = "${DateUtils.toPersianDigits(dataset.itemCount.toString())} آگهی"

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .combinedClickable(onClick = onClick, onLongClick = onLongClick ?: onClick)
            .dfReveal(reveal)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            },
        shape = FilingChrome.shape,
        color = FilingChrome.surface(),
        border = if (selected) androidx.compose.foundation.BorderStroke(2.dp, DfThemeColors.primary()) else FilingChrome.border(),
        shadowElevation = 0.dp,
    ) {
        Column(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 72.dp)
                .clip(FilingChrome.shape),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FilingDatasetThumb(
                hasCover = coverUrls.isNotEmpty(),
                thumbnailUrl = dataset.thumbnailUrl,
                fallbackUrls = datasetCoverFallbackUrls(dataset),
                modifier = Modifier
                    .padding(start = 8.dp, top = 6.dp, bottom = 6.dp)
                    .width(if (compact) 56.dp else 68.dp)
                    .height(if (compact) 56.dp else 64.dp)
                    .clip(AppShapes.CardSmall),
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = if (compact) 8.dp else 12.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = cardTitle,
                        style = AppTypography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = DfThemeColors.textPrimary(),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (showLocation && location.isNotBlank()) {
                        Row(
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
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(adsLabel, style = AppTypography.labelSmall,
                            color = DfThemeColors.textPrimary(), fontWeight = FontWeight.SemiBold,
                            maxLines = 1)
                        if (dealBadge.isNotBlank()) {
                            Text("·", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                            Text(dealBadge, style = AppTypography.labelSmall,
                                color = DfThemeColors.textSecondary(), maxLines = 1,
                                overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                        }
                    }
                    dateLabel?.let { jalaliDate ->
                        Text(
                            text = jalaliDate,
                            style = AppTypography.labelSmall,
                            color = DfThemeColors.textSecondary(),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            Column(
                modifier = Modifier
                    .padding(end = 2.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box {
                    IconButton(
                        onClick = { showMenu = true },
                        modifier = Modifier.size(48.dp),
                    ) {
                        Icon(
                            imageVector = DfIcons.MoreVertical,
                            contentDescription = "بیشتر",
                            tint = DfThemeColors.textSecondary(),
                            modifier = Modifier.size(17.dp),
                        )
                    }
                    DfPremiumDropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false },
                    ) {
                        DfPremiumDropdownMenuItem(
                            text = "مشاهده آگهی‌ها",
                            leadingIcon = DfIcons.LayoutList,
                            onClick = { showMenu = false; onClick() },
                        )
                        DfPremiumDropdownMenuItem(
                            text = "دریافت خروجی فایل",
                            leadingIcon = DfIcons.Download,
                            onClick = { showMenu = false; onExport() },
                        )
                        DfPremiumDropdownMenuItem(
                            text = "حذف فایل",
                            leadingIcon = DfIcons.Trash,
                            destructive = true,
                            onClick = { showMenu = false; onDelete() },
                        )
                    }
                }
            }
        }
        if(onInsights != null || onMap != null) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 2.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                onInsights?.let { action -> DatasetInlineAction("تحلیل بازار", DfIcons.BarChart, action, Modifier.weight(1f)) }
                onMap?.let { action -> DatasetInlineAction("نقشه", DfIcons.Map, action, Modifier.weight(1f)) }
                DatasetInlineAction("خروجی", DfIcons.Download, onExport, Modifier.weight(1f))
            }
        }
        }
    }
}

@Composable
private fun FilingDatasetThumb(
    hasCover: Boolean,
    thumbnailUrl: String?,
    fallbackUrls: List<String>,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier) {
        if (hasCover) {
            DfListingImage(
                thumbnailUrl = thumbnailUrl,
                images = fallbackUrls,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        } else {
            FilingFolderGlyph(
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
private fun FilingFolderGlyph(
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Icon(DfIcons.Folder, contentDescription = null, tint = AppColors.Amber, modifier = Modifier.size(34.dp))
    }
}

internal fun datasetCoverFallbackUrls(dataset: DatasetDto): List<String> =
    ListingImageUtils.datasetCoverFallbackUrls(dataset.thumbnailUrl, dataset.thumbnailUrls)

internal fun datasetDisplayTitle(dataset: DatasetDto): String =
    DatasetDisplayUtils.displayTitle(dataset)

@Composable
private fun DatasetInlineAction(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit, modifier: Modifier) {
    Surface(onClick = onClick, modifier = modifier, shape = FilingChrome.shapeSmall, color = Color.Transparent) {
        Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(horizontal = 3.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = DfThemeColors.primary(), modifier = Modifier.size(16.dp))
            Text(label, style = AppTypography.labelSmall, color = DfThemeColors.primary())
        }
    }
}
