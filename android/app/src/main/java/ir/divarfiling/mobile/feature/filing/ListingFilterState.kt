package ir.divarfiling.mobile.feature.filing

/**
 * حالت فیلتر حرفه‌ای فایلینگ — هم‌راستا با query params موبایل/وب.
 */
data class ListingFilterState(
    val priceMin: Long? = null,
    val priceMax: Long? = null,
    val areaMin: Int? = null,
    val areaMax: Int? = null,
    val rooms: String = "",
    val neighborhood: String = "",
    val yearMin: Int? = null,
    val yearMax: Int? = null,
    val parking: String = "", // "" | "1" | "0"
    val elevator: String = "",
    val storage: String = "",
    val consultant: String = "", // "" | "1" | "0" | genuine_personal | disguised_consultant
    val value: String = "", // "" | below | fair | above
    val unique: Boolean = false,
    val newOnly: Boolean = false,
    val retentionWarning: Boolean = false,
    val sort: String = "",
    val sourceStatus: String = "",
    val street: String = "",
    val favoritesOnly: Boolean = false,
    val duplicatesOnly: Boolean = false,
    val hasGeo: Boolean = false,
    val token: String = "",
    val description: String = "",
    val tag: String = "",
    val depositMin: Long? = null,
    val depositMax: Long? = null,
    val rentMin: Long? = null,
    val rentMax: Long? = null,
) {
    fun activeCount(includeSort: Boolean = false): Int {
        var n = 0
        if (priceMin != null) n++
        if (priceMax != null) n++
        if (areaMin != null) n++
        if (areaMax != null) n++
        if (rooms.isNotBlank()) n++
        if (neighborhood.isNotBlank()) n++
        if (street.isNotBlank()) n++
        if (yearMin != null) n++
        if (yearMax != null) n++
        if (parking.isNotBlank()) n++
        if (elevator.isNotBlank()) n++
        if (storage.isNotBlank()) n++
        if (consultant.isNotBlank()) n++
        if (value.isNotBlank()) n++
        if (depositMin != null) n++
        if (depositMax != null) n++
        if (rentMin != null) n++
        if (rentMax != null) n++
        if (newOnly) n++
        if (retentionWarning) n++
        if (favoritesOnly) n++
        if (duplicatesOnly) n++
        if (hasGeo) n++
        if (token.isNotBlank()) n++
        if (description.isNotBlank()) n++
        if (tag.isNotBlank()) n++
        if (sourceStatus.isNotBlank()) n++
        if (includeSort && sort.isNotBlank()) n++
        return n
    }

    fun toQueryMap(datasetId: String? = null): Map<String, String> {
        val out = linkedMapOf<String, String>()
        priceMin?.let { out["price_min"] = it.toString() }
        priceMax?.let { out["price_max"] = it.toString() }
        areaMin?.let { out["area_min"] = it.toString() }
        areaMax?.let { out["area_max"] = it.toString() }
        if (rooms.isNotBlank()) out["rooms"] = rooms.trim()
        if (neighborhood.isNotBlank()) out["neighborhood"] = neighborhood.trim()
        if (street.isNotBlank()) out["street"] = street.trim()
        yearMin?.let { out["year_min"] = it.toString() }
        yearMax?.let { out["year_max"] = it.toString() }
        if (parking.isNotBlank()) out["parking"] = parking
        if (elevator.isNotBlank()) out["elevator"] = elevator
        if (storage.isNotBlank()) out["storage"] = storage
        if (consultant.isNotBlank()) out["consultant"] = consultant
        if (value.isNotBlank()) out["value"] = value
        depositMin?.let { out["deposit_min"] = it.toString() }
        depositMax?.let { out["deposit_max"] = it.toString() }
        rentMin?.let { out["rent_min"] = it.toString() }
        rentMax?.let { out["rent_max"] = it.toString() }
        if (newOnly) out["new_only"] = "1"
        if (retentionWarning) out["retention_warning"] = "1"
        if (favoritesOnly) out["favorites"] = "1"
        if (duplicatesOnly) out["duplicates"] = "1"
        if (hasGeo) out["has_geo"] = "1"
        if (token.isNotBlank()) out["token"] = token.trim()
        if (description.isNotBlank()) out["desc"] = description.trim()
        if (tag.isNotBlank()) out["tag"] = tag
        if (sort.isNotBlank()) out["sort"] = sort
        if (sourceStatus.isNotBlank()) out["source_status"] = sourceStatus
        if (!datasetId.isNullOrBlank()) out["dataset_id"] = datasetId
        return out
    }

    companion object {
        fun fromParams(params: Map<String, String>): ListingFilterState = ListingFilterState(
            priceMin = params["price_min"]?.toLongOrNull(),
            priceMax = params["price_max"]?.toLongOrNull(),
            areaMin = params["area_min"]?.toIntOrNull(),
            areaMax = params["area_max"]?.toIntOrNull(),
            rooms = params["rooms"].orEmpty(),
            neighborhood = params["neighborhood"].orEmpty(),
            street = params["street"].orEmpty(),
            yearMin = params["year_min"]?.toIntOrNull(),
            yearMax = params["year_max"]?.toIntOrNull(),
            parking = params["parking"].orEmpty(),
            elevator = params["elevator"].orEmpty(),
            storage = params["storage"].orEmpty(),
            consultant = when (val raw = params["consultant"].orEmpty()) {
                "disguised" -> "disguised_consultant"
                else -> raw
            },
            value = params["value"].orEmpty(),
            depositMin = params["deposit_min"]?.toLongOrNull(),
            depositMax = params["deposit_max"]?.toLongOrNull(),
            rentMin = params["rent_min"]?.toLongOrNull(),
            rentMax = params["rent_max"]?.toLongOrNull(),
            favoritesOnly = params["favorites"] == "1",
            duplicatesOnly = params["duplicates"] == "1",
            hasGeo = params["has_geo"] == "1",
            token = params["token"].orEmpty(),
            description = params["desc"].orEmpty(),
            tag = params["tag"].orEmpty(),
            newOnly = params["new_only"] == "1",
            retentionWarning = params["retention_warning"] == "1",
            sort = params["sort"].orEmpty(),
            sourceStatus = params["source_status"].orEmpty(),
        )
    }
}

val ListingSortOptions = listOf(
    "" to "پیش‌فرض",
    "-created_at" to "جدیدترین فایل ثبت‌شده",
    "created_at" to "قدیمی‌ترین فایل ثبت‌شده",
    "-published_at" to "جدیدترین زمان انتشار آگهی",
    "published_at" to "قدیمی‌ترین زمان انتشار آگهی",
    "-price" to "گران‌ترین",
    "price" to "ارزان‌ترین",
    "-deposit" to "ودیعه بیشتر",
    "deposit" to "ودیعه کمتر",
    "-rent" to "اجاره ماهانه بیشتر",
    "rent" to "اجاره ماهانه کمتر",
    "-area" to "بزرگ‌ترین متراژ",
    "area" to "کوچک‌ترین متراژ",
    "neighborhood" to "محله (الفبایی)",
    "-neighborhood" to "محله (معکوس الفبایی)",
    "title" to "عنوان (الفبا)",
)

val ListingAdvertiserOptions = listOf(
    "" to "همه",
    "genuine_personal" to "مالک واقعی",
    "0" to "شخصی",
    "1" to "مشاور",
    "disguised_consultant" to "مشاور پنهان",
)

val ListingValueOptions = listOf(
    "" to "همه",
    "below" to "زیر بازار",
    "fair" to "متعارف",
    "above" to "بالای بازار",
)

val ListingTriStateOptions = listOf(
    "" to "مهم نیست",
    "1" to "دارد",
    "0" to "ندارد",
)

/** Each quick choice maps to an existing server-side query parameter. */
internal enum class ListingQuickFilter(val label: String, val description: String) {
    UNIQUE("بدون تکرار", "از هر آگهی تکراری فقط یک مورد"),
    NEW_ONLY("فقط جدید", "فایل‌های تازه اضافه‌شده"),
    FAVORITES("فقط علاقه‌مندی‌ها", "آگهی‌هایی که نشان کرده‌اید"),
    HAS_GEO("دارای موقعیت روی نقشه", "فایل‌هایی که مختصات دارند"),
    DUPLICATES("فقط فایل‌های تکراری", "آگهی‌های دارای نسخه تکراری"),
    RETENTION_WARNING("در آستانه پاک‌سازی", "آگهی‌های نزدیک به پایان مهلت نگهداری");

    fun isSelected(state: ListingFilterState): Boolean = when (this) {
        UNIQUE -> state.unique
        NEW_ONLY -> state.newOnly
        FAVORITES -> state.favoritesOnly
        HAS_GEO -> state.hasGeo
        DUPLICATES -> state.duplicatesOnly
        RETENTION_WARNING -> state.retentionWarning
    }

    fun toggle(state: ListingFilterState): ListingFilterState = when (this) {
        UNIQUE -> state.copy(unique = !state.unique, duplicatesOnly = if (state.unique) state.duplicatesOnly else false)
        NEW_ONLY -> state.copy(newOnly = !state.newOnly)
        FAVORITES -> state.copy(favoritesOnly = !state.favoritesOnly)
        HAS_GEO -> state.copy(hasGeo = !state.hasGeo)
        DUPLICATES -> state.copy(duplicatesOnly = !state.duplicatesOnly, unique = if (state.duplicatesOnly) state.unique else false)
        RETENTION_WARNING -> state.copy(retentionWarning = !state.retentionWarning)
    }
}

internal val ListingSourceStatusOptions = listOf(
    "" to "همه وضعیت‌ها",
    "removed" to "حذف‌شده از دیوار",
    "not_found" to "در انتظار تأیید",
    "review" to "نیازمند بررسی",
    "active" to "فعال در آخرین بررسی",
    "unchecked" to "بررسی‌نشده",
    "temporary_error" to "بررسی ناموفق",
)

internal val ListingTagOptions = listOf(
    "" to "همه برچسب‌ها",
    "تماس" to "تماس",
    "بازدید" to "بازدید",
    "علاقه‌مند" to "علاقه‌مند",
    "رد" to "رد",
)

internal val ListingRoomOptions = listOf("" to "همه", "1" to "۱", "2" to "۲", "3" to "۳", "4+" to "۴+")
