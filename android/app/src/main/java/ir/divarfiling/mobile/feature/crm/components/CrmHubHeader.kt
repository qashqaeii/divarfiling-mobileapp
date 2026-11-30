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
fun CrmHubHeader(userName: String, modifier: Modifier = Modifier, onBack: (() -> Unit)? = null) {
    Surface(modifier.fillMaxWidth().padding(horizontal = AppSpacing.screenHorizontal).padding(top = AppSpacing.xs),
        shape = FilingChrome.shape, color = FilingChrome.surface(), border = FilingChrome.border(), shadowElevation = 0.dp) {
        Row(Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if(onBack != null) IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                Icon(DfIcons.ChevronLeft, "بازگشت", tint = DfThemeColors.textSecondary())
            } else Icon(DfIcons.Users, null, tint = DfThemeColors.primary(), modifier = Modifier.size(22.dp))
            Column(Modifier.weight(1f)) {
                Text("میزکار CRM", style = AppTypography.sectionTitle, fontWeight = FontWeight.Bold)
                Text("مدیریت مشتری و ملک", style = AppTypography.meta, color = DfThemeColors.textSecondary())
            }
        }
    }
}
