package ir.divarfiling.mobile.feature.crm

import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.lazy.rememberLazyListState
import ir.divarfiling.mobile.core.design.components.DfDetailSectionSelector
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.divarfiling.mobile.R
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfHapticPerformer
import ir.divarfiling.mobile.core.design.DfHaptics
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfConfirmBottomSheet
import ir.divarfiling.mobile.core.design.components.DfDecorIcons
import ir.divarfiling.mobile.core.design.components.DfDetailPageHeader
import ir.divarfiling.mobile.core.design.components.DfDetailSkeleton
import ir.divarfiling.mobile.core.design.components.DfErrorBanner
import ir.divarfiling.mobile.core.design.components.DfHeaderSections
import ir.divarfiling.mobile.core.design.components.DfModalBottomSheet
import ir.divarfiling.mobile.core.design.components.DfPullRefresh
import ir.divarfiling.mobile.core.design.components.DfScreenContainerColor
import ir.divarfiling.mobile.core.design.components.DfSnackbarHost
import ir.divarfiling.mobile.core.design.components.rememberDfSnackbarHostState
import ir.divarfiling.mobile.core.design.components.showDfMessage
import ir.divarfiling.mobile.core.share.DossierShareActions
import ir.divarfiling.mobile.feature.ai.message.ContactSmartMessageSheet
import ir.divarfiling.mobile.feature.crm.components.ActivityLogSheet
import ir.divarfiling.mobile.feature.crm.components.ContactActivityTimeline
import ir.divarfiling.mobile.feature.crm.components.ArchiveReactivationDueSheet
import ir.divarfiling.mobile.feature.crm.components.ContactArchiveSheet
import ir.divarfiling.mobile.feature.crm.components.archiveDueColorFromStatus
import ir.divarfiling.mobile.feature.crm.components.ContactDealCard
import ir.divarfiling.mobile.feature.crm.components.ContactDetailEmptyActionCard
import ir.divarfiling.mobile.feature.crm.components.ContactDetailHero
import ir.divarfiling.mobile.feature.crm.components.ContactDetailInsightStrip
import ir.divarfiling.mobile.feature.crm.components.ContactDetailNextStepCard
import ir.divarfiling.mobile.feature.crm.components.ContactDetailSectionHeader
import ir.divarfiling.mobile.feature.crm.components.ContactDetailStatusBar
import ir.divarfiling.mobile.feature.crm.components.ContactDocumentCard
import ir.divarfiling.mobile.feature.crm.components.ContactEditSheet
import ir.divarfiling.mobile.feature.crm.components.ContactLinkedListingCard
import ir.divarfiling.mobile.feature.crm.components.ContactLinkedListingsHeader
import ir.divarfiling.mobile.feature.crm.components.LinkedListingSelectionBar
import ir.divarfiling.mobile.feature.crm.components.ContactMatchesSheet
import ir.divarfiling.mobile.feature.crm.components.ContactNoteSheet
import ir.divarfiling.mobile.feature.crm.components.ContactProfileDossier
import ir.divarfiling.mobile.feature.crm.components.ContactQuickActionItem
import ir.divarfiling.mobile.feature.crm.components.ContactReminderCard
import ir.divarfiling.mobile.feature.crm.components.ContactReminderSheet
import ir.divarfiling.mobile.feature.crm.components.ContactRestoreSheet
import ir.divarfiling.mobile.feature.crm.components.ContactTeamAssignSheet
import ir.divarfiling.mobile.feature.crm.components.PropertyListCard
import ir.divarfiling.mobile.feature.crm.components.SendFilingSheet
import ir.divarfiling.mobile.core.network.LinkedListingDto
import ir.divarfiling.mobile.core.network.ContactPortfolioShareItem
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import ir.divarfiling.mobile.feature.team.AgencySpaceProvenanceBadge
import ir.divarfiling.mobile.feature.team.AgencySpacePublishSheet

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactDetailScreen(
    onBack: () -> Unit,
    onDealClick: (Long) -> Unit = {},
    onPropertyClick: (Long) -> Unit = {},
    onCreateDeal: (Long) -> Unit = {},
    onOpenAi: (Long) -> Unit = {},
    onOpenAgencySpaceItem: (Long) -> Unit = {},
    viewModel: ContactDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val contact = state.data?.contact
    val snackbarHostState = rememberDfSnackbarHostState()
    val haptics = DfHaptics.rememberPerformer()
    val documentPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { viewModel.uploadDocument(it) }
    }
    var showSmartMessage by remember { mutableStateOf(false) }
    var requestedDeviceTransfer by remember(contact?.id) { mutableStateOf(false) }
    var showDeviceTransfer by remember(contact?.id) { mutableStateOf(false) }
    LaunchedEffect(requestedDeviceTransfer) {
        if (requestedDeviceTransfer) {
            // Let the actions sheet leave composition before opening another window.
            androidx.compose.runtime.withFrameNanos { }
            androidx.compose.runtime.withFrameNanos { }
            requestedDeviceTransfer = false
            showDeviceTransfer = true
        }
    }

    state.portfolioSharePreview?.let { preview ->
        var message by rememberSaveable(preview.message) { mutableStateOf(preview.message) }
        var previousAiText by remember(preview.message) { mutableStateOf<String?>(null) }
        var aiBusy by remember(preview.message) { mutableStateOf(false) }
        var aiError by remember(preview.message) { mutableStateOf<String?>(null) }
        ir.divarfiling.mobile.core.design.components.DfModalBottomSheet(onDismissRequest = viewModel::clearPortfolioSharePreview) {
            ir.divarfiling.mobile.core.design.components.DfSheetScaffold(
                title = "پیش‌نمایش پیام املاک", onClose = viewModel::clearPortfolioSharePreview, compactContent = true,
                footer = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        val available = ContactSocialShare.resolveMessagingChannels(
                            preview.phone, emptyList(), preview.socialLinks
                        )
                        available.forEach { channel ->
                            androidx.compose.material3.Button(
                                onClick = {
                                    ContactSocialShare.open(context, preview.copy(channel = channel.key, message = message))
                                    viewModel.clearPortfolioSharePreview()
                                },
                                enabled = message.isNotBlank() && !aiBusy,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Icon(DfIcons.Send, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("ارسال با ${channel.label}")
                            }
                        }
                        androidx.compose.material3.OutlinedButton(
                            onClick = {
                                ir.divarfiling.mobile.core.share.DossierShareActions.shareText(context, message, "ارسال پیشنهاد ملک")
                                viewModel.clearPortfolioSharePreview()
                            },
                            enabled = message.isNotBlank(), modifier = Modifier.fillMaxWidth(),
                        ) { Text("ارسال با برنامه‌های دیگر") }
                        TextButton(onClick = {
                            ContactSocialShare.open(context, preview.copy(channel = "copy", message = message))
                            viewModel.clearPortfolioSharePreview()
                        }, enabled = message.isNotBlank(), modifier = Modifier.fillMaxWidth()) { Text("کپی متن و لینک") }
                    }
                }
            ) {
                Text("متن و لینک‌های عمومی را قبل از ارسال بررسی کنید.")
                Row(modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically) {
                    if (previousAiText != null) {
                        IconButton(onClick = {
                            previousAiText?.let { message = it }
                            previousAiText = null
                        }, enabled = !aiBusy) {
                            Icon(DfIcons.RotateCcw, contentDescription = "بازگردانی متن قبلی",
                                modifier = Modifier.size(20.dp))
                        }
                    }
                    IconButton(onClick = {
                        val original = message
                        aiBusy = true
                        aiError = null
                        viewModel.rewritePortfolioMessage(original) { generated, error ->
                            aiBusy = false
                            if (generated != null && message == original) {
                                previousAiText = original
                                message = generated
                            } else if (generated != null) {
                                aiError = "متن تغییر کرده است؛ دوباره تلاش کنید."
                            } else aiError = error ?: "تولید پیام انجام نشد."
                        }
                    }, enabled = !aiBusy && message.isNotBlank()) {
                        if (aiBusy) androidx.compose.material3.CircularProgressIndicator(
                            modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        else Icon(DfIcons.Sparkles, contentDescription = "تولید متن با هوش مصنوعی",
                            modifier = Modifier.size(20.dp))
                    }
                }
                aiError?.let { Text(it, color = androidx.compose.material3.MaterialTheme.colorScheme.error) }
                ir.divarfiling.mobile.feature.ai.voice.VoiceTextField(value = message, onValueChange = { message = it },
                    modifier = Modifier.fillMaxWidth(), label = "متن پیام", minLines = 3, maxLines = 8)
                TextButton(onClick = { message = preview.message }, enabled = message != preview.message) { Text("بازگردانی متن اولیه") }
            }
        }
    }

    LaunchedEffect(state.pendingSocialShare) {
        val pending = state.pendingSocialShare ?: return@LaunchedEffect
        ContactSocialShare.open(context, pending)
        viewModel.clearPendingSocialShare()
    }

    LaunchedEffect(state.successMessage, state.error) {
        state.successMessage?.let {
            snackbarHostState.showDfMessage(it)
            viewModel.clearMessage()
        }
        state.error?.let {
            if (!state.showEditSheet) {
                snackbarHostState.showDfMessage(it)
                viewModel.clearMessage()
            }
        }
    }

    Scaffold(
        containerColor = DfScreenContainerColor,
        snackbarHost = { DfSnackbarHost(snackbarHostState) },
    ) { padding ->
        DfPullRefresh(
            isRefreshing = state.isRefreshing,
            onRefresh = viewModel::refresh,
            modifier = Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding),
        ) {
            when {
                state.isLoading && state.data == null -> DfDetailSkeleton()
                state.error != null && state.data == null -> {
                    DfDetailPageHeader(
                        title = "جزئیات مخاطب",
                        sectionLabel = DfHeaderSections.CRM,
                        onBack = onBack,
                        titleIconRes = DfDecorIcons.User,
                        showBottomDivider = true,
                    )
                    DfErrorBanner(
                        state.error!!,
                        onRetry = viewModel::refresh,
                        modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                    )
                }
                state.data != null -> {
                    val detail = state.data!!
                    val contactInfo = detail.contact
                    val nbaAction = resolveContactNba(contactInfo, deals = detail.deals, linkedListings = detail.linkedListings)
                    val visibleActions = buildVisibleContactActions(
                        contactInfo,
                        context,
                        viewModel,
                        haptics,
                        onOpenSmartMessage = {
                            showSmartMessage = true
                        },
                    )
                    val moreActions = buildMoreContactActions(
                        contact = contactInfo,
                        canEdit = detail.canEdit,
                        agencySpace = detail.agencySpace,
                        context = context,
                        viewModel = viewModel,
                        pickDocument = documentPicker::launch,
                        onCreateDeal = { onCreateDeal(contactInfo.id) },
                        onDeviceTransfer = { requestedDeviceTransfer = true },
                    )
                    val statusForBar = contactCommunicationStatus(contactInfo)
                    val canManage = detail.canEdit && !contactInfo.isArchived
                    val canMatch = canManage && CrmConstants.isMatchEligible(contactInfo.customerType)
                    var section by rememberSaveable(contactInfo.id) { mutableStateOf("overview") }
                    val listings = detail.linkedListings
                    val properties = detail.properties
                    var selectedListingIds by rememberSaveable(contactInfo.id) { mutableStateOf(arrayListOf<Long>()) }
                    var selectedPropertyIds by rememberSaveable(contactInfo.id) { mutableStateOf(arrayListOf<Long>()) }
                    var portfolioShareItems by remember(contactInfo.id) { mutableStateOf<List<ContactPortfolioShareItem>?>(null) }
                    val selectedListings = listings.filter { it.id in selectedListingIds }
                    val selectedProperties = properties.filter { it.id in selectedPropertyIds }
                    fun listingItems(files: List<LinkedListingDto>) = files.map {
                        ContactPortfolioShareItem("divar", listingId = it.id)
                    }
                    val selectedItems = selectedProperties.map { ContactPortfolioShareItem("crm", propertyId = it.id) } +
                        listingItems(selectedListings)
                    val selectionMode = section == "files" && detail.canEdit && selectedItems.isNotEmpty()
                    val shareTargets = remember(contactInfo.phone, contactInfo.activeChannels, contactInfo.socialLinks) {
                        ContactLinkedListingShare.targets(contactInfo.phone, contactInfo.activeChannels, contactInfo.socialLinks)
                    }
                    LaunchedEffect(listings, properties, detail.canEdit) {
                        val listingIds = listings.mapTo(hashSetOf()) { it.id }
                        val propertyIds = properties.mapTo(hashSetOf()) { it.id }
                        selectedListingIds = ArrayList(selectedListingIds.filter { detail.canEdit && it in listingIds })
                        selectedPropertyIds = ArrayList(selectedPropertyIds.filter { detail.canEdit && it in propertyIds })
                    }
                    fun clearSelection() {
                        selectedListingIds = arrayListOf()
                        selectedPropertyIds = arrayListOf()
                    }
                    BackHandler(enabled = selectionMode) { if (!state.isSubmitting) clearSelection() }
                    fun toggleProperty(id: Long) {
                        if (state.isSubmitting || !detail.canEdit) return
                        selectedPropertyIds = ArrayList(
                            if (id in selectedPropertyIds) selectedPropertyIds.filterNot { it == id }
                            else selectedPropertyIds + id,
                        )
                    }
                    portfolioShareItems?.let { files ->
                        ir.divarfiling.mobile.core.design.components.DfModalBottomSheet(onDismissRequest = { portfolioShareItems = null }) {
                            ir.divarfiling.mobile.core.design.components.DfSheetScaffold(title = "ارسال به مخاطب", onClose = { portfolioShareItems = null }, compactContent = true) {
                                Column(Modifier.fillMaxWidth()) {
                                    Text("متن و لینک عمومی ${DateUtils.toPersianDigits(files.size.toString())} ملک برای ${contactInfo.fullName} آماده می‌شود.")
                                    shareTargets.forEach { target ->
                                        TextButton(onClick = {
                                            portfolioShareItems = null
                                            viewModel.shareRelatedProperties(files, target.key)
                                        }, enabled = !state.isSubmitting) {
                                            Text(CrmContactChannels.channelDef(target.key)?.label ?: target.key)
                                        }
                                    }
                                    if (shareTargets.isEmpty()) {
                                        Text("شماره موبایل یا شناسه پیام‌رسان مخاطب ثبت نشده است؛ می‌توانید از اشتراک‌گذاری عمومی استفاده کنید.")
                                    }
                                    TextButton(onClick = {
                                        portfolioShareItems = null
                                        viewModel.shareRelatedProperties(files, "copy")
                                    }, enabled = !state.isSubmitting) { Text("ارسال با برنامه‌های دیگر") }
                                    TextButton(onClick = {
                                        portfolioShareItems = null
                                        viewModel.shareRelatedProperties(files, "copy")
                                    }, enabled = !state.isSubmitting) { Text("کپی متن و لینک عمومی") }
                                }
                            }
                        }
                    }
                    val contactListState = rememberLazyListState()
                    LaunchedEffect(section) { contactListState.scrollToItem(0) }

                    Column(Modifier.fillMaxSize()) {
                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        state = contactListState,
                        contentPadding = PaddingValues(
                            top = 4.dp,
                            bottom = AppSpacing.xl,
                        ),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        item {
                            ContactDetailHero(
                                contact = contactInfo,
                                onBack = onBack,
                                onEdit = { viewModel.toggleEditSheet(true) },
                                showEdit = detail.canEdit,
                                visibleActions = visibleActions,
                                moreActions = moreActions,
                            )
                        }
                        if (contactInfo.isArchived) {
                            item {
                                ContactArchivedSummary(
                                    contact = contactInfo,
                                    canEdit = detail.canEdit,
                                    onEditDue = { viewModel.toggleArchiveDueEditSheet(true) },
                                )
                            }
                        }
                        detail.agencySpaceProvenance?.let { prov ->
                            item {
                                AgencySpaceProvenanceBadge(
                                    provenance = prov,
                                    onOpenSpaceItem = onOpenAgencySpaceItem,
                                    modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                                )
                            }
                        }
                        item(key = "contact-sections") {
                            DfDetailSectionSelector(listOf("overview" to "پرونده", "files" to "املاک مرتبط",
                                "followup" to "پیگیری", "history" to "سوابق"), section, {
                                    if (section != it) clearSelection()
                                    section = it
                                },
                                Modifier.padding(horizontal = AppSpacing.screenHorizontal))
                        }
                        if(section == "overview") {
                        if (canMatch && nbaAction.kind != ContactNbaKind.ViewSuggestions) {
                            item(key = "contact-smart-matches") {
                                ContactDetailEmptyActionCard(
                                    title = "فایل‌های پیشنهادی",
                                    subtitle = "ملک‌های متناسب با معیارهای این مخاطب را بررسی و پیشنهاد کنید.",
                                    cta = "مشاهده پیشنهادها",
                                    onClick = { viewModel.toggleMatchesSheet(true) },
                                    icon = DfIcons.Sparkles,
                                )
                            }
                        }
                        if (canManage || nbaAction.kind == ContactNbaKind.Call || nbaAction.kind == ContactNbaKind.ContinueDeal) item {
                            ContactDetailNextStepCard(
                                title = nbaAction.title,
                                subtitle = nbaAction.subtitle,
                                cta = nbaAction.cta,
                                tone = nbaAction.tone,
                                onClick = {
                                    haptics.confirm()
                                    performContactNba(
                                        nba = nbaAction,
                                        contact = contactInfo,
                                        context = context,
                                        viewModel = viewModel,
                                        onDealClick = onDealClick,
                                    )
                                },
                            )
                        }
                        item {
                            ContactDetailStatusBar(
                                currentStatus = statusForBar,
                                onStatusChange = viewModel::changeStatus,
                                enabled = !contactInfo.isArchived && detail.canEdit,
                            )
                        }
                        item {
                            ContactProfileDossier(
                                contact = contactInfo,
                                onCommunicationClick = { channel, value ->
                                    when (channel) {
                                        "phone" -> {
                                            val number = ir.divarfiling.mobile.core.util.PhoneNormalizer.normalize(value)
                                            if (number.isNotBlank()) {
                                                runCatching {
                                                    context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number")))
                                                }
                                            }
                                        }
                                        "email" -> runCatching {
                                            context.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${Uri.encode(value)}")))
                                        }
                                        "sms" -> runCatching {
                                            context.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:${Uri.encode(value)}")))
                                        }
                                        "whatsapp" -> DossierShareActions.openWhatsApp(
                                            context,
                                            DossierShareActions.greetingForContact(contactInfo.fullName),
                                            value,
                                        )
                                        else -> ContactSocialShare.openContactProfile(context, channel, value)
                                    }
                                },
                            )
                        }

                        }
                        if(section == "followup") {
                        val reminders = detail.reminders
                        if (!canManage && reminders.isEmpty() && detail.deals.isEmpty()) item {
                            Text("پیگیری یا معامله‌ای ثبت نشده است.", modifier = Modifier.padding(AppSpacing.screenHorizontal), color = DfThemeColors.textSecondary())
                        }
                        if(reminders.isEmpty() && canManage) item {
                            ContactDetailEmptyActionCard(title = "یادآوری ثبت نشده", subtitle = "پیگیری بعدی را تنظیم کنید", cta = "یادآور جدید", onClick = { viewModel.toggleReminderDialog(true) }, icon = DfIcons.Bell)
                        }
                        if (reminders.isNotEmpty()) {
                            item { ContactDetailSectionHeader("یادآورها", reminders.size) }
                            items(reminders, key = { "reminder-${it.id ?: it.hashCode().toLong()}" }) { reminder ->
                                reminder.id?.let { id ->
                                    ContactReminderCard(
                                        reminder = reminder,
                                        onComplete = { viewModel.completeReminder(id) },
                                        onPostpone = { viewModel.postponeReminder(id) },
                                        onEdit = { viewModel.openReminderEditor(reminder) },
                                    )
                                }
                            }
                        }

                        val deals = detail.deals
                        if (deals.isNotEmpty()) item { ContactDetailSectionHeader("معاملات", deals.size) }
                        if (deals.isEmpty() && canManage) {
                            item {
                                ContactDetailEmptyActionCard(
                                    title = "هنوز معامله‌ای ثبت نشده",
                                    subtitle = "اولین معامله این مخاطب را بسازید و مسیر فروش را دنبال کنید",
                                    cta = "ایجاد",
                                    onClick = { onCreateDeal(contactInfo.id) },
                                    icon = DfIcons.Handshake,
                                )
                            }
                        } else {
                            items(deals, key = { "deal-${it.id}" }) { deal ->
                                ContactDealCard(deal, onClick = { onDealClick(deal.id) })
                            }
                        }

                        }
                        if(section == "files") {
                        if (detail.canEdit && CrmConstants.isMatchEligible(contactInfo.customerType) && !contactInfo.isArchived) {
                            item(key = "files-smart-matches") {
                                ContactDetailEmptyActionCard(
                                    title = "پیشنهاد ملک به مخاطب",
                                    subtitle = "فایل‌های مناسب جدید را بر اساس معیارهای مخاطب پیدا کنید.",
                                    cta = "مشاهده پیشنهادها",
                                    onClick = { viewModel.toggleMatchesSheet(true) },
                                    icon = DfIcons.Sparkles,
                                )
                            }
                        }
                        if (properties.isNotEmpty()) {
                            item {
                                ContactDetailSectionHeader("فایل‌های املاک من", properties.size)
                                if (detail.canEdit) TextButton(
                                    enabled = !state.isSubmitting,
                                    onClick = {
                                        selectedPropertyIds = if (selectedProperties.size == properties.size) arrayListOf()
                                        else ArrayList(properties.map { it.id })
                                    },
                                ) { Text(if (selectedProperties.size == properties.size) "لغو انتخاب همه" else "انتخاب همه") }
                            }
                            items(properties, key = { "property-${it.id}" }) { property ->
                                PropertyListCard(
                                    property = property,
                                    onClick = { onPropertyClick(property.id) },
                                    modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                                    showSelection = detail.canEdit,
                                    selectionMode = selectionMode,
                                    selected = property.id in selectedPropertyIds,
                                    onToggleSelect = { toggleProperty(property.id) },
                                    onLongSelect = if (detail.canEdit) ({ toggleProperty(property.id) }) else null,
                                    onShareToContact = if (detail.canEdit) ({
                                        portfolioShareItems = listOf(ContactPortfolioShareItem("crm", propertyId = property.id))
                                    }) else null,
                                )
                            }
                        }

                        if (listings.isNotEmpty()) {
                            item(key = "linked-listings-header") {
                                ContactLinkedListingsHeader(
                                    count = listings.size,
                                    allSelected = selectedListings.size == listings.size,
                                    canSelect = detail.canEdit && !state.isSubmitting,
                                    onToggleAll = {
                                        selectedListingIds = if (selectedListings.size == listings.size) arrayListOf()
                                            else ArrayList(listings.map { it.id })
                                    },
                                )
                            }
                            items(listings, key = { "listing-${it.id}" }) { listing ->
                                ContactLinkedListingCard(
                                    listing = listing,
                                    selected = listing.id in selectedListingIds,
                                    selectionMode = selectionMode,
                                    targets = shareTargets,
                                    onToggle = {
                                        selectedListingIds = ArrayList(
                                            if (listing.id in selectedListingIds) selectedListingIds.filterNot { it == listing.id }
                                            else selectedListingIds + listing.id,
                                        )
                                    },
                                    onOpenLink = { link ->
                                        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link))) }
                                            .onFailure { Toast.makeText(context, "امکان مشاهده فایل نیست", Toast.LENGTH_SHORT).show() }
                                    },
                                    onShare = { target -> viewModel.shareRelatedProperties(listingItems(listOf(listing)), target.key) },
                                    onCopy = { viewModel.shareRelatedProperties(listingItems(listOf(listing)), "copy") },
                                    canShare = detail.canEdit,
                                    isSubmitting = state.isSubmitting,
                                )
                            }
                        }

                        if(properties.isEmpty() && listings.isEmpty() && !canManage) item {
                            Text("فایل مرتبطی ثبت نشده است.", modifier = Modifier.padding(AppSpacing.screenHorizontal), color = DfThemeColors.textSecondary())
                        }
                        if(properties.isEmpty() && listings.isEmpty() && canManage) item {
                            ContactDetailEmptyActionCard(title = "فایل مرتبطی ثبت نشده", subtitle = "فایل مناسب را برای مخاطب ارسال کنید", cta = "ارسال فایل", onClick = { viewModel.toggleSendFilingSheet(true) }, icon = DfIcons.Share2)
                        }
                        }
                        if(section == "history") {
                            item(key = "contact-activity-history") {
                                ContactActivityTimeline(
                                    activities = detail.activities,
                                    modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                                    onAddActivity = { viewModel.openActivitySheet() },
                                )
                            }
                            val documents = detail.documents
                            if (documents.isNotEmpty()) {
                                item(key = "contact-history-documents") { ContactDetailSectionHeader("مدارک", documents.size) }
                                items(documents, key = { "document-${it.id}" }) { doc ->
                                    ContactDocumentCard(
                                        document = doc,
                                        onOpen = { url ->
                                            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                                                .onFailure { Toast.makeText(context, "امکان باز کردن مدرک نیست", Toast.LENGTH_SHORT).show() }
                                        },
                                        onDelete = { viewModel.deleteDocument(doc.id) },
                                    )
                                }
                            }
                        }
                    }
                    if (selectionMode) {
                        LinkedListingSelectionBar(
                            count = selectedItems.size,
                            targets = shareTargets,
                            onClear = { clearSelection() },
                            onShare = { target -> viewModel.shareRelatedProperties(selectedItems, target.key) },
                            onCopy = { viewModel.shareRelatedProperties(selectedItems, "copy") },
                            onChooseChannel = { portfolioShareItems = selectedItems },
                            isSubmitting = state.isSubmitting,
                        )
                    }
                    }
                }
            }
        }
    }

    if (state.showNoteDialog) {
        DfModalBottomSheet(onDismissRequest = { viewModel.toggleNoteDialog(false) }) {
            ContactNoteSheet(
                note = state.noteText,
                isSubmitting = state.isSubmitting,
                onNoteChange = viewModel::onNoteChange,
                onSubmit = viewModel::submitNote,
                onDismiss = { viewModel.toggleNoteDialog(false) },
            )
        }
    }

    if (state.showReminderDialog) {
        DfModalBottomSheet(onDismissRequest = { viewModel.toggleReminderDialog(false) }) {
            ContactReminderSheet(
                title = state.reminderTitle,
                note = state.reminderNote,
                dueMillis = state.reminderDueMillis,
                recurrence = state.reminderRecurrence,
                isSubmitting = state.isSubmitting,
                sheetTitle = if (state.editingReminderId == null) "یادآور جدید" else "ویرایش یادآور",
                primaryText = if (state.editingReminderId == null) "ثبت یادآور" else "ذخیره تغییرات",
                onDelete = state.editingReminderId?.let { reminderId ->
                    { viewModel.deleteReminder(reminderId) }
                },
                onTitleChange = viewModel::onReminderTitleChange,
                onNoteChange = viewModel::onReminderNoteChange,
                onDueChange = viewModel::onReminderDueChange,
                onRecurrenceChange = viewModel::onReminderRecurrenceChange,
                onDismiss = { viewModel.toggleReminderDialog(false) },
                onSubmit = viewModel::submitReminder,
            )
        }
    }

    if (showDeviceTransfer && contact != null) {
        ir.divarfiling.mobile.feature.crm.devicecontacts.SingleDeviceContactSheet(
            crmId = contact.id, onDismiss = { showDeviceTransfer = false },
        )
    }

    if (state.showEditSheet) {
        DfModalBottomSheet(
            onDismissRequest = { viewModel.requestDismissEdit() },
            dismissOnScrimOrSwipe = false,
        ) {
            ContactEditSheet(
                name = state.editName,
                phone = state.editPhone,
                phoneAlt = state.editPhoneAlt,
                email = state.editEmail,
                job = state.editJob,
                gender = state.editGender,
                companyName = state.editCompanyName,
                nationalId = state.editNationalId,
                leaseDeadline = state.editLeaseDeadline,
                source = state.editSource,
                status = state.editStatus,
                customerType = state.editCustomerType,
                priority = state.editPriority,
                tags = state.editTags,
                matchingTolerancePercent = state.editMatchingTolerance,
                money = state.editMoney,
                prefs = state.editPrefs,
                builder = state.editBuilder,
                notes = state.editNotes,
                activeChannels = state.editActiveChannels,
                socialLinks = state.editSocialLinks,
                catalogNeighborhoods = state.editDatasetNeighborhoods,
                catalogStreets = state.editDatasetStreets,
                isSubmitting = state.isSubmitting,
                saveError = state.error,
                statusEditable = state.data?.contact?.isArchived != true,
                onNameChange = viewModel::onEditNameChange,
                onPhoneChange = viewModel::onEditPhoneChange,
                onPhoneAltChange = viewModel::onEditPhoneAltChange,
                onEmailChange = viewModel::onEditEmailChange,
                onJobChange = viewModel::onEditJobChange,
                onGenderChange = viewModel::onEditGenderChange,
                onCompanyNameChange = viewModel::onEditCompanyNameChange,
                onNationalIdChange = viewModel::onEditNationalIdChange,
                onLeaseDeadlineChange = viewModel::onEditLeaseDeadlineChange,
                onSourceChange = viewModel::onEditSourceChange,
                onStatusChange = viewModel::onEditStatusChange,
                onCustomerTypeChange = viewModel::onEditCustomerTypeChange,
                onPriorityChange = viewModel::onEditPriorityChange,
                onTagsChange = viewModel::onEditTagsChange,
                onMatchingToleranceChange = viewModel::onEditMatchingToleranceChange,
                onBudgetMinChange = viewModel::onEditBudgetMinChange,
                onBudgetMaxChange = viewModel::onEditBudgetMaxChange,
                onDepositMinChange = viewModel::onEditDepositMinChange,
                onDepositMaxChange = viewModel::onEditDepositMaxChange,
                onRentMinChange = viewModel::onEditRentMinChange,
                onRentMaxChange = viewModel::onEditRentMaxChange,
                onPropertyTypeChange = viewModel::onEditPropertyTypeChange,
                onPropertyTypesChange = viewModel::onEditPropertyTypesChange,
                onRoomsChange = viewModel::onEditRoomsChange,
                onRoomsMinChange = viewModel::onEditRoomsMinChange,
                onRoomsMaxChange = viewModel::onEditRoomsMaxChange,
                onMinAreaChange = viewModel::onEditMinAreaChange,
                onMaxAreaChange = viewModel::onEditMaxAreaChange,
                onAreasChange = viewModel::onEditAreasChange,
                onStreetsChange = viewModel::onEditStreetsChange,
                onCityChange = viewModel::onEditCityChange,
                onDistrictChange = viewModel::onEditDistrictChange,
                onYearMinChange = viewModel::onEditYearMinChange,
                onYearMaxChange = viewModel::onEditYearMaxChange,
                onFloorMinChange = viewModel::onEditFloorMinChange,
                onFloorMaxChange = viewModel::onEditFloorMaxChange,
                onWantParkingChange = viewModel::onEditWantParkingChange,
                onWantStorageChange = viewModel::onEditWantStorageChange,
                onWantElevatorChange = viewModel::onEditWantElevatorChange,
                onBuilderBuyBudgetMinChange = viewModel::onEditBuilderBuyBudgetMinChange,
                onBuilderBuyBudgetMaxChange = viewModel::onEditBuilderBuyBudgetMaxChange,
                onBuilderBuyMinAreaChange = viewModel::onEditBuilderBuyMinAreaChange,
                onBuilderBuyMaxAreaChange = viewModel::onEditBuilderBuyMaxAreaChange,
                onBuilderBuyAreasChange = viewModel::onEditBuilderBuyAreasChange,
                onBuilderBuyTypesChange = viewModel::onEditBuilderBuyTypesChange,
                onToggleChannel = viewModel::onEditToggleChannel,
                onSocialLinkChange = viewModel::onEditSocialLinkChange,
                onNotesChange = viewModel::onEditNotesChange,
                onSave = {
                    haptics.confirm()
                    viewModel.saveEdit()
                },
                onDismiss = { viewModel.requestDismissEdit() },
            )
        }
    }

    if (state.showDiscardEditDialog) {
        DfConfirmBottomSheet(
            title = "تغییرات ذخیره نشده",
            message = "ویرایش مخاطب ذخیره نشده است. از تغییرات صرف‌نظر می‌کنید؟",
            confirmText = "صرف‌نظر",
            cancelText = "ادامه ویرایش",
            destructive = true,
            sectionLabel = "CRM",
            onConfirm = viewModel::confirmDiscardEdit,
            onDismiss = viewModel::cancelDiscardEdit,
        )
    }

    if (state.showActivitySheet) {
        DfModalBottomSheet(onDismissRequest = { viewModel.toggleActivitySheet(false) }) {
            ActivityLogSheet(
                activityType = state.selectedActivityType,
                content = state.activityContent,
                selectedStatus = state.selectedActivityStatus,
                isSubmitting = state.isSubmitting,
                onTypeChange = viewModel::onActivityTypeChange,
                onContentChange = viewModel::onActivityContentChange,
                onStatusChange = viewModel::onActivityStatusChange,
                onSubmit = {
                    viewModel.logActivity(
                        state.selectedActivityType,
                        state.activityContent,
                        state.selectedActivityType,
                    )
                },
                onDismiss = { viewModel.toggleActivitySheet(false) },
            )
        }
    }

    var filingAiBusy by remember { mutableStateOf(false) }
    var filingAiError by remember { mutableStateOf<String?>(null) }
    if (state.showSendFilingSheet) {
        SendFilingSheet(
            step = state.filingPickerStep,
            datasets = state.filingDatasets,
            listings = state.filingListings,
            selectedDatasetId = state.selectedDatasetId,
            selectedListingToken = state.selectedListingToken,
            datasetQuery = state.filingDatasetQuery,
            listingQuery = state.filingListingQuery,
            note = state.sendListingNote,
            isLoading = state.isFilingLoading,
            isSubmitting = state.isSubmitting,
            templates = state.messageTemplates,
            templatesLoading = state.templatesLoading,
            showTemplatePicker = state.showTemplatePicker,
            onDatasetQueryChange = viewModel::onFilingDatasetQueryChange,
            onListingQueryChange = viewModel::onFilingListingQueryChange,
            onNoteChange = viewModel::onSendListingNoteChange,
            onToggleTemplatePicker = viewModel::toggleTemplatePicker,
            onApplyTemplate = viewModel::applyMessageTemplate,
            aiLoading = filingAiBusy,
            aiError = filingAiError,
            onGenerateAi = {
                val original = state.sendListingNote
                val listing = state.filingListings.firstOrNull { it.token == state.selectedListingToken }
                if (!filingAiBusy && listing != null) {
                    filingAiBusy = true
                    filingAiError = null
                    val contextText = listOfNotNull(
                        listing.title?.takeIf { it.isNotBlank() },
                        original.takeIf { it.isNotBlank() }
                    ).joinToString("\n")
                    viewModel.rewritePortfolioMessage(contextText) { generated, error ->
                        filingAiBusy = false
                        if (generated != null && state.sendListingNote == original) {
                            viewModel.onSendListingNoteChange(generated)
                        } else filingAiError = error ?: "متن تغییر کرده است؛ دوباره تلاش کنید."
                    }
                }
            },
            onDismiss = { viewModel.toggleSendFilingSheet(false) },
            onDatasetSelected = viewModel::selectFilingDataset,
            onBackToDatasets = viewModel::backToFilingDatasets,
            onListingSelect = viewModel::selectFilingListing,
            onSend = viewModel::sendSelectedListingFromFiling,
        )
    }

    if (state.showTeamAssignSheet) {
        DfModalBottomSheet(onDismissRequest = viewModel::dismissTeamAssign) {
            ContactTeamAssignSheet(
                mode = state.teamAssignMode,
                members = state.teamMembers,
                selectedMemberId = state.selectedTeamMemberId,
                transferNote = state.teamTransferNote,
                membersLoading = state.teamMembersLoading,
                isSubmitting = state.isSubmitting,
                onMemberSelect = viewModel::onTeamMemberSelect,
                onTransferNoteChange = viewModel::onTeamTransferNoteChange,
                onSubmit = viewModel::submitTeamAssign,
                onDismiss = viewModel::dismissTeamAssign,
            )
        }
    }

    val agencyCtx = state.data?.agencySpace
    if (state.showAgencySpaceSheet && agencyCtx != null) {
        DfModalBottomSheet(onDismissRequest = { viewModel.toggleAgencySpaceSheet(false) }) {
            AgencySpacePublishSheet(
                context = agencyCtx,
                isSubmitting = state.agencySpaceSubmitting,
                onDismiss = { viewModel.toggleAgencySpaceSheet(false) },
                onPublish = viewModel::publishAgencySpace,
                onManageExisting = { id ->
                    viewModel.toggleAgencySpaceSheet(false)
                    onOpenAgencySpaceItem(id)
                },
                onUnpublish = viewModel::unpublishAgencySpace,
            )
        }
    }

    ContactMatchesSheet(
        visible = state.showMatchesSheet,
        matches = state.matchesData,
        isLoading = state.matchesLoading,
        isLoadingMoreCrm = state.matchesLoadingMoreCrm,
        isLoadingMoreDivar = state.matchesLoadingMoreDivar,
        paginationError = state.matchesPaginationError,
        selectionSessionId = state.matchesSelectionSession,
        isSubmitting = state.isSubmitting,
        contactPhone = contact?.phone,
        activeChannels = contact?.activeChannels.orEmpty(),
        socialLinks = contact?.socialLinks.orEmpty(),
        note = state.matchSuggestNote,
        templates = state.messageTemplates,
        templatesLoading = state.templatesLoading,
        showTemplatePicker = state.showMatchTemplatePicker,
        onNoteChange = viewModel::onMatchSuggestNoteChange,
        onToggleTemplatePicker = viewModel::toggleMatchTemplatePicker,
        onApplyTemplate = viewModel::applyMatchMessageTemplate,
        onDismiss = { viewModel.toggleMatchesSheet(false) },
        onLoadMoreCrm = viewModel::loadMoreContactMatchesCrm,
        onLoadMoreDivar = viewModel::loadMoreContactMatchesDivar,
        onRetryPagination = viewModel::retryContactMatchesPagination,
        onDismissMatch = viewModel::dismissMatch,
        onOpenMatch = { match ->
            if (match.source == "crm" && match.propertyId != null && !match.internalUrl.isNullOrBlank()) {
                onPropertyClick(match.propertyId)
            } else {
                val url = match.publicShareUrl?.takeIf { it.isNotBlank() } ?: match.internalUrl
                if (!url.isNullOrBlank()) {
                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                        .onFailure { Toast.makeText(context, "امکان مشاهده فایل نیست", Toast.LENGTH_SHORT).show() }
                }
            }
        },
        onSuggest = { selected, shareChannel ->
            viewModel.suggestMatches(selected, shareChannel = shareChannel)
        },
        onExportAll = { viewModel.exportMatches(context) },
        isExporting = state.isExportingMatches,
    )

    ir.divarfiling.mobile.feature.export.ExportSecurityGate(
        visible = state.showMatchExportSecurity,
        exportLabel = "تمام پیشنهادهای مخاطب",
        onVerified = { viewModel.onMatchExportVerified(context) },
        onDismiss = viewModel::dismissMatchExportSecurity,
    )

    ContactSmartMessageSheet(
        contactId = contact?.id ?: 0L,
        contactName = contact?.fullName.orEmpty(),
        visible = showSmartMessage,
        onDismiss = { showSmartMessage = false },
    )

    if (state.showArchiveSheet) {
        DfModalBottomSheet(onDismissRequest = { if (!state.isSubmitting) viewModel.toggleArchiveSheet(false) }) {
            ContactArchiveSheet(
                archiveReason = state.archiveReason,
                archiveNote = state.archiveNote,
                reactivationDueJalali = state.reactivationDueJalali,
                isSubmitting = state.isSubmitting,
                onReasonChange = viewModel::onArchiveReasonChange,
                onNoteChange = viewModel::onArchiveNoteChange,
                onReactivationDueChange = viewModel::onReactivationDueChange,
                onSubmit = viewModel::archiveContact,
                onDismiss = { viewModel.toggleArchiveSheet(false) },
            )
        }
    }

    if (state.showArchiveDueEditSheet && contact != null) {
        DfModalBottomSheet(onDismissRequest = { if (!state.isSubmitting) viewModel.toggleArchiveDueEditSheet(false) }) {
            ArchiveReactivationDueSheet(
                title = "سررسید بازبینی",
                subtitle = contact.fullName,
                reactivationDueJalali = state.archiveDueEditJalali,
                isSubmitting = state.isSubmitting,
                onDueChange = viewModel::onArchiveDueEditJalaliChange,
                onSave = viewModel::saveArchiveDueEdit,
                onClear = viewModel::clearArchiveDueEdit,
                onDismiss = { if (!state.isSubmitting) viewModel.toggleArchiveDueEditSheet(false) },
            )
        }
    }

    if (state.showRestoreSheet && contact != null) {
        DfModalBottomSheet(onDismissRequest = { if (!state.isSubmitting) viewModel.toggleRestoreSheet(false) }) {
            ContactRestoreSheet(
                needsLegacyStatus = CrmConstants.needsLegacyRestoreStatus(contact),
                restoreStatus = state.restoreStatus,
                isSubmitting = state.isSubmitting,
                onStatusChange = viewModel::onRestoreStatusChange,
                onSubmit = viewModel::restoreContact,
                onDismiss = { viewModel.toggleRestoreSheet(false) },
            )
        }
    }
}

private fun contactCommunicationStatus(contact: ir.divarfiling.mobile.core.network.ContactDto): String? {
    if (contact.isArchived) {
        return contact.lastCommunicationStatus?.takeIf { it.isNotBlank() }
            ?: contact.status?.takeUnless { it == CrmConstants.LEGACY_ARCHIVE_STATUS }
    }
    return contact.status
}

@Composable
private fun ContactArchivedSummary(
    contact: ir.divarfiling.mobile.core.network.ContactDto,
    canEdit: Boolean,
    onEditDue: () -> Unit,
) {
    val archivedLabel = DateUtils.formatJalaliDateTime(contact.archivedAt)
        ?: DateUtils.formatJalaliDate(contact.archivedAt)
    val reason = contact.archiveReason?.trim().orEmpty()
    val dueTint = archiveDueColorFromStatus(contact.archiveDueStatus)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = AppSpacing.screenHorizontal),
        shape = ir.divarfiling.mobile.feature.filing.components.FilingChrome.shape,
        color = ir.divarfiling.mobile.feature.filing.components.FilingChrome.surface(),
        border = ir.divarfiling.mobile.feature.filing.components.FilingChrome.border(),
        shadowElevation = ir.divarfiling.mobile.feature.filing.components.FilingChrome.elevationRaised,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(DfThemeColors.warning().copy(alpha = 0.55f)),
            )
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    contact.displayStatus ?: "بایگانی‌شده",
                    style = AppTypography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = DfThemeColors.textPrimary(),
                )
                if (reason.isNotBlank()) {
                    Text(
                        "دلیل: $reason",
                        style = AppTypography.labelSmall,
                        color = DfThemeColors.textSecondary(),
                    )
                }
                if (!archivedLabel.isNullOrBlank()) {
                    Text(
                        "تاریخ بایگانی: $archivedLabel",
                        style = AppTypography.labelSmall,
                        color = DfThemeColors.textMuted(),
                    )
                }
                val dueLabel = contact.archiveDueStatus?.label?.takeIf { it.isNotBlank() } ?: "بدون سررسید"
                val dueJalali = contact.archiveDueStatus?.jalali?.takeIf { it.isNotBlank() }
                Surface(
                    onClick = onEditDue,
                    enabled = canEdit,
                    shape = ir.divarfiling.mobile.feature.filing.components.FilingChrome.shapeSmall,
                    color = dueTint.copy(alpha = 0.10f),
                ) {
                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                        Text(
                            text = dueLabel,
                            style = AppTypography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = dueTint,
                        )
                        if (!dueJalali.isNullOrBlank()) {
                            Text(
                                text = dueJalali,
                                style = AppTypography.labelSmall,
                                color = DfThemeColors.textSecondary(),
                            )
                        }
                        if (canEdit) {
                            Text(
                                text = "تغییر سررسید",
                                style = AppTypography.labelSmall,
                                color = DfThemeColors.primary(),
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun performContactNba(
    nba: ContactNba,
    contact: ir.divarfiling.mobile.core.network.ContactDto,
    context: android.content.Context,
    viewModel: ContactDetailViewModel,
    onDealClick: (Long) -> Unit,
) {
    when (nba.kind) {
        ContactNbaKind.Call -> contact.phone?.let { phone ->
            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone")))
            viewModel.logActivity("تماس", "تماس تلفنی")
        }
        ContactNbaKind.RegisterNeed -> viewModel.toggleEditSheet(true)
        ContactNbaKind.ContinueDeal -> nba.dealId?.let(onDealClick)
        ContactNbaKind.ViewSuggestions -> viewModel.toggleMatchesSheet(true)
        ContactNbaKind.SendFile -> viewModel.toggleSendFilingSheet(true)
        ContactNbaKind.AddFollowUp -> viewModel.toggleReminderDialog(true)
    }
}

@Composable
private fun buildVisibleContactActions(
    contact: ir.divarfiling.mobile.core.network.ContactDto,
    context: android.content.Context,
    viewModel: ContactDetailViewModel,
    haptics: DfHapticPerformer,
    onOpenSmartMessage: () -> Unit,
): List<ContactQuickActionItem> {
    val info = DfThemeColors.info()
    val success = DfThemeColors.success()
    val primary = DfThemeColors.primary()
    val error = DfThemeColors.error()
    return buildList {
    add(
        ContactQuickActionItem("تماس", info, icon = DfIcons.Phone) {
            contact.phone?.let { phone ->
                haptics.tick()
                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone")))
                viewModel.logActivity("تماس", "تماس تلفنی")
            }
        },
    )
    add(
        ContactQuickActionItem("واتساپ", success, iconRes = R.drawable.ic_whatsapp) {
            contact.phone?.let { phone ->
                haptics.tick()
                DossierShareActions.openWhatsApp(
                    context,
                    DossierShareActions.greetingForContact(contact.fullName),
                    phone,
                )
                viewModel.logActivity("واتساپ", "پیام واتساپ")
            }
        },
    )
    add(
        ContactQuickActionItem("پیام هوشمند", primary, icon = DfIcons.MessageSquare) {
            haptics.tick()
            onOpenSmartMessage()
        },
    )
    if (CrmConstants.isMatchEligible(contact.customerType) && !contact.isArchived) {
        add(
            ContactQuickActionItem("پیشنهادها", primary, icon = DfIcons.Sparkles) {
                haptics.tick()
                viewModel.toggleMatchesSheet(true)
            },
        )
    } else {
        add(
            ContactQuickActionItem("یادآور", error, icon = DfIcons.Bell) {
                haptics.tick()
                viewModel.toggleReminderDialog(true)
            },
        )
    }
    }
}

@Composable
private fun buildMoreContactActions(
    contact: ir.divarfiling.mobile.core.network.ContactDto,
    canEdit: Boolean,
    agencySpace: ir.divarfiling.mobile.core.network.AgencySpaceSourceContextDto?,
    context: android.content.Context,
    viewModel: ContactDetailViewModel,
    pickDocument: (String) -> Unit,
    onCreateDeal: () -> Unit,
    onDeviceTransfer: () -> Unit,
): List<ContactQuickActionItem> {
    val info = DfThemeColors.info()
    val success = DfThemeColors.success()
    val primary = DfThemeColors.primary()
    val error = DfThemeColors.error()
    val warning = DfThemeColors.warning()
    val muted = DfThemeColors.textSecondary()
    return buildList {
    agencySpace?.takeIf { it.agencySpaceEnabled && (it.canPublish || it.activeItemId != null) }?.let {
        add(ContactQuickActionItem("فضای آژانس", primary, icon = DfIcons.Layers) {
            viewModel.toggleAgencySpaceSheet(true)
        })
    }
    if (!contact.phone.isNullOrBlank() || !contact.phoneAlt.isNullOrBlank()) {
        add(ContactQuickActionItem("ذخیره در مخاطبین گوشی", primary, icon = DfIcons.UserPlus) { onDeviceTransfer() })
    }
    add(ContactQuickActionItem("معامله جدید", primary, icon = DfIcons.Handshake) {
        onCreateDeal()
    })
    add(ContactQuickActionItem("ارسال فایل", info, icon = DfIcons.Share2) {
        viewModel.toggleSendFilingSheet(true)
    })
    if (CrmConstants.isMatchEligible(contact.customerType) && !contact.isArchived) {
        add(ContactQuickActionItem("یادآور", error, icon = DfIcons.Bell) {
            viewModel.toggleReminderDialog(true)
        })
    }
    add(ContactQuickActionItem("بله", info, icon = DfIcons.Share2) {
        contact.phone?.let {
            DossierShareActions.openBale(context, "سلام")
            viewModel.logActivity("بله", "پیام بله")
        }
    })
    add(ContactQuickActionItem("پیامک", warning, icon = DfIcons.MessageCircle) {
        contact.phone?.let { phone ->
            DossierShareActions.openSms(
                context,
                DossierShareActions.greetingForContact(contact.fullName),
                phone,
            )
            viewModel.logActivity("پیامک", "ارسال پیامک")
        }
    })
    add(ContactQuickActionItem("یادداشت", primary, icon = DfIcons.StickyNote) {
        viewModel.toggleNoteDialog(true)
    })
    add(ContactQuickActionItem("تخصیص", info, icon = DfIcons.UserPlus) {
        viewModel.openTeamAssign("assign")
    })
    add(ContactQuickActionItem("انتقال", warning, icon = DfIcons.ArrowRight) {
        viewModel.openTeamAssign("transfer")
    })
    add(ContactQuickActionItem("مدرک", muted, icon = DfIcons.Paperclip) {
        pickDocument("*/*")
    })
    add(ContactQuickActionItem("بازدید", success, icon = DfIcons.MapPin) {
        viewModel.openActivitySheet(type = "بازدید")
    })
    add(ContactQuickActionItem("فعالیت", info, icon = DfIcons.ClipboardList) {
        viewModel.openActivitySheet()
    })
    if (canEdit) {
        if (contact.isArchived) {
            add(ContactQuickActionItem("بازیابی مخاطب", success, icon = DfIcons.RotateCcw) {
                viewModel.toggleRestoreSheet(true)
            })
        } else {
            add(ContactQuickActionItem("بایگانی مخاطب", muted, icon = DfIcons.Folder) {
                viewModel.toggleArchiveSheet(true)
            })
        }
    }
    }
}
