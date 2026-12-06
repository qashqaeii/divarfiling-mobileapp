package ir.divarfiling.mobile.feature.crm.devicecontacts

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import ir.divarfiling.mobile.core.design.DfIcons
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
            (it.name.contains(query.trim(), ignoreCase = true) || it.phones.any { p -> searchPhone(p).contains(searchPhone(query)) && searchPhone(query).isNotEmpty() }) }
    }
    val selectedNew = rows.filter { it.id in selected && it.state == ContactMatchState.New && (!fromPhone || it.phones.size in 1..2) }.map { it.id }.toSet()
    val eligible = visible.filter { it.state == ContactMatchState.New && (!fromPhone || it.phones.size in 1..2) }.map { it.id }.toSet()
    val allSelected = eligible.isNotEmpty() && selected.containsAll(eligible)
    val counts = remember(rows) { rows.groupingBy { it.state }.eachCount() }
    if (!verify) DfModalBottomSheet(onDismissRequest = { if (!state.transferring) onDismiss() }) {
        DfSheetScaffold(
            title = if (initialCrmId != null) "ذخیره در مخاطبین گوشی" else "مخاطبین گوشی",
            subtitle = if (state.ready) null else "انتقال امن و انتخابی",
            onClose = if (state.transferring) null else onDismiss,
            scrollable = false, bodyHeightFraction = .92f, compactContent = true,
            footer = {
                if (state.ready) {
                    if (state.transferring) TransferProgress(state, viewModel::stopTransfer)
                    else Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text("${faCount(selectedNew.size)} مخاطب انتخاب‌شده", Modifier.weight(1f),
                                style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                            if (selected.isNotEmpty()) TextButton(onClick = { selected = emptySet() }) { Text("لغو انتخاب") }
                        }
                        DfPrimaryButton(
                            text = if (selectedNew.isEmpty()) "ابتدا مخاطب انتخاب کنید" else if (fromPhone) "ورود ${faCount(selectedNew.size)} مخاطب به CRM" else "ذخیره ${faCount(selectedNew.size)} مخاطب در گوشی",
                            enabled = selectedNew.isNotEmpty(), onClick = { confirm = true }, modifier = Modifier.fillMaxWidth())
                    }
                }
            },
        ) {
            when {
                state.loading -> TransferIntro(
                    loading = true, denied = false, error = null, onStart = {}, onSettings = {})
                !state.ready -> TransferIntro(
                    loading = false, denied = denied, error = state.error,
                    onStart = {
                        if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED) verify = true
                        else permission.launch(Manifest.permission.READ_CONTACTS)
                    },
                    onSettings = {
                        context.startActivity(android.content.Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            android.net.Uri.fromParts("package", context.packageName, null)))
                    },
                )
                else -> {
                    LazyColumn(Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        if (initialCrmId == null) item(key = "direction") {
                            TransferDirection(fromPhone, !state.transferring, state.phone.size, state.crm.size) { next ->
                                fromPhone = next; selected = emptySet(); query = ""; filter = ContactMatchState.New
                            }
                        }
                        if (writeDenied) item(key = "permission") {
                            TransferNotice("دسترسی نوشتن مخاطبین داده نشده است.", DfThemeColors.warning())
                        }
                        state.report?.let { report -> item(key = "report") {
                            TransferReportCard(report, enabled = !state.transferring,
                                onRefresh = { selected = emptySet(); verify = true })
                        } }
                        if (initialCrmId == null) {
                            item(key = "search") {
                                DfTextField(value = query, onValueChange = { query = it }, placeholder = "نام یا شماره تماس",
                                    enabled = !state.transferring,
                                    leadingIcon = { Icon(DfIcons.Search, null) },
                                    trailingIcon = if (query.isNotEmpty()) {{ IconButton(onClick = { query = "" }) { Icon(DfIcons.X, "پاک کردن جستجو") } }} else null)
                            }
                            item(key = "filters") {
                                androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(listOf(null to "همه", ContactMatchState.New to "جدید", ContactMatchState.Shared to "مشترک", ContactMatchState.Conflict to "اختلاف", ContactMatchState.Invalid to "نامعتبر")) { (key, label) ->
                                        FilterChip(enabled = !state.transferring, selected = filter == key, onClick = { filter = key },
                                            label = { Text("$label ${faCount(if (key == null) rows.size else counts[key] ?: 0)}") })
                                    }
                                }
                            }
                            item(key = "selection") {
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Text("${faCount(visible.size)} مخاطب", Modifier.weight(1f), style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                                    TextButton(enabled = !state.transferring && eligible.isNotEmpty(),
                                        onClick = { selected = if (allSelected) selected - eligible else selected + eligible }) {
                                        Text(if (allSelected) "لغو انتخاب نتایج" else "انتخاب جدیدهای این فهرست", style = AppTypography.labelSmall)
                                    }
                                }
                            }
                        }
                        if (visible.isEmpty()) item(key = "empty") {
                            TransferEmpty(if (initialCrmId != null) "مخاطب قابل انتقال در فهرست شخصی یافت نشد." else "مخاطبی مطابق فیلتر فعلی یافت نشد.",
                                onReset = if (initialCrmId == null) ({ query = ""; filter = null }) else null)
                        }
                        items(visible, key = { "contact-${it.id}" }) { row ->
                            TransferContactCard(row, selected = row.id in selectedNew,
                                enabled = !state.transferring, tooManyPhones = fromPhone && row.phones.size > 2,
                                onSelect = { selected = if (row.id in selected) selected - row.id else selected + row.id },
                                onReview = {
                                    conflict = conflictFor(row, fromPhone, state.phone, state.crm)
                                    ambiguous = conflict == null
                                })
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
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ConflictSide("دفترچه تلفن", item.phone, item.toCrm)
                    ConflictSide("فایلینگ دیوار", item.crm, item.toPhone)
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
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("${faCount(selectedNew.size)} مخاطب انتخاب شده", style = AppTypography.cardTitle)
                Text(if (fromPhone) "نام و شماره‌ها به CRM منتقل می‌شوند؛ اطلاعات قبلی محفوظ است." else "نام و شماره‌ها در دفترچه تلفن دستگاه ذخیره می‌شوند؛ اطلاعات قبلی محفوظ است.")
                if (fromPhone) ir.divarfiling.mobile.core.design.components.DfDropdown(
                    label = "نوع مخاطب", value = kind,
                    options = ir.divarfiling.mobile.feature.crm.CrmConstants.CUSTOMER_TYPES,
                    enabled = true, onSelect = { kind = it })
            }
        },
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
