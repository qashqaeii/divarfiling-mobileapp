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
internal fun DeviceContactsSheet(onDismiss: () -> Unit, viewModel: DeviceContactsViewModel = hiltViewModel()) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    var authorized by remember { mutableStateOf(false) }
    var verify by remember { mutableStateOf(false) }
    var denied by remember { mutableStateOf(false) }
    var fromPhone by remember { mutableStateOf(true) }
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf<ContactMatchState?>(ContactMatchState.New) }
    var selected by remember { mutableStateOf(setOf<Long>()) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        denied = !granted
        if (granted) verify = true
    }
    DisposableEffect(Unit) { onDispose { viewModel.clear() } }
    val rows = if (fromPhone) state.phone else state.crm
    val visible = remember(rows, query, filter) {
        rows.filter { (filter == null || it.state == filter) &&
            (it.name.contains(query.trim(), ignoreCase = true) || it.phones.any { p -> p.contains(query.trim()) }) }
    }
    if (!verify) DfModalBottomSheet(onDismissRequest = onDismiss) {
        DfSheetScaffold(title = "مخاطبین گوشی", subtitle = "بررسی دفترچه تلفن و CRM",
            onClose = onDismiss, scrollable = false, bodyHeightFraction = .88f, compactContent = true,
            footer = {
                if (state.ready) Text("${DateUtils.toPersianDigits(selected.size.toString())} مخاطب انتخاب شده · انتقال در مرحله بعد فعال می‌شود",
                    style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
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
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = fromPhone, onClick = { fromPhone = true; selected = emptySet() },
                            label = { Text("گوشی ← CRM") })
                        FilterChip(selected = !fromPhone, onClick = { fromPhone = false; selected = emptySet() },
                            label = { Text("CRM ← گوشی") })
                    }
                    Text("گوشی: ${DateUtils.toPersianDigits(state.phone.size.toString())} · CRM: ${DateUtils.toPersianDigits(state.crm.size.toString())}",
                        style = AppTypography.labelSmall)
                    DfTextField(value = query, onValueChange = { query = it }, placeholder = "نام یا شماره تماس")
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf(null to "همه", ContactMatchState.New to "جدید", ContactMatchState.Shared to "مشترک", ContactMatchState.Conflict to "اختلاف").forEach { (key, label) ->
                            FilterChip(selected = filter == key, onClick = { filter = key }, label = { Text(label) })
                        }
                    }
                    TextButton(onClick = { selected = selected + visible.filter { it.state == ContactMatchState.New }.map { it.id } }) { Text("انتخاب همه جدیدها") }
                    LazyColumn(Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (visible.isEmpty()) item { Text("موردی یافت نشد.") }
                        items(visible, key = { it.id }) { row ->
                            Surface(shape = MaterialTheme.shapes.medium, color = DfThemeColors.surfaceVariant()) {
                                Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(checked = row.id in selected, enabled = row.state == ContactMatchState.New,
                                        onCheckedChange = { checked -> selected = if (checked) selected + row.id else selected - row.id })
                                    Column(Modifier.weight(1f)) {
                                        Text(row.name, style = AppTypography.cardTitle)
                                        Text(row.phones.joinToString(" · "), style = AppTypography.labelSmall)
                                    }
                                    Text(when(row.state) {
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
    ExportSecurityGate(visible = verify, exportLabel = "بررسی مخاطبین گوشی",
        onVerified = { verify = false; authorized = true; viewModel.load() },
        onDismiss = { verify = false })
}
