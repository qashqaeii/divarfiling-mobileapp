package ir.divarfiling.mobile.feature.contracts

import androidx.compose.foundation.layout.imePadding
import ir.divarfiling.mobile.core.design.components.DfAdaptiveFieldRow
import androidx.compose.foundation.layout.consumeWindowInsets
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import ir.divarfiling.mobile.core.design.components.DfSnackbarHost as SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfConfirmBottomSheet
import ir.divarfiling.mobile.core.design.components.DfDetailPageHeader
import ir.divarfiling.mobile.core.design.components.DfEmptyState
import ir.divarfiling.mobile.core.design.components.DfEmptyVariant
import ir.divarfiling.mobile.core.design.components.DfErrorBanner
import ir.divarfiling.mobile.core.design.components.DfScreenContainerColor
import ir.divarfiling.mobile.core.design.components.DfSecondaryButton
import ir.divarfiling.mobile.core.design.components.DfStatusBanner
import ir.divarfiling.mobile.core.design.components.DfStatusTone
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

@Composable
fun ContractHandoverWizardScreen(
    onBack: () -> Unit,
    onFinished: () -> Unit,
    onOpenPdf: (Long, Long) -> Unit = { _, _ -> },
    viewModel: ContractHandoverWizardViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let(viewModel::uploadPhoto)
    }
    var showPublishConfirm by rememberSaveable { mutableStateOf(false) }
    var showResetConfirm by rememberSaveable { mutableStateOf(false) }
    var showAllHealthyConfirm by rememberSaveable { mutableStateOf(false) }
    var equipmentToRemove by rememberSaveable { mutableIntStateOf(-1) }
    var customKeyToRemove by rememberSaveable { mutableIntStateOf(-1) }
    val step = viewModel.currentStep
    val wizard = state.wizard
    val steps = wizard.handoverSteps()
    val stepLabel = steps.firstOrNull { it.key == step }?.title ?: handoverStepTitle(step)
    val listState = rememberLazyListState()
    LaunchedEffect(step) {
        listState.scrollToItem(0)
    }
    val editable = state.canEdit && !state.published

    LaunchedEffect(state.snackbar) {
        state.snackbar?.let { snackbar.showSnackbar(it); viewModel.consumeSnackbar() }
    }
    LaunchedEffect(state.justPublished) {
        // Viewing an already-published handover is not a new publish event.
        if (state.justPublished) onFinished()
    }
    LaunchedEffect(state.navigateBack) {
        if (state.navigateBack) {
            viewModel.consumeNavigateBack()
            onBack()
        }
    }
    BackHandler { viewModel.requestExit() }

    if (state.showUnsavedPrompt) {
        DfConfirmBottomSheet(
            compactContent = true,
            title = "ذخیره تغییرات صورت‌جلسه",
            message = "اطلاعات این مرحله هنوز ذخیره نشده است. ابتدا تغییرات را ذخیره کنید تا هنگام خروج یا رفتن به مرحله دیگر از دست نروند.",
            sectionLabel = "صورت‌جلسه تحویل",
            confirmText = "ذخیره و ادامه",
            cancelText = "ادامه ویرایش",
            onConfirm = viewModel::confirmSaveBeforeNavigation,
            onDismiss = viewModel::dismissUnsavedPrompt,
            dismissOnScrimOrSwipe = false,
        )
    }
    if (showPublishConfirm) {
        DfConfirmBottomSheet(
            compactContent = true,
            title = "ارسال صورت‌جلسه تحویل",
            message = "نسخه ثبت‌شده را برای تأیید طرفین ارسال می‌کنید. پیش از ارسال از صحت اطلاعات، کلیدها، تجهیزات و وضعیت ملک مطمئن شوید.",
            sectionLabel = "صورت‌جلسه تحویل",
            confirmText = "تأیید و ارسال",
            cancelText = "بازبینی مجدد",
            onConfirm = {
                showPublishConfirm = false
                viewModel.saveStep(advance = false, publish = true)
            },
            onDismiss = { showPublishConfirm = false },
            dismissOnScrimOrSwipe = false,
        )
    }
    if (showResetConfirm) {
        DfConfirmBottomSheet(
            compactContent = true,
            title = "بازنشانی بررسی ملک",
            message = "وضعیت تمام بخش‌های بررسی ملک به «بررسی نشده» برمی‌گردد و توضیحات ثبت‌شده این مرحله پاک می‌شوند. این تغییر تا هنگام ذخیره به سرور ارسال نمی‌شود.",
            sectionLabel = "صورت‌جلسه تحویل",
            confirmText = "بازنشانی موارد",
            onConfirm = {
                showResetConfirm = false
                viewModel.resetConditions()
            },
            onDismiss = { showResetConfirm = false },
            destructive = true,
        )
    }
    if (showAllHealthyConfirm) {
        DfConfirmBottomSheet(
            compactContent = true,
            title = "ثبت همه موارد به‌عنوان سالم",
            message = "وضعیت تمام قسمت‌های بررسی‌شده، ازجمله مواردی که قبلاً آسیب یا نیاز به تعمیر داشته‌اند، به «سالم» تغییر می‌کند. از بررسی حضوری مطمئن شوید.",
            sectionLabel = "صورت‌جلسه تحویل",
            confirmText = "همه موارد سالم‌اند",
            onConfirm = {
                showAllHealthyConfirm = false
                viewModel.markAllConditionsOk()
            },
            onDismiss = { showAllHealthyConfirm = false },
        )
    }
    if (customKeyToRemove >= 0) {
        DfConfirmBottomSheet(
            compactContent = true,
            title = "حذف کلید سفارشی",
            message = "این کلید از فهرست تحویل حذف می‌شود. تغییرات پس از ذخیره مرحله اعمال خواهند شد.",
            sectionLabel = "صورت‌جلسه تحویل",
            confirmText = "حذف کلید",
            onConfirm = {
                viewModel.removeCustomKey(customKeyToRemove)
                customKeyToRemove = -1
            },
            onDismiss = { customKeyToRemove = -1 },
            destructive = true,
        )
    }
    if (equipmentToRemove >= 0) {
        DfConfirmBottomSheet(
            compactContent = true,
            title = "حذف تجهیز",
            message = "این مورد از فهرست تجهیزات صورت‌جلسه حذف خواهد شد. سایر تجهیزات تغییر نمی‌کنند.",
            sectionLabel = "صورت‌جلسه تحویل",
            confirmText = "حذف مورد",
            onConfirm = {
                viewModel.removeEquipment(equipmentToRemove)
                equipmentToRemove = -1
            },
            onDismiss = { equipmentToRemove = -1 },
            destructive = true,
        )
    }

    Scaffold(
        modifier = Modifier.imePadding(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = DfScreenContainerColor,
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            DfDetailPageHeader(
                title = "صورت‌جلسه تحویل ملک",
                subtitle = stepLabel,
                onBack = viewModel::requestExit,
                modifier = Modifier.statusBarsPadding(),
            )
        },
        bottomBar = {
            if (!state.isLoading && wizard != null) {
                Surface(
                    color = DfThemeColors.surface(),
                    shadowElevation = if (DfThemeColors.isDark()) 0.dp else 2.dp,
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = AppSpacing.screenHorizontal, vertical = AppSpacing.sm),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                    ) {
                        if (state.isDirty && editable) {
                            Text(
                                "تغییرات این مرحله هنوز ذخیره نشده‌اند",
                                style = AppTypography.labelSmall,
                                color = DfThemeColors.warning(),
                            )
                        }
                        DfAdaptiveFieldRow {
                            val prev = (wizard["prev_step"] as? JsonPrimitive)?.contentOrNull.orEmpty()
                            if (prev.isNotBlank() && step != "review") {
                                DfSecondaryButton(
                                    text = "قبلی",
                                    onClick = { viewModel.goToStep(prev) },
                                    enabled = !state.isSaving,
                                    modifier = Modifier.weight(0.65f),
                                )
                            }
                            if (step == "review" && editable) {
                                ContractPremiumButton(
                                    text = "ارسال برای تأیید طرفین",
                                    onClick = { showPublishConfirm = true },
                                    enabled = !state.isSaving && !state.isDirty &&
                                        state.creatorAck && !state.sendDisabled,
                                    loading = state.isSaving,
                                    modifier = Modifier.weight(1.6f),
                                )
                            } else if (editable) {
                                ContractPremiumButton(
                                    text = "ذخیره و ادامه",
                                    onClick = { viewModel.saveStep(advance = true) },
                                    enabled = !state.isSaving,
                                    loading = state.isSaving,
                                    modifier = Modifier.weight(1.6f),
                                )
                            } else {
                                DfSecondaryButton(
                                    text = "بازگشت به قرارداد",
                                    onClick = viewModel::requestExit,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                        if (editable && step != "review" && state.isDirty) {
                            DfSecondaryButton(
                                text = "ذخیره همین مرحله (بدون ادامه)",
                                onClick = { viewModel.saveStep(advance = false) },
                                enabled = !state.isSaving,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }
        },
    ) { padding ->
        when {
            state.isLoading -> Column(
                modifier = Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)
                    .padding(horizontal = AppSpacing.screenHorizontal),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.md),
            ) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = DfThemeColors.primary(),
                )
                Text(
                    "در حال آماده‌سازی اطلاعات صورت‌جلسه…",
                    style = AppTypography.bodyDescription,
                    color = DfThemeColors.textSecondary(),
                )
            }
            wizard == null -> Column(
                modifier = Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)
                    .padding(horizontal = AppSpacing.screenHorizontal),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.md),
            ) {
                DfEmptyState(
                    title = "اطلاعات صورت‌جلسه بارگذاری نشد",
                    subtitle = state.error ?: "ارتباط را بررسی کرده و دوباره تلاش کنید.",
                    variant = DfEmptyVariant.Error,
                    actionLabel = "تلاش مجدد",
                    onAction = { viewModel.load() },
                )
                DfSecondaryButton(
                    text = "بازگشت به قرارداد",
                    onClick = viewModel::requestExit,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            else -> LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding),
                contentPadding = PaddingValues(
                    horizontal = AppSpacing.screenHorizontal,
                    vertical = AppSpacing.md,
                ),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.md),
            ) {
                item(key = "handover-progress") {
                    HandoverWizardStepper(wizard, step, viewModel::goToStep)
                }
                if (!editable) {
                    item(key = "handover-readonly") {
                        DfStatusBanner(
                            title = "حالت فقط نمایش",
                            message = state.statusLabel.ifBlank {
                                "این صورت‌جلسه دیگر قابل ویرایش نیست."
                            },
                            tone = DfStatusTone.Info,
                        )
                    }
                }
                state.error?.let { message ->
                    item(key = "handover-error") {
                        DfErrorBanner(message = message)
                    }
                }
                item(key = "handover-step-$step") {
                    when (step) {
                        "basic" -> HandoverBasicStepContent(state, editable, viewModel::updateBasic)
                        "keys" -> HandoverKeysStepContent(
                            state, editable,
                            onCountDelta = viewModel::incrementKey,
                            onNotes = { index, value -> viewModel.updateKey(index, notes = value) },
                            onCustomTypeChange = viewModel::setCustomKeyType,
                            onAddCustom = viewModel::addCustomKey,
                            onKeyTypeChange = { index, value -> viewModel.updateKey(index, type = value) },
                            onRemoveCustom = { customKeyToRemove = it },
                        )
                        "meters" -> HandoverMetersStepContent(state, editable, viewModel::updateMeter)
                        "conditions" -> Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
                            HandoverConditionsStepContent(
                                state = state,
                                enabled = editable,
                                onStatus = { index, status -> viewModel.updateCondition(index, status = status) },
                                onNote = { index, note -> viewModel.updateCondition(index, note = note) },
                                onMarkAllOk = { showAllHealthyConfirm = true },
                                onReset = { showResetConfirm = true },
                                onUploadPhoto = { photoPicker.launch("image/*") },
                                photoCaption = state.photoCaption,
                                onPhotoCaption = viewModel::setPhotoCaption,
                            )
                            HandoverPhotosGrid(
                                contractId = viewModel.contractId,
                                photos = state.photos,
                                repository = viewModel.repository,
                            )
                        }
                        "equipment" -> HandoverEquipmentStepContent(
                            state = state,
                            enabled = editable,
                            onChip = viewModel::addEquipmentFromChip,
                            onUpdate = viewModel::updateEquipment,
                            onAddRow = viewModel::addEquipmentRow,
                            onRemove = { equipmentToRemove = it },
                        )
                        "review" -> HandoverReviewStepContent(
                            state = state,
                            enabled = editable,
                            onEditStep = viewModel::goToStep,
                            onOpenPdf = { onOpenPdf(viewModel.contractId, viewModel.handoverId) },
                            onAckChange = viewModel::setCreatorAck,
                        )
                        else -> DfEmptyState(
                            title = "مرحله ناشناخته",
                            subtitle = "از نوار مراحل بخش دیگری را انتخاب کنید.",
                        )
                    }
                }
            }
        }
    }
}
