package ir.divarfiling.mobile.feature.crm.automation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.divarfiling.mobile.data.repository.ApiResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AutomationUiState(val data: AutomationRulesData = AutomationRulesData(),
    val busy: Boolean = false, val loaded: Boolean = false, val error: String? = null,
    val message: String? = null, val editor: AutomationRule? = null, val preview: AutomationRule? = null)

@HiltViewModel
class AutomationViewModel @Inject constructor(private val repository: AutomationRepository) : ViewModel() {
    private val mutable = MutableStateFlow(AutomationUiState())
    val state = mutable.asStateFlow()
    init { refresh() }
    fun refresh() = execute { reload() }
    private suspend fun reload() {
        when (val result = repository.list()) {
            is ApiResult.Success -> mutable.update { it.copy(data = result.data, loaded = true) }
            is ApiResult.Error -> mutable.update { it.copy(error = result.message) }
        }
    }
    private fun execute(block: suspend () -> Unit) {
        if (mutable.value.busy) return
        mutable.update { it.copy(busy = true, error = null, message = null) }
        viewModelScope.launch {
            try { block() } finally { mutable.update { it.copy(busy = false) } }
        }
    }
    fun edit(rule: AutomationRule?) {
        if (!mutable.value.busy) mutable.update { it.copy(editor = rule, error = null) }
    }
    fun change(rule: AutomationRule) { if (!mutable.value.busy) mutable.update { it.copy(editor = rule) } }
    fun save() {
        val rule = mutable.value.editor ?: return
        rule.validation(mutable.value.data.statuses)?.let { msg ->
            mutable.update { it.copy(error = msg) }; return
        }
        execute {
            when (val result = repository.save(rule)) {
                is ApiResult.Success -> { mutable.update { it.copy(editor = null, message = "قانون ذخیره شد.") }; reload() }
                is ApiResult.Error -> mutable.update { it.copy(error = result.message) }
            }
        }
    }
    fun toggle(rule: AutomationRule) = execute {
        when (val result = repository.toggle(rule)) {
            is ApiResult.Success -> reload()
            is ApiResult.Error -> mutable.update { it.copy(error = result.message) }
        }
    }
    fun delete(rule: AutomationRule) = execute {
        when (val result = repository.delete(rule.id)) {
            is ApiResult.Success -> { mutable.update { it.copy(message = "قانون حذف شد.") }; reload() }
            is ApiResult.Error -> mutable.update { it.copy(error = result.message) }
        }
    }
    fun preview(rule: AutomationRule) = execute {
        when (val result = repository.preview(rule.id)) {
            is ApiResult.Success -> mutable.update { it.copy(preview = result.data) }
            is ApiResult.Error -> mutable.update { it.copy(error = result.message) }
        }
    }
    fun dismissPreview() { if (!mutable.value.busy) mutable.update { it.copy(preview = null) } }
    fun run() {
        val rule = mutable.value.preview ?: return
        if (!rule.isActive || rule.updatedAt == null || (rule.matchCount ?: 0) <= 0) return
        execute {
            when (val result = repository.run(rule)) {
                is ApiResult.Success -> { mutable.update { it.copy(preview = null, message = "تعداد اقدام انجام‌شده: " + result.data.affected) }; reload() }
                is ApiResult.Error -> mutable.update { it.copy(preview = null, error = result.message) }
            }
        }
    }
}
