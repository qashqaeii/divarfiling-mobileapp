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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.network.PropertyLocationOptionsDto
import ir.divarfiling.mobile.core.network.neighborhoodsFor
import ir.divarfiling.mobile.core.network.streetsFor
import ir.divarfiling.mobile.core.network.propertyLocationKey
import ir.divarfiling.mobile.feature.crm.PropertyConstants
import ir.divarfiling.mobile.feature.filing.ListingLocationDropdown

@Composable
internal fun PersonalPropertyFilterBody(
    city: String, neighborhood: String, street: String,
    transactionStatus: String?, dealMode: String?, propertyType: String?,
    onCity: (String) -> Unit, onNeighborhood: (String) -> Unit, onStreet: (String) -> Unit,
    onTransactionStatus: (String?) -> Unit, onDealMode: (String?) -> Unit, onPropertyType: (String?) -> Unit,
    options: PropertyLocationOptionsDto?, loading: Boolean, error: Boolean, retry: () -> Unit,
) {
    var expanded by remember { mutableStateOf<String?>(null) }
    val toggle: (String) -> Unit = { expanded = if (expanded == it) null else it }
    val neighborhoods = remember(options, city) { options?.neighborhoodsFor(city).orEmpty() }
    val streets = remember(options, city, neighborhood) { options?.streetsFor(city, neighborhood).orEmpty() }
    PropertyFilterSection("موقعیت ملک", "با انتخاب شهر یا محله، خیابان‌های همان محدوده نمایش داده می‌شوند.") {
        if (options != null && options.locations == null) Text("برای فیلتر وابسته شهر و محله، نسخه جدید سرور لازم است.", style = AppTypography.labelSmall, color = DfThemeColors.warning())
        if (error) Text("دریافت فهرست موقعیت‌ها ناموفق بود. دوباره تلاش کنید.",
            style = AppTypography.labelSmall, color = DfThemeColors.error())
        ListingLocationDropdown(label = "شهر", value = city, options = options?.cities.orEmpty(),
            expanded = expanded == "city", onToggle = { toggle("city") },
            onSelect = { next ->
                if (propertyLocationKey(next) != propertyLocationKey(city)) { onNeighborhood(""); onStreet("") }
                onCity(next); expanded = null
            }, loading = loading,
            onRetry = retry.takeIf { error }, emptyMessage = "شهری در فایل‌ها ثبت نشده است.")
        ListingLocationDropdown(label = "محله", value = neighborhood, options = neighborhoods,
            expanded = expanded == "neighborhood", onToggle = { toggle("neighborhood") },
            onSelect = { next ->
                if (propertyLocationKey(next) != propertyLocationKey(neighborhood)) onStreet("")
                onNeighborhood(next); expanded = null
            }, loading = loading,
            onRetry = retry.takeIf { error }, emptyMessage = "محله‌ای در فایل‌ها ثبت نشده است.")
        ListingLocationDropdown(label = "خیابان", value = street, options = streets,
            expanded = expanded == "street", onToggle = { toggle("street") },
            onSelect = { onStreet(it); expanded = null }, loading = loading,
            onRetry = retry.takeIf { error }, emptyMessage = "خیابانی در فایل‌ها ثبت نشده است.")
    }
    PropertyFilterSection("مشخصات و وضعیت", "فیلترهای مستقل برای دسته‌بندی فایل‌ها") {
        ListingLocationDropdown(label = "نوع معامله", value = dealMode.orEmpty(), options = PropertyConstants.DEAL_MODES,
            expanded = expanded == "deal", onToggle = { toggle("deal") },
            onSelect = { onDealMode(it.ifBlank { null }); expanded = null })
        ListingLocationDropdown(label = "نوع ملک", value = propertyType.orEmpty(), options = PropertyConstants.PROPERTY_TYPES,
            expanded = expanded == "type", onToggle = { toggle("type") },
            onSelect = { onPropertyType(it.ifBlank { null }); expanded = null })
        ListingLocationDropdown(label = "وضعیت معامله", value = transactionStatus.orEmpty(), options = PropertyConstants.TX_STATUSES,
            expanded = expanded == "tx", onToggle = { toggle("tx") },
            onSelect = { onTransactionStatus(it.ifBlank { null }); expanded = null })
    }
}

@Composable
private fun PropertyFilterSection(title: String, subtitle: String, body: @Composable () -> Unit) {
    Surface(modifier = Modifier.fillMaxWidth(), shape = AppShapes.Card,
        color = DfThemeColors.surface(), border = BorderStroke(1.dp, DfThemeColors.outlineSubtle())) {
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, style = AppTypography.cardTitle, fontWeight = FontWeight.Bold, color = DfThemeColors.textPrimary())
            Text(subtitle, style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
            body()
        }
    }
}
