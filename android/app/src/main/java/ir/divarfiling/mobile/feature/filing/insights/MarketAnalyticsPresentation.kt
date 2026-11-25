package ir.divarfiling.mobile.feature.filing.insights

import ir.divarfiling.mobile.core.network.DatasetInsightsData
import kotlinx.serialization.json.*

internal enum class MarketMetric(val key: String, val areaKey: String, val title: String) {
    PER_SQM("price_per_sqm", "pps_dist", "قیمت هر متر"),
    PRICE("price", "price_dist", "قیمت کل"),
    FULL_DEPOSIT("full_deposit", "full_deposit_dist", "معادل رهن کامل"),
    RENT("rent", "", "اجاره ماهانه"),
    DEPOSIT("deposit", "", "رهن")
}

internal fun JsonObject.marketObject(key: String): JsonObject? = this[key] as? JsonObject
internal fun JsonObject.marketText(key: String): String? =
    (this[key] as? JsonPrimitive)?.contentOrNull?.trim()?.takeIf { it.isNotBlank() && it != "—" }
internal fun JsonObject.marketNumber(key: String): Double? =
    marketText(key)?.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0 }
internal fun JsonObject.marketCount(key: String): Int? =
    marketNumber(key)?.takeIf { it <= Int.MAX_VALUE && it % 1.0 == 0.0 }?.toInt()

internal data class MarketDistribution(
    val count: Int,
    val median: Double,
    val medianLabel: String,
    val meanLabel: String?,
    val lowerLabel: String?,
    val upperLabel: String?,
    val spreadLabel: String?,
)
internal fun JsonObject.distribution(): MarketDistribution? {
    val count = marketCount("count")?.takeIf { it >= 2 } ?: return null
    val median = marketNumber("median")?.takeIf { it > 0 } ?: return null
    return MarketDistribution(count, median, marketText("median_fmt") ?: return null,
        marketText("mean_fmt"), marketText("p25_fmt"), marketText("p75_fmt"),
        marketNumber("spread_50_pct")?.let { it.toString().removeSuffix(".0") + "٪" })
}

internal data class MarketGroup(val name: String, val distribution: MarketDistribution)
internal fun DatasetInsightsData.groups(metric: MarketMetric, byArea: Boolean): List<MarketGroup> =
    (if (byArea) areaSegments else neighborhoods).mapNotNull { element ->
        val obj = element as? JsonObject ?: return@mapNotNull null
        val name = obj.marketText(if (byArea) "bucket" else "neighborhood") ?: return@mapNotNull null
        val dist = obj.marketObject(if (byArea) metric.areaKey else metric.key)?.distribution()
            ?: return@mapNotNull null
        MarketGroup(name, dist)
    }

internal fun DatasetInsightsData.availableMetrics(): List<MarketMetric> {
    val candidates = if (meta.isRent) listOf(MarketMetric.FULL_DEPOSIT, MarketMetric.RENT, MarketMetric.DEPOSIT)
        else listOf(MarketMetric.PER_SQM, MarketMetric.PRICE)
    return candidates.filter { priceAnalysis.marketObject(it.key)?.distribution() != null ||
        groups(it, false).isNotEmpty() || groups(it, true).isNotEmpty() }
}

internal data class MarketDepth(val low: Int, val middle: Int, val high: Int, val total: Int,
    val lowerLabel: String?, val upperLabel: String?)
internal fun JsonObject.depth(): MarketDepth? {
    val total = marketCount("total")?.takeIf { it >= 5 } ?: return null
    val low = marketCount("under_market") ?: return null
    val middle = marketCount("fair_market") ?: return null
    val high = marketCount("overpriced") ?: return null
    if (low.toLong() + middle + high != total.toLong()) return null
    return MarketDepth(low, middle, high, total, marketText("p40_fmt"), marketText("p60_fmt"))
}

internal data class MarketAmenity(val label: String, val coverage: Double, val known: Double)
internal fun DatasetInsightsData.amenities(): List<MarketAmenity> =
    (amenitiesCoverage as? JsonArray).orEmpty().mapNotNull { element ->
        val obj = element as? JsonObject ?: return@mapNotNull null
        val label = obj.marketText("label") ?: return@mapNotNull null
        val coverage = obj.marketNumber("coverage_pct")?.takeIf { it <= 100 } ?: return@mapNotNull null
        val known = obj.marketNumber("known_pct")?.takeIf { it <= 100 && it >= coverage } ?: return@mapNotNull null
        MarketAmenity(label, coverage, known)
    }
