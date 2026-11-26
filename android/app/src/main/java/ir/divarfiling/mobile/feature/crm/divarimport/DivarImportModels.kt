package ir.divarfiling.mobile.feature.crm.divarimport

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

@Serializable
data class DivarPreviewRequest(val url: String)

@Serializable
data class DivarSaveRequest(
    @SerialName("preview_id") val previewId: String,
    val title: String = "",
    val notes: String = "",
    @SerialName("folder_id") val folderId: Long? = null,
)

@Serializable
data class DivarImportFolder(
    val id: Long,
    val name: String,
    @SerialName("cabinet_name") val cabinetName: String = "",
)

@Serializable
data class DivarPropertyPreview(
    @SerialName("preview_id") val previewId: String,
    @SerialName("expires_in") val expiresIn: Int,
    val preview: JsonObject,
    val property: JsonObject,
    @SerialName("can_save") val canSave: Boolean,
    @SerialName("license_purchase_url") val licensePurchaseUrl: String = "",
    val folders: List<DivarImportFolder> = emptyList(),
)

@Serializable
data class DivarPropertySaved(
    val created: Boolean,
    @SerialName("property_id") val propertyId: Long,
)

sealed interface DivarImportResult<out T> {
    data class Success<T>(val value: T) : DivarImportResult<T>
    data class Failure(
        val message: String,
        val code: String? = null,
        val existingPropertyId: Long? = null,
        val licensePurchaseUrl: String? = null,
        val httpCode: Int? = null,
    ) : DivarImportResult<Nothing>
}
