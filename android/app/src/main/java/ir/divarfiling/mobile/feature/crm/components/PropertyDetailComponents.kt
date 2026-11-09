package ir.divarfiling.mobile.feature.crm.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.R
import ir.divarfiling.mobile.core.design.AppElevations
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfColors
import ir.divarfiling.mobile.core.design.DfComponentSpec
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfDecorIcons
import ir.divarfiling.mobile.core.design.components.DfDecorImage
import ir.divarfiling.mobile.core.design.components.DfDropdown
import ir.divarfiling.mobile.core.design.components.DfMoreAction
import ir.divarfiling.mobile.core.design.components.DfMoreActionsSheet
import ir.divarfiling.mobile.core.design.FormatUtils
import ir.divarfiling.mobile.core.design.components.DfImageGallery
import ir.divarfiling.mobile.core.design.components.DfListingImage
import ir.divarfiling.mobile.core.design.components.DfSheetOptionRow
import ir.divarfiling.mobile.core.network.PropertyDetailData
import ir.divarfiling.mobile.core.network.PropertyDto
import ir.divarfiling.mobile.feature.crm.CrmConstants

@Composable
fun PropertyFileAccessPanel(
    detail: PropertyDetailData,
    onTeamShare: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val property = detail.property
    val publicShare = detail.publicShare
    val agencyCopy = detail.agencySpaceProvenance

    var expanded by rememberSaveable(property.id.toString()) { mutableStateOf(false) }
    val publicActive = publicShare?.let { it.isActive && it.shareUrl.isNotBlank() } == true
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = AppShapes.Card,
        color = DfThemeColors.surface(),
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
        shadowElevation = AppElevations.subtle,
    ) {
        Column(
            modifier = Modifier.padding(AppSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        ) {
            Surface(
                onClick = { expanded = !expanded },
                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 56.dp),
                color = Color.Transparent,
                shape = AppShapes.CardSmall,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = AppShapes.CardSmall,
                        color = DfThemeColors.primaryContainer(),
                    ) {
                        Icon(
                            DfIcons.Lock,
                            contentDescription = null,
                            tint = DfThemeColors.primary(),
                            modifier = Modifier.padding(10.dp).size(20.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "دسترسی و انتشار",
                            style = AppTypography.cardTitle,
                            fontWeight = FontWeight.Bold,
                            color = DfThemeColors.textPrimary(),
                        )
                        Text(
                            if (publicActive) "لینک عمومی فعال · ${publicShare?.viewCount ?: 0} بازدید"
                            else if (detail.canEdit) "مدیریت فایل و اشتراک‌گذاری"
                            else "دسترسی مشاهده فایل",
                            style = AppTypography.labelSmall,
                            color = DfThemeColors.textMuted(),
                        )
                    }
                    Icon(
                        if (expanded) DfIcons.ChevronUp else DfIcons.ChevronDown,
                        contentDescription = if (expanded) "بستن دسترسی و انتشار" else "باز کردن دسترسی و انتشار",
                        tint = DfThemeColors.primary(),
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            if (expanded) {
                androidx.compose.material3.HorizontalDivider(
                    color = DfThemeColors.outlineSubtle().copy(alpha = 0.65f),
                )
            PropertyAccessRow(
                label = "مالکیت",
                value = if (detail.canEdit) "شما — ویرایش و مدیریت" else "فقط مشاهده",
                accent = if (detail.canEdit) DfThemeColors.success() else DfThemeColors.textSecondary(),
            )
            PropertyAccessRow(
                label = "انتشار شخصی",
                value = property.publishStatus?.takeIf { it.isNotBlank() } ?: "ثبت نشده",
                accent = PropertyFilters.publishDotColor(property.publishStatus),
            )
            if (detail.maskSensitive) {
                PropertyAccessRow(
                    label = "حالت محرمانه",
                    value = "یادداشت و مدارک در اشتراک مخفی می‌مانند",
                    accent = DfThemeColors.warning(),
                )
            }
            publicShare?.let { share ->
                val active = share.isActive && share.shareUrl.isNotBlank()
                PropertyAccessRow(
                    label = "لینک عمومی",
                    value = if (active) {
                        "فعال · ${share.viewCount} بازدید"
                    } else {
                        "غیرفعال"
                    },
                    accent = if (active) DfThemeColors.info() else DfThemeColors.textMuted(),
                )
            }
            agencyCopy?.takeIf { it.label.isNotBlank() || it.publisherName.isNotBlank() }?.let { provenance ->
                PropertyAccessRow(
                    label = "منبع آژانس",
                    value = listOfNotNull(
                        provenance.label.takeIf { it.isNotBlank() },
                        provenance.publisherName.takeIf { it.isNotBlank() }?.let { "ناشر: $it" },
                    ).joinToString(" · "),
                    accent = DfThemeColors.primary(),
                )
            }
            if (detail.canEdit && onTeamShare != null) {
                TextButton(onClick = onTeamShare, modifier = Modifier.align(Alignment.End)) {
                    Text("مدیریت اشتراک با تیم", color = DfThemeColors.primary(), fontWeight = FontWeight.SemiBold)
                }
            }
        }
                }
        }
    }
}

@Composable
private fun PropertyAccessRow(
    label: String,
    value: String,
    accent: Color,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 44.dp)
            .padding(vertical = 9.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            label,
            style = AppTypography.labelSmall,
            color = DfThemeColors.textMuted(),
            modifier = Modifier.weight(0.36f),
        )
        Text(
            value,
            style = AppTypography.labelLarge,
            fontWeight = FontWeight.Medium,
            color = accent,
            modifier = Modifier.weight(0.64f),
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

fun propertyDetailImageUrls(property: PropertyDto): List<String> {
    val thumb = property.thumbnailUrl?.takeIf { it.isNotBlank() }
    val images = property.images.filter { it.isNotBlank() }
    return buildList {
        thumb?.let { add(it) }
        images.forEach { url -> if (url !in this) add(url) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PropertyDetailMediaHeader(
    property: PropertyDto,
    contactCount: Int,
    dealAccent: Color,
    statusColor: Color,
    statusBg: Color,
    txStatus: String,
    onBack: () -> Unit,
    onEdit: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val imageUrls = propertyDetailImageUrls(property)
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            if (imageUrls.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(252.dp)
                        .background(
                            Brush.linearGradient(
                                listOf(dealAccent.copy(alpha = 0.25f), DfThemeColors.primaryContainer()),
                            ),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = PropertyFilters.propertyTypeIcon(property.propertyType),
                        contentDescription = null,
                        tint = dealAccent,
                        modifier = Modifier.size(56.dp),
                    )
                }
            } else {
                DfImageGallery(
                    images = imageUrls,
                    modifier = Modifier.fillMaxWidth(),
                    heroHeight = 252.dp,
                )
            }
            onEdit?.let { edit ->
                Surface(
                    onClick = edit,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(top = AppSpacing.sm, start = AppSpacing.screenHorizontal),
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.58f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.32f)),
                    shadowElevation = 4.dp,
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(48.dp)) {
                        Icon(
                            imageVector = DfIcons.Pencil,
                            contentDescription = "ویرایش فایل شخصی",
                            tint = Color.White,
                            modifier = Modifier.size(21.dp),
                        )
                    }
                }
            }
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = AppSpacing.sm, end = AppSpacing.screenHorizontal)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.35f)),
            ) {
                Icon(DfIcons.ChevronLeft, contentDescription = "بازگشت", tint = Color.White)
            }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.screenHorizontal),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            Text(
                text = property.title,
                style = AppTypography.sectionTitle,
                fontWeight = FontWeight.Bold,
                color = DfThemeColors.textPrimary(),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
            val location = PropertyFilters.locationLabel(property)
            if (location != "—") {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(DfIcons.MapPin, null, tint = DfThemeColors.textMuted(), modifier = Modifier.size(14.dp))
                    Text(location, style = AppTypography.labelLarge, color = DfThemeColors.textSecondary(), maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
            PropertyDetailPriceBoard(property = property, accent = dealAccent)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                property.area?.let {
                    PropertyDetailMediaKpi(
                        label = PropertyFilters.formatArea(it).orEmpty(),
                        icon = DfIcons.Ruler,
                        modifier = Modifier.weight(1f),
                    )
                }
                property.rooms?.takeIf { it.isNotBlank() }?.let {
                    PropertyDetailMediaKpi(label = "$it اتاق", icon = DfIcons.Bed, modifier = Modifier.weight(1f))
                }
                PropertyDetailMediaKpi(
                    label = "$contactCount مخاطب",
                    icon = DfIcons.Users,
                    modifier = Modifier.weight(1f),
                )
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                property.dealMode?.let { PropertyDetailStatusChip(it, dealAccent) }
                PropertyDetailStatusChip(txStatus, statusColor)
                property.publishStatus?.takeIf { it.isNotBlank() }?.let {
                    PropertyDetailStatusChip(it, PropertyFilters.publishDotColor(it))
                }
                property.propertyType?.takeIf { it.isNotBlank() }?.let {
                    PropertyDetailStatusChip(it, DfThemeColors.textSecondary())
                }
            }
        }
    }
}

@Composable
private fun PropertyDetailMediaKpi(
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = AppShapes.CardSmall,
        color = DfThemeColors.surface().copy(alpha = 0.88f),
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle().copy(alpha = 0.75f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 5.dp, vertical = 11.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = DfThemeColors.primaryContainer().copy(alpha = 0.65f),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = DfThemeColors.primary(),
                    modifier = Modifier.padding(7.dp).size(17.dp),
                )
            }
            Text(
                text = label,
                style = AppTypography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = DfThemeColors.textPrimary(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun PropertyDetailStatusChip(text: String, accent: Color) {
    Surface(
        shape = AppShapes.Chip,
        color = accent.copy(alpha = 0.09f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.18f)),
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
            style = AppTypography.labelSmall,
            color = accent,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun PropertyDetailContent(
    property: PropertyDto,
    isSubmitting: Boolean,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onShare: () -> Unit,
    onWhatsApp: () -> Unit,
    onCopyLink: () -> Unit,
    onOpenLink: (() -> Unit)?,
    onStatusChange: (String) -> Unit,
    onDelete: () -> Unit,
) {
    val dealAccent = PropertyFilters.dealModeAccent(property)
    val txStatus = property.transactionStatus ?: "فعال"
    val (statusColor, statusBg) = PropertyFilters.txStatusColors(txStatus)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = AppSpacing.xxxl),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.cardGap),
    ) {
        item {
            PropertyDetailMediaHeader(
                property = property,
                contactCount = 0,
                dealAccent = dealAccent,
                statusColor = statusColor,
                statusBg = statusBg,
                txStatus = txStatus,
                onBack = onBack,
                onEdit = onEdit,
            )
        }

        item {
            PropertyDetailSpecsGrid(
                property = property,
                modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
            )
        }

        item {
            PropertyDetailAmenities(
                property = property,
                modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
            )
        }

        item {
            PropertyDetailQuickActions(
                onEdit = onEdit,
                onShare = onShare,
                onWhatsApp = onWhatsApp,
                onCopyLink = onCopyLink,
                onOpenLink = onOpenLink,
                modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
            )
        }

        item {
            PropertyTxStatusSection(
                currentStatus = txStatus,
                isSubmitting = isSubmitting,
                onStatusChange = onStatusChange,
                modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
            )
        }

        property.address?.takeIf { it.isNotBlank() }?.let { address ->
            item {
                PropertyDetailInfoCard(
                    iconRes = DfDecorIcons.MapPin,
                    title = "آدرس",
                    body = address,
                    modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                )
            }
        }

        property.notes?.takeIf { it.isNotBlank() }?.let { notes ->
            item {
                PropertyDetailInfoCard(
                    iconRes = DfDecorIcons.StickyNote,
                    title = "یادداشت",
                    body = notes,
                    modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                )
            }
        }

        property.token?.takeIf { it.isNotBlank() }?.let { token ->
            item {
                PropertyDetailMetaCard(
                    token = token,
                    updatedLabel = PropertyFilters.jalaliUpdated(property),
                    modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                )
            }
        }

        item {
            TextButton(
                onClick = onDelete,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AppSpacing.screenHorizontal),
                enabled = !isSubmitting,
            ) {
                Text("حذف فایل شخصی", color = DfThemeColors.error())
            }
        }
    }
}

@Composable
private fun PropertyDetailSummaryCard(
    property: PropertyDto,
    dealAccent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = AppShapes.Card,
        color = DfThemeColors.surface(),
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
        shadowElevation = AppElevations.subtle,
    ) {
        Column(
            modifier = Modifier.padding(AppSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        ) {
            Text("خلاصه فایل", style = AppTypography.labelSmall, fontWeight = FontWeight.SemiBold, color = DfThemeColors.textMuted())
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            ) {
                PropertySummaryChip(
                    icon = DfIcons.Tag,
                    label = "معامله",
                    value = property.dealMode ?: "—",
                    accent = dealAccent,
                    modifier = Modifier.weight(1f),
                )
                PropertySummaryChip(
                    icon = DfIcons.Zap,
                    label = "وضعیت",
                    value = property.transactionStatus ?: "فعال",
                    accent = PropertyFilters.txStatusColors(property.transactionStatus).first,
                    modifier = Modifier.weight(1f),
                )
            }
            property.publishStatus?.takeIf { it.isNotBlank() }?.let { pub ->
                PropertySummaryChip(
                    icon = DfIcons.ExternalLink,
                    label = "انتشار",
                    value = pub,
                    accent = PropertyFilters.publishDotColor(pub),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun PropertySummaryChip(
    icon: ImageVector,
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = AppShapes.CardSmall,
        color = accent.copy(alpha = 0.08f),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, null, tint = accent, modifier = Modifier.size(16.dp))
            Column {
                Text(label, style = AppTypography.labelSmall, color = DfThemeColors.textMuted())
                Text(value, style = AppTypography.labelLarge, fontWeight = FontWeight.Bold, color = accent, maxLines = 1)
            }
        }
    }
}

@Composable
fun PropertyDetailPriceBoard(
    property: PropertyDto,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = AppShapes.Card,
        color = DfThemeColors.surface(),
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
        shadowElevation = AppElevations.subtle,
    ) {
        Column(
            modifier = Modifier.padding(AppSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            Text(
                "قیمت‌گذاری",
                style = AppTypography.cardTitle,
                fontWeight = FontWeight.Bold,
                color = DfThemeColors.textPrimary(),
            )
            val deal = property.dealMode.orEmpty().lowercase()
            val rental = deal.contains("اجاره") || deal.contains("رهن") ||
                deal.contains("rent") || deal.contains("lease")
            val sale = deal.contains("فروش") || deal.contains("sale") || deal.contains("buy")
            val showRental = rental || (!sale && (property.deposit ?: 0L) > 0L)
            val showSale = sale || (!rental && !showRental)
            val validSale = property.salePrice?.takeIf { it > 0L }
            val validDeposit = property.deposit?.takeIf { it > 0L }
            val validRent = property.rent?.takeIf { it > 0L }
            if (showRental) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                ) {
                    PropertyPriceCell(
                        "رهن",
                        validDeposit?.let(FormatUtils::formatPriceToman) ?: "ثبت نشده",
                        DfThemeColors.info(),
                        Modifier.weight(1f),
                    )
                    PropertyPriceCell(
                        "اجاره",
                        validRent?.let(FormatUtils::formatPriceToman) ?: "ثبت نشده",
                        DfThemeColors.warning(),
                        Modifier.weight(1f),
                    )
                }
            } else if (showSale) {
                PropertyPriceCell(
                    "قیمت فروش",
                    validSale?.let(FormatUtils::formatPriceToman) ?: "ثبت نشده",
                    accent,
                    Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun PropertyPriceCell(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = AppShapes.CardSmall,
        color = color.copy(alpha = 0.08f),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(label, style = AppTypography.labelSmall, color = DfThemeColors.textMuted())
            Text(value, style = AppTypography.labelLarge, fontWeight = FontWeight.Bold, color = color, maxLines = 2)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PropertyDetailSpecsGrid(
    property: PropertyDto,
    modifier: Modifier = Modifier,
) {
    val specs = PropertyFilters.allSpecs(property)
    if (specs.isEmpty()) return

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = AppShapes.Card,
        color = DfThemeColors.surface(),
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
        shadowElevation = AppElevations.subtle,
    ) {
        Column(
            modifier = Modifier.padding(AppSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            Text("مشخصات ملک", style = AppTypography.cardTitle, fontWeight = FontWeight.Bold)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            ) {
                specs.forEach { (label, value) ->
                    PropertySpecTile(label = label, value = value, icon = specIcon(label))
                }
            }
        }
    }
}

@Composable
private fun PropertySpecTile(label: String, value: String, icon: ImageVector) {
    Surface(
        shape = AppShapes.CardSmall,
        color = DfThemeColors.surfaceVariant().copy(alpha = 0.55f),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(AppShapes.IconContainer)
                    .background(DfColors.PurpleContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, null, tint = DfColors.Purple, modifier = Modifier.size(14.dp))
            }
            Column {
                Text(label, style = AppTypography.labelSmall, color = DfColors.TextMuted)
                Text(value, style = AppTypography.labelLarge, fontWeight = FontWeight.SemiBold, color = DfColors.TextPrimary)
            }
        }
    }
}

private fun specIcon(label: String): ImageVector = when {
    label.contains("متراژ") -> DfIcons.Ruler
    label.contains("اتاق") -> DfIcons.Bed
    label.contains("طبقه") -> DfIcons.Building
    label.contains("ساخت") -> DfIcons.Calendar
    label.contains("موقعیت") -> DfIcons.MapPin
    label.contains("نوع") -> DfIcons.Home
    else -> DfIcons.Tag
}

@Composable
fun PropertyDetailAmenities(
    property: PropertyDto,
    modifier: Modifier = Modifier,
    profile: ir.divarfiling.mobile.core.network.ListingFeatureProfileDto? = null,
) {
    val parking = PropertyAmenityResolver.effectiveParking(property, profile)
    val storage = PropertyAmenityResolver.effectiveStorage(property, profile)
    val elevator = PropertyAmenityResolver.effectiveElevator(property, profile)
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = AppShapes.Card,
        color = DfThemeColors.surface(),
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
        shadowElevation = AppElevations.subtle,
    ) {
        Column(
            modifier = Modifier.padding(AppSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            Text("امکانات", style = AppTypography.cardTitle, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                PropertyAmenityChip(
                    label = "پارکینگ",
                    iconRes = DfDecorIcons.Car,
                    hasFeature = parking,
                )
                PropertyAmenityChip(
                    label = "انباری",
                    iconRes = DfDecorIcons.Storage,
                    hasFeature = storage,
                )
                PropertyAmenityChip(
                    label = "آسانسور",
                    iconRes = DfDecorIcons.Elevator,
                    hasFeature = elevator,
                )
            }
        }
    }
}

@Composable
private fun PropertyAmenityChip(
    label: String,
    hasFeature: Boolean?,
    icon: ImageVector? = null,
    iconRes: Int? = null,
) {
    val isYes = hasFeature == true
    val color = when (hasFeature) {
        true -> DfColors.Green
        false -> DfColors.TextMuted
        null -> DfColors.Amber
    }
    val bg = when (hasFeature) {
        true -> DfColors.GreenLight
        false -> DfColors.SurfaceVariant
        null -> DfColors.AmberLight
    }
    Surface(shape = AppShapes.Chip, color = bg) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            when {
                iconRes != null -> DfDecorImage(resId = iconRes, size = 14.dp)
                icon != null -> Icon(icon, null, tint = color, modifier = Modifier.size(14.dp))
            }
            Column {
                Text(label, style = AppTypography.labelSmall, color = color, fontWeight = FontWeight.Medium)
                Text(
                    PropertyAmenityResolver.label(hasFeature),
                    style = AppTypography.labelSmall,
                    color = color,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
fun PropertyDetailQuickActions(
    onEdit: () -> Unit,
    onShare: () -> Unit,
    onWhatsApp: () -> Unit,
    onCopyLink: () -> Unit,
    onOpenLink: (() -> Unit)?,
    modifier: Modifier = Modifier,
    onDelete: (() -> Unit)? = null,
    onDuplicate: (() -> Unit)? = null,
    onCreateDeal: (() -> Unit)? = null,
    onTeamShare: (() -> Unit)? = null,
    onAgencySpace: (() -> Unit)? = null,
    onContentStudio: (() -> Unit)? = null,
) {
    var showMore by remember { mutableStateOf(false) }
    val moreActions = buildList {
        add(DfMoreAction("ویرایش", onEdit, DfIcons.Pencil))
        onCreateDeal?.let { add(DfMoreAction("معامله جدید", it, DfIcons.Handshake)) }
        onTeamShare?.let { add(DfMoreAction("اشتراک با تیم", it, DfIcons.Users)) }
        onAgencySpace?.let { add(DfMoreAction("فضای آژانس", it, DfIcons.Layers)) }
        onDuplicate?.let { add(DfMoreAction("کپی فایل", it, DfIcons.ClipboardList)) }
        add(DfMoreAction("کپی لینک", onCopyLink, DfIcons.Copy))
        if (onOpenLink != null) add(DfMoreAction("مشاهده در دیوار", onOpenLink, DfIcons.ExternalLink))
        onDelete?.let { add(DfMoreAction("حذف ملک", it, DfIcons.Trash, destructive = true)) }
    }
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onContentStudio != null) {
            PropertyQuickAction(
                label = "استودیو",
                icon = DfIcons.Sparkles,
                bg = DfThemeColors.primaryContainer(),
                tint = DfThemeColors.primary(),
                onClick = onContentStudio,
                modifier = Modifier.weight(1f),
            )
        }
        PropertyQuickAction(
            label = "اشتراک",
            icon = DfIcons.Share2,
            bg = DfThemeColors.primaryContainer(),
            tint = DfThemeColors.primary(),
            onClick = onShare,
            modifier = Modifier.weight(1f),
        )
        PropertyQuickAction(
            label = "واتساپ",
            iconRes = R.drawable.ic_whatsapp,
            tintIconRes = true,
            bg = DfThemeColors.success().copy(alpha = 0.11f),
            tint = DfThemeColors.success(),
            onClick = onWhatsApp,
            modifier = Modifier.weight(1f),
        )
        PropertyQuickAction(
            label = "بیشتر",
            icon = DfIcons.MoreVertical,
            bg = DfThemeColors.surfaceVariant(),
            tint = DfThemeColors.primary(),
            onClick = { showMore = true },
            modifier = Modifier.weight(1f),
        )
    }
    DfMoreActionsSheet(
        visible = showMore,
        onDismiss = { showMore = false },
        actions = moreActions,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PropertyQuickAction(
    label: String,
    onClick: () -> Unit,
    bg: Color,
    tint: Color,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    iconRes: Int? = null,
    tintIconRes: Boolean = false,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minHeight = 92.dp),
        shape = AppShapes.Card,
        color = DfThemeColors.surface().copy(alpha = 0.94f),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.20f)),
        shadowElevation = AppElevations.subtle,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 13.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = bg.copy(alpha = 0.9f),
                border = BorderStroke(1.dp, tint.copy(alpha = 0.12f)),
            ) {
                Box(
                    modifier = Modifier.size(40.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    when {
                        icon != null -> Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = tint,
                            modifier = Modifier.size(22.dp),
                        )
                        iconRes != null && tintIconRes -> Icon(
                            painter = painterResource(iconRes),
                            contentDescription = null,
                            tint = tint,
                            modifier = Modifier.size(22.dp),
                        )
                        iconRes != null -> Image(
                            painter = painterResource(iconRes),
                            contentDescription = null,
                            modifier = Modifier.size(22.dp),
                            contentScale = ContentScale.Fit,
                        )
                    }
                }
            }
            Text(
                text = label,
                style = AppTypography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = DfThemeColors.textPrimary(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun PropertyTxStatusSection(
    currentStatus: String,
    isSubmitting: Boolean,
    onStatusChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = AppShapes.Card,
        color = DfThemeColors.surface(),
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
    ) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(AppSpacing.sm),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("وضعیت معامله", style = AppTypography.cardTitle, fontWeight = FontWeight.SemiBold, color = DfThemeColors.textSecondary())
            if (isSubmitting) {
                Text("در حال به‌روزرسانی…", style = AppTypography.labelSmall, color = DfThemeColors.primary())
            }
        }
        DfDropdown(
            label = "انتخاب وضعیت",
            value = currentStatus,
            options = CrmConstants.PROPERTY_TX_STATUSES,
            enabled = enabled && !isSubmitting,
            onSelect = { status ->
                if (status != currentStatus) onStatusChange(status)
            },
        )
    }
    }
}

@Composable
private fun PropertyDetailInfoCard(
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    iconRes: Int? = null,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = AppShapes.Card,
        color = DfThemeColors.surface(),
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
        shadowElevation = AppElevations.subtle,
    ) {
        Column(
            modifier = Modifier.padding(AppSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                when {
                    iconRes != null -> DfDecorImage(resId = iconRes, size = 16.dp)
                    icon != null -> Icon(icon, null, tint = DfColors.Purple, modifier = Modifier.size(16.dp))
                }
                Text(title, style = AppTypography.cardTitle, fontWeight = FontWeight.Bold)
            }
            Text(body, style = AppTypography.bodyDescription, color = DfColors.TextSecondary)
        }
    }
}

@Composable
private fun PropertyDetailMetaCard(
    token: String,
    updatedLabel: String?,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = AppShapes.Card,
        color = DfColors.SurfaceVariant.copy(alpha = 0.45f),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppSpacing.sm),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text("شناسه فایل", style = AppTypography.labelSmall, color = DfColors.TextMuted)
                Text(token, style = AppTypography.bodyDescription, fontWeight = FontWeight.Medium)
            }
            updatedLabel?.let {
                Text(it, style = AppTypography.labelSmall, color = DfColors.TextMuted)
            }
        }
    }
}

@Composable
private fun PropertyDetailBadge(text: String, color: Color, bg: Color) {
    Surface(shape = AppShapes.Chip, color = bg) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            style = AppTypography.labelSmall,
            color = color,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
