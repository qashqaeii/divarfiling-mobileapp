package ir.divarfiling.mobile.feature.marketplace

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import ir.divarfiling.mobile.core.design.components.DfSnackbarHost as SnackbarHost
import ir.divarfiling.mobile.core.design.components.DfMaterialTextButton as TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.divarfiling.mobile.core.design.*
import ir.divarfiling.mobile.core.design.components.*
import ir.divarfiling.mobile.core.network.StorefrontProfile
import ir.divarfiling.mobile.core.network.StorefrontLead

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StorefrontScreen(
    onBack: () -> Unit,
    onProperty: (Long) -> Unit,
    onContact: (Long) -> Unit,
    viewModel: StorefrontViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val profile = state.profile
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var inbox by rememberSaveable { mutableStateOf(false) }
    var editing by rememberSaveable(state.kind) { mutableStateOf(false) }
    var preview by rememberSaveable(state.kind) { mutableStateOf(false) }
    var mediaMenu by remember(state.kind) { mutableStateOf(false) }
    var removeCover by rememberSaveable(state.kind) { mutableStateOf(false) }
    var removeIdentity by rememberSaveable(state.kind) { mutableStateOf(false) }
    val identityPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri -> uri?.let(viewModel::uploadIdentity) }
    var search by rememberSaveable(state.kind) { mutableStateOf("") }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let(viewModel::upload)
    }
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(state.message) {
        state.message?.let {
            if (it == "تنظیمات ویترین ذخیره شد") editing = false
            snackbar.showSnackbar(it)
            viewModel.clearMessage()
        }
    }
    Scaffold(
        containerColor = DfScreenContainerColor,
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            DfFeatureHeader("ویترین اختصاصی", "پروفایل عمومی و ارتباط با مشتریان", onBack,
                onRefresh = { viewModel.refreshProfile(); viewModel.loadInbox() }, refreshing = state.loading || state.busy)
        },
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(horizontal = AppSpacing.screenHorizontal, vertical = AppSpacing.md),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            item(key = "scope") {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                    listOf("consultant" to "ویترین مشاور", "agency" to "ویترین آژانس").forEach { (kind, title) ->
                        DfFeatureFilter(selected = state.kind == kind, onClick = { if (state.kind != kind) { inbox = false; viewModel.selectKind(kind) } },
                            enabled = !state.busy && state.leadBusy == null, modifier = Modifier.weight(1f), label = title)
                    }
                }
            }
            if (state.loading || state.busy) item(key = "progress") { LinearProgressIndicator(Modifier.fillMaxWidth()) }
            state.error?.let { message ->
                item(key = "error") { DfStatusBanner(message = message, actionLabel = "تلاش مجدد", onAction = viewModel::refreshProfile) }
            }
            if (profile != null) {
                item(key = "tabs") {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DfFeatureFilter(selected = !inbox, onClick = { inbox = false }, modifier = Modifier.weight(1f), label = "ویترین و عملکرد")
                        DfFeatureFilter(selected = inbox, onClick = { inbox = true }, modifier = Modifier.weight(1f), label = "درخواست‌ها · " + DateUtils.toPersianDigits(profile.newLeads.toString()))
                    }
                }
                if (!inbox) item(key = "hero") {
                    DfFeatureCard {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(Modifier.fillMaxWidth()) {
                                DfListingImage(thumbnailUrl = profile.coverUrl, modifier = Modifier.fillMaxWidth().height(132.dp), shape = AppShapes.CardSmall, contentDescription = "کاور ویترین")
                                Surface(modifier = Modifier.align(Alignment.TopEnd).padding(8.dp), shape = AppShapes.CardSmall, color = DfThemeColors.surface()) {
                                    IconButton(onClick = { mediaMenu = true }, enabled = !state.busy) { Icon(DfIcons.MoreVertical, "مدیریت تصاویر", tint = DfThemeColors.textPrimary()) }
                                    DropdownMenu(expanded = mediaMenu, onDismissRequest = { mediaMenu = false }) {
                                        DropdownMenuItem(text = { Text("تغییر کاور") }, leadingIcon = { Icon(DfIcons.Upload, null) }, onClick = { mediaMenu = false; picker.launch("image/*") })
                                        DropdownMenuItem(text = { Text(if (state.kind == "agency") "تغییر لوگو" else "تغییر عکس مشاور") }, leadingIcon = { Icon(DfIcons.User, null) }, onClick = { mediaMenu = false; identityPicker.launch("image/*") })
                                        if (profile.coverUrl.isNotBlank()) DropdownMenuItem(text = { Text("حذف کاور", color = DfThemeColors.error()) }, onClick = { mediaMenu = false; removeCover = true })
                                        if (profile.hasCustomIdentity) DropdownMenuItem(text = { Text("حذف تصویر اختصاصی", color = DfThemeColors.error()) }, onClick = { mediaMenu = false; removeIdentity = true })
                                    }
                                }
                            }
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                DfListingImage(thumbnailUrl = profile.identityUrl, modifier = Modifier.size(56.dp), shape = AppShapes.CardSmall, contentDescription = "تصویر هویت ویترین")
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(profile.displayName, style = AppTypography.cardTitle, fontWeight = FontWeight.Bold, maxLines = 2)
                                    DfFeatureStatus(if (profile.isPublic) "عمومی و فعال" else "خصوصی", positive = profile.isPublic)
                                }
                            }
                            Text(profile.headline.ifBlank { "عنوان ویترین را تکمیل کنید" }, style = AppTypography.body, fontWeight = FontWeight.Medium)
                            if (profile.bio.isNotBlank()) Text(profile.bio, style = AppTypography.bodyDescription, maxLines = 2,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, color = DfThemeColors.textSecondary())
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Text("تکمیل پروفایل", Modifier.weight(1f), style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                                Text(DateUtils.toPersianDigits(profile.completion.toString()) + "٪", style = AppTypography.labelLarge, color = DfThemeColors.primary())
                            }
                            LinearProgressIndicator(progress = { profile.completion.coerceIn(0, 100) / 100f }, modifier = Modifier.fillMaxWidth().height(5.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                DfFeatureAction("ویرایش", { editing = true }, Modifier.weight(1f), enabled = !state.busy, icon = DfIcons.Pencil)
                                DfFeatureAction("پیش‌نمایش", { preview = true }, Modifier.weight(1f), enabled = !state.busy, secondary = true, icon = DfIcons.ExternalLink)
                            }
                            if (profile.isPublic && profile.publicUrl.startsWith("https://")) {
                                HorizontalDivider(color = DfThemeColors.outlineSubtle())
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    StorefrontLinkAction("کپی لینک", DfIcons.Copy, Modifier.weight(1f)) {
                                        clipboard.setText(AnnotatedString(profile.publicUrl))
                                        viewModel.showCopied()
                                    }
                                    StorefrontLinkAction("اشتراک", DfIcons.Share2, Modifier.weight(1f)) {
                                        context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, profile.publicUrl) }, "اشتراک ویترین"))
                                    }
                                    StorefrontLinkAction("مشاهده", DfIcons.ExternalLink, Modifier.weight(1f)) {
                                        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(profile.publicUrl))) }
                                    }
                                }
                            } else Text("برای اشتراک لینک، ویترین را عمومی کنید.", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                        }
                    }
                }
                if (!inbox) {
                    item(key = "metrics") {
                        DfFeatureCard(modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(AppSpacing.md), verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                                DfFeatureSection("عملکرد ویترین", icon = DfIcons.BarChart)
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                                    MarketplaceMetric("بازدید کل", profile.views, Modifier.weight(1f))
                                    MarketplaceMetric("آگهی فعال", profile.activeListings, Modifier.weight(1f))
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                                    MarketplaceMetric("درخواست کل", profile.leads, Modifier.weight(1f))
                                    MarketplaceMetric("درخواست جدید", profile.newLeads, Modifier.weight(1f))
                                }
                                MarketplaceMetric("درخواست ۷ روز اخیر", profile.recentLeads, Modifier.fillMaxWidth())
                                
                                DfFeatureAction(secondary = true, text = "مدیریت درخواست‌ها", onClick = { inbox = true }, modifier = Modifier.fillMaxWidth())
                            }
                        }
                    }
                } else {
                    item(key = "search") {
                        DfFeatureSearch(search, { search = it }, "نام، شماره یا پیام", viewModel::search)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                            listOf("" to "همه", "جدید" to "جدید", "پیگیری‌شده" to "پیگیری‌شده").forEach { (key, title) ->
                                DfFeatureFilter(selected = state.filter == key, onClick = { viewModel.filter(key) }, modifier = Modifier.weight(1f), label = title)
                            }
                        }
                    }
                    if (state.inboxLoading) item(key = "inbox_loading") { LinearProgressIndicator(Modifier.fillMaxWidth()) }
                    state.inboxError?.let { message -> item(key = "inbox_error") { DfStatusBanner(message = message, actionLabel = "تلاش مجدد", onAction = { viewModel.loadInbox() }) } }
                    if (!state.inboxLoading && state.inboxError == null && state.rows.isEmpty()) item(key = "inbox_empty") {
                        DfFeatureCard(modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(AppSpacing.lg), verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                                Text("درخواستی پیدا نشد", style = AppTypography.cardTitle, fontWeight = FontWeight.Bold)
                                Text("درخواست‌های ثبت‌شده از این ویترین در همین بخش قرار می‌گیرند.", style = AppTypography.bodyDescription)
                            }
                        }
                    }
                    items(state.rows, key = { it.id }) { lead ->
                        StorefrontLeadCard(lead, state.leadBusy != null, onChange = { viewModel.changeLead(lead) }, onProperty = onProperty, onContact = onContact)
                    }
                    if (state.hasMore) item(key = "more") {
                        DfFeatureAction(secondary = true, text = "نمایش بیشتر", onClick = { viewModel.loadInbox(true) }, enabled = !state.inboxLoading, modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        }
    }
    if (preview && profile != null) StorefrontPreviewSheet(profile, onDismiss = { preview = false })
    if (editing && profile != null) StorefrontEditorSheet(profile, state.busy, state.error, onSave = viewModel::save, onDismiss = { if (!state.busy) editing = false })
    if (removeIdentity) DfConfirmBottomSheet(title = "حذف تصویر اختصاصی", message = "تصویر اختصاصی از تنظیمات عمومی حذف می‌شود و در صورت وجود، تصویر پیش‌فرض نمایش داده می‌شود.", confirmText = "حذف", destructive = true, isSubmitting = state.busy,
        onConfirm = { removeIdentity = false; viewModel.deleteIdentity() }, onDismiss = { removeIdentity = false })
    if (removeCover) DfConfirmBottomSheet(title = "حذف کاور ویترین", message = "تصویر کاور از ویترین حذف می‌شود.", confirmText = "حذف", destructive = true, isSubmitting = state.busy,
        onConfirm = { removeCover = false; viewModel.deleteCover() }, onDismiss = { removeCover = false })
}

@Composable
private fun StorefrontLeadCard(lead: StorefrontLead, busy: Boolean, onChange: () -> Unit, onProperty: (Long) -> Unit, onContact: (Long) -> Unit) {
    val context = LocalContext.current
    DfFeatureCard(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(shape = AppShapes.CardSmall, color = DfThemeColors.primaryContainer()) {
                    Icon(DfIcons.User, null, Modifier.padding(8.dp).size(20.dp), tint = DfThemeColors.onPrimaryContainer())
                }
                Column(Modifier.weight(1f)) {
                    Text(lead.name, style = AppTypography.cardTitle, fontWeight = FontWeight.Bold)
                    Text(listOf(lead.type.replace('_', ' '), lead.date).filter { it.isNotBlank() }.joinToString(" · "), style = AppTypography.labelSmall, color = DfThemeColors.textMuted())
                }
                DfFeatureStatus(lead.status, positive = lead.status != "جدید", warning = lead.status == "جدید")
            }
            if (lead.message.isNotBlank()) Text(lead.message, style = AppTypography.bodyDescription)
            if (lead.listingTitle.isNotBlank()) Text("ملک: " + lead.listingTitle, style = AppTypography.labelSmall)
            HorizontalDivider(color = DfThemeColors.outlineSubtle())
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (lead.phone.isNotBlank()) DfFeatureAction("تماس", {
                    runCatching { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", lead.phone, null))) }
                }, Modifier.weight(1f), secondary = true, icon = DfIcons.Phone)
                DfFeatureAction(if (lead.status == "جدید") "ثبت پیگیری" else "بازگشت به جدید", onChange,
                    Modifier.weight(1f), enabled = !busy)
            }
            if (lead.propertyId != null || lead.customerId != null) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                lead.propertyId?.let { id -> TextButton(onClick = { onProperty(id) }, modifier = Modifier.weight(1f)) { Text("پرونده ملک") } }
                lead.customerId?.let { id -> TextButton(onClick = { onContact(id) }, modifier = Modifier.weight(1f)) { Text("مخاطب CRM") } }
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StorefrontPreviewSheet(profile: StorefrontProfile, onDismiss: () -> Unit) {
    val agency = profile.kind == "agency"
    val phone = if (agency) profile.officePhone.takeIf { profile.showOfficePhone } else profile.workPhone.takeIf { profile.showWorkPhone }
    DfModalBottomSheet(onDismissRequest = onDismiss) {
        DfSheetScaffold(title = "پیش‌نمایش ویترین", subtitle = "نمای اطلاعات ذخیره‌شده عمومی", onClose = onDismiss, bodyHeightFraction = 0.85f, compactContent = true,
            footer = { DfFeatureAction(text = "بستن", onClick = onDismiss, modifier = Modifier.fillMaxWidth()) }) {
            if (!profile.isPublic) DfStatusBanner(message = "ویترین هنوز خصوصی است. این پیش‌نمایش فقط برای شماست.", tone = DfStatusTone.Info)
            DfFeatureCard(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(AppSpacing.md), verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                    DfListingImage(thumbnailUrl = profile.coverUrl, modifier = Modifier.fillMaxWidth().height(170.dp), shape = AppShapes.CardSmall)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm), verticalAlignment = Alignment.CenterVertically) {
                        DfListingImage(thumbnailUrl = profile.identityUrl, modifier = Modifier.size(60.dp), shape = AppShapes.CardSmall)
                        Column(Modifier.weight(1f)) {
                            Text(profile.displayName, style = AppTypography.cardTitle, fontWeight = FontWeight.Bold)
                            Text(profile.headline, style = AppTypography.bodyDescription)
                        }
                    }
                    if (profile.bio.isNotBlank()) Text(profile.bio, style = AppTypography.bodyDescription)
                    if (!agency && profile.years > 0) Text(DateUtils.toPersianDigits(profile.years.toString()) + " سال سابقه")
                    if (!agency && profile.specialties.isNotEmpty()) Text("تخصص: " + profile.specialties.joinToString(" · "))
                    if (!agency && profile.cities.isNotEmpty()) Text("شهرها: " + profile.cities.joinToString(" · "))
                    if (!agency && profile.districts.isNotEmpty()) Text("مناطق: " + profile.districts.joinToString(" · "))
                    if (!agency && profile.dealModes.isNotEmpty()) Text(profile.dealModes.joinToString(" · "), color = DfThemeColors.primary())
                    if (!phone.isNullOrBlank()) Text("تماس عمومی: " + DateUtils.toPersianDigits(phone))
                }
            }
            if (profile.featured.isNotEmpty()) {
                Text("املاک منتخب", style = AppTypography.cardTitle, fontWeight = FontWeight.Bold)
                val byId = profile.choices.associateBy { it.id }
                profile.featured.forEach { id -> byId[id]?.let { Text(it.title, style = AppTypography.bodyDescription) } }
            }
            Text("این پیش‌نمایش خلاصه بومی است؛ ظاهر نهایی صفحه عمومی ممکن است متفاوت باشد.", style = AppTypography.labelSmall, color = DfThemeColors.textMuted())
        }
    }
}

@Composable
private fun StorefrontLinkAction(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(onClick = onClick, modifier = modifier, shape = AppShapes.CardSmall, color = DfThemeColors.surfaceVariant()) {
        Column(Modifier.fillMaxWidth().padding(vertical = 9.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(icon, null, Modifier.size(18.dp), tint = DfThemeColors.primary())
            Text(label, style = AppTypography.labelSmall, color = DfThemeColors.textPrimary())
        }
    }
}
