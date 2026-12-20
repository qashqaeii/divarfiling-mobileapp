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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.saveable.rememberSaveable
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
import ir.divarfiling.mobile.core.design.components.DfSnackbarHost as SnackbarHost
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
import ir.divarfiling.mobile.core.design.components.DfEmptyState
import ir.divarfiling.mobile.core.design.components.DfEmptyVariant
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
    var mapLayer by rememberSaveable { mutableStateOf(0) }
    var showPropertyList by rememberSaveable { mutableStateOf(false) }
    var propertySearch by rememberSaveable { mutableStateOf("") }
    var filterMode by rememberSaveable { mutableStateOf(0) }
    var showMapOptions by rememberSaveable { mutableStateOf(false) }
    val shownMarkers = markers.filter { marker ->
        filterMode == 0 || crmMapDealMode(marker) == filterMode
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
                state.isInitialLoading -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        CrmMapTopHeader(
                            subtitle = "در حال دریافت موقعیت املاک من",
                            onBack = onBack,
                        )
                        DfDetailSkeleton()
                    }
                }
                state.error != null && state.mapData == null -> {
                    Column(modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal)) {
                        CrmMapTopHeader(
                            subtitle = "موقعیت فایل‌ها",
                            onBack = onBack,
                        )
                        DfErrorBanner(state.error!!)
                        DfEmptyState(
                            title = "نقشه املاک من بارگذاری نشد",
                            subtitle = "اتصال را بررسی کنید و دوباره تلاش کنید.",
                            variant = DfEmptyVariant.Error,
                            actionLabel = "تلاش مجدد",
                            onAction = viewModel::refresh,
                            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                        )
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
                            restrictToMarkerRegion = false,
                            fallbackToIran = true,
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
                                    else -> "${DateUtils.toPersianDigits(shownMarkers.size.toString())} فایل در محدوده"
                                },
                                onBack = onBack,
                            )
                            Surface(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
                                color = DfThemeColors.surface(),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        listOf("همه", "فروش", "رهن و اجاره").forEachIndexed { index, label ->
                                            Surface(onClick = { filterMode = index; viewModel.selectProperty(null) },
                                                modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp),
                                                color = if (filterMode == index) DfThemeColors.primaryContainer() else DfThemeColors.surface()) {
                                                Text(label, modifier = Modifier.padding(vertical = 14.dp),
                                                    style = AppTypography.labelSmall,
                                                    color = if (filterMode == index) DfThemeColors.primary() else DfThemeColors.textSecondary(),
                                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                                            }
                                        }
                                        IconButton(onClick = { showMapOptions = !showMapOptions }, modifier = Modifier.size(48.dp)) {
                                            Icon(DfIcons.Map, contentDescription = "لایه‌های نقشه", tint = if (showMapOptions) DfThemeColors.primary() else DfThemeColors.textSecondary())
                                        }
                                    }
                                    if (showMapOptions) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            listOf("استاندارد", "توپوگرافی", "ماهواره").forEachIndexed { index, label ->
                                                Surface(onClick = { mapLayer = index; showMapOptions = false }, modifier = Modifier.weight(1f),
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = if (mapLayer == index) DfThemeColors.primaryContainer() else DfThemeColors.surface()) {
                                                    Text(label, modifier = Modifier.padding(vertical = 14.dp),
                                                        style = AppTypography.labelSmall,
                                                        color = if (mapLayer == index) DfThemeColors.primary() else DfThemeColors.textSecondary(),
                                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                                                }
                                            }
                                        }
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
                                    shadowElevation = 0.dp,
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
                        if (selected == null) {
                            Surface(
                                onClick = { showPropertyList = true },
                                modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(16.dp),
                                shape = RoundedCornerShape(24.dp),
                                color = DfThemeColors.primary(),
                            ) {
                                Text("فهرست فایل‌ها · " + DateUtils.toPersianDigits(shownMarkers.size.toString()),
                                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 15.dp),
                                    style = AppTypography.labelLarge,
                                    color = androidx.compose.ui.graphics.Color.White)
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
                    text = "املاک من روی نقشه",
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
                        .heightIn(max = 420.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items(listMarkers, key = { it.propertyId ?: 0L }) { marker ->
                        Surface(
                            onClick = { showPropertyList = false; marker.propertyId?.let(onPropertyClick) },
                            shape = RoundedCornerShape(18.dp),
                            color = DfThemeColors.surfaceVariant(),
                            border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp),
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
                                    text = crmMapPrices(marker).joinToString(" · ").ifBlank { "قیمت ثبت نشده" },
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
        title = "نقشه املاک من",
        subtitle = subtitle,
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
    val prices = crmMapPrices(marker)
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = DfThemeColors.surface(),
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(marker.title.orEmpty().ifBlank { "فایل ملکی" }, style = AppTypography.cardTitle,
                        color = DfThemeColors.textPrimary(), maxLines = 2)
                    val place = listOfNotNull(marker.city, marker.neighborhood, marker.street).filter { it.isNotBlank() }.distinct().joinToString(" · ")
                    if (place.isNotBlank()) Text(place, style = AppTypography.labelSmall, color = DfThemeColors.textSecondary(), maxLines = 1)
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                    Icon(DfIcons.X, contentDescription = "بستن", tint = DfThemeColors.textSecondary())
                }
            }
            prices.ifEmpty { listOf("قیمت ثبت نشده") }.forEach { price ->
                Text(price, style = AppTypography.labelLarge, color = DfThemeColors.textPrimary())
            }
            val specs = listOfNotNull(marker.areaLabel, marker.rooms?.takeIf { it.isNotBlank() }?.let { "$it خواب" }).filter { it.isNotBlank() }.joinToString(" · ")
            if (specs.isNotBlank()) Text(specs, style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(onClick = onOpen, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp), color = DfThemeColors.primary()) {
                    Text("جزئیات ملک", modifier = Modifier.padding(vertical = 14.dp), style = AppTypography.labelLarge,
                        color = androidx.compose.ui.graphics.Color.White, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                }
                Surface(onClick = {
                    val lat = marker.lat
                    val lng = marker.lng
                    if (lat != null && lng != null) {
                        try { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("geo:$lat,$lng?q=$lat,$lng"))) }
                        catch (_: android.content.ActivityNotFoundException) {
                            android.widget.Toast.makeText(context, "برنامه مسیریابی نصب نیست", android.widget.Toast.LENGTH_SHORT).show()
                        }
                    }
                }, shape = RoundedCornerShape(10.dp), color = DfThemeColors.surfaceVariant()) {
                    Text("مسیریابی", modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        style = AppTypography.labelLarge, color = DfThemeColors.textPrimary())
                }
            }
        }
    }
}


private fun usableMapPrice(value: String?): String? =
    value?.trim()?.takeUnless { it.isBlank() || it == "—" || it == "-" }

internal fun crmMapDealMode(marker: DatasetMapMarkerDto): Int {
    val mode = marker.dealMode.orEmpty().trim().lowercase()
    if (mode.contains("اجاره") || mode.contains("رهن") || mode.contains("rent") || mode.contains("lease")) return 2
    if (mode.contains("فروش") || mode.contains("sale") || mode.contains("sell")) return 1
    val price = marker.priceLabel.orEmpty()
    if (usableMapPrice(marker.depositLabel) != null || usableMapPrice(marker.rentLabel) != null ||
        price.contains("اجاره") || price.contains("رهن")) return 2
    if (price.contains("فروش") || price.contains("قیمت کل")) return 1
    return 0
}

internal fun crmMapPrices(marker: DatasetMapMarkerDto): List<String> {
    val deposit = usableMapPrice(marker.depositLabel)
    val rent = usableMapPrice(marker.rentLabel)
    if (crmMapDealMode(marker) == 2 && (deposit != null || rent != null)) {
        return listOfNotNull(
            deposit?.let { if (it.startsWith("رهن") || it.startsWith("ودیعه")) it else "رهن: $it" },
            rent?.let { if (it.startsWith("اجاره")) it else "اجاره: $it" }
        )
    }
    return listOfNotNull(usableMapPrice(marker.priceLabel))
}
