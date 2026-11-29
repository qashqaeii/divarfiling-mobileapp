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
import androidx.compose.foundation.layout.consumeWindowInsets
import ir.divarfiling.mobile.feature.filing.components.DatasetWorkspaceNavigation
import ir.divarfiling.mobile.feature.filing.components.DatasetWorkspaceTab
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
import androidx.compose.foundation.layout.width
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
import ir.divarfiling.mobile.core.filing.ListingMarketTier
import ir.divarfiling.mobile.core.filing.ListingValuePresentation
import ir.divarfiling.mobile.core.filing.ListingValueUtils
import ir.divarfiling.mobile.core.network.DatasetMapMarkerDto
import ir.divarfiling.mobile.feature.filing.components.FilingChrome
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
internal fun LegacyDatasetMapScreen(
    onBack: () -> Unit,
    onListingClick: (String) -> Unit,
    onListings: (() -> Unit)? = null,
    onInsights: (() -> Unit)? = null,
    viewModel: DatasetMapViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    androidx.compose.runtime.LaunchedEffect(Unit) { if (state.mapData == null) viewModel.load() }
    val mapData = state.mapData
    val allMarkers = remember(mapData) {
        mapData?.markers.orEmpty().filter { it.lat != null && it.lng != null && !it.token.isNullOrBlank() }
    }
    var sellerFilter by remember { mutableStateOf(MapSellerFilter.ALL) }
    var mapStyle by remember { mutableStateOf(MapStyle.STANDARD) }
    var advanced by remember { mutableStateOf(MapAdvancedFilters()) }
    var showAdvancedFilters by remember { mutableStateOf(false) }
    var showLayersSheet by remember { mutableStateOf(false) }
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

    if (showLayersSheet) {
        MapLayersSheet(
            selected = mapStyle,
            onSelect = {
                mapStyle = it
                showLayersSheet = false
            },
            onDismiss = { showLayersSheet = false },
        )
    }

    Scaffold(containerColor = DfScreenContainerColor) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).statusBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (onListings != null && onInsights != null) {
                DatasetWorkspaceNavigation(
                    selected = DatasetWorkspaceTab.Map,
                    onListings = onListings,
                    onInsights = onInsights,
                    onMap = {},
                    compact = true,
                    modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                )
            }
            DfPullRefresh(
                isRefreshing = state.isRefreshing,
                onRefresh = viewModel::refresh,
                modifier = Modifier.weight(1f).fillMaxWidth(),
            ) {
            when {
                state.isLoading -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        DfHubPageHeader(
                            title = "نقشه فایل",
                            subtitle = "در حال دریافت موقعیت آگهی‌ها",
                            titleIconRes = DfDecorIcons.MapPin,
                            sectionLabel = DfHeaderSections.FILING,
                            onBack = onBack,
                        )
                        DfDetailSkeleton()
                    }
                }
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
                                .padding(horizontal = 12.dp)
                                .padding(top = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            MapFloatingTopBar(
                                title = mapData?.dataset?.name ?: "نقشه فایل",
                                city = mapData?.config?.datasetCity ?: mapData?.dataset?.city,
                                shown = visibleMarkers.size,
                                total = mapData?.geoCount ?: allMarkers.size,
                                mapStyleLabel = mapStyle.label,
                                advancedCount = advancedCount,
                                onBack = onBack,
                                onOpenLayers = { showLayersSheet = true },
                                onOpenAdvanced = { showAdvancedFilters = true },
                            )
                            MapSellerFilterRail(
                                sellerFilter = sellerFilter,
                                personalCount = personalCount,
                                consultantCount = consultantCount,
                                disguisedCount = disguisedCount,
                                onSellerFilterChange = {
                                    sellerFilter = it
                                    selectedToken = null
                                },
                            )
                        }

                        if (selected == null) {
                            MapLegendCapsule(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .navigationBarsPadding()
                                    .padding(start = 12.dp, bottom = 12.dp),
                            )
                        }

                        selected?.let { marker ->
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .navigationBarsPadding()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                            ) {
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
}

@Composable
private fun MapFloatingTopBar(
    title: String,
    city: String?,
    shown: Int,
    total: Int,
    mapStyleLabel: String,
    advancedCount: Int,
    onBack: () -> Unit,
    onOpenLayers: () -> Unit,
    onOpenAdvanced: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = FilingChrome.surface().copy(alpha = if (DfThemeColors.isDark()) 0.88f else 0.94f),
        border = FilingChrome.border(),
        shadowElevation = FilingChrome.elevationRaised,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MapGlassIconButton(
                onClick = onBack,
                contentDescription = "بازگشت",
                icon = Icons.AutoMirrored.Filled.ArrowBack,
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(1.dp),
            ) {
                Text(
                    text = title,
                    style = AppTypography.cardTitle,
                    fontWeight = FontWeight.Bold,
                    color = DfThemeColors.textPrimary(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = listOfNotNull(
                        city?.takeIf { it.isNotBlank() },
                        "${DateUtils.toPersianDigits(shown.toString())}/${DateUtils.toPersianDigits(total.toString())}",
                        mapStyleLabel,
                    ).joinToString(" · "),
                    style = AppTypography.meta,
                    color = DfThemeColors.textMuted(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            MapGlassIconButton(
                onClick = onOpenLayers,
                contentDescription = "نوع نقشه",
                icon = DfIcons.Layers,
                emphasized = true,
            )
            Box {
                MapGlassIconButton(
                    onClick = onOpenAdvanced,
                    contentDescription = "فیلتر پیشرفته",
                    icon = DfIcons.SlidersHorizontal,
                    emphasized = advancedCount > 0,
                )
                if (advancedCount > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 2.dp, end = 2.dp)
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(DfThemeColors.primary()),
                    )
                }
            }
        }
    }
}

@Composable
private fun MapGlassIconButton(
    onClick: () -> Unit,
    contentDescription: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    emphasized: Boolean = false,
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (emphasized) {
            DfThemeColors.primary().copy(alpha = 0.12f)
        } else {
            DfThemeColors.surfaceVariant().copy(alpha = 0.45f)
        },
        border = if (emphasized) {
            BorderStroke(1.dp, DfThemeColors.primary().copy(alpha = 0.22f))
        } else {
            FilingChrome.border()
        },
        modifier = Modifier.size(40.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (emphasized) DfThemeColors.primary() else DfThemeColors.textSecondary(),
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun MapSellerFilterRail(
    sellerFilter: MapSellerFilter,
    personalCount: Int,
    consultantCount: Int,
    disguisedCount: Int,
    onSellerFilterChange: (MapSellerFilter) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = FilingChrome.surface().copy(alpha = if (DfThemeColors.isDark()) 0.84f else 0.92f),
        border = FilingChrome.border(),
        shadowElevation = FilingChrome.elevation,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 8.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            listOf(
                Triple(MapSellerFilter.ALL, "همه", personalCount + consultantCount + disguisedCount),
                Triple(MapSellerFilter.PERSONAL, "مالک", personalCount),
                Triple(MapSellerFilter.CONSULTANT, "مشاور", consultantCount),
                Triple(MapSellerFilter.DISGUISED, "پنهان", disguisedCount),
            ).forEach { (value, label, count) ->
                MapMiniFilterChip(
                    text = "$label ${DateUtils.toPersianDigits(count.toString())}",
                    selected = sellerFilter == value,
                    accent = when (value) {
                        MapSellerFilter.PERSONAL -> DfThemeColors.success()
                        MapSellerFilter.CONSULTANT -> DfThemeColors.info()
                        MapSellerFilter.DISGUISED -> DfThemeColors.warning()
                        MapSellerFilter.ALL -> DfThemeColors.primary()
                    },
                    onClick = { onSellerFilterChange(value) },
                )
            }
        }
    }
}

@Composable
private fun MapMiniFilterChip(
    text: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) accent.copy(alpha = 0.14f) else Color.Transparent,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) accent.copy(alpha = 0.32f) else Color.Transparent,
        ),
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
            style = AppTypography.labelSmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
            color = if (selected) accent else DfThemeColors.textSecondary(),
            maxLines = 1,
        )
    }
}

@Composable
private fun MapLegendCapsule(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = FilingChrome.surface().copy(alpha = if (DfThemeColors.isDark()) 0.86f else 0.94f),
        border = FilingChrome.border(),
        shadowElevation = FilingChrome.elevation,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LegendDot(color = DfThemeColors.success(), label = "مالک")
            LegendDot(color = DfThemeColors.info(), label = "مشاور")
            LegendDot(color = DfThemeColors.warning(), label = "پنهان")
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(color),
        )
        Text(
            text = label,
            style = AppTypography.labelSmall,
            color = DfThemeColors.textSecondary(),
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun MapLayersSheet(
    selected: MapStyle,
    onSelect: (MapStyle) -> Unit,
    onDismiss: () -> Unit,
) {
    DfModalBottomSheet(onDismissRequest = onDismiss) {
        DfSheetScaffold(
            title = "نوع نقشه",
            subtitle = "ظاهر لایهٔ نقشه را انتخاب کنید",
            sectionLabel = "فایلینگ",
            icon = DfIcons.Layers,
            onClose = onDismiss,
            bodyHeightFraction = 0.42f,
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = FilingChrome.shape,
                color = FilingChrome.surface(),
                border = FilingChrome.border(),
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    MapStyle.entries.forEach { style ->
                        val active = selected == style
                        Surface(
                            onClick = { onSelect(style) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = FilingChrome.shapeSmall,
                            color = if (active) {
                                DfThemeColors.primary().copy(alpha = 0.10f)
                            } else {
                                Color.Transparent
                            },
                            border = if (active) {
                                BorderStroke(1.dp, DfThemeColors.primary().copy(alpha = 0.24f))
                            } else {
                                FilingChrome.border()
                            },
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = when (style) {
                                        MapStyle.STANDARD -> DfIcons.Map
                                        MapStyle.TOPO -> DfIcons.Compass
                                        MapStyle.SATELLITE -> DfIcons.Sparkles
                                    },
                                    contentDescription = null,
                                    tint = if (active) DfThemeColors.primary() else DfThemeColors.textMuted(),
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = style.label,
                                    style = AppTypography.cardTitle,
                                    fontWeight = FontWeight.Bold,
                                    color = if (active) DfThemeColors.primary() else DfThemeColors.textPrimary(),
                                    modifier = Modifier.weight(1f),
                                )
                                if (active) {
                                    Icon(
                                        imageVector = DfIcons.Check,
                                        contentDescription = null,
                                        tint = DfThemeColors.primary(),
                                        modifier = Modifier.size(16.dp),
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
    val depositText = marker.depositLabel?.trim()?.takeIf { it.isNotBlank() && it != "—" }
    val rentText = marker.rentLabel?.trim()?.takeIf { it.isNotBlank() && it != "—" }
    val isRentDeal = depositText != null || rentText != null
    val salePrice = marker.priceLabel?.trim()?.takeIf { it.isNotBlank() && it != "—" }
    val placeLine = remember(marker) { mapMarkerPlaceLine(marker) }
    val accuracyLabel = marker.locationLabel?.trim()?.takeIf { it.isNotBlank() }
    val marketPresentation = remember(marker.valueScore, marker.marketTier, marker.verdict) {
        ListingValueUtils.presentationFor(marker.valueScore, marker.marketTier, marker.verdict)
            ?: marker.verdict?.takeIf { it.isNotBlank() }?.let { verdict ->
                val tier = when {
                    "زیر" in verdict -> ListingMarketTier.Under
                    "بالا" in verdict || "گران" in verdict -> ListingMarketTier.Over
                    "منصف" in verdict || "متعادل" in verdict || "متعارف" in verdict -> ListingMarketTier.Fair
                    else -> ListingMarketTier.Unknown
                }
                if (tier == ListingMarketTier.Unknown) null
                else ListingValueUtils.buildPresentation(tier, 0.0, verdict)
            }
    }
    val specItems = listOfNotNull(
        marker.areaLabel?.takeIf { it.isNotBlank() },
        marker.rooms?.takeIf { it.isNotBlank() }?.let { rooms ->
            if ("خواب" in rooms || "اتاق" in rooms) rooms else "$rooms خواب"
        },
        marker.ppsLabel?.takeIf { it.isNotBlank() }?.let { "هر متر $it" },
    )

    Surface(
        shape = FilingChrome.shape,
        color = FilingChrome.surface().copy(alpha = if (DfThemeColors.isDark()) 0.96f else 0.98f),
        shadowElevation = FilingChrome.elevationRaised,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .width(36.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(DfThemeColors.outlineSubtle().copy(alpha = 0.55f)),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clip(FilingChrome.shapeSmall),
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
                            .background(Color.Black.copy(alpha = 0.08f)),
                    )
                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(6.dp),
                        shape = AppShapes.Chip,
                        color = sellerColor.copy(alpha = 0.92f),
                        shadowElevation = 0.dp,
                    ) {
                        Text(
                            text = sellerLabel,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            style = AppTypography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Text(
                            text = marker.title?.ifBlank { "آگهی بدون عنوان" } ?: "آگهی بدون عنوان",
                            style = AppTypography.cardTitle,
                            fontWeight = FontWeight.Bold,
                            color = DfThemeColors.textPrimary(),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Surface(
                            onClick = onDismiss,
                            shape = CircleShape,
                            color = DfThemeColors.surfaceVariant().copy(alpha = 0.55f),
                            shadowElevation = 0.dp,
                            modifier = Modifier.size(32.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = DfIcons.X,
                                    contentDescription = "بستن",
                                    tint = DfThemeColors.textSecondary(),
                                    modifier = Modifier.size(14.dp),
                                )
                            }
                        }
                    }

                    if (placeLine.isNotBlank()) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = DfIcons.MapPin,
                                contentDescription = null,
                                tint = DfThemeColors.error(),
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = placeLine,
                                style = AppTypography.bodyDescription,
                                fontWeight = FontWeight.SemiBold,
                                color = DfThemeColors.textSecondary(),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    accuracyLabel?.let { label ->
                        Text(
                            text = label,
                            style = AppTypography.meta,
                            color = DfThemeColors.textMuted(),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            if (isRentDeal) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    MapPreviewPriceTile(
                        label = "ودیعه / رهن",
                        value = depositText ?: "—",
                        modifier = Modifier.weight(1f),
                    )
                    MapPreviewPriceTile(
                        label = "اجاره ماهانه",
                        value = rentText ?: "—",
                        modifier = Modifier.weight(1f),
                    )
                }
            } else {
                MapPreviewPriceTile(
                    label = "قیمت فروش",
                    value = salePrice ?: "قیمت نامشخص",
                    modifier = Modifier.fillMaxWidth(),
                    featured = true,
                )
            }

            marketPresentation?.let { presentation ->
                MapPreviewMarketBanner(presentation = presentation)
            }

            if (specItems.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    specItems.forEach { item ->
                        MapPreviewMetaChip(text = item)
                    }
                }
            }

            marker.datasetName?.takeIf { it.isNotBlank() }?.let { source ->
                Text(
                    text = source,
                    style = AppTypography.meta,
                    color = DfThemeColors.textMuted(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DfPrimaryButton(
                    text = "مشاهده آگهی",
                    onClick = onOpen,
                    modifier = Modifier.weight(1f),
                    compact = true,
                )
                Surface(
                    onClick = onNavigate,
                    shape = CircleShape,
                    color = DfThemeColors.primary().copy(alpha = 0.10f),
                    shadowElevation = 0.dp,
                    modifier = Modifier.size(46.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = DfIcons.Compass,
                            contentDescription = "مسیریابی",
                            tint = DfThemeColors.primary(),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

private fun mapMarkerPlaceLine(marker: DatasetMapMarkerDto): String {
    val parts = linkedSetOf<String>()
    marker.city?.trim()?.takeIf { it.isNotBlank() }?.let(parts::add)
    marker.district?.trim()?.takeIf { it.isNotBlank() }?.let(parts::add)
    marker.neighborhood?.trim()?.takeIf { it.isNotBlank() && it !in parts }?.let(parts::add)
    marker.street?.trim()?.takeIf { it.isNotBlank() }?.let(parts::add)
    return parts.joinToString(" · ")
}

@Composable
private fun MapPreviewPriceTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    featured: Boolean = false,
) {
    Surface(
        modifier = modifier,
        shape = FilingChrome.shapeSmall,
        color = if (featured) {
            DfThemeColors.primary().copy(alpha = 0.08f)
        } else {
            DfThemeColors.surfaceVariant().copy(alpha = 0.42f)
        },
        shadowElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                text = label,
                style = AppTypography.meta,
                color = DfThemeColors.textMuted(),
                maxLines = 1,
            )
            Text(
                text = value,
                style = if (featured) {
                    AppTypography.sectionTitle.copy(fontSize = 18.sp, lineHeight = 22.sp)
                } else {
                    AppTypography.cardTitle
                },
                fontWeight = FontWeight.Bold,
                color = DfThemeColors.textPrimary(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun MapPreviewMarketBanner(
    presentation: ListingValuePresentation,
) {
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
        color = accent.copy(alpha = 0.09f),
        shadowElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 11.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(16.dp),
                )
            }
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

@Composable
private fun MapPreviewMetaChip(
    text: String,
) {
    Surface(
        shape = AppShapes.Chip,
        color = DfThemeColors.surfaceVariant().copy(alpha = 0.45f),
        shadowElevation = 0.dp,
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            style = AppTypography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = DfThemeColors.textSecondary(),
            maxLines = 1,
        )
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
    restrictToMarkerRegion: Boolean = false,
    fallbackToIran: Boolean = false,
    visibleMarkerTokens: Set<String>? = null,
) {
    var fittedKey by remember { mutableStateOf("") }
    var viewportRestored by remember { mutableStateOf(false) }
    var cameraReady by remember { mutableStateOf(false) }
    var allowedBounds by remember { mutableStateOf<org.osmdroid.util.BoundingBox?>(null) }
    var fittedMinZoom by remember { mutableStateOf<Double?>(null) }
    val viewportCallback by rememberUpdatedState(onViewportChanged)
    val tileSourceState by rememberUpdatedState(tileSource)
    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            ComposeOwnedMapView(ctx).apply {
                layoutParams = android.view.ViewGroup.LayoutParams(
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                )
                setTileSource(tileSourceState)
                setMultiTouchControls(true)
                if (fallbackToIran) {
                    controller.setCenter(GeoPoint(32.0, 53.0))
                    controller.setZoom(5.5)
                    minZoomLevel = 3.0
                } else {
                    controller.setZoom(13.0)
                }
                if (viewportCallback != null) {
                    addMapListener(object : MapListener {
                        override fun onScroll(event: ScrollEvent?): Boolean {
                            if (!isReleased && cameraReady) {
                                if (restrictToMarkerRegion) {
                                    val bounds = allowedBounds
                                    if (bounds != null) {
                                        val center = mapCenter
                                        val lat = center.latitude.coerceIn(bounds.latSouth, bounds.latNorth)
                                        val lon = center.longitude.coerceIn(bounds.lonWest, bounds.lonEast)
                                        if (lat != center.latitude || lon != center.longitude) {
                                            controller.setCenter(GeoPoint(lat, lon))
                                            return false
                                        }
                                    }
                                }
                                viewportCallback?.invoke(readMapViewport(this@apply))
                            }
                            return false
                        }

                        override fun onZoom(event: ZoomEvent?): Boolean {
                            if (!isReleased && cameraReady) viewportCallback?.invoke(readMapViewport(this@apply))
                            return false
                        }
                    })
                }
                // Do not report the osmdroid default (0, 0) before the first
                // marker-fit / restored camera is applied. It is not a user viewport.
                if (!autoFitMarkers && restoreViewport == null) {
                    cameraReady = true
                    post { if (!isReleased) viewportCallback?.invoke(readMapViewport(this)) }
                }
            }
        },
        onReset = null,
        onRelease = { view -> view.release() },
        update = { view ->
            if (view.isReleased) return@AndroidView
            if (view.tileProvider.tileSource != tileSourceState) {
                view.setTileSource(tileSourceState)
            }
            restoreViewport?.let { viewport ->
                if (!viewportRestored) {
                    viewportRestored = true
                    view.controller.setCenter(GeoPoint(viewport.centerLat, viewport.centerLon))
                    view.controller.setZoom(viewport.zoom)
                    cameraReady = true
                }
            }
            view.overlays.removeAll { it is Marker }
            val points = markers.mapNotNull { marker ->
                val lat = marker.lat ?: return@mapNotNull null
                val lng = marker.lng ?: return@mapNotNull null
                GeoPoint(lat, lng)
            }
            markers.forEach { item ->
                if (visibleMarkerTokens != null && item.token !in visibleMarkerTokens) return@forEach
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
            if (restrictToMarkerRegion && points.isNotEmpty()) {
                val latMin = points.minOf { it.latitude }
                val latMax = points.maxOf { it.latitude }
                val lonMin = points.minOf { it.longitude }
                val lonMax = points.maxOf { it.longitude }
                val padLat = ((latMax - latMin) * 0.15).coerceAtLeast(0.02)
                val padLon = ((lonMax - lonMin) * 0.15).coerceAtLeast(0.02)
                allowedBounds = org.osmdroid.util.BoundingBox(latMax + padLat, lonMax + padLon, latMin - padLat, lonMin - padLon)
            }
            if (autoFitMarkers && points.isNotEmpty() && key != fittedKey && restoreViewport == null) {
                fittedKey = key
                val bounds = org.osmdroid.util.BoundingBox.fromGeoPoints(points)
                view.post fit@{
                    if (view.isReleased) return@fit
                    view.zoomToBoundingBox(bounds, true, 120)
                    // Camera fitting is asynchronous; publish the real viewport
                    // only after the fit, never the initial ocean coordinates.
                    view.post report@{
                        if (view.isReleased) return@report
                        if (restrictToMarkerRegion && fittedMinZoom == null) {
                            fittedMinZoom = view.zoomLevelDouble
                            view.minZoomLevel = view.zoomLevelDouble
                        }
                        cameraReady = true
                        viewportCallback?.invoke(readMapViewport(view))
                    }
                }
            }
            if (fallbackToIran && points.isEmpty() && restoreViewport == null && !cameraReady) {
                view.post fallback@{
                    if (view.isReleased) return@fallback
                    view.controller.setCenter(GeoPoint(32.0, 53.0))
                    view.controller.setZoom(5.5)
                    cameraReady = true
                }
            }
            view.invalidate()
        },
    )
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
        marker.district,
        marker.street,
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
