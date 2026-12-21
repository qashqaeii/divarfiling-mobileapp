package ir.divarfiling.mobile.feature.crm

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import kotlinx.serialization.json.*
import javax.inject.Inject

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
    val status: String = "",
)

data class RadarState(
    val loading: Boolean = false,
    val goldenOnly: Boolean = false,
    val error: String? = null,
    val items: List<RadarMatch> = emptyList(),
    val total: Int = 0,
    val page: Int = 1,
    val hasNext: Boolean = false,
    val submittingId: Long? = null,
    val notice: String? = null,
)

@HiltViewModel
class MatchRadarViewModel @Inject constructor(private val api: MobileApi) : ViewModel() {
    private val mutable = MutableStateFlow(RadarState())
    val state = mutable.asStateFlow()

    init { refresh() }

    fun setGoldenOnly(enabled: Boolean) {
        if (mutable.value.goldenOnly == enabled) return
        mutable.value = mutable.value.copy(goldenOnly = enabled)
        refresh(1)
    }

    fun scheduleFollowUp(match: RadarMatch) {
        if (mutable.value.submittingId != null) return
        viewModelScope.launch {
            mutable.value = mutable.value.copy(submittingId = match.id, notice = null)
            try {
                val dueAt = OffsetDateTime.now(ZoneId.systemDefault())
                    .plusDays(1).withHour(10).withMinute(0).withSecond(0).withNano(0)
                    .toString()
                val response = api.createStandaloneReminder(
                    ReminderCreateRequest(
                        title = "پیگیری تطبیق: ${match.title.take(90)}",
                        dueAt = dueAt,
                        contactId = match.contactId,
                        note = "رادار هوشمند فایل و مشتری",
                    ),
                )
                if (!response.ok) error(response.error ?: "ثبت یادآور ناموفق بود")
                mutable.value = mutable.value.copy(submittingId = null, notice = "یادآور برای فردا ساعت ۱۰ ثبت شد.")
            } catch (exc: Exception) {
                mutable.value = mutable.value.copy(submittingId = null, notice = "ثبت یادآور ناموفق بود؛ دوباره تلاش کنید.")
            }
        }
    }

    fun act(match: RadarMatch, dismiss: Boolean) {
        if (mutable.value.submittingId != null) return
        if (match.source == "crm" && match.propertyId == null ||
            match.source == "divar" && match.listingToken.isNullOrBlank()) {
            mutable.value = mutable.value.copy(notice = "اطلاعات ملک برای این عملیات کامل نیست.")
            return
        }
        viewModelScope.launch {
            mutable.value = mutable.value.copy(submittingId = match.id, notice = null)
            try {
                val payload = PropertyMatchDto(
                    source = match.source,
                    score = match.score,
                    title = match.title,
                    propertyId = match.propertyId,
                    token = match.listingToken,
                )
                val result = if (dismiss) {
                    api.dismissContactMatch(match.contactId, payload)
                } else {
                    api.suggestContactMatches(match.contactId, ContactSuggestRequest(matches = listOf(payload)))
                }
                if (!result.ok) error(result.error ?: "عملیات ناموفق بود")
                mutable.value = mutable.value.copy(
                    submittingId = null,
                    notice = if (dismiss) "پیشنهاد رد شد." else "پیشنهاد برای مشتری ثبت شد.",
                )
                refresh(mutable.value.page)
            } catch (exc: Exception) {
                mutable.value = mutable.value.copy(submittingId = null, notice = "انجام عملیات ناموفق بود؛ دوباره تلاش کنید.")
            }
        }
    }

    fun refresh(page: Int = 1) {
        if (mutable.value.loading) return
        viewModelScope.launch {
            mutable.value = mutable.value.copy(loading = true, error = null)
            try {
                val golden = mutable.value.goldenOnly
                val envelope = api.getMatchRadar(page = page, minScore = if (golden) 90 else 0, order = "score")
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
                    )
                }.orEmpty()
                mutable.value = RadarState(
                    goldenOnly = golden,
                    items = matches,
                    total = data["total"]?.jsonPrimitive?.intOrNull ?: matches.size,
                    page = data["page"]?.jsonPrimitive?.intOrNull ?: page,
                    hasNext = data["has_next"]?.jsonPrimitive?.booleanOrNull ?: false,
                )
            } catch (exc: Exception) {
                mutable.value = mutable.value.copy(loading = false, error = "ارتباط با رادار برقرار نشد. دوباره تلاش کنید.")
            }
        }
    }
}

@Composable
fun MatchRadarScreen(
    onBack: () -> Unit,
    onContact: (Long) -> Unit,
    viewModel: MatchRadarViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val colors = MaterialTheme.colorScheme
    val spacing = ir.divarfiling.mobile.core.design.AppSpacing
    val shapes = ir.divarfiling.mobile.core.design.AppShapes
    val icons = ir.divarfiling.mobile.core.design.DfIcons
    val snack = remember { SnackbarHostState() }
    LaunchedEffect(state.notice) {
        state.notice?.let { snack.showSnackbar(it) }
    }
    Scaffold(
        containerColor = colors.background,
        snackbarHost = { SnackbarHost(snack) },
        topBar = {
            Surface(color = colors.surface, tonalElevation = 0.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = spacing.sm, vertical = spacing.xs),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                ) {
                    IconButton(onClick = onBack) {
                        Icon(icons.ArrowRight, contentDescription = "بازگشت")
                    }
                    Column(Modifier.weight(1f)) {
                        Text("رادار هوشمند", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text("تطبیق فایل و مشتری", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                    }
                    IconButton(enabled = !state.loading, onClick = { viewModel.refresh(state.page) }) {
                        Icon(icons.RefreshCw, contentDescription = "تازه‌سازی")
                    }
                }
            }
        },
    ) { insets ->
        LazyColumn(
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
                Row(horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                    FilterChip(
                        selected = !state.goldenOnly,
                        onClick = { viewModel.setGoldenOnly(false) },
                        label = { Text("همه فرصت‌ها") },
                        shape = shapes.Chip,
                    )
                    FilterChip(
                        selected = state.goldenOnly,
                        onClick = { viewModel.setGoldenOnly(true) },
                        label = { Text("طلایی · ۹۰+") },
                        leadingIcon = if (state.goldenOnly) { { Icon(icons.Zap, null, Modifier.size(15.dp)) } } else null,
                        shape = shapes.Chip,
                    )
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
                            TextButton(onClick = { viewModel.refresh(state.page) }) { Text("تلاش دوباره") }
                        }
                    }
                }
            }
            if (!state.loading && state.error == null && state.items.isEmpty()) {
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
                        busy = state.submittingId != null,
                        onContact = { onContact(match.contactId) },
                        onSuggest = { viewModel.act(match, dismiss = false) },
                        onDismiss = { viewModel.act(match, dismiss = true) },
                        onFollowUp = { viewModel.scheduleFollowUp(match) },
                    )
                }
            }
            if (!state.loading && state.error == null && (state.page > 1 || state.hasNext)) {
                item(key = "pagination") {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween) {
                        TextButton(enabled = state.page > 1, onClick = { viewModel.refresh(state.page - 1) }) { Text("قبلی") }
                        Text("صفحه ${state.page}", style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
                        TextButton(enabled = state.hasNext, onClick = { viewModel.refresh(state.page + 1) }) { Text("بعدی") }
                    }
                }
            }
        }
    }
}

@Composable
private fun RadarOpportunityCard(
    match: RadarMatch,
    busy: Boolean,
    onContact: () -> Unit,
    onSuggest: () -> Unit,
    onDismiss: () -> Unit,
    onFollowUp: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val spacing = ir.divarfiling.mobile.core.design.AppSpacing
    val shapes = ir.divarfiling.mobile.core.design.AppShapes
    val icons = ir.divarfiling.mobile.core.design.DfIcons
    var more by remember(match.id) { mutableStateOf(false) }
    val golden = match.score >= 90
    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = shapes.Card,
        border = BorderStroke(1.dp, if (golden) colors.primary.copy(alpha = .32f) else colors.outlineVariant),
        colors = CardDefaults.outlinedCardColors(containerColor = colors.surface),
    ) {
        Column(Modifier.padding(spacing.sm), verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                Text(match.title, Modifier.weight(1f), style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Surface(shape = shapes.Chip, color = if (golden) colors.primaryContainer else colors.surfaceVariant) {
                    Text("${match.score}/۱۰۰", Modifier.padding(horizontal = spacing.xs, vertical = 5.dp),
                        style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold,
                        color = if (golden) colors.onPrimaryContainer else colors.onSurfaceVariant)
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
                        Icon(icons.Zap, null, Modifier.size(14.dp), tint = colors.primary)
                        Text("فرصت طلایی", style = MaterialTheme.typography.labelSmall, color = colors.primary,
                            fontWeight = FontWeight.SemiBold)
                    }
                    match.reasons.firstOrNull()?.let {
                        Text(it, Modifier.weight(1f), style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
            HorizontalDivider(color = colors.outlineVariant.copy(alpha = .65f))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
            ) {
                Button(onClick = onSuggest, enabled = !busy, modifier = Modifier.weight(1f),
                    shape = shapes.Button, contentPadding = PaddingValues(horizontal = spacing.xs, vertical = spacing.xs)) {
                    Text("ثبت پیشنهاد", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                }
                OutlinedButton(onClick = onFollowUp, enabled = !busy, modifier = Modifier.weight(1f),
                    shape = shapes.Button, contentPadding = PaddingValues(horizontal = spacing.xxs, vertical = spacing.xs)) {
                    Icon(icons.Clock, null, Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("پیگیری", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                }
                Box {
                    IconButton(onClick = { more = true }, modifier = Modifier.size(40.dp)) {
                        Icon(icons.MoreVertical, contentDescription = "گزینه‌های بیشتر")
                    }
                    DropdownMenu(expanded = more, onDismissRequest = { more = false }) {
                        DropdownMenuItem(text = { Text("پرونده مشتری") }, onClick = { more = false; onContact() },
                            leadingIcon = { Icon(icons.User, null) })
                        DropdownMenuItem(text = { Text("رد تطبیق") }, enabled = !busy,
                            onClick = { more = false; onDismiss() }, leadingIcon = { Icon(icons.X, null) })
                    }
                }
            }
        }
    }
}
