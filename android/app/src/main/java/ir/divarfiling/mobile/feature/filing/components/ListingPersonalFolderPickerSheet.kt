package ir.divarfiling.mobile.feature.filing.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.FormatUtils
import ir.divarfiling.mobile.core.design.components.DfAsyncImage
import ir.divarfiling.mobile.core.design.components.DfErrorBanner
import ir.divarfiling.mobile.core.design.components.DfSecondaryButton
import ir.divarfiling.mobile.core.design.components.DfSheetActions
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold
import ir.divarfiling.mobile.core.filing.ListingImageUtils
import ir.divarfiling.mobile.core.network.ListingDetailDto
import ir.divarfiling.mobile.core.network.PropertyFolderDto
import ir.divarfiling.mobile.feature.crm.components.PropertyFolderIconBadge
import ir.divarfiling.mobile.feature.crm.components.ZonkanBrandIcon

private sealed interface FolderListItem {
    data class CabinetHeader(val label: String, val count: Int) : FolderListItem
    data class FolderRow(val folder: PropertyFolderDto) : FolderListItem
}

@Suppress("UNUSED_PARAMETER")
@Composable
fun ListingPersonalFolderPickerSheet(
    listing: ListingDetailDto,
    folders: List<PropertyFolderDto>,
    searchQuery: String,
    isLoadingFolders: Boolean,
    foldersError: String?,
    selectedFolderId: Long?,
    choiceExplicit: Boolean,
    withoutFolderSelected: Boolean,
    showCreateForm: Boolean,
    newFolderName: String,
    isCreatingFolder: Boolean,
    createFolderError: String?,
    isSubmitting: Boolean,
    transferError: String?,
    folderAssignFailed: Boolean,
    onSearchChange: (String) -> Unit,
    onSelectFolder: (Long) -> Unit,
    onSelectWithoutFolder: () -> Unit,
    onOpenCreateForm: () -> Unit,
    onDismissCreateForm: () -> Unit,
    onNewFolderNameChange: (String) -> Unit,
    onCreateFolder: () -> Unit,
    onRetryLoadFolders: () -> Unit,
    onConfirm: () -> Unit,
    onRetryFolderAssign: () -> Unit,
    onDismiss: () -> Unit,
) {
    var dropdownExpanded by remember { mutableStateOf(folders.isNotEmpty()) }
    val grouped = remember(folders) {
        folders.groupBy { folder ->
            folder.cabinet?.name?.takeIf { it.isNotBlank() } ?: "بدون کمد"
        }
    }
    val listItems = remember(grouped) {
        buildList {
            grouped.forEach { (cabinetLabel, cabinetFolders) ->
                if (grouped.size > 1) {
                    add(FolderListItem.CabinetHeader(cabinetLabel, cabinetFolders.size))
                }
                cabinetFolders.forEach { add(FolderListItem.FolderRow(it)) }
            }
        }
    }
    val canConfirm = choiceExplicit && !isLoadingFolders
    val folderSelectionEnabled = !folderAssignFailed
    val selectedLabel = when {
        withoutFolderSelected -> "بدون زونکن"
        selectedFolderId != null -> folders.firstOrNull { it.id == selectedFolderId }?.name
        else -> null
    }
    val selectedFolder = selectedFolderId?.let { id -> folders.firstOrNull { it.id == id } }
    val primaryText = when {
        isSubmitting -> "لطفاً صبر کنید…"
        folderAssignFailed -> "تلاش مجدد برای ثبت در زونکن"
        selectedLabel != null -> "انتقال · $selectedLabel"
        else -> "انتقال به فایل‌های شخصی"
    }
    val subtitle = when {
        isLoadingFolders -> "در حال بارگذاری زونکن‌ها…"
        folders.isEmpty() -> "می‌توانید بدون زونکن منتقل کنید"
        else -> "${DateUtils.toPersianDigits(folders.size.toString())} زونکن · مقصد را انتخاب کنید"
    }
    val chevronRotation by animateFloatAsState(
        targetValue = if (dropdownExpanded) 180f else 0f,
        animationSpec = tween(220),
        label = "folderDropdownChevron",
    )

    DfSheetScaffold(
        title = "انتقال به فایل شخصی",
        subtitle = subtitle,
        sectionLabel = "فایلینگ",
        icon = DfIcons.Building,
        iconContainerColor = DfThemeColors.primaryContainer(),
        iconTint = DfThemeColors.primary(),
        onClose = if (!isSubmitting) onDismiss else null,
        scrollable = false,
        bodyHeightFraction = 0.86f,
        footer = {
            DfSheetActions(
                primaryText = primaryText,
                onPrimary = if (folderAssignFailed) onRetryFolderAssign else onConfirm,
                primaryEnabled = if (folderAssignFailed) !isSubmitting else canConfirm,
                isSubmitting = isSubmitting,
                onSecondary = onDismiss,
            )
        },
    ) {
        ListingTransferSummaryCard(listing = listing)

        transferError?.takeIf { it.isNotBlank() }?.let { message ->
            DfErrorBanner(message)
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = FilingChrome.shape,
            color = FilingChrome.surface(),
            shadowElevation = FilingChrome.elevation,
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                FilingSectionTitle(
                    title = "انتخاب مقصد",
                    subtitle = "زونکن را از فهرست بازشونده انتخاب کنید",
                    icon = DfIcons.Folder,
                )

                // Premium expandable folder picker
                Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                    Surface(
                        onClick = {
                            if (folderSelectionEnabled && !isLoadingFolders && !isSubmitting) {
                                dropdownExpanded = !dropdownExpanded
                            }
                        },
                        enabled = folderSelectionEnabled && !isLoadingFolders && !isSubmitting,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 58.dp),
                        shape = if (dropdownExpanded) {
                            AppShapes.Field.copy(
                                bottomStart = androidx.compose.foundation.shape.CornerSize(0.dp),
                                bottomEnd = androidx.compose.foundation.shape.CornerSize(0.dp),
                            )
                        } else {
                            FilingChrome.shapeSmall
                        },
                        color = if (selectedFolder != null && !withoutFolderSelected) {
                            DfThemeColors.primary().copy(alpha = 0.08f)
                        } else {
                            DfThemeColors.surfaceVariant().copy(alpha = 0.42f)
                        },
                        shadowElevation = 0.dp,
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            when {
                                selectedFolder != null && !withoutFolderSelected -> {
                                    PropertyFolderIconBadge(
                                        faIcon = selectedFolder.icon,
                                        color = parseFolderColorHex(selectedFolder.color),
                                        size = 38.dp,
                                        iconSize = 16.dp,
                                    )
                                }
                                else -> {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .background(
                                                DfThemeColors.primary().copy(alpha = 0.10f),
                                                CircleShape,
                                            ),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = DfIcons.Folder,
                                            contentDescription = null,
                                            tint = DfThemeColors.primary(),
                                            modifier = Modifier.size(17.dp),
                                        )
                                    }
                                }
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = if (selectedFolder != null && !withoutFolderSelected) {
                                        selectedFolder.name
                                    } else {
                                        "انتخاب زونکن"
                                    },
                                    style = AppTypography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = DfThemeColors.textPrimary(),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = when {
                                        selectedFolder != null && !withoutFolderSelected -> {
                                            buildString {
                                                selectedFolder.cabinet?.name
                                                    ?.takeIf { it.isNotBlank() }
                                                    ?.let {
                                                        append(it)
                                                        append(" · ")
                                                    }
                                                append(
                                                    "${DateUtils.toPersianDigits(selectedFolder.propertyCount.toString())} فایل",
                                                )
                                            }
                                        }
                                        folders.isEmpty() -> "زونکنی برای انتخاب نیست"
                                        else -> "${DateUtils.toPersianDigits(folders.size.toString())} زونکن در فهرست"
                                    },
                                    style = AppTypography.meta,
                                    color = DfThemeColors.textMuted(),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Icon(
                                imageVector = DfIcons.ChevronDown,
                                contentDescription = null,
                                tint = DfThemeColors.primary(),
                                modifier = Modifier
                                    .size(18.dp)
                                    .graphicsLayer { rotationZ = chevronRotation },
                            )
                        }
                    }

                    AnimatedVisibility(
                        visible = dropdownExpanded && folderSelectionEnabled,
                        enter = fadeIn(tween(180)) + expandVertically(tween(220)),
                        exit = fadeOut(tween(140)) + shrinkVertically(tween(180)),
                    ) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = AppShapes.Field.copy(
                                topStart = androidx.compose.foundation.shape.CornerSize(0.dp),
                                topEnd = androidx.compose.foundation.shape.CornerSize(0.dp),
                            ),
                            color = DfThemeColors.surfaceVariant().copy(alpha = 0.28f),
                            shadowElevation = 0.dp,
                        ) {
                            when {
                                isLoadingFolders -> {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 22.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.dp,
                                            color = DfThemeColors.primary(),
                                        )
                                        Text(
                                            text = "در حال آماده‌سازی زونکن‌ها…",
                                            style = AppTypography.meta,
                                            color = DfThemeColors.textMuted(),
                                            modifier = Modifier.padding(start = 10.dp),
                                        )
                                    }
                                }
                                foldersError != null -> {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                                    ) {
                                        DfErrorBanner(foldersError)
                                        DfSecondaryButton(
                                            text = "تلاش مجدد",
                                            onClick = onRetryLoadFolders,
                                            modifier = Modifier.fillMaxWidth(),
                                            compact = true,
                                        )
                                    }
                                }
                                folders.isEmpty() -> {
                                    Text(
                                        text = "زونکنی ثبت نشده است",
                                        style = AppTypography.meta,
                                        color = DfThemeColors.textMuted(),
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 16.dp),
                                    )
                                }
                                else -> {
                                    LazyColumn(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(max = 260.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                        contentPadding = PaddingValues(8.dp),
                                    ) {
                                        items(
                                            items = listItems,
                                            key = { item ->
                                                when (item) {
                                                    is FolderListItem.CabinetHeader -> "cab-${item.label}"
                                                    is FolderListItem.FolderRow -> "folder-${item.folder.id}"
                                                }
                                            },
                                        ) { item ->
                                            when (item) {
                                                is FolderListItem.CabinetHeader -> {
                                                    CabinetGroupHeader(
                                                        label = item.label,
                                                        count = item.count,
                                                    )
                                                }
                                                is FolderListItem.FolderRow -> {
                                                    PersonalFolderSelectRow(
                                                        folder = item.folder,
                                                        selected = choiceExplicit &&
                                                            !withoutFolderSelected &&
                                                            selectedFolderId == item.folder.id,
                                                        enabled = !isSubmitting,
                                                        onClick = {
                                                            onSelectFolder(item.folder.id)
                                                            dropdownExpanded = false
                                                            if (searchQuery.isNotBlank()) {
                                                                onSearchChange("")
                                                            }
                                                        },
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

                // Always-visible without-folder action
                WithoutFolderOptionRow(
                    selected = withoutFolderSelected,
                    enabled = !isSubmitting && folderSelectionEnabled,
                    onClick = {
                        onSelectWithoutFolder()
                        dropdownExpanded = false
                        if (searchQuery.isNotBlank()) {
                            onSearchChange("")
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun ListingTransferSummaryCard(listing: ListingDetailDto) {
    val thumb = ListingImageUtils.buildGalleryUrls(listing).firstOrNull()
    val location = listOfNotNull(listing.district, listing.city)
        .filter { it.isNotBlank() }
        .joinToString(" · ")
    val meta = buildList {
        listing.area?.takeIf { it > 0 }?.let { add("${it.toInt()} متر") }
        when {
            listing.rent != null || listing.deposit != null -> {
                listing.deposit?.takeIf { it > 0 }?.let { add("رهن ${FormatUtils.formatPriceShort(it)}") }
                listing.rent?.takeIf { it > 0 }?.let { add("اجاره ${FormatUtils.formatPriceShort(it)}") }
            }
            listing.price?.takeIf { it > 0 } != null -> {
                add(FormatUtils.formatPriceShort(listing.price!!))
            }
        }
    }.joinToString(" · ")

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = FilingChrome.shape,
        color = Color.Transparent,
        shadowElevation = FilingChrome.elevationRaised,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF6B5CE7),
                            Color(0xFF4F3FC4),
                            Color(0xFF2A1868),
                        ),
                    ),
                    shape = FilingChrome.shape,
                ),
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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (!thumb.isNullOrBlank()) {
                    DfAsyncImage(
                        url = thumb,
                        contentDescription = null,
                        modifier = Modifier.size(58.dp),
                        shape = AppShapes.CardSmall,
                        contentScale = ContentScale.Crop,
                    )
                } else {
                    Surface(
                        shape = AppShapes.CardSmall,
                        color = Color.White.copy(alpha = 0.16f),
                        modifier = Modifier.size(58.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = DfIcons.Home,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        text = "فایل در حال انتقال",
                        style = AppTypography.labelSmall,
                        color = Color.White.copy(alpha = 0.78f),
                    )
                    Text(
                        text = listing.title?.takeIf { it.isNotBlank() } ?: "فایل شخصی",
                        style = AppTypography.cardTitle,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        color = Color.White,
                    )
                    val detail = listOfNotNull(
                        location.takeIf { it.isNotBlank() },
                        meta.takeIf { it.isNotBlank() },
                    ).joinToString(" · ")
                    if (detail.isNotBlank()) {
                        Text(
                            text = detail,
                            style = AppTypography.meta,
                            color = Color.White.copy(alpha = 0.82f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CabinetGroupHeader(
    label: String,
    count: Int,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = AppTypography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = DfThemeColors.textMuted(),
        )
        Text(
            text = "${DateUtils.toPersianDigits(count.toString())} زونکن",
            style = AppTypography.labelSmall,
            color = DfThemeColors.textMuted(),
        )
    }
}

@Composable
private fun WithoutFolderOptionRow(
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = FilingChrome.shapeSmall,
        color = if (selected) {
            DfThemeColors.primary().copy(alpha = 0.10f)
        } else {
            DfThemeColors.surfaceVariant().copy(alpha = 0.35f)
        },
        shadowElevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ZonkanBrandIcon(size = 32.dp)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "بدون زونکن",
                    style = AppTypography.labelLarge,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                    color = DfThemeColors.textPrimary(),
                )
                Text(
                    text = "فقط در فایل‌های شخصی ذخیره شود",
                    style = AppTypography.meta,
                    color = DfThemeColors.textMuted(),
                )
            }
            if (selected) {
                Icon(
                    imageVector = DfIcons.Check,
                    contentDescription = null,
                    tint = DfThemeColors.primary(),
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun PersonalFolderSelectRow(
    folder: PropertyFolderDto,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val color = parseFolderColorHex(folder.color)
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = FilingChrome.shapeSmall,
        color = if (selected) color.copy(alpha = 0.14f) else Color.Transparent,
        shadowElevation = 0.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PropertyFolderIconBadge(
                faIcon = folder.icon,
                color = color,
                size = 38.dp,
                iconSize = 16.dp,
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = folder.name,
                    style = AppTypography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = DfThemeColors.textPrimary(),
                )
                val subtitle = buildString {
                    folder.cabinet?.name?.takeIf { it.isNotBlank() }?.let {
                        append(it)
                        append(" · ")
                    }
                    append("${DateUtils.toPersianDigits(folder.propertyCount.toString())} فایل")
                }
                Text(
                    text = subtitle,
                    style = AppTypography.meta,
                    color = DfThemeColors.textMuted(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (selected) {
                Surface(
                    shape = CircleShape,
                    color = color.copy(alpha = 0.18f),
                    modifier = Modifier.size(26.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = DfIcons.Check,
                            contentDescription = null,
                            tint = color,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
            }
        }
    }
}

private fun parseFolderColorHex(hex: String): Color {
    val cleaned = hex.trim().removePrefix("#")
    val fallback = Color(0xFF5B4FC9)
    if (cleaned.length != 6) return fallback
    return try {
        Color(
            red = cleaned.substring(0, 2).toInt(16) / 255f,
            green = cleaned.substring(2, 4).toInt(16) / 255f,
            blue = cleaned.substring(4, 6).toInt(16) / 255f,
        )
    } catch (_: Exception) {
        fallback
    }
}
