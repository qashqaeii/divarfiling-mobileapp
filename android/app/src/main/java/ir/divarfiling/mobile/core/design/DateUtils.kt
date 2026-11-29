package ir.divarfiling.mobile.core.design

import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

object DateUtils {

    private val jalaliDatePattern = Regex("""^1[34]\d{2}/\d{2}/\d{2}$""")
    private val jalaliDateFlexible = Regex("""^(1[34]\d{2})/(\d{1,2})/(\d{1,2})$""")
    private val jalaliDateTimeFlexible = Regex("""^(1[34]\d{2})/(\d{1,2})/(\d{1,2})(?:\s+(\d{1,2}):(\d{2}))?$""")
    private val isoDatePrefix = Regex("""^\d{4}-\d{2}-\d{2}""")

    fun fromPersianDigits(input: String): String = buildString(input.length) {
        input.forEach { ch ->
            append(
                when (ch) {
                    in '۰'..'۹' -> '0' + (ch - '۰')
                    else -> ch
                },
            )
        }
    }

    fun formatJalaliDate(value: String?): String? {
        val trimmed = value?.trim().orEmpty()
        if (trimmed.isBlank()) return null
        val latin = fromPersianDigits(trimmed)
        if (jalaliDatePattern.matches(latin) || jalaliDateFlexible.matches(latin)) {
            return normalizeJalaliYmd(latin)?.let(::toPersianDigits)
        }
        val datePart = when {
            latin.length >= 10 && isoDatePrefix.containsMatchIn(latin) -> latin.take(10)
            else -> return null
        }
        return parseGregorianDate(datePart)?.let { (y, m, d) ->
            val (jy, jm, jd) = gregorianToJalali(y, m, d)
            toPersianDigits(formatJalali(jy, jm, jd))
        }
    }

    fun formatJalaliDateTime(value: String?): String? {
        val trimmed = value?.trim().orEmpty()
        if (trimmed.isBlank()) return null
        return runCatching {
            val zoned = Instant.parse(trimmed).atZone(ZoneId.systemDefault())
            val (jy, jm, jd) = gregorianToJalali(
                zoned.year,
                zoned.monthValue,
                zoned.dayOfMonth,
            )
            val date = toPersianDigits(formatJalali(jy, jm, jd))
            val time = toPersianDigits(
                "%02d:%02d".format(zoned.hour, zoned.minute),
            )
            "$date $time"
        }.getOrElse {
            parseJalaliDateTimeToMillis(trimmed)?.let { formatJalaliDateTimeFromMillis(it) }
                ?: formatJalaliDate(trimmed)?.let { date ->
                    val timePart = fromPersianDigits(trimmed.drop(11).take(5))
                    if (timePart.matches(Regex("""\d{2}:\d{2}"""))) {
                        "$date ${toPersianDigits(timePart)}"
                    } else {
                        date
                    }
                }
        }
    }

    fun formatForDisplay(value: String?): String =
        formatJalaliDateTime(value) ?: formatJalaliDate(value) ?: "—"

    fun formatRelativeFa(value: String?): String {
        val formatted = formatForDisplay(value)
        return if (formatted == "—") "اخیراً" else formatted
    }

    /** زمان نسبی آینده: «۱۲ دقیقه دیگر»، «۲ ساعت دیگر»، «فردا» */
    fun formatRelativeTimeUntil(value: String?): String? {
        if (value.isNullOrBlank()) return null
        val zone = ZoneId.systemDefault()
        val now = Instant.now()
        val then = parseToInstant(value, zone) ?: return null
        if (!then.isAfter(now)) return null

        val zonedNow = now.atZone(zone)
        val zonedThen = then.atZone(zone)
        val daysBetween = ChronoUnit.DAYS.between(zonedNow.toLocalDate(), zonedThen.toLocalDate())

        when {
            daysBetween >= 30 -> return formatJalaliDateTime(value) ?: formatJalaliDate(value)
            daysBetween >= 2 -> return "${toPersianDigits(daysBetween.toString())} روز دیگر"
            daysBetween == 1L -> return "فردا"
        }

        val duration = Duration.between(now, then)
        val minutes = duration.toMinutes()
        val hours = duration.toHours()
        return when {
            minutes < 1 -> "به‌زودی"
            minutes < 60 -> "${toPersianDigits(minutes.toString())} دقیقه دیگر"
            else -> "${toPersianDigits(hours.toString())} ساعت دیگر"
        }
    }

    /** زمان نسبی گذشته: «۱ دقیقه پیش»، «۸ ساعت پیش»، «دیروز»، «۲۰ روز پیش» */
    fun formatRelativeTimeAgo(value: String?): String {
        if (value.isNullOrBlank()) return "اخیراً"
        val zone = ZoneId.systemDefault()
        val now = Instant.now()
        val then = parseToInstant(value, zone) ?: return "اخیراً"
        if (then.isAfter(now)) return "همین الان"

        val zonedNow = now.atZone(zone)
        val zonedThen = then.atZone(zone)
        val daysBetween = ChronoUnit.DAYS.between(zonedThen.toLocalDate(), zonedNow.toLocalDate())

        when {
            daysBetween >= 30 -> return formatJalaliDate(value) ?: "—"
            daysBetween >= 2 -> return "${toPersianDigits(daysBetween.toString())} روز پیش"
            daysBetween == 1L -> return "دیروز"
        }

        val duration = Duration.between(then, now)
        val minutes = duration.toMinutes()
        val hours = duration.toHours()
        return when {
            minutes < 1 -> "لحظاتی پیش"
            minutes < 60 -> "${toPersianDigits(minutes.toString())} دقیقه پیش"
            else -> "${toPersianDigits(hours.toString())} ساعت پیش"
        }
    }

    /** Elapsed time for source checks; never mistake missing or malformed data for a recent check. */
    fun formatElapsedTimeAgo(value: String?, now: Instant = Instant.now()): String? {
        val raw = value?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        val normalized = fromPersianDigits(raw).replace(' ', 'T')
        val then = runCatching { Instant.parse(normalized) }.getOrNull()
            ?: runCatching { java.time.OffsetDateTime.parse(normalized).toInstant() }.getOrNull()
            ?: return null
        val elapsed = Duration.between(then, now)
        // A small device/server clock discrepancy is harmless; a future check is not confirmed.
        if (elapsed.isNegative && elapsed.abs() > Duration.ofMinutes(1)) return null
        return when {
            elapsed.toMinutes() < 1 -> "چند لحظه پیش"
            elapsed.toHours() < 1 -> "${toPersianDigits(elapsed.toMinutes().toString())} دقیقه قبل"
            elapsed.toDays() < 1 -> "${toPersianDigits(elapsed.toHours().toString())} ساعت قبل"
            else -> "${toPersianDigits(elapsed.toDays().toString())} روز قبل"
        }
    }

    fun isOverdue(value: String?): Boolean {
        if (value.isNullOrBlank()) return false
        val then = parseToInstant(value, ZoneId.systemDefault()) ?: return false
        return then.isBefore(Instant.now())
    }

    fun parseInstantMillis(value: String?): Long? {
        if (value.isNullOrBlank()) return null
        return parseToInstant(value, ZoneId.systemDefault())?.toEpochMilli()
    }

    fun daysUntilExpiry(value: String?): Int? {
        if (value.isNullOrBlank()) return null
        val zone = ZoneId.systemDefault()
        val now = Instant.now()
        val expiry = parseToInstant(value, zone) ?: return null
        val days = ChronoUnit.DAYS.between(now.atZone(zone).toLocalDate(), expiry.atZone(zone).toLocalDate())
        return days.toInt()
    }

    private fun parseToInstant(value: String, zone: ZoneId): Instant? {
        val trimmed = value.trim()
        return runCatching { Instant.parse(trimmed) }.getOrNull()
            ?: runCatching {
                LocalDateTime.parse(trimmed, DateTimeFormatter.ISO_LOCAL_DATE_TIME)
                    .atZone(zone)
                    .toInstant()
            }.getOrNull()
            ?: runCatching {
                LocalDate.parse(trimmed.take(10), DateTimeFormatter.ISO_LOCAL_DATE)
                    .atStartOfDay(zone)
                    .toInstant()
            }.getOrNull()
    }

    fun todayJalaliLabel(): String {
        val now = LocalDate.now()
        val (jy, jm, jd) = gregorianToJalali(now.year, now.monthValue, now.dayOfMonth)
        return toPersianDigits(formatJalali(jy, jm, jd))
    }

    fun formatJalali(year: Int, month: Int, day: Int): String =
        "%04d/%02d/%02d".format(year, month, day)

    fun formatJalaliDateTimeFromMillis(
        millis: Long,
        zone: ZoneId = ZoneId.systemDefault(),
    ): String {
        val date = formatJalaliDateFromMillis(millis, zone)
        val time = formatTimeFromMillis(millis, zone)
        return "$date $time"
    }

    fun formatJalaliDateFromMillis(
        millis: Long,
        zone: ZoneId = ZoneId.systemDefault(),
    ): String {
        val zoned = Instant.ofEpochMilli(millis).atZone(zone)
        val (jy, jm, jd) = gregorianToJalali(zoned.year, zoned.monthValue, zoned.dayOfMonth)
        return toPersianDigits(formatJalali(jy, jm, jd))
    }

    fun formatTimeFromMillis(
        millis: Long,
        zone: ZoneId = ZoneId.systemDefault(),
    ): String {
        val zoned = Instant.ofEpochMilli(millis).atZone(zone)
        return toPersianDigits("%02d:%02d".format(zoned.hour, zoned.minute))
    }

    fun millisToJalali(
        millis: Long,
        zone: ZoneId = ZoneId.systemDefault(),
    ): Triple<Int, Int, Int> {
        val zoned = Instant.ofEpochMilli(millis).atZone(zone)
        return gregorianToJalali(zoned.year, zoned.monthValue, zoned.dayOfMonth)
    }

    fun jalaliDateTimeToMillis(
        jy: Int,
        jm: Int,
        jd: Int,
        hour: Int,
        minute: Int,
        zone: ZoneId = ZoneId.systemDefault(),
    ): Long {
        val (gy, gm, gd) = jalaliToGregorian(jy, jm, jd)
        return java.time.LocalDateTime.of(gy, gm, gd, hour, minute)
            .atZone(zone)
            .toInstant()
            .toEpochMilli()
    }

    fun parseJalaliDateToMillis(
        value: String?,
        zone: ZoneId = ZoneId.systemDefault(),
    ): Long? {
        val latin = fromPersianDigits(value?.trim().orEmpty())
        if (latin.isBlank()) return null
        jalaliDateFlexible.matchEntire(latin.take(10).replace('-', '/'))?.let { match ->
            val jy = match.groupValues[1].toInt()
            val jm = match.groupValues[2].toInt()
            val jd = match.groupValues[3].toInt()
            if (jm !in 1..12) return null
            val maxDay = jalaliDaysInMonth(jy, jm)
            if (jd !in 1..maxDay) return null
            return jalaliDateTimeToMillis(jy, jm, jd, 12, 0, zone)
        }
        return parseToInstant(latin, zone)?.toEpochMilli()
    }

    fun parseJalaliDateTimeToMillis(
        value: String?,
        zone: ZoneId = ZoneId.systemDefault(),
    ): Long? {
        val latin = fromPersianDigits(value?.trim().orEmpty())
        if (latin.isBlank()) return null
        jalaliDateTimeFlexible.matchEntire(latin.replace('-', '/'))?.let { match ->
            val jy = match.groupValues[1].toInt()
            val jm = match.groupValues[2].toInt()
            val jd = match.groupValues[3].toInt()
            val hour = match.groupValues[4].toIntOrNull() ?: 12
            val minute = match.groupValues[5].toIntOrNull() ?: 0
            if (jm !in 1..12) return null
            val maxDay = jalaliDaysInMonth(jy, jm)
            if (jd !in 1..maxDay) return null
            return jalaliDateTimeToMillis(
                jy,
                jm,
                jd,
                hour.coerceIn(0, 23),
                minute.coerceIn(0, 59),
                zone,
            )
        }
        return parseToInstant(latin, zone)?.toEpochMilli()
            ?: parseJalaliDateToMillis(latin, zone)
    }

    /** تبدیل تاریخ شمسی یا ISO به `YYYY-MM-DD` برای API موبایل. */
    fun jalaliDateToIso(
        value: String?,
        zone: ZoneId = ZoneId.systemDefault(),
    ): String? {
        val millis = parseJalaliDateToMillis(value, zone) ?: return null
        val zoned = Instant.ofEpochMilli(millis).atZone(zone)
        return "%04d-%02d-%02d".format(zoned.year, zoned.monthValue, zoned.dayOfMonth)
    }

    /** خروجی لاتین برای ارسال به سرور، مثلاً `1404/06/15 18:00`. */
    fun formatJalaliDateTimeLatinFromMillis(
        millis: Long,
        zone: ZoneId = ZoneId.systemDefault(),
    ): String {
        val date = fromPersianDigits(formatJalaliDateFromMillis(millis, zone))
        val time = fromPersianDigits(formatTimeFromMillis(millis, zone))
        return "$date $time"
    }

    private fun normalizeJalaliYmd(latin: String): String? {
        val match = jalaliDateFlexible.matchEntire(latin) ?: return null
        val jy = match.groupValues[1].toInt()
        val jm = match.groupValues[2].toInt()
        val jd = match.groupValues[3].toInt()
        if (jm !in 1..12) return null
        val maxDay = jalaliDaysInMonth(jy, jm)
        if (jd !in 1..maxDay) return null
        return formatJalali(jy, jm, jd)
    }

    val jalaliMonthNames = listOf(
        "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
        "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند",
    )

    fun jalaliMonthName(month: Int): String =
        jalaliMonthNames.getOrElse(month - 1) { month.toString() }

    fun jalaliDaysInMonth(jy: Int, jm: Int): Int = when {
        jm in 1..6 -> 31
        jm in 7..11 -> 30
        jm == 12 -> if (isJalaliLeapYear(jy)) 30 else 29
        else -> 30
    }

    fun isJalaliLeapYear(jy: Int): Boolean =
        jy % 33 in setOf(1, 5, 9, 13, 17, 22, 26, 30)

    fun jalaliToGregorian(jy: Int, jm: Int, jd: Int): Triple<Int, Int, Int> {
        val jDaysInMonth = intArrayOf(0, 31, 31, 31, 31, 31, 31, 30, 30, 30, 30, 30, 29)
        var jy2 = jy - 979
        var jDayNo = 365 * jy2 + (jy2 / 33) * 8 + ((jy2 % 33 + 3) / 4)
        for (i in 0 until jm - 1) {
            jDayNo += jDaysInMonth[i + 1]
        }
        jDayNo += jd - 1

        var gDayNo = jDayNo + 79
        var gy = 1600 + 400 * (gDayNo / 146097)
        gDayNo %= 146097

        var leap = true
        if (gDayNo >= 36525) {
            gDayNo--
            gy += 100 * (gDayNo / 36524)
            gDayNo %= 36524
            if (gDayNo >= 365) {
                gDayNo++
            } else {
                leap = false
            }
        }

        gy += 4 * (gDayNo / 1461)
        gDayNo %= 1461

        if (gDayNo >= 366) {
            leap = false
            gDayNo--
            gy += gDayNo / 365
            gDayNo %= 365
        }

        val gDaysInMonth = intArrayOf(0, 31, if (leap) 29 else 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31)
        var gm = 0
        while (gm < 12 && gDayNo >= gDaysInMonth[gm + 1]) {
            gDayNo -= gDaysInMonth[gm + 1]
            gm++
        }
        val gd = gDayNo + 1
        return Triple(gy, gm + 1, gd)
    }

    private fun parseGregorianDate(isoDate: String): Triple<Int, Int, Int>? =
        runCatching {
            val valid = LocalDate.parse(isoDate, DateTimeFormatter.ISO_LOCAL_DATE)
            Triple(valid.year, valid.monthValue, valid.dayOfMonth)
        }.getOrNull()

    fun gregorianToJalali(gy: Int, gm: Int, gd: Int): Triple<Int, Int, Int> {
        val gDaysInMonth = intArrayOf(0, 31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31)
        val jDaysInMonth = intArrayOf(0, 31, 31, 31, 31, 31, 31, 30, 30, 30, 30, 30, 29)

        var gy2 = gy - 1600
        var gm2 = gm - 1
        var gd2 = gd - 1

        var gDayNo = 365 * gy2 + (gy2 + 3) / 4 - (gy2 + 99) / 100 + (gy2 + 399) / 400
        for (i in 0 until gm2) {
            gDayNo += gDaysInMonth[i + 1]
        }
        if (gm2 > 1 && isGregorianLeap(gy)) gDayNo++
        gDayNo += gd2

        var jDayNo = gDayNo - 79
        val jNp = jDayNo / 12053
        jDayNo %= 12053

        var jy = 979 + 33 * jNp + 4 * (jDayNo / 1461)
        jDayNo %= 1461

        if (jDayNo >= 366) {
            jy += (jDayNo - 1) / 365
            jDayNo = (jDayNo - 1) % 365
        }

        var jm = 1
        while (jm <= 12) {
            val daysInMonth = if (jm == 12 && isJalaliLeapYear(jy)) {
                30
            } else {
                jDaysInMonth[jm]
            }
            if (jDayNo < daysInMonth) break
            jDayNo -= daysInMonth
            jm++
        }
        val jd = jDayNo + 1
        return Triple(jy, jm, jd)
    }

    private fun isGregorianLeap(year: Int): Boolean =
        year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)

    fun toPersianDigits(input: String): String =
        buildString(input.length) {
            input.forEach { ch ->
                append(
                    when (ch) {
                        in '0'..'9' -> persianDigits[ch - '0']
                        else -> ch
                    },
                )
            }
        }

    private val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
}
