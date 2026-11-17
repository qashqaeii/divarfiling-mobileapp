package ir.divarfiling.mobile.feature.crm.components

import androidx.compose.ui.graphics.Color
import ir.divarfiling.mobile.core.network.ArchiveDueStatusDto

enum class ArchiveDueFilter(val apiValue: String?, val shortLabel: String) {
    ALL(null, "همه"),
    PAST("past", "گذشته"),
    TODAY("today", "امروز"),
    WEEK("week", "۷ روز"),
    MONTH("month", "۳۰ روز"),
    LATER("later", "بعدتر"),
    NONE("none", "بدون سررسید"),
    ;

    companion object {
        fun fromApiValue(raw: String?): ArchiveDueFilter = entries.firstOrNull {
            it.apiValue?.equals(raw, ignoreCase = true) == true
        } ?: ALL
    }
}

object ArchiveDueColors {
    const val PAST = 0xFFDC2626
    const val TODAY = 0xFFEA580C
    const val WEEK = 0xFFD97706
    const val MONTH = 0xFF16A34A
    const val LATER = 0xFF2563EB
    const val NONE = 0xFF6B7280
}

fun archiveDueColorFromHex(hex: String?): Color {
    if (hex.isNullOrBlank()) return Color(ArchiveDueColors.NONE)
    return runCatching {
        val normalized = hex.trim().removePrefix("#")
        Color(0xFF000000L or normalized.toLong(16))
    }.getOrElse { Color(ArchiveDueColors.NONE) }
}

fun archiveDueColorFromStatus(status: ArchiveDueStatusDto?): Color =
    archiveDueColorFromHex(status?.color)

fun archiveDueColorForFilter(filter: ArchiveDueFilter): Color = when (filter) {
    ArchiveDueFilter.PAST -> Color(ArchiveDueColors.PAST)
    ArchiveDueFilter.TODAY -> Color(ArchiveDueColors.TODAY)
    ArchiveDueFilter.WEEK -> Color(ArchiveDueColors.WEEK)
    ArchiveDueFilter.MONTH -> Color(ArchiveDueColors.MONTH)
    ArchiveDueFilter.LATER -> Color(ArchiveDueColors.LATER)
    ArchiveDueFilter.NONE -> Color(ArchiveDueColors.NONE)
    ArchiveDueFilter.ALL -> Color(ArchiveDueColors.NONE)
}

fun archiveDueKpiTint(filter: ArchiveDueFilter): Color = archiveDueColorForFilter(filter)