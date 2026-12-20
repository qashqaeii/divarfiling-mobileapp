package ir.divarfiling.mobile.feature.filing.insights

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.layout.ContentScale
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
    Column(Modifier.fillMaxWidth().heightIn(max = 680.dp).padding(horizontal = 12.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("مقایسه آگهی‌ها", style = AppTypography.sectionTitle, color = DfThemeColors.textPrimary())
                Text(DateUtils.toPersianDigits(listings.size.toString()) + " ملک انتخاب‌شده",
                    style = AppTypography.meta, color = DfThemeColors.textSecondary())
            }
            IconButton(onClick = onClose) { Icon(DfIcons.X, "بستن", tint = DfThemeColors.textSecondary()) }
        }
        HorizontalDivider(color = DfThemeColors.outlineSubtle())
        Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()).padding(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listings.forEachIndexed { i, listing ->
                    Surface(Modifier.weight(1f), shape = RoundedCornerShape(12.dp),
                        color = DfThemeColors.surface(), border = BorderStroke(1.dp, DfThemeColors.outlineSubtle())) {
                        Column(Modifier.padding(6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Text("ملک " + DateUtils.toPersianDigits((i + 1).toString()),
                                    modifier = Modifier.weight(1f), style = AppTypography.labelSmall,
                                    color = DfThemeColors.textSecondary())
                                IconButton(onClick = { onRemove(listing.token) }, modifier = Modifier.size(48.dp)) {
                                    Icon(DfIcons.X, "حذف از مقایسه", modifier = Modifier.size(16.dp), tint = DfThemeColors.textSecondary())
                                }
                            }
                            DfListingImage(thumbnailUrl = listing.thumbnailUrl,
                                modifier = Modifier.fillMaxWidth().height(72.dp),
                                contentScale = ContentScale.Crop)
                            Text(listing.title?.takeIf { it.isNotBlank() } ?: "بدون عنوان",
                                style = AppTypography.labelLarge, fontWeight = FontWeight.SemiBold,
                                color = DfThemeColors.textPrimary(), minLines = 2, maxLines = 2,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                        }
                    }
                }
            }
            val sections = listOf(
                "قیمت و معامله" to listOf(0, 2, 3, 4, 5, 13),
                "موقعیت و مشخصات" to listOf(1, 6, 7, 8, 9),
                "امکانات ملک" to listOf(10, 11, 12),
                "دسترسی‌های اطراف" to listOf(14, 15)
            )
            sections.forEach { (title, indices) ->
                Text(title, style = AppTypography.labelLarge, fontWeight = FontWeight.SemiBold,
                    color = DfThemeColors.textPrimary())
                Surface(shape = RoundedCornerShape(12.dp), color = DfThemeColors.surface(),
                    border = BorderStroke(1.dp, DfThemeColors.outlineSubtle())) {
                    Column(Modifier.fillMaxWidth()) {
                        val visible = indices.filter { index -> listings.any { rows[index].second(it) != "—" } || index >= 14 }
                        if (visible.isEmpty()) Text("اطلاعات ثبت نشده", Modifier.padding(10.dp),
                            style = AppTypography.meta, color = DfThemeColors.textSecondary())
                        visible.forEachIndexed { pos, index ->
                            val (label, value) = rows[index]
                            Column(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp)) {
                                Text(label, Modifier.fillMaxWidth(), style = AppTypography.labelSmall,
                                    color = DfThemeColors.textSecondary(), textAlign = TextAlign.Center)
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listings.forEach { listing ->
                                        Text(DateUtils.toPersianDigits(value(listing)), Modifier.weight(1f).padding(vertical = 4.dp),
                                            style = AppTypography.labelLarge, color = DfThemeColors.textPrimary(),
                                            fontWeight = if (index in 2..5) FontWeight.SemiBold else FontWeight.Normal,
                                            textAlign = TextAlign.Center)
                                    }
                                }
                            }
                            if (pos < visible.lastIndex) HorizontalDivider(color = DfThemeColors.outlineSubtle())
                        }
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
        }
        HorizontalDivider(color = DfThemeColors.outlineSubtle())
        DfFeatureAction("بستن", onClose, Modifier.fillMaxWidth().padding(vertical = 6.dp), secondary = true)
    }
}

private fun money(value: Long?): String = value?.takeIf { it > 0 }?.let(FormatUtils::formatPriceToman) ?: "—"
