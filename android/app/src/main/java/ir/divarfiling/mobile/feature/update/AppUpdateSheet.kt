package ir.divarfiling.mobile.feature.update

import android.content.Intent
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.divarfiling.mobile.BuildConfig
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfModalBottomSheet
import ir.divarfiling.mobile.core.design.components.DfPrimaryButton
import ir.divarfiling.mobile.core.design.components.DfSecondaryButton
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold
import ir.divarfiling.mobile.core.design.components.DfStatusBanner
import ir.divarfiling.mobile.core.design.components.DfStatusTone
import ir.divarfiling.mobile.core.design.components.DfTextButton
import ir.divarfiling.mobile.core.update.UpdateDistribution
import java.util.Locale

@Composable
fun AppUpdateGate(
    viewModel: AppUpdateViewModel = hiltViewModel(
        viewModelStoreOwner = LocalContext.current as ComponentActivity,
    ),
    content: @Composable () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    val context = LocalContext.current
    if (!UpdateDistribution.usesInAppApkUpdate) {
        content()
        return
    }
    LaunchedEffect(Unit) { viewModel.checkOnLaunch() }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) {
        viewModel.onInstallPermissionResult(context.packageManager.canRequestPackageInstalls())
    }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.onInstallerReturned()
                // Some OEM settings screens do not return a meaningful activity result.
                viewModel.onInstallPermissionResult(context.packageManager.canRequestPackageInstalls())
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    content()
    if (state.visible) {
        AppUpdateSheet(
            state = state,
            onDismiss = viewModel::dismissSoftUpdate,
            onUpdate = viewModel::startUpdate,
            onInstall = viewModel::installNow,
            onOpenPermissionSettings = {
                try {
                    viewModel.onPermissionSettingsOpened()
                    permissionLauncher.launch(viewModel.openInstallPermissionSettings())
                } catch (_: Exception) {
                    viewModel.onExternalActionFailed()
                }
            },
            onOpenWebsite = { url ->
                try {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                } catch (_: Exception) {
                    viewModel.onExternalActionFailed()
                }
            },
        )
    }
}

internal fun updateTitle(state: AppUpdateUiState): String = when (state.phase) {
    AppUpdatePhase.Checking -> "در حال بررسی نسخه"
    AppUpdatePhase.UpToDate -> "به‌روز هستید"
    AppUpdatePhase.Downloading -> "در حال دریافت نسخه جدید"
    AppUpdatePhase.ReadyToInstall -> "آماده نصب"
    AppUpdatePhase.AwaitingInstallPermission -> "اجازه نصب نسخه جدید"
    AppUpdatePhase.Installing -> "نصب نسخه جدید"
    AppUpdatePhase.Error -> "به‌روزرسانی انجام نشد"
    else -> if (state.forceUpdate) "به‌روزرسانی ضروری" else "نسخه جدید آماده است"
}

internal fun updateSubtitle(state: AppUpdateUiState): String = when (state.phase) {
    AppUpdatePhase.Checking -> "در حال دریافت اطلاعات آخرین نسخه"
    AppUpdatePhase.UpToDate -> "جدیدترین نسخه فایلینگ دیوار روی گوشی شما نصب است."
    AppUpdatePhase.Downloading -> "فایل نسخه جدید در حال دانلود است."
    AppUpdatePhase.ReadyToInstall -> "دانلود کامل شده و فایل برای نصب آماده است."
    AppUpdatePhase.AwaitingInstallPermission -> "برای ادامه، اجازه نصب از این برنامه را فعال کنید."
    AppUpdatePhase.Installing -> "نصب را در پنجره سیستم‌عامل تأیید کنید."
    AppUpdatePhase.Error -> "می‌توانید دوباره تلاش کنید."
    else -> "تجربه بهتر با آخرین نسخه فایلینگ دیوار"
}

@Composable
internal fun AppUpdateProgress(state: AppUpdateUiState) {
    if (state.phase != AppUpdatePhase.Downloading) return
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("پیشرفت دانلود", style = AppTypography.labelLarge,
                fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            if (state.totalBytes > 0) {
                Text(DateUtils.toPersianDigits("${(state.progress.coerceIn(0f, 1f) * 100).toInt()}٪"),
                    style = AppTypography.labelLarge, color = DfThemeColors.primary(),
                    fontWeight = FontWeight.Bold)
            }
        }
        val bar = Modifier.fillMaxWidth().height(8.dp).clip(AppShapes.Chip)
        if (state.totalBytes > 0) {
            LinearProgressIndicator(progress = { state.progress.coerceIn(0f, 1f) },
                modifier = bar, color = DfThemeColors.primary(), trackColor = DfThemeColors.primaryContainer())
        } else {
            LinearProgressIndicator(modifier = bar, color = DfThemeColors.primary(),
                trackColor = DfThemeColors.primaryContainer())
        }
        val received = formatUpdateBytes(state.downloadedBytes)
        val amount = if (state.totalBytes > 0) "$received از ${formatUpdateBytes(state.totalBytes)}" else received
        Text(amount, style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
    }
}

private fun formatUpdateBytes(bytes: Long): String =
    DateUtils.toPersianDigits(String.format(Locale.US, "%.1f", bytes.coerceAtLeast(0L) / 1048576.0)) + " مگابایت"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppUpdateSheet(
    state: AppUpdateUiState,
    onDismiss: () -> Unit,
    onUpdate: () -> Unit,
    onInstall: () -> Unit,
    onOpenPermissionSettings: () -> Unit,
    onOpenWebsite: (String) -> Unit,
) {
    val version = state.version
    val canDismiss = !state.forceUpdate && state.phase != AppUpdatePhase.Installing
    val icon = when (state.phase) {
        AppUpdatePhase.UpToDate, AppUpdatePhase.ReadyToInstall -> DfIcons.CircleCheck
        AppUpdatePhase.Error -> DfIcons.CircleAlert
        AppUpdatePhase.AwaitingInstallPermission -> DfIcons.Lock
        else -> DfIcons.Download
    }
    val accent = when (state.phase) {
        AppUpdatePhase.UpToDate, AppUpdatePhase.ReadyToInstall -> DfThemeColors.success()
        AppUpdatePhase.Error -> DfThemeColors.error()
        else -> DfThemeColors.primary()
    }
    DfModalBottomSheet(onDismissRequest = { if (canDismiss) onDismiss() }, dismissOnScrimOrSwipe = canDismiss) {
        DfSheetScaffold(
            title = updateTitle(state),
            subtitle = updateSubtitle(state),
            sectionLabel = "به‌روزرسانی فایلینگ دیوار",
            icon = icon,
            iconContainerColor = accent.copy(alpha = 0.12f),
            iconTint = accent,
            onClose = if (canDismiss) onDismiss else null,
            bodyHeightFraction = 0.86f,
            contentScrollKey = state.updateRequired,
            footer = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    when (state.phase) {
                        AppUpdatePhase.Available -> DfPrimaryButton(text = "دانلود نسخه جدید", onClick = onUpdate, modifier = Modifier.fillMaxWidth())
                        AppUpdatePhase.Error -> DfPrimaryButton(text = "تلاش دوباره", onClick = onUpdate, modifier = Modifier.fillMaxWidth())
                        AppUpdatePhase.AwaitingInstallPermission -> DfPrimaryButton(text = "باز کردن تنظیمات نصب", onClick = onOpenPermissionSettings, modifier = Modifier.fillMaxWidth())
                        AppUpdatePhase.ReadyToInstall -> DfPrimaryButton(text = "نصب نسخه جدید", onClick = onInstall, modifier = Modifier.fillMaxWidth())
                        AppUpdatePhase.Downloading, AppUpdatePhase.Checking, AppUpdatePhase.Installing -> DfPrimaryButton(
                            text = when (state.phase) {
                                AppUpdatePhase.Checking -> "در حال بررسی…"
                                AppUpdatePhase.Downloading -> "در حال دانلود…"
                                else -> "در انتظار نصب…"
                            },
                            onClick = {}, loading = true, enabled = false, modifier = Modifier.fillMaxWidth(),
                        )
                        AppUpdatePhase.UpToDate -> DfPrimaryButton(text = "متوجه شدم", onClick = onDismiss, modifier = Modifier.fillMaxWidth())
                        AppUpdatePhase.Idle -> Unit
                    }
                    if (canDismiss && state.phase != AppUpdatePhase.UpToDate) {
                        DfSecondaryButton(
                            text = if (state.phase == AppUpdatePhase.Downloading) "ادامه دانلود در برنامه" else "بعداً",
                            onClick = onDismiss, modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    if (state.phase in setOf(AppUpdatePhase.Available, AppUpdatePhase.Error, AppUpdatePhase.AwaitingInstallPermission)) {
                        version?.websiteUrl?.takeIf { it.startsWith("https://", ignoreCase = true) }?.let { url ->
                            DfTextButton(text = "دریافت از وب‌سایت", onClick = { onOpenWebsite(url) })
                        }
                    }
                }
            },
        ) {
            if (state.forceUpdate) {
                DfStatusBanner(message = "برای ادامه استفاده از برنامه، نسخه جدید را نصب کنید.", tone = DfStatusTone.Warning)
            }
            if (version != null && state.updateRequired) {
                Surface(shape = AppShapes.CardSmall, color = DfThemeColors.surfaceVariant().copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, DfThemeColors.outlineSubtle())) {
                    Column(modifier = Modifier.fillMaxWidth().padding(AppSpacing.md),
                        verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("نسخه فعلی", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                                Text(DateUtils.toPersianDigits(BuildConfig.VERSION_NAME), style = AppTypography.cardTitle)
                            }
                            Icon(DfIcons.ChevronLeft, contentDescription = null, tint = DfThemeColors.textSecondary(), modifier = Modifier.size(18.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("نسخه جدید", style = AppTypography.labelSmall, color = DfThemeColors.primary())
                                Text(DateUtils.toPersianDigits(version.versionName), style = AppTypography.cardTitle,
                                    color = DfThemeColors.primary(), fontWeight = FontWeight.Bold)
                            }
                        }
                        if (version.apkSizeLabel.isNotBlank()) {
                            Text("حجم دانلود: ${DateUtils.toPersianDigits(version.apkSizeLabel)}", style = AppTypography.labelSmall,
                                color = DfThemeColors.textSecondary())
                        } else if (version.apkSizeBytes > 0) {
                            Text("حجم دانلود: ${formatUpdateBytes(version.apkSizeBytes)}", style = AppTypography.labelSmall,
                                color = DfThemeColors.textSecondary())
                        }
                    }
                }
            }
            AppUpdateProgress(state)
            when (state.phase) {
                AppUpdatePhase.AwaitingInstallPermission -> DfStatusBanner(
                    title = "یک مرحله تا نصب", message = "در تنظیمات، گزینه «اجازه از این منبع» را روشن کنید و به فایلینگ دیوار برگردید. سپس نصب را تأیید کنید.",
                    tone = DfStatusTone.Info,
                )
                AppUpdatePhase.ReadyToInstall -> DfStatusBanner(
                    message = "فایل نسخه جدید بررسی شده است. برای نصب، دکمه پایین را بزنید.", tone = DfStatusTone.Success,
                )
                AppUpdatePhase.Checking -> CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                else -> Unit
            }
            state.error?.let { DfStatusBanner(message = it, tone = DfStatusTone.Error) }
            if (state.phase == AppUpdatePhase.ReadyToInstall) {
                state.message?.let { Text(it, style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary()) }
            }
            if (state.phase == AppUpdatePhase.Available && !version?.releaseNotes.isNullOrBlank()) {
                Text("تغییرات این نسخه", style = AppTypography.cardTitle, fontWeight = FontWeight.Bold)
                Text(version?.releaseNotes.orEmpty(), style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary())
            }
        }
    }
}
