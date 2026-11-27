package ir.divarfiling.mobile.feature.tools

import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfEmptyState
import ir.divarfiling.mobile.core.design.components.DfEmptyVariant
import ir.divarfiling.mobile.core.design.components.DfPanelSearchField
import ir.divarfiling.mobile.core.design.components.DfPullRefresh
import ir.divarfiling.mobile.core.design.components.DfScreenContainerColor
import ir.divarfiling.mobile.core.design.components.DfStatusBanner
import ir.divarfiling.mobile.core.design.components.DfStatusTone
import ir.divarfiling.mobile.feature.tools.components.SmartToolCard
import ir.divarfiling.mobile.feature.tools.components.ToolsHubHeader

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToolsScreen(
    onBack: (() -> Unit)? = null,
    onNavigateNotifications: () -> Unit = {},
    onNavigateSettings: () -> Unit = {},
    onToolClick: (SmartToolId) -> Unit = {},
    onWebBridge: (String) -> Unit = {},
    viewModel: ToolsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var search by rememberSaveable { mutableStateOf("") }
    var group by rememberSaveable { mutableStateOf<String?>(null) }
    val localCount = state.tools.count { !it.requiresMarketData }
    val marketCount = state.tools.size - localCount
    val visible = state.tools.filter { tool ->
        (group == null || tool.group.name == group) &&
            (search.isBlank() || tool.title.contains(search.trim(), ignoreCase = true) ||
                tool.subtitle.contains(search.trim(), ignoreCase = true) ||
                tool.group.label.contains(search.trim(), ignoreCase = true))
    }

    // Same three high-frequency entries as Django's ws-tbx-quick section.
    val quickToolIds = listOf(
        SmartToolId.NearbyAccess,
        SmartToolId.MixedRent,
        SmartToolId.Pricing,
    )
    fun openTool(id: SmartToolId) {
        val selected = state.tools.firstOrNull { it.id == id } ?: return
        if (id == SmartToolId.NearbyAccess || !selected.requiresMarketData) onToolClick(id) else viewModel.openMarketTool(id)
    }

    LaunchedEffect(state.marketBridgeUrl) {
        state.marketBridgeUrl?.let {
            onWebBridge(it)
            viewModel.consumeMarketToolNavigation()
        }
    }

    Scaffold(
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
        containerColor = DfScreenContainerColor,
    ) { padding ->
        DfPullRefresh(
            isRefreshing = state.isRefreshing,
            onRefresh = viewModel::refresh,
            modifier = Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).statusBarsPadding().imePadding(),
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = AppSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            ) {
                item(key = "header") {
                    ToolsHubHeader(
                        userName = state.userName,
                        notificationCount = state.notificationBadgeCount,
                        onNotificationsClick = onNavigateNotifications,
                        onMenuClick = onNavigateSettings,
                        onBack = onBack,
                    )
                }
                item(key = "summary") {
                    Surface(
                        modifier = Modifier.fillMaxWidth()
                            .padding(horizontal = AppSpacing.screenHorizontal),
                        shape = AppShapes.Card,
                        color = DfThemeColors.primaryContainer().copy(alpha = 0.47f),
                        border = BorderStroke(1.dp, DfThemeColors.primary().copy(alpha = 0.14f)),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(AppSpacing.md),
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                DfIcons.WandSparkles,
                                contentDescription = null,
                                tint = DfThemeColors.primary(),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "ابزارهای موردنیاز شما",
                                    style = AppTypography.cardTitle,
                                    fontWeight = FontWeight.Bold,
                                    color = DfThemeColors.textPrimary(),
                                )
                                Text(
                                    DateUtils.toPersianDigits(localCount.toString()) + " محاسبه فوری · " +
                                        DateUtils.toPersianDigits(marketCount.toString()) +
                                        " ابزار با اطلاعات واقعی بازار",
                                    style = AppTypography.labelSmall,
                                    color = DfThemeColors.textSecondary(),
                                    maxLines = 2,
                                )
                            }
                            Text(
                                DateUtils.toPersianDigits(state.tools.size.toString()) + " ابزار",
                                style = AppTypography.labelSmall,
                                color = DfThemeColors.primary(),
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
                if (search.isBlank() && group == null) {
                    item(key = "quick-tools") {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                        ) {
                            Text(
                                "دسترسی سریع",
                                modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                                style = AppTypography.cardTitle,
                                fontWeight = FontWeight.Bold,
                                color = DfThemeColors.textPrimary(),
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                                    .padding(horizontal = AppSpacing.screenHorizontal),
                                horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                            ) {
                                quickToolIds.forEach { id ->
                                    state.tools.firstOrNull { it.id == id }?.let { tool ->
                                        ToolQuickShortcut(
                                            tool = tool,
                                            onClick = { openTool(tool.id) },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                item(key = "search") {
                    DfPanelSearchField(
                        query = search,
                        onQueryChange = { search = it },
                        placeholder = "جست‌وجوی ابزار موردنظر...",
                        modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                    )
                }
                item(key = "categories") {
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = AppSpacing.screenHorizontal),
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                    ) {
                        ToolsCategoryChip(
                            text = "همه",
                            selected = group == null,
                            onClick = { group = null },
                        )
                        SmartToolGroup.entries.forEach { category ->
                            ToolsCategoryChip(
                                text = category.label,
                                selected = group == category.name,
                                onClick = { group = category.name },
                            )
                        }
                    }
                }
                if (state.isOpeningMarketTool) {
                    item(key = "loading") {
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth()
                                .padding(horizontal = AppSpacing.screenHorizontal),
                            color = DfThemeColors.primary(),
                        )
                    }
                }
                state.marketToolError?.let { error ->
                    item(key = "market-error") {
                        DfStatusBanner(
                            message = error,
                            title = "دسترسی به ابزار بازار برقرار نشد",
                            tone = DfStatusTone.Error,
                            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                        )
                    }
                }
                if (visible.isEmpty()) {
                    item(key = "empty") {
                        DfEmptyState(
                            title = "ابزاری پیدا نشد",
                            subtitle = "نام ابزار را کوتاه‌تر کنید یا فیلتر دسته‌بندی را پاک کنید.",
                            variant = DfEmptyVariant.NoResults,
                            actionLabel = "نمایش همه ابزارها",
                            onAction = { search = ""; group = null },
                            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                        )
                    }
                }
                SmartToolGroup.entries.forEach { category ->
                    val toolsInGroup = visible.filter { it.group == category }
                    if (toolsInGroup.isNotEmpty()) {
                        item(key = "category-${category.name}") {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(
                                    horizontal = AppSpacing.screenHorizontal,
                                    vertical = AppSpacing.xs,
                                ),
                                horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    category.label,
                                    style = AppTypography.cardTitle,
                                    fontWeight = FontWeight.Bold,
                                    color = DfThemeColors.textPrimary(),
                                )
                                Text(
                                    DateUtils.toPersianDigits(toolsInGroup.size.toString()),
                                    style = AppTypography.labelSmall,
                                    color = DfThemeColors.primary(),
                                )
                                Text(
                                    category.description,
                                    modifier = Modifier.weight(1f),
                                    style = AppTypography.labelSmall,
                                    color = DfThemeColors.textSecondary(),
                                    maxLines = 2,
                                )
                            }
                        }
                        items(
                            items = toolsInGroup,
                            key = { it.id.key },
                        ) { tool ->
                            SmartToolCard(
                                tool = tool,
                                onClick = { openTool(tool.id) },
                                modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                            )
                        }
                    }
                }
                item(key = "disclaimer") {
                    Surface(
                        modifier = Modifier.fillMaxWidth().padding(
                            horizontal = AppSpacing.screenHorizontal,
                            vertical = AppSpacing.md,
                        ),
                        shape = AppShapes.CardSmall,
                        color = DfThemeColors.surface().copy(alpha = 0.78f),
                        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(AppSpacing.sm),
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                DfIcons.Info,
                                contentDescription = null,
                                tint = DfThemeColors.primary(),
                            )
                            Text(
                                "محاسبات برای برآورد اولیه‌اند؛ تحلیل‌های بازار با داده واقعی فایلینگ انجام می‌شوند.",
                                modifier = Modifier.weight(1f),
                                style = AppTypography.labelSmall,
                                color = DfThemeColors.textSecondary(),
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ToolsCategoryChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.heightIn(min = 48.dp).semantics {
            role = Role.Tab
            this.selected = selected
        },
        shape = AppShapes.Chip,
        color = if (selected) DfThemeColors.primaryContainer() else DfThemeColors.surface(),
        border = BorderStroke(
            1.dp, if (selected) DfThemeColors.primary().copy(alpha = 0.36f)
                else DfThemeColors.outlineSubtle(),
        ),
    ) {
        Box(
            modifier = Modifier.heightIn(min = 48.dp)
                .padding(horizontal = AppSpacing.sm),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text,
                style = AppTypography.labelSmall,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) DfThemeColors.primary() else DfThemeColors.textSecondary(),
            )
        }
    }
}

/** High-frequency shortcuts from the Django tools home; no duplicate calculation logic. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ToolQuickShortcut(
    tool: SmartTool,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.heightIn(min = 56.dp),
        shape = AppShapes.CardSmall,
        color = DfThemeColors.surface(),
        border = BorderStroke(1.dp, DfThemeColors.primary().copy(alpha = 0.18f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = AppSpacing.sm, vertical = AppSpacing.xs),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = tool.icon,
                contentDescription = null,
                tint = tool.tint,
                modifier = Modifier.size(19.dp),
            )
            Text(
                tool.title,
                style = AppTypography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = DfThemeColors.textPrimary(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (tool.requiresMarketData) {
                Icon(
                    imageVector = DfIcons.ExternalLink,
                    contentDescription = "بازشدن ابزار بازار در میزکار",
                    tint = DfThemeColors.textMuted(),
                    modifier = Modifier.size(14.dp),
                )
            }
        }
    }
}
