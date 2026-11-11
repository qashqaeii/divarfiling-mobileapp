package ir.divarfiling.mobile.feature.forum

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfModalBottomSheet
import ir.divarfiling.mobile.core.design.components.DfSheetActions
import ir.divarfiling.mobile.core.design.components.DfSheetNotice
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold
import ir.divarfiling.mobile.core.design.components.DfTextField
import ir.divarfiling.mobile.core.design.components.DfStatusTone
import ir.divarfiling.mobile.core.network.ForumReportReasonDto

/** Reporting is deliberate: reason + optional details, never an accidental one-tap post. */
@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ForumReportSheet(
    reasons: List<ForumReportReasonDto>,
    submitting: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (reason: String, note: String) -> Unit,
) {
    var selectedReason by rememberSaveable { mutableStateOf("") }
    var details by rememberSaveable { mutableStateOf("") }
    DfModalBottomSheet(
        onDismissRequest = onDismiss,
        dismissOnScrimOrSwipe = !submitting,
    ) {
        DfSheetScaffold(
            title = "گزارش پیام",
            subtitle = "برای بررسی توسط مدیر تالار، دلیل گزارش را انتخاب کنید.",
            sectionLabel = "تالار گفتگو",
            icon = DfIcons.Flag,
            onClose = if (submitting) null else onDismiss,
            bodyHeightFraction = 0.62f,
            footer = {
                DfSheetActions(
                    primaryText = if (submitting) "در حال ثبت…" else "ارسال گزارش",
                    onPrimary = { onConfirm(selectedReason, details) },
                    primaryEnabled = selectedReason.isNotBlank() && !submitting,
                    isSubmitting = submitting,
                    secondaryText = "انصراف",
                    onSecondary = onDismiss,
                )
            },
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                DfSheetNotice(
                    text = "گزارش شما خصوصی است و پیام را برای همه کاربران حذف نمی‌کند.",
                    tone = DfStatusTone.Info,
                )
                Text(
                    "دلیل گزارش",
                    style = AppTypography.labelLarge,
                    color = DfThemeColors.textPrimary(),
                )
                if (reasons.isEmpty()) {
                    Text(
                        "دلیل‌های گزارش هنوز بارگذاری نشده‌اند. دوباره وارد تالار شوید.",
                        style = AppTypography.bodyDescription,
                        color = DfThemeColors.textSecondary(),
                    )
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                    ) {
                        reasons.forEach { reason ->
                            FilterChip(
                                selected = selectedReason == reason.id,
                                onClick = { selectedReason = reason.id },
                                label = { Text(reason.label, style = AppTypography.labelSmall) },
                                enabled = !submitting,
                                shape = AppShapes.Chip,
                            )
                        }
                    }
                }
                DfTextField(
                    value = details,
                    onValueChange = { details = it.take(400) },
                    label = "توضیحات تکمیلی (اختیاری)",
                    placeholder = "اگر لازم است، دلیل گزارش را روشن‌تر توضیح دهید.",
                    enabled = !submitting,
                    singleLine = false,
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
