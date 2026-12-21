package ir.divarfiling.mobile.core.design.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

enum class DfDateTimePickerMode { Date, Time, Both }

data class DfDateTimePreset(
    val id: String,
    val label: String,
    val millisProvider: () -> Long,
)

object DfDateTimePresets {
    fun defaultShortcuts(zone: ZoneId = ZoneId.systemDefault()): List<DfDateTimePreset> {
        val keepTime: (LocalDate) -> Long = { date ->
            val now = Instant.now().atZone(zone)
            date.atTime(now.hour, now.minute).atZone(zone).toInstant().toEpochMilli()
        }
        return listOf(
            DfDateTimePreset("today", "امروز") {
                keepTime(LocalDate.now(zone))
            },
            DfDateTimePreset("tomorrow", "فردا") {
                keepTime(LocalDate.now(zone).plusDays(1))
            },
            DfDateTimePreset("in3days", "۳ روز دیگر") {
                keepTime(LocalDate.now(zone).plusDays(3))
            },
            DfDateTimePreset("week", "۱ هفته") {
                keepTime(LocalDate.now(zone).plusDays(7))
            },
        )
    }

    fun occupancyDateShortcuts(zone: ZoneId = ZoneId.systemDefault()): List<DfDateTimePreset> {
        val startOf: (LocalDate) -> Long = { date ->
            date.atStartOfDay(zone).toInstant().toEpochMilli()
        }
        return listOf(
            DfDateTimePreset("today", "امروز") { startOf(LocalDate.now(zone)) },
            DfDateTimePreset("tomorrow", "فردا") { startOf(LocalDate.now(zone).plusDays(1)) },
            DfDateTimePreset("week", "۱ هفته دیگر") { startOf(LocalDate.now(zone).plusDays(7)) },
            DfDateTimePreset("month", "۱ ماه دیگر") { startOf(LocalDate.now(zone).plusMonths(1)) },
        )
    }

    fun leaseDeadlineShortcuts(zone: ZoneId = ZoneId.systemDefault()): List<DfDateTimePreset> {
        val startOf: (LocalDate) -> Long = { date ->
            date.atStartOfDay(zone).toInstant().toEpochMilli()
        }
        val today = LocalDate.now(zone)
        return listOf(
            DfDateTimePreset("month", "۱ ماه") { startOf(today.plusMonths(1)) },
            DfDateTimePreset("quarter", "۳ ماه") { startOf(today.plusMonths(3)) },
            DfDateTimePreset("half", "۶ ماه") { startOf(today.plusMonths(6)) },
            DfDateTimePreset("year", "۱ سال") { startOf(today.plusYears(1)) },
        )
    }
}

/**
 * انتخاب تاریخ و ساعت شمسی بدون اسکرول تو در تو.
 * Material TimePicker عمداً استفاده نمی‌شود چون داخل BottomSheet اسکرول‌پذیر crash می‌دهد.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DfDateTimeSelector(
    millis: Long,
    onChange: (Long) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    allowClear: Boolean = false,
    onClear: (() -> Unit)? = null,
    presets: List<DfDateTimePreset> = DfDateTimePresets.defaultShortcuts(),
    dateLabel: String = "تاریخ",
    timeLabel: String = "ساعت",
) {
    var pickerMode by remember { mutableStateOf<DfDateTimePickerMode?>(null) }
    val zone = ZoneId.systemDefault()
    val dateText = DateUtils.formatJalaliDateFromMillis(millis, zone)
    val timeText = DateUtils.formatTimeFromMillis(millis, zone)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            Surface(
                onClick = { if (enabled) pickerMode = DfDateTimePickerMode.Date },
                enabled = enabled,
                modifier = Modifier.weight(1f).heightIn(min = 56.dp),
                shape = AppShapes.CardSmall,
                border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
                color = DfThemeColors.surfaceVariant().copy(alpha = 0.45f),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = AppSpacing.sm, vertical = AppSpacing.sm),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(DfIcons.Calendar, null, modifier = Modifier.size(16.dp), tint = DfThemeColors.textSecondary())
                        Text(dateLabel, style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                    }
                    Text(
                        dateText,
                        style = AppTypography.bodyDescription,
                        fontWeight = FontWeight.SemiBold,
                        color = DfThemeColors.textPrimary(),
                    )
                }
            }
            Surface(
                onClick = { if (enabled) pickerMode = DfDateTimePickerMode.Time },
                enabled = enabled,
                modifier = Modifier.weight(1f).heightIn(min = 56.dp),
                shape = AppShapes.CardSmall,
                border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
                color = DfThemeColors.surfaceVariant().copy(alpha = 0.45f),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = AppSpacing.sm, vertical = AppSpacing.sm),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(DfIcons.Clock, null, modifier = Modifier.size(16.dp), tint = DfThemeColors.textSecondary())
                        Text(timeLabel, style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                    }
                    Text(
                        timeText,
                        style = AppTypography.bodyDescription,
                        fontWeight = FontWeight.SemiBold,
                        color = DfThemeColors.textPrimary(),
                    )
                }
            }
        }
        if (presets.isNotEmpty() || (allowClear && onClear != null)) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                presets.forEach { preset ->
                    FilterChip(
                        selected = false,
                        onClick = { if (enabled) onChange(preset.millisProvider()) },
                        enabled = enabled,
                        label = { Text(preset.label, style = AppTypography.labelSmall) },
                        shape = RoundedCornerShape(999.dp),
                    )
                }
                if (allowClear && onClear != null) {
                    FilterChip(
                        selected = false,
                        onClick = { if (enabled) onClear() },
                        enabled = enabled,
                        label = { Text("پاک کردن", style = AppTypography.labelSmall) },
                        shape = RoundedCornerShape(999.dp),
                    )
                }
            }
        }
    }

    pickerMode?.let { mode ->
        DfDateTimePickerDialog(
            millis = millis,
            mode = mode,
            onConfirm = {
                onChange(it)
                pickerMode = null
            },
            onDismiss = { pickerMode = null },
        )
    }
}

/**
 * فیلد تاریخ شمسی اختیاری برای فرم‌ها — بدون ساعت.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DfJalaliDateField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "تاریخ",
    placeholder: String = "انتخاب از تقویم شمسی",
    hint: String? = null,
    enabled: Boolean = true,
    allowClear: Boolean = true,
    presets: List<DfDateTimePreset> = DfDateTimePresets.occupancyDateShortcuts(),
) {
    var showPicker by remember { mutableStateOf(false) }
    val zone = ZoneId.systemDefault()
    val display = DateUtils.formatJalaliDate(value).orEmpty()
    val selectedMillis = DateUtils.parseJalaliDateToMillis(value, zone)
        ?: System.currentTimeMillis()

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
    ) {
        Surface(
            onClick = { if (enabled) showPicker = true },
            enabled = enabled,
            modifier = Modifier.fillMaxWidth(),
            shape = AppShapes.Chip,
            color = DfThemeColors.surfaceVariant().copy(alpha = 0.45f),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AppSpacing.md, vertical = AppSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            ) {
                Icon(
                    imageVector = DfIcons.Calendar,
                    contentDescription = null,
                    tint = DfThemeColors.textSecondary(),
                    modifier = Modifier.size(18.dp),
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(label, style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                    Text(
                        text = display.ifBlank { placeholder },
                        style = AppTypography.bodyDescription,
                        fontWeight = if (display.isBlank()) FontWeight.Medium else FontWeight.SemiBold,
                        color = if (display.isBlank()) DfThemeColors.textSecondary() else DfThemeColors.textPrimary(),
                    )
                }
            }
        }
        if (!hint.isNullOrBlank()) {
            Text(hint, style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
        }
        if (presets.isNotEmpty() || (allowClear && display.isNotBlank())) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                presets.forEach { preset ->
                    FilterChip(
                        selected = false,
                        onClick = {
                            if (enabled) {
                                onValueChange(DateUtils.formatJalaliDateFromMillis(preset.millisProvider(), zone))
                            }
                        },
                        enabled = enabled,
                        label = { Text(preset.label, style = AppTypography.labelSmall) },
                        shape = RoundedCornerShape(999.dp),
                    )
                }
                if (allowClear && display.isNotBlank()) {
                    FilterChip(
                        selected = false,
                        onClick = { if (enabled) onValueChange("") },
                        enabled = enabled,
                        label = { Text("پاک کردن", style = AppTypography.labelSmall) },
                        shape = RoundedCornerShape(999.dp),
                    )
                }
            }
        }
    }

    if (showPicker) {
        DfDateTimePickerDialog(
            millis = selectedMillis,
            mode = DfDateTimePickerMode.Date,
            onConfirm = {
                onValueChange(DateUtils.formatJalaliDateFromMillis(it, zone))
                showPicker = false
            },
            onDismiss = { showPicker = false },
        )
    }
}

/**
 * فیلد تاریخ و ساعت شمسی اختیاری — مقدار ذخیره‌شده لاتین است (`1404/06/15 18:00`).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DfJalaliDateTimeField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "تاریخ و ساعت",
    placeholder: String = "انتخاب از تقویم شمسی",
    enabled: Boolean = true,
    allowClear: Boolean = true,
    presets: List<DfDateTimePreset> = DfDateTimePresets.defaultShortcuts(),
) {
    val zone = ZoneId.systemDefault()
    val selectedMillis = DateUtils.parseJalaliDateTimeToMillis(value, zone)
        ?: System.currentTimeMillis()
    val display = DateUtils.formatJalaliDateTime(value)
        ?: DateUtils.formatJalaliDate(value).orEmpty()

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
    ) {
        if (display.isBlank()) {
            Surface(
                onClick = {
                    if (enabled) {
                        onValueChange(DateUtils.formatJalaliDateTimeLatinFromMillis(selectedMillis, zone))
                    }
                },
                enabled = enabled,
                modifier = Modifier.fillMaxWidth(),
                shape = AppShapes.Chip,
                color = DfThemeColors.surfaceVariant().copy(alpha = 0.45f),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = AppSpacing.md, vertical = AppSpacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                ) {
                    Icon(
                        imageVector = DfIcons.Clock,
                        contentDescription = null,
                        tint = DfThemeColors.textSecondary(),
                        modifier = Modifier.size(18.dp),
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(label, style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                        Text(
                            text = placeholder,
                            style = AppTypography.bodyDescription,
                            fontWeight = FontWeight.Medium,
                            color = DfThemeColors.textSecondary(),
                        )
                    }
                }
            }
        } else {
            Text(label, style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
            DfDateTimeSelector(
                millis = selectedMillis,
                onChange = { onValueChange(DateUtils.formatJalaliDateTimeLatinFromMillis(it, zone)) },
                enabled = enabled,
                allowClear = allowClear,
                onClear = { onValueChange("") },
                presets = presets,
            )
        }
        if (display.isBlank() && presets.isNotEmpty()) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                presets.forEach { preset ->
                    FilterChip(
                        selected = false,
                        onClick = {
                            if (enabled) {
                                onValueChange(
                                    DateUtils.formatJalaliDateTimeLatinFromMillis(preset.millisProvider(), zone),
                                )
                            }
                        },
                        enabled = enabled,
                        label = { Text(preset.label, style = AppTypography.labelSmall) },
                        shape = RoundedCornerShape(999.dp),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DfDateTimePickerDialog(
    millis: Long,
    mode: DfDateTimePickerMode,
    onConfirm: (Long) -> Unit,
    onDismiss: () -> Unit,
) {
    val zone = ZoneId.systemDefault()
    val (initJy, initJm, initJd) = DateUtils.millisToJalali(millis, zone)
    val local = Instant.ofEpochMilli(millis).atZone(zone).toLocalDateTime()
    var jalaliYear by remember(millis) { mutableIntStateOf(initJy) }
    var jalaliMonth by remember(millis) { mutableIntStateOf(initJm) }
    var jalaliDay by remember(millis) { mutableIntStateOf(initJd) }
    var hour by remember(millis) { mutableIntStateOf(local.hour) }
    var minute by remember(millis) { mutableIntStateOf(local.minute) }

    val title = when (mode) {
        DfDateTimePickerMode.Date -> "انتخاب تاریخ شمسی"
        DfDateTimePickerMode.Time -> "انتخاب ساعت"
        DfDateTimePickerMode.Both -> "انتخاب تاریخ و ساعت"
    }
    val previewMillis = DateUtils.jalaliDateTimeToMillis(
        jalaliYear, jalaliMonth, jalaliDay.coerceIn(1, DateUtils.jalaliDaysInMonth(jalaliYear, jalaliMonth)),
        hour, minute, zone,
    )

    DfModalBottomSheet(onDismissRequest = onDismiss) {
        DfSheetScaffold(
            title = title,
            icon = if (mode == DfDateTimePickerMode.Time) DfIcons.Clock else DfIcons.Calendar,
            onClose = onDismiss,
            compactContent = true,
            bodyHeightFraction = if (mode == DfDateTimePickerMode.Time) 0.42f else if (mode == DfDateTimePickerMode.Date) 0.64f else 0.78f,
            footer = {
                DfSheetActions(
                    primaryText = "تأیید",
                    onPrimary = { onConfirm(previewMillis) },
                    onSecondary = onDismiss,
                )
            },
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            ) {
                Surface(
                    shape = AppShapes.CardSmall,
                    color = DfThemeColors.surfaceVariant().copy(alpha = 0.45f),
                    border = null,
                ) {
                    Text(
                        text = "انتخاب‌شده: " + when (mode) {
                            DfDateTimePickerMode.Date -> DateUtils.formatJalaliDateFromMillis(previewMillis, zone)
                            DfDateTimePickerMode.Time -> DateUtils.formatTimeFromMillis(previewMillis, zone)
                            DfDateTimePickerMode.Both -> DateUtils.formatJalaliDateTimeFromMillis(previewMillis, zone)
                        },
                        style = AppTypography.bodyDescription,
                        fontWeight = FontWeight.SemiBold,
                        color = DfThemeColors.textPrimary(),
                        modifier = Modifier.fillMaxWidth().padding(AppSpacing.sm),
                        textAlign = TextAlign.Center,
                    )
                }
                if (mode != DfDateTimePickerMode.Time) {
                    DfJalaliDateFields(
                        year = jalaliYear,
                        month = jalaliMonth,
                        day = jalaliDay,
                        onYearChange = { year ->
                            jalaliYear = year
                            jalaliDay = jalaliDay.coerceAtMost(DateUtils.jalaliDaysInMonth(year, jalaliMonth))
                        },
                        onMonthChange = { month ->
                            jalaliMonth = month
                            val maxDay = DateUtils.jalaliDaysInMonth(jalaliYear, month)
                            if (jalaliDay > maxDay) jalaliDay = maxDay
                        },
                        onDayChange = { jalaliDay = it },
                    )
                }
                if (mode != DfDateTimePickerMode.Date) {
                    DfClockFields(
                        hour = hour,
                        minute = minute,
                        onHourChange = { hour = it },
                        onMinuteChange = { minute = it },
                    )
                }
            }
        }
    }
}

@Composable
internal fun DfJalaliDateFields(
    year: Int,
    month: Int,
    day: Int,
    onYearChange: (Int) -> Unit,
    onMonthChange: (Int) -> Unit,
    onDayChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val currentJy = DateUtils.millisToJalali(System.currentTimeMillis()).first
    val yearOptions = (minOf(currentJy - 1, year - 1)..maxOf(currentJy + 5, year + 1)).map {
        DateUtils.toPersianDigits(it.toString())
    }
    val monthOptions = DateUtils.jalaliMonthNames
    val maxDay = DateUtils.jalaliDaysInMonth(year, month)
    val dayOptions = (1..maxDay).map { DateUtils.toPersianDigits(it.toString()) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
    ) {
        DfDropdown(
            label = "سال",
            value = DateUtils.toPersianDigits(year.toString()),
            options = yearOptions,
            enabled = true,
            onSelect = { selected -> parsePersianInt(selected)?.let(onYearChange) },
        )
        DfDropdown(
            label = "ماه",
            value = DateUtils.jalaliMonthName(month),
            options = monthOptions,
            enabled = true,
            onSelect = { name ->
                val index = monthOptions.indexOf(name)
                if (index >= 0) onMonthChange(index + 1)
            },
        )
        DfDropdown(
            label = "روز",
            value = DateUtils.toPersianDigits(day.toString()),
            options = dayOptions,
            enabled = true,
            onSelect = { selected -> parsePersianInt(selected)?.let(onDayChange) },
        )
    }
}

@Composable
private fun DfClockFields(
    hour: Int,
    minute: Int,
    onHourChange: (Int) -> Unit,
    onMinuteChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val hourOptions = (0..23).map { DateUtils.toPersianDigits("%02d".format(it)) }
    val minuteOptions = (0..59).map { DateUtils.toPersianDigits("%02d".format(it)) }
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        verticalAlignment = Alignment.Top,
    ) {
        DfDropdown(
            label = "ساعت",
            value = DateUtils.toPersianDigits("%02d".format(hour)),
            options = hourOptions,
            enabled = true,
            onSelect = { selected -> parsePersianInt(selected)?.let { onHourChange(it.coerceIn(0, 23)) } },
            modifier = Modifier.weight(1f),
        )
        DfDropdown(
            label = "دقیقه",
            value = DateUtils.toPersianDigits("%02d".format(minute)),
            options = minuteOptions,
            enabled = true,
            onSelect = { selected -> parsePersianInt(selected)?.let { onMinuteChange(it.coerceIn(0, 59)) } },
            modifier = Modifier.weight(1f),
        )
    }
}

internal fun parsePersianInt(value: String): Int? {
    val digits = buildString {
        for (ch in value) {
            when (ch) {
                in '۰'..'۹' -> append("۰۱۲۳۴۵۶۷۸۹".indexOf(ch))
                in '0'..'9' -> append(ch - '0')
                else -> return null
            }
        }
    }
    return digits.toIntOrNull()
}

@Composable
fun DfOccupancyVacancyDateSection(
    vacancyDate: String,
    enabled: Boolean,
    onVacancyDateChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val formatted = DateUtils.formatJalaliDate(vacancyDate).orEmpty()
    var expanded by remember(formatted) { mutableStateOf(formatted.isNotBlank()) }
    val rotation by animateFloatAsState(targetValue = if (expanded) 180f else 0f, label = "occMore")

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
    ) {
        Surface(
            onClick = { expanded = !expanded },
            enabled = enabled,
            shape = AppShapes.Chip,
            color = DfThemeColors.surfaceVariant(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AppSpacing.sm, vertical = AppSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            ) {
                Icon(
                    imageVector = DfIcons.Calendar,
                    contentDescription = null,
                    tint = DfThemeColors.textSecondary(),
                    modifier = Modifier.size(16.dp),
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "موارد بیشتر",
                        style = AppTypography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = DfThemeColors.textPrimary(),
                    )
                    Text(
                        text = formatted.ifBlank { "تاریخ تخلیه اختیاری — تقویم شمسی" },
                        style = AppTypography.labelSmall,
                        color = if (formatted.isBlank()) DfThemeColors.textSecondary() else DfThemeColors.primary(),
                    )
                }
                Icon(
                    imageVector = DfIcons.ChevronDown,
                    contentDescription = if (expanded) "بستن" else "باز کردن",
                    tint = DfThemeColors.textSecondary(),
                    modifier = Modifier
                        .size(18.dp)
                        .rotate(rotation),
                )
            }
        }
        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut(),
        ) {
            DfJalaliDateField(
                value = vacancyDate,
                onValueChange = onVacancyDateChange,
                label = "تاریخ تخلیه",
                placeholder = "انتخاب از تقویم شمسی",
                hint = "اختیاری — زمان آماده‌تحویل یا پایان سکونت فعلی",
                enabled = enabled,
            )
        }
    }
}
