package ir.divarfiling.mobile.feature.crm.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.material3.TextButton
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfDropdown
import ir.divarfiling.mobile.core.design.components.DfGlassTextButton
import ir.divarfiling.mobile.core.design.components.DfTextField
import ir.divarfiling.mobile.core.network.PropertyLocationOptionsDto
import ir.divarfiling.mobile.feature.crm.CrmConstants
import ir.divarfiling.mobile.feature.crm.PropertyConstants

@Composable
internal fun CrmExportFilters(properties: Boolean, filters: Map<String, String>,
    onChange: (Map<String, String>) -> Unit, exporting: Boolean,
    locations: PropertyLocationOptionsDto? = null, loading: Boolean = false, retry: (() -> Unit)? = null) {
    var expanded by remember { mutableStateOf(false) }
    val activeCount = filters.count { (key, value) -> key != "archive_scope" && value.isNotBlank() }
    fun set(key: String, value: String) {
        onChange(filters.toMutableMap().apply { if (value.isBlank()) remove(key) else put(key, value)
            if (key == "archive_scope") remove("archive_due")
        })
    }
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("محدوده خروجی", style = AppTypography.cardTitle, color = DfThemeColors.textPrimary())
        Text("تمام نتایج مطابق فیلترهای زیر در فایل خروجی قرار می‌گیرند.",
            style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
        val scope = linkedMapOf("active" to "جاری", "archived" to "بایگانی", "all" to "همه")
        DfDropdown(label = "محدوده", value = scope[filters["archive_scope"]] ?: "جاری",
            options = scope.values.toList(), enabled = !exporting,
            onSelect = { label -> set("archive_scope", scope.entries.first { it.value == label }.key) })
        TextButton(onClick = { expanded = !expanded }, enabled = !exporting) {
            Text((if (expanded) "بستن فیلترهای تکمیلی" else "فیلترهای تکمیلی") + if (activeCount > 0) " (${ir.divarfiling.mobile.core.design.DateUtils.toPersianDigits(activeCount.toString())})" else "")
        }
        if (activeCount > 0) DfGlassTextButton(text = "پاک کردن فیلترهای تکمیلی", enabled = !exporting,
            onClick = { onChange(mapOf("archive_scope" to (filters["archive_scope"] ?: "active"))) }, compact = true)
        if (expanded) {
        DfTextField(value = filters["q"].orEmpty(), onValueChange = { set("q", it) },
            label = "جستجو", enabled = !exporting)
        if (properties) {
            ExportChoice("نوع معامله", "deal_mode", PropertyConstants.DEAL_MODES, filters, !exporting, ::set)
            ExportChoice("نوع ملک", "property_type", PropertyConstants.PROPERTY_TYPES, filters, !exporting, ::set)
            ExportChoice("وضعیت معامله", "transaction_status", PropertyConstants.TX_STATUSES, filters, !exporting, ::set)
            if (loading) Text("در حال دریافت موقعیت‌ها…", style = AppTypography.labelSmall)
            else if (locations == null && retry != null) DfGlassTextButton(text = "تلاش مجدد برای دریافت موقعیت‌ها", onClick = retry, enabled = !exporting)
            ExportChoice("شهر", "city", locations?.cities.orEmpty(), filters, !exporting, ::set)
            ExportChoice("محله", "neighborhood", locations?.neighborhoods.orEmpty(), filters, !exporting, ::set)
            ExportChoice("خیابان", "street", locations?.streets.orEmpty(), filters, !exporting, ::set)
            if (filters.containsKey("folder_id") || filters.containsKey("cabinet_id")) {
                DfGlassTextButton(text = "حذف محدودیت کمد یا زونکن", enabled = !exporting,
                    onClick = { onChange(filters - "folder_id" - "cabinet_id") })
            }
        } else {
            ExportChoice("نوع مخاطب", "customer_type", CrmConstants.CUSTOMER_TYPES, filters, !exporting, ::set)
            ExportChoice("وضعیت", "status", CrmConstants.COMMUNICATION_STATUSES, filters, !exporting, ::set)
            ExportChoice("اولویت", "priority", CrmConstants.PRIORITIES, filters, !exporting, ::set)
            ExportChoice("منبع", "source", CrmConstants.SOURCES, filters, !exporting, ::set)
        }
        }
    }
}

@Composable
private fun ExportChoice(label: String, key: String, options: List<String>, filters: Map<String, String>,
    enabled: Boolean, onSelect: (String, String) -> Unit) {
    val current = filters[key].orEmpty()
    DfDropdown(label = label, value = current.ifBlank { "همه" },
        options = (listOf("همه") + options + listOf(current).filter { it.isNotBlank() }).distinct(),
        enabled = enabled, onSelect = { onSelect(key, if (it == "همه") "" else it) })
}
