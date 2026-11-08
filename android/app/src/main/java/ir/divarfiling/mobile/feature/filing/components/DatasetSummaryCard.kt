package ir.divarfiling.mobile.feature.filing.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppColors
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfComponentSpec
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.DivarFilingTheme
import ir.divarfiling.mobile.core.design.components.dfReveal
import ir.divarfiling.mobile.core.design.components.rememberDfPressScale
import ir.divarfiling.mobile.core.design.components.rememberDfReveal
import ir.divarfiling.mobile.core.filing.DatasetDisplayUtils
import ir.divarfiling.mobile.core.network.DatasetDto

@Composable
fun DatasetSummaryCard(
    dataset: DatasetDto?,
    filteredCount: Int?,
    modifier: Modifier = Modifier,
) {
    if (dataset == null) return
    val totalCount = dataset.itemCount
    val shownCount = filteredCount ?: totalCount
    val updatedLabel = DateUtils.formatRelativeTimeAgo(dataset.updatedAt)
        .takeIf { dataset.updatedAt?.isNotBlank() == true }
        ?: "—"
    val transaction = DatasetDisplayUtils.humanizeSegment(dataset.transactionType)
    val category = DatasetDisplayUtils.humanizeSegment(dataset.subcategory)
        ?: DatasetDisplayUtils.humanizeSegment(dataset.category)
    val locationChips = buildList {
        dataset.city?.trim()?.takeIf { it.isNotBlank() }?.let(::add)
        dataset.district?.trim()?.takeIf { it.isNotBlank() }?.let(::add)
    }
    val txAccent = when {
        transaction?.contains("اجاره") == true -> AppColors.Blue
        transaction?.contains("رهن") == true -> AppColors.Amber
        else -> DfThemeColors.primary()
    }
    val reveal = rememberDfReveal(index = 1)
    val isFiltered = shownCount != totalCount

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .dfReveal(reveal),
        shape = FilingChrome.shape,
        color = FilingChrome.surface(),
        border = FilingChrome.border(),
        shadowElevation = FilingChrome.elevation,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (locationChips.isNotEmpty() || !transaction.isNullOrBlank() || !category.isNullOrBlank()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    locationChips.forEach { chip ->
                        SummaryMetaChip(text = chip)
                    }
                    transaction?.let { SummaryMetaChip(text = it, accent = txAccent) }
                    category?.let { SummaryMetaChip(text = it) }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            ) {
                DatasetSummaryStat(
                    label = if (isFiltered) "نمایش‌داده‌شده" else "آگهی",
                    value = if (isFiltered) {
                        "${DateUtils.toPersianDigits(shownCount.toString())} از ${DateUtils.toPersianDigits(totalCount.toString())}"
                    } else {
                        DateUtils.toPersianDigits(totalCount.toString())
                    },
                    accent = DfThemeColors.primary(),
                    modifier = Modifier.weight(1f),
                )
                DatasetSummaryStat(
                    label = "آخرین بروزرسانی",
                    value = updatedLabel,
                    accent = DfThemeColors.textPrimary(),
                    modifier = Modifier.weight(1f),
                )
            }

            if (dataset.genuinePersonalCount > 0 || dataset.disguisedConsultantCount > 0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                ) {
                    if (dataset.genuinePersonalCount > 0) {
                        DatasetSummaryStat(
                            label = "مالک واقعی",
                            value = DateUtils.toPersianDigits(dataset.genuinePersonalCount.toString()),
                            accent = DfThemeColors.success(),
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (dataset.disguisedConsultantCount > 0) {
                        DatasetSummaryStat(
                            label = "مشاور پنهان",
                            value = DateUtils.toPersianDigits(dataset.disguisedConsultantCount.toString()),
                            accent = DfThemeColors.warning(),
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryMetaChip(
    text: String,
    accent: Color? = null,
) {
    Surface(
        shape = AppShapes.Chip,
        color = if (accent != null) {
            accent.copy(alpha = 0.12f)
        } else {
            DfThemeColors.surfaceVariant().copy(alpha = 0.7f)
        },
    ) {
        Text(
            text = text,
            style = AppTypography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = accent ?: DfThemeColors.textSecondary(),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            maxLines = 1,
        )
    }
}

@Composable
private fun DatasetSummaryStat(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    accent: Color = DfThemeColors.textPrimary(),
) {
    Surface(
        modifier = modifier,
        shape = FilingChrome.shapeSmall,
        color = DfThemeColors.surfaceVariant().copy(
            alpha = if (DfThemeColors.isDark()) 0.28f else 0.55f,
        ),
        border = FilingChrome.border(),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                text = label,
                style = AppTypography.labelSmall,
                color = DfThemeColors.textMuted(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = value,
                style = AppTypography.cardTitle,
                fontWeight = FontWeight.Bold,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun DatasetQuickActionsRow(
    onInsights: () -> Unit,
    onMap: () -> Unit,
    modifier: Modifier = Modifier,
    onExport: (() -> Unit)? = null,
) {
    val reveal = rememberDfReveal(index = 2)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .dfReveal(reveal),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.cardGap),
    ) {
        DatasetQuickActionButton(
            label = "تحلیل",
            icon = DfIcons.BarChart,
            tint = DfThemeColors.primary(),
            background = DfThemeColors.primaryContainer(),
            onClick = onInsights,
            modifier = Modifier.weight(1f),
        )
        DatasetQuickActionButton(
            label = "نقشه",
            icon = DfIcons.Map,
            tint = DfThemeColors.info(),
            background = DfThemeColors.infoContainer(),
            onClick = onMap,
            modifier = Modifier.weight(1f),
        )
        if (onExport != null) {
            DatasetQuickActionButton(
                label = "خروجی",
                icon = DfIcons.Download,
                tint = DfThemeColors.success(),
                background = DfThemeColors.successContainer(),
                onClick = onExport,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun DatasetQuickActionButton(
    label: String,
    icon: ImageVector,
    tint: Color,
    background: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressScale = rememberDfPressScale(interaction)
    Surface(
        onClick = onClick,
        modifier = modifier.graphicsLayer {
            scaleX = pressScale
            scaleY = pressScale
        },
        shape = FilingChrome.shapeSmall,
        color = FilingChrome.surface(),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.22f)),
        shadowElevation = FilingChrome.elevation,
        interactionSource = interaction,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = DfComponentSpec.MinTouchTargetDp.dp)
                .padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = AppShapes.Chip,
                color = background.copy(alpha = if (DfThemeColors.isDark()) 0.28f else 0.7f),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier
                        .padding(6.dp)
                        .size(15.dp),
                )
            }
            Text(
                text = label,
                style = AppTypography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = tint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun DatasetSummaryCardPreview() {
    DivarFilingTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            DatasetSummaryCard(
                dataset = DatasetDto(
                    id = "1",
                    name = "فایل ونک",
                    itemCount = 248,
                    city = "تهران",
                    district = "ونک",
                    transactionType = "فروش",
                    category = "آپارتمان",
                    updatedAt = "2026-03-23T10:00:00Z",
                    genuinePersonalCount = 42,
                    disguisedConsultantCount = 18,
                ),
                filteredCount = 120,
            )
            DatasetQuickActionsRow(onInsights = {}, onMap = {}, onExport = {})
        }
    }
}
