package ir.divarfiling.mobile.feature.tools

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfFeatureCard
import ir.divarfiling.mobile.core.design.components.DfScreenContainerColor
import ir.divarfiling.mobile.feature.crm.components.PropertyLocationMapPickerSheet
import ir.divarfiling.mobile.feature.filing.components.ListingMiniMap
import ir.divarfiling.mobile.feature.filing.components.MiniMapPoint

@Composable
fun GeoToolsScreen(
    onBack: () -> Unit,
    viewModel: GeoToolsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val clipboard = LocalClipboardManager.current
    var picker by rememberSaveable { mutableStateOf(false) }
    var markerCategory by rememberSaveable(state.latitude, state.longitude, state.radiusM) { mutableStateOf<String?>(null) }
    val markerRows = state.access?.markers.orEmpty()
    val visibleMarkers = markerRows.filter { markerCategory == null || it.key == markerCategory }
        .take(80).mapNotNull { marker ->
            val mLat = marker.lat ?: return@mapNotNull null
            val mLng = marker.lng ?: return@mapNotNull null
            MiniMapPoint(mLat, mLng, marker.name.ifBlank { marker.label }, marker.distanceLabel)
        }
    val lat = state.latitude
    val lng = state.longitude
    Scaffold(
        containerColor = DfScreenContainerColor,
        topBar = {
            Row(
                modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(AppSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) { Icon(DfIcons.ArrowRight, contentDescription = "بازگشت") }
                Column(modifier = Modifier.weight(1f)) {
                    Text("هوشمندی موقعیت", style = AppTypography.cardTitle, fontWeight = FontWeight.Bold,
                        color = DfThemeColors.textPrimary())
                    Text("تحلیل دسترسی و تشخیص آدرس روی نقشه", style = AppTypography.labelSmall,
                        color = DfThemeColors.textMuted())
                }
            }
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(horizontal = AppSpacing.screenHorizontal, vertical = AppSpacing.md),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            item(key = "location") {
                DfFeatureCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(AppSpacing.md), verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                        Text("موقعیت مورد بررسی", style = AppTypography.cardTitle, fontWeight = FontWeight.Bold)
                        if (lat != null && lng != null) {
                            ListingMiniMap(latitude = lat, longitude = lng, title = "موقعیت انتخاب‌شده",
                                modifier = Modifier.fillMaxWidth(),
                                zoom = when (state.radiusM) { 500 -> 15.0; 1000 -> 14.0; 2000 -> 13.0; else -> 12.5 },
                                additionalPoints = visibleMarkers,
                            )
                            if (markerRows.isNotEmpty()) {
                                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Text(DateUtils.toPersianDigits("${visibleMarkers.size} نقطه روی نقشه"),
                                        modifier = Modifier.weight(1f), style = AppTypography.labelSmall, color = DfThemeColors.textMuted())
                                    if (markerCategory != null) TextButton(onClick = { markerCategory = null }) { Text("همه نقاط") }
                                }
                                Text("برای دیدن نقاط یک دسته، کارت همان دسته را از پایین انتخاب کنید.",
                                    style = AppTypography.labelSmall, color = DfThemeColors.textMuted())
                            }
                        } else {
                            Text("یک نقطه روی نقشه انتخاب کنید. نیازی به ساخت فایل ملک نیست.",
                                color = DfThemeColors.textSecondary())
                        }
                        Button(onClick = { picker = true }, modifier = Modifier.fillMaxWidth()) {
                            Text(if (lat == null) "انتخاب روی نقشه" else "تغییر موقعیت")
                        }
                        Text("شعاع بررسی امکانات", style = AppTypography.labelSmall, color = DfThemeColors.textMuted())
                        listOf(listOf(500, 1000), listOf(2000, 3000)).forEach { radii ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                                radii.forEach { radius ->
                                    FilterChip(
                                        modifier = Modifier.weight(1f),
                                        selected = state.radiusM == radius,
                                        onClick = { viewModel.selectRadius(radius) },
                                        label = {
                                            val label = if (radius < 1000) "$radius متر" else "${radius / 1000} کیلومتر"
                                            Text(DateUtils.toPersianDigits(label))
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }
            if (lat != null && lng != null) {
                item(key = "address") {
                    DfFeatureCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(AppSpacing.md), verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                            Text("آدرس شناسایی‌شده", style = AppTypography.cardTitle, fontWeight = FontWeight.Bold)
                            if (state.addressLoading) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                            state.addressError?.let { Text(it, color = DfThemeColors.textSecondary()) }
                            state.address?.let { address ->
                                val formatted = address.formattedAddress.orEmpty()
                                Text(formatted.ifBlank { "آدرس قابل اتکایی پیدا نشد." }, color = DfThemeColors.textPrimary())
                                val precision = when (address.locationPrecision) {
                                    "exact" -> "موقعیت دقیق‌تر"
                                    "approximate" -> "موقعیت تقریبی"
                                    else -> "دقت نامشخص"
                                }
                                Text(precision, style = AppTypography.labelSmall, color = DfThemeColors.textMuted())
                                if (formatted.isNotBlank()) TextButton(onClick = { clipboard.setText(AnnotatedString(formatted)) }) { Text("کپی آدرس") }
                            }
                            TextButton(onClick = viewModel::analyzeAddress, enabled = !state.addressLoading) { Text("تشخیص مجدد") }
                        }
                    }
                }
                item(key = "access") {
                    DfFeatureCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(AppSpacing.md), verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                            Text("امکانات و دسترسی‌ها", style = AppTypography.cardTitle, fontWeight = FontWeight.Bold)
                            if (state.accessLoading) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                            state.accessError?.let { Text(it, color = DfThemeColors.textSecondary()) }
                            state.access?.let { data ->
                                Text(DateUtils.toPersianDigits("${data.totalPois} مکان · ${data.categoriesFound} دسته"),
                                    style = AppTypography.cardTitle, color = DfThemeColors.primary())
                                data.radiusLabel?.let { Text(it, style = AppTypography.labelSmall, color = DfThemeColors.textMuted()) }
                                Text(data.disclaimer ?: "فاصله خط مستقیم است، نه مسیر واقعی.", style = AppTypography.labelSmall,
                                    color = DfThemeColors.textMuted())
                                data.reportCopy?.takeIf { it.isNotBlank() }?.let { report ->
                                    TextButton(onClick = { clipboard.setText(AnnotatedString(report)) }) { Text("کپی گزارش امکانات") }
                                }
                            }
                            TextButton(onClick = viewModel::analyzeAccess, enabled = !state.accessLoading) { Text("محاسبه مجدد") }
                        }
                    }
                }
                val categories = state.access?.categories.orEmpty()
                if (categories.isNotEmpty() && categories.none { it.count > 0 }) {
                    item(key = "empty") { Text("در این شعاع مکان ثبت‌شده‌ای پیدا نشد. شعاع بزرگ‌تر را امتحان کنید.", color = DfThemeColors.textSecondary()) }
                }
                items(categories.filter { it.count > 0 }, key = { it.key }) { category ->
                    DfFeatureCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(AppSpacing.md), verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Text(category.label, modifier = Modifier.weight(1f), style = AppTypography.cardTitle)
                                Text(DateUtils.toPersianDigits("${category.count} مورد"), color = DfThemeColors.primary())
                            }
                            if (markerRows.any { it.key == category.key }) {
                                TextButton(onClick = { markerCategory = if (markerCategory == category.key) null else category.key }) {
                                    Text(if (markerCategory == category.key) "نمایش همه نقاط" else "نمایش روی نقشه")
                                }
                            }
                            category.nearest.forEach { place ->
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                                    Text(place.name, modifier = Modifier.weight(1f), color = DfThemeColors.textSecondary())
                                    Text(place.distanceLabel, style = AppTypography.labelSmall, color = DfThemeColors.textMuted())
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    if (picker) {
        PropertyLocationMapPickerSheet(
            initialLatitude = lat, initialLongitude = lng,
            onConfirm = { latitude, longitude -> picker = false; viewModel.selectLocation(latitude, longitude) },
            onDismiss = { picker = false },
        )
    }
}
