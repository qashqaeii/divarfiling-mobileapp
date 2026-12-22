package ir.divarfiling.mobile.core.design

object FormatUtils {

    fun formatPriceToman(value: Long): String =
        "${formatGroupedNumber(value)} تومان"

    fun formatGroupedNumber(value: Long): String =
        "%,d".format(value).replace(',', '٬')

    /** Live money input: Persian digits and a visible 3-digit separator.
     * The underlying form state remains an unformatted numeric String for the API.
     * This uses the user's preferred Persian separator (٫), not a decimal fraction.
     */
    fun formatGroupedInput(raw: String): String {
        val value = parseLocalizedLong(raw) ?: return ""
        val digits = value.toString()
        return digits.reversed().chunked(3).joinToString("٫")
            .reversed()
            .map { digit -> if (digit in '0'..'9') ('۰'.code + digit.code - '0'.code).toChar() else digit }
            .joinToString("")
    }

    fun formatPriceShort(value: Long): String {
        return when {
            value >= 1_000_000_000 -> "${value / 1_000_000_000} میلیارد"
            value >= 1_000_000 -> "${value / 1_000_000} میلیون"
            else -> formatPriceToman(value)
        }
    }

    fun formatArea(area: Int?): String =
        area?.let { "$it متر" } ?: "—"

    fun formatRooms(rooms: Int?): String =
        rooms?.let { if (it == 0) "بدون اتاق" else "$it خواب" } ?: "—"

    /** One-to-one normalization; keeps text offsets, signs and leading zeros intact. */
    fun normalizeLocalizedDigits(raw: String, decimal: Boolean = false): String =
        raw.map { ch ->
            when (ch) {
                in '۰'..'۹' -> '0' + (ch - '۰')
                in '٠'..'٩' -> '0' + (ch - '٠')
                '٫' -> if (decimal) '.' else ch
                else -> ch
            }
        }.joinToString("")

    fun parseLocalizedDecimal(raw: String): Double? =
        normalizeLocalizedDigits(raw.trim(), decimal = true).replace(',', '.')
            .toDoubleOrNull()?.takeIf { it.isFinite() }

    /** Reject out-of-range values before narrowing a preference/filter to Int. */
    fun parseLocalizedInt(raw: String): Int? =
        parseLocalizedLong(raw)?.takeIf { it <= Int.MAX_VALUE }?.toInt()

    /** Parses money/area inputs that may use Persian (۰-۹) or Arabic (٠-٩) digits. */
    fun parseLocalizedLong(raw: String): Long? {
        val digits = buildString {
            raw.forEach { ch ->
                when (ch) {
                    in '0'..'9' -> append(ch)
                    in '۰'..'۹' -> append(ch - '۰')
                    in '٠'..'٩' -> append(ch - '٠')
                }
            }
        }
        return digits.takeIf { it.isNotEmpty() }?.toLongOrNull()
    }
}
