package ir.divarfiling.mobile.navigation

import android.net.Uri

object DeepLinkParser {
    private val ORDER_ID_PATTERN =
        Regex("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$")

    fun parse(uri: Uri?): DeepLinkTarget? {
        if (uri == null) return null
        parseInvite(uri)?.let { return it }
        if (uri.scheme != "divarfiling") return null
        val host = uri.host ?: return null
        val segments = uri.pathSegments
        return when (host) {
            "team" -> when {
                segments == listOf("space", "alerts") -> DeepLinkTarget.AgencySmartAlerts
                segments.firstOrNull() == "invite" && segments.size >= 2 ->
                    DeepLinkTarget.AgencyInvite(segments[1])
                else -> null
            }
            "filing" -> when {
                segments.isEmpty() -> {
                    if (uri.getQueryParameter("retention_warning") == "1") {
                        DeepLinkTarget.FilingRetentionWarnings
                    } else {
                        DeepLinkTarget.Filing
                    }
                }
                segments.size >= 2 && segments[1] == "insights" ->
                    DeepLinkTarget.DatasetInsights(segments[0])
                segments.size >= 2 && segments[1] == "map" ->
                    DeepLinkTarget.DatasetMap(segments[0])
                segments.size >= 2 && segments[0] == "listing" -> DeepLinkTarget.ListingDetail(segments[1])
                segments.size == 1 -> DeepLinkTarget.FilingDataset(segments[0])
                else -> DeepLinkTarget.FilingDataset(segments[0])
            }
            "marketplace" -> if (segments.firstOrNull() == "leads") {
                val propertyId = segments.getOrNull(1)?.toLongOrNull() ?: 0L
                DeepLinkTarget.MarketplaceLeads(propertyId.coerceAtLeast(0), uri.getQueryParameter("matches") == "1")
            } else null
            "crm" -> when {
                segments.firstOrNull() == "contacts" && segments.size >= 3 && segments[2] == "matches" ->
                    segments[1].toLongOrNull()?.let { DeepLinkTarget.ContactMatches(it) }
                segments.firstOrNull() == "contacts" && segments.size >= 2 ->
                    segments[1].toLongOrNull()?.let { DeepLinkTarget.ContactDetail(it) }
                segments.firstOrNull() == "today" -> DeepLinkTarget.Today
                else -> DeepLinkTarget.Crm
            }
            "extract" -> when {
                segments.firstOrNull() == "schedules" -> DeepLinkTarget.ExtractSchedules
                segments.firstOrNull() == "cloud" -> DeepLinkTarget.CloudExtract
                else -> DeepLinkTarget.Extract
            }
            "more" -> DeepLinkTarget.More
            "tools" -> DeepLinkTarget.Tools
            "ai" -> DeepLinkTarget.Ai
            "support" -> {
                val ticketId = segments.firstOrNull()?.toLongOrNull()
                if (ticketId != null) DeepLinkTarget.SupportTicket(ticketId)
                else DeepLinkTarget.Support
            }
            "calendar" -> DeepLinkTarget.Calendar
            "home" -> DeepLinkTarget.Home
            "notifications" -> DeepLinkTarget.Notifications
            "settings" -> DeepLinkTarget.Settings
            "plans", "license" -> DeepLinkTarget.Plans
            "payment" -> {
                val orderId = uri.getQueryParameter("order_id").orEmpty()
                if (ORDER_ID_PATTERN.matches(orderId)) DeepLinkTarget.Payment(orderId)
                else DeepLinkTarget.Plans
            }
            else -> null
        }
    }

    private fun parseInvite(uri: Uri): DeepLinkTarget? {
        val path = uri.path.orEmpty()
        val match = Regex("""/agency/invite/([^/]+)/?""").find(path)
            ?: Regex("""/workspace/agency/invite/([^/]+)/?""").find(path)
        val token = match?.groupValues?.getOrNull(1)?.trim().orEmpty()
        if (token.isBlank()) return null
        if (uri.scheme == "divarfiling") {
            val segs = uri.pathSegments
            if (uri.host == "team" && segs.size >= 2 && segs[0] == "invite") {
                return DeepLinkTarget.AgencyInvite(segs[1])
            }
        }
        if (uri.scheme in listOf("http", "https")) {
            return DeepLinkTarget.AgencyInvite(token)
        }
        return null
    }
}

sealed class DeepLinkTarget {
    data object AgencySmartAlerts : DeepLinkTarget()
    data object Filing : DeepLinkTarget()
    data object FilingRetentionWarnings : DeepLinkTarget()
    data class FilingDataset(val datasetId: String) : DeepLinkTarget()
    data class DatasetInsights(val datasetId: String) : DeepLinkTarget()
    data class DatasetMap(val datasetId: String) : DeepLinkTarget()
    data class ListingDetail(val token: String) : DeepLinkTarget()
    data class MarketplaceLeads(val propertyId: Long = 0L, val showMatches: Boolean = false) : DeepLinkTarget()
    data object Crm : DeepLinkTarget()
    data class ContactDetail(val contactId: Long) : DeepLinkTarget()
    data class ContactMatches(val contactId: Long) : DeepLinkTarget()
    data object Today : DeepLinkTarget()
    data object Extract : DeepLinkTarget()
    data object ExtractSchedules : DeepLinkTarget()
    data object CloudExtract : DeepLinkTarget()
    data object More : DeepLinkTarget()
    data object Tools : DeepLinkTarget()
    data object Ai : DeepLinkTarget()
    data object Support : DeepLinkTarget()
    data class SupportTicket(val ticketId: Long) : DeepLinkTarget()
    data object Calendar : DeepLinkTarget()
    data object Home : DeepLinkTarget()
    data object Notifications : DeepLinkTarget()
    data object Settings : DeepLinkTarget()
    data object Plans : DeepLinkTarget()
    data class Payment(val orderId: String) : DeepLinkTarget()
    data class AgencyInvite(val token: String) : DeepLinkTarget()
}
