package ir.divarfiling.mobile.feature.filing.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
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
import androidx.compose.foundation.text.BasicTextField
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
import androidx.compose.ui.graphics.SolidColor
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
    var dropdownExpanded by remember { mutableStateOf(true) }
    val filteredFolders = remember(folders, searchQuery) {
        folders.filter { folder ->
            if (searchQuery.isBlank()) return@filter true
            val q = searchQuery.trim()
            folder.name.contains(q, ignoreCase = true) ||
                folder.cabinet?.name?.contains(q, ignoreCase = true) == true
        }
    }
    val grouped = remember(filteredFolders) {
        filteredFolders.groupBy { folder ->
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
        searchQuery.isNotBlank() ->
            "${DateUtils.toPersianDigits(filteredFolders.size.toString())} نتیجه از ${DateUtils.toPersianDigits(folders.size.toString())} زونکن"
        else ->
            "${DateUtils.toPersianDigits(folders.size.toString())} زونکن · مقصد را انتخاب کنید"
    }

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
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                FilingSectionTitle(
                    title = "انتخاب مقصد",
                    subtitle = "زونکن را جستجو یا از فهرست انتخاب کنید",
                    icon = DfIcons.Folder,
                )

                FolderDestinationTrigger(
                    selectedLabel = selectedLabel,
                    selectedFolder = selectedFolder,
                    withoutFolderSelected = withoutFolderSelected,
                    expanded = dropdownExpanded,
                    enabled = !isSubmitting && folderSelectionEnabled && !isLoadingFolders,
                    onClick = { dropdownExpanded = !dropdownExpanded },
                )

                AnimatedVisibility(
                    visible = dropdownExpanded && folderSelectionEnabled,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically(),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        FolderSearchField(
                            query = searchQuery,
                            onQueryChange = onSearchChange,
                            enabled = !isSubmitting && !isLoadingFolders,
                            placeholder = "جست‌وجوی زونکن یا کمد…",
                        )

                        WithoutFolderOptionRow(
                            selected = withoutFolderSelected,
                            enabled = !isSubmitting,
                            onClick = {
                                onSelectWithoutFolder()
                                dropdownExpanded = false
                                onSearchChange("")
                            },
                        )

                        when {
                            isLoadingFolders -> {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 18.dp),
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
                                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                                    DfErrorBanner(foldersError)
                                    DfSecondaryButton(
                                        text = "تلاش مجدد",
                                        onClick = onRetryLoadFolders,
                                        modifier = Modifier.fillMaxWidth(),
                                        compact = true,
                                    )
                                }
                            }
                            filteredFolders.isEmpty() && folders.isEmpty() -> {
                                Text(
                                    text = "زونکنی ثبت نشده؛ می‌توانید بدون زونکن منتقل کنید.",
                                    style = AppTypography.meta,
                                    color = DfThemeColors.textMuted(),
                                    modifier = Modifier.padding(vertical = 8.dp),
                                )
                            }
                            filteredFolders.isEmpty() -> {
                                Text(
                                    text = "زونکنی با این جست‌وجو پیدا نشد",
                                    style = AppTypography.meta,
                                    color = DfThemeColors.textMuted(),
                                    modifier = Modifier.padding(vertical = 10.dp),
                                )
                            }
                            else -> {
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(max = 280.dp),
                                    shape = FilingChrome.shapeSmall,
                                    color = DfThemeColors.surfaceVariant().copy(alpha = 0.28f),
                                    shadowElevation = 0.dp,
                                ) {
                                    LazyColumn(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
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
                                                        selected = choiceExplicit && selectedFolderId == item.folder.id,
                                                        enabled = !isSubmitting,
                                                        onClick = {
                                                            onSelectFolder(item.folder.id)
                                                            dropdownExpanded = false
                                                            onSearchChange("")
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
            }
        }
    }
}

@Composable
private fun FolderDestinationTrigger(
    selectedLabel: String?,
    selectedFolder: PropertyFolderDto?,
    withoutFolderSelected: Boolean,
    expanded: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp),
        shape = FilingChrome.shapeSmall,
        color = if (selectedLabel != null) {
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
                selectedFolder != null -> {
                    PropertyFolderIconBadge(
                        faIcon = selectedFolder.icon,
                        color = parseFolderColorHex(selectedFolder.color),
                        size = 36.dp,
                        iconSize = 15.dp,
                    )
                }
                withoutFolderSelected -> ZonkanBrandIcon(size = 32.dp)
                else -> {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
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
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = selectedLabel ?: "انتخاب زونکن",
                    style = AppTypography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = DfThemeColors.textPrimary(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (selectedLabel != null) "برای تغییر، دوباره لمس کنید" else "جستجو یا انتخاب از فهرست",
                    style = AppTypography.meta,
                    color = DfThemeColors.textMuted(),
                    maxLines = 1,
                )
            }
            Icon(
                imageVector = if (expanded) DfIcons.ChevronUp else DfIcons.ChevronDown,
                contentDescription = null,
                tint = DfThemeColors.primary(),
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun FolderSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    enabled: Boolean,
    placeholder: String,
) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val line = if (focused) {
        DfThemeColors.primary().copy(alpha = 0.22f)
    } else {
        DfThemeColors.outlineSubtle().copy(alpha = 0.28f)
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .background(
                DfThemeColors.surfaceVariant().copy(alpha = if (focused) 0.58f else 0.40f),
                AppShapes.Field,
            )
            .border(1.dp, line, AppShapes.Field)
            .padding(horizontal = 12.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            imageVector = DfIcons.Search,
            contentDescription = null,
            tint = if (focused || query.isNotBlank()) DfThemeColors.primary() else DfThemeColors.textMuted(),
            modifier = Modifier.size(17.dp),
        )
        BasicTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier.weight(1f),
            enabled = enabled,
            singleLine = true,
            textStyle = AppTypography.bodyDescription.copy(color = DfThemeColors.textPrimary()),
            cursorBrush = SolidColor(DfThemeColors.primary()),
            interactionSource = interaction,
            decorationBox = { inner ->
                if (query.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = AppTypography.bodyDescription,
                        color = DfThemeColors.textMuted(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                inner()
            },
        )
        if (query.isNotBlank()) {
            Icon(
                imageVector = DfIcons.X,
                contentDescription = "پاک کردن",
                tint = DfThemeColors.textMuted(),
                modifier = Modifier
                    .size(16.dp)
                    .clickable(enabled = enabled) { onQueryChange("") },
            )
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
            .padding(top = 2.dp, bottom = 2.dp, start = 4.dp, end = 4.dp),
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
            DfThemeColors.primary().copy(alpha = 0.1f)
        } else {
            DfThemeColors.surfaceVariant().copy(alpha = 0.35f)
        },
        shadowElevation = 0.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 11.dp),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ZonkanBrandIcon(size = 28.dp)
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
        color = if (selected) color.copy(alpha = 0.12f) else FilingChrome.surface(),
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
                size = 36.dp,
                iconSize = 15.dp,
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
                    color = color.copy(alpha = 0.16f),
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
