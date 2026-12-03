package ir.divarfiling.mobile.feature.team

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.*
import ir.divarfiling.mobile.core.design.components.DfSoftChip

@Composable
internal fun AgencyCabinetRail(
    state: AgencySpaceListUiState,
    onSelect: (Long?) -> Unit,
    onCreate: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var menuOpen by remember { mutableStateOf(false) }
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = DfThemeColors.surface(),
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(DfIcons.Folder, contentDescription = null, tint = DfThemeColors.primary(), modifier = Modifier.size(20.dp))
                Text("زونکن‌های آژانس", modifier = Modifier.weight(1f), style = AppTypography.labelLarge,
                    color = DfThemeColors.textPrimary(), fontWeight = FontWeight.Bold)
                if (state.canManageCabinets && !state.bulkSubmitting) {
                    if (state.cabinetId != null) {
                        Box {
                            IconButton(onClick = { menuOpen = true }, modifier = Modifier.size(40.dp)) {
                                Text("⋯", color = DfThemeColors.textPrimary(), style = AppTypography.cardTitle)
                            }
                            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                                DropdownMenuItem(text = { Text("تغییر نام زونکن") }, onClick = { menuOpen = false; onRename() })
                                DropdownMenuItem(text = { Text("حذف زونکن", color = DfThemeColors.error()) }, onClick = { menuOpen = false; onDelete() })
                            }
                        }
                    }
                    DfSoftChip(text = "+ جدید", selected = false, onClick = onCreate)
                }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    AgencyCabinetTile("همه فایل‌ها", "فضای مشترک", state.cabinetId == null,
                        onClick = { onSelect(null) }, all = true)
                }
                items(state.cabinets, key = { it.id }) { cabinet ->
                    AgencyCabinetTile(cabinet.name, DateUtils.toPersianDigits(cabinet.visibleCount.toString()) + " فایل",
                        selected = state.cabinetId == cabinet.id, onClick = { onSelect(cabinet.id) })
                }
            }
            state.cabinetError?.let { Text(it, style = AppTypography.labelSmall, color = DfThemeColors.error()) }
        }
    }
}

@Composable
internal fun AgencyCabinetTile(
    name: String,
    detail: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier.width(144.dp),
    all: Boolean = false,
) {
    val accent = DfThemeColors.primary()
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        color = if (selected) DfThemeColors.primaryContainer() else DfThemeColors.surface(),
        shape = RoundedCornerShape(11.dp),
        border = BorderStroke(1.dp, if (selected) accent else DfThemeColors.outlineSubtle()),
    ) {
        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(if (all) DfIcons.Layers else DfIcons.Folder, contentDescription = null,
                tint = accent, modifier = Modifier.size(22.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(name, style = AppTypography.labelLarge, fontWeight = FontWeight.SemiBold,
                    color = if (selected) accent else DfThemeColors.textPrimary(), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(detail, style = AppTypography.labelSmall, color = DfThemeColors.textSecondary(),
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}
