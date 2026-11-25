package ir.divarfiling.mobile.feature.filing.insights

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.*
import ir.divarfiling.mobile.core.design.components.*
import ir.divarfiling.mobile.core.network.DatasetInsightsData

@Composable
internal fun MarketAnalyticsDashboard(data: DatasetInsightsData) {
    val metrics = remember(data) { data.availableMetrics() }
    var selectedKey by rememberSaveable(data.dataset?.id) { mutableStateOf("") }
    val metric = metrics.firstOrNull { it.key == selectedKey } ?: metrics.firstOrNull()
    var byArea by rememberSaveable(data.dataset?.id) { mutableStateOf(false) }
    var ascending by rememberSaveable(data.dataset?.id) { mutableStateOf(false) }
    var expanded by rememberSaveable(data.dataset?.id) { mutableStateOf(false) }
    val distribution = metric?.let { data.priceAnalysis.marketObject(it.key)?.distribution() }
    val groups = remember(data, metric, byArea, ascending) {
        metric?.let { data.groups(it, byArea) }.orEmpty().let { rows ->
            if (ascending) rows.sortedBy { it.distribution.median } else rows.sortedByDescending { it.distribution.median }
        }
    }
    val depth = remember(data) { data.marketDepth.depth() }
    val amenities = remember(data) { data.amenities() }
    val context = LocalContext.current
    val confidence = (data.confidence as? kotlinx.serialization.json.JsonObject)?.marketText("level")
    val excluded = data.dataQuality.marketCount("removed_count")
    if (metric == null && depth == null && amenities.isEmpty() && excluded == null) return
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        DfFeatureCard {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                DfFeatureSection("تحلیل بازار", icon = DfIcons.BarChart)
                Text("آمار قیمت پیشنهادی آگهی‌های همین پوشه؛ نه قیمت قطعی معاملات.",
                    style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary())
                if (metrics.isNotEmpty()) {
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        metrics.forEach { item ->
                            DfFeatureFilter(item == metric, { selectedKey = item.key; expanded = false }, item.title)
                        }
                    }
                }
                if (distribution != null) {
                    Text(fa(distribution.medianLabel), style = AppTypography.sectionTitle, color = DfThemeColors.primary())
                    Text("میانه " + metric?.title.orEmpty() + " · " + fa(distribution.count.toString()) + " نمونه معتبر",
                        style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                    distribution.meanLabel?.let { AnalyticsFact("میانگین", it) }
                    if (distribution.lowerLabel != null && distribution.upperLabel != null)
                        AnalyticsFact("بازه میانی ۵۰٪ نمونه‌ها", distribution.lowerLabel + " تا " + distribution.upperLabel)
                    distribution.spreadLabel?.let { AnalyticsFact("پراکندگی بازه میانی نسبت به میانه", it) }
                } else if (metric != null) {
                    Text("آمار کلی این شاخص در پاسخ سرور موجود نیست؛ مقایسه گروه‌ها در ادامه قابل مشاهده است.",
                        style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary())
                }
                confidence?.let { AnalyticsFact("اطمینان تحلیل سرور", it) }
                excluded?.let { AnalyticsFact("ردیف‌های حذف‌شده از تحلیل", it.toString()) }
                data.marketSentiment.marketText("label")?.let { AnalyticsFact("سیگنال بازار", it) }
                if (distribution != null) {
                    DfFeatureAction("اشتراک خلاصه تحلیل", {
                        val summary = listOfNotNull(
                            "تحلیل قیمت پیشنهادی آگهی‌ها · فایلینگ دیوار",
                            metric?.title,
                            "میانه: " + fa(distribution.medianLabel),
                            distribution.meanLabel?.let { "میانگین: " + fa(it) },
                            "تعداد نمونه معتبر: " + fa(distribution.count.toString()),
                            "این آمار قیمت قطعی معامله نیست."
                        ).joinToString("\n")
                        context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"; putExtra(Intent.EXTRA_TEXT, summary)
                        }, "اشتراک تحلیل"))
                    }, Modifier.fillMaxWidth(), secondary = true)
                }
            }
        }
        if (depth != null) DfFeatureCard {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                DfFeatureSection("توزیع قیمت آگهی‌ها", detail = fa(depth.total.toString()) + " نمونه")
                val reference = when (data.metricColumn) {
                    "price_per_sqm" -> "قیمت هر متر"
                    "price" -> "قیمت کل"
                    "full_deposit", "rent_equiv" -> "معادل رهن کامل"
                    "rent" -> "اجاره ماهانه"
                    "rent_per_sqm" -> "اجاره هر متر"
                    "deposit" -> "رهن"
                    else -> null
                }
                reference?.let { AnalyticsFact("شاخص مرجع", it) }
                val colors = listOf(DfThemeColors.primary(), DfThemeColors.textSecondary(), DfThemeColors.onError())
                val counts = listOf(depth.low, depth.middle, depth.high)
                Row(Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(6.dp))) {
                    counts.forEachIndexed { i, n ->
                        if (n > 0) Box(Modifier.weight(n.toFloat()).fillMaxHeight().background(colors[i]))
                    }
                }
                listOf("کمتر از صدک ۴۰", "بین صدک ۴۰ و ۶۰", "بالاتر از صدک ۶۰").forEachIndexed { i, label ->
                    AnalyticsFact(label, fa(counts[i].toString()) + " فایل")
                }
                depth.lowerLabel?.let { AnalyticsFact("مرز پایین", it) }
                depth.upperLabel?.let { AnalyticsFact("مرز بالا", it) }
                Text("تقسیم نسبی نمونه بر اساس شاخص مرجع سرور است؛ ارزان بودن به تنهایی ارزش خرید را ثابت نمی‌کند.",
                    style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary())
            }
        }
        if (metric != null) DfFeatureCard {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                DfFeatureSection("مقایسه گروه‌ها", detail = metric.title)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    DfFeatureFilter(!byArea, { byArea = false; expanded = false }, "محله")
                    DfFeatureFilter(byArea, { byArea = true; expanded = false }, "متراژ")
                }
                DfFeatureAction(if (ascending) "مرتب‌سازی: ارزان‌تر" else "مرتب‌سازی: گران‌تر",
                    { ascending = !ascending }, Modifier.fillMaxWidth(), secondary = true)
                if (groups.isEmpty()) Text("نمونه کافی برای مقایسه این گروه‌ها در دسترس نیست.",
                    style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary())
                val max = groups.maxOfOrNull { it.distribution.median } ?: 1.0
                val visible = if (expanded) groups else groups.take(5)
                visible.forEach { group ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        AnalyticsFact(group.name, group.distribution.medianLabel)
                        AnalyticsBar((group.distribution.median / max).toFloat(), DfThemeColors.primary())
                        Text(fa(group.distribution.count.toString()) + " نمونه معتبر",
                            style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                    }
                }
                if (groups.size > 5) DfFeatureAction(if (expanded) "نمایش کمتر" else "نمایش همه گروه‌ها",
                    { expanded = !expanded }, Modifier.fillMaxWidth(), secondary = true)
                Text("مقایسه بر اساس میانه یک شاخص مشترک است؛ تفاوت کیفیت و مشخصات املاک می‌تواند بر قیمت اثر بگذارد.",
                    style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary())
            }
        }
        if (amenities.isNotEmpty()) DfFeatureCard {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                DfFeatureSection("پوشش امکانات")
                amenities.forEach { amenity ->
                    AnalyticsFact(amenity.label, amenity.coverage.toString().removeSuffix(".0") + "٪")
                    AnalyticsBar((amenity.coverage / 100).toFloat(), DfThemeColors.primary())
                    Text("اطلاعات مشخص: " + fa(amenity.known.toString().removeSuffix(".0")) + "٪ از نمونه‌ها",
                        style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                }
                Text("درصد امکانات نسبت به کل نمونه‌هاست؛ اطلاعات نامشخص به معنای نبود امکانات نیست.",
                    style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary())
            }
        }
    }
}

private fun fa(value: String): String = DateUtils.toPersianDigits(value)

@Composable
private fun AnalyticsFact(label: String, value: String) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        if (maxWidth.value / LocalDensity.current.fontScale.coerceAtLeast(1f) < 260f || value.length > 28) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(label, style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                Text(fa(value), style = AppTypography.labelLarge, color = DfThemeColors.textPrimary())
            }
        } else {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(label, Modifier.weight(1f), style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                Text(fa(value), Modifier.weight(1f), style = AppTypography.labelLarge, color = DfThemeColors.textPrimary(),
                    textAlign = androidx.compose.ui.text.style.TextAlign.End)
            }
        }
    }
}

@Composable
private fun AnalyticsBar(fraction: Float, color: Color) {
    Box(Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)).background(DfThemeColors.surfaceVariant())) {
        Box(Modifier.fillMaxWidth(if (fraction.isFinite()) fraction.coerceIn(0f, 1f) else 0f).fillMaxHeight().background(color))
    }
}
