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
            TransferNotice("دسترسی خواندن گوشی و تأیید امنیتی CRM فقط برای بررسی لازم است.", DfThemeColors.primary())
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
internal fun TransferReportCard(report: TransferReport, enabled: Boolean, onRefresh: () -> Unit) {
    Surface(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium, color = DfThemeColors.surfaceVariant()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(if (report.stopped) "انتقال متوقف شد" else "نتیجه انتقال", style = AppTypography.cardTitle)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("موفق" to report.created, "تکراری" to report.duplicate, "ناموفق" to report.failed).forEach { (label, count) ->
                    Column(Modifier.weight(1f)) {
                        Text(faCount(count), style = AppTypography.cardTitle, color = if (label == "موفق") DfThemeColors.success() else DfThemeColors.textPrimary())
                        Text(label, style = AppTypography.labelSmall)
                    }
                }
            }
            if (report.invalid + report.unprocessed > 0) Text("نامعتبر: ${faCount(report.invalid)} · پردازش‌نشده: ${faCount(report.unprocessed)}", style = AppTypography.labelSmall)
            TextButton(enabled = enabled, onClick = onRefresh) { Text("بررسی مجدد مخاطبین") }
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
