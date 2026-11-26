package ir.divarfiling.mobile.feature.filing

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.network.ListingSourceHealthDto
import ir.divarfiling.mobile.core.design.DateUtils

@Composable
internal fun ListingSourceHealthBadge(health: ListingSourceHealthDto?, modifier: Modifier = Modifier, detailed: Boolean = false) {
    if (health == null && !detailed) return
    val (label, color) = when (health?.status) {
        "active" -> "فعال در دیوار" to DfThemeColors.success()
        "suspected" -> "نیازمند بررسی" to DfThemeColors.warning()
        "not_found" -> "یافت نشد؛ حذف تأیید نشده" to DfThemeColors.warning()
        "inactive_confirmed" -> "غیرفعال تأییدشده" to DfThemeColors.onError()
        "temporary_error" -> "خطای موقت بررسی" to DfThemeColors.textSecondary()
        else -> "بررسی‌نشده" to DfThemeColors.textSecondary()
    }
    Surface(modifier = modifier, shape = RoundedCornerShape(12.dp), color = color.copy(alpha = .09f)) {
        Column(Modifier.padding(horizontal = 10.dp, vertical = 7.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(Modifier.size(7.dp).background(color, CircleShape))
                Text(label, style = AppTypography.labelSmall, color = color)
            }
            if (detailed) {
                health?.lastCheckedAt?.takeIf { it.isNotBlank() }?.let {
                    Text("آخرین بررسی: " + DateUtils.toPersianDigits(it.take(16).replace("T", " ")), style = AppTypography.meta, color = DfThemeColors.textSecondary())
                }
                Text("وضعیت منبع آگهی مستقل از فایل ذخیره‌شده شماست.", style = AppTypography.meta, color = DfThemeColors.textSecondary())
            }
        }
    }
}
