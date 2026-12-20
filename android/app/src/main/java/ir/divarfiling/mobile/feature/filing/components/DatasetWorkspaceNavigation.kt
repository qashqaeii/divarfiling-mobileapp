package ir.divarfiling.mobile.feature.filing.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors

enum class DatasetWorkspaceTab { Listings, Insights, Map }

/** Native shared primary destinations; export remains a separate secondary action. */
@Composable
fun DatasetWorkspaceNavigation(
    selected: DatasetWorkspaceTab,
    onListings: () -> Unit,
    onInsights: () -> Unit,
    onMap: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    onExport: (() -> Unit)? = null,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = FilingChrome.shape,
        color = if (compact) androidx.compose.ui.graphics.Color.Transparent else FilingChrome.surface(),
        border = if (compact) null else FilingChrome.border(),
    ) {
        Column(
            Modifier.padding(if(compact) 0.dp else 6.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                DatasetWorkspaceTab.entries.forEach { tab ->
                    val active = tab == selected
                    val (label, icon, action) = when (tab) {
                        DatasetWorkspaceTab.Listings -> Triple("آگهی‌ها", DfIcons.List, onListings)
                        DatasetWorkspaceTab.Insights -> Triple("تحلیل بازار", DfIcons.BarChart, onInsights)
                        DatasetWorkspaceTab.Map -> Triple("نقشه هوشمند", DfIcons.Map, onMap)
                    }
                    val accent = DfThemeColors.textSecondary()
                    Surface(
                        onClick = { if (!active) action() },
                        modifier = Modifier.weight(1f).semantics { this.selected = active; role = Role.Tab },
                        shape = FilingChrome.shapeSmall,
                        color = if (active) DfThemeColors.surfaceVariant() else DfThemeColors.surfaceVariant().copy(alpha = .25f),
                        border = BorderStroke(1.dp, if (active) DfThemeColors.textSecondary().copy(alpha = .45f) else DfThemeColors.cardOutline(false)),
                    ) {
                        if(compact) Row(Modifier.fillMaxWidth().heightIn(min=48.dp).padding(horizontal=3.dp,vertical=4.dp),
                            horizontalArrangement=Arrangement.spacedBy(3.dp,Alignment.CenterHorizontally),verticalAlignment=Alignment.CenterVertically){
                            Icon(icon,null,tint=accent,modifier=Modifier.size(16.dp))
                            Text(if(tab==DatasetWorkspaceTab.Map) "نقشه" else label,style=AppTypography.labelLarge,fontWeight=if(active) FontWeight.Bold else FontWeight.Medium,color=DfThemeColors.textPrimary(),textAlign=TextAlign.Center)
                        } else Column(
                            Modifier.fillMaxWidth().heightIn(min = if (compact) 48.dp else 70.dp)
                                .padding(horizontal = 3.dp, vertical = if (compact) 4.dp else 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Icon(icon, contentDescription = null, tint = accent,
                                modifier = Modifier.size(if (compact) 16.dp else 22.dp))
                            Text(label, style = AppTypography.labelSmall,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                color = DfThemeColors.textPrimary(),
                                textAlign = TextAlign.Center)
                        }
                    }
                }
            }
            if (onExport != null) {
                Surface(
                    onClick = onExport,
                    modifier = Modifier.fillMaxWidth(),
                    shape = FilingChrome.shapeSmall,
                    color = DfThemeColors.surfaceVariant().copy(alpha = 0.35f),
                ) {
                    Row(
                        Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(DfIcons.Download, contentDescription = null, tint = DfThemeColors.textSecondary(), modifier = Modifier.size(18.dp))
                        Text("دریافت خروجی فایل", style = AppTypography.labelLarge, color = DfThemeColors.textPrimary())
                    }
                }
            }
        }
    }
}
