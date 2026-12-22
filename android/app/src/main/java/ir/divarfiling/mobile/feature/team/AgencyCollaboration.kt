package ir.divarfiling.mobile.feature.team

import ir.divarfiling.mobile.core.design.components.DfStableOutlinedTextField

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.*
import ir.divarfiling.mobile.core.design.components.*

@Composable
internal fun AgencyCollaborationEntry(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(onClick = onClick, modifier = modifier.fillMaxWidth(), shape = AppShapes.CardSmall,
        color = DfThemeColors.surface(), border = BorderStroke(1.dp, DfThemeColors.outlineSubtle())) {
        Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(DfIcons.Users, null, tint = DfThemeColors.textSecondary(), modifier = Modifier.size(20.dp))
            Column(Modifier.weight(1f)) {
                Text("همکاری‌های آژانس", style = AppTypography.cardTitle, fontWeight = FontWeight.Bold)
                Text("درخواست‌های دریافتی و ارسالی", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
            }
            Text("مشاهده", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AgencyCollaborationRequestSheet(isSubmitting: Boolean, onClose: () -> Unit, onSend: (String) -> Unit) {
    var message by remember { mutableStateOf("") }
    DfModalBottomSheet(onDismissRequest = onClose) {
        DfSheetScaffold(title = "درخواست همکاری", subtitle = "ارسال درخواست به مشاور فایل",
            icon = DfIcons.Users, onClose = onClose, compactContent = true,
            footer = {
                DfSheetActions(primaryText = "ارسال درخواست", onPrimary = { onSend(message.trim()) },
                    primaryEnabled = !isSubmitting, isSubmitting = isSubmitting,
                    secondaryText = "انصراف", onSecondary = onClose)
            }) {
            DfSheetSection(title = "پیام همکاری (اختیاری)") {
                DfStableOutlinedTextField(value = message, onValueChange = { if (!isSubmitting && it.length <= 300) message = it },
                    enabled = !isSubmitting, modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("هدف همکاری را بنویسید") }, minLines = 3, maxLines = 5)
                Text(DateUtils.toPersianDigits(message.length.toString()) + " / ۳۰۰", style = AppTypography.labelSmall,
                    color = DfThemeColors.textMuted())
            }
            Text("پذیرش درخواست، مالکیت فایل یا دسترسی به اطلاعات خصوصی را تغییر نمی‌دهد.",
                style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AgencyCollaborationSheet(state: AgencySpaceListUiState, onClose: () -> Unit,
    onLoad: (String, Int) -> Unit, onAction: (String, Long) -> Unit, onOpenItem: (Long) -> Unit) {
    val board = state.collaborations
    val enabled = !state.collabLoading && !state.collabSaving
    var pending by remember { mutableStateOf<Pair<String, Long>?>(null) }
    DfModalBottomSheet(onDismissRequest = onClose) {
        DfSheetScaffold(title = "همکاری‌های آژانس", subtitle = "مدیریت درخواست‌های مشترک", icon = DfIcons.Users,
            onClose = onClose, bodyHeightFraction = .88f, compactContent = true) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("received" to "دریافتی", "sent" to "ارسالی", "active" to "فعال", "history" to "سوابق").forEach { (key, label) ->
                    item(key = key) { DfSoftChip(text = label, selected = state.collabScope == key,
                        onClick = { if (enabled) onLoad(key, 1) }) }
                }
            }
            if (!enabled) Row(Modifier.fillMaxWidth().padding(8.dp), horizontalArrangement = Arrangement.Center) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp))
            }
            state.collabError?.let {
                Text(it, color = DfThemeColors.error(), style = AppTypography.labelSmall)
                DfSecondaryButton(text = "تلاش مجدد", enabled = enabled, onClick = { onLoad(state.collabScope, board?.page ?: 1) })
            }
            if (board != null && board.scope == state.collabScope) {
                Text(DateUtils.toPersianDigits(board.total.toString()) + " درخواست", style = AppTypography.labelLarge)
                if (board.rows.isEmpty() && enabled) AgencyToolEmpty(DfIcons.Users, "درخواستی در این بخش نیست", "از صفحه فایل عمومی درخواست همکاری ارسال کنید.")
                board.rows.forEach { row ->
                    Surface(shape = AppShapes.CardSmall, color = DfThemeColors.surface(),
                        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle())) {
                        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                DfBadge(text = row.statusLabel, color = DfThemeColors.primaryContainer(), textColor = DfThemeColors.primary())
                                Text(row.date, style = AppTypography.labelSmall, color = DfThemeColors.textMuted())
                            }
                            Text(row.title, style = AppTypography.cardTitle, fontWeight = FontWeight.Bold)
                            AgencyToolFact("درخواست‌کننده", row.requester)
                            AgencyToolFact("مشاور فایل", row.publisher)
                            if (row.message.isNotBlank()) Surface(shape = AppShapes.CardSmall, color = DfThemeColors.primaryContainer().copy(alpha = .4f)) { Text(row.message, modifier = Modifier.fillMaxWidth().padding(10.dp), style = AppTypography.labelLarge) }
                            DfSecondaryButton(text = "مشاهده فایل", enabled = enabled, onClick = { onOpenItem(row.itemId) }, modifier = Modifier.fillMaxWidth())
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.actions.forEach { action ->
                                val label = when(action) { "accept" -> "پذیرش"; "reject" -> "رد درخواست"; "cancel" -> "لغو درخواست"; else -> "پایان همکاری" }
                                if (action == "accept") DfPrimaryButton(text = label, enabled = enabled, modifier = Modifier.weight(1f), onClick = { pending = action to row.id })
                                else DfSecondaryButton(text = label, enabled = enabled, modifier = Modifier.weight(1f), onClick = { pending = action to row.id })
                            }
                            }
                        }
                    }
                }
                if (board.numPages > 1) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    DfSecondaryButton(text = "قبلی", enabled = enabled && board.page > 1, onClick = { onLoad(state.collabScope, board.page - 1) })
                    Text(DateUtils.toPersianDigits("${board.page} / ${board.numPages}"), style = AppTypography.labelSmall)
                    DfSecondaryButton(text = "بعدی", enabled = enabled && board.page < board.numPages, onClick = { onLoad(state.collabScope, board.page + 1) })
                }
            }
        }
    }
    pending?.let { (action,id) ->
        val label = when(action) { "accept" -> "پذیرش درخواست"; "reject" -> "رد درخواست"; "cancel" -> "لغو درخواست"; else -> "پایان همکاری" }
        AlertDialog(onDismissRequest = { pending = null }, title = { Text(label) },
            text = { Text("آیا از انجام این عملیات مطمئن هستید؟") },
            confirmButton = { TextButton(onClick = { pending = null; onAction(action,id) }) { Text("تأیید") } },
            dismissButton = { TextButton(onClick = { pending = null }) { Text("انصراف") } })
    }
}
