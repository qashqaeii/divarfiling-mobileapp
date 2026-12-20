package ir.divarfiling.mobile.feature.filing.insights

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.network.*
import ir.divarfiling.mobile.feature.filing.components.FilingChrome
import java.text.NumberFormat
import java.util.Locale

internal fun validDensity(d: PriceDensity): Boolean {
    val nx = d.xEdges.size - 1
    val ny = d.yEdges.size - 1
    return nx in 1..8 && ny in 1..8 && d.count > 0 &&
        listOf(d.xEdges, d.yEdges).all { edges -> edges.all { it.isFinite() } && edges.zipWithNext().all { (a,b) -> a < b } } &&
        d.cells.all { it.x in 0 until nx && it.y in 0 until ny && it.count > 0 } &&
        d.cells.distinctBy { it.x to it.y }.size == d.cells.size &&
        d.cells.sumOf { it.count.toLong() } == d.count.toLong()
}

internal fun validBox(b: PriceBox): Boolean {
    val values = listOf(b.min,b.whiskerLow,b.p25,b.median,b.p75,b.whiskerHigh,b.max)
    // Whiskers can sit inside interpolated quartiles in small samples.
    return values.all { it.isFinite() } && b.min <= b.p25 && b.p25 <= b.median &&
        b.median <= b.p75 && b.p75 <= b.max && b.whiskerLow in b.min..b.max &&
        b.whiskerHigh in b.whiskerLow..b.max && b.count > 0 && b.outsideCount in 0..b.count
}

internal fun chartPosition(value: Double, min: Double, max: Double): Float =
    if (max == min) .5f else ((value-min)/(max-min)).coerceIn(0.0,1.0).toFloat()

private fun fa(s: String) = DateUtils.toPersianDigits(s)
private fun exact(n: Double?): String = n?.takeIf { it.isFinite() }?.let {
    fa(NumberFormat.getNumberInstance(Locale.US).apply { maximumFractionDigits = 2 }.format(it))
} ?: "داده کافی نیست"
private fun compact(n: Double?): String {
    if (n == null || !n.isFinite()) return "—"
    val (scale, suffix) = when {
        n >= 1e9 -> 1e9 to " میلیارد"
        n >= 1e6 -> 1e6 to " میلیون"
        n >= 1e3 -> 1e3 to " هزار"
        else -> 1.0 to ""
    }
    return exact(n/scale) + suffix
}
private fun metricLabel(key: String) = when(key) {
    "price_per_sqm" -> "قیمت هر متر"
    "price" -> "قیمت کل فروش"
    "full_deposit" -> "رهن کامل معادل"
    "deposit" -> "ودیعه"
    "rent" -> "اجاره ماهانه"
    else -> key
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun PriceIntelligencePanel(cohort: IntelligenceCohort?, revision: String) {
    val source = cohort?.priceIntelligence
    val available = source?.metrics.orEmpty()
    var selected by rememberSaveable(cohort?.mode) { mutableStateOf(cohort?.metric.orEmpty()) }
    val key = selected.takeIf { it in available } ?: available.keys.firstOrNull()
    val data = available[key]
    var chartSection by rememberSaveable { mutableStateOf("distribution") }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        PriceCard("تحلیل قیمت", "قیمت پیشنهادی آگهی‌ها • تومان") {
            if (data == null) {
                Text("داده نمودارهای تخصصی در دسترس نیست.", style = AppTypography.bodyDescription)
            } else {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    available.keys.forEach { metric ->
                        FilterChip(selected = key == metric, onClick = { selected = metric },
                            label = { Text(metricLabel(metric)) }, modifier = Modifier.heightIn(min = 48.dp))
                    }
                }
                Text(metricLabel(key.orEmpty()), style = AppTypography.labelLarge, color = DfThemeColors.textSecondary())
                Text(compact(data.summary.median), style = AppTypography.sectionTitle,
                    color = DfThemeColors.textSecondary(), fontWeight = FontWeight.Bold)
                Text("میانه · ${fa(data.count.toString())} نمونه · تومان", style = AppTypography.meta,
                    color = DfThemeColors.textSecondary())
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ValueTile("چارک اول", compact(data.summary.q1), Modifier.weight(1f))
                    ValueTile("چارک سوم", compact(data.summary.q3), Modifier.weight(1f))
                }
                Text(if (source?.basis == "cleaned_asking_price_cohort") "جامعه پاک‌سازی‌شده؛ آمار مقایسه‌ای توصیفی است."
                    else "جامعه تحلیل با تنظیم فعلی حذف داده پرت؛ آمار توصیفی است.",
                    style = AppTypography.meta, color = DfThemeColors.textSecondary())
            }
        }
        if (data != null) {
            androidx.compose.runtime.key(revision, key) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("distribution" to "توزیع", "density" to "تراکم", "comparison" to "مقایسه").forEach { (id,label) ->
                        val active = chartSection == id
                        Surface(onClick = { chartSection = id }, modifier = Modifier.weight(1f).semantics { this.selected = active },
                            shape = FilingChrome.shapeSmall, color = if(active) DfThemeColors.surfaceVariant() else DfThemeColors.surfaceVariant().copy(alpha = .35f)) {
                            Box(Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(4.dp), contentAlignment = Alignment.Center) {
                                Text(label, style = AppTypography.labelLarge, fontWeight = if(active) FontWeight.Bold else FontWeight.Medium,
                                    color = if(active) DfThemeColors.onPrimaryContainer() else DfThemeColors.textSecondary())
                            }
                        }
                    }
                }
                when(chartSection) {
                    "density" -> DensityGrid(data.density)
                    "comparison" -> { SegmentComparison(data.segments); AmenityComparison(data.amenities) }
                    else -> { Histogram(data.histogram, source?.minimumGroup ?: 5); BoxPlot(data.box) }
                }
            }
        }
    }
}

@Composable
private fun PriceCard(title: String, subtitle: String, content: @Composable ColumnScope.() -> Unit) {
    Surface(Modifier.fillMaxWidth(), shape = FilingChrome.shape, color = FilingChrome.surface(),
        border = FilingChrome.border()) {
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = AppTypography.cardTitle, fontWeight = FontWeight.SemiBold, color = DfThemeColors.textPrimary())
            if (subtitle.isNotBlank()) Text(subtitle, style = AppTypography.meta, color = DfThemeColors.textSecondary())
            content()
        }
    }
}

@Composable
private fun ValueTile(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(modifier, shape = FilingChrome.shapeSmall, color = DfThemeColors.surfaceVariant().copy(alpha = .45f)) {
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(label, style = AppTypography.meta, color = DfThemeColors.textSecondary())
            Text(value, style = AppTypography.labelLarge, fontWeight = FontWeight.Bold, color = DfThemeColors.textPrimary())
        }
    }
}

@Composable
private fun MissingChart() {
    Text("تعداد نمونه برای نمایش معتبر این نمودار کافی نیست.",
        style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary())
}

@Composable
private fun Histogram(bins: List<PriceHistogramBin>, minimum: Int) {
    PriceCard("توزیع قیمت", "هر ستون تعداد آگهی‌ها در یک بازه است؛ برای جزئیات لمس کنید.") {
        if (bins.isEmpty() || bins.any { !it.low.isFinite() || !it.high.isFinite() || it.low > it.high || it.count < 0 }) {
            MissingChart()
        } else {
            var selected by remember { mutableIntStateOf(bins.indices.maxByOrNull { bins[it].count } ?: 0) }
            val max = bins.maxOf { it.count }.coerceAtLeast(1)
            val accent = DfThemeColors.textSecondary()
            val muted = DfThemeColors.textSecondary()
            Text("برای مشاهده همه بازه‌ها، نمودار را افقی حرکت دهید.", style = AppTypography.meta, color = muted)
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    bins.forEachIndexed { i, bin ->
                        Surface(onClick = { selected = i }, modifier = Modifier.width(52.dp)
                            .semantics { this.selected = i == selected; contentDescription = "${exact(bin.low)} تا ${exact(bin.high)} تومان، ${fa(bin.count.toString())} آگهی" },
                            shape = FilingChrome.shapeSmall, color = if (i == selected) accent.copy(alpha=.10f) else FilingChrome.surface()) {
                            Column(Modifier.padding(4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(fa(bin.count.toString()), style = AppTypography.meta, color = muted)
                                Box(Modifier.height(124.dp).fillMaxWidth(), contentAlignment = Alignment.BottomCenter) {
                                    Box(Modifier.width(29.dp).height((124f * bin.count / max).dp)
                                        .background(accent.copy(alpha = if (i == selected) 1f else .48f), FilingChrome.shapeSmall))
                                }
                                Text(compact(bin.low), style = AppTypography.labelSmall, textAlign = TextAlign.Center,
                                    color = muted, maxLines = 2)
                            }
                        }
                    }
                }
            }
            val bin = bins[selected]
            ValueTile("بازه انتخاب‌شده · تومان", "${exact(bin.low)} تا ${exact(bin.high)}")
            Text("${fa(bin.count.toString())} آگهی در این بازه • حداقل نمونه موتور: ${fa(minimum.toString())}",
                style = AppTypography.meta, color = muted)
        }
    }
}

@Composable
private fun BoxPlot(box: PriceBox?) {
    PriceCard("پراکندگی و چارک‌ها", "جعبه شامل ۵۰٪ میانی نمونه‌هاست؛ خط میانی نشان‌دهنده میانه است.") {
        if (box == null || !validBox(box)) MissingChart()
        else {
            val accent = DfThemeColors.textSecondary()
            val ink = DfThemeColors.textPrimary()
            Canvas(Modifier.fillMaxWidth().height(90.dp).semantics {
                contentDescription = "چارک اول ${exact(box.p25)}، میانه ${exact(box.median)}، چارک سوم ${exact(box.p75)} تومان"
            }) {
                val pad = 12.dp.toPx()
                fun x(n: Double) = pad + (size.width - 2 * pad).coerceAtLeast(0f) * chartPosition(n, box.min, box.max)
                val mid = size.height / 2
                val h = 18.dp.toPx()
                drawLine(ink.copy(alpha=.25f), Offset(x(box.min),mid), Offset(x(box.max),mid), 2.dp.toPx())
                drawLine(accent, Offset(x(box.whiskerLow),mid), Offset(x(box.whiskerHigh),mid), 2.dp.toPx(), StrokeCap.Round)
                listOf(box.whiskerLow,box.whiskerHigh).forEach { n ->
                    drawLine(accent, Offset(x(n),mid-h*.65f),Offset(x(n),mid+h*.65f),2.dp.toPx())
                }
                drawRect(accent.copy(alpha=.20f), Offset(x(box.p25),mid-h), Size((x(box.p75)-x(box.p25)).coerceAtLeast(1f),h*2))
                drawLine(accent, Offset(x(box.median),mid-h),Offset(x(box.median),mid+h),3.dp.toPx())
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ValueTile("کمینه", compact(box.min), Modifier.weight(1f))
                ValueTile("میانه", compact(box.median), Modifier.weight(1f))
                ValueTile("بیشینه", compact(box.max), Modifier.weight(1f))
            }
            Text("خارج از بازه شاخک‌ها: ${fa(box.outsideCount.toString())} از ${fa(box.count.toString())} نمونه",
                style = AppTypography.meta, color = DfThemeColors.textSecondary())
            Text("شاخک پایین: ${exact(box.whiskerLow)} · شاخک بالا: ${exact(box.whiskerHigh)} تومان",
                style = AppTypography.meta, color = DfThemeColors.textSecondary())
        }
    }
}

@Composable
private fun DensityGrid(d: PriceDensity?) {
    PriceCard("نقشه تراکم متراژ و قیمت", "رنگ پررنگ‌تر یعنی تعداد آگهی بیشتر؛ سلول‌ها را لمس کنید.") {
        if (d == null || !validDensity(d)) MissingChart()
        else {
            val cells = remember(d) { d.cells.associateBy { it.x to it.y } }
            val peak = d.cells.maxOf { it.count }
            var chosenX by remember { mutableIntStateOf(d.cells.maxByOrNull { it.count }?.x ?: 0) }
            var chosenY by remember { mutableIntStateOf(d.cells.maxByOrNull { it.count }?.y ?: 0) }
            val accent = DfThemeColors.textSecondary()
            val muted = DfThemeColors.textSecondary()
            Text("قیمت: ${compact(d.yEdges.first())} تا ${compact(d.yEdges.last())} تومان ↑", style = AppTypography.meta, color = muted)
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Column(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    for (y in d.yEdges.size-2 downTo 0) {
                        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            for (x in 0 until d.xEdges.size-1) {
                                val n = cells[x to y]?.count ?: 0
                                val active = x == chosenX && y == chosenY
                                Surface(onClick = { chosenX=x; chosenY=y },
                                    modifier = Modifier.size(48.dp).semantics {
                                        selected = active
                                        contentDescription = "متراژ ${exact(d.xEdges[x])} تا ${exact(d.xEdges[x+1])}، قیمت ${exact(d.yEdges[y])} تا ${exact(d.yEdges[y+1])} تومان، ${fa(n.toString())} آگهی"
                                    }, shape = FilingChrome.shapeSmall,
                                    color = if (n == 0) DfThemeColors.surfaceVariant().copy(alpha=.45f) else accent.copy(alpha=.14f+.78f*n/peak),
                                    border = if (active) androidx.compose.foundation.BorderStroke(2.dp, DfThemeColors.textPrimary()) else null) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(fa(n.toString()), style = AppTypography.labelSmall,
                                            color = if (n.toFloat()/peak > .60f) MaterialTheme.colorScheme.onPrimary else DfThemeColors.textPrimary())
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Text("متراژ: ${exact(d.xEdges.first())} تا ${exact(d.xEdges.last())} متر مربع →", style = AppTypography.meta, color = muted)
            ValueTile("سلول انتخاب‌شده · ${fa((cells[chosenX to chosenY]?.count ?: 0).toString())} آگهی",
                "${exact(d.xEdges[chosenX])} تا ${exact(d.xEdges[chosenX+1])} متر")
            Text("بازه قیمت: ${exact(d.yEdges[chosenY])} تا ${exact(d.yEdges[chosenY+1])} تومان",
                style = AppTypography.bodyDescription, color = DfThemeColors.textPrimary())
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SegmentComparison(segments: Map<String,List<PriceSegment>>) {
    PriceCard("مقایسه گروه‌های ملک", "میانه قیمت هر گروه؛ گروه‌های کوچک طبق قواعد سرور حذف می‌شوند.") {
        val labels = linkedMapOf("area" to "متراژ","age" to "سن بنا","floor" to "طبقه","rooms" to "اتاق")
        var group by remember { mutableStateOf("area") }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            labels.forEach { (id,label) -> FilterChip(selected=group==id,onClick={group=id},
                label={Text(label)},modifier=Modifier.heightIn(min=48.dp)) }
        }
        val rows = segments[group].orEmpty().filter { it.median?.let { n -> n.isFinite() && n >= 0 } == true }
        val max = rows.maxOfOrNull { it.median ?: 0.0 } ?: 0.0
        if (rows.isEmpty()) MissingChart()
        else rows.forEach { row ->
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
                Text(fa(row.label),Modifier.weight(1f),style=AppTypography.labelLarge)
                Text(compact(row.median),style=AppTypography.labelLarge,fontWeight=FontWeight.Bold)
            }
            LinearProgressIndicator(progress={if(max>0) ((row.median ?: 0.0)/max).toFloat().coerceIn(0f,1f) else 0f},
                modifier=Modifier.fillMaxWidth().height(4.dp),color=DfThemeColors.textSecondary())
            Text("${fa(row.count.toString())} نمونه · چارک‌ها: ${compact(row.p25)} تا ${compact(row.p75)} تومان",
                style=AppTypography.meta,color=DfThemeColors.textSecondary())
        }
    }
}

@Composable
private fun AmenityComparison(rows: List<PriceAmenity>) {
    PriceCard("مقایسه امکانات ساختمان", "اختلاف میانه توصیفی است و اثر قطعی امکانات بر قیمت را اثبات نمی‌کند.") {
        if (rows.isEmpty()) MissingChart()
        else rows.forEach { row ->
            Text(row.label,style=AppTypography.labelLarge,fontWeight=FontWeight.Bold)
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                ValueTile("دارای امکانات · ${fa(row.withAmenity.count.toString())} نمونه",compact(row.withAmenity.median),Modifier.weight(1f))
                ValueTile("فاقد امکانات · ${fa(row.withoutAmenity.count.toString())} نمونه",compact(row.withoutAmenity.median),Modifier.weight(1f))
            }
            Text("اختلاف نسبی: ${row.differencePct?.takeIf { it.isFinite() }?.let { exact(it)+"٪" } ?: "نامشخص"}",
                style=AppTypography.meta,color=DfThemeColors.textSecondary())
            HorizontalDivider()
        }
    }
}
