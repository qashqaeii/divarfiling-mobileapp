package ir.divarfiling.mobile.feature.filing.map

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
                            markers = shownMarkers,
                            selectedToken = selected?.token,
                            onMarkerClick = { token ->
                                val id = markers.firstOrNull { it.token == token }?.propertyId
                                viewModel.selectProperty(id)
                            },
                            modifier = Modifier.fillMaxSize(),
                            autoFitMarkers = state.mapViewport == null && markers.isNotEmpty(),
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
                            if (markers.isNotEmpty() && selected == null) {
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
                                                    text = DateUtils.toPersianDigits(markers.size.toString()),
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
                            if (markers.isEmpty() && !state.isMapLoading && state.mapData != null) {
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
                                            "در این محدوده فایلی پیدا نشد",
                                            style = AppTypography.cardTitle,
                                        )
                                        Text(
                                            "نقشه را جابه‌جا کنید تا فایل‌های محدوده جدید بارگذاری شوند",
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
