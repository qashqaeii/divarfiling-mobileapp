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

data class AgencyNotesState(
    val payload: AgencyNotesPayload? = null,
    val busy: Boolean = true,
    val saving: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class AgencyNotesViewModel @Inject constructor(private val repository: TeamRepository) : ViewModel() {
    private val mutable = MutableStateFlow(AgencyNotesState())
    val state = mutable.asStateFlow()
    private var target = 0L
    private var job: Job? = null

    fun load(id: Long, q: String = "", category: String = "", page: Int = 1) {
        if (mutable.value.saving && target == id) return
        job?.cancel()
        if (target != id) mutable.value = AgencyNotesState()
        target = id
        mutable.value = mutable.value.copy(busy = true, error = null)
        job = viewModelScope.launch {
            when (val result = repository.getAgencyPropertyNotes(id, mapOf("q" to q, "category" to category, "page" to page.toString()))) {
                is ApiResult.Success -> if (target == id) mutable.value = AgencyNotesState(payload = result.data, busy = false)
                is ApiResult.Error -> if (target == id) mutable.value = mutable.value.copy(busy = false, error = result.message)
            }
        }
    }

    fun save(id: Long, request: AgencyNoteRequest, done: () -> Unit) {
        if (target != id || mutable.value.busy || mutable.value.saving) return
        mutable.value = mutable.value.copy(saving = true, error = null)
        job = viewModelScope.launch {
            when (val result = repository.mutateAgencyPropertyNote(id, request)) {
                is ApiResult.Success -> if (target == id) {
                    mutable.value = AgencyNotesState(payload = result.data, busy = false)
                    done()
                }
                is ApiResult.Error -> if (target == id) mutable.value = mutable.value.copy(saving = false, error = result.message)
            }
        }
    }
}

@Composable
internal fun AgencyPropertyNotesEntry(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(onClick = onClick, modifier = modifier.fillMaxWidth(), shape = AppShapes.CardSmall,
        color = DfThemeColors.surface(), border = BorderStroke(1.dp, DfThemeColors.outlineSubtle())) {
        Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            AgencyToolIcon(DfIcons.Layers)
            Column(Modifier.weight(1f)) {
                Text("یادداشت‌های تیمی", style = AppTypography.cardTitle, fontWeight = FontWeight.Bold)
                Text("نکات مشترک، مذاکرات و پیگیری ملک", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
            }
            Text("مشاهده", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AgencyPropertyNotesSheet(itemId: Long, onClose: () -> Unit, onChanged: () -> Unit,
    viewModel: AgencyNotesViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val payload = state.payload
    val enabled = !state.busy && !state.saving
    var q by remember(itemId) { mutableStateOf("") }
    var editing by remember(itemId) { mutableStateOf(false) }
    var editId by remember(itemId) { mutableStateOf<Long?>(null) }
    var body by remember(itemId) { mutableStateOf("") }
    var category by remember(itemId) { mutableStateOf("general") }
    var deleting by remember(itemId) { mutableStateOf<AgencyNoteDto?>(null) }
    LaunchedEffect(itemId) { viewModel.load(itemId) }
    fun resetEditor() { editing = false; editId = null; body = ""; category = "general"; q = "" }
    DfModalBottomSheet(onDismissRequest = { if (!state.saving) onClose() }) {
        DfSheetScaffold(title = "یادداشت‌های تیمی", subtitle = "پرونده مشترک ملک",
            icon = DfIcons.Layers, onClose = { if (!state.saving) onClose() }, bodyHeightFraction = .88f, compactContent = true) {
            if (payload?.canCreate == true && !editing) {
                DfPrimaryButton(text = "یادداشت جدید", enabled = enabled, modifier = Modifier.fillMaxWidth(),
                    onClick = { resetEditor(); editing = true })
            }
            if (editing) {
                DfSheetSection(title = if (editId == null) "ثبت یادداشت" else "ویرایش یادداشت") {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        payload?.categories.orEmpty().forEach { c ->
                            item(key = c.key) { DfSoftChip(text = c.label, selected = category == c.key,
                                onClick = { if (enabled) category = c.key }) }
                        }
                    }
                    OutlinedTextField(value = body, onValueChange = { if (it.length <= 2000) body = it },
                        enabled = enabled, modifier = Modifier.fillMaxWidth(), minLines = 4, maxLines = 7,
                        placeholder = { Text("نکته‌ای برای همکاران بنویسید") })
                    Text(DateUtils.toPersianDigits(body.length.toString()) + " / ۲۰۰۰", style = AppTypography.labelSmall)
                    Text("اطلاعات خصوصی مشتری را وارد نکنید.", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DfSecondaryButton(text = "انصراف", enabled = enabled, modifier = Modifier.weight(1f), onClick = { resetEditor() })
                        DfPrimaryButton(text = "ذخیره", enabled = enabled && body.isNotBlank(), modifier = Modifier.weight(1f),
                            onClick = { viewModel.save(itemId, AgencyNoteRequest(if (editId == null) "create" else "edit", editId, category, body.trim())) { resetEditor(); onChanged() } })
                    }
                }
            }
            if (!editing) {
                OutlinedTextField(value = q, onValueChange = { if (it.length <= 100) q = it },
                    enabled = enabled, modifier = Modifier.fillMaxWidth(), singleLine = true,
                    placeholder = { Text("جستجوی متن یا نویسنده") })
                DfSecondaryButton(text = "جستجو", enabled = enabled, modifier = Modifier.fillMaxWidth(),
                    onClick = { viewModel.load(itemId, q.trim(), payload?.category.orEmpty()) })
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    (listOf(AgencyNoteCategory("", "همه")) + payload?.categories.orEmpty()).forEach { c ->
                        item(key = c.key) { DfSoftChip(text = c.label, selected = c.key == payload?.category.orEmpty(),
                            onClick = { if (enabled) viewModel.load(itemId, q.trim(), c.key) }) }
                    }
                }
            }
            if (state.busy || state.saving) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp))
            }
            state.error?.let { message ->
                Text(message, color = DfThemeColors.error(), style = AppTypography.labelSmall)
                if (!editing) DfSecondaryButton(text = "تلاش مجدد", enabled = enabled,
                    onClick = { viewModel.load(itemId, q, payload?.category.orEmpty()) })
            }
            if (!editing && payload != null) {
                Text(DateUtils.toPersianDigits(payload.total.toString()) + " یادداشت", style = AppTypography.labelLarge)
                if (payload.notes.isEmpty() && enabled) AgencyToolEmpty(DfIcons.Layers, "یادداشتی یافت نشد", "نکات مشترک ملک اینجا نمایش داده می‌شوند.")
                payload.notes.forEach { note ->
                    Surface(shape = AppShapes.CardSmall, color = DfThemeColors.surface(),
                        border = BorderStroke(1.dp, if (note.pinned) DfThemeColors.primary() else DfThemeColors.outlineSubtle())) {
                        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                DfBadge(text = note.categoryLabel, color = DfThemeColors.primaryContainer(), textColor = DfThemeColors.primary())
                                if (note.pinned) Text("سنجاق‌شده", style = AppTypography.labelSmall, color = DfThemeColors.primary())
                            }
                            Text(note.body, style = AppTypography.labelLarge)
                            AgencyToolFact("نویسنده", note.author)
                            Text(note.createdAt, style = AppTypography.labelSmall, color = DfThemeColors.textMuted())
                            if (note.updatedAt != note.createdAt) Text("ویرایش: " + note.updatedAt, style = AppTypography.labelSmall, color = DfThemeColors.textMuted())
                            if (note.canEdit || note.canPin || note.canDelete) {
                                HorizontalDivider(color = DfThemeColors.outlineSubtle())
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    if (note.canEdit) TextButton(enabled = enabled, onClick = { editId = note.id; body = note.body; category = note.category; editing = true }) { Text("ویرایش") }
                                    if (note.canPin) TextButton(enabled = enabled, onClick = {
                                        viewModel.save(itemId, AgencyNoteRequest(if (note.pinned) "unpin" else "pin", note.id)) { q = ""; onChanged() }
                                    }) { Text(if (note.pinned) "رفع سنجاق" else "سنجاق") }
                                    if (note.canDelete) TextButton(enabled = enabled, onClick = { deleting = note }) { Text("حذف", color = DfThemeColors.error()) }
                                }
                            }
                        }
                    }
                }
                if (payload.numPages > 1) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    DfSecondaryButton(text = "قبلی", enabled = enabled && payload.page > 1, onClick = { viewModel.load(itemId, payload.q, payload.category, payload.page - 1) })
                    Text(DateUtils.toPersianDigits("${payload.page} / ${payload.numPages}"), style = AppTypography.labelSmall)
                    DfSecondaryButton(text = "بعدی", enabled = enabled && payload.page < payload.numPages, onClick = { viewModel.load(itemId, payload.q, payload.category, payload.page + 1) })
                }
            }
        }
    }
    deleting?.let { note ->
        AlertDialog(onDismissRequest = { if (!state.saving) deleting = null },
            title = { Text("حذف یادداشت تیمی؟") }, text = { Text("این یادداشت از پرونده مشترک حذف می‌شود.") },
            confirmButton = { TextButton(enabled = enabled, onClick = {
                deleting = null
                viewModel.save(itemId, AgencyNoteRequest("delete", note.id)) { q = ""; onChanged() }
            }) { Text("حذف", color = DfThemeColors.error()) } },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("انصراف") } })
    }
}
