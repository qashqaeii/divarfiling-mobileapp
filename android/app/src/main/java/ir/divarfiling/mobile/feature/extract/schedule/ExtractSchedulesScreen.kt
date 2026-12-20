package ir.divarfiling.mobile.feature.extract.schedule

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Surface
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.components.DfModalBottomSheet
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold
import ir.divarfiling.mobile.feature.filing.components.FilingChrome
import ir.divarfiling.mobile.feature.extract.ExtractWorkspaceRow
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import ir.divarfiling.mobile.core.design.components.DfSnackbarHost as SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.components.DfCardListSkeleton
import ir.divarfiling.mobile.core.design.components.DfDecorIcons
import ir.divarfiling.mobile.core.design.components.DfEmptyState
import ir.divarfiling.mobile.core.design.components.DfEmptyVariant
import ir.divarfiling.mobile.core.design.components.DfErrorBanner
import ir.divarfiling.mobile.core.design.components.DfHeaderSections
import ir.divarfiling.mobile.core.design.components.DfHubPageHeader
import ir.divarfiling.mobile.core.design.components.DfPullRefresh
import ir.divarfiling.mobile.core.design.components.DfScreenContainerColor
import ir.divarfiling.mobile.feature.extract.schedule.components.ScheduleCard
import ir.divarfiling.mobile.feature.extract.schedule.components.ScheduleSummaryHero

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExtractSchedulesScreen(
    onBack: () -> Unit,
    viewModel: ExtractSchedulesViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var filter by rememberSaveable { mutableStateOf("all") }
    var summaryOpen by rememberSaveable { mutableStateOf(false) }
    val visibleSchedules = state.schedules.filter { when(filter) { "active" -> it.isEnabled; "paused" -> !it.isEnabled; "running" -> it.lastStatus == "running"; else -> true } }

    LaunchedEffect(state.successMessage, state.error) {
        state.successMessage?.let {
            snackbar.showSnackbar(it)
            viewModel.clearMessage()
        }
        if (state.schedules.isNotEmpty()) {
            state.error?.let {
                snackbar.showSnackbar(it)
                viewModel.clearMessage()
            }
        }
    }

    val hasRunningSchedule = state.schedules.any { it.lastStatus == "running" }
    LaunchedEffect(hasRunningSchedule) {
        if (!hasRunningSchedule) return@LaunchedEffect
        while (true) {
            kotlinx.coroutines.delay(5_000)
            viewModel.refresh()
        }
    }

    Scaffold(
        containerColor = DfScreenContainerColor,
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        DfPullRefresh(
            isRefreshing = state.isRefreshing,
            onRefresh = viewModel::refresh,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding)
                .statusBarsPadding(),
        ) {
            LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = AppSpacing.lg), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                item(key = "header") {
                    Surface(Modifier.fillMaxWidth().padding(horizontal = AppSpacing.screenHorizontal), shape = FilingChrome.shapeSmall, color = FilingChrome.surface(), border = FilingChrome.border()) {
                        Row(Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) { Icon(DfIcons.ChevronLeft, "بازگشت") }
                            Column(Modifier.weight(1f)) {
                                Text("زمان‌بندی استخراج", style = AppTypography.sectionTitle, fontWeight = FontWeight.Bold)
                                Text("اجرای دوره‌ای روی دستگاه", style = AppTypography.meta, color = DfThemeColors.textSecondary())
                            }
                            IconButton(onClick = { summaryOpen = true }, enabled = state.schedules.isNotEmpty(), modifier = Modifier.size(48.dp)) { Icon(DfIcons.BarChart, "آمار زمان‌بندی‌ها", tint = DfThemeColors.textSecondary()) }
                        }
                    }
                }
                state.error?.let { error -> item { DfErrorBanner(error, modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal)) } }
                if(state.isLoading && state.schedules.isEmpty()) item { DfCardListSkeleton(count = 3, itemHeight = 112.dp, modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal)) }
                else if(state.schedules.isEmpty()) item {
                    DfEmptyState(title = if(state.error != null) "دریافت زمان‌بندی‌ها ناموفق بود" else "زمان‌بندی ثبت نشده",
                        subtitle = if(state.error != null) "اتصال را بررسی کنید." else "از صفحه استخراج، تنظیمات موردنظر را زمان‌بندی کنید.",
                        variant = if(state.error != null) DfEmptyVariant.Error else DfEmptyVariant.Empty,
                        actionLabel = if(state.error != null) "تلاش مجدد" else "بازگشت به استخراج",
                        onAction = if(state.error != null) viewModel::refresh else onBack,
                        modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal))
                } else {
                    item(key = "scope") {
                        Column(Modifier.padding(horizontal = AppSpacing.screenHorizontal), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf(listOf("all" to "همه", "active" to "فعال"), listOf("paused" to "متوقف", "running" to "در حال اجرا")).forEach { options ->
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    options.forEach { (id,label) ->
                                        val count = when(id) { "active" -> state.schedules.count { it.isEnabled }; "paused" -> state.schedules.count { !it.isEnabled }; "running" -> state.schedules.count { it.lastStatus == "running" }; else -> state.schedules.size }
                                        Surface(onClick = { filter = id }, modifier = Modifier.weight(1f), shape = FilingChrome.shapeSmall, color = if(filter == id) DfThemeColors.surfaceVariant() else FilingChrome.surface(), border = androidx.compose.foundation.BorderStroke(1.dp, if (filter == id) DfThemeColors.textSecondary() else DfThemeColors.outlineSubtle())) {
                                            Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically) {
                                                Text(label, style = AppTypography.labelSmall)
                                                Text(DateUtils.toPersianDigits(count.toString()), style = AppTypography.labelLarge, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    if(visibleSchedules.isEmpty()) item { Text("در این وضعیت زمان‌بندی‌ای وجود ندارد.", Modifier.padding(horizontal = AppSpacing.screenHorizontal, vertical = 16.dp), style = AppTypography.meta) }
                    items(visibleSchedules, key = { it.id }) { schedule ->
                        ScheduleCard(schedule = schedule, runs = state.expandedRuns[schedule.id],
                            onToggle = { viewModel.toggleSchedule(schedule.id) }, onRunNow = { viewModel.runNow(schedule.id) },
                            onDelete = { viewModel.deleteSchedule(schedule.id) }, onToggleRuns = { viewModel.loadRuns(schedule.id) },
                            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal))
                    }
                }
            }
        }
    }
    if(summaryOpen) DfModalBottomSheet(onDismissRequest = { summaryOpen = false }) {
        DfSheetScaffold(title = "آمار زمان‌بندی‌ها", onClose = { summaryOpen = false }, compactContent = true) {
            ScheduleSummaryHero(state.schedules)
        }
    }
}
