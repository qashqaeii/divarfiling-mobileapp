package ir.divarfiling.mobile.feature.crm

import androidx.compose.foundation.layout.*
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
)

data class RadarState(
    val loading: Boolean = false,
    val error: String? = null,
    val items: List<RadarMatch> = emptyList(),
    val total: Int = 0,
    val page: Int = 1,
    val hasNext: Boolean = false,
)

@HiltViewModel
class MatchRadarViewModel @Inject constructor(private val api: MobileApi) : ViewModel() {
    private val mutable = MutableStateFlow(RadarState())
    val state = mutable.asStateFlow()

    init { refresh() }

    fun refresh(page: Int = 1) {
        if (mutable.value.loading) return
        viewModelScope.launch {
            mutable.value = mutable.value.copy(loading = true, error = null)
            try {
                val envelope = api.getMatchRadar(page = page)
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
                    )
                }.orEmpty()
                mutable.value = RadarState(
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
    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = onBack) { Text("بازگشت") }
            Text("رادار هوشمند", style = MaterialTheme.typography.titleLarge)
        }
        Text("تطبیق‌های ثبت‌شده فایل و مشتری", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(12.dp))
        if (state.loading) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        state.error?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
            TextButton(onClick = { viewModel.refresh(state.page) }) { Text("تلاش مجدد") }
        }
        if (!state.loading && state.error == null && state.items.isEmpty()) {
            Text("هنوز پیشنهاد جدیدی ثبت نشده است.", modifier = Modifier.padding(vertical = 32.dp))
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(state.items, key = { it.id }) { match ->
                Card(onClick = { onContact(match.contactId) }, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(match.title, style = MaterialTheme.typography.titleMedium)
                        Text(match.contactName, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            (if (match.source == "crm") "املاک من" else "فایلینگ دیوار") + " · امتیاز ${match.score} از ۱۰۰",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text("مشاهده تطبیق‌های مشتری", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium)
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
