package ir.divarfiling.mobile.feature.crm.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import androidx.compose.foundation.BorderStroke
import ir.divarfiling.mobile.core.design.DfComponentSpec
import androidx.compose.foundation.layout.defaultMinSize
import java.text.NumberFormat
import java.util.Locale

data class TodayFilterChip(
    val tab: TodayFilterTab,
    val label: String,
    val count: Int,
    val icon: ImageVector,
)

@Composable
fun TodayFilterTabsRow(
    chips: List<TodayFilterChip>,
    selectedTab: TodayFilterTab,
    onTabSelected: (TodayFilterTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val numberFormat = NumberFormat.getNumberInstance(Locale("fa", "IR"))
    Column(modifier.fillMaxWidth().padding(horizontal = AppSpacing.screenHorizontal), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        chips.chunked(2).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                row.forEach { chip ->
                    val active = chip.tab == selectedTab
                    Surface(onClick = { onTabSelected(chip.tab) }, modifier = Modifier.weight(1f).heightIn(min = 48.dp).semantics { selected = active },
                        shape = AppShapes.CardSmall, color = if(active) DfThemeColors.primaryContainer() else DfThemeColors.surfaceVariant().copy(alpha = .35f),
                        shadowElevation = 0.dp) {
                        Row(Modifier.fillMaxWidth().padding(6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally)) {
                            Text(chip.label, style = AppTypography.labelSmall, color = if(active) DfThemeColors.onPrimaryContainer() else DfThemeColors.textSecondary())
                            Text(numberFormat.format(chip.count), style = AppTypography.labelLarge, fontWeight = FontWeight.Bold, color = if(active) DfThemeColors.onPrimaryContainer() else DfThemeColors.textPrimary())
                        }
                    }
                }
                repeat(2 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TodayFilterChipItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = AppShapes.Chip,
        color = if (selected) DfThemeColors.primaryContainer() else DfThemeColors.surfaceVariant(),
        border = BorderStroke(
            1.dp,
            if (selected) DfThemeColors.primary().copy(alpha = 0.35f) else DfThemeColors.outlineSubtle(),
        ),
        modifier = Modifier.defaultMinSize(minHeight = DfComponentSpec.MinTouchTargetDp.dp),
        shadowElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) DfThemeColors.primary() else DfThemeColors.textMuted(),
                modifier = Modifier.size(13.dp),
            )
            Text(
                text = label,
                style = AppTypography.labelSmall,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) DfThemeColors.onPrimaryContainer() else DfThemeColors.textSecondary(),
                maxLines = 1,
            )
        }
    }
}
