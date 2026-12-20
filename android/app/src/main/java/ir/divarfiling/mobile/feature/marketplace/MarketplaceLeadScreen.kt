package ir.divarfiling.mobile.feature.marketplace

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import ir.divarfiling.mobile.core.design.components.DfSnackbarHost as SnackbarHost
import ir.divarfiling.mobile.core.design.components.DfMaterialTextButton as TextButton
import ir.divarfiling.mobile.core.design.components.DfMaterialOutlinedButton as OutlinedButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.divarfiling.mobile.core.design.*
import ir.divarfiling.mobile.core.design.components.*
import ir.divarfiling.mobile.core.network.*

private fun digits(value: Any) = DateUtils.toPersianDigits(value.toString())
private fun money(value: Long?) = value?.let { digits(String.format(java.util.Locale.US, "%,d", it)) + " تومان" } ?: "بدون محدودیت"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarketplaceLeadScreen(onBack: () -> Unit, onProperty: (Long) -> Unit, onContact: (Long) -> Unit, viewModel: MarketplaceLeadViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val propertyId = viewModel.propertyId
    var showMatches by rememberSaveable { mutableStateOf(viewModel.showMatchesInitially) }
    var search by rememberSaveable { mutableStateOf("") }
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(state.notice) {
        state.notice?.let { snackbar.showSnackbar(it); viewModel.clearNotice() }
    }
    Scaffold(containerColor = DfScreenContainerColor, snackbarHost = { SnackbarHost(snackbar) }, topBar = {
        DfFeatureHeader(if (propertyId == null) "درخواست‌های بازار" else "درخواست‌های این ملک",
            state.propertyTitle.ifBlank { "سرنخ‌ها و پیگیری مشتریان" }, onBack, viewModel::refresh, state.loading || state.matching)
    }) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(horizontal = AppSpacing.screenHorizontal, vertical = AppSpacing.xs), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (propertyId == null) item(key = "metrics") {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                    MarketplaceMetric("درخواست جدید", state.newCount, Modifier.weight(1f))
                    MarketplaceMetric("کل درخواست‌ها", state.allCount, Modifier.weight(1f))
                }
            } else item(key = "tabs") {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                    DfFeatureFilter(selected = !showMatches, onClick = { showMatches = false }, modifier = Modifier.weight(1f), label = "درخواست مستقیم")
                    DfFeatureFilter(selected = showMatches, onClick = { showMatches = true }, modifier = Modifier.weight(1f), label = "تطبیق · " + digits(state.matchTotal))
                }
            }
            if (showMatches && propertyId != null) {
                item(key = "privacy") {
                    DfStatusBanner(message = "درخواست‌های منطبق با مشخصات و بودجه این ملک. اطلاعات هویتی متقاضی بدون مجوز تماس نمایش داده نمی‌شود.", tone = DfStatusTone.Info)
                }
                if (state.matching) item(key = "match_loading") { LinearProgressIndicator(Modifier.fillMaxWidth()) }
                state.matchError?.let { error -> item(key = "match_error") { DfStatusBanner(message = error, actionLabel = "تلاش مجدد", onAction = { viewModel.loadMatches() }) } }
                if (!state.matching && state.matchError == null && state.matches.isEmpty()) item(key = "match_empty") { LeadEmpty("درخواست منطبقی پیدا نشد", "با تغییر شرایط بازار و ثبت درخواست‌های جدید، دوباره بررسی کنید.") }
                items(state.matches, key = { "match:" + it.id }) { match -> BuyerMatchCard(match) }
                if (state.matchesMore) item(key = "match_more") { DfFeatureAction(secondary = true, text = "نمایش بیشتر", onClick = { viewModel.loadMatches(true) }, enabled = !state.matching, modifier = Modifier.fillMaxWidth()) }
            } else {
                item(key = "search") {
                    DfFeatureSearch(search, { search = it }, "نام، شماره یا پیام") { viewModel.filters(query = it) }
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                        listOf("" to "همه", "جدید" to "جدید", "پیگیری‌شده" to "پیگیری‌شده").forEach { (key, label) ->
                            DfFeatureFilter(selected = state.status == key, onClick = { viewModel.filters(status = key) }, label = label)
                        }
                    }
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                        listOf("" to "همه منابع", "listing" to "آگهی بازار", "storefront" to "ویترین").forEach { (key, label) ->
                            DfFeatureFilter(selected = state.source == key, onClick = { viewModel.filters(source = key) }, label = label)
                        }
                    }
                    DfFeatureSection("درخواست‌ها", digits(state.total) + " مورد", DfIcons.Inbox)
                }
                if (state.loading) item(key = "loading") { LinearProgressIndicator(Modifier.fillMaxWidth()) }
                state.error?.let { error -> item(key = "error") { DfStatusBanner(message = error, actionLabel = "تلاش مجدد", onAction = { viewModel.load() }) } }
                if (!state.loading && state.error == null && state.rows.isEmpty()) item(key = "empty") { LeadEmpty("درخواستی پیدا نشد", "درخواست‌های تماس، بازدید و ویترین در این صندوق قرار می‌گیرند.") }
                items(state.rows, key = { it.key }) { lead ->
                    DfFeatureCard(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Surface(shape = AppShapes.CardSmall, color = DfThemeColors.surfaceVariant()) {
                                    Icon(DfIcons.User, null, Modifier.padding(10.dp).size(20.dp), tint = DfThemeColors.textSecondary())
                                }
                                Column(Modifier.weight(1f)) {
                                    Text(lead.name.ifBlank { "متقاضی" }, style = AppTypography.cardTitle, fontWeight = FontWeight.Bold)
                                    Text(listOf(lead.source, lead.type.replace('_',' '), lead.date).filter { it.isNotBlank() }.joinToString(" · "), style = AppTypography.labelSmall, color = DfThemeColors.textMuted())
                                }
                                DfFeatureStatus(lead.status, positive = lead.status != "جدید", warning = lead.status == "جدید")
                            }
                            if (lead.listingTitle.isNotBlank()) Text(lead.listingTitle, style = AppTypography.bodyDescription)
                            if (lead.message.isNotBlank()) Text(lead.message, maxLines = 2, style = AppTypography.bodyDescription)
                            HorizontalDivider(color = DfThemeColors.outlineSubtle())
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(if (lead.converted) "متصل به CRM" else "ثبت نشده در CRM", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                                    if (lead.assignedName.isNotBlank()) Text("مسئول: " + lead.assignedName, style = AppTypography.labelSmall, maxLines = 1)
                                }
                                DfFeatureAction(text = "مدیریت", onClick = { viewModel.open(lead) }, secondary = true)
                            }
                        }
                    }
                }
                if (state.hasMore) item(key = "more") { DfFeatureAction(secondary = true, text = "نمایش بیشتر", onClick = { viewModel.load(true) }, enabled = !state.loading, modifier = Modifier.fillMaxWidth()) }
            }
        }
    }
    state.selected?.let { lead -> MarketplaceLeadSheet(lead, state, viewModel, onProperty, onContact) }
}

@Composable
private fun LeadEmpty(title: String, description: String) {
    DfFeatureCard(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(DfIcons.Inbox, null, Modifier.size(22.dp), tint = DfThemeColors.textSecondary())
            Text(title, style = AppTypography.cardTitle, fontWeight = FontWeight.Bold)
            Text(description, style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary())
        }
    }
}

@Composable
private fun BuyerMatchCard(match: MarketplaceBuyerMatch) {
    DfFeatureCard(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(AppSpacing.md), verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("متقاضی " + match.intent, modifier = Modifier.weight(1f), style = AppTypography.cardTitle, fontWeight = FontWeight.Bold)
                DfFeatureStatus("منطبق", positive = true)
            }
            Text(listOf(match.city, match.propertyType, match.districts.joinToString("، ")).filter { it.isNotBlank() }.joinToString(" · "), style = AppTypography.bodyDescription)
            Surface(shape = AppShapes.CardSmall, color = DfThemeColors.surfaceVariant()) {
                Column(Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (match.intent == "خرید") {
                        LeadBudgetLine("حداقل بودجه", money(match.budgetMin))
                        LeadBudgetLine("حداکثر بودجه", money(match.budgetMax))
                    } else {
                        LeadBudgetLine("سقف رهن", money(match.depositMax))
                        LeadBudgetLine("اجاره ماهانه", money(match.rentMax))
                    }
                }
            }
            val area = listOfNotNull(match.areaMin?.let { "از " + digits(it) }, match.areaMax?.let { "تا " + digits(it) }).joinToString(" ")
            if (area.isNotBlank()) Text("متراژ: $area متر", style = AppTypography.labelSmall)
            match.roomsMin?.let { Text("حداقل اتاق: " + digits(it), style = AppTypography.labelSmall) }
            val requirements = listOfNotNull("پارکینگ".takeIf { match.needParking }, "انباری".takeIf { match.needStorage }, "آسانسور".takeIf { match.needElevator })
            if (requirements.isNotEmpty()) Text("امکانات الزامی: " + requirements.joinToString(" · "), style = AppTypography.labelSmall)
            Text(digits(match.date), style = AppTypography.labelSmall, color = DfThemeColors.textMuted())
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MarketplaceLeadSheet(lead: MarketplaceLead, state: LeadInboxState, viewModel: MarketplaceLeadViewModel, onProperty: (Long) -> Unit, onContact: (Long) -> Unit) {
    val context = LocalContext.current
    var assigning by rememberSaveable(lead.key) { mutableStateOf(false) }
    var member by rememberSaveable(lead.key) { mutableStateOf<Long?>(null) }
    DfModalBottomSheet(onDismissRequest = viewModel::close, dismissOnScrimOrSwipe = !state.busy) {
        DfSheetScaffold(title = "مدیریت درخواست", subtitle = lead.source, onClose = viewModel::close, bodyHeightFraction = 0.86f, compactContent = true, footer = {
            DfFeatureSheetActions(primaryText = if (assigning) "تأیید تخصیص" else if (lead.status == "جدید") "ثبت پیگیری" else "بازگشت به جدید",
                primaryEnabled = !state.detailLoading && (!assigning || (member != null && lead.canAssign)),
                isSubmitting = state.busy, onPrimary = {
                    if (assigning) member?.let { viewModel.action(MarketplaceLeadAction("assign", memberId = it)); assigning = false }
                    else viewModel.action(MarketplaceLeadAction("status", status = if (lead.status == "جدید") "پیگیری‌شده" else "جدید"))
                }, onSecondary = { if (assigning) assigning = false else viewModel.close() })
        }) {
            if (state.detailLoading) LinearProgressIndicator(Modifier.fillMaxWidth())
            DfFeatureCard {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(DfIcons.User, null, Modifier.size(24.dp), tint = DfThemeColors.primary())
                        Column(Modifier.weight(1f)) {
                            Text(lead.name, style = AppTypography.cardTitle, fontWeight = FontWeight.Bold)
                            Text(digits(lead.date), style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                        }
                        DfFeatureStatus(lead.status, warning = lead.status == "جدید", positive = lead.status != "جدید")
                    }
                    if (lead.message.isNotBlank()) Text(lead.message, style = AppTypography.bodyDescription)
                }
            }
            DfFeatureSection("ارتباط و پرونده مشتری", icon = DfIcons.Phone)
            if (lead.phone.isNotBlank()) DfFeatureAction(secondary = true, text = "تماس · " + digits(lead.phone), onClick = { runCatching { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", lead.phone, null))) } }, modifier = Modifier.fillMaxWidth())
            lead.propertyId?.let { id -> TextButton(onClick = { viewModel.close(); onProperty(id) }, enabled = !state.busy) { Text("پرونده ملک") } }
            lead.customerId?.let { id -> DfFeatureAction(secondary = true, text = "باز کردن مخاطب CRM", onClick = { viewModel.close(); onContact(id) }, enabled = !state.busy, modifier = Modifier.fillMaxWidth()) }
            if (lead.canConvert) DfFeatureAction(text = "ثبت یا اتصال مخاطب CRM", onClick = { viewModel.action(MarketplaceLeadAction("convert")) }, enabled = !state.busy && !state.detailLoading, modifier = Modifier.fillMaxWidth())
            if (lead.converted && lead.customerId == null) Text("مخاطب قبلاً ثبت شده؛ دسترسی مستقیم به پرونده آن ندارید.", style = AppTypography.labelSmall)
            if (lead.assignedName.isNotBlank()) Text("مشاور مسئول: " + lead.assignedName, style = AppTypography.bodyDescription)
            if (lead.canFollowUp) {
                HorizontalDivider(color = DfThemeColors.outlineSubtle())
                DfFeatureSection("پیگیری بعدی", icon = DfIcons.Calendar)
                Text(digits(lead.nextFollowUp.ifBlank { "هنوز زمان پیگیری تعیین نشده است." }), style = AppTypography.bodyDescription)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                    listOf(1, 3, 7, 14).forEach { days ->
                        OutlinedButton(onClick = { viewModel.action(MarketplaceLeadAction("follow_up", days = days)) }, enabled = !state.busy && !state.detailLoading) { Text(digits(days) + " روز دیگر") }
                    }
                }
            }
            if (lead.canAssign && !assigning) DfFeatureAction(secondary = true, text = "تخصیص به مشاور", onClick = { assigning = true; viewModel.loadAdvisors() }, enabled = !state.busy, modifier = Modifier.fillMaxWidth())
            if (assigning) {
                DfFeatureSection("انتخاب مشاور مسئول", icon = DfIcons.Users)
                Text("پرونده CRM به مشاور منتخب تخصیص داده می‌شود.", style = AppTypography.bodyDescription)
                if (state.advisorsLoading) LinearProgressIndicator(Modifier.fillMaxWidth())
                if (!state.advisorsLoading && state.advisors.isEmpty()) Text("مشاور فعالی پیدا نشد.")
                state.advisors.forEach { advisor ->
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = member == advisor.id, onClick = { member = advisor.id }, enabled = !state.busy)
                        Text(advisor.name, modifier = Modifier.weight(1f))
                    }
                }
            }
            if (lead.history.isNotEmpty()) {
                HorizontalDivider(color = DfThemeColors.outlineSubtle())
                DfFeatureSection("تاریخچه درخواست", icon = DfIcons.Clock)
                lead.history.forEach { event ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                        Icon(DfIcons.CircleCheck, null, Modifier.padding(top = 2.dp).size(18.dp), tint = DfThemeColors.primary())
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(event.title, fontWeight = FontWeight.Medium)
                            if (event.content.isNotBlank()) Text(event.content, style = AppTypography.bodyDescription)
                            Text(digits(event.date), style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                        }
                    }
                }
            }
            state.advisorError?.let { DfStatusBanner(message = it) }
        }
    }
}

@Composable
private fun LeadBudgetLine(label: String, amount: String) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, Modifier.weight(1f), style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
        Text(amount, style = AppTypography.labelLarge, fontWeight = FontWeight.SemiBold, color = DfThemeColors.primary())
    }
}
