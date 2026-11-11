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
