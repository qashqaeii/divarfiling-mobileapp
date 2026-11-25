package ir.divarfiling.mobile.feature.marketplace

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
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
            Row(Modifier.fillMaxWidth().statusBarsPadding().padding(AppSpacing.sm), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, enabled = !state.busy) { Icon(DfIcons.ArrowRight, contentDescription = "بازگشت") }
                Column(Modifier.weight(1f)) {
                    Text("ویترین اختصاصی", style = AppTypography.cardTitle, fontWeight = FontWeight.Bold)
                    Text("حضور حرفه‌ای در بازار املاک", style = AppTypography.labelSmall, color = DfThemeColors.textMuted())
                }
                TextButton(onClick = { viewModel.refreshProfile(); viewModel.loadInbox() }, enabled = !state.busy) { Text("تازه‌سازی") }
            }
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
                        FilterChip(selected = state.kind == kind, onClick = { if (state.kind != kind) { inbox = false; viewModel.selectKind(kind) } },
                            enabled = !state.busy && state.leadBusy == null, modifier = Modifier.weight(1f), label = { Text(title) })
                    }
                }
            }
            if (state.loading || state.busy) item(key = "progress") { LinearProgressIndicator(Modifier.fillMaxWidth()) }
            state.error?.let { message ->
                item(key = "error") { DfStatusBanner(message = message, actionLabel = "تلاش مجدد", onAction = viewModel::refreshProfile) }
            }
            if (profile != null) {
                item(key = "hero") {
                    DfFeatureCard(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(AppSpacing.md), verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                            DfListingImage(thumbnailUrl = profile.coverUrl, modifier = Modifier.fillMaxWidth().height(150.dp), shape = AppShapes.CardSmall, contentDescription = "کاور ویترین")
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                                DfListingImage(thumbnailUrl = profile.identityUrl, modifier = Modifier.size(58.dp), shape = AppShapes.CardSmall, contentDescription = "تصویر هویت ویترین")
                                Column(Modifier.weight(1f)) {
                                    Text(profile.displayName, style = AppTypography.cardTitle, fontWeight = FontWeight.Bold)
                                    Text(if (profile.isPublic) "ویترین عمومی فعال" else "ویترین خصوصی · منتشر نشده", color = if (profile.isPublic) DfThemeColors.primary() else DfThemeColors.textMuted(), style = AppTypography.labelSmall)
                                }
                            }
                            Text(profile.headline.ifBlank { "عنوان ویترین را تکمیل کنید" }, fontWeight = FontWeight.Medium)
                            if (profile.bio.isNotBlank()) Text(profile.bio, style = AppTypography.bodyDescription, maxLines = 3)
                            Text("تکمیل ویترین · ${DateUtils.toPersianDigits(profile.completion.toString())}٪", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                            LinearProgressIndicator(progress = { profile.completion.coerceIn(0, 100) / 100f }, modifier = Modifier.fillMaxWidth())
                            DfFeatureAction(text = "ویرایش ویترین", onClick = { editing = true }, modifier = Modifier.fillMaxWidth(), enabled = !state.busy)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                                DfFeatureAction(secondary = true, text = "تغییر کاور", onClick = { picker.launch("image/*") }, enabled = !state.busy, modifier = Modifier.weight(1f))
                                DfFeatureAction(secondary = true, text = if (state.kind == "agency") "تغییر لوگو" else "تغییر عکس مشاور", onClick = { identityPicker.launch("image/*") }, enabled = !state.busy, modifier = Modifier.weight(1f))
                            }
                            if (profile.hasCustomIdentity) TextButton(onClick = { removeIdentity = true }, enabled = !state.busy) { Text("حذف تصویر اختصاصی", color = DfThemeColors.error()) }
                            if (profile.coverUrl.isNotBlank()) TextButton(onClick = { removeCover = true }, enabled = !state.busy) { Text("حذف کاور", color = DfThemeColors.error()) }
                            DfFeatureAction(secondary = true, text = "پیش‌نمایش ویترین", onClick = { preview = true }, modifier = Modifier.fillMaxWidth(), enabled = !state.busy)
                            if (profile.isPublic && profile.publicUrl.startsWith("https://")) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                                    TextButton(onClick = { clipboard.setText(AnnotatedString(profile.publicUrl)) }, modifier = Modifier.weight(1f)) { Text("کپی لینک") }
                                    TextButton(onClick = { context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, profile.publicUrl) }, "اشتراک ویترین")) }, modifier = Modifier.weight(1f)) { Text("اشتراک") }
                                    TextButton(onClick = { runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(profile.publicUrl))) } }, modifier = Modifier.weight(1f)) { Text("مشاهده") }
                                }
                            } else Text("برای اشتراک لینک، ابتدا ویترین را عمومی کنید.", style = AppTypography.labelSmall, color = DfThemeColors.textMuted())
                        }
                    }
                }
                item(key = "tabs") {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                        FilterChip(selected = !inbox, onClick = { inbox = false }, modifier = Modifier.weight(1f), label = { Text("عملکرد ویترین") })
                        FilterChip(selected = inbox, onClick = { inbox = true }, modifier = Modifier.weight(1f), label = { Text("درخواست‌ها · " + DateUtils.toPersianDigits(profile.newLeads.toString())) })
                    }
                }
                if (!inbox) {
                    item(key = "metrics") {
                        DfFeatureCard(modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(AppSpacing.md), verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                                Text("عملکرد ویترین", style = AppTypography.cardTitle, fontWeight = FontWeight.Bold)
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                                    MarketplaceMetric("بازدید کل", profile.views, Modifier.weight(1f))
                                    MarketplaceMetric("آگهی فعال", profile.activeListings, Modifier.weight(1f))
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                                    MarketplaceMetric("درخواست کل", profile.leads, Modifier.weight(1f))
                                    MarketplaceMetric("درخواست جدید", profile.newLeads, Modifier.weight(1f))
                                }
                                MarketplaceMetric("درخواست ۷ روز اخیر", profile.recentLeads, Modifier.fillMaxWidth())
                                Text("بازدیدها و درخواست‌ها از سرور دریافت می‌شوند.", style = AppTypography.labelSmall, color = DfThemeColors.textMuted())
                                DfFeatureAction(secondary = true, text = "مدیریت درخواست‌ها", onClick = { inbox = true }, modifier = Modifier.fillMaxWidth())
                            }
                        }
                    }
                } else {
                    item(key = "search") {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                            OutlinedTextField(value = search, onValueChange = { search = it }, label = { Text("نام، شماره یا پیام") }, singleLine = true, modifier = Modifier.weight(1f))
                            TextButton(onClick = { viewModel.search(search) }) { Text("جست‌وجو") }
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                            listOf("" to "همه", "جدید" to "جدید", "پیگیری‌شده" to "پیگیری‌شده").forEach { (key, title) ->
                                FilterChip(selected = state.filter == key, onClick = { viewModel.filter(key) }, modifier = Modifier.weight(1f), label = { Text(title) })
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
        Column(Modifier.padding(AppSpacing.md), verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(lead.name, style = AppTypography.cardTitle, fontWeight = FontWeight.Bold)
                    Text(listOf(lead.type.replace('_', ' '), lead.date).filter { it.isNotBlank() }.joinToString(" · "), style = AppTypography.labelSmall, color = DfThemeColors.textMuted())
                }
                Text(lead.status, style = AppTypography.labelSmall, color = if (lead.status == "جدید") DfThemeColors.primary() else DfThemeColors.textSecondary())
            }
            if (lead.message.isNotBlank()) Text(lead.message, style = AppTypography.bodyDescription)
            if (lead.listingTitle.isNotBlank()) Text("ملک: " + lead.listingTitle, style = AppTypography.labelSmall)
            if (lead.phone.isNotBlank()) TextButton(onClick = { runCatching { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", lead.phone, null))) } }) { Text("تماس · " + DateUtils.toPersianDigits(lead.phone)) }
            DfFeatureAction(text = if (lead.status == "جدید") "ثبت پیگیری" else "بازگشت به جدید", onClick = onChange, enabled = !busy, modifier = Modifier.fillMaxWidth())
            lead.propertyId?.let { id -> TextButton(onClick = { onProperty(id) }) { Text("مشاهده پرونده ملک") } }
            lead.customerId?.let { id -> TextButton(onClick = { onContact(id) }) { Text("مشاهده مخاطب مرتبط") } }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StorefrontPreviewSheet(profile: StorefrontProfile, onDismiss: () -> Unit) {
    val agency = profile.kind == "agency"
    val phone = if (agency) profile.officePhone.takeIf { profile.showOfficePhone } else profile.workPhone.takeIf { profile.showWorkPhone }
    DfModalBottomSheet(onDismissRequest = onDismiss) {
        DfSheetScaffold(title = "پیش‌نمایش ویترین", subtitle = "نمای اطلاعات ذخیره‌شده عمومی", onClose = onDismiss, bodyHeightFraction = 0.85f,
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
