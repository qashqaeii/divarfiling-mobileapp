package ir.divarfiling.mobile.core.design.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppElevations
import ir.divarfiling.mobile.core.design.AppShapes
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
) {
    DfSheetScaffold(
        title = title,
        subtitle = subtitle,
        sectionLabel = "خروجی",
        iconRes = DfDecorIcons.Download,
        onClose = onDismiss,
        bodyHeightFraction = 0.48f,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
            Text(
                text = "فرمت خروجی را انتخاب کنید",
                style = AppTypography.labelSmall,
                color = DfThemeColors.textMuted(),
            )
            formats.forEach { format ->
                ExportFormatOption(
                    format = format,
                    enabled = !isExporting,
                    onClick = { onSelect(format) },
                )
            }
            if (isExporting) {
                Text(
                    text = "در حال آماده‌سازی فایل…",
                    style = AppTypography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = DfThemeColors.primary(),
                    modifier = Modifier.padding(top = AppSpacing.xs),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExportFormatOption(
    format: ExportFormat,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val decorIcon = when (format) {
        ExportFormat.XLSX -> DfDecorIcons.FileText
        ExportFormat.JSON -> DfDecorIcons.Layers
        ExportFormat.CSV -> DfDecorIcons.ClipboardList
    }
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth(),
        shape = AppShapes.Card,
        color = DfThemeColors.surface().copy(
            alpha = if (DfThemeColors.isDark()) 0.92f else 0.96f,
        ),
        border = BorderStroke(
            1.dp,
            DfThemeColors.outlineSubtle().copy(
                alpha = if (DfThemeColors.isDark()) 0.55f else 0.72f,
            ),
        ),
        shadowElevation = AppElevations.subtle,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.md, vertical = AppSpacing.sm),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DfDecorIconBox(
                resId = decorIcon,
                containerSize = 40.dp,
                imageSize = 22.dp,
                background = DfThemeColors.primaryContainer(),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = format.label,
                    style = AppTypography.cardTitle,
                    fontWeight = FontWeight.Bold,
                    color = DfThemeColors.textPrimary(),
                )
                Text(
                    text = ".${format.extension}",
                    style = AppTypography.labelSmall,
                    color = DfThemeColors.textMuted(),
                )
            }
            Icon(
                imageVector = DfIcons.ChevronLeft,
                contentDescription = null,
                tint = DfThemeColors.textMuted(),
                modifier = Modifier.size(16.dp),
            )
        }
    }
}
