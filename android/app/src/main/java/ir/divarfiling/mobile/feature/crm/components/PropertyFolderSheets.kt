package ir.divarfiling.mobile.feature.crm.components

import ir.divarfiling.mobile.core.design.components.DfStableOutlinedTextField

import ir.divarfiling.mobile.core.design.DfThemeColors
import androidx.compose.foundation.background
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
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

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = AppSpacing.screenHorizontal, vertical = AppSpacing.sm),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
    ) {
        StorageFormHeader(title, selectedIcon, previewColor)
        DfStableOutlinedTextField(
            value = name,
            onValueChange = onNameChange,
            label = { Text("نام زونکن") },
            placeholder = { Text("مثلاً برج سپهر، اجاره شمال تهران…") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        DfStableOutlinedTextField(
            value = description,
            onValueChange = onDescriptionChange,
            label = { Text("توضیح (اختیاری)") },
            placeholder = { Text("توضیح کوتاه برای یادآوری") },
            minLines = 1,
            maxLines = 2,
            modifier = Modifier.fillMaxWidth(),
        )

        if (availableCabinets.isNotEmpty()) {
            Text("کمد", style = AppTypography.labelLarge, color = DfThemeColors.textSecondary())
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            ) {
                CabinetChip(
                    label = "بدون کمد",
                    selected = selectedCabinetId == null,
                    color = DfThemeColors.textMuted(),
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
                Icon(DfIcons.Pin, contentDescription = null, tint = DfThemeColors.textSecondary(), modifier = Modifier.size(18.dp))
                Text("سنجاق در ابتدای لیست", style = AppTypography.labelLarge)
            }
            Switch(checked = isPinned, onCheckedChange = onPinnedChange)
        }

        StorageAppearance(
            PropertyFolderConstants.COLORS.toList(), PropertyFolderConstants.ICONS.toList(),
            selectedColor, selectedIcon, onColorChange, onIconChange,
        )
        if (showDelete) {
            HorizontalDivider(color = DfThemeColors.outlineSubtle())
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
        color = if (selected) color.copy(alpha = 0.10f) else DfThemeColors.surfaceVariant().copy(alpha = 0.25f),
        border = null,
    ) {
        Text(
            text = if (selected) "✓ $label" else label,
            modifier = Modifier.heightIn(min = 48.dp).padding(horizontal = AppSpacing.sm, vertical = 14.dp),
            style = AppTypography.labelSmall,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
        )
    }
}

@Composable
internal fun StorageFormHeader(title: String, icon: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        PropertyFolderIconBadge(icon, color, size = 28.dp, iconSize = 22.dp)
        Text(title, Modifier.weight(1f), style = AppTypography.cardTitle,
            fontWeight = FontWeight.Bold, color = DfThemeColors.textPrimary())
        Box(Modifier.size(10.dp).background(color, CircleShape))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun StorageAppearance(
    colors: List<String>, icons: List<String>, selectedColor: String, selectedIcon: String,
    onColorChange: (String) -> Unit, onIconChange: (String) -> Unit,
) {
    Text("رنگ", style = AppTypography.labelLarge, color = DfThemeColors.textSecondary())
    FlowRow(Modifier.fillMaxWidth()) {
        colors.forEach { hex ->
            val chosen = hex == selectedColor
            Box(Modifier.size(48.dp).clip(CircleShape)
                .selectable(chosen, role = Role.RadioButton, onClick = { onColorChange(hex) })
                .semantics { contentDescription = "رنگ $hex" }, contentAlignment = Alignment.Center) {
                Box(Modifier.size(24.dp).background(parseFolderColor(hex), CircleShape))
                if (chosen) Box(Modifier.size(10.dp).background(Color.White, CircleShape))
            }
        }
    }
    Text("آیکن", style = AppTypography.labelLarge, color = DfThemeColors.textSecondary())
    FlowRow(Modifier.fillMaxWidth()) {
        icons.forEach { key ->
            val chosen = key == selectedIcon
            Box(Modifier.size(48.dp).clip(CircleShape)
                .selectable(chosen, role = Role.RadioButton, onClick = { onIconChange(key) })
                .semantics { contentDescription = storageIconLabel(key) }, contentAlignment = Alignment.Center) {
                PropertyFolderIconBadge(key, if (chosen) DfThemeColors.textPrimary() else DfThemeColors.textSecondary(),
                    size = 28.dp, iconSize = 21.dp)
                if (chosen) Box(Modifier.align(Alignment.BottomCenter).padding(bottom = 3.dp)
                    .size(5.dp).background(DfThemeColors.primary(), CircleShape))
            }
        }
    }
}

private fun storageIconLabel(key: String) = when (key) {
    "fa-book" -> "کتاب"
    "fa-book-open" -> "کتاب باز"
    "fa-folder" -> "پوشه"
    "fa-folder-open" -> "پوشه باز"
    "fa-building" -> "ساختمان"
    "fa-city" -> "شهر"
    "fa-key" -> "کلید"
    "fa-star" -> "ستاره"
    "fa-briefcase" -> "کیف"
    "fa-layer-group" -> "لایه‌ها"
    "fa-house-chimney" -> "خانه"
    "fa-landmark" -> "بنای تاریخی"
    "fa-map-pin" -> "موقعیت"
    "fa-tag" -> "برچسب"
    else -> key
}
