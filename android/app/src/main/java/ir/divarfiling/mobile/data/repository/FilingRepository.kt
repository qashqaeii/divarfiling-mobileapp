package ir.divarfiling.mobile.data.repository

import ir.divarfiling.mobile.core.database.CachedDatasetEntity
import ir.divarfiling.mobile.core.database.DatasetCacheDao
import ir.divarfiling.mobile.core.network.DatasetDto
import ir.divarfiling.mobile.core.network.DatasetMutationResponse
import ir.divarfiling.mobile.core.network.DatasetRenameRequest
import ir.divarfiling.mobile.core.network.DatasetIntelligenceV2
import ir.divarfiling.mobile.core.network.ValuationCatalog
import ir.divarfiling.mobile.core.network.ValuationResult
import ir.divarfiling.mobile.core.network.DatasetCrmMatches
import ir.divarfiling.mobile.core.network.DatasetReminderResult
import ir.divarfiling.mobile.core.network.EvidenceResponse
import ir.divarfiling.mobile.core.network.DatasetMapV3
import ir.divarfiling.mobile.core.network.MapBootstrapV3
import ir.divarfiling.mobile.core.network.validateContract
import ir.divarfiling.mobile.core.network.DatasetInsightsData
import ir.divarfiling.mobile.core.network.DatasetMapData
import ir.divarfiling.mobile.core.network.AdvertiserFeedbackRequest
import ir.divarfiling.mobile.core.network.AdvertiserFeedbackResponseDto
import ir.divarfiling.mobile.core.network.DivarContactStatusDto
import ir.divarfiling.mobile.core.network.DivarDisconnectResult
import ir.divarfiling.mobile.core.network.DivarFetchPhoneResult
import ir.divarfiling.mobile.core.network.DivarOtpSendRequest
import ir.divarfiling.mobile.core.network.DivarOtpSendResult
import ir.divarfiling.mobile.core.network.DivarOtpVerifyRequest
import ir.divarfiling.mobile.core.network.DivarOtpVerifyResult
import ir.divarfiling.mobile.core.network.ListingDetailDto
import ir.divarfiling.mobile.core.network.ListingDto
import ir.divarfiling.mobile.core.network.ListingPublicShareDto
import ir.divarfiling.mobile.core.network.ListingPublicShareUpdateRequest
import ir.divarfiling.mobile.core.network.ListingMetaUpdateRequest
import ir.divarfiling.mobile.core.network.ListingUpdateRequest
import ir.divarfiling.mobile.core.network.MobileApi
import ir.divarfiling.mobile.core.network.PaginatedResult
import ir.divarfiling.mobile.core.network.requireData
import ir.divarfiling.mobile.core.network.toApiFailure
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FilingRepository @Inject constructor(
    private val api: MobileApi,
    private val datasetCache: DatasetCacheDao,
    private val json: Json,
) {
    suspend fun getDatasets(page: Int = 1, pageSize: Int = 20): ApiResult<PaginatedResult<DatasetDto>> {
        return try {
            val response = api.getDatasets(page = page, pageSize = pageSize)
            if (!response.ok) {
                if (page == 1) {
                    val cached = datasetCache.getAll().map { it.toDto() }
                    if (cached.isNotEmpty()) {
                        return ApiResult.Success(PaginatedResult(cached, 1, cached.size, false))
                    }
                }
                return ApiResult.Error(response.error ?: "خطا در دریافت فایلینگ")
            }
            val list = response.data?.let {
                json.decodeFromJsonElement(ListSerializer(DatasetDto.serializer()), it)
            }.orEmpty()
            if (page == 1) datasetCache.upsertAll(list.map { it.toEntity() })
            val total = response.meta?.total ?: list.size
            ApiResult.Success(PaginatedResult(list, page, total, page * pageSize < total))
        } catch (e: Exception) {
            if (page == 1) {
                val cached = datasetCache.getAll().map { it.toDto() }
                if (cached.isNotEmpty()) {
                    return ApiResult.Success(PaginatedResult(cached, 1, cached.size, false))
                }
            }
            ApiResult.Error(e.message ?: "خطای شبکه")
        }
    }

    suspend fun getDataset(datasetId: String): ApiResult<DatasetDto> {
        return try {
            val response = api.getDataset(datasetId)
            if (!response.ok) return ApiResult.Error(response.error ?: "خطا در دریافت فایل")
            ApiResult.Success(response.requireData(json))
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "خطای شبکه")
        }
    }

    suspend fun renameDataset(datasetId: String, name: String): ApiResult<DatasetDto> {
        return try {
            val response = api.renameDataset(datasetId, DatasetRenameRequest(name.trim()))
            if (!response.ok) return ApiResult.Error(response.error ?: "تغییر نام ناموفق بود")
            ApiResult.Success(response.requireData(json))
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "خطای شبکه")
        }
    }

    suspend fun deleteDatasetConsultants(datasetId: String): ApiResult<DatasetMutationResponse> {
        return try {
            val response = api.deleteDatasetConsultants(datasetId)
            if (!response.ok) return ApiResult.Error(response.error ?: "حذف مشاورین ناموفق بود")
            ApiResult.Success(response.requireData(json))
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "خطای شبکه")
        }
    }

    suspend fun deleteDatasetDisguisedConsultants(datasetId: String): ApiResult<DatasetMutationResponse> {
        return try {
            val response = api.deleteDatasetDisguisedConsultants(datasetId)
            if (!response.ok) return ApiResult.Error(response.error ?: "حذف مشاور پنهان ناموفق بود")
            ApiResult.Success(response.requireData(json))
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "خطای شبکه")
        }
    }

    suspend fun deleteDataset(datasetId: String): ApiResult<Unit> {
        return try {
            val response = api.deleteDataset(datasetId)
            if (!response.ok) {
                return ApiResult.Error(response.error ?: "حذف فایل ناموفق بود")
            }
            datasetCache.deleteById(datasetId)
            ApiResult.Success(Unit)
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "خطای شبکه")
        }
    }

    suspend fun getDatasetLocationOptions(datasetId: String): ApiResult<ir.divarfiling.mobile.core.network.DatasetLocationOptionsDto> {
        return try {
            val response = api.getDatasetLocationOptions(datasetId)
            if (!response.ok) return ApiResult.Error(response.error ?: "خطا در دریافت موقعیت‌ها")
            ApiResult.Success(response.requireData(json))
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "خطای شبکه")
        }
    }

    suspend fun getListings(
        datasetId: String,
        query: String? = null,
        page: Int = 1,
        pageSize: Int = 50,
        filters: Map<String, String> = emptyMap(),
    ): ApiResult<PaginatedResult<ListingDto>> {
        return try {
            val response = api.getListings(
                datasetId = datasetId,
                page = page,
                pageSize = pageSize,
                query = query?.ifBlank { null },
                filters = filters,
            )
            if (!response.ok) {
                return ApiResult.Error(response.error ?: "خطا در دریافت آگهی‌ها")
            }
            val list = response.data?.let {
                json.decodeFromJsonElement(ListSerializer(ListingDto.serializer()), it)
            }.orEmpty()
            val total = response.meta?.total ?: list.size
            ApiResult.Success(
                PaginatedResult(
                    items = list,
                    page = page,
                    total = total,
                    hasMore = page * pageSize < total,
                    neighborhoods = response.meta?.neighborhoods.orEmpty(),
                    sort = response.meta?.sort,
                    streets = response.meta?.streets,
                    streetCounts = response.meta?.streetCounts.orEmpty(),
                ),
            )
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "خطای شبکه")
        }
    }

    suspend fun getListingDetail(token: String): ApiResult<ListingDetailDto> {
        return try {
            val response = api.getListingDetail(token)
            if (!response.ok) return ApiResult.Error(response.error ?: "خطا در دریافت آگهی")
            ApiResult.Success(response.requireData(json))
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "خطای شبکه")
        }
    }

    suspend fun deleteListing(token: String): ApiResult<Unit> {
        return try {
            val response = api.deleteListing(token)
            if (!response.ok) return ApiResult.Error(response.error ?: "حذف آگهی ناموفق بود")
            ApiResult.Success(Unit)
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "خطای شبکه")
        }
    }

    suspend fun updateListing(token: String, request: ListingUpdateRequest): ApiResult<ListingDetailDto> {
        return try {
            val response = api.updateListing(token, request)
            if (!response.ok) return ApiResult.Error(response.error ?: "خطا در ذخیره آگهی")
            ApiResult.Success(response.requireData(json))
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "خطای شبکه")
        }
    }

    suspend fun updateListingPublicShare(
        token: String,
        request: ListingPublicShareUpdateRequest,
    ): ApiResult<ListingPublicShareDto> {
        return try {
            val response = api.updateListingPublicShare(token, request)
            if (!response.ok) return ApiResult.Error(response.error ?: "خطا در ذخیره اشتراک")
            ApiResult.Success(response.requireData(json))
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "خطای شبکه")
        }
    }

    suspend fun updateListingMeta(token: String, request: ListingMetaUpdateRequest): ApiResult<ListingDetailDto> {
        return try {
            val response = api.updateListingMeta(token, request)
            if (!response.ok) return ApiResult.Error(response.error ?: "خطا در ذخیره یادداشت")
            ApiResult.Success(response.requireData(json))
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "خطای شبکه")
        }
    }

    suspend fun toggleListingFavorite(token: String): ApiResult<ListingDetailDto> {
        return try {
            val response = api.toggleListingFavorite(token)
            if (!response.ok) return ApiResult.Error(response.error ?: "خطا در علاقه‌مندی")
            ApiResult.Success(response.requireData(json))
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "خطای شبکه")
        }
    }

    suspend fun submitAdvertiserFeedback(
        token: String,
        request: AdvertiserFeedbackRequest,
    ): ApiResult<AdvertiserFeedbackResponseDto> {
        return try {
            val response = api.submitListingAdvertiserFeedback(token, request)
            if (!response.ok) return ApiResult.Error(response.error ?: "ثبت بازخورد ناموفق بود")
            ApiResult.Success(response.requireData(json))
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "خطای شبکه")
        }
    }

    suspend fun unlinkListingContact(token: String, linkId: Long): ApiResult<ListingDetailDto> {
        return try {
            val response = api.unlinkListingContact(token, linkId)
            if (!response.ok) return ApiResult.Error(response.error ?: "حذف پیوند ناموفق بود")
            ApiResult.Success(response.requireData(json))
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "خطای شبکه")
        }
    }

    // New endpoints are additive. Existing screens remain on the old contract
    // until their native V2/V3 state and UI have been implemented and tested.
    suspend fun getDatasetCrmMatches(datasetId: String, ids: List<Long>): ApiResult<DatasetCrmMatches> =
        intelligenceRequest("خطا در تطبیق مشتریان") { api.datasetCrmMatches(datasetId, ids) }

    suspend fun createDatasetReminder(datasetId: String, listingId: Long, minutes: Int, customerId: Long?): ApiResult<DatasetReminderResult> =
        intelligenceRequest("خطا در ثبت پیگیری") { api.datasetCrmReminder(datasetId, listingId, minutes, customerId) }

    suspend fun getEvidenceResponse(datasetId: String, fields: Map<String,String>): ApiResult<EvidenceResponse> =
        intelligenceRequest("خطا در دریافت شواهد بازار") { api.datasetEvidenceAssistant(datasetId, fields) }

    suspend fun getValuationCatalog(datasetId: String): ApiResult<ValuationCatalog> =
        intelligenceRequest("خطا در دریافت موقعیت‌ها") { api.datasetValuationCatalog(datasetId) }

    suspend fun estimateDataset(datasetId: String, subject: Map<String, String>): ApiResult<ValuationResult> =
        intelligenceRequest("خطا در ارزش‌گذاری ملک") { api.datasetValuation(datasetId, subject) }

    suspend fun getDatasetIntelligenceV2(
        datasetId: String,
        filters: Map<String, String> = emptyMap(),
    ): ApiResult<DatasetIntelligenceV2> = intelligenceRequest("خطا در دریافت تحلیل بازار") {
        api.getDatasetIntelligenceV2(datasetId, filters)
    }

    suspend fun getDatasetMapBootstrapV3(datasetId: String): ApiResult<MapBootstrapV3> =
        intelligenceRequest("خطا در دریافت محدوده فایل") { api.getDatasetMapBootstrapV3(datasetId) }

    suspend fun getDatasetMapV3(
        datasetId: String,
        params: Map<String, String>,
    ): ApiResult<DatasetMapV3> = intelligenceRequest("خطا در دریافت نقشه هوشمند") {
        api.getDatasetMapV3(datasetId, params)
    }

    private suspend inline fun <reified T> intelligenceRequest(
        defaultMessage: String,
        request: suspend () -> ir.divarfiling.mobile.core.network.ApiEnvelope,
    ): ApiResult<T> {
        return try {
            val response = request()
            if (!response.ok) return ApiResult.Error(response.error ?: defaultMessage, response.code)
            val data: T = response.requireData(json)
            if (!validateContract(data)) {
                return ApiResult.Error("نسخه داده با برنامه سازگار نیست.", "SCHEMA_MISMATCH")
            }
            ApiResult.Success(data)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            val failure = e.toApiFailure(defaultMessage)
            ApiResult.Error(failure.message, failure.code)
        }
    }

    suspend fun getDatasetInsights(datasetId: String): ApiResult<DatasetInsightsData> {
        return try {
            val response = api.getDatasetInsights(datasetId)
            if (!response.ok) return ApiResult.Error(response.error ?: "خطا در دریافت تحلیل")
            ApiResult.Success(response.requireData(json))
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "خطای شبکه")
        }
    }

    suspend fun getDatasetMarketAi(datasetId: String): ApiResult<ir.divarfiling.mobile.core.network.AiTextResult> {
        return try {
            val response = api.datasetMarketAi(datasetId, ir.divarfiling.mobile.core.network.DatasetMarketAiRequest(true))
            if (!response.ok) return ApiResult.Error(response.error ?: "تحلیل هوشمند ناموفق بود")
            ApiResult.Success(response.requireData(json))
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "خطای شبکه")
        }
    }

    suspend fun getDatasetMap(datasetId: String): ApiResult<DatasetMapData> {
        return try {
            val response = api.getDatasetMap(datasetId)
            if (!response.ok) return ApiResult.Error(response.error ?: "خطا در دریافت نقشه")
            ApiResult.Success(response.requireData(json))
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "خطای شبکه")
        }
    }

    suspend fun searchListings(
        query: String? = null,
        datasetId: String? = null,
        datasetIds: String? = null,
        page: Int = 1,
        pageSize: Int = 30,
        filters: Map<String, String> = emptyMap(),
    ): ApiResult<PaginatedResult<ListingDto>> {
        return try {
            val response = api.searchListings(
                query = query?.ifBlank { null },
                datasetId = datasetId,
                datasetIds = datasetIds,
                page = page,
                pageSize = pageSize,
                filters = filters.filterKeys { it != "dataset_id" && it != "dataset_ids" },
            )
            if (!response.ok) {
                return ApiResult.Error(response.error ?: "خطا در جستجو")
            }
            val list = response.data?.let {
                json.decodeFromJsonElement(ListSerializer(ListingDto.serializer()), it)
            }.orEmpty()
            val total = response.meta?.total ?: list.size
            ApiResult.Success(
                PaginatedResult(
                    items = list,
                    page = page,
                    total = total,
                    hasMore = page * pageSize < total,
                    neighborhoods = response.meta?.neighborhoods.orEmpty(),
                    sort = response.meta?.sort,
                ),
            )
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "خطای شبکه")
        }
    }

    suspend fun getFilingListingsMap(params: Map<String, String>): ApiResult<ir.divarfiling.mobile.core.network.FilingListingsMapData> {
        return try {
            val response = api.getFilingListingsMap(params)
            if (!response.ok) return ApiResult.Error(response.error ?: "خطا در دریافت نقشه")
            ApiResult.Success(response.requireData(json))
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "خطای شبکه")
        }
    }

    suspend fun getListingBenchmark(token: String): ApiResult<ir.divarfiling.mobile.core.network.ListingBenchmarkData> {
        return try {
            val response = api.getListingBenchmark(token)
            if (!response.ok) return ApiResult.Error(response.error ?: "خطا در ارزیابی")
            ApiResult.Success(response.requireData(json))
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "خطای شبکه")
        }
    }

    suspend fun getDivarAccountStatus(): ApiResult<DivarContactStatusDto> = divarCall { api.getDivarAccountStatus() }

    suspend fun reviewDivarAccount(): ApiResult<ir.divarfiling.mobile.core.network.DivarSessionReviewDto> =
        divarCall { api.reviewDivarAccount() }

    private suspend inline fun <reified T> divarCall(crossinline request: suspend () -> ir.divarfiling.mobile.core.network.ApiEnvelope): ApiResult<T> {
        return try {
            val response = request()
            if (!response.ok) ApiResult.Error(response.error ?: "عملیات دیوار ناموفق بود", response.code)
            else ApiResult.Success(response.requireData(json))
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            val failure = e.toApiFailure("ارتباط با دیوار ناموفق بود.")
            ApiResult.Error(failure.message, failure.code)
        }
    }

    suspend fun getDivarContactStatus(token: String): ApiResult<DivarContactStatusDto> {
        return try {
            val response = api.getDivarContactListingStatus(token)
            if (!response.ok) return ApiResult.Error(response.error ?: "خطا در وضعیت دیوار", response.code)
            ApiResult.Success(response.requireData(json))
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            val failure = e.toApiFailure("ارتباط با دیوار ناموفق بود.")
            ApiResult.Error(failure.message, failure.code)
        }
    }

    suspend fun sendDivarContactOtp(phone: String): ApiResult<DivarOtpSendResult> {
        return try {
            val response = api.sendDivarContactOtp(DivarOtpSendRequest(phone = phone))
            if (!response.ok) return ApiResult.Error(response.error ?: "ارسال کد ناموفق بود", response.code)
            ApiResult.Success(response.requireData(json))
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            val failure = e.toApiFailure("ارتباط با دیوار ناموفق بود.")
            ApiResult.Error(failure.message, failure.code)
        }
    }

    suspend fun verifyDivarContactOtp(phone: String, otp: String): ApiResult<DivarOtpVerifyResult> {
        return try {
            val response = api.verifyDivarContactOtp(DivarOtpVerifyRequest(phone = phone, otp = otp))
            if (!response.ok) return ApiResult.Error(response.error ?: "تأیید کد ناموفق بود", response.code)
            ApiResult.Success(response.requireData(json))
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            val failure = e.toApiFailure("ارتباط با دیوار ناموفق بود.")
            ApiResult.Error(failure.message, failure.code)
        }
    }

    suspend fun disconnectDivarContact(): ApiResult<DivarDisconnectResult> {
        return try {
            val response = api.disconnectDivarContact()
            if (!response.ok) return ApiResult.Error(response.error ?: "قطع اتصال ناموفق بود", response.code)
            ApiResult.Success(response.requireData(json))
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            val failure = e.toApiFailure("ارتباط با دیوار ناموفق بود.")
            ApiResult.Error(failure.message, failure.code)
        }
    }

    suspend fun fetchDivarContactPhone(token: String): ApiResult<DivarFetchPhoneResult> {
        return try {
            val response = api.fetchDivarContactPhone(token)
            if (!response.ok) return ApiResult.Error(response.error ?: "دریافت شماره ناموفق بود", response.code)
            ApiResult.Success(response.requireData(json))
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            val failure = e.toApiFailure("ارتباط با دیوار ناموفق بود.")
            ApiResult.Error(failure.message, failure.code)
        }
    }

    private fun DatasetDto.toEntity() = CachedDatasetEntity(
        id = id,
        name = name,
        itemCount = itemCount,
        city = city,
        district = district,
        createdAt = createdAt,
    )

    private fun CachedDatasetEntity.toDto() = DatasetDto(
        id = id,
        name = name,
        itemCount = itemCount,
        city = city,
        district = district,
        createdAt = createdAt,
    )
}
