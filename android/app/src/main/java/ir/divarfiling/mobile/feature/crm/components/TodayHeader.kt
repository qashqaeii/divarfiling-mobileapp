package ir.divarfiling.mobile.feature.crm.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.*
import ir.divarfiling.mobile.feature.filing.components.FilingChrome

@Composable
fun TodayHeader(onBack: (() -> Unit)? = null, modifier: Modifier = Modifier) {
    Surface(modifier.fillMaxWidth().padding(horizontal = AppSpacing.screenHorizontal), shape = FilingChrome.shapeSmall,
        color = FilingChrome.surface(), border = FilingChrome.border(), shadowElevation = 0.dp) {
        Row(Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            if(onBack != null) IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) { Icon(DfIcons.ChevronLeft, "بازگشت", tint = DfThemeColors.textSecondary()) }
            else Icon(DfIcons.ListTodo, null, tint = DfThemeColors.primary(), modifier = Modifier.size(22.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("کارهای امروز", style = AppTypography.sectionTitle, fontWeight = FontWeight.Bold)
                Text(DateUtils.todayJalaliLabel(), style = AppTypography.meta, color = DfThemeColors.textSecondary())
            }
        }
    }
}
