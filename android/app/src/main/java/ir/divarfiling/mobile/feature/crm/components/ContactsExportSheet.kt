package ir.divarfiling.mobile.feature.crm.components

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.components.DfExportSheet
import ir.divarfiling.mobile.core.export.ExportFormat

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactsExportSheet(
    exportCount: Int,
    hasActiveFilters: Boolean,
    filterSummary: String?,
    isExporting: Boolean,
    onSelect: (ExportFormat) -> Unit,
    onDismiss: () -> Unit,
    filtersContent: (@Composable () -> Unit)? = null,
) {
    val countLabel = DateUtils.toPersianDigits(exportCount.toString())
    DfExportSheet(
        title = "خروجی مخاطبین",
        subtitle = "انتخاب فرمت و دریافت فایل",
        formats = listOf(ExportFormat.XLSX, ExportFormat.CSV, ExportFormat.JSON),
        isExporting = isExporting,
        onSelect = onSelect,
        onDismiss = onDismiss,
        filtersContent = filtersContent,
        summaryTitle = "مخاطبین CRM",
        summaryMeta = buildString {
            append("$countLabel مخاطب")
            if (hasActiveFilters) append(" · فیلتر فعال")
        },
        summaryHint = when {
            hasActiveFilters && !filterSummary.isNullOrBlank() ->
                "خروجی بر اساس فیلتر: $filterSummary"
            hasActiveFilters ->
                "خروجی بر اساس فیلترهای اعمال‌شده در فهرست ساخته می‌شود."
            else ->
                "خروجی از تمام نتایج منطبق در سرور ساخته می‌شود."
        },
    )
}
