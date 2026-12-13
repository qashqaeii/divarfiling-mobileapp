package ir.divarfiling.mobile.feature.team

data class AgencySpaceFilters(
    val ordering: String = "newest",
    val dealMode: String = "",
    val propertyType: String = "",
    val city: String = "",
    val district: String = "",
    val street: String = "",
    val minPrice: String = "",
    val maxPrice: String = "",
    val minDeposit: String = "",
    val maxDeposit: String = "",
    val minRent: String = "",
    val maxRent: String = "",
    val minArea: String = "",
    val maxArea: String = "",
    val availability: String = "",
    val rooms: String = "",
    val parking: String = "",
    val storage: String = "",
    val elevator: String = "",
    val wardrobe: String = "",
    val vacant: String = "",
    val twoCorner: String = "",
    val twoAccess: String = "",
    val yearMin: String = "",
    val yearMax: String = "",
    val floorMin: String = "",
    val floorMax: String = "",
    val customerType: String = "",
    val region: String = "",
    val minBudget: String = "",
    val maxBudget: String = "",
    val visibility: String = "",
    val crmCopy: String = "",
    val contactShareLevel: String = "",
    val publisherId: Long? = null,
    val publishedAfter: String = "",
    val publishedBefore: String = "",
) {
    fun activeCount(): Int {
        var count = 0
        if (ordering != "newest") count++
        if (dealMode.isNotBlank()) count++
        if (propertyType.isNotBlank()) count++
        if (city.isNotBlank()) count++
        if (district.isNotBlank()) count++
        if (street.isNotBlank()) count++
        if (minPrice.isNotBlank()) count++
        if (maxPrice.isNotBlank()) count++
        if (minDeposit.isNotBlank()) count++
        if (maxDeposit.isNotBlank()) count++
        if (minRent.isNotBlank()) count++
        if (maxRent.isNotBlank()) count++
        if (minArea.isNotBlank()) count++
        if (maxArea.isNotBlank()) count++
        if (availability.isNotBlank()) count++
        if (rooms.isNotBlank()) count++
        if (parking.isNotBlank()) count++
        if (storage.isNotBlank()) count++
        if (elevator.isNotBlank()) count++
        if (wardrobe.isNotBlank()) count++
        if (vacant.isNotBlank()) count++
        if (twoCorner.isNotBlank()) count++
        if (twoAccess.isNotBlank()) count++
        if (yearMin.isNotBlank()) count++
        if (yearMax.isNotBlank()) count++
        if (floorMin.isNotBlank()) count++
        if (floorMax.isNotBlank()) count++
        if (customerType.isNotBlank()) count++
        if (region.isNotBlank()) count++
        if (minBudget.isNotBlank()) count++
        if (maxBudget.isNotBlank()) count++
        if (visibility.isNotBlank()) count++
        if (crmCopy.isNotBlank()) count++
        if (contactShareLevel.isNotBlank()) count++
        if (publisherId != null) count++
        if (publishedAfter.isNotBlank()) count++
        if (publishedBefore.isNotBlank()) count++
        return count
    }

    fun appendQueryParams(
        tab: String,
        into: MutableMap<String, String>,
    ) {
        if (ordering.isNotBlank() && ordering != "newest") into["ordering"] = ordering
        if (dealMode.isNotBlank()) into["deal_mode"] = dealMode.trim()
        if (propertyType.isNotBlank()) into["property_type"] = propertyType.trim()
        if (city.isNotBlank()) into["city"] = city.trim()
        if (district.isNotBlank()) into["district"] = district.trim()
        if (street.isNotBlank()) into["street"] = street.trim()
        if (minPrice.isNotBlank()) into["min_price"] = minPrice.trim()
        if (maxPrice.isNotBlank()) into["max_price"] = maxPrice.trim()
        if (minDeposit.isNotBlank()) into["min_deposit"] = minDeposit.trim()
        if (maxDeposit.isNotBlank()) into["max_deposit"] = maxDeposit.trim()
        if (minRent.isNotBlank()) into["min_rent"] = minRent.trim()
        if (maxRent.isNotBlank()) into["max_rent"] = maxRent.trim()
        if (minArea.isNotBlank()) into["min_area"] = minArea.trim()
        if (maxArea.isNotBlank()) into["max_area"] = maxArea.trim()
        if (availability in setOf("unknown","available","unavailable","transacted")) into["availability"] = availability
        if (rooms.isNotBlank()) into["rooms"] = rooms.trim()
        if (parking.isNotBlank()) into["parking"] = parking.trim()
        if (storage.isNotBlank()) into["storage"] = storage.trim()
        if (elevator.isNotBlank()) into["elevator"] = elevator.trim()
        if (wardrobe.isNotBlank()) into["wardrobe"] = wardrobe.trim()
        if (vacant.isNotBlank()) into["vacant"] = vacant.trim()
        if (twoCorner.isNotBlank()) into["two_corner"] = twoCorner.trim()
        if (twoAccess.isNotBlank()) into["two_access"] = twoAccess.trim()
        if (yearMin.isNotBlank()) into["year_min"] = yearMin.trim()
        if (yearMax.isNotBlank()) into["year_max"] = yearMax.trim()
        if (floorMin.isNotBlank()) into["floor_min"] = floorMin.trim()
        if (floorMax.isNotBlank()) into["floor_max"] = floorMax.trim()
        if (customerType.isNotBlank()) into["customer_type"] = customerType.trim()
        if (region.isNotBlank()) into["region"] = region.trim()
        if (minBudget.isNotBlank()) into["min_budget"] = minBudget.trim()
        if (maxBudget.isNotBlank()) into["max_budget"] = maxBudget.trim()
        if (visibility.isNotBlank()) into["visibility"] = visibility.trim()
        if (crmCopy.isNotBlank()) into["crm_copy"] = crmCopy.trim()
        if (contactShareLevel.isNotBlank()) into["contact_share_level"] = contactShareLevel.trim()
        if (publisherId != null) into["publisher"] = publisherId.toString()
        if (publishedAfter.isNotBlank()) into["published_after"] = publishedAfter.trim()
        if (publishedBefore.isNotBlank()) into["published_before"] = publishedBefore.trim()
        val propertyTab = tab == AgencySpaceTab.PROPERTIES || tab == AgencySpaceTab.ALL || tab == AgencySpaceTab.PUBLISHED_BY_ME
        val contactTab = tab == AgencySpaceTab.CONTACTS || tab == AgencySpaceTab.ALL
        if (!propertyTab) {
            into.remove("deal_mode")
            into.remove("property_type")
            into.remove("min_price")
            into.remove("max_price")
            into.remove("min_deposit")
            into.remove("max_deposit")
            into.remove("min_rent")
            into.remove("max_rent")
            into.remove("min_area")
            into.remove("max_area")
            into.remove("availability")
            into.remove("rooms")
            into.remove("parking")
            into.remove("storage")
            into.remove("elevator")
            into.remove("wardrobe")
            into.remove("vacant")
            into.remove("two_corner")
            into.remove("two_access")
            into.remove("year_min")
            into.remove("year_max")
            into.remove("floor_min")
            into.remove("floor_max")
            into.remove("city")
            into.remove("district")
            into.remove("street")
        }
        if (!contactTab) {
            into.remove("customer_type")
            into.remove("region")
            into.remove("min_budget")
            into.remove("max_budget")
            into.remove("contact_share_level")
        }
    }
}
