package ir.divarfiling.mobile.feature.team

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.*
import ir.divarfiling.mobile.core.design.components.*
import ir.divarfiling.mobile.core.network.AgencyUrgentMutation

@Composable
internal fun AgencyUrgentEntry(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(onClick = onClick, modifier = modifier.fillMaxWidth(), shape = AppShapes.CardSmall,
        color = DfThemeColors.surface(), border = BorderStroke(1.dp, DfThemeColors.outlineSubtle())) {
        Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(DfIcons.Clock, null, tint = DfThemeColors.textSecondary(), modifier = Modifier.size(20.dp))
            Column(Modifier.weight(1f)) {
                Text("نیازهای فوری", style = AppTypography.cardTitle, fontWeight = FontWeight.Bold)
                Text("درخواست‌های مشتریان و پیشنهاد فایل", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
            }
            Text("مشاهده", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AgencyUrgentSheet(
    state: AgencySpaceListUiState, onClose: () -> Unit,
    onLoad: (String, Int, Long?, String) -> Unit,
    onMutate: (AgencyUrgentMutation, () -> Unit) -> Unit,
    onOpenItem: (Long) -> Unit,
) {
    var creating by remember { mutableStateOf(false) }
    var customer by remember { mutableStateOf<Long?>(null) }
    var closeTarget by remember { mutableStateOf<Long?>(null) }
    var customerQuery by remember { mutableStateOf("") }
    var urgency by remember { mutableStateOf(2) }
    var days by remember { mutableStateOf(3) }
    var query by remember { mutableStateOf("") }
    var selectedProperty by remember { mutableStateOf<Long?>(null) }
    val board = state.urgentBoard
    val enabled = !state.urgentSaving && !state.urgentLoading
    DfModalBottomSheet(onDismissRequest = onClose) {
        DfSheetScaffold(title = "نیازهای فوری", subtitle = "فرصت‌های همکاری آژانس", icon = DfIcons.Clock,
            onClose = onClose, bodyHeightFraction = .88f, compactContent = true) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("active" to "فعال", "mine" to "درخواست‌های من", "history" to "سوابق").forEach { (key, label) ->
                    DfSoftChip(text = label, selected = state.urgentScope == key, onClick = {
                        if (enabled) { creating = false; onLoad(key, 1, null, "") }
                    })
                }
            }
            if (state.urgentLoading || state.urgentSaving) {
                Row(Modifier.fillMaxWidth().padding(8.dp), horizontalArrangement = Arrangement.Center) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                }
            }
            state.urgentError?.let {
                Text(it, color = DfThemeColors.error(), style = AppTypography.labelSmall)
                DfSecondaryButton(text = "تلاش مجدد", enabled = enabled, onClick = { onLoad(state.urgentScope, board?.page ?: 1, state.urgentOfferFor, query) })
            }
            if (board != null) {
                if (board.canCreate && state.urgentOfferFor == null) {
                    DfPrimaryButton(text = if (creating) "بستن فرم ثبت" else "ثبت نیاز فوری", enabled = enabled,
                        modifier = Modifier.fillMaxWidth(), onClick = { creating = !creating })
                }
                if (creating) {
                    Text("مخاطب عمومی منتشرشده", style = AppTypography.labelLarge)
                    if (board.customers.isEmpty()) AgencyToolEmpty(DfIcons.Users, "مخاطب قابل انتخاب نیست", "ابتدا یک مخاطب واجد شرایط را در فضای آژانس عمومی منتشر کنید.")
                    DfTextField(value = customerQuery, onValueChange = { customerQuery = it }, label = "جستجوی مخاطب", singleLine = true, modifier = Modifier.fillMaxWidth())
                    val visibleCustomers = board.customers.filter { listOf(it.title, it.region, it.budget).joinToString(" ").contains(customerQuery.trim(), ignoreCase = true) }
                    if (visibleCustomers.isEmpty() && board.customers.isNotEmpty()) AgencyToolEmpty(DfIcons.Users, "نتیجه‌ای پیدا نشد", "عبارت جستجو را تغییر دهید.")
                    visibleCustomers.forEach { c ->
                        UrgentSelectRow(c.title, listOf(c.region, c.budget).filter { it.isNotBlank() }.joinToString(" · "), customer == c.id) {
                            if (enabled) customer = c.id
                        }
                    }
                    Text("درجه فوریت", style = AppTypography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(1 to "مهم", 2 to "فوری", 3 to "خیلی فوری").forEach { (key, label) ->
                            DfSoftChip(text = label, selected = urgency == key, onClick = { if (enabled) urgency = key })
                        }
                    }
                    Text("اعتبار درخواست", style = AppTypography.labelLarge)
                    androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(1, 3, 7, 14).forEach { d ->
                            item(key = d) { DfSoftChip(text = DateUtils.toPersianDigits(d.toString()) + " روز", selected = days == d, onClick = { if (enabled) days = d }) }
                        }
                    }
                    Text("شماره تماس و یادداشت خصوصی در تابلو نمایش داده نمی‌شود.", style = AppTypography.labelSmall, color = DfThemeColors.textMuted())
                    DfPrimaryButton(text = "انتشار درخواست", enabled = enabled && customer != null,
                        modifier = Modifier.fillMaxWidth(), onClick = {
                            onMutate(AgencyUrgentMutation("create", itemId = customer, urgency = urgency, days = days)) {
                                creating = false; customer = null
                            }
                        })
                    HorizontalDivider(color = DfThemeColors.outlineSubtle())
                }
                if (state.urgentOfferFor != null) {
                    Text("انتخاب فایل پیشنهادی", style = AppTypography.cardTitle)
                    DfSearchField(value = query, onValueChange = { query = it }, placeholder = "عنوان فایل")
                    DfSecondaryButton(text = "جستجو", enabled = enabled, onClick = {
                        selectedProperty = null; onLoad(state.urgentScope, board.page, state.urgentOfferFor, query)
                    })
                    if (board.candidates.isEmpty() && !state.urgentLoading) Text("فایل عمومی فعال یافت نشد.", style = AppTypography.labelSmall)
                    board.candidates.forEach { p ->
                        UrgentSelectRow(p.title, "امتیاز تطابق: " + DateUtils.toPersianDigits(p.score.toString()), selectedProperty == p.id) {
                            if (enabled) selectedProperty = p.id
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DfPrimaryButton(text = "ارسال پیشنهاد", enabled = enabled && selectedProperty != null,
                            modifier = Modifier.weight(1f), onClick = {
                                onMutate(AgencyUrgentMutation("offer", needId = state.urgentOfferFor, propertyItemId = selectedProperty)) {
                                    selectedProperty = null; query = ""
                                }
                            })
                        DfSecondaryButton(text = "انصراف", enabled = enabled, modifier = Modifier.weight(1f), onClick = {
                            selectedProperty = null; query = ""; onLoad(state.urgentScope, board.page, null, "")
                        })
                    }
                    HorizontalDivider(color = DfThemeColors.outlineSubtle())
                }
                Text(DateUtils.toPersianDigits(board.total.toString()) + " درخواست", style = AppTypography.labelLarge)
                if (board.needs.isEmpty() && !state.urgentLoading) AgencyToolEmpty(DfIcons.Clock, "درخواست فوری ثبت نشده", "نیاز مشتری را منتشر کنید تا تیم فایل مناسب پیشنهاد دهد.")
                board.needs.forEach { n ->
                    Surface(shape = AppShapes.CardSmall, color = DfThemeColors.surface(),
                        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle())) {
                        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                val tint = if (n.urgency == 3) DfThemeColors.warning() else DfThemeColors.primary()
                                DfBadge(text = n.urgencyLabel, color = tint.copy(alpha = .12f), textColor = tint)
                                Text(when(n.status) { "closed" -> "بسته شده"; "expired" -> "منقضی"; else -> "تا " + n.expiresDisplay }, style = AppTypography.labelSmall, color = DfThemeColors.textMuted())
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                AgencyToolIcon(DfIcons.Layers)
                                Column(Modifier.weight(1f)) {
                                    Text(listOf(n.title, n.propertyType).filter { it.isNotBlank() }.joinToString(" · "), style = AppTypography.cardTitle, fontWeight = FontWeight.Bold)
                                    Text(n.publisher, style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                                }
                            }
                            Surface(shape = AppShapes.CardSmall, color = DfThemeColors.primaryContainer()) {
                                Column(Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("بودجه مشتری", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                                    Text(n.budget.ifBlank { "تعیین نشده" }, style = AppTypography.cardTitle, color = DfThemeColors.textPrimary(), fontWeight = FontWeight.Bold)
                                }
                            }
                            listOf("منطقه" to n.region, "متراژ" to n.area, "خواب" to n.rooms).filter { it.second.isNotBlank() }.forEach { (label, value) -> AgencyToolFact(label, value) }
                            if (n.amenities.isNotEmpty()) Text(n.amenities.joinToString(" · "), style = AppTypography.labelSmall)
                            if (n.canOffer) DfPrimaryButton(text = "پیشنهاد فایل", enabled = enabled,
                                modifier = Modifier.fillMaxWidth(), onClick = { creating = false; selectedProperty = null; query = ""; onLoad(state.urgentScope, board.page, n.id, "") })
                            n.offers.forEach { o ->
                                HorizontalDivider(color = DfThemeColors.outlineSubtle())
                                Text(o.title, style = AppTypography.labelLarge, fontWeight = FontWeight.SemiBold)
                                Text(o.publisher + " · " + o.statusLabel + " · تطابق " + DateUtils.toPersianDigits(o.score.toString()), style = AppTypography.labelSmall)
                                DfSecondaryButton(text = "مشاهده فایل", enabled = enabled, onClick = { onOpenItem(o.propertyItemId) })
                                if (n.canClose && o.status == "pending") Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    DfPrimaryButton(text = "پذیرش", enabled = enabled, modifier = Modifier.weight(1f), onClick = {
                                        onMutate(AgencyUrgentMutation("accept", needId = n.id, offerId = o.id)) {}
                                    })
                                    DfSecondaryButton(text = "رد", enabled = enabled, modifier = Modifier.weight(1f), onClick = {
                                        onMutate(AgencyUrgentMutation("reject", needId = n.id, offerId = o.id)) {}
                                    })
                                }
                            }
                            if (n.canClose) DfSecondaryButton(text = "بستن درخواست", enabled = enabled, modifier = Modifier.fillMaxWidth(),
                                onClick = { closeTarget = n.id })
                        }
                    }
                }
                if (board.numPages > 1) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    DfSecondaryButton(text = "قبلی", enabled = enabled && board.page > 1, onClick = { onLoad(state.urgentScope, board.page-1, null, "") })
                    Text(DateUtils.toPersianDigits("${board.page} / ${board.numPages}"), style = AppTypography.labelSmall)
                    DfSecondaryButton(text = "بعدی", enabled = enabled && board.page < board.numPages, onClick = { onLoad(state.urgentScope, board.page+1, null, "") })
                }
            }
        }
    }
    closeTarget?.let { id ->
        AlertDialog(onDismissRequest = { closeTarget = null }, title = { Text("بستن درخواست") }, text = { Text("این نیاز از فهرست درخواست‌های فعال خارج شود؟") }, confirmButton = { TextButton(onClick = { closeTarget = null; onMutate(AgencyUrgentMutation("close", needId = id)) {} }) { Text("تأیید") } }, dismissButton = { TextButton(onClick = { closeTarget = null }) { Text("انصراف") } })
    }
}

@Composable
private fun UrgentSelectRow(title: String, subtitle: String, chosen: Boolean, onClick: () -> Unit) {
    Surface(onClick = onClick, shape = AppShapes.CardSmall,
        color = if (chosen) DfThemeColors.primaryContainer() else DfThemeColors.surface(),
        border = BorderStroke(1.dp, if (chosen) DfThemeColors.primary() else DfThemeColors.outlineSubtle())) {
        Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = chosen, onClick = null)
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = AppTypography.labelLarge)
                if (subtitle.isNotBlank()) Text(subtitle, style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
            }
        }
    }
}
