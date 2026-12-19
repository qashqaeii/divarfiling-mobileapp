package ir.divarfiling.mobile.feature.crm.components

import ir.divarfiling.mobile.core.design.components.DfRevealPattern
import ir.divarfiling.mobile.core.design.components.dfMotionReveal

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppElevations
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfColors
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.DivarFilingTheme
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.components.DfListingImage
import ir.divarfiling.mobile.core.network.PropertyDto
import ir.divarfiling.mobile.core.network.PropertyFolderBriefDto

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PropertyListCard(
    property: PropertyDto,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onDuplicate: (() -> Unit)? = null,
    selectionMode: Boolean = false,
    selected: Boolean = false,
    onToggleSelect: (() -> Unit)? = null,
    onArchiveDueClick: (() -> Unit)? = null,
) {
    var actionsExpanded by remember { mutableStateOf(false) }
    val compact = LocalConfiguration.current.screenWidthDp < 380 || LocalDensity.current.fontScale >= 1.25f || selectionMode
    val txStatus = property.transactionStatus ?: "فعال"
    val archived = property.isArchived
    val (statusColor, statusBg) = PropertyFilters.txStatusColors(txStatus)
    val dealAccent = PropertyFilters.dealModeAccent(property)
    val archiveDueColor = if (archived) archiveDueColorFromStatus(property.archiveDueStatus) else dealAccent
    val archiveDueLabel = property.archiveDueStatus?.label?.takeIf { it.isNotBlank() }
    val location = PropertyFilters.locationLabel(property)
    val cover = property.thumbnailUrl?.takeIf { it.isNotBlank() }
        ?: property.images.firstOrNull()

    Surface(
        onClick = {
            if (selectionMode) {
                onToggleSelect?.invoke()
            } else {
                onClick()
            }
        },
        modifier = modifier.fillMaxWidth().dfMotionReveal(DfRevealPattern.SoftScale).semantics { if (selectionMode) this.selected = selected },
        shape = AppShapes.Card,
        color = if (selected) androidx.compose.ui.graphics.lerp(DfThemeColors.surface(), DfThemeColors.primary(), 0.08f) else DfThemeColors.surface(),
        border = BorderStroke(
            if (selected) 1.5.dp else 1.dp,
            if (selected) DfThemeColors.primary() else DfThemeColors.cardOutline(),
        ),
        shadowElevation = AppElevations.none,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top,
            ) {
                if (selectionMode) {
                    Checkbox(
                        checked = selected,
                        onCheckedChange = { onToggleSelect?.invoke() },
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        property.dealMode?.let {
                            PropertyBadge(text = it, color = dealAccent, bg = dealAccent.copy(alpha = 0.12f))
                        }
                        PropertyBadge(text = txStatus, color = statusColor, bg = statusBg)
                        if (archived) {
                            PropertyBadge(
                                text = "بایگانی",
                                color = DfThemeColors.textSecondary(),
                                bg = DfThemeColors.surfaceVariant(),
                            )
                        }

                    }

                    Text(
                        text = property.title,
                        style = AppTypography.cardTitle,
                        fontWeight = FontWeight.Bold,
                        color = DfThemeColors.textPrimary(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )

                    if (!property.propertyCode.isNullOrBlank()) {
                        Text("کد ملک: ${property.propertyCode}", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                    }
                    if (!property.acquisitionSource.isNullOrBlank()) {
                        Text("منبع فایل: ${property.acquisitionSource}", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                    }

                    if (location != "—") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Icon(
                                imageVector = DfIcons.MapPin,
                                contentDescription = null,
                                tint = DfThemeColors.textMuted(),
                                modifier = Modifier.size(12.dp),
                            )
                            Text(
                                text = location,
                                style = AppTypography.labelSmall,
                                color = DfThemeColors.textSecondary(),
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }

                    if (archived) {
                        property.archiveReason?.takeIf { it.isNotBlank() }?.let { reason ->
                            Text(
                                text = reason,
                                style = AppTypography.labelSmall,
                                color = DfThemeColors.textSecondary(),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (archiveDueLabel != null || property.archiveReactivationDue != null) {
                            Surface(
                                onClick = { onArchiveDueClick?.invoke() },
                                enabled = onArchiveDueClick != null,
                                shape = AppShapes.Chip,
                                color = archiveDueColor.copy(alpha = 0.12f),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = DfIcons.Clock,
                                        contentDescription = null,
                                        tint = archiveDueColor,
                                        modifier = Modifier.size(12.dp),
                                    )
                                    Text(
                                        text = buildString {
                                            append(archiveDueLabel ?: "بدون سررسید")
                                            property.archiveDueStatus?.jalali?.takeIf { it.isNotBlank() }?.let {
                                                append(" · ")
                                                append(it)
                                            }
                                        },
                                        style = AppTypography.labelSmall,
                                        color = archiveDueColor,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        } else {
                            val archivedLabel = DateUtils.formatJalaliDateTime(property.archivedAt)
                                ?: DateUtils.formatJalaliDate(property.archivedAt)
                            if (!archivedLabel.isNullOrBlank()) {
                                Text(
                                    text = "بایگانی: $archivedLabel",
                                    style = AppTypography.labelSmall,
                                    color = DfThemeColors.textSecondary(),
                                )
                            }
                        }
                    }

                    val metrics = buildList {
                        PropertyFilters.formatArea(property.area)?.let { add(it) }
                        property.rooms?.takeIf { it.isNotBlank() }?.let { add("$it اتاق") }
                        PropertyFilters.formatFloor(property.floor, property.totalFloors)?.let { add(it) }
                    }
                    if (metrics.isNotEmpty()) {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            metrics.take(3).forEach { PropertyMetricChip(label = it) }
                        }
                    }



                    // Price gets the full text width; the update date lives on its own row.
                    // Rental amounts are intentionally split to avoid ellipsis on narrow phones.
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        val rental = PropertyFilters.isRentalDeal(property) ||
                            (!PropertyFilters.isSaleDeal(property) &&
                                (property.deposit ?: 0L) > 0L)
                        if (rental) {
                            val deposit = property.deposit?.takeIf { it > 0L }
                            val rent = property.rent?.takeIf { it > 0L }
                            val priceLines = buildList {
                                deposit?.let { add("رهن ${ir.divarfiling.mobile.core.design.FormatUtils.formatPriceShort(it)} تومان") }
                                rent?.let { add("اجاره ${ir.divarfiling.mobile.core.design.FormatUtils.formatPriceShort(it)} تومان") }
                            }
                            (priceLines.ifEmpty { listOf("مبلغ رهن و اجاره ثبت نشده") }).forEach { line ->
                                Text(
                                    text = line,
                                    style = AppTypography.cardTitle,
                                    fontWeight = FontWeight.Bold,
                                    color = DfThemeColors.textPrimary(),
                                    maxLines = 2,
                                )
                            }
                        } else {
                            Text(
                                text = PropertyFilters.priceSummary(property),
                                style = AppTypography.cardTitle,
                                fontWeight = FontWeight.Bold,
                                color = DfThemeColors.textPrimary(),
                                maxLines = 2,
                            )
                        }
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            val priceLabel = PropertyFilters.priceLabel(property)
                            if (priceLabel.isNotBlank()) {
                                Text(
                                    text = priceLabel,
                                    style = AppTypography.labelSmall,
                                    color = DfThemeColors.textSecondary(),
                                )
                            }
                            PropertyFilters.jalaliUpdated(property)?.let { updated ->
                                Text(
                                    text = updated,
                                    style = AppTypography.labelSmall,
                                    color = DfThemeColors.textSecondary(),
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(width = 76.dp, height = 88.dp)
                        .clip(AppShapes.CardSmall),
                ) {
                    DfListingImage(
                        thumbnailUrl = cover,
                        images = property.images,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                        shape = AppShapes.CardSmall,
                    )
                    // Show contrast treatment only when the photo count is displayed.
                    if (property.images.size > 1 && cover != null) Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height(28.dp)
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, Color.Black.copy(alpha = 0.78f)),
                                ),
                            ),
                    )
                    property.publishStatus?.takeIf { it.isNotBlank() }?.let { pub ->
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(6.dp)
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(PropertyFilters.publishDotColor(pub)),
                        )
                    }
                    if (property.images.size > 1 && cover != null) {
                        Text(
                            text = "${ir.divarfiling.mobile.core.design.DateUtils.toPersianDigits(property.images.size.toString())} عکس",
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(6.dp),
                            style = AppTypography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
                if (!selectionMode) {
                    Box {
                        IconButton(
                            onClick = { actionsExpanded = true },
                            modifier = Modifier.size(40.dp),
                        ) {
                            Icon(
                                imageVector = DfIcons.MoreVertical,
                                contentDescription = "اقدامات ملک",
                                tint = DfThemeColors.textSecondary(),
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        DropdownMenu(
                            expanded = actionsExpanded,
                            onDismissRequest = { actionsExpanded = false },
                        ) {
                            DropdownMenuItem(
                                text = { Text("مشاهده جزئیات") },
                                leadingIcon = {
                                    Icon(DfIcons.Building, contentDescription = null)
                                },
                                onClick = { actionsExpanded = false; onClick() },
                            )
                            if (onDuplicate != null) {
                                DropdownMenuItem(
                                    text = { Text("کپی فایل") },
                                    leadingIcon = {
                                        Icon(DfIcons.ClipboardList, contentDescription = null)
                                    },
                                    onClick = { actionsExpanded = false; onDuplicate() },
                                )
                            }
                            if (archived && onArchiveDueClick != null) {
                                DropdownMenuItem(
                                    text = { Text("مدیریت سررسید بایگانی") },
                                    leadingIcon = {
                                        Icon(DfIcons.Clock, contentDescription = null)
                                    },
                                    onClick = { actionsExpanded = false; onArchiveDueClick() },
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
private fun PropertyFolderBadge(folder: PropertyFolderBriefDto) {
    val color = parseFolderColor(folder.color)
    Surface(shape = AppShapes.Chip, color = color.copy(alpha = 0.12f)) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = folderIconVector(folder.icon),
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(11.dp),
            )
            Text(
                text = folder.name,
                style = AppTypography.labelSmall,
                color = color,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun PropertyBadge(text: String, color: Color, bg: Color) {
    Surface(shape = AppShapes.Chip, color = bg) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = AppTypography.labelSmall,
            color = color,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun PropertyMetricChip(label: String) {
    Surface(shape = AppShapes.Chip, color = DfThemeColors.surfaceVariant()) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = AppTypography.labelSmall,
            color = DfThemeColors.textSecondary(),
            fontWeight = FontWeight.Medium,
        )
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun PropertyListCardPreview() {
    DivarFilingTheme {
        PropertyListCard(
            property = PropertyDto(
                id = 1,
                title = "آپارتمان ۱۲۰ متری نوساز ولنجک",
                dealMode = "فروش",
                transactionStatus = "فعال",
                propertyType = "آپارتمان",
                publishStatus = "منتشرشده",
                neighborhood = "ولنجک",
                city = "تهران",
                salePrice = 28_500_000_000,
                area = 120.0,
                rooms = "3",
                updatedAt = "2026-06-28T10:00:00Z",
            ),
            onClick = {},
            modifier = Modifier.padding(AppSpacing.screenHorizontal),
        )
    }
}
