package ir.divarfiling.mobile.feature.crm.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.DivarFilingTheme
import ir.divarfiling.mobile.feature.filing.components.FilingChrome
import ir.divarfiling.mobile.feature.filing.components.FilingSectionTitle

@Composable
fun ContactsToolsPanel(
    onDownloadTemplate: () -> Unit,
    onBulkImport: () -> Unit,
    onExportClick: () -> Unit,
    exportPreviewCount: Int,
    hasActiveFilters: Boolean,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = AppSpacing.screenHorizontal),
        shape = FilingChrome.shape,
        color = FilingChrome.surface(),
        border = FilingChrome.border(),
        shadowElevation = FilingChrome.elevation,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            FilingSectionTitle(
                title = "ورود و خروج داده",
                subtitle = buildString {
                    append(DateUtils.toPersianDigits(exportPreviewCount.toString()))
                    append(" مخاطب")
                    if (hasActiveFilters) append(" · فیلتر فعال")
                },
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ContactsToolAction(
                    title = "قالب",
                    subtitle = "دانلود اکسل",
                    icon = DfIcons.File,
                    accent = DfThemeColors.info(),
                    onClick = onDownloadTemplate,
                    modifier = Modifier.weight(1f),
                )
                ContactsToolAction(
                    title = "ورود",
                    subtitle = "بارگذاری گروهی",
                    icon = DfIcons.Upload,
                    accent = DfThemeColors.success(),
                    onClick = onBulkImport,
                    modifier = Modifier.weight(1f),
                )
                ContactsToolAction(
                    title = "خروجی",
                    subtitle = if (hasActiveFilters) "فیلترشده" else "کل فهرست",
                    icon = DfIcons.Download,
                    accent = DfThemeColors.primary(),
                    onClick = onExportClick,
                    modifier = Modifier.weight(1f),
                    emphasized = true,
                )
            }
        }
    }
}

@Composable
private fun ContactsToolAction(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    emphasized: Boolean = false,
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = FilingChrome.shapeSmall,
        color = if (emphasized) accent.copy(alpha = 0.10f) else Color.Transparent,
        border = BorderStroke(
            width = 1.dp,
            color = if (emphasized) accent.copy(alpha = 0.24f) else DfThemeColors.outlineSubtle().copy(alpha = 0.55f),
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = accent,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = title,
                style = AppTypography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = DfThemeColors.textPrimary(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
            Text(
                text = subtitle,
                style = AppTypography.labelSmall,
                color = DfThemeColors.textMuted(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun ContactsToolsPanelPreview() {
    DivarFilingTheme {
        ContactsToolsPanel(
            onDownloadTemplate = {},
            onBulkImport = {},
            onExportClick = {},
            exportPreviewCount = 248,
            hasActiveFilters = true,
        )
    }
}
