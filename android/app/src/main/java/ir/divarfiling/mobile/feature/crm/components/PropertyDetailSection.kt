package ir.divarfiling.mobile.feature.crm.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors

/** One quiet, theme-aware disclosure pattern for the lower property dossier. */
@Composable
internal fun PropertyDetailSection(
    title: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    summary: String? = null,
    identity: Any = title,
    initiallyExpanded: Boolean = false,
    showSummaryWhenExpanded: Boolean = true,
    folderAccent: Boolean = false,
    content: @Composable () -> Unit,
) {
    var expanded by rememberSaveable(identity, title) { mutableStateOf(initiallyExpanded) }
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = AppShapes.Card,
        color = DfThemeColors.surface(),
        border = BorderStroke(1.dp, DfThemeColors.cardOutline()),
        tonalElevation = 0.dp,
    ) {
        Column {
            Surface(
                onClick = { expanded = !expanded },
                modifier = Modifier.fillMaxWidth().semantics {
                    stateDescription = if (expanded) "باز" else "بسته"
                },
                color = Color.Transparent,
                shape = AppShapes.Card,
            ) {
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(icon, contentDescription = null,
                        tint = if (folderAccent) DfThemeColors.warning() else DfThemeColors.textSecondary(),
                        modifier = Modifier.size(20.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(title, style = AppTypography.cardTitle, fontWeight = FontWeight.SemiBold,
                            color = DfThemeColors.textPrimary())
                        summary?.takeIf { it.isNotBlank() && (!expanded || showSummaryWhenExpanded) }?.let {
                            Text(it, style = AppTypography.labelSmall, color = DfThemeColors.textSecondary(),
                                maxLines = if (expanded) 3 else 2, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    Icon(if (expanded) DfIcons.ChevronUp else DfIcons.ChevronDown,
                        contentDescription = null, tint = DfThemeColors.textMuted(),
                        modifier = Modifier.size(18.dp))
                }
            }
            if (expanded) {
                HorizontalDivider(Modifier.padding(horizontal = 12.dp), color = DfThemeColors.outlineSubtle())
                Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    content()
                }
            }
        }
    }
}

/** Compact secondary action: 48dp touch area, no decorative icon container. */
@Composable
internal fun PropertyDetailActionRow(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fillMaxWidth(),
        shape = AppShapes.CardSmall,
        color = DfThemeColors.surfaceVariant().copy(alpha = 0.45f),
    ) {
        Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(icon, null, tint = if (enabled) DfThemeColors.primary() else DfThemeColors.textMuted(),
                modifier = Modifier.size(18.dp))
            Text(label, Modifier.weight(1f), style = AppTypography.labelLarge,
                color = if (enabled) DfThemeColors.textPrimary() else DfThemeColors.textMuted())
            Icon(DfIcons.ChevronLeft, null, tint = DfThemeColors.textMuted(), modifier = Modifier.size(16.dp))
        }
    }
}

/** Property-specific AI panel, retaining the complete response and existing actions. */
@Composable
internal fun PropertyCompactAiSummary(
    title: String,
    summary: String,
    isLoading: Boolean,
    isFallback: Boolean,
    modelLabel: String?,
    highlights: List<String>,
    negotiationTip: String,
    emptyHint: String,
    onGenerate: () -> Unit,
    onCopy: () -> Unit,
    onOpenAssistant: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val model = modelLabel?.takeIf { it.isNotBlank() }
        ?: if (isFallback && summary.isNotBlank()) "مدل داخلی" else null
    val status = when {
        isLoading -> "در حال تولید خلاصه…"
        summary.isBlank() -> "هنوز خلاصه‌ای ساخته نشده"
        else -> listOfNotNull("خلاصه آماده است", model).joinToString(" · ")
    }
    PropertyDetailSection(title, DfIcons.Sparkles, modifier, summary = status) {
        when {
            isLoading -> {
                androidx.compose.material3.LinearProgressIndicator(Modifier.fillMaxWidth())
                Text("در حال تولید خلاصه هوشمند…", style = AppTypography.labelSmall,
                    color = DfThemeColors.textSecondary())
            }
            summary.isBlank() -> {
                Text(emptyHint, style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary())
                ir.divarfiling.mobile.core.design.components.DfFeatureAction(
                    "تولید خلاصه هوشمند", onGenerate, Modifier.fillMaxWidth(), icon = DfIcons.Sparkles)
            }
            else -> {
                summary.lines().map { it.trim() }.filter { it.isNotBlank() }.forEachIndexed { index, line ->
                    Text(line, style = if (index == 0) AppTypography.labelLarge else AppTypography.bodyDescription,
                        color = DfThemeColors.textPrimary(),
                        fontWeight = if (index == 0) FontWeight.SemiBold else FontWeight.Normal)
                }
                if (highlights.isNotEmpty()) {
                    HorizontalDivider(color = DfThemeColors.outlineSubtle())
                    Text("نکات کلیدی", style = AppTypography.labelLarge, fontWeight = FontWeight.SemiBold,
                        color = DfThemeColors.textPrimary())
                    highlights.forEach { value ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.Top) {
                            Icon(DfIcons.Check, null, tint = DfThemeColors.primary(), modifier = Modifier.size(16.dp))
                            Text(value, style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary(),
                                modifier = Modifier.weight(1f))
                        }
                    }
                }
                if (negotiationTip.isNotBlank()) {
                    HorizontalDivider(color = DfThemeColors.outlineSubtle())
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.Top) {
                        Icon(DfIcons.Lightbulb, null, tint = if (isFallback) DfThemeColors.warning() else DfThemeColors.primary(),
                            modifier = Modifier.size(18.dp))
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("نکته مذاکره", style = AppTypography.labelLarge, fontWeight = FontWeight.SemiBold,
                                color = DfThemeColors.textPrimary())
                            Text(negotiationTip, style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary())
                        }
                    }
                }
                PropertyDetailActionRow("کپی خلاصه", DfIcons.Copy, onCopy)
                PropertyDetailActionRow("تولید مجدد", DfIcons.RefreshCw, onGenerate)
                PropertyDetailActionRow("دستیار", DfIcons.Sparkles, onOpenAssistant)
            }
        }
    }
}
