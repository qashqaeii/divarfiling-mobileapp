package ir.divarfiling.mobile.feature.filing.insights

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.network.DatasetIntelligenceV2
import ir.divarfiling.mobile.feature.filing.components.FilingChrome
import java.text.NumberFormat
import java.util.Locale

/** A real server-backed V2 summary. Legacy sections below remain available
 * until each one has a complete equivalent. No invented zeros or price estimates. */
@Composable
internal fun IntelligenceSnapshotCard(
    snapshot: DatasetIntelligenceV2?,
    loading: Boolean,
    error: String?,
    onRetry: () -> Unit,
    cohortMode: String? = null,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = FilingChrome.shape,
        color = FilingChrome.surface(),
        border = FilingChrome.border(),
    ) {
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("نمای کلی بازار", style = AppTypography.sectionTitle,
                fontWeight = FontWeight.Bold, color = DfThemeColors.textPrimary())
            if (loading) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 1.5.dp, color = DfThemeColors.textSecondary())
                    Text("در حال دریافت آمار جدید…", style = AppTypography.meta, color = DfThemeColors.textSecondary())
                }
            }
            if (error != null) {
                Text(if (snapshot != null) "به‌روزرسانی ناموفق؛ آمار قبلی نمایش داده می‌شود." else "تحلیل نسل جدید در دسترس نیست.",
                    style = AppTypography.bodyDescription, color = DfThemeColors.textPrimary())
                Text(error, style = AppTypography.meta, color = DfThemeColors.textSecondary())
                Surface(onClick = onRetry, shape = FilingChrome.shapeSmall,
                    color = DfThemeColors.surfaceVariant()) {
                    Text("تلاش مجدد", modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                        style = AppTypography.labelLarge, color = DfThemeColors.textPrimary())
                }
            }
            if (snapshot != null) {
                snapshot.cohorts.values.filter { cohortMode == null || it.mode == cohortMode }.forEach { cohort ->
                    val median = cohort.statistics[cohort.metric]?.median
                    val metricLabel = if (cohort.mode == "sale") "میانه قیمت هر متر مربع" else "میانه رهن معادل"
                    Surface(Modifier.fillMaxWidth(), shape = FilingChrome.shapeSmall, color = DfThemeColors.surfaceVariant().copy(alpha = 0.25f)) {
                        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(metricLabel, style = AppTypography.labelLarge, color = DfThemeColors.textPrimary())
                            Text(DateUtils.toPersianDigits(median?.takeIf { it.isFinite() }?.let {
                                NumberFormat.getIntegerInstance(Locale.US).format(it) + " تومان"
                            } ?: "داده کافی نیست"), style = AppTypography.sectionTitle, fontWeight = FontWeight.Bold, color = DfThemeColors.textPrimary())
                            Text("نمونه تحلیل‌شده: " + DateUtils.toPersianDigits(cohort.analyzedCount.toString()), style = AppTypography.meta, color = DfThemeColors.textSecondary())
                        }
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SnapshotMetric("آگهی‌های انتخاب‌شده", snapshot.counts.selected.toString(), Modifier.weight(1f))
                    SnapshotMetric("آگهی‌های یکتا", snapshot.counts.unique.toString(), Modifier.weight(1f))
                }
                androidx.compose.material3.HorizontalDivider(color = DfThemeColors.outlineSubtle())
                var expanded by androidx.compose.runtime.saveable.rememberSaveable { androidx.compose.runtime.mutableStateOf(false) }
                androidx.compose.material3.TextButton(onClick = { expanded = !expanded }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (expanded) "بستن جزئیات کیفیت داده" else "جزئیات کیفیت داده", style = AppTypography.labelLarge)
                }
                if (expanded) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SnapshotMetric("تکراری حذف‌شده", snapshot.counts.duplicatesRemoved.toString(), Modifier.weight(1f))
                    SnapshotMetric("معامله نامشخص", snapshot.counts.unclassifiedTransaction.toString(), Modifier.weight(1f))
                }
                Text("مبالغ بر اساس قیمت پیشنهادی آگهی‌ها هستند، نه قیمت قطعی معامله.",
                    style = AppTypography.meta, color = DfThemeColors.textSecondary())
            }
        }
    }
}

@Composable
private fun SnapshotMetric(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, shape = FilingChrome.shapeSmall,
        color = androidx.compose.ui.graphics.Color.Transparent) {
        Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(label, style = AppTypography.meta, color = DfThemeColors.textSecondary())
            Text(DateUtils.toPersianDigits(value), style = AppTypography.labelLarge,
                fontWeight = FontWeight.Bold, color = DfThemeColors.textPrimary())
        }
    }
}
