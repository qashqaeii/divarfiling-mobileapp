package ir.divarfiling.mobile.feature.crm.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.network.PropertyDto
import ir.divarfiling.mobile.core.network.PropertyFolderDto

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PropertyFolderPicker(
    property: PropertyDto,
    availableFolders: List<PropertyFolderDto>,
    isSubmitting: Boolean,
    onToggle: (folderId: Long, add: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (availableFolders.isEmpty()) return
    val assignedIds = property.folders.map { it.id }.toSet()
    val assignedNames = availableFolders.filter { it.id in assignedIds }.map { it.name }
    val summary = if (assignedIds.isEmpty()) "بدون زونکن"
        else DateUtils.toPersianDigits("${assignedIds.size} زونکن") +
            assignedNames.takeIf { it.isNotEmpty() }?.joinToString("، ", prefix = " · ").orEmpty()

    PropertyDetailSection("زونکن‌ها", DfIcons.Folder, modifier, summary = summary,
        identity = property.id, folderAccent = true) {
        if (isSubmitting) Text("در حال ذخیره…", style = AppTypography.labelSmall, color = DfThemeColors.textMuted())
        FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)) {
            availableFolders.forEach { folder ->
                val selected = folder.id in assignedIds
                val accent = DfThemeColors.primary()
                Surface(
                    modifier = Modifier.toggleable(
                        value = selected, enabled = !isSubmitting, role = Role.Checkbox,
                        onValueChange = { onToggle(folder.id, it) },
                    ),
                    shape = AppShapes.CardSmall,
                    color = if (selected) DfThemeColors.primaryContainer() else DfThemeColors.surfaceVariant(),
                    border = BorderStroke(1.dp, if (selected) accent else DfThemeColors.outlineSubtle()),
                ) {
                    Row(Modifier.heightIn(min = 48.dp).padding(horizontal = 10.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(folderIconVector(folder.icon), null, tint = DfThemeColors.warning(), modifier = Modifier.size(18.dp))
                        Box(Modifier.size(7.dp).background(parseFolderColor(folder.color), CircleShape))
                        Text(folder.name, style = AppTypography.labelLarge,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (selected) DfThemeColors.onPrimaryContainer() else DfThemeColors.textPrimary())
                        if (selected) Icon(DfIcons.Check, null, tint = DfThemeColors.onPrimaryContainer(), modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}
