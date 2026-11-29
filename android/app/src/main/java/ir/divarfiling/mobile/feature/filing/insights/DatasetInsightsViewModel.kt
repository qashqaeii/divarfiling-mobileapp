package ir.divarfiling.mobile.feature.filing.insights

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.divarfiling.mobile.core.network.DatasetInsightsData
import ir.divarfiling.mobile.core.network.DatasetIntelligenceV2
import ir.divarfiling.mobile.core.network.ValuationCatalog
import ir.divarfiling.mobile.core.network.ValuationResult
import ir.divarfiling.mobile.core.network.OpportunityV2
import kotlinx.coroutines.Job
import ir.divarfiling.mobile.core.network.DatasetDto
import ir.divarfiling.mobile.data.repository.ApiResult
import ir.divarfiling.mobile.data.repository.FilingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DatasetInsightsUiState(
    val datasetId: String = "",
    val insights: DatasetInsightsData? = null,
    val intelligence: DatasetIntelligenceV2? = null,
    val intelligenceLoading: Boolean = false,
    val intelligenceError: String? = null,
    val intelligenceFilters: Map<String, String> = emptyMap(),
    val valuation: ValuationUiState = ValuationUiState(),
    val initialSection: String = "Overview",
    val crmIntelligence: CrmIntelligenceState = CrmIntelligenceState(),
    val evidence: EvidenceState = EvidenceState(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val error: String? = null,
    val choices: List<DatasetDto> = emptyList(),
    val choicePage: Int = 0,
    val choiceHasMore: Boolean = true,
    val choicesLoading: Boolean = false,
    val comparison: DatasetInsightsData? = null,
    val compareLoading: Boolean = false,
    val compareError: String? = null,
    val aiResult: ir.divarfiling.mobile.core.network.AiTextResult? = null,
    val aiLoading: Boolean = false,
    val aiError: String? = null,
)

@HiltViewModel
class DatasetInsightsViewModel @Inject constructor(
    private val repository: FilingRepository,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val datasetId: String = savedStateHandle.get<String>("datasetId").orEmpty()
    private val restoredFilters = savedStateHandle.get<ArrayList<String>>("intelligenceFilters")
        .orEmpty().chunked(2).filter { it.size == 2 }.associate { it[0] to it[1] }
    private val handoff = ir.divarfiling.mobile.feature.filing.map.parseMapHandoff(savedStateHandle.get<String>("mapHandoff"))
    private val initialFilters = if(savedStateHandle.contains("intelligenceFilters")) restoredFilters else handoff?.geo?.let{mapOf("geo_shape" to it)}?:emptyMap()
    private val _uiState = MutableStateFlow(DatasetInsightsUiState(datasetId = datasetId,
        intelligenceFilters = initialFilters, initialSection = when(handoff?.action){"valuation"->"Valuation";"crm"->"Crm";else->"Overview"},
        valuation = ValuationUiState(draft = handoff?.valuation.orEmpty()),
        crmIntelligence = CrmIntelligenceState(selectedIds = handoff?.crmId?.let{listOf(it)}?:emptyList())))
    val uiState: StateFlow<DatasetInsightsUiState> = _uiState.asStateFlow()

    private var intelligenceJob: Job? = null
    private var intelligenceGeneration = 0
    private var valuationJob: Job? = null
    private var valuationGeneration = 0
    private var crmJob: Job? = null
    private var crmGeneration = 0
    private var evidenceJob: Job? = null
    private var evidenceGeneration = 0

    fun selectCrmListings(ids: List<Long>) {
        val unique = ids.filter { it > 0 }.distinct().take(8)
        if (_uiState.value.crmIntelligence.reminderLoading) return
        crmGeneration++
        crmJob?.cancel()
        _uiState.update { it.copy(crmIntelligence = CrmIntelligenceState(selectedIds = unique)) }
    }

    fun loadCrmMatches() {
        val ids = _uiState.value.crmIntelligence.selectedIds
        if (datasetId.isBlank() || ids.isEmpty() || _uiState.value.crmIntelligence.loading ||
            _uiState.value.crmIntelligence.reminderLoading) return
        val generation = ++crmGeneration
        crmJob?.cancel()
        _uiState.update { it.copy(crmIntelligence = it.crmIntelligence.copy(loading = true, error = null, matches = null)) }
        crmJob = viewModelScope.launch {
            val result = repository.getDatasetCrmMatches(datasetId, ids)
            if (generation != crmGeneration) return@launch
            _uiState.update { s ->
                s.copy(crmIntelligence = when(result) {
                    is ApiResult.Success -> if (result.data.items.map { it.listingId }.toSet() == ids.toSet())
                        s.crmIntelligence.copy(loading = false, matches = result.data)
                    else s.crmIntelligence.copy(loading = false, error = "نتیجه با فایل‌های انتخابی هماهنگ نیست.")
                    is ApiResult.Error -> s.crmIntelligence.copy(loading = false, error = result.message)
                })
            }
        }
    }

    fun registerCrmReminder(listingId: Long, customerId: Long?, minutes: Int) {
        val s = _uiState.value.crmIntelligence
        val item = s.matches?.items?.firstOrNull { it.listingId == listingId } ?: return
        if (s.reminderLoading || minutes !in listOf(60,240,1440,4320,10080) ||
            item.reason == "unavailable" || (customerId != null && item.matches.none { it.customerId == customerId })) return
        _uiState.update { it.copy(crmIntelligence = it.crmIntelligence.copy(reminderLoading = true, reminder = null, reminderError = null)) }
        viewModelScope.launch {
            val result = repository.createDatasetReminder(datasetId, listingId, minutes, customerId)
            _uiState.update { current ->
                current.copy(crmIntelligence = when(result) {
                    is ApiResult.Success -> current.crmIntelligence.copy(reminderLoading = false, reminder = result.data)
                    is ApiResult.Error -> current.crmIntelligence.copy(reminderLoading = false, reminderError = result.message)
                })
            }
        }
    }

    fun requestEvidence(mode: String, question: String, topic: String, useAi: Boolean, audience: String?) {
        val s = _uiState.value
        val snapshot = s.intelligence ?: return
        if (s.intelligenceLoading || s.intelligenceError != null || mode !in snapshot.cohorts) return
        val fields = evidenceFields(snapshot.revision, mode, s.intelligenceFilters, question, topic, useAi, audience)
        val generation = ++evidenceGeneration
        evidenceJob?.cancel()
        _uiState.update { it.copy(evidence = EvidenceState(loading = true, mode = mode)) }
        evidenceJob = viewModelScope.launch {
            val result = repository.getEvidenceResponse(datasetId, fields)
            if (generation != evidenceGeneration) return@launch
            _uiState.update { current ->
                val next = when(result) {
                    is ApiResult.Success -> if (result.data.revision == current.intelligence?.revision &&
                        result.data.mode == mode && result.data.audience == audience)
                        EvidenceState(mode = mode, response = result.data)
                    else EvidenceState(mode = mode, error = "نتیجه با نسخه فعلی تحلیل هماهنگ نیست.")
                    is ApiResult.Error -> EvidenceState(mode = mode, error = result.message)
                }
                current.copy(evidence = next)
            }
        }
    }

    fun loadValuationCatalog() {
        if (datasetId.isBlank() || _uiState.value.valuation.catalogLoading || _uiState.value.valuation.catalog != null) return
        _uiState.update { it.copy(valuation = it.valuation.copy(catalogLoading = true, catalogError = null)) }
        viewModelScope.launch {
            val result = repository.getValuationCatalog(datasetId)
            _uiState.update {
                it.copy(valuation = when (result) {
                    is ApiResult.Success -> it.valuation.copy(catalog = result.data, catalogLoading = false)
                    is ApiResult.Error -> it.valuation.copy(catalogLoading = false, catalogError = result.message)
                })
            }
        }
    }

    fun updateValuationDraft(fields: Map<String, String>) {
        valuationGeneration++
        valuationJob?.cancel()
        _uiState.update { it.copy(valuation = it.valuation.copy(draft = fields.toMap(), loading = false, result = null, error = null)) }
    }

    fun openValuation(mode: String, opportunity: OpportunityV2? = null) {
        if (opportunity != null) {
            updateValuationDraft(valuationSeed(mode, opportunity))
        } else if (_uiState.value.valuation.draft.isEmpty()) {
            updateValuationDraft(mapOf("mode" to mode))
        }
        loadValuationCatalog()
    }

    fun estimateValuation() {
        val state = _uiState.value.valuation
        if (datasetId.isBlank() || state.loading) return
        val error = valuationError(state.draft)
        if (error != null) {
            _uiState.update { it.copy(valuation = it.valuation.copy(error = error, result = null)) }
            return
        }
        val fields = valuationRequest(state.draft)
        val generation = ++valuationGeneration
        valuationJob?.cancel()
        _uiState.update { it.copy(valuation = it.valuation.copy(loading = true, result = null, error = null)) }
        valuationJob = viewModelScope.launch {
            val result = repository.estimateDataset(datasetId, fields)
            if (generation != valuationGeneration) return@launch
            _uiState.update {
                it.copy(valuation = when(result) {
                    is ApiResult.Success -> it.valuation.copy(loading = false, result = result.data)
                    is ApiResult.Error -> it.valuation.copy(loading = false, error = result.message)
                })
            }
        }
    }

    init {
        if (datasetId.isNotBlank()) {
            loadIntelligence()
            if(handoff?.action=="valuation")loadValuationCatalog()
            if(handoff?.action=="crm")loadCrmMatches()
        }
    }

    fun loadIntelligence(filters: Map<String, String> = _uiState.value.intelligenceFilters) {
        if (datasetId.isBlank()) return
        val requestFilters = filters.toMap()
        savedStateHandle["intelligenceFilters"] = ArrayList(requestFilters.flatMap { listOf(it.key, it.value) })
        val generation = ++intelligenceGeneration
        intelligenceJob?.cancel()
        evidenceGeneration++
        evidenceJob?.cancel()
        _uiState.update {
            it.copy(intelligence = it.intelligence.takeIf { _ -> it.intelligenceFilters == requestFilters },
                intelligenceLoading = true, intelligenceError = null, intelligenceFilters = requestFilters, evidence = EvidenceState())
        }
        intelligenceJob = viewModelScope.launch {
            val result = repository.getDatasetIntelligenceV2(datasetId, requestFilters)
            if (generation != intelligenceGeneration) return@launch
            _uiState.update {
                when (result) {
                    is ApiResult.Success -> if (result.data.dataset.id == datasetId) {
                        it.copy(intelligence = result.data, intelligenceLoading = false, intelligenceError = null, isRefreshing = false)
                    } else {
                        it.copy(intelligence = null, intelligenceLoading = false, intelligenceError = "اطلاعات فایل با درخواست هماهنگ نیست.", isRefreshing = false)
                    }
                    is ApiResult.Error -> it.copy(intelligenceLoading = false, intelligenceError = result.message, isRefreshing = false)
                }
            }
        }
    }

    fun load() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = it.insights == null && !it.isRefreshing,
                    error = null,
                )
            }
            when (val result = repository.getDatasetInsights(datasetId)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(insights = result.data, isLoading = false, isRefreshing = false)
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoading = false, isRefreshing = false, error = result.message)
                }
            }
        }
    }

    fun loadChoices() {
        val s = _uiState.value
        if (s.choicesLoading || !s.choiceHasMore) return
        _uiState.update { it.copy(choicesLoading = true, compareError = null) }
        viewModelScope.launch {
            val page = s.choicePage + 1
            when (val result = repository.getDatasets(page = page)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(choices = (it.choices + result.data.items).distinctBy { row -> row.id }.filterNot { row -> row.id == datasetId },
                        choicePage = page, choiceHasMore = result.data.hasMore, choicesLoading = false)
                }
                is ApiResult.Error -> _uiState.update { it.copy(choicesLoading = false, compareError = result.message) }
            }
        }
    }

    fun compare(id: String) {
        if (id == datasetId || _uiState.value.compareLoading) return
        _uiState.update { it.copy(compareLoading = true, compareError = null, comparison = null) }
        viewModelScope.launch {
            when (val result = repository.getDatasetInsights(id)) {
                is ApiResult.Success -> _uiState.update { it.copy(comparison = result.data, compareLoading = false) }
                is ApiResult.Error -> _uiState.update { it.copy(compareLoading = false, compareError = result.message) }
            }
        }
    }

    fun summarizeMarket() {
        if (_uiState.value.aiLoading || datasetId.isBlank()) return
        _uiState.update { it.copy(aiLoading = true, aiError = null, aiResult = null) }
        viewModelScope.launch {
            when (val result = repository.getDatasetMarketAi(datasetId)) {
                is ApiResult.Success -> _uiState.update { it.copy(aiResult = result.data, aiLoading = false) }
                is ApiResult.Error -> _uiState.update { it.copy(aiError = result.message, aiLoading = false) }
            }
        }
    }

    fun refresh() = refreshStudio(includeLegacy = _uiState.value.insights != null)

    fun refreshStudio(includeLegacy: Boolean) {
        _uiState.update { it.copy(isRefreshing = true) }
        if(includeLegacy) load()
        loadIntelligence()
    }
}
