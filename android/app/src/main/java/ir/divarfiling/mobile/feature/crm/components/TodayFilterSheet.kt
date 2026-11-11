package ir.divarfiling.mobile.feature.crm.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfColors
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.components.DfSheetOptionRow
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold
import java.text.NumberFormat
import java.util.Locale

@Composable
fun TodayFilterSheet(
    chips: List<TodayFilterChip>,
    selectedTab: TodayFilterTab,
    onSelect: (TodayFilterTab) -> Unit,
    onDismiss: () -> Unit,
) {
    val numberFormat = NumberFormat.getNumberInstance(Locale("fa", "IR"))

    DfSheetScaffold(
        title = "فیلتر کارها",
        subtitle = "نمایش کارها بر اساس وضعیت",
        icon = DfIcons.Filter,
        sectionLabel = "میز کار",
        onClose = onDismiss,
        scrollable = true,
    ) {
        chips.forEach { chip ->
            DfSheetOptionRow(
                label = chip.label,
                selected = chip.tab == selectedTab,
                icon = chip.icon,
                trailing = numberFormat.format(chip.count),
                onClick = {
                    onSelect(chip.tab)
                    onDismiss()
                },
            )
        }
        if (selectedTab != TodayFilterTab.All) {
            DfSheetOptionRow(
                label = "نمایش همه کارها",
                selected = false,
                icon = DfIcons.X,
                trailing = "پاک‌کردن فیلتر",
                onClick = {
                    onSelect(TodayFilterTab.All)
                    onDismiss()
                },
            )
        }
    }
}
