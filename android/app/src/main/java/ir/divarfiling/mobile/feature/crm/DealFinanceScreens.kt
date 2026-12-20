package ir.divarfiling.mobile.feature.crm

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import ir.divarfiling.mobile.core.design.components.DfSnackbarHost as SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DivarFilingTheme
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.FormatUtils
import ir.divarfiling.mobile.core.design.components.DfAdaptiveFieldRow
import ir.divarfiling.mobile.core.design.components.DfTextField
import ir.divarfiling.mobile.core.design.components.DfCardListSkeleton
import ir.divarfiling.mobile.core.design.components.DfDetailPageHeader
import ir.divarfiling.mobile.core.design.components.DfEmptyState
import ir.divarfiling.mobile.core.design.components.DfEmptyVariant
import ir.divarfiling.mobile.core.design.components.DfErrorBanner
import ir.divarfiling.mobile.core.design.components.DfModalBottomSheet
import ir.divarfiling.mobile.core.design.components.DfPullRefresh
import ir.divarfiling.mobile.core.design.components.DfScreenContainerColor
import ir.divarfiling.mobile.feature.crm.components.DealsSheetActions
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold
import ir.divarfiling.mobile.core.design.components.DfCompactSheetSection
import ir.divarfiling.mobile.core.network.DealFinanceDashboardData
import ir.divarfiling.mobile.core.network.DealFinanceDealRowDto
import ir.divarfiling.mobile.core.network.DealFinanceDefaultsDto
import ir.divarfiling.mobile.core.network.DealFinanceKpisDto
import ir.divarfiling.mobile.core.network.DealFinanceMonthDto
import ir.divarfiling.mobile.core.network.DealFinancePayoutDto

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DealFinanceDashboardScreen(
    onBack: () -> Unit,
    onDealClick: (Long) -> Unit,
    viewModel: DealFinanceViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var financeSection by rememberSaveable { mutableStateOf("deals") }
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(state.successMessage, state.error) {
        state.successMessage?.let { snackbar.showSnackbar(it); viewModel.clearMessage() }
        state.error?.let { snackbar.showSnackbar(it); viewModel.clearMessage() }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.systemBars.union(WindowInsets.displayCutout),
        containerColor = DfScreenContainerColor,
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)) {
            FinanceHeader(
                periodLabel = state.dashboard?.periodLabel.orEmpty(),
                onBack = onBack,
                onSettings = if (state.dashboard != null) { { viewModel.toggleSettings(true) } } else null,
            )
            DfPullRefresh(
                isRefreshing = state.isRefreshing,
                onRefresh = viewModel::refresh,
                modifier = Modifier.weight(1f),
            ) {
                when {
                    state.isLoading && state.dashboard == null -> DfCardListSkeleton()
                    state.dashboard != null -> {
                        val dash = state.dashboard!!
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(bottom = AppSpacing.lg),
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                        ) {
                            state.error?.let { err ->
                                item {
                                    DfErrorBanner(
                                        message = err,
                                        modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                                    )
                                }
                            }
                            item {
                                FinancePeriodRow(
                                    periods = dash.periods.map { it.id to it.label },
                                    selected = dash.period,
                                    onSelect = viewModel::selectPeriod,
                                )
                            }
                            item { FinanceHero(dash.kpis) }
                            item {
                                FinanceLinearTabs(
                                    options = listOf("deals" to "معاملات", "stats" to "شاخص‌ها", "payout" to "سهم و تسویه", "forecast" to "روند و پیش‌بینی"),
                                    selected = financeSection, onSelect = { financeSection = it }, underline = true,
                                )
                            }
                            if(financeSection == "stats") item { FinanceKpiGrid(dash.kpis) }
                            if(financeSection == "payout") {
                                item { FinanceSplitCard(dash) }
                                item { FinancePayoutCard(dash.payout) }
                            }
                            if(financeSection == "forecast") {
                                item { FinanceMonthlyCard(dash.monthly) }
                                item { FinanceForecastCard(dash) }
                            }
                            if (financeSection == "deals" && dash.deals.isEmpty()) {
                                item {
                                    DfEmptyState(
                                        title = "معامله بسته‌شده‌ای در این بازه نیست",
                                        subtitle = "با بستن معاملات، درآمد مشاور و سهم املاک اینجا دیده می‌شود.",
                                        variant = DfEmptyVariant.NoResults,
                                        modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                                    )
                                }
                            } else if(financeSection == "deals") {
                                item {
                                    Row(Modifier.fillMaxWidth().padding(horizontal = AppSpacing.screenHorizontal, vertical = AppSpacing.xs),
                                        horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text("معاملات بسته‌شده", style = AppTypography.cardTitle, color = DfThemeColors.textPrimary())
                                        Text(DateUtils.toPersianDigits(dash.kpis.closedCount.toString()) + " معامله",
                                            style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                                    }
                                }
                                items(dash.deals, key = { it.id }) { row ->
                                    FinanceDealRow(
                                        row = row,
                                        onClick = { onDealClick(row.id) },
                                        modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                                    )
                                }
                            }
                        }
                    }
                    else -> {
                        DfErrorBanner(
                            message = state.error ?: "بارگذاری داشبورد مالی ممکن نشد",
                            modifier = Modifier.padding(AppSpacing.screenHorizontal),
                        )
                    }
                }
            }
        }
    }

    if (state.showSettings) {
        DfModalBottomSheet(onDismissRequest = { viewModel.toggleSettings(false) }) {
            FinanceDefaultsSheet(
                defaults = state.editDefaults,
                isSubmitting = state.isSubmitting,
                onSaleBuyerChange = viewModel::onSaleBuyerChange,
                onSaleSellerChange = viewModel::onSaleSellerChange,
                onRentBuyerChange = viewModel::onRentBuyerChange,
                onRentSellerChange = viewModel::onRentSellerChange,
                onAdvisorChange = viewModel::onDefaultAdvisorChange,
                onAgencyChange = viewModel::onDefaultAgencyChange,
                onSave = viewModel::saveSettings,
                onDismiss = { viewModel.toggleSettings(false) },
            )
        }
    }
}

@Composable
private fun FinanceHeader(periodLabel: String, onBack: () -> Unit, onSettings: (() -> Unit)?) {
    DfDetailPageHeader(
        title = "مالی معاملات",
        subtitle = periodLabel.takeIf { it.isNotBlank() },
        onBack = onBack,
        framed = false,
        actions = {
            onSettings?.let { settings ->
                IconButton(onClick = settings, modifier = Modifier.size(48.dp)) {
                    Icon(DfIcons.Settings, "پیش‌فرض کمیسیون", tint = DfThemeColors.textSecondary())
                }
            }
        },
    )
}

@Composable
private fun FinancePeriodRow(periods: List<Pair<String, String>>, selected: String, onSelect: (String) -> Unit) {
    FinanceLinearTabs(periods, selected, onSelect, underline = false)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FinanceLinearTabs(
    options: List<Pair<String, String>>,
    selected: String,
    onSelect: (String) -> Unit,
    underline: Boolean,
) {
    Column(Modifier.fillMaxWidth().padding(horizontal = AppSpacing.screenHorizontal)) {
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
            options.forEach { (id, label) ->
                val active = id == selected
                Surface(onClick = { onSelect(id) }, color = Color.Transparent,
                    modifier = Modifier.semantics { this.selected = active }) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.heightIn(min = if (underline) 46.dp else 48.dp)
                            .padding(horizontal = 8.dp, vertical = 6.dp), contentAlignment = Alignment.Center) {
                            Text(label, style = AppTypography.labelLarge,
                                color = if (active) DfThemeColors.primary() else DfThemeColors.textSecondary(),
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal)
                        }
                        if (underline) Box(Modifier.height(2.dp).width(28.dp).background(
                            if (active) DfThemeColors.primary() else Color.Transparent))
                    }
                }
            }
        }
        if (underline) HorizontalDivider(color = DfThemeColors.outlineSubtle())
    }
}

private fun financeMoney(amount: Long): String = DateUtils.toPersianDigits(FormatUtils.formatPriceToman(amount))

/** One unframed summary surface, not three competing KPI cards. */
@Composable
private fun FinanceHero(kpis: DealFinanceKpisDto) {
    Surface(shape = AppShapes.CardSmall, color = DfThemeColors.surface(),
        modifier = Modifier.fillMaxWidth().padding(horizontal = AppSpacing.screenHorizontal)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(DfIcons.Coins, null, modifier = Modifier.size(19.dp), tint = DfThemeColors.textSecondary())
                Text("درآمد مشاور", style = AppTypography.labelLarge, color = DfThemeColors.textSecondary())
            }
            Text(financeMoney(kpis.advisorIncome), style = AppTypography.statNumber,
                color = DfThemeColors.textPrimary(), fontWeight = FontWeight.Bold)
            HorizontalDivider(color = DfThemeColors.outlineSubtle())
            FinanceMetricPair("سهم املاک", kpis.agencyIncome, "حجم معاملات", kpis.volume)
        }
    }
}

@Composable
private fun FinanceMetric(label: String, value: Long, modifier: Modifier = Modifier, tint: Color = DfThemeColors.textPrimary()) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
        Text(financeMoney(value), style = AppTypography.cardTitle, color = tint)
    }
}

/** Stack only on narrow windows or large text; never truncate an amount. */
@Composable
private fun FinanceMetricPair(
    firstLabel: String, firstAmount: Long, secondLabel: String, secondAmount: Long,
    firstTint: Color = DfThemeColors.textPrimary(), secondTint: Color = DfThemeColors.textPrimary(),
) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val stack = maxWidth < 300.dp || LocalDensity.current.fontScale > 1.25f
        if (stack) {
            Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                FinanceMetric(firstLabel, firstAmount, tint = firstTint)
                FinanceMetric(secondLabel, secondAmount, tint = secondTint)
            }
        } else {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                FinanceMetric(firstLabel, firstAmount, Modifier.weight(1f), firstTint)
                FinanceMetric(secondLabel, secondAmount, Modifier.weight(1f), secondTint)
            }
        }
    }
}

@Composable
private fun FinanceKpiGrid(kpis: DealFinanceKpisDto) {
    Surface(shape = AppShapes.CardSmall, color = DfThemeColors.surface(),
        modifier = Modifier.fillMaxWidth().padding(horizontal = AppSpacing.screenHorizontal)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
            FinanceMetricPair("کمیسیون کل", kpis.commissionTotal, "خالص شما", kpis.netIncome,
                secondTint = if (kpis.netIncome >= 0) DfThemeColors.success() else DfThemeColors.error())
            HorizontalDivider(color = DfThemeColors.outlineSubtle())
            FinanceMetricPair("وصول‌شده", kpis.received, "معوق", kpis.outstanding,
                firstTint = DfThemeColors.success(),
                secondTint = if (kpis.outstanding > 0) DfThemeColors.warning() else DfThemeColors.textPrimary())
        }
    }
}

@Composable
private fun FinanceSplitCard(dash: DealFinanceDashboardData) {
    val advisor = dash.split.advisorPercent.coerceIn(0, 100)
    val agency = (100 - advisor).coerceAtLeast(0)
    FinancePanel("تقسیم کمیسیون") {
        Row(Modifier.fillMaxWidth().clip(AppShapes.Chip).height(6.dp)) {
            if (advisor > 0) Box(Modifier.weight(advisor.toFloat()).height(6.dp).background(DfThemeColors.success()))
            if (agency > 0) Box(Modifier.weight(agency.toFloat()).height(6.dp).background(DfThemeColors.textMuted()))
        }
        FinanceMetricPair("مشاور · ${DateUtils.toPersianDigits(advisor.toString())}٪", dash.split.advisor,
            "املاک · ${DateUtils.toPersianDigits(agency.toString())}٪", dash.split.agency)
    }
}

@Composable
private fun FinancePanel(title: String, content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) {
    Surface(shape = AppShapes.CardSmall, color = DfThemeColors.surface(),
        modifier = Modifier.fillMaxWidth().padding(horizontal = AppSpacing.screenHorizontal)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
            Text(title, style = AppTypography.cardTitle, color = DfThemeColors.textPrimary())
            content()
        }
    }
}

@Composable
private fun FinancePayoutCard(rows: List<DealFinancePayoutDto>) {
    FinancePanel("وصول کمیسیون") {
        if (rows.isEmpty()) Text("وضعیت وصول ثبت نشده", style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary())
        rows.forEachIndexed { index, row ->
            FinanceLedgerRow("${row.label} · ${DateUtils.toPersianDigits(row.count.toString())}", row.amount,
                if (row.status == "paid") DfThemeColors.success() else DfThemeColors.textPrimary())
            if (index < rows.lastIndex) HorizontalDivider(color = DfThemeColors.outlineSubtle())
        }
    }
}

@Composable
private fun FinanceLedgerRow(label: String, amount: Long, tint: Color = DfThemeColors.textPrimary()) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Text(label, modifier = Modifier.weight(0.8f), style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary())
        Text(financeMoney(amount), modifier = Modifier.weight(1.2f), style = AppTypography.labelLarge,
            color = tint, textAlign = TextAlign.End)
    }
}

@Composable
private fun FinanceMonthlyCard(months: List<DealFinanceMonthDto>) {
    val maxAdvisor = months.maxOfOrNull { it.advisor.coerceAtLeast(0L) }?.coerceAtLeast(1L) ?: 1L
    FinancePanel("روند درآمد مشاور · شش ماه") {
        if (months.isEmpty()) Text("هنوز داده‌ای برای نمایش نیست", style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary())
        months.forEach { month ->
            FinanceLedgerRow(month.label, month.advisor)
            Box(Modifier.fillMaxWidth().height(4.dp).clip(AppShapes.Chip).background(DfThemeColors.surfaceVariant())) {
                val fraction = (month.advisor.coerceAtLeast(0L).toDouble() / maxAdvisor.toDouble()).toFloat().coerceIn(0f, 1f)
                if (fraction > 0f) Box(Modifier.fillMaxWidth(fraction).height(4.dp).background(DfThemeColors.success()))
            }
        }
    }
}

@Composable
private fun FinanceForecastCard(dash: DealFinanceDashboardData) {
    FinancePanel("پیش‌بینی قیف فعال") {
        Text(DateUtils.toPersianDigits(dash.forecast.activeCount.toString()) + " معامله فعال",
            style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary())
        FinanceMetric("سهم مورد انتظار مشاور", dash.forecast.weightedAdvisor)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FinanceDealRow(row: DealFinanceDealRowDto, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(onClick = onClick, shape = AppShapes.CardSmall, color = DfThemeColors.surface(), modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Text(row.title, modifier = Modifier.weight(1f), style = AppTypography.cardTitle,
                    color = DfThemeColors.textPrimary())
                Icon(DfIcons.ChevronLeft, null, tint = DfThemeColors.textMuted(), modifier = Modifier.size(18.dp))
            }
            val subtitle = listOf(row.customerName, row.dealKindLabel, row.payoutStatusLabel).filter { it.isNotBlank() }.joinToString(" · ")
            if (subtitle.isNotBlank()) Text(subtitle, style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
            FinanceMetricPair("سهم شما", row.advisorCommission, "سهم املاک", row.agencyCommission)
        }
    }
}

@Preview(showBackground = true, widthDp = 360, name = "Finance dashboard light")
@Preview(showBackground = true, widthDp = 393, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES, name = "Finance dashboard dark")
@Composable
private fun FinanceDashboardPreview() {
    DivarFilingTheme {
        val kpis = DealFinanceKpisDto(advisorIncome = 185_000_000L, agencyIncome = 79_000_000L,
            volume = 26_400_000_000L, commissionTotal = 264_000_000L, netIncome = 178_000_000L,
            received = 160_000_000L, outstanding = 104_000_000L, closedCount = 4)
        Surface(color = DfScreenContainerColor) {
            Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                FinanceHeader("ماه جاری", {}, {})
                FinancePeriodRow(listOf("month" to "ماه جاری", "quarter" to "سه ماه", "year" to "سال جاری"), "month", {})
                FinanceHero(kpis)
                FinanceLinearTabs(listOf("deals" to "معاملات", "stats" to "شاخص‌ها", "payout" to "سهم و تسویه",
                    "forecast" to "روند و پیش‌بینی"), "deals", {}, true)
                FinanceDealRow(DealFinanceDealRowDto(id = 1, title = "فروش آپارتمان جردن",
                    customerName = "محمد رضایی", payoutStatusLabel = "وصول‌شده", dealKindLabel = "فروش",
                    advisorCommission = 87_500_000L, agencyCommission = 37_500_000L), {},
                    Modifier.padding(horizontal = AppSpacing.screenHorizontal))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FinanceDefaultsSheet(
    defaults: DealFinanceDefaultsDto,
    isSubmitting: Boolean,
    onSaleBuyerChange: (String) -> Unit,
    onSaleSellerChange: (String) -> Unit,
    onRentBuyerChange: (String) -> Unit,
    onRentSellerChange: (String) -> Unit,
    onAdvisorChange: (String) -> Unit,
    onAgencyChange: (String) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
) {
    DfSheetScaffold(
        compactContent = true,
        title = "پیش‌فرض کمیسیون",
        bodyHeightFraction = 0.86f,
        subtitle = "برای معاملات جدید اعمال می‌شود",
        icon = DfIcons.Settings,
        iconTint = DfThemeColors.textSecondary(),
        onClose = onDismiss,
        footer = {
            DealsSheetActions(
                primaryText = if (isSubmitting) "در حال ذخیره…" else "ذخیره پیش‌فرض",
                onPrimary = onSave,
                primaryEnabled = !isSubmitting,
                isSubmitting = isSubmitting,
                onSecondary = onDismiss,
            )
        },
    ) {
        DfCompactSheetSection(title = "فروش") {
            DfAdaptiveFieldRow {
                DfTextField(value = defaults.saleBuyerRate.toString(), onValueChange = onSaleBuyerChange,
                    label = "نرخ خریدار (٪)", modifier = Modifier.weight(1f), enabled = !isSubmitting,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                DfTextField(value = defaults.saleSellerRate.toString(), onValueChange = onSaleSellerChange,
                    label = "نرخ فروشنده (٪)", modifier = Modifier.weight(1f), enabled = !isSubmitting,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
            }
        }
        DfCompactSheetSection(title = "اجاره") {
            DfAdaptiveFieldRow {
                DfTextField(value = defaults.rentBuyerRate.toString(), onValueChange = onRentBuyerChange,
                    label = "نرخ مستأجر (٪)", modifier = Modifier.weight(1f), enabled = !isSubmitting,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                DfTextField(value = defaults.rentSellerRate.toString(), onValueChange = onRentSellerChange,
                    label = "نرخ مالک (٪)", modifier = Modifier.weight(1f), enabled = !isSubmitting,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
            }
        }
        DfCompactSheetSection(title = "تقسیم دفتر") {
            DfAdaptiveFieldRow {
                DfTextField(value = defaults.advisorSharePercent.toString(), onValueChange = onAdvisorChange,
                    label = "سهم مشاور (٪)", modifier = Modifier.weight(1f), enabled = !isSubmitting,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                DfTextField(value = defaults.agencySharePercent.toString(), onValueChange = onAgencyChange,
                    label = "سهم املاک (٪)", modifier = Modifier.weight(1f), enabled = !isSubmitting,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740, name = "Finance defaults compact")
@Preview(showBackground = true, widthDp = 393, heightDp = 852,
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES, name = "Finance defaults dark")
@Composable
private fun FinanceDefaultsPreview() {
    DivarFilingTheme {
        Surface(color = DfThemeColors.surface()) {
            FinanceDefaultsSheet(DealFinanceDefaultsDto(), false, {}, {}, {}, {}, {}, {}, {}, {})
        }
    }
}
