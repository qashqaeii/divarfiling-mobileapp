package ir.divarfiling.mobile.feature.filing.map

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.components.DfDecorIcons
import ir.divarfiling.mobile.core.design.components.DfDetailPageHeader
import ir.divarfiling.mobile.core.design.components.DfDetailSkeleton
import ir.divarfiling.mobile.core.design.components.DfErrorBanner
import ir.divarfiling.mobile.core.design.components.DfHeaderSections
import ir.divarfiling.mobile.core.design.components.DfPullRefresh
import ir.divarfiling.mobile.core.design.components.DfScreenContainerColor
import ir.divarfiling.mobile.core.network.DatasetMapMarkerDto
import org.osmdroid.tileprovider.tilesource.TileSourceFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CrmPropertyMapScreen(
    onBack: () -> Unit,
    onPropertyClick: (Long) -> Unit,
    viewModel: CrmPropertyMapViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val markers = state.mapData?.markers.orEmpty()
        .filter { it.propertyId != null && it.lat != null && it.lng != null }
    var mapLayer by remember { mutableStateOf(0) }
    var showPropertyList by remember { mutableStateOf(false) }
    var propertySearch by remember { mutableStateOf("") }
    var filterMode by remember { mutableStateOf(0) }
    val shownMarkers = markers.filter { marker ->
        when (filterMode) {
            1 -> marker.transactionStatus?.contains("sale", ignoreCase = true) == true ||
                marker.transactionStatus?.contains("فروش") == true
            2 -> marker.transactionStatus?.contains("rent", ignoreCase = true) == true ||
                marker.transactionStatus?.contains("اجاره") == true
            else -> true
        }
    }
    val listMarkers = shownMarkers.filter { marker ->
        val q = propertySearch.trim()
        q.isEmpty() || listOfNotNull(marker.title, marker.city, marker.neighborhood, marker.street)
            .any { it.contains(q, ignoreCase = true) }
    }
    val selected = shownMarkers.firstOrNull { it.propertyId == state.selectedPropertyId }

    LaunchedEffect(state.snackbarMessage) {
        val message = state.snackbarMessage ?: return@LaunchedEffect
        val result = snackbar.showSnackbar(message = message, actionLabel = "تلاش مجدد")
        viewModel.clearSnackbar()
        if (result == SnackbarResult.ActionPerformed) {
            viewModel.retryAfterError()
        }
    }

    Scaffold(
        containerColor = DfScreenContainerColor,
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        DfPullRefresh(
            isRefreshing = state.isRefreshing,
            onRefresh = viewModel::refresh,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            when {
                state.isInitialLoading -> DfDetailSkeleton()
                state.error != null && state.mapData == null -> {
                    Column(modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal)) {
                        CrmMapTopHeader(
                            subtitle = "موقعیت فایل‌ها",
                            onBack = onBack,
                        )
                        DfErrorBanner(state.error!!)
                    }
                }
                else -> {
                    Box(modifier = Modifier.fillMaxSize()) {
                        FilingOsmdroidMap(
                            markers = markers,
                            selectedToken = selected?.token,
                            onMarkerClick = { token ->
                                val id = markers.firstOrNull { it.token == token }?.propertyId
                                viewModel.selectProperty(id)
                            },
                            modifier = Modifier.fillMaxSize(),
                            autoFitMarkers = state.mapViewport == null && markers.isNotEmpty(),
                            restrictToMarkerRegion = true,
                            visibleMarkerTokens = shownMarkers.mapNotNull { it.token }.toSet(),
                            tileSource = when (mapLayer) {
                                1 -> TileSourceFactory.OpenTopo
                                2 -> TileSourceFactory.USGS_SAT
                                else -> TileSourceFactory.MAPNIK
                            },
                            restoreViewport = state.mapViewport,
                            onViewportChanged = viewModel::onViewportChanged,
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.TopCenter),
                        ) {
                            CrmMapTopHeader(
                                subtitle = when {
                                    state.isMapLoading -> "در حال به‌روزرسانی…"
                                    markers.isEmpty() -> "فایل مکان‌دار در محدوده فعلی نیست"
                                    else -> "${DateUtils.toPersianDigits(markers.size.toString())} فایل در محدوده"
                                },
                                onBack = onBack,
                            )
                            Surface(
                                modifier = Modifier.fillMaxWidth()
                                    .padding(horizontal = AppSpacing.screenHorizontal, vertical = 5.dp),
                                color = DfThemeColors.surface().copy(alpha = 0.96f),
                                shape = RoundedCornerShape(18.dp),
                                border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
                                shadowElevation = 3.dp,
                            ) {
                                Column(modifier = Modifier.padding(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        listOf("استاندارد", "توپوگرافی", "ماهواره").forEachIndexed { index, label ->
                                            Surface(
                                                onClick = { mapLayer = index },
                                                modifier = Modifier.weight(1f),
                                                shape = RoundedCornerShape(12.dp),
                                                color = if (mapLayer == index) DfThemeColors.primaryContainer() else DfThemeColors.surface(),
                                            ) {
                                                Text(
                                                    text = label,
                                                    modifier = Modifier.padding(vertical = 10.dp),
                                                    style = AppTypography.labelSmall,
                                                    color = if (mapLayer == index) DfThemeColors.primary() else DfThemeColors.textSecondary(),
                                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                                )
                                            }
                                        }
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        listOf("همه فایل‌ها", "فروش", "رهن و اجاره").forEachIndexed { index, label ->
                                            Surface(
                                                onClick = { filterMode = index; viewModel.selectProperty(null) },
                                                modifier = Modifier.weight(1f),
                                                shape = RoundedCornerShape(12.dp),
                                                color = if (filterMode == index) DfThemeColors.primaryContainer() else DfThemeColors.surface(),
                                            ) {
                                                Text(
                                                    text = label,
                                                    modifier = Modifier.padding(vertical = 10.dp),
                                                    style = AppTypography.labelSmall,
                                                    color = if (filterMode == index) DfThemeColors.primary() else DfThemeColors.textSecondary(),
                                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            Surface(
                                onClick = { showPropertyList = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = AppSpacing.screenHorizontal, vertical = 4.dp),
                                shape = RoundedCornerShape(14.dp),
                                color = DfThemeColors.primary(),
                                shadowElevation = 2.dp,
                            ) {
                                Text(
                                    text = "مشاهده فهرست ${DateUtils.toPersianDigits(shownMarkers.size.toString())} فایل روی نقشه",
                                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp),
                                    style = AppTypography.labelLarge,
                                    color = androidx.compose.ui.graphics.Color.White,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                )
                            }
                            if (shownMarkers.isNotEmpty() && selected == null) {
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = AppSpacing.screenHorizontal, vertical = AppSpacing.xs),
                                    shape = RoundedCornerShape(18.dp),
                                    color = DfThemeColors.surface().copy(alpha = 0.97f),
                                    border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
                                    shadowElevation = 3.dp,
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                                Text(
                                                    text = "نمای زنده فایل‌های ملکی",
                                                    style = AppTypography.cardTitle,
                                                    color = DfThemeColors.textPrimary(),
                                                )
                                                Text(
                                                    text = "روی نشانگر ملک بزنید تا جزئیات آن باز شود",
                                                    style = AppTypography.labelSmall,
                                                    color = DfThemeColors.textSecondary(),
                                                )
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = DfThemeColors.primaryContainer(),
                                            ) {
                                                Text(
                                                    text = DateUtils.toPersianDigits(shownMarkers.size.toString()),
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                                    style = AppTypography.cardTitle,
                                                    color = DfThemeColors.primary(),
                                                )
                                            }
                                        }
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(3.dp)
                                                .background(
                                                    Brush.horizontalGradient(
                                                        listOf(
                                                            DfThemeColors.primary(),
                                                            DfThemeColors.primary().copy(alpha = 0.15f),
                                                        ),
                                                    ),
                                                ),
                                        )
                                    }
                                }
                            }
                            if (state.isMapLoading) {
                                LinearProgressIndicator(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = AppSpacing.screenHorizontal),
                                    color = DfThemeColors.primary(),
                                    trackColor = DfThemeColors.primaryContainer(),
                                )
                            }
                            if (shownMarkers.isEmpty() && !state.isMapLoading && state.mapData != null) {
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = AppSpacing.screenHorizontal, vertical = AppSpacing.xs),
                                    color = DfThemeColors.surface().copy(alpha = 0.94f),
                                    shape = RoundedCornerShape(18.dp),
                                    border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
                                    shadowElevation = 3.dp,
                                ) {
                                    Column(
                                        modifier = Modifier.padding(AppSpacing.sm),
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Text(
                                            if (markers.isNotEmpty()) "برای این فیلتر فایلی پیدا نشد" else "فایل مکان‌داری پیدا نشد",
                                            style = AppTypography.cardTitle,
                                        )
                                        Text(
                                            if (markers.isNotEmpty()) "فیلتر معاملات را تغییر دهید" else "فایل‌های بدون مختصات روی نقشه نمایش داده نمی‌شوند",
                                            style = AppTypography.bodyDescription,
                                            color = DfThemeColors.textSecondary(),
                                        )
                                    }
                                }
                            }
                        }
                        selected?.let { marker ->
                            PropertyMapPreviewCard(
                                marker = marker,
                                onOpen = { marker.propertyId?.let(onPropertyClick) },
                                onDismiss = { viewModel.selectProperty(null) },
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .navigationBarsPadding()
                                    .padding(AppSpacing.screenHorizontal),
                            )
                        }
                    }
                }
            }
        }
    }
    if (showPropertyList) {
        ModalBottomSheet(
            onDismissRequest = { showPropertyList = false },
            containerColor = DfThemeColors.surface(),
            shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = AppSpacing.screenHorizontal),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "فایل‌های شخصی روی نقشه",
                    style = AppTypography.cardTitle,
                    color = DfThemeColors.textPrimary(),
                )
                OutlinedTextField(
                    value = propertySearch,
                    onValueChange = { propertySearch = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("جستجو در عنوان، شهر و محله") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                )
                Text(
                    text = "${DateUtils.toPersianDigits(listMarkers.size.toString())} فایل دارای موقعیت",
                    style = AppTypography.labelSmall,
                    color = DfThemeColors.textSecondary(),
                )
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(420.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(listMarkers, key = { it.propertyId ?: 0L }) { marker ->
                        Surface(
                            onClick = { marker.propertyId?.let(onPropertyClick) },
                            shape = RoundedCornerShape(18.dp),
                            color = DfThemeColors.surfaceVariant(),
                            border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(7.dp),
                            ) {
                                Text(
                                    text = marker.title.orEmpty().ifBlank { "فایل ملکی" },
                                    style = AppTypography.cardTitle,
                                    color = DfThemeColors.textPrimary(),
                                    maxLines = 2,
                                )
                                Text(
                                    text = listOfNotNull(marker.city, marker.neighborhood).joinToString(" · "),
                                    style = AppTypography.labelSmall,
                                    color = DfThemeColors.textSecondary(),
                                )
                                Text(
                                    text = listOfNotNull(marker.priceLabel, marker.depositLabel, marker.rentLabel)
                                        .distinct().joinToString(" + ").ifBlank { "قیمت ثبت نشده" },
                                    style = AppTypography.bodyDescription,
                                    color = DfThemeColors.primary(),
                                    maxLines = 2,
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
private fun CrmMapTopHeader(
    subtitle: String,
    onBack: () -> Unit,
) {
    DfDetailPageHeader(
        title = "نقشه فایل‌های شخصی",
        subtitle = subtitle,
        sectionLabel = DfHeaderSections.CRM,
        titleIconRes = DfDecorIcons.MapPin,
        onBack = onBack,
        showBottomDivider = false,
    )
}

@Composable
private fun PropertyMapPreviewCard(
    marker: DatasetMapMarkerDto,
    onOpen: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    Box(modifier = modifier.fillMaxWidth()) {
        MapListingPreviewCard(
            marker = marker,
            onOpen = onOpen,
            onNavigate = {
                val lat = marker.lat ?: return@MapListingPreviewCard
                val lng = marker.lng ?: return@MapListingPreviewCard
                context.startActivity(
                    Intent(Intent.ACTION_VIEW, Uri.parse("geo:$lat,$lng?q=$lat,$lng")),
                )
            },
            onDismiss = onDismiss,
        )
    }
}
