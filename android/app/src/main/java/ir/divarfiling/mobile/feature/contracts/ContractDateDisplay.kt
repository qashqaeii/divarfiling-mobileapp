package ir.divarfiling.mobile.feature.contracts

import ir.divarfiling.mobile.core.design.DateUtils
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * Single presentation boundary for dates shown in contracts / handover screens.
 *
 * API dates and stored values remain untouched. Date-only values never undergo
 * timezone conversion; timestamp instants are displayed in Tehran civil time.
 */
internal object ContractDateDisplay {
    private val tehran = ZoneId.of("Asia/Tehran")
    private val yearFirst = Regex("""^([0-9]{4})[-/]([0-9]{1,2})[-/]([0-9]{1,2})$""")
    private val dayFirst = Regex("""^([0-9]{1,2})[-/]([0-9]{1,2})[-/]([0-9]{4})$""")
    private val embeddedDate = Regex(
        """(?<![\p{L}\p{N}])(?:[0-9۰-۹٠-٩]{4}[-/][0-9۰-۹٠-٩]{1,2}[-/][0-9۰-۹٠-٩]{1,2}|[0-9۰-۹٠-٩]{1,2}[-/][0-9۰-۹٠-٩]{1,2}[-/][0-9۰-۹٠-٩]{4})(?![\p{L}\p{N}])"""
    )
    private val isoLocalTime = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm[:ss]")
    private val civilDateTime = Regex(
        """^([0-9]{4}[-/][0-9]{1,2}[-/][0-9]{1,2})[ T]([0-9]{1,2}):([0-9]{2})(?::[0-9]{2})?$"""
    )

    private fun latin(value: String): String = buildString(value.length) {
        for (digit in value) {
            append(when (digit) {
                in '۰'..'۹' -> '0' + (digit - '۰')
                in '٠'..'٩' -> '0' + (digit - '٠')
                else -> digit
            })
        }
    }

    /** Strict date parser: accept Jalali YYYY/MM/DD, Gregorian YYYY-MM-DD, and DD-MM-YYYY. */
    fun date(raw: String?): String? {
        val input = latin(raw?.trim().orEmpty())
        if (input.isBlank()) return null
        val ymd = yearFirst.matchEntire(input)
        val dmy = dayFirst.matchEntire(input)
        val (year, month, day) = when {
            ymd != null -> Triple(
                ymd.groupValues[1].toInt(),
                ymd.groupValues[2].toInt(),
                ymd.groupValues[3].toInt(),
            )
            dmy != null -> Triple(
                dmy.groupValues[3].toInt(),
                dmy.groupValues[2].toInt(),
                dmy.groupValues[1].toInt(),
            )
            else -> return null
        }
        return when {
            year in 1300..1499 -> {
                if (month !in 1..12 || day !in 1..DateUtils.jalaliDaysInMonth(year, month)) {
                    return null
                }
                DateUtils.toPersianDigits(DateUtils.formatJalali(year, month, day))
            }
            year in 1600..2300 -> {
                val valid = runCatching { LocalDate.of(year, month, day) }.getOrNull() ?: return null
                val (jy, jm, jd) = DateUtils.gregorianToJalali(
                    valid.year, valid.monthValue, valid.dayOfMonth
                )
                DateUtils.toPersianDigits(DateUtils.formatJalali(jy, jm, jd))
            }
            else -> null
        }
    }

    /** Convert an ISO timestamp with offset to Tehran; preserve local civil date without offset. */
    fun dateTime(raw: String?): String? {
        val input = latin(raw?.trim().orEmpty())
        if (input.isBlank()) return null
        date(input)?.let { return it }

        val instant = runCatching { Instant.parse(input) }.getOrNull()
            ?: runCatching { OffsetDateTime.parse(input).toInstant() }.getOrNull()
            ?: runCatching { OffsetDateTime.parse(input.replace(' ', 'T')).toInstant() }.getOrNull()
        if (instant == null) {
            // Civil dates from Django have no timezone: keep their calendar
            // day instead of shifting midnight to a different day.
            civilDateTime.matchEntire(input)?.let { match ->
                val formatted = date(match.groupValues[1]) ?: return null
                val hour = match.groupValues[2].toInt()
                val minute = match.groupValues[3].toInt()
                if (hour !in 0..23 || minute !in 0..59) return null
                return "$formatted، ساعت " +
                    DateUtils.toPersianDigits("%02d:%02d".format(hour, minute))
            }
        }
        val local = instant?.atZone(tehran)?.toLocalDateTime()
            ?: runCatching { LocalDateTime.parse(input) }.getOrNull()
            ?: runCatching { LocalDateTime.parse(input, isoLocalTime) }.getOrNull()
            ?: return null
        val renderedDate = date(
            "%04d-%02d-%02d".format(local.year, local.monthValue, local.dayOfMonth)
        ) ?: return null
        val clock = DateUtils.toPersianDigits("%02d:%02d".format(local.hour, local.minute))
        return "$renderedDate، ساعت $clock"
    }

    /** Only replace independently recognizable date spans in API-generated descriptions. */
    fun text(raw: String): String = embeddedDate.replace(raw) { match ->
        date(match.value) ?: match.value
    }

    /** The visible filter stays Jalali; only requests to Django use Gregorian ISO. */
    fun filterIso(raw: String?): String? {
        val value = latin(raw?.trim().orEmpty()).replace('-', '/')
        val match = yearFirst.matchEntire(value) ?: return null
        val (year, month, day) = match.groupValues.drop(1).map { it.toInt() }
        if (year !in 1300..1499 || month !in 1..12 ||
            day !in 1..DateUtils.jalaliDaysInMonth(year, month)
        ) return null
        return DateUtils.jalaliDateToIso(DateUtils.formatJalali(year, month, day))
    }
}
