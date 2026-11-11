package ir.divarfiling.mobile.feature.crm.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.network.ReminderCreateRequest
import ir.divarfiling.mobile.core.network.ReminderDto
import ir.divarfiling.mobile.core.network.ReminderPatchRequest
import ir.divarfiling.mobile.data.repository.ApiResult
import ir.divarfiling.mobile.data.repository.CrmRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import javax.inject.Inject

enum class CalendarMode { Day, Week, Month }

data class CrmCalendarUiState(
    val mode: CalendarMode = CalendarMode.Month,
    val selectedDate: LocalDate = LocalDate.now(),
    val visibleMonth: LocalDate = jalaliMonthWindow(LocalDate.now()).firstDay,
    val reminders: List<ReminderDto> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isSubmitting: Boolean = false,
    val busyReminderId: Long? = null,
    val showCreateSheet: Boolean = false,
    val editingReminderId: Long? = null,
    val draftTitle: String = "",
    val draftNote: String = "",
    val draftDueMillis: Long = System.currentTimeMillis() + 3_600_000L,
    val draftRecurrence: String = "",
    val error: String? = null,
    val successMessage: String? = null,
) {
    val selectedDayReminders: List<ReminderDto>
        get() = reminders.filter { it.dueAt?.let { due -> dueDate(due) == selectedDate } == true }
            .sortedBy { it.dueAt }

    val monthDayCounts: Map<LocalDate, Int>
        get() = reminders.mapNotNull { r -> r.dueAt?.let { dueDate(it) } }
            .groupingBy { it }
            .eachCount()
}

@HiltViewModel
class CrmCalendarViewModel @Inject constructor(
    private val crmRepository: CrmRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(CrmCalendarUiState())
    val uiState: StateFlow<CrmCalendarUiState> = _uiState.asStateFlow()
    private val zone = ZoneId.systemDefault()
    private val iso = DateTimeFormatter.ISO_OFFSET_DATE_TIME
    private var loadJob: Job? = null
    private var requestedRange: Pair<LocalDate, LocalDate>? = null

    init { loadForVisibleRange() }

    fun setMode(mode: CalendarMode) {
        if (_uiState.value.mode == mode) return
        _uiState.update { it.copy(mode = mode) }
        loadForVisibleRange()
    }

    fun selectDate(date: LocalDate) {
        val previous = _uiState.value
        if (previous.selectedDate == date) return
        val monthStart = jalaliMonthWindow(date).firstDay
        _uiState.update {
            it.copy(
                selectedDate = date,
                visibleMonth = monthStart,
                draftDueMillis = date.atTime(10, 0).atZone(zone).toInstant().toEpochMilli(),
            )
        }
        // Within the loaded month, switching the day only filters local reminders.
        // Day/week modes and a new Jalali month require a fresh API range.
        if (previous.mode != CalendarMode.Month || previous.visibleMonth != monthStart) {
            loadForVisibleRange()
        }
    }

    fun shiftMonth(delta: Long) {
        val nextSelected = shiftSelectedJalaliMonth(_uiState.value.selectedDate, delta)
        val nextMonth = jalaliMonthWindow(nextSelected).firstDay
        _uiState.update {
            it.copy(
                visibleMonth = nextMonth,
                selectedDate = nextSelected,
                draftDueMillis = nextSelected.atTime(10, 0).atZone(zone).toInstant().toEpochMilli(),
            )
        }
        loadForVisibleRange()
    }

    fun shiftWeek(delta: Long) {
        val next = _uiState.value.selectedDate.plusWeeks(delta)
        selectDate(next)
    }

    fun refresh() {
        if (_uiState.value.isRefreshing) return
        _uiState.update { it.copy(isRefreshing = true) }
        loadForVisibleRange()
    }

    fun toggleCreateSheet(show: Boolean) {
        if (_uiState.value.isSubmitting) return
        if (show) {
            _uiState.update {
                it.copy(
                    showCreateSheet = true,
                    editingReminderId = null,
                    draftTitle = "",
                    draftNote = "",
                    draftRecurrence = "",
                    error = null,
                    draftDueMillis = it.selectedDate.atTime(10, 0).atZone(zone).toInstant().toEpochMilli(),
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    showCreateSheet = false,
                    editingReminderId = null,
                    draftTitle = "",
                    draftNote = "",
                    draftRecurrence = "",
                    error = null,
                )
            }
        }
    }

    fun openEditReminder(reminder: ReminderDto) {
        if (_uiState.value.isSubmitting || _uiState.value.busyReminderId != null) return
        _uiState.update {
            it.copy(
                showCreateSheet = true,
                editingReminderId = reminder.id,
                error = null,
                draftTitle = reminder.title,
                draftNote = reminder.note.orEmpty(),
                draftRecurrence = reminder.recurrence,
                draftDueMillis = reminder.dueAt?.let(::isoToMillis) ?: it.draftDueMillis,
            )
        }
    }

    fun onDraftTitle(v: String) = _uiState.update { it.copy(draftTitle = v) }
    fun onDraftNote(v: String) = _uiState.update { it.copy(draftNote = v) }
    fun onDraftDue(millis: Long) = _uiState.update { it.copy(draftDueMillis = millis) }
    fun onDraftRecurrence(v: String) = _uiState.update { it.copy(draftRecurrence = v) }

    fun submitReminder() {
        val state = _uiState.value
        if (state.isSubmitting || !state.showCreateSheet) return
        val title = state.draftTitle.trim()
        if (title.isBlank()) {
            _uiState.update { it.copy(error = "عنوان الزامی است") }
            return
        }
        val dueAt = Instant.ofEpochMilli(state.draftDueMillis).atZone(zone).format(iso)
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, error = null) }
            val reminderId = state.editingReminderId
            val result = if (reminderId == null) {
                crmRepository.createStandaloneReminder(
                    ReminderCreateRequest(
                        title = title,
                        dueAt = dueAt,
                        note = state.draftNote,
                        recurrence = state.draftRecurrence,
                    ),
                )
            } else {
                crmRepository.patchReminder(
                    reminderId,
                    ReminderPatchRequest(
                        title = title,
                        note = state.draftNote,
                        dueAt = dueAt,
                        recurrence = state.draftRecurrence,
                    ),
                )
            }
            when (result) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            showCreateSheet = false,
                            editingReminderId = null,
                            draftTitle = "",
                            draftNote = "",
                            draftRecurrence = "",
                            successMessage = if (reminderId == null) "یادآور ثبت شد" else "یادآور ویرایش شد",
                        )
                    }
                    loadForVisibleRange()
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isSubmitting = false, error = result.message)
                }
            }
        }
    }

    fun deleteReminder(id: Long) {
        if (_uiState.value.isSubmitting || _uiState.value.editingReminderId != id) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, error = null) }
            when (val result = crmRepository.deleteReminder(id)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            showCreateSheet = false,
                            editingReminderId = null,
                            draftTitle = "",
                            draftNote = "",
                            draftRecurrence = "",
                            successMessage = "یادآور حذف شد",
                        )
                    }
                    loadForVisibleRange()
                }
                is ApiResult.Error -> _uiState.update { it.copy(isSubmitting = false, error = result.message) }
            }
        }
    }

    fun completeReminder(id: Long) {
        if (_uiState.value.busyReminderId != null) return
        _uiState.update { it.copy(busyReminderId = id) }
        viewModelScope.launch {
            try {
                when (val result = crmRepository.patchReminder(id, ReminderPatchRequest(action = "complete"))) {
                    is ApiResult.Success -> {
                        _uiState.update { it.copy(successMessage = "انجام شد") }
                        loadForVisibleRange()
                    }
                    is ApiResult.Error -> _uiState.update { it.copy(error = result.message) }
                }
            } finally {
                _uiState.update { it.copy(busyReminderId = null) }
            }
        }
    }

    fun snoozeReminder(id: Long, hours: Int = 1) {
        if (_uiState.value.busyReminderId != null) return
        _uiState.update { it.copy(busyReminderId = id) }
        viewModelScope.launch {
            try {
                when (
                    val result = crmRepository.patchReminder(
                        id,
                        ReminderPatchRequest(action = "snooze", hours = hours),
                    )
                ) {
                    is ApiResult.Success -> {
                        _uiState.update { it.copy(successMessage = "یادآور به تعویق افتاد") }
                        loadForVisibleRange()
                    }
                    is ApiResult.Error -> _uiState.update { it.copy(error = result.message) }
                }
            } finally {
                _uiState.update { it.copy(busyReminderId = null) }
            }
        }
    }

    fun clearMessage() = _uiState.update { it.copy(error = null, successMessage = null) }

    private fun loadForVisibleRange() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            val state = _uiState.value
            val (from, to) = when (state.mode) {
                CalendarMode.Month -> {
                    val month = jalaliMonthWindow(state.visibleMonth)
                    month.firstDay to month.lastDay
                }
                CalendarMode.Week -> {
                    val start = state.selectedDate.minusDays(
                        (state.selectedDate.dayOfWeek.value % 7).toLong(),
                    )
                    start to start.plusDays(6)
                }
                CalendarMode.Day -> state.selectedDate to state.selectedDate
            }
            val range = Pair(from, to)
            val changedRange = requestedRange != range
            requestedRange = range
            _uiState.update {
                it.copy(
                    reminders = if (changedRange) emptyList() else it.reminders,
                    // Never show a partial/empty range while the next request is pending.
                    isLoading = true,
                    isRefreshing = it.isRefreshing,
                    error = null,
                )
            }
            val dueFrom = from.atStartOfDay(zone).format(iso)
            val dueTo = to.atTime(LocalTime.MAX).atZone(zone).format(iso)
            when (val result = crmRepository.getReminders(dueFrom = dueFrom, dueTo = dueTo, done = false)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(
                        reminders = result.data,
                        isLoading = false,
                        isRefreshing = false,
                    )
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoading = false, isRefreshing = false, error = result.message)
                }
            }
        }
    }
}

private fun isoToMillis(value: String): Long? {
    return runCatching { java.time.OffsetDateTime.parse(value).toInstant().toEpochMilli() }
        .recoverCatching { Instant.parse(value).toEpochMilli() }
        .getOrNull()
}

internal fun dueDate(isoDue: String): LocalDate? {
    return runCatching {
        java.time.OffsetDateTime.parse(isoDue).atZoneSameInstant(ZoneId.systemDefault()).toLocalDate()
    }.recoverCatching {
        Instant.parse(isoDue).atZone(ZoneId.systemDefault()).toLocalDate()
    }.recoverCatching {
        LocalDate.parse(isoDue.take(10))
    }.getOrNull()
}

fun LocalDate.toJalaliLabel(): String {
    val (jy, jm, jd) = DateUtils.gregorianToJalali(year, monthValue, dayOfMonth)
    return DateUtils.toPersianDigits(DateUtils.formatJalali(jy, jm, jd))
}

fun LocalDate.toJalaliMonthTitle(): String {
    val (jy, jm, _) = DateUtils.gregorianToJalali(year, monthValue, dayOfMonth)
    return "${DateUtils.jalaliMonthName(jm)} ${DateUtils.toPersianDigits(jy.toString())}"
}

/** Calendar windows are Jalali civil months, while repository queries stay ISO/Gregorian. */
internal data class JalaliMonthWindow(
    val year: Int,
    val month: Int,
    val firstDay: LocalDate,
    val lastDay: LocalDate,
)

internal fun jalaliMonthWindow(date: LocalDate): JalaliMonthWindow {
    val (year, month, _) = DateUtils.gregorianToJalali(date.year, date.monthValue, date.dayOfMonth)
    val (gy, gm, gd) = DateUtils.jalaliToGregorian(year, month, 1)
    val first = LocalDate.of(gy, gm, gd)
    return JalaliMonthWindow(
        year = year,
        month = month,
        firstDay = first,
        lastDay = first.plusDays(DateUtils.jalaliDaysInMonth(year, month).toLong() - 1),
    )
}

internal fun shiftJalaliMonth(date: LocalDate, delta: Long): LocalDate {
    val month = jalaliMonthWindow(date)
    val index = month.year * 12L + (month.month - 1) + delta
    val nextYear = Math.floorDiv(index, 12L).toInt()
    val nextMonth = Math.floorMod(index, 12L).toInt() + 1
    val (gy, gm, gd) = DateUtils.jalaliToGregorian(nextYear, nextMonth, 1)
    return LocalDate.of(gy, gm, gd)
}

/** Keep the selected Jalali day across month navigation; clamp 31 to 30/29 when needed. */
internal fun shiftSelectedJalaliMonth(selected: LocalDate, delta: Long): LocalDate {
    val (_, _, selectedDay) = DateUtils.gregorianToJalali(
        selected.year, selected.monthValue, selected.dayOfMonth,
    )
    val targetFirst = shiftJalaliMonth(selected, delta)
    val target = jalaliMonthWindow(targetFirst)
    return target.firstDay.plusDays(
        minOf(selectedDay, DateUtils.jalaliDaysInMonth(target.year, target.month)).toLong() - 1L,
    )
}
