package ir.divarfiling.mobile.feature.team

import ir.divarfiling.mobile.core.design.components.DfStableOutlinedTextField

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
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
import ir.divarfiling.mobile.feature.filing.map.AgencyClusterMap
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
    val minDeposit: String = "",
    val maxDeposit: String = "",
    val minRent: String = "",
    val maxRent: String = "",
    val minArea: String = "",
    val maxArea: String = "",
    val availability: String = "",
    val ownership: String = "",
) {
    fun params() = mapOf("city" to city.trim(), "district" to district.trim(),
        "property_type" to propertyType.trim(), "deal_mode" to dealMode,
        "min_price" to minPrice, "max_price" to maxPrice, "min_area" to minArea,
        "max_area" to maxArea, "availability" to availability,
        "min_deposit" to minDeposit, "max_deposit" to maxDeposit, "min_rent" to minRent, "max_rent" to maxRent,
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
            Text("مشاهده", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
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
    var selected by remember { mutableStateOf<List<Long>>(emptyList()) }
    var showList by remember { mutableStateOf(false) }
    var mode by remember { mutableStateOf("points") }
    val density = mode == "density"
    val layers = listOf("points" to "نقاط و خوشه‌ها", "density" to "تراکم", "availability" to "موجودی", "ownership" to "مالکیت", "sale_price" to "قیمت فروش", "pps" to "قیمت متر مربع", "deposit" to "رهن", "rent" to "اجاره", "area" to "متراژ", "rooms" to "خواب", "parking" to "پارکینگ", "elevator" to "آسانسور", "storage" to "انباری", "fresh7" to "انتشار اخیر")
    var zoomAction by remember { mutableStateOf(0 to "") }
    val p = state.payload
    val markers = p?.markers.orEmpty()
    val selectedPoints = markers.filter { it.itemId in selected }
    LaunchedEffect(Unit) { viewModel.load(applied) }
    DfModalBottomSheet(onDismissRequest = onClose) {
        DfSheetScaffold(title = "نقشه مشترک آژانس", subtitle = "فایل‌های عمومی تیم · موقعیت تقریبی",
            icon = DfIcons.Layers, onClose = onClose, bodyHeightFraction = .95f, compactContent = true) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DfSecondaryButton(text = if (showFilters) "بستن فیلتر" else "فیلترهای نقشه",
                    modifier = Modifier.weight(1f), onClick = { showFilters = !showFilters })
                DfSecondaryButton(text = if (showList) "بستن فهرست" else "فهرست فایل‌ها",
                    modifier = Modifier.weight(1f), onClick = { showList = !showList })
            }
            if (showFilters) {
                DfSheetSection(title = "محدوده و مشخصات ملک") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DfStableOutlinedTextField(filters.city, { filters = filters.copy(city = it.take(80)) }, label = { Text("شهر") }, singleLine = true, modifier = Modifier.weight(1f))
                        DfStableOutlinedTextField(filters.district, { filters = filters.copy(district = it.take(80)) }, label = { Text("محله") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    DfStableOutlinedTextField(filters.propertyType, { filters = filters.copy(propertyType = it.take(80)) }, label = { Text("نوع ملک") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("" to "همه معاملات","فروش" to "فروش","پیش‌فروش" to "پیش‌فروش","رهن و اجاره" to "رهن و اجاره").forEach { (key,label) ->
                            item(key = key) { DfSoftChip(text = label, selected = filters.dealMode == key, onClick = { filters = filters.copy(dealMode = key) }) }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DfStableOutlinedTextField(filters.minPrice, { filters = filters.copy(minPrice = it.filter(Char::isDigit).take(16)) }, label = { Text("حداقل قیمت") }, singleLine = true, keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number), modifier = Modifier.weight(1f))
                        DfStableOutlinedTextField(filters.maxPrice, { filters = filters.copy(maxPrice = it.filter(Char::isDigit).take(16)) }, label = { Text("حداکثر قیمت") }, singleLine = true, keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number), modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DfStableOutlinedTextField(filters.minDeposit, { filters = filters.copy(minDeposit = it.filter(Char::isDigit).take(16)) }, label = { Text("حداقل رهن") }, singleLine = true, keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number), modifier = Modifier.weight(1f))
                        DfStableOutlinedTextField(filters.maxDeposit, { filters = filters.copy(maxDeposit = it.filter(Char::isDigit).take(16)) }, label = { Text("حداکثر رهن") }, singleLine = true, keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number), modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DfStableOutlinedTextField(filters.minRent, { filters = filters.copy(minRent = it.filter(Char::isDigit).take(16)) }, label = { Text("حداقل اجاره") }, singleLine = true, keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number), modifier = Modifier.weight(1f))
                        DfStableOutlinedTextField(filters.maxRent, { filters = filters.copy(maxRent = it.filter(Char::isDigit).take(16)) }, label = { Text("حداکثر اجاره") }, singleLine = true, keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number), modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DfStableOutlinedTextField(filters.minArea, { filters = filters.copy(minArea = it.filter(Char::isDigit).take(6)) }, label = { Text("حداقل متراژ") }, singleLine = true, keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number), modifier = Modifier.weight(1f))
                        DfStableOutlinedTextField(filters.maxArea, { filters = filters.copy(maxArea = it.filter(Char::isDigit).take(6)) }, label = { Text("حداکثر متراژ") }, singleLine = true, keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number), modifier = Modifier.weight(1f))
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
                        DfSecondaryButton(text = "پاک کردن", modifier = Modifier.weight(1f), onClick = { filters = AgencyMapFilters(); applied = filters; selected = emptyList(); viewModel.load(applied) })
                        DfPrimaryButton(text = "اعمال فیلتر", modifier = Modifier.weight(1f), enabled = !state.loading,
                            onClick = { applied = filters; selected = emptyList(); showFilters = false; viewModel.load(applied) })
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
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        var expanded by remember { mutableStateOf(false) }
                        Box {
                            TextButton(onClick = { expanded = true }) { Text(layers.first { it.first == mode }.second + " ▾") }
                            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                layers.forEach { (key,label) -> DropdownMenuItem(text = { Text(label) }, onClick = { mode = key; selected = emptyList(); expanded = false }) }
                            }
                        }
                        Spacer(Modifier.weight(1f))
                        TextButton(onClick = { zoomAction = zoomAction.first+1 to "fit" }) { Text("همه نقاط") }
                    }
                    Box(Modifier.fillMaxWidth().height(420.dp).clip(RoundedCornerShape(16.dp))) {
                        key(applied) {
                            AgencyClusterMap(points = markers, density = density, selectedIds = selected.toSet(),
                                zoomAction = zoomAction, onSelect = { rows -> selected = rows.map { it.itemId } },
                                modifier = Modifier.fillMaxSize(), mode = mode)
                        }
                        Column(Modifier.align(Alignment.TopEnd).padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("+" to "in", "−" to "out").forEach { (label, action) ->
                                Surface(onClick = { zoomAction = zoomAction.first+1 to action }, shape = AppShapes.CardSmall,
                                    color = DfThemeColors.surface(), shadowElevation = 0.dp) {
                                    Box(Modifier.size(48.dp).semantics { contentDescription = if (action == "in") "بزرگ‌نمایی نقشه" else "کوچک‌نمایی نقشه" }, contentAlignment = Alignment.Center) { Text(label, style = AppTypography.cardTitle) }
                                }
                            }
                        }
                    }
                    val values = markers.mapNotNull { it.metrics[mode]?.takeIf { v -> v.isFinite() } }
                    val legend = when(mode) {
                        "points" -> "آبی: فروش · سبز: اجاره"
                        "density" -> "تراکم نسبی: زرد کم · قرمز زیاد"
                        "ownership" -> "بنفش: فایل من · سبز: همکاران"
                        "availability" -> "سبز: موجود · قرمز: ناموجود · نارنجی: بررسی"
                        "parking","elevator","storage","fresh7" -> "سبز: بله · خاکستری: خیر"
                        else -> if(values.isEmpty()) "داده معتبر موجود نیست" else "آبی: کم · قرمز: زیاد | " + DateUtils.toPersianDigits(values.min().toLong().toString()) + " تا " + DateUtils.toPersianDigits(values.max().toLong().toString())
                    }
                    Text(legend, style = AppTypography.labelSmall)
                    if (selectedPoints.isNotEmpty()) {
                        Surface(shape = AppShapes.CardSmall, color = DfThemeColors.surface(),
                            border = BorderStroke(1.dp, DfThemeColors.outlineSubtle())) {
                            Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(if (selectedPoints.size == 1) "ملک انتخاب‌شده" else DateUtils.toPersianDigits(selectedPoints.size.toString()) + " فایل در این محدوده", style = AppTypography.cardTitle)
                                        Text("برای جزئیات بیشتر پرونده را باز کنید", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                                    }
                                    TextButton(onClick = { selected = emptyList() }) { Text("بستن") }
                                }
                                selectedPoints.take(30).forEach { point -> AgencyMapPointCard(point, onOpen = { onOpen(point.itemId) }) }
                                if(selectedPoints.size>30) Text("برای مشاهده موارد بیشتر محدوده را فیلتر کنید.", style = AppTypography.labelSmall)
                            }
                        }
                    }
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
            DfListingImage(thumbnailUrl = point.thumbnailUrl, modifier = Modifier.fillMaxWidth().height(132.dp),
                shape = RoundedCornerShape(12.dp), contentDescription = "تصویر ملک")
            Text(point.title, style = AppTypography.cardTitle, fontWeight = FontWeight.SemiBold)
            Text(listOf(point.city,point.neighborhood,point.dealMode).filter { it.isNotBlank() }.joinToString(" · "), style = AppTypography.labelSmall)
            Text(point.priceLabel, style = AppTypography.labelLarge, color = DfThemeColors.textPrimary())
            point.area?.let { Text(DateUtils.toPersianDigits(it.toString()) + " متر مربع", style = AppTypography.labelSmall) }
            Text(listOf(point.propertyType, point.rooms.takeIf { it.isNotBlank() }?.let { "$it خواب" }.orEmpty(), point.buildYear?.let { "ساخت $it" }.orEmpty(), point.floor?.let { "طبقه $it" }.orEmpty()).filter { it.isNotBlank() }.joinToString(" · "), style = AppTypography.labelSmall)
            Text((if(point.mine) "فایل من" else "فایل همکار") + " · " + when(point.availability) { "available" -> "موجود"; "unavailable" -> "ناموجود"; "transacted" -> "معامله‌شده"; else -> "نیازمند بررسی" }, style = AppTypography.labelSmall)
            DfPrimaryButton(text = "مشاهده پرونده", modifier = Modifier.fillMaxWidth(), onClick = onOpen)
        }
    }
}
