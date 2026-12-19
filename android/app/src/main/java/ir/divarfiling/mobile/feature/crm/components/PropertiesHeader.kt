package ir.divarfiling.mobile.feature.crm.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.*
import ir.divarfiling.mobile.feature.filing.components.FilingChrome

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
) {
    Surface(
        modifier = modifier.fillMaxWidth()
            .padding(horizontal = AppSpacing.screenHorizontal)
            .padding(top = 2.dp, bottom = 2.dp),
        shape = FilingChrome.shapeSmall,
        color = FilingChrome.surface(),
        border = BorderStroke(0.7.dp, DfThemeColors.outlineSubtle().copy(alpha = 0.45f)),
        shadowElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (onBack != null) {
                IconButton(onClick = onBack, modifier = Modifier.size(40.dp)) {
                    Icon(DfIcons.ChevronLeft, contentDescription = "بازگشت",
                        tint = DfThemeColors.textSecondary(), modifier = Modifier.size(20.dp))
                }
            } else {
                Icon(DfIcons.Building, contentDescription = null,
                    tint = DfThemeColors.primary(), modifier = Modifier.size(22.dp))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("املاک من", style = AppTypography.sectionTitle,
                    fontWeight = FontWeight.Bold, color = DfThemeColors.textPrimary(),
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (onAddClick != null) {
                IconButton(onClick = onAddClick, modifier = Modifier.size(40.dp)) {
                    Icon(DfIcons.Plus, contentDescription = "افزودن ملک",
                        tint = DfThemeColors.primary(), modifier = Modifier.size(20.dp))
                }
            }
            if (onSelectClick != null) {
                IconButton(onClick = onSelectClick, modifier = Modifier.size(40.dp)) {
                    Icon(DfIcons.ClipboardList, contentDescription = "انتخاب چند ملک",
                        tint = DfThemeColors.textSecondary(), modifier = Modifier.size(20.dp))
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
                            color = androidx.compose.ui.graphics.Color.White,
                        )
                    }
                }
            }
            IconButton(onClick = onMenuClick, modifier = Modifier.size(48.dp)) {
                Icon(DfIcons.MoreVertical, contentDescription = "گزینه‌ها",
                    tint = DfThemeColors.textSecondary(), modifier = Modifier.size(20.dp))
            }
        }
    }
}
