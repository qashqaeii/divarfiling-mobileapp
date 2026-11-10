package ir.divarfiling.mobile.feature.team

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.showDfMessage
import ir.divarfiling.mobile.core.design.components.DfCard
import ir.divarfiling.mobile.core.design.components.DfCardListSkeleton
import ir.divarfiling.mobile.core.design.components.DfConfirmBottomSheet
import ir.divarfiling.mobile.core.design.components.DfBadge
import ir.divarfiling.mobile.core.design.components.DfDecorIcons
import ir.divarfiling.mobile.core.design.components.DfEmptyState
import ir.divarfiling.mobile.core.design.components.DfEmptyVariant
import ir.divarfiling.mobile.core.design.components.DfHeaderSections
import ir.divarfiling.mobile.core.design.components.DfPrimaryButton
import ir.divarfiling.mobile.core.design.components.DfScreenContainerColor
import ir.divarfiling.mobile.core.design.components.DfSecondaryButton
import ir.divarfiling.mobile.core.network.AgencyInvitePreviewPayload
import ir.divarfiling.mobile.data.repository.ApiResult
import ir.divarfiling.mobile.data.repository.TeamRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

internal fun canAcceptAgencyInvite(preview: AgencyInvitePreviewPayload?, consent: Boolean): Boolean =
    preview != null && preview.valid && preview.canAccept && preview.userPhoneMatches && consent

data class AgencyInviteUiState(
    val preview: AgencyInvitePreviewPayload? = null,
    val isLoading: Boolean = true,
    val isSubmitting: Boolean = false,
    val error: String? = null,
    val accepted: Boolean = false,
    val declined: Boolean = false,
)

@HiltViewModel
class AgencyInviteViewModel @Inject constructor(
    private val repository: TeamRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(AgencyInviteUiState())
    val uiState: StateFlow<AgencyInviteUiState> = _uiState.asStateFlow()
    private var token: String = ""
    private var loadJob: Job? = null

    fun bind(token: String) {
        if (this.token == token && _uiState.value.preview != null) return
        if (this.token != token) _uiState.value = AgencyInviteUiState()
        this.token = token
        load()
    }

    fun load() {
        if (token.isBlank() || _uiState.value.isSubmitting) return
        loadJob?.cancel()
        val requestedToken = token
        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = it.preview == null, error = null) }
            when (val result = repository.getAgencyInvitePreview(requestedToken)) {
                is ApiResult.Success -> _uiState.update {
                    if (token != requestedToken) it
                    else it.copy(preview = result.data, isLoading = false)
                }
                is ApiResult.Error -> _uiState.update {
                    if (token != requestedToken) it
                    else it.copy(isLoading = false, error = result.message)
                }
            }
        }
    }

    fun accept(consent: Boolean) {
        val state = _uiState.value
        val preview = state.preview ?: return
        if (state.isSubmitting || state.accepted || state.declined) return
        if (!canAcceptAgencyInvite(preview, consent)) {
            _uiState.update { it.copy(error = "برای پذیرش، حساب صحیح و رضایت‌نامهٔ همکاری الزامی است") }
            return
        }
        _uiState.update { it.copy(isSubmitting = true, error = null) }
        val requestedToken = token
        viewModelScope.launch {
            when (val result = repository.respondAgencyInvite(requestedToken, "accept", true)) {
                is ApiResult.Success -> _uiState.update {
                    if (token != requestedToken) it else it.copy(isSubmitting = false, accepted = true)
                }
                is ApiResult.Error -> _uiState.update {
                    if (token != requestedToken) it
                    else it.copy(isSubmitting = false, error = result.message)
                }
            }
        }
    }

    fun decline() {
        val state = _uiState.value
        val preview = state.preview ?: return
        if (state.isSubmitting || state.accepted || state.declined ||
            !preview.valid || !preview.canAccept
        ) return
        _uiState.update { it.copy(isSubmitting = true, error = null) }
        val requestedToken = token
        viewModelScope.launch {
            when (val result = repository.respondAgencyInvite(requestedToken, "decline")) {
                is ApiResult.Success -> _uiState.update {
                    if (token != requestedToken) it else it.copy(isSubmitting = false, declined = true)
                }
                is ApiResult.Error -> _uiState.update {
                    if (token != requestedToken) it
                    else it.copy(isSubmitting = false, error = result.message)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgencyInviteAcceptScreen(
    token: String,
    onBack: () -> Unit,
    onAccepted: () -> Unit,
    viewModel: AgencyInviteViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var consent by remember(token) { mutableStateOf(false) }
    var showDeclineConfirm by remember(token) { mutableStateOf(false) }
    val pad = teamHorizontalPadding()

    LaunchedEffect(token) { viewModel.bind(token) }
    LaunchedEffect(state.accepted, state.declined) {
        if (state.accepted) onAccepted()
        else if (state.declined) onBack()
    }
    LaunchedEffect(state.error) {
        state.error?.let { snackbar.showDfMessage(it) }
    }

    if (showDeclineConfirm && state.preview?.canAccept == true) {
        DfConfirmBottomSheet(
            title = "رد دعوت همکاری",
            message = "دعوت آژانس «${state.preview?.agency?.name.orEmpty()}» رد می‌شود. برای پیوستن دوباره باید دعوت جدید دریافت کنید.",
            sectionLabel = "آژانس",
            confirmText = "تأیید رد دعوت",
            destructive = true,
            dismissOnScrimOrSwipe = false,
            isSubmitting = state.isSubmitting,
            onDismiss = { if (!state.isSubmitting) showDeclineConfirm = false },
            onConfirm = {
                if (!state.isSubmitting) {
                    showDeclineConfirm = false
                    viewModel.decline()
                }
            },
        )
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = DfScreenContainerColor,
        snackbarHost = { TeamAgencySnackbarHost(snackbar) },
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            TeamAmbientBackground()
            Column(
                modifier = Modifier.fillMaxSize().navigationBarsPadding().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            ) {
                TeamAgencyScreenHeader(
                    title = "دعوت به آژانس",
                    subtitle = "پذیرش همکاری در تیم",
                    icon = DfIcons.UserPlus,
                    accent = AgencyHeaderAccent.Conversation,
                    onBack = onBack,
                )
                when {
                    state.isLoading -> {
                        DfCardListSkeleton(modifier = Modifier.padding(horizontal = pad))
                    }
                    state.preview == null -> {
                        DfEmptyState(
                            title = "دعوت در دسترس نیست",
                            subtitle = state.error ?: "لینک دعوت نامعتبر یا منقضی شده است.",
                            variant = DfEmptyVariant.Error,
                            actionLabel = "تلاش مجدد",
                            onAction = viewModel::load,
                            modifier = Modifier.padding(horizontal = pad),
                        )
                    }
                    else -> {
                        val preview = state.preview!!
                        if (!preview.valid) {
                            DfEmptyState(
                                title = "این دعوت قابل پذیرش نیست",
                                subtitle = preview.error.ifBlank { "وضعیت دعوت را از مدیر آژانس پیگیری کنید." },
                                variant = DfEmptyVariant.Error,
                                modifier = Modifier.padding(horizontal = pad),
                            )
                        } else {
                            val roleLabel = preview.invitation.roleLabel.ifBlank {
                                when (preview.invitation.role) {
                                    AgencyInviteRole.SECRETARY -> "منشی آژانس"
                                    AgencyInviteRole.ADVISOR -> "مشاور آژانس"
                                    else -> "عضو آژانس"
                                }
                            }
                            DfCard(modifier = Modifier.padding(horizontal = pad)) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(AppSpacing.md),
                                    verticalArrangement = Arrangement.spacedBy(AppSpacing.md),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                                    ) {
                                        TeamAvatar(
                                            name = preview.agency.name.ifBlank { "آژانس" },
                                            accent = DfThemeColors.primary(),
                                            size = 52.dp,
                                        )
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            Text(
                                                preview.agency.name.ifBlank { "آژانس" },
                                                style = AppTypography.sectionTitle,
                                                fontWeight = FontWeight.Bold,
                                                color = DfThemeColors.textPrimary(),
                                            )
                                            Text(
                                                "دعوت به همکاری",
                                                style = AppTypography.bodyDescription,
                                                color = DfThemeColors.textSecondary(),
                                            )
                                        }
                                        DfBadge(
                                            text = roleLabel,
                                            color = DfThemeColors.primaryContainer(),
                                            textColor = DfThemeColors.primary(),
                                        )
                                    }
                                    AgencyInviteInfoRow(
                                        label = "شماره دعوت‌شده",
                                        value = preview.invitation.maskedPhone,
                                    )
                                    if (preview.inviterName.isNotBlank()) {
                                        AgencyInviteInfoRow(
                                            label = "دعوت‌کننده",
                                            value = preview.inviterName,
                                        )
                                    }
                                    DateUtils.formatJalaliDate(preview.invitation.expiresAt)?.let { date ->
                                        AgencyInviteInfoRow(
                                            label = "اعتبار دعوت تا",
                                            value = date,
                                        )
                                    }
                                }
                            }
                            if (!preview.userPhoneMatches && preview.userAuthenticated) {
                                Surface(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = pad),
                                    shape = AppShapes.CardSmall,
                                    color = DfThemeColors.warningContainer(),
                                ) {
                                    Text(
                                        "شماره حساب فعلی با شماره دعوت‌شده مطابقت ندارد. برای پذیرش با حساب همان شماره وارد شوید.",
                                        modifier = Modifier.padding(AppSpacing.sm),
                                        style = AppTypography.bodyDescription,
                                        color = DfThemeColors.warning(),
                                    )
                                }
                            }
                            if (preview.canAccept) {
                                AgencyInviteConsent(
                                    consent = consent,
                                    onToggle = { consent = it },
                                    modifier = Modifier.padding(horizontal = pad),
                                )
                                DfPrimaryButton(
                                    text = if (state.isSubmitting) "در حال ثبت…" else "پذیرش و ورود به آژانس",
                                    onClick = { viewModel.accept(consent) },
                                    enabled = canAcceptAgencyInvite(preview, consent) && !state.isSubmitting,
                                    modifier = Modifier.padding(horizontal = pad),
                                )
                                DfSecondaryButton(
                                    text = "رد دعوت",
                                    onClick = { showDeclineConfirm = true },
                                    enabled = !state.isSubmitting,
                                    modifier = Modifier.padding(horizontal = pad),
                                )
                            } else {
                                Text(
                                    if (preview.userAuthenticated)
                                        "در حال حاضر امکان پذیرش این دعوت با حساب فعلی وجود ندارد."
                                    else "برای پذیرش دعوت، ابتدا با شماره دعوت‌شده وارد حساب خود شوید.",
                                    style = AppTypography.bodyDescription,
                                    color = DfThemeColors.textSecondary(),
                                    modifier = Modifier.padding(horizontal = pad),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AgencyInviteInfoRow(label: String, value: String) {
    if (value.isBlank()) return
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            label,
            style = AppTypography.labelSmall,
            color = DfThemeColors.textMuted(),
            modifier = Modifier.weight(1f),
        )
        Text(
            value,
            style = AppTypography.bodyDescription,
            fontWeight = FontWeight.SemiBold,
            color = DfThemeColors.textPrimary(),
            textAlign = TextAlign.End,
            maxLines = 2,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun AgencyInviteConsent(
    consent: Boolean,
    onToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = AppShapes.Card,
        color = if (consent) DfThemeColors.primaryContainer().copy(alpha = 0.42f)
        else DfThemeColors.surface(),
        border = BorderStroke(
            1.dp,
            if (consent) DfThemeColors.primary().copy(alpha = 0.3f)
            else DfThemeColors.outlineSubtle(),
        ),
    ) {
        Row(
            modifier = Modifier.padding(AppSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        ) {
            Checkbox(checked = consent, onCheckedChange = onToggle)
            Text(
                "رضایت‌نامهٔ دسترسی به داده‌ها و قوانین همکاری تیمی را می‌پذیرم.",
                style = AppTypography.bodyDescription,
                color = DfThemeColors.textPrimary(),
                modifier = Modifier.weight(1f),
            )
        }
    }
}
