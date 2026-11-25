package ir.divarfiling.mobile.feature.filing.insights

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.*
import ir.divarfiling.mobile.core.design.components.*
import ir.divarfiling.mobile.core.network.ListingDto

internal const val MAX_COMPARE_LISTINGS = 3

internal fun toggleComparison(selected: List<ListingDto>, listing: ListingDto): List<ListingDto> =
    if (selected.any { it.token == listing.token }) selected.filterNot { it.token == listing.token }
    else if (selected.size >= MAX_COMPARE_LISTINGS) selected else selected + listing

internal fun comparisonAmenity(value: Boolean?): String = when (value) {
    true -> "دارد"
    false -> "ندارد"
    null -> "نامشخص"
}

@Composable
internal fun ListingComparisonPanel(listings: List<ListingDto>, onRemove: (String) -> Unit, onClose: () -> Unit,
    geoViewModel: ListingGeoComparisonViewModel = hiltViewModel()) {
    val geo by geoViewModel.results.collectAsStateWithLifecycle()
    val geoBusy by geoViewModel.busy.collectAsStateWithLifecycle()
    LaunchedEffect(listings.map { Triple(it.token, it.latitude, it.longitude) }) { geoViewModel.reset() }
    DisposableEffect(geoViewModel) { onDispose { geoViewModel.reset() } }
    Column(Modifier.fillMaxWidth().heightIn(max = 620.dp).verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        DfFeatureSection("مقایسه آگهی‌ها", detail = DateUtils.toPersianDigits(listings.size.toString()) + " ملک", icon = DfIcons.Scale)
        Text("مقایسه مشخصات ثبت‌شده؛ مقادیر نامشخص با خط تیره نمایش داده می‌شوند.",
            style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary())
        if (listings.size < 2) {
            Text("برای مقایسه حداقل دو آگهی انتخاب کنید.", style = AppTypography.labelLarge, color = DfThemeColors.textPrimary())
        } else {
            val rows: List<Pair<String, (ListingDto) -> String>> = listOf(
                "نوع معامله" to { it.transactionType.orEmpty().ifBlank { "—" } },
                "شهر / منطقه" to { listOfNotNull(it.city, it.district).filter(String::isNotBlank).joinToString(" · ").ifBlank { "—" } },
                "قیمت کل" to { money(it.price) },
                "قیمت هر متر" to { money(it.pricePerSqm) },
                "رهن" to { money(it.deposit) },
                "اجاره ماهانه" to { money(it.rent) },
                "متراژ" to { it.area?.takeIf { n -> n > 0 }?.let(FormatUtils::formatArea) ?: "—" },
                "اتاق" to { it.rooms?.toString() ?: "—" },
                "سال ساخت" to { it.yearBuilt?.ifBlank { "—" } ?: "—" },
                "طبقه" to { it.floor?.ifBlank { "—" } ?: "—" },
                "پارکینگ" to { comparisonAmenity(it.hasParking) },
                "انباری" to { comparisonAmenity(it.hasStorage) },
                "آسانسور" to { comparisonAmenity(it.hasElevator) },
                "ارزیابی بازار" to { it.verdict?.ifBlank { "—" } ?: "—" },
                "امتیاز دسترسی" to { item -> geo[item.token]?.let { g -> g.score?.let { score -> "$score / 100" } ?: g.error ?: "در دسترس نیست" } ?: "—" },
                "نقاط اطراف (۱ کیلومتر)" to { item -> geo[item.token]?.points?.toString() ?: "—" }
            )
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(Modifier.width(105.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    CompareCell("مشخصات", header = true)
                    rows.forEach { (label, _) -> CompareCell(label) }
                }
                listings.forEachIndexed { i, listing ->
                    Column(Modifier.width(150.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        CompareCell(listing.title?.ifBlank { null } ?: ("ملک " + (i + 1)), header = true)
                        rows.forEach { (_, value) -> CompareCell(value(listing)) }
                        DfFeatureAction("حذف از مقایسه", { onRemove(listing.token) }, Modifier.fillMaxWidth(), secondary = true)
                    }
                }
            }
            DfFeatureAction("مقایسه دسترسی‌های اطراف", { geoViewModel.analyze(listings) }, Modifier.fillMaxWidth(),
                enabled = !geoBusy, loading = geoBusy, secondary = true)
            Text("امتیاز بر پایه نقاط ثبت‌شده در نقشه، با شعاع یکسان ۱ کیلومتر و فاصله خط مستقیم است؛ نبود داده به معنی نبود امکانات نیست.",
                style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary())
            Text("رهن، اجاره و قیمت فروش جدا نمایش داده شده‌اند؛ ارزیابی بازار هر آگهی وابسته به نمونه مرجع خود آن است.",
                style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary())
        }
        HorizontalDivider(color = DfThemeColors.outlineSubtle())
        DfFeatureAction("بستن", onClose, Modifier.fillMaxWidth())
    }
}

private fun money(value: Long?): String = value?.takeIf { it > 0 }?.let(FormatUtils::formatPriceToman) ?: "—"

@Composable
private fun CompareCell(value: String, header: Boolean = false) {
    Column(Modifier.fillMaxWidth().height(if (header) 72.dp else 48.dp), verticalArrangement = Arrangement.Center) {
        Text(DateUtils.toPersianDigits(value), style = if (header) AppTypography.labelLarge else AppTypography.labelSmall,
            color = DfThemeColors.textPrimary(), maxLines = if (header) 3 else 2,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
        HorizontalDivider(color = DfThemeColors.outlineSubtle())
    }
}
