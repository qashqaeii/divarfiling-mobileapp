package ir.divarfiling.mobile.core.design.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.platform.LocalDensity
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
import ir.divarfiling.mobile.core.design.*

@Composable
fun DfDetailSectionSelector(sections: List<Pair<String, String>>, selectedKey: String, onSelect: (String) -> Unit, modifier: Modifier = Modifier) {
    if (sections.isEmpty()) return
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val columns = if (maxWidth.value / LocalDensity.current.fontScale.coerceAtLeast(1f) >= 280f) sections.size.coerceAtMost(4) else 2
        Column(Modifier.fillMaxWidth().selectableGroup(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            sections.chunked(columns).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    row.forEach { (key, label) ->
                        val active = key == selectedKey
                        Surface(onClick = { if (!active) onSelect(key) }, modifier = Modifier.weight(1f).semantics { role = Role.Tab; selected = active },
                            shape = AppShapes.CardSmall, color = if(active) DfThemeColors.surfaceVariant() else DfThemeColors.surfaceVariant().copy(alpha = .12f)) {
                            Box(Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(horizontal = 2.dp, vertical = 6.dp), contentAlignment = Alignment.Center) {
                                Text(label, style = AppTypography.labelSmall, fontWeight = if(active) FontWeight.Bold else FontWeight.Medium,
                                    color = if(active) DfThemeColors.textPrimary() else DfThemeColors.textSecondary(), textAlign = TextAlign.Center)
                            }
                        }
                    }
                    repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}
