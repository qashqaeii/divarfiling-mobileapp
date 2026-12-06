package ir.divarfiling.mobile.feature.crm.devicecontacts

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfPrimaryButton

internal fun faCount(value: Int) = DateUtils.toPersianDigits(value.toString())
internal fun searchPhone(value: String): String = value.mapNotNull { c ->
    Character.digit(c, 10).takeIf { it >= 0 }?.let { ('0'.code + it).toChar() }
}.joinToString("")

@Composable
internal fun TransferDirection(fromPhone: Boolean, enabled: Boolean, phoneCount: Int, crmCount: Int, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(true to "ورود از گوشی", false to "انتقال به گوشی").forEach { (direction, title) ->
            val active = direction == fromPhone
            val tone = if (active) DfThemeColors.primary() else DfThemeColors.textSecondary()
            Surface(modifier = Modifier.weight(1f), onClick = { onChange(direction) }, enabled = enabled,
                shape = MaterialTheme.shapes.medium,
                color = if (active) DfThemeColors.primaryContainer() else DfThemeColors.surfaceVariant(),
                border = BorderStroke(1.dp, if (active) tone else MaterialTheme.colorScheme.outlineVariant)) {
                Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Icon(if (direction) DfIcons.Download else DfIcons.Smartphone, null, tint = tone, modifier = Modifier.size(18.dp))
                        Text(title, style = AppTypography.labelSmall, color = tone)
                    }
                    Text("${faCount(if (direction) phoneCount else crmCount)} مخاطب", style = AppTypography.cardTitle, color = DfThemeColors.textPrimary())
                }
            }
        }
    }
}

@Composable
internal fun TransferNotice(message: String, color: Color) {
    Surface(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium, color = color.copy(alpha = .09f)) {
        Text(message, Modifier.padding(12.dp), style = AppTypography.bodyDescription, color = color)
    }
}

@Composable
internal fun TransferIntro(loading: Boolean, denied: Boolean, error: String?, onStart: () -> Unit, onSettings: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(shape = MaterialTheme.shapes.large, color = DfThemeColors.primaryContainer()) {
            Icon(DfIcons.Smartphone, null, tint = DfThemeColors.primary(), modifier = Modifier.padding(16.dp).size(28.dp))
        }
        Text(if (loading) "در حال مقایسه مخاطبین" else "دفترچه تلفن، در کنار CRM", style = AppTypography.cardTitle)
        Text(if (loading) "شماره‌ها بررسی می‌شوند؛ هیچ اطلاعاتی تغییر نمی‌کند." else "مخاطبین جدید و مشترک را پیدا کنید و فقط موارد انتخابی را انتقال دهید.", style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary())
        if (loading) LinearProgressIndicator(Modifier.fillMaxWidth()) else {
            TransferNotice("فقط با اجازه شما به مخاطبین گوشی دسترسی داریم. هیچ اطلاعاتی بدون انتخاب و تأیید منتقل نمی‌شود.", DfThemeColors.primary())
            if (denied) TransferNotice("دسترسی خواندن داده نشده است.", DfThemeColors.warning())
            error?.let { TransferNotice(it, DfThemeColors.error()) }
            DfPrimaryButton(text = if (error == null) "شروع بررسی مخاطبین" else "تلاش مجدد", onClick = onStart, modifier = Modifier.fillMaxWidth())
            if (denied) TextButton(onClick = onSettings) { Text("تنظیمات دسترسی گوشی") }
        }
    }
}

@Composable
internal fun TransferEmpty(message: String, onReset: (() -> Unit)?) {
    Column(Modifier.fillMaxWidth().padding(vertical = 24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(DfIcons.SearchX, null, tint = DfThemeColors.textSecondary(), modifier = Modifier.size(30.dp))
        Text(message, style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary())
        onReset?.let { TextButton(onClick = it) { Text("نمایش همه مخاطبین") } }
    }
}

@Composable
internal fun TransferContactCard(row: TransferCandidate, selected: Boolean, enabled: Boolean, tooManyPhones: Boolean, onSelect: () -> Unit, onReview: () -> Unit) {
    val selectable = row.state == ContactMatchState.New && !tooManyPhones
    val tone = when {
        tooManyPhones -> DfThemeColors.warning()
        row.state == ContactMatchState.New -> DfThemeColors.success()
        row.state == ContactMatchState.Conflict -> DfThemeColors.warning()
        row.state == ContactMatchState.Invalid -> DfThemeColors.error()
        else -> DfThemeColors.textSecondary()
    }
    val label = when {
        tooManyPhones -> "بیش از دو شماره"
        row.state == ContactMatchState.New -> "جدید"
        row.state == ContactMatchState.Conflict -> "اختلاف"
        row.state == ContactMatchState.Invalid -> "نامعتبر"
        else -> "مشترک"
    }
    Surface(Modifier.fillMaxWidth().then(if (selectable) Modifier.clickable(enabled = enabled, onClick = onSelect) else Modifier),
        shape = MaterialTheme.shapes.medium,
        color = if (selected) DfThemeColors.primaryContainer().copy(alpha = .55f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (selected) DfThemeColors.primary() else MaterialTheme.colorScheme.outlineVariant)) {
        Row(Modifier.padding(horizontal = 10.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Surface(shape = CircleShape, color = DfThemeColors.primaryContainer()) {
                Box(Modifier.size(38.dp), contentAlignment = Alignment.Center) {
                    Text(row.name.trim().firstOrNull()?.toString() ?: "؟", color = DfThemeColors.primary(), style = AppTypography.cardTitle)
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(row.name, style = AppTypography.cardTitle, color = DfThemeColors.textPrimary())
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(row.phones.firstOrNull().orEmpty(), style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                }
                if (row.phones.size > 1) Text("+${faCount(row.phones.size - 1)} شماره دیگر", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                Text(label, style = AppTypography.labelSmall, color = tone)
            }
            when {
                selectable -> Checkbox(checked = selected, enabled = enabled, onCheckedChange = { onSelect() })
                row.state == ContactMatchState.Conflict -> TextButton(enabled = enabled, onClick = onReview) { Text("بررسی") }
            }
        }
    }
}

@Composable
internal fun TransferProgress(state: DeviceTransferState, onStop: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("در حال انتقال · ${faCount(state.progress)} از ${faCount(state.total)}", style = AppTypography.cardTitle)
        LinearProgressIndicator(progress = { state.progress.toFloat() / state.total.coerceAtLeast(1) }, modifier = Modifier.fillMaxWidth())
        TextButton(onClick = onStop) { Text("توقف انتقال", color = DfThemeColors.error()) }
    }
}

@Composable
internal fun TransferReportCard(report: TransferReport) {
    val target = if (report.toCrm) "مخاطبین CRM" else "دفترچه تلفن گوشی"
    val allGood = report.created > 0 && !report.stopped && report.failed + report.invalid + report.unprocessed + report.uncertain == 0
    val tone = if (allGood) DfThemeColors.success() else DfThemeColors.warning()
    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(shape = CircleShape, color = tone.copy(alpha = .12f)) {
            Box(Modifier.size(64.dp), contentAlignment = Alignment.Center) {
                Icon(if (allGood) DfIcons.Check else DfIcons.Phone, null, tint = tone, modifier = Modifier.size(32.dp))
            }
        }
        Text(when {
            report.uncertain > 0 -> "نتیجه ذخیره نیازمند بررسی است"
            report.stopped -> "انتقال متوقف شد"
            report.created == 0 -> "مخاطب جدیدی ثبت نشد"
            report.completion -> "شماره مخاطب تکمیل شد"
            allGood -> if (report.toCrm) "مخاطبین در CRM ثبت شدند" else "مخاطبین در گوشی ذخیره شدند"
            else -> "انتقال با برخی موارد ناموفق پایان یافت"
        }, style = AppTypography.cardTitle, color = DfThemeColors.textPrimary(), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        Text(if (report.created > 0) "${faCount(report.created)} مخاطب در $target ${if (report.completion) "تکمیل" else "ثبت"} شد." else "نتیجه عملیات را در ادامه بررسی کنید.",
            style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary(), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        if (report.savedNames.isNotEmpty()) Surface(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                report.savedNames.take(3).forEach { name ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(DfIcons.Check, null, tint = DfThemeColors.success(), modifier = Modifier.size(18.dp))
                        Text(name, Modifier.weight(1f), style = AppTypography.cardTitle)
                        Text(if (report.completion) "تکمیل شد" else "ذخیره شد", style = AppTypography.labelSmall, color = DfThemeColors.success())
                    }
                }
                if (report.savedNames.size > 3) Text("و ${faCount(report.savedNames.size - 3)} مخاطب دیگر", style = AppTypography.labelSmall)
            }
        }
        report.detail?.let { TransferNotice(it, DfThemeColors.warning()) }
        listOf("نتیجه تأییدنشده" to report.uncertain, "از قبل موجود" to report.duplicate, "نامعتبر" to report.invalid, "ناموفق یا نیازمند بررسی مجدد" to report.failed, "پردازش‌نشده یا تأییدنشده" to report.unprocessed)
            .filter { it.second > 0 }.forEach { (label, count) ->
                Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(label, style = AppTypography.bodyDescription)
                    Text(faCount(count), style = AppTypography.cardTitle)
                }
            }
        Text("اطلاعات قبلی حذف یا بازنویسی نشده‌اند.", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TransferConfirmDialog(count: Int, fromPhone: Boolean, kind: String, onKind: (String) -> Unit,
    onDismiss: () -> Unit, onConfirm: () -> Unit) {
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Surface(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surface) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(shape = CircleShape, color = DfThemeColors.primaryContainer()) {
                        Box(Modifier.size(44.dp), contentAlignment = Alignment.Center) {
                            Icon(if (fromPhone) DfIcons.Users else DfIcons.Smartphone, null, tint = DfThemeColors.primary())
                        }
                    }
                    Column(Modifier.weight(1f)) {
                        Text(if (fromPhone) "ثبت مخاطبین در CRM" else "ذخیره در گوشی", style = AppTypography.cardTitle)
                        Text("${faCount(count)} مخاطب انتخاب‌شده", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Text(if (fromPhone) "نام و شماره مخاطبین انتخابی در CRM ثبت می‌شود." else "نام و شماره مخاطبین انتخابی به دفترچه تلفن اضافه می‌شود.", style = AppTypography.bodyDescription)
                if (fromPhone) ir.divarfiling.mobile.core.design.components.DfDropdown(
                    label = "نوع مخاطب", value = kind, options = ir.divarfiling.mobile.feature.crm.CrmConstants.CUSTOMER_TYPES,
                    enabled = true, onSelect = onKind)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(DfIcons.Check, null, tint = DfThemeColors.success(), modifier = Modifier.size(16.dp))
                    Text("اطلاعات موجود محفوظ می‌ماند.", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                }
                DfPrimaryButton(text = if (fromPhone) "ثبت در CRM" else "ذخیره در گوشی", enabled = count > 0, onClick = onConfirm, modifier = Modifier.fillMaxWidth())
                TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) { Text("انصراف") }
            }
        }
    }
}

@Composable
internal fun ConflictSide(title: String, row: TransferCandidate, additions: List<String>) {
    Surface(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium, color = DfThemeColors.surfaceVariant()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(title, style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
            Text(row.name, style = AppTypography.cardTitle)
            row.phones.forEach { number ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) { Text(number, style = AppTypography.labelSmall) }
                    if (number in additions) Text("قابل افزودن", style = AppTypography.labelSmall, color = DfThemeColors.success())
                }
            }
        }
    }
}
