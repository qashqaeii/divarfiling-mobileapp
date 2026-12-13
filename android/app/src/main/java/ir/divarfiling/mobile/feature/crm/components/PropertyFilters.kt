package ir.divarfiling.mobile.feature.crm.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfColors
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.FormatUtils
import ir.divarfiling.mobile.core.network.PropertyDto

object PropertyFilters {
    private fun locationPart(value: String?): String? =
        value?.trim()?.takeIf { it.isNotBlank() && it !in setOf("—", "-", "نامشخص") }

    fun streetLabel(property: PropertyDto): String? =
        locationPart(property.street)
            ?: locationPart(property.featureData["خیابان"])
            ?: locationPart(property.featureData["مکان_خیابان"])

    fun locationLabel(property: PropertyDto): String {
        val parts = listOfNotNull(
            locationPart(property.city),
            locationPart(property.neighborhood) ?: locationPart(property.district),
            streetLabel(property),
        )
        return parts.distinctBy {
            it.replace('ي', 'ی').replace('ى', 'ی').replace('ك', 'ک')
                .filterNot { ch -> ch.isWhitespace() || ch == '\u200c' }
        }.joinToString(" · ").ifBlank { "—" }
    }

    fun formatArea(area: Double?): String? =
        area?.let { if (it % 1.0 == 0.0) "${it.toInt()} متر" else "$it متر" }

    fun formatFloor(floor: Int?, totalFloors: Int?): String? {
        if (floor == null) return null
        return if (totalFloors != null) "طبقه $floor/$totalFloors" else "طبقه $floor"
    }

    private fun validAmount(value: Long?): Long? = value?.takeIf { it > 0L }

    fun isRentalDeal(property: PropertyDto): Boolean {
        val mode = property.dealMode.orEmpty().lowercase()
        return mode.contains("رهن") || mode.contains("اجاره") ||
            mode.contains("rent") || mode.contains("lease")
    }

    fun priceSummary(property: PropertyDto): String {
        val sale = validAmount(property.salePrice)
        val deposit = validAmount(property.deposit)
        val rent = validAmount(property.rent)
        if (isRentalDeal(property)) {
            val parts = listOfNotNull(
                deposit?.let { "رهن ${FormatUtils.formatPriceShort(it)} تومان" },
                rent?.let { "اجاره ${FormatUtils.formatPriceShort(it)} تومان" },
            )
            return parts.joinToString(" + ").ifBlank { "مبلغ رهن و اجاره ثبت نشده" }
        }
        if (isSaleDeal(property)) {
            return sale?.let { "${FormatUtils.formatPriceShort(it)} تومان" } ?: "قیمت فروش ثبت نشده"
        }
        return when {
            sale != null -> "${FormatUtils.formatPriceShort(sale)} تومان"
            deposit != null || rent != null -> listOfNotNull(
                deposit?.let { "رهن ${FormatUtils.formatPriceShort(it)} تومان" },
                rent?.let { "اجاره ${FormatUtils.formatPriceShort(it)} تومان" },
            ).joinToString(" + ")
            else -> "قیمت ثبت نشده"
        }
    }

    fun priceLabel(property: PropertyDto): String = when {
        isRentalDeal(property) -> "رهن و اجاره"
        isSaleDeal(property) -> "فروش"
        validAmount(property.salePrice) != null -> "فروش"
        validAmount(property.deposit) != null || validAmount(property.rent) != null -> "رهن و اجاره"
        else -> ""
    }

    fun jalaliUpdated(property: PropertyDto): String? =
        property.updatedAt?.let { DateUtils.formatJalaliDateTime(it) }

    fun totalCount(properties: List<PropertyDto>): Int = properties.size

    fun saleCount(properties: List<PropertyDto>): Int =
        properties.count { it.dealMode?.contains("فروش") == true }

    fun rentCount(properties: List<PropertyDto>): Int =
        properties.count {
            it.dealMode?.contains("اجاره") == true || it.dealMode?.contains("رهن") == true
        }

    fun activeCount(properties: List<PropertyDto>): Int =
        properties.count { it.transactionStatus == "فعال" }

    fun isSaleDeal(property: PropertyDto): Boolean =
        property.dealMode?.contains("فروش") == true && !property.dealMode.orEmpty().contains("اجاره")

    fun propertyTypeIcon(type: String?): ImageVector = when {
        type.isNullOrBlank() -> DfIcons.Building
        type.contains("ویلا") -> DfIcons.Home
        type.contains("زمین") -> DfIcons.MapPin
        type.contains("مغازه") -> DfIcons.Building
        else -> DfIcons.Building
    }

    fun txStatusColors(status: String?): Pair<Color, Color> = when (status) {
        "فعال" -> DfColors.Green to DfColors.GreenLight
        "در مذاکره" -> DfColors.Amber to DfColors.AmberLight
        "قرارداد" -> DfColors.Purple to DfColors.PurpleContainer
        "فروخته‌شده", "اجاره‌رفته" -> DfColors.Blue to DfColors.BlueLight
        "بایگانی" -> DfColors.TextMuted to DfColors.SurfaceVariant
        else -> DfColors.Purple to DfColors.PurpleContainer
    }

    fun dealModeAccent(property: PropertyDto): Color = when {
        isSaleDeal(property) -> DfColors.Purple
        property.dealMode?.contains("رهن") == true -> DfColors.Blue
        property.dealMode?.contains("اجاره") == true -> DfColors.Amber
        else -> DfColors.Purple
    }

    fun publishDotColor(status: String?): Color = when (status) {
        "منتشرشده" -> DfColors.Green
        "پیش‌نویس" -> DfColors.Amber
        else -> DfColors.TextMuted
    }

    fun txStatusIcon(status: String?): ImageVector = when (status) {
        "فعال" -> DfIcons.Zap
        "در مذاکره" -> DfIcons.Handshake
        "قرارداد" -> DfIcons.File
        "فروخته‌شده", "اجاره‌رفته" -> DfIcons.CircleCheck
        "بایگانی" -> DfIcons.Folder
        else -> DfIcons.Tag
    }

    fun txStatusDescription(status: String?): String = when (status) {
        "فعال" -> "فایل فعال و آماده معرفی"
        "در مذاکره" -> "در حال مذاکره با مشتری"
        "قرارداد" -> "قرارداد در حال انجام"
        "فروخته‌شده" -> "معامله فروش تکمیل شد"
        "اجاره‌رفته" -> "معامله اجاره تکمیل شد"
        "بایگانی" -> "بایگانی شده — غیرفعال"
        else -> "وضعیت معامله"
    }

    fun boolFeatureLabel(has: Boolean): String = if (has) "دارد" else "ندارد"

    fun boolFeatureLabel(has: Boolean?): String = PropertyAmenityResolver.label(has)

    fun allSpecs(property: PropertyDto): List<Pair<String, String>> = buildList {
        PropertyFilters.formatArea(property.area)?.let { add("متراژ" to it) }
        property.rooms?.takeIf { it.isNotBlank() }?.let { add("اتاق" to it) }
        PropertyFilters.formatFloor(property.floor, property.totalFloors)?.let { add("طبقه" to it) }
        property.buildYear?.let { add("سال ساخت" to it.toString()) }
        property.propertyType?.takeIf { it.isNotBlank() }?.let { add("نوع ملک" to it) }
        property.dealMode?.takeIf { it.isNotBlank() }?.let { add("معامله" to ir.divarfiling.mobile.feature.crm.PropertyConstants.normalizeDealMode(it)) }
        val location = locationLabel(property)
        if (location != "—") add("موقعیت" to location)
        property.publishStatus?.takeIf { it.isNotBlank() }?.let { add("انتشار" to it) }
    }
}
