package ir.divarfiling.mobile.feature.crm.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.*

@Composable
fun PropertiesHeader(
    onOrganizerClick: () -> Unit,
    organizerActive: Boolean,
    onMenuClick: () -> Unit,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    onAddClick: (() -> Unit)? = null,
    summary: String? = null,
    onExpandControls: (() -> Unit)? = null,
    smartEntry: (@Composable () -> Unit)? = null,
    onMapClick: (() -> Unit)? = null,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = DfThemeColors.surface(),
        shadowElevation = 0.dp,
    ) {
        ir.divarfiling.mobile.core.design.components.DfCompactHeaderRow {
            if (onBack != null) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                    Icon(DfIcons.ChevronLeft, contentDescription = "بازگشت",
                        tint = DfThemeColors.textSecondary(), modifier = Modifier.size(20.dp))
                }
            } else {
                Icon(DfIcons.Building, contentDescription = null,
                    tint = DfThemeColors.primary(), modifier = Modifier.size(22.dp))
            }
            Column(
                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    .then(if (onExpandControls != null) Modifier.clickable(
                        onClickLabel = "نمایش جستجو و فیلترها",
                        onClick = onExpandControls,
                    ) else Modifier),
                verticalArrangement = Arrangement.Center,
            ) {
                Text("املاک من", style = AppTypography.sectionTitle,
                    fontWeight = FontWeight.Bold, color = DfThemeColors.textPrimary(),
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (summary != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = summary,
                            modifier = Modifier.weight(1f, fill = false),
                            style = AppTypography.labelSmall,
                            color = if (onExpandControls != null) DfThemeColors.primary() else DfThemeColors.textSecondary(),
                            maxLines = 1, overflow = TextOverflow.Ellipsis,
                        )
                        if (onExpandControls != null) {
                            Icon(DfIcons.ChevronDown, contentDescription = null,
                                tint = DfThemeColors.primary(), modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }
            if (onAddClick != null) {
                IconButton(onClick = onAddClick) {
                    Icon(DfIcons.Plus, "ملک جدید", Modifier.size(22.dp), tint = DfThemeColors.primary())
                }
            }
            smartEntry?.invoke()
            IconButton(onClick = onOrganizerClick) {
                Icon(DfIcons.Archive, "کمد و زونکن", Modifier.size(20.dp),
                    tint = if (organizerActive) DfThemeColors.primary() else DfThemeColors.textSecondary())
            }
            if (onMapClick != null) {
                IconButton(onClick = onMapClick, modifier = Modifier.size(44.dp)) {
                    Icon(DfIcons.Map, "نقشه املاک من", Modifier.size(20.dp), tint = DfThemeColors.textSecondary())
                }
            }
            IconButton(onClick = onMenuClick) {
                Icon(DfIcons.MoreVertical, "ابزارهای املاک من", Modifier.size(20.dp), tint = DfThemeColors.textSecondary())
            }
        }
    }
}
