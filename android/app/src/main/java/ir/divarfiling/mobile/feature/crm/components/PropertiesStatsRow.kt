package ir.divarfiling.mobile.feature.crm.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfColors
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfDecorIcons
import ir.divarfiling.mobile.core.design.components.DfAdaptiveKpiRow
import ir.divarfiling.mobile.core.design.DivarFilingTheme
import java.text.NumberFormat
import java.util.Locale

@Composable
fun PropertiesStatsRow(
    totalCount: Int,
    saleCount: Int,
    rentCount: Int,
    activeCount: Int,
    modifier: Modifier = Modifier,
) {
    val numberFormat = NumberFormat.getNumberInstance(Locale("fa", "IR"))
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = AppSpacing.screenHorizontal),
        shape = AppShapes.Card,
        color = DfThemeColors.surface(),
        border = BorderStroke(1.dp, DfThemeColors.cardOutline()),
        shadowElevation = 0.dp,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(Brush.horizontalGradient(
                        listOf(DfThemeColors.primary(), DfThemeColors.primary().copy(alpha = 0.25f)),
                    )),
            )
            DfAdaptiveKpiRow(modifier = Modifier.padding(8.dp), preferredColumns = 4) {
                PropertiesStatCell(
                    value = numberFormat.format(totalCount),
                    label = "کل فایل‌ها",
                    iconRes = DfDecorIcons.Building,
                    modifier = Modifier.weight(1f),
                )
                PropertiesStatCell(
                    value = numberFormat.format(saleCount),
                    label = "فروش",
                    iconRes = DfDecorIcons.Coins,
                    modifier = Modifier.weight(1f),
                )
                PropertiesStatCell(
                    value = numberFormat.format(rentCount),
                    label = "اجاره",
                    iconRes = DfDecorIcons.Tag,
                    modifier = Modifier.weight(1f),
                )
                PropertiesStatCell(
                    value = numberFormat.format(activeCount),
                    label = "فعال",
                    iconRes = DfDecorIcons.Zap,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun PropertiesStatCell(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    @DrawableRes iconRes: Int? = null,
    tint: Color = DfColors.Purple,
) {
    Column(
        modifier = modifier
            .defaultMinSize(minHeight = 64.dp)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(AppSpacing.xxs),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            when {
                iconRes != null -> Image(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    contentScale = ContentScale.Fit,
                )
                icon != null -> Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(16.dp),
                )
            }
            Text(
                text = value,
                style = AppTypography.sectionTitle,
                fontWeight = FontWeight.Bold,
                color = DfThemeColors.textPrimary(),
                maxLines = 2,
                textAlign = TextAlign.Center,
            )
        }
        Text(
            text = label,
            style = AppTypography.labelSmall,
            color = DfThemeColors.textSecondary(),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

@Preview(showBackground = true, widthDp = 360)
@Preview(name = "Large numbers and large text", showBackground = true, widthDp = 320, fontScale = 1.5f)
@Preview(name = "Dark KPI", showBackground = true, widthDp = 390, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PropertiesStatsRowPreview() {
    DivarFilingTheme {
        PropertiesStatsRow(totalCount = 12540, saleCount = 8140, rentCount = 4400, activeCount = 10980)
    }
}
