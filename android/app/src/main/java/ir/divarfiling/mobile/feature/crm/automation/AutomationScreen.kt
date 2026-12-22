package ir.divarfiling.mobile.feature.crm.automation

import ir.divarfiling.mobile.core.design.components.DfStableOutlinedTextField

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.divarfiling.mobile.core.design.*
import ir.divarfiling.mobile.core.design.components.*

private fun digits(n: Int) = DateUtils.toPersianDigits(n.toString())

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AutomationScreen(onBack: () -> Unit, viewModel: AutomationViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var filter by rememberSaveable { mutableStateOf("all") }
    var pendingDelete by remember { mutableStateOf<AutomationRule?>(null) }
    val rules = state.data.rules
    val visible = rules.filter { filter == "all" || (filter == "active") == it.isActive }
    Scaffold(containerColor = DfScreenContainerColor,
        topBar = { DfFeatureHeader("اتوماسیون پیگیری", "مدیریت قوانین مشترک با میزکار", onBack, viewModel::refresh, state.busy) }) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                DfFeatureCard {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        DfFeatureSection("پیگیری بدون فراموشی", icon = DfIcons.Clock)
                        Text("قوانین روی سرور اجرا می‌شوند؛ حتی اگر اپ بسته باشد.", style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary())
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            listOf("کل قوانین" to rules.size, "فعال" to rules.count { it.isActive }, "غیرفعال" to rules.count { !it.isActive }).forEach { (label, count) ->
                                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(if (state.loaded) digits(count) else "—", style = AppTypography.sectionTitle, color = DfThemeColors.primary())
                                    Text(label, style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                                }
                            }
                        }
                        DfFeatureAction("قانون جدید", { viewModel.edit(AutomationRule()) }, Modifier.fillMaxWidth(), enabled = state.loaded && !state.busy)
                    }
                }
            }
            state.error?.let { item { DfErrorBanner(it) } }
            state.message?.let { item { Text(it, color = DfThemeColors.primary(), style = AppTypography.labelLarge) } }
            if (state.busy) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
            if (state.data.presets.isNotEmpty()) item {
                DfFeatureCard {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        DfFeatureSection("شروع سریع")
                        state.data.presets.forEach { preset ->
                            DfFeatureAction(preset.name, { viewModel.edit(preset.draft()) }, Modifier.fillMaxWidth(), secondary = true, enabled = !state.busy)
                            Text(preset.desc, style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                        }
                    }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("all" to "همه", "active" to "فعال", "inactive" to "غیرفعال").forEach { (key, label) ->
                        DfFeatureFilter(filter == key, { filter = key }, label)
                    }
                }
            }
            if (state.loaded && visible.isEmpty()) item { Text("قانونی در این بخش وجود ندارد.", style = AppTypography.bodyDescription) }
            items(visible, key = { it.id }) { rule ->
                DfFeatureCard {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(rule.name, Modifier.weight(1f), style = AppTypography.sectionTitle, color = DfThemeColors.textPrimary())
                            DfFeatureStatus(if (rule.isActive) "فعال" else "خاموش", positive = rule.isActive)
                            Switch(checked = rule.isActive, onCheckedChange = { viewModel.toggle(rule) }, enabled = !state.busy)
                        }
                        Text("اگر: " + digits(rule.triggerDays) + " روز بدون فعالیت", style = AppTypography.labelLarge)
                        Text(rule.triggerStatuses, style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                        HorizontalDivider(color = DfThemeColors.outlineSubtle())
                        Text(if (rule.action == "set_status") "آنگاه: تغییر وضعیت به " + rule.actionStatus else
                            "آنگاه: ایجاد یادآور " + rule.reminderTitle + " · " + digits(rule.reminderDays) + " روز بعد",
                            style = AppTypography.bodyDescription, color = DfThemeColors.textPrimary())
                        Text(DateUtils.formatJalaliDateTime(rule.lastRunAt)?.let { "آخرین اجرا: $it" } ?: "هنوز اجرا نشده", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                        DfFeatureAction("پیش‌نمایش و اجرا", { viewModel.preview(rule) }, Modifier.fillMaxWidth(), enabled = !state.busy, secondary = true)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            DfFeatureAction("ویرایش", { viewModel.edit(rule) }, Modifier.weight(1f), secondary = true, enabled = !state.busy)
                            DfFeatureAction("کپی", { viewModel.edit(rule.copy(id = 0, name = (rule.name.take(110) + " (کپی)"), isActive = false, lastRunAt = null, updatedAt = null)) },
                                Modifier.weight(1f), secondary = true, enabled = !state.busy)
                            DfFeatureAction("حذف", { pendingDelete = rule }, Modifier.weight(1f), secondary = true, enabled = !state.busy && rules.size > 1)
                        }
                    }
                }
            }
            if (rules.size == 1) item { Text("برای توقف آخرین قانون، آن را خاموش کنید.", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary()) }
        }
    }
    state.editor?.let { rule ->
        DfModalBottomSheet(onDismissRequest = { viewModel.edit(null) }, dismissOnScrimOrSwipe = false) {
            AutomationEditor(rule, state.data.statuses, state.busy, state.error, viewModel::change, viewModel::save) { viewModel.edit(null) }
        }
    }
    state.preview?.let { rule ->
        DfModalBottomSheet(onDismissRequest = viewModel::dismissPreview) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                DfFeatureSection("پیش‌نمایش اجرای قانون")
                Text(rule.name, style = AppTypography.sectionTitle)
                Text("مخاطبین واجد شرط: " + (rule.matchCount?.let(::digits) ?: "نامشخص"), style = AppTypography.labelLarge)
                Text("این تعداد تخمینی است؛ اجرای واقعی بر اساس شرایط لحظه اجراست. تغییر وضعیت یا یادآور روی سرور ثبت می‌شود.",
                    style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary())
                DfFeatureAction("تأیید و اجرا", viewModel::run, Modifier.fillMaxWidth(),
                    enabled = rule.isActive && (rule.matchCount ?: 0) > 0 && !state.busy, loading = state.busy)
                DfFeatureAction("انصراف", viewModel::dismissPreview, Modifier.fillMaxWidth(), enabled = !state.busy, secondary = true)
            }
        }
    }
    pendingDelete?.let { rule ->
        DfConfirmBottomSheet(title = "حذف قانون", message = "قانون «" + rule.name + "» حذف شود؟",
            confirmText = "حذف", destructive = true, icon = DfIcons.Trash,
            onConfirm = { pendingDelete = null; viewModel.delete(rule) }, onDismiss = { pendingDelete = null })
    }
}

@Composable
private fun AutomationEditor(rule: AutomationRule, statuses: List<String>, busy: Boolean, error: String?,
    change: (AutomationRule) -> Unit, save: () -> Unit, close: () -> Unit) {
    DfSheetScaffold(title = if (rule.id == 0L) "قانون جدید" else "ویرایش قانون",
        subtitle = "شرط و اقدام خودکار را مشخص کنید", sectionLabel = "CRM", icon = DfIcons.Clock,
        onClose = if (busy) null else close, bodyHeightFraction = 0.82f, footer = {
            DfFeatureSheetActions("ذخیره قانون", save, primaryEnabled = !busy, isSubmitting = busy,
                secondaryText = "انصراف", onSecondary = close)
        }) {
        DfStableOutlinedTextField(rule.name, { change(rule.copy(name = it.take(120))) }, Modifier.fillMaxWidth(),
            label = { Text("نام قانون") }, singleLine = true, enabled = !busy)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("فعال پس از ذخیره", Modifier.weight(1f), style = AppTypography.labelLarge)
            Switch(rule.isActive, { change(rule.copy(isActive = it)) }, enabled = !busy)
        }
        DfFeatureSection("شرط اجرا")
        DayStepper("روز بدون فعالیت", rule.triggerDays, 1..90, busy) { change(rule.copy(triggerDays = it)) }
        statuses.filterNot { it == "بایگانی" }.forEach { status ->
            val selected = rule.triggerStatuses.split(',').map { it.trim() }.filter { it.isNotEmpty() }.toSet()
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(status in selected, { checked -> change(rule.copy(triggerStatuses = (if (checked) selected + status else selected - status).joinToString(","))) }, enabled = !busy)
                Text(status, style = AppTypography.labelLarge)
            }
        }
        DfFeatureSection("اقدام خودکار")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DfFeatureFilter(rule.action == "create_reminder", { change(rule.copy(action = "create_reminder")) }, "یادآور", enabled = !busy)
            DfFeatureFilter(rule.action == "set_status", { change(rule.copy(action = "set_status")) }, "تغییر وضعیت", enabled = !busy)
        }
        if (rule.action == "create_reminder") {
            DfStableOutlinedTextField(rule.reminderTitle, { change(rule.copy(reminderTitle = it.take(200))) }, Modifier.fillMaxWidth(),
                label = { Text("عنوان یادآور") }, enabled = !busy)
            DayStepper("فاصله ایجاد تا سررسید", rule.reminderDays, 0..30, busy) { change(rule.copy(reminderDays = it)) }
        } else {
            statuses.forEach { status ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(rule.actionStatus == status, { change(rule.copy(actionStatus = status)) }, enabled = !busy)
                    Text(status, style = AppTypography.labelLarge)
                }
            }
        }
        error?.let { DfErrorBanner(it) }
    }
}

@Composable
private fun DayStepper(label: String, value: Int, range: IntRange, busy: Boolean, change: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, Modifier.weight(1f), style = AppTypography.labelLarge)
        DfFeatureAction("−", { change(value - 1) }, enabled = !busy && value > range.first, secondary = true)
        Text(digits(value), style = AppTypography.sectionTitle)
        DfFeatureAction("+", { change(value + 1) }, enabled = !busy && value < range.last, secondary = true)
    }
}
