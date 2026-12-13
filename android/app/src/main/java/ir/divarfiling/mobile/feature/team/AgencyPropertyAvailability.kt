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
import ir.divarfiling.mobile.core.network.AgencyPropertyAvailabilityDto

internal val agencyAvailabilityChoices = listOf(
    "unknown" to "نیازمند بررسی", "available" to "موجود",
    "unavailable" to "ناموجود", "transacted" to "معامله‌شده",
)

@Composable
internal fun AgencyAvailabilityBadge(value: AgencyPropertyAvailabilityDto) {
    val tint = when(value.status) {
        "available" -> DfThemeColors.primary()
        "unavailable" -> DfThemeColors.error()
        "transacted" -> DfThemeColors.textSecondary()
        else -> DfThemeColors.warning()
    }
    DfBadge(text = value.label.ifBlank { agencyAvailabilityChoices.toMap()[value.status] ?: "نیازمند بررسی" },
        color = tint.copy(alpha = .12f), textColor = tint)
}

@Composable
internal fun AgencyAvailabilityCard(availability: AgencyPropertyAvailabilityDto, onEdit: () -> Unit,
    enabled: Boolean, modifier: Modifier = Modifier) {
    Surface(modifier = modifier.fillMaxWidth(), shape = AppShapes.CardSmall,
        color = DfThemeColors.surface(), border = BorderStroke(1.dp,DfThemeColors.outlineSubtle())) {
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AgencyToolIcon(DfIcons.Clock)
                    Text("موجودی فایل",style = AppTypography.cardTitle,fontWeight = FontWeight.Bold)
                }
                AgencyAvailabilityBadge(availability)
            }
            AgencyToolFact("آخرین تأیید", availability.confirmedAt.ifBlank { "هنوز تأیید نشده" })
            if (availability.confirmedBy.isNotBlank()) AgencyToolFact("ثبت‌کننده وضعیت", availability.confirmedBy)
            if (availability.reviewAt.isNotBlank()) AgencyToolFact("استعلام مجدد", availability.reviewAt)
            if (availability.note.isNotBlank()) Text(availability.note,style = AppTypography.labelLarge)
            if (availability.canConfirm) HorizontalDivider(color = DfThemeColors.outlineSubtle())
            if (availability.canConfirm) DfSecondaryButton(text = "به‌روزرسانی موجودی", enabled = enabled,
                modifier = Modifier.fillMaxWidth(),onClick = onEdit)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AgencyAvailabilitySheet(availability: AgencyPropertyAvailabilityDto, isSubmitting: Boolean,
    onClose: () -> Unit, onSave: (String,Int,String) -> Unit) {
    var status by remember(availability) { mutableStateOf(availability.status) }
    var days by remember { mutableStateOf(7) }
    var note by remember(availability) { mutableStateOf(availability.note) }
    DfModalBottomSheet(onDismissRequest = onClose) {
        DfSheetScaffold(title = "ثبت موجودی فایل",subtitle = "نتیجه آخرین استعلام را با همکاران آژانس به اشتراک بگذارید",
            icon = DfIcons.Clock,onClose = onClose,compactContent = true,
            footer = {
                DfSheetActions(primaryText = "ثبت وضعیت",onPrimary = { onSave(status,days,note.trim()) },
                    primaryEnabled = !isSubmitting,isSubmitting = isSubmitting,secondaryText = "انصراف",onSecondary = onClose)
            }) {
            DfSheetSection(title = "وضعیت فعلی ملک") {
                agencyAvailabilityChoices.forEach { (key,label) ->
                    Surface(onClick = { if (!isSubmitting) status = key },shape = AppShapes.CardSmall,
                        color = if (status == key) DfThemeColors.primaryContainer() else DfThemeColors.surface(),
                        border = BorderStroke(1.dp, if (status == key) DfThemeColors.primary() else DfThemeColors.outlineSubtle())) {
                        Row(Modifier.fillMaxWidth().padding(8.dp),verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = status == key,onClick = null)
                            Spacer(Modifier.width(8.dp))
                            Text(label,style = AppTypography.labelLarge)
                        }
                    }
                }
            }
            if (status == "available" || status == "unavailable") DfSheetSection(title = "مهلت استعلام مجدد") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(1,3,7,14).forEach { d ->
                        item(key = d) { DfSoftChip(text = DateUtils.toPersianDigits(d.toString()) + " روز",
                            selected = days == d,onClick = { if (!isSubmitting) days = d }) }
                    }
                }
                Text("پس از پایان اعتبار، وضعیت نیازمند بررسی خواهد شد.",style = AppTypography.labelSmall,color = DfThemeColors.textMuted())
            }
            DfSheetSection(title = "یادداشت مشترک (اختیاری)") {
                OutlinedTextField(value = note,onValueChange = { if (!isSubmitting && it.length <= 300) note = it },
                    enabled = !isSubmitting,modifier = Modifier.fillMaxWidth(),minLines = 2,maxLines = 4,
                    placeholder = { Text("بدون اطلاعات خصوصی مشتری") })
            }
            Text("وضعیت فایل اشتراکی تغییر می‌کند؛ پرونده اصلی CRM دست‌نخورده باقی می‌ماند.",
                style = AppTypography.labelSmall,color = DfThemeColors.textSecondary())
        }
    }
}
