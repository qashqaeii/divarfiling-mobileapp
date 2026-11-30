package ir.divarfiling.mobile.feature.filing.insights

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfModalBottomSheet
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold
import ir.divarfiling.mobile.core.design.components.DfSheetActions
import ir.divarfiling.mobile.core.design.components.DfTextField
import ir.divarfiling.mobile.core.design.components.DfMoneyField
import java.math.BigDecimal

private val numericNames = listOf("price", "area", "deposit", "rent", "full_deposit", "year")
internal fun normalizedAnalysisNumber(raw: String): String = raw.map {
    when (it) {
        in '۰'..'۹' -> '0' + (it - '۰')
        in '٠'..'٩' -> '0' + (it - '٠')
        '٫' -> '.'
        else -> it
    }
}.joinToString("").filterNot { it in ",،٬ \u00a0\u200c" }

internal fun analysisFilterError(filters: Map<String, String>): String? {
    for (name in numericNames) {
        val values = listOf("min", "max").map { bound ->
            val raw = filters["${name}_$bound"].orEmpty()
            if (raw.isBlank()) null else {
                val n = normalizedAnalysisNumber(raw).toBigDecimalOrNull() ?: return "مقدار عددی معتبر وارد کنید."
                if (n < BigDecimal.ZERO || n > BigDecimal("9000000000000000000") ||
                    (name != "area" && n.stripTrailingZeros().scale() > 0) ||
                    (name == "year" && (n < BigDecimal("1200") || n > BigDecimal("1500"))))
                    return "مقدار عددی خارج از محدوده مجاز است."
                n
            }
        }
        if (values[0] != null && values[1] != null && values[0]!! > values[1]!!)
            return "حداقل هر بازه باید از حداکثر آن کمتر یا برابر باشد."
    }
    return null
}
internal fun analysisActiveCount(filters: Map<String, String>) =
    filters.count { (key, value) -> value.isNotBlank() && !(key == "health" && value == "all") && !(key == "clean" && value == "1") }

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun IntelligenceFilterSheet(
    applied: Map<String, String>,
    onApply: (Map<String, String>) -> Unit,
    onDismiss: () -> Unit,
) {
    var draft by remember { mutableStateOf(applied.toMap()) }
    fun change(key: String, value: String) { draft = if (value.isBlank()) draft - key else draft + (key to value) }
    val error = analysisFilterError(draft)
    DfModalBottomSheet(onDismissRequest = onDismiss) {
        DfSheetScaffold(
            title = "فیلترهای تحلیل بازار", subtitle = "جامعه آماری را پیش از محاسبه محدود کنید.",
            icon = DfIcons.Filter, onClose = onDismiss,
            bodyHeightFraction = 0.86f,
            compactContent = true,
            footer = {
                if (error != null) Text(error, color = DfThemeColors.error(), style = AppTypography.meta,
                    modifier = Modifier.padding(horizontal = 16.dp))
                DfSheetActions(primaryText = "اعمال فیلترها", primaryEnabled = error == null,
                    onPrimary = { onApply(draft.filterValues { it.isNotBlank() }); onDismiss() },
                    secondaryText = "پاک کردن", onSecondary = { draft = emptyMap() })
            },
        ) {
            if(draft.containsKey("geo_shape")) {
                Text("محدوده رسم‌شده روی نقشه فعال است.",style=AppTypography.labelLarge,color=DfThemeColors.primary())
                FilterChip(selected=true,onClick={draft=draft-"geo_shape"},label={Text("حذف محدوده مکانی")})
            }
            DfTextField(draft["q"].orEmpty(), { change("q", it.take(200)) }, label = "جست‌وجوی آگهی")
            DfTextField(draft["neighborhood"].orEmpty(), { change("neighborhood", it.take(200)) }, label = "محله")
            DfTextField(draft["street"].orEmpty(), { change("street", it.take(200)) }, label = "خیابان")
            DfTextField(draft["rooms"].orEmpty(), { change("rooms", it.take(20)) }, label = "تعداد اتاق",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
            listOf("price" to "قیمت فروش", "deposit" to "ودیعه", "rent" to "اجاره ماهانه",
                "full_deposit" to "رهن کامل معادل", "area" to "متراژ", "year" to "سال ساخت").forEach { (key, label) ->
                Text(label, style = AppTypography.labelLarge, color = DfThemeColors.textPrimary())
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("min" to "حداقل", "max" to "حداکثر").forEach { (bound, caption) ->
                        val field = "${key}_$bound"
                        if (key in listOf("area", "year")) DfTextField(draft[field].orEmpty(), { change(field, it.take(24)) },
                            modifier = Modifier.weight(1f), label = caption,
                            keyboardOptions = KeyboardOptions(keyboardType = if (key == "area") KeyboardType.Decimal else KeyboardType.Number))
                        else DfMoneyField(draft[field].orEmpty(), { change(field, it) }, modifier = Modifier.weight(1f), label = caption)
                    }
                }
            }
            Text("بازه تاریخ انتشار (شمسی)", style = AppTypography.labelLarge)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DfTextField(draft["date_from"].orEmpty(), { change("date_from", it.take(10)) },
                    modifier = Modifier.weight(1f), label = "از تاریخ", placeholder = "۱۴۰۵/۰۹/۰۱")
                DfTextField(draft["date_to"].orEmpty(), { change("date_to", it.take(10)) },
                    modifier = Modifier.weight(1f), label = "تا تاریخ", placeholder = "۱۴۰۵/۰۹/۰۸")
            }
            Text("آگهی‌دهنده", style = AppTypography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("" to "همه", "0" to "شخصی", "1" to "مشاور", "genuine_personal" to "مالک احتمالی",
                    "disguised_consultant" to "مشاور پنهان احتمالی").forEach { (value, label) ->
                    FilterChip(selected = draft["consultant"].orEmpty() == value,
                        onClick = { change("consultant", value) }, label = { Text(label) })
                }
            }
            Text("وضعیت ثبت‌شده آگهی", style = AppTypography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("all" to "همه", "active" to "فعال", "unknown" to "نامشخص", "unchecked" to "بررسی‌نشده",
                    "review" to "نیازمند بررسی", "not_found" to "یافت نشد", "removed" to "حذف‌شده",
                    "temporary_error" to "خطای موقت").forEach { (value, label) ->
                    FilterChip(selected = (draft["health"] ?: "all") == value,
                        onClick = { change("health", if (value == "all") "" else value) }, label = { Text(label) })
                }
            }
            Text("امکانات و کیفیت نمونه", style = AppTypography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("parking" to "پارکینگ", "elevator" to "آسانسور", "storage" to "انباری",
                    "has_geo" to "دارای مختصات", "favorites" to "علاقه‌مندی‌ها").forEach { (key, label) ->
                    FilterChip(selected = draft[key] == "1", onClick = { change(key, if (draft[key] == "1") "" else "1") },
                        label = { Text(label) })
                }
                FilterChip(selected = draft["clean"] != "0", onClick = { change("clean", if (draft["clean"] == "0") "" else "0") },
                    label = { Text("حذف داده پرت") })
            }
        }
    }
}
