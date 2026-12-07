package ir.divarfiling.mobile.feature.crm.devicecontacts

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfModalBottomSheet
import ir.divarfiling.mobile.core.design.components.DfPrimaryButton
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold

/** Single-record entry uses one bounded scroll container throughout its lifecycle.
 * The authenticated catalog and write engine remain identical to bulk transfer. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SingleDeviceContactSheet(
    crmId: Long,
    onDismiss: () -> Unit,
    viewModel: DeviceContactsViewModel = hiltViewModel(key = "single-device-contact-$crmId"),
) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    var denied by remember { mutableStateOf(false) }
    var writeDenied by remember { mutableStateOf(false) }
    var pendingWrite by remember { mutableStateOf(false) }
    var requestWrite by remember { mutableStateOf(false) }
    var pendingConflict by remember { mutableStateOf<ContactConflict?>(null) }
    var review by remember { mutableStateOf(false) }
    val row = state.crm.firstOrNull { it.id == crmId }
    val conflict = remember(row, state.phone, state.crm) {
        row?.takeIf { it.state == ContactMatchState.Conflict }?.let {
            conflictFor(it, false, state.phone, state.crm)
        }
    }
    fun has(permission: String) = ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
    fun openSettings() {
        context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null)))
    }
    val readPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        denied = !granted
        if (granted) viewModel.load()
    }
    val writePermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        writeDenied = !granted
        val item = pendingConflict
        pendingConflict = null
        pendingWrite = false
        if (granted) {
            if (item != null) viewModel.complete(item, false)
            else viewModel.transfer(false, setOf(crmId), "سرنخ")
        }
    }
    LaunchedEffect(requestWrite) {
        if (requestWrite) {
            withFrameNanos { }
            requestWrite = false
            writePermission.launch(Manifest.permission.WRITE_CONTACTS)
        }
    }
    DisposableEffect(crmId) { onDispose { viewModel.clear() } }
    LaunchedEffect(crmId) { if (has(Manifest.permission.READ_CONTACTS)) viewModel.load() }

    fun save(item: ContactConflict? = null) {
        if (pendingWrite || state.transferring || state.needsRefresh) return
        writeDenied = false
        if (has(Manifest.permission.WRITE_CONTACTS)) {
            if (item != null) viewModel.complete(item, false)
            else viewModel.transfer(false, setOf(crmId), "سرنخ")
        } else {
            pendingWrite = true
            pendingConflict = item
            requestWrite = true
        }
    }

    DfModalBottomSheet(onDismissRequest = onDismiss, dismissOnScrimOrSwipe = false) {
        DfSheetScaffold(
            title = "ذخیره در مخاطبین گوشی",
            onClose = if (state.transferring || pendingWrite) null else onDismiss,
            scrollable = true,
            bodyHeightFraction = .82f,
            compactContent = true,
            footer = {
                when {
                    state.transferring -> TransferProgress(state, viewModel::stopTransfer)
                    state.report != null -> Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        DfPrimaryButton(text = "بستن", onClick = onDismiss, modifier = Modifier.fillMaxWidth())
                        val report = state.report
                        if (report != null && report.failed + report.invalid + report.unprocessed + report.uncertain > 0) {
                            TextButton(onClick = { review = false; viewModel.load() }, modifier = Modifier.fillMaxWidth()) { Text("بررسی مجدد") }
                        }
                    }
                    state.ready && row?.state == ContactMatchState.New -> {
                        DfPrimaryButton(text = if (pendingWrite) "در انتظار مجوز گوشی" else "ذخیره در گوشی",
                            enabled = !pendingWrite && !state.needsRefresh, onClick = { save() }, modifier = Modifier.fillMaxWidth())
                    }
                    state.ready && review && conflict != null && conflict.toPhone.isNotEmpty() -> {
                        DfPrimaryButton(text = "افزودن شماره‌های مفقود", enabled = !pendingWrite && !state.needsRefresh,
                            onClick = { save(conflict) }, modifier = Modifier.fillMaxWidth())
                    }
                    state.ready -> DfPrimaryButton(text = "بستن", onClick = onDismiss, modifier = Modifier.fillMaxWidth())
                }
            },
        ) {
            val report = state.report
            when {
                state.loading -> TransferIntro(true, false, null, {}, {})
                !state.ready -> TransferIntro(false, denied, state.error,
                    onStart = { if (has(Manifest.permission.READ_CONTACTS)) viewModel.load() else readPermission.launch(Manifest.permission.READ_CONTACTS) },
                    onSettings = ::openSettings)
                state.transferring -> {
                    Text("در حال ذخیره مخاطب در گوشی…", style = AppTypography.cardTitle)
                    Text("نام و شماره تماس در دفترچه تلفن ثبت می‌شود.", style = AppTypography.bodyDescription)
                }
                report != null -> TransferReportCard(report)
                row == null -> TransferEmpty("این مخاطب در فهرست شخصی قابل انتقال یافت نشد.", null)
                else -> {
                    TransferContactCard(row, selected = row.state == ContactMatchState.New, enabled = !pendingWrite,
                        tooManyPhones = false, onSelect = {}, onReview = { review = true })
                    when (row.state) {
                        ContactMatchState.New -> TransferNotice("با انتخاب ذخیره، نام و شماره‌ها به دفترچه تلفن اضافه می‌شوند.", DfThemeColors.primary())
                        ContactMatchState.Shared -> TransferNotice("این مخاطب از قبل در گوشی شما وجود دارد.", DfThemeColors.success())
                        ContactMatchState.Invalid -> TransferNotice("شماره معتبر برای ذخیره وجود ندارد.", DfThemeColors.error())
                        ContactMatchState.Conflict -> if (review) {
                            if (conflict == null) TransferNotice("تطبیق شماره مبهم است؛ اطلاعات قبلی تغییر نمی‌کند.", DfThemeColors.warning())
                            else {
                                ConflictSide("دفترچه تلفن", conflict.phone, emptyList())
                                ConflictSide("CRM", conflict.crm, conflict.toPhone)
                                if (conflict.toPhone.isEmpty()) TransferNotice("شماره جدیدی برای افزودن به گوشی وجود ندارد.", DfThemeColors.textSecondary())
                                else TransferNotice("فقط شماره‌های مفقود اضافه می‌شوند؛ نام و شماره‌های قبلی محفوظ می‌مانند.", DfThemeColors.primary())
                            }
                        } else TransferNotice("شماره مشترک پیدا شد. برای مقایسه، بررسی را انتخاب کنید.", DfThemeColors.warning())
                    }
                    if (writeDenied) {
                        TransferNotice("مجوز نوشتن مخاطبین داده نشده است.", DfThemeColors.warning())
                        TextButton(onClick = ::openSettings) { Text("تنظیمات دسترسی گوشی") }
                    }
                }
            }
        }
    }
}
