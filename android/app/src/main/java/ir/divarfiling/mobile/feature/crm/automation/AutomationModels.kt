package ir.divarfiling.mobile.feature.crm.automation

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AutomationRule(
    val id: Long = 0,
    val name: String = "",
    @SerialName("is_active") val isActive: Boolean = false,
    val trigger: String = "inactive_days",
    @SerialName("trigger_days") val triggerDays: Int = 3,
    @SerialName("trigger_statuses") val triggerStatuses: String = "جدید,در حال پیگیری",
    val action: String = "create_reminder",
    @SerialName("action_status") val actionStatus: String = "",
    @SerialName("action_reminder_title") val reminderTitle: String = "پیگیری خودکار",
    @SerialName("action_reminder_days") val reminderDays: Int = 0,
    @SerialName("last_run_at") val lastRunAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null,
    @SerialName("match_count") val matchCount: Int? = null,
)

@Serializable
data class AutomationPreset(
    val id: String,
    val name: String,
    val desc: String = "",
    @SerialName("trigger_days") val triggerDays: Int,
    @SerialName("trigger_statuses") val triggerStatuses: String,
    val action: String,
    @SerialName("action_status") val actionStatus: String = "",
    @SerialName("action_reminder_title") val reminderTitle: String = "",
    @SerialName("action_reminder_days") val reminderDays: Int = 0,
) {
    fun draft() = AutomationRule(name = name, triggerDays = triggerDays, triggerStatuses = triggerStatuses,
        action = action, actionStatus = actionStatus, reminderTitle = reminderTitle, reminderDays = reminderDays)
}

@Serializable
data class AutomationRulesData(val rules: List<AutomationRule> = emptyList(),
    val statuses: List<String> = emptyList(), val presets: List<AutomationPreset> = emptyList())

@Serializable
data class AutomationRuleRequest(
    val name: String,
    @SerialName("is_active") val isActive: Boolean,
    val trigger: String = "inactive_days",
    @SerialName("trigger_days") val triggerDays: Int,
    @SerialName("trigger_statuses") val triggerStatuses: String,
    val action: String,
    @SerialName("action_status") val actionStatus: String,
    @SerialName("action_reminder_title") val reminderTitle: String,
    @SerialName("action_reminder_days") val reminderDays: Int,
)
@Serializable
data class AutomationRunRequest(val confirm: Boolean = true, @SerialName("updated_at") val updatedAt: String)
@Serializable
data class AutomationRunResult(val affected: Int = 0, val rule: AutomationRule)

internal fun AutomationRule.toRequest() = AutomationRuleRequest(name.trim(), isActive, trigger,
    triggerDays, triggerStatuses, action, if (action == "set_status") actionStatus else "",
    if (action == "create_reminder") reminderTitle.trim() else "", if (action == "create_reminder") reminderDays else 0)

internal fun AutomationRule.validation(statuses: List<String>): String? = when {
    name.isBlank() || name.length > 120 -> "نام قانون را وارد کنید (حداکثر ۱۲۰ نویسه)."
    triggerDays !in 1..90 -> "مدت بدون فعالیت باید بین ۱ تا ۹۰ روز باشد."
    triggerStatuses.split(',').map { it.trim() }.filter { it.isNotBlank() }.let { it.isEmpty() || it.any { s -> s !in statuses || s == "بایگانی" } } -> "حداقل یک وضعیت هدف معتبر انتخاب کنید."
    action !in listOf("create_reminder", "set_status") -> "نوع اقدام نامعتبر است."
    action == "set_status" && actionStatus !in statuses -> "وضعیت جدید را انتخاب کنید."
    action == "create_reminder" && (reminderDays !in 0..30 || reminderTitle.length > 200) -> "عنوان و زمان یادآور را بررسی کنید."
    else -> null
}
