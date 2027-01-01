package ir.divarfiling.mobile.core.design.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.export.ExportFormat

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DfExportSheet(
    title: String,
    subtitle: String,
    formats: List<ExportFormat>,
    isExporting: Boolean,
    onSelect: (ExportFormat) -> Unit,
    onDismiss: () -> Unit,
    summaryTitle: String? = null,
    summaryMeta: String? = null,
    summaryHint: String? = null,
    filtersContent: (@Composable () -> Unit)? = null,
) {
    var selected by remember(formats) {
        mutableStateOf(formats.firstOrNull { it == ExportFormat.XLSX } ?: formats.firstOrNull())
    }

    DfSheetScaffold(
        title = title,
        subtitle = subtitle,
        headerAction = { ir.divarfiling.mobile.feature.crm.components.CrmContextHelp("خروجی اطلاعات", listOf(
            "محدوده خروجی" to "محدوده و فیلترهای نمایش داده‌شده را بررسی کنید تا فایل شامل اطلاعات مورد نظر باشد.",
            "انتخاب فرمت" to "اکسل برای مشاهده و ویرایش جدولی، CSV برای انتقال داده و JSON برای استفاده نرم‌افزاری مناسب است؛ فقط فرمت‌های موجود قابل انتخاب هستند.",
            "دریافت فایل" to "پس از آماده شدن خروجی، آن را ذخیره یا از طریق گزینه اشتراک‌گذاری ارسال کنید. فایل ممکن است اطلاعات خصوصی داشته باشد."
        )) },
        sectionLabel = "خروجی",
        icon = DfIcons.Download,
        iconContainerColor = DfThemeColors.primaryContainer(),
        iconTint = DfThemeColors.primary(),
        onClose = if (!isExporting) onDismiss else null,
        compactContent = true,
        bodyHeightFraction = 0.72f,
        footer = {
            DfSheetActions(
                primaryText = if (isExporting) "در حال آماده‌سازی…" else "دریافت خروجی",
                onPrimary = { selected?.let(onSelect) },
                primaryEnabled = selected != null && !isExporting,
                isSubmitting = isExporting,
                secondaryText = "انصراف",
                onSecondary = onDismiss,
            )
        },
    ) {
        ExportTargetSummaryCard(
            title = summaryTitle?.takeIf { it.isNotBlank() } ?: subtitle,
            meta = summaryMeta,
            hint = summaryHint ?: "فرمت مناسب را انتخاب کنید؛ فایل برای اشتراک یا ذخیره آماده می‌شود.",
        )

        filtersContent?.invoke()

        if (isExporting) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = DfThemeColors.primary().copy(alpha = 0.08f),
                border = BorderStroke(1.dp, DfThemeColors.primary().copy(alpha = 0.18f)),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth(),
                        color = DfThemeColors.primary(),
                        trackColor = DfThemeColors.primaryContainer(),
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = DfThemeColors.primary(),
                        )
                        Text(
                            text = "در حال ساخت فایل خروجی…",
                            style = AppTypography.meta,
                            fontWeight = FontWeight.SemiBold,
                            color = DfThemeColors.primary(),
                        )
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "فرمت خروجی",
                style = AppTypography.cardTitle,
                fontWeight = FontWeight.Bold,
                color = DfThemeColors.textPrimary(),
            )
            Text(
                text = "هر فرمت برای کاربرد متفاوتی مناسب است",
                style = AppTypography.meta,
                color = DfThemeColors.textMuted(),
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            formats.forEach { format ->
                ExportFormatCard(
                    format = format,
                    selected = selected == format,
                    enabled = !isExporting,
                    onClick = { selected = format },
                )
            }
        }
    }
}

@Composable
private fun ExportTargetSummaryCard(
    title: String,
    meta: String?,
    hint: String,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = DfThemeColors.primaryContainer().copy(alpha = if (DfThemeColors.isDark()) 0.32f else 0.55f),
        border = BorderStroke(1.dp, DfThemeColors.primary().copy(alpha = 0.18f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = DfIcons.Folder,
                    contentDescription = null,
                    tint = DfThemeColors.primary(),
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = title,
                    style = AppTypography.cardTitle,
                    fontWeight = FontWeight.Bold,
                    color = DfThemeColors.textPrimary(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!meta.isNullOrBlank()) {
                    Text(
                        text = meta,
                        style = AppTypography.meta,
                        fontWeight = FontWeight.SemiBold,
                        color = DfThemeColors.textSecondary(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    text = hint,
                    style = AppTypography.meta,
                    color = DfThemeColors.textMuted(),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExportFormatCard(
    format: ExportFormat,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val accent = when (format) {
        ExportFormat.XLSX -> DfThemeColors.success()
        ExportFormat.CSV -> DfThemeColors.info()
        ExportFormat.JSON -> DfThemeColors.primary()
    }
    val icon = when (format) {
        ExportFormat.XLSX -> DfIcons.File
        ExportFormat.CSV -> DfIcons.ClipboardList
        ExportFormat.JSON -> DfIcons.Layers
    }
    val title = when (format) {
        ExportFormat.XLSX -> "اکسل"
        ExportFormat.CSV -> "CSV"
        ExportFormat.JSON -> "JSON"
    }
    val description = when (format) {
        ExportFormat.XLSX -> "بهترین گزینه برای Excel، Google Sheets و گزارش تیمی"
        ExportFormat.CSV -> "سازگار با ابزارهای تحلیل، CRM و واردکننده‌های ساده"
        ExportFormat.JSON -> "ساختار کامل داده برای پشتیبان‌گیری و یکپارچه‌سازی"
    }
    val recommended = format == ExportFormat.XLSX

    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = when {
            selected -> accent.copy(alpha = 0.10f)
            else -> DfThemeColors.surface().copy(alpha = if (DfThemeColors.isDark()) 0.92f else 0.96f)
        },
        border = BorderStroke(
            width = 1.dp,
            color = when {
                selected -> accent.copy(alpha = 0.34f)
                else -> DfThemeColors.outlineSubtle().copy(alpha = if (DfThemeColors.isDark()) 0.55f else 0.72f)
            },
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = title,
                        style = AppTypography.cardTitle,
                        fontWeight = FontWeight.Bold,
                        color = DfThemeColors.textPrimary(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = DfThemeColors.surfaceVariant().copy(alpha = 0.55f),
                    ) {
                        Text(
                            text = ".${format.extension}",
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            style = AppTypography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = DfThemeColors.textMuted(),
                        )
                    }
                    if (recommended) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = DfThemeColors.success().copy(alpha = 0.12f),
                        ) {
                            Text(
                                text = "پیشنهادی",
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                style = AppTypography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = DfThemeColors.success(),
                            )
                        }
                    }
                }
                Text(
                    text = description,
                    style = AppTypography.meta,
                    color = DfThemeColors.textMuted(),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(
                        if (selected) accent else DfThemeColors.outlineSubtle().copy(alpha = 0.35f),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (selected) {
                    Icon(
                        imageVector = DfIcons.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(13.dp),
                    )
                }
            }
        }
    }
}
