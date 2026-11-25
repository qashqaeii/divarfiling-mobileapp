package ir.divarfiling.mobile.feature.marketplace

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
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
    LaunchedEffect(state.revision) { viewModel.refreshDashboard() }
    Scaffold(containerColor = DfScreenContainerColor, topBar = {
        Row(Modifier.fillMaxWidth().statusBarsPadding().padding(AppSpacing.sm), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(DfIcons.ArrowRight, contentDescription = "بازگشت") }
            Column(Modifier.weight(1f)) {
                Text("بازار املاک", style = AppTypography.cardTitle, fontWeight = FontWeight.Bold)
                Text("مدیریت آگهی‌ها و عملکرد انتشار", style = AppTypography.labelSmall, color = DfThemeColors.textMuted())
            }
            TextButton(onClick = viewModel::refreshDashboard) { Text("تازه‌سازی") }
        }
    }) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(horizontal = AppSpacing.screenHorizontal, vertical = AppSpacing.md),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            item(key = "leads") {
                MarketplaceEntryCard(onClick = onLeads, title = "درخواست‌های مشتریان", subtitle = "صندوق لیدها، تبدیل به CRM و تخصیص مشاور")
            }
            item(key = "storefront") {
                MarketplaceEntryCard(onClick = onStorefront, title = "ویترین اختصاصی", subtitle = "پروفایل عمومی، لینک اختصاصی و درخواست مشتریان")
            }
            state.stats?.let { stats ->
                item(key = "stats") {
                    DfFeatureCard(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(AppSpacing.md), verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                            Text("نمای کلی عملکرد", style = AppTypography.cardTitle, fontWeight = FontWeight.Bold)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                                MarketplaceMetric("آگهی فعال", stats.active, Modifier.weight(1f))
                                MarketplaceMetric("منقضی", stats.expired, Modifier.weight(1f))
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                                MarketplaceMetric("متوقف", stats.paused, Modifier.weight(1f))
                                MarketplaceMetric("تعلیق", stats.suspended, Modifier.weight(1f))
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                                MarketplaceMetric("نزدیک انقضا (۷ روز)", stats.expiringSoon, Modifier.weight(1f))
                                MarketplaceMetric("منتشر نشده", stats.unpublished, Modifier.weight(1f))
                            }
                            HorizontalDivider(color = DfThemeColors.outlineSubtle())
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                                MarketplaceMetric("نمایش در بازار", stats.impressions, Modifier.weight(1f))
                                MarketplaceMetric("بازدید صفحه", stats.shareViews, Modifier.weight(1f))
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                                MarketplaceMetric("درخواست تماس", stats.contacts, Modifier.weight(1f))
                                MarketplaceMetric("درخواست بازدید", stats.visits, Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
            item(key = "search") {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                    OutlinedTextField(value = search, onValueChange = { search = it }, label = { Text("عنوان یا محله") },
                        modifier = Modifier.weight(1f), singleLine = true)
                    TextButton(onClick = { viewModel.search(search.trim()) }) { Text("جست‌وجو") }
                }
            }
            item(key = "filters") {
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                    listOf("" to "همه", "فعال" to "فعال", "متوقف" to "متوقف", "منقضی" to "منقضی",
                        "expiring_soon" to "نزدیک انقضا", "حذف‌شده" to "حذف‌شده", "suspended" to "تعلیق").forEach { (key, label) ->
                        FilterChip(selected = state.filter == key, onClick = { viewModel.filter(key) }, label = { Text(label) })
                    }
                }
            }
            if (state.dashboardLoading) item(key = "loading") { LinearProgressIndicator(Modifier.fillMaxWidth()) }
            state.dashboardError?.let { error ->
                item(key = "error") {
                    Text(error, color = DfThemeColors.error())
                    TextButton(onClick = viewModel::refreshDashboard) { Text("تلاش مجدد") }
                }
            }
            if (!state.dashboardLoading && state.dashboardError == null && state.rows.isEmpty()) {
                item(key = "empty") {
                    DfFeatureCard(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(AppSpacing.lg), verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                            Text("آگهی‌ای در این فهرست نیست", style = AppTypography.cardTitle, fontWeight = FontWeight.Bold)
                            Text("از فایل‌های شخصی، ملک واجد شرایط را انتخاب و در بازار منتشر کنید.", color = DfThemeColors.textSecondary())
                        }
                    }
                }
            }
            items(state.rows, key = { it.id }) { row ->
                DfFeatureCard(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(AppSpacing.md), verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm), verticalAlignment = Alignment.CenterVertically) {
                            DfListingImage(thumbnailUrl = row.thumb, modifier = Modifier.size(76.dp), shape = AppShapes.CardSmall)
                            Column(Modifier.weight(1f)) {
                                Text(row.title, style = AppTypography.cardTitle, fontWeight = FontWeight.Bold)
                                if (row.location.isNotBlank()) Text(row.location, style = AppTypography.labelSmall, color = DfThemeColors.textMuted())
                            }
                        }
                        if (row.priceLabel.isNotBlank()) Text(row.priceLabel, color = DfThemeColors.primary(), fontWeight = FontWeight.Medium)
                        Text(row.state.statusLabel.ifBlank { "منتشر نشده" }, color = if (row.state.suspended) DfThemeColors.error() else DfThemeColors.primary())
                        if (row.state.expiresLabel.isNotBlank()) Text("اعتبار تا ${row.state.expiresLabel}", style = AppTypography.labelSmall)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                            MarketplaceMetric("نمایش", row.state.impressions, Modifier.weight(1f))
                            MarketplaceMetric("تعامل", row.state.contacts + row.state.visits, Modifier.weight(1f))
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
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
