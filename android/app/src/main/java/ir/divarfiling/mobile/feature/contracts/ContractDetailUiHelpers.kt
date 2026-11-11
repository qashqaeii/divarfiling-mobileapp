package ir.divarfiling.mobile.feature.contracts

import ir.divarfiling.mobile.core.design.FormatUtils
import ir.divarfiling.mobile.core.network.ContractDetailDto
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

data class LabeledValue(val label: String, val value: String)

fun financialRows(detail: ContractDetailDto): List<LabeledValue> {
    val fin = detail.financial
    if (fin.isEmpty()) return emptyList()
    val labels = mapOf(
        "toman" to "مبلغ",
        "total_price" to "مبلغ معامله",
        "deposit" to "ودیعه",
        "monthly_rent" to "اجاره ماهانه",
        "transfer_date" to "تاریخ انتقال",
        "transfer_place" to "محل انتقال",
        "lease_start" to "شروع اجاره",
        "lease_end" to "پایان اجاره",
        "delivery_date" to "تحویل",
    )
    val out = mutableListOf<LabeledValue>()
    labels.forEach { (key, label) ->
        fin[key]?.let { el ->
            jsonPrimitive(el)?.takeIf { it.isNotBlank() }?.let { raw ->
                val display = when {
                    key in CONTRACT_MONEY_KEYS -> moneyDisplay(raw)
                    key in CONTRACT_DATE_KEYS -> ContractDateDisplay.date(raw)
                        ?: ContractDateDisplay.dateTime(raw)
                        ?: "تاریخ نامعتبر"
                    else -> raw
                }
                out.add(LabeledValue(label, display))
            }
        }
    }
    if (out.isEmpty()) {
        fin.forEach { (key, el) ->
            if (key == "kind") return@forEach
            jsonPrimitive(el)?.takeIf { it.isNotBlank() }?.let {
                out.add(LabeledValue(
                    key,
                    if (key.endsWith("_date") || key.endsWith("_at")) {
                        ContractDateDisplay.date(it) ?: ContractDateDisplay.dateTime(it) ?: "تاریخ نامعتبر"
                    } else it
                ))
            }
        }
    }
    return out
}

fun propertySummary(detail: ContractDetailDto): String {
    val prop = detail.property
    if (prop.isEmpty()) return ""
    return listOf("title", "address", "city", "district")
        .mapNotNull { key -> prop[key]?.let { jsonPrimitive(it) }?.takeIf { it.isNotBlank() } }
        .firstOrNull()
        .orEmpty()
}

private fun jsonPrimitive(el: kotlinx.serialization.json.JsonElement): String? {
    return (el as? JsonPrimitive)?.contentOrNull
}

private val CONTRACT_MONEY_KEYS = setOf("toman", "total_price", "deposit", "monthly_rent")
private val CONTRACT_DATE_KEYS = setOf(
    "transfer_date", "lease_start", "lease_end", "delivery_date",
)

/** Format raw backend money without double-appending تومان to rendered values. */
private fun moneyDisplay(raw: String): String {
    val compact = raw.trim().replace(",", "").replace("٬", "").replace(" ", "")
    val number = compact.toLongOrNull()
    return if (number != null) FormatUtils.formatPriceToman(number) else raw
}
