package ir.divarfiling.mobile.feature.contracts

import ir.divarfiling.mobile.core.design.components.DfRevealPattern
import ir.divarfiling.mobile.core.design.components.dfMotionReveal

import android.graphics.Bitmap
import android.graphics.Matrix
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import ir.divarfiling.mobile.core.design.components.DfSnackbarHost as SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import ir.divarfiling.mobile.core.design.components.DfMaterialTextButton as TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.min
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.DateUtils
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.size
import androidx.compose.ui.draw.clip
import ir.divarfiling.mobile.core.design.AppShapes
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfColors
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfBadge
import ir.divarfiling.mobile.core.design.components.DfCard
import ir.divarfiling.mobile.core.design.components.DfDecorIcons
import ir.divarfiling.mobile.core.design.components.DfHeaderSections
import ir.divarfiling.mobile.core.design.components.DfPrimaryButton
import ir.divarfiling.mobile.core.design.components.DfSecondaryButton
import ir.divarfiling.mobile.core.design.components.DfTextButton
import ir.divarfiling.mobile.core.design.components.DfSoftChip
import ir.divarfiling.mobile.core.design.components.DfTextField
import ir.divarfiling.mobile.core.design.components.DfDetailPageHeader
import ir.divarfiling.mobile.core.design.components.DfHubPageHeader
import ir.divarfiling.mobile.core.design.components.DfEmptyState
import ir.divarfiling.mobile.core.design.components.DfEmptyVariant
import ir.divarfiling.mobile.core.design.components.DfErrorBanner
import ir.divarfiling.mobile.core.design.components.DfStatusBanner
import ir.divarfiling.mobile.core.design.components.DfModalBottomSheet
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold
import ir.divarfiling.mobile.core.design.components.DfSheetActions
import ir.divarfiling.mobile.core.design.components.DfSheetNotice
import ir.divarfiling.mobile.core.design.components.DfConfirmBottomSheet
import ir.divarfiling.mobile.core.design.components.DfStatusTone
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.components.DfPullRefresh
import ir.divarfiling.mobile.core.design.components.DfScreenContainerColor
import ir.divarfiling.mobile.core.network.ContractAttachmentDto
import ir.divarfiling.mobile.core.network.ContractListItemDto
import java.io.File

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ContractsHomeScreen(
    onBack: () -> Unit,
    onContractClick: (Long) -> Unit,
    onContinueWizard: (Long) -> Unit = onContractClick,
    onCreateContract: () -> Unit,
    onNavigatePlans: () -> Unit,
    viewModel: ContractsHomeViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(state.snackbarMessage) {
        state.snackbarMessage?.let { snackbar.showSnackbar(it); viewModel.consumeSnackbar() }
    }
    if (state.showFilterSheet) {
        ContractFiltersBottomSheet(
            draft = state.draftFilters,
            onDraftChange = viewModel::onDraftFiltersChange,
            onDismiss = viewModel::closeFilterSheet,
            onClear = viewModel::clearDraftFilters,
            onApply = viewModel::applyFilters,
        )
    }
    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = DfScreenContainerColor,
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        if (state.locked) {
            Column(Modifier.padding(padding).padding(AppSpacing.lg), verticalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
                Text("برای استفاده از قراردادهای دیجیتال، لایسنس فعال لازم است.")
                DfPrimaryButton(text = "فعال‌سازی / خرید اشتراک", onClick = onNavigatePlans, modifier = Modifier.fillMaxWidth())
            }
            return@Scaffold
        }
        DfPullRefresh(isRefreshing = state.isRefreshing, onRefresh = { viewModel.load(refresh = true) }, modifier = Modifier.padding(padding)) {
            LazyColumn(
                modifier = Modifier.fillMaxSize().statusBarsPadding(),
                contentPadding = PaddingValues(bottom = AppSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            ) {
                item {
                    ContractsPageHeader(
                        stats = state.stats,
                        onBack = onBack,
                        onCreateContract = onCreateContract,
                    )
                }
                item {
                    ContractsKpiDashboard(
                        stats = state.stats,
                        selectedTab = state.selectedTab,
                        onTabSelected = viewModel::onTabSelected,
                        modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                    )
                }
                state.resumeContract?.let { resume ->
                    item {
                        ContractsResumeCard(
                            item = resume,
                            onContinue = { onContinueWizard(resume.id) },
                            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                        )
                    }
                }
                item(key = "search-and-filters") {
                    Surface(
                        modifier = Modifier.fillMaxWidth()
                            .padding(horizontal = AppSpacing.screenHorizontal),
                        shape = AppShapes.Card,
                        color = DfThemeColors.surface(),
                        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
                        shadowElevation = 1.dp,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(AppSpacing.sm),
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            DfTextField(
                                value = state.query,
                                onValueChange = viewModel::onQueryChange,
                                modifier = Modifier.weight(1f),
                                label = "جست‌وجوی قرارداد",
                                placeholder = "شماره، ملک یا طرف قرارداد",
                                singleLine = true,
                            )
                            Surface(
                                modifier = Modifier.size(54.dp),
                                onClick = viewModel::openFilterSheet,
                                shape = AppShapes.CardSmall,
                                color = if (state.appliedFilters.activeCount() > 0)
                                    DfThemeColors.primaryContainer()
                                else DfThemeColors.surfaceVariant(),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        DfIcons.SlidersHorizontal,
                                        contentDescription = "فیلترهای پیشرفته",
                                        tint = DfThemeColors.primary(),
                                        modifier = Modifier.size(23.dp),
                                    )
                                }
                            }
                        }
                    }
                }
                item(key = "contract-status-filter") {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth()
                            .padding(horizontal = AppSpacing.screenHorizontal),
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                    ) {
                        ContractSummaryTab.entries.forEach { tab ->
                            val count = when (tab) {
                                ContractSummaryTab.ALL -> state.stats.all
                                ContractSummaryTab.DRAFT -> state.stats.draft
                                ContractSummaryTab.NEEDS_ACTION -> state.stats.needsAction
                                ContractSummaryTab.AWAITING -> state.stats.awaitingAcceptance
                                ContractSummaryTab.FINALIZED -> state.stats.finalized
                            }
                            val label = when (tab) {
                                ContractSummaryTab.ALL -> "همه"
                                ContractSummaryTab.DRAFT -> "پیش‌نویس"
                                ContractSummaryTab.NEEDS_ACTION -> "نیازمند اقدام"
                                ContractSummaryTab.AWAITING -> "در انتظار امضا"
                                ContractSummaryTab.FINALIZED -> "نهایی"
                            }
                            DfSoftChip(
                                text = "$label ${DateUtils.toPersianDigits(count.toString())}",
                                selected = state.selectedTab == tab,
                                onClick = { viewModel.onTabSelected(tab) },
                            )
                        }
                    }
                }
                if (state.appliedFilters.activeCount() > 0) {
                    item(key = "active-filter-count") {
                        Text(
                            "${DateUtils.toPersianDigits(state.appliedFilters.activeCount().toString())} فیلتر فعال",
                            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                            style = AppTypography.labelSmall,
                            color = DfThemeColors.primary(),
                        )
                    }
                }
                state.error?.let { item { DfErrorBanner(message = it) } }
                if (state.isLoading) {
                    item {
                        LinearProgressIndicator(
                            Modifier.fillMaxWidth(),
                            color = DfThemeColors.primary(),
                            trackColor = DfThemeColors.primaryContainer(),
                        )
                    }
                }
                if (!state.isLoading && state.items.isEmpty()) {
                    item {
                        DfEmptyState(
                            title = if (state.isFilteredEmpty) "قراردادی مطابق فیلترها پیدا نشد" else "قراردادی نیست",
                            subtitle = if (state.isFilteredEmpty) "فیلتر یا جستجو را تغییر دهید" else "اولین قرارداد را ایجاد کنید",
                            variant = if (state.isFilteredEmpty) DfEmptyVariant.NoResults else DfEmptyVariant.Empty,
                            actionLabel = if (state.isFilteredEmpty) "پاک‌کردن فیلترها" else "ایجاد قرارداد",
                            onAction = if (state.isFilteredEmpty) viewModel::resetFiltersAndSearch else onCreateContract,
                            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                        )
                    }
                }
                items(state.items, key = { it.id }) { item ->
                    ContractListCard(
                        item = item,
                        onClick = { onContractClick(item.id) },
                        onPrimaryAction = {
                            when (item.nextAction.nativeTarget) {
                                "wizard" -> onContinueWizard(item.id)
                                else -> onContractClick(item.id)
                            }
                        },
                        modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                    )
                }
                if (state.hasMore) {
                    item(key = "load-more-contracts") {
                        DfSecondaryButton(
                            text = if (state.isLoadingMore) "در حال بارگذاری…" else "نمایش قراردادهای بیشتر",
                            onClick = viewModel::loadMore,
                            enabled = !state.isLoadingMore,
                            modifier = Modifier.fillMaxWidth()
                                .padding(horizontal = AppSpacing.screenHorizontal),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun ContractListCard(
    item: ContractListItemDto,
    onClick: () -> Unit,
    onPrimaryAction: () -> Unit = onClick,
    modifier: Modifier = Modifier,
) {
    val (badgeBackground, badgeText) = contractStatusColors(item.statusLabel)
    val displayTitle = contractListTitle(item.contractTypeLabel, item.title, item.propertyTitle)
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().dfMotionReveal(DfRevealPattern.SoftScale),
        shape = AppShapes.Card,
        color = DfThemeColors.surface(),
        border = BorderStroke(1.dp, DfThemeColors.cardOutline()),
        shadowElevation = if (DfThemeColors.isDark()) 0.dp else 1.dp,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(AppSpacing.md),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = AppShapes.IconContainer,
                    color = badgeBackground,
                ) {
                    Box(Modifier.size(43.dp), contentAlignment = Alignment.Center) {
                        Icon(
                            if (item.contractTypeLabel.contains("اجاره")) DfIcons.Home else DfIcons.File,
                            contentDescription = null,
                            tint = badgeText, modifier = Modifier.size(22.dp),
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        displayTitle,
                        style = AppTypography.cardTitle,
                        fontWeight = FontWeight.Bold,
                        color = DfThemeColors.textPrimary(),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (displayTitle != item.contractTypeLabel && item.contractTypeLabel.isNotBlank()) {
                        Text(
                            item.contractTypeLabel,
                            style = AppTypography.labelSmall,
                            color = DfThemeColors.textSecondary(),
                            maxLines = 1,
                        )
                    }
                }
            }
            if (item.primaryParty.isNotBlank()) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(DfIcons.Users, contentDescription = null,
                        tint = DfThemeColors.textMuted(), modifier = Modifier.size(17.dp))
                    Text(
                        "طرف قرارداد: ${item.primaryParty}",
                        style = AppTypography.bodyDescription,
                        color = DfThemeColors.textSecondary(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (item.propertyTitle.isNotBlank() && item.propertyTitle != displayTitle) {
                Text(
                    item.propertyTitle,
                    style = AppTypography.labelSmall,
                    color = DfThemeColors.textSecondary(),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.xxs),
            ) {
                DfBadge(text = item.statusLabel, color = badgeBackground, textColor = badgeText)
                if (item.currentVersionNumber > 0) {
                    DfBadge(
                        text = "نسخه ${DateUtils.toPersianDigits(item.currentVersionNumber.toString())}",
                        color = DfThemeColors.primaryContainer(),
                        textColor = DfThemeColors.onPrimaryContainer(),
                    )
                }
                if (item.signatureStatus.isNotBlank()) {
                    Text(
                        item.signatureStatus,
                        style = AppTypography.labelSmall,
                        color = DfThemeColors.textSecondary(),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            HorizontalDivider(color = DfThemeColors.outlineSubtle())
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                if (item.internalNumber.isNotBlank()) {
                    Text(
                        "شماره پرونده: ${item.internalNumber}",
                        style = AppTypography.labelSmall,
                        color = DfThemeColors.textSecondary(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                item.updatedAt?.let { raw ->
                    ContractDateDisplay.dateTime(raw)?.let { formatted ->
                        Text(
                            "به‌روزرسانی: $formatted",
                            style = AppTypography.labelSmall,
                            color = DfThemeColors.textMuted(),
                        )
                    }
                }
            }
            if (item.nextAction.label.isNotBlank()) {
                ContractPremiumButton(
                    text = item.nextAction.label,
                    onClick = onPrimaryAction,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

private fun contractStatusColors(statusLabel: String): Pair<androidx.compose.ui.graphics.Color, androidx.compose.ui.graphics.Color> {
    val label = statusLabel.trim()
    return when {
        label.contains("پیش") -> DfColors.AmberLight to DfColors.Amber
        label.contains("نهای") || label.contains("امض") -> DfColors.GreenLight to DfColors.Green
        label.contains("انتظار") -> DfColors.BlueLight to DfColors.Blue
        else -> DfColors.PurpleLight to DfColors.PurpleDark
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContractDetailScreen(
    onBack: () -> Unit,
    onNavigateWebBridge: (String) -> Unit,
    onNavigateWizard: (Long) -> Unit = {},
    onNavigateHandover: (Long, Long) -> Unit = { _, _ -> },
    onOpenHandoverPdf: (Long, Long) -> Unit = { _, _ -> },
    onOpenPdf: (Long, String) -> Unit,
    onNavigateDeal: (Long) -> Unit,
    hybridRefreshPending: Boolean = false,
    onHybridRefreshConsumed: () -> Unit = {},
    viewModel: ContractDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val detail = state.detail
    val context = LocalContext.current
    val snackbar = remember { SnackbarHostState() }
    val attachmentPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { viewModel.uploadAttachment(it) }
    }
    LaunchedEffect(hybridRefreshPending) {
        if (hybridRefreshPending) {
            viewModel.refreshInBackground()
            onHybridRefreshConsumed()
        }
    }
    LaunchedEffect(state.webBridgeUrl) {
        state.webBridgeUrl?.let { onNavigateWebBridge(it); viewModel.consumeWebBridge() }
    }
    LaunchedEffect(state.openNativeWizard, detail?.id) {
        if (state.openNativeWizard && detail != null) {
            onNavigateWizard(detail.id)
            viewModel.consumeOpenNativeWizard()
        }
    }
    LaunchedEffect(state.openPdf) {
        if (state.openPdf && detail != null) {
            onOpenPdf(detail.id, detail.title.ifBlank { detail.internalNumber })
            viewModel.consumeOpenPdf()
        }
    }
    LaunchedEffect(state.navigateCopiedContractId) {
        state.navigateCopiedContractId?.let { id ->
            onNavigateWizard(id)
            viewModel.consumeNavigateCopied()
        }
    }
    LaunchedEffect(state.openHandover) {
        state.openHandover?.let { nav ->
            onNavigateHandover(nav.contractId, nav.handoverId)
            viewModel.consumeOpenHandover()
        }
    }
    LaunchedEffect(state.openHandoverPdf) {
        state.openHandoverPdf?.let { nav ->
            onOpenHandoverPdf(nav.contractId, nav.handoverId)
            viewModel.consumeOpenHandoverPdf()
        }
    }
    var showCreateHandoverConfirm by rememberSaveable { mutableStateOf(false) }
    if (showCreateHandoverConfirm) {
        DfConfirmBottomSheet(
            title = "ایجاد صورت‌جلسه تحویل",
            message = "یک پرونده صورت‌جلسه برای ثبت تاریخ تحویل، وضعیت ملک، کلیدها، کنتورها، تجهیزات و تصاویر ایجاد می‌شود. اطلاعات را می‌توانید مرحله‌به‌مرحله ذخیره کنید.",
            sectionLabel = "قراردادها",
            confirmText = "ایجاد صورت‌جلسه",
            onConfirm = {
                showCreateHandoverConfirm = false
                viewModel.onHandoverAction()
            },
            onDismiss = { showCreateHandoverConfirm = false },
            dismissOnScrimOrSwipe = false,
        )
    }
    var showNewVersionConfirm by rememberSaveable { mutableStateOf(false) }
    if (showNewVersionConfirm) {
        DfConfirmBottomSheet(
            title = "ایجاد نسخه جدید قرارداد",
            message = "یک نسخه قابل ویرایش تازه از اطلاعات فعلی ساخته می‌شود. نسخه نهایی قبلی حفظ خواهد شد و برای اعمال تغییرات باید نسخه جدید را تکمیل کنید.",
            sectionLabel = "قراردادها",
            confirmText = "ایجاد نسخه جدید",
            onConfirm = {
                showNewVersionConfirm = false
                viewModel.createNewVersion()
            },
            onDismiss = { showNewVersionConfirm = false },
            dismissOnScrimOrSwipe = false,
        )
    }
    var cancelReason by rememberSaveable { mutableStateOf("") }
    if (state.showCancelDialog) {
        DfModalBottomSheet(
            onDismissRequest = viewModel::dismissCancelDialog,
            dismissOnScrimOrSwipe = false,
        ) {
            DfSheetScaffold(
                title = "لغو قرارداد",
                subtitle = "این اقدام وضعیت پرونده را تغییر می‌دهد.",
                sectionLabel = "قراردادها",
                icon = DfIcons.CircleAlert,
                iconContainerColor = DfThemeColors.errorContainer(),
                iconTint = DfThemeColors.error(),
                onClose = viewModel::dismissCancelDialog,
                bodyHeightFraction = 0.48f,
                footer = {
                    DfSheetActions(
                        primaryText = "تأیید لغو قرارداد",
                        onPrimary = {
                            viewModel.cancelContract(cancelReason)
                            cancelReason = ""
                        },
                        primaryEnabled = !state.isContractActionLoading,
                        isSubmitting = state.isContractActionLoading,
                        destructive = true,
                        secondaryText = "انصراف",
                        onSecondary = viewModel::dismissCancelDialog,
                    )
                },
            ) {
                DfSheetNotice(
                    text = "این پرونده از روند فعال قرارداد خارج می‌شود. پیش از تأیید، علت و وضعیت امضاهای طرفین را بررسی کنید.",
                    tone = DfStatusTone.Error,
                )
                DfTextField(
                    value = cancelReason,
                    onValueChange = { cancelReason = it },
                    label = "دلیل لغو (اختیاری)",
                    singleLine = false,
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }

    LaunchedEffect(state.snackbarMessage, state.snackbarError) {
        state.snackbarMessage?.let { snackbar.showSnackbar(it); viewModel.consumeSnackbar() }
        state.snackbarError?.let { snackbar.showSnackbar(it); viewModel.consumeSnackbar() }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = DfScreenContainerColor,
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        DfPullRefresh(isRefreshing = state.isRefreshing, onRefresh = { viewModel.refresh(initial = false) }, modifier = Modifier.padding(padding)) {
            when {
                state.isLoading -> LinearProgressIndicator(
                    Modifier.fillMaxWidth(),
                    color = DfThemeColors.primary(),
                    trackColor = DfThemeColors.primaryContainer(),
                )
                state.error != null && detail == null -> {
                    Column(
                        modifier = Modifier.fillMaxWidth().statusBarsPadding()
                            .padding(horizontal = AppSpacing.screenHorizontal),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                    ) {
                        DfErrorBanner(message = state.error ?: "")
                        DfSecondaryButton(
                            text = "تلاش مجدد",
                            onClick = { viewModel.refresh(initial = true) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        DfSecondaryButton(text = "بازگشت", onClick = onBack)
                    }
                }
                detail != null -> {
                    var expandedParties by rememberSaveable { mutableStateOf(true) }
                    var expandedFinancial by rememberSaveable { mutableStateOf(true) }
                    var expandedProperty by rememberSaveable { mutableStateOf(false) }
                    var expandedClauses by rememberSaveable { mutableStateOf(false) }
                    var expandedSign by rememberSaveable { mutableStateOf(false) }
                    var expandedAttach by rememberSaveable { mutableStateOf(false) }
                    var expandedHandover by rememberSaveable { mutableStateOf(true) }
                    var expandedTimeline by rememberSaveable { mutableStateOf(false) }
                    var expandedVersions by rememberSaveable { mutableStateOf(false) }
                    var expandedManage by rememberSaveable { mutableStateOf(false) }
                    val finRows = remember(detail) { financialRows(detail) }
                    val propLine = remember(detail) { propertySummary(detail) }
                    val timelineItems = state.timeline.take(20)
                    LazyColumn(
                        // The detail header owns the top status-bar inset.
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = AppSpacing.lg),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.md),
                    ) {
                        item { ContractDetailPageHeader(detail = detail, onBack = onBack) }
                        item {
                            ContractDetailHero(
                                detail = detail,
                                modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                            )
                        }
                        item {
                            ContractDetailNextActionCard(
                                label = detail.nextAction.label,
                                onPrimary = viewModel::onPrimaryAction,
                                modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                            )
                        }
                        item {
                            ContractDetailSummaryCard(
                                finHighlight = finRows.firstOrNull()?.let { "${it.label}: ${it.value}" },
                                propertyLine = propLine,
                                partyLine = detail.signatures.firstOrNull()?.name,
                                onOpenDeal = detail.dealId?.let { dealId -> { onNavigateDeal(dealId) } },
                                modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                            )
                        }
                        item {
                            ContractDetailExpandableSection(
                                title = "طرفین قرارداد",
                                icon = DfIcons.Users,
                                subtitle = "نقش، نام و وضعیت هر طرف",
                                badge = DateUtils.toPersianDigits(detail.signatures.size.toString()).takeIf { detail.signatures.isNotEmpty() },
                                accent = DfThemeColors.primary(),
                                expanded = expandedParties,
                                onToggle = { expandedParties = !expandedParties },
                                modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                            ) {
                                detail.signatures.forEach { row ->
                                    ContractDetailPartyRow(row = row)
                                }
                            }
                        }
                        if (finRows.isNotEmpty()) {
                            item {
                                ContractDetailExpandableSection(
                                    title = "اطلاعات مالی",
                                    icon = DfIcons.Coins,
                                    subtitle = "مبالغ و شرایط پرداخت",
                                    badge = DateUtils.toPersianDigits(finRows.size.toString()),
                                    accent = DfThemeColors.warning(),
                                    expanded = expandedFinancial,
                                    onToggle = { expandedFinancial = !expandedFinancial },
                                    modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                                ) {
                                    finRows.forEach { row ->
                                        ContractDetailLabeledRow(label = row.label, value = row.value)
                                    }
                                }
                            }
                        }
                        if (propLine.isNotBlank()) {
                            item {
                                ContractDetailExpandableSection(
                                    title = "ملک",
                                    icon = DfIcons.Building,
                                    subtitle = "موقعیت و مشخصات ثبت‌شده",
                                    accent = DfThemeColors.info(),
                                    expanded = expandedProperty,
                                    onToggle = { expandedProperty = !expandedProperty },
                                    modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                                ) {
                                    Text(propLine, style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary())
                                }
                            }
                        }
                        if (detail.clauses.isNotEmpty()) {
                            item {
                                ContractDetailExpandableSection(
                                    title = "بندهای قرارداد",
                                    icon = DfIcons.Scale,
                                    subtitle = "فهرست بندهای فعال",
                                    badge = DateUtils.toPersianDigits(detail.clauses.size.toString()),
                                    accent = DfThemeColors.primary(),
                                    expanded = expandedClauses,
                                    onToggle = { expandedClauses = !expandedClauses },
                                    modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                                ) {
                                    detail.clauses.forEachIndexed { index, clause ->
                                        ContractDetailClauseRow(clause = clause, index = index + 1)
                                    }
                                    if (detail.canEditClauses) {
                                        DfTextButton(text = "ادامه ویرایش بندها", onClick = viewModel::openClausesEditor, compact = true)
                                    }
                                }
                            }
                        }
                        item {
                            ContractDetailExpandableSection(
                                title = "امضا و تأیید",
                                icon = DfIcons.CircleCheck,
                                subtitle = "وضعیت دعوت‌نامه و امضای طرفین",
                                accent = DfThemeColors.success(),
                                expanded = expandedSign,
                                onToggle = { expandedSign = !expandedSign },
                                modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                            ) {
                                detail.signatures.forEach { row ->
                                    ContractDetailSignatureRow(
                                        row = row,
                                        onResend = if (row.canResend && row.invitationId != null) {
                                            { viewModel.resendInvitation(row.invitationId) }
                                        } else {
                                            null
                                        },
                                    )
                                }
                            }
                        }
                        item {
                            ContractDetailExpandableSection(
                                title = "پیوست‌ها",
                                icon = DfIcons.Paperclip,
                                subtitle = "مدارک و فایل‌های مرتبط",
                                badge = DateUtils.toPersianDigits(state.attachments.size.toString()).takeIf { state.attachments.isNotEmpty() },
                                accent = DfThemeColors.primary(),
                                expanded = expandedAttach,
                                onToggle = { expandedAttach = !expandedAttach },
                                modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                            ) {
                            if (state.attachments.isEmpty()) {
                                Text(
                                    "هنوز پیوستی ثبت نشده",
                                    style = AppTypography.bodyDescription,
                                    color = DfThemeColors.textMuted(),
                                )
                            }
                            state.attachments.forEach { att ->
                                ContractDetailAttachmentRow(
                                    att = att,
                                    busy = state.attachmentBusyId == att.id,
                                    onOpen = {
                                        viewModel.openAttachment(att) { file, mime ->
                                            if (!ContractFilesHelper.openFile(context, file, mime)) {
                                                ContractFilesHelper.shareFile(context, file, mime)
                                            }
                                        }
                                    },
                                    onDownload = {
                                        viewModel.openAttachment(att) { file, mime ->
                                            val name = att.title.ifBlank { "attachment_${att.id}" }
                                            if (ContractFilesHelper.saveToDownloads(context, file, name, mime)) {
                                                viewModel.showMessage("فایل ذخیره شد")
                                            }
                                        }
                                    },
                                    onShare = {
                                        viewModel.openAttachment(att) { file, mime ->
                                            ContractFilesHelper.shareFile(context, file, mime)
                                        }
                                    },
                                )
                            }
                            if (state.isUploadingAttachment) {
                                LinearProgressIndicator(
                                    Modifier.fillMaxWidth(),
                                    color = DfThemeColors.primary(),
                                    trackColor = DfThemeColors.primaryContainer(),
                                )
                            }
                            DfTextButton(
                                text = "افزودن پیوست",
                                onClick = { attachmentPicker.launch("*/*") },
                                compact = true,
                            )
                            }
                        }
                        item {
                            ContractDetailExpandableSection(
                                title = "تحویل",
                                icon = DfIcons.ClipboardList,
                                subtitle = "صورت‌جلسه و وضعیت تحویل ملک",
                                accent = DfThemeColors.info(),
                                expanded = expandedHandover,
                                onToggle = { expandedHandover = !expandedHandover },
                                modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                            ) {
                            ContractDetailHandoverBlock(
                                exists = detail.handover.exists,
                                statusLabel = detail.handover.statusLabel,
                                summary = detail.handover.summary,
                                actionLabel = detail.handover.nextAction?.label,
                                onAction = {
                                    if (!detail.handover.exists) showCreateHandoverConfirm = true
                                    else viewModel.onHandoverAction()
                                },
                                handoverTypeLabel = detail.handover.handoverTypeLabel,
                                handoverDate = detail.handover.handoverDate,
                                status = detail.handover.status,
                                enabled = !state.isContractActionLoading,
                            )
                            }
                        }
                        if (detail.versions.isNotEmpty()) {
                            item {
                                ContractDetailExpandableSection(
                                    title = "نسخه‌ها",
                                    icon = DfIcons.Layers,
                                    subtitle = "نسخه فعلی: ${DateUtils.toPersianDigits(detail.currentVersionNumber.toString())}",
                                    badge = DateUtils.toPersianDigits(detail.versions.size.toString()),
                                    accent = DfThemeColors.primary(),
                                    expanded = expandedVersions,
                                    onToggle = { expandedVersions = !expandedVersions },
                                    modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                                ) {
                                    detail.versions.forEach { ver ->
                                        ContractDetailVersionRow(ver = ver)
                                    }
                                    if (detail.canNewVersion) {
                                        DfSecondaryButton(
                                            text = "ایجاد نسخه جدید",
                                            onClick = { showNewVersionConfirm = true },
                                            enabled = !state.isContractActionLoading,
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                    }
                                }
                            }
                        }
                        if (detail.canCopy || detail.canCancel || detail.canNewVersion) {
                            item {
                                ContractDetailExpandableSection(
                                    title = "مدیریت",
                                    icon = DfIcons.Settings,
                                    subtitle = "عملیات پیشرفته پرونده",
                                    accent = DfThemeColors.textSecondary(),
                                    expanded = expandedManage,
                                    onToggle = { expandedManage = !expandedManage },
                                    modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                                ) {
                                    if (state.isContractActionLoading) {
                                        LinearProgressIndicator(
                                            Modifier.fillMaxWidth(),
                                            color = DfThemeColors.primary(),
                                        )
                                    }
                                    if (detail.canNewVersion && detail.versions.isEmpty()) {
                                        ContractDetailManageAction(
                                            icon = DfIcons.Layers,
                                            title = "ایجاد نسخه جدید",
                                            subtitle = "شروع نسخه بعدی قرارداد",
                                            onClick = { showNewVersionConfirm = true },
                                            enabled = !state.isContractActionLoading,
                                        )
                                    }
                                    if (detail.canCopy) {
                                        ContractDetailManageAction(
                                            icon = DfIcons.Copy,
                                            title = "کپی قرارداد",
                                            subtitle = "ایجاد پرونده مشابه با داده‌های فعلی",
                                            onClick = viewModel::copyContract,
                                            enabled = !state.isContractActionLoading,
                                        )
                                    }
                                    if (detail.canCancel) {
                                        ContractDetailManageAction(
                                            icon = DfIcons.Trash,
                                            title = "لغو قرارداد",
                                            subtitle = "غیرفعال‌سازی پرونده با ثبت دلیل",
                                            onClick = viewModel::showCancelDialog,
                                            destructive = true,
                                        )
                                    }
                                }
                            }
                        }
                        item {
                            ContractDetailExpandableSection(
                                title = "تاریخچه",
                                icon = DfIcons.Clock,
                                subtitle = "رویدادها و تغییرات اخیر",
                                badge = DateUtils.toPersianDigits(timelineItems.size.toString()).takeIf { timelineItems.isNotEmpty() },
                                accent = DfThemeColors.textSecondary(),
                                expanded = expandedTimeline,
                                onToggle = { expandedTimeline = !expandedTimeline },
                                modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                            ) {
                            if (timelineItems.isEmpty()) {
                                Text("رویدادی ثبت نشده", style = AppTypography.bodyDescription, color = DfThemeColors.textMuted())
                            } else {
                                timelineItems.forEachIndexed { index, ev ->
                                    ContractDetailTimelineItem(event = ev, isLast = index == timelineItems.lastIndex)
                                }
                            }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ContractCreateScreen(
    onBack: () -> Unit,
    onCreatedNavigateWizard: (Long) -> Unit,
    onNavigateWebBridge: (String) -> Unit,
    viewModel: ContractCreateViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(state.webBridgeUrl) {
        state.webBridgeUrl?.let { onNavigateWebBridge(it); viewModel.consumeWebBridge() }
    }
    LaunchedEffect(state.navigateWizardContractId) {
        state.navigateWizardContractId?.let { id ->
            onCreatedNavigateWizard(id)
            viewModel.consumeNavigateWizard()
        }
    }
    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = DfScreenContainerColor,
        topBar = {
            DfDetailPageHeader(
                title = "قرارداد جدید",
                subtitle = "نوع قرارداد را برای شروع انتخاب کنید",
                onBack = onBack,
                modifier = Modifier.statusBarsPadding(),
            )
        },
        bottomBar = {
            Surface(
                color = DfThemeColors.surface(),
                shadowElevation = 4.dp,
            ) {
                ContractPremiumButton(
                    text = if (state.isSubmitting) "در حال ایجاد قرارداد…" else "ادامه و تکمیل قرارداد",
                    onClick = viewModel::submit,
                    enabled = state.contractType.isNotBlank() && !state.isSubmitting,
                    loading = state.isSubmitting,
                    modifier = Modifier.fillMaxWidth().padding(
                        horizontal = AppSpacing.screenHorizontal,
                        vertical = AppSpacing.sm,
                    ),
                )
            }
        },
        snackbarHost = { SnackbarHost(remember { SnackbarHostState() }) },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(bottom = AppSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.md),
        ) {
            item {
                ContractWizardStepRow(activeStep = 1)
            }
            item {
                DfStatusBanner(
                    message = "ابتدا نوع قرارداد را انتخاب کنید؛ اطلاعات طرفین، ملک و شرایط مالی را در مرحله‌های بعد ثبت می‌کنید.",
                    tone = DfStatusTone.Info,
                    title = "ثبت مرحله‌به‌مرحله",
                    icon = DfIcons.File,
                    modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                )
            }
            item {
                Column(
                    Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                ) {
                    data class ContractTypeOption(
                        val key: String,
                        val title: String,
                        val description: String,
                        @androidx.annotation.DrawableRes val iconRes: Int,
                    )
                    listOf(
                        ContractTypeOption("sale", "فروش / مبایعه‌نامه", "قرارداد خرید و فروش ملک", DfDecorIcons.Handshake),
                        ContractTypeOption("lease", "رهن و اجاره", "قرارداد رهن کامل یا اجاره", DfDecorIcons.House),
                        ContractTypeOption("jv", "مشارکت در ساخت", "قرارداد مشارکت سازنده و مالک", DfDecorIcons.Layers),
                    ).forEach { option ->
                        ContractTypePickCard(
                            title = option.title,
                            description = option.description,
                            iconRes = option.iconRes,
                            selected = state.contractType == option.key,
                            onClick = { viewModel.onTypeSelected(option.key) },
                        )
                    }
                    state.error?.let { DfErrorBanner(it) }

                }
            }
        }
    }
}

@Composable
private fun ContractWizardStepRow(activeStep: Int) {
    val steps = listOf("نوع قرارداد", "تکمیل جزئیات", "امضا و بایگانی")
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = AppSpacing.screenHorizontal, vertical = AppSpacing.sm),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
    ) {
        steps.forEachIndexed { index, label ->
            val step = index + 1
            val reached = step <= activeStep
            val current = step == activeStep
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (reached) DfThemeColors.primary() else DfThemeColors.surfaceVariant(),
                    modifier = Modifier.size(if (current) 28.dp else 24.dp),
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        Text(
                            text = step.toString(),
                            style = AppTypography.labelSmall,
                            color = if (reached) Color.White else DfThemeColors.textMuted(),
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                Text(
                    text = label,
                    style = AppTypography.labelSmall,
                    color = if (current) DfThemeColors.primary() else DfThemeColors.textMuted(),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ContractTypePickCard(
    title: String,
    description: String,
    @androidx.annotation.DrawableRes iconRes: Int,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val primary = DfThemeColors.primary()
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = AppShapes.CardSmall,
        color = if (selected) {
            DfThemeColors.primaryContainer().copy(alpha = 0.35f)
        } else {
            DfThemeColors.surface()
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) primary.copy(alpha = 0.35f) else DfThemeColors.outlineSubtle(),
        ),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.sm, vertical = AppSpacing.sm),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(AppShapes.IconContainer)
                    .background(
                        if (selected) primary.copy(alpha = 0.12f) else DfThemeColors.surfaceVariant().copy(alpha = 0.5f),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                androidx.compose.foundation.Image(
                    painter = androidx.compose.ui.res.painterResource(iconRes),
                    contentDescription = null,
                    modifier = Modifier.size(26.dp),
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    title,
                    style = AppTypography.labelLarge,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (selected) primary else DfThemeColors.textPrimary(),
                )
                Text(description, style = AppTypography.labelSmall, color = DfThemeColors.textMuted())
            }
            if (selected) {
                Icon(
                    imageVector = DfIcons.CircleCheck,
                    contentDescription = null,
                    tint = primary,
                    modifier = Modifier.size(20.dp),
                )
            } else {
                Icon(
                    imageVector = DfIcons.ChevronLeft,
                    contentDescription = null,
                    tint = DfThemeColors.textMuted(),
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
fun ContractPdfScreen(onBack: () -> Unit, viewModel: ContractPdfViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(state.snackbarMessage) {
        state.snackbarMessage?.let { snackbar.showSnackbar(it); viewModel.consumeSnackbar() }
    }
    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = DfScreenContainerColor,
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            DfDetailPageHeader(
                title = state.title,
                subtitle = "نسخه قابل مطالعه قرارداد",
                modifier = Modifier.statusBarsPadding(),
                onBack = onBack,
                actions = {
                    IconButton(onClick = {
                        viewModel.pdfFile()?.let { ContractFilesHelper.shareFile(context, it, "application/pdf") }
                    }) { Icon(Icons.Default.Share, contentDescription = "اشتراک") }
                    TextButton(onClick = {
                        val file = viewModel.pdfFile() ?: return@TextButton
                        val name = "${state.title.ifBlank { "contract" }}.pdf"
                        if (ContractFilesHelper.savePdfToDownloads(context, file, name)) viewModel.onSaved()
                    }) { Text("ذخیره") }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            when {
                state.isLoading -> LinearProgressIndicator(
                    Modifier.fillMaxWidth().padding(horizontal = AppSpacing.screenHorizontal),
                    color = DfThemeColors.primary(),
                )
                state.error != null -> {
                    DfErrorBanner(state.error ?: "")
                    ContractPremiumButton(
                        text = "تلاش مجدد",
                        onClick = viewModel::load,
                        modifier = Modifier.fillMaxWidth()
                            .padding(horizontal = AppSpacing.screenHorizontal),
                    )
                }
                state.filePath != null -> PdfPagesView(file = File(state.filePath!!), onPageCount = viewModel::setPageCount)
            }
        }
    }
}

@Composable
private fun PdfPagesView(file: File, onPageCount: (Int) -> Unit) {
    var pageIndex by remember(file.absolutePath) { mutableIntStateOf(0) }
    var pageCount by remember(file.absolutePath) { mutableIntStateOf(0) }
    var bitmap by remember(file.absolutePath) { mutableStateOf<Bitmap?>(null) }
    var pageRatio by remember(file.absolutePath) { mutableFloatStateOf(0.72f) }
    var zoom by remember(file.absolutePath) { mutableFloatStateOf(1f) }
    var panX by remember(file.absolutePath) { mutableFloatStateOf(0f) }
    var panY by remember(file.absolutePath) { mutableFloatStateOf(0f) }
    var renderError by remember(file.absolutePath) { mutableStateOf<String?>(null) }

    LaunchedEffect(file.absolutePath) {
        try {
            val count = withContext(Dispatchers.IO) {
                ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                    PdfRenderer(pfd).use { renderer -> renderer.pageCount }
                }
            }
            pageCount = count
            onPageCount(count)
            if (count == 0) renderError = "سند PDF صفحه‌ای ندارد."
        } catch (error: Exception) {
            renderError = "نمایش سند ممکن نیست. فایل را دوباره دریافت کنید."
        }
    }

    LaunchedEffect(file.absolutePath, pageIndex, pageCount) {
        if (pageCount <= 0) return@LaunchedEffect
        renderError = null
        try {
            val result = withContext(Dispatchers.IO) {
                ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                    PdfRenderer(pfd).use { renderer ->
                        val index = pageIndex.coerceIn(0, renderer.pageCount - 1)
                        renderer.openPage(index).use { page ->
                            val factor = min(2.5f, 1600f / page.width.toFloat())
                            val width = (page.width * factor).toInt().coerceAtLeast(1)
                            val height = (page.height * factor).toInt().coerceAtLeast(1)
                            val output = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                            output.eraseColor(android.graphics.Color.WHITE)
                            val transform = Matrix().apply { setScale(factor, factor) }
                            page.render(output, null, transform, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                            output to (page.width.toFloat() / page.height.toFloat())
                        }
                    }
                }
            }
            bitmap = result.first
            pageRatio = result.second
            zoom = 1f
            panX = 0f
            panY = 0f
        } catch (error: Exception) {
            bitmap = null
            renderError = "خواندن این صفحه ناموفق بود. صفحه دیگری را امتحان کنید."
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = AppSpacing.screenHorizontal),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (renderError != null) {
            DfErrorBanner(renderError.orEmpty())
        } else if (bitmap == null) {
            LinearProgressIndicator(Modifier.fillMaxWidth(), color = DfThemeColors.primary())
        }
        bitmap?.let { pageBitmap ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = AppShapes.CardSmall,
                color = DfThemeColors.surface(),
                border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
                shadowElevation = 2.dp,
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth().clip(AppShapes.CardSmall)
                        .pointerInput(Unit) {
                            detectTransformGestures { _, pan, zoomDelta, _ ->
                                zoom = (zoom * zoomDelta).coerceIn(1f, 4f)
                                panX = if (zoom == 1f) 0f else panX + pan.x
                                panY = if (zoom == 1f) 0f else panY + pan.y
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        bitmap = pageBitmap.asImageBitmap(),
                        contentDescription = "صفحه ${DateUtils.toPersianDigits((pageIndex + 1).toString())} سند",
                        modifier = Modifier.fillMaxWidth()
                            .aspectRatio(pageRatio)
                            .graphicsLayer(
                                scaleX = zoom,
                                scaleY = zoom,
                                translationX = panX,
                                translationY = panY,
                            ),
                        contentScale = ContentScale.FillBounds,
                    )
                }
            }
        }
        Surface(
            shape = AppShapes.CardSmall,
            color = DfThemeColors.surface(),
            border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = AppSpacing.sm),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(
                    onClick = { pageIndex = (pageIndex - 1).coerceAtLeast(0) },
                    enabled = pageIndex > 0,
                ) { Text("قبلی") }
                Text(
                    "صفحه ${DateUtils.toPersianDigits((pageIndex + 1).toString())} از " +
                        DateUtils.toPersianDigits(pageCount.coerceAtLeast(1).toString()),
                    style = AppTypography.labelLarge,
                    color = DfThemeColors.textPrimary(),
                    fontWeight = FontWeight.Bold,
                )
                TextButton(
                    onClick = { pageIndex = (pageIndex + 1).coerceAtMost(pageCount - 1) },
                    enabled = pageIndex < pageCount - 1,
                ) { Text("بعدی") }
            }
        }
        Text(
            "برای بزرگ‌نمایی، تصویر سند را با دو انگشت باز کنید.",
            style = AppTypography.labelSmall,
            color = DfThemeColors.textSecondary(),
        )
    }
}
