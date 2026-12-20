package ir.divarfiling.mobile.feature.filing.insights

import ir.divarfiling.mobile.core.design.components.DfModalBottomSheet
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.components.dfMotionReveal
import ir.divarfiling.mobile.core.design.components.DfRevealPattern
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.network.DatasetIntelligenceV2
import ir.divarfiling.mobile.core.network.IntelligenceCohort
import ir.divarfiling.mobile.feature.filing.components.FilingChrome
import kotlinx.serialization.json.*
import java.text.NumberFormat
import java.util.Locale

internal enum class Section(val label: String) {
    Overview("نمای کلی"), Price("قیمت"), Geography("جغرافیا"), Opportunities("فرصت‌ها"), Competition("رقابت"), History("تاریخچه"), Valuation("ارزش‌گذاری"), Crm("تطبیق مشتری"), Assistant("دستیار بازار"), Quality("کیفیت داده")
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
internal fun IntelligenceStudio(
    state: DatasetInsightsUiState, onApply: (Map<String, String>) -> Unit,
    onOpenValuation: (String, ir.divarfiling.mobile.core.network.OpportunityV2?) -> Unit,
    onCatalog: () -> Unit, onDraft: (Map<String,String>) -> Unit, onEstimate: () -> Unit,
    onCrmSelect: (List<Long>) -> Unit, onCrmLoad: () -> Unit, onReminder: (Long,Long?,Int) -> Unit,
    onEvidence: (String,String,String,Boolean,String?) -> Unit,
    section: String, requestedMode: String, onSection: (String) -> Unit,
) {
    val snapshot = state.intelligence
    val mode = requestedMode.takeIf { snapshot?.cohorts?.containsKey(it) == true }
        ?: snapshot?.cohorts?.keys?.firstOrNull()
    val cohort = mode?.let { snapshot?.cohorts?.get(it) }
    LaunchedEffect(section, mode) {
        if (section == Section.Valuation.name) onOpenValuation(mode ?: state.valuation.draft["mode"] ?: "sale", null)
    }
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (snapshot == null || section == Section.Overview.name || state.intelligenceError != null || state.intelligenceLoading) {
            IntelligenceSnapshotCard(snapshot = snapshot, loading = state.intelligenceLoading,
                error = state.intelligenceError, onRetry = { onApply(state.intelligenceFilters) }, cohortMode = mode)
        }
        if (section == Section.Crm.name) {
            CrmIntelligencePanel(state.crmIntelligence,cohort?.opportunityRadar,onCrmSelect,onCrmLoad,onReminder)
        } else if(section==Section.Valuation.name && (snapshot==null||state.intelligenceLoading||state.intelligenceError!=null)) {
            val modeHint=state.valuation.draft["mode"]?:"mixed"
            ValuationStudio(state.valuation,modeHint,onCatalog,onDraft,onEstimate)
        } else if (snapshot != null && !state.intelligenceLoading && state.intelligenceError == null && section != Section.Overview.name) {
            when (section) {
                Section.Price.name -> PriceIntelligencePanel(cohort, snapshot.revision)
                Section.Opportunities.name -> androidx.compose.runtime.key(snapshot.revision, mode) {
                    OpportunityRadarPanel(cohort?.opportunityRadar, onValuation = { opportunity ->
                        onOpenValuation(mode ?: "sale", opportunity)
                        onSection(Section.Valuation.name)
                    }, onCrm = { opportunity ->
                        onCrmSelect(listOf(opportunity.listingId))
                        onSection(Section.Crm.name)
                    })
                }
                Section.Competition.name -> {
                    CompetitionSummary(snapshot)
                    androidx.compose.runtime.key(snapshot.revision, mode) {
                        NeighborhoodCompetitionPanel(cohort?.opportunityRadar?.competition, state.intelligenceFilters, onApply)
                    }
                }
                Section.Geography.name -> androidx.compose.runtime.key(snapshot.revision, mode) {
                    GeoIntelligencePanel(cohort?.geoIntelligence, state.intelligenceFilters, onApply)
                }
                Section.History.name -> androidx.compose.runtime.key(snapshot.revision, mode) {
                    MarketTimelinePanel(cohort?.marketTimeline)
                }
                Section.Valuation.name -> ValuationStudio(state.valuation, snapshot.dataset.mode, onCatalog, onDraft, onEstimate)
                Section.Crm.name -> CrmIntelligencePanel(state.crmIntelligence,
                    cohort?.opportunityRadar, onCrmSelect, onCrmLoad, onReminder)
                Section.Assistant.name -> EvidenceAssistantPanel(state.evidence, mode,
                    !state.intelligenceLoading && state.intelligenceError == null, onEvidence,
                    onSection = { target ->
                        onSection(when(target) {
                            "overview" -> Section.Overview.name
                            "price" -> Section.Price.name
                            "geography" -> Section.Geography.name
                            "competition" -> Section.Competition.name
                            "opportunities" -> Section.Opportunities.name
                            "history" -> Section.History.name
                            "quality" -> Section.Quality.name
                            else -> section
                        })
                    })
                Section.Quality.name -> {
                    DatasetHealthPanel(snapshot.datasetHealth)
                    QualitySummary(snapshot, cohort)
                }
            }
        }
    }
}

/** Separate pinned controls so switching reports never requires scrolling back through charts. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun IntelligenceStudioControls(state: DatasetInsightsUiState, section: String, requestedMode: String,
    onSection: (String) -> Unit, onMode: (String) -> Unit, onApply: (Map<String,String>) -> Unit) {
    var filterOpen by rememberSaveable { mutableStateOf(false) }
    var sectionsOpen by rememberSaveable { mutableStateOf(false) }
    val selected = Section.entries.firstOrNull { it.name == section } ?: Section.Overview
    val count = analysisActiveCount(state.intelligenceFilters)
    val modes = state.intelligence?.cohorts?.keys.orEmpty()
    val mode = requestedMode.takeIf { it in modes } ?: modes.firstOrNull()
    if(filterOpen) IntelligenceFilterSheet(state.intelligenceFilters, onApply, { filterOpen = false })
    if(sectionsOpen) DfModalBottomSheet(onDismissRequest = { sectionsOpen = false }) {
        DfSheetScaffold(title = "بخش‌های تحلیل بازار", subtitle = "انتخاب گزارش یا ابزار",
            onClose = { sectionsOpen = false }, bodyHeightFraction = .88f, compactContent = true) {
            listOf(
                "شناخت بازار" to listOf(Section.Overview, Section.Price, Section.Geography, Section.History, Section.Quality),
                "فرصت و رقابت" to listOf(Section.Opportunities, Section.Competition),
                "ابزارهای تخصصی" to listOf(Section.Valuation, Section.Crm, Section.Assistant)
            ).forEach { (group, entries) ->
                Text(group, style = AppTypography.labelLarge, fontWeight = FontWeight.Bold, color = DfThemeColors.textSecondary())
                entries.forEach { entry ->
                    val active = entry == selected
                    Surface(onClick = { sectionsOpen = false; onSection(entry.name) }, shape = FilingChrome.shapeSmall,
                        color = if(active) DfThemeColors.surfaceVariant().copy(alpha = .45f) else androidx.compose.ui.graphics.Color.Transparent,
                        border = if(active) FilingChrome.border() else null, modifier = Modifier.fillMaxWidth().semantics { this.selected = active }) {
                        Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(sectionIcon(entry), null, tint = DfThemeColors.textSecondary(), modifier = Modifier.size(20.dp))
                            Text(entry.label, Modifier.weight(1f), style = AppTypography.labelLarge, fontWeight = if(active) FontWeight.Bold else FontWeight.Normal)
                            Icon(if(active) DfIcons.CircleCheck else DfIcons.ChevronLeft, null, tint = DfThemeColors.textSecondary(), modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
    Surface(Modifier.fillMaxWidth(), color = androidx.compose.ui.graphics.Color.Transparent, shape = FilingChrome.shapeSmall) {
        Column(Modifier.padding(vertical = 2.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Surface(onClick = { sectionsOpen = true }, modifier = Modifier.weight(1f), shape = FilingChrome.shapeSmall, color = FilingChrome.surface(), border = FilingChrome.border()) {
                    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(sectionIcon(selected), null, tint = DfThemeColors.textSecondary(), modifier = Modifier.size(20.dp))
                        Text(selected.label, Modifier.weight(1f), style = AppTypography.labelLarge, fontWeight = FontWeight.Bold, color = DfThemeColors.textPrimary(), maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Icon(DfIcons.ChevronDown, "انتخاب بخش تحلیل", tint = DfThemeColors.textSecondary(), modifier = Modifier.size(18.dp))
                    }
                }
                Surface(onClick = { filterOpen = true }, shape = FilingChrome.shapeSmall, border = FilingChrome.border(emphasized = count > 0), color = FilingChrome.surface()) {
                    Row(Modifier.widthIn(min = 48.dp).heightIn(min = 48.dp).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(DfIcons.Filter, "فیلتر جامعه آماری", tint = DfThemeColors.textSecondary(), modifier = Modifier.size(20.dp))
                        if (count > 0) Text(fa(count.toString()), style = AppTypography.labelSmall, color = DfThemeColors.textPrimary())
                    }
                }
            }
            if(modes.size > 1) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                modes.forEach { value ->
                    val active = value == mode
                    Surface(onClick = { onMode(value) }, modifier = Modifier.weight(1f).semantics { this.selected = active },
                        shape = FilingChrome.shapeSmall, color = if(active) DfThemeColors.surfaceVariant().copy(alpha = .65f) else androidx.compose.ui.graphics.Color.Transparent) {
                        Box(Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(4.dp), contentAlignment = Alignment.Center) {
                            Text(if(value == "sale") "فروش" else if(value == "rent") "رهن و اجاره" else value, style = AppTypography.labelLarge, color = if(active) DfThemeColors.textPrimary() else DfThemeColors.textSecondary())
                        }
                    }
                }
            }
            if(state.intelligenceFilters.containsKey("geo_shape")) Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("محدوده رسم‌شده فعال است", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                    Text("گزارش بر اساس محدوده انتخابی است.", style = AppTypography.meta, color = DfThemeColors.textSecondary())
                }
                TextButton(onClick = { onApply(state.intelligenceFilters - "geo_shape") }) { Text("حذف محدوده") }
            }
        }
    }
}

private fun sectionIcon(section: Section) = when(section) {
    Section.Overview, Section.Price, Section.History -> DfIcons.BarChart
    Section.Geography -> DfIcons.MapPin
    Section.Opportunities, Section.Assistant -> DfIcons.Sparkles
    Section.Competition, Section.Crm -> DfIcons.Users
    Section.Valuation -> DfIcons.Calculator
    Section.Quality -> DfIcons.Info
}

private fun fa(value: String) = DateUtils.toPersianDigits(value)
private fun number(value: Double?): String = value?.takeIf { it.isFinite() }?.let {
    fa(NumberFormat.getIntegerInstance(Locale.US).format(it))
} ?: "داده کافی نیست"

@Composable
private fun StudioCard(title: String, subtitle: String, content: @Composable ColumnScope.() -> Unit) {
    Surface(Modifier.fillMaxWidth(), shape = FilingChrome.shape, color = FilingChrome.surface(), border = FilingChrome.border()) {
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = AppTypography.cardTitle, fontWeight = FontWeight.SemiBold, color = DfThemeColors.textPrimary())
            if (subtitle.isNotBlank()) if (subtitle.isNotBlank()) Text(subtitle, style = AppTypography.meta, color = DfThemeColors.textSecondary())
            content()
        }
    }
}

@Composable
private fun MetricLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f), style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary())
        Text(value, Modifier.weight(1f), style = AppTypography.labelLarge, fontWeight = FontWeight.SemiBold,
            color = DfThemeColors.textPrimary())
    }
}

@Composable
private fun CompetitionSummary(snapshot: DatasetIntelligenceV2) {
    StudioCard("ترکیب آگهی‌دهندگان", "تشخیص نوع آگهی‌دهنده احتمالی است و هویت قطعی مالک را اثبات نمی‌کند.") {
        val labels = mapOf("consultant" to "مشاور", "disguised_consultant" to "مشاور پنهان احتمالی",
            "genuine_personal" to "مالک احتمالی")
        val total = snapshot.advertisers.values.sum()
        if (total == 0) Text("اطلاعات کافی موجود نیست.")
        else {
            val known = labels.keys.sumOf { snapshot.advertisers[it] ?: 0 }
            (labels.map { (key, label) -> label to (snapshot.advertisers[key] ?: 0) } +
                ("نامشخص / سایر" to (total - known).coerceAtLeast(0))).forEach { (label, count) ->
                MetricLine(label, fa(count.toString()))
                LinearProgressIndicator(progress = { (count.toFloat() / total).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(4.dp), color = DfThemeColors.textSecondary())
            }
        }
    }
}

@Composable
private fun QualitySummary(snapshot: DatasetIntelligenceV2, cohort: IntelligenceCohort?) {
    StudioCard("کیفیت و اعتبار داده", "سلامت آگهی بر اساس آخرین وضعیت ثبت‌شده است، نه بررسی زنده.") {
        MetricLine("آگهی انتخاب‌شده", fa(snapshot.counts.selected.toString()))
        MetricLine("آگهی یکتا", fa(snapshot.counts.unique.toString()))
        MetricLine("تکراری حذف‌شده", fa(snapshot.counts.duplicatesRemoved.toString()))
        MetricLine("تاریخ نامعتبر", fa(snapshot.counts.futureRemoved.toString()))
        MetricLine("معامله مبهم", fa(snapshot.counts.ambiguousTransaction.toString()))
        MetricLine("معامله نامشخص", fa(snapshot.counts.unclassifiedTransaction.toString()))
        cohort?.let {
            HorizontalDivider()
            MetricLine("نمونه نامعتبر مالی", fa(it.invalidMetricCount.toString()))
            MetricLine("داده پرت حذف‌شده", fa(it.outlierRemovedCount.toString()))
            MetricLine("نمونه تحلیل‌شده", fa(it.analyzedCount.toString()))
            val score = (it.confidence["score"] as? JsonPrimitive)?.intOrNull
            MetricLine("اطمینان تحلیل", score?.let { n -> fa("$n از 100") } ?: "نامشخص")
        }
    }
}
