package ir.divarfiling.mobile.feature.extract

import ir.divarfiling.mobile.core.design.components.DfStableOutlinedTextField

import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.platform.LocalFocusManager
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.components.DfModalBottomSheet
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold
import ir.divarfiling.mobile.feature.filing.components.FilingChrome
import ir.divarfiling.mobile.core.design.components.DfRevealPattern
import ir.divarfiling.mobile.core.design.components.dfMotionReveal

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import android.content.Intent
import android.net.Uri
import ir.divarfiling.mobile.core.AppLinks
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.components.DfAdaptiveFieldRow
import ir.divarfiling.mobile.core.design.components.DfUnifiedButton
import ir.divarfiling.mobile.core.design.components.DfButtonKind
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.DivarFilingTheme
import ir.divarfiling.mobile.core.design.components.DfContinueOnWebRow
import ir.divarfiling.mobile.core.design.components.DfCard
import ir.divarfiling.mobile.core.design.components.DfErrorBanner
import ir.divarfiling.mobile.core.design.components.DfPrimaryButton
import ir.divarfiling.mobile.core.design.components.DfPullRefresh
import ir.divarfiling.mobile.core.design.components.DfStatusBanner
import ir.divarfiling.mobile.core.design.components.DfStatusTone
import ir.divarfiling.mobile.core.design.components.LicenseGateBanner
import ir.divarfiling.mobile.feature.extract.components.ExtractBatchCard
import ir.divarfiling.mobile.feature.extract.components.ExtractFiltersCard
import ir.divarfiling.mobile.feature.extract.components.ExtractHeader
import ir.divarfiling.mobile.feature.extract.components.ExtractLoadingExperience
import ir.divarfiling.mobile.feature.extract.components.ExtractLocationCard
import ir.divarfiling.mobile.feature.extract.components.ExtractResultSummaryCard
import ir.divarfiling.mobile.feature.extract.components.ExtractScheduleCard
import ir.divarfiling.mobile.feature.extract.components.ExtractStartButton
import ir.divarfiling.mobile.feature.extract.components.ExtractStatsCard
import ir.divarfiling.mobile.feature.extract.components.extractPhaseFromProgress
import ir.divarfiling.mobile.feature.extract.components.formatAverageTimeLabel
import ir.divarfiling.mobile.feature.extract.components.formatSuccessfulCountLabel
import ir.divarfiling.mobile.feature.extract.components.formatLastExtractionLabel
import ir.divarfiling.mobile.feature.extract.components.rememberDebouncedQuery

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExtractScreen(
    onViewDataset: (String) -> Unit,
    onOpenSchedules: () -> Unit = {},
    onBack: () -> Unit = {},
    onNotificationsClick: () -> Unit = {},
    onMenuClick: () -> Unit = {},
    onNavigatePlans: () -> Unit = {},
    viewModel: ExtractViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val density = LocalDensity.current
    val keyboardVisible = WindowInsets.ime.getBottom(density) > 0
    fun openWeb(url: String) {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }
    val canExtract = state.license.canUseLightExtract && state.gateMessage == null
    val tx = ExtractCategories.transactionTypes.firstOrNull { it.label == state.transactionType }
    val subcategories = tx?.subcategories.orEmpty()
    val districtName = state.districts.firstOrNull { it.id == state.districtId }?.name
    var panel by rememberSaveable { mutableStateOf<String?>(null) }
    var confirmCancel by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(state.isRunning) { if (!state.isRunning) confirmCancel = false }
    val focus = LocalFocusManager.current
    val advancedCount = listOf(state.priceMin, state.priceMax, state.depositMin, state.depositMax, state.rentMin, state.rentMax, state.areaMin, state.areaMax, state.yearMin, state.yearMax, state.rooms).count { it.isNotBlank() }
    val locationLabel = listOfNotNull(state.cityName.takeIf { it.isNotBlank() }, districtName).joinToString(" · ").ifBlank { "انتخاب شهر و محله" }
    LaunchedEffect(state.isRunning) { if(state.isRunning) panel = null }

    rememberDebouncedQuery(state.placeQuery) { viewModel.onPlaceSearchDebounced(it) }
    val listState = rememberLazyListState()
    LaunchedEffect(state.isRunning, state.lastDatasetId, state.error) {
        if (state.isRunning || state.lastDatasetId != null || state.error != null) {
            if(state.error != null && panel == "schedule") panel = null
            listState.scrollToItem(0)
        }
    }

    DfPullRefresh(
        isRefreshing = false,
        onRefresh = viewModel::refreshGate,
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .imePadding(),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(bottom = AppSpacing.md),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        ) {
            item {
                ExtractHeader(
                    userName = state.userName,
                    notificationCount = state.notificationBadgeCount,
                    onNotificationsClick = onNotificationsClick,
                    onMenuClick = onMenuClick,
                    onBack = onBack,
                )
            }


            state.gateMessage?.takeUnless { state.isRunning }?.let { gate ->
                item {
                    LicenseGateBanner(
                        message = gate,
                        onBuyLicense = onNavigatePlans,
                        onOpenDashboard = { openWeb(AppLinks.DASHBOARD_LICENSES) },
                        onRefresh = viewModel::refreshGate,
                        buyLabel = if (state.license.canRenew || state.license.expiringSoon || !state.license.valid && state.license.status == "expired") "تمدید لایسنس" else "خرید لایسنس",
                        title = if (state.license.canRenew || state.license.status == "expired") "لایسنس منقضی شده" else "لایسنس فعال نیست",
                        modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                    )
                }
            }

            if (!state.isRunning && state.gateMessage == null && !state.canExtractNow && state.remainingToday != null) {
                item {
                    DfStatusBanner(
                        message = "سقف استخراج روزانه تکمیل شده است. فردا دوباره تلاش کنید.",
                        tone = DfStatusTone.Warning,
                        title = "محدودیت روزانه",
                        modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                    )
                }
            }

            if (state.isRunning) {
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                    ) {
                        ExtractLoadingExperience(
                            phase = extractPhaseFromProgress(
                                state.progressCurrent,
                                state.progressTotal,
                                state.isRunning,
                            ),
                            progressCurrent = state.progressCurrent,
                            progressTotal = state.progressTotal,
                            batchJobLabel = state.batchJobLabel,
                            batchJobIndex = state.batchJobIndex,
                            batchJobTotal = state.batchJobTotal,
                        )
                        Text("تنظیمات این استخراج", style = AppTypography.labelLarge, fontWeight = FontWeight.SemiBold, color = DfThemeColors.textSecondary())
                        Surface(shape = AppShapes.CardSmall, color = DfThemeColors.surface()) {
                            Column(Modifier.fillMaxWidth().padding(AppSpacing.sm), verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                                Text(locationLabel, style = AppTypography.labelLarge, color = DfThemeColors.textPrimary())
                                Text(if (state.isBatchMode) "استخراج گروهی · " + DateUtils.toPersianDigits(state.selectedBatchJobs.size.toString()) + " دسته" else state.transactionType + " · " + state.subcategoryLabel, style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary())
                            }
                        }
                        if (keyboardVisible) DfUnifiedButton("لغو استخراج", { confirmCancel = true },
                            Modifier.fillMaxWidth(), kind = DfButtonKind.Destructive)
                    }
                }
            }

            state.message?.takeUnless { state.isRunning }?.let { message ->
                item {
                    ExtractResultSummaryCard(
                        message = message,
                        stats = state.lastUploadStats,
                        datasetId = state.lastDatasetId,
                        onViewDataset = onViewDataset,
                        modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                    )
                }
            }

            state.error?.let { error ->
                item {
                    DfErrorBanner(
                        error,
                        modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                    )
                }
            }

            if(!state.isRunning) {
                item(key = "extract-scope") {
                    Column(Modifier.padding(horizontal = AppSpacing.screenHorizontal), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("تنظیمات استخراج", style = AppTypography.labelLarge, fontWeight = FontWeight.SemiBold, color = DfThemeColors.textSecondary())
                        ExtractWorkspaceRow("موقعیت", locationLabel, DfIcons.MapPin, enabled = canExtract, onClick = { panel = "location" })
                        ExtractWorkspaceRow("نوع معامله و فیلترها", state.transactionType + " · " + state.subcategoryLabel +
                            " · تا " + DateUtils.toPersianDigits(state.maxItems.toString()) + " آگهی" +
                            (if(advancedCount > 0) " · " + DateUtils.toPersianDigits(advancedCount.toString()) + " فیلتر" else ""),
                            DfIcons.SlidersHorizontal, enabled = canExtract, onClick = { panel = "filters" })
                        ExtractWorkspaceRow("استخراج گروهی", if(state.isBatchMode) DateUtils.toPersianDigits(state.selectedBatchJobs.size.toString()) + " زیردسته انتخاب‌شده" else "یک زیردسته · قابل تغییر",
                            DfIcons.Layers, enabled = canExtract, onClick = { panel = "batch" })
                    }
                }
                item(key = "schedule-tools") {
                    Column(Modifier.padding(horizontal = AppSpacing.screenHorizontal), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("استخراج خودکار", style = AppTypography.labelLarge, fontWeight = FontWeight.SemiBold, color = DfThemeColors.textSecondary())
                        ExtractWorkspaceRow("ثبت زمان‌بندی", "اجرای دوره‌ای با تنظیمات فعلی", DfIcons.Clock, enabled = canExtract, onClick = { panel = "schedule" })
                        ExtractWorkspaceRow("زمان‌بندی‌های من", "مدیریت و تاریخچه اجرا", DfIcons.ListTodo, onClick = onOpenSchedules)
                    }
                }
            }
            if(!state.isRunning && state.remainingToday != null && state.extractionsDailyLimit != null) item(key = "extract-usage") {
                ExtractWorkspaceRow("سهمیه و عملکرد", DateUtils.toPersianDigits(state.remainingToday.toString()) + " استخراج باقی‌مانده امروز",
                    DfIcons.BarChart, modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal), onClick = { panel = "stats" })
            }
            if(!state.isRunning) item(key = "desktop-extract") {
                DfContinueOnWebRow(title = "استخراج با ویندوز", subtitle = "استخراج حرفه‌ای و حجم بالا روی دسکتاپ انجام می‌شود",
                    url = AppLinks.SHOP_BOT, modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal))
            }

        }
        if (!keyboardVisible) {
            Surface(
                modifier = Modifier.fillMaxWidth().navigationBarsPadding(),
                color = DfThemeColors.surface().copy(alpha = 0.98f),
                shadowElevation = 0.dp,
            ) {
                ExtractStartButton(
                    isCancellingAction = state.isRunning,
                    enabled = when {
                        state.isRunning -> true
                        else -> canExtract && state.canExtractNow && state.maxItems > 0 &&
                            (state.batchPreset == ExtractBatchPreset.SINGLE || state.selectedBatchJobs.isNotEmpty())
                    },
                    onClick = {
                        when {
                            state.isRunning -> { confirmCancel = true }
                            else -> viewModel.startExtraction()
                        }
                    },
                    title = when {
                        state.isRunning -> "لغو استخراج"
                        state.isBatchMode -> "شروع استخراج گروهی"
                        else -> "شروع استخراج"
                    },
                    subtitle = when {
                        state.isRunning -> ""
                        state.isBatchMode -> "${DateUtils.toPersianDigits(state.selectedBatchJobs.size.toString())} زیردسته · تا ${DateUtils.toPersianDigits(state.maxItems.toString())} آگهی در هر دسته"
                        else -> "تا ${DateUtils.toPersianDigits(state.maxItems.toString())} آگهی · تنظیمات انتخاب‌شده"
                    },
                    modifier = Modifier.dfMotionReveal(DfRevealPattern.FinalCta, 2).padding(
                        horizontal = AppSpacing.screenHorizontal,
                        vertical = AppSpacing.xs,
                    ),
                )
            }
        }
        }
    }
    if (confirmCancel && state.isRunning) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { confirmCancel = false },
            title = { Text("استخراج متوقف شود؟") },
            text = { Text("با توقف عملیات، دریافت آگهی‌ها ادامه پیدا نمی‌کند.") },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = { confirmCancel = false; viewModel.cancel() }) {
                    Text("توقف استخراج", color = androidx.compose.material3.MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { confirmCancel = false }) {
                    Text("ادامه استخراج", color = DfThemeColors.textPrimary())
                }
            },
        )
    }
    panel?.let { active ->
        if(!state.isRunning || active == "stats") {
            DfModalBottomSheet(onDismissRequest = { focus.clearFocus(); panel = null }) {
                DfSheetScaffold(title = when(active) {
                    "location" -> "موقعیت استخراج"
                    "filters" -> "تنظیمات و فیلترها"
                    "batch" -> "استخراج گروهی"
                    "schedule" -> "زمان‌بندی استخراج"
                    else -> "سهمیه و عملکرد"
                }, subtitle = null,
                    compactContent = true, bodyHeightFraction = if (active == "schedule" || active == "stats") .68f else .84f, onClose = { focus.clearFocus(); panel = null },
                    footer = { if (active != "schedule") DfPrimaryButton(text = if (active == "stats") "بستن" else "تأیید", onClick = { focus.clearFocus(); panel = null }, modifier = Modifier.fillMaxWidth()) }) {
                    when(active) {
                        "location" -> ExtractLocationCard(
                    query = state.placeQuery,
                    suggestions = state.placeSuggestions,
                    provinceName = state.provinceName,
                    cityName = state.cityName,
                    districtName = districtName,
                    provinces = state.provinces,
                    cities = state.cities,
                    districts = state.districts,
                    districtId = state.districtId,
                    enabled = canExtract && !state.isRunning,
                    onQueryChange = viewModel::onPlaceQueryChange,
                    onSuggestionSelect = viewModel::onPlaceSuggestionSelect,
                    onProvinceChange = viewModel::onProvinceChange,
                    onCityChange = viewModel::onCityChange,
                    onDistrictChange = viewModel::onDistrictChange,
                )
                        "filters" -> ExtractFiltersCard(
                    state = state,
                    subcategories = subcategories,
                    enabled = canExtract && !state.isRunning,
                    onTransactionTypeChange = viewModel::onTransactionTypeChange,
                    onSubcategoryChange = viewModel::onSubcategoryChange,
                    onSortChange = viewModel::onSortChange,
                    onAdvertiserFilterChange = viewModel::onAdvertiserFilterChange,
                    onMaxItemsChange = viewModel::onMaxItemsChange,
                    onSearchQueryChange = viewModel::onSearchQueryChange,
                    advancedFilters = {
                        AdvancedFilters(state, canExtract, viewModel)
                    },
                )
                        "batch" -> ExtractBatchCard(
                    state = state,
                    initiallyExpanded = true,
                    enabled = canExtract && !state.isRunning,
                    onPresetChange = viewModel::onBatchPresetChange,
                    onJobToggle = viewModel::onCustomJobToggle,
                )
                        "schedule" -> ExtractScheduleCard(
                    selectedHours = state.scheduleIntervalHours,
                    initiallyExpanded = true,
                    enabled = canExtract && !state.isRunning,
                    onSelect = viewModel::onScheduleIntervalSelect,
                    onOpenSchedules = { panel = null; onOpenSchedules() },
                    onCreateSchedule = { focus.clearFocus(); panel = null; viewModel.createSchedule() },
                    canCreateSchedule = canExtract && !state.isRunning,
                )
                        "stats" -> ExtractStatsCard(
                        extractionsToday = state.extractionsToday ?: 0,
                        remainingToday = state.remainingToday ?: 0,
                        dailyLimit = state.extractionsDailyLimit ?: 0,
                        canExtractNow = state.canExtractNow,
                        lastExtractionLabel = formatLastExtractionLabel(
                            extractionsToday = state.extractionsToday ?: 0,
                            hasRecentUpload = state.lastUploadStats != null,
                            lastExtractionAtMs = state.lastExtractionAtMs,
                        ),
                        successfulCountLabel = formatSuccessfulCountLabel(
                            persistedCount = state.lastSuccessfulIngestedCount,
                            sessionCount = state.lastUploadStats?.ingestedCount,
                        ),
                        averageTimeLabel = formatAverageTimeLabel(
                            sessionMinutes = state.lastExtractionDurationMinutes,
                            persistedAverageMinutes = state.averageExtractionDurationMinutes,
                        ),
                    )
                    }
                }
            }
        }
    }
}

@Composable
internal fun ExtractWorkspaceRow(title: String, subtitle: String, icon: ImageVector, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    Surface(onClick = onClick, enabled = enabled, modifier = modifier.fillMaxWidth(), shape = FilingChrome.shapeSmall,
        color = FilingChrome.surface(), border = null, shadowElevation = 0.dp) {
        Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(horizontal = 10.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = if(enabled) DfThemeColors.textSecondary() else DfThemeColors.textMuted(), modifier = Modifier.size(22.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, style = AppTypography.labelLarge, fontWeight = FontWeight.Bold)
                Text(subtitle, style = AppTypography.meta, color = DfThemeColors.textSecondary(), maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            Icon(DfIcons.ChevronLeft, null, tint = DfThemeColors.textSecondary(), modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun AdvancedFilters(
    state: ExtractUiState,
    canExtract: Boolean,
    viewModel: ExtractViewModel,
) {
    val fieldsEnabled = canExtract && !state.isRunning
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
        if (state.isRent) {
            FilterRangeRow(
                leftLabel = "ودیعه از",
                leftValue = state.depositMin,
                onLeftChange = viewModel::onDepositMinChange,
                rightLabel = "ودیعه تا",
                rightValue = state.depositMax,
                onRightChange = viewModel::onDepositMaxChange,
                enabled = fieldsEnabled,
                monetary = true,
            )
            FilterRangeRow(
                leftLabel = "اجاره از",
                leftValue = state.rentMin,
                onLeftChange = viewModel::onRentMinChange,
                rightLabel = "اجاره تا",
                rightValue = state.rentMax,
                onRightChange = viewModel::onRentMaxChange,
                enabled = fieldsEnabled,
                monetary = true,
            )
        } else {
            FilterRangeRow(
                leftLabel = "قیمت از",
                leftValue = state.priceMin,
                onLeftChange = viewModel::onPriceMinChange,
                rightLabel = "قیمت تا",
                rightValue = state.priceMax,
                onRightChange = viewModel::onPriceMaxChange,
                enabled = fieldsEnabled,
                monetary = true,
            )
        }
        FilterRangeRow(
            leftLabel = "متراژ از",
            leftValue = state.areaMin,
            onLeftChange = viewModel::onAreaMinChange,
            rightLabel = "متراژ تا",
            rightValue = state.areaMax,
            onRightChange = viewModel::onAreaMaxChange,
            enabled = fieldsEnabled,
        )
        FilterRangeRow(
            leftLabel = "سال ساخت از",
            leftValue = state.yearMin,
            onLeftChange = viewModel::onYearMinChange,
            rightLabel = "سال ساخت تا",
            rightValue = state.yearMax,
            onRightChange = viewModel::onYearMaxChange,
            enabled = fieldsEnabled,
        )
        DfStableOutlinedTextField(
            value = state.rooms,
            onValueChange = viewModel::onRoomsChange,
            label = { Text("تعداد اتاق") },
            placeholder = { Text("مثلاً ۲ یا ۲,۳") },
            modifier = Modifier.fillMaxWidth(),
            enabled = fieldsEnabled,
            singleLine = true,
            shape = ir.divarfiling.mobile.core.design.AppShapes.Field,
        )
    }
}

@Composable
private fun FilterRangeRow(
    leftLabel: String,
    leftValue: String,
    onLeftChange: (String) -> Unit,
    rightLabel: String,
    rightValue: String,
    onRightChange: (String) -> Unit,
    enabled: Boolean,
    monetary: Boolean = false,
) {
    DfAdaptiveFieldRow {
        if (monetary) {
            ir.divarfiling.mobile.core.design.components.DfMoneyField(
                value = leftValue,
                onValueChange = onLeftChange,
                label = leftLabel,
                modifier = Modifier.weight(1f),
                enabled = enabled,
            )
        } else {
        ir.divarfiling.mobile.core.design.components.DfTextField(
            value = leftValue,
            onValueChange = onLeftChange,
            label = leftLabel,
            modifier = Modifier.weight(1f),
            enabled = enabled,
            singleLine = true,
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                keyboardType = androidx.compose.ui.text.input.KeyboardType.Number,
            ),
        )
        }
        if (monetary) {
            ir.divarfiling.mobile.core.design.components.DfMoneyField(
                value = rightValue,
                onValueChange = onRightChange,
                label = rightLabel,
                modifier = Modifier.weight(1f),
                enabled = enabled,
            )
        } else {
        ir.divarfiling.mobile.core.design.components.DfTextField(
            value = rightValue,
            onValueChange = onRightChange,
            label = rightLabel,
            modifier = Modifier.weight(1f),
            enabled = enabled,
            singleLine = true,
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                keyboardType = androidx.compose.ui.text.input.KeyboardType.Number,
            ),
        )
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 900)
@Composable
private fun ExtractScreenPreview() {
    DivarFilingTheme {
        ExtractScreenContentPreview()
    }
}

@Composable
internal fun ExtractScreenContentPreview() {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize(),
        contentPadding = PaddingValues(bottom = AppSpacing.xxxl + AppSpacing.bottomNavHeight),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.cardGap),
    ) {
        item {
            ExtractHeader(
                userName = "حسین",
                notificationCount = 9,
                onNotificationsClick = {},
                onMenuClick = {},
            )
        }
        item {
            ExtractStatsCard(
                extractionsToday = 2,
                remainingToday = 40,
                dailyLimit = 100,
                canExtractNow = true,
                lastExtractionLabel = "امروز، 08:30",
                successfulCountLabel = "120",
                averageTimeLabel = "2.4 دقیقه",
                modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
            )
        }
    }
}
