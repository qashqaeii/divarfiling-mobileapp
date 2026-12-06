package ir.divarfiling.mobile.feature.crm.devicecontacts

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfModalBottomSheet
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold
import ir.divarfiling.mobile.core.design.components.DfPrimaryButton
import ir.divarfiling.mobile.core.design.components.DfTextField
import ir.divarfiling.mobile.feature.export.ExportSecurityGate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DeviceContactsSheet(onDismiss: () -> Unit, initialCrmId: Long? = null, viewModel: DeviceContactsViewModel = hiltViewModel()) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    var conflict by remember { mutableStateOf<ContactConflict?>(null) }
    var pendingCompletion by remember { mutableStateOf<ContactConflict?>(null) }
    var ambiguous by remember { mutableStateOf(false) }
    var kind by remember { mutableStateOf("سرنخ") }
    var confirm by remember { mutableStateOf(false) }
    var writeDenied by remember { mutableStateOf(false) }
    var verify by remember { mutableStateOf(false) }
    var denied by remember { mutableStateOf(false) }
    var fromPhone by remember(initialCrmId) { mutableStateOf(initialCrmId == null) }
    var query by remember { mutableStateOf("") }
    var filter by remember(initialCrmId) { mutableStateOf<ContactMatchState?>(if (initialCrmId == null) ContactMatchState.New else null) }
    var selected by remember { mutableStateOf(setOf<Long>()) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        denied = !granted
        if (granted) verify = true
    }
    val writePermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        writeDenied = !granted
        val pending = pendingCompletion
        pendingCompletion = null
        if (granted) { if (pending != null) viewModel.complete(pending, false) else viewModel.transfer(false, selected, kind) }
    }
    DisposableEffect(Unit) { onDispose { viewModel.clear() } }
    val rows = if (fromPhone) state.phone else state.crm.filter { initialCrmId == null || it.id == initialCrmId }
    LaunchedEffect(state.ready, initialCrmId) {
        if (state.ready && initialCrmId != null) selected = rows.filter { it.state == ContactMatchState.New }.map { it.id }.toSet()
    }
    val visible = remember(rows, query, filter) {
        rows.filter { (filter == null || it.state == filter) &&
            (it.name.contains(query.trim(), ignoreCase = true) || it.phones.any { p -> p.contains(query.trim()) }) }
    }
    val selectedNew = rows.filter { it.id in selected && it.state == ContactMatchState.New }.map { it.id }.toSet()
    if (!verify) DfModalBottomSheet(onDismissRequest = { if (!state.transferring) onDismiss() }) {
        DfSheetScaffold(title = "مخاطبین گوشی", subtitle = "بررسی دفترچه تلفن و CRM",
            onClose = if (state.transferring) null else onDismiss, scrollable = false, bodyHeightFraction = .88f, compactContent = true,
            footer = {
                if (state.ready) Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (state.transferring) {
                        LinearProgressIndicator(progress = { state.progress.toFloat() / state.total.coerceAtLeast(1) }, modifier = Modifier.fillMaxWidth())
                        Text("${DateUtils.toPersianDigits(state.progress.toString())} از ${DateUtils.toPersianDigits(state.total.toString())}")
                        TextButton(onClick = viewModel::stopTransfer) { Text("توقف انتقال") }
                    } else {
                        if (fromPhone) ir.divarfiling.mobile.core.design.components.DfDropdown(
                            label = "نوع مخاطب", value = kind,
                            options = ir.divarfiling.mobile.feature.crm.CrmConstants.CUSTOMER_TYPES,
                            enabled = true, onSelect = { kind = it })
                        DfPrimaryButton(text = if (fromPhone) "ورود ${DateUtils.toPersianDigits(selectedNew.size.toString())} مخاطب به CRM" else "ذخیره ${DateUtils.toPersianDigits(selectedNew.size.toString())} مخاطب در گوشی",
                            enabled = selectedNew.isNotEmpty(), onClick = { confirm = true }, modifier = Modifier.fillMaxWidth())
                    }
                }
            }) {
            when {
                state.loading -> {
                    LinearProgressIndicator(Modifier.fillMaxWidth())
                    Text("در حال بررسی مخاطبین…")
                }
                !state.ready -> {
                    Text("برای مقایسه شماره‌ها، دسترسی خواندن مخاطبین و تأیید امنیتی CRM لازم است. در این مرحله هیچ اطلاعاتی منتقل نمی‌شود.")
                    if (denied) Text("مجوز خواندن داده نشده است. در صورت نیاز از تنظیمات گوشی آن را فعال کنید.", color = DfThemeColors.error())
                    state.error?.let { Text(it, color = DfThemeColors.error()) }
                    DfPrimaryButton(text = "بررسی مخاطبین", modifier = Modifier.fillMaxWidth(), onClick = {
                        if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED) verify = true
                        else permission.launch(Manifest.permission.READ_CONTACTS)
                    })
                }
                else -> {
                    if (initialCrmId == null) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(enabled = !state.transferring, selected = fromPhone, onClick = { fromPhone = true; selected = emptySet() },
                            label = { Text("گوشی ← CRM") })
                        FilterChip(enabled = !state.transferring, selected = !fromPhone, onClick = { fromPhone = false; selected = emptySet() },
                            label = { Text("CRM ← گوشی") })
                    }
                    if (writeDenied) Text("مجوز نوشتن مخاطبین داده نشده است.", color = DfThemeColors.error())
                    state.report?.let { report ->
                        Text("ثبت: ${DateUtils.toPersianDigits(report.created.toString())} · تکراری: ${DateUtils.toPersianDigits(report.duplicate.toString())} · نامعتبر: ${DateUtils.toPersianDigits(report.invalid.toString())} · ناموفق: ${DateUtils.toPersianDigits(report.failed.toString())} · پردازش نشده: ${DateUtils.toPersianDigits(report.unprocessed.toString())}", style = AppTypography.labelSmall)
                        TextButton(enabled = !state.transferring, onClick = { selected = emptySet(); viewModel.load() }) { Text("بررسی مجدد") }
                    }
                    Text("گوشی: ${DateUtils.toPersianDigits(state.phone.size.toString())} · CRM: ${DateUtils.toPersianDigits(state.crm.size.toString())}",
                        style = AppTypography.labelSmall)
                    DfTextField(value = query, onValueChange = { query = it }, placeholder = "نام یا شماره تماس")
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf(null to "همه", ContactMatchState.New to "جدید", ContactMatchState.Shared to "مشترک", ContactMatchState.Conflict to "اختلاف").forEach { (key, label) ->
                            FilterChip(enabled = !state.transferring, selected = filter == key, onClick = { filter = key }, label = { Text(label) })
                        }
                    }
                    TextButton(enabled = !state.transferring, onClick = { selected = selected + visible.filter { it.state == ContactMatchState.New }.map { it.id } }) { Text("انتخاب همه جدیدها") }
                    LazyColumn(Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (visible.isEmpty()) item { Text(if (initialCrmId != null) "مخاطب در فهرست شخصی قابل انتقال یافت نشد یا با فیلتر فعلی منطبق نیست." else "موردی یافت نشد.") }
                        items(visible, key = { it.id }) { row ->
                            Surface(shape = MaterialTheme.shapes.medium, color = DfThemeColors.surfaceVariant()) {
                                Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(checked = row.id in selected, enabled = !state.transferring && row.state == ContactMatchState.New,
                                        onCheckedChange = { checked -> selected = if (checked) selected + row.id else selected - row.id })
                                    Column(Modifier.weight(1f)) {
                                        Text(row.name, style = AppTypography.cardTitle)
                                        Text(row.phones.joinToString(" · "), style = AppTypography.labelSmall)
                                    }
                                    if (row.state == ContactMatchState.Conflict) TextButton(enabled = !state.transferring, onClick = {
                                        conflict = conflictFor(row, fromPhone, state.phone, state.crm)
                                        ambiguous = conflict == null
                                    }) { Text("بررسی") } else Text(when(row.state) {
                                        ContactMatchState.New -> "جدید"
                                        ContactMatchState.Shared -> "مشترک"
                                        ContactMatchState.Conflict -> "اختلاف"
                                        ContactMatchState.Invalid -> "نامعتبر"
                                    }, style = AppTypography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    if (ambiguous) AlertDialog(onDismissRequest = { ambiguous = false },
        title = { Text("تطبیق مبهم") }, text = { Text("شماره به چند مخاطب مرتبط است یا تطبیق یکتا نیست. برای حفظ اطلاعات، تکمیل خودکار مجاز نیست.") },
        confirmButton = { TextButton(onClick = { ambiguous = false }) { Text("متوجه شدم") } })
    conflict?.let { item ->
        AlertDialog(onDismissRequest = { conflict = null }, title = { Text("بررسی اختلاف اطلاعات") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("گوشی: ${item.phone.name}", style = AppTypography.cardTitle)
                    Text(item.phone.phones.joinToString(" · "))
                    HorizontalDivider()
                    Text("CRM: ${item.crm.name}", style = AppTypography.cardTitle)
                    Text(item.crm.phones.joinToString(" · "))
                    Text("نام و شماره‌های موجود حفظ می‌شوند. فقط شماره‌های مفقود با تأیید شما اضافه می‌شوند.", style = AppTypography.labelSmall)
                    if (item.toCrm.isNotEmpty()) TextButton(onClick = { conflict = null; viewModel.complete(item, true) }) { Text("افزودن ${item.toCrm.joinToString("، ")} به CRM") }
                    if (item.toPhone.isNotEmpty()) TextButton(onClick = {
                        conflict = null
                        if (ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_CONTACTS) == PackageManager.PERMISSION_GRANTED) viewModel.complete(item, false)
                        else { pendingCompletion = item; writePermission.launch(Manifest.permission.WRITE_CONTACTS) }
                    }) { Text("افزودن ${item.toPhone.joinToString("، ")} به گوشی") }
                    if (item.toCrm.isEmpty() && item.toPhone.isEmpty()) Text("شماره قابل افزودن وجود ندارد یا ظرفیت CRM کافی نیست.")
                }
            }, confirmButton = { TextButton(onClick = { conflict = null }) { Text("حفظ اطلاعات فعلی") } })
    }
    if (confirm) AlertDialog(
        onDismissRequest = { confirm = false },
        title = { Text("تأیید انتقال مخاطبین") },
        text = { Text(if (fromPhone) "نام و حداکثر دو شماره مخاطبین انتخابی به CRM ارسال می‌شود. موارد دارای بیش از دو شماره ثبت نمی‌شوند." else "نام و شماره مخاطبین انتخابی در دفترچه تلفن دستگاه ذخیره می‌شود. اطلاعات موجود بازنویسی نمی‌شود.") },
        confirmButton = { TextButton(onClick = {
            confirm = false
            if (fromPhone) viewModel.transfer(true, selectedNew, kind)
            else if (ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_CONTACTS) == PackageManager.PERMISSION_GRANTED)
                viewModel.transfer(false, selectedNew, kind)
            else writePermission.launch(Manifest.permission.WRITE_CONTACTS)
        }) { Text("تأیید انتقال") } },
        dismissButton = { TextButton(onClick = { confirm = false }) { Text("انصراف") } },
    )
    ExportSecurityGate(visible = verify, exportLabel = "بررسی مخاطبین گوشی",
        onVerified = { verify = false; viewModel.load() },
        onDismiss = { verify = false })
}
