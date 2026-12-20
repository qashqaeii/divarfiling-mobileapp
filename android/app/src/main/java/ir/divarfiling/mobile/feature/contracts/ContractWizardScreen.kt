package ir.divarfiling.mobile.feature.contracts

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.size
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.components.DfPanelSearchField
import androidx.compose.material3.Icon
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import ir.divarfiling.mobile.core.design.components.DfSnackbarHost as SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfDetailPageHeader
import ir.divarfiling.mobile.core.design.components.DfConfirmBottomSheet
import ir.divarfiling.mobile.core.design.components.DfEmptyState
import ir.divarfiling.mobile.core.design.components.DfErrorBanner
import ir.divarfiling.mobile.core.design.components.DfModalBottomSheet
import ir.divarfiling.mobile.core.design.components.DfPrimaryButton
import ir.divarfiling.mobile.core.design.components.DfSecondaryButton
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold
import ir.divarfiling.mobile.core.design.components.DfSoftChip
import ir.divarfiling.mobile.core.design.components.DfTextField

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContractWizardScreen(
    onBack: () -> Unit,
    onNavigateWebBridge: (String) -> Unit,
    onFinished: () -> Unit,
    onOpenPdf: (Long, String) -> Unit = { _, _ -> },
    viewModel: ContractWizardViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHost = remember { SnackbarHostState() }

    LaunchedEffect(state.snackbar) {
        state.snackbar?.let {
            snackbarHost.showSnackbar(it)
            viewModel.consumeSnackbar()
        }
    }

    LaunchedEffect(state.webBridgeFallback) {
        state.webBridgeFallback?.let {
            onNavigateWebBridge(it)
            viewModel.consumeWebBridge()
        }
    }

    LaunchedEffect(state.openPdf) {
        if (state.openPdf) {
            onOpenPdf(
                state.contractId,
                state.internalNumber.ifBlank { state.contractTypeLabel },
            )
            viewModel.consumeOpenPdf()
        }
    }

    if (state.showPrepareSendConfirm) {
        DfConfirmBottomSheet(
            compactContent = true,
            sectionLabel = null,
            title = if (state.finalizeWithoutSms) "ثبت قرارداد بدون پیامک" else "ارسال قرارداد برای طرفین",
            message = if (state.finalizeWithoutSms) {
                "قرارداد توسط شما ثبت و قفل می‌شود. هیچ پیامکی ارسال نمی‌شود و تأیید یا امضای دیجیتال طرفین ثبت نخواهد شد. از درستی اطلاعات مطمئن شوید."
            } else {
                "پیش از ارسال، مشخصات طرفین، شرایط مالی و بندها را بررسی کنید. پس از ارسال، دعوت‌نامه تأیید برای طرفین ثبت خواهد شد."
            },
            confirmText = if (state.finalizeWithoutSms) "ثبت بدون پیامک" else "تأیید و ارسال",
            onConfirm = viewModel::confirmPrepareSend,
            onDismiss = viewModel::dismissPrepareSendConfirm,
            dismissOnScrimOrSwipe = false,
        )
    }

    if (state.showVersionConflictDialog) {
        DfConfirmBottomSheet(
            compactContent = true,
            sectionLabel = null,
            title = "نسخه جدیدتری وجود دارد",
            message = "تغییرات جدید روی سرور ثبت شده است. برای جلوگیری از جایگزینی اطلاعات، آخرین نسخه را بارگذاری کنید. ویرایش‌های محلی تا زمان تصمیم شما ذخیره نخواهند شد.",
            confirmText = "دریافت نسخه جدید",
            cancelText = "ادامه بررسی محلی",
            onConfirm = viewModel::reloadWizardAfterConflict,
            onDismiss = viewModel::dismissVersionConflictDialog,
            dismissOnScrimOrSwipe = false,
        )
    }

    if (state.showSaveBeforeLeaveDialog) {
        DfConfirmBottomSheet(
            compactContent = true,
            sectionLabel = null,
            title = "ذخیره پیش از تغییر مرحله",
            message = "این مرحله تغییر کرده است. برای حفظ اطلاعات، تغییرات را ذخیره کنید و سپس به مرحله انتخابی بروید.",
            confirmText = "ذخیره و ادامه",
            onConfirm = viewModel::confirmSaveAndLeaveStep,
            onDismiss = viewModel::cancelLeaveStep,
            dismissOnScrimOrSwipe = false,
        )
    }

    Scaffold(
        modifier = Modifier.imePadding(),
        contentWindowInsets = WindowInsets.systemBars.union(WindowInsets.displayCutout),
        containerColor = DfThemeColors.background(),
        snackbarHost = { SnackbarHost(snackbarHost) },
        topBar = {
            DfDetailPageHeader(
                title = "تکمیل قرارداد",
                framed = false,
                modifier = Modifier.statusBarsPadding(),
                subtitle = listOfNotNull(
                    state.internalNumber.takeIf { it.isNotBlank() },
                    state.contractTypeLabel.takeIf { it.isNotBlank() },
                ).joinToString(" · "),
                onBack = onBack,
            )
        },
        bottomBar = {
            if (!state.isLoading && state.error == null) {
                WizardBottomBar(
                    stepIndex = state.stepIndex,
                    stepTotal = state.displaySteps.size,
                    isSaving = state.isSaving,
                    canEdit = state.canEdit,
                    onPrevious = viewModel::goPrevious,
                    onSave = { viewModel.saveCurrentStep(advance = false) },
                    onSaveNext = { viewModel.saveCurrentStep(advance = true) },
                    onFinish = onFinished,
                    isReview = viewModel.currentStepKey == "review",
                )
            }
        },
    ) { padding ->
        when {
            state.isLoading -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding).consumeWindowInsets(padding),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text("در حال دریافت اطلاعات قرارداد…", color = DfThemeColors.textSecondary())
                }
            }
            state.error != null -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(horizontal = AppSpacing.screenHorizontal, vertical = AppSpacing.xl),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.md),
                ) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = AppShapes.Card,
                        color = DfThemeColors.surface(),
                    ) {
                        Column(
                            modifier = Modifier.padding(AppSpacing.lg),
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.md),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Surface(
                                color = Color.Transparent,
                                shape = AppShapes.IconContainer,
                            ) {
                                androidx.compose.material3.Icon(
                                    ir.divarfiling.mobile.core.design.DfIcons.CircleAlert,
                                    contentDescription = null,
                                    tint = DfThemeColors.error(),
                                    modifier = Modifier.padding(AppSpacing.xs),
                                )
                            }
                            Text(
                                "دریافت اطلاعات قرارداد انجام نشد",
                                style = AppTypography.sectionTitle,
                                fontWeight = FontWeight.Bold,
                                color = DfThemeColors.textPrimary(),
                            )
                            Text(
                                "اطلاعات قرارداد در این صفحه حذف نشده است. برای ادامه، اتصال را بررسی کنید و دوباره تلاش کنید.",
                                style = AppTypography.bodyDescription,
                                color = DfThemeColors.textSecondary(),
                            )
                            DfErrorBanner(message = state.error.orEmpty())
                            DfPrimaryButton(
                                text = "تلاش مجدد برای دریافت اطلاعات",
                                onClick = { viewModel.load() },
                                modifier = Modifier.fillMaxWidth(),
                            )
                            if (state.workspaceWizardPath.isNotBlank()) {
                                DfSecondaryButton(
                                    text = "ادامه در میزکار وب",
                                    onClick = viewModel::openWebFallback,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                    }
                    DfSecondaryButton(
                        text = "بازگشت به قرارداد",
                        onClick = onBack,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding).consumeWindowInsets(padding),
                    contentPadding = PaddingValues(
                        horizontal = AppSpacing.screenHorizontal,
                        vertical = AppSpacing.sm,
                    ),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                ) {
                    item {
                        WizardStepper(
                            steps = state.displaySteps,
                            activeIndex = state.stepIndex,
                            onStepClick = viewModel::goToStep,
                        )
                    }
                    if (state.validationErrors.isNotEmpty()) {
                        item {
                            Surface(
                                shape = AppShapes.Card,
                                color = DfThemeColors.warningContainer().copy(alpha = 0.5f),
                            ) {
                                Column(Modifier.padding(AppSpacing.sm), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("موارد ناقص", style = AppTypography.labelLarge, fontWeight = FontWeight.Bold)
                                    state.validationErrors.forEach { err ->
                                        Text("• $err", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                                    }
                                }
                            }
                        }
                    }
                    item {
                        when (viewModel.currentStepKey) {
                            "parties" -> WizardPartiesStep(
                                parties = state.parties,
                                contractType = state.contractType,
                                canEdit = state.canEdit,
                                pickerEnabled = state.pickerEnabled,
                                choices = state.choices,
                                onPartyChange = viewModel::updateParty,
                                onPickContact = viewModel::openPickerForParty,
                                onAddParty = viewModel::addParty,
                                onRemoveParty = viewModel::removeParty,
                                onClearPartyCustomer = viewModel::clearPartyCustomer,
                            )
                            "property" -> WizardPropertyStep(
                                property = state.property,
                                canEdit = state.canEdit,
                                pickerEnabled = state.pickerEnabled,
                                choices = state.choices,
                                onChange = viewModel::updateProperty,
                                onPickProperty = viewModel::openPickerForProperty,
                            )
                            "financial" -> WizardFinancialStep(
                                contractType = state.contractType,
                                lease = state.leaseFinancial,
                                sale = state.saleFinancial,
                                jv = state.jvFinancial,
                                canEdit = state.canEdit,
                                choices = state.choices,
                                onLeaseChange = viewModel::updateLeaseFinancial,
                                onSaleChange = viewModel::updateSaleFinancial,
                                onJvChange = viewModel::updateJvFinancial,
                            )
                            "witnesses" -> WizardWitnessesStep(
                                witnesses = state.witnesses,
                                canEdit = state.canEdit,
                                onChange = viewModel::updateWitness,
                            )
                            "clauses" -> WizardClausesStep(
                                clauses = state.clauses,
                                contractType = state.contractType,
                                options = state.optionalClauseOptions,
                                clauseSections = clauseSectionsFromUi(state.clauseUi),
                                clauseWarnings = state.clauseWarnings,
                                canEdit = state.canEdit,
                                onChange = viewModel::updateClauses,
                                onToggleOptional = viewModel::toggleOptionalClause,
                            )
                            "review" -> WizardReviewStepRich(
                                reviewContext = state.reviewContext,
                                validationErrors = state.validationErrors,
                                statusLabel = state.statusLabel,
                                pdfAvailable = state.pdfAvailable,
                                onEditStep = viewModel::goToStepByKey,
                                onOpenPdf = viewModel::requestOpenPdf,
                                onPrepareSend = if (state.canEdit && state.status == "draft") {
                                    viewModel::requestPrepareSend
                                } else {
                                    null
                                },
                                prepareSendEnabled = state.canEdit,
                                prepareSendLoading = state.isActionLoading,
                                onFinalizeWithoutSms = if (state.canEdit && state.status == "draft" &&
                                    state.reviewContext?.containsKey("finalized_without_sms") == true) {
                                    viewModel::requestFinalizeWithoutSms
                                } else null,
                            )
                            else -> DfEmptyState(title = "مرحله نامشخص", subtitle = "مرحله دیگری را انتخاب کنید")
                        }
                    }
                }
            }
        }
    }

    if (state.pickerTarget != null) {
        DfModalBottomSheet(onDismissRequest = viewModel::closePicker) {
            DfSheetScaffold(
                compactContent = true,
                title = if (state.pickerTarget == WizardPickerTarget.Party) "انتخاب مخاطب" else "انتخاب ملک",
                icon = if (state.pickerTarget == WizardPickerTarget.Party) DfIcons.Users else DfIcons.Home,
                iconTint = DfThemeColors.textSecondary(),
                bodyHeightFraction = 0.82f,
                onClose = viewModel::closePicker,
                scrollable = true,
            ) {
                DfPanelSearchField(
                    query = state.pickerQuery, onQueryChange = viewModel::onPickerQueryChange,
                    placeholder = if (state.pickerTarget == WizardPickerTarget.Party) "نام یا شماره مخاطب" else "جست‌وجوی ملک",
                    onSearch = { viewModel.onPickerQueryChange(state.pickerQuery) },
                    modifier = Modifier.fillMaxWidth(),
                )
                if (state.pickerApplying) {
                    LinearProgressIndicator(Modifier.fillMaxWidth(), color = DfThemeColors.primary())
                    Text("در حال دریافت اطلاعات…", color = DfThemeColors.textSecondary())
                } else if (state.pickerLoading) {
                    LinearProgressIndicator(Modifier.fillMaxWidth(), color = DfThemeColors.primary())
                    Text("در حال جست‌وجو…", color = DfThemeColors.textSecondary())
                } else if (state.pickerItems.isEmpty()) {
                    DfEmptyState(title = "نتیجه‌ای نیست", subtitle = "عبارت دیگری را امتحان کنید")
                } else {
                    state.pickerItems.forEachIndexed { index, item ->
                        Surface(
                            onClick = { viewModel.applyPickerItem(item) },
                            shape = AppShapes.CardSmall,
                            color = androidx.compose.ui.graphics.Color.Transparent,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(vertical = AppSpacing.xs),
                                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(if (state.pickerTarget == WizardPickerTarget.Party) DfIcons.User else DfIcons.Home, null, tint = DfThemeColors.textSecondary(), modifier = Modifier.size(20.dp))
                            Column(Modifier.weight(1f)) {
                                Text(item.displayTitle(), fontWeight = FontWeight.SemiBold, style = AppTypography.labelLarge)
                                if (item.displaySubtitle().isNotBlank()) {
                                    Text(
                                        item.displaySubtitle(),
                                        style = AppTypography.labelSmall,
                                        color = DfThemeColors.textMuted(),
                                    )
                                }
                            }
                            Icon(DfIcons.ChevronLeft, null, tint = DfThemeColors.textMuted(), modifier = Modifier.size(16.dp))
                            }
                        }
                        if (index < state.pickerItems.lastIndex) androidx.compose.material3.HorizontalDivider(color = DfThemeColors.outlineSubtle())
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WizardStepper(
    steps: List<ir.divarfiling.mobile.core.network.ContractWizardStepDto>,
    activeIndex: Int,
    onStepClick: (Int) -> Unit,
) {
    if (steps.isEmpty()) return
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                localizedContractStep(steps.getOrNull(activeIndex)?.key.orEmpty()),
                style = AppTypography.cardTitle,
                fontWeight = FontWeight.Bold,
                color = DfThemeColors.textPrimary(),
            )
            Text(
                "مرحله ${ir.divarfiling.mobile.core.design.DateUtils.toPersianDigits((activeIndex + 1).toString())} از " +
                    ir.divarfiling.mobile.core.design.DateUtils.toPersianDigits(steps.size.toString()),
                style = AppTypography.labelSmall,
                color = DfThemeColors.textSecondary(),
            )
        }
        LinearProgressIndicator(
            progress = { ((activeIndex + 1).toFloat() / steps.size).coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(4.dp),
            color = DfThemeColors.primary(),
            trackColor = DfThemeColors.surfaceVariant(),
        )
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        ) {
            steps.forEachIndexed { index, step ->
                val active = index == activeIndex
                Surface(onClick = { onStepClick(index) }, color = Color.Transparent,
                    modifier = Modifier.semantics { this.selected = active }) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.heightIn(min = 48.dp).padding(horizontal = 8.dp), contentAlignment = Alignment.Center) {
                            Text(step.label.takeIf { it.isNotBlank() && it != step.key } ?: localizedContractStep(step.key),
                                style = AppTypography.labelLarge,
                                color = if (active) DfThemeColors.primary() else DfThemeColors.textSecondary(),
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal)
                        }
                        Box(Modifier.width(28.dp).height(2.dp).background(if (active) DfThemeColors.primary() else Color.Transparent))
                    }
                }
            }
        }
    }
}

@Composable
private fun WizardBottomBar(
    stepIndex: Int,
    stepTotal: Int,
    isSaving: Boolean,
    canEdit: Boolean,
    onPrevious: () -> Unit,
    onSave: () -> Unit,
    onSaveNext: () -> Unit,
    onFinish: () -> Unit,
    isReview: Boolean,
) {
    Surface(color = DfThemeColors.surface()) {
        Column {
        HorizontalDivider(color = DfThemeColors.outlineSubtle())
        ContractFooterActions(
            modifier = Modifier.fillMaxWidth().navigationBarsPadding()
                .padding(horizontal = AppSpacing.screenHorizontal, vertical = AppSpacing.sm),
        ) {
            if (stepIndex > 0) {
                DfSecondaryButton(
                    text = "قبلی",
                    onClick = onPrevious,
                    enabled = !isSaving,
                    modifier = Modifier.weight(1f),
                )
            }
            if (isReview || !canEdit) {
                ContractPremiumButton(
                    text = "بازگشت به جزئیات",
                    onClick = onFinish,
                    modifier = Modifier.weight(2f),
                )
            } else {
                DfSecondaryButton(
                    text = if (isSaving) "…" else "ذخیره",
                    onClick = onSave,
                    enabled = canEdit && !isSaving,
                    modifier = Modifier.weight(1f),
                )
                ContractPremiumButton(
                    text = if (isSaving) "در حال ذخیره…" else if (stepIndex >= stepTotal - 2) "ذخیره و مرور" else "ذخیره و بعدی",
                    onClick = onSaveNext,
                    enabled = canEdit && !isSaving,
                    modifier = Modifier.weight(2f),
                )
            }
        }
        }
    }
}
