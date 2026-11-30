package ir.divarfiling.mobile.feature.tools.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.DivarFilingTheme

/** Quiet-luxury responsive tools header: title is never squeezed by avatar/badges. */
@Composable
fun ToolsHubHeader(
    userName: String,
    notificationCount: Int,
    onNotificationsClick: () -> Unit,
    onMenuClick: () -> Unit,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
) {
    Surface(modifier.fillMaxWidth().padding(horizontal = AppSpacing.screenHorizontal), shape = AppShapes.CardSmall,
        color = DfThemeColors.surface(), border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()), shadowElevation = 0.dp) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            if(onBack != null) IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) { Icon(DfIcons.ArrowRight, "بازگشت") }
            else Icon(DfIcons.Calculator, null, tint = DfThemeColors.primary(), modifier = Modifier.size(24.dp))
            Column(Modifier.weight(1f).padding(horizontal = 4.dp)) {
                Text("ابزارهای هوشمند", style = AppTypography.sectionTitle, fontWeight = FontWeight.Bold)
                Text("محاسبه و تحلیل ملک", style = AppTypography.meta, color = DfThemeColors.textSecondary())
            }
            IconButton(onClick = onNotificationsClick, modifier = Modifier.size(48.dp)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(DfIcons.Bell, if(notificationCount > 0) "اعلان‌ها، ${DateUtils.toPersianDigits(notificationCount.toString())} خوانده نشده" else "اعلان‌ها", tint = if(notificationCount > 0) DfThemeColors.primary() else DfThemeColors.textSecondary(), modifier = Modifier.size(19.dp))
                    if(notificationCount > 0) Text(DateUtils.toPersianDigits(notificationCount.coerceAtMost(99).toString()) + if(notificationCount > 99) "+" else "", style = AppTypography.labelSmall, color = DfThemeColors.primary())
                }
            }
            IconButton(onClick = onMenuClick, modifier = Modifier.size(48.dp)) { Icon(DfIcons.MoreVertical, "تنظیمات") }
        }
    }
}

@Preview(showBackground = true, widthDp = 360)
@Preview(showBackground = true, widthDp = 412)
@Composable
private fun ToolsHubHeaderPreview() {
    DivarFilingTheme {
        ToolsHubHeader("مشاور املاک", 9, {}, {}, onBack = {})
    }
}
