package ir.divarfiling.mobile.feature.home.components

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppColors
import ir.divarfiling.mobile.core.design.AppElevations
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfThemeColors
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
) {
    val actions = remember(stats, tasks, notifications, recentFilesCount) {
        buildPriorityActions(stats, tasks, notifications, recentFilesCount)
    }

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
                if (index == 0) {
                    HomePriorityHeroCard(item = item, onClick = onClick)
                } else {
                    HomePrioritySecondaryCard(item = item, onClick = onClick)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomePriorityHeroCard(
    item: HomePriorityItem,
    onClick: () -> Unit,
) {
    val reveal = rememberDfReveal(index = 0)
    val interaction = remember { MutableInteractionSource() }
    val pressScale = rememberDfPressScale(interaction)
    val isWarning = item.tone == DfStatusTone.Warning
    val gradient = if (isWarning) {
        Brush.linearGradient(
            listOf(AppColors.Amber, AppColors.Amber.copy(alpha = 0.85f)),
        )
    } else {
        Brush.linearGradient(
            listOf(AppColors.PurpleGradientStart, AppColors.Purple, AppColors.PurpleDark),
        )
    }
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 96.dp)
            .dfReveal(reveal)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            },
        shape = AppShapes.Card,
        color = Color.Transparent,
        shadowElevation = AppElevations.raised,
        interactionSource = interaction,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(gradient, AppShapes.Card)
                .padding(AppSpacing.md),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = item.tone.defaultIcon(),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(26.dp),
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = "اقدام پیشنهادی",
                        style = AppTypography.labelSmall,
                        color = Color.White.copy(alpha = 0.82f),
                        maxLines = 1,
                    )
                    Text(
                        text = item.title,
                        style = AppTypography.cardTitle,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = item.subtitle,
                        style = AppTypography.bodyDescription,
                        color = Color.White.copy(alpha = 0.88f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Surface(
                    shape = AppShapes.Button,
                    color = Color.White.copy(alpha = 0.2f),
                ) {
                    Text(
                        text = item.cta,
                        style = AppTypography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = AppSpacing.sm, vertical = AppSpacing.xs),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomePrioritySecondaryCard(
    item: HomePriorityItem,
    onClick: () -> Unit,
) {
    val reveal = rememberDfReveal(index = 1)
    val interaction = remember { MutableInteractionSource() }
    val pressScale = rememberDfPressScale(interaction)
    val colors = item.tone.colors()
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 64.dp)
            .dfReveal(reveal)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            },
        shape = AppShapes.Card,
        color = DfThemeColors.surface(),
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
        shadowElevation = AppElevations.subtle,
        interactionSource = interaction,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.md, vertical = AppSpacing.sm),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = item.tone.defaultIcon(),
                contentDescription = null,
                tint = colors.accent,
                modifier = Modifier.size(22.dp),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = item.title,
                    style = AppTypography.cardTitle,
                    fontWeight = FontWeight.SemiBold,
                    color = DfThemeColors.textPrimary(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = item.subtitle,
                    style = AppTypography.meta,
                    color = DfThemeColors.textSecondary(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = item.cta,
                style = AppTypography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = colors.accent,
            )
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
            subtitle = "${DateUtils.toPersianDigits(overdue.toString())} مورد منتظر تماس است",
            cta = "شروع",
            kind = HomePriorityKind.Today,
            tone = DfStatusTone.Warning,
        )
    }
    if (stats.todayTasksRemaining > 0 || tasks.isNotEmpty()) {
        val remaining = stats.todayTasksRemaining.coerceAtLeast(tasks.size)
        items += HomePriorityItem(
            title = "کار امروز",
            subtitle = tasks.firstOrNull()?.title
                ?: "${DateUtils.toPersianDigits(remaining.toString())} کار باقی مانده",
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
    if (stats.newFilesToday > 0 || recentFilesCount > 0 && items.size < 3) {
        val count = stats.newFilesToday.coerceAtLeast(1)
        items += HomePriorityItem(
            title = "فایل جدید",
            subtitle = "${DateUtils.toPersianDigits(count.toString())} پوشه استخراج امروز",
            cta = "مشاهده",
            kind = HomePriorityKind.Filing,
            tone = DfStatusTone.Info,
        )
    }
    return items.distinctBy { it.title }.take(3)
}
