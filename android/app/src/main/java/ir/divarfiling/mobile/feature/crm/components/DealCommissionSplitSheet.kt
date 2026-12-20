package ir.divarfiling.mobile.feature.crm.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.ui.draw.clip
import ir.divarfiling.mobile.core.design.AppShapes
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
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfThemeColors
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import ir.divarfiling.mobile.core.design.components.DfCompactSheetSection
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
    val percents = remember(data) { mutableStateMapOf<Long, String>().apply { putAll(initial) } }
    val parsed = members.associate { it.memberId to parseCommissionPercent(percents[it.memberId].orEmpty()) }
    val total = parsed.values.sumOf { it ?: 0.0 }
    val entriesValid = members.all { member ->
        val raw = percents[member.memberId].orEmpty()
        raw.isBlank() || parsed[member.memberId] != null
    }
    val valid = entriesValid && kotlin.math.abs(total - 100.0) <= 0.01

    DfSheetScaffold(
        compactContent = true,
        title = "تقسیم کمیسیون",
        icon = ir.divarfiling.mobile.core.design.DfIcons.Coins,
        iconTint = DfThemeColors.textSecondary(),
        bodyHeightFraction = 0.86f,
        subtitle = "مجموع درصدها باید ۱۰۰ باشد",
        onClose = onDismiss,
        footer = {
            DealsSheetActions(
                primaryText = if (isSubmitting) "در حال ذخیره…" else "ذخیره تقسیم",
                onPrimary = {
                    onSave(
                        members.mapNotNull { m ->
                            val p = parsed[m.memberId] ?: return@mapNotNull null
                            DealCommissionSplitSaveRow(memberId = m.memberId, percent = p)
                        },
                    )
                },
                primaryEnabled = !isSubmitting && valid,
                isSubmitting = isSubmitting,
                onSecondary = onDismiss,
            )
        },
    ) {
        DfCompactSheetSection(title = "جمع تقسیم") {
            Text("کمیسیون کل", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
            Text(DateUtils.toPersianDigits(FormatUtils.formatPriceToman(data.totalCommission)),
                style = AppTypography.statNumber, color = DfThemeColors.textPrimary())
            Box(Modifier.fillMaxWidth().height(5.dp).clip(AppShapes.Chip).background(DfThemeColors.surfaceVariant())) {
                val fraction = (total / 100.0).toFloat().coerceIn(0f, 1f)
                if (fraction > 0f) Box(Modifier.fillMaxWidth(fraction).height(5.dp)
                    .background(if (valid) DfThemeColors.success() else DfThemeColors.warning()))
            }
            Text(
                text = if (valid) "۱۰۰٪ تخصیص داده شده ✓"
                    else "جمع فعلی: ${DateUtils.toPersianDigits(String.format(java.util.Locale.US, "%.1f", total).removeSuffix(".0"))}٪ از ۱۰۰٪",
                style = AppTypography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = if (valid) ir.divarfiling.mobile.core.design.DfThemeColors.success()
                    else ir.divarfiling.mobile.core.design.DfThemeColors.warning(),
            )
        }
        DfCompactSheetSection(title = "سهم اعضا") {
            members.forEach { member ->
                DfTextField(
                    value = percents[member.memberId].orEmpty(),
                    onValueChange = { percents[member.memberId] = it },
                    label = "${member.name} (٪)",
                    enabled = !isSubmitting,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
            }
            if (!entriesValid) {
                Text(
                    "درصد سهم هر عضو باید عددی بین صفر تا صد باشد.",
                    style = AppTypography.labelSmall,
                    color = DfThemeColors.error(),
                )
            }
        }
    }
}

/** Accept Persian/Arabic decimal digits without silently dropping invalid percentages. */
internal fun parseCommissionPercent(raw: String): Double? {
    val normalized = buildString {
        raw.trim().forEach { ch ->
            append(when (ch) {
                in '۰'..'۹' -> ('0'.code + ch.code - '۰'.code).toChar()
                in '٠'..'٩' -> ('0'.code + ch.code - '٠'.code).toChar()
                '٫', ',' -> '.'
                else -> ch
            })
        }
    }
    val value = normalized.toDoubleOrNull() ?: return null
    return value.takeIf { it.isFinite() && it in 0.0..100.0 }
}
