package ir.divarfiling.mobile.feature.crm.components

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfColors
import ir.divarfiling.mobile.core.design.DfThemeColors
import androidx.compose.foundation.BorderStroke
import ir.divarfiling.mobile.core.network.DealPipelineColumnDto

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DealsPipelineBar(
    columns: List<DealPipelineColumnDto>,
    selectedStage: String?,
    onStageClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    definitions: List<ir.divarfiling.mobile.core.network.DealStageDefDto> = emptyList(),
) {
    if (columns.isEmpty()) return
    val visible = columns.filter { it.count > 0 }
    val total = visible.sumOf { it.count }.coerceAtLeast(1)
    Surface(
        modifier = modifier.fillMaxWidth()
            .padding(horizontal = AppSpacing.screenHorizontal),
        shape = AppShapes.Hero,
        color = DfThemeColors.surface(),
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
        shadowElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(AppSpacing.md),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        "نمای کلی قیف فروش",
                        style = AppTypography.cardTitle,
                        fontWeight = FontWeight.Bold,
                        color = DfThemeColors.textPrimary(),
                    )
                    Text(
                        "برای نمایش معاملات هر مرحله، روی آن بزنید",
                        style = AppTypography.labelSmall,
                        color = DfThemeColors.textMuted(),
                    )
                }
                Surface(
                    shape = AppShapes.Chip,
                    color = DfThemeColors.primaryContainer(),
                ) {
                    Text(
                        "${ir.divarfiling.mobile.core.design.DateUtils.toPersianDigits(total.toString())} معامله",
                        modifier = Modifier.padding(horizontal = AppSpacing.sm, vertical = AppSpacing.xs),
                        style = AppTypography.labelSmall,
                        color = DfThemeColors.primary(),
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().height(10.dp)
                    .clip(RoundedCornerShape(100.dp))
                    .background(DfThemeColors.surfaceVariant()),
            ) {
                visible.forEach { column ->
                    Box(
                        modifier = Modifier.weight(column.count.toFloat())
                            .height(10.dp)
                            .background(columnStageColor(column, definitions)),
                    )
                }
            }
            if (visible.isEmpty()) {
                Text(
                    "هنوز معامله‌ای در مراحل فروش نیست",
                    style = AppTypography.labelSmall,
                    color = DfThemeColors.textMuted(),
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                ) {
                    visible.forEach { column ->
                        val selected = column.stage == selectedStage
                        val color = columnStageColor(column, definitions)
                        Surface(
                            onClick = { onStageClick(column.stage) },
                            shape = AppShapes.Chip,
                            color = if (selected) color.copy(alpha = 0.13f)
                                else DfThemeColors.surfaceVariant().copy(alpha = 0.45f),
                            border = BorderStroke(
                                1.dp,
                                if (selected) color.copy(alpha = 0.42f)
                                else DfThemeColors.outlineSubtle(),
                            ),
                        ) {
                            Row(
                                modifier = Modifier.padding(
                                    horizontal = AppSpacing.sm, vertical = AppSpacing.xs,
                                ),
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier.size(8.dp).clip(CircleShape).background(color),
                                )
                                Text(
                                    column.stage + " · " +
                                        ir.divarfiling.mobile.core.design.DateUtils.toPersianDigits(
                                            column.count.toString()
                                        ),
                                    style = AppTypography.labelSmall,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) color else DfThemeColors.textSecondary(),
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun columnStageColor(
    column: DealPipelineColumnDto,
    definitions: List<ir.divarfiling.mobile.core.network.DealStageDefDto>,
): Color {
    column.color?.takeIf { it.isNotBlank() }?.let { return DealUiUtils.hexColor(it) }
    DealUiUtils.defFor(column.stage, definitions)?.let { return DealUiUtils.hexColor(it.color) }
    return stageColor(column.stage)
}

private fun stageColor(stage: String): Color = when {
    stage.contains("از دست") || stage.contains("سرد") -> DfColors.OverdueAccent
    stage.contains("بسته") -> DfColors.Green
    stage.contains("قرارداد") || stage.contains("پیش") -> DfColors.Pink
    stage.contains("بازدید") -> DfColors.Blue
    stage.contains("مذاکره") -> DfColors.Amber
    stage == "سرنخ" -> DfColors.OnInfo
    else -> DfColors.Purple
}
