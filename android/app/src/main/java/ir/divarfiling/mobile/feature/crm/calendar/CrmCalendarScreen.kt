package ir.divarfiling.mobile.feature.crm.calendar

import ir.divarfiling.mobile.core.design.components.dfMotionReveal

import ir.divarfiling.mobile.core.design.components.DfRevealPattern

import androidx.compose.foundation.BorderStroke
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Surface
import androidx.compose.material3.Scaffold
import ir.divarfiling.mobile.core.design.components.DfSnackbarHost as SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfBadge
import ir.divarfiling.mobile.core.design.components.DfCard
import ir.divarfiling.mobile.core.design.components.DfDecorIcons
import ir.divarfiling.mobile.core.design.components.DfEmptyState
import ir.divarfiling.mobile.core.design.components.DfEmptyVariant
import ir.divarfiling.mobile.core.design.components.DfExtendedFab
import ir.divarfiling.mobile.core.design.components.DfFilterChipRow
import ir.divarfiling.mobile.core.design.components.DfFilterOption
import ir.divarfiling.mobile.core.design.components.DfHeaderSections
import ir.divarfiling.mobile.core.design.components.DfHubPageHeader
import ir.divarfiling.mobile.core.design.components.DfModalBottomSheet
import ir.divarfiling.mobile.core.design.components.DfPullRefresh
import ir.divarfiling.mobile.core.design.components.DfScreenContainerColor
import ir.divarfiling.mobile.core.design.components.DfSecondaryButton
import ir.divarfiling.mobile.core.design.components.DfStatusBanner
import ir.divarfiling.mobile.core.design.components.DfStatusTone
import ir.divarfiling.mobile.core.design.components.DfTextButton
import ir.divarfiling.mobile.core.network.ReminderDto
import ir.divarfiling.mobile.feature.crm.components.ContactReminderSheet
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CrmCalendarScreen(
    onBack: () -> Unit,
    onOpenContact: (Long) -> Unit = {},
    viewModel: CrmCalendarViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var deleteTargetId by remember { mutableStateOf<Long?>(null) }

    LaunchedEffect(state.successMessage) {
        state.successMessage?.let {
            snackbar.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    if (state.showCreateSheet) {
        DfModalBottomSheet(
            onDismissRequest = { if (!state.isSubmitting && deleteTargetId == null) viewModel.toggleCreateSheet(false) },
            dismissOnScrimOrSwipe = !state.isSubmitting && deleteTargetId == null,
        ) {
            ContactReminderSheet(
                title = state.draftTitle,
                note = state.draftNote,
                dueMillis = state.draftDueMillis,
                recurrence = state.draftRecurrence,
                isSubmitting = state.isSubmitting,
                errorMessage = state.error,
                sheetTitle = if (state.editingReminderId == null) "یادآور جدید" else "ویرایش یادآور",
                primaryText = if (state.editingReminderId == null) "ثبت یادآور" else "ذخیره تغییرات",
                onDelete = state.editingReminderId?.let { reminderId ->
                    { deleteTargetId = reminderId }
                },
                onTitleChange = viewModel::onDraftTitle,
                onNoteChange = viewModel::onDraftNote,
                onDueChange = viewModel::onDraftDue,
                onRecurrenceChange = viewModel::onDraftRecurrence,
                onDismiss = { if (!state.isSubmitting) viewModel.toggleCreateSheet(false) },
                onSubmit = viewModel::submitReminder,
            )
        }
    }

    deleteTargetId?.let { reminderId ->
        AlertDialog(
            onDismissRequest = { if (!state.isSubmitting) deleteTargetId = null },
            title = { Text("حذف یادآور", style = AppTypography.sectionTitle, color = DfThemeColors.textPrimary()) },
            text = {
                Text(
                    "این یادآور حذف می‌شود و قابل بازگردانی نیست. مطمئن هستید؟",
                    style = AppTypography.bodyDescription,
                    color = DfThemeColors.textSecondary(),
                )
            },
            confirmButton = {
                ir.divarfiling.mobile.core.design.components.DfMaterialTextButton(
                    enabled = !state.isSubmitting,
                    onClick = {
                        deleteTargetId = null
                        viewModel.deleteReminder(reminderId)
                    },
                ) {
                    Text("حذف", color = DfThemeColors.error())
                }
            },
            dismissButton = {
                ir.divarfiling.mobile.core.design.components.DfMaterialTextButton(
                    enabled = !state.isSubmitting,
                    onClick = { deleteTargetId = null },
                ) {
                    Text("انصراف", color = DfThemeColors.textSecondary())
                }
            },
            shape = AppShapes.Card,
            containerColor = DfThemeColors.surface(),
        )
    }

    Scaffold(
        containerColor = DfScreenContainerColor,
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            DfExtendedFab(
                text = "یادآور جدید",
                icon = DfIcons.Plus,
                onClick = { viewModel.toggleCreateSheet(true) },
            )
        },
    ) { padding ->
        DfPullRefresh(
            isRefreshing = state.isRefreshing,
            onRefresh = viewModel::refresh,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding)
                .statusBarsPadding(),
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = AppSpacing.fabClearance + AppSpacing.xl),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.cardGap),
            ) {
                item {
                    DfHubPageHeader(
                        title = "تقویم",
                        subtitle = "یادآورها و پیگیری‌های روزانه",
                        sectionLabel = DfHeaderSections.CRM,
                        titleIconRes = DfDecorIcons.Calendar,
                        onBack = onBack,
                    )
                }
                item {
                    CalendarViewToolbar(
                        mode = state.mode,
                        date = state.selectedDate,
                        onModeChange = viewModel::setMode,
                        onToday = { viewModel.selectDate(LocalDate.now()) },
                        modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                    )
                }
                item {
                    CalendarOverview(
                        dayCount = state.selectedDayReminders.size,
                        rangeCount = state.reminders.size,
                        isLoading = state.isLoading,
                        modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                    )
                }
                state.error?.let { error ->
                    item {
                        Column(
                            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                        ) {
                            DfStatusBanner(message = error, tone = DfStatusTone.Error)
                            DfTextButton(text = "تلاش مجدد", onClick = viewModel::refresh, compact = true)
                        }
                    }
                }
                item {
                    when (state.mode) {
                        CalendarMode.Month -> MonthGrid(
                            visibleMonth = state.visibleMonth,
                            selected = state.selectedDate,
                            counts = state.monthDayCounts,
                            onPrev = { viewModel.shiftMonth(-1) },
                            onNext = { viewModel.shiftMonth(1) },
                            onSelect = viewModel::selectDate,
                            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                        )
                        CalendarMode.Week -> WeekStrip(
                            selected = state.selectedDate,
                            counts = state.monthDayCounts,
                            onPrev = { viewModel.shiftWeek(-1) },
                            onNext = { viewModel.shiftWeek(1) },
                            onSelect = viewModel::selectDate,
                            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                        )
                        CalendarMode.Day -> DayHeader(
                            selected = state.selectedDate,
                            onPrev = { viewModel.selectDate(state.selectedDate.minusDays(1)) },
                            onNext = { viewModel.selectDate(state.selectedDate.plusDays(1)) },
                            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                        )
                    }
                }
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = AppSpacing.screenHorizontal),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "برنامه روز انتخاب‌شده",
                                style = AppTypography.sectionTitle,
                                fontWeight = FontWeight.Bold,
                                color = DfThemeColors.textPrimary(),
                            )
                            Text(
                                text = state.selectedDate.toJalaliLabel(),
                                style = AppTypography.labelSmall,
                                color = DfThemeColors.textSecondary(),
                            )
                        }
                        DfBadge(
                            text = "${DateUtils.toPersianDigits(state.selectedDayReminders.size.toString())} یادآور",
                            color = DfThemeColors.primaryContainer(),
                            textColor = DfThemeColors.onPrimaryContainer(),
                        )
                    }
                }
                if (state.isLoading && state.selectedDayReminders.isEmpty()) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(AppSpacing.xl),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = DfThemeColors.primary(),
                                strokeWidth = 2.dp,
                            )
                            Text(
                                text = "در حال دریافت یادآورها…",
                                modifier = Modifier.padding(start = AppSpacing.sm),
                                style = AppTypography.bodyDescription,
                                color = DfThemeColors.textSecondary(),
                            )
                        }
                    }
                } else if (state.error != null && state.selectedDayReminders.isEmpty()) {
                    // Error and retry are already shown above; do not claim the day is empty.
                } else if (state.selectedDayReminders.isEmpty()) {
                    item {
                        DfEmptyState(
                            title = "یادآوری برای این روز نیست",
                            subtitle = "با دکمه یادآور، یک پیگیری جدید بسازید.",
                            variant = DfEmptyVariant.Empty,
                            actionLabel = "یادآور جدید",
                            onAction = { viewModel.toggleCreateSheet(true) },
                            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                        )
                    }
                } else {
                    items(state.selectedDayReminders, key = { it.id ?: it.title }) { reminder ->
                        ReminderCard(
                            reminder = reminder,
                            onComplete = { reminder.id?.let(viewModel::completeReminder) },
                            onSnooze = { reminder.id?.let { viewModel.snoozeReminder(it) } },
                            onEdit = { viewModel.openEditReminder(reminder) },
                            onOpenContact = { id -> onOpenContact(id) },
                            busy = state.busyReminderId != null,
                            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarViewToolbar(
    mode: CalendarMode,
    date: LocalDate,
    onModeChange: (CalendarMode) -> Unit,
    onToday: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("نمای تقویم", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
            Surface(
                onClick = onToday,
                shape = AppShapes.Chip,
                color = if (date == LocalDate.now()) DfThemeColors.primaryContainer() else DfThemeColors.surface(),
                border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = AppSpacing.md, vertical = AppSpacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                ) {
                    Icon(DfIcons.RotateCcw, contentDescription = null, tint = DfThemeColors.primary(), modifier = Modifier.size(16.dp))
                    Text("امروز", style = AppTypography.labelSmall, fontWeight = FontWeight.SemiBold, color = DfThemeColors.textPrimary())
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth()
                .clip(AppShapes.CardSmall)
                .background(DfThemeColors.surfaceVariant().copy(alpha = 0.7f))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            listOf(
                CalendarMode.Day to "روز",
                CalendarMode.Week to "هفته",
                CalendarMode.Month to "ماه",
            ).forEach { (option, label) ->
                val isSelected = option == mode
                Surface(
                    onClick = { onModeChange(option) },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).semantics { this.selected = isSelected },
                    shape = AppShapes.Chip,
                    color = if (isSelected) DfThemeColors.primaryContainer() else DfThemeColors.surfaceVariant().copy(alpha = 0.1f),
                    border = if (isSelected) BorderStroke(1.dp, DfThemeColors.outlineSubtle()) else null,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            label,
                            style = AppTypography.bodyDescription,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) DfThemeColors.onPrimaryContainer() else DfThemeColors.textSecondary(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarOverview(
    dayCount: Int,
    rangeCount: Int,
    isLoading: Boolean,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = DfThemeColors.surface(),
        shape = AppShapes.CardSmall,
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = AppSpacing.md, vertical = AppSpacing.sm),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("روز انتخاب‌شده", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                Text(
                    if (isLoading) "در حال بررسی…" else "${DateUtils.toPersianDigits(dayCount.toString())} پیگیری",
                    style = AppTypography.bodyDescription,
                    fontWeight = FontWeight.Bold,
                    color = DfThemeColors.primary(),
                )
            }
            Box(modifier = Modifier.height(32.dp).width(1.dp).background(DfThemeColors.outlineSubtle()))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("در بازه فعلی", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                Text(
                    if (isLoading) "در حال دریافت…" else "${DateUtils.toPersianDigits(rangeCount.toString())} یادآور فعال",
                    style = AppTypography.bodyDescription,
                    fontWeight = FontWeight.Bold,
                    color = DfThemeColors.textPrimary(),
                )
            }
        }
    }
}

@Composable
private fun CalendarPeriodNavigation(
    title: String,
    onPrev: () -> Unit,
    onNext: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DfTextButton(text = "قبلی", onClick = onPrev, compact = true)
        Text(
            title,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center,
            style = AppTypography.bodyDescription,
            fontWeight = FontWeight.Bold,
            color = DfThemeColors.textPrimary(),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        DfTextButton(text = "بعدی", onClick = onNext, compact = true)
    }
}

@Composable
private fun MonthGrid(
    visibleMonth: LocalDate,
    selected: LocalDate,
    counts: Map<LocalDate, Int>,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onSelect: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    val month = jalaliMonthWindow(visibleMonth)
    val first = month.firstDay
    val daysInMonth = DateUtils.jalaliDaysInMonth(month.year, month.month)
    val lead = first.dayOfWeek.value % 7
    val cells = buildList<LocalDate?> {
        repeat(lead) { add(null) }
        repeat(daysInMonth) { add(first.plusDays(it.toLong())) }
    }
    DfCard(modifier = modifier.fillMaxWidth(), containerColor = DfThemeColors.surface()) {
        Column(
            modifier = Modifier.fillMaxWidth().animateContentSize(),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        ) {
            CalendarPeriodNavigation(first.toJalaliMonthTitle(), onPrev, onNext)
            Row(modifier = Modifier.fillMaxWidth()) {
                listOf("ش", "ی", "د", "س", "چ", "پ", "ج").forEach { title ->
                    Box(modifier = Modifier.weight(1f).height(28.dp), contentAlignment = Alignment.Center) {
                        Text(title, style = AppTypography.labelSmall, color = DfThemeColors.textMuted())
                    }
                }
            }
            cells.chunked(7).forEach { row ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    repeat(7) { index ->
                        val day = row.getOrNull(index)
                        if (day == null) {
                            Box(modifier = Modifier.weight(1f).height(52.dp))
                        } else {
                            CalendarDayCell(
                                day = day,
                                selected = day == selected,
                                count = counts[day] ?: 0,
                                onClick = { onSelect(day) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarDayCell(
    day: LocalDate,
    selected: Boolean,
    count: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    weekday: String? = null,
) {
    val isToday = day == LocalDate.now()
    val (_, _, jd) = DateUtils.gregorianToJalali(day.year, day.monthValue, day.dayOfMonth)
    val spoken = "${day.toJalaliLabel()}، ${if (count > 0) "$count یادآور" else "بدون یادآور"}"
    Surface(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = if (weekday == null) 52.dp else 76.dp)
            .semantics {
                contentDescription = spoken
                this.selected = selected
            },
        shape = AppShapes.Chip,
        color = if (selected) DfThemeColors.primaryContainer() else DfThemeColors.surfaceVariant().copy(alpha = 0.35f),
        border = if (isToday) BorderStroke(1.dp, DfThemeColors.primary()) else null,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            weekday?.let {
                Text(it, style = AppTypography.meta, color = DfThemeColors.textSecondary())
            }
            Text(
                DateUtils.toPersianDigits(jd.toString()),
                style = AppTypography.bodyDescription,
                fontWeight = if (selected || isToday) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) DfThemeColors.onPrimaryContainer() else DfThemeColors.textPrimary(),
            )
            if (count > 0) {
                Box(
                    modifier = Modifier.padding(top = 3.dp)
                        .size(5.dp).clip(CircleShape)
                        .background(DfThemeColors.primary()),
                )
            }
        }
    }
}

@Composable
private fun WeekStrip(
    selected: LocalDate,
    counts: Map<LocalDate, Int>,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onSelect: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    val start = selected.minusDays((selected.dayOfWeek.value % 7).toLong())
    DfCard(modifier = modifier.fillMaxWidth(), containerColor = DfThemeColors.surface()) {
        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
            CalendarPeriodNavigation(
                "${start.toJalaliLabel()} – ${start.plusDays(6).toJalaliLabel()}",
                onPrev, onNext,
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                listOf("ش", "ی", "د", "س", "چ", "پ", "ج").forEachIndexed { i, weekday ->
                    val day = start.plusDays(i.toLong())
                    CalendarDayCell(
                        day = day,
                        selected = selected == day,
                        count = counts[day] ?: 0,
                        weekday = weekday,
                        onClick = { onSelect(day) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun DayHeader(
    selected: LocalDate,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    DfCard(modifier = modifier.fillMaxWidth(), containerColor = DfThemeColors.surface()) {
        CalendarPeriodNavigation(selected.toJalaliLabel(), onPrev, onNext)
    }
}

@Composable
private fun ReminderCard(
    reminder: ReminderDto,
    onComplete: () -> Unit,
    onSnooze: () -> Unit,
    onEdit: () -> Unit,
    onOpenContact: (Long) -> Unit,
    busy: Boolean,
    modifier: Modifier = Modifier,
) {
    val overdue = reminder.dueAt?.let(::dueDate)?.isBefore(LocalDate.now()) == true
    val accent = if (overdue) DfThemeColors.error() else DfThemeColors.primary()
    Surface(
        modifier = modifier.fillMaxWidth().dfMotionReveal(DfRevealPattern.Progressive),
        shape = AppShapes.Card,
        color = DfThemeColors.surface(),
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
    ) {
        Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
            Box(modifier = Modifier.width(3.dp).fillMaxHeight().background(accent))
            Column(
                modifier = Modifier.weight(1f).padding(AppSpacing.md),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        if (overdue) "پیگیری عقب‌افتاده" else "پیگیری برنامه‌ریزی‌شده",
                        style = AppTypography.meta,
                        color = accent,
                        fontWeight = FontWeight.SemiBold,
                    )
                    reminder.dueAt?.let {
                        Text(
                            DateUtils.formatForDisplay(it),
                            style = AppTypography.labelSmall,
                            color = DfThemeColors.textSecondary(),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Text(
                    reminder.title,
                    style = AppTypography.cardTitle,
                    fontWeight = FontWeight.Bold,
                    color = DfThemeColors.textPrimary(),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (reminder.contactName.isNotBlank()) {
                    val contactId = reminder.contactId
                    if (contactId != null) {
                        Surface(
                            onClick = { onOpenContact(contactId) },
                            shape = AppShapes.Chip,
                            color = DfThemeColors.surfaceVariant().copy(alpha = 0.65f),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = AppSpacing.sm, vertical = AppSpacing.xs),
                                horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(DfIcons.User, contentDescription = null, tint = DfThemeColors.primary(), modifier = Modifier.size(16.dp))
                                Text(
                                    reminder.contactName,
                                    style = AppTypography.labelSmall,
                                    color = DfThemeColors.textPrimary(),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    } else {
                        Text(reminder.contactName, style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                    }
                }
                if (!reminder.note.isNullOrBlank()) {
                    Text(
                        reminder.note,
                        style = AppTypography.bodyDescription,
                        color = DfThemeColors.textSecondary(),
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (reminder.recurrence.isNotBlank()) {
                    DfBadge(
                        text = ReminderRecurrenceLabel(reminder.recurrence),
                        color = DfThemeColors.primaryContainer(),
                        textColor = DfThemeColors.onPrimaryContainer(),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    DfSecondaryButton(
                        text = "انجام شد",
                        onClick = onComplete,
                        enabled = !busy,
                        compact = true,
                        modifier = Modifier.weight(1f),
                    )
                    DfSecondaryButton(
                        text = "۱ ساعت بعد",
                        onClick = onSnooze,
                        enabled = !busy,
                        compact = true,
                        modifier = Modifier.weight(1f),
                    )
                    DfTextButton(text = "ویرایش", onClick = { if (!busy) onEdit() }, compact = true)
                }
            }
        }
    }
}

private fun ReminderRecurrenceLabel(value: String): String = when (value) {
    "daily" -> "تکرار روزانه"
    "weekly" -> "تکرار هفتگی"
    "biweekly" -> "تکرار دو هفته‌ای"
    "monthly" -> "تکرار ماهانه"
    else -> "یک‌بار"
}
