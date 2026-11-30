package ir.divarfiling.mobile.feature.home.components

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.components.DfEmptyState
import ir.divarfiling.mobile.core.design.components.DfEmptyVariant
import ir.divarfiling.mobile.core.design.components.DfSectionTitle
import ir.divarfiling.mobile.core.design.components.DfStatusTone
import ir.divarfiling.mobile.core.design.components.colors
import ir.divarfiling.mobile.core.design.components.defaultIcon
import ir.divarfiling.mobile.core.design.components.dfReveal
import ir.divarfiling.mobile.core.design.components.rememberDfPressScale
import ir.divarfiling.mobile.core.design.components.rememberDfReveal
import ir.divarfiling.mobile.feature.home.DashboardStats
import ir.divarfiling.mobile.feature.home.HomeNotificationItem
import ir.divarfiling.mobile.feature.home.HomeNotificationType
import ir.divarfiling.mobile.feature.home.HomeTaskItem
import ir.divarfiling.mobile.navigation.DeepLinkParser
import ir.divarfiling.mobile.navigation.DeepLinkTarget

@Composable
fun HomePrioritySection(
    stats: DashboardStats,
    tasks: List<HomeTaskItem>,
    notifications: List<HomeNotificationItem>,
    recentFilesCount: Int,
    onToday: () -> Unit,
    onNotifications: () -> Unit,
    onFiling: () -> Unit,
    onContacts: () -> Unit,
    onNotificationDeepLink: (DeepLinkTarget) -> Unit,
    modifier: Modifier = Modifier,
    excludeToday: Boolean = false,
    hideEmpty: Boolean = false,
) {
    val actions = remember(stats, tasks, notifications, recentFilesCount, excludeToday) {
        buildPriorityActions(stats, tasks, notifications, recentFilesCount).filterNot { excludeToday && it.kind == HomePriorityKind.Today }.take(2)
    }
    if(hideEmpty && actions.isEmpty()) return

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = AppSpacing.screenHorizontal),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
    ) {
        DfSectionTitle(title = "قدم بعدی")
        if (actions.isEmpty()) {
            DfEmptyState(
                title = "امروز کاری ندارید",
                subtitle = "وقتی پیگیری یا فایل جدیدی باشد اینجا می‌آید.",
                variant = DfEmptyVariant.Empty,
                actionLabel = "مخاطب جدید",
                onAction = onContacts,
            )
        } else {
            actions.take(2).forEachIndexed { index, item ->
                val onClick = {
                    when (item.kind) {
                        HomePriorityKind.Today -> onToday()
                        HomePriorityKind.Notifications -> {
                            item.deepLink?.let { link ->
                                DeepLinkParser.parse(Uri.parse(link))?.let(onNotificationDeepLink)
                            } ?: onNotifications()
                        }
                        HomePriorityKind.Filing -> onFiling()
                        HomePriorityKind.Contacts -> onContacts()
                    }
                }
                HomePriorityActionCard(
                    item = item,
                    emphasized = index == 0,
                    entranceIndex = index,
                    onClick = onClick,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomePriorityActionCard(
    item: HomePriorityItem,
    emphasized: Boolean,
    entranceIndex: Int,
    onClick: () -> Unit,
) {
    val reveal = rememberDfReveal(index = entranceIndex)
    val interaction = remember { MutableInteractionSource() }
    val pressScale = rememberDfPressScale(interaction)
    val colors = item.tone.colors()
    val accent = colors.accent
    val compact = LocalConfiguration.current.screenWidthDp < 360 || LocalDensity.current.fontScale >= 1.3f
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = if (emphasized) 56.dp else 52.dp)
            .dfReveal(reveal)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            },
        shape = HomeChrome.shape,
        color = HomeChrome.surface(),
        border = if (emphasized) {
            BorderStroke(1.dp, accent.copy(alpha = 0.26f))
        } else {
            HomeChrome.border()
        },
        shadowElevation = 0.dp,
        interactionSource = interaction,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(HomeChrome.shape),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .defaultMinSize(minHeight = if (emphasized) 56.dp else 52.dp)
                    .background(accent.copy(alpha = if (emphasized) 0.95f else 0.55f), RoundedCornerShape(0.dp)),
            )
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = item.tone.defaultIcon(),
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp),
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = item.title,
                        style = AppTypography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = DfThemeColors.textPrimary(),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = item.subtitle,
                        style = AppTypography.meta,
                        color = DfThemeColors.textSecondary(),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (compact) {
                    Icon(
                        imageVector = DfIcons.ChevronLeft,
                        contentDescription = item.cta,
                        tint = DfThemeColors.textSecondary(),
                        modifier = Modifier.size(18.dp),
                    )
                } else {
                    Surface(
                        shape = AppShapes.Chip,
                        color = colors.container,
                    ) {
                        Text(
                            text = item.cta,
                            style = AppTypography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.content,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                }
            }
        }
    }
}

private enum class HomePriorityKind { Today, Notifications, Filing, Contacts }

private data class HomePriorityItem(
    val title: String,
    val subtitle: String,
    val cta: String,
    val kind: HomePriorityKind,
    val tone: DfStatusTone,
    val deepLink: String? = null,
)

private fun buildPriorityActions(
    stats: DashboardStats,
    tasks: List<HomeTaskItem>,
    notifications: List<HomeNotificationItem>,
    recentFilesCount: Int,
): List<HomePriorityItem> {
    val items = mutableListOf<HomePriorityItem>()
    val overdue = maxOf(stats.overdueFollowups, stats.overdueCount)
    if (overdue > 0) {
        items += HomePriorityItem(
            title = "پیگیری معوق",
            subtitle = "${DateUtils.toPersianDigits(overdue.toString())} مورد منتظر اقدام است",
            cta = "شروع",
            kind = HomePriorityKind.Today,
            tone = DfStatusTone.Warning,
        )
    } else if (stats.todayTasksRemaining > 0 || tasks.isNotEmpty()) {
        // Avoid duplicating the same "today" signal when overdue already leads.
        val remaining = stats.todayTasksRemaining.coerceAtLeast(tasks.size)
        items += HomePriorityItem(
            title = "کار امروز",
            subtitle = tasks.firstOrNull()?.title
                ?: "${DateUtils.toPersianDigits(remaining.toString())} کار باقی‌مانده",
            cta = "شروع",
            kind = HomePriorityKind.Today,
            tone = DfStatusTone.Info,
        )
    }
    notifications.firstOrNull { it.type == HomeNotificationType.NewMatch }?.let { match ->
        items += HomePriorityItem(
            title = "فایل پیشنهادی",
            subtitle = match.title,
            cta = "مشاهده",
            kind = HomePriorityKind.Notifications,
            tone = DfStatusTone.Success,
            deepLink = match.deepLink,
        )
    }
    notifications.firstOrNull {
        it.type == HomeNotificationType.License || it.type == HomeNotificationType.FollowUp
    }?.let { important ->
        if (items.none { it.kind == HomePriorityKind.Notifications }) {
            items += HomePriorityItem(
                title = "اعلان مهم",
                subtitle = important.title,
                cta = "باز کردن",
                kind = HomePriorityKind.Notifications,
                tone = DfStatusTone.Warning,
                deepLink = important.deepLink,
            )
        }
    }
    if (stats.newFilesToday > 0 || (recentFilesCount > 0 && items.size < 2)) {
        val count = stats.newFilesToday
        items += HomePriorityItem(
            title = "فایل جدید",
            subtitle = if(count > 0) "${DateUtils.toPersianDigits(count.toString())} پوشه استخراج امروز" else "مرور فایل‌های اخیر",
            cta = "مشاهده",
            kind = HomePriorityKind.Filing,
            tone = DfStatusTone.Info,
        )
    }
    return items.distinctBy { it.title }
}
