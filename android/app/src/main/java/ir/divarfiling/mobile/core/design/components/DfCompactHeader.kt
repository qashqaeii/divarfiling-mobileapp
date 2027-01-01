package ir.divarfiling.mobile.core.design.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.*

@Composable
fun DfCompactHeaderRow(content: @Composable RowScope.() -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically, content = content)
}

@Composable
fun DfHeaderNotificationButton(count: Int, onClick: () -> Unit) {
    Box {
        IconButton(onClick = onClick, modifier = Modifier.size(48.dp)) {
            Icon(DfIcons.Bell, "اعلان‌ها", tint = DfThemeColors.textSecondary(), modifier = Modifier.size(20.dp))
        }
        if (count > 0) {
            Surface(modifier = Modifier.align(Alignment.TopEnd).offset(x = (-2).dp, y = 2.dp),
                shape = CircleShape, color = MaterialTheme.colorScheme.primary) {
                Text(if (count > 99) "۹۹+" else DateUtils.toPersianDigits(count.toString()),
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                    style = AppTypography.labelSmall, color = MaterialTheme.colorScheme.onPrimary)
            }
        }
    }
}
