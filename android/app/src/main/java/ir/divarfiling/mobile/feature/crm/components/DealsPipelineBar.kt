package ir.divarfiling.mobile.feature.crm.components

import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import ir.divarfiling.mobile.core.design.DateUtils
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
    onClearStage: (() -> Unit)? = null,
) {
    val visible = columns.filter { it.count > 0 }
    val total = columns.sumOf { it.count }
    if(columns.isEmpty() && selectedStage == null) return
    Column(modifier.fillMaxWidth().padding(horizontal = AppSpacing.screenHorizontal), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            if(onClearStage != null) PipelineChip(if(columns.isEmpty()) "همه" else "همه · ${DateUtils.toPersianDigits(total.toString())}", selectedStage == null, DfThemeColors.primary(), onClearStage)
            columns.forEach { column ->
                PipelineChip(column.stage + " · " + DateUtils.toPersianDigits(column.count.toString()), selectedStage == column.stage,
                    columnStageColor(column, definitions)) { onStageClick(column.stage) }
            }
            if(selectedStage != null && columns.none { it.stage == selectedStage }) PipelineChip(selectedStage, true, DfThemeColors.primary()) { onStageClick(selectedStage) }
        }
        if(total > 0) Row(Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(100.dp)).background(DfThemeColors.surfaceVariant())) {
            visible.forEach { column -> Box(Modifier.weight(column.count.toFloat()).height(4.dp).background(columnStageColor(column, definitions))) }
        }
    }
}
@Composable
private fun PipelineChip(label: String, active: Boolean, accent: Color, onClick: () -> Unit) {
    Surface(onClick = onClick, modifier = Modifier.heightIn(min = 48.dp).semantics { selected = active },
        shape = AppShapes.CardSmall, color = if (active) DfThemeColors.primaryContainer() else Color.Transparent) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.heightIn(min = 45.dp).padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(7.dp).clip(CircleShape).background(accent))
                Text(label, style = AppTypography.labelLarge,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                    color = if (active) DfThemeColors.onPrimaryContainer() else DfThemeColors.textSecondary())
            }
            if (active) Box(Modifier.height(3.dp).width(24.dp).clip(CircleShape).background(DfThemeColors.primary()))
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
