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
import ir.divarfiling.mobile.feature.crm.components.PropertyFilingNavSurface
import ir.divarfiling.mobile.feature.crm.components.ZonkanCompactFolderCard
import ir.divarfiling.mobile.feature.crm.components.ZonkanCompactCreateCard
import ir.divarfiling.mobile.feature.crm.components.FilingNavIconButton
import ir.divarfiling.mobile.feature.crm.components.parseFolderColor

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
    PropertyFilingNavSurface(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(DfIcons.Folder, contentDescription = null, tint = androidx.compose.ui.graphics.Color(0xFFC49B43), modifier = Modifier.size(18.dp))
            Text("زونکن آژانس", modifier = Modifier.weight(1f), style = AppTypography.labelSmall,
                color = DfThemeColors.textSecondary(), fontWeight = FontWeight.Bold)
            if (state.canManageCabinets && !state.bulkSubmitting) {
                if (state.cabinetId != null) {
                    Box {
                        FilingNavIconButton(DfIcons.SlidersHorizontal, "مدیریت زونکن", { menuOpen = true })
                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                            DropdownMenuItem(text = { Text("ویرایش زونکن") }, onClick = { menuOpen = false; onRename() })
                            DropdownMenuItem(text = { Text("حذف زونکن", color = DfThemeColors.error()) }, onClick = { menuOpen = false; onDelete() })
                        }
                    }
                }
                Surface(onClick = onCreate, shape = AppShapes.CardSmall,
                    color = DfThemeColors.primaryContainer(),
                    border = BorderStroke(1.dp, DfThemeColors.primary().copy(alpha = .22f))) {
                    Row(Modifier.heightIn(min = 44.dp).padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Icon(DfIcons.Plus, contentDescription = null, tint = DfThemeColors.primary(), modifier = Modifier.size(16.dp))
                        Text("زونکن جدید", style = AppTypography.labelSmall, fontWeight = FontWeight.Bold, color = DfThemeColors.primary())
                    }
                }
            }
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
            item {
                ZonkanCompactFolderCard("همه", "همه فایل‌ها", androidx.compose.ui.graphics.Color(0xFF64748B),
                    "fa-layer-group", state.cabinetId == null, false, { onSelect(null) })
            }
            items(state.cabinets, key = { it.id }) { cabinet ->
                ZonkanCompactFolderCard(cabinet.name, DateUtils.toPersianDigits(cabinet.visibleCount.toString()) + " فایل",
                    parseFolderColor(cabinet.color), cabinet.icon, state.cabinetId == cabinet.id, cabinet.isPinned,
                    { onSelect(cabinet.id) })
            }
            if (state.cabinets.isEmpty() && state.canManageCabinets) item {
                ZonkanCompactCreateCard("زونکن جدید", "مجتمع، پروژه…", onCreate)
            }
        }
        state.cabinetError?.let { Text(it, style = AppTypography.labelSmall, color = DfThemeColors.error()) }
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
