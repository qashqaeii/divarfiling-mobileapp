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
class ShareContactProfileRepository @Inject constructor(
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
        ApiResult.Error(msg ?: "ارتباط با پروفایل برقرار نشد.", e.code().toString())
    } catch (e: Exception) {
        ApiResult.Error("خطا در ارتباط با پروفایل. دوباره تلاش کنید.")
    }
    suspend fun profile(): ApiResult<ShareContactProfile> = call { api.shareContactProfile() }
    suspend fun save(body: kotlinx.serialization.json.JsonObject): ApiResult<ShareContactProfile> = call { api.saveShareContactProfile(body) }
    suspend fun clear(kind: String): ApiResult<ShareContactProfile> = call { api.clearShareProfileImage(kind) }

    suspend fun upload(kind: String, uri: Uri): ApiResult<ShareContactProfile> {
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
        val part = MultipartBody.Part.createFormData("image", "profile-image", bytes.toRequestBody(mime.toMediaTypeOrNull()))
        return call { api.uploadShareProfileImage(kind, part) }
    }
}
