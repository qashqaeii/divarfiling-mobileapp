package ir.divarfiling.mobile.feature.home.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import ir.divarfiling.mobile.core.design.components.DfStatusBanner
import ir.divarfiling.mobile.core.design.components.DfStatusTone

@Composable
fun SyncStatusBanner(
    isSyncing: Boolean,
    pendingCount: Int,
    conflictCount: Int = 0,
    onOpenConflicts: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    if (!isSyncing && pendingCount == 0 && conflictCount == 0) return

    when {
        conflictCount > 0 -> DfStatusBanner(
            message = "${conflictCount} عملیات ارسال نشده و برای جلوگیری از ثبت اشتباه متوقف شده‌اند.",
            tone = DfStatusTone.Error,
            title = "نیازمند بررسی",
            actionLabel = "بررسی",
            onAction = onOpenConflicts,
            modifier = modifier,
        )
        isSyncing -> DfStatusBanner(
            message = "در حال همگام‌سازی…",
            tone = DfStatusTone.Info,
            modifier = modifier,
        )
        else -> DfStatusBanner(
            message = "${pendingCount} عملیات در صف آفلاین",
            tone = DfStatusTone.Warning,
            title = "آفلاین",
            modifier = modifier,
        )
    }
}
