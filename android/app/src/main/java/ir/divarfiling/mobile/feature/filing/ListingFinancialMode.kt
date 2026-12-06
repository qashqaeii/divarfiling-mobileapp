package ir.divarfiling.mobile.feature.filing

import ir.divarfiling.mobile.core.network.DatasetDto
import ir.divarfiling.mobile.core.network.ListingDto
import ir.divarfiling.mobile.core.filing.ListingPriceUtils

enum class ListingFinancialMode { Sale, Rent, Mixed }

internal fun listingFinancialMode(dataset: DatasetDto?, listings: List<ListingDto>): ListingFinancialMode {
    val type = dataset?.transactionType.orEmpty().trim().lowercase()
    if (type.contains("mixed") || type.contains("ترکیبی")) return ListingFinancialMode.Mixed
    if (type.contains("rent") || type.contains("اجاره") || type.contains("رهن")) return ListingFinancialMode.Rent
    if (type.contains("sale") || type.contains("sell") || type.contains("فروش")) return ListingFinancialMode.Sale
    val hasRent = listings.any { ListingPriceUtils.isRental(it) }
    val hasSale = listings.any { !ListingPriceUtils.isRental(it) && (it.price ?: 0) > 0 }
    return when {
        hasRent && !hasSale -> ListingFinancialMode.Rent
        hasSale && !hasRent -> ListingFinancialMode.Sale
        else -> ListingFinancialMode.Mixed
    }
}
