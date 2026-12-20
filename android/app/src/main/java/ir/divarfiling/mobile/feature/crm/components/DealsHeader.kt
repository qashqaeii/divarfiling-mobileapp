package ir.divarfiling.mobile.feature.crm.components

import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.DivarFilingTheme

/** Single compact toolbar; screen owns safe insets and keeps all navigation actions. */
@Composable
fun DealsHeader(
    userName: String,
    notificationCount: Int,
    onNotificationsClick: () -> Unit,
    onMenuClick: () -> Unit,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth().heightIn(min = 56.dp)
            .padding(horizontal = AppSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        onBack?.let { back ->
            IconButton(onClick = back, modifier = Modifier.size(48.dp)) {
                Icon(DfIcons.ArrowRight, "بازگشت", tint = DfThemeColors.textPrimary())
            }
        }
        Text("معاملات", modifier = Modifier.weight(1f)
            .padding(start = if (onBack == null) AppSpacing.sm else 0.dp),
            style = AppTypography.pageTitle, fontWeight = FontWeight.Bold,
            color = DfThemeColors.textPrimary())
        IconButton(onClick = onNotificationsClick, modifier = Modifier.size(48.dp)) {
            Box {
                Icon(DfIcons.Bell, contentDescription = if (notificationCount > 0)
                    "اعلان‌ها، ${DateUtils.toPersianDigits(notificationCount.toString())} خوانده‌نشده" else "اعلان‌ها",
                    tint = DfThemeColors.textSecondary(), modifier = Modifier.size(23.dp))
                if (notificationCount > 0) Box(Modifier.align(Alignment.TopEnd)
                    .size(7.dp).clip(CircleShape).background(DfThemeColors.primary()))
            }
        }
        IconButton(onClick = onMenuClick, modifier = Modifier.size(48.dp)) {
            Icon(DfIcons.MoreVertical, "تنظیمات", tint = DfThemeColors.textSecondary())
        }
    }
}

/** List controls shared by the live screen and the two-theme preview. */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
internal fun DealsListToolbar(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    hasFilters: Boolean,
    onFilters: () -> Unit,
    onCreate: () -> Unit,
    onFinance: () -> Unit,
    onTools: () -> Unit,
) {
    Column(Modifier.fillMaxWidth().padding(horizontal = AppSpacing.screenHorizontal),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
            DealsSolidButton(text = "+ معامله جدید", onClick = onCreate, modifier = Modifier.weight(1f))
            IconButton(onClick = onFinance, modifier = Modifier.size(48.dp)) {
                Icon(DfIcons.Coins, "مالی معاملات", tint = DfThemeColors.textSecondary())
            }
            IconButton(onClick = onTools, modifier = Modifier.size(48.dp)) {
                Icon(DfIcons.MoreVertical, "ابزارهای معاملات", tint = DfThemeColors.textSecondary())
            }
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            ir.divarfiling.mobile.core.design.components.DfPanelSearchField(
                query = query, onQueryChange = onQueryChange, placeholder = "جست‌وجوی معامله",
                onSearch = onSearch, modifier = Modifier.weight(1f))
            Surface(onClick = onFilters, shape = AppShapes.CardSmall, color = DfThemeColors.surface(),
                border = androidx.compose.foundation.BorderStroke(1.dp,
                    if (hasFilters) DfThemeColors.primary() else DfThemeColors.outlineSubtle())) {
                Row(Modifier.heightIn(min = 52.dp).padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(DfIcons.SlidersHorizontal, "فیلتر معاملات",
                        tint = if (hasFilters) DfThemeColors.primary() else DfThemeColors.textSecondary())
                    Text(if (hasFilters) "فیلتر فعال" else "فیلتر", style = AppTypography.labelSmall)
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360)
@Preview(showBackground = true, widthDp = 412)
@Composable
private fun DealsHeaderPreview() {
    DivarFilingTheme {
        DealsHeader(
            userName = "مشاور املاک",
            notificationCount = 12,
            onNotificationsClick = {},
            onMenuClick = {},
            onBack = {},
        )
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852, name = "Deals compact light")
@Preview(showBackground = true, widthDp = 393, heightDp = 852,
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES, name = "Deals compact dark")
@Composable
private fun DealsListPreview() {
    DivarFilingTheme {
        Surface(color = DfThemeColors.background()) {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                DealsHeader("مشاور", 2, {}, {}, onBack = {})
                DealsListToolbar("", {}, {}, false, {}, {}, {}, {})
                DealsPipelineBar(
                    columns = listOf(
                        ir.divarfiling.mobile.core.network.DealPipelineColumnDto("مذاکره", 2),
                        ir.divarfiling.mobile.core.network.DealPipelineColumnDto("بازدید", 1),
                        ir.divarfiling.mobile.core.network.DealPipelineColumnDto("قرارداد", 1),
                    ),
                    selectedStage = null, onStageClick = {}, onClearStage = {},
                )
                DealsStageSectionHeader("مذاکره", 2, modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal))
                listOf(
                    ir.divarfiling.mobile.core.network.DealDto(id = 1, title = "فروش آپارتمان ۱۲۰ متری",
                        customerName = "رضا محمدی", propertyTitle = "ولنجک", stage = "مذاکره",
                        amount = 12_500_000_000L, commissionAmount = 125_000_000L, probability = 40,
                        nextAction = ir.divarfiling.mobile.core.network.DealNextActionDto(compactLabel = "تماس · امروز"),
                        updatedAt = "2026-12-20T09:30:00Z"),
                    ir.divarfiling.mobile.core.network.DealDto(id = 2, title = "خرید آپارتمان",
                        customerName = "سارا احمدی", propertyTitle = "جردن", stage = "مذاکره",
                        amount = 18_000_000_000L, probability = 40, isStale = true, daysInStage = 3),
                ).forEach { deal ->
                    DealListCard(deal, {}, modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal))
                }
            }
        }
    }
}
