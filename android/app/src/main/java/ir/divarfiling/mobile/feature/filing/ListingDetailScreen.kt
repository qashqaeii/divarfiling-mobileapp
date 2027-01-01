package ir.divarfiling.mobile.feature.filing

import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import ir.divarfiling.mobile.core.design.components.DfMoreAction
import ir.divarfiling.mobile.core.design.components.DfMoreActionsSheet
import androidx.compose.runtime.saveable.rememberSaveable
import ir.divarfiling.mobile.core.design.components.DfDetailSectionSelector
import androidx.compose.foundation.lazy.rememberLazyListState
import ir.divarfiling.mobile.core.design.DossierShareOptions
import ir.divarfiling.mobile.core.design.DossierShareFormatter
import ir.divarfiling.mobile.core.design.DossierShareKind
import ir.divarfiling.mobile.core.design.components.DossierShareSheet
import ir.divarfiling.mobile.core.share.DossierShareActions
import ir.divarfiling.mobile.core.design.components.DfDetailSkeleton
import ir.divarfiling.mobile.core.design.components.DfErrorBanner
import ir.divarfiling.mobile.core.design.components.DfPullRefresh
import ir.divarfiling.mobile.core.design.components.DfScreenContainerColor

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import ir.divarfiling.mobile.core.design.components.DfModalBottomSheet
import ir.divarfiling.mobile.feature.crm.components.ListingSendSheet
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import ir.divarfiling.mobile.core.design.components.DfSnackbarHost as SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfStatusBanner
import ir.divarfiling.mobile.core.design.components.DfStatusTone
import ir.divarfiling.mobile.core.design.components.DfDetailPageHeader
import ir.divarfiling.mobile.core.filing.ListingLocationUtils
import ir.divarfiling.mobile.core.filing.ListingRetentionUtils
import ir.divarfiling.mobile.core.design.components.DfHeaderSections
import ir.divarfiling.mobile.core.design.components.DfEmptyState
import ir.divarfiling.mobile.core.design.components.DfEmptyVariant
import ir.divarfiling.mobile.core.network.ListingDetailDto
import ir.divarfiling.mobile.feature.crm.ContactPickerSheet
import ir.divarfiling.mobile.feature.crm.components.ContactReminderSheet
import ir.divarfiling.mobile.core.filing.ListingImageUtils
import ir.divarfiling.mobile.feature.share.PublicShareSettingsSheet
import ir.divarfiling.mobile.feature.filing.components.AdvertiserAnalysisSheet
import ir.divarfiling.mobile.feature.filing.components.FilingChrome
import ir.divarfiling.mobile.feature.filing.components.ListingDetailGallerySection
import ir.divarfiling.mobile.feature.filing.components.ListingGalleryActionsRow
import ir.divarfiling.mobile.feature.filing.components.ListingDetailHeader
import ir.divarfiling.mobile.feature.filing.components.ListingPersonalFolderPickerSheet
import ir.divarfiling.mobile.feature.filing.components.ListingEditSheet
import ir.divarfiling.mobile.feature.filing.components.ListingLocationSection
import ir.divarfiling.mobile.feature.filing.components.ListingAiSummarySection
import ir.divarfiling.mobile.feature.filing.components.ListingContactsSection
import ir.divarfiling.mobile.feature.filing.components.ListingNotesSection
import ir.divarfiling.mobile.feature.filing.components.ListingNotesSheet
import ir.divarfiling.mobile.feature.filing.components.ListingMarketBenchmarkCard
import ir.divarfiling.mobile.feature.filing.components.ListingDeleteConfirmSheet
import ir.divarfiling.mobile.feature.filing.components.ListingDeleteDangerZone
import ir.divarfiling.mobile.feature.filing.components.ListingOwnerPhoneSheet
import ir.divarfiling.mobile.feature.filing.components.ListingQuickActionsRow
import ir.divarfiling.mobile.feature.filing.components.ListingSpecsCard
import ir.divarfiling.mobile.core.design.components.FeatureProfilePanels

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListingDetailScreen(
    onBack: () -> Unit,
    onOpenCreatedProperty: (Long) -> Unit = {},
    onOpenAi: (String) -> Unit = {},
    onOpenContact: (Long) -> Unit = {},
    viewModel: ListingDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val listing = state.listing
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.pendingWhatsAppShare) {
        val message = state.pendingWhatsAppShare ?: return@LaunchedEffect
        openWhatsApp(context, message)
        viewModel.clearPendingWhatsAppShare()
    }

    LaunchedEffect(state.pendingCreatedPropertyId) {
        val propertyId = state.pendingCreatedPropertyId ?: return@LaunchedEffect
        viewModel.clearPendingCreatedProperty()
        onOpenCreatedProperty(propertyId)
    }

    LaunchedEffect(state.successMessage, state.error) {
        state.successMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessage()
        }
        state.error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = DfScreenContainerColor,
    ) { padding ->
        DfPullRefresh(
            isRefreshing = state.isRefreshing,
            onRefresh = viewModel::refresh,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            when {
                state.isLoading -> DfDetailSkeleton()
                state.error != null && listing == null -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                    ) {
                        DfDetailPageHeader(
                            title = "جزئیات آگهی",
                            sectionLabel = DfHeaderSections.FILING,
                            onBack = onBack,
                            titleIcon = DfIcons.File,
                        )
                        DfErrorBanner(
                            state.error!!,
                            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                        )
                        DfEmptyState(
                            title = "بارگذاری ناموفق",
                            subtitle = "اتصال را بررسی کنید و دوباره تلاش کنید",
                            variant = DfEmptyVariant.Error,
                            actionLabel = "تلاش مجدد",
                            onAction = viewModel::refresh,
                            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                        )
                    }
                }
                listing != null -> {
                    ListingDetailContent(
                        listing = listing,
                        isFavorite = listing.meta?.isFavorite == true,
                        aiSummary = state.aiSummary,
                        isSummarizing = state.isSummarizing,
                        aiIsFallback = state.aiIsFallback,
                        aiModelLabel = state.aiModelLabel,
                        aiSummaryHighlights = state.aiSummaryHighlights,
                        aiNegotiationTip = state.aiNegotiationTip,
                        onBack = onBack,
                        onFavoriteToggle = viewModel::toggleFavorite,
                        onEdit = viewModel::openEditSheet,
                        onOwnerPhone = viewModel::openOwnerPhoneSheet,
                        onSendToContact = { viewModel.toggleContactPicker(true) },
                        onShare = { viewModel.toggleShareSheet(true) },
                        onWhatsAppShare = { viewModel.toggleShareSheet(true) },
                        onOpenDivar = (listing.shareLink ?: listing.link)?.takeIf { it.isNotBlank() }?.let { link ->
                            { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link))) }
                        },
                        onSetReminder = viewModel::openReminderSheet,
                        onSaveAsPersonal = viewModel::openPersonalFolderPicker,
                        onViewPersonalProperty = listing.personalPropertyId?.let { id ->
                            { onOpenCreatedProperty(id) }
                        },
                        onOpenAi = { onOpenAi(listing.token) },
                        onDelete = viewModel::requestDelete,
                        onEditNotes = viewModel::openNotesSheet,
                        onGenerateSummary = viewModel::summarizeListing,
                        onCopySummary = {
                            val text = state.aiSummary
                            if (text.isNotBlank()) {
                                copyToClipboard(context, text)
                                viewModel.showMessage("خلاصه کپی شد")
                            }
                        },
                        onOpenContact = onOpenContact,
                        onUnlinkContact = viewModel::unlinkContact,
                        onCallContact = { phone -> dialPhone(context, phone) },
                        onCopyLink = {
                            val publicUrl = listing.publicShare?.shareUrl?.takeIf { it.isNotBlank() }
                            if (publicUrl != null) {
                                copyToClipboard(context, publicUrl)
                                viewModel.showMessage("لینک صفحه عمومی کپی شد")
                            } else if (!listing.shareLink.isNullOrBlank()) {
                                copyToClipboard(context, listing.shareLink!!)
                                viewModel.showMessage("لینک آگهی کپی شد")
                            } else {
                                copyToClipboard(context, listing.token)
                                viewModel.showMessage("کد آگهی کپی شد")
                            }
                        },
                        onCopyAdCode = {
                            copyToClipboard(context, listing.token)
                            viewModel.showMessage("کد آگهی کپی شد")
                        },
                        onAdvertiserAnalysisClick = {
                            viewModel.toggleAdvertiserAnalysisSheet(true)
                        },
                        onNavigate = {
                            if (listing.latitude != null && listing.longitude != null) {
                                val uri = Uri.parse(
                                    "geo:${listing.latitude},${listing.longitude}?q=${listing.latitude},${listing.longitude}",
                                )
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                                }.onFailure {
                                    viewModel.showMessage("اپلیکیشن نقشه در دسترس نیست")
                                }
                            } else {
                                viewModel.showMessage("مختصات ملک ثبت نشده است")
                            }
                        },
                    )
                }
            }
        }
    }

    if (state.showShareSheet && listing != null) {
        val shareOptions = viewModel.listingShareOptions()
        val preview = DossierShareFormatter.fromDetail(listing, shareOptions)
        val publicShare = listing.publicShare
        DfModalBottomSheet(onDismissRequest = { viewModel.toggleShareSheet(false) }) {
            DossierShareSheet(
                previewText = preview,
                kind = DossierShareKind.FILING,
                note = state.shareNote,
                includeDivarLink = state.shareIncludeLink,
                publicShareUrl = publicShare?.shareUrl,
                publicShareViewCount = publicShare?.viewCount ?: 0,
                includePublicPageLink = state.shareIncludePublicPage,
                onIncludePublicPageLinkChange = viewModel::onShareIncludePublicPageChange,
                includeAddress = false,
                includeInternalNotes = false,
                includeAmenities = state.shareIncludeAmenities,
                onNoteChange = viewModel::onShareNoteChange,
                onIncludeDivarLinkChange = viewModel::onShareIncludeLinkChange,
                onIncludeAddressChange = {},
                onIncludeInternalNotesChange = {},
                onIncludeAmenitiesChange = viewModel::onShareIncludeAmenitiesChange,
                onShare = { text -> DossierShareActions.shareText(context, text) },
                onWhatsApp = { text -> DossierShareActions.openWhatsApp(context, text) },
                onBale = { text -> DossierShareActions.openBale(context, text) },
                onTelegram = { text -> DossierShareActions.openTelegram(context, text) },
                onSms = { text -> DossierShareActions.openSms(context, text) },
                onCopy = { text ->
                    DossierShareActions.copyToClipboard(context, text)
                    viewModel.showMessage("متن پیام کپی شد")
                },
                onCopyPublicLink = publicShare?.shareUrl?.takeIf { it.isNotBlank() }?.let { url ->
                    {
                        copyToClipboard(context, url)
                        viewModel.showMessage("لینک صفحه عمومی کپی شد")
                    }
                },
                onOpenPublicPreview = publicShare?.shareUrl?.takeIf { it.isNotBlank() }?.let { url ->
                    {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                    }
                },
                onManagePublicShare = {
                    viewModel.toggleShareSheet(false)
                    viewModel.togglePublicShareSettingsSheet(true)
                },
                onSendToContact = {
                    viewModel.toggleShareSheet(false)
                    viewModel.toggleContactPicker(true)
                },
                onDismiss = { viewModel.toggleShareSheet(false) },
            )
        }
    }

    if (state.showContactPicker) {
        ContactPickerSheet(
            onDismiss = { viewModel.toggleContactPicker(false) },
            onContactSelected = { contact -> viewModel.onContactSelectedForSend(contact.id) },
        )
    }

    if (state.showSendDialog && listing != null) {
        val sendPreview = DossierShareFormatter.fromDetail(
            listing,
            DossierShareOptions(
                customNote = state.sendNote,
                includePublicPageLink = true,
                publicPageUrl = listing.publicShare?.shareUrl.orEmpty(),
            ),
        )
        DfModalBottomSheet(onDismissRequest = viewModel::dismissSendDialog) {
                ListingSendSheet(
                note = state.sendNote,
                previewText = state.sendPreviewOverride ?: sendPreview,
                isSubmitting = state.isLinking,
                isGenerating = state.sendAiLoading,
                aiError = state.sendAiError,
                canUndoAi = state.sendPreviewPrevious != null,
                onGenerateAi = { viewModel.generateSendPreview(state.sendPreviewOverride ?: sendPreview) },
                onUndoAi = viewModel::undoSendAi,
                onPreviewChange = viewModel::onSendPreviewChange,
                onNoteChange = viewModel::onSendNoteChange,
                onSend = { viewModel.sendToContact(false) },
                onSendWhatsApp = { viewModel.sendToContact(true) },
                onSendBale = {
                    DossierShareActions.openBale(context, state.sendPreviewOverride ?: sendPreview)
                    viewModel.sendToContact(false)
                },
                onDismiss = viewModel::dismissSendDialog,
            )
        }
    }

    if (state.showOwnerPhoneSheet) {
        DfModalBottomSheet(onDismissRequest = viewModel::dismissOwnerPhoneSheet) {
            val officialListingUrl = DivarContactPolicy.officialUrl(state.divarCaptchaFallbackUrl)
                ?: DivarContactPolicy.officialUrl(listing?.shareLink)
            val captchaUrl = DivarContactPolicy.officialUrl(state.divarCaptchaPostUrl) ?: officialListingUrl
            ListingOwnerPhoneSheet(
                name = state.ownerNameDraft,
                phone = state.ownerPhoneDraft,
                isSaving = state.isSavingPhone,
                onNameChange = viewModel::onOwnerNameChange,
                onPhoneChange = viewModel::onOwnerPhoneChange,
                onSave = viewModel::saveOwnerPhone,
                onCall = { phone -> DossierShareActions.dial(context, phone) },
                onSms = { phone -> DossierShareActions.openSms(context, "سلام", phone) },
                onWhatsApp = { phone -> DossierShareActions.openWhatsApp(context, "سلام", phone) },
                onBale = { phone -> DossierShareActions.openBale(context, "سلام", phone) },
                onDismiss = viewModel::dismissOwnerPhoneSheet,
                divarEnabled = state.divarContactEnabled,
                divarStatusLoading = state.divarStatusLoading,
                divarButtonState = state.divarButtonState,
                divarShowConnectedBadge = state.divarShowConnectedBadge,
                divarPhoneMasked = state.divarPhoneMasked,
                divarConnectStep = state.divarConnectStep,
                divarConnectPhone = state.divarConnectPhoneDraft,
                divarOtp = state.divarOtpDraft,
                divarBusy = state.divarBusy,
                divarError = state.divarError,
                divarListingOutcome = state.divarListingOutcome,
                divarStatusFailed = state.divarStatusFailed,
                divarOtpRemaining = state.divarOtpRemaining,
                divarResendRemaining = state.divarResendRemaining,
                divarFetched = state.divarFetched,
                divarConnectionLimited = state.divarConnectionLimited,
                onDivarRefresh = viewModel::refreshDivarContactStatus,
                onDivarResendOtp = viewModel::resendDivarOtp,
                onDivarConnectPhoneChange = viewModel::onDivarConnectPhoneChange,
                onDivarOtpChange = viewModel::onDivarOtpChange,
                onDivarAction = viewModel::onDivarActionClick,
                onDivarSendOtp = viewModel::sendDivarOtp,
                onDivarVerifyOtp = viewModel::verifyDivarOtp,
                onDivarCancelConnect = viewModel::cancelDivarConnect,
                onDivarBackToPhone = viewModel::backToDivarPhoneStep,
                onDivarDisconnect = viewModel::disconnectDivarContact,
                onDivarOpenCaptcha = captchaUrl?.let { url ->
                    {
                        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                            .onSuccess { viewModel.markDivarCaptchaOpened() }
                            .onFailure { viewModel.onDivarOpenFailed() }
                        Unit
                    }
                },
                onDivarRetryAfterCaptcha = viewModel::retryDivarAfterCaptcha,
                divarUrl = officialListingUrl,
                onOpenDivar = officialListingUrl?.let { url ->
                    {
                        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                            .onFailure { viewModel.onDivarOpenFailed() }
                        Unit
                    }
                },
            )
        }
    }

    if (state.showReminderSheet) {
        DfModalBottomSheet(onDismissRequest = viewModel::dismissReminderSheet) {
            ContactReminderSheet(
                title = state.reminderTitle,
                note = state.reminderNote,
                dueMillis = state.reminderDueMillis,
                recurrence = state.reminderRecurrence,
                isSubmitting = state.isSavingReminder,
                sheetTitle = "یادآور آگهی",
                onTitleChange = viewModel::onReminderTitleChange,
                onNoteChange = viewModel::onReminderNoteChange,
                onDueChange = viewModel::onReminderDueChange,
                onRecurrenceChange = viewModel::onReminderRecurrenceChange,
                onDismiss = viewModel::dismissReminderSheet,
                onSubmit = viewModel::createStandaloneReminder,
            )
        }
    }

    if (state.showEditSheet && listing != null) {
        DfModalBottomSheet(onDismissRequest = viewModel::dismissEditSheet) {
            ListingEditSheet(
                listing = listing,
                form = state.editForm,
                isSubmitting = state.isSavingEdit,
                onFormChange = { viewModel.onEditFormChange { _ -> it } },
                onCallOwner = state.editForm.ownerPhone.trim().takeIf { it.isNotBlank() }?.let { phone ->
                    { DossierShareActions.dial(context, phone) }
                },
                onSmsOwner = state.editForm.ownerPhone.trim().takeIf { it.isNotBlank() }?.let { phone ->
                    { DossierShareActions.openSms(context, "سلام", phone) }
                },
                onWhatsAppOwner = state.editForm.ownerPhone.trim().takeIf { it.isNotBlank() }?.let { phone ->
                    { DossierShareActions.openWhatsApp(context, "سلام", phone) }
                },
                onBaleOwner = state.editForm.ownerPhone.trim().takeIf { it.isNotBlank() }?.let { phone ->
                    { DossierShareActions.openBale(context, "سلام", phone) }
                },
                onSave = viewModel::saveEdit,
                onDismiss = viewModel::dismissEditSheet,
            )
        }
    }

    if (state.showNotesSheet) {
        DfModalBottomSheet(onDismissRequest = viewModel::dismissNotesSheet) {
            ListingNotesSheet(
                note = state.noteDraft,
                tag = state.tagDraft,
                tagOptions = listing?.meta?.tagOptions.orEmpty().ifEmpty {
                    listOf("تماس", "بازدید", "علاقه‌مند", "رد")
                },
                isSubmitting = state.isSavingMeta,
                onNoteChange = viewModel::onNoteDraftChange,
                onTagChange = viewModel::onTagDraftChange,
                onSave = viewModel::saveNotes,
                onDismiss = viewModel::dismissNotesSheet,
            )
        }
    }

    if (state.showPublicShareSettingsSheet) {
        DfModalBottomSheet(onDismissRequest = { viewModel.togglePublicShareSettingsSheet(false) }) {
            PublicShareSettingsSheet(
                propertyTitle = listing?.title.orEmpty(),
                publicPageUrl = listing?.publicShare?.shareUrl.orEmpty(),
                publicPageActive = listing?.publicShare?.isActive == true,
                shareAi = state.shareAi,
                settingsLoading = state.shareSettingsLoading,
                settingsError = state.shareSettingsError,
                onRetrySettings = viewModel::retryPublicShareDefaults,
                showDescription = state.shareShowDescription,
                saveDisplayAsDefault = state.saveDisplayAsDefault,
                onShowDescriptionChange = viewModel::onShareShowDescriptionChange,
                onSaveDisplayAsDefaultChange = viewModel::onSaveDisplayAsDefaultChange,
                supportsPrivateDetails = false,
                onGenerateShareCopy = viewModel::generatePublicShareCopy,
                saveWelcomeAsDefault = state.saveWelcomeAsDefault,
                onSaveWelcomeAsDefaultChange = viewModel::onSaveWelcomeAsDefaultChange,
                consultantName = state.shareConsultantName,
                consultantPhone = state.shareConsultantPhone,
                welcomeMessage = state.shareWelcomeMessage,
                defaultShareMessage = state.shareDefaultShareMessage,
                isActive = state.sharePublicIsActive,
                showDivarLink = state.sharePublicShowDivarLink,
                showFullAddress = state.sharePublicShowFullAddress,
                showInternalNotes = state.sharePublicShowInternalNotes,
                approximateLocation = state.shareApproximateLocation,
                approximateLocationRadiusM = state.shareApproximateLocationRadiusM,
                showNearbyPois = state.shareShowNearbyPois,
                isSubmitting = state.isSavingEdit,
                onConsultantNameChange = viewModel::onShareConsultantNameChange,
                onConsultantPhoneChange = viewModel::onShareConsultantPhoneChange,
                onWelcomeMessageChange = viewModel::onShareWelcomeMessageChange,
                onDefaultShareMessageChange = viewModel::onShareDefaultShareMessageChange,
                onIsActiveChange = viewModel::onSharePublicIsActiveChange,
                onShowDivarLinkChange = viewModel::onSharePublicShowDivarLinkChange,
                onShowFullAddressChange = viewModel::onSharePublicShowFullAddressChange,
                onShowInternalNotesChange = viewModel::onSharePublicShowInternalNotesChange,
                onApproximateLocationChange = viewModel::onShareApproximateLocationChange,
                onApproximateLocationRadiusChange = viewModel::onShareApproximateLocationRadiusChange,
                onShowNearbyPoisChange = viewModel::onShareShowNearbyPoisChange,
                onSave = viewModel::savePublicShareSettings,
                onDismiss = { viewModel.togglePublicShareSettingsSheet(false) },
            )
        }
    }

    if (state.showPersonalFolderPicker && listing != null) {
        DfModalBottomSheet(
            onDismissRequest = viewModel::dismissPersonalFolderPicker,
            dismissOnScrimOrSwipe = !state.isSavingProperty,
        ) {
            ListingPersonalFolderPickerSheet(
                listing = listing,
                folders = state.personalFolders,
                searchQuery = state.personalFolderSearchQuery,
                isLoadingFolders = state.isLoadingPersonalFolders,
                foldersError = state.personalFoldersError,
                selectedFolderId = state.selectedPersonalFolderId,
                choiceExplicit = state.personalFolderChoiceExplicit,
                withoutFolderSelected = state.personalFolderChoiceExplicit && state.selectedPersonalFolderId == null,
                showCreateForm = state.showCreatePersonalFolderForm,
                newFolderName = state.newPersonalFolderName,
                isCreatingFolder = state.isCreatingPersonalFolder,
                createFolderError = state.createPersonalFolderError,
                isSubmitting = state.isSavingProperty,
                transferError = state.personalTransferError,
                folderAssignFailed = state.folderAssignFailed,
                onSearchChange = viewModel::onPersonalFolderSearchChange,
                onSelectFolder = viewModel::selectPersonalFolder,
                onSelectWithoutFolder = viewModel::selectWithoutFolder,
                onOpenCreateForm = viewModel::openCreatePersonalFolderForm,
                onDismissCreateForm = viewModel::dismissCreatePersonalFolderForm,
                onNewFolderNameChange = viewModel::onNewPersonalFolderNameChange,
                onCreateFolder = viewModel::createPersonalFolder,
                onRetryLoadFolders = viewModel::loadPersonalFolders,
                onConfirm = viewModel::confirmSaveAsPersonalProperty,
                onRetryFolderAssign = viewModel::retryPersonalFolderAssignment,
                onDismiss = viewModel::dismissPersonalFolderPicker,
            )
        }
    }

    if (state.showAdvertiserAnalysisSheet && listing?.advertiserAnalysis != null) {
        AdvertiserAnalysisSheet(
            analysis = listing.advertiserAnalysis!!,
            isSubmitting = state.isSubmittingAdvertiserFeedback,
            onDismiss = { viewModel.toggleAdvertiserAnalysisSheet(false) },
            onSubmitFeedback = viewModel::submitAdvertiserFeedback,
        )
    }

    if (state.showDeleteDialog && listing != null) {
        ListingDeleteConfirmSheet(
            listing = listing,
            isDeleting = state.isDeleting,
            errorMessage = state.error,
            onConfirm = { viewModel.deleteListing(onBack) },
            onDismiss = viewModel::dismissDeleteDialog,
        )
    }
}

@Composable
private fun ListingDetailContent(
    listing: ListingDetailDto,
    isFavorite: Boolean,
    aiSummary: String,
    isSummarizing: Boolean,
    aiIsFallback: Boolean,
    aiModelLabel: String = "",
    aiSummaryHighlights: List<String> = emptyList(),
    aiNegotiationTip: String = "",
    onBack: () -> Unit,
    onFavoriteToggle: () -> Unit,
    onEdit: () -> Unit,
    onOwnerPhone: () -> Unit,
    onSendToContact: () -> Unit,
    onShare: () -> Unit,
    onWhatsAppShare: () -> Unit,
    onOpenDivar: (() -> Unit)?,
    onSetReminder: () -> Unit,
    onSaveAsPersonal: () -> Unit,
    onViewPersonalProperty: (() -> Unit)? = null,
    onOpenAi: () -> Unit,
    onDelete: () -> Unit,
    onEditNotes: () -> Unit,
    onGenerateSummary: () -> Unit,
    onCopySummary: () -> Unit,
    onOpenContact: (Long) -> Unit,
    onUnlinkContact: (Long) -> Unit,
    onCallContact: (String) -> Unit,
    onCopyLink: () -> Unit,
    onCopyAdCode: () -> Unit,
    onAdvertiserAnalysisClick: () -> Unit = {},
    onNavigate: () -> Unit,
) {
    val context = LocalContext.current
    val galleryImages = ListingImageUtils.buildGalleryUrls(listing)
    val locationParts = remember(listing) { ListingLocationUtils.parts(listing) }
    val hasLocationInfo = remember(locationParts) {
        ListingLocationUtils.hasLocationContent(locationParts)
    }
    val hasCoordinates = listing.latitude != null && listing.longitude != null
    val canOpenDivar = onOpenDivar != null
    val canNavigate = hasCoordinates
    var section by rememberSaveable(listing.token) { mutableStateOf("overview") }
    val detailListState = rememberLazyListState()
    LaunchedEffect(section) { detailListState.scrollToItem(0) }

    Column(Modifier.fillMaxSize()) {
                ListingDetailCommandPanel(
                    onBack = onBack,
                    isFavorite = isFavorite,
                    onFavoriteToggle = onFavoriteToggle,
                    onEdit = onEdit,
                    onSaveAsPersonal = onSaveAsPersonal,
                    onOpenDivar = if (canOpenDivar) onOpenDivar else null,
                    onNavigate = if (canNavigate) onNavigate else null,
                    isAddedToPersonal = listing.isAddedToPersonal,
                    onViewPersonalProperty = onViewPersonalProperty,
                    onSendToContact = onSendToContact,
                    onShare = onShare,
                    onOwnerPhone = onOwnerPhone,
                    onWhatsAppShare = onWhatsAppShare,
                    onSetReminder = onSetReminder,
                    onOpenAi = onOpenAi,
                    onDelete = onDelete,
                    showSaveAsPersonal = !listing.isAddedToPersonal,
                    onCopyAdCode = onCopyAdCode,
                    onCopyLink = onCopyLink,
                )
    LazyColumn(
        modifier = Modifier.weight(1f).fillMaxWidth(),
        state = detailListState,
        contentPadding = PaddingValues(bottom = AppSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
            if (ListingRetentionUtils.isWarning(listing.retention)) {
                item {
                    DfStatusBanner(
                        modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                        title = "این فایل در آستانه پاک‌سازی است",
                        message = ListingRetentionUtils.warningMessage(listing.retention?.daysRemaining),
                        tone = DfStatusTone.Warning,
                        actionLabel = if (!listing.isAddedToPersonal) "افزودن به املاک من" else null,
                        onAction = if (!listing.isAddedToPersonal) onSaveAsPersonal else null,
                    )
                }
            }

            if(section == "overview") {
                item(key = "listing-identity") {
                    ir.divarfiling.mobile.feature.filing.components.ListingDetailIdentity(listing)
                }
                if(galleryImages.isNotEmpty()) item {
                    ir.divarfiling.mobile.feature.filing.components.ListingMosaicGallery(images = galleryImages, height = 184.dp)
                }

            item {
                ListingDetailHeader(
                    listing = listing,
                    showTitle = false,
                    onCopyAdCode = onCopyAdCode,
                    onAdvertiserAnalysisClick = onAdvertiserAnalysisClick,
                )
            }


            }
            item(key = "detail-sections") {
                DfDetailSectionSelector(listOf("overview" to "نمای کلی", "specs" to "مشخصات",
                    "people" to "مالک", "analysis" to "تحلیل"), section, { section = it },
                    Modifier.padding(horizontal = AppSpacing.screenHorizontal))
            }

            if(section == "overview") {
                item(key = "overview-specifications") {
                    ListingSpecsCard(
                        listing = listing,
                        modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                    )
                }
                if (hasLocationInfo || hasCoordinates) {
                    item(key = "overview-location") {
                        ListingLocationSection(
                            listing = listing,
                            hasCoordinates = hasCoordinates,
                            onNavigate = onNavigate,
                            onCopyLink = onCopyLink,
                            onOpenDivar = onOpenDivar,
                            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                        )
                    }
                }
                item(key = "overview-source-health") {
                    ListingSourceHealthBadge(
                        listing.sourceHealth,
                        modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                        detailed = false,
                    )
                }
            }
            if(section == "specs") {
            item {
                ListingSpecsCard(
                    listing = listing,
                    modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                )
            }

            }
            if(section == "analysis" && listing.market != null) {
                item {
                    ListingMarketBenchmarkCard(
                        market = listing.market,
                        modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                    )
                }
            }

            if(section == "people") {

            item {
                ListingContactsSection(
                    contacts = listing.linkedContacts,
                    ownerName = listing.ownerName.orEmpty(),
                    ownerPhone = listing.ownerPhone.orEmpty(),
                    tenantName = listing.tenantName.orEmpty(),
                    tenantPhone = listing.tenantPhone.orEmpty(),
                    isVacant = listing.isVacant,
                    onAdd = onSendToContact,
                    onContactClick = onOpenContact,
                    onCall = onCallContact,
                    onSms = { phone -> DossierShareActions.openSms(context, "سلام", phone) },
                    onWhatsApp = { phone -> DossierShareActions.openWhatsApp(context, "سلام", phone) },
                    onBale = { phone -> DossierShareActions.openBale(context, "سلام", phone) },
                    onUnlink = onUnlinkContact,
                    onEditOwner = onOwnerPhone,
                    onEditTenant = onEdit,
                    modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                )
            }

            item {
                ir.divarfiling.mobile.feature.filing.components.ListingAdvertiserDetail(listing, onAdvertiserAnalysisClick)
            }
            item {
                ListingNotesSection(
                    meta = listing.meta,
                    onEdit = onEditNotes,
                    modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                )
            }
            }
            if(section == "specs") {
            item {
                FeatureProfilePanels(
                    profile = listing.featureProfile,
                    highlights = listing.listingHighlights,
                    title = "مشخصات کامل ملک",
                    subtitle = "ساختمان، امکانات، سند، شرایط سکونت و تأسیسات",
                    emptyMessage = null,
                )
            }

            if (hasLocationInfo || hasCoordinates || onOpenDivar != null) {
                item {
                    ListingLocationSection(
                        listing = listing,
                        hasCoordinates = hasCoordinates,
                        onNavigate = onNavigate,
                        onCopyLink = onCopyLink,
                        onOpenDivar = onOpenDivar,
                        modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                    )
                }
            }

            }
            if(section == "analysis") {
            item {
                ListingAiSummarySection(
                    summary = aiSummary,
                    isLoading = isSummarizing,
                    isFallback = aiIsFallback,
                    modelLabel = aiModelLabel.takeIf { it.isNotBlank() },
                    highlights = aiSummaryHighlights,
                    negotiationTip = aiNegotiationTip,
                    onGenerate = onGenerateSummary,
                    onCopy = onCopySummary,
                    onOpenAssistant = onOpenAi,
                    modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                )
            }

            }

    }
    }
}

@Composable
private fun ListingDetailCommandPanel(
    onBack: () -> Unit,
    isFavorite: Boolean,
    onFavoriteToggle: () -> Unit,
    onEdit: () -> Unit,
    onSaveAsPersonal: () -> Unit,
    onOpenDivar: (() -> Unit)?,
    onNavigate: (() -> Unit)?,
    isAddedToPersonal: Boolean,
    onViewPersonalProperty: (() -> Unit)?,
    onSendToContact: () -> Unit,
    onShare: () -> Unit,
    onOwnerPhone: () -> Unit,
    onWhatsAppShare: () -> Unit,
    onSetReminder: () -> Unit,
    onOpenAi: (() -> Unit)?,
    onDelete: (() -> Unit)?,
    showSaveAsPersonal: Boolean,
    onCopyAdCode: () -> Unit,
    onCopyLink: () -> Unit,
) {
    var showMore by remember { mutableStateOf(false) }
    val actions = buildList {
        add(DfMoreAction("ارسال به مخاطب", onSendToContact, DfIcons.UserPlus))
        add(DfMoreAction("ویرایش آگهی", onEdit, DfIcons.Pencil))
        add(DfMoreAction("کپی شناسه آگهی", onCopyAdCode, DfIcons.Copy))
        onOpenDivar?.let { add(DfMoreAction("مشاهده در دیوار", it, DfIcons.ExternalLink)) }
        onNavigate?.let { add(DfMoreAction("مسیریابی", it, DfIcons.Compass)) }
        add(DfMoreAction("واتساپ", onWhatsAppShare, DfIcons.MessageCircle))
        add(DfMoreAction("یادآور", onSetReminder, DfIcons.Bell))
        onOpenAi?.let { add(DfMoreAction("دستیار هوشمند", it, DfIcons.Sparkles)) }
        onDelete?.let { add(DfMoreAction("حذف آگهی", it, DfIcons.Trash, destructive = true)) }
    }
    Surface(color = DfScreenContainerColor, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(horizontal = AppSpacing.screenHorizontal)) {
            Row(Modifier.fillMaxWidth().heightIn(min = 48.dp),
                verticalAlignment = Alignment.CenterVertically) {
                ListingHeaderIcon("بازگشت", DfIcons.ChevronLeft, onBack)
                Text("جزئیات ملک", modifier = Modifier.weight(1f),
                    style = AppTypography.cardTitle, fontWeight = FontWeight.SemiBold,
                    color = DfThemeColors.textPrimary())
                androidx.compose.material3.IconButton(onClick = onFavoriteToggle, modifier = Modifier.size(48.dp)) {
                    Icon(
                        if (isFavorite) androidx.compose.material.icons.Icons.Filled.Favorite else androidx.compose.material.icons.Icons.Outlined.FavoriteBorder,
                        if (isFavorite) "حذف از علاقه‌مندی" else "افزودن به علاقه‌مندی",
                        tint = if (isFavorite) DfThemeColors.error() else DfThemeColors.textPrimary(),
                        modifier = Modifier.size(22.dp)
                    )
                }
                ListingHeaderIcon("کپی لینک", DfIcons.Copy, onCopyLink)
                ListingHeaderIcon("عملیات بیشتر", DfIcons.MoreVertical, { showMore = true })
            }
            Row(Modifier.fillMaxWidth().padding(bottom = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                ListingCommandTile("تماس", DfIcons.Phone, onOwnerPhone, Modifier.weight(1f), primary = true)
                ListingCommandTile(if (isAddedToPersonal) "املاک من" else "ذخیره", DfIcons.Building,
                    if (isAddedToPersonal) onViewPersonalProperty else onSaveAsPersonal, Modifier.weight(1f))
                ListingCommandTile("اشتراک", DfIcons.Share2, onShare, Modifier.weight(1f))
                ListingCommandTile("دیوار", DfIcons.ExternalLink, onOpenDivar, Modifier.weight(1f))
            }
            HorizontalDivider(color = DfThemeColors.cardOutline(false))
        }
    }
    DfMoreActionsSheet(visible = showMore, onDismiss = { showMore = false }, actions = actions)
}

@Composable
private fun ListingCommandTile(label: String, icon: ImageVector, action: (() -> Unit)?, modifier: Modifier, primary: Boolean = false) {
    val content: @Composable () -> Unit = {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Icon(icon, null, modifier = Modifier.size(19.dp))
            Text(label, style = AppTypography.labelSmall, maxLines = 1)
        }
    }
    if (primary) {
        androidx.compose.material3.Button(onClick = { action?.invoke() }, enabled = action != null,
            modifier = modifier.heightIn(min = 56.dp), shape = FilingChrome.shapeSmall,
            contentPadding = PaddingValues(horizontal = 2.dp, vertical = 5.dp)) { content() }
    } else {
        androidx.compose.material3.OutlinedButton(onClick = { action?.invoke() }, enabled = action != null,
            modifier = modifier.heightIn(min = 56.dp), shape = FilingChrome.shapeSmall,
            colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(contentColor = DfThemeColors.textSecondary()),
            contentPadding = PaddingValues(horizontal = 2.dp, vertical = 5.dp)) { content() }
    }
}

@Composable
private fun ListingHeaderIcon(label: String, icon: ImageVector, action: (() -> Unit)?) {
    androidx.compose.material3.IconButton(onClick = { action?.invoke() }, enabled = action != null,
        modifier = Modifier.size(48.dp)) {
        Icon(icon, contentDescription = label,
            tint = if (action != null) DfThemeColors.textPrimary() else DfThemeColors.textMuted(),
            modifier = Modifier.size(22.dp))
    }
}

private fun dialPhone(context: Context, phone: String) {
    DossierShareActions.dial(context, phone)
}

private fun openWhatsApp(context: Context, message: String) {
    val text = Uri.encode(message)
    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/?text=$text")))
}

private fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("divar_link", text))
}
