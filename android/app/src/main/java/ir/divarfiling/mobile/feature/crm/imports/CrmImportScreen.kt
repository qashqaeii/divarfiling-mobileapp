package ir.divarfiling.mobile.feature.crm.imports

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.TextButton
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.divarfiling.mobile.core.design.*
import ir.divarfiling.mobile.core.design.components.*

private fun number(n: Int) = DateUtils.toPersianDigits(n.toString())

@Composable
fun CrmImportScreen(onBack: () -> Unit, onContacts: () -> Unit, onProperties: () -> Unit,
    viewModel: CrmImportViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var confirm by remember { mutableStateOf(false) }
    var showTemplate by remember(state.kind, state.zonkan) { mutableStateOf(false) }
    var showErrors by remember(state.result) { mutableStateOf(false) }
    val locked = state.busy || state.selecting || state.templateBusy
    val canSubmit = state.uri != null && !locked && state.result == null && (!state.zonkan || state.selectedSheets.isNotEmpty())
    val selectedRows = state.sheets.filter { it.name in state.selectedSheets }.sumOf { it.eligible }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let(viewModel::select)
    }
    val templatePicker = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        viewModel.savePreparedTemplate(uri)
    }
    val excelPicker = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")) { uri ->
        viewModel.savePreparedTemplate(uri)
    }
    LaunchedEffect(state.templateReadyFilename) {
        val name = state.templateReadyFilename ?: return@LaunchedEffect
        viewModel.consumeTemplatePicker()
        if (name.endsWith(".xlsx")) excelPicker.launch(name) else templatePicker.launch(name)
    }
    Scaffold(containerColor = DfScreenContainerColor,
        topBar = { DfFeatureHeader("ورود گروهی اطلاعات", state.kind.label, onBack, headerAction = {
            ir.divarfiling.mobile.feature.crm.components.CrmContextHelp("ورود اطلاعات", listOf(
                "انتخاب مقصد و مبدأ" to "املاک یا مخاطبین را انتخاب کنید. برای فایل استاندارد از قالب همان بخش و برای خروجی زونکن از گزینه زونکن استفاده کنید.",
                "برگه‌های زونکن" to "پس از بررسی فایل XLSX، برگه‌های قابل ورود و تعداد ردیف‌ها نمایش داده می‌شوند. فقط برگه‌های مورد نیاز را انتخاب کنید.",
                "محدودیت فایل" to "حداکثر حجم ۲ مگابایت و تعداد ۱۰۰۰ ردیف است. فایل استاندارد CSV یا XLSX و فایل زونکن XLSX است.",
                "تأیید و نتیجه" to "پس از تأیید، نتیجه ثبت، موارد تکراری و خطاهای احتمالی را بررسی کنید. برای اصلاح خطاها، فایل را اصلاح و دوباره انتخاب کنید."
            ))
        }) },
        bottomBar = {
            if (state.result == null) {
                androidx.compose.material3.Surface {
                    Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        DfFeatureAction(if (state.busy) "در حال ورود اطلاعات…" else "تأیید و شروع ورود",
                            { confirm = true }, Modifier.fillMaxWidth(), enabled = canSubmit, loading = state.busy)
                    }
                }
            }
        }) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                DfFeatureCard {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        DfFeatureSection("انتخاب مقصد")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            CrmImportKind.entries.forEach { kind ->
                                DfFeatureFilter(state.kind == kind, { viewModel.chooseKind(kind) }, kind.label, modifier = Modifier.weight(1f), enabled = !state.busy && !state.selecting && !state.templateBusy)
                            }
                        }
                        run {
                            DfFeatureSection("مبدأ اطلاعات")
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                DfFeatureFilter(!state.zonkan, { viewModel.chooseSource(false) }, "اکسل استاندارد", modifier = Modifier.weight(1f), enabled = !state.busy && !state.selecting && !state.templateBusy)
                                DfFeatureFilter(state.zonkan, { viewModel.chooseSource(true) }, "زونکن", modifier = Modifier.weight(1f), enabled = !state.busy && !state.selecting && !state.templateBusy)
                            }
                        }
                        if (state.zonkan) Text("خروجی XLSX زونکن را انتخاب کنید و برگه‌های مورد نظر را مشخص کنید.", style = AppTypography.bodyDescription)
                        Text(if (state.zonkan) "XLSX · حداکثر ۲ مگابایت و ۱۰۰۰ ردیف" else "CSV یا XLSX · حداکثر ۲ مگابایت و ۱۰۰۰ ردیف",
                            style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                        if (state.kind == CrmImportKind.PROPERTIES) Text("املاک واردشده به‌صورت پیش‌نویس ثبت می‌شوند.", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                        if (!state.zonkan) {
                        TextButton(onClick = { showTemplate = !showTemplate }, enabled = !locked) { Text(if (showTemplate) "بستن راهنما و قالب" else "راهنما و دانلود قالب") }
                        if (showTemplate) {
                        Text("ستون‌ها را مطابق قالب استاندارد تکمیل کنید.",
                            style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary())
                        Text("ستون الزامی: " + if (state.kind == CrmImportKind.CONTACTS) "نام" else "عنوان",
                            style = AppTypography.labelLarge, color = DfThemeColors.textPrimary())
                        if (state.kind == CrmImportKind.CONTACTS) {
                            Text("قالب کامل: اطلاعات هویتی و ارتباطی، بودجه، محدوده، ویژگی‌های ملک و ترجیحات سازنده. فقط برگه مخاطبین را تکمیل کنید؛ راهنما و نمونه جدا هستند.",
                                style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary())
                            DfFeatureAction("دانلود قالب اکسل · ۵۳ ستون", {
                                viewModel.prepareTemplate(excel = true)
                            }, Modifier.fillMaxWidth(),
                                enabled = !state.busy && !state.selecting && !state.templateBusy, loading = state.templateBusy)
                            Text("مبلغ‌ها به تومان؛ تاریخ شمسی یا میلادی. ردیف‌های نامعتبر با ذکر ستون گزارش می‌شوند.",
                                style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                        } else {
                            Text("نمونه ستون‌ها: " + state.kind.template.replace(",", "، "), style = AppTypography.labelSmall,
                                color = DfThemeColors.textSecondary())
                        }
                        DfFeatureAction("دانلود قالب استاندارد CSV", {
                            viewModel.prepareTemplate()
                        }, Modifier.fillMaxWidth(), secondary = true,
                            enabled = !state.busy && !state.selecting && !state.templateBusy, loading = state.templateBusy && state.kind == CrmImportKind.PROPERTIES)
                        }
                        state.templateMessage?.let { Text(it, style = AppTypography.labelSmall, color = DfThemeColors.success()) }
                        }
                    }
                }
            }
            item {
                DfFeatureCard {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        DfFeatureSection("فایل ورودی")
                        if (state.filename.isNotBlank()) {
                            Text(state.filename, style = AppTypography.labelLarge, color = DfThemeColors.textPrimary(), maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Text("مقصد: " + state.kind.label, style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                            if (state.result == null) DfFeatureAction("حذف فایل انتخاب‌شده", viewModel::reset,
                                Modifier.fillMaxWidth(), secondary = true,
                                enabled = !state.busy && !state.selecting && !state.templateBusy)
                        }
                        DfFeatureAction(if (state.filename.isBlank()) "انتخاب فایل" else "تغییر فایل",
                            { picker.launch(arrayOf("text/*", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "application/octet-stream")) },
                            Modifier.fillMaxWidth(), enabled = !state.busy && !state.selecting && !state.templateBusy, secondary = true, icon = DfIcons.Upload)
                        Text(if (state.zonkan) "برای شناسایی برگه‌ها، فایل به سرور ارسال می‌شود؛ ثبت اطلاعات فقط پس از تأیید شماست." else "ثبت اطلاعات فقط پس از تأیید شما انجام می‌شود.",
                            style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary())
                        if (state.zonkan && state.sheets.isNotEmpty()) {
                            DfFeatureSection("برگه‌های فایل", detail = number(state.selectedSheets.size) + " برگه · " + number(selectedRows) + " رکورد قابل ورود")
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                androidx.compose.material3.TextButton(onClick = { viewModel.selectAllSheets(true) }, enabled = !state.busy && state.result == null) { Text("انتخاب همه") }
                                androidx.compose.material3.TextButton(onClick = { viewModel.selectAllSheets(false) }, enabled = !state.busy && state.result == null) { Text("لغو انتخاب") }
                            }
                            state.sheets.forEachIndexed { index, sheet ->
                                if (index > 0) HorizontalDivider()
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    androidx.compose.material3.Checkbox(
                                        checked = sheet.name in state.selectedSheets,
                                        onCheckedChange = { viewModel.toggleSheet(sheet.name) },
                                        enabled = sheet.supported && sheet.eligible > 0 && !state.busy && state.result == null)
                                    Column(Modifier.weight(1f)) {
                                        Text(sheet.name, style = AppTypography.labelLarge)
                                        Text("کل: " + number(sheet.total) + " · قابل ورود: " + number(sheet.eligible) + " · خارج از ورود: " + number(sheet.excluded), style = AppTypography.labelSmall)
                                        if (!sheet.supported) Text("برگه پشتیبانی نمی‌شود", style = AppTypography.labelSmall)
                                    }
                                }
                            }
                            if (state.selectedSheets.isEmpty()) Text("حداقل یک برگه قابل ورود انتخاب کنید.", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                        }
                        if (state.busy || state.selecting) {
                            LinearProgressIndicator(Modifier.fillMaxWidth())
                            Text(if (state.selecting) "در حال بررسی فایل…" else "در حال ورود اطلاعات؛ لطفاً منتظر بمانید.",
                                style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                        }
                    }
                }
            }
            state.error?.let { item { DfErrorBanner(it) } }
            state.result?.let { result ->
                item {
                    DfFeatureCard {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            DfFeatureSection(if (result.replayed) "رسید ورود قبلی" else "نتیجه ورود فایل")
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                listOf("ثبت‌شده" to result.created, "ردشده" to result.skipped, "کل ردیف‌ها" to result.totalRows).forEach { (label, count) ->
                                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(number(count), style = AppTypography.sectionTitle, color = DfThemeColors.primary())
                                        Text(label, style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                                    }
                                }
                            }
                            result.duplicates?.let { Text("تکراری: " + number(it), style = AppTypography.labelSmall) }
                            result.invalidRows?.let { Text("نامعتبر: " + number(it), style = AppTypography.labelSmall) }
                            result.visibleCreated?.let { Text("قابل مشاهده در فهرست: " + number(it), style = AppTypography.labelSmall) }
                            if (result.errors.isNotEmpty()) {
                                TextButton(onClick = { showErrors = !showErrors }) { Text((if (showErrors) "بستن جزئیات خطاها" else "مشاهده جزئیات خطاها") + " (" + number(result.errors.size) + ")") }
                                if (showErrors) result.errors.forEach { Text(it, style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary()) }
                            }
                            DfFeatureAction("مشاهده فهرست", if (state.kind == CrmImportKind.CONTACTS) onContacts else onProperties, Modifier.fillMaxWidth())
                            DfFeatureAction("ورود فایل دیگر", viewModel::reset, Modifier.fillMaxWidth(), secondary = true)
                        }
                    }
                }
            }
        }
    }
    if (confirm && canSubmit) DfConfirmBottomSheet(title = "ورود اطلاعات", message = "فایل «" + state.filename + "» در بخش " + state.kind.label + " وارد شود؟",
        confirmText = "شروع ورود", destructive = false, icon = DfIcons.Check,
        onConfirm = { confirm = false; viewModel.submit() }, onDismiss = { confirm = false })
}
