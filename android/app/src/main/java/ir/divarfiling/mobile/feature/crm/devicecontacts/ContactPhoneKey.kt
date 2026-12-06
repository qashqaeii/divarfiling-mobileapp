package ir.divarfiling.mobile.feature.crm.devicecontacts

/** Conservative identity key; never match by name or by trailing digits. */
internal fun contactPhoneKey(raw: String?): String? {
    val value = raw.orEmpty().trim()
        .map { ch -> Character.digit(ch, 10).takeIf { it >= 0 }?.let { ('0'.code + it).toChar() } ?: ch }
        .joinToString("")
        .filterNot { it.isWhitespace() || it in "-().\u200e\u200f\u200c" }
    if (!value.matches(Regex("\\+?[0-9]{7,15}"))) return null
    val international = if (value.startsWith("00")) "+" + value.drop(2) else value
    return when {
        international.matches(Regex("09[0-9]{9}")) -> "+98" + international.drop(1)
        international.matches(Regex("9[0-9]{9}")) -> "+98" + international
        international.matches(Regex("989[0-9]{9}")) -> "+" + international
        international.matches(Regex("\\+98[0-9]{10}")) -> international
        international.matches(Regex("0[1-8][0-9]{9}")) -> "+98" + international.drop(1)
        else -> international
    }
}
