package ir.divarfiling.mobile.feature.filing.insights

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.material3.AlertDialog
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.*
import ir.divarfiling.mobile.core.design.components.*
import ir.divarfiling.mobile.core.network.DatasetInsightsData
import kotlinx.serialization.json.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal fun sharedMetrics(a: DatasetInsightsData, b: DatasetInsightsData): List<MarketMetric> {
    if (a.meta.isRent != b.meta.isRent ||
        a.meta.transactionType.isBlank() || a.meta.transactionType != b.meta.transactionType) return emptyList()
    return a.availableMetrics().filter { m ->
        a.priceAnalysis.marketObject(m.key)?.distribution() != null &&
            b.priceAnalysis.marketObject(m.key)?.distribution() != null
    }
}

internal fun csvCell(value: String): String {
    // Neutralize spreadsheet formulas, including whitespace-prefixed input.
    val safe = if (value.trimStart().firstOrNull() in listOf('=', '+', '-', '@') ||
        value.firstOrNull() in listOf('\t', '\r', '\n')) "'" + value else value
    return "\"" + safe.replace("\"", "\"\"") + "\""
}

internal fun analyticsCsv(data: DatasetInsightsData): String {
    val rows = mutableListOf(listOf("شاخص", "گروه", "نمونه معتبر", "میانه", "میانگین", "چارک اول", "چارک سوم"))
    fun add(metric: MarketMetric, group: String, dist: MarketDistribution) {
        rows += listOf(metric.title, group, dist.count.toString(), dist.medianLabel,
            dist.meanLabel.orEmpty(), dist.lowerLabel.orEmpty(), dist.upperLabel.orEmpty())
    }
    data.availableMetrics().forEach { metric ->
        data.priceAnalysis.marketObject(metric.key)?.distribution()?.let { add(metric, "کل پوشه", it) }
        data.groups(metric, false).forEach { add(metric, "محله: " + it.name, it.distribution) }
        data.groups(metric, true).forEach { add(metric, "متراژ: " + it.name, it.distribution) }
    }
    return "\uFEFF" + rows.joinToString("\r\n") { row -> row.joinToString(",") { csvCell(it) } } + "\r\n"
}

@Composable
internal fun AdvancedAnalyticsPanel(data: DatasetInsightsData, state: DatasetInsightsUiState,
    viewModel: DatasetInsightsViewModel, onListingClick: (String) -> Unit) {
    var compareOpen by rememberSaveable { mutableStateOf(false) }
    var aiConsent by remember { mutableStateOf(false) }
    if (aiConsent) AlertDialog(onDismissRequest = { aiConsent = false },
        title = { Text("تحلیل هوشمند بازار") },
        text = { Text("فقط آمار تجمیعی قیمت و تعداد نمونه‌ها برای پردازش هوشمند ارسال می‌شود؛ عنوان آگهی، شماره تماس، نشانی و اطلاعات مالک ارسال نمی‌شود. ادامه می‌دهید؟") },
        confirmButton = { DfFeatureAction("تأیید و تحلیل", { aiConsent = false; viewModel.summarizeMarket() }) },
        dismissButton = { DfFeatureAction("انصراف", { aiConsent = false }, secondary = true) })
    var excludedOpen by rememberSaveable { mutableStateOf(false) }
    var exportMessage by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var pendingCsv by rememberSaveable { mutableStateOf<String?>(null) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        val content = pendingCsv
        pendingCsv = null
        if (uri != null && content != null) scope.launch {
            exportMessage = withContext(Dispatchers.IO) {
                runCatching {
                    val output = context.contentResolver.openOutputStream(uri) ?: error("output")
                    output.use { it.write(content.toByteArray(Charsets.UTF_8)) }
                }.fold({ "گزارش ذخیره شد." }, { "ذخیره گزارش ناموفق بود." })
            }
        }
    }
    val rows = (data.outlierDetails["items"] as? JsonArray).orEmpty()
    val total = data.outlierDetails.marketCount("total")
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        DfFeatureCard {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                DfFeatureSection("فرصت‌ها و کیفیت داده")
                data.opportunities.forEach { element ->
                    val obj = element as? JsonObject ?: return@forEach
                    val token = obj.marketText("token")
                    if (token != null) {
                        Text(obj.marketText("title") ?: "فرصت بازار", style = AppTypography.labelLarge,
                            color = DfThemeColors.textPrimary())
                        obj.marketText("expected_price_fmt")?.let { Text("ارزش برآوردی: " + it,
                            style = AppTypography.labelSmall, color = DfThemeColors.textSecondary()) }
                        DfFeatureAction("مشاهده آگهی", { onListingClick(token) }, Modifier.fillMaxWidth(), secondary = true)
                    }
                }
                if (total != null) {
                    Text("حذف آماری: " + DateUtils.toPersianDigits(total.toString()) + " ردیف؛ آگهی‌ها از پوشه حذف نشده‌اند.",
                        style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary())
                    if (rows.isNotEmpty()) DfFeatureAction(if (excludedOpen) "بستن جزئیات" else "جزئیات داده‌های پرت",
                        { excludedOpen = !excludedOpen }, Modifier.fillMaxWidth(), secondary = true)
                    if (excludedOpen) {
                        rows.forEach { raw ->
                            val obj = raw as? JsonObject ?: return@forEach
                            Text(obj.marketText("title") ?: "آگهی", style = AppTypography.labelLarge, color = DfThemeColors.textPrimary())
                            listOf("price" to "قیمت", "deposit" to "رهن", "rent" to "اجاره").forEach { (key, label) ->
                                obj.marketText(key)?.toBigDecimalOrNull()?.takeIf { it.signum() > 0 }?.let { runCatching { it.longValueExact() }.getOrNull() }?.let {
                                    Text(label + ": " + FormatUtils.formatPriceToman(it), style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                                }
                            }
                            obj.marketText("token")?.let { token -> DfFeatureAction("بررسی آگهی", { onListingClick(token) }, Modifier.fillMaxWidth(), secondary = true) }
                        }
                        if (total > rows.size) Text("نمایش " + DateUtils.toPersianDigits(rows.size.toString()) + " مورد اول.",
                            style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                    }
                }
            }
        }
        DfFeatureCard {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                DfFeatureSection("مقایسه پوشه‌های استخراج")
                DfFeatureAction(if (compareOpen) "بستن انتخاب پوشه" else "انتخاب پوشه دوم", {
                    compareOpen = !compareOpen
                    if (compareOpen && state.choicePage == 0) viewModel.loadChoices()
                }, Modifier.fillMaxWidth(), secondary = true)
                if (compareOpen) {
                    var search by rememberSaveable { mutableStateOf("") }
                    DfFeatureSearch(search, { search = it }, "جست‌وجو در پوشه‌های دریافت‌شده", {})
                    state.choices.filter { search.isBlank() || it.name.contains(search.trim(), ignoreCase = true) }.forEach { item ->
                        DfFeatureAction(item.name, { viewModel.compare(item.id) }, Modifier.fillMaxWidth(),
                            enabled = !state.compareLoading, secondary = true)
                    }
                    if (state.choiceHasMore) DfFeatureAction("پوشه‌های بیشتر", viewModel::loadChoices,
                        Modifier.fillMaxWidth(), loading = state.choicesLoading, enabled = !state.choicesLoading, secondary = true)
                    if (state.choices.isEmpty() && !state.choicesLoading && !state.choiceHasMore)
                        Text("پوشه دیگری موجود نیست.", style = AppTypography.labelSmall)
                }
                state.compareError?.let { DfErrorBanner(it) }
                if (state.compareLoading) Text("در حال دریافت تحلیل پوشه دوم…", style = AppTypography.bodyDescription)
                state.comparison?.let { other ->
                    Text((data.dataset?.name ?: "پوشه اول") + " / " + (other.dataset?.name ?: "پوشه دوم"),
                        style = AppTypography.labelLarge, color = DfThemeColors.textPrimary())
                    val metrics = sharedMetrics(data, other)
                    if (metrics.isEmpty()) Text("نوع معامله یا شاخص معتبر مشترک وجود ندارد.", style = AppTypography.bodyDescription)
                    metrics.forEach { m ->
                        val a = data.priceAnalysis.marketObject(m.key)?.distribution() ?: return@forEach
                        val b = other.priceAnalysis.marketObject(m.key)?.distribution() ?: return@forEach
                        Text(m.title, style = AppTypography.labelLarge)
                        Text("اول: " + a.medianLabel + " · " + DateUtils.toPersianDigits(a.count.toString()) + " نمونه", style = AppTypography.labelSmall)
                        Text("دوم: " + b.medianLabel + " · " + DateUtils.toPersianDigits(b.count.toString()) + " نمونه", style = AppTypography.labelSmall)
                        val difference = ((b.median - a.median) / a.median * 100).takeIf { it.isFinite() }
                        difference?.let { delta -> Text("اختلاف میانه نسبت به پوشه اول: " + DateUtils.toPersianDigits(java.lang.String.format(java.util.Locale.US, "%+.1f", delta)) + "٪", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary()) }
                    }
                    Text("مقایسه توصیفی است؛ تفاوت شهر، محله، زمان و نوع ملک می‌تواند بر نتیجه اثر بگذارد.",
                        style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary())
                }
            }
        }
        DfFeatureCard {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                DfFeatureSection("گزارش تحلیلی")
                DfFeatureAction("تحلیل با هوش مصنوعی", { aiConsent = true }, Modifier.fillMaxWidth(),
                    loading = state.aiLoading, enabled = !state.aiLoading && data.availableMetrics().isNotEmpty())
                state.aiError?.let { DfErrorBanner(it) }
                state.aiResult?.let { result ->
                    DfFeatureStatus(if (result.isFallback) "تحلیل داخلی سیستم" else "تحلیل هوشمند", positive = !result.isFallback)
                    Text(result.text, style = AppTypography.bodyDescription, color = DfThemeColors.textPrimary())
                    result.quotaRemaining?.let { Text("سهمیه باقی‌مانده: " + DateUtils.toPersianDigits(it.toString()), style = AppTypography.labelSmall) }
                    Text("خروجی پیشنهادی است؛ پیش از تصمیم‌گیری آمار مرجع را بررسی کنید.", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                }
                Text("فایل CSV شامل آمار کلی، گروه‌های محله و متراژ؛ بدون شماره تماس و نشانی دقیق.",
                    style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary())
                DfFeatureAction("ذخیره گزارش CSV", {
                    pendingCsv = analyticsCsv(data)
                    launcher.launch("divarfiling-market-report.csv")
                }, Modifier.fillMaxWidth(), enabled = data.availableMetrics().isNotEmpty(), secondary = true)
                exportMessage?.let { Text(it, style = AppTypography.labelSmall) }
            }
        }
    }
}
