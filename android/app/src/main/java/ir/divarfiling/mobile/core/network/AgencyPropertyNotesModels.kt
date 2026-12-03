package ir.divarfiling.mobile.core.network

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class AgencyNoteDto(
    val id: Long,
    val body: String = "",
    val category: String = "general",
    @SerialName("category_label") val categoryLabel: String = "",
    val pinned: Boolean = false,
    val author: String = "",
    @SerialName("created_at") val createdAt: String = "",
    @SerialName("updated_at") val updatedAt: String = "",
    @SerialName("can_edit") val canEdit: Boolean = false,
    @SerialName("can_delete") val canDelete: Boolean = false,
    @SerialName("can_pin") val canPin: Boolean = false,
)
@Serializable
data class AgencyNoteCategory(val key: String, val label: String)
@Serializable
data class AgencyNotesPayload(
    val notes: List<AgencyNoteDto> = emptyList(),
    val categories: List<AgencyNoteCategory> = emptyList(),
    val total: Int = 0,
    val page: Int = 1,
    @SerialName("num_pages") val numPages: Int = 1,
    val q: String = "",
    val category: String = "",
    @SerialName("can_create") val canCreate: Boolean = false,
)
@Serializable
data class AgencyNoteRequest(
    val action: String = "create",
    @SerialName("note_id") val noteId: Long? = null,
    val category: String = "general",
    val body: String = "",
)
