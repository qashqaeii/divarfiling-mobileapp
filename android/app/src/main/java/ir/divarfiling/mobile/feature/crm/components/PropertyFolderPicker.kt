package ir.divarfiling.mobile.feature.crm.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.components.DfPremiumCard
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
    var expanded by rememberSaveable(property.id.toString()) { mutableStateOf(false) }

    DfPremiumCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            Surface(
                onClick = { expanded = !expanded },
                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp),
                color = androidx.compose.ui.graphics.Color.Transparent,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ZonkanBrandIcon(size = 26.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "زونکن‌ها",
                            style = AppTypography.cardTitle,
                            fontWeight = FontWeight.SemiBold,
                            color = DfThemeColors.textPrimary(),
                        )
                        Text(
                            text = "${assignedIds.size} زونکن انتخاب‌شده",
                            style = AppTypography.labelSmall,
                            color = DfThemeColors.textMuted(),
                        )
                    }
                    Icon(
                        imageVector = if (expanded) DfIcons.ChevronUp else DfIcons.ChevronDown,
                        contentDescription = if (expanded) "بستن زونکن‌ها" else "باز کردن زونکن‌ها",
                        tint = DfThemeColors.primary(),
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            if (expanded) {

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            ) {
                availableFolders.forEach { folder ->
                    val selected = folder.id in assignedIds
                    val color = parseFolderColor(folder.color)
                    Surface(
                        onClick = {
                            if (!isSubmitting) onToggle(folder.id, !selected)
                        },
                        shape = AppShapes.Chip,
                        color = if (selected) color.copy(alpha = 0.14f) else DfThemeColors.surfaceVariant(),
                        border = BorderStroke(
                            1.dp,
                            if (selected) color.copy(alpha = 0.55f) else DfThemeColors.outlineSubtle(),
                        ),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = AppSpacing.sm, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = folderIconVector(folder.icon),
                                contentDescription = null,
                                tint = color,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = folder.name,
                                style = AppTypography.labelSmall,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                color = DfThemeColors.textPrimary(),
                            )
                            if (selected) {
                                Icon(
                                    imageVector = DfIcons.Check,
                                    contentDescription = null,
                                    tint = color,
                                    modifier = Modifier.size(14.dp),
                                )
                            }
                        }
                    }
                }
            }
            }
        }
    }
}
