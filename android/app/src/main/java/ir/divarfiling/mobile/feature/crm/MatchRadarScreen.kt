package ir.divarfiling.mobile.feature.crm

import androidx.compose.foundation.layout.*
import ir.divarfiling.mobile.core.design.components.DfModalBottomSheet
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.divarfiling.mobile.core.network.MobileApi
import ir.divarfiling.mobile.core.network.PropertyMatchDto
import ir.divarfiling.mobile.core.network.ContactSuggestRequest
import ir.divarfiling.mobile.core.network.ReminderCreateRequest
import java.time.OffsetDateTime
import java.time.ZoneId
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ensureActive
import kotlinx.serialization.json.*
import javax.inject.Inject

data class RadarComparisonRow(
    val label: String,
    val wanted: String,
    val actual: String,
    val status: String,
    val explanation: String,
)

internal fun parseRadarComparisonRows(element: JsonElement?): List<RadarComparisonRow> =
    (element as? JsonArray).orEmpty().mapNotNull { item ->
        val row = item as? JsonObject ?: return@mapNotNull null
        fun str(key: String) = (row[key] as? JsonPrimitive)?.contentOrNull.orEmpty()
        if (str("label").isBlank()) return@mapNotNull null
        RadarComparisonRow(
            label = str("label"), wanted = str("wanted"), actual = str("actual"),
            status = str("status").takeIf { it == "match" || it == "review" } ?: "unknown",
            explanation = str("explanation"),
        )
    }

data class RadarMatch(
    val id: Long,
    val contactId: Long,
    val contactName: String,
    val title: String,
    val source: String,
    val score: Int,
    val propertyId: Long? = null,
    val listingToken: String? = null,
    val reasons: List<String> = emptyList(),
    val comparisonRows: List<RadarComparisonRow> = emptyList(),
    val comparisonHistorical: Boolean = false,
    val status: String = "",
)

data class RadarShareDraft(val text: String, val phone: String?, val channels: List<String>, val links: Map<String, String>)

data class RadarState(
    val loading: Boolean = false,
    val goldenOnly: Boolean = false,
    val status: String = "active",
    val source: String = "all",
    val order: String = "newest",
    val query: String = "",
    val minScore: Int = 0,
    val propertyId: Long? = null,
    val loadingMore: Boolean = false,
    val paginationError: String? = null,
    val error: String? = null,
    val items: List<RadarMatch> = emptyList(),
    val total: Int = 0,
    val page: Int = 1,
    val hasNext: Boolean = false,
    val submittingId: Long? = null,
    val notice: String? = null,
    val shareDraft: RadarShareDraft? = null,
)

@HiltViewModel
class MatchRadarViewModel @Inject constructor(private val api: MobileApi) : ViewModel() {
    private val mutable = MutableStateFlow(RadarState())
    val state = mutable.asStateFlow()
    private var fetchJob: Job? = null

    init { refresh() }

    fun setFilters(status: String = mutable.value.status, source: String = mutable.value.source,
                   order: String = mutable.value.order, minScore: Int = mutable.value.minScore,
                   query: String = mutable.value.query) {
        val current = mutable.value
        if (current.status == status && current.source == source && current.order == order &&
            current.minScore == minScore && current.query == query) return
        fetchJob?.cancel()
        mutable.value = current.copy(status = status, source = source, order = order,
            minScore = minScore, goldenOnly = minScore >= 90, query = query,
            loading = false, loadingMore = false, page = 1, hasNext = false, items = emptyList())
        refresh()
    }

    fun setPropertyScope(propertyId: Long?) {
        if (mutable.value.propertyId == propertyId) return
        fetchJob?.cancel()
        mutable.value = mutable.value.copy(propertyId = propertyId, source = if (propertyId != null) "crm" else "all",
            items = emptyList(), page = 1, hasNext = false, loading = false, loadingMore = false)
        refresh()
    }

    fun setGoldenOnly(enabled: Boolean) = setFilters(minScore = if (enabled) 90 else 0)

    fun loadMore() {
        val current = mutable.value
        if (current.loading || current.loadingMore || !current.hasNext || current.error != null) return
        fetch(current.page + 1, append = true)
    }

    fun scheduleFollowUp(match: RadarMatch, due: OffsetDateTime) {
        if (mutable.value.submittingId != null || mutable.value.loading ||
            match.status == "suggested" || match.status == "dismissed" ||
            mutable.value.items.none { it == match }) return
        mutable.value = mutable.value.copy(submittingId = match.id, notice = null)
        viewModelScope.launch {
            try {
                require(due.isAfter(OffsetDateTime.now())) { "زمان یادآور باید در آینده باشد." }
                val dueAt = due.toString()
                val response = api.createStandaloneReminder(
                    ReminderCreateRequest(
                        title = "پیگیری تطبیق: ${match.title.take(90)}",
                        dueAt = dueAt,
                        contactId = match.contactId,
                        radarAlertId = match.id,
                        token = if (match.source == "divar") match.listingToken.orEmpty() else "",
                        note = "رادار هوشمند فایل و مشتری",
                    ),
                )
                if (!response.ok) error(response.error ?: "ثبت یادآور ناموفق بود")
                mutable.value = mutable.value.copy(submittingId = null, notice = "یادآور در زمان انتخاب‌شده ثبت شد.")
                refresh()
            } catch (exc: CancellationException) {
                mutable.value = mutable.value.copy(submittingId = null)
                throw exc
            } catch (exc: Exception) {
                mutable.value = mutable.value.copy(submittingId = null, notice = "ثبت یادآور ناموفق بود؛ دوباره تلاش کنید.")
            }
        }
    }

    suspend fun rewriteShareMessage(message: String): String {
        val result = api.aiShareCopy(ir.divarfiling.mobile.core.network.AiShareCopyRequest(
            mode = ir.divarfiling.mobile.core.network.AiShareCopyMode.RADAR_SHARE, currentText = message))
        if (!result.ok) error(result.error ?: "بازنویسی متن انجام نشد.")
        val rewritten = ((result.data as? JsonObject)?.get("text") as? JsonPrimitive)?.contentOrNull
            ?.takeIf { it.isNotBlank() } ?: error("متن پیشنهادی دریافت نشد.")
        val urlPattern = Regex("https?://[^\\s]+")
        val originalLinks = urlPattern.findAll(message).map { it.value }.toSet()
        val rewrittenLinks = urlPattern.findAll(rewritten).map { it.value }.toSet()
        if (originalLinks != rewrittenLinks) error("لینک‌های پیام تغییر کرده‌اند؛ متن اصلی حفظ شد.")
        return rewritten
    }

    fun closeShareDraft() { mutable.value = mutable.value.copy(shareDraft = null) }

    fun act(match: RadarMatch, dismiss: Boolean, share: Boolean = false) {
        if (mutable.value.submittingId != null || mutable.value.loading ||
            match.status == "suggested" || match.status == "dismissed" ||
            mutable.value.items.none { it == match }) return
        if (match.source !in setOf("crm", "divar") || match.source == "crm" && (match.propertyId ?: 0L) <= 0L ||
            match.source == "divar" && match.listingToken.isNullOrBlank()) {
            mutable.value = mutable.value.copy(notice = "اطلاعات ملک برای این عملیات کامل نیست.")
            return
        }
        mutable.value = mutable.value.copy(submittingId = match.id, notice = null)
        viewModelScope.launch {
            try {
                val payload = PropertyMatchDto(
                    source = match.source,
                    score = match.score,
                    title = match.title,
                    propertyId = match.propertyId,
                    token = match.listingToken,
                    requireActive = dismiss,
                )
                val result = if (dismiss) {
                    api.dismissContactMatch(match.contactId, payload)
                } else {
                    api.suggestContactMatches(match.contactId, ContactSuggestRequest(matches = listOf(payload), requireAll = true, requirePublicLinks = share))
                }
                if (!result.ok) error(result.error ?: "عملیات ناموفق بود")
                if (!dismiss && (result.data as? JsonObject)?.get("suggested_count")?.jsonPrimitive?.intOrNull != 1) {
                    mutable.value = mutable.value.copy(submittingId = null, notice = "ثبت پیشنهاد تأیید نشد؛ وضعیت رادار را بررسی کنید.")
                    refresh()
                    return@launch
                }
                val draft = if (share && !dismiss) {
                    buildShareDraft(result.data, match.contactId)
                } else null
                mutable.value = mutable.value.copy(
                    submittingId = null,
                    shareDraft = draft,
                    notice = if (share && draft == null) "پیشنهاد ثبت شد؛ متن ارسال در دسترس نیست." else if (dismiss) "پیشنهاد رد شد." else "پیشنهاد برای مشتری ثبت شد.",
                )
                refresh()
            } catch (exc: CancellationException) {
                mutable.value = mutable.value.copy(submittingId = null)
                throw exc
            } catch (exc: Exception) {
                mutable.value = mutable.value.copy(submittingId = null, notice = "انجام عملیات ناموفق بود؛ دوباره تلاش کنید.")
            }
        }
    }

    private fun buildShareDraft(response: JsonElement?, contactId: Long): RadarShareDraft? {
                    val data = response as? JsonObject
                    val customer = (data?.get("suggestions") as? JsonArray)?.mapNotNull { it as? JsonObject }
                        ?.firstOrNull { (it["customer_id"] as? JsonPrimitive)?.longOrNull == contactId }
                    val message = (customer?.get("whatsapp_text") as? JsonPrimitive)?.contentOrNull
                        ?: (data?.get("whatsapp_text") as? JsonPrimitive)?.contentOrNull
                    return message?.takeIf { it.isNotBlank() }?.let {
                        RadarShareDraft(it, (customer?.get("phone") as? JsonPrimitive)?.contentOrNull,
                            (customer?.get("active_channels") as? JsonArray).orEmpty().mapNotNull { (it as? JsonPrimitive)?.contentOrNull },
                            (customer?.get("social_links") as? JsonObject).orEmpty().mapNotNull { (key, value) ->
                                (value as? JsonPrimitive)?.contentOrNull?.let { key to it }
                            }.toMap())
                    }
    }

    fun suggestBatch(matches: List<RadarMatch>, share: Boolean = false) {
        if (mutable.value.submittingId != null || mutable.value.loading || matches.isEmpty() || matches.size > 10 ||
            matches.map { it.contactId }.distinct().size != 1 ||
            matches.map { it.id }.distinct().size != matches.size ||
            matches.any { candidate -> mutable.value.items.none { it == candidate } } ||
            matches.any { it.status == "suggested" || it.status == "dismissed" ||
                it.source !in setOf("crm", "divar") || (it.source == "crm" && (it.propertyId ?: 0L) <= 0L) ||
                (it.source == "divar" && it.listingToken.isNullOrBlank()) }) {
            mutable.value = mutable.value.copy(notice = "فقط ۱ تا ۱۰ پیشنهاد معتبر برای یک مشتری انتخاب کنید.")
            return
        }
        mutable.value = mutable.value.copy(submittingId = matches.first().id, notice = null)
        viewModelScope.launch {
            try {
                val payload = matches.map {
                    PropertyMatchDto(source = it.source, score = it.score, title = it.title,
                        propertyId = it.propertyId, token = it.listingToken)
                }
                val result = api.suggestContactMatches(matches.first().contactId,
                    ContactSuggestRequest(matches = payload, requireAll = true, requirePublicLinks = share))
                if (!result.ok) error(result.error ?: "ثبت پیشنهادها ناموفق بود")
                val count = (result.data as? JsonObject)?.get("suggested_count")?.jsonPrimitive?.intOrNull
                    ?: 0
                val draft = if (share && count == matches.size) buildShareDraft(result.data, matches.first().contactId) else null
                mutable.value = mutable.value.copy(
                    submittingId = null,
                    shareDraft = draft,
                    notice = if (share && count == matches.size && draft == null) "پیشنهادها ثبت شدند؛ متن ارسال در دسترس نیست."
                    else if (count == matches.size) "پیشنهادهای انتخابی ثبت شدند."
                    else "$count از ${matches.size} پیشنهاد ثبت شد؛ وضعیت بقیه را بررسی کنید.",
                )
                refresh()
            } catch (exc: CancellationException) {
                mutable.value = mutable.value.copy(submittingId = null)
                throw exc
            } catch (exc: Exception) {
                mutable.value = mutable.value.copy(submittingId = null, notice = "ثبت گروهی ناموفق بود؛ دوباره تلاش کنید.")
            }
        }
    }

    fun refresh(page: Int = 1) {
        fetchJob?.cancel()
        mutable.value = mutable.value.copy(loading = false, loadingMore = false)
        fetch(page, append = false)
    }

    private fun fetch(page: Int, append: Boolean) {
        val before = mutable.value
        if (before.loading || before.loadingMore) return
        fetchJob = viewModelScope.launch {
            mutable.value = before.copy(loading = !append, loadingMore = append, error = null, paginationError = null)
            try {
                val envelope = api.getMatchRadar(page = page, minScore = before.minScore,
                    status = before.status, source = before.source, order = before.order, query = before.query,
                    propertyId = before.propertyId)
                coroutineContext.ensureActive()
                if (!envelope.ok) error(envelope.error ?: "دریافت پیشنهادها ناموفق بود")
                val data = envelope.data?.jsonObject ?: error("پاسخ سرور نامعتبر است")
                val matches = data["items"]?.jsonArray?.map { element ->
                    val item = element.jsonObject
                    fun str(key: String) = item[key]?.jsonPrimitive?.contentOrNull.orEmpty()
                    fun num(key: String) = item[key]?.jsonPrimitive?.intOrNull ?: 0
                    RadarMatch(
                        id = item["id"]?.jsonPrimitive?.longOrNull ?: 0,
                        contactId = item["contact_id"]?.jsonPrimitive?.longOrNull ?: 0,
                        contactName = str("contact_name"),
                        title = str("title"),
                        source = str("source"),
                        score = num("score"),
                        propertyId = item["property_id"]?.jsonPrimitive?.longOrNull,
                        listingToken = str("listing_token").ifBlank { null },
                        reasons = item["reasons"]?.jsonArray?.mapNotNull { it.jsonPrimitive.contentOrNull }.orEmpty(),
                        status = str("status"),
                        comparisonRows = parseRadarComparisonRows(item["comparison_rows"]),
                        comparisonHistorical = (item["comparison_historical"] as? JsonPrimitive)?.booleanOrNull
                            ?: (str("status") == "suggested" || str("status") == "dismissed"),
                    )
                }.orEmpty()
                val previous = if (append) before.items else emptyList()
                val unique = (previous + matches).distinctBy { it.id }
                mutable.value = mutable.value.copy(
                    loading = false, loadingMore = false, items = unique,
                    total = data["total"]?.jsonPrimitive?.intOrNull ?: unique.size,
                    page = data["page"]?.jsonPrimitive?.intOrNull ?: page,
                    hasNext = (data["has_next"]?.jsonPrimitive?.booleanOrNull ?: false) &&
                        (data["page"]?.jsonPrimitive?.intOrNull ?: page) >= page,
                    error = null,
                )
            } catch (exc: CancellationException) {
                throw exc
            } catch (exc: Exception) {
                mutable.value = mutable.value.copy(loading = false, loadingMore = false,
                    error = if (append) null else "ارتباط با رادار برقرار نشد. دوباره تلاش کنید.",
                    paginationError = if (append) "دریافت فرصت‌های بیشتر ناموفق بود." else null)
            }
        }
    }

}

@Composable
fun MatchRadarScreen(
    onBack: () -> Unit,
    onContact: (Long) -> Unit,
    initialPropertyId: Long? = null,
    viewModel: MatchRadarViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val colors = MaterialTheme.colorScheme
    val spacing = ir.divarfiling.mobile.core.design.AppSpacing
    val shapes = ir.divarfiling.mobile.core.design.AppShapes
    val icons = ir.divarfiling.mobile.core.design.DfIcons
    val snack = remember { SnackbarHostState() }
    val context = androidx.compose.ui.platform.LocalContext.current
    state.shareDraft?.let { draft ->
        RadarShareDialog(draft, onClose = viewModel::closeShareDraft, onRewrite = viewModel::rewriteShareMessage, onShare = { channel, message ->
            ContactSocialShare.open(context, channel, message, draft.phone, draft.links)
        })
    }
    var followUpMatch by remember { mutableStateOf<RadarMatch?>(null) }
    followUpMatch?.let { match -> RadarFollowUpSheet(match, onClose = { followUpMatch = null }, onConfirm = { due -> followUpMatch = null; viewModel.scheduleFollowUp(match, due) }) }
    val listState = rememberLazyListState()
    var searchDraft by remember { mutableStateOf(state.query) }
    var advanced by remember { mutableStateOf(false) }
    var propertyDraft by remember { mutableStateOf(initialPropertyId?.toString() ?: state.propertyId?.toString().orEmpty()) }
    LaunchedEffect(initialPropertyId) { if (initialPropertyId != null) viewModel.setPropertyScope(initialPropertyId) }
    var selectedIds by remember { mutableStateOf(setOf<Long>()) }
    val selectedMatches = state.items.filter { it.id in selectedIds }
    LaunchedEffect(state.query, state.source, state.status, state.minScore, state.propertyId, state.order) { selectedIds = emptySet() }
    LaunchedEffect(state.items) {
        selectedIds = selectedIds.intersect(state.items.filter { it.status != "suggested" && it.status != "dismissed" }.map { it.id }.toSet())
    }
    LaunchedEffect(state.items.size, state.hasNext, state.loadingMore, state.paginationError) {
        snapshotFlow { listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0 }
            .distinctUntilChanged().collect { last ->
                if (state.hasNext && !state.loadingMore && state.paginationError == null && state.items.isNotEmpty() && last >= listState.layoutInfo.totalItemsCount - 4) viewModel.loadMore()
            }
    }
    LaunchedEffect(state.notice) {
        state.notice?.let { snack.showSnackbar(it) }
    }
    Scaffold(
        containerColor = colors.background,
        snackbarHost = { SnackbarHost(snack) },
        topBar = {
            Surface(color = colors.surface, tonalElevation = 0.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                        .padding(horizontal = spacing.sm, vertical = spacing.xs),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                ) {
                    IconButton(onClick = onBack) {
                        Icon(icons.ArrowRight, contentDescription = "بازگشت")
                    }
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                            Text("رادار هوشمند", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Surface(shape = shapes.Chip, color = colors.surfaceVariant) {
                                Text("جدید", modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                    style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                            }
                        }
                        Text("تطبیق فایل و مشتری", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                    }
                    ir.divarfiling.mobile.feature.crm.components.CrmContextHelp("رادار هوشمند", listOf(
                        "رادار چه کاری انجام می‌دهد؟" to "ملک‌ها را با نیازهای ثبت‌شده مشتریان مقایسه می‌کند و فرصت‌های مناسب را نمایش می‌دهد.",
                        "درصد تطبیق" to "برای بررسی دلیل پیشنهاد، جزئیات مقایسه را باز کنید. درصد بالا به معنی قطعی بودن معامله نیست.",
                        "ثبت و ارسال پیشنهاد" to "پیشنهاد را ثبت کنید یا متن پیام را پیش از ارسال به مشتری بررسی و ویرایش کنید.",
                        "پیگیری و فیلترها" to "با فیلترها نتایج را محدود کنید و برای فرصت‌های مناسب یادآوری پیگیری ثبت کنید."
                    ))
                    IconButton(enabled = !state.loading, onClick = { viewModel.refresh() }) {
                        Icon(icons.RefreshCw, contentDescription = "تازه‌سازی")
                    }
                }
            }
        },
    ) { insets ->
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().padding(insets),
            contentPadding = PaddingValues(start = spacing.screenHorizontal, end = spacing.screenHorizontal, top = spacing.sm, bottom = spacing.fabClearance),
            verticalArrangement = Arrangement.spacedBy(spacing.xs),
        ) {
            item(key = "summary") {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = spacing.xs),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("فرصت‌های قابل پیگیری", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text("فایل‌های متناسب با مشتریان شما", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                    }
                    Surface(shape = shapes.Chip, color = colors.primaryContainer) {
                        Text("${state.total} مورد", modifier = Modifier.padding(horizontal = spacing.sm, vertical = spacing.xs),
                            style = MaterialTheme.typography.labelMedium, color = colors.onPrimaryContainer)
                    }
                }
            }
            item(key = "filters") {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                    ) {
                        OutlinedTextField(
                            value = searchDraft,
                            onValueChange = { searchDraft = it },
                            modifier = Modifier.weight(1f).heightIn(min = 52.dp),
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodySmall,
                            placeholder = { Text("جستجوی مشتری یا ملک", style = MaterialTheme.typography.bodySmall) },
                            leadingIcon = { Icon(icons.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                            trailingIcon = {
                                if (searchDraft.isNotEmpty()) {
                                    IconButton(onClick = {
                                        searchDraft = ""
                                        viewModel.setFilters(query = "")
                                    }) {
                                        Icon(icons.X, contentDescription = "پاک کردن جستجو", modifier = Modifier.size(18.dp))
                                    }
                                }
                            },
                            shape = shapes.CardSmall,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { viewModel.setFilters(query = searchDraft.trim()) }),
                        )
                        Surface(
                            onClick = { advanced = !advanced },
                            modifier = Modifier.size(52.dp),
                            shape = shapes.CardSmall,
                            color = if (advanced) colors.primaryContainer else colors.surface,
                            border = BorderStroke(1.dp, if (advanced) colors.primary.copy(alpha = .45f) else colors.outlineVariant),
                        ) {
                            Box(contentAlignment = androidx.compose.ui.Alignment.Center) {
                                Icon(
                                    icons.SlidersHorizontal,
                                    contentDescription = if (advanced) "بستن فیلترها" else "نمایش فیلترها",
                                    modifier = Modifier.size(20.dp),
                                    tint = if (advanced) colors.onPrimaryContainer else colors.onSurfaceVariant,
                                )
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                        FilterChip(selected = state.status == "active",
                            onClick = { viewModel.setFilters(status = "active") },
                            label = { Text("فعال") }, shape = shapes.Chip)
                        FilterChip(selected = state.minScore >= 90,
                            onClick = { viewModel.setGoldenOnly(state.minScore < 90) },
                            label = { Text("طلایی ۹۰+") }, shape = shapes.Chip)

                    }
                    if (advanced) {
                        Surface(shape = shapes.Card, color = colors.surfaceVariant.copy(alpha = .45f),
                            border = BorderStroke(1.dp, colors.outlineVariant)) {
                        Column(Modifier.fillMaxWidth().padding(spacing.sm), verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                            Icon(icons.SlidersHorizontal, contentDescription = null, modifier = Modifier.size(18.dp), tint = colors.primary)
                            Spacer(Modifier.width(spacing.xs))
                            Text("فیلترهای پیشرفته", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        }
                        HorizontalDivider(color = colors.outlineVariant)
                        OutlinedTextField(
                            value = propertyDraft,
                            onValueChange = { propertyDraft = it.filter(Char::isDigit).take(12) },
                            label = { Text("رادار معکوس · شناسه ملک") },
                            placeholder = { Text("شناسه عددی ملک در املاک من") },
                            supportingText = { Text("مشتریان مناسب برای یک ملک مشخص؛ خالی = همه املاک") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            trailingIcon = {
                                TextButton(onClick = {
                                    val id = propertyDraft.toLongOrNull()
                                    if (propertyDraft.isBlank() || id != null && id > 0) {
                                        viewModel.setPropertyScope(id)
                                    }
                                }, enabled = propertyDraft.isBlank() || (propertyDraft.toLongOrNull() ?: 0) > 0) {
                                    Text("اعمال")
                                }
                            },
                        )

                        Text("وضعیت", style = MaterialTheme.typography.labelMedium)
                        Row(Modifier.fillMaxWidth().horizontalScroll(androidx.compose.foundation.rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                            listOf("active" to "فعال", "pending" to "جدید", "notified" to "اطلاع‌داده‌شده",
                                "suggested" to "ثبت‌شده", "dismissed" to "ردشده", "all" to "همه").forEach { (value, label) ->
                                FilterChip(selected = state.status == value, onClick = { viewModel.setFilters(status = value) },
                                    label = { Text(label) }, shape = shapes.Chip)
                            }
                        }
                        Text("منبع", style = MaterialTheme.typography.labelMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                            listOf("all" to "همه", "crm" to "املاک من", "divar" to "دیوار").forEach { (value, label) ->
                                FilterChip(selected = state.source == value, onClick = { viewModel.setFilters(source = value) },
                                    label = { Text(label) }, shape = shapes.Chip)
                            }
                        }
                        Text("مرتب‌سازی", style = MaterialTheme.typography.labelMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                            listOf("newest" to "جدیدترین", "score" to "بالاترین امتیاز").forEach { (value, label) ->
                                FilterChip(selected = state.order == value, onClick = { viewModel.setFilters(order = value) },
                                    label = { Text(label) }, shape = shapes.Chip)
                            }
                        }
                        TextButton(onClick = {
                            searchDraft = ""
                            viewModel.setPropertyScope(null)
                            propertyDraft = ""
                            viewModel.setFilters(status = "active", source = "all", order = "newest", minScore = 0, query = "")
                        }) { Text("پاک کردن فیلترها") }
                        }
                    }
                }
            }
            }
            if (selectedMatches.isNotEmpty()) {
                item(key = "batch_actions") {
                    ir.divarfiling.mobile.core.design.components.DfSelectionBar(
                        applyNavigationInsets = false,
                        label = "${ir.divarfiling.mobile.core.design.DateUtils.toPersianDigits(selectedMatches.size.toString())} فایل",
                        onCancel = { selectedIds = emptySet() },
                        enabled = state.submittingId == null,
                    ) {
                        IconButton(onClick = { viewModel.suggestBatch(selectedMatches) },
                            enabled = state.submittingId == null) {
                            Icon(ir.divarfiling.mobile.core.design.DfIcons.Check, "ثبت پیشنهاد")
                        }
                        IconButton(onClick = { viewModel.suggestBatch(selectedMatches, share = true) },
                            enabled = state.submittingId == null) {
                            Icon(ir.divarfiling.mobile.core.design.DfIcons.Share2, "ثبت و ارسال پیشنهاد")
                        }
                    }
                }
            }
            if (state.loading) {
                item(key = "loading") {
                    Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                        LinearProgressIndicator(Modifier.fillMaxWidth())
                        repeat(3) {
                            Surface(shape = shapes.Card, color = colors.surface, border = BorderStroke(1.dp, colors.outlineVariant)) {
                                Column(Modifier.fillMaxWidth().padding(spacing.md), verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                                    LinearProgressIndicator(Modifier.fillMaxWidth(.55f), color = colors.outlineVariant, trackColor = colors.surfaceVariant)
                                    LinearProgressIndicator(Modifier.fillMaxWidth(.8f), color = colors.outlineVariant, trackColor = colors.surfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
            state.error?.let { message ->
                item(key = "error") {
                    Surface(shape = shapes.Card, color = colors.errorContainer) {
                        Column(Modifier.fillMaxWidth().padding(spacing.md), verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
                            Text(message, color = colors.onErrorContainer, style = MaterialTheme.typography.bodyMedium)
                            TextButton(onClick = { viewModel.refresh() }) { Text("تلاش دوباره") }
                        }
                    }
                }
            }
            if (!state.loading && state.error == null && state.items.isEmpty() && !state.hasNext) {
                item(key = "empty") {
                    Column(
                        Modifier.fillMaxWidth().padding(vertical = spacing.xxxl),
                        horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(spacing.sm),
                    ) {
                        Icon(icons.LocateFixed, contentDescription = null, modifier = Modifier.size(32.dp), tint = colors.primary)
                        Text(if (state.goldenOnly) "فعلاً فرصت طلایی جدیدی نیست" else "فعلاً فرصتی برای پیگیری نیست",
                            style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text("تطبیق‌های جدید اینجا نمایش داده می‌شوند.", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                    }
                }
            }
            if (!state.loading && state.error == null) {
                items(state.items, key = { it.id }) { match ->
                    RadarOpportunityCard(
                        match = match,
                        selected = match.id in selectedIds,
                        selectionEnabled = selectedIds.isNotEmpty(),
                        onToggleSelect = {
                            val current = selectedMatches
                            selectedIds = if (match.id in selectedIds) selectedIds - match.id
                            else if (current.size < 10 && (current.isEmpty() || current.first().contactId == match.contactId) &&
                                match.status != "suggested" && match.status != "dismissed") selectedIds + match.id
                            else selectedIds
                        },
                        busy = state.submittingId != null,
                        onContact = { onContact(match.contactId) },
                        onSuggest = { viewModel.act(match, dismiss = false) },
                        onSuggestAndShare = { viewModel.act(match, dismiss = false, share = true) },
                        onDismiss = { viewModel.act(match, dismiss = true) },
                        onFollowUp = { followUpMatch = match },
                    )
                }
            }
            if (!state.loading && state.hasNext) {
                item(key = "load_more") {
                    Box(Modifier.fillMaxWidth().padding(spacing.sm),
                        contentAlignment = androidx.compose.ui.Alignment.Center) {
                        if (state.loadingMore) CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
                        else Column(horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
                            state.paginationError?.let { Text(it, color = colors.error, style = MaterialTheme.typography.bodySmall) }
                            TextButton(onClick = { viewModel.loadMore() }) {
                                Text(if (state.paginationError != null) "تلاش دوباره" else "نمایش فرصت‌های بیشتر")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RadarOpportunityCard(
    match: RadarMatch,
    selected: Boolean,
    selectionEnabled: Boolean,
    onToggleSelect: () -> Unit,
    busy: Boolean,
    onContact: () -> Unit,
    onSuggest: () -> Unit,
    onSuggestAndShare: () -> Unit,
    onDismiss: () -> Unit,
    onFollowUp: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val spacing = ir.divarfiling.mobile.core.design.AppSpacing
    val shapes = ir.divarfiling.mobile.core.design.AppShapes
    val icons = ir.divarfiling.mobile.core.design.DfIcons
    var more by remember(match.id) { mutableStateOf(false) }
    var showComparison by remember(match.id) { mutableStateOf(false) }
    if (showComparison) RadarComparisonDialog(match, onDismiss = { showComparison = false })
    val golden = match.score >= 90
    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = shapes.Card,
        border = BorderStroke(1.dp, colors.outlineVariant),
        colors = CardDefaults.outlinedCardColors(containerColor = colors.surface),
    ) {
        Column(Modifier.padding(spacing.sm), verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                Text(match.title, Modifier.weight(1f), style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Surface(shape = shapes.Chip, color = colors.surfaceVariant) {
                    Text("${match.score}/۱۰۰", Modifier.padding(horizontal = spacing.xs, vertical = 5.dp),
                        style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold,
                        color = colors.onSurfaceVariant)
                }
            }
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                Icon(icons.User, null, Modifier.size(14.dp), tint = colors.onSurfaceVariant)
                Text(match.contactName, Modifier.weight(1f), style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Surface(shape = shapes.Chip, color = colors.surfaceVariant) {
                    Row(Modifier.padding(horizontal = spacing.xs, vertical = 4.dp),
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(if (match.source == "crm") icons.Building else icons.LocateFixed,
                            null, Modifier.size(13.dp), tint = colors.onSurfaceVariant)
                        Text(if (match.source == "crm") "املاک من" else "دیوار",
                            style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                    }
                }
            }
            if (golden || match.reasons.isNotEmpty()) {
                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                    if (golden) {
                        Icon(icons.Zap, null, Modifier.size(14.dp), tint = colors.onSurfaceVariant)
                        Text("فرصت طلایی", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold)
                    }
                    match.reasons.firstOrNull()?.let {
                        Text(it, Modifier.weight(1f), style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
            HorizontalDivider(color = colors.outlineVariant.copy(alpha = .55f))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Checkbox(
                    checked = selected, onCheckedChange = { onToggleSelect() },
                    enabled = !busy && match.status != "suggested" && match.status != "dismissed",
                    modifier = Modifier.size(38.dp),
                )
                val actionsEnabled = !busy && match.status != "dismissed" && match.status != "suggested"
                @Composable
                fun radarAction(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, enabled: Boolean = true, action: () -> Unit) {
                    IconButton(onClick = action, enabled = enabled, modifier = Modifier.size(38.dp)) {
                        Icon(icon, contentDescription = label, modifier = Modifier.size(20.dp),
                            tint = if (enabled) colors.onSurfaceVariant else colors.onSurfaceVariant.copy(alpha = .4f))
                    }
                }
                radarAction(icons.Sparkles, "چرا این فایل مناسب است؟") { showComparison = true }
                radarAction(icons.User, "پرونده مشتری") { onContact() }
                radarAction(icons.Calendar, "ثبت پیگیری", actionsEnabled) { onFollowUp() }
                radarAction(icons.Check, "ثبت پیشنهاد بدون ارسال", actionsEnabled) { onSuggest() }
                radarAction(icons.X, "رد تطبیق", actionsEnabled) { onDismiss() }
                Surface(
                    onClick = onSuggestAndShare,
                    enabled = actionsEnabled,
                    shape = shapes.Button,
                    color = if (actionsEnabled) colors.primary else colors.surfaceVariant,
                    modifier = Modifier.size(38.dp),
                ) {
                    Box(contentAlignment = androidx.compose.ui.Alignment.Center) {
                        Icon(icons.Share2, contentDescription = "ثبت و ارسال پیشنهاد به مشتری",
                            modifier = Modifier.size(20.dp),
                            tint = if (actionsEnabled) colors.onPrimary else colors.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RadarComparisonDialog(match: RadarMatch, onDismiss: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val matched = match.comparisonRows.count { it.status == "match" }
    val review = match.comparisonRows.count { it.status == "review" }
    DfModalBottomSheet(onDismissRequest = onDismiss) {
        DfSheetScaffold(title = "بررسی تناسب ملک", onClose = onDismiss, compactContent = true) {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.primaryContainer.copy(alpha = .45f),
                    border = BorderStroke(1.dp, colors.primary.copy(alpha = .14f)),
                ) {
                    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(ir.divarfiling.mobile.core.design.DfIcons.Sparkles, contentDescription = null,
                                tint = colors.primary, modifier = Modifier.size(20.dp))
                            Text("تحلیل تناسب با نیاز مشتری", style = MaterialTheme.typography.labelLarge,
                                color = colors.onSurfaceVariant)
                        }
                        Text(match.title, style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("${match.score}٪", style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold, color = colors.primary)
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("امتیاز تطبیق", style = MaterialTheme.typography.labelSmall,
                                    color = colors.onSurfaceVariant)
                                LinearProgressIndicator(
                                    progress = { (match.score.coerceIn(0, 100)) / 100f },
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                    }
                }
                Text(
                    if (match.comparisonHistorical) "این ارزیابی در زمان ثبت پیشنهاد ذخیره شده است."
                    else "ارزیابی بر اساس معیارهای فعلی مشتری و مشخصات ثبت‌شده ملک است.",
                    style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant,
                )
                if (match.comparisonRows.isNotEmpty()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (matched > 0) AssistChip(onClick = {}, enabled = false,
                            label = { Text("$matched معیار منطبق") },
                            leadingIcon = { Icon(ir.divarfiling.mobile.core.design.DfIcons.Check, null, Modifier.size(16.dp)) })
                        if (review > 0) AssistChip(onClick = {}, enabled = false,
                            label = { Text("$review نیازمند بررسی") })
                    }
                    match.comparisonRows.forEach { row ->
                        val (indicator, tint) = when (row.status) {
                            "match" -> "✓" to colors.primary
                            "review" -> "!" to colors.error
                            else -> "؟" to colors.onSurfaceVariant
                        }
                        Surface(shape = RoundedCornerShape(12.dp), color = colors.surface,
                            border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = .7f))) {
                            Row(Modifier.fillMaxWidth().padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Surface(shape = RoundedCornerShape(8.dp), color = tint.copy(alpha = .1f)) {
                                    Box(Modifier.size(30.dp), contentAlignment = androidx.compose.ui.Alignment.Center) {
                                        Text(indicator, color = tint, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(row.label, style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold)
                                    Text(row.actual.ifBlank { "نامشخص" }, style = MaterialTheme.typography.bodyMedium)
                                    if (row.wanted.isNotBlank()) Text("نیاز مشتری: ${row.wanted}",
                                        style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                                    if (row.explanation.isNotBlank()) Text(row.explanation,
                                        style = MaterialTheme.typography.bodySmall, color = tint)
                                }
                            }
                        }
                    }
                } else if (match.reasons.isNotEmpty()) {
                    Text("دلایل پیشنهاد", style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold)
                    match.reasons.forEach { reason ->
                        Surface(shape = RoundedCornerShape(12.dp), color = colors.surface,
                            border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = .7f))) {
                            Row(Modifier.fillMaxWidth().padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(ir.divarfiling.mobile.core.design.DfIcons.Check, null,
                                    tint = colors.primary, modifier = Modifier.size(18.dp))
                                Text(reason, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                } else {
                    Text("جزئیات بیشتری برای این تطبیق ثبت نشده است.",
                        style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RadarShareDialog(draft: RadarShareDraft, onClose: () -> Unit, onRewrite: suspend (String) -> String, onShare: (String, String) -> Unit) {
    var message by remember(draft) { mutableStateOf(draft.text) }
    var previous by remember(draft) { mutableStateOf<String?>(null) }
    var rewriting by remember(draft) { mutableStateOf(false) }
    var rewriteError by remember(draft) { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val channels = ContactSocialShare.resolveMessagingChannels(draft.phone, draft.channels, draft.links)
    DfModalBottomSheet(onDismissRequest = onClose) {
        DfSheetScaffold(title = "ارسال پیشنهاد به مشتری", onClose = onClose, compactContent = true,
            footer = { Button(onClick = { onShare("copy", message) }, enabled = !rewriting && message.isNotBlank(), modifier = Modifier.fillMaxWidth()) { Text("کپی متن") } }) {
            Column(Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("پیشنهاد ثبت شده است. متن را بررسی و روش ارسال را انتخاب کنید.",
                    style = MaterialTheme.typography.bodySmall)
                ir.divarfiling.mobile.feature.ai.voice.VoiceTextField(
                    value = message, onValueChange = { message = it },
                    modifier = Modifier.fillMaxWidth(), minLines = 3, maxLines = 8,
                    enabled = !rewriting, label = "متن پیام")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    OutlinedButton(onClick = {
                        val original = message
                        rewriting = true
                        rewriteError = null
                        scope.launch {
                            try {
                                val revised = onRewrite(original)
                                if (message == original) {
                                    previous = original
                                    message = revised
                                }
                            } catch (exc: CancellationException) {
                                throw exc
                            } catch (exc: Exception) {
                                rewriteError = (exc.message?.takeIf { it.any { ch -> ch in '\u0600'..'\u06ff' } } ?: "بازنویسی انجام نشد.") + " متن فعلی حفظ شد."
                            } finally {
                                rewriting = false
                            }
                        }
                    }, enabled = !rewriting && message.isNotBlank(), modifier = Modifier.size(44.dp)) {
                        if (rewriting) CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                        else Icon(ir.divarfiling.mobile.core.design.DfIcons.Sparkles,
                            contentDescription = "بازنویسی پیام با هوش مصنوعی",
                            modifier = Modifier.size(20.dp))
                    }
                    if (previous != null) TextButton(onClick = {
                        previous?.let { message = it }
                        previous = null
                    }, enabled = !rewriting) { Text("بازگردانی") }
                }
                rewriteError?.let { Text(it, color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall) }
                channels.forEach { channel ->
                    OutlinedButton(onClick = { onShare(channel.key, message) },
                        enabled = !rewriting && message.isNotBlank(), modifier = Modifier.fillMaxWidth()) {
                        channel.vectorIcon?.let { Icon(it, null, Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)) }
                        Text(channel.label)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RadarFollowUpSheet(match: RadarMatch, onClose: () -> Unit, onConfirm: (OffsetDateTime) -> Unit) {
    var millis by remember { mutableStateOf(System.currentTimeMillis() + 60 * 60 * 1000L) }
    val due = java.time.Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toOffsetDateTime()
    DfModalBottomSheet(onDismissRequest = onClose) {
        DfSheetScaffold(title = "یادآور پیگیری", subtitle = match.title, onClose = onClose, compactContent = true,
            footer = { Button(onClick = { if (due.isAfter(OffsetDateTime.now())) onConfirm(due) }, enabled = due.isAfter(OffsetDateTime.now()), modifier = Modifier.fillMaxWidth()) { Text("ثبت یادآور") } }) {
            Text("تاریخ و ساعت پیگیری را انتخاب کنید.")
            ir.divarfiling.mobile.core.design.components.DfDateTimeSelector(millis = millis, onChange = { millis = it })
            if (!due.isAfter(OffsetDateTime.now())) Text("زمان یادآور باید در آینده باشد.", color = MaterialTheme.colorScheme.error)
        }
    }
}
