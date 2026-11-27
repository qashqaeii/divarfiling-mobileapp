package ir.divarfiling.mobile.feature.marketplace

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import ir.divarfiling.mobile.core.design.components.DfMaterialTextButton as TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.divarfiling.mobile.core.design.*
import ir.divarfiling.mobile.core.design.components.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarketplacePublisherScreen(onBack: () -> Unit, onProperty: (Long) -> Unit, onStorefront: () -> Unit = {}, onLeads: () -> Unit = {}, viewModel: MarketplacePublisherViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var search by rememberSaveable { mutableStateOf("") }
    var details by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(state.revision) { viewModel.refreshDashboard() }
    Scaffold(containerColor = DfScreenContainerColor, topBar = {
        DfFeatureHeader("بازار املاک", "مدیریت انتشار و عملکرد آگهی‌ها", onBack, viewModel::refreshDashboard, state.dashboardLoading)
    }) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding),
            contentPadding = PaddingValues(horizontal = AppSpacing.screenHorizontal, vertical = AppSpacing.md),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            state.stats?.let { stats ->
                item(key = "stats") {
                    DfFeatureCard {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            DfFeatureSection("عملکرد بازار", icon = DfIcons.BarChart)
                            DfAdaptiveKpiRow(preferredColumns = 3) {
                                MarketplaceMetric("آگهی فعال", stats.active, Modifier.weight(1f))
                                MarketplaceMetric("بازدید صفحه", stats.shareViews, Modifier.weight(1f))
                                MarketplaceMetric("درخواست", stats.contacts + stats.visits, Modifier.weight(1f))
                            }
                            if (stats.expiringSoon > 0) {
                                DfStatusBanner(message = DateUtils.toPersianDigits("${stats.expiringSoon} آگهی تا ۷ روز آینده منقضی می‌شود."),
                                    actionLabel = "بررسی", onAction = { viewModel.filter("expiring_soon") })
                            }
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Text("منتشر نشده: " + DateUtils.toPersianDigits(stats.unpublished.toString()), Modifier.weight(1f),
                                    style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                                TextButton(onClick = { details = !details }) {
                                    Text(if (details) "آمار کمتر" else "جزئیات آمار")
                                    Icon(if (details) DfIcons.ChevronUp else DfIcons.ChevronDown, null, Modifier.size(16.dp))
                                }
                            }
                            if (details) {
                                HorizontalDivider(color = DfThemeColors.outlineSubtle())
                                listOf(
                                    listOf("نمایش در بازار" to stats.impressions, "تماس" to stats.contacts),
                                    listOf("درخواست بازدید" to stats.visits, "نزدیک انقضا" to stats.expiringSoon),
                                    listOf("منقضی" to stats.expired, "متوقف" to stats.paused),
                                    listOf("تعلیق" to stats.suspended, "حذف‌شده" to stats.removed),
                                ).forEach { pair ->
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        pair.forEach { (label, value) -> MarketplaceMetric(label, value, Modifier.weight(1f)) }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            item(key = "actions") {
                DfAdaptiveFieldRow {
                    MarketplaceShortcut("ویترین اختصاصی", "پروفایل عمومی", DfIcons.Building, onStorefront, Modifier.weight(1f))
                    MarketplaceShortcut("درخواست مشتری", "لیدها و پیگیری", DfIcons.Inbox, onLeads, Modifier.weight(1f))
                }
            }
            item(key = "search") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    DfFeatureSection("آگهی‌های من", DateUtils.toPersianDigits("${state.total} مورد"), DfIcons.List)
                    DfFeatureSearch(search, { search = it }, "عنوان یا محله", viewModel::search)
                }
            }
            item(key = "filters") {
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                    listOf("" to "همه", "فعال" to "فعال", "متوقف" to "متوقف", "منقضی" to "منقضی",
                        "expiring_soon" to "نزدیک انقضا", "حذف‌شده" to "حذف‌شده", "suspended" to "تعلیق").forEach { (key, label) ->
                        DfFeatureFilter(selected = state.filter == key, onClick = { viewModel.filter(key) }, label = label)
                    }
                }
            }
            if (state.dashboardLoading) item(key = "loading") { LinearProgressIndicator(Modifier.fillMaxWidth()) }
            state.dashboardError?.let { error ->
                item(key = "error") {
                    DfErrorBanner(message = error, onRetry = viewModel::refreshDashboard)
                }
            }
            if (!state.dashboardLoading && state.dashboardError == null && state.rows.isEmpty()) {
                item(key = "empty") {
                    DfFeatureCard(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(AppSpacing.lg), verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                            val filtered = search.isNotBlank() || state.filter.isNotBlank()
                            Text(if (filtered) "نتیجه‌ای مطابق فیلتر پیدا نشد" else "آگهی‌ای در این فهرست نیست",
                                style = AppTypography.cardTitle, fontWeight = FontWeight.Bold)
                            Text(if (filtered) "عبارت جستجو یا فیلتر را تغییر دهید." else "از فایل‌های شخصی، ملک واجد شرایط را انتخاب و در بازار منتشر کنید.",
                                color = DfThemeColors.textSecondary())
                        }
                    }
                }
            }
            items(state.rows, key = { it.id }) { row ->
                DfFeatureCard {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
                            DfListingImage(thumbnailUrl = row.thumb, modifier = Modifier.size(84.dp), shape = AppShapes.CardSmall)
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(row.title, style = AppTypography.cardTitle, fontWeight = FontWeight.Bold, maxLines = 2,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                                if (row.location.isNotBlank()) Text(row.location, style = AppTypography.labelSmall, color = DfThemeColors.textSecondary(), maxLines = 1)
                                DfFeatureStatus(row.state.statusLabel.ifBlank { "منتشر نشده" }, positive = row.state.active, danger = row.state.suspended)
                            }
                        }
                        if (row.priceLabel.isNotBlank()) Text(DateUtils.toPersianDigits(row.priceLabel), style = AppTypography.cardTitle,
                            color = DfThemeColors.primary(), fontWeight = FontWeight.SemiBold)
                        HorizontalDivider(color = DfThemeColors.outlineSubtle())
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(DfIcons.Clock, null, Modifier.size(16.dp), tint = DfThemeColors.textSecondary())
                            Text(if (row.state.expiresLabel.isNotBlank()) "اعتبار تا " + DateUtils.toPersianDigits(row.state.expiresLabel) else "بدون تاریخ اعتبار",
                                Modifier.weight(1f), style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                            Text(DateUtils.toPersianDigits("${row.state.impressions} نمایش"), style = AppTypography.labelSmall)
                            Text(DateUtils.toPersianDigits("${row.state.contacts + row.state.visits} تعامل"), style = AppTypography.labelSmall)
                        }
                        DfAdaptiveFieldRow {
                            DfFeatureAction(text = "مدیریت انتشار", onClick = { viewModel.openProperty(row.propertyId) }, modifier = Modifier.weight(1f))
                            DfFeatureAction(secondary = true, text = "پرونده ملک", onClick = { onProperty(row.propertyId) }, modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
            if (state.hasMore) item(key = "more") {
                DfFeatureAction(secondary = true, text = "نمایش بیشتر", onClick = viewModel::more, enabled = !state.dashboardLoading, modifier = Modifier.fillMaxWidth())
            }
        }
    }
    MarketplacePublicationSheet(state, viewModel, onEdit = state.propertyId?.let { id -> { onProperty(id) } })
}

@Composable
private fun MarketplaceShortcut(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(onClick = onClick, modifier = modifier, color = DfThemeColors.surface(), shape = AppShapes.Card,
        border = androidx.compose.foundation.BorderStroke(1.dp, DfThemeColors.outlineSubtle())) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(icon, null, Modifier.size(22.dp), tint = DfThemeColors.primary())
            Text(title, style = AppTypography.labelLarge, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(subtitle, style = AppTypography.labelSmall, color = DfThemeColors.textSecondary(), maxLines = 1)
        }
    }
}
