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
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            TextButton(onClick = onBack) { Text("بازگشت") }
            Column(modifier = Modifier.weight(1f)) {
                Text("رادار هوشمند", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("تطبیق فایل و مشتری", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            TextButton(enabled = !state.loading, onClick = { viewModel.refresh(state.page) }) { Text("تازه‌سازی") }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("فرصت‌های پیگیری", style = MaterialTheme.typography.titleSmall)
            Text("${state.total} مورد", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = !state.goldenOnly, onClick = { viewModel.setGoldenOnly(false) }, label = { Text("همه فرصت‌ها") })
            FilterChip(selected = state.goldenOnly, onClick = { viewModel.setGoldenOnly(true) }, label = { Text("فرصت‌های طلایی ۹۰+") })
        }
        state.notice?.let {
            Surface(color = MaterialTheme.colorScheme.surfaceContainerLow, shape = RoundedCornerShape(10.dp)) {
                Text(it, modifier = Modifier.fillMaxWidth().padding(12.dp), style = MaterialTheme.typography.bodySmall)
            }
        }
        if (state.loading) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        state.error?.let {
            Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.errorContainer) {
                Column(Modifier.fillMaxWidth().padding(16.dp)) {
                    Text(it, color = MaterialTheme.colorScheme.onErrorContainer)
                    TextButton(onClick = { viewModel.refresh(state.page) }) { Text("تلاش دوباره") }
                }
            }
        }
        if (!state.loading && state.error == null && state.items.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(vertical = 44.dp),
                horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(if (state.goldenOnly) "فعلاً فرصت طلایی جدیدی نیست" else "فعلاً تطبیقی برای پیگیری نیست", style = MaterialTheme.typography.titleMedium)
                Text("فرصت‌های جدید اینجا نمایش داده می‌شوند.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            }
        }
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(state.items, key = { it.id }) { match ->
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, if (match.score >= 90) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant),
                    colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                ) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                match.title, modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 2, overflow = TextOverflow.Ellipsis,
                            )
                            Surface(color = if (match.score >= 90) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow, shape = RoundedCornerShape(8.dp)) {
                                Text(
                                    "${match.score} / ۱۰۰", modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                    style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold,
                                    color = if (match.score >= 90) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                        Text(
                            "${match.contactName}  ·  " + if (match.source == "crm") "املاک من" else "فایلینگ دیوار",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (match.score >= 90) Text("فرصت طلایی", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                        match.reasons.take(2).forEach { reason ->
                            Text("• $reason", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            TextButton(onClick = { onContact(match.contactId) }, modifier = Modifier.weight(1f)) { Text("مشتری") }
                            TextButton(
                                enabled = state.submittingId == null,
                                onClick = { viewModel.act(match, dismiss = false) },
                                modifier = Modifier.weight(1f),
                            ) { Text("پیشنهاد") }
                            TextButton(
                                enabled = state.submittingId == null,
                                onClick = { viewModel.act(match, dismiss = true) },
                                modifier = Modifier.weight(1f),
                            ) { Text("رد") }
                        }
                        TextButton(
                            enabled = state.submittingId == null,
                            onClick = { viewModel.scheduleFollowUp(match) },
                            modifier = Modifier.fillMaxWidth(),
                        ) { Text("پیگیری فردا · ساعت ۱۰") }
                    }
                }
            }
            if (state.page > 1 || state.hasNext) {
                item {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        TextButton(enabled = !state.loading && state.page > 1, onClick = { viewModel.refresh(state.page - 1) }) { Text("قبلی") }
                        Text("صفحه ${state.page}", modifier = Modifier.padding(top = 12.dp))
                        TextButton(enabled = !state.loading && state.hasNext, onClick = { viewModel.refresh(state.page + 1) }) { Text("بعدی") }
                    }
                }
            }
        }
    }
}
