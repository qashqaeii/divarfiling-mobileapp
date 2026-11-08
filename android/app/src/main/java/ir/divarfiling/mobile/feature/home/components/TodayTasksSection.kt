package ir.divarfiling.mobile.feature.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.DivarFilingTheme
import ir.divarfiling.mobile.core.design.components.DfEmptyState
import ir.divarfiling.mobile.core.design.components.DfShimmerBox
import ir.divarfiling.mobile.feature.home.HomeTaskItem
import ir.divarfiling.mobile.feature.home.HomeTaskType

@Composable
fun TodayTasksSection(
    tasks: List<HomeTaskItem>,
    isLoading: Boolean,
    onViewAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (isLoading) {
        DfShimmerBox(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.screenHorizontal)
                .defaultMinSize(minHeight = 180.dp),
        )
        return
    }

    HomeDashboardCard(
        title = "کارهای امروز",
        icon = DfIcons.ListTodo,
        expanded = true,
        onToggle = {},
        footerLabel = "مشاهده همه کارها (${tasks.size.coerceAtLeast(0)})",
        onFooterClick = onViewAll,
        modifier = modifier,
    ) {
        TodayTasksSectionContent(tasks = tasks, onViewAll = onViewAll)
    }
}

@Composable
fun TodayTasksSectionContent(
    tasks: List<HomeTaskItem>,
    onViewAll: () -> Unit,
) {
    if (tasks.isEmpty()) {
        DfEmptyState(
            title = "کار امروز ندارید",
            subtitle = "یادآورها و پیگیری‌های سررسید اینجا نمایش داده می‌شوند",
            actionLabel = "مشاهده همه",
            onAction = onViewAll,
        )
    } else {
        tasks.forEachIndexed { index, task ->
            TodayTaskRow(task)
            if (index < tasks.lastIndex) {
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = AppSpacing.xs),
                    color = DfThemeColors.outlineSubtle(),
                )
            }
        }
    }
}

@Composable
private fun TodayTaskRow(task: HomeTaskItem) {
    val typeMeta = when (task.type) {
        HomeTaskType.Call -> Triple("تماس", DfIcons.Phone, DfThemeColors.success())
        HomeTaskType.Visit -> Triple("بازدید", DfIcons.MapPin, DfThemeColors.info())
        HomeTaskType.FollowUp -> Triple("پیگیری", DfIcons.RefreshCw, DfThemeColors.warning())
        HomeTaskType.Reminder -> Triple("یادآور", DfIcons.Bell, DfThemeColors.primary())
    }
    val overdueHint = task.subtitle.contains("معوق", ignoreCase = false) ||
        task.title.contains("معوق", ignoreCase = false)
    val accent = if (overdueHint) DfThemeColors.warning() else typeMeta.third
    val timeLabel = DateUtils.toPersianDigits(task.time.trim().ifBlank { "—" })
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 44.dp)
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(36.dp)
                .background(accent, RoundedCornerShape(100.dp)),
        )
        Icon(
            imageVector = typeMeta.second,
            contentDescription = typeMeta.first,
            tint = accent,
            modifier = Modifier.size(18.dp),
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = task.title,
                style = AppTypography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = DfThemeColors.textPrimary(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = AppShapes.Chip,
                    color = accent.copy(alpha = 0.12f),
                ) {
                    Text(
                        text = if (overdueHint) "معوق" else typeMeta.first,
                        style = AppTypography.labelSmall,
                        fontWeight = FontWeight.Medium,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                    )
                }
                if (task.subtitle.isNotBlank()) {
                    Text(
                        text = task.subtitle,
                        style = AppTypography.meta,
                        color = DfThemeColors.textMuted(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                }
            }
        }

        Text(
            text = timeLabel,
            style = AppTypography.timeLabel,
            fontWeight = FontWeight.Bold,
            color = if (overdueHint) DfThemeColors.warning() else DfThemeColors.textPrimary(),
            maxLines = 1,
            textAlign = TextAlign.End,
            modifier = Modifier.widthIn(min = 40.dp),
        )
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun TodayTasksSectionPreview() {
    DivarFilingTheme {
        TodayTasksSection(
            tasks = listOf(
                HomeTaskItem(
                    id = "1",
                    time = "09:00",
                    title = "پیگیری مشتریان جدید",
                    subtitle = "خریدار — منطقه ونک",
                    type = HomeTaskType.Call,
                ),
                HomeTaskItem(
                    id = "2",
                    time = "11:30",
                    title = "بازدید ملک در سعادت‌آباد",
                    subtitle = "فروش آپارتمان ۱۲۰ متر",
                    type = HomeTaskType.Visit,
                ),
            ),
            isLoading = false,
            onViewAll = {},
        )
    }
}
