package ir.divarfiling.mobile.feature.home.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.LocalDensity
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
        icon = DfIcons.Bell,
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
    val visible = notifications.take(3)
    visible.forEachIndexed { index, item ->
        NotificationRow(item, onClick = { onNotificationClick(item) })
        if (index < visible.lastIndex) {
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
    val icon = when (item.type) {
        HomeNotificationType.ExtractSuccess -> DfIcons.CircleCheck
        HomeNotificationType.NewMatch -> DfIcons.Folder
        HomeNotificationType.PriceDrop -> DfIcons.TrendingDown
        HomeNotificationType.FollowUp -> DfIcons.Phone
        HomeNotificationType.License -> DfIcons.AlertCircle
        else -> DfIcons.Bell
    }
    val largeText = LocalDensity.current.fontScale >= 1.3f
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .defaultMinSize(minHeight = 64.dp)
            .padding(vertical = AppSpacing.xs),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(22.dp),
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
                    maxLines = if (largeText) 2 else 1,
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
                    maxLines = if (largeText) 3 else 2,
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
@Preview(showBackground = true, widthDp = 320, fontScale = 1.3f)
@Preview(showBackground = true, widthDp = 390, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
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
