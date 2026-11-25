package ir.divarfiling.mobile.data.repository

import android.content.Context
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import ir.divarfiling.mobile.core.network.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.HttpException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StorefrontRepository @Inject constructor(
    private val api: MobileApi,
    private val json: Json,
    @ApplicationContext private val context: Context,
) {
    private suspend inline fun <reified T> call(crossinline block: suspend () -> ApiEnvelope): ApiResult<T> = try {
        val response = block()
        if (response.ok) ApiResult.Success(response.requireData(json))
        else ApiResult.Error(response.error ?: "عملیات انجام نشد.")
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        val msg = runCatching { json.decodeFromString(ApiEnvelope.serializer(), e.response()?.errorBody()?.string().orEmpty()).error }.getOrNull()
        ApiResult.Error(msg ?: "ارتباط با ویترین برقرار نشد.", e.code().toString())
    } catch (e: Exception) {
        ApiResult.Error("خطا در ارتباط با ویترین. دوباره تلاش کنید.")
    }
    suspend fun profile(kind: String): ApiResult<StorefrontProfile> = call { api.storefrontProfile(kind) }
    suspend fun save(kind: String, body: StorefrontPatch): ApiResult<StorefrontProfile> = call { api.storefrontSave(kind, body) }
    suspend fun deleteCover(kind: String): ApiResult<StorefrontProfile> = call { api.storefrontDeleteCover(kind) }
    suspend fun inbox(kind: String, page: Int, status: String, query: String): ApiResult<StorefrontInbox> =
        call { api.storefrontInbox(kind, page, status, query) }
    suspend fun updateLead(kind: String, id: Long, status: String): ApiResult<StorefrontLead> =
        call { api.storefrontLead(kind, id, StorefrontLeadPatch(status)) }

    suspend fun deleteIdentity(kind: String): ApiResult<StorefrontProfile> = call { api.storefrontDeleteIdentity(kind) }
    suspend fun uploadCover(kind: String, uri: Uri, identity: Boolean = false): ApiResult<StorefrontProfile> {
        val bytes = try {
            withContext(Dispatchers.IO) {
                context.contentResolver.openInputStream(uri)?.use { input ->
                    val buffer = ByteArray(8192)
                    val out = java.io.ByteArrayOutputStream()
                    while (true) {
                        val n = input.read(buffer)
                        if (n < 0) break
                        if (out.size() + n > 8 * 1024 * 1024) throw IllegalArgumentException()
                        out.write(buffer, 0, n)
                    }
                    out.toByteArray()
                }
            }
        } catch (e: CancellationException) { throw e } catch (e: Exception) { null }
        if (bytes == null || bytes.isEmpty()) return ApiResult.Error("تصویر معتبر کمتر از ۸ مگابایت انتخاب کنید.")
        val mime = context.contentResolver.getType(uri)?.takeIf { it in listOf("image/jpeg","image/png","image/webp") } ?: "application/octet-stream"
        val part = MultipartBody.Part.createFormData("image", "cover", bytes.toRequestBody(mime.toMediaTypeOrNull()))
        return call { if (identity) api.storefrontIdentity(kind, part) else api.storefrontCover(kind, part) }
    }
}
