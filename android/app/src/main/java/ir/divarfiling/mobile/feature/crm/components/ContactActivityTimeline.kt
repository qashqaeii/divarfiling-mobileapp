package ir.divarfiling.mobile.feature.crm.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfColors
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import androidx.compose.foundation.shape.RoundedCornerShape
import ir.divarfiling.mobile.core.design.components.DfEmptyState
import ir.divarfiling.mobile.core.design.components.DfEmptyVariant
import ir.divarfiling.mobile.core.network.ActivityDto
import ir.divarfiling.mobile.feature.filing.components.FilingChrome

@Composable
fun ContactActivityTimeline(
    activities: List<ActivityDto>,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    var showAll by remember { mutableStateOf(false) }
    val visibleActivities = if (showAll) activities else activities.take(5)
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = FilingChrome.shape,
        color = FilingChrome.surface(),
        border = androidx.compose.foundation.BorderStroke(0.7.dp, DfThemeColors.outlineSubtle().copy(alpha = 0.45f)),
        shadowElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().clickable { expanded = !expanded }.padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 3.dp, height = 16.dp)
                        .clip(AppShapes.Chip)
                        .background(
                            brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                                listOf(
                                    DfThemeColors.primary(),
                                    DfThemeColors.primary().copy(alpha = 0.45f),
                                ),
                            ),
                        ),
                )
                Text(
                    text = "تاریخچه فعالیت",
                    style = AppTypography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = DfThemeColors.textPrimary(),
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    imageVector = if (expanded) DfIcons.ChevronUp else DfIcons.ChevronDown,
                    contentDescription = if (expanded) "بستن تاریخچه" else "باز کردن تاریخچه",
                    tint = DfThemeColors.textMuted(),
                    modifier = Modifier.size(18.dp),
                )
                if (activities.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(100.dp),
                        color = DfThemeColors.primary().copy(alpha = 0.10f),
                        shadowElevation = 0.dp,
                    ) {
                        Text(
                            text = DateUtils.toPersianDigits(activities.size.toString()),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            style = AppTypography.labelSmall,
                            color = DfThemeColors.primary(),
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }


            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
            if (activities.isEmpty()) {
                DfEmptyState(
                    title = "تایم‌لاین خالی است",
                    subtitle = "تماس، یادداشت یا ثبت فعالیت، تاریخچه را اینجا می‌سازد",
                    variant = DfEmptyVariant.Empty,
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                    visibleActivities.forEachIndexed { index, activity ->
                        ContactTimelineItem(
                            activity = activity,
                            isFirst = index == 0,
                            isLast = index == visibleActivities.lastIndex,
                        )
                    }
                }
            }
                if (activities.size > 5) {
                    Surface(
                        onClick = { showAll = !showAll },
                        modifier = Modifier.fillMaxWidth(),
                        shape = AppShapes.CardSmall,
                        color = DfThemeColors.primary().copy(alpha = 0.07f),
                        border = androidx.compose.foundation.BorderStroke(0.5.dp, DfThemeColors.primary().copy(alpha = 0.2f)),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                if (showAll) "نمایش ۵ فعالیت آخر" else "مشاهده ${DateUtils.toPersianDigits((activities.size - 5).toString())} فعالیت بیشتر",
                                style = AppTypography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = DfThemeColors.primary(),
                            )
                            Icon(
                                if (showAll) DfIcons.ChevronUp else DfIcons.ChevronDown,
                                contentDescription = null,
                                tint = DfThemeColors.primary(),
                                modifier = Modifier.padding(start = 6.dp).size(17.dp),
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
private fun ContactTimelineItem(
    activity: ActivityDto,
    isFirst: Boolean,
    isLast: Boolean,
) {
    val typeKey = activity.activityTypeLabel ?: activity.activityType ?: activity.title.orEmpty()
    val (accent, icon) = activityVisual(typeKey)
    val (jalaliDate, jalaliTime) = ContactsFilters.splitUpdatedAt(activity.createdAt)
    val relative = ContactsFilters.relativeUpdatedLabel(activity.createdAt)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(28.dp),
        ) {
            if (!isFirst) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(10.dp)
                        .background(DfThemeColors.outlineSubtle()),
                )
            }
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(14.dp),
                )
            }
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .fillMaxHeight()
                        .background(DfThemeColors.outlineSubtle()),
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = if (isLast) 0.dp else AppSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = activity.title
                            ?: activity.activityTypeLabel
                            ?: activity.activityType
                            ?: "فعالیت",
                        style = AppTypography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = DfThemeColors.textPrimary(),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    activity.activityTypeLabel?.takeIf {
                        it != activity.title && activity.title != null && it != "املاک"
                    }?.let {
                        Text(
                            text = it,
                            style = AppTypography.labelSmall,
                            color = accent,
                            maxLines = 1,
                        )
                    }
                }
                if (jalaliDate != "—") {
                    ContactTimelineDateChip(
                        primary = relative ?: jalaliDate,
                        secondary = when {
                            relative != null -> jalaliDate
                            jalaliTime.isNotBlank() -> jalaliTime
                            else -> null
                        },
                    )
                }
            }
            activity.content?.takeIf { it.isNotBlank() }?.let { content ->
                Surface(
                    shape = AppShapes.Chip,
                    color = DfThemeColors.surfaceVariant().copy(alpha = 0.55f),
                ) {
                    Text(
                        text = content,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        style = AppTypography.bodyDescription,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        color = DfThemeColors.textSecondary(),
                    )
                }
            }
            activity.customerName?.takeIf { it.isNotBlank() }?.let { name ->
                Text(
                    text = "مخاطب: $name",
                    style = AppTypography.labelSmall,
                    color = DfThemeColors.primary(),
                )
            }
        }
    }
}

@Composable
private fun ContactTimelineDateChip(
    primary: String,
    secondary: String?,
) {
    Surface(shape = AppShapes.Chip, color = DfThemeColors.surfaceVariant()) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            horizontalAlignment = Alignment.End,
        ) {
            Text(
                text = primary,
                style = AppTypography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = DfThemeColors.textSecondary(),
                maxLines = 1,
            )
            secondary?.let {
                Text(
                    text = it,
                    style = AppTypography.labelSmall,
                    color = DfThemeColors.textMuted(),
                    maxLines = 1,
                )
            }
        }
    }
}

private fun activityVisual(typeKey: String): Pair<Color, ImageVector> = when {
    typeKey.contains("تماس", ignoreCase = true) -> DfColors.Blue to DfIcons.Phone
    typeKey.contains("واتساپ", ignoreCase = true) -> DfColors.Green to DfIcons.MessageCircle
    typeKey.contains("پیامک", ignoreCase = true) -> DfColors.Amber to DfIcons.MessageCircle
    typeKey.contains("یادآور", ignoreCase = true) -> DfColors.Rose to DfIcons.Bell
    typeKey.contains("یادداشت", ignoreCase = true) -> DfColors.Purple to DfIcons.StickyNote
    typeKey.contains("بازدید", ignoreCase = true) -> DfColors.Green to DfIcons.MapPin
    typeKey.contains("جلسه", ignoreCase = true) -> DfColors.Purple to DfIcons.Users
    typeKey.contains("فایل", ignoreCase = true) -> DfColors.Blue to DfIcons.Share2
    else -> DfColors.TextMuted to DfIcons.ClipboardList
}
