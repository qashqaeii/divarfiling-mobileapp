package ir.divarfiling.mobile.feature.team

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

private val activityKinds = listOf(
    "call" to "تماس", "visit" to "بازدید", "negotiation" to "مذاکره",
    "price" to "تغییر قیمت", "status" to "تغییر وضعیت",
    "publication" to "انتشار", "collaboration" to "همکاری",
)

@Composable
internal fun AgencyPropertyActivityEntry(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(onClick = onClick, modifier = modifier.fillMaxWidth(), shape = AppShapes.CardSmall,
        color = DfThemeColors.surface(), border = BorderStroke(1.dp, DfThemeColors.outlineSubtle())) {
        Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(DfIcons.Clock, null, tint = DfThemeColors.primary(), modifier = Modifier.size(24.dp))
            Column(Modifier.weight(1f)) {
                Text("تاریخچه فعالیت ملک", style = AppTypography.cardTitle, fontWeight = FontWeight.Bold)
                Text("تماس‌ها، بازدیدها و رویدادهای مشترک", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
            }
            Text("مشاهده", style = AppTypography.labelSmall, color = DfThemeColors.primary())
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AgencyPropertyActivitySheet(
    state: AgencySpaceDetailUiState, onClose: () -> Unit,
    onLoad: (String, Int) -> Unit, onAdd: (String, String, () -> Unit) -> Unit,
) {
    val result = state.activity
    val enabled = !state.activityLoading && !state.activitySaving
    var creating by remember { mutableStateOf(false) }
    var selectedKind by remember { mutableStateOf("call") }
    var description by remember { mutableStateOf("") }
    DfModalBottomSheet(onDismissRequest = onClose) {
        DfSheetScaffold(title = "تاریخچه فعالیت ملک", subtitle = "رویدادهای مشترک فضای آژانس",
            icon = DfIcons.Clock, onClose = onClose, bodyHeightFraction = .88f, compactContent = true) {
            if (result?.canRecord == true) {
                DfPrimaryButton(text = if (creating) "بستن فرم ثبت" else "ثبت فعالیت مشترک",
                    enabled = enabled, modifier = Modifier.fillMaxWidth(), onClick = { creating = !creating })
            }
            if (creating && result?.canRecord == true) {
                DfSheetSection(title = "نوع فعالیت") {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        activityKinds.take(5).forEach { (key,label) ->
                            item(key = key) { DfSoftChip(text = label, selected = selectedKind == key, onClick = { if (enabled) selectedKind = key }) }
                        }
                    }
                    OutlinedTextField(value = description, onValueChange = { if (enabled && it.length <= 300) description = it },
                        modifier = Modifier.fillMaxWidth(), enabled = enabled, minLines = 3, maxLines = 5,
                        placeholder = { Text("خلاصه فعالیت، بدون اطلاعات خصوصی مشتری") })
                    Text(DateUtils.toPersianDigits(description.length.toString()) + " / ۳۰۰", style = AppTypography.labelSmall, color = DfThemeColors.textMuted())
                    Text("شرح ثبت‌شده برای اعضای آژانس قابل مشاهده است؛ قیمت و وضعیت اصلی ملک تغییر نمی‌کند.",
                        style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                    DfPrimaryButton(text = "ثبت فعالیت", enabled = enabled && description.isNotBlank(), modifier = Modifier.fillMaxWidth(),
                        onClick = { onAdd(selectedKind, description.trim()) { creating = false; description = "" } })
                }
                HorizontalDivider(color = DfThemeColors.outlineSubtle())
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                (listOf("" to "همه") + activityKinds).forEach { (key,label) ->
                    item(key = key) { DfSoftChip(text = label, selected = state.activityKind == key,
                        onClick = { if (enabled) onLoad(key, 1) }) }
                }
            }
            if (!enabled) Row(Modifier.fillMaxWidth().padding(8.dp), horizontalArrangement = Arrangement.Center) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp))
            }
            state.activityError?.let {
                Text(it, color = DfThemeColors.error(), style = AppTypography.labelSmall)
                DfSecondaryButton(text = "تلاش مجدد", enabled = enabled, onClick = { onLoad(state.activityKind, result?.page ?: 1) })
            }
            if (result != null && result.kind == state.activityKind) {
                Text(DateUtils.toPersianDigits(result.total.toString()) + " رویداد", style = AppTypography.labelLarge)
                if (result.events.isEmpty() && enabled) AgencyToolEmpty(DfIcons.Clock, "هنوز فعالیتی ثبت نشده", "تماس‌ها، بازدیدها و مذاکرات مشترک اینجا نمایش داده می‌شوند.")
                result.events.forEach { event ->
                    Surface(shape = AppShapes.CardSmall, color = DfThemeColors.surface(),
                        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle())) {
                        Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(DfIcons.Clock, null, tint = DfThemeColors.primary(), modifier = Modifier.size(20.dp))
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    DfBadge(text = event.kindLabel, color = DfThemeColors.primaryContainer(), textColor = DfThemeColors.primary())
                                    Text(event.date, style = AppTypography.labelSmall, color = DfThemeColors.textMuted())
                                }
                                Text(event.description, style = AppTypography.labelLarge)
                                Text(event.actor, style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                            }
                        }
                    }
                }
                if (result.numPages > 1) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    DfSecondaryButton(text = "قبلی", enabled = enabled && result.page > 1, onClick = { onLoad(state.activityKind, result.page - 1) })
                    Text(DateUtils.toPersianDigits("${result.page} / ${result.numPages}"), style = AppTypography.labelSmall)
                    DfSecondaryButton(text = "بعدی", enabled = enabled && result.page < result.numPages, onClick = { onLoad(state.activityKind, result.page + 1) })
                }
            }
        }
    }
}
