package ir.divarfiling.mobile.feature.extract.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfCard
import kotlinx.coroutines.delay

@Composable
fun ExtractLoadingExperience(
    phase: ExtractPhase,
    progressCurrent: Int,
    progressTotal: Int,
    modifier: Modifier = Modifier,
    batchJobLabel: String? = null,
    batchJobIndex: Int = 0,
    batchJobTotal: Int = 0,
) {
    var elapsedSeconds by remember { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            elapsedSeconds++
        }
    }

    val itemProgress = if (progressTotal > 0) progressCurrent.toFloat() / progressTotal else 0f
    val hasMeasuredProgress = progressTotal > 0
    val barProgress = itemProgress.coerceIn(0f, 1f)
    val percentInt = (itemProgress * 100).toInt().coerceIn(0, 100)
    val percentLabel = if (hasMeasuredProgress) "${DateUtils.toPersianDigits(percentInt.toString())}٪" else "…"
    val remainingSeconds = if (progressTotal > 0 && progressCurrent > 0) estimateRemainingSeconds(phase, itemProgress, elapsedSeconds, progressTotal) else -1L
    val remainingLabel = when {
        progressTotal <= 0 || progressCurrent <= 0 -> "در حال محاسبه…"
        elapsedSeconds < 3L -> "در حال محاسبه…"
        remainingSeconds <= 0L && itemProgress < 0.08f -> "در حال محاسبه…"
        remainingSeconds <= 0L -> "چند لحظه"
        else -> formatDuration(remainingSeconds)
    }

    DfCard(modifier = modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = DfThemeColors.textSecondary())
                Column(Modifier.weight(1f)) {
                    Text(if (batchJobTotal > 1) "استخراج گروهی" else "در حال استخراج", style = AppTypography.cardTitle, fontWeight = FontWeight.Bold, color = DfThemeColors.textPrimary())
                    Text(phase.label + " · " + phase.hint, style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary())
                }
            }
            if (!batchJobLabel.isNullOrBlank()) {
                Text(batchJobLabel, style = AppTypography.labelLarge, color = DfThemeColors.textPrimary())
            }
            if (batchJobTotal > 1) {
                Text("دسته ${DateUtils.toPersianDigits(batchJobIndex.toString())} از ${DateUtils.toPersianDigits(batchJobTotal.toString())}", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
            }
            androidx.compose.material3.HorizontalDivider(color = DfThemeColors.outlineSubtle())
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(DateUtils.toPersianDigits(progressCurrent.toString()), style = androidx.compose.material3.MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold, color = DfThemeColors.textPrimary())
                    Text(if (hasMeasuredProgress) "از ${DateUtils.toPersianDigits(progressTotal.toString())} آگهی" else "آگهی دریافت‌شده", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                }
                if (hasMeasuredProgress) Text(percentLabel, style = AppTypography.cardTitle, fontWeight = FontWeight.SemiBold, color = DfThemeColors.textPrimary())
            }
            val progressModifier = Modifier.fillMaxWidth().height(4.dp).clip(AppShapes.Chip)
            if (hasMeasuredProgress) {
                LinearProgressIndicator(progress = { barProgress }, modifier = progressModifier, color = DfThemeColors.textPrimary(), trackColor = DfThemeColors.surfaceVariant())
            } else {
                LinearProgressIndicator(modifier = progressModifier, color = DfThemeColors.textPrimary(), trackColor = DfThemeColors.surfaceVariant())
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                Column(Modifier.weight(1f)) {
                    Text("زمان سپری‌شده", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                    Text(DateUtils.toPersianDigits(formatDuration(elapsedSeconds)), style = AppTypography.labelLarge, color = DfThemeColors.textPrimary())
                }
                Column(Modifier.weight(1f)) {
                    Text("زمان تقریبی باقی‌مانده", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                    Text(if (batchJobTotal > 1) "—" else DateUtils.toPersianDigits(remainingLabel), style = AppTypography.labelLarge, color = DfThemeColors.textPrimary())
                }
            }
        }
    }
}

@Composable
private fun ExtractPhaseRow(step: ExtractPhase, current: ExtractPhase) {
    val state = when {
        step.ordinal < current.ordinal -> PhaseRowState.Done
        step.ordinal == current.ordinal -> PhaseRowState.Active
        else -> PhaseRowState.Pending
    }
    Row(
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(
                    when (state) {
                        PhaseRowState.Done -> DfThemeColors.successContainer()
                        PhaseRowState.Active -> DfThemeColors.primaryContainer()
                        PhaseRowState.Pending -> DfThemeColors.surfaceVariant()
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            when (state) {
                PhaseRowState.Done -> Icon(
                    DfIcons.CircleCheck,
                    null,
                    tint = DfThemeColors.success(),
                    modifier = Modifier.size(18.dp),
                )
                PhaseRowState.Active -> CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                    color = DfThemeColors.textPrimary(),
                )
                PhaseRowState.Pending -> Icon(
                    step.icon,
                    null,
                    tint = DfThemeColors.textMuted(),
                    modifier = Modifier.size(16.dp),
                )
            }
        }
        Column {
            Text(
                step.label,
                style = AppTypography.bodyDescription,
                fontWeight = if (state == PhaseRowState.Active) FontWeight.Bold else FontWeight.Normal,
                color = when (state) {
                    PhaseRowState.Done -> DfThemeColors.success()
                    PhaseRowState.Active -> DfThemeColors.onPrimaryContainer()
                    PhaseRowState.Pending -> DfThemeColors.textMuted()
                },
            )
            if (state == PhaseRowState.Active) {
                Text(
                    step.hint,
                    style = AppTypography.labelSmall,
                    color = DfThemeColors.textSecondary(),
                )
            }
        }
    }
}

private enum class PhaseRowState { Done, Active, Pending }

enum class ExtractPhase(val label: String, val hint: String, val icon: ImageVector) {
    Connecting("اتصال", "برقراری ارتباط امن", DfIcons.Compass),
    Preparing("آماده‌سازی", "پیکربندی فیلترها", DfIcons.Search),
    LaunchingDivar("اجرای دیوار", "ورود به جستجوی دیوار", DfIcons.ExternalLink),
    Extracting("استخراج", "دریافت آگهی‌ها", DfIcons.Cloud),
    Downloading("دانلود", "بارگیری جزئیات", DfIcons.Download),
    Saving("ذخیره", "آپلود به فایلینگ", DfIcons.Upload),
    Completed("تکمیل", "عملیات با موفقیت انجام شد", DfIcons.CircleCheck),
}

fun extractPhaseFromProgress(current: Int, total: Int, isRunning: Boolean): ExtractPhase {
    if (!isRunning && current > 0 && total > 0 && current >= total) return ExtractPhase.Completed
    if (!isRunning) return ExtractPhase.Connecting
    if (total <= 0) {
        return when {
            current == 0 -> ExtractPhase.Connecting
            else -> ExtractPhase.Preparing
        }
    }
    val ratio = current.toFloat() / total
    return when {
        ratio < 0.02f -> ExtractPhase.LaunchingDivar
        ratio < 0.85f -> ExtractPhase.Extracting
        ratio < 0.95f -> ExtractPhase.Downloading
        else -> ExtractPhase.Saving
    }
}

private fun phaseProgressValue(phase: ExtractPhase, itemProgress: Float): Float {
    val base = phase.ordinal * 14.28f
    val inner = when (phase) {
        ExtractPhase.Extracting -> itemProgress * 40f
        ExtractPhase.Downloading -> itemProgress * 10f
        ExtractPhase.Saving -> itemProgress * 8f
        ExtractPhase.Completed -> 0f
        else -> 4f
    }
    return (base + inner).coerceIn(0f, 100f)
}

private fun estimateRemainingSeconds(
    phase: ExtractPhase,
    itemProgress: Float,
    elapsed: Long,
    progressTotal: Int,
): Long {
    if (elapsed < 3L) return -1L
    val overall = when {
        progressTotal > 0 -> itemProgress.coerceIn(0.02f, 1f)
        else -> (phaseProgressValue(phase, itemProgress) / 100f).coerceIn(0.08f, 1f)
    }
    val totalEstimate = (elapsed / overall).toLong()
    return (totalEstimate - elapsed).coerceAtLeast(0)
}

private fun formatDuration(seconds: Long): String {
    val m = seconds / 60
    val s = seconds % 60
    return if (m > 0) "${m}:${s.toString().padStart(2, '0')}" else "${s}ث"
}
