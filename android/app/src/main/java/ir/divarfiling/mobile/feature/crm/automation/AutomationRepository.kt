package ir.divarfiling.mobile.feature.crm.automation

import ir.divarfiling.mobile.core.network.ApiEnvelope
import ir.divarfiling.mobile.core.network.MobileApi
import ir.divarfiling.mobile.core.network.requireData
import ir.divarfiling.mobile.core.network.toApiFailure
import ir.divarfiling.mobile.data.repository.ApiResult
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import javax.inject.Inject

class AutomationRepository @Inject constructor(private val api: MobileApi, private val json: Json) {
    private suspend inline fun <reified T> call(crossinline request: suspend () -> ApiEnvelope): ApiResult<T> =
        try {
            val response = request()
            if (response.ok) ApiResult.Success(response.requireData(json))
            else ApiResult.Error(response.error ?: "درخواست ناموفق بود.")
        } catch (e: CancellationException) { throw e }
        catch (e: Exception) { val failure = e.toApiFailure("ارتباط با سرور برقرار نشد."); ApiResult.Error(failure.message, failure.code) }

    suspend fun list(): ApiResult<AutomationRulesData> = call { api.getAutomationRules() }
    suspend fun save(rule: AutomationRule): ApiResult<AutomationRule> = call {
        if (rule.id == 0L) api.createAutomationRule(rule.toRequest()) else api.updateAutomationRule(rule.id, rule.toRequest())
    }
    suspend fun toggle(rule: AutomationRule): ApiResult<AutomationRule> = call {
        api.toggleAutomationRule(rule.id, mapOf("is_active" to !rule.isActive))
    }
    suspend fun delete(id: Long): ApiResult<kotlinx.serialization.json.JsonObject> = call { api.deleteAutomationRule(id) }
    suspend fun preview(id: Long): ApiResult<AutomationRule> = call { api.previewAutomationRule(id) }
    suspend fun run(rule: AutomationRule): ApiResult<AutomationRunResult> = call {
        api.runAutomationRule(rule.id, AutomationRunRequest(updatedAt = requireNotNull(rule.updatedAt)))
    }
}
