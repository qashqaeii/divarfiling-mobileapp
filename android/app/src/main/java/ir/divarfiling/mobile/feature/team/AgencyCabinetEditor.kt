package ir.divarfiling.mobile.feature.team

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.*
import ir.divarfiling.mobile.core.design.components.*
import ir.divarfiling.mobile.feature.crm.PropertyFolderConstants
import ir.divarfiling.mobile.feature.crm.components.PropertyFolderIconBadge
import ir.divarfiling.mobile.feature.crm.components.parseFolderColor

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun AgencyCabinetEditor(
    editing: Boolean, name: String, description: String, color: String, icon: String,
    pinned: Boolean, saving: Boolean, error: String?,
    onName: (String) -> Unit, onDescription: (String) -> Unit,
    onColor: (String) -> Unit, onIcon: (String) -> Unit, onPinned: (Boolean) -> Unit,
    onClose: () -> Unit, onSave: () -> Unit,
) {
    val tint = parseFolderColor(color)
    DfSheetScaffold(
        title = if (editing) "ویرایش زونکن" else "ایجاد زونکن",
        subtitle = "فضای مشترک آژانس",
        icon = DfIcons.Folder, onClose = onClose,
        bodyHeightFraction = .88f, compactContent = true,
        footer = {
            DfSheetActions(
                primaryText = if (editing) "ذخیره تغییرات" else "ایجاد زونکن",
                primaryEnabled = name.isNotBlank() && !saving,
                isSubmitting = saving, onPrimary = onSave,
                secondaryText = "انصراف", onSecondary = onClose,
            )
        },
    ) {
        Surface(shape = AppShapes.CardSmall,
            color = DfThemeColors.surface(),
            border = BorderStroke(1.dp, tint.copy(alpha = .45f))) {
            Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PropertyFolderIconBadge(faIcon = icon, color = tint, size = 40.dp, iconSize = 20.dp)
                Column(Modifier.weight(1f)) {
                    Text(name.trim().ifBlank { "نام زونکن" }, style = AppTypography.labelLarge, fontWeight = FontWeight.Bold)
                    Text("پیش‌نمایش زونکن", style = AppTypography.labelSmall, color = DfThemeColors.textMuted())
                }
                if (pinned) Icon(DfIcons.Pin, "سنجاق‌شده", tint = tint, modifier = Modifier.size(18.dp))
            }
        }
        DfTextField(value = name, onValueChange = { if (!saving) onName(it) }, label = "نام زونکن",
            singleLine = true, modifier = Modifier.fillMaxWidth())
        DfTextField(value = description, onValueChange = { if (!saving) onDescription(it) }, label = "توضیحات (اختیاری)",
            singleLine = false, modifier = Modifier.fillMaxWidth())
        Text("رنگ زونکن", style = AppTypography.labelLarge, fontWeight = FontWeight.SemiBold)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            PropertyFolderConstants.COLORS.forEachIndexed { index, hex ->
                val chosen = color.equals(hex, ignoreCase = true)
                Surface(onClick = { if (!saving) onColor(hex) }, shape = CircleShape,
                    color = parseFolderColor(hex), border = BorderStroke(if (chosen) 3.dp else 1.dp,
                        if (chosen) DfThemeColors.textPrimary() else DfThemeColors.outlineSubtle()),
                    modifier = Modifier.size(44.dp).semantics { contentDescription = "رنگ ${index + 1}"; selected = chosen }) {
                    Box(contentAlignment = Alignment.Center) {
                        if (chosen) Text("✓", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        Text("آیکون زونکن", style = AppTypography.labelLarge, fontWeight = FontWeight.SemiBold)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            PropertyFolderConstants.ICONS.forEach { item ->
                val chosen = item == icon
                Surface(onClick = { if (!saving) onIcon(item) }, shape = AppShapes.CardSmall,
                    color = if (chosen) tint.copy(alpha = .12f) else DfThemeColors.surface(),
                    border = BorderStroke(if (chosen) 2.dp else 1.dp, if (chosen) tint else DfThemeColors.outlineSubtle()),
                    modifier = Modifier.size(46.dp).semantics { contentDescription = item; selected = chosen }) {
                    Box(contentAlignment = Alignment.Center) {
                        PropertyFolderIconBadge(faIcon = item, color = if (chosen) tint else DfThemeColors.textSecondary(), size = 32.dp, iconSize = 18.dp)
                    }
                }
            }
        }
        HorizontalDivider(color = DfThemeColors.outlineSubtle())
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(DfIcons.Pin, null, tint = DfThemeColors.textSecondary(), modifier = Modifier.size(19.dp))
            Text("سنجاق در ابتدای فهرست", modifier = Modifier.weight(1f), style = AppTypography.labelLarge)
            Switch(checked = pinned, onCheckedChange = onPinned, enabled = !saving)
        }
        error?.takeIf { it.isNotBlank() }?.let { Text(it, color = DfThemeColors.error(), style = AppTypography.labelSmall) }
    }
}
