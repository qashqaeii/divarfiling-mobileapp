package ir.divarfiling.mobile.feature.filing.insights

import ir.divarfiling.mobile.core.network.*
import java.math.BigDecimal

data class ValuationUiState(
    val draft: Map<String,String> = emptyMap(),
    val catalog: ValuationCatalog? = null,
    val catalogLoading: Boolean = false,
    val catalogError: String? = null,
    val loading: Boolean = false,
    val result: ValuationResult? = null,
    val error: String? = null,
)
internal val valuationTypes = listOf("آپارتمان","ویلا","کلنگی","اداری","مغازه","زمین")
private val numeric = setOf("area","rooms","build_year","floor","asking","subject_id")
internal fun valuationRequest(draft: Map<String,String>): Map<String,String> =
    draft.mapValues { (key,value) -> if(key in numeric) normalizedAnalysisNumber(value) else value.trim() }.filterValues { it.isNotBlank() }

internal fun valuationError(draft: Map<String,String>): String? {
    val f = valuationRequest(draft)
    if(f["mode"] !in setOf("sale","rent")) return "نوع معامله را انتخاب کنید."
    if(f["city"].isNullOrBlank() || (f["neighborhood"].isNullOrBlank() && f["street"].isNullOrBlank())) return "شهر و حداقل یک محله یا خیابان را وارد کنید."
    if(f["property_type"] !in valuationTypes) return "نوع ملک را انتخاب کنید."
    if(f["area"].isNullOrBlank()) return "متراژ ملک را وارد کنید."
    val bounds = mapOf("area" to ("1" to "1000000"),"rooms" to ("0" to "30"),"build_year" to ("1300" to "1500"),
        "floor" to ("-5" to "100"),"asking" to ("1" to "9000000000000000000"),"subject_id" to ("1" to Long.MAX_VALUE.toString()))
    bounds.forEach { (key,range) ->
        f[key]?.let { raw ->
            val n=raw.takeIf { it.length<=32 }?.toBigDecimalOrNull() ?: return "مقدار عددی معتبر نیست."
            if(n<BigDecimal(range.first)||n>BigDecimal(range.second)||(key!="area"&&n.stripTrailingZeros().scale()>0)) return "مقدار عددی خارج از محدوده مجاز است."
        }
    }
    return null
}
internal fun valuationSeed(mode:String,row:OpportunityV2):Map<String,String> = buildMap {
    put("mode",mode);put("city",row.city);put("neighborhood",row.neighborhood);put("street",row.street)
    put("subject_id",row.listingId.toString())
    row.area?.takeIf{it.isFinite()&&it>0}?.let{put("area",BigDecimal.valueOf(it).stripTrailingZeros().toPlainString())}
    row.askingTotal?.takeIf{it.isFinite()&&it>=1&&it<=9e18}?.let{put("asking",it.toLong().toString())}
    // Type and optional features are deliberately not inferred from an opportunity title.
}
