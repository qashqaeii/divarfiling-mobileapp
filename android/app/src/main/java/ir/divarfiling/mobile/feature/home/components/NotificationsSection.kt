package ir.divarfiling.mobile.feature.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.ui.graphics.Color
import ir.divarfiling.mobile.core.design.DfIcons
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.DivarFilingTheme
import ir.divarfiling.mobile.core.design.components.DfDecorIcons
import ir.divarfiling.mobile.feature.home.HomeNotificationItem
import ir.divarfiling.mobile.feature.home.HomeNotificationType

@Composable
fun NotificationsSection(
    notifications: List<HomeNotificationItem>,
    onViewAll: () -> Unit,
    onNotificationClick: (HomeNotificationItem) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    if (notifications.isEmpty()) return

    var expanded by rememberSaveable { mutableStateOf(false) }
    HomeDashboardCard(
        title = "اعلان‌ها",
        iconRes = DfDecorIcons.Bell,
        expanded = expanded,
        onToggle = { expanded = !expanded },
        footerLabel = "مشاهده همه اعلان‌ها (${notifications.size})",
        onFooterClick = onViewAll,
        modifier = modifier,
    ) {
        NotificationsSectionContent(
            notifications = notifications,
            onNotificationClick = onNotificationClick,
        )
    }
}

@Composable
fun NotificationsSectionContent(
    notifications: List<HomeNotificationItem>,
    onNotificationClick: (HomeNotificationItem) -> Unit = {},
) {
    notifications.take(3).forEachIndexed { index, item ->
        NotificationRow(item, onClick = { onNotificationClick(item) })
        if (index < notifications.take(3).lastIndex) {
            HorizontalDivider(
                modifier = Modifier.padding(vertical = AppSpacing.xs),
                color = DfThemeColors.outlineSubtle(),
            )
        }
    }
}

@Composable
private fun NotificationRow(item: HomeNotificationItem, onClick: () -> Unit) {
    val accent = when (item.type) {
        HomeNotificationType.ExtractSuccess, HomeNotificationType.NewMatch -> DfThemeColors.success()
        HomeNotificationType.PriceDrop, HomeNotificationType.FollowUp, HomeNotificationType.License -> DfThemeColors.warning()
        else -> DfThemeColors.primary()
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .defaultMinSize(minHeight = 64.dp)
            .padding(vertical = AppSpacing.xs),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(accent, CircleShape),
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.xxs),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = item.title,
                    style = AppTypography.bodyDescription,
                    fontWeight = FontWeight.SemiBold,
                    color = DfThemeColors.textPrimary(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = item.timeAgo,
                    style = AppTypography.labelSmall,
                    color = DfThemeColors.textMuted(),
                    maxLines = 1,
                )
            }
            item.body?.takeIf { it.isNotBlank() }?.let { body ->
                Text(
                    text = body,
                    style = AppTypography.meta,
                    color = DfThemeColors.textSecondary(),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Icon(
            imageVector = DfIcons.ChevronLeft,
            contentDescription = null,
            tint = DfThemeColors.textMuted(),
            modifier = Modifier.size(16.dp),
        )
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun NotificationsSectionPreview() {
    DivarFilingTheme {
        NotificationsSection(
            notifications = listOf(
                HomeNotificationItem(
                    "1",
                    "فایل جدید",
                    "۴۵ دقیقه پیش",
                    HomeNotificationType.ExtractSuccess,
                    body = "فایل جدید جردن - فروش با موفقیت استخراج شد",
                ),
                HomeNotificationItem(
                    "2",
                    "استخراج موفق",
                    "۱ ساعت پیش",
                    HomeNotificationType.ExtractSuccess,
                    body = "استخراج شماره ۲۴۵ با موفقیت انجام شد",
                ),
            ),
            onViewAll = {},
        )
    }
}
