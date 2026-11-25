package ir.divarfiling.mobile.data.repository

import ir.divarfiling.mobile.core.network.*
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MarketplaceLeadRepository @Inject constructor(private val api: MobileApi, private val json: Json) {
    private suspend inline fun <reified T> call(crossinline block: suspend () -> ApiEnvelope): ApiResult<T> = try {
        val response = block()
        if (response.ok) ApiResult.Success(response.requireData(json))
        else ApiResult.Error(response.error ?: "عملیات انجام نشد.")
    } catch (e: CancellationException) { throw e }
    catch (e: HttpException) {
        val error = runCatching { json.decodeFromString(ApiEnvelope.serializer(), e.response()?.errorBody()?.string().orEmpty()).error }.getOrNull()
        ApiResult.Error(error ?: "ارتباط با بازار برقرار نشد.")
    } catch (e: Exception) { ApiResult.Error("خطا در دریافت اطلاعات؛ دوباره تلاش کنید.") }

    suspend fun inbox(page: Int, status: String, source: String, query: String, propertyId: Long?): ApiResult<MarketplaceLeadPage> =
        call { api.marketplaceLeadInbox(page, status, source, query, propertyId) }
    suspend fun detail(lead: MarketplaceLead): ApiResult<MarketplaceLead> = call { api.marketplaceLeadDetail(lead.kind, lead.id) }
    suspend fun action(lead: MarketplaceLead, action: MarketplaceLeadAction): ApiResult<MarketplaceLead> =
        call { api.marketplaceLeadAction(lead.kind, lead.id, action) }
    suspend fun advisors(): ApiResult<MarketplaceAdvisorChoices> = call { api.marketplaceAdvisorChoices() }
    suspend fun matches(id: Long, page: Int): ApiResult<MarketplaceBuyerMatchPage> = call { api.marketplaceBuyerMatches(id, page) }
}
