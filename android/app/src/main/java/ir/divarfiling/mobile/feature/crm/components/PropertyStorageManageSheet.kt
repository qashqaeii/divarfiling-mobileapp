package ir.divarfiling.mobile.feature.crm.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfPrimaryButton
import ir.divarfiling.mobile.core.design.components.DfSecondaryButton
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold

/** Independent scrolling list and fixed footer, shared by both personal storage managers. */
@Composable
internal fun PropertyStorageManageScaffold(
    title: String,
    itemLabel: String,
    count: Int,
    isSavingOrder: Boolean,
    onSaveOrder: () -> Unit,
    onCreateNew: () -> Unit,
    onClose: (() -> Unit)?,
    modifier: Modifier = Modifier,
    content: LazyListScope.() -> Unit,
) {
    DfSheetScaffold(
        title = title,
        subtitle = "${DateUtils.toPersianDigits(count.toString())} $itemLabel · مدیریت و ترتیب نمایش",
        icon = DfIcons.Folder,
        onClose = onClose,
        modifier = modifier,
        scrollable = false,
        bodyHeightFraction = .86f,
        compactContent = true,
        footer = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                DfSecondaryButton(text = "$itemLabel جدید", onClick = onCreateNew,
                    enabled = !isSavingOrder, modifier = Modifier.fillMaxWidth())
                DfPrimaryButton(text = if (isSavingOrder) "در حال ذخیره…" else "ذخیره ترتیب",
                    onClick = onSaveOrder, enabled = !isSavingOrder && count > 0,
                    modifier = Modifier.fillMaxWidth())
            }
        },
    ) {
        LazyColumn(modifier = Modifier.fillMaxWidth().weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (count == 0) {
                item {
                    Surface(shape = AppShapes.CardSmall, color = DfThemeColors.surfaceVariant().copy(alpha = .35f)) {
                        Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(DfIcons.Folder, null, tint = DfThemeColors.textMuted(), modifier = Modifier.size(32.dp))
                            Text("هنوز $itemLabel ثبت نشده است", style = AppTypography.cardTitle, color = DfThemeColors.textPrimary())
                            Text("با دکمه پایین اولین مورد را بسازید.", style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary())
                        }
                    }
                }
            } else {
                item {
                    Text("برای تغییر ترتیب از دکمه‌های بالا و پایین استفاده کنید، سپس ترتیب را ذخیره کنید.",
                        style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                }
                content()
            }
        }
    }
}

/** Names never compete with action buttons for horizontal space. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun PropertyStorageManageCard(
    name: String,
    description: String,
    meta: String,
    icon: String,
    color: Color,
    pinned: Boolean,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    enabled: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onPin: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = AppShapes.Card,
        color = DfThemeColors.surface(),
        border = BorderStroke(1.dp, if (pinned) color.copy(alpha = .45f) else DfThemeColors.outlineSubtle()),
    ) {
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PropertyFolderIconBadge(faIcon = icon, color = color, size = 40.dp, iconSize = 20.dp)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(name, style = AppTypography.cardTitle, fontWeight = FontWeight.Bold,
                        color = DfThemeColors.textPrimary(), modifier = Modifier.fillMaxWidth())
                    Text(meta, style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                    if (pinned) Text("سنجاق‌شده", style = AppTypography.labelSmall,
                        color = DfThemeColors.primary(), fontWeight = FontWeight.SemiBold)
                }
            }
            if (description.isNotBlank()) Text(description, style = AppTypography.bodyDescription,
                color = DfThemeColors.textSecondary(), modifier = Modifier.fillMaxWidth())
            HorizontalDivider(color = DfThemeColors.outlineSubtle())
            FlowRow(modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)) {
                StorageManagementAction("بالا", DfIcons.ChevronUp, enabled && canMoveUp, onClick = onMoveUp)
                StorageManagementAction("پایین", DfIcons.ChevronDown, enabled && canMoveDown, onClick = onMoveDown)
                StorageManagementAction(if (pinned) "برداشتن سنجاق" else "سنجاق",
                    DfIcons.Pin, enabled, active = pinned, onClick = onPin)
                StorageManagementAction("ویرایش", DfIcons.Pencil, enabled, onClick = onEdit)
                StorageManagementAction("حذف", DfIcons.Trash, enabled, destructive = true, onClick = onDelete)
            }
        }
    }
}

@Composable
private fun StorageManagementAction(
    label: String,
    icon: ImageVector,
    enabled: Boolean,
    active: Boolean = false,
    destructive: Boolean = false,
    onClick: () -> Unit,
) {
    val tint = when {
        !enabled -> DfThemeColors.textMuted()
        destructive -> DfThemeColors.error()
        active -> DfThemeColors.primary()
        else -> DfThemeColors.textSecondary()
    }
    Surface(onClick = onClick, enabled = enabled, shape = AppShapes.CardSmall,
        color = if (active) DfThemeColors.primaryContainer() else DfThemeColors.surfaceVariant().copy(alpha = .3f),
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle())) {
        Row(Modifier.heightIn(min = 48.dp).padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(16.dp))
            Text(label, style = AppTypography.labelSmall, color = tint, fontWeight = FontWeight.Medium)
        }
    }
}
