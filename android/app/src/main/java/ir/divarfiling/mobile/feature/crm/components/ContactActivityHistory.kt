package ir.divarfiling.mobile.feature.crm.components

import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.network.ActivityDto
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId

/** Presentation-only classification; the server's activity type and content stay unchanged. */
internal enum class ActivityHistoryKind(val label: String) {
    ALL("همه"), CALL("تماس"), MESSAGE("پیام‌ها"), NOTE("یادداشت"),
    FOLLOW_UP("پیگیری"), VISIT("بازدید و جلسه"), FILE("فایل و ملک"),
    STATUS("وضعیت"), OTHER("سایر"),
}

internal data class HistoryEntry(
    val activity: ActivityDto,
    val kind: ActivityHistoryKind,
    val day: LocalDate?,
    val instant: Instant?,
    val timeLabel: String?,
)

internal data class HistoryDay(val day: LocalDate?, val entries: List<HistoryEntry>)

internal object ContactActivityHistory {
    fun kind(activity: ActivityDto): ActivityHistoryKind {
        // Prefer explicit category, then title. Never classify from private note contents.
        val candidates = listOf(activity.activityTypeLabel, activity.activityType, activity.title)
            .mapNotNull { it?.trim()?.lowercase()?.replace('ي', 'ی')?.replace('ك', 'ک')?.replace('‌', ' ') }
        for (candidate in candidates) {
            val kind = when {
                candidate.contains("ارسال فایل") || candidate.contains("پیشنهاد ملک") ||
                    candidate.contains("فایل") || candidate.contains("املاک") ||
                    candidate in setOf("send_file", "listing", "property", "suggestion") -> ActivityHistoryKind.FILE
                candidate.contains("تماس") || candidate in setOf("call", "phone", "phone_call") -> ActivityHistoryKind.CALL
                listOf("پیام", "واتساپ", "تلگرام", "روبیکا", "ایتا", "سروش", "بله", "اینستاگرام", "ایمیل")
                    .any { candidate.contains(it) } ||
                    candidate in setOf("message", "sms", "whatsapp", "telegram", "rubika", "eitaa", "soroush", "bale", "email") ->
                    ActivityHistoryKind.MESSAGE
                candidate.contains("یادداشت") || candidate == "note" -> ActivityHistoryKind.NOTE
                candidate.contains("بازدید") || candidate.contains("جلسه") || candidate in setOf("visit", "meeting") ->
                    ActivityHistoryKind.VISIT
                candidate.contains("وضعیت") || candidate in setOf("status", "status_change") -> ActivityHistoryKind.STATUS
                candidate.contains("پیگیری") || candidate.contains("یادآور") || candidate in setOf("follow_up", "followup", "reminder") ->
                    ActivityHistoryKind.FOLLOW_UP
                else -> null
            }
            if (kind != null) return kind
        }
        return ActivityHistoryKind.OTHER
    }

    fun entries(activities: List<ActivityDto>, zone: ZoneId = ZoneId.systemDefault()): List<HistoryEntry> =
        activities.map { activity ->
            val raw = DateUtils.fromPersianDigits(activity.createdAt.orEmpty().trim())
            val timestamp = raw.replace(' ', 'T')
            val instant = runCatching { Instant.parse(timestamp) }.getOrNull()
                ?: runCatching { OffsetDateTime.parse(timestamp).toInstant() }.getOrNull()
                ?: runCatching { LocalDateTime.parse(timestamp).atZone(zone).toInstant() }.getOrNull()
            val dateOnly = runCatching { LocalDate.parse(raw) }.getOrNull()
            val isJalali = raw.matches(Regex("1[34]\\d{2}[-/]\\d{1,2}[-/]\\d{1,2}(?: [0-2]?\\d:[0-5]\\d)?"))
            val jalaliInstant = if (isJalali) {
                DateUtils.parseJalaliDateTimeToMillis(raw, zone)?.let(Instant::ofEpochMilli)
            } else null
            val hasTime = instant != null || (jalaliInstant != null && ':' in raw)
            val resolved = instant ?: jalaliInstant
            val day = resolved?.atZone(zone)?.toLocalDate() ?: dateOnly
            HistoryEntry(
                activity = activity,
                kind = kind(activity),
                day = day,
                instant = if (hasTime) resolved else null,
                timeLabel = resolved?.takeIf { hasTime }?.let { DateUtils.formatTimeFromMillis(it.toEpochMilli(), zone) },
            )
        }.sortedWith(compareByDescending<HistoryEntry> { it.day }.thenByDescending { it.instant })

    fun groups(entries: List<HistoryEntry>, selected: ActivityHistoryKind, limit: Int = Int.MAX_VALUE): List<HistoryDay> =
        entries.asSequence()
            .filter { selected == ActivityHistoryKind.ALL || it.kind == selected }
            .take(limit.coerceAtLeast(0))
            .groupBy { it.day }
            .map { (day, rows) -> HistoryDay(day, rows) }

    fun dayLabel(day: LocalDate?, today: LocalDate = LocalDate.now()): String {
        if (day == null) return "تاریخ نامشخص"
        val (year, month, date) = DateUtils.gregorianToJalali(day.year, day.monthValue, day.dayOfMonth)
        val jalali = DateUtils.toPersianDigits("${date} ${DateUtils.jalaliMonthName(month)} $year")
        return when (day) {
            today -> "امروز · $jalali"
            today.minusDays(1) -> "دیروز · $jalali"
            else -> jalali
        }
    }
}
