package ir.divarfiling.mobile.core.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ContactDuplicateContactDto(
    val id: Long,
    val name: String,
    val phone: String = "",
    @SerialName("phone_alt") val phoneAlt: String = "",
    @SerialName("customer_type") val customerType: String = "",
    val status: String = "",
    val priority: String = "",
    @SerialName("is_archived") val isArchived: Boolean = false,
    @SerialName("updated_at") val updatedAt: String? = null,
)

@Serializable
data class ContactDuplicateGroupDto(
    val phone: String = "",
    val count: Int = 0,
    val contacts: List<ContactDuplicateContactDto> = emptyList(),
)

@Serializable
data class ContactDuplicateGroupsData(
    val groups: List<ContactDuplicateGroupDto> = emptyList(),
    @SerialName("group_count") val groupCount: Int = 0,
    @SerialName("duplicate_contact_count") val duplicateContactCount: Int = 0,
)

@Serializable
data class ContactMergeRequest(
    @SerialName("primary_id") val primaryId: Long,
    @SerialName("secondary_id") val secondaryId: Long,
    val confirm: Boolean = true,
)

@Serializable
data class CrmImportColumnDto(
    val header: String = "",
    val required: Boolean = false,
    val hint: String = "",
    val example: String = "",
    @SerialName("values_key") val valuesKey: String? = null,
    val group: String = "",
)

@Serializable
data class CrmImportTemplateData(
    val kind: String = "",
    val filename: String = "",
    @SerialName("mime_type") val mimeType: String = "text/csv",
    @SerialName("csv_content") val csvContent: String = "",
    @SerialName("xlsx_filename") val xlsxFilename: String? = null,
    @SerialName("xlsx_content_base64") val xlsxContentBase64: String? = null,
    @SerialName("schema_version") val schemaVersion: Int? = null,
    @SerialName("column_count") val columnCount: Int? = null,
    @SerialName("xlsx_sha256") val xlsxSha256: String? = null,
    val columns: List<CrmImportColumnDto> = emptyList(),
    @SerialName("value_options") val valueOptions: Map<String, List<String>> = emptyMap(),
    @SerialName("max_rows") val maxRows: Int = 1000,
    @SerialName("max_bytes") val maxBytes: Int = 2 * 1024 * 1024,
    @SerialName("property_imports_are_drafts") val propertyImportsAreDrafts: Boolean = false,
)
