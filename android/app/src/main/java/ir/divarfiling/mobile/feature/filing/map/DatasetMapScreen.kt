@file:OptIn(ExperimentalMaterial3Api::class)

package ir.divarfiling.mobile.feature.filing.map

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfDecorIcons
import ir.divarfiling.mobile.core.design.components.DfDetailSkeleton
import ir.divarfiling.mobile.core.design.components.DfEmptyState
import ir.divarfiling.mobile.core.design.components.DfEmptyVariant
import ir.divarfiling.mobile.core.design.components.DfErrorBanner
import ir.divarfiling.mobile.core.design.components.DfHeaderSections
import ir.divarfiling.mobile.core.design.components.DfHubPageHeader
import ir.divarfiling.mobile.core.design.components.DfListingImage
import ir.divarfiling.mobile.core.design.components.DfModalBottomSheet
import ir.divarfiling.mobile.core.design.components.DfPrimaryButton
import ir.divarfiling.mobile.core.design.components.DfPullRefresh
import ir.divarfiling.mobile.core.design.components.DfScreenContainerColor
import ir.divarfiling.mobile.core.design.components.DfSecondaryButton
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold
import ir.divarfiling.mobile.core.design.components.DfSoftChip
import ir.divarfiling.mobile.core.design.components.DfTextField
import ir.divarfiling.mobile.core.network.DatasetMapMarkerDto
import ir.divarfiling.mobile.feature.filing.components.FilingChrome
import ir.divarfiling.mobile.feature.filing.components.FilingSectionActionChip
import org.osmdroid.events.MapListener
import org.osmdroid.events.ScrollEvent
import org.osmdroid.events.ZoomEvent
import org.osmdroid.tileprovider.tilesource.ITileSource
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

private enum class MapSellerFilter { ALL, PERSONAL, CONSULTANT, DISGUISED }

private enum class MapStyle(val label: String) {
    STANDARD("استاندارد"),
    TOPO("توپوگرافی"),
    SATELLITE("ماهواره"),
}

private enum class MapValueFilter(val label: String) {
    ALL("همه"),
    UNDER("زیر ارزش"),
    FAIR("منصفانه"),
    OVER("بالای ارزش"),
}

private data class MapAdvancedFilters(
    val valueFilter: MapValueFilter = MapValueFilter.ALL,
    val query: String = "",
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatasetMapScreen(
    onBack: () -> Unit,
    onListingClick: (String) -> Unit,
    viewModel: DatasetMapViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val mapData = state.mapData
    val allMarkers = remember(mapData) {
        mapData?.markers.orEmpty().filter { it.lat != null && it.lng != null && !it.token.isNullOrBlank() }
    }
    var sellerFilter by remember { mutableStateOf(MapSellerFilter.ALL) }
    var mapStyle by remember { mutableStateOf(MapStyle.STANDARD) }
    var advanced by remember { mutableStateOf(MapAdvancedFilters()) }
    var showAdvancedFilters by remember { mutableStateOf(false) }
    var selectedToken by remember { mutableStateOf<String?>(null) }
    val visibleMarkers = remember(allMarkers, sellerFilter, advanced) {
        allMarkers
            .asSequence()
            .filter { marker ->
                when (sellerFilter) {
                    MapSellerFilter.ALL -> true
                    MapSellerFilter.PERSONAL -> !marker.isConsultant && !marker.isDisguised
                    MapSellerFilter.CONSULTANT -> marker.isConsultant && !marker.isDisguised
                    MapSellerFilter.DISGUISED -> marker.isDisguised
                }
            }
            .filter { marker -> matchesValueFilter(marker, advanced.valueFilter) }
            .filter { marker -> matchesMapQuery(marker, advanced.query) }
            .toList()
    }
    val selected = visibleMarkers.firstOrNull { it.token == selectedToken }
        ?: allMarkers.firstOrNull { it.token == selectedToken }
    val personalCount = allMarkers.count { !it.isConsultant && !it.isDisguised }
    val consultantCount = mapData?.consultantCount?.takeIf { it > 0 }
        ?: allMarkers.count { it.isConsultant && !it.isDisguised }
    val disguisedCount = allMarkers.count { it.isDisguised }
    val advancedCount = advancedActiveCount(advanced)
    val context = LocalContext.current

    if (showAdvancedFilters) {
        MapAdvancedFiltersSheet(
            draft = advanced,
            onDismiss = { showAdvancedFilters = false },
            onApply = {
                advanced = it
                selectedToken = null
                showAdvancedFilters = false
            },
            onClear = {
                advanced = MapAdvancedFilters()
                selectedToken = null
                showAdvancedFilters = false
            },
        )
    }

    Scaffold(containerColor = DfScreenContainerColor) { padding ->
        DfPullRefresh(
            isRefreshing = state.isRefreshing,
            onRefresh = viewModel::refresh,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .statusBarsPadding(),
        ) {
            when {
                state.isLoading -> DfDetailSkeleton()
                state.error != null && mapData == null -> {
                    Column(
                        modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                    ) {
                        DfHubPageHeader(
                            title = "نقشه فایل",
                            subtitle = "موقعیت آگهی‌ها روی نقشه",
                            titleIconRes = DfDecorIcons.MapPin,
                            sectionLabel = DfHeaderSections.FILING,
                            onBack = onBack,
                        )
                        DfErrorBanner(state.error!!)
                        DfEmptyState(
                            title = "بارگذاری ناموفق",
                            subtitle = "اتصال را بررسی کنید و دوباره تلاش کنید",
                            variant = DfEmptyVariant.Error,
                            actionLabel = "تلاش مجدد",
                            onAction = viewModel::refresh,
                        )
                    }
                }
                allMarkers.isEmpty() -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        DfHubPageHeader(
                            title = mapData?.dataset?.name ?: "نقشه فایل",
                            subtitle = "موقعیت آگهی‌ها روی نقشه",
                            titleIconRes = DfDecorIcons.MapPin,
                            sectionLabel = DfHeaderSections.FILING,
                            onBack = onBack,
                        )
                        DfEmptyState(
                            title = "موقعیت جغرافیایی یافت نشد",
                            subtitle = "برای این فایل مختصات کافی برای نمایش نقشه وجود ندارد.",
                            variant = DfEmptyVariant.Empty,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = AppSpacing.screenHorizontal),
                        )
                    }
                }
                else -> {
                    Box(modifier = Modifier.fillMaxSize()) {
                        FilingOsmdroidMap(
                            markers = visibleMarkers,
                            selectedToken = selectedToken,
                            onMarkerClick = { token -> selectedToken = token },
                            tileSource = tileSourceFor(mapStyle),
                            modifier = Modifier.fillMaxSize(),
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.TopCenter)
                                .padding(horizontal = AppSpacing.screenHorizontal)
                                .padding(top = AppSpacing.xs),
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                        ) {
                            MapPremiumHeader(
                                title = mapData?.dataset?.name ?: "نقشه فایل",
                                city = mapData?.config?.datasetCity ?: mapData?.dataset?.city,
                                shown = visibleMarkers.size,
                                total = mapData?.geoCount ?: allMarkers.size,
                                onBack = onBack,
                            )
                            MapControlsCard(
                                mapStyle = mapStyle,
                                onMapStyleChange = { mapStyle = it },
                                sellerFilter = sellerFilter,
                                personalCount = personalCount,
                                consultantCount = consultantCount,
                                disguisedCount = disguisedCount,
                                onSellerFilterChange = {
                                    sellerFilter = it
                                    selectedToken = null
                                },
                                advancedCount = advancedCount,
                                onOpenAdvanced = { showAdvancedFilters = true },
                            )
                        }

                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .navigationBarsPadding()
                                .padding(AppSpacing.sm),
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                        ) {
                            selected?.let { marker ->
                                MapListingPreviewCard(
                                    marker = marker,
                                    onOpen = { marker.token?.let(onListingClick) },
                                    onNavigate = {
                                        val lat = marker.lat ?: return@MapListingPreviewCard
                                        val lng = marker.lng ?: return@MapListingPreviewCard
                                        context.startActivity(
                                            Intent(Intent.ACTION_VIEW, Uri.parse("geo:$lat,$lng?q=$lat,$lng")),
                                        )
                                    },
                                    onDismiss = { selectedToken = null },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MapPremiumHeader(
    title: String,
    city: String?,
    shown: Int,
    total: Int,
    onBack: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = FilingChrome.shape,
        color = FilingChrome.surface(),
        border = FilingChrome.border(),
        shadowElevation = FilingChrome.elevationRaised,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 4.dp, end = 12.dp, top = 10.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                onClick = onBack,
                shape = AppShapes.IconContainer,
                color = FilingChrome.surface(),
                border = FilingChrome.border(),
                modifier = Modifier.size(44.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "بازگشت",
                        tint = DfThemeColors.textSecondary(),
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = "نقشه فایلینگ",
                    style = AppTypography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = DfThemeColors.primary(),
                )
                Text(
                    text = title,
                    style = AppTypography.sectionTitle,
                    fontWeight = FontWeight.Bold,
                    color = DfThemeColors.textPrimary(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = listOfNotNull(
                        city?.takeIf { it.isNotBlank() },
                        "${DateUtils.toPersianDigits(shown.toString())} از ${DateUtils.toPersianDigits(total.toString())} موقعیت",
                    ).joinToString(" · "),
                    style = AppTypography.meta,
                    color = DfThemeColors.textMuted(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun MapControlsCard(
    mapStyle: MapStyle,
    onMapStyleChange: (MapStyle) -> Unit,
    sellerFilter: MapSellerFilter,
    personalCount: Int,
    consultantCount: Int,
    disguisedCount: Int,
    onSellerFilterChange: (MapSellerFilter) -> Unit,
    advancedCount: Int,
    onOpenAdvanced: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = FilingChrome.shape,
        color = FilingChrome.surface(),
        border = FilingChrome.border(),
        shadowElevation = FilingChrome.elevation,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "نوع نقشه",
                    style = AppTypography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = DfThemeColors.textMuted(),
                )
                FilingSectionActionChip(
                    text = if (advancedCount > 0) {
                        "فیلتر پیشرفته · ${DateUtils.toPersianDigits(advancedCount.toString())}"
                    } else {
                        "فیلتر پیشرفته"
                    },
                    onClick = onOpenAdvanced,
                    emphasized = advancedCount > 0,
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MapStyle.entries.forEach { style ->
                    DfSoftChip(
                        text = style.label,
                        selected = mapStyle == style,
                        onClick = { onMapStyleChange(style) },
                    )
                }
            }

            Text(
                text = "آگهی‌دهنده",
                style = AppTypography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = DfThemeColors.textMuted(),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(
                    Triple(MapSellerFilter.ALL, "همه", personalCount + consultantCount + disguisedCount),
                    Triple(MapSellerFilter.PERSONAL, "مالک", personalCount),
                    Triple(MapSellerFilter.CONSULTANT, "مشاور", consultantCount),
                    Triple(MapSellerFilter.DISGUISED, "پنهان", disguisedCount),
                ).forEach { (value, label, count) ->
                    DfSoftChip(
                        text = "$label ${DateUtils.toPersianDigits(count.toString())}",
                        selected = sellerFilter == value,
                        onClick = { onSellerFilterChange(value) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.md),
            ) {
                LegendDot(color = DfThemeColors.success(), label = "مالک واقعی")
                LegendDot(color = DfThemeColors.info(), label = "مشاور")
                LegendDot(color = DfThemeColors.warning(), label = "مشاور پنهان")
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color),
        )
        Text(text = label, style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
    }
}

@Composable
private fun MapAdvancedFiltersSheet(
    draft: MapAdvancedFilters,
    onDismiss: () -> Unit,
    onApply: (MapAdvancedFilters) -> Unit,
    onClear: () -> Unit,
) {
    var local by remember(draft) { mutableStateOf(draft) }
    DfModalBottomSheet(onDismissRequest = onDismiss) {
        DfSheetScaffold(
            title = "فیلتر پیشرفته نقشه",
            subtitle = "ارزش بازار و جستجوی موقعیت",
            sectionLabel = "فایلینگ",
            icon = DfIcons.SlidersHorizontal,
            onClose = onDismiss,
            bodyHeightFraction = 0.55f,
            footer = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                ) {
                    DfSecondaryButton(
                        text = "پاک کردن",
                        onClick = onClear,
                        modifier = Modifier.weight(1f),
                    )
                    DfPrimaryButton(
                        text = "اعمال فیلتر",
                        onClick = { onApply(local) },
                        modifier = Modifier.weight(1.15f),
                    )
                }
            },
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = FilingChrome.shape,
                color = FilingChrome.surface(),
                border = FilingChrome.border(),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "ارزش پیشنهادی",
                        style = AppTypography.cardTitle,
                        fontWeight = FontWeight.Bold,
                        color = DfThemeColors.textPrimary(),
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        MapValueFilter.entries.forEach { option ->
                            DfSoftChip(
                                text = option.label,
                                selected = local.valueFilter == option,
                                onClick = { local = local.copy(valueFilter = option) },
                            )
                        }
                    }
                }
            }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = FilingChrome.shape,
                color = FilingChrome.surface(),
                border = FilingChrome.border(),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "جستجو در نقشه",
                        style = AppTypography.cardTitle,
                        fontWeight = FontWeight.Bold,
                        color = DfThemeColors.textPrimary(),
                    )
                    DfTextField(
                        value = local.query,
                        onValueChange = { local = local.copy(query = it) },
                        label = "عنوان یا محله",
                        placeholder = "مثلاً سعادت‌آباد",
                    )
                }
            }
        }
    }
}

@Composable
internal fun MapListingPreviewCard(
    marker: DatasetMapMarkerDto,
    onOpen: () -> Unit,
    onNavigate: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sellerLabel = when {
        marker.isDisguised -> "مشاور پنهان"
        marker.isConsultant -> marker.sellerType?.takeIf { it.isNotBlank() } ?: "مشاور"
        else -> "مالک واقعی"
    }
    val sellerColor = when {
        marker.isDisguised -> DfThemeColors.warning()
        marker.isConsultant -> DfThemeColors.info()
        else -> DfThemeColors.success()
    }
    val priceText = marker.priceLabel
        ?: listOfNotNull(marker.depositLabel, marker.rentLabel).joinToString(" / ").ifBlank { null }
        ?: "قیمت نامشخص"
    val specs = listOfNotNull(
        marker.areaLabel?.takeIf { it.isNotBlank() },
        marker.rooms?.takeIf { it.isNotBlank() }?.let { rooms ->
            if ("خواب" in rooms || "اتاق" in rooms) rooms else "$rooms خواب"
        },
        marker.neighborhood?.takeIf { it.isNotBlank() },
    ).joinToString(" · ")

    Surface(
        shape = FilingChrome.shape,
        color = FilingChrome.surface(),
        border = FilingChrome.border(),
        shadowElevation = FilingChrome.elevationRaised,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp)
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
            ) {
                DfListingImage(
                    thumbnailUrl = marker.thumb,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    contentDescription = marker.title,
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.28f)),
                )
                Surface(
                    onClick = onDismiss,
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .size(36.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            DfIcons.X,
                            contentDescription = "بستن",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp),
                    shape = AppShapes.Chip,
                    color = Color.Black.copy(alpha = 0.48f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = "قیمت",
                            style = AppTypography.labelSmall,
                            color = Color.White.copy(alpha = 0.78f),
                        )
                        Text(
                            text = priceText,
                            style = AppTypography.cardTitle.copy(fontSize = 16.sp, lineHeight = 20.sp),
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
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = marker.title?.ifBlank { "آگهی بدون عنوان" } ?: "آگهی بدون عنوان",
                    style = AppTypography.cardTitle,
                    fontWeight = FontWeight.Bold,
                    color = DfThemeColors.textPrimary(),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (specs.isNotBlank() || !marker.locationLabel.isNullOrBlank()) {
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
                            text = marker.locationLabel?.takeIf { it.isNotBlank() } ?: specs,
                            style = AppTypography.bodyDescription,
                            color = DfThemeColors.textSecondary(),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                if (specs.isNotBlank() && !marker.locationLabel.isNullOrBlank()) {
                    Text(
                        text = specs,
                        style = AppTypography.labelSmall,
                        color = DfThemeColors.textMuted(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        shape = AppShapes.Chip,
                        color = sellerColor.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, sellerColor.copy(alpha = 0.28f)),
                    ) {
                        Text(
                            text = sellerLabel,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                            style = AppTypography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = sellerColor,
                        )
                    }
                    marker.verdict?.takeIf { it.isNotBlank() }?.let { verdict ->
                        Surface(
                            shape = AppShapes.Chip,
                            color = DfThemeColors.primary().copy(alpha = 0.1f),
                            border = FilingChrome.border(emphasized = true),
                        ) {
                            Text(
                                text = verdict,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                style = AppTypography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = DfThemeColors.primary(),
                            )
                        }
                    }
                    marker.ppsLabel?.takeIf { it.isNotBlank() }?.let { pps ->
                        Surface(
                            shape = AppShapes.Chip,
                            color = DfThemeColors.surfaceVariant().copy(alpha = 0.55f),
                            border = FilingChrome.border(),
                        ) {
                            Text(
                                text = "هر متر $pps",
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                style = AppTypography.labelSmall,
                                color = DfThemeColors.textSecondary(),
                            )
                        }
                    }
                }
                marker.datasetName?.takeIf { it.isNotBlank() }?.let { source ->
                    Text(
                        text = source,
                        style = AppTypography.labelSmall,
                        color = DfThemeColors.textMuted(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                    DfPrimaryButton(
                        text = "مشاهده جزئیات",
                        onClick = onOpen,
                        modifier = Modifier.weight(1.15f),
                    )
                    DfSecondaryButton(
                        text = "مسیریابی",
                        onClick = onNavigate,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
internal fun FilingOsmdroidMap(
    markers: List<DatasetMapMarkerDto>,
    selectedToken: String?,
    onMarkerClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    autoFitMarkers: Boolean = true,
    restoreViewport: MapViewportState? = null,
    onViewportChanged: ((MapViewportState) -> Unit)? = null,
    tileSource: ITileSource = TileSourceFactory.MAPNIK,
) {
    var mapView by remember { mutableStateOf<MapView?>(null) }
    var fittedKey by remember { mutableStateOf("") }
    var viewportRestored by remember { mutableStateOf(false) }
    val viewportCallback by rememberUpdatedState(onViewportChanged)
    val tileSourceState by rememberUpdatedState(tileSource)
    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            MapView(ctx).apply {
                layoutParams = android.view.ViewGroup.LayoutParams(
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                )
                setTileSource(tileSourceState)
                setMultiTouchControls(true)
                setBuiltInZoomControls(false)
                controller.setZoom(13.0)
                if (viewportCallback != null) {
                    addMapListener(object : MapListener {
                        override fun onScroll(event: ScrollEvent?): Boolean {
                            viewportCallback?.invoke(readMapViewport(this@apply))
                            return false
                        }

                        override fun onZoom(event: ZoomEvent?): Boolean {
                            viewportCallback?.invoke(readMapViewport(this@apply))
                            return false
                        }
                    })
                }
                mapView = this
                post { viewportCallback?.invoke(readMapViewport(this)) }
            }
        },
        update = { view ->
            if (view.tileProvider.tileSource != tileSourceState) {
                view.setTileSource(tileSourceState)
            }
            restoreViewport?.let { viewport ->
                if (!viewportRestored) {
                    viewportRestored = true
                    view.controller.setCenter(GeoPoint(viewport.centerLat, viewport.centerLon))
                    view.controller.setZoom(viewport.zoom)
                }
            }
            view.overlays.removeAll { it is Marker }
            val points = markers.mapNotNull { marker ->
                val lat = marker.lat ?: return@mapNotNull null
                val lng = marker.lng ?: return@mapNotNull null
                GeoPoint(lat, lng)
            }
            markers.forEach { item ->
                val lat = item.lat ?: return@forEach
                val lng = item.lng ?: return@forEach
                val token = item.token ?: return@forEach
                val overlay = Marker(view).apply {
                    position = GeoPoint(lat, lng)
                    title = item.title.orEmpty()
                    snippet = item.priceLabel ?: item.depositLabel
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    icon = mapPinDrawable(
                        view.context,
                        pinColorInt(item),
                        highlighted = token == selectedToken,
                    )
                    setOnMarkerClickListener { _, _ ->
                        onMarkerClick(token)
                        true
                    }
                }
                view.overlays.add(overlay)
            }
            val key = markers.joinToString { it.token.orEmpty() }
            if (autoFitMarkers && points.isNotEmpty() && key != fittedKey && restoreViewport == null) {
                fittedKey = key
                val bounds = org.osmdroid.util.BoundingBox.fromGeoPoints(points)
                view.post { view.zoomToBoundingBox(bounds, true, 120) }
            }
            view.invalidate()
        },
    )
    DisposableEffect(Unit) {
        mapView?.onResume()
        onDispose { mapView?.onPause() }
    }
}

internal fun readMapViewport(view: MapView): MapViewportState {
    val box = view.boundingBox
    val center = view.mapCenter
    return MapViewportState(
        north = box.latNorth,
        south = box.latSouth,
        east = box.lonEast,
        west = box.lonWest,
        zoom = view.zoomLevelDouble,
        centerLat = center.latitude,
        centerLon = center.longitude,
    )
}

private fun tileSourceFor(style: MapStyle): ITileSource = when (style) {
    MapStyle.STANDARD -> TileSourceFactory.MAPNIK
    MapStyle.TOPO -> TileSourceFactory.OpenTopo
    MapStyle.SATELLITE -> TileSourceFactory.USGS_SAT
}

private fun matchesValueFilter(marker: DatasetMapMarkerDto, filter: MapValueFilter): Boolean {
    if (filter == MapValueFilter.ALL) return true
    val tier = marker.marketTier?.lowercase().orEmpty()
    val verdict = marker.verdict.orEmpty()
    return when (filter) {
        MapValueFilter.ALL -> true
        MapValueFilter.UNDER -> tier.contains("under") || "زیر" in verdict
        MapValueFilter.FAIR -> tier.contains("fair") || "منصف" in verdict || "متعادل" in verdict
        MapValueFilter.OVER -> tier.contains("over") || "بالا" in verdict || "گران" in verdict
    }
}

private fun matchesMapQuery(marker: DatasetMapMarkerDto, query: String): Boolean {
    val q = query.trim()
    if (q.isBlank()) return true
    return listOfNotNull(
        marker.title,
        marker.neighborhood,
        marker.city,
        marker.locationLabel,
        marker.datasetName,
    ).any { it.contains(q, ignoreCase = true) }
}

private fun advancedActiveCount(filters: MapAdvancedFilters): Int {
    var n = 0
    if (filters.valueFilter != MapValueFilter.ALL) n++
    if (filters.query.isNotBlank()) n++
    return n
}

private fun pinColorInt(marker: DatasetMapMarkerDto): Int {
    return when {
        marker.isDisguised -> 0xFFF59E0B.toInt()
        marker.isConsultant -> 0xFF2563EB.toInt()
        else -> 0xFF10B981.toInt()
    }
}

private fun mapPinDrawable(context: android.content.Context, color: Int, highlighted: Boolean): Drawable {
    val density = context.resources.displayMetrics.density
    val size = ((if (highlighted) 44 else 36) * density).toInt()
    val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    val cx = size / 2f
    val cy = size * 0.42f
    val radius = size * 0.28f
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }
    canvas.drawCircle(cx, cy, radius, paint)
    val path = Path().apply {
        moveTo(cx - radius * 0.72f, cy + radius * 0.35f)
        lineTo(cx, size * 0.92f)
        lineTo(cx + radius * 0.72f, cy + radius * 0.35f)
        close()
    }
    canvas.drawPath(path, paint)
    val inner = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = android.graphics.Color.WHITE }
    canvas.drawCircle(cx, cy, radius * 0.38f, inner)
    if (highlighted) {
        val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            style = Paint.Style.STROKE
            strokeWidth = 3f * density
        }
        canvas.drawCircle(cx, cy, radius + 4f * density, ring)
    }
    return BitmapDrawable(context.resources, bmp)
}
