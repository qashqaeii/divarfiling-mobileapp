package ir.divarfiling.mobile.feature.crm.divarimport

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.components.DfImageGallery
import kotlinx.serialization.json.*
import java.text.NumberFormat
import java.util.Locale

private fun JsonObject.value(key: String): String? =
    (get(key) as? JsonPrimitive)?.takeUnless { it is JsonNull }?.content?.takeIf { it.isNotBlank() }

private fun formattedNumber(value: String): String =
    DateUtils.toPersianDigits(value.toBigDecimalOrNull()?.let {
        NumberFormat.getNumberInstance(Locale.US).apply { maximumFractionDigits = 2 }.format(it)
    } ?: value)

@Composable
internal fun DivarPropertyPreviewContent(
    preview: DivarPropertyPreview,
    selectedFolderId: Long?,
    onFolderSelected: (Long?) -> Unit,
    enabled: Boolean = true,
) {
    val property = preview.property
    val images = remember(property) {
        (property["images"] as? JsonArray)?.mapNotNull { (it as? JsonPrimitive)?.contentOrNull }
            ?.filter { it.startsWith("https://") }?.distinct().orEmpty()
    }
    var expanded by remember(preview.previewId) { mutableStateOf(false) }
    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), color = DfThemeColors.surface(), contentColor = DfThemeColors.textPrimary(), border = androidx.compose.foundation.BorderStroke(1.dp, DfThemeColors.outlineSubtle())) {
        Column(Modifier.fillMaxWidth().padding(AppSpacing.md), verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
            if (images.isNotEmpty()) {
                DfImageGallery(images, modifier = Modifier.clip(RoundedCornerShape(14.dp)), heroHeight = 190.dp)
            }
            Text("مشخصات دریافت‌شده", style = AppTypography.meta, color = DfThemeColors.textSecondary())
            Text(property.value("title").orEmpty(), style = AppTypography.sectionTitle, fontWeight = FontWeight.Bold)
            Text(listOfNotNull(property.value("deal_mode"), property.value("property_type")).joinToString(" · "),
                style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary())
            val location = listOfNotNull(property.value("city"), property.value("district"), property.value("neighborhood")).distinct().joinToString("، ")
            if (location.isNotBlank()) Text(location, style = AppTypography.bodyDescription)
            val prices = listOf("sale_price" to "قیمت فروش", "deposit" to "ودیعه", "monthly_rent" to "اجاره ماهانه")
            prices.forEach { (key, label) ->
                property.value(key)?.let {
                    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp),
                        color = DfThemeColors.surface(),
                        contentColor = DfThemeColors.textPrimary(),
                        border = androidx.compose.foundation.BorderStroke(1.dp, DfThemeColors.outlineSubtle())) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(label, style = AppTypography.meta)
                            Text(formattedNumber(it) + " تومان", style = AppTypography.cardTitle, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            HorizontalDivider()
            val specs = listOf("area" to "متراژ", "rooms" to "اتاق", "floor" to "طبقه", "build_year" to "سال ساخت", "total_floors" to "تعداد طبقات")
            specs.mapNotNull { (key, label) -> property.value(key)?.let { label to (formattedNumber(it) + if (key == "area") " متر" else "") } }
                .chunked(2).forEach { pair ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                        pair.forEach { (label, value) ->
                            Surface(Modifier.weight(1f), shape = RoundedCornerShape(10.dp),
                                color = DfThemeColors.surface(),
                                contentColor = DfThemeColors.textPrimary(),
                                border = androidx.compose.foundation.BorderStroke(1.dp, DfThemeColors.outlineSubtle())) {
                                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(label, style = AppTypography.meta)
                                    Text(value, style = AppTypography.cardTitle)
                                }
                            }
                        }
                    }
                }
            val amenities = listOf("has_parking" to "پارکینگ", "has_storage" to "انباری", "has_elevator" to "آسانسور")
                .filter { property.value(it.first) == "true" }.joinToString(" · ") { it.second }
            if (amenities.isNotBlank()) Text(amenities, style = AppTypography.bodyDescription)
            property.value("address")?.let { Text(it, style = AppTypography.bodyDescription) }
            property.value("source_description")?.let { description ->
                HorizontalDivider()
                Text("توضیحات آگهی", style = AppTypography.cardTitle)
                Text(description, style = AppTypography.bodyDescription, maxLines = if (expanded) Int.MAX_VALUE else 4)
                if (description.length > 100) TextButton(onClick = { expanded = !expanded }) {
                    Text(if (expanded) "نمایش کمتر" else "مشاهده توضیحات کامل")
                }
            }
        }
    }
    Text("زونکن مقصد (اختیاری)", style = AppTypography.cardTitle)
    var folderMenu by remember(preview.previewId) { mutableStateOf(false) }
    val selected = preview.folders.firstOrNull { it.id == selectedFolderId }
    Box(Modifier.fillMaxWidth()) {
        OutlinedButton(onClick = { folderMenu = true }, enabled = enabled && preview.folders.isNotEmpty(), modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
            Text(selected?.let { listOf(it.cabinetName, it.name).filter(String::isNotBlank).joinToString(" / ") } ?: "بدون زونکن")
        }
        DropdownMenu(expanded = folderMenu && enabled, onDismissRequest = { folderMenu = false }) {
            DropdownMenuItem(text = { Text("بدون زونکن") }, onClick = { onFolderSelected(null); folderMenu = false })
            preview.folders.forEach { folder ->
                DropdownMenuItem(text = { Text(listOf(folder.cabinetName, folder.name).filter(String::isNotBlank).joinToString(" / ")) },
                    onClick = { onFolderSelected(folder.id); folderMenu = false })
            }
        }
    }
    if (preview.folders.isEmpty()) Text("در حال حاضر زونکنی ندارید؛ فایل می‌تواند بدون زونکن ثبت شود.", style = AppTypography.meta)
}
