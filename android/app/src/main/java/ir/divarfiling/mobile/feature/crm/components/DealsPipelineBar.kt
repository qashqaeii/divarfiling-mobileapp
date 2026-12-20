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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.ExperimentalMaterial3Api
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
import ir.divarfiling.mobile.core.design.DfThemeColors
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
    val total = columns.sumOf { it.count }
    if (columns.isEmpty() && selectedStage == null) return
    Column(modifier.fillMaxWidth().padding(horizontal = AppSpacing.screenHorizontal)) {
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            if (onClearStage != null) PipelineChip(
                label = if (columns.isEmpty()) "همه" else "همه ${DateUtils.toPersianDigits(total.toString())}",
                active = selectedStage == null, onClick = onClearStage)
            columns.forEach { column ->
                PipelineChip(column.stage + " " + DateUtils.toPersianDigits(column.count.toString()),
                    selectedStage == column.stage) { onStageClick(column.stage) }
            }
            if (selectedStage != null && columns.none { it.stage == selectedStage }) {
                PipelineChip(selectedStage, true) { onStageClick(selectedStage) }
            }
        }
        androidx.compose.material3.HorizontalDivider(color = DfThemeColors.outlineSubtle())
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PipelineChip(label: String, active: Boolean, onClick: () -> Unit) {
    Surface(onClick = onClick, modifier = Modifier.semantics { selected = active },
        color = Color.Transparent) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.heightIn(min = 46.dp).padding(horizontal = 10.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center) {
                Text(label, style = AppTypography.labelLarge,
                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (active) DfThemeColors.primary() else DfThemeColors.textSecondary())
            }
            Box(Modifier.height(2.dp).width(28.dp).background(
                if (active) DfThemeColors.primary() else Color.Transparent))
        }
    }
}
