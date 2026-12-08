package ir.divarfiling.mobile.feature.ai.voice.experimental

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.util.Locale

@Composable
internal fun VoiceSettingsPanel(prefs: VoicePreferences, onChange: (VoicePreferences) -> Unit, onTest: () -> Unit, onClose: () -> Unit, canTest: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text("تنظیمات صدا", style = MaterialTheme.typography.titleLarge)
            TextButton(onClick = onClose) { Text("تمام") }
        }
        Text("گوینده", style = MaterialTheme.typography.titleSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = !prefs.mana, onClick = { onChange(prefs.copy(mana = false)) }, label = { Text("پریسا") })
            FilterChip(selected = prefs.mana, onClick = { onChange(prefs.copy(mana = true)) }, label = { Text("مانا") })
        }
        Text("سرعت گفتار · " + String.format(Locale.US, "%.2f", prefs.speed))
        Slider(value = prefs.speed, onValueChange = { onChange(prefs.copy(speed = it)) }, valueRange = 0.8f..1.5f, steps = 13)
        Text("زیر و بمی · " + String.format(Locale.US, "%.1f", prefs.pitch))
        Slider(value = prefs.pitch, onValueChange = { onChange(prefs.copy(pitch = it)) }, valueRange = -3f..3f, steps = 11)
        OutlinedButton(onClick = onTest, enabled = canTest, modifier = Modifier.fillMaxWidth()) { Text("آزمایش صدای انتخاب‌شده") }
        HorizontalDivider()
        Text("پایان گفتار · " + String.format(Locale.US, "%.1f", prefs.silenceMs / 1000f) + " ثانیه")
        Slider(value = prefs.silenceMs.toFloat(), onValueChange = { onChange(prefs.copy(silenceMs = it.toInt())) }, valueRange = 1000f..3500f, steps = 9)
        Text("حساسیت تشخیص سکوت")
        Slider(value = 0.09f - prefs.sensitivity, onValueChange = { onChange(prefs.copy(sensitivity = (0.09f - it).coerceIn(0.01f,0.08f))) }, valueRange = 0.01f..0.08f)
        VoiceSettingToggle("خوشامدگویی صوتی", prefs.greeting) { onChange(prefs.copy(greeting = it)) }
        VoiceSettingToggle("شروع خودکار شنیدن", prefs.autoListen) { onChange(prefs.copy(autoListen = it)) }
        VoiceSettingToggle("ارسال خودکار فرمان", prefs.autoSubmit) { onChange(prefs.copy(autoSubmit = it)) }
        HorizontalDivider()
        Text("تلفظ فارسی", style = MaterialTheme.typography.titleMedium)
        VoiceSettingToggle("اصلاح خودکار تلفظ اصطلاحات", prefs.smartPronunciation) {
            onChange(prefs.copy(smartPronunciation = it))
        }
        Text("فرهنگ تلفظ اختصاصی", style = MaterialTheme.typography.titleSmall)
        Text("در هر خط، عبارت و تلفظ دلخواه را با علامت مساوی جدا کنید. از فتحه، کسره و ضمه برای خواندن دقیق استفاده کنید.", style = MaterialTheme.typography.bodySmall)
        var expanded by remember { mutableStateOf(false) }
        TextButton(onClick = { expanded = !expanded }) {
            Text(if (expanded) "بستن فرهنگ تلفظ" else "ویرایش فرهنگ تلفظ")
        }
        if (expanded) {
            OutlinedTextField(
                value = prefs.pronunciationDictionary,
                onValueChange = { onChange(prefs.copy(pronunciationDictionary = it.take(16000))) },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                maxLines = 7,
                label = { Text("عبارت = تلفظ") },
                placeholder = { Text("قیمت ملک=قیمتِ مِلک") },
                supportingText = { Text("تعداد قواعد معتبر: " + PersianSpeechText.parseDictionary(prefs.pronunciationDictionary).size) },
            )
            Text("تغییرات فقط هنگام خواندن صوتی اعمال می‌شوند.", style = MaterialTheme.typography.bodySmall)
        }
        TextButton(onClick = { onChange(VoicePreferences()) }, modifier = Modifier.fillMaxWidth()) { Text("بازگرداندن تنظیمات پیش‌فرض") }
    }
}

@Composable
private fun VoiceSettingToggle(title: String, checked: Boolean, change: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Text(title, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = change)
    }
}
