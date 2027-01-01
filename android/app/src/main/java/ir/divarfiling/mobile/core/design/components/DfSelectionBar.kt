package ir.divarfiling.mobile.core.design.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.*

@Composable
fun DfSelectionBar(
    label: String,
    onCancel: () -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    applyNavigationInsets: Boolean = true,
    actions: @Composable RowScope.() -> Unit,
) {
    Surface(modifier = modifier.fillMaxWidth(), color = DfThemeColors.surface(), shadowElevation = 0.dp) {
        Column(Modifier.fillMaxWidth().then(if (applyNavigationInsets) Modifier.navigationBarsPadding() else Modifier)) {
            HorizontalDivider(color = DfThemeColors.outlineSubtle())
            Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onCancel, enabled = enabled) { Icon(DfIcons.X, "لغو انتخاب", tint = DfThemeColors.textSecondary(), modifier = Modifier.size(20.dp)) }
                Text(label, style = AppTypography.labelSmall, color = DfThemeColors.textPrimary(), modifier = Modifier.weight(1f),
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                actions()
            }
        }
    }
}
