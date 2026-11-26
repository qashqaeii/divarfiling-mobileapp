package ir.divarfiling.mobile.feature.crm.divarimport

import ir.divarfiling.mobile.core.network.ApiEnvelope
import ir.divarfiling.mobile.core.network.MobileApi
import ir.divarfiling.mobile.core.network.mapApiError
import ir.divarfiling.mobile.core.network.requireData
import ir.divarfiling.mobile.core.network.toApiFailure
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.longOrNull
import retrofit2.Response
import javax.inject.Inject

class DivarImportRepository @Inject constructor(
    private val api: MobileApi,
    private val json: Json,
) {
    suspend fun preview(url: String): DivarImportResult<DivarPropertyPreview> =
        call { api.previewDivarProperty(DivarPreviewRequest(url.trim())) }

    suspend fun save(request: DivarSaveRequest): DivarImportResult<DivarPropertySaved> =
        call { api.saveDivarProperty(request) }

    private suspend inline fun <reified T> call(
        crossinline request: suspend () -> Response<ApiEnvelope>,
    ): DivarImportResult<T> = try {
        val response = request()
        val body = response.body()
        if (response.isSuccessful && body?.ok == true) {
            DivarImportResult.Success(body.requireData<T>(json))
        } else {
            val raw = response.errorBody()?.use { it.string() }.orEmpty()
            val error = runCatching { json.parseToJsonElement(raw) as? JsonObject }.getOrNull()
            val fields = error?.get("fields") as? JsonObject
            val code = (error?.get("code") as? JsonPrimitive)?.content ?: body?.code
            val message = (error?.get("error") as? JsonPrimitive)?.content ?: body?.error
            DivarImportResult.Failure(
                message = mapApiError(code, message, response.code(), "دریافت اطلاعات ملک انجام نشد."),
                code = code,
                existingPropertyId = (fields?.get("existing_property_id") as? JsonPrimitive)?.longOrNull,
                licensePurchaseUrl = (fields?.get("license_purchase_url") as? JsonPrimitive)?.content,
                httpCode = response.code(),
            )
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        val failure = e.toApiFailure("ارتباط با سرور برقرار نشد.")
        DivarImportResult.Failure(failure.message, failure.code, httpCode = failure.httpCode)
    }
}
