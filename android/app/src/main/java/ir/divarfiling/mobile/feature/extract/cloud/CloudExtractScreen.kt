package ir.divarfiling.mobile.feature.extract.cloud

import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Surface
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.saveable.rememberSaveable
import ir.divarfiling.mobile.core.design.components.DfModalBottomSheet
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold
import ir.divarfiling.mobile.feature.filing.components.FilingChrome
import ir.divarfiling.mobile.feature.extract.ExtractWorkspaceRow
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import ir.divarfiling.mobile.core.design.components.DfSnackbarHost as SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfCard
import ir.divarfiling.mobile.core.design.components.DfCardListSkeleton
import ir.divarfiling.mobile.core.design.components.DfDecorIcons
import ir.divarfiling.mobile.core.design.components.DfEmptyState
import ir.divarfiling.mobile.core.design.components.DfEmptyVariant
import ir.divarfiling.mobile.core.design.components.DfErrorBanner
import ir.divarfiling.mobile.core.design.components.DfHeaderSections
import ir.divarfiling.mobile.core.design.components.DfHubPageHeader
import ir.divarfiling.mobile.core.design.components.DfPrimaryButton
import ir.divarfiling.mobile.core.design.components.DfPullRefresh
import ir.divarfiling.mobile.core.design.components.DfScreenContainerColor
import ir.divarfiling.mobile.core.design.components.DfStatusBanner
import ir.divarfiling.mobile.core.design.components.DfStatusTone
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.network.CloudExtractionJobDto
import ir.divarfiling.mobile.feature.extract.ExtractCategories
import ir.divarfiling.mobile.feature.extract.components.ExtractSectionTitle
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfIcons
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.ui.text.style.TextOverflow
import kotlin.math.min

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CloudExtractScreen(
    onBack: () -> Unit,
    onOpenDataset: (String) -> Unit,
    viewModel: CloudExtractViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var createOpen by rememberSaveable { mutableStateOf(false) }
    val subcategories = ExtractCategories.transactionTypes.first().subcategories

    LaunchedEffect(state.successMessage) { if(state.successMessage != null) createOpen = false }
    LaunchedEffect(state.successMessage, state.error, createOpen) {
        state.successMessage?.let { snackbar.showSnackbar(it); viewModel.clearMessage() }
        if(!createOpen) state.error?.let { snackbar.showSnackbar(it); viewModel.clearMessage() }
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
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = AppSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                item(key = "header") {
                    Surface(Modifier.fillMaxWidth().padding(horizontal = AppSpacing.screenHorizontal), shape = FilingChrome.shapeSmall, color = FilingChrome.surface(), border = FilingChrome.border()) {
                        Row(Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) { Icon(DfIcons.ChevronLeft, "بازگشت") }
                            Column(Modifier.weight(1f)) {
                                Text("استخراج ابری", style = AppTypography.sectionTitle, fontWeight = FontWeight.Bold)
                                Text("مدیریت درخواست‌ها روی سرور", style = AppTypography.meta, color = DfThemeColors.textSecondary())
                            }
                            IconButton(onClick = viewModel::refresh, modifier = Modifier.size(48.dp)) { Icon(DfIcons.RefreshCw, "به‌روزرسانی", tint = DfThemeColors.primary()) }
                        }
                    }
                }
                item(key = "create") {
                    ExtractWorkspaceRow("درخواست جدید", "استخراج روی سرور بدون مصرف باتری گوشی", DfIcons.Cloud, modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal), onClick = { createOpen = true })
                }
                state.error?.let { error ->
                    item {
                        DfErrorBanner(error, modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal))
                    }
                }
                if (state.isLoading && state.jobs.isEmpty()) {
                    item {
                        DfCardListSkeleton(count = 3, modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal))
                    }
                } else if (state.jobs.isEmpty()) {
                    item {
                        DfEmptyState(
                            title = "درخواستی ثبت نشده",
                            subtitle = "اولین استخراج ابری خود را ایجاد کنید.",
                            variant = DfEmptyVariant.Empty,
                            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                        )
                    }
                } else {
                    items(state.jobs, key = { it.id }) { job ->
                        CloudJobCard(
                            job = job,
                            onOpenDataset = onOpenDataset,
                            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                        )
                    }
                }
            }
        }
    }
    if(createOpen) DfModalBottomSheet(onDismissRequest = { createOpen = false }, dismissOnScrimOrSwipe = !state.isSubmitting) {
        DfSheetScaffold(title = "درخواست استخراج ابری", subtitle = "شهر، دسته و تعداد آگهی را انتخاب کنید.", onClose = { if(!state.isSubmitting) createOpen = false }, compactContent = true, bodyHeightFraction = .78f, footer = {
            DfPrimaryButton(
                                text = "شروع استخراج ابری",
                                onClick = viewModel::createJob,
                                loading = state.isSubmitting,
                                enabled = !state.isSubmitting && state.cityName.isNotBlank() &&
                                    state.categoryLabel.isNotBlank() &&
                                    (ir.divarfiling.mobile.core.design.FormatUtils.parseLocalizedLong(state.maxItems) ?: 0L) > 0L,
                            )
        }) {
                            CityDropdown(state.cities, state.cityName, viewModel::onCityChange)
                            CategoryDropdown(subcategories.map { it.label }, state.categoryLabel, viewModel::onCategoryLabelChange)
                            ir.divarfiling.mobile.core.design.components.DfTextField(
                                value = state.maxItems,
                                onValueChange = viewModel::onMaxItemsChange,
                                label = "حداکثر تعداد آگهی",
                                helperText = "تعداد موردنیاز برای این درخواست",
                                modifier = Modifier.fillMaxWidth(),
                                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                                    keyboardType = androidx.compose.ui.text.input.KeyboardType.Number,
                                ),
                            )
            state.error?.let { DfErrorBanner(it) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CityDropdown(
    cities: List<ir.divarfiling.mobile.core.places.PlaceOption>,
    selectedName: String,
    onSelect: (ir.divarfiling.mobile.core.places.PlaceOption) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            value = selectedName,
            onValueChange = {},
            readOnly = true,
            label = { Text("شهر") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            shape = ir.divarfiling.mobile.core.design.AppShapes.Field,
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth(),
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            cities.forEach { city ->
                DropdownMenuItem(
                    text = { Text(city.name) },
                    onClick = {
                        onSelect(city)
                        expanded = false
                    },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CategoryDropdown(
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            value = selected,
            onValueChange = {},
            readOnly = true,
            label = { Text("دسته‌بندی") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            shape = ir.divarfiling.mobile.core.design.AppShapes.Field,
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth(),
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    },
                )
            }
        }
    }
}

@Composable
private fun CloudJobCard(
    job: CloudExtractionJobDto,
    onOpenDataset: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val statusTone = when (job.status.lowercase()) {
        "success", "completed", "done" -> DfStatusTone.Success
        "failed", "error" -> DfStatusTone.Error
        "running", "pending", "queued" -> DfStatusTone.Info
        else -> DfStatusTone.Warning
    }
    val statusTitle = when (statusTone) {
        DfStatusTone.Success -> "موفق"
        DfStatusTone.Error -> "ناموفق"
        DfStatusTone.Info -> if (job.status.lowercase() == "running") "در حال اجرا" else "در صف اجرا"
        else -> job.status
    }
    val progress = if (job.maxItems > 0) {
        (job.ingestedCount.toFloat() / job.maxItems).coerceIn(0f, 1f)
    } else {
        0f
    }
    val isRunning = statusTone == DfStatusTone.Info

    DfCard(
        modifier = modifier.fillMaxWidth(),
        onClick = job.datasetId?.takeIf {
            job.status.lowercase() in setOf("success", "completed", "done")
        }?.let { { onOpenDataset(it) } },
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "درخواست ${DateUtils.toPersianDigits(job.id.toString())}",
                        style = AppTypography.cardTitle,
                        fontWeight = FontWeight.Bold,
                        color = DfThemeColors.textPrimary(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    job.createdAt?.let {
                        Text(
                            it,
                            style = AppTypography.labelSmall,
                            color = DfThemeColors.textMuted(),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                androidx.compose.material3.Surface(
                    shape = AppShapes.Chip,
                    color = when (statusTone) {
                        DfStatusTone.Success -> DfThemeColors.successContainer()
                        DfStatusTone.Error -> DfThemeColors.errorContainer()
                        DfStatusTone.Info -> DfThemeColors.infoContainer()
                        else -> DfThemeColors.warningContainer()
                    },
                    border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
                ) {
                    Text(
                        text = statusTitle,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = AppTypography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = when (statusTone) {
                            DfStatusTone.Success -> DfThemeColors.onSuccess()
                            DfStatusTone.Error -> DfThemeColors.onError()
                            DfStatusTone.Info -> DfThemeColors.onInfo()
                            else -> DfThemeColors.onWarning()
                        },
                    )
                }
            }

            if (isRunning || job.ingestedCount > 0) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth(),
                    color = DfThemeColors.primary(),
                    trackColor = DfThemeColors.surfaceVariant(),
                )
                Text(
                    text = "${DateUtils.toPersianDigits(job.ingestedCount.toString())} از ${DateUtils.toPersianDigits(job.maxItems.toString())} آگهی",
                    style = AppTypography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = DfThemeColors.textPrimary(),
                )
            }

            job.error?.takeIf { it.isNotBlank() }?.let {
                DfStatusBanner(message = it, tone = DfStatusTone.Error)
            }

            if (statusTone == DfStatusTone.Success && job.datasetId != null) {
                Text(
                    text = "برای باز کردن فایل، کارت را بزنید",
                    style = AppTypography.labelSmall,
                    color = DfThemeColors.primary(),
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    }
}
