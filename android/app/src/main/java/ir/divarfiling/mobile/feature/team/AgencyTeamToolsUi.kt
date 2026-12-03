package ir.divarfiling.mobile.feature.team

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors

@Composable
internal fun AgencyTeamToolsRail(onMatches: () -> Unit, onUrgent: () -> Unit, onCollaboration: () -> Unit,
    modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
        Text("ابزارهای تیم", style = AppTypography.labelLarge, fontWeight = FontWeight.SemiBold)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            AgencyToolTile(DfIcons.Sparkles,"تطبیق هوشمند",onMatches,Modifier.weight(1f))
            AgencyToolTile(DfIcons.Clock,"نیاز فوری",onUrgent,Modifier.weight(1f))
            AgencyToolTile(DfIcons.Users,"همکاری‌ها",onCollaboration,Modifier.weight(1f))
        }
    }
}

@Composable
private fun AgencyToolTile(icon: ImageVector,title: String,onClick: () -> Unit,modifier: Modifier) {
    Surface(onClick = onClick, modifier = modifier.heightIn(min = 88.dp), shape = AppShapes.CardSmall,
        color = DfThemeColors.surface(),border = BorderStroke(1.dp,DfThemeColors.outlineSubtle())) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Surface(shape = AppShapes.CardSmall,color = DfThemeColors.primaryContainer()) {
                Box(Modifier.size(34.dp),contentAlignment = Alignment.Center) {
                    Icon(icon,null,tint = DfThemeColors.primary(),modifier = Modifier.size(19.dp))
                }
            }
            Text(title,style = AppTypography.labelSmall,fontWeight = FontWeight.SemiBold,textAlign = TextAlign.Center)
        }
    }
}

@Composable
internal fun AgencyToolEmpty(icon: ImageVector,title: String,description: String) {
    Surface(modifier = Modifier.fillMaxWidth(),shape = AppShapes.CardSmall,color = DfThemeColors.surface(),
        border = BorderStroke(1.dp,DfThemeColors.outlineSubtle())) {
        Column(Modifier.fillMaxWidth().padding(20.dp),horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Surface(shape = AppShapes.CardSmall,color = DfThemeColors.primaryContainer()) {
                Box(Modifier.size(42.dp),contentAlignment = Alignment.Center) {
                    Icon(icon,null,tint = DfThemeColors.primary(),modifier = Modifier.size(22.dp))
                }
            }
            Text(title,style = AppTypography.cardTitle,fontWeight = FontWeight.SemiBold,textAlign = TextAlign.Center)
            Text(description,style = AppTypography.labelSmall,color = DfThemeColors.textSecondary(),textAlign = TextAlign.Center)
        }
    }
}

@Composable
internal fun AgencyToolFact(label: String,value: String) {
    Row(Modifier.fillMaxWidth(),horizontalArrangement = Arrangement.spacedBy(8.dp),verticalAlignment = Alignment.CenterVertically) {
        Text(label,style = AppTypography.labelSmall,color = DfThemeColors.textMuted(),modifier = Modifier.weight(1f))
        Text(value,style = AppTypography.labelLarge,fontWeight = FontWeight.Medium,textAlign = TextAlign.End,modifier = Modifier.weight(1.5f))
    }
}

@Composable
internal fun AgencyToolIcon(icon: ImageVector) {
    Surface(shape = AppShapes.CardSmall, color = DfThemeColors.primaryContainer()) {
        Box(Modifier.size(32.dp), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = DfThemeColors.primary(), modifier = Modifier.size(18.dp))
        }
    }
}
