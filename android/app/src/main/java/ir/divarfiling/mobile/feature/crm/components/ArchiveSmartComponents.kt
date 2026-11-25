package ir.divarfiling.mobile.feature.crm.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import ir.divarfiling.mobile.core.design.components.DfMaterialTextButton as TextButton
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfJalaliDateField
import ir.divarfiling.mobile.core.design.components.DfSheetActions
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold
import ir.divarfiling.mobile.core.design.components.DfSheetSection
import ir.divarfiling.mobile.core.network.ArchiveKpiDto
import ir.divarfiling.mobile.feature.filing.components.FilingChrome

@Composable
fun ArchiveSmartKpiGrid(
    kpi: ArchiveKpiDto,
    selectedFilter: ArchiveDueFilter,
    onFilterSelect: (ArchiveDueFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    val items = listOf(
        ArchiveDueFilter.PAST to kpi.archivePastDue,
        ArchiveDueFilter.TODAY to kpi.archiveDueToday,
        ArchiveDueFilter.WEEK to kpi.archiveDueWeek,
        ArchiveDueFilter.ALL to kpi.archiveTotal,
    )
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = AppSpacing.screenHorizontal),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items.chunked(2).first().forEach { (filter, count) ->
                ArchiveKpiTile(
                    label = filter.shortLabel,
                    count = count,
                    tint = archiveDueKpiTint(filter),
                    selected = selectedFilter == filter,
                    onClick = { onFilterSelect(filter) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items.drop(2).forEach { (filter, count) ->
                ArchiveKpiTile(
                    label = filter.shortLabel,
                    count = count,
                    tint = archiveDueKpiTint(filter),
                    selected = selectedFilter == filter,
                    onClick = { onFilterSelect(filter) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ArchiveKpiTile(
    label: String,
    count: Int,
    tint: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(58.dp),
        shape = FilingChrome.shapeSmall,
        color = if (selected) tint.copy(alpha = 0.12f) else DfThemeColors.surface(),
        border = BorderStroke(
            0.7.dp,
            if (selected) tint.copy(alpha = 0.45f) else DfThemeColors.outlineSubtle().copy(alpha = 0.35f),
        ),
        shadowElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = label,
                style = AppTypography.labelSmall,
                color = if (selected) tint else DfThemeColors.textMuted(),
                maxLines = 1,
            )
            Text(
                text = DateUtils.toPersianDigits(count.toString()),
                style = AppTypography.cardTitle,
                fontWeight = FontWeight.Bold,
                color = if (selected) tint else DfThemeColors.textPrimary(),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArchiveDueFilterStrip(
    selectedFilter: ArchiveDueFilter,
    onFilterSelect: (ArchiveDueFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    val filters = listOf(
        ArchiveDueFilter.ALL,
        ArchiveDueFilter.PAST,
        ArchiveDueFilter.TODAY,
        ArchiveDueFilter.WEEK,
        ArchiveDueFilter.MONTH,
        ArchiveDueFilter.LATER,
        ArchiveDueFilter.NONE,
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = AppSpacing.screenHorizontal),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        filters.forEach { filter ->
            val tint = archiveDueColorForFilter(filter)
            val active = selectedFilter == filter
            Surface(
                onClick = { onFilterSelect(filter) },
                shape = FilingChrome.shapeSmall,
                color = if (active) tint.copy(alpha = 0.14f) else DfThemeColors.surfaceVariant().copy(alpha = 0.45f),
                border = BorderStroke(
                    0.6.dp,
                    if (active) tint.copy(alpha = 0.5f) else Color.Transparent,
                ),
                shadowElevation = 0.dp,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (filter != ArchiveDueFilter.ALL) {
                        Surface(
                            modifier = Modifier.size(6.dp),
                            shape = androidx.compose.foundation.shape.CircleShape,
                            color = tint,
                        ) {}
                    }
                    Text(
                        text = filter.shortLabel,
                        style = AppTypography.labelSmall,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        color = if (active) tint else DfThemeColors.textSecondary(),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArchiveReactivationDueSheet(
    title: String,
    subtitle: String,
    reactivationDueJalali: String,
    isSubmitting: Boolean,
    onDueChange: (String) -> Unit,
    onSave: () -> Unit,
    onClear: () -> Unit,
    onDismiss: () -> Unit,
) {
    DfSheetScaffold(
        title = title,
        subtitle = subtitle,
        sectionLabel = "بایگانی هوشمند",
        icon = DfIcons.Calendar,
        iconContainerColor = DfThemeColors.primaryContainer(),
        iconTint = DfThemeColors.primary(),
        onClose = { if (!isSubmitting) onDismiss() },
        bodyHeightFraction = 0.52f,
        footer = {
            DfSheetActions(
                primaryText = if (isSubmitting) "در حال ذخیره…" else "ذخیره سررسید",
                onPrimary = onSave,
                primaryEnabled = !isSubmitting,
                isSubmitting = isSubmitting,
                secondaryText = "انصراف",
                onSecondary = { if (!isSubmitting) onDismiss() },
            )
        },
    ) {
        DfSheetSection(
            title = "تاریخ بازبینی",
            subtitle = "یادآور ۳ روز قبل و روز سررسید توسط سرور تنظیم می‌شود",
        ) {
            DfJalaliDateField(
                value = reactivationDueJalali,
                onValueChange = onDueChange,
                label = "سررسید بازبینی",
                placeholder = "تقویم شمسی",
                enabled = !isSubmitting,
            )
            TextButton(
                onClick = onClear,
                enabled = !isSubmitting,
            ) {
                Text(
                    text = "حذف سررسید",
                    style = AppTypography.labelLarge,
                    color = DfThemeColors.error(),
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}