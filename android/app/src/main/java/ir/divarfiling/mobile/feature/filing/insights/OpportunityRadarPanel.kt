package ir.divarfiling.mobile.feature.filing.insights

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfModalBottomSheet
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold
import ir.divarfiling.mobile.core.network.*
import ir.divarfiling.mobile.feature.filing.components.FilingChrome
import java.text.NumberFormat
import java.util.Locale

private fun fa(s: String) = DateUtils.toPersianDigits(s)
private fun number(n: Double?): String = n?.takeIf { it.isFinite() }?.let {
    fa(NumberFormat.getNumberInstance(Locale.US).apply { maximumFractionDigits = 1 }.format(it))
} ?: "نامشخص"
private fun price(n: Double?): String = if (n == null || !n.isFinite()) "داده کافی نیست" else number(n) + " تومان"
private fun metricLabel(metric: String) = if (metric == "price_per_sqm") "قیمت هر متر مربع" else "رهن کامل معادل"

internal fun radarReason(reason: String): String = when (reason) {
    "relative_price" -> "قیمت پایین‌تر از مرجع مشابه‌ها"
    "verify_extreme_price" -> "اختلاف غیرعادی قیمت؛ نیازمند بررسی"
    "likely_owner" -> "مالک احتمالی"
    "recorded_drop" -> "کاهش قیمت ثبت‌شده"
    "source_active" -> "آخرین وضعیت ثبت‌شده فعال"
    "insufficient_peers" -> "نمونه مشابه کافی نیست"
    else -> "اطلاعات تکمیلی"
}
internal fun radarViewCount(radar: OpportunityRadarV2, view: String): Int? =
    if (view == "all") radar.candidateCount else radar.counts[view]

internal fun competitionValid(g: CompetitionGroupV2): Boolean =
    g.count > 0 && listOf(g.official,g.disguised,g.owner,g.other).all { it >= 0 } &&
        listOf(g.official,g.disguised,g.owner,g.other).sumOf { it.toLong() } == g.count.toLong() &&
        g.consultantShare.isFinite() && g.consultantShare in 0.0..100.0 &&
        g.ownerShare.isFinite() && g.ownerShare in 0.0..100.0

@Composable
private fun RadarCard(title: String, subtitle: String, content: @Composable ColumnScope.() -> Unit) {
    Surface(Modifier.fillMaxWidth(), shape = FilingChrome.shape, color = FilingChrome.surface(),
        border = FilingChrome.border()) {
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = AppTypography.cardTitle, fontWeight = FontWeight.SemiBold, color = DfThemeColors.textPrimary())
            if (subtitle.isNotBlank()) Text(subtitle, style = AppTypography.meta, color = DfThemeColors.textSecondary())
            content()
        }
    }
}

@Composable
private fun RadarStat(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(modifier, shape = FilingChrome.shapeSmall, color = DfThemeColors.surfaceVariant().copy(alpha = .4f)) {
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(label, style = AppTypography.meta, color = DfThemeColors.textSecondary())
            Text(value, style = AppTypography.labelLarge, fontWeight = FontWeight.Bold, color = DfThemeColors.textPrimary())
        }
    }
}

@Composable
private fun RadarLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, Modifier.weight(1f), style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary())
        Text(value, Modifier.weight(1f), style = AppTypography.labelLarge, color = DfThemeColors.textPrimary())
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
internal fun OpportunityRadarPanel(radar: OpportunityRadarV2?, onValuation: (OpportunityV2) -> Unit, onCrm: (OpportunityV2) -> Unit) {
    if (radar == null) {
        RadarCard("رادار فرصت‌ها", "داده رادار در دسترس نیست.") {}
        return
    }
    var view by rememberSaveable { mutableStateOf("all") }
    var limit by remember(view) { mutableIntStateOf(6) }
    var selectedId by rememberSaveable { mutableStateOf<Long?>(null) }
    val selected = radar.views.values.asSequence().flatten().firstOrNull { it.listingId == selectedId }
    if (selected != null) OpportunityDetailsSheet(selected, radar, { selectedId = null },
        { selectedId = null; onValuation(selected) }, { selectedId = null; onCrm(selected) })
    val views = linkedMapOf("all" to "همه", "below" to "زیر مرجع", "owner" to "مالک احتمالی",
        "reduced" to "کاهش قیمت", "extreme" to "نیازمند بررسی")
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        RadarCard("رادار هوشمند فرصت‌ها", "اولویت پیگیری بر اساس شواهد؛ نه احتمال معامله یا ارزش‌گذاری قطعی.") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RadarStat("فرصت قابل بررسی", fa(radar.candidateCount.toString()), Modifier.weight(1f))
                RadarStat("جامعه قابل پیگیری", fa(radar.actionable.toString()), Modifier.weight(1f))
            }
            RadarLine("دارای نمونه مشابه", radar.counts["comparable"]?.let { fa(it.toString()) } ?: "نامشخص")
            RadarLine("کنار گذاشته‌شده به دلیل سلامت", fa(radar.excludedHealth.toString()))
            Text("وضعیت نامشخص آگهی به معنی فعال بودن آن نیست.", style = AppTypography.meta, color = DfThemeColors.textSecondary())
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                views.forEach { (id,label) ->
                    FilterChip(selected = view == id, onClick = { view = id },
                        modifier = Modifier.heightIn(min = 48.dp),
                        label = { Text(label + (radarViewCount(radar,id)?.let { " · " + fa(it.toString()) } ?: "")) })
                }
            }
        }
        val rows = radar.views[view].orEmpty()
        if (rows.isEmpty()) RadarCard("فرصتی یافت نشد", "در جامعه آماری فعلی موردی در این گروه ثبت نشده است.") {}
        rows.take(limit).forEach { row ->
            OpportunityCard(row, radar.metric) { selectedId = row.listingId }
        }
        if (limit < rows.size) OutlinedButton(onClick = { limit += 6 }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
            Text("نمایش فرصت‌های بیشتر")
        }
        if (rows.isNotEmpty()) Text("نمایش ${fa(minOf(limit,rows.size).toString())} از ${fa(rows.size.toString())} مورد دریافتی؛ سقف سرور ${fa(radar.methodology.resultLimit.toString())} مورد در هر گروه.",
            style = AppTypography.meta, color = DfThemeColors.textSecondary())
    }
}

@Composable
private fun OpportunityCard(row: OpportunityV2, metric: String, onDetails: () -> Unit) {
    val extreme = row.flags["extreme"] == true
    val accent = if (extreme) DfThemeColors.error() else DfThemeColors.textSecondary()
    Surface(Modifier.fillMaxWidth(), shape = FilingChrome.shape, color = FilingChrome.surface(),
        border = FilingChrome.border()) {
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(row.title.ifBlank { "ملک بدون عنوان" }, style = AppTypography.labelLarge, fontWeight = FontWeight.Bold)
                    Text(listOf(row.city,row.neighborhood,row.street).filter { it.isNotBlank() }.joinToString(" · ").ifBlank { "موقعیت نامشخص" },
                        style = AppTypography.meta, color = DfThemeColors.textSecondary())
                    row.area?.let { Text(number(it) + " متر مربع", style = AppTypography.meta) }
                }
                Surface(shape = FilingChrome.shapeSmall, color = accent.copy(alpha = .10f)) {
                    Column(Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(fa(row.score.toString()), style = AppTypography.sectionTitle, fontWeight = FontWeight.Bold, color = accent)
                        Text("اولویت پیگیری", style = AppTypography.meta, color = accent)
                    }
                }
            }
            if (extreme) Text("اختلاف قیمت غیرعادی؛ قبل از اقدام اعتبار آگهی را بررسی کنید.", style = AppTypography.meta, color = accent)
            Text(price(row.askingTotal), style = AppTypography.sectionTitle, fontWeight = FontWeight.Bold, color = DfThemeColors.textPrimary())
            Text(if (metric == "price_per_sqm") "قیمت کل پیشنهادی" else "رهن کامل معادل پیشنهادی", style = AppTypography.meta, color = DfThemeColors.textSecondary())
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RadarStat(metricLabel(metric), price(row.askingMetric), Modifier.weight(1f))
                RadarStat("مرجع مشابه‌ها", price(row.peerMedian), Modifier.weight(1f))
            }
            row.discountPct?.let { Text("اختلاف با مرجع: " + number(it) + "٪ (مثبت یعنی پایین‌تر از مرجع)", style = AppTypography.meta) }
            Text(row.reasons.take(3).joinToString(" · ", transform = ::radarReason), style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary())
            OutlinedButton(onClick = onDetails, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("جزئیات و دلایل امتیاز") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OpportunityDetailsSheet(row: OpportunityV2, radar: OpportunityRadarV2, onDismiss: () -> Unit, onValuation: () -> Unit, onCrm: () -> Unit) {
    DfModalBottomSheet(onDismissRequest = onDismiss) {
        DfSheetScaffold(title = "جزئیات فرصت", subtitle = "شواهد و محدودیت‌های ارزیابی", icon = DfIcons.Sparkles,
            onClose = onDismiss, bodyHeightFraction = .84f) {
            Text(row.title.ifBlank { "ملک بدون عنوان" }, style = AppTypography.sectionTitle, fontWeight = FontWeight.Bold)
            RadarLine("اولویت پیگیری", fa(row.score.toString()) + " از ۱۰۰")
            RadarLine(metricLabel(radar.metric), price(row.askingMetric))
            RadarLine("میانه مشابه‌ها", price(row.peerMedian))
            RadarLine("تعداد مشابه‌ها", fa(row.peerCount.toString()))
            RadarLine("کاهش ثبت‌شده", row.recordedDropPct?.let { number(it)+"٪" } ?: "ثبت نشده")
            RadarLine("وضعیت آخرین بررسی", if(row.health=="active") "فعال" else "نامشخص")
            Text("اجزای امتیاز", style = AppTypography.labelLarge, fontWeight = FontWeight.Bold)
            val names = linkedMapOf("price" to "قیمت نسبی","owner" to "نشانه مالک احتمالی","drop" to "کاهش قیمت","health" to "سلامت ثبت‌شده")
            names.forEach { (key,label) ->
                val value = row.components[key]
                val maximum = radar.methodology.weights[key]
                RadarLine(label, if(value!=null && maximum!=null) fa("$value از $maximum") else "نامشخص")
                if(value!=null && maximum!=null && maximum>0) LinearProgressIndicator(progress={ (value.toFloat()/maximum).coerceIn(0f,1f) },
                    modifier=Modifier.fillMaxWidth().height(4.dp),color=DfThemeColors.textSecondary())
            }
            Text("دلایل پیشنهاد", style = AppTypography.labelLarge, fontWeight = FontWeight.Bold)
            row.reasons.forEach { Text("• " + radarReason(it), style = AppTypography.bodyDescription) }
            Text("حداقل ${fa(radar.methodology.minPeers.toString())} نمونه مشابه در همان شهر، محله، نوع ملک و گروه متراژ؛ خود ملک در مرجع لحاظ نشده است. امتیاز پیش‌بینی معامله نیست.",
                style = AppTypography.meta, color = DfThemeColors.textSecondary())
            Button(onClick = onCrm, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("تطبیق با مشتریان من") }
            OutlinedButton(onClick = onValuation, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("ارزش‌گذاری این ملک") }
            OutlinedButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("بستن") }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun NeighborhoodCompetitionPanel(competition: NeighborhoodCompetitionV2?, filters: Map<String,String>,
    onApply: (Map<String,String>) -> Unit) {
    if (competition == null) {
        RadarCard("رقابت محله‌ها", "داده کافی موجود نیست.") {}
        return
    }
    var order by rememberSaveable { mutableStateOf("count") }
    var limit by remember(order) { mutableIntStateOf(6) }
    val groups = competition.groups.filter(::competitionValid).let { rows ->
        when(order) { "owner" -> rows.sortedByDescending { it.ownerShare }; "competition" -> rows.sortedByDescending { it.consultantShare }; else -> rows }
    }
    RadarCard("رقابت در محله‌ها", "فقط جامعه قابل پیگیری در این نوع معامله؛ گروه‌های کوچک‌تر از ${fa(competition.minimumGroup.toString())} نمونه حذف شده‌اند.") {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("count" to "حجم عرضه","owner" to "سهم مالک","competition" to "سهم مشاور").forEach { (id,label) ->
                FilterChip(selected=order==id,onClick={order=id},label={Text(label)},modifier=Modifier.heightIn(min=48.dp))
            }
        }
        if(groups.isEmpty()) Text("محله قابل مقایسه وجود ندارد.",style=AppTypography.bodyDescription)
        groups.take(limit).forEach { g ->
            Text("${g.city} · ${g.neighborhood}",style=AppTypography.labelLarge,fontWeight=FontWeight.Bold)
            Text("${fa(g.count.toString())} آگهی",style=AppTypography.meta,color=DfThemeColors.textSecondary())
            RadarLine("مشاور و مشاور پنهان احتمالی",number(g.consultantShare)+"٪")
            LinearProgressIndicator(progress={ (g.consultantShare/100).toFloat() },modifier=Modifier.fillMaxWidth().height(4.dp),color=DfThemeColors.textSecondary())
            RadarLine("مالک احتمالی",number(g.ownerShare)+"٪")
            LinearProgressIndicator(progress={ (g.ownerShare/100).toFloat() },modifier=Modifier.fillMaxWidth().height(4.dp),color=MaterialTheme.colorScheme.tertiary)
            RadarLine("نامشخص / سایر",fa(g.other.toString()))
            TextButton(onClick={onApply((filters-"geo_cell")+mapOf("geo_city" to g.city,"geo_neighborhood" to g.neighborhood))},
                modifier=Modifier.heightIn(min=48.dp)){Text("تحلیل این محله")}
            HorizontalDivider()
        }
        if(limit<groups.size) TextButton(onClick={limit+=6},modifier=Modifier.heightIn(min=48.dp)){Text("محله‌های بیشتر")}
        Text("${fa(groups.size.toString())} گروه قابل نمایش از ${fa(competition.eligibleGroups.toString())} گروه واجد شرایط. نوع آگهی‌دهنده احتمالی است.",
            style=AppTypography.meta,color=DfThemeColors.textSecondary())
    }
}
