package ir.divarfiling.mobile.feature.team

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import ir.divarfiling.mobile.core.design.*
import ir.divarfiling.mobile.core.design.components.*
import ir.divarfiling.mobile.core.network.*
import ir.divarfiling.mobile.data.repository.ApiResult
import ir.divarfiling.mobile.data.repository.TeamRepository
import ir.divarfiling.mobile.feature.filing.map.FilingOsmdroidMap
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AgencyMapFilters(
    val city: String = "",
    val district: String = "",
    val propertyType: String = "",
    val dealMode: String = "",
    val minPrice: String = "",
    val maxPrice: String = "",
    val minArea: String = "",
    val maxArea: String = "",
    val availability: String = "",
    val ownership: String = "",
) {
    fun params() = mapOf("city" to city.trim(), "district" to district.trim(),
        "property_type" to propertyType.trim(), "deal_mode" to dealMode,
        "min_price" to minPrice, "max_price" to maxPrice, "min_area" to minArea,
        "max_area" to maxArea, "availability" to availability,
        "scope" to if (ownership == "mine") "published_by_me" else "all",
        "ownership" to if (ownership == "others") "others" else "").filterValues { it.isNotBlank() }
}

data class AgencySharedMapState(val payload: AgencySharedMapPayload? = null,
    val loading: Boolean = true, val error: String? = null)

@HiltViewModel
class AgencySharedMapViewModel @Inject constructor(private val repository: TeamRepository): ViewModel() {
    private val mutable = MutableStateFlow(AgencySharedMapState())
    val state = mutable.asStateFlow()
    private var job: Job? = null
    fun load(filters: AgencyMapFilters) {
        job?.cancel()
        mutable.value = AgencySharedMapState()
        job = viewModelScope.launch {
            when (val result = repository.getAgencySharedMap(filters.params())) {
                is ApiResult.Success -> mutable.value = AgencySharedMapState(result.data, false)
                is ApiResult.Error -> mutable.value = AgencySharedMapState(loading = false, error = result.message)
            }
        }
    }
}

@Composable
internal fun AgencySharedMapEntry(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(onClick = onClick, modifier = modifier.fillMaxWidth(), shape = AppShapes.CardSmall,
        color = DfThemeColors.surface(), border = BorderStroke(1.dp, DfThemeColors.outlineSubtle())) {
        Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            AgencyToolIcon(DfIcons.Layers)
            Column(Modifier.weight(1f)) {
                Text("نقشه مشترک آژانس", style = AppTypography.cardTitle, fontWeight = FontWeight.Bold)
                Text("موقعیت تقریبی فایل‌های تیم", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
            }
            Text("مشاهده", style = AppTypography.labelSmall, color = DfThemeColors.primary())
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AgencySharedMapSheet(onClose: () -> Unit, onOpen: (Long) -> Unit,
    viewModel: AgencySharedMapViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var filters by remember { mutableStateOf(AgencyMapFilters()) }
    var applied by remember { mutableStateOf(AgencyMapFilters()) }
    var showFilters by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<Long?>(null) }
    var showList by remember { mutableStateOf(false) }
    val p = state.payload
    val markers = remember(p) { p?.markers.orEmpty().filter { it.lat.isFinite() && it.lng.isFinite() }.map {
        DatasetMapMarkerDto(lat = it.lat, lng = it.lng, token = it.itemId.toString(),
            propertyId = it.itemId, title = it.title, priceLabel = it.priceLabel, city = it.city,
            neighborhood = it.neighborhood, area = it.area, transactionStatus = it.dealMode, color = it.color)
    } }
    val selectedPoint = p?.markers?.firstOrNull { it.itemId == selected }
    LaunchedEffect(Unit) { viewModel.load(applied) }
    DfModalBottomSheet(onDismissRequest = onClose) {
        DfSheetScaffold(title = "نقشه مشترک آژانس", subtitle = "فایل‌های عمومی تیم · موقعیت تقریبی",
            icon = DfIcons.Layers, onClose = onClose, bodyHeightFraction = .88f, compactContent = true) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DfSecondaryButton(text = if (showFilters) "بستن فیلتر" else "فیلترهای نقشه",
                    modifier = Modifier.weight(1f), onClick = { showFilters = !showFilters })
                DfSecondaryButton(text = if (showList) "بستن فهرست" else "فهرست فایل‌ها",
                    modifier = Modifier.weight(1f), onClick = { showList = !showList })
            }
            if (showFilters) {
                DfSheetSection(title = "محدوده و مشخصات ملک") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(filters.city, { filters = filters.copy(city = it.take(80)) }, label = { Text("شهر") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(filters.district, { filters = filters.copy(district = it.take(80)) }, label = { Text("محله") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(filters.propertyType, { filters = filters.copy(propertyType = it.take(80)) }, label = { Text("نوع ملک") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("" to "همه معاملات","فروش" to "فروش","پیش‌فروش" to "پیش‌فروش","رهن و اجاره" to "رهن و اجاره","اجاره" to "اجاره").forEach { (key,label) ->
                            item(key = key) { DfSoftChip(text = label, selected = filters.dealMode == key, onClick = { filters = filters.copy(dealMode = key) }) }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(filters.minPrice, { filters = filters.copy(minPrice = it.filter(Char::isDigit).take(16)) }, label = { Text("حداقل قیمت") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(filters.maxPrice, { filters = filters.copy(maxPrice = it.filter(Char::isDigit).take(16)) }, label = { Text("حداکثر قیمت") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(filters.minArea, { filters = filters.copy(minArea = it.filter(Char::isDigit).take(6)) }, label = { Text("حداقل متراژ") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(filters.maxArea, { filters = filters.copy(maxArea = it.filter(Char::isDigit).take(6)) }, label = { Text("حداکثر متراژ") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("" to "همه اعضا","mine" to "فایل‌های من","others" to "همکاران").forEach { (key,label) ->
                            item(key = key) { DfSoftChip(text = label, selected = filters.ownership == key, onClick = { filters = filters.copy(ownership = key) }) }
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("" to "همه وضعیت‌ها","available" to "موجود","unavailable" to "ناموجود","unknown" to "نامشخص","transacted" to "معامله‌شده").forEach { (key,label) ->
                            item(key = key) { DfSoftChip(text = label, selected = filters.availability == key, onClick = { filters = filters.copy(availability = key) }) }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DfSecondaryButton(text = "پاک کردن", modifier = Modifier.weight(1f), onClick = { filters = AgencyMapFilters(); applied = filters; selected = null; viewModel.load(applied) })
                        DfPrimaryButton(text = "اعمال فیلتر", modifier = Modifier.weight(1f), enabled = !state.loading,
                            onClick = { applied = filters; selected = null; showFilters = false; viewModel.load(applied) })
                    }
                }
            }
            if (state.loading) LinearProgressIndicator(Modifier.fillMaxWidth())
            state.error?.let {
                Text(it, color = DfThemeColors.error(), style = AppTypography.labelSmall)
                DfSecondaryButton(text = "تلاش مجدد", onClick = { viewModel.load(applied) })
            }
            if (p != null) {
                Text(DateUtils.toPersianDigits(p.geoCount.toString()) + " فایل مکان‌دار · " + DateUtils.toPersianDigits(p.missingCount.toString()) + " بدون موقعیت", style = AppTypography.labelLarge)
                if (p.truncated) Text("برای نمایش دقیق‌تر، شهر یا محله را محدود کنید.", color = DfThemeColors.warning(), style = AppTypography.labelSmall)
                if (markers.isEmpty()) AgencyToolEmpty(DfIcons.Layers, "فایل مکان‌دار پیدا نشد", "فیلترها را تغییر دهید.")
                else {
                    key(applied) {
                        FilingOsmdroidMap(markers = markers, selectedToken = selected?.toString(),
                            onMarkerClick = { selected = it.toLongOrNull() },
                            modifier = Modifier.fillMaxWidth().height(350.dp), fallbackToIran = true)
                    }
                    selectedPoint?.let { point -> AgencyMapPointCard(point, onOpen = { onOpen(point.itemId) }) }
                }
                Text("موقعیت‌ها تقریبی هستند؛ نشانی دقیق در نقشه نمایش داده نمی‌شود.", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                if (showList) {
                    p.markers.take(50).forEach { point -> AgencyMapPointCard(point, onOpen = { onOpen(point.itemId) }) }
                    if (p.markers.size > 50) Text("برای دیدن سایر فایل‌ها فیلترها را محدود کنید.", style = AppTypography.labelSmall)
                }
            }
        }
    }
}

@Composable
private fun AgencyMapPointCard(point: AgencyMapPoint, onOpen: () -> Unit) {
    Surface(shape = AppShapes.CardSmall, color = DfThemeColors.surface(), border = BorderStroke(1.dp, DfThemeColors.outlineSubtle())) {
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(point.title, style = AppTypography.cardTitle, fontWeight = FontWeight.SemiBold)
            Text(listOf(point.city,point.neighborhood,point.dealMode).filter { it.isNotBlank() }.joinToString(" · "), style = AppTypography.labelSmall)
            Text(point.priceLabel, style = AppTypography.labelLarge, color = DfThemeColors.primary())
            point.area?.let { Text(DateUtils.toPersianDigits(it.toString()) + " متر مربع", style = AppTypography.labelSmall) }
            DfPrimaryButton(text = "مشاهده پرونده", modifier = Modifier.fillMaxWidth(), onClick = onOpen)
        }
    }
}
