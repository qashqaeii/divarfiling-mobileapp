package ir.divarfiling.mobile.feature.crm.components

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfDropdown
import ir.divarfiling.mobile.core.design.components.DfSheetActions
import ir.divarfiling.mobile.core.design.components.DfSheetNotice
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold
import ir.divarfiling.mobile.core.design.components.DfSheetSection
import ir.divarfiling.mobile.core.design.components.DfStatusTone
import ir.divarfiling.mobile.feature.ai.voice.VoiceTextField
import ir.divarfiling.mobile.feature.crm.CrmConstants

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActivityLogSheet(
    activityType: String,
    content: String,
    selectedStatus: String,
    isSubmitting: Boolean,
    onTypeChange: (String) -> Unit,
    onContentChange: (String) -> Unit,
    onStatusChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onDismiss: () -> Unit,
) {
    val statusPlaceholder = "بدون تغییر"
    DfSheetScaffold(
        title = "ثبت فعالیت",
        subtitle = "تماس، بازدید یا پیگیری را در تایم‌لاین مخاطب ثبت کنید",
        sectionLabel = "CRM",
        icon = DfIcons.ClipboardList,
        iconContainerColor = DfThemeColors.primaryContainer(),
        iconTint = DfThemeColors.primary(),
        onClose = onDismiss,
        bodyHeightFraction = 0.70f,
        footer = {
            DfSheetActions(
                primaryText = if (isSubmitting) "در حال ثبت…" else "ثبت فعالیت",
                onPrimary = onSubmit,
                primaryEnabled = !isSubmitting,
                isSubmitting = isSubmitting,
                secondaryText = "انصراف",
                onSecondary = onDismiss,
            )
        },
    ) {
        DfSheetNotice(
            text = "فعالیت در تاریخچه مخاطب ثبت می‌شود و مسیر پیگیری شفاف می‌ماند.",
            tone = DfStatusTone.Info,
            icon = DfIcons.ClipboardList,
        )
        DfSheetSection(
            title = "نوع فعالیت",
            subtitle = "دستهٔ رویداد برای تایم‌لاین",
        ) {
            DfDropdown(
                label = "نوع فعالیت",
                value = activityType,
                options = CrmConstants.QUICK_ACTIVITY_TYPES.map { it.first },
                enabled = !isSubmitting,
                onSelect = onTypeChange,
            )
        }
        DfSheetSection(
            title = "جزئیات",
            subtitle = "خلاصهٔ مکالمه یا اقدام انجام‌شده",
        ) {
            VoiceTextField(
                value = content,
                onValueChange = onContentChange,
                label = "توضیحات",
                placeholder = activityPlaceholder(activityType),
                enabled = !isSubmitting,
                singleLine = false,
                minLines = 3,
                maxLines = 6,
            )
        }
        DfSheetSection(
            title = "وضعیت مخاطب",
            subtitle = "اختیاری — پس از ثبت فعالیت به‌روزرسانی می‌شود",
        ) {
            DfDropdown(
                label = "وضعیت بعد از ثبت",
                value = selectedStatus.ifBlank { statusPlaceholder },
                options = listOf(statusPlaceholder) + CrmConstants.COMMUNICATION_STATUSES,
                enabled = !isSubmitting,
                onSelect = { onStatusChange(if (it == statusPlaceholder) "" else it) },
            )
        }
    }
}

private fun activityPlaceholder(type: String): String = when (type) {
    "تماس" -> "مثلاً تماس برقرار شد و قرار شد فردا فایل‌ها ارسال شود"
    "واتساپ" -> "مثلاً فایل‌ها ارسال شد و منتظر بازخورد هستیم"
    "پیامک" -> "مثلاً پیام معرفی و زمان پیگیری بعدی ارسال شد"
    "بازدید" -> "مثلاً بازدید انجام شد، مشتری نور و پلان را پسندید"
    "پیگیری" -> "مثلاً نیاز مشتری مرور شد و قرار شد عصر تماس بگیریم"
    "جلسه" -> "مثلاً جلسه حضوری برگزار شد و موارد تصمیم‌گیری ثبت شد"
    else -> "جزئیات این فعالیت را بنویسید"
}
