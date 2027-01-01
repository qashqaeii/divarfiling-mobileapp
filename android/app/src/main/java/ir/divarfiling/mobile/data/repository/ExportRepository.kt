package ir.divarfiling.mobile.data.repository

import android.content.Context
import ir.divarfiling.mobile.BuildConfig
import ir.divarfiling.mobile.core.datastore.SessionStore
import ir.divarfiling.mobile.core.export.ExportFormat
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

@Singleton
class ExportRepository @Inject constructor(
    @Named("mobile") private val client: OkHttpClient,
    private val sessionStore: SessionStore,
    private val exportSecurityStore: ir.divarfiling.mobile.core.security.ExportSecurityStore,
) {
    suspend fun downloadExport(
        context: Context,
        path: String,
        format: ExportFormat,
        queryParams: Map<String, String> = emptyMap(),
        defaultFileName: String,
    ): ApiResult<File> = withContext(Dispatchers.IO) {
        try {
            val base = BuildConfig.API_BASE_URL.trimEnd('/')
            val normalizedPath = path.trim().trimStart('/')
            val urlBuilder = "$base/$normalizedPath"
                .toHttpUrlOrNull()
                ?.newBuilder()
                ?: return@withContext ApiResult.Error("آدرس نامعتبر")

            urlBuilder.addQueryParameter("export_format", format.apiValue)
            urlBuilder.addQueryParameter("format", format.apiValue)
            queryParams.forEach { (key, value) ->
                if (value.isNotBlank()) urlBuilder.addQueryParameter(key, value)
            }

            val token = sessionStore.getAccessToken()
            val deviceId = sessionStore.getDeviceId()
            val requestBuilder = Request.Builder()
                .url(urlBuilder.build())
                .get()
                .header("X-Platform", "android")
                .header("X-App-Version", BuildConfig.VERSION_NAME)

            if (!token.isNullOrBlank()) {
                requestBuilder.header("Authorization", "Bearer $token")
            }
            if (!deviceId.isNullOrBlank()) {
                requestBuilder.header("X-Device-Id", deviceId)
            }
            exportSecurityStore.getToken()?.let { exportToken ->
                requestBuilder.header("X-Export-Token", exportToken)
            }

            client.newCall(requestBuilder.build()).execute().use { response ->
        if (!response.isSuccessful) {
                    val code = response.code
                    val bodyText = response.body?.string().orEmpty()
                    val message = when (code) {
                        403 -> when {
                            bodyText.contains("EXPORT_VERIFICATION_REQUIRED", ignoreCase = true) ||
                                bodyText.contains("تأیید هویت", ignoreCase = false) ->
                                "برای خروجی، تأیید هویت (رمز + کد پیامک) لازم است"
                            bodyText.contains("LICENSE_REQUIRED", ignoreCase = true) ||
                                bodyText.contains("لایسنس", ignoreCase = false) ->
                                "لایسنس فعال برای خروجی فایل نیاز است"
                            else -> "دسترسی به خروجی مجاز نیست"
                        }
                        404 -> "فایل یافت نشد یا حذف شده است"
                        else -> "خطا در دریافت فایل ($code)"
                    }
                    return@withContext ApiResult.Error(message)
                }
                val body = response.body ?: return@withContext ApiResult.Error("پاسخ خالی")
                val fileName = response.header("Content-Disposition")
                    ?.substringAfter("filename=\"")
                    ?.substringBefore("\"")
                    ?.takeIf { it.isNotBlank() }
                    ?: defaultFileName
                val dir = File(context.cacheDir, "exports").apply { mkdirs() }
                val safeName = sanitizeFileName(fileName.substringAfterLast('/').substringAfterLast('\\'))
                    .takeUnless { it == "." || it == ".." } ?: sanitizeFileName(defaultFileName)
                val file = File.createTempFile("export-", "-$safeName", dir)
                try {
                    file.outputStream().use { out -> body.byteStream().copyTo(out) }
                    require(file.length() > 0) { "فایل خروجی خالی است." }
                    ApiResult.Success(file)
                } catch (e: Exception) {
                    file.delete()
                    throw e
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "خطای دانلود")
        }
    }

    suspend fun exportSmartMatches(context: Context, contactId: Long? = null): ApiResult<File> =
        downloadExport(
            context = context,
            path = if (contactId == null) "crm/contacts/matches/export" else "crm/contacts/$contactId/matches/export",
            format = ExportFormat.XLSX,
            defaultFileName = if (contactId == null) "crm_matches_all.xlsx" else "crm_matches_$contactId.xlsx",
        )

    suspend fun exportDataset(
        context: Context,
        datasetId: String,
        datasetName: String,
        format: ExportFormat,
    ): ApiResult<File> = downloadExport(
        context = context,
        path = "filing/datasets/$datasetId/export",
        format = format,
        defaultFileName = "${sanitizeFileName(datasetName)}.${format.extension}",
    )

    suspend fun exportContacts(
        context: Context,
        format: ExportFormat,
        query: String? = null,
        status: String? = null,
    ): ApiResult<File> {
        val params = buildMap {
            query?.takeIf { it.isNotBlank() }?.let { put("q", it) }
            status?.takeIf { it.isNotBlank() }?.let { put("status", it) }
        }
        return downloadExport(
            context = context,
            path = "crm/contacts/export",
            format = format,
            queryParams = params,
            defaultFileName = "crm_contacts.${format.extension}",
        )
    }

    suspend fun exportProperties(
        context: Context,
        format: ExportFormat,
        query: String? = null,
        dealMode: String? = null,
        propertyType: String? = null,
        transactionStatus: String? = null,
        city: String? = null,
        neighborhood: String? = null,
        street: String? = null,
        folderId: Long? = null,
        cabinetId: String? = null,
        archiveScope: String? = null,
        archiveDue: String? = null,
    ): ApiResult<File> {
        val params = buildMap {
            query?.takeIf { it.isNotBlank() }?.let { put("q", it) }
            dealMode?.takeIf { it.isNotBlank() }?.let { put("deal_mode", it) }
            propertyType?.takeIf { it.isNotBlank() }?.let { put("property_type", it) }
            transactionStatus?.takeIf { it.isNotBlank() }?.let { put("transaction_status", it) }
            city?.takeIf { it.isNotBlank() }?.let { put("city", it) }
            neighborhood?.takeIf { it.isNotBlank() }?.let { put("neighborhood", it) }
            street?.takeIf { it.isNotBlank() }?.let { put("street", it) }
            folderId?.let { put("folder_id", it.toString()) }
            cabinetId?.let { put("cabinet_id", it) }
            archiveScope?.let { put("archive_scope", it) }
            archiveDue?.let { put("archive_due", it) }
        }
        return downloadExport(
            context = context,
            path = "crm/properties/export",
            format = format,
            queryParams = params,
            defaultFileName = "crm_properties.${format.extension}",
        )
    }

    suspend fun exportCrmFiltered(context: Context, format: ExportFormat, properties: Boolean, filters: Map<String, String>): ApiResult<File> {
        val resource = if (properties) "properties" else "contacts"
        return downloadExport(context = context, path = "crm/$resource/export", format = format,
            queryParams = filters.filterValues { it.isNotBlank() }, defaultFileName = "crm_$resource.${format.extension}")
    }

    private fun sanitizeFileName(name: String): String =
        name.replace(Regex("[\\\\/:*?\"<>|]"), "-").ifBlank { "export" }
}
