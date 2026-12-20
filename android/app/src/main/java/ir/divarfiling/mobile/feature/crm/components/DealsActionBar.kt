package ir.divarfiling.mobile.feature.crm.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.DivarFilingTheme

/**
 * Single create CTA above the deal results; avoid an overlaid FAB that hid the
 * search filters and global bottom navigation. All three tools stay visible.
 */
@Composable
fun DealsActionBar(
    onNewDeal: () -> Unit,
    onContactsClick: () -> Unit,
    onSalesStagesClick: () -> Unit,
    onFinanceClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth()
            .padding(horizontal = AppSpacing.screenHorizontal),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
    ) {
        DealsSolidButton(
            text = "+ ثبت معامله جدید",
            onClick = onNewDeal,
            modifier = Modifier.fillMaxWidth(),
        )
        DealsToolAction("امور مالی", DfIcons.Coins, onFinanceClick)
        DealsToolAction("مخاطبین", DfIcons.Users, onContactsClick)
        DealsToolAction("مراحل فروش", DfIcons.SlidersHorizontal, onSalesStagesClick)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DealsToolAction(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth()) {
        androidx.compose.material3.HorizontalDivider(color = DfThemeColors.outlineSubtle())
        Surface(onClick = onClick, color = androidx.compose.ui.graphics.Color.Transparent) {
            Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm), verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = DfThemeColors.textSecondary(), modifier = Modifier.size(20.dp))
                Text(title, modifier = Modifier.weight(1f), style = AppTypography.labelLarge, fontWeight = FontWeight.SemiBold,
                    color = DfThemeColors.textPrimary())
                Icon(DfIcons.ChevronLeft, contentDescription = null, tint = DfThemeColors.textMuted(), modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, name = "Deals actions 360")
@Preview(showBackground = true, widthDp = 412, name = "Deals actions 412")
@Composable
private fun DealsActionBarPreview() {
    DivarFilingTheme {
        DealsActionBar(
            onNewDeal = {},
            onContactsClick = {},
            onSalesStagesClick = {},
            onFinanceClick = {},
        )
    }
}
