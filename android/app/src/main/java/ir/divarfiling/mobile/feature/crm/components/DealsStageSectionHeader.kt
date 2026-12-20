package ir.divarfiling.mobile.feature.crm.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.network.DealStageDefDto

/** Flat section separator; counts describe loaded, visible deals. */
@Composable
fun DealsStageSectionHeader(
    stage: String,
    count: Int,
    definitions: List<DealStageDefDto> = emptyList(),
    modifier: Modifier = Modifier,
) {
    val def = DealUiUtils.defFor(stage, definitions)
    val accent = DealUiUtils.dealStageColors(stage, def).first
    Row(modifier.fillMaxWidth().padding(top = AppSpacing.xs, bottom = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(DealUiUtils.stageIcon(stage, def), null, tint = accent, modifier = Modifier.size(18.dp))
        Text(stage, modifier = Modifier.weight(1f), style = AppTypography.labelLarge,
            fontWeight = FontWeight.Bold, color = DfThemeColors.textPrimary())
        Text(DateUtils.toPersianDigits(count.toString()) + " معامله", style = AppTypography.labelSmall,
            color = DfThemeColors.textSecondary())
    }
}
