package ir.divarfiling.mobile.feature.filing

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import kotlinx.coroutines.delay
import java.time.Instant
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
        "inactive_confirmed" -> "غیرفعال تأییدشده" to MaterialTheme.colorScheme.error
        "temporary_error" -> "خطای موقت بررسی" to DfThemeColors.textSecondary()
        else -> "بررسی‌نشده" to DfThemeColors.textSecondary()
    }
    Surface(modifier = if (detailed) modifier.fillMaxWidth() else modifier, shape = RoundedCornerShape(if (detailed) 16.dp else 10.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, color.copy(alpha = .35f))) {
        Column(Modifier.padding(horizontal = if (detailed) 14.dp else 9.dp, vertical = if (detailed) 12.dp else 5.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            if (detailed) Text("وضعیت آگهی در منبع", style = AppTypography.meta, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(Modifier.size(7.dp).background(color, CircleShape))
                Text(label, style = if (detailed) AppTypography.cardTitle else AppTypography.labelSmall, color = color)
            }
            if (detailed) {
                val checkedAt = health?.lastCheckedAt
                val relativeTime by produceState(DateUtils.formatElapsedTimeAgo(checkedAt), checkedAt) {
                    while (true) {
                        value = DateUtils.formatElapsedTimeAgo(checkedAt, Instant.now())
                        if (value == null) break
                        delay(30_000L)
                    }
                }
                Text(
                    "آخرین بررسی: " + (relativeTime ?: if (checkedAt.isNullOrBlank()) "ثبت نشده" else "زمان نامشخص"),
                    style = AppTypography.meta,
                    color = DfThemeColors.textSecondary(),
                )
                Text("وضعیت منبع آگهی مستقل از فایل ذخیره‌شده شماست.", style = AppTypography.meta, color = DfThemeColors.textSecondary())
            }
        }
    }
}
