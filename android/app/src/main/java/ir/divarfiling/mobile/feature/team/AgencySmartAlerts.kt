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
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AgencySmartAlertsState(
    val payload: AgencySmartAlertsPayload? = null,
    val busy: Boolean = true,
    val error: String? = null,
)

@HiltViewModel
class AgencySmartAlertsViewModel @Inject constructor(private val repository: TeamRepository): ViewModel() {
    private val mutable = MutableStateFlow(AgencySmartAlertsState())
    val state = mutable.asStateFlow()
    private var job: Job? = null

    fun load(kind: String = "", unread: Boolean = false, page: Int = 1) {
        job?.cancel()
        mutable.value = mutable.value.copy(busy = true, error = null)
        job = viewModelScope.launch {
            when (val result = repository.getAgencySmartAlerts(mapOf("kind" to kind,
                "unread" to if (unread) "1" else "0", "page" to page.toString()))) {
                is ApiResult.Success -> mutable.value = AgencySmartAlertsState(payload = result.data, busy = false)
                is ApiResult.Error -> mutable.value = mutable.value.copy(busy = false, error = result.message)
            }
        }
    }

    fun read(key: String? = null) {
        val p = mutable.value.payload ?: return
        if (mutable.value.busy) return
        mutable.value = mutable.value.copy(busy = true, error = null)
        job = viewModelScope.launch {
            val request = AgencySmartAlertRequest(if (key == null) "read_all" else "read",
                key.orEmpty(), p.kind, if (p.unreadOnly) "1" else "0", p.page)
            when (val result = repository.markAgencySmartAlerts(request)) {
                is ApiResult.Success -> mutable.value = AgencySmartAlertsState(payload = result.data, busy = false)
                is ApiResult.Error -> mutable.value = mutable.value.copy(busy = false, error = result.message)
            }
        }
    }
}

@Composable
internal fun AgencySmartAlertsEntry(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(onClick = onClick, modifier = modifier.fillMaxWidth(), shape = AppShapes.CardSmall,
        color = DfThemeColors.surface(), border = BorderStroke(1.dp, DfThemeColors.outlineSubtle())) {
        Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            AgencyToolIcon(DfIcons.Sparkles)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("هشدارهای هوشمند", style = AppTypography.cardTitle, fontWeight = FontWeight.Bold)
                Text("فرصت‌های مرتبط و اقدامات موردنیاز", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
            }
            Text("مشاهده", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AgencySmartAlertsSheet(onClose: () -> Unit, onOpen: (AgencySmartAlertDto) -> Unit,
    viewModel: AgencySmartAlertsViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val p = state.payload
    LaunchedEffect(Unit) { viewModel.load() }
    DfModalBottomSheet(onDismissRequest = onClose) {
        DfSheetScaffold(title = "هشدارهای هوشمند", subtitle = "مرکز فرصت‌ها و پیگیری‌های آژانس",
            icon = DfIcons.Sparkles, onClose = onClose, bodyHeightFraction = .88f, compactContent = true) {
            if (p != null) {
                Surface(shape = AppShapes.CardSmall, color = DfThemeColors.surface(),
                    border = BorderStroke(1.dp, DfThemeColors.outlineSubtle())) {
                    Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text(DateUtils.toPersianDigits(p.unreadCount.toString()), style = AppTypography.cardTitle, fontWeight = FontWeight.Bold, color = DfThemeColors.textPrimary())
                            Text("هشدار خوانده‌نشده", style = AppTypography.labelSmall)
                        }
                        DfSecondaryButton(text = "خواندن همه", enabled = !state.busy && p.unreadCount > 0, onClick = { viewModel.read() })
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DfSoftChip(text = "همه", selected = !p.unreadOnly, onClick = { if (!state.busy) viewModel.load(p.kind, false) })
                    DfSoftChip(text = "خوانده‌نشده", selected = p.unreadOnly, onClick = { if (!state.busy) viewModel.load(p.kind, true) })
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    (listOf(AgencySmartAlertCategory("", "همه انواع")) + p.categories).forEach { category ->
                        item(key = category.key) {
                            DfSoftChip(text = if (category.key.isBlank()) category.label else category.label + " " + DateUtils.toPersianDigits(category.count.toString()),
                                selected = p.kind == category.key, onClick = { if (!state.busy) viewModel.load(category.key, p.unreadOnly) })
                        }
                    }
                }
            }
            if (state.busy) Row(Modifier.fillMaxWidth().padding(8.dp), horizontalArrangement = Arrangement.Center) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp))
            }
            state.error?.let {
                Text(it, color = DfThemeColors.error(), style = AppTypography.labelSmall)
                DfSecondaryButton(text = "تلاش مجدد", enabled = !state.busy,
                    onClick = { viewModel.load(p?.kind.orEmpty(), p?.unreadOnly ?: false, p?.page ?: 1) })
            }
            if (p != null) {
                if (p.alerts.isEmpty() && !state.busy && state.error == null)
                    AgencyToolEmpty(DfIcons.Sparkles, "هشداری وجود ندارد", "فرصت‌های مرتبط و پیگیری‌های جدید اینجا نمایش داده می‌شوند.")
                p.alerts.forEach { alert ->
                    AgencySmartAlertCard(alert, !state.busy, onOpen = { onOpen(alert) }, onRead = { viewModel.read(alert.key) })
                }
                if (p.numPages > 1) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    DfSecondaryButton(text = "قبلی", enabled = !state.busy && p.page > 1, onClick = { viewModel.load(p.kind, p.unreadOnly, p.page - 1) })
                    Text(DateUtils.toPersianDigits("${p.page} / ${p.numPages}"), style = AppTypography.labelSmall)
                    DfSecondaryButton(text = "بعدی", enabled = !state.busy && p.page < p.numPages, onClick = { viewModel.load(p.kind, p.unreadOnly, p.page + 1) })
                }
                DfSecondaryButton(text = "به‌روزرسانی", enabled = !state.busy, modifier = Modifier.fillMaxWidth(),
                    onClick = { viewModel.load(p.kind, p.unreadOnly, p.page) })
            }
        }
    }
}

@Composable
private fun AgencySmartAlertCard(alert: AgencySmartAlertDto, enabled: Boolean, onOpen: () -> Unit, onRead: () -> Unit) {
    val tint = when (alert.priority) { 3 -> DfThemeColors.warning(); 2 -> DfThemeColors.primary(); else -> DfThemeColors.textSecondary() }
    val priority = when (alert.priority) { 3 -> "اولویت بالا"; 2 -> "مهم"; else -> "عادی" }
    Surface(shape = AppShapes.CardSmall, color = DfThemeColors.surface(),
        border = BorderStroke(1.dp, if (!alert.isRead) tint else DfThemeColors.outlineSubtle())) {
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                AgencyToolIcon(when (alert.kind) { "collaboration" -> DfIcons.Users; "availability", "urgent" -> DfIcons.Clock; "match" -> DfIcons.Sparkles; else -> DfIcons.Layers })
                Column(Modifier.weight(1f)) {
                    Text(alert.title, style = AppTypography.cardTitle, fontWeight = FontWeight.SemiBold)
                    Text(alert.kindLabel, style = AppTypography.labelSmall, color = DfThemeColors.textMuted())
                }
                DfBadge(text = priority, color = tint.copy(alpha = .12f), textColor = tint)
            }
            Text(alert.body, style = AppTypography.labelLarge)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(alert.date, style = AppTypography.labelSmall, color = DfThemeColors.textMuted())
                if (!alert.isRead) Text("جدید", style = AppTypography.labelSmall, color = DfThemeColors.primary())
            }
            HorizontalDivider(color = DfThemeColors.outlineSubtle())
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DfPrimaryButton(text = "بررسی", enabled = enabled, modifier = Modifier.weight(1f), onClick = onOpen)
                if (!alert.isRead) DfSecondaryButton(text = "خوانده شد", enabled = enabled, modifier = Modifier.weight(1f), onClick = onRead)
            }
        }
    }
}
