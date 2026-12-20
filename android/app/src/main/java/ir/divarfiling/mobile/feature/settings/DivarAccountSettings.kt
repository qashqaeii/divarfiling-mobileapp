package ir.divarfiling.mobile.feature.settings

import androidx.compose.foundation.layout.*
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.divarfiling.mobile.core.design.*
import ir.divarfiling.mobile.core.design.components.*
import ir.divarfiling.mobile.core.network.DivarContactStatusDto
import ir.divarfiling.mobile.core.network.DivarSessionStatusDto
import ir.divarfiling.mobile.data.repository.ApiResult
import ir.divarfiling.mobile.data.repository.FilingRepository
import ir.divarfiling.mobile.feature.filing.DivarContactPolicy
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DivarAccountSettingsState(
    val account: DivarContactStatusDto? = null,
    val busy: Boolean = false,
    val error: String? = null,
    val message: String? = null,
)

@HiltViewModel
class DivarAccountSettingsViewModel @Inject constructor(private val repository: FilingRepository) : ViewModel() {
    private val mutable = MutableStateFlow(DivarAccountSettingsState())
    val state = mutable.asStateFlow()

    init { refresh() }

    fun refresh() {
        if (mutable.value.busy) return
        mutable.update { it.copy(busy = true, error = null, message = null) }
        viewModelScope.launch {
            when (val result = repository.getDivarAccountStatus()) {
                is ApiResult.Success -> mutable.update { it.copy(account = result.data, busy = false) }
                is ApiResult.Error -> mutable.update { it.copy(busy = false, error = result.message) }
            }
        }
    }

    fun review() {
        val account = mutable.value.account ?: return
        if (mutable.value.busy || !account.enabled || account.status.buttonState !in setOf("fetch", "review")) return
        mutable.update { it.copy(busy = true, error = null, message = null) }
        viewModelScope.launch {
            when (val result = repository.reviewDivarAccount()) {
                is ApiResult.Success -> mutable.update {
                    it.copy(account = account.copy(status = result.data.status), busy = false,
                        message = when (result.data.probe.outcome) {
                            "active" -> "اعتبار اتصال تأیید شد."
                            "provider_hold" -> "تأیید امنیتی را در آگهی مربوطه انجام دهید."
                            "session_expired", "no_session" -> "ورود مجدد لازم است."
                            else -> "اعتبار نشست هنوز قطعی نیست."
                        })
                }
                is ApiResult.Error -> mutable.update { it.copy(busy = false, error = result.message) }
            }
        }
    }

    fun disconnect() {
        val account = mutable.value.account ?: return
        if (mutable.value.busy || !account.enabled) return
        mutable.update { it.copy(busy = true, error = null, message = null) }
        viewModelScope.launch {
            when (val result = repository.disconnectDivarContact()) {
                is ApiResult.Success -> mutable.update { it.copy(account = account.copy(status = result.data.status), busy = false, message = "اتصال قطع شد.") }
                is ApiResult.Error -> mutable.update { it.copy(busy = false, error = result.message) }
            }
        }
    }
}

@Composable
fun DivarAccountSettingsCard(modifier: Modifier = Modifier, viewModel: DivarAccountSettingsViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val account = state.account
    if (account?.enabled == false || (account == null && state.error == null && !state.busy)) return
    var confirm by remember { mutableStateOf(false) }
    val status = account?.status ?: DivarSessionStatusDto()
    val current = DivarContactPolicy.state(status.buttonState)
    DfFeatureCard(modifier) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            DfFeatureSection("حساب دیوار", icon = DfIcons.Lock)
            if (state.busy) LinearProgressIndicator(Modifier.fillMaxWidth().height(2.dp), color = DfThemeColors.textSecondary())
            if (account != null) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(DateUtils.toPersianDigits(status.divarPhoneMasked.orEmpty()).ifBlank { "حساب دریافت شماره مالک" },
                        Modifier.weight(1f), style = AppTypography.labelLarge, color = DfThemeColors.textPrimary())
                    DfFeatureStatus(when (current) {
                        "fetch" -> "متصل"
                        "review" -> "نیاز به بررسی"
                        "reconnect" -> "ورود مجدد"
                        "captcha" -> "تأیید امنیتی"
                        "provider_blocked" -> "محدود"
                        else -> "متصل نیست"
                    }, positive = current == "fetch", warning = current !in setOf("fetch", "connect"))
                }
                Text(when (current) {
                    "fetch" -> "اتصال برای دریافت شماره‌های در دسترس برقرار است."
                    "captcha" -> "تأیید امنیتی را از صفحه مالک آگهی در دیوار انجام دهید."
                    "provider_blocked" -> "دریافت شماره از سمت دیوار محدود شده است."
                    "review" -> "اعتبار نشست را بدون درخواست شماره مالک بررسی کنید."
                    else -> "برای اتصال یا ورود مجدد، در جزئیات یک آگهی بخش مالک را باز کنید."
                }, style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary())
            }
            state.error?.let { DfStatusBanner(message = it) }
            state.message?.let { DfStatusBanner(message = it, tone = DfStatusTone.Info) }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DfUnifiedButton(if (current in setOf("fetch", "review") && account != null) "بررسی اتصال" else "تازه‌سازی",
                    { if (current in setOf("fetch", "review") && account != null) viewModel.review() else viewModel.refresh() },
                    Modifier.weight(1f), DfButtonKind.Secondary, enabled = !state.busy, compact = true)
                if (account != null && (status.hasSession || !status.divarPhoneMasked.isNullOrBlank()))
                    DfUnifiedButton("قطع اتصال", { confirm = true }, Modifier.weight(1f), DfButtonKind.Destructive, enabled = !state.busy, compact = true)
            }
        }
    }
    if (confirm) AlertDialog(onDismissRequest = { confirm = false }, title = { Text("قطع اتصال دیوار") },
        text = { Text("برای دریافت شماره مالک باید دوباره به حساب دیوار وارد شوید.") },
        confirmButton = { DfUnifiedButton("قطع اتصال", { confirm = false; viewModel.disconnect() }, kind = DfButtonKind.DestructiveFilled, compact = true) },
        dismissButton = { DfUnifiedButton("انصراف", { confirm = false }, kind = DfButtonKind.Secondary, compact = true) })
}
