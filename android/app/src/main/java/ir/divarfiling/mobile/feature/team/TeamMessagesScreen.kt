package ir.divarfiling.mobile.feature.team

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.showDfMessage
import ir.divarfiling.mobile.core.design.components.DfCardListSkeleton
import ir.divarfiling.mobile.core.design.components.DfErrorBanner
import ir.divarfiling.mobile.core.design.components.DfEmptyState
import ir.divarfiling.mobile.core.design.components.DfEmptyVariant
import ir.divarfiling.mobile.core.design.components.DfModalBottomSheet
import ir.divarfiling.mobile.core.design.components.DfPullRefresh
import ir.divarfiling.mobile.core.design.components.DfScreenContainerColor
import ir.divarfiling.mobile.core.design.components.DfSheetActions
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold
import ir.divarfiling.mobile.core.design.components.DfBadge

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeamMessagesScreen(
    onBack: () -> Unit,
    onOpenThread: (Long) -> Unit,
    viewModel: TeamMessagesViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val pad = teamHorizontalPadding()
    val unreadThreads = state.threads.sumOf { it.unreadCount }

    LaunchedEffect(state.successMessage, state.error, state.showCompose) {
        state.successMessage?.let { snackbar.showDfMessage(it); viewModel.clearMessage() }
        if (!state.showCompose) {
            state.error?.let { snackbar.showDfMessage(it); viewModel.clearMessage() }
        }
    }

    if (state.showCompose) {
        DfModalBottomSheet(
            onDismissRequest = { viewModel.toggleCompose(false) },
            dismissOnScrimOrSwipe = false,
        ) {
            DfSheetScaffold(
                modifier = Modifier.navigationBarsPadding().imePadding(),
                bodyHeightFraction = 0.88f,
                title = "پیام مستقیم جدید",
                subtitle = "همکار را انتخاب کنید و پیام مستقیم بفرستید",
                sectionLabel = "آژانس",
                icon = DfIcons.MessageCircle,
                iconContainerColor = DfThemeColors.primaryContainer(),
                iconTint = DfThemeColors.primary(),
                onClose = { viewModel.toggleCompose(false) },
                footer = {
                    DfSheetActions(
                        primaryText = if (state.isSubmitting) "در حال ارسال…" else "ارسال پیام",
                        onPrimary = viewModel::sendDirect,
                        primaryEnabled = !state.isSubmitting &&
                            state.selectedMemberId != null &&
                            state.members.any { it.id == state.selectedMemberId && it.isActive } &&
                            state.composeBody.isNotBlank(),
                        isSubmitting = state.isSubmitting,
                        onSecondary = { viewModel.toggleCompose(false) },
                    )
                },
            ) {
                state.error?.let { message ->
                    DfErrorBanner(
                        message = message,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                TeamMessagesComposeSheetContent(
                    members = state.members,
                    query = state.composeMemberQuery,
                    onQueryChange = viewModel::onComposeMemberQueryChange,
                    selectedMemberId = state.selectedMemberId,
                    onMemberSelect = viewModel::onMemberSelect,
                    body = state.composeBody,
                    onBodyChange = viewModel::onComposeBodyChange,
                )
            }
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = DfScreenContainerColor,
        snackbarHost = { TeamAgencySnackbarHost(snackbar) },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            TeamAmbientBackground()
            Column(modifier = Modifier.fillMaxSize()) {
                TeamAgencyScreenHeader(
                    title = "صندوق پیام",
                    icon = DfIcons.MessageCircle,
                    accent = AgencyHeaderAccent.Conversation,
                    subtitle = if (unreadThreads > 0) {
                        "${DateUtils.toPersianDigits(unreadThreads.toString())} پیام خوانده‌نشده"
                    } else {
                        "گفت‌وگوهای داخلی آژانس"
                    },
                    onBack = onBack,
                )
                Surface(
                    onClick = { viewModel.toggleCompose(true) },
                    enabled = !state.isLoadingMembers && !state.isSubmitting,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = pad, vertical = AppSpacing.xs),
                    shape = AppShapes.Card,
                    color = DfThemeColors.primaryContainer(),
                    border = BorderStroke(1.dp, DfThemeColors.primary().copy(alpha = 0.22f)),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = AppSpacing.md, vertical = AppSpacing.sm),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                    ) {
                        Icon(DfIcons.UserPlus, contentDescription = null, tint = DfThemeColors.primary())
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                if (state.isLoadingMembers) "در حال دریافت همکاران…" else "شروع گفت‌وگوی جدید",
                                style = AppTypography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = DfThemeColors.primary(),
                            )
                            Text(
                                "ارسال پیام مستقیم به اعضای فعال آژانس",
                                style = AppTypography.labelSmall,
                                color = DfThemeColors.textSecondary(),
                            )
                        }
                        Icon(DfIcons.ChevronLeft, contentDescription = null, tint = DfThemeColors.primary())
                    }
                }
                DfPullRefresh(
                    isRefreshing = state.isRefreshing,
                    onRefresh = { viewModel.refresh() },
                    modifier = Modifier.fillMaxSize(),
                ) {
                    LazyColumn(
                        contentPadding = teamListContentPadding(),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                    ) {
                        if (!state.isLoading) {
                            item(key = "message-metrics") {
                                Surface(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = pad),
                                    shape = AppShapes.Card,
                                    color = DfThemeColors.surface(),
                                    border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(AppSpacing.md),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text(
                                                "مکالمه‌های این پوشه",
                                                style = AppTypography.labelSmall,
                                                color = DfThemeColors.textSecondary(),
                                            )
                                            Text(
                                                DateUtils.toPersianDigits(state.threads.size.toString()),
                                                style = AppTypography.sectionTitle,
                                                fontWeight = FontWeight.Bold,
                                                color = DfThemeColors.textPrimary(),
                                            )
                                        }
                                        DfBadge(
                                            text = "${DateUtils.toPersianDigits(unreadThreads.toString())} خوانده‌نشده",
                                            color = DfThemeColors.primaryContainer(),
                                            textColor = DfThemeColors.primary(),
                                        )
                                    }
                                }
                            }
                        }
                        item {
                            TeamMessageFolderBar(
                                selected = state.folder,
                                onSelect = viewModel::setFolder,
                                modifier = Modifier.padding(horizontal = pad, vertical = AppSpacing.xs),
                            )
                        }
                        state.error?.let { err ->
                            if (!state.isLoading && state.threads.isEmpty()) {
                                item {
                                    DfErrorBanner(message = err, modifier = Modifier.padding(horizontal = pad))
                                }
                            }
                        }
                        when {
                            state.isLoading -> item {
                                DfCardListSkeleton(modifier = Modifier.padding(horizontal = pad, vertical = AppSpacing.sm))
                            }
                            state.threads.isEmpty() && state.error == null -> item {
                                DfEmptyState(
                                    title = "هنوز پیامی ندارید",
                                    subtitle = "اولین پیام را با دکمه + بفرستید.",
                                    variant = DfEmptyVariant.Empty,
                                    modifier = Modifier.padding(horizontal = pad, vertical = AppSpacing.lg),
                                )
                            }
                            else -> items(state.threads, key = { it.id }) { thread ->
                                TeamThreadListCard(
                                    thread = thread,
                                    onClick = { onOpenThread(thread.id) },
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
