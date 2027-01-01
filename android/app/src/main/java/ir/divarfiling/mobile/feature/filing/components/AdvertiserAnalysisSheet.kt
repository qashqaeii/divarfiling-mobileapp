package ir.divarfiling.mobile.feature.filing.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfModalBottomSheet
import ir.divarfiling.mobile.core.design.components.DfPrimaryButton
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold
import ir.divarfiling.mobile.core.filing.ListingAdvertiserUtils
import ir.divarfiling.mobile.core.network.AdvertiserAnalysisDto

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdvertiserAnalysisSheet(
    analysis: AdvertiserAnalysisDto,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmitFeedback: (feedback: String, userCorrection: String) -> Unit,
) {
    val submitted = analysis.feedback?.submitted
    var showCorrection by remember(submitted) {
        mutableStateOf(submitted == "incorrect")
    }
    var correctionDraft by remember(submitted, analysis.feedback?.userCorrection) {
        mutableStateOf(analysis.feedback?.userCorrection.orEmpty())
    }

    val verdictLabel = analysis.classificationLabelQualified.ifBlank { analysis.classificationLabel }
    val confidence = analysis.confidenceShort.ifBlank { analysis.confidenceLabel }

    DfModalBottomSheet(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        dismissOnScrimOrSwipe = !isSubmitting,
    ) {
        DfSheetScaffold(
            compactContent = true,
            title = "تحلیل آگهی‌دهنده",
            subtitle = analysis.aiModelLabel.takeIf { it.isNotBlank() } ?: "تشخیص مالک / مشاور",
            icon = DfIcons.WandSparkles,
            onClose = if (isSubmitting) null else onDismiss,
            scrollable = true,
            bodyHeightFraction = 0.74f,
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = FilingChrome.shape,
                color = FilingChrome.surface(),
                border = FilingChrome.border(emphasized = true),
                shadowElevation = 0.dp,
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = buildString {
                            append(verdictLabel)
                            if (confidence.isNotBlank()) append(" ($confidence)")
                        },
                        style = AppTypography.cardTitle,
                        fontWeight = FontWeight.Bold,
                        color = DfThemeColors.textPrimary(),
                    )
                    if (analysis.summary.isNotBlank()) {
                        Text(
                            text = analysis.summary,
                            style = AppTypography.bodyDescription,
                            color = DfThemeColors.textSecondary(),
                            fontWeight = FontWeight.Normal,
                            lineHeight = AppTypography.bodyDescription.fontSize * 1.45,
                            maxLines = 12,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = FilingChrome.shape,
                color = FilingChrome.surface(),
                border = FilingChrome.border(),
                shadowElevation = 0.dp,
            ) {
                FeedbackSection(
                    submitted = submitted,
                    showCorrection = showCorrection,
                    correctionDraft = correctionDraft,
                    isSubmitting = isSubmitting,
                    onCorrect = {
                        showCorrection = false
                        onSubmitFeedback("correct", "")
                    },
                    onIncorrect = { showCorrection = true },
                    onCorrectionSelect = { correctionDraft = it },
                    onSubmitCorrection = { onSubmitFeedback("incorrect", correctionDraft) },
                )
            }
        }
    }
}

@Composable
private fun FeedbackSection(
    submitted: String?,
    showCorrection: Boolean,
    correctionDraft: String,
    isSubmitting: Boolean,
    onCorrect: () -> Unit,
    onIncorrect: () -> Unit,
    onCorrectionSelect: (String) -> Unit,
    onSubmitCorrection: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
    ) {
        FilingSectionTitle(
            title = "بازخورد شما",
            subtitle = "کمک می‌کند تشخیص دقیق‌تر شود",
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        ) {
            FeedbackActionButton(
                text = "درست بود",
                positive = true,
                selected = submitted == "correct",
                onClick = onCorrect,
                enabled = !isSubmitting,
                modifier = Modifier.weight(1f),
            )
            FeedbackActionButton(
                text = "نادرست بود",
                positive = false,
                selected = submitted == "incorrect" || showCorrection,
                onClick = onIncorrect,
                enabled = !isSubmitting,
                modifier = Modifier.weight(1f),
            )
        }

        if (showCorrection || submitted == "incorrect") {
            Text(
                text = "اصلاح تشخیص",
                style = AppTypography.labelSmall,
                color = DfThemeColors.textMuted(),
                fontWeight = FontWeight.SemiBold,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                CorrectionChip(
                    label = "مالک",
                    value = ListingAdvertiserUtils.SIGNAL_GENUINE_PERSONAL,
                    enabled = !isSubmitting,
                    selected = correctionDraft,
                    onSelect = onCorrectionSelect,
                    modifier = Modifier.weight(1f),
                )
                CorrectionChip(
                    label = "پنهان",
                    value = ListingAdvertiserUtils.SIGNAL_DISGUISED,
                    enabled = !isSubmitting,
                    selected = correctionDraft,
                    onSelect = onCorrectionSelect,
                    modifier = Modifier.weight(1f),
                )
                CorrectionChip(
                    label = "مشاور",
                    value = ListingAdvertiserUtils.SIGNAL_CONSULTANT,
                    enabled = !isSubmitting,
                    selected = correctionDraft,
                    onSelect = onCorrectionSelect,
                    modifier = Modifier.weight(1f),
                )
            }
            DfPrimaryButton(
                text = "ثبت اصلاح",
                onClick = onSubmitCorrection,
                enabled = correctionDraft.isNotBlank() && !isSubmitting,
                loading = isSubmitting,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FeedbackActionButton(
    text: String,
    positive: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        shape = AppShapes.Card,
        color = if (selected) DfThemeColors.primaryContainer() else DfThemeColors.surface(),
        border = BorderStroke(
            1.dp,
            if (selected) DfThemeColors.primary().copy(alpha = 0.45f) else DfThemeColors.outlineSubtle(),
        ),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = if (positive) Icons.Filled.ThumbUp else Icons.Filled.ThumbDown,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = if (selected) DfThemeColors.onPrimaryContainer() else DfThemeColors.textSecondary(),
            )
            androidx.compose.foundation.layout.Spacer(Modifier.size(8.dp))
            Text(
                text = text,
                style = AppTypography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = if (selected) DfThemeColors.onPrimaryContainer() else DfThemeColors.textPrimary(),
                maxLines = 1,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CorrectionChip(
    label: String,
    value: String,
    enabled: Boolean,
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isSelected = selected == value
    Surface(
        onClick = { onSelect(value) },
        enabled = enabled,
        modifier = modifier,
        shape = AppShapes.Chip,
        color = if (isSelected) DfThemeColors.primaryContainer() else DfThemeColors.surfaceVariant(),
        border = BorderStroke(
            1.dp,
            if (isSelected) DfThemeColors.primary().copy(alpha = 0.4f) else DfThemeColors.outlineSubtle(),
        ),
    ) {
        Text(
            text = label,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            style = AppTypography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = if (isSelected) DfThemeColors.onPrimaryContainer() else DfThemeColors.textSecondary(),
            textAlign = TextAlign.Center,
            maxLines = 1,
        )
    }
}
