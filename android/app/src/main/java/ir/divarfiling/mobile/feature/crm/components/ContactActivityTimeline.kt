package ir.divarfiling.mobile.feature.crm.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.network.ActivityDto
import ir.divarfiling.mobile.feature.filing.components.FilingChrome

private const val HISTORY_PAGE_SIZE = 10

/** Shared with the property activity tab; registration is optional and uses the existing CRM sheet. */
@Composable
fun ContactActivityTimeline(
    activities: List<ActivityDto>,
    modifier: Modifier = Modifier,
    onAddActivity: (() -> Unit)? = null,
) {
    var expanded by rememberSaveable { mutableStateOf(true) }
    var filterName by rememberSaveable { mutableStateOf(ActivityHistoryKind.ALL.name) }
    var visibleLimit by rememberSaveable { mutableStateOf(HISTORY_PAGE_SIZE) }
    var expandedId by rememberSaveable { mutableStateOf<Long?>(null) }
    val entries = remember(activities) { ContactActivityHistory.entries(activities) }
    val availableKinds = remember(entries) { entries.map { it.kind }.toSet() }
    val selected = ActivityHistoryKind.entries.firstOrNull { it.name == filterName && it in availableKinds }
        ?: ActivityHistoryKind.ALL
    val filteredCount = if (selected == ActivityHistoryKind.ALL) entries.size else entries.count { it.kind == selected }
    val groups = remember(entries, selected, visibleLimit) { ContactActivityHistory.groups(entries, selected, visibleLimit) }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.weight(1f).heightIn(min = 48.dp).clickable { expanded = !expanded },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text("تاریخچه فعالیت‌ها", style = AppTypography.sectionTitle, color = DfThemeColors.textPrimary(),
                    modifier = Modifier.weight(1f))
                Text(DateUtils.toPersianDigits(activities.size.toString()), style = AppTypography.labelSmall,
                    color = DfThemeColors.textSecondary())
                Icon(if (expanded) DfIcons.ChevronUp else DfIcons.ChevronDown,
                    if (expanded) "بستن تاریخچه" else "بازکردن تاریخچه", tint = DfThemeColors.textSecondary(),
                    modifier = Modifier.size(18.dp))
            }
            if (onAddActivity != null) {
                TextButton(onClick = onAddActivity, modifier = Modifier.heightIn(min = 48.dp)) {
                    Icon(DfIcons.Plus, null, modifier = Modifier.size(18.dp))
                    Text("ثبت فعالیت", style = AppTypography.labelSmall, modifier = Modifier.padding(start = 4.dp))
                }
            }
        }
        if (!expanded) return@Column
        if (entries.isEmpty()) {
            Surface(shape = FilingChrome.shapeSmall, color = DfThemeColors.surface(),
                border = BorderStroke(1.dp, DfThemeColors.outlineSubtle())) {
                Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(DfIcons.ClipboardList, null, tint = DfThemeColors.textMuted(), modifier = Modifier.size(24.dp))
                    Text("هنوز فعالیتی ثبت نشده", style = AppTypography.cardTitle, color = DfThemeColors.textPrimary())
                    Text("تماس‌ها، یادداشت‌ها و پیگیری‌ها اینجا نمایش داده می‌شوند.",
                        style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary())
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ActivityHistoryKind.entries.filter { it == ActivityHistoryKind.ALL || it in availableKinds }.forEach { kind ->
                    FilterChip(
                        selected = selected == kind,
                        onClick = { filterName = kind.name; visibleLimit = HISTORY_PAGE_SIZE; expandedId = null },
                        label = { Text(kind.label, style = AppTypography.labelSmall) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                }
            }
            if (selected != ActivityHistoryKind.ALL) {
                Text("${DateUtils.toPersianDigits(filteredCount.toString())} فعالیت",
                    style = AppTypography.meta, color = DfThemeColors.textSecondary())
            }
            groups.forEach { group ->
                key(group.day) {
                    Text(ContactActivityHistory.dayLabel(group.day), style = AppTypography.labelSmall,
                        fontWeight = FontWeight.SemiBold, color = DfThemeColors.textSecondary(),
                        modifier = Modifier.padding(top = 8.dp, bottom = 2.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = FilingChrome.shapeSmall,
                        color = DfThemeColors.surface(),
                        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
                    ) {
                        Column {
                            group.entries.forEachIndexed { index, entry ->
                                key(entry.activity.id, index) {
                                    ContactActivityRow(entry, expandedId == entry.activity.id) {
                                        expandedId = if (expandedId == entry.activity.id) null else entry.activity.id
                                    }
                                    if (index < group.entries.lastIndex) {
                                        HorizontalDivider(Modifier.padding(start = 44.dp), color = DfThemeColors.outlineSubtle())
                                    }
                                }
                            }
                        }
                    }
                }
            }
            if (filteredCount > HISTORY_PAGE_SIZE) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    if (visibleLimit < filteredCount) {
                        TextButton(onClick = { visibleLimit += HISTORY_PAGE_SIZE }, modifier = Modifier.heightIn(min = 48.dp)) {
                            Text("فعالیت‌های بیشتر", style = AppTypography.labelLarge)
                            Icon(DfIcons.ChevronDown, null, modifier = Modifier.size(18.dp))
                        }
                    }
                    if (visibleLimit > HISTORY_PAGE_SIZE) {
                        TextButton(onClick = { visibleLimit = HISTORY_PAGE_SIZE; expandedId = null },
                            modifier = Modifier.heightIn(min = 48.dp)) {
                            Text("نمایش کمتر", style = AppTypography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ContactActivityRow(entry: HistoryEntry, expanded: Boolean, onToggle: () -> Unit) {
    val activity = entry.activity
    val (accent, icon) = activityVisual(entry.kind)
    val title = listOf(activity.title, activity.activityTypeLabel, activity.activityType)
        .firstOrNull { !it.isNullOrBlank() } ?: "فعالیت"
    val type = activity.activityTypeLabel?.takeIf { it.isNotBlank() && it != title && it != "املاک" }
    val content = activity.content?.takeIf { it.isNotBlank() && it.trim() != title.trim() }
    val customer = activity.customerName?.takeIf { it.isNotBlank() && !activity.content.orEmpty().contains(it) }
    val hasDetails = content != null || type != null || customer != null || title.length > 30
    val rowModifier = if (hasDetails) Modifier.clickable(onClick = onToggle) else Modifier
    Row(
        modifier = Modifier.fillMaxWidth().then(rowModifier).heightIn(min = 56.dp).padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(icon, null, tint = accent, modifier = Modifier.padding(top = 2.dp).size(20.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(title, modifier = Modifier.weight(1f), style = AppTypography.cardTitle,
                    color = DfThemeColors.textPrimary(), fontWeight = FontWeight.SemiBold,
                    maxLines = if (expanded || !hasDetails) Int.MAX_VALUE else 2, overflow = TextOverflow.Ellipsis)
                entry.timeLabel?.let { Text(it, style = AppTypography.meta, color = DfThemeColors.textSecondary()) }
                if (hasDetails) Icon(if (expanded) DfIcons.ChevronUp else DfIcons.ChevronDown,
                    if (expanded) "بستن جزئیات" else "نمایش جزئیات", modifier = Modifier.size(16.dp),
                    tint = DfThemeColors.textMuted())
            }
            if (expanded && type != null) {
                Text(type, style = AppTypography.meta, color = accent)
            }
            content?.let {
                Text(it, style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary(),
                    maxLines = if (expanded) Int.MAX_VALUE else 2, overflow = TextOverflow.Ellipsis)
            }
            if (customer != null && (expanded || content == null)) {
                Text("مخاطب: $customer", style = AppTypography.meta, color = DfThemeColors.textSecondary())
            }
        }
    }
}

@Composable
private fun activityVisual(kind: ActivityHistoryKind): Pair<Color, ImageVector> = when (kind) {
    ActivityHistoryKind.CALL -> DfThemeColors.info() to DfIcons.Phone
    ActivityHistoryKind.MESSAGE -> DfThemeColors.success() to DfIcons.MessageCircle
    ActivityHistoryKind.NOTE -> DfThemeColors.primary() to DfIcons.StickyNote
    ActivityHistoryKind.FOLLOW_UP -> DfThemeColors.warning() to DfIcons.Bell
    ActivityHistoryKind.VISIT -> DfThemeColors.success() to DfIcons.MapPin
    ActivityHistoryKind.FILE -> DfThemeColors.info() to DfIcons.Share2
    ActivityHistoryKind.STATUS -> DfThemeColors.primary() to DfIcons.RotateCcw
    else -> DfThemeColors.textSecondary() to DfIcons.ClipboardList
}
