package ir.divarfiling.mobile.feature.crm.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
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

@Composable
fun ContactsToolsPanel(
    onDownloadTemplate: () -> Unit,
    onBulkImport: () -> Unit,
    onExportClick: () -> Unit,
    exportPreviewCount: Int,
    hasActiveFilters: Boolean,
    onDuplicatesClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    val countLabel = DateUtils.toPersianDigits(exportPreviewCount.toString())
    val exportMeta = buildString {
        append("$countLabel مخاطب")
        if (hasActiveFilters) append(" · فیلتر فعال")
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = AppSpacing.screenHorizontal),
        shape = FilingChrome.shape,
        color = FilingChrome.surface(),
        shadowElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        text = "انتقال داده",
                        style = AppTypography.cardTitle,
                        fontWeight = FontWeight.Bold,
                        color = DfThemeColors.textPrimary(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "قالب · ورود · خروجی",
                        style = AppTypography.meta,
                        color = DfThemeColors.textMuted(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Surface(
                    onClick = { expanded = !expanded },
                    shape = RoundedCornerShape(100.dp),
                    color = DfThemeColors.surfaceVariant().copy(alpha = 0.55f),
                    shadowElevation = 0.dp,
                ) {
                    Text(
                        text = if (expanded) "بستن · $exportMeta" else "ابزارها · $exportMeta",
                        style = AppTypography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = DfThemeColors.textSecondary(),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            if (expanded) Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = FilingChrome.shapeSmall,
                color = DfThemeColors.surfaceVariant().copy(
                    alpha = if (DfThemeColors.isDark()) 0.28f else 0.38f,
                ),
                shadowElevation = 0.dp,
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    ContactsDataTransferRow(
                        title = "قالب اکسل",
                        subtitle = "ساختار استاندارد برای ورود",
                        icon = DfIcons.File,
                        accent = DfThemeColors.info(),
                        onClick = onDownloadTemplate,
                    )
                    ContactsDataTransferDivider()
                    onDuplicatesClick?.let { action ->
                        ContactsDataTransferDivider()
                        ContactsDataTransferRow(
                            title = "بررسی مخاطبین تکراری",
                            subtitle = "ادغام امن و حفظ سوابق پرونده‌ها",
                            icon = DfIcons.Copy,
                            accent = DfThemeColors.warning(),
                            onClick = action,
                        )
                    }
                    ContactsDataTransferDivider()
                    ContactsDataTransferRow(
                        title = "ورود گروهی",
                        subtitle = "بارگذاری مخاطبین از فایل",
                        icon = DfIcons.Upload,
                        accent = DfThemeColors.success(),
                        onClick = onBulkImport,
                    )
                    ContactsDataTransferDivider()
                    ContactsDataTransferRow(
                        title = "خروجی فهرست",
                        subtitle = if (hasActiveFilters) {
                            "خروجی بر اساس فیلتر فعلی"
                        } else {
                            "دریافت کل فهرست جاری"
                        },
                        icon = DfIcons.Download,
                        accent = DfThemeColors.primary(),
                        onClick = onExportClick,
                        emphasized = true,
                    )
                }
            }
        }
    }
}

@Composable
private fun ContactsDataTransferDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp),
    ) {
        HorizontalDivider(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp),
            color = DfThemeColors.outlineSubtle().copy(alpha = 0.35f),
        )
    }
}

@Composable
private fun ContactsDataTransferRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    emphasized: Boolean = false,
) {
    Surface(
        onClick = onClick,
        color = if (emphasized) {
            accent.copy(alpha = if (DfThemeColors.isDark()) 0.10f else 0.06f)
        } else {
            Color.Transparent
        },
        shadowElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = if (emphasized) 0.16f else 0.12f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = title,
                    style = AppTypography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = DfThemeColors.textPrimary(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = AppTypography.meta,
                    color = DfThemeColors.textMuted(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(
                        if (emphasized) {
                            accent.copy(alpha = 0.12f)
                        } else {
                            DfThemeColors.surface().copy(alpha = 0.55f)
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = DfIcons.ChevronLeft,
                    contentDescription = null,
                    tint = if (emphasized) accent else DfThemeColors.textMuted(),
                    modifier = Modifier.size(14.dp),
                )
            }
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
