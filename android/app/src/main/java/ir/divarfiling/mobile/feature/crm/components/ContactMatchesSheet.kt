package ir.divarfiling.mobile.feature.crm.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.heightIn
import ir.divarfiling.mobile.core.design.components.DfListingImage
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.Canvas
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfAdaptiveKpiRow
import ir.divarfiling.mobile.core.design.FormatUtils
import ir.divarfiling.mobile.core.design.components.DfEmptyState
import ir.divarfiling.mobile.core.design.components.DfEmptyVariant
import ir.divarfiling.mobile.core.design.components.DfGlassTextButton
import ir.divarfiling.mobile.core.design.components.DfModalBottomSheet
import ir.divarfiling.mobile.core.design.components.DfPrimaryButton
import ir.divarfiling.mobile.core.design.components.DfSecondaryButton
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold
import ir.divarfiling.mobile.core.design.components.DfTextField
import ir.divarfiling.mobile.core.network.ContactMatchGroupDto
import ir.divarfiling.mobile.core.network.ContactMatchesData
import ir.divarfiling.mobile.core.network.MessageTemplateDto
import ir.divarfiling.mobile.core.network.PropertyMatchDto
import androidx.compose.ui.platform.LocalConfiguration
import ir.divarfiling.mobile.core.design.components.DfSheetHeader
import androidx.compose.ui.res.painterResource
import ir.divarfiling.mobile.feature.crm.ContactShareChannel
import ir.divarfiling.mobile.feature.crm.ContactSocialShare
import ir.divarfiling.mobile.feature.crm.contactMatchSelectionKey
import ir.divarfiling.mobile.feature.crm.loadedCrmMatchCount
import ir.divarfiling.mobile.feature.crm.loadedDivarMatchCount
import ir.divarfiling.mobile.feature.crm.resolveContactCrmHasMore
import ir.divarfiling.mobile.feature.crm.resolveContactDivarHasMore
import ir.divarfiling.mobile.feature.crm.totalCrmMatchCount
import ir.divarfiling.mobile.feature.crm.totalDivarMatchCount

private enum class MatchFilter(val label: String) {
    ALL("همه"),
    CRM("شخصی"),
    DIVAR("دیوار"),
    TOP("برتر"),
    DIVAR_ACTIVE("موجود در دیوار"),
    DIVAR_REMOVED("حذف‌شده از دیوار"),
}

private const val TOP_SCORE_THRESHOLD = 70

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactMatchesSheet(
    visible: Boolean,
    matches: ContactMatchesData?,
    isLoading: Boolean,
    isLoadingMoreCrm: Boolean,
    isLoadingMoreDivar: Boolean,
    paginationError: String?,
    selectionSessionId: Long,
    isSubmitting: Boolean,
    contactPhone: String?,
    activeChannels: List<String> = emptyList(),
    socialLinks: Map<String, String> = emptyMap(),
    note: String,
    templates: List<MessageTemplateDto>,
    templatesLoading: Boolean,
    showTemplatePicker: Boolean,
    onNoteChange: (String) -> Unit,
    onToggleTemplatePicker: (Boolean) -> Unit,
    onApplyTemplate: (MessageTemplateDto) -> Unit,
    onDismiss: () -> Unit,
    onLoadMoreCrm: () -> Unit,
    onLoadMoreDivar: () -> Unit,
    onRetryPagination: () -> Unit,
    onSuggest: (List<PropertyMatchDto>, shareChannel: String?) -> Unit,
    onDismissMatch: (PropertyMatchDto) -> Unit,
    onExportAll: (() -> Unit)? = null,
    isExporting: Boolean = false,
    onOpenMatch: (PropertyMatchDto) -> Unit = {},
) {
    if (!visible) return

    val groups = remember(matches) { matches?.matchGroups.orEmpty() }
    val allMatches = remember(matches, groups) {
        if (groups.isNotEmpty()) {
            groups.flatMap { it.crmMatches + it.divarMatches }
        } else {
            matches?.crmMatches.orEmpty() + matches?.divarMatches.orEmpty()
        }.distinctBy(::contactMatchSelectionKey).sortedByDescending { it.score }
    }
    var pendingDismiss by remember(selectionSessionId) { mutableStateOf<PropertyMatchDto?>(null) }
    pendingDismiss?.let { match ->
        AlertDialog(
            onDismissRequest = { pendingDismiss = null },
            title = { Text("رد ملک توسط مشتری") },
            text = { Text("این فایل دیگر برای این مخاطب پیشنهاد نمی‌شود؛ برای سایر مخاطبان همچنان در دسترس خواهد بود.") },
            confirmButton = { TextButton(enabled = !isSubmitting, onClick = { pendingDismiss = null; onDismissMatch(match) }) { Text("ثبت رد ملک") } },
            dismissButton = { TextButton(onClick = { pendingDismiss = null }) { Text("انصراف") } },
        )
    }
    var selected by remember(selectionSessionId) { mutableStateOf(emptySet<String>()) }
    LaunchedEffect(allMatches) {
        selected = selected.intersect(allMatches.map(::contactMatchSelectionKey).toSet())
    }
    var activeFilter by remember(selectionSessionId) { mutableStateOf(MatchFilter.ALL) }
    var unavailableImages by remember(selectionSessionId) { mutableStateOf(emptySet<String>()) }
    fun hasUsableImage(match: PropertyMatchDto): Boolean =
        !match.image.isNullOrBlank() || !match.thumbnailUrl.isNullOrBlank() ||
            !match.imageUrl.isNullOrBlank() || match.images.any { it.isNotBlank() }
    fun imageAvailable(match: PropertyMatchDto): Boolean =
        hasUsableImage(match) && contactMatchSelectionKey(match) !in unavailableImages
    var searchQuery by remember(selectionSessionId) { mutableStateOf("") }
    var messageExpanded by remember { mutableStateOf(false) }
    var shareExpanded by remember(selectionSessionId) { mutableStateOf(true) }
    var toolsExpanded by remember(selectionSessionId) { mutableStateOf(false) }

    val crmTotalCount = remember(matches) { matches?.let { totalCrmMatchCount(it) } ?: 0 }
    val divarTotalCount = remember(matches) { matches?.let { totalDivarMatchCount(it) } ?: 0 }
    val loadedCrmCount = remember(matches) { matches?.let { loadedCrmMatchCount(it) } ?: 0 }
    val loadedDivarCount = remember(matches) { matches?.let { loadedDivarMatchCount(it) } ?: 0 }
    val crmHasMore = remember(matches) { matches?.let { resolveContactCrmHasMore(it) } ?: false }
    val divarHasMore = remember(matches) { matches?.let { resolveContactDivarHasMore(it) } ?: false }
    val serverTotalCount = remember(crmTotalCount, divarTotalCount, matches) {
        matches?.totalCount?.takeIf { it > 0 } ?: (crmTotalCount + divarTotalCount)
    }

    val filteredMatches = remember(allMatches, activeFilter, searchQuery, unavailableImages) {
        val bySource = when (activeFilter) {
            MatchFilter.ALL -> allMatches
            MatchFilter.CRM -> allMatches.filter { it.source == "crm" }
            MatchFilter.DIVAR -> allMatches.filter { it.source == "divar" }
            MatchFilter.TOP -> allMatches.filter { it.score >= TOP_SCORE_THRESHOLD }
            MatchFilter.DIVAR_ACTIVE -> allMatches.filter { it.source == "divar" && imageAvailable(it) }
            MatchFilter.DIVAR_REMOVED -> allMatches.filter { it.source == "divar" && !imageAvailable(it) }
        }
        val query = searchQuery.trim()
        if (query.isBlank()) bySource else bySource.filter { match ->
            listOfNotNull(match.title, match.neighborhood, match.city, match.propertyType,
                match.matchIntent, match.intentLabel, match.priceLabel, match.token)
                .any { it.contains(query, ignoreCase = true) }
        }
    }

    val selectedCount = selected.size
    val allSelected = filteredMatches.isNotEmpty() && filteredMatches.all {
        contactMatchSelectionKey(it) in selected
    }
    val canSubmit = selectedCount > 0 && !isSubmitting && !isLoading && matches?.eligible == true
    val topMatches = remember(filteredMatches) { filteredMatches.take(3) }

    val shareChannels = remember(contactPhone, activeChannels, socialLinks) {
        ContactSocialShare.resolveMessagingChannels(contactPhone, activeChannels, socialLinks)
    }

    DfModalBottomSheet(onDismissRequest = { if (!isSubmitting) onDismiss() },
        dismissOnScrimOrSwipe = !isSubmitting) {
        // The sheet may receive unbounded height constraints. The result viewport
        // needs an explicit non-zero height; weight and heightIn(max) can collapse
        // or be measured inconsistently, leaving the header as the only visible item.
        Column(
            modifier = Modifier.fillMaxWidth().height((LocalConfiguration.current.screenHeightDp * 0.84f).dp),
        ) {
            DfSheetHeader(
                title = "فایل‌های پیشنهادی",
                compact = true,
                headerAction = { CrmContextHelp("فایل‌های پیشنهادی", listOf(
                    "پیشنهادها از کجا می‌آیند؟" to "ملک‌های املاک من و فایلینگ دیوار با نیازهای ثبت‌شده مخاطب مقایسه می‌شوند.",
                    "انتخاب فایل" to "با فیلتر منبع و درصد تطبیق، فایل‌ها را بررسی کنید. جستجو روی نتایج بارگذاری‌شده انجام می‌شود.",
                    "ثبت و ارسال" to "فایل‌های مناسب را انتخاب کنید و پیشنهاد را ثبت یا از مسیر پیام‌رسان ارسال کنید.",
                    "نتایج نامناسب" to "اگر مشتری ملکی را رد کرده است، رد ملک را ثبت کنید تا برای همین مخاطب دوباره پیشنهاد نشود."
                )) },
                subtitle = if (isLoading) null else "${DateUtils.toPersianDigits(serverTotalCount.toString())} پیشنهاد · بهترین تطبیق ${DateUtils.toPersianDigits((allMatches.maxOfOrNull { it.score } ?: 0).toString())}٪",
                onClose = if (isSubmitting) null else onDismiss,
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = AppSpacing.md, vertical = AppSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
            // Render loading, empty and populated states in the same fixed viewport.
            when {
                    isLoading -> MatchLoadingState()
                matches?.eligible == false -> {
                    DfEmptyState(
                        title = "تطبیق فعال نیست",
                        subtitle = matches.message ?: "برای این نوع مخاطب پیشنهاد هوشمند در دسترس نیست.",
                        variant = DfEmptyVariant.Locked,
                    )
                }
                allMatches.isEmpty() && !crmHasMore && !divarHasMore -> {
                    DfEmptyState(
                        title = "ملک مناسبی پیدا نشد",
                        subtitle = if (matches?.divarLocked == true) {
                            "ملک مناسبی در املاک من پیدا نشد. برای تطبیق فایلینگ دیوار به لایسنس نیاز است."
                        } else {
                            "بودجه، محله یا متراژ مخاطب را تکمیل کنید تا پیشنهادهای دقیق‌تری ببینید."
                        },
                        variant = if (matches?.divarLocked == true) {
                            DfEmptyVariant.Locked
                        } else {
                            DfEmptyVariant.NoResults
                        },
                    )
                }
                else -> {
                    if (onExportAll != null) {
                        DfGlassTextButton(
                            text = if (isExporting) "در حال دریافت…" else "خروجی اکسل همه پیشنهادها",
                            onClick = { if (!isExporting) onExportAll() },
                            compact = true,
                        )
                    }
                    MatchFilterBar(
                        activeFilter = activeFilter,
                        crmCount = crmTotalCount,
                        divarCount = divarTotalCount,
                        topCount = allMatches.count { it.score >= TOP_SCORE_THRESHOLD },
                        activeDivarCount = allMatches.count { it.source == "divar" && imageAvailable(it) },
                        removedDivarCount = allMatches.count { it.source == "divar" && !imageAvailable(it) },
                        onFilterChange = { activeFilter = it },
                    )
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            "${DateUtils.toPersianDigits(filteredMatches.size.toString())} فایل قابل مشاهده",
                            style = AppTypography.labelSmall, color = DfThemeColors.textSecondary(),
                            modifier = Modifier.weight(1f),
                        )
                        DfGlassTextButton(text = if (toolsExpanded) "بستن ابزارها" else if (searchQuery.isNotBlank()) "جستجو (فعال)" else "جستجو و انتخاب",
                            onClick = { toolsExpanded = !toolsExpanded }, compact = true)
                    }
                    if (toolsExpanded) {
                        DfTextField(value = searchQuery, onValueChange = { searchQuery = it },
                            placeholder = "عنوان، محله، شهر یا نوع ملک", label = "جستجو در پیشنهادها")
                        MatchSelectionToolbar(
                            selectedCount = selectedCount, allSelected = allSelected,
                            isSubmitting = isSubmitting, hasResults = filteredMatches.isNotEmpty(),
                            onSelectTop = { selected = selected + topMatches.map { contactMatchSelectionKey(it) } },
                            onToggleSelectAll = {
                                val keys = filteredMatches.map { contactMatchSelectionKey(it) }.toSet()
                                selected = if (allSelected) selected - keys else selected + keys
                            },
                        )
                    }
                    if (matches?.divarLocked == true && allMatches.none { it.source == "divar" }) {
                        DivarLockedBanner()
                    }
                    if (filteredMatches.isEmpty()) {
                        DfEmptyState(
                            title = if (searchQuery.isNotBlank()) "نتیجه‌ای برای جستجوی شما نیست" else "در این فیلتر نتیجه‌ای نیست",
                            subtitle = if (crmHasMore || divarHasMore) "برای بررسی فایل‌های بیشتر، نتایج بعدی را دریافت کنید." else "عبارت جستجو یا فیلتر دیگری را امتحان کنید.",
                            variant = DfEmptyVariant.NoResults,
                        )
                        ContactMatchPaginationSection(activeFilter, crmHasMore, divarHasMore, isLoadingMoreCrm, isLoadingMoreDivar, paginationError, onLoadMoreCrm, onLoadMoreDivar, onRetryPagination)
                    } else if (groups.isNotEmpty() && activeFilter == MatchFilter.ALL && searchQuery.isBlank()) {
                        groups.forEach { group ->
                            val groupMatches = (group.crmMatches + group.divarMatches)
                                .sortedByDescending { it.score }
                            if (groupMatches.isEmpty()) return@forEach
                            MatchGroupHeader(group = group, count = groupMatches.size)
                            groupMatches.forEach { match ->
                                SmartMatchCard(
                                    match = match,
                                    onReject = { pendingDismiss = match },
                                    onOpen = { onOpenMatch(match) },
                                onImageUnavailable = { unavailableImages = unavailableImages + contactMatchSelectionKey(match) },
                                    onImageUnavailable = { unavailableImages = unavailableImages + contactMatchSelectionKey(match) },
                                    rejectEnabled = !isSubmitting,
                                    selected = contactMatchSelectionKey(match) in selected,
                                    onToggle = {
                                        if (!isSubmitting) {
                                        val key = contactMatchSelectionKey(match)
                                        selected = if (key in selected) selected - key else selected + key
                                        }
                                    },
                                )
                            }
                        }
                        ContactMatchPaginationSection(
                            activeFilter = activeFilter,
                            crmHasMore = crmHasMore,
                            divarHasMore = divarHasMore,
                            isLoadingMoreCrm = isLoadingMoreCrm,
                            isLoadingMoreDivar = isLoadingMoreDivar,
                            paginationError = paginationError,
                            onLoadMoreCrm = onLoadMoreCrm,
                            onLoadMoreDivar = onLoadMoreDivar,
                            onRetryPagination = onRetryPagination,
                        )
                    } else {
                        filteredMatches.forEach { match ->
                            SmartMatchCard(
                                match = match,
                                onReject = { pendingDismiss = match },
                                    onOpen = { onOpenMatch(match) },
                                onImageUnavailable = { unavailableImages = unavailableImages + contactMatchSelectionKey(match) },
                                    onImageUnavailable = { unavailableImages = unavailableImages + contactMatchSelectionKey(match) },
                                rejectEnabled = !isSubmitting,
                                selected = contactMatchSelectionKey(match) in selected,
                                onToggle = {
                                    val key = contactMatchSelectionKey(match)
                                    selected = if (key in selected) selected - key else selected + key
                                },
                            )
                        }
                        ContactMatchPaginationSection(
                            activeFilter = activeFilter,
                            crmHasMore = crmHasMore,
                            divarHasMore = divarHasMore,
                            isLoadingMoreCrm = isLoadingMoreCrm,
                            isLoadingMoreDivar = isLoadingMoreDivar,
                            paginationError = paginationError,
                            onLoadMoreCrm = onLoadMoreCrm,
                            onLoadMoreDivar = onLoadMoreDivar,
                            onRetryPagination = onRetryPagination,
                        )
                    }

                    MatchMessageSection(
                        expanded = messageExpanded,
                        note = note,
                        templates = templates,
                        templatesLoading = templatesLoading,
                        showTemplatePicker = showTemplatePicker,
                        isSubmitting = isSubmitting,
                        selectedCount = selectedCount,
                        onNoteChange = onNoteChange,
                        onToggleExpanded = { messageExpanded = !messageExpanded },
                        onToggleTemplatePicker = onToggleTemplatePicker,
                        onApplyTemplate = onApplyTemplate,
                    )
                }
            }
            } // End the bounded, scrollable results Column before the footer.
            if (!isLoading && matches?.eligible != false && allMatches.isNotEmpty()) {
                MatchSuggestFooter(
                    selectedCount = selectedCount,
                    totalCount = allMatches.size,
                    canSubmit = canSubmit,
                    isSubmitting = isSubmitting,
                    shareChannels = shareChannels,
                    shareExpanded = shareExpanded,
                    onToggleShareExpanded = { shareExpanded = !shareExpanded },
                    onSuggest = {
                        onSuggest(allMatches.filter { contactMatchSelectionKey(it) in selected }, null)
                    },
                    onSuggestViaChannel = { channel ->
                        onSuggest(allMatches.filter { contactMatchSelectionKey(it) in selected }, channel)
                    },
                )
            }
        }
    }
}

@Composable
private fun MatchLoadingState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = AppSpacing.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AppSpacing.md),
    ) {
        CircularProgressIndicator(color = DfThemeColors.primary(), strokeWidth = 3.dp)
        Text(
            "در حال تحلیل بودجه، محله و نیاز مخاطب…",
            style = AppTypography.bodyDescription,
            color = DfThemeColors.textSecondary(),
            fontWeight = FontWeight.Medium,
        )
        Text(
            "چند لحظه — بهترین فایل‌ها انتخاب می‌شوند",
            style = AppTypography.labelSmall,
            color = DfThemeColors.textMuted(),
        )
    }
}

@Composable
private fun DivarLockedBanner() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = AppShapes.CardSmall,
        color = DfThemeColors.warningContainer().copy(alpha = 0.85f),
        border = BorderStroke(1.dp, DfThemeColors.warning().copy(alpha = 0.35f)),
    ) {
        Row(
            modifier = Modifier.padding(AppSpacing.sm),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(DfIcons.Lock, contentDescription = null, tint = DfThemeColors.warning(), modifier = Modifier.size(18.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "فایلینگ دیوار قفل است",
                    style = AppTypography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = DfThemeColors.onWarning(),
                )
                Text(
                    "با ارتقای لایسنس، آگهی‌های دیوار هم در پیشنهادها نمایش داده می‌شوند.",
                    style = AppTypography.labelSmall,
                    color = DfThemeColors.textSecondary(),
                )
            }
        }
    }
}

@Composable
private fun MatchFilterBar(
    activeFilter: MatchFilter,
    crmCount: Int,
    divarCount: Int,
    topCount: Int,
    activeDivarCount: Int,
    removedDivarCount: Int,
    onFilterChange: (MatchFilter) -> Unit,
) {
    val scroll = rememberScrollState()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(scroll),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        MatchFilterChip(
            label = MatchFilter.ALL.label,
            count = crmCount + divarCount,
            selected = activeFilter == MatchFilter.ALL,
            accent = DfThemeColors.primary(),
            onClick = { onFilterChange(MatchFilter.ALL) },
        )
        if (crmCount > 0) {
            MatchFilterChip(
                label = MatchFilter.CRM.label,
                count = crmCount,
                selected = activeFilter == MatchFilter.CRM,
                accent = DfThemeColors.primary(),
                onClick = { onFilterChange(MatchFilter.CRM) },
            )
        }
        if (divarCount > 0) {
            MatchFilterChip(
                label = MatchFilter.DIVAR.label,
                count = divarCount,
                selected = activeFilter == MatchFilter.DIVAR,
                accent = DfThemeColors.error(),
                onClick = { onFilterChange(MatchFilter.DIVAR) },
            )
        }
        if (divarCount > 0) {
            MatchFilterChip(
                label = MatchFilter.DIVAR_ACTIVE.label,
                count = activeDivarCount,
                selected = activeFilter == MatchFilter.DIVAR_ACTIVE,
                accent = DfThemeColors.success(),
                onClick = { onFilterChange(MatchFilter.DIVAR_ACTIVE) },
            )
        }
        if (divarCount > 0) {
            MatchFilterChip(
                label = MatchFilter.DIVAR_REMOVED.label,
                count = removedDivarCount,
                selected = activeFilter == MatchFilter.DIVAR_REMOVED,
                accent = DfThemeColors.warning(),
                onClick = { onFilterChange(MatchFilter.DIVAR_REMOVED) },
            )
        }
        if (topCount > 0) {
            MatchFilterChip(
                label = MatchFilter.TOP.label,
                count = topCount,
                selected = activeFilter == MatchFilter.TOP,
                accent = DfThemeColors.success(),
                onClick = { onFilterChange(MatchFilter.TOP) },
            )
        }
    }
}

@Composable
private fun MatchFilterChip(
    label: String,
    count: Int,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = AppShapes.Chip,
        color = if (selected) accent.copy(alpha = .13f) else DfThemeColors.surfaceVariant(),
        border = BorderStroke(
            1.dp,
            if (selected) accent.copy(alpha = 0.32f) else DfThemeColors.outline().copy(alpha = 0.16f),
        ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                label,
                style = AppTypography.labelSmall,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) accent else DfThemeColors.textSecondary(),
            )
            Surface(shape = CircleShape, color = DfThemeColors.surface()) {
                Text(
                    DateUtils.toPersianDigits(count.toString()),
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    style = AppTypography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = DfThemeColors.textPrimary(),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MatchSelectionToolbar(
    selectedCount: Int,
    allSelected: Boolean,
    isSubmitting: Boolean,
    hasResults: Boolean,
    onSelectTop: () -> Unit,
    onToggleSelectAll: () -> Unit,
) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.xxs),
    ) {
        Surface(
            onClick = onSelectTop,
            enabled = !isSubmitting && hasResults,
            shape = AppShapes.Chip,
            color = DfThemeColors.surfaceVariant().copy(alpha = 0.45f),
            border = BorderStroke(0.7.dp, DfThemeColors.outlineSubtle().copy(alpha = 0.45f)),
        ) {
            Text("انتخاب ۳ برتر", modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                style = AppTypography.labelSmall, fontWeight = FontWeight.SemiBold,
                color = DfThemeColors.textPrimary())
        }
        Surface(
            onClick = onToggleSelectAll,
            enabled = !isSubmitting && hasResults,
            shape = AppShapes.Chip,
            color = if (allSelected) DfThemeColors.primaryContainer() else DfThemeColors.surfaceVariant().copy(alpha = 0.45f),
            border = BorderStroke(0.7.dp, DfThemeColors.outlineSubtle().copy(alpha = 0.45f)),
        ) {
            Text(if (allSelected) "لغو انتخاب همه" else "انتخاب همه",
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                style = AppTypography.labelSmall, fontWeight = FontWeight.SemiBold,
                color = if (allSelected) DfThemeColors.primary() else DfThemeColors.textPrimary())
        }
        if (selectedCount > 0) {
            Text("${DateUtils.toPersianDigits(selectedCount.toString())} انتخاب",
                style = AppTypography.labelSmall, color = DfThemeColors.primary(),
                maxLines = 2)
        }
    }
}

@Composable
private fun MatchSuggestFooter(
    selectedCount: Int,
    totalCount: Int,
    canSubmit: Boolean,
    isSubmitting: Boolean,
    shareChannels: List<ContactShareChannel>,
    shareExpanded: Boolean,
    onToggleShareExpanded: () -> Unit,
    onSuggest: () -> Unit,
    onSuggestViaChannel: (String) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = DfThemeColors.surface(),
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle().copy(alpha = 0.65f)),
        shape = AppShapes.CardSmall,
    ) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween) {
            Text(if (selectedCount > 0) "${DateUtils.toPersianDigits(selectedCount.toString())} فایل انتخاب‌شده" else "برای انتخاب، روی کارت بزنید",
                style = AppTypography.labelSmall, fontWeight = FontWeight.Bold,
                color = DfThemeColors.textPrimary(), modifier = Modifier.weight(1f))
            Text("${DateUtils.toPersianDigits(totalCount.toString())} بارگذاری‌شده",
                style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
        }

        if (shareChannels.isEmpty() || selectedCount == 0) {
            DfPrimaryButton(
                text = if (selectedCount > 0) "ثبت ${DateUtils.toPersianDigits(selectedCount.toString())} پیشنهاد" else "انتخاب فایل",
                onClick = onSuggest,
                enabled = canSubmit,
                loading = isSubmitting,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (shareChannels.isNotEmpty() && selectedCount > 0) {
            Surface(
                onClick = onToggleShareExpanded,
                enabled = canSubmit,
                shape = AppShapes.CardSmall,
                color = DfThemeColors.primaryContainer().copy(alpha = 0.5f),
                border = BorderStroke(1.dp, DfThemeColors.primary().copy(alpha = 0.5f)),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("ثبت و ارسال ${DateUtils.toPersianDigits(selectedCount.toString())} پیشنهاد", style = AppTypography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = if (canSubmit) DfThemeColors.primary() else DfThemeColors.textMuted())
                    Icon(if (shareExpanded) DfIcons.ChevronUp else DfIcons.ChevronDown,
                        contentDescription = null, tint = DfThemeColors.textMuted(),
                        modifier = Modifier.size(16.dp))
                }
            }
            AnimatedVisibility(
                visible = shareExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut(),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    shareChannels.forEach { channel ->
                        MatchSocialShareButton(channel = channel, enabled = canSubmit,
                            onClick = { onSuggestViaChannel(channel.key) })
                    }
                }
            }
        }
    }
    }
}


@Composable
private fun MatchSocialShareButton(
    channel: ContactShareChannel,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Surface(
            onClick = onClick,
            enabled = enabled,
            shape = CircleShape,
            color = channel.accent.copy(alpha = if (enabled) 0.14f else 0.07f),
            border = BorderStroke(0.5.dp, channel.accent.copy(alpha = if (enabled) 0.35f else 0.18f)),
            modifier = Modifier.size(52.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                when {
                    channel.iconRes != null -> {
                        Icon(
                            painter = painterResource(channel.iconRes),
                            contentDescription = channel.label,
                            tint = Color.Unspecified,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                    channel.emoji != null -> {
                        Text(channel.emoji, style = AppTypography.sectionTitle)
                    }
                    channel.vectorIcon != null -> {
                        Icon(
                            channel.vectorIcon,
                            contentDescription = channel.label,
                            tint = channel.accent,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }
        }
        Text(
            channel.label,
            style = AppTypography.labelSmall,
            color = if (enabled) DfThemeColors.textSecondary() else DfThemeColors.textMuted(),
            maxLines = 1,
        )
    }
}

@Composable
private fun MatchInsightHero(
    serverTotal: Int,
    crmTotal: Int,
    divarTotal: Int,
    topScore: Int,
    selectedCount: Int,
    isBuilder: Boolean,
) {
    val primary = DfThemeColors.primary()
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = AppShapes.CardSmall,
        color = DfThemeColors.surfaceVariant().copy(alpha = 0.35f),
        border = BorderStroke(0.7.dp, DfThemeColors.outlineSubtle().copy(alpha = 0.45f)),
        shadowElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Icon(DfIcons.Sparkles, contentDescription = null, tint = primary, modifier = Modifier.size(18.dp))
                Text(if (isBuilder) "پیشنهادهای سازنده" else "تحلیل هوشمند",
                    modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                    style = AppTypography.labelLarge, fontWeight = FontWeight.SemiBold,
                    color = DfThemeColors.textPrimary())
                Text("${DateUtils.toPersianDigits(serverTotal.toString())} فایل",
                    style = AppTypography.cardTitle, fontWeight = FontWeight.Bold, color = primary)
            }
            DfAdaptiveKpiRow {
                MatchInsightMetric("شخصی", crmTotal, primary, Modifier.weight(1f))
                MatchInsightMetric("دیوار", divarTotal, DfThemeColors.info(), Modifier.weight(1f))
                MatchInsightMetric("بهترین", topScore, scoreAccent(topScore), Modifier.weight(1f), suffix = "٪")
            }
        }
    }
}

@Composable
private fun MatchInsightMetric(
    label: String,
    value: Int,
    accent: Color,
    modifier: Modifier = Modifier,
    suffix: String = "",
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Box(modifier = Modifier.size(5.dp).clip(CircleShape).background(accent))
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                DateUtils.toPersianDigits(value.toString()) + suffix,
                style = AppTypography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = DfThemeColors.textPrimary(),
            )
            Text(label, style = AppTypography.labelSmall, color = DfThemeColors.textSecondary(), maxLines = 2)
        }
    }
}

@Composable
private fun MatchGroupHeader(group: ContactMatchGroupDto, count: Int) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = AppSpacing.sm),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        ) {
            Box(
                modifier = Modifier
                    .size(4.dp, 18.dp)
                    .clip(AppShapes.Chip)
                    .background(DfThemeColors.primary()),
            )
            Text(
                group.title.ifBlank { "گروه تطبیق" },
                style = AppTypography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = DfThemeColors.textPrimary(),
                modifier = Modifier.weight(1f),
            )
            Surface(shape = AppShapes.Chip, color = DfThemeColors.primaryContainer()) {
                Text(
                    DateUtils.toPersianDigits(count.toString()),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    style = AppTypography.labelSmall,
                    color = DfThemeColors.primary(),
                    fontWeight = FontWeight.Bold,
                )
            }
        }
        group.hint?.takeIf { it.isNotBlank() }?.let {
            Text(
                it,
                style = AppTypography.labelSmall,
                color = DfThemeColors.textSecondary(),
                modifier = Modifier.padding(start = 12.dp),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SmartMatchCard(
    match: PropertyMatchDto,
    selected: Boolean,
    onToggle: () -> Unit,
    onReject: () -> Unit,
    rejectEnabled: Boolean,
    onOpen: () -> Unit,
    onImageUnavailable: () -> Unit = {},
) {
    var showWhy by remember(match) { mutableStateOf(false) }
    val primary = DfThemeColors.primary()
    val scoreColor = if (match.score > 0) scoreAccent(match.score) else DfThemeColors.textMuted()
    val isCrm = match.source == "crm"
    val location = listOfNotNull(
        match.neighborhood?.takeIf { it.isNotBlank() },
        match.city?.takeIf { it.isNotBlank() },
    ).joinToString("، ")

    Surface(
        onClick = onToggle,
        enabled = rejectEnabled,
        modifier = Modifier.fillMaxWidth(),
        shape = AppShapes.Card,
        color = if (selected) androidx.compose.ui.graphics.lerp(DfThemeColors.surface(), DfThemeColors.primaryContainer(), 0.42f) else DfThemeColors.surface(),
        border = BorderStroke(1.dp, if (selected) primary else DfThemeColors.outlineSubtle()),
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(11.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            match.title.orEmpty().ifBlank { "بدون عنوان" },
                            style = AppTypography.cardTitle,
                            fontWeight = FontWeight.Bold,
                            color = DfThemeColors.textPrimary(),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        SelectionMark(selected)
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SourceBadge(isCrm)
                        matchIntentChip(match)
                        if (!isCrm) {
                            val status = match.sourceHealth?.status ?: match.sourceStatus
                            val label = when (status) {
                                "active" -> "موجود در دیوار"
                                "suspected", "not_found" -> "احتمالاً حذف‌شده"
                                "inactive_confirmed" -> "حذف‌شده"
                                "temporary_error" -> "بررسی ناموفق"
                                else -> "بررسی‌نشده"
                            }
                            Text(label, style = AppTypography.meta,
                                color = if (status == "active") DfThemeColors.success()
                                    else DfThemeColors.textSecondary(), maxLines = 1)
                        }
                    }
                    if (location.isNotBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(DfIcons.MapPin, contentDescription = null, tint = DfThemeColors.textMuted(), modifier = Modifier.size(14.dp))
                            Text(location, style = AppTypography.labelSmall, color = DfThemeColors.textSecondary(), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
                DfListingImage(
                    thumbnailUrl = match.image ?: match.thumbnailUrl ?: match.imageUrl,
                    images = match.images,
                    modifier = Modifier.size(72.dp),
                    shape = AppShapes.CardSmall,
                    contentDescription = "تصویر ${match.title.orEmpty()}",
                    onImageUnavailable = onImageUnavailable,
                )
                MatchScoreRing(score = match.score, accent = scoreColor)
            }
            match.priceLabel?.takeIf { it.isNotBlank() }?.let { price ->
                Text(
                    price,
                    style = AppTypography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = DfThemeColors.textPrimary(),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                match.area?.takeIf { it > 0 }?.let { MatchChip(FormatUtils.formatArea(it.toInt()), DfThemeColors.textSecondary()) }
                match.rooms?.takeIf { it.isNotBlank() }?.let { MatchChip(it, DfThemeColors.textSecondary()) }
                match.propertyType?.takeIf { it.isNotBlank() }?.let { MatchChip(it, DfThemeColors.textSecondary()) }
            }
            if (match.score > 0 && match.reasons.isNotEmpty()) {
                HorizontalDivider(color = DfThemeColors.outline().copy(alpha = 0.22f))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    match.reasons.filter { it.isNotBlank() }.distinct().take(2).forEach { reason ->
                        MatchChip(reason, scoreColor, filled = false)
                    }
                }
            }
            HorizontalDivider(color = DfThemeColors.outlineSubtle())
            FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (!match.internalUrl.isNullOrBlank() || !match.publicShareUrl.isNullOrBlank()) {
                    TextButton(onClick = onOpen, enabled = rejectEnabled) {
                        Icon(DfIcons.ExternalLink, null, modifier = Modifier.size(16.dp))
                        Text("مشاهده فایل", modifier = Modifier.padding(start = 4.dp))
                    }
                }
                if (match.reasons.isNotEmpty() || match.score > 0) {
                    TextButton(onClick = { showWhy = true }) {
                        Icon(DfIcons.Sparkles, null, modifier = Modifier.size(16.dp))
                        Text("چرا مناسب است؟", modifier = Modifier.padding(start = 4.dp))
                    }
                }
                TextButton(onClick = onReject, enabled = rejectEnabled) {
                    Text("رد توسط مشتری", color = DfThemeColors.error())
                }
            }
        }
    }
    if (showWhy) {
        AlertDialog(
            onDismissRequest = { showWhy = false },
            title = { Text("چرا این فایل مناسب است؟") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (match.score > 0) Text("تطابق: ${DateUtils.toPersianDigits(match.score.toString())}٪", color = scoreColor)
                    if (match.reasons.isEmpty()) Text("جزئیات معیارهای تطابق در دسترس نیست.")
                    match.reasons.forEach { Text("• $it", style = AppTypography.bodyDescription) }
                }
            },
            confirmButton = { TextButton(onClick = { showWhy = false }) { Text("بستن") } },
        )
    }
}

@Composable
private fun SourceBadge(isCrm: Boolean) {
    val label = if (isCrm) "شخصی" else "دیوار"
    val accent = if (isCrm) DfThemeColors.primary() else DfThemeColors.error()
    Surface(shape = AppShapes.Chip, color = accent.copy(alpha = 0.12f)) {
        Text(
            label,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            style = AppTypography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = accent,
        )
    }
}

@Composable
private fun matchIntentChip(match: PropertyMatchDto) {
    val label = match.intentLabel?.takeIf { it.isNotBlank() }
        ?: match.matchIntent?.takeIf { it.isNotBlank() }
        ?: return
    Surface(shape = AppShapes.Chip, color = DfThemeColors.warningContainer()) {
        Text(
            label,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            style = AppTypography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = DfThemeColors.warning(),
        )
    }
}

@Composable
private fun MatchScoreRing(score: Int, accent: Color) {
    val hasScore = score > 0
    val displayAccent = if (hasScore) accent else DfThemeColors.textMuted()
    val progress by animateFloatAsState(
        targetValue = if (hasScore) (score.coerceIn(0, 100) / 100f) else 0f,
        label = "scoreProgress",
    )
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Box(
            modifier = Modifier.size(44.dp),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.size(44.dp)) {
                val stroke = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                drawCircle(color = displayAccent.copy(alpha = 0.12f), style = stroke)
                if (hasScore) {
                    drawArc(
                        color = displayAccent,
                        startAngle = -90f,
                        sweepAngle = 360f * progress,
                        useCenter = false,
                        style = stroke,
                    )
                }
            }
            Text(
                text = if (hasScore) DateUtils.toPersianDigits(score.toString()) else "—",
                style = AppTypography.labelLarge.copy(fontSize = 14.sp),
                fontWeight = FontWeight.Bold,
                color = displayAccent,
            )
        }
        Text(
            text = if (hasScore) scoreLabel(score) else "بدون امتیاز",
            style = AppTypography.labelSmall,
            color = displayAccent,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun SelectionMark(selected: Boolean) {
    Box(
        modifier = Modifier
            .size(26.dp)
            .clip(CircleShape)
            .background(if (selected) DfThemeColors.primary() else DfThemeColors.surfaceVariant())
            .then(if (selected) Modifier else Modifier.border(1.dp, DfThemeColors.outline(), CircleShape)),
        contentAlignment = Alignment.Center,
    ) {
        if (selected) {
            Icon(DfIcons.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
        }
    }
}

@Composable
private fun MatchChip(text: String, accent: Color, filled: Boolean = true) {
    Surface(
        shape = AppShapes.Chip,
        color = if (filled) accent.copy(alpha = 0.12f) else Color.Transparent,
        border = if (filled) null else BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
    ) {
        Text(
            text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = AppTypography.labelSmall,
            color = accent,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun MatchMessageSection(
    expanded: Boolean,
    note: String,
    templates: List<MessageTemplateDto>,
    templatesLoading: Boolean,
    showTemplatePicker: Boolean,
    isSubmitting: Boolean,
    selectedCount: Int,
    onNoteChange: (String) -> Unit,
    onToggleExpanded: () -> Unit,
    onToggleTemplatePicker: (Boolean) -> Unit,
    onApplyTemplate: (MessageTemplateDto) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
    ) {
        HorizontalDivider(color = DfThemeColors.outline().copy(alpha = 0.35f))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggleExpanded)
                .padding(vertical = AppSpacing.xs),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(DfIcons.MessageCircle, contentDescription = null, tint = DfThemeColors.primary(), modifier = Modifier.size(18.dp))
                Column {
                    Text(
                        "پیام همراه پیشنهاد",
                        style = AppTypography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = DfThemeColors.textPrimary(),
                    )
                    Text(
                        if (selectedCount > 0) {
                            "همراه ${DateUtils.toPersianDigits(selectedCount.toString())} فایل انتخاب‌شده"
                        } else {
                            "اختیاری — برای شخصی‌سازی پیام"
                        },
                        style = AppTypography.labelSmall,
                        color = DfThemeColors.textMuted(),
                    )
                }
            }
            Icon(
                if (expanded) DfIcons.ChevronUp else DfIcons.ChevronDown,
                contentDescription = null,
                tint = DfThemeColors.textMuted(),
                modifier = Modifier.size(18.dp),
            )
        }

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut(),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            ) {
                DfTextField(
                    value = note,
                    onValueChange = onNoteChange,
                    label = "متن پیام",
                    placeholder = "مثلاً: چند فایل نزدیک به بودجه شما انتخاب کردم — برای بازدید هماهنگ کنید",
                    singleLine = false,
                    minLines = 3,
                    enabled = !isSubmitting,
                )
                TemplateQuickPicker(
                    templates = templates,
                    templatesLoading = templatesLoading,
                    showAll = showTemplatePicker,
                    isSubmitting = isSubmitting,
                    onToggleShowAll = { onToggleTemplatePicker(!showTemplatePicker) },
                    onApplyTemplate = onApplyTemplate,
                )
            }
        }
    }
}

@Composable
private fun ColumnScope.TemplateQuickPicker(
    templates: List<MessageTemplateDto>,
    templatesLoading: Boolean,
    showAll: Boolean,
    isSubmitting: Boolean,
    onToggleShowAll: () -> Unit,
    onApplyTemplate: (MessageTemplateDto) -> Unit,
) {
    when {
        templatesLoading -> {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = DfThemeColors.primary(),
                    strokeWidth = 2.dp,
                )
            }
        }
        templates.isEmpty() -> {
            Text(
                "قالب پیامی ثبت نشده — متن را دستی بنویسید",
                style = AppTypography.labelSmall,
                color = DfThemeColors.textMuted(),
            )
        }
        else -> {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "قالب‌های آماده",
                    style = AppTypography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = DfThemeColors.textMuted(),
                )
                DfGlassTextButton(
                    text = if (showAll) "کمتر" else "همه قالب‌ها",
                    onClick = onToggleShowAll,
                    compact = true,
                )
            }
            val visibleTemplates = if (showAll) templates else templates.take(4)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                visibleTemplates.forEach { template ->
                    Surface(
                        onClick = { if (!isSubmitting) onApplyTemplate(template) },
                        shape = AppShapes.CardSmall,
                        color = DfThemeColors.surfaceVariant().copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, DfThemeColors.outline().copy(alpha = 0.35f)),
                    ) {
                        Column(
                            modifier = Modifier
                                .width(160.dp)
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                template.title,
                                style = AppTypography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = DfThemeColors.primary(),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                template.body,
                                style = AppTypography.labelSmall,
                                color = DfThemeColors.textSecondary(),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MatchLoadedCountLine(
    activeFilter: MatchFilter,
    loadedCrm: Int,
    totalCrm: Int,
    loadedDivar: Int,
    totalDivar: Int,
    loadedAll: Int,
    totalAll: Int,
) {
    val text = when (activeFilter) {
        MatchFilter.CRM -> if (totalCrm > loadedCrm) {
            "${DateUtils.toPersianDigits(loadedCrm.toString())} از ${DateUtils.toPersianDigits(totalCrm.toString())} ملک نمایش داده شده"
        } else {
            "${DateUtils.toPersianDigits(loadedCrm.toString())} ملک"
        }
        MatchFilter.DIVAR -> if (totalDivar > loadedDivar) {
            "${DateUtils.toPersianDigits(loadedDivar.toString())} از ${DateUtils.toPersianDigits(totalDivar.toString())} آگهی دیوار نمایش داده شده"
        } else {
            "${DateUtils.toPersianDigits(loadedDivar.toString())} آگهی دیوار"
        }
        MatchFilter.TOP, MatchFilter.ALL -> if (totalAll > loadedAll) {
            "${DateUtils.toPersianDigits(loadedAll.toString())} از ${DateUtils.toPersianDigits(totalAll.toString())} فایل نمایش داده شده"
        } else {
            "${DateUtils.toPersianDigits(loadedAll.toString())} فایل"
        }
    }
    Text(
        text,
        style = AppTypography.labelSmall,
        color = DfThemeColors.textMuted(),
        modifier = Modifier.padding(top = 2.dp),
    )
}

@Composable
private fun ContactMatchPaginationSection(
    activeFilter: MatchFilter,
    crmHasMore: Boolean,
    divarHasMore: Boolean,
    isLoadingMoreCrm: Boolean,
    isLoadingMoreDivar: Boolean,
    paginationError: String?,
    onLoadMoreCrm: () -> Unit,
    onLoadMoreDivar: () -> Unit,
    onRetryPagination: () -> Unit,
) {
    val showCrm = crmHasMore && activeFilter in setOf(MatchFilter.ALL, MatchFilter.CRM, MatchFilter.TOP)
    val showDivar = divarHasMore && activeFilter in setOf(MatchFilter.ALL, MatchFilter.DIVAR, MatchFilter.TOP)
    if (!showCrm && !showDivar && paginationError.isNullOrBlank()) return

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = AppSpacing.sm),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        paginationError?.takeIf { it.isNotBlank() }?.let { error ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = AppShapes.CardSmall,
                color = DfThemeColors.errorContainer().copy(alpha = 0.35f),
                border = BorderStroke(0.5.dp, DfThemeColors.error().copy(alpha = 0.25f)),
            ) {
                Row(
                    modifier = Modifier.padding(AppSpacing.sm),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        error,
                        style = AppTypography.labelSmall,
                        color = DfThemeColors.error(),
                        modifier = Modifier.weight(1f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    DfGlassTextButton(text = "تلاش مجدد", onClick = onRetryPagination, compact = true)
                }
            }
        }
        if (showCrm) {
            DfSecondaryButton(
                text = if (isLoadingMoreCrm) "در حال بارگذاری…" else "نمایش فایل‌های بیشتر CRM",
                onClick = onLoadMoreCrm,
                enabled = !isLoadingMoreCrm && !isLoadingMoreDivar,
                loading = isLoadingMoreCrm,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (showDivar) {
            DfSecondaryButton(
                text = if (isLoadingMoreDivar) "در حال بارگذاری…" else "نمایش آگهی‌های بیشتر دیوار",
                onClick = onLoadMoreDivar,
                enabled = !isLoadingMoreCrm && !isLoadingMoreDivar,
                loading = isLoadingMoreDivar,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun scoreAccent(score: Int): Color = when {
    score >= 75 -> DfThemeColors.success()
    score >= 50 -> DfThemeColors.warning()
    else -> DfThemeColors.textMuted()
}

private fun scoreLabel(score: Int): String = when {
    score >= 85 -> "عالی"
    score >= 70 -> "خوب"
    score >= 50 -> "متوسط"
    else -> "ضعیف"
}

