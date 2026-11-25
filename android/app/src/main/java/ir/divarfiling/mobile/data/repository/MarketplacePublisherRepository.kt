package ir.divarfiling.mobile.data.repository

import ir.divarfiling.mobile.core.network.*
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MarketplacePublisherRepository @Inject constructor(private val api: MobileApi, private val json: Json) {
    private suspend inline fun <reified T> request(crossinline block: suspend () -> ApiEnvelope): ApiResult<T> =
        try {
            val result = block()
            if (result.ok) ApiResult.Success(result.requireData(json))
            else ApiResult.Error(result.error ?: "عملیات انجام نشد.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: HttpException) {
            val message = runCatching {
                json.decodeFromString(ApiEnvelope.serializer(), e.response()?.errorBody()?.string().orEmpty()).error
            }.getOrNull()
            ApiResult.Error(message ?: "ارتباط با بازار املاک برقرار نشد.")
        } catch (e: Exception) {
            ApiResult.Error("دریافت اطلاعات بازار ناموفق بود. دوباره تلاش کنید.")
        }

    suspend fun property(id: Long): ApiResult<MarketplaceStateResponse> = request { api.marketplaceProperty(id) }
    suspend fun stats(): ApiResult<MarketplaceStatsResponse> = request { api.marketplaceDashboard() }
    suspend fun listings(page: Int, status: String, query: String): ApiResult<MarketplacePublisherPage> =
        request { api.marketplaceListings(page, status, query) }
    suspend fun publish(id: Long, body: MarketplaceRequest): ApiResult<MarketplaceStateResponse> =
        request { api.marketplacePublish(id, body) }
    suspend fun manage(id: Long, body: MarketplaceRequest): ApiResult<MarketplaceStateResponse> =
        request { api.marketplaceManage(id, body) }
    suspend fun preview(ids: List<Long>): ApiResult<MarketplacePreview> =
        request { api.marketplaceBulk(MarketplaceRequest("preview", 30, false, false, ids)) }
    suspend fun bulk(body: MarketplaceRequest): ApiResult<MarketplaceBulkResult> =
        request { api.marketplaceBulk(body) }
}
