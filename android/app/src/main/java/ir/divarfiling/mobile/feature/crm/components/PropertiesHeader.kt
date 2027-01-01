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
    userName: String,
    notificationCount: Int,
    onNotificationsClick: () -> Unit,
    onMenuClick: () -> Unit,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    onAddClick: (() -> Unit)? = null,
    onSelectClick: (() -> Unit)? = null,
    selectionMode: Boolean = false,
    summary: String? = null,
    onExpandControls: (() -> Unit)? = null,
    smartEntry: (@Composable () -> Unit)? = null,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = DfThemeColors.surface(),
        shadowElevation = 0.dp,
    ) {
        Column(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(0.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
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
            if (onSelectClick != null) {
                IconButton(onClick = onSelectClick, modifier = Modifier.size(48.dp)) {
                    Icon(if (selectionMode) DfIcons.X else DfIcons.ClipboardList,
                        contentDescription = if (selectionMode) "انصراف از انتخاب" else "انتخاب چند ملک",
                        tint = if (selectionMode) DfThemeColors.primary() else DfThemeColors.textSecondary(), modifier = Modifier.size(20.dp))
                }
            }
            Box {
                IconButton(onClick = onNotificationsClick, modifier = Modifier.size(48.dp)) {
                    Icon(DfIcons.Bell, contentDescription = "اعلان‌ها",
                        tint = DfThemeColors.textSecondary(), modifier = Modifier.size(20.dp))
                }
                if (notificationCount > 0) {
                    Surface(
                        modifier = Modifier.align(Alignment.TopEnd),
                        shape = androidx.compose.foundation.shape.CircleShape,
                        color = DfThemeColors.primary(),
                    ) {
                        Text(
                            text = if (notificationCount > 99) "۹۹+" else DateUtils.toPersianDigits(notificationCount.toString()),
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                            style = AppTypography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                    }
                }
            }
            IconButton(onClick = onMenuClick, modifier = Modifier.size(48.dp)) {
                Icon(DfIcons.MoreVertical, contentDescription = "گزینه‌ها",
                    tint = DfThemeColors.textSecondary(), modifier = Modifier.size(20.dp))
            }
        }
            if (!selectionMode && (onAddClick != null || smartEntry != null)) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (onAddClick != null) TextButton(onClick = onAddClick) {
                        Icon(DfIcons.Plus, null, modifier = Modifier.size(18.dp))
                        Text("ملک جدید", modifier = Modifier.padding(start = 4.dp))
                    }
                    smartEntry?.invoke()
                }
            }
        }
    }
}
