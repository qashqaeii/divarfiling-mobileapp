package ir.divarfiling.mobile.core.design.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.DfIcons

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DfContextHelp(title: String, sections: List<Pair<String, String>>) {
    if (sections.isEmpty()) return
    var open by rememberSaveable(title) { mutableStateOf(false) }
    IconButton(onClick = { open = true }) {
        Icon(DfIcons.Info, contentDescription = "راهنمای $title")
    }
    if (open) DfModalBottomSheet(onDismissRequest = { open = false }) {
        DfSheetScaffold(title = "راهنمای $title", onClose = { open = false }, compactContent = true) {
            sections.forEachIndexed { index, (heading, body) ->
                if (index > 0) HorizontalDivider(color = DfThemeColors.outlineSubtle())
                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                    Text(heading, style = AppTypography.sectionTitle, color = DfThemeColors.textPrimary())
                    Text(body, style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary())
                }
            }
        }
    }
}
