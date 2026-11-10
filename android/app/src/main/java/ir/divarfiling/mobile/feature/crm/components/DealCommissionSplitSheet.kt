package ir.divarfiling.mobile.feature.crm.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.FormatUtils
import ir.divarfiling.mobile.core.design.components.DfSheetSection
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold
import ir.divarfiling.mobile.core.design.components.DfTextField
import ir.divarfiling.mobile.core.network.DealCommissionSplitSaveRow
import ir.divarfiling.mobile.core.network.DealCommissionSplitsData

@Composable
fun DealCommissionSplitSheet(
    data: DealCommissionSplitsData,
    isSubmitting: Boolean,
    onSave: (List<DealCommissionSplitSaveRow>) -> Unit,
    onDismiss: () -> Unit,
) {
    val members = data.availableMembers
    val initial = remember(data) {
        members.associate { m ->
            val existing = data.splits.firstOrNull { it.memberId == m.memberId }?.percent
            m.memberId to (existing?.toString() ?: "")
        }
    }
    val percents = remember { mutableStateMapOf<Long, String>().apply { putAll(initial) } }
    val total = members.sumOf { percents[it.memberId]?.toDoubleOrNull() ?: 0.0 }

    DfSheetScaffold(
        title = "تقسیم کمیسیون",
        sectionLabel = "معاملات",
        icon = ir.divarfiling.mobile.core.design.DfIcons.Coins,
        bodyHeightFraction = 0.86f,
        subtitle = "مجموع درصدها باید ۱۰۰ باشد",
        onClose = onDismiss,
        footer = {
            DealsSheetActions(
                primaryText = if (isSubmitting) "در حال ذخیره…" else "ذخیره تقسیم",
                onPrimary = {
                    onSave(
                        members.mapNotNull { m ->
                            val p = percents[m.memberId]?.toDoubleOrNull() ?: return@mapNotNull null
                            DealCommissionSplitSaveRow(memberId = m.memberId, percent = p)
                        },
                    )
                },
                primaryEnabled = !isSubmitting && kotlin.math.abs(total - 100.0) <= 0.01,
                isSubmitting = isSubmitting,
                onSecondary = onDismiss,
            )
        },
    ) {
        DfSheetSection(title = "جمع تقسیم") {
            Text(
                "کمیسیون کل: ${FormatUtils.formatPriceToman(data.totalCommission)}",
                style = AppTypography.bodyDescription,
            )
            val valid = kotlin.math.abs(total - 100.0) <= 0.01
            Text(
                text = if (valid) "۱۰۰٪ تخصیص داده شده ✓"
                    else "جمع فعلی: ${ir.divarfiling.mobile.core.design.DateUtils.toPersianDigits(total.toInt().toString())}٪ از ۱۰۰٪",
                style = AppTypography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = if (valid) ir.divarfiling.mobile.core.design.DfThemeColors.success()
                    else ir.divarfiling.mobile.core.design.DfThemeColors.warning(),
            )
        }
        DfSheetSection(title = "سهم اعضا") {
            members.forEach { member ->
                DfTextField(
                    value = percents[member.memberId].orEmpty(),
                    onValueChange = { percents[member.memberId] = it },
                    label = "${member.name} (٪)",
                    enabled = !isSubmitting,
                )
            }
        }
    }
}
