package ir.divarfiling.mobile.feature.more

import ir.divarfiling.mobile.core.design.components.dfMotionReveal

import ir.divarfiling.mobile.core.design.components.DfRevealPattern

import android.content.Intent
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import ir.divarfiling.mobile.core.design.components.DfMaterialTextButton as TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.divarfiling.mobile.BuildConfig
import ir.divarfiling.mobile.core.AppLinks
import ir.divarfiling.mobile.core.design.AppElevations
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfColors
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.DivarFilingTheme
import ir.divarfiling.mobile.core.design.components.DfConfirmBottomSheet
import ir.divarfiling.mobile.core.design.components.DfHeaderSections
import ir.divarfiling.mobile.core.design.components.DfHubPageHeader
import ir.divarfiling.mobile.core.design.components.DfPullRefresh
import ir.divarfiling.mobile.core.design.components.DfScreenContainerColor
import ir.divarfiling.mobile.core.design.components.DfPanelSearchField
import ir.divarfiling.mobile.core.update.UpdateDistribution
import ir.divarfiling.mobile.feature.update.AppUpdateViewModel
import ir.divarfiling.mobile.feature.update.AppUpdateInlineBanner

private data class MoreHubItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val action: MoreHubAction,
    val badgeCount: Int = 0,
    val featured: Boolean = false,
    val destructive: Boolean = false,
)

private sealed class MoreHubAction {
    data class Navigate(val route: String) : MoreHubAction()
    data class External(val url: String) : MoreHubAction()
    data object CheckUpdate : MoreHubAction()
    data object Logout : MoreHubAction()
}

private data class MoreHubSection(
    val title: String,
    val items: List<MoreHubItem>,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoreHubScreen(
    onBack: (() -> Unit)? = null,
    onNavigateTools: () -> Unit = {},
    onNavigateExtract: () -> Unit = {},
    onNavigateFilingSearch: () -> Unit = {},
    onNavigateTemplates: () -> Unit = {},
    onNavigateCalendar: () -> Unit = {},
    onNavigateAi: () -> Unit = {},
    onNavigateCloudExtract: () -> Unit = {},
    onNavigateTeam: () -> Unit = {},
    onNavigateSupport: () -> Unit = {},
    onNavigateInstallHelp: () -> Unit = {},
    onNavigateSettings: () -> Unit = {},
    onNavigateNotifications: () -> Unit = {},
    onNavigateDeals: () -> Unit = {},
    onNavigateContracts: () -> Unit = {},
    onNavigateProperties: () -> Unit = {},
    onNavigateCrm: () -> Unit = {},
    onNavigatePlans: () -> Unit = {},
    onNavigateForum: () -> Unit = {},
    onNavigateWebsiteBuilder: () -> Unit = {},
    onLoggedOut: () -> Unit = {},
    viewModel: MoreHubViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activity = context as ComponentActivity
    val updateViewModel: AppUpdateViewModel = hiltViewModel(activity)
    val updateState by updateViewModel.uiState.collectAsStateWithLifecycle()
    val usesInAppApkUpdate = UpdateDistribution.usesInAppApkUpdate
    var showLogoutConfirm by remember { mutableStateOf(false) }
    var searchQuery by rememberSaveable { mutableStateOf("") }

    val agencyToolsItems = buildList {
        if (state.showAgencyInToolsSection) {
            add(
                MoreHubItem(
                    "آژانس",
                    if (state.teamUnreadCount > 0) {
                        "${state.teamUnreadCount} مورد خوانده‌نشده"
                    } else {
                        "اعضا، پیام‌ها و اعلامیه‌ها"
                    },
                    DfIcons.Users,
                    MoreHubAction.Navigate("team"),
                    badgeCount = state.teamUnreadCount,
                    featured = true,
                ),
            )
        }
        add(MoreHubItem("ابزارها", "محاسبه‌گرها و ابزار مشاور", DfIcons.Calculator, MoreHubAction.Navigate("tools"), featured = true))
        add(MoreHubItem("دستیار AI", "پیش‌نویس پیام و خلاصه آگهی", DfIcons.Sparkles, MoreHubAction.Navigate("ai")))
    }

    val sections = listOf(
        MoreHubSection(
            "سایت اختصاصی املاک",
            listOf(
                MoreHubItem("سایت‌ساز املاک", "ساخت سایت و انتشار فایل‌های ملکی", DfIcons.LayoutGrid,
                    MoreHubAction.Navigate("website-builder"), featured = true),
            ),
        ),
        MoreHubSection(
            "پیگیری و پرونده",
            listOf(
                MoreHubItem("معاملات", "پایپ‌لاین فروش و اجاره", DfIcons.Handshake, MoreHubAction.Navigate("deals"), featured = true),
                MoreHubItem("قراردادها", "قرارداد دیجیتال و پیگیری امضا", DfIcons.File, MoreHubAction.Navigate("contracts"), featured = true),
                MoreHubItem("املاک من", "ملک‌های ثبت‌شده در پرونده شما", DfIcons.Building, MoreHubAction.Navigate("properties"), featured = true),
                MoreHubItem("تقویم", "یادآورها و برنامه روز", DfIcons.Calendar, MoreHubAction.Navigate("calendar")),
                MoreHubItem("مدیریت مشتری", "نمای کلی مخاطب، معامله و ملک", DfIcons.Users, MoreHubAction.Navigate("crm")),
                MoreHubItem("قالب پیام", "پیام‌های آماده برای مخاطب", DfIcons.File, MoreHubAction.Navigate("templates")),
            ),
        ),
        MoreHubSection(
            "استخراج و فایلینگ",
            listOf(
                MoreHubItem("استخراج حرفه‌ای", "استخراج کامل آگهی‌های دیوار", DfIcons.Download, MoreHubAction.Navigate("extract"), featured = true),
            ),
        ),
        MoreHubSection("آژانس و ابزارهای هوشمند", agencyToolsItems),
        MoreHubSection(
            "جامعه فایلینگ",
            listOf(
                MoreHubItem(
                    title = "تالار گفت‌وگو",
                    subtitle = "گفت‌وگو و تبادل تجربه با مشاوران",
                    icon = DfIcons.MessageSquare,
                    action = MoreHubAction.Navigate("forum"),
                    badgeCount = state.forumUnreadCount,
                    featured = true,
                ),
            ),
        ),
        MoreHubSection(
            "حساب و تنظیمات",
            listOf(
                MoreHubItem("حساب و اشتراک", "لایسنس، پلن و تمدید", DfIcons.Lock, MoreHubAction.Navigate("plans"), featured = true),
                MoreHubItem("اعلان‌ها", "یادآورها و هشدارهای مهم", DfIcons.Bell, MoreHubAction.Navigate("notifications")),
                MoreHubItem("تنظیمات", "پروفایل و ترجیحات برنامه", DfIcons.Settings, MoreHubAction.Navigate("settings")),
                MoreHubItem("به‌روزرسانی برنامه", "بررسی و دریافت نسخه جدید", DfIcons.Download, MoreHubAction.CheckUpdate),
                MoreHubItem("حریم خصوصی", "سیاست حفظ اطلاعات شما", DfIcons.Database, MoreHubAction.External(AppLinks.PRIVACY)),
                MoreHubItem(
                    title = "خروج از حساب",
                    subtitle = "پایان نشست در این دستگاه",
                    icon = DfIcons.LogOut,
                    action = MoreHubAction.Logout,
                    destructive = true,
                ),
            ),
        ),
        MoreHubSection(
            "راهنما و پشتیبانی",
            listOf(
                MoreHubItem("پشتیبانی", "ارسال تیکت و پیگیری درخواست", DfIcons.Phone, MoreHubAction.Navigate("support")),
                MoreHubItem("راهنمای نصب", "نصب امن و تنظیمات گوشی", DfIcons.Download, MoreHubAction.Navigate("install-help")),
                MoreHubItem("آکادمی", "آموزش و راهنمای استفاده", DfIcons.Rocket, MoreHubAction.External(AppLinks.ACADEMY)),
                MoreHubItem("Product Hub", "امکانات و ابزارهای تحت وب", DfIcons.Layers, MoreHubAction.External(AppLinks.PRODUCT_HUB)),
            ),
        ),
    )

    // These high-frequency paths stay visible without a long scroll.
    val quickNames = listOf("سایت‌ساز املاک", "استخراج حرفه‌ای", "معاملات", "ابزارها", "دستیار AI")
    val quickItems = quickNames.mapNotNull { name ->
        sections.asSequence().flatMap { it.items.asSequence() }.firstOrNull { it.title == name }
    }
    val normalizedQuery = searchQuery.trim()
    val visibleSections = sections.mapNotNull { section ->
        val available = if (normalizedQuery.isNotBlank()) {
            section.items.filter { item ->
                section.title.contains(normalizedQuery, ignoreCase = true) ||
                    item.title.contains(normalizedQuery, ignoreCase = true) ||
                    item.subtitle.contains(normalizedQuery, ignoreCase = true)
            }
        } else {
            section.items.filterNot { item -> item.title in quickNames }
        }
        if (available.isEmpty()) null else section.copy(items = available)
    }

    fun handleItem(item: MoreHubItem) {
        when (val action = item.action) {
            is MoreHubAction.External -> {
                ir.divarfiling.mobile.core.ExternalBrowser.open(context, action.url)
            }
            is MoreHubAction.Navigate -> when (action.route) {
                "tools" -> onNavigateTools()
                "extract" -> onNavigateExtract()
                "filing-search" -> onNavigateFilingSearch()
                "templates" -> onNavigateTemplates()
                "calendar" -> onNavigateCalendar()
                "ai" -> onNavigateAi()
                "cloud-extract" -> onNavigateCloudExtract()
                "team" -> onNavigateTeam()
                "support" -> onNavigateSupport()
                "install-help" -> onNavigateInstallHelp()
                "settings" -> onNavigateSettings()
                "notifications" -> onNavigateNotifications()
                "deals" -> onNavigateDeals()
                "contracts" -> onNavigateContracts()
                "properties" -> onNavigateProperties()
                "crm" -> onNavigateCrm()
                "plans" -> onNavigatePlans()
                "forum" -> onNavigateForum()
                "website-builder" -> onNavigateWebsiteBuilder()
            }
            MoreHubAction.CheckUpdate -> updateViewModel.checkManually()
            MoreHubAction.Logout -> showLogoutConfirm = true
        }
    }

    Scaffold(containerColor = DfScreenContainerColor) { padding ->
        DfPullRefresh(
            isRefreshing = state.isRefreshing,
            onRefresh = viewModel::refresh,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding)
                .statusBarsPadding(),
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = AppSpacing.xxl),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            ) {
                item {
                    DfHubPageHeader(
                        title = "بیشتر",
                        subtitle = "امکانات حرفه‌ای، خدمات و تنظیمات شما",
                        sectionLabel = DfHeaderSections.MORE,
                        titleIcon = DfIcons.LayoutGrid,
                        userName = state.userName,
                        notificationCount = state.notificationBadgeCount,
                        onNotificationsClick = onNavigateNotifications,
                        onMenuClick = onNavigateSettings,
                        onBack = onBack,
                    )
                }
                if (searchQuery.isBlank() && state.showAgencyFeatured && !state.agencyFeaturedName.isNullOrBlank()) {
                    item {
                        MoreHubRow(
                            item = MoreHubItem(
                                title = state.agencyFeaturedName.orEmpty(),
                                subtitle = state.agencyFeaturedSubtitle.ifBlank { "میزکار آژانس" },
                                icon = DfIcons.Building,
                                action = MoreHubAction.Navigate("team"),
                                badgeCount = state.teamUnreadCount,
                                featured = true,
                            ),
                            onClick = onNavigateTeam,
                            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                        )
                    }
                }
                if (searchQuery.isBlank() && usesInAppApkUpdate && !updateState.visible && updateState.updateRequired) {
                    item {
                        AppUpdateInlineBanner(
                            state = updateState,
                            onPrimaryClick = updateViewModel::showUpdate,
                            onOpenStore = { url ->
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                            },
                            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                        )
                    }
                }
                item(key = "more-search") {
                    Column(
                        modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.xxs),
                    ) {
                        DfPanelSearchField(
                            query = searchQuery,
                            onQueryChange = { searchQuery = it },
                            placeholder = "جست‌وجو در امکانات و خدمات...",
                        )
                        if (searchQuery.isNotBlank()) {
                            TextButton(
                                onClick = { searchQuery = "" },
                                modifier = Modifier.align(Alignment.Start),
                            ) {
                                Text(
                                    "پاک‌کردن جست‌وجو",
                                    style = AppTypography.labelSmall,
                                    color = DfThemeColors.primary(),
                                )
                            }
                        }
                    }
                }
                if (searchQuery.isBlank() && quickItems.isNotEmpty()) {
                    item(key = "more-quick") {
                        MoreHubQuickSection(
                            items = quickItems,
                            onItemClick = ::handleItem,
                            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                        )
                    }
                }
                visibleSections.forEach { section ->
                    item(key = "section-${section.title}") {
                        MoreHubSectionBlock(
                            section = section,
                            onItemClick = ::handleItem,
                            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                        )
                    }
                }
                if (searchQuery.isBlank()) {
                    item(key = "more-footer") {
                        Text(
                            "فایلینگ دیوار · نسخه ${BuildConfig.VERSION_NAME}",
                            modifier = Modifier.fillMaxWidth().padding(
                                horizontal = AppSpacing.screenHorizontal,
                                vertical = AppSpacing.md,
                            ),
                            style = AppTypography.labelSmall,
                            color = DfThemeColors.textMuted(),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        )
                    }
                }
                if (visibleSections.isEmpty()) {
                    item(key = "more-no-results") {
                        Surface(
                            modifier = Modifier.fillMaxWidth()
                                .padding(horizontal = AppSpacing.screenHorizontal),
                            shape = AppShapes.Card,
                            color = DfThemeColors.surface(),
                            border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
                        ) {
                            Column(
                                modifier = Modifier.padding(AppSpacing.lg),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                            ) {
                                Icon(
                                    DfIcons.SearchX,
                                    contentDescription = null,
                                    tint = DfThemeColors.textMuted(),
                                    modifier = Modifier.size(30.dp),
                                )
                                Text(
                                    "موردی پیدا نشد",
                                    style = AppTypography.cardTitle,
                                    color = DfThemeColors.textPrimary(),
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    "عبارت دیگری جست‌وجو کنید یا همه امکانات را ببینید.",
                                    style = AppTypography.labelSmall,
                                    color = DfThemeColors.textSecondary(),
                                )
                                TextButton(onClick = { searchQuery = "" }) {
                                    Text(
                                        "نمایش همه امکانات",
                                        style = AppTypography.labelLarge,
                                        color = DfThemeColors.primary(),
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showLogoutConfirm) {
        DfConfirmBottomSheet(
            title = "خروج از حساب",
            message = "از حساب خارج می‌شوید و برای استفاده دوباره باید وارد شوید.",
            confirmText = if (state.isLoggingOut) "در حال خروج…" else "خروج از حساب",
            cancelText = "انصراف",
            destructive = true,
            isSubmitting = state.isLoggingOut,
            icon = DfIcons.LogOut,
            onConfirm = { viewModel.logout(onLoggedOut) },
            onDismiss = { if (!state.isLoggingOut) showLogoutConfirm = false },
        )
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MoreHubQuickSection(
    items: List<MoreHubItem>,
    onItemClick: (MoreHubItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                DfIcons.Zap, contentDescription = null,
                tint = DfThemeColors.primary(), modifier = Modifier.size(19.dp),
            )
            Text(
                "دسترسی سریع",
                style = AppTypography.cardTitle,
                fontWeight = FontWeight.Bold,
                color = DfThemeColors.textPrimary(),
            )
        }
        items.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            ) {
                pair.forEach { item ->
                    MoreHubQuickTile(
                        item = item,
                        onClick = { onItemClick(item) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MoreHubQuickTile(
    item: MoreHubItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.heightIn(min = 100.dp),
        onClick = onClick,
        shape = AppShapes.Card,
        color = DfThemeColors.surface(),
        border = BorderStroke(1.dp, DfThemeColors.primary().copy(alpha = 0.15f)),
        shadowElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(AppSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        ) {
            Surface(
                shape = AppShapes.IconContainer,
                color = DfThemeColors.primaryContainer().copy(alpha = 0.65f),
            ) {
                Box(modifier = Modifier.size(38.dp), contentAlignment = Alignment.Center) {
                    Icon(
                        item.icon, contentDescription = null,
                        tint = DfThemeColors.primary(), modifier = Modifier.size(21.dp),
                    )
                }
            }
            Text(
                item.title,
                style = AppTypography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = DfThemeColors.textPrimary(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                item.subtitle,
                style = AppTypography.labelSmall,
                color = DfThemeColors.textSecondary(),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun MoreHubSectionBlock(
    section: MoreHubSection,
    onItemClick: (MoreHubItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = AppSpacing.xs),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(width = 3.dp, height = 18.dp)
                    .background(DfThemeColors.primary(), AppShapes.Chip),
            )
            Text(
                section.title,
                style = AppTypography.cardTitle,
                fontWeight = FontWeight.Bold,
                color = DfThemeColors.textPrimary(),
            )
        }
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = AppShapes.Card,
            color = DfThemeColors.surface(),
            border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
            shadowElevation = 1.dp,
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                section.items.forEachIndexed { index, item ->
                    MoreHubRow(
                        item = item,
                        onClick = { onItemClick(item) },
                        modifier = Modifier.fillMaxWidth(),
                        inGroup = true,
                    )
                    if (index < section.items.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(
                                start = AppSpacing.md, end = AppSpacing.md,
                            ),
                            color = DfThemeColors.outlineSubtle().copy(alpha = 0.75f),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MoreHubRow(
    item: MoreHubItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    inGroup: Boolean = false,
) {
    val tint = when {
        item.destructive -> DfThemeColors.error()
        item.featured -> DfThemeColors.primary()
        else -> DfThemeColors.textSecondary()
    }
    val wash = when {
        item.destructive -> DfThemeColors.errorContainer().copy(alpha = 0.6f)
        item.featured -> DfThemeColors.primaryContainer().copy(alpha = 0.6f)
        else -> DfThemeColors.surfaceVariant().copy(alpha = 0.55f)
    }
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().defaultMinSize(minHeight = 64.dp).dfMotionReveal(DfRevealPattern.Progressive),
        shape = if (inGroup) AppShapes.CardSmall else AppShapes.Card,
        color = if (inGroup) Color.Transparent else DfThemeColors.surface(),
        border = if (inGroup) null else BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
        shadowElevation = if (!inGroup && item.featured) 1.dp else 0.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(
                horizontal = AppSpacing.sm, vertical = AppSpacing.sm,
            ),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(shape = AppShapes.IconContainer, color = wash) {
                Box(modifier = Modifier.size(40.dp), contentAlignment = Alignment.Center) {
                    Icon(
                        item.icon,
                        contentDescription = null,
                        tint = tint,
                        modifier = Modifier.size(21.dp),
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    item.title,
                    style = AppTypography.bodyDescription,
                    fontWeight = FontWeight.SemiBold,
                    color = if (item.destructive) DfThemeColors.error() else DfThemeColors.textPrimary(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (item.subtitle.isNotBlank()) {
                    Text(
                        item.subtitle,
                        style = AppTypography.labelSmall,
                        color = DfThemeColors.textSecondary(),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (item.badgeCount > 0) {
                Surface(shape = AppShapes.Chip, color = DfColors.Rose) {
                    Text(
                        text = ir.divarfiling.mobile.core.design.DateUtils.toPersianDigits(
                            item.badgeCount.coerceAtMost(99).toString(),
                        ),
                        style = AppTypography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = AppSpacing.xs, vertical = 3.dp),
                    )
                }
            }
            Icon(
                imageVector = if (item.action is MoreHubAction.External)
                    DfIcons.ExternalLink else DfIcons.ChevronLeft,
                contentDescription = null,
                tint = DfThemeColors.textMuted(),
                modifier = Modifier.size(17.dp),
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 360, name = "More premium 360")
@Preview(showBackground = true, widthDp = 412, name = "More premium 412")
@Composable
private fun MoreHubContentPreview() {
    val popular = listOf(
        MoreHubItem("معاملات", "پیگیری فرصت‌های فروش", DfIcons.Handshake, MoreHubAction.Navigate("deals")),
        MoreHubItem("استخراج حرفه‌ای", "استخراج آگهی‌ها", DfIcons.Download, MoreHubAction.Navigate("extract")),
        MoreHubItem("ابزارها", "محاسبه‌گرهای مشاور", DfIcons.Calculator, MoreHubAction.Navigate("tools")),
        MoreHubItem("دستیار AI", "دستیار هوشمند", DfIcons.Sparkles, MoreHubAction.Navigate("ai")),
    )
    DivarFilingTheme {
        Column(
            modifier = Modifier.fillMaxWidth().background(DfThemeColors.surfaceVariant())
                .padding(AppSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.md),
        ) {
            MoreHubQuickSection(items = popular, onItemClick = {})
            MoreHubSectionBlock(
                section = MoreHubSection(
                    "حساب و تنظیمات",
                    listOf(
                        MoreHubItem("حساب و اشتراک", "لایسنس و تمدید", DfIcons.Lock, MoreHubAction.Navigate("plans")),
                        MoreHubItem("اعلان‌ها", "یادآورها و هشدارها", DfIcons.Bell, MoreHubAction.Navigate("notifications"), badgeCount = 3),
                        MoreHubItem("تنظیمات", "پروفایل شما", DfIcons.Settings, MoreHubAction.Navigate("settings")),
                    ),
                ),
                onItemClick = {},
            )
        }
    }
}
