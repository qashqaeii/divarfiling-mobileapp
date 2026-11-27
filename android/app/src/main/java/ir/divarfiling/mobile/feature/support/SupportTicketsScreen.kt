package ir.divarfiling.mobile.feature.support

import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Surface
import androidx.compose.material3.Icon
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Scaffold
import ir.divarfiling.mobile.core.design.components.DfSnackbarHost as SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.components.DfCardListSkeleton
import ir.divarfiling.mobile.core.design.components.DfDecorIcons
import ir.divarfiling.mobile.core.design.components.DfEmptyState
import ir.divarfiling.mobile.core.design.components.DfEmptyVariant
import ir.divarfiling.mobile.core.design.components.DfExtendedFab
import ir.divarfiling.mobile.core.design.components.DfHeaderSections
import ir.divarfiling.mobile.core.design.components.DfHubPageHeader
import ir.divarfiling.mobile.core.design.components.DfModalBottomSheet
import ir.divarfiling.mobile.core.design.components.DfPullRefresh
import ir.divarfiling.mobile.core.design.components.DfScreenContainerColor
import ir.divarfiling.mobile.core.design.components.DfSearchField
import ir.divarfiling.mobile.core.design.components.DfSheetActions
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold
import ir.divarfiling.mobile.core.design.components.DfSheetSection
import ir.divarfiling.mobile.core.design.components.DfSheetNotice
import ir.divarfiling.mobile.core.design.components.DfSoftChip
import ir.divarfiling.mobile.core.design.components.DfTextButton
import ir.divarfiling.mobile.core.design.components.DfStatusBanner
import ir.divarfiling.mobile.core.design.components.DfStatusTone
import ir.divarfiling.mobile.core.design.components.DfTextField

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SupportTicketsScreen(
    onBack: () -> Unit,
    onOpenTicket: (Long) -> Unit,
    viewModel: SupportTicketsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val filteredTickets = remember(state.tickets, state.statusFilter) {
        state.statusFilter.applyClientFilter(state.tickets)
    }

    LaunchedEffect(state.navigateToTicketId) {
        state.navigateToTicketId?.let { ticketId ->
            viewModel.consumeNavigation()
            onOpenTicket(ticketId)
        }
    }

    LaunchedEffect(state.successMessage, state.error, state.showCreateDialog) {
        state.successMessage?.let { snackbar.showSnackbar(it); viewModel.clearMessage() }
        if (!state.showCreateDialog) {
            state.error?.let { snackbar.showSnackbar(it); viewModel.clearMessage() }
        }
    }

    if (state.showCreateDialog) {
        DfModalBottomSheet(
            onDismissRequest = { if (!state.isSubmitting) viewModel.toggleCreateDialog(false) },
            dismissOnScrimOrSwipe = !state.isSubmitting,
        ) {
            DfSheetScaffold(
                title = "تیکت جدید",
                subtitle = "درخواستتان را شفاف و دقیق توضیح دهید",
                sectionLabel = "مرکز پشتیبانی",
                icon = DfIcons.MessageCircle,
                iconContainerColor = DfThemeColors.primaryContainer(),
                iconTint = DfThemeColors.primary(),
                bodyHeightFraction = 0.80f,
                onClose = if (state.isSubmitting) null else { { viewModel.toggleCreateDialog(false) } },
                footer = {
                    DfSheetActions(
                        primaryText = "ثبت تیکت",
                        onPrimary = viewModel::createTicket,
                        primaryEnabled = !state.isSubmitting &&
                            state.subject.isNotBlank() &&
                            state.body.trim().length >= 10,
                        isSubmitting = state.isSubmitting,
                        onSecondary = { if (!state.isSubmitting) viewModel.toggleCreateDialog(false) },
                    )
                },
            ) {
                state.error?.let { error ->
                    DfSheetNotice(text = error, tone = DfStatusTone.Error, icon = DfIcons.CircleAlert)
                }
                DfSheetNotice(
                    text = "پس از ثبت، می‌توانید پاسخ‌های تیم پشتیبانی را در همین بخش دنبال کنید.",
                    tone = DfStatusTone.Info,
                    icon = DfIcons.MessageCircle,
                )
                DfSheetSection(title = "جزئیات درخواست", subtitle = "عنوان کوتاه و توضیح قابل پیگیری") {
                    DfTextField(
                        value = state.subject,
                        onValueChange = viewModel::onSubjectChange,
                        label = "موضوع",
                        enabled = !state.isSubmitting,
                    )
                    DfTextField(
                        value = state.body,
                        onValueChange = viewModel::onBodyChange,
                        label = "شرح مشکل یا درخواست",
                        singleLine = false,
                        minLines = 4,
                        enabled = !state.isSubmitting,
                    )
                    Text(
                        "حداقل ۱۰ کاراکتر · در صورت خطا، مراحل انجام کار را هم بنویسید.",
                        style = AppTypography.labelSmall,
                        color = DfThemeColors.textMuted(),
                    )
                }
                DfSheetSection(
                    title = "دسته‌بندی",
                    subtitle = "انتخاب موضوع، بررسی درخواست را آسان‌تر می‌کند",
                ) {
                    SupportChipGroup(
                        options = supportCategoryOptions,
                        selected = state.category,
                        onSelect = viewModel::onCategoryChange,
                        enabled = !state.isSubmitting,
                    )
                }
                DfSheetSection(
                    title = "اهمیت درخواست",
                    subtitle = "اولویت را متناسب با میزان تأثیر مشکل تعیین کنید",
                ) {
                    SupportChipGroup(
                        options = supportPriorityOptions,
                        selected = state.priority,
                        onSelect = viewModel::onPriorityChange,
                        enabled = !state.isSubmitting,
                    )
                }
            }
        }
    }

    Scaffold(
        containerColor = DfScreenContainerColor,
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            DfExtendedFab(
                text = "تیکت جدید",
                icon = DfIcons.Plus,
                onClick = { viewModel.toggleCreateDialog(true) },
            )
        },
    ) { padding ->
        DfPullRefresh(
            isRefreshing = state.isRefreshing,
            onRefresh = viewModel::refresh,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding).consumeWindowInsets(padding)
                .statusBarsPadding().imePadding(),
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = AppSpacing.fabClearance + AppSpacing.xl),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.cardGap),
            ) {
                item {
                    DfHubPageHeader(
                        title = "پشتیبانی",
                        subtitle = "مرکز تیکت و درخواست کمک",
                        sectionLabel = DfHeaderSections.SUPPORT,
                        titleIconRes = DfDecorIcons.Phone,
                        onBack = onBack,
                    )
                }
                if (!state.isLoading || state.stats.total > 0) {
                    item {
                        SupportStatsRow(
                            stats = state.stats,
                            selectedFilter = state.statusFilter,
                            onFilterSelect = viewModel::onStatusFilterChange,
                        )
                    }
                }
                if (state.stats.unreadReplies > 0) {
                    item {
                        SupportUnreadBanner(
                            unreadCount = state.stats.unreadReplies,
                            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                        )
                    }
                }
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("تیکت‌های من", style = AppTypography.sectionTitle,
                                fontWeight = FontWeight.Bold, color = DfThemeColors.textPrimary())
                            Text(
                                "${DateUtils.toPersianDigits(state.total.toString())} مورد",
                                style = AppTypography.labelSmall, color = DfThemeColors.textMuted(),
                            )
                        }
                        DfSearchField(
                            value = state.searchQuery,
                            onValueChange = viewModel::onSearchChange,
                            placeholder = "جستجوی موضوع یا شماره تیکت…",
                        )
                    }
                }
                item {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth()
                            .padding(horizontal = AppSpacing.screenHorizontal),
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                    ) {
                        SupportTicketFilter.entries.forEach { filter ->
                            val count = filter.count(state.stats, state.tickets)
                            DfSoftChip(
                                text = if (count > 0) "${filter.label} (${DateUtils.toPersianDigits(count.toString())})" else filter.label,
                                selected = state.statusFilter == filter,
                                onClick = { viewModel.onStatusFilterChange(filter) },
                            )
                        }
                    }
                }
                state.error?.let { error ->
                    item {
                        Column(
                            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                        ) {
                            DfStatusBanner(message = error, tone = DfStatusTone.Error)
                            DfTextButton(text = "تلاش مجدد", onClick = viewModel::refresh, compact = true)
                        }
                    }
                }
                if (state.isLoading && state.tickets.isEmpty()) {
                    item {
                        DfCardListSkeleton(
                            count = 4,
                            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                        )
                    }
                } else if (state.error != null && state.tickets.isEmpty()) {
                    // Retry is already visible. Avoid showing a misleading empty state.
                } else if (state.tickets.isEmpty() && state.searchQuery.isBlank() &&
                    state.statusFilter == SupportTicketFilter.All) {
                    item {
                        DfEmptyState(
                            title = "تیکتی ثبت نشده",
                            subtitle = "برای ارتباط با پشتیبانی یک تیکت جدید بسازید.",
                            variant = DfEmptyVariant.Empty,
                            actionLabel = "تیکت جدید",
                            onAction = { viewModel.toggleCreateDialog(true) },
                            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                        )
                    }
                } else if (filteredTickets.isEmpty()) {
                    item {
                        DfEmptyState(
                            title = "نتیجه‌ای یافت نشد",
                            subtitle = "عبارت جستجو یا فیلتر را تغییر دهید.",
                            variant = DfEmptyVariant.NoResults,
                            actionLabel = "پاک کردن فیلترها",
                            onAction = { viewModel.onSearchChange(""); viewModel.onStatusFilterChange(SupportTicketFilter.All) },
                            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                        )
                    }
                } else {
                    items(filteredTickets, key = { it.id }) { ticket ->
                        SupportTicketListCard(
                            ticket = ticket,
                            onClick = { onOpenTicket(ticket.id) },
                            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                        )
                    }
                }
            }
        }
    }
}
