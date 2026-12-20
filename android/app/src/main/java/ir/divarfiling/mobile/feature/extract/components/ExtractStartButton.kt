package ir.divarfiling.mobile.feature.extract.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Surface
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppElevations
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfDecorIcons
import ir.divarfiling.mobile.core.design.DivarFilingTheme
import ir.divarfiling.mobile.core.design.components.DfButtonKind
import ir.divarfiling.mobile.core.design.components.dfButtonPalette

@Composable
fun ExtractStartButton(
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    title: String = "شروع استخراج",
    subtitle: String = "استخراج آگهی‌ها را با تنظیمات فوق آغاز کنید",
    isCancellingAction: Boolean = false,
) {
    val palette = dfButtonPalette(if (isCancellingAction) DfButtonKind.Destructive else DfButtonKind.Primary,
        DfThemeColors.isDark(), enabled)
    Surface(
        modifier = modifier.fillMaxWidth().heightIn(min = 48.dp),
        onClick = onClick,
        enabled = enabled,
        shape = AppShapes.Button,
        color = if (isCancellingAction) DfThemeColors.surface() else palette.container,
        contentColor = if (isCancellingAction) androidx.compose.material3.MaterialTheme.colorScheme.error else palette.content,
        border = if (isCancellingAction) BorderStroke(1.dp, androidx.compose.material3.MaterialTheme.colorScheme.error.copy(alpha = 0.55f)) else palette.border?.let { BorderStroke(1.dp, it) },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = AppSpacing.md, vertical = AppSpacing.sm),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = if (isCancellingAction) DfIcons.X else DfIcons.ArrowRight,
                contentDescription = null,
                tint = if (isCancellingAction) androidx.compose.material3.MaterialTheme.colorScheme.error else palette.content,
                modifier = Modifier.size(22.dp),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = title,
                    style = AppTypography.cardTitle,
                    fontWeight = FontWeight.Bold,
                    color = if (isCancellingAction) androidx.compose.material3.MaterialTheme.colorScheme.error else palette.content,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (subtitle.isNotBlank()) Text(
                    text = subtitle,
                    style = AppTypography.labelSmall,
                    color = if (isCancellingAction) androidx.compose.material3.MaterialTheme.colorScheme.error else palette.content,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

        }
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun ExtractStartButtonPreview() {
    DivarFilingTheme {
        ExtractStartButton(
            enabled = true,
            onClick = {},
            modifier = Modifier.padding(AppSpacing.screenHorizontal),
        )
    }
}
