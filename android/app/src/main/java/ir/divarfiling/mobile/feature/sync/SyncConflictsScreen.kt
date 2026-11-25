package ir.divarfiling.mobile.feature.sync

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.divarfiling.mobile.core.database.SyncQueueEntity
import ir.divarfiling.mobile.core.design.*
import ir.divarfiling.mobile.core.design.components.*
import java.time.Instant

private fun syncEntityLabel(entity: String): String = when (entity) {
    "contact" -> "مخاطب"
    "activity" -> "فعالیت"
    "note" -> "یادداشت"
    "reminder" -> "یادآور"
    "deal" -> "معامله"
    else -> "عملیات CRM"
}

private fun syncActionLabel(action: String): String = when (action) {
    "create" -> "ایجاد"
    "update" -> "ویرایش"
    "complete" -> "تکمیل"
    "postpone" -> "تعویق"
    else -> "ثبت"
}

private fun syncConflictLabel(reason: String?): String = when (reason) {
    "invalid_payload", "invalid_local_payload" -> "اطلاعات نامعتبر"
    "payload_mismatch" -> "تعارض شناسه عملیات"
    "not_found" -> "رکورد مرتبط پیدا نشد"
    "unsupported" -> "عملیات پشتیبانی نمی‌شود"
    else -> "نیازمند بررسی"
}

@Composable
fun SyncConflictsScreen(
    onBack: () -> Unit,
    viewModel: SyncConflictsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var pendingDelete by remember { mutableStateOf<SyncQueueEntity?>(null) }

    Scaffold(
        containerColor = DfScreenContainerColor,
        topBar = { DfFeatureHeader("عملیات نیازمند بررسی", "مدیریت امن تغییرات ارسال‌نشده", onBack, viewModel::refresh, state.isLoading) },
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                DfFeatureCard {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(DfIcons.TriangleAlert, null, tint = DfThemeColors.error(), modifier = Modifier.size(24.dp))
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text("تغییرات متوقف‌شده", style = AppTypography.sectionTitle, color = DfThemeColors.textPrimary())
                                Text("این موارد به سرور نرسیده‌اند. برای جلوگیری از ثبت تکراری، ارسال خودکار آن‌ها متوقف شده است.",
                                    style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary())
                            }
                        }
                        DfFeatureStatus("${DateUtils.toPersianDigits(state.conflicts.size.toString())} مورد نیازمند بررسی", warning = state.conflicts.isNotEmpty())
                    }
                }
            }
            state.error?.let { item { DfErrorBanner(it) } }
            state.message?.let { item { DfFeatureStatus(it, positive = true) } }
            if (state.isLoading) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
            if (!state.isLoading && state.conflicts.isEmpty()) item {
                DfFeatureCard {
                    Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(DfIcons.CircleCheck, null, tint = DfThemeColors.success(), modifier = Modifier.size(34.dp))
                        Text("همه‌چیز همگام است", style = AppTypography.sectionTitle, color = DfThemeColors.textPrimary())
                        Text("هیچ عملیات متوقف‌شده‌ای برای این حساب وجود ندارد.", style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary())
                    }
                }
            }
            items(state.conflicts, key = { it.opId }) { item ->
                DfFeatureCard {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("${syncActionLabel(item.action)} ${syncEntityLabel(item.entity)}", style = AppTypography.sectionTitle, color = DfThemeColors.textPrimary())
                                Text(syncConflictLabel(item.conflictReason), style = AppTypography.labelSmall, color = DfThemeColors.error())
                            }
                            DfFeatureStatus("ارسال‌نشده", danger = true)
                        }
                        Text(item.conflictMessage ?: "سرور این عملیات را نپذیرفت؛ پرونده را بررسی کنید.",
                            style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary())
                        Text(
                            DateUtils.formatJalaliDateTime(Instant.ofEpochMilli(item.createdAt).toString())?.let { "زمان ثبت: $it" } ?: "زمان ثبت نامشخص",
                            style = AppTypography.labelSmall, color = DfThemeColors.textMuted(),
                        )
                        Text("برای ثبت دوباره، پرونده مربوطه را باز کنید و تغییر را پس از بررسی مجدداً انجام دهید. محتوای عملیات در این صفحه نمایش داده نمی‌شود.",
                            style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                        DfFeatureAction("حذف عملیات از صف دستگاه", { pendingDelete = item },
                            Modifier.fillMaxWidth(), enabled = state.removingId == null, secondary = true, icon = DfIcons.Trash)
                    }
                }
            }
        }
    }

    pendingDelete?.let { item ->
        DfConfirmBottomSheet(
            title = "حذف عملیات ارسال‌نشده",
            message = "این تغییر دیگر برای سرور ارسال نخواهد شد. اطلاعات اصلی پرونده حذف نمی‌شود؛ اگر هنوز به این تغییر نیاز دارید، پس از بررسی پرونده آن را دوباره ثبت کنید.",
            confirmText = "حذف از صف دستگاه",
            destructive = true,
            isSubmitting = state.removingId == item.opId,
            dismissOnScrimOrSwipe = false,
            onConfirm = {
                pendingDelete = null
                viewModel.discard(item.opId)
            },
            onDismiss = { if (state.removingId == null) pendingDelete = null },
        )
    }
}
