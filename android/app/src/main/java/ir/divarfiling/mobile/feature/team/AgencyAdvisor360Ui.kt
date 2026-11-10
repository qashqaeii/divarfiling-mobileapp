package ir.divarfiling.mobile.feature.team

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material3.CircularProgressIndicator
import ir.divarfiling.mobile.core.design.AppElevations
import ir.divarfiling.mobile.core.network.AgencyAdvisorSectionCountsDto
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.PresentationLabels
import ir.divarfiling.mobile.core.design.AppShapes
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfBadge
import ir.divarfiling.mobile.core.design.components.DfCard
import ir.divarfiling.mobile.core.design.components.DfCardListSkeleton
import ir.divarfiling.mobile.core.design.components.DfEmptyState
import ir.divarfiling.mobile.core.design.components.DfEmptyVariant
import ir.divarfiling.mobile.core.design.components.DfSecondaryButton
import ir.divarfiling.mobile.core.design.components.DfSoftChip
import ir.divarfiling.mobile.core.design.components.DfTextField
import androidx.compose.material3.Surface
import ir.divarfiling.mobile.core.network.AgencyAdvisorDetailPayload
import ir.divarfiling.mobile.core.network.AgencyAdvisorOverviewDto
import ir.divarfiling.mobile.core.network.AgencyAdvisorPeriodMetricDto
import ir.divarfiling.mobile.core.network.AgencyAdvisorWorkspaceDatasetDto
import ir.divarfiling.mobile.core.network.AgencyAdvisorWorkspaceItemDto
import ir.divarfiling.mobile.core.network.AgencyAdvisorWorkspaceListingDto
import ir.divarfiling.mobile.core.network.AgencyAdvisorWorkspacePayload

/** عنوان صفحهٔ میزکار مشاور در اپ (معادل فارسی Advisor 360 در میزکار وب). */
const val AGENCY_ADVISOR_WORKSPACE_TITLE = "پروندهٔ عضو آژانس"

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AgencyAdvisorProfileHero(
    name: String,
    phone: String,
    roleLabel: String,
    isActive: Boolean,
    seatSummary: String,
    seatExpiry: String?,
    scorePct: Int = 0,
    rank: Int? = null,
    activeLeads: Int = 0,
    activeDeals: Int = 0,
    showPerformance: Boolean = true,
    showSeat: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val displayName = PresentationLabels.memberDisplayName(name, phone)
    val accent = teamAccentFor(displayName)
    val score = if (showPerformance) scorePct.coerceIn(0, 100) else 0
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = AppShapes.Hero,
        color = DfThemeColors.surface(),
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
        shadowElevation = AppElevations.subtle,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(accent.copy(alpha = 0.15f), accent.copy(alpha = 0.035f), Color.Transparent),
                    ),
                )
                .padding(AppSpacing.md),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.md),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.md),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TeamAvatar(name = displayName, size = 60.dp, accent = accent)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        displayName,
                        style = AppTypography.pageTitle,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (phone.isNotBlank()) {
                        Text(
                            phone,
                            style = AppTypography.labelSmall.copy(textDirection = TextDirection.Ltr),
                            color = DfThemeColors.textSecondary(),
                            maxLines = 1,
                        )
                    }
                    Text(
                        roleLabel.ifBlank { "عضو آژانس" },
                        style = AppTypography.bodyDescription,
                        color = DfThemeColors.textMuted(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (showPerformance) {
                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Text(
                            "${DateUtils.toPersianDigits(score.toString())}٪",
                            style = AppTypography.sectionTitle,
                            fontWeight = FontWeight.Bold,
                            color = accent,
                        )
                        Text("امتیاز", style = AppTypography.labelSmall, color = DfThemeColors.textMuted())
                    }
                }
            }
            if (showPerformance) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = AppShapes.CardSmall,
                    color = DfThemeColors.surface(),
                    border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
                ) {
                    Column(
                        modifier = Modifier.padding(AppSpacing.sm),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("امتیاز عملکرد", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                            Text(
                                "${DateUtils.toPersianDigits(score.toString())}٪",
                                style = AppTypography.cardTitle,
                                fontWeight = FontWeight.Bold,
                                color = accent,
                            )
                        }
                        LinearProgressIndicator(
                            progress = { score / 100f },
                            modifier = Modifier.fillMaxWidth().height(5.dp).clip(AppShapes.CardSmall),
                            color = accent,
                            trackColor = DfThemeColors.surfaceVariant(),
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                ) {
                    Advisor360HeroMiniStat("سرنخ فعال", activeLeads, DfIcons.Users, Modifier.weight(1f))
                    Advisor360HeroMiniStat("معامله فعال", activeDeals, DfIcons.Handshake, Modifier.weight(1f))
                }
            }
            Text(
                "وضعیت همکاری و دسترسی",
                style = AppTypography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = DfThemeColors.textSecondary(),
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            ) {
                DfBadge(
                    text = PresentationLabels.memberActiveLabel(isActive),
                    color = if (isActive) DfThemeColors.successContainer() else DfThemeColors.errorContainer(),
                    textColor = if (isActive) DfThemeColors.success() else DfThemeColors.error(),
                )
                if (rank != null && showPerformance) {
                    DfBadge(
                        text = "رتبهٔ ${DateUtils.toPersianDigits(rank.toString())} تیم",
                        color = accent.copy(alpha = 0.12f),
                        textColor = accent,
                    )
                }
                if (showSeat && seatSummary.isNotBlank()) {
                    DfBadge(
                        text = seatSummary,
                        color = DfThemeColors.primaryContainer(),
                        textColor = DfThemeColors.primary(),
                    )
                }
                seatExpiry?.takeIf { showSeat }?.let {
                    DfBadge(
                        text = it,
                        color = DfThemeColors.surfaceVariant(),
                        textColor = DfThemeColors.textSecondary(),
                    )
                }
            }
        }
    }
}

@Composable
private fun Advisor360HeroMiniStat(
    label: String,
    value: Int,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(AppShapes.CardSmall)
            .background(DfThemeColors.surfaceVariant().copy(alpha = 0.55f))
            .padding(vertical = AppSpacing.sm, horizontal = AppSpacing.xs),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(icon, contentDescription = null, tint = DfThemeColors.primary(), modifier = Modifier.size(16.dp))
        Text(
            DateUtils.toPersianDigits(value.toString()),
            style = AppTypography.cardTitle,
            fontWeight = FontWeight.Bold,
        )
        Text(label, style = AppTypography.labelSmall, color = DfThemeColors.textMuted(), maxLines = 1)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AgencyAdvisorWorkspaceSnapshot(
    sectionCounts: AgencyAdvisorSectionCountsDto,
    calls: Int,
    visits: Int,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = AppShapes.Card,
        color = DfThemeColors.surface(),
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
    ) {
        Column(
            modifier = Modifier.padding(AppSpacing.md),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            Text(
                "پرونده در یک نگاه",
                style = AppTypography.cardTitle,
                fontWeight = FontWeight.Bold,
                color = DfThemeColors.textPrimary(),
            )
            Text(
                "خلاصه اطلاعات کاری ثبت‌شده",
                style = AppTypography.labelSmall,
                color = DfThemeColors.textMuted(),
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            ) {
                Advisor360SnapshotChip("مخاطب", sectionCounts.contacts, DfIcons.Users, DfThemeColors.info())
                Advisor360SnapshotChip("فایل", sectionCounts.properties, DfIcons.Building, Color(0xFF0F766E))
                Advisor360SnapshotChip("فایلینگ", sectionCounts.datasets, DfIcons.Layers, DfThemeColors.primary())
                Advisor360SnapshotChip("معامله", sectionCounts.deals, DfIcons.Handshake, DfThemeColors.warning())
                Advisor360SnapshotChip("قرارداد", sectionCounts.contracts, DfIcons.File, DfThemeColors.success())
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            ) {
                Advisor360HeroMiniStat("تماس", calls, DfIcons.Phone, Modifier.weight(1f))
                Advisor360HeroMiniStat("بازدید", visits, DfIcons.MapPin, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun Advisor360SnapshotChip(
    label: String,
    count: Int,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
) {
    Row(
        modifier = Modifier
            .clip(AppShapes.CardSmall)
            .background(tint.copy(alpha = 0.1f))
            .padding(horizontal = AppSpacing.sm, vertical = AppSpacing.xs),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
        Text(label, style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
        Text(
            DateUtils.toPersianDigits(count.toString()),
            style = AppTypography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = tint,
        )
    }
}

enum class Advisor360Tab(val apiValue: String, val label: String) {
    OVERVIEW("overview", "نمای کلی"),
    CONTACTS("contacts", "مخاطبین"),
    PROPERTIES("properties", "فایل شخصی"),
    FILING("filing", "فایلینگ"),
    DEALS("deals", "معاملات"),
    CONTRACTS("contracts", "قراردادها"),
    ACTIVITIES("activities", "فعالیت"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgencyAdvisor360Tabs(
    selected: Advisor360Tab,
    counts: Map<Advisor360Tab, Int>,
    onSelect: (Advisor360Tab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tabs = Advisor360Tab.entries
    val listState = rememberLazyListState()
    LaunchedEffect(selected) {
        listState.animateScrollToItem(tabs.indexOf(selected).coerceAtLeast(0))
    }
    LazyRow(
        state = listState,
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = AppSpacing.xs, vertical = 3.dp),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
    ) {
        items(tabs, key = { it.apiValue }) { tab ->
            val active = selected == tab
            val tabIcon = when (tab) {
                Advisor360Tab.OVERVIEW -> DfIcons.LayoutGrid
                Advisor360Tab.CONTACTS -> DfIcons.Users
                Advisor360Tab.PROPERTIES -> DfIcons.Building
                Advisor360Tab.FILING -> DfIcons.Layers
                Advisor360Tab.DEALS -> DfIcons.Handshake
                Advisor360Tab.CONTRACTS -> DfIcons.File
                Advisor360Tab.ACTIVITIES -> DfIcons.Clock
            }
            Surface(
                onClick = { onSelect(tab) },
                shape = AppShapes.ButtonPill,
                color = if (active) DfThemeColors.primaryContainer() else DfThemeColors.surface(),
                border = BorderStroke(
                    1.dp,
                    if (active) DfThemeColors.primary().copy(alpha = 0.3f)
                    else DfThemeColors.outlineSubtle(),
                ),
                shadowElevation = if (active) 1.dp else 0.dp,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        tabIcon,
                        contentDescription = null,
                        tint = if (active) DfThemeColors.primary() else DfThemeColors.textMuted(),
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        tab.label,
                        style = AppTypography.labelLarge,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        color = if (active) DfThemeColors.primary() else DfThemeColors.textSecondary(),
                        maxLines = 1,
                    )
                    counts[tab]?.takeIf { it > 0 }?.let { count ->
                        Surface(
                            shape = AppShapes.ButtonPill,
                            color = if (active) DfThemeColors.primary().copy(alpha = 0.12f)
                            else DfThemeColors.surfaceVariant(),
                        ) {
                            Text(
                                DateUtils.toPersianDigits(count.toString()),
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.dp),
                                style = AppTypography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (active) DfThemeColors.primary() else DfThemeColors.textMuted(),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AgencyAdvisor360WorkspaceBody(
    tab: Advisor360Tab,
    detail: AgencyAdvisorDetailPayload,
    workspace: AgencyAdvisorWorkspacePayload?,
    workspaceLoading: Boolean,
    workspaceError: String? = null,
    workspaceForbidden: Boolean = false,
    workspaceQuery: String,
    periodDays: Int,
    filingDatasetId: String?,
    onQueryChange: (String) -> Unit,
    onPeriodChange: (Int) -> Unit,
    onOpenDataset: (String) -> Unit,
    onBackFromDataset: () -> Unit,
    onLoadMore: () -> Unit,
    onRetryWorkspace: () -> Unit = {},
    onOpenContact: (Long) -> Unit = {},
    onOpenProperty: (Long) -> Unit = {},
    onOpenDeal: (Long) -> Unit = {},
    onOpenContract: (Long) -> Unit = {},
    onOpenListing: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(AppSpacing.cardGap)) {
        if (tab != Advisor360Tab.OVERVIEW && tab != Advisor360Tab.ACTIVITIES) {
            DfTextField(
                value = workspaceQuery,
                onValueChange = onQueryChange,
                label = "جستجو",
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (tab == Advisor360Tab.OVERVIEW) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                items(listOf(7, 30, 90)) { days ->
                    DfSoftChip(
                        text = when (days) {
                            7 -> "۷ روز"
                            90 -> "۹۰ روز"
                            else -> "۳۰ روز"
                        },
                        selected = periodDays == days,
                        onClick = { onPeriodChange(days) },
                    )
                }
            }
        }
        if (tab == Advisor360Tab.FILING && filingDatasetId != null) {
            DfSecondaryButton(text = "بازگشت به دیتاست‌ها", onClick = onBackFromDataset)
        }
        when {
            workspaceError != null && workspace == null -> DfEmptyState(
                title = if (workspaceForbidden) "دسترسی محدود" else "بارگذاری ناموفق",
                subtitle = workspaceError,
                variant = if (workspaceForbidden) DfEmptyVariant.Empty else DfEmptyVariant.Error,
                actionLabel = if (workspaceForbidden) null else "تلاش مجدد",
                onAction = if (workspaceForbidden) null else onRetryWorkspace,
            )
            workspaceLoading && workspace == null -> DfCardListSkeleton()
            !detail.canViewWorkspace -> DfEmptyState(
                title = "داده مشاور در دسترس نیست",
                subtitle = "برای مشاهده $AGENCY_ADVISOR_WORKSPACE_TITLE، رضایت‌نامه دیداری داده و اشتراک آژانس لازم است.",
                variant = DfEmptyVariant.Empty,
            )
            tab == Advisor360Tab.OVERVIEW -> {
                val overview = workspace?.overview
                if (overview != null) {
                    Advisor360OverviewPanel(overview = overview, performance = detail.performance)
                } else if (!workspaceLoading) {
                    DfEmptyState(title = "خلاصه‌ای نیست", subtitle = "", variant = DfEmptyVariant.Empty)
                }
            }
            tab == Advisor360Tab.FILING && filingDatasetId == null -> {
                val datasets = workspace?.datasets.orEmpty()
                if (datasets.isEmpty() && !workspaceLoading) {
                    DfEmptyState(title = "دیتاستی نیست", subtitle = "فایلینگ این مشاور خالی است.", variant = DfEmptyVariant.Empty)
                } else {
                    datasets.forEach { ds ->
                        Advisor360DatasetCard(dataset = ds, onClick = { onOpenDataset(ds.id) })
                    }
                }
            }
            tab == Advisor360Tab.FILING && filingDatasetId != null -> {
                val listings = workspace?.listings.orEmpty()
                when {
                    workspaceLoading -> DfCardListSkeleton()
                    listings.isEmpty() -> DfEmptyState(
                        title = "آگهی‌ای نیست",
                        subtitle = "در این دیتاست هنوز آگهی ثبت نشده.",
                        variant = DfEmptyVariant.Empty,
                    )
                    else -> listings.forEach { row ->
                        Advisor360ListingCard(
                            row = row,
                            onClick = {
                                val token = row.token.ifBlank { null }
                                if (token != null) onOpenListing(token)
                            },
                        )
                    }
                }
            }
            tab == Advisor360Tab.ACTIVITIES -> {
                val items = workspace?.items.orEmpty()
                if (items.isEmpty() && !workspaceLoading) {
                    DfEmptyState(title = "فعالیتی نیست", subtitle = "", variant = DfEmptyVariant.Empty)
                } else {
                    DfCard {
                        Column(Modifier.padding(AppSpacing.sm), verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                            items.forEach { act ->
                                TeamActivityTimelineRow(
                                    title = act.label.ifBlank { act.title },
                                    actorName = act.detail.ifBlank { act.title },
                                    timeLabel = act.createdAtDisplay.ifBlank { act.updatedAtDisplay },
                                )
                            }
                        }
                    }
                }
            }
            else -> {
                val items = workspace?.items.orEmpty()
                if (items.isEmpty() && !workspaceLoading) {
                    DfEmptyState(title = "موردی نیست", subtitle = "در این بخش داده‌ای ثبت نشده.", variant = DfEmptyVariant.Empty)
                } else {
                    items.forEach { item ->
                        when (tab) {
                            Advisor360Tab.CONTACTS -> Advisor360ContactCard(
                                item = item,
                                onClick = { if (item.id > 0) onOpenContact(item.id) },
                            )
                            Advisor360Tab.PROPERTIES -> Advisor360PropertyCard(
                                item = item,
                                onClick = { if (item.id > 0) onOpenProperty(item.id) },
                            )
                            Advisor360Tab.DEALS -> Advisor360DealCard(
                                item = item,
                                onClick = { if (item.id > 0) onOpenDeal(item.id) },
                            )
                            Advisor360Tab.CONTRACTS -> Advisor360ContractCard(
                                item = item,
                                onClick = { if (item.id > 0) onOpenContract(item.id) },
                            )
                            else -> Unit
                        }
                    }
                }
                if ((workspace?.page ?: 1) < (workspace?.numPages ?: 1)) {
                    DfSecondaryButton(text = "نمایش بیشتر", onClick = onLoadMore, modifier = Modifier.fillMaxWidth())
                }
            }
        }
    }
}

@Composable
private fun Advisor360OverviewPanel(
    overview: AgencyAdvisorOverviewDto,
    performance: ir.divarfiling.mobile.core.network.AgencyMemberPerformanceDto,
) {
    val periodLabel = DateUtils.toPersianDigits(overview.periodDays.toString())
    val accent = DfThemeColors.primary()
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
        Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs), modifier = Modifier.fillMaxWidth()) {
            Advisor360KpiTile("مخاطب", overview.contacts, DfIcons.Users, DfThemeColors.info(), Modifier.weight(1f))
            Advisor360KpiTile("فایل شخصی", overview.properties, DfIcons.Building, Color(0xFF0F766E), Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs), modifier = Modifier.fillMaxWidth()) {
            Advisor360KpiTile("فایلینگ", overview.datasets, DfIcons.Layers, accent, Modifier.weight(1f))
            Advisor360StatTile(
                label = "معامله فعال",
                value = DateUtils.toPersianDigits(overview.dealsActive.toString()),
                icon = DfIcons.Handshake,
                tint = DfThemeColors.warning(),
                modifier = Modifier.weight(1f),
            )
        }
        if (overview.lastActivityDisplay.isNotBlank()) {
            Text(
                "آخرین فعالیت: ${overview.lastActivityDisplay}",
                style = AppTypography.labelSmall,
                color = DfThemeColors.textMuted(),
            )
        }
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = AppShapes.Hero,
            color = DfThemeColors.surface(),
            border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
            shadowElevation = AppElevations.subtle,
        ) {
            Column(
                Modifier
                    .background(Brush.verticalGradient(listOf(accent.copy(alpha = 0.1f), Color.Transparent)))
                    .padding(AppSpacing.cardPadding),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.md),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("عملکرد $periodLabel روز", style = AppTypography.cardTitle, fontWeight = FontWeight.Bold)
                        Text(
                            "تماس و بازدید در بازه انتخاب‌شده",
                            style = AppTypography.labelSmall,
                            color = DfThemeColors.textMuted(),
                        )
                    }
                    DfBadge(
                        text = "${DateUtils.toPersianDigits(performance.scorePct.toString())}٪",
                        color = accent.copy(alpha = 0.14f),
                        textColor = accent,
                    )
                }
                LinearProgressIndicator(
                    progress = { performance.scorePct.coerceIn(0, 100) / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(AppShapes.CardSmall),
                    color = DfThemeColors.primary(),
                    trackColor = DfThemeColors.surfaceVariant(),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                ) {
                    Advisor360PerfMetric(
                        label = "تماس",
                        value = performance.calls,
                        icon = DfIcons.Phone,
                        modifier = Modifier.weight(1f),
                    )
                    Advisor360PerfMetric(
                        label = "بازدید",
                        value = performance.visits,
                        icon = DfIcons.MapPin,
                        modifier = Modifier.weight(1f),
                    )
                    Advisor360PerfMetric(
                        label = "معامله بسته",
                        value = performance.dealsClosed,
                        icon = DfIcons.Check,
                        modifier = Modifier.weight(1f),
                    )
                }
                performance.rank?.let { rank ->
                    Text(
                        "رتبه تیم: ${DateUtils.toPersianDigits(rank.toString())}",
                        style = AppTypography.labelSmall,
                        color = DfThemeColors.textSecondary(),
                    )
                }
            }
        }
    }
}

@Composable
private fun Advisor360PerfMetric(
    label: String,
    value: Int,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(AppShapes.CardSmall)
            .background(DfThemeColors.surfaceVariant().copy(alpha = 0.45f))
            .padding(horizontal = AppSpacing.sm, vertical = AppSpacing.xs),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(icon, contentDescription = null, tint = DfThemeColors.primary(), modifier = Modifier.size(16.dp))
        Text(
            DateUtils.toPersianDigits(value.toString()),
            style = AppTypography.cardTitle,
            fontWeight = FontWeight.Bold,
        )
        Text(label, style = AppTypography.labelSmall, color = DfThemeColors.textMuted())
    }
}

@Composable
private fun Advisor360KpiTile(
    label: String,
    metric: AgencyAdvisorPeriodMetricDto,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = AppShapes.CardSmall,
        color = DfThemeColors.surface(),
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
    ) {
        Column(
            modifier = Modifier
                .background(tint.copy(alpha = 0.08f))
                .padding(AppSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(AppShapes.CardSmall)
                        .background(tint.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(14.dp))
                }
                Text(label, style = AppTypography.labelSmall, color = DfThemeColors.textMuted())
            }
            Text(
                DateUtils.toPersianDigits(metric.total.toString()),
                style = AppTypography.sectionTitle,
                fontWeight = FontWeight.Bold,
            )
            Text(
                "+${DateUtils.toPersianDigits(metric.period.toString())} در بازه",
                style = AppTypography.labelSmall,
                color = tint,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun Advisor360StatTile(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color = DfThemeColors.info(),
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = AppShapes.CardSmall,
        color = DfThemeColors.surface(),
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
    ) {
        Column(
            modifier = Modifier
                .background(tint.copy(alpha = 0.08f))
                .padding(AppSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(AppShapes.CardSmall)
                        .background(tint.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(14.dp))
                }
                Text(label, style = AppTypography.labelSmall, color = DfThemeColors.textMuted())
            }
            Text(value, style = AppTypography.sectionTitle, fontWeight = FontWeight.Bold)
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgencyAdvisorManagementAction(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    enabled: Boolean = true,
    destructive: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val tint = if (destructive) DfThemeColors.error() else DfThemeColors.primary()
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fillMaxWidth(),
        shape = AppShapes.CardSmall,
        color = DfThemeColors.surface(),
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = AppSpacing.md, vertical = AppSpacing.sm),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = AppShapes.IconContainer,
                color = if (destructive) DfThemeColors.errorContainer() else DfThemeColors.primaryContainer(),
            ) {
                Box(modifier = Modifier.size(42.dp), contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(19.dp))
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    title,
                    style = AppTypography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = if (destructive) tint else DfThemeColors.textPrimary(),
                )
                Text(
                    subtitle,
                    style = AppTypography.labelSmall,
                    color = DfThemeColors.textSecondary(),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                DfIcons.ChevronLeft,
                contentDescription = null,
                tint = DfThemeColors.textMuted(),
                modifier = Modifier.size(17.dp),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgencyAdvisorRoleChoice(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    enabled: Boolean,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth(),
        shape = AppShapes.CardSmall,
        color = if (selected) DfThemeColors.primaryContainer() else DfThemeColors.surface(),
        border = BorderStroke(
            1.dp,
            if (selected) DfThemeColors.primary().copy(alpha = 0.38f)
            else DfThemeColors.outlineSubtle(),
        ),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = AppSpacing.md, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            Icon(
                if (selected) DfIcons.CircleCheck else DfIcons.User,
                contentDescription = null,
                tint = if (selected) DfThemeColors.primary() else DfThemeColors.textMuted(),
                modifier = Modifier.size(20.dp),
            )
            Text(
                title,
                style = AppTypography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = DfThemeColors.textPrimary(),
                modifier = Modifier.weight(1f),
            )
            if (selected) {
                Text(
                    "انتخاب‌شده",
                    style = AppTypography.labelSmall,
                    color = DfThemeColors.primary(),
                )
            }
        }
    }
}

@Composable
private fun Advisor360EntityIcon(icon: ImageVector, tint: Color) {
    Surface(
        shape = AppShapes.IconContainer,
        color = tint.copy(alpha = if (DfThemeColors.isDark()) 0.16f else 0.09f),
        modifier = Modifier.size(42.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Advisor360ContactCard(
    item: AgencyAdvisorWorkspaceItemDto,
    onClick: () -> Unit,
) {
    DfCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(AppSpacing.md),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TeamAvatar(name = item.name.ifBlank { "مخاطب" }, size = 44.dp)
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        item.name.ifBlank { "مخاطب بدون نام" },
                        style = AppTypography.cardTitle,
                        fontWeight = FontWeight.Bold,
                        color = DfThemeColors.textPrimary(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (item.phone.isNotBlank()) {
                        Text(
                            item.phone,
                            style = AppTypography.labelSmall.copy(textDirection = TextDirection.Ltr),
                            color = DfThemeColors.textSecondary(),
                            maxLines = 1,
                        )
                    }
                }
                Icon(DfIcons.ChevronLeft, contentDescription = null, tint = DfThemeColors.textMuted(), modifier = Modifier.size(18.dp))
            }
            if (item.status.isNotBlank() || item.nextFollowUpDisplay.isNotBlank()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                ) {
                    if (item.status.isNotBlank()) {
                        DfBadge(
                            text = item.status,
                            color = DfThemeColors.infoContainer(),
                            textColor = DfThemeColors.info(),
                        )
                    }
                    if (item.nextFollowUpDisplay.isNotBlank()) {
                        DfBadge(
                            text = "پیگیری ${item.nextFollowUpDisplay}",
                            color = DfThemeColors.warningContainer(),
                            textColor = DfThemeColors.warning(),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Advisor360PropertyCard(
    item: AgencyAdvisorWorkspaceItemDto,
    onClick: () -> Unit,
) {
    DfCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(AppSpacing.md),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Advisor360EntityIcon(DfIcons.Building, DfThemeColors.primary())
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        item.title.ifBlank { "فایل بدون عنوان" },
                        style = AppTypography.cardTitle,
                        fontWeight = FontWeight.Bold,
                        color = DfThemeColors.textPrimary(),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (item.region.isNotBlank()) {
                        Text(
                            item.region,
                            style = AppTypography.labelSmall,
                            color = DfThemeColors.textSecondary(),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Icon(DfIcons.ChevronLeft, contentDescription = null, tint = DfThemeColors.textMuted(), modifier = Modifier.size(18.dp))
            }
            if (item.dealMode.isNotBlank() || item.transactionStatus.isNotBlank()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                ) {
                    if (item.dealMode.isNotBlank()) {
                        DfBadge(
                            text = item.dealMode,
                            color = DfThemeColors.primaryContainer(),
                            textColor = DfThemeColors.primary(),
                        )
                    }
                    if (item.transactionStatus.isNotBlank()) {
                        DfBadge(
                            text = item.transactionStatus,
                            color = DfThemeColors.surfaceVariant(),
                            textColor = DfThemeColors.textSecondary(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Advisor360DealCard(
    item: AgencyAdvisorWorkspaceItemDto,
    onClick: () -> Unit,
) {
    DfCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(AppSpacing.md),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Advisor360EntityIcon(DfIcons.Handshake, DfThemeColors.primary())
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        item.title.ifBlank { "معامله بدون عنوان" },
                        style = AppTypography.cardTitle,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (item.stage.isNotBlank()) {
                        DfBadge(
                            text = item.stage,
                            color = DfThemeColors.primaryContainer(),
                            textColor = DfThemeColors.primary(),
                        )
                    }
                }
                Icon(DfIcons.ChevronLeft, contentDescription = null, tint = DfThemeColors.textMuted(), modifier = Modifier.size(18.dp))
            }
            if (item.customerName.isNotBlank()) {
                Text(
                    "مشتری: ${item.customerName}",
                    style = AppTypography.labelSmall,
                    color = DfThemeColors.textSecondary(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (item.propertyTitle.isNotBlank()) {
                Text(
                    "ملک: ${item.propertyTitle}",
                    style = AppTypography.labelSmall,
                    color = DfThemeColors.textSecondary(),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun Advisor360ContractCard(
    item: AgencyAdvisorWorkspaceItemDto,
    onClick: () -> Unit,
) {
    AgencyContractListCard(
        item = ir.divarfiling.mobile.core.network.AgencyContractListItemDto(
            id = item.id,
            title = item.title,
            internalNumber = item.internalNumber,
            statusLabel = item.status,
            contractTypeLabel = "قرارداد",
            dealTitle = item.dealTitle,
        ),
        onClick = onClick,
        compact = true,
    )
}

@Composable
private fun Advisor360DatasetCard(dataset: AgencyAdvisorWorkspaceDatasetDto, onClick: () -> Unit) {
    DfCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(AppSpacing.md),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Advisor360EntityIcon(DfIcons.Layers, DfThemeColors.primary())
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    dataset.name.ifBlank { "دیتاست" },
                    style = AppTypography.cardTitle,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    "${DateUtils.toPersianDigits(dataset.listingCount.toString())} آگهی",
                    style = AppTypography.labelSmall,
                    color = DfThemeColors.textMuted(),
                )
            }
            Icon(DfIcons.ChevronLeft, contentDescription = null, tint = DfThemeColors.textMuted(), modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun Advisor360ListingCard(
    row: AgencyAdvisorWorkspaceListingDto,
    onClick: () -> Unit,
) {
    DfCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(AppSpacing.md),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Advisor360EntityIcon(DfIcons.File, DfThemeColors.primary())
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    row.title.ifBlank { "آگهی" },
                    style = AppTypography.cardTitle,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (row.priceLabel.isNotBlank()) {
                    Text(
                        row.priceLabel,
                        style = AppTypography.labelLarge,
                        color = DfThemeColors.primary(),
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (row.district.isNotBlank()) {
                    Text(
                        row.district,
                        style = AppTypography.labelSmall,
                        color = DfThemeColors.textMuted(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Icon(DfIcons.ChevronLeft, contentDescription = null, tint = DfThemeColors.textMuted(), modifier = Modifier.size(18.dp))
        }
    }
}


/** Relative visual comparison of real member activity counts; not a conversion funnel. */
@Composable
fun AgencyAdvisorActivityMix(
    performance: ir.divarfiling.mobile.core.network.AgencyMemberPerformanceDto,
    modifier: Modifier = Modifier,
) {
    val metrics = listOf(
        Triple("مخاطب", performance.contacts.coerceAtLeast(0), DfIcons.Users),
        Triple("تماس", performance.calls.coerceAtLeast(0), DfIcons.Phone),
        Triple("بازدید", performance.visits.coerceAtLeast(0), DfIcons.MapPin),
        Triple("معامله بسته", performance.dealsClosed.coerceAtLeast(0), DfIcons.Handshake),
    )
    val maxValue = metrics.maxOf { it.second }.coerceAtLeast(1)
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = AppShapes.Hero,
        color = DfThemeColors.surface(),
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
    ) {
        Column(
            modifier = Modifier.padding(AppSpacing.md),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.md),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(DfIcons.BarChart, contentDescription = null,
                    tint = DfThemeColors.primary(), modifier = Modifier.size(24.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("الگوی فعالیت عضو", style = AppTypography.cardTitle,
                        color = DfThemeColors.textPrimary(), fontWeight = FontWeight.Bold)
                    Text("مقایسهٔ تعداد ثبت‌شده در گزارش عملکرد",
                        style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                }
            }
            metrics.forEachIndexed { index, metric ->
                val tint = when (index) {
                    0 -> DfThemeColors.info()
                    1 -> DfThemeColors.primary()
                    2 -> DfThemeColors.warning()
                    else -> DfThemeColors.success()
                }
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            Icon(metric.third, contentDescription = null,
                                tint = tint, modifier = Modifier.size(16.dp))
                            Text(metric.first, style = AppTypography.labelLarge,
                                color = DfThemeColors.textSecondary())
                        }
                        Text(DateUtils.toPersianDigits(metric.second.toString()),
                            style = AppTypography.labelLarge, fontWeight = FontWeight.Bold,
                            color = DfThemeColors.textPrimary())
                    }
                    LinearProgressIndicator(
                        progress = { (metric.second / maxValue.toFloat()).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(AppShapes.ButtonPill),
                        color = tint,
                        trackColor = DfThemeColors.surfaceVariant(),
                    )
                }
            }
            Text("طول میله‌ها نسبی است و به معنای نرخ تبدیل نیست.",
                style = AppTypography.labelSmall, color = DfThemeColors.textMuted())
        }
    }
}

@Composable
fun AgencyAdvisorRecentActivityPanel(
    activities: List<ir.divarfiling.mobile.core.network.AgencyActivityDto>,
    modifier: Modifier = Modifier,
) {
    if (activities.isEmpty()) return
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = AppShapes.Hero,
        color = DfThemeColors.surface(),
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(AppSpacing.md),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                Icon(DfIcons.Clock, contentDescription = null,
                    tint = DfThemeColors.primary(), modifier = Modifier.size(20.dp))
                Text("آخرین رویدادهای عضو", style = AppTypography.cardTitle,
                    fontWeight = FontWeight.Bold, color = DfThemeColors.textPrimary())
            }
            Text("آخرین فعالیت‌های ثبت‌شده در گزارش آژانس",
                style = AppTypography.labelSmall, color = DfThemeColors.textMuted())
            activities.take(4).forEachIndexed { index, event ->
                TeamActivityTimelineRow(
                    title = event.title.ifBlank { event.eventLabel.ifBlank { "فعالیت آژانس" } },
                    actorName = event.actorName,
                    timeLabel = event.createdAt.takeIf { it.isNotBlank() }
                        ?.let(DateUtils::formatRelativeFa).orEmpty(),
                    eventType = event.eventType,
                    isLast = index == activities.take(4).lastIndex,
                )
            }
        }
    }
}
