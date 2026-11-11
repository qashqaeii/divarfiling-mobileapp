package ir.divarfiling.mobile.feature.contracts

/**
 * The backend returns stable English workflow keys; UI never shows these raw
 * values to Persian-speaking estate agents.
 */
internal fun localizedContractStep(key: String): String = when (key.trim().lowercase()) {
    "type", "contract_type", "selection" -> "انتخاب نوع قرارداد"
    "parties" -> "مشخصات طرفین قرارداد"
    "property" -> "اطلاعات ملک"
    "financial", "finance" -> "مبالغ و شرایط پرداخت"
    "witnesses" -> "مشخصات شاهدان"
    "clauses" -> "بندها و توافق‌ها"
    "review" -> "بازبینی و تأیید نهایی"
    "sign", "signature", "signing" -> "امضا و تأیید طرفین"
    "handover" -> "تحویل ملک"
    "" -> "شروع تکمیل قرارداد"
    else -> key.replace('_', ' ')
}

internal fun contractListTitle(typeLabel: String, title: String, propertyTitle: String): String {
    val cleaned = title.trim()
    val type = typeLabel.trim()
    val defaultTitle = cleaned == type ||
        cleaned == "قرارداد $type" ||
        cleaned == "قراردادِ $type"
    return when {
        cleaned.isNotBlank() && !defaultTitle -> cleaned
        propertyTitle.isNotBlank() && propertyTitle.trim() != type -> propertyTitle.trim()
        else -> type.ifBlank { "قرارداد" }
    }
}
