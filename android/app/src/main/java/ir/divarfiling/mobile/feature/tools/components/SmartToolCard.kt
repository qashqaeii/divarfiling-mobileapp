package ir.divarfiling.mobile.feature.tools.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.DivarFilingTheme
import ir.divarfiling.mobile.feature.tools.SmartTool
import ir.divarfiling.mobile.feature.tools.SmartToolId
import ir.divarfiling.mobile.feature.tools.smartToolsCatalog

/** Native category cards: one hierarchy, subtle accents, no stock-art tiles. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmartToolCard(
    tool: SmartTool,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().defaultMinSize(minHeight = 104.dp),
        shape = AppShapes.Hero,
        color = DfThemeColors.surface(),
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
        shadowElevation = 1.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(AppSpacing.md),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SmartToolIllustration(tool = tool)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = tool.title,
                        style = AppTypography.cardTitle,
                        fontWeight = FontWeight.Bold,
                        color = DfThemeColors.textPrimary(),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Surface(
                        shape = AppShapes.Chip,
                        color = tool.background.copy(alpha = 0.75f),
                    ) {
                        Text(
                            DateUtils.toPersianDigits(tool.number.toString()),
                            modifier = Modifier.padding(horizontal = AppSpacing.xs, vertical = 4.dp),
                            style = AppTypography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = tool.tint,
                        )
                    }
                }
                Text(
                    text = tool.subtitle,
                    style = AppTypography.labelSmall,
                    color = DfThemeColors.textSecondary(),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (tool.requiresMarketData) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            DfIcons.Database,
                            contentDescription = null,
                            tint = DfThemeColors.primary(),
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            "تحلیل واقعی در میزکار",
                            style = AppTypography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = DfThemeColors.primary(),
                        )
                    }
                }
            }
            Icon(
                imageVector = DfIcons.ChevronLeft,
                contentDescription = "باز کردن ابزار",
                tint = DfThemeColors.textMuted(),
                modifier = Modifier.size(19.dp),
            )
        }
    }
}

@Composable
fun SmartToolIllustration(
    tool: SmartTool,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.size(52.dp).clip(AppShapes.IconContainer)
            .background(tool.background.copy(alpha = 0.84f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            tool.icon,
            contentDescription = null,
            tint = tool.tint,
            modifier = Modifier.size(25.dp),
        )
    }
}

@Preview(showBackground = true, widthDp = 360)
@Preview(showBackground = true, widthDp = 412)
@Composable
private fun SmartToolCardPreview() {
    DivarFilingTheme {
        SmartToolCard(
            tool = smartToolsCatalog.first(),
            onClick = {},
        )
    }
}
