package ir.divarfiling.mobile.core.network

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class AgencySmartAlertDto(
    val key: String,
    val kind: String = "",
    @SerialName("kind_label") val kindLabel: String = "",
    val title: String = "",
    val body: String = "",
    val date: String = "",
    val priority: Int = 1,
    @SerialName("item_id") val itemId: Long? = null,
    val target: String = "item",
    @SerialName("is_read") val isRead: Boolean = false,
)

@Serializable
data class AgencySmartAlertCategory(val key: String, val label: String, val count: Int = 0)

@Serializable
data class AgencySmartAlertsPayload(
    val alerts: List<AgencySmartAlertDto> = emptyList(),
    val categories: List<AgencySmartAlertCategory> = emptyList(),
    val total: Int = 0,
    @SerialName("unread_count") val unreadCount: Int = 0,
    val page: Int = 1,
    @SerialName("num_pages") val numPages: Int = 1,
    val kind: String = "",
    @SerialName("unread_only") val unreadOnly: Boolean = false,
)

@Serializable
data class AgencySmartAlertRequest(
    val action: String,
    val key: String = "",
    val kind: String = "",
    val unread: String = "0",
    val page: Int = 1,
)
