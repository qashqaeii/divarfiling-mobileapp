package ir.divarfiling.mobile.feature.filing.insights

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.IconButton
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import ir.divarfiling.mobile.core.design.components.DfAdaptiveKpiRow
import androidx.compose.foundation.layout.consumeWindowInsets
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.divarfiling.mobile.core.AppLinks
import ir.divarfiling.mobile.core.ExternalBrowser
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfDecorIcons
import ir.divarfiling.mobile.core.design.components.DfDetailSkeleton
import ir.divarfiling.mobile.core.design.components.DfEmptyState
import ir.divarfiling.mobile.core.design.components.DfEmptyVariant
import ir.divarfiling.mobile.core.design.components.DfErrorBanner
import ir.divarfiling.mobile.core.design.components.DfHeaderSections
import ir.divarfiling.mobile.core.design.components.DfHubPageHeader
import ir.divarfiling.mobile.core.design.components.DfPullRefresh
import ir.divarfiling.mobile.core.design.components.DfScreenContainerColor
import ir.divarfiling.mobile.feature.filing.components.DatasetWorkspaceNavigation
import ir.divarfiling.mobile.feature.filing.components.DatasetWorkspaceTab
import ir.divarfiling.mobile.feature.filing.components.FilingChrome
import ir.divarfiling.mobile.feature.filing.components.FilingSectionCard
import ir.divarfiling.mobile.feature.filing.components.FilingSectionTitle

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun DatasetInsightsScreen(
    onBack: () -> Unit,
    onListingClick: (String) -> Unit = {},
    onListings: (() -> Unit)? = null,
    onMap: (() -> Unit)? = null,
    viewModel: DatasetInsightsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val insights = state.insights
    var showLegacy by rememberSaveable(state.datasetId) { mutableStateOf(false) }
    var section by rememberSaveable(state.datasetId) { mutableStateOf(state.initialSection) }
    var requestedMode by rememberSaveable(state.datasetId) { mutableStateOf("sale") }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val changeSection: (String) -> Unit = { target ->
        if(section != target) { section = target; scope.launch { listState.scrollToItem(2) } }
    }
    LaunchedEffect(showLegacy) { if(showLegacy && state.insights==null && !state.isLoading) viewModel.load() }
    val workspaceNavigation: @Composable () -> Unit = {
        if (onListings != null && onMap != null) {
            DatasetWorkspaceNavigation(
                selected = DatasetWorkspaceTab.Insights,
                onListings = onListings,
                onInsights = {},
                onMap = onMap,
                compact = true,
            )
        }
    }

    Scaffold(containerColor = DfScreenContainerColor) { padding ->
        DfPullRefresh(
            isRefreshing = state.isRefreshing,
            onRefresh = { viewModel.refreshStudio(showLegacy) },
            modifier = Modifier
                .fillMaxSize()
                .padding(padding).consumeWindowInsets(padding)
                .statusBarsPadding(),
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                state = listState,
                contentPadding = PaddingValues(start = AppSpacing.screenHorizontal,
                    end = AppSpacing.screenHorizontal, bottom = AppSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            ) {
                item {
                    InsightsPageHeader(
                        title = state.intelligence?.dataset?.name ?: insights?.dataset?.name ?: "تحلیل فایل",
                        subtitle = if(showLegacy) "گزارش کلاسیک · مستقل از فیلترهای جدید" else "مرکز تحلیل بازار",
                        onBack = onBack, showLegacy = showLegacy, onToggleLegacy = { showLegacy = !showLegacy; scope.launch { listState.scrollToItem(0) } },
                    )
                }
                item(key = "dataset-workspace-navigation") { workspaceNavigation() }
                if(!showLegacy) {
                    stickyHeader(key = "intelligence-controls") {
                        Box(Modifier.fillMaxWidth().background(DfScreenContainerColor).padding(vertical = 2.dp)) {
                            IntelligenceStudioControls(state, section, requestedMode, changeSection, { requestedMode = it }, viewModel::loadIntelligence)
                        }
                    }
                    item(key = "intelligence-studio") {
                        IntelligenceStudio(state, viewModel::loadIntelligence, viewModel::openValuation,
                            viewModel::loadValuationCatalog, viewModel::updateValuationDraft, viewModel::estimateValuation,
                            viewModel::selectCrmListings, viewModel::loadCrmMatches, viewModel::registerCrmReminder, viewModel::requestEvidence,
                            section = section, requestedMode = requestedMode, onSection = changeSection)
                    }
                }
                if (showLegacy) {
                    stickyHeader(key = "classic-mode-switch") {
                        Surface(onClick = { showLegacy = false; scope.launch { listState.scrollToItem(0) } }, modifier = Modifier.fillMaxWidth(), shape = FilingChrome.shapeSmall, color = FilingChrome.surface(), border = FilingChrome.border()) {
                            Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(DfIcons.BarChart, null, tint = DfThemeColors.primary(), modifier = Modifier.size(20.dp))
                                Text("بازگشت به تحلیل هوشمند", style = AppTypography.labelLarge, color = DfThemeColors.primary(), modifier = Modifier.weight(1f))
                                Icon(DfIcons.ChevronLeft, null, tint = DfThemeColors.primary())
                            }
                        }
                    }
                    if (insights == null) {
                        item {
                            if (state.isLoading) DfDetailSkeleton()
                            else DfEmptyState(title = "گزارش قبلی در دسترس نیست",
                                subtitle = state.error ?: "داده کافی وجود ندارد.",
                                variant = DfEmptyVariant.Error, actionLabel = "تلاش مجدد",
                                onAction = viewModel::refresh)
                        }
                    } else {
                        val snapshot = run {
                            if (insights.quickSnapshot.isEmpty()) {
                                emptyList<InsightBlock>() to emptyList()
                            } else {
                                presentSnapshot(insights.quickSnapshot)
                            }
                        }
                        val opportunities = run {
                            presentElementList(insights.opportunities)
                        }
                        val insightBlocks = run {
                            presentElementList(insights.insights)
                        }
                        val negotiation = run {
                            presentElementList(insights.negotiation)
                        }
                        val hasDetailSections = opportunities.isNotEmpty() ||
                            insightBlocks.isNotEmpty() ||
                            negotiation.isNotEmpty()


                        state.error?.let { error ->
                            item { DfErrorBanner(error) }
                        }
                        item {
                            InsightsOverviewSection(
                                rowCount = insights.meta.rowCount,
                                cleanCount = insights.meta.cleanCount,
                                geoCount = insights.meta.geoCount,
                                filterLabel = insights.meta.filterValueLabel,
                                webUrl = AppLinks.workspaceDataset(state.datasetId),
                            )
                        }
                        item(key = "market-analytics") { MarketAnalyticsDashboard(insights) }
                        item(key = "advanced-analytics") { AdvancedAnalyticsPanel(insights, state, viewModel, onListingClick) }
                        if (snapshot.second.isNotEmpty() || snapshot.first.isNotEmpty()) {
                            item {
                                InsightsSummarySection(
                                    kpis = snapshot.second,
                                    blocks = snapshot.first,
                                )
                            }
                        }
                        insightsGroupedSection(
                            title = "فرصت‌ها",
                            subtitle = "بهترین موقعیت‌های ارزش در این پوشه",
                            icon = DfIcons.Sparkles,
                            blocks = opportunities,
                            style = InsightGroupStyle.Opportunity,
                        )
                        insightsGroupedSection(
                            title = "بینش‌ها",
                            subtitle = "خوانش بازار و الگوهای این فایل",
                            icon = DfIcons.Lightbulb,
                            blocks = insightBlocks,
                            style = InsightGroupStyle.Insight,
                        )
                        insightsGroupedSection(
                            title = "مذاکره",
                            subtitle = "نکات کاربردی برای گفت‌وگو با طرف معامله",
                            icon = DfIcons.Handshake,
                            blocks = negotiation,
                            style = InsightGroupStyle.Negotiation,
                        )
                        if (!hasDetailSections && snapshot.first.isEmpty() && snapshot.second.isEmpty()) {
                            item {
                                DfEmptyState(
                                    title = "بینشی ثبت نشده",
                                    subtitle = "برای این فایل هنوز تحلیل تفصیلی موجود نیست.",
                                    variant = DfEmptyVariant.Empty,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InsightsPageHeader(title: String, subtitle: String, onBack: () -> Unit, showLegacy: Boolean, onToggleLegacy: () -> Unit) {
    Surface(Modifier.fillMaxWidth(), shape = FilingChrome.shapeSmall, color = FilingChrome.surface(), border = FilingChrome.border()) {
        Row(Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) { Icon(DfIcons.ChevronLeft, "بازگشت") }
            Column(Modifier.weight(1f)) {
                Text(title, style = AppTypography.labelLarge, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(subtitle, style = AppTypography.meta, color = DfThemeColors.textSecondary())
            }
            androidx.compose.material3.TextButton(onClick = onToggleLegacy) {
                Text(if(showLegacy) "تحلیل جدید" else "کلاسیک", style = AppTypography.labelSmall)
            }
        }
    }
}

private enum class InsightGroupStyle { Opportunity, Insight, Negotiation }

private fun LazyListScope.insightsGroupedSection(
    title: String,
    subtitle: String,
    icon: ImageVector,
    blocks: List<InsightBlock>,
    style: InsightGroupStyle,
) {
    if (blocks.isEmpty()) return
    item(key = "section-$title") {
        InsightsGroupedSection(
            title = title,
            subtitle = subtitle,
            icon = icon,
            blocks = blocks,
            style = style,
        )
    }
}

@Composable
private fun InsightsOverviewSection(
    rowCount: Int,
    cleanCount: Int,
    geoCount: Int,
    filterLabel: String,
    webUrl: String,
) {
    val context = LocalContext.current
    FilingSectionCard(raised = true) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            FilingSectionTitle(
                title = "نمای کلی",
                subtitle = "شاخص‌های پایهٔ این پوشه",
                icon = DfIcons.Layers,
            )
            DfAdaptiveKpiRow(preferredColumns = 3) {
                OverviewMetric(
                    value = DateUtils.toPersianDigits(rowCount.toString()),
                    label = "کل ردیف‌ها",
                    modifier = Modifier.weight(1f),
                )
                OverviewMetric(
                    value = DateUtils.toPersianDigits(cleanCount.toString()),
                    label = "ردیف‌های تمیز",
                    modifier = Modifier.weight(1f),
                )
                OverviewMetric(
                    value = DateUtils.toPersianDigits(geoCount.toString()),
                    label = "دارای موقعیت",
                    modifier = Modifier.weight(1f),
                )
            }
            if (filterLabel.isNotBlank()) {
                Text(
                    text = filterLabel,
                    style = AppTypography.meta,
                    color = DfThemeColors.textMuted(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            HorizontalDivider(color = DfThemeColors.outlineSubtle().copy(alpha = 0.45f))
            Surface(
                onClick = {
                    if (!ExternalBrowser.open(context, webUrl)) {
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(webUrl)))
                        }
                    }
                },
                shape = FilingChrome.shapeSmall,
                color = DfThemeColors.primary().copy(alpha = 0.08f),
                border = FilingChrome.border(emphasized = true),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 11.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = DfIcons.ExternalLink,
                        contentDescription = null,
                        tint = DfThemeColors.primary(),
                        modifier = Modifier.size(16.dp),
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = "ادامه در میزکار وب",
                            style = AppTypography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = DfThemeColors.primary(),
                        )
                        Text(
                            text = "ابزارهای تکمیلی تحلیل در مرورگر",
                            style = AppTypography.meta,
                            color = DfThemeColors.textMuted(),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Icon(
                        imageVector = DfIcons.ChevronLeft,
                        contentDescription = null,
                        tint = DfThemeColors.primary(),
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun OverviewMetric(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = value,
            style = AppTypography.sectionTitle,
            fontWeight = FontWeight.Bold,
            color = DfThemeColors.textPrimary(),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = label,
            style = AppTypography.labelSmall,
            color = DfThemeColors.textMuted(),
        )
    }
}

@Composable
private fun OverviewMetricDivider() {
    Box(
        modifier = Modifier
            .padding(horizontal = 4.dp)
            .width(1.dp)
            .height(28.dp)
            .background(DfThemeColors.outlineSubtle().copy(alpha = 0.55f)),
    )
}

@Composable
private fun InsightsSummarySection(
    kpis: List<InsightKpi>,
    blocks: List<InsightBlock>,
) {
    FilingSectionCard(raised = true) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            FilingSectionTitle(
                title = "خلاصه تحلیل",
                subtitle = "شاخص‌ها و سیگنال‌های کلیدی",
                icon = DfIcons.BarChart,
            )
            if (kpis.isNotEmpty()) {
                Column {
                    kpis.forEachIndexed { index, kpi ->
                        if (index > 0) {
                            HorizontalDivider(color = DfThemeColors.outlineSubtle().copy(alpha = 0.4f))
                        }
                        InsightFactLine(label = kpi.label, value = kpi.value)
                    }
                }
            }
            blocks.forEachIndexed { index, block ->
                if (kpis.isNotEmpty() || index > 0) {
                    HorizontalDivider(color = DfThemeColors.outlineSubtle().copy(alpha = 0.45f))
                }
                InsightEntryContent(
                    block = block,
                    style = InsightGroupStyle.Insight,
                    index = index + 1,
                    showIndex = false,
                )
            }
        }
    }
}

@Composable
private fun InsightsGroupedSection(
    title: String,
    subtitle: String,
    icon: ImageVector,
    blocks: List<InsightBlock>,
    style: InsightGroupStyle,
) {
    FilingSectionCard(raised = style == InsightGroupStyle.Opportunity) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            FilingSectionTitle(
                title = title,
                subtitle = "$subtitle · ${DateUtils.toPersianDigits(blocks.size.toString())} مورد",
                icon = icon,
            )
            blocks.forEachIndexed { index, block ->
                if (index > 0) {
                    HorizontalDivider(color = DfThemeColors.outlineSubtle().copy(alpha = 0.42f))
                }
                InsightEntryContent(
                    block = block,
                    style = style,
                    index = index + 1,
                    showIndex = style != InsightGroupStyle.Opportunity || block.rank == null,
                )
            }
        }
    }
}

@Composable
private fun InsightEntryContent(
    block: InsightBlock,
    style: InsightGroupStyle,
    index: Int,
    showIndex: Boolean,
) {
    val tipLike = isTipLike(block)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (tipLike) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Text(
                    text = DateUtils.toPersianDigits(index.toString()),
                    style = AppTypography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = DfThemeColors.primary(),
                    modifier = Modifier.padding(top = 2.dp),
                )
                Text(
                    text = block.body.ifBlank { block.title },
                    style = AppTypography.bodyDescription,
                    color = DfThemeColors.textPrimary(),
                    modifier = Modifier.weight(1f),
                )
            }
            return
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top,
        ) {
            when {
                style == InsightGroupStyle.Opportunity && block.rank != null -> {
                    Text(
                        text = DateUtils.toPersianDigits(block.rank.toString()),
                        style = AppTypography.sectionTitle,
                        fontWeight = FontWeight.Bold,
                        color = DfThemeColors.primary(),
                    )
                }
                showIndex && style != InsightGroupStyle.Opportunity -> {
                    Text(
                        text = DateUtils.toPersianDigits(index.toString()),
                        style = AppTypography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = DfThemeColors.textMuted(),
                        modifier = Modifier.padding(top = 3.dp),
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Text(
                            text = block.title,
                            style = AppTypography.cardTitle,
                            fontWeight = FontWeight.Bold,
                            color = DfThemeColors.textPrimary(),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (block.subtitle.isNotBlank()) {
                            Text(
                                text = block.subtitle,
                                style = AppTypography.meta,
                                color = DfThemeColors.textMuted(),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    block.stars?.takeIf { it.isNotBlank() }?.let { stars ->
                        Text(
                            text = stars,
                            style = AppTypography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = DfThemeColors.warning(),
                        )
                    }
                }

                val metaBits = buildList {
                    block.badge?.takeIf { it.isNotBlank() }?.let(::add)
                    block.amenityTierLabel?.takeIf { it.isNotBlank() }?.let(::add)
                }
                if (metaBits.isNotEmpty()) {
                    Text(
                        text = metaBits.joinToString(" · "),
                        style = AppTypography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (block.badge != null) DfThemeColors.success() else DfThemeColors.primary(),
                    )
                }

                block.priceLine?.takeIf { it.isNotBlank() }?.let { price ->
                    Text(
                        text = price,
                        style = AppTypography.bodyDescription,
                        fontWeight = FontWeight.Bold,
                        color = DfThemeColors.primary(),
                    )
                }

                if (block.body.isNotBlank()) {
                    Text(
                        text = block.body,
                        style = AppTypography.bodyDescription,
                        color = DfThemeColors.textSecondary(),
                    )
                }

                if (block.amenities.isNotEmpty()) {
                    val amenityLine = block.amenities.joinToString(" · ") { amenity ->
                        val state = when (amenity.state) {
                            InsightAmenityState.YES -> "دارد"
                            InsightAmenityState.NO -> "ندارد"
                            InsightAmenityState.UNKNOWN -> "؟"
                        }
                        "${amenity.label} $state"
                    }
                    Text(
                        text = amenityLine,
                        style = AppTypography.meta,
                        color = DfThemeColors.textMuted(),
                    )
                }

                if (block.facts.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        block.facts.forEach { fact ->
                            InsightFactLine(
                                label = fact.label,
                                value = fact.value,
                                compact = true,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InsightFactLine(
    label: String,
    value: String,
    compact: Boolean = false,
) {
    val stacked = value.contains('\n') || value.length > 42
    if (stacked) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = if (compact) 4.dp else 8.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(label, style = AppTypography.labelSmall, color = DfThemeColors.textMuted())
            Text(value, style = AppTypography.bodyDescription, color = DfThemeColors.textPrimary())
        }
        return
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = if (compact) 4.dp else 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            style = AppTypography.labelSmall,
            color = DfThemeColors.textMuted(),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            modifier = Modifier.weight(1.1f),
            style = AppTypography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = DfThemeColors.textPrimary(),
        )
    }
}

private fun isTipLike(block: InsightBlock): Boolean {
    if (block.kind == InsightBlockKind.OPPORTUNITY) return false
    if (block.facts.isNotEmpty() || block.amenities.isNotEmpty()) return false
    if (!block.priceLine.isNullOrBlank() || !block.badge.isNullOrBlank()) return false
    if (block.body.isBlank()) return false
    if (block.title.isBlank()) return true
    val tipTitle = block.title.matches(Regex("""^(نکته|مورد)\s*\d+$"""))
    return tipTitle || (block.title.length <= 12 && block.subtitle.isBlank())
}
