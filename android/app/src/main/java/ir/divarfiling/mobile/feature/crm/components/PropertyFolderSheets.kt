package ir.divarfiling.mobile.feature.crm.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfColors
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.components.DfPrimaryButton
import ir.divarfiling.mobile.core.design.components.DfSecondaryButton
import ir.divarfiling.mobile.core.network.PropertyCabinetDto
import ir.divarfiling.mobile.core.network.PropertyFolderDto
import ir.divarfiling.mobile.feature.crm.PropertyFolderConstants

internal fun parseFolderColor(hex: String): Color {
    val cleaned = hex.trim().removePrefix("#")
    if (cleaned.length != 6) return DfColors.Purple
    return try {
        Color(
            red = cleaned.substring(0, 2).toInt(16) / 255f,
            green = cleaned.substring(2, 4).toInt(16) / 255f,
            blue = cleaned.substring(4, 6).toInt(16) / 255f,
        )
    } catch (_: Exception) {
        DfColors.Purple
    }
}

@Composable
fun PropertyFoldersManageSheet(
    folders: List<PropertyFolderDto>,
    isSavingOrder: Boolean,
    onMoveUp: (Long) -> Unit,
    onMoveDown: (Long) -> Unit,
    onPin: (PropertyFolderDto) -> Unit,
    onEdit: (PropertyFolderDto) -> Unit,
    onDelete: (PropertyFolderDto) -> Unit,
    onSaveOrder: () -> Unit,
    onCreateNew: () -> Unit,
    modifier: Modifier = Modifier,
    onClose: (() -> Unit)? = null,
) {
    PropertyStorageManageScaffold(
        title = "مدیریت زونکنها",
        itemLabel = "زونکن",
        count = folders.size,
        isSavingOrder = isSavingOrder,
        onSaveOrder = onSaveOrder,
        onCreateNew = onCreateNew,
        onClose = onClose,
        modifier = modifier,
    ) {
        itemsIndexed(folders, key = { _, item -> item.id }) { index, folder ->
            PropertyStorageManageCard(
                name = folder.name,
                description = folder.description,
                meta = "${ir.divarfiling.mobile.core.design.DateUtils.toPersianDigits(folder.propertyCount.toString())} فایل",
                icon = folder.icon,
                color = parseFolderColor(folder.color),
                pinned = folder.isPinned,
                canMoveUp = index > 0,
                canMoveDown = index < folders.lastIndex,
                enabled = !isSavingOrder,
                onMoveUp = { onMoveUp(folder.id) },
                onMoveDown = { onMoveDown(folder.id) },
                onPin = { onPin(folder) },
                onEdit = { onEdit(folder) },
                onDelete = { onDelete(folder) },
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PropertyFolderFormSheet(
    title: String,
    name: String,
    description: String,
    selectedColor: String,
    selectedIcon: String,
    isPinned: Boolean,
    isSubmitting: Boolean,
    showDelete: Boolean,
    onNameChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onColorChange: (String) -> Unit,
    onIconChange: (String) -> Unit,
    onPinnedChange: (Boolean) -> Unit,
    availableCabinets: List<PropertyCabinetDto> = emptyList(),
    selectedCabinetId: Long? = null,
    onCabinetChange: (Long?) -> Unit = {},
    onSubmit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val previewColor = parseFolderColor(selectedColor)
    val previewName = name.trim().ifBlank { "نام زونکن" }
    val previewCount = 0

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = AppSpacing.screenHorizontal, vertical = AppSpacing.md),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.md),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ZonkanBrandIcon(size = 36.dp)
            Text(
                text = title,
                style = AppTypography.cardTitle,
                fontWeight = FontWeight.Bold,
                color = DfColors.TextPrimary,
            )
        }

        Text("پیش‌نمایش", style = AppTypography.labelLarge, color = DfColors.TextSecondary)
        ZonkanFolderCard(
            name = previewName,
            count = previewCount,
            color = previewColor,
            icon = selectedIcon,
            selected = true,
            pinned = isPinned,
            onClick = {},
            modifier = Modifier.fillMaxWidth(),
        )

        OutlinedTextField(
            value = name,
            onValueChange = onNameChange,
            label = { Text("نام زونکن") },
            placeholder = { Text("مثلاً برج سپهر، اجاره شمال تهران…") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = description,
            onValueChange = onDescriptionChange,
            label = { Text("توضیح (اختیاری)") },
            placeholder = { Text("توضیح کوتاه برای یادآوری") },
            minLines = 2,
            maxLines = 3,
            modifier = Modifier.fillMaxWidth(),
        )

        if (availableCabinets.isNotEmpty()) {
            Text("کمد", style = AppTypography.labelLarge, color = DfColors.TextSecondary)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            ) {
                CabinetChip(
                    label = "بدون کمد",
                    selected = selectedCabinetId == null,
                    color = DfColors.TextMuted,
                    onClick = { onCabinetChange(null) },
                )
                availableCabinets.forEach { cabinet ->
                    val color = parseFolderColor(cabinet.color)
                    CabinetChip(
                        label = cabinet.name,
                        selected = selectedCabinetId == cabinet.id,
                        color = color,
                        onClick = { onCabinetChange(cabinet.id) },
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(DfIcons.Pin, contentDescription = null, tint = DfColors.Purple, modifier = Modifier.size(18.dp))
                Text("سنجاق در ابتدای لیست", style = AppTypography.labelLarge)
            }
            Switch(checked = isPinned, onCheckedChange = onPinnedChange)
        }

        Text("رنگ", style = AppTypography.labelLarge, color = DfColors.TextSecondary)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        ) {
            PropertyFolderConstants.COLORS.forEach { hex ->
                val c = parseFolderColor(hex)
                Surface(
                    onClick = { onColorChange(hex) },
                    shape = CircleShape,
                    color = c,
                    border = BorderStroke(
                        2.dp,
                        if (hex == selectedColor) DfColors.TextPrimary else Color.Transparent,
                    ),
                    modifier = Modifier.size(36.dp),
                ) {}
            }
        }

        Text("آیکن", style = AppTypography.labelLarge, color = DfColors.TextSecondary)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        ) {
            PropertyFolderConstants.ICONS.forEach { faIcon ->
                val isSelected = faIcon == selectedIcon
                Surface(
                    onClick = { onIconChange(faIcon) },
                    shape = AppShapes.Chip,
                    color = if (isSelected) previewColor.copy(alpha = 0.14f) else DfColors.SurfaceVariant,
                    border = BorderStroke(
                        1.5.dp,
                        if (isSelected) previewColor.copy(alpha = 0.6f) else DfColors.OutlineSubtle,
                    ),
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .padding(10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = folderIconVector(faIcon),
                            contentDescription = faIcon,
                            tint = if (isSelected) previewColor else DfColors.TextSecondary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }

        if (showDelete) {
            HorizontalDivider(color = DfColors.OutlineSubtle)
            DfSecondaryButton(
                text = "حذف زونکن",
                onClick = onDelete,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        DfPrimaryButton(
            text = if (isSubmitting) "در حال ذخیره…" else "ذخیره زونکن",
            onClick = onSubmit,
            enabled = !isSubmitting && name.trim().isNotBlank(),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun CabinetChip(
    label: String,
    selected: Boolean,
    color: Color,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = AppShapes.Chip,
        color = if (selected) color.copy(alpha = 0.14f) else DfColors.SurfaceVariant,
        border = BorderStroke(1.dp, if (selected) color.copy(alpha = 0.55f) else DfColors.OutlineSubtle),
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = AppSpacing.sm, vertical = 8.dp),
            style = AppTypography.labelSmall,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
        )
    }
}
