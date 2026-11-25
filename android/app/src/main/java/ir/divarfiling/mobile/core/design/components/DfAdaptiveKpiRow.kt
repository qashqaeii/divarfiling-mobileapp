package ir.divarfiling.mobile.core.design.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppSpacing

/** Keep KPI text readable instead of squeezing three or four cards into a narrow viewport. */
internal fun adaptiveKpiColumns(widthDp: Float, fontScale: Float, preferredColumns: Int): Int {
    val effectiveWidth = widthDp / fontScale.coerceAtLeast(1f)
    return when {
        effectiveWidth < 220f -> 1
        effectiveWidth < 300f -> 2
        effectiveWidth < 420f -> 3
        else -> preferredColumns
    }.coerceIn(1, preferredColumns.coerceAtLeast(1))
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DfAdaptiveKpiRow(
    modifier: Modifier = Modifier,
    preferredColumns: Int = 3,
    content: @Composable FlowRowScope.() -> Unit,
) {
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val columns = adaptiveKpiColumns(maxWidth.value, LocalDensity.current.fontScale, preferredColumns)
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            maxItemsInEachRow = columns,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.cardGap),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.cardGap),
            content = content,
        )
    }
}
