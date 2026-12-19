package ir.divarfiling.mobile.feature.home.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
import ir.divarfiling.mobile.core.design.DfIcons
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalDensity
import ir.divarfiling.mobile.core.avatar.AvatarResolver
import ir.divarfiling.mobile.core.design.AppColors
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.DivarFilingTheme
import ir.divarfiling.mobile.core.design.LocalToggleAppTheme
import ir.divarfiling.mobile.core.design.components.AppAvatar
import ir.divarfiling.mobile.core.design.components.AppAvatarSize
import ir.divarfiling.mobile.core.network.UserDto

@Composable
fun HomeHeader(
    userName: String,
    notificationCount: Int,
    onNotificationsClick: () -> Unit,
    onMenuClick: () -> Unit,
    onAgencyClick: () -> Unit = {},
    onContactsClick: () -> Unit = {},
    onTodayClick: () -> Unit = {},
    modifier: Modifier = Modifier,
    agencyName: String? = null,
    avatarUrl: String? = null,
    avatarKey: String? = null,
    hasCustomAvatar: Boolean = false,
) {
    val toggleTheme = LocalToggleAppTheme.current
    val firstName = userName.trim().substringBefore(' ').ifBlank { userName.trim() }
    val dateLabel = DateUtils.todayJalaliLabel()
    val primary = DfThemeColors.primary()
    val greeting = buildAnnotatedString {
        append("سلام")
        if (firstName.isNotBlank()) {
            append("، ")
            withStyle(SpanStyle(color = primary, fontWeight = FontWeight.Bold)) {
                append(firstName)
            }
        }
    }
    val resolvedAvatar = AvatarResolver.resolveUser(
        UserDto(
            id = 0,
            fullName = userName.ifBlank { "کاربر" },
            phone = "",
            agencyName = agencyName,
            avatarUrl = avatarUrl,
            avatarKey = avatarKey,
            hasCustomAvatar = hasCustomAvatar,
        ),
    )

    // On narrow screens the actions move below the greeting instead of truncating it.
    val largeText = LocalDensity.current.fontScale >= 1.3f
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        if (maxWidth < 360.dp || largeText) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(
                    horizontal = AppSpacing.screenHorizontal,
                    vertical = AppSpacing.xs,
                ),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.xxs),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                    Box(
                        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .clickable(onClick = onMenuClick)
                            .semantics { contentDescription = "پروفایل و تنظیمات" },
                        contentAlignment = Alignment.Center,
                    ) {
                        AppAvatar(resolved = resolvedAvatar, size = AppAvatarSize.Medium,
                            placeholderInitials = AvatarResolver.initialsFromName(userName),
                            contentDescription = "آواتار کاربر")
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(greeting, style = AppTypography.labelLarge,
                            color = DfThemeColors.textPrimary(), maxLines = 1,
                            overflow = TextOverflow.Ellipsis)
                        Text(dateLabel, style = AppTypography.meta,
                            color = DfThemeColors.textSecondary())
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    HomeHeaderActions(agencyName, toggleTheme, onAgencyClick,
                        onContactsClick, onTodayClick, notificationCount, onNotificationsClick)
                }
            }
        } else {
    // The dashboard header belongs to the page chrome, not a second card.
    // This keeps the first actionable section visible on compact devices.
    Row(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.screenHorizontal, vertical = AppSpacing.xs),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .semantics { contentDescription = "پروفایل و تنظیمات" }
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .clickable(onClick = onMenuClick),
                contentAlignment = Alignment.Center,
            ) {
                AppAvatar(
                    resolved = resolvedAvatar,
                    size = AppAvatarSize.Medium,
                    placeholderInitials = AvatarResolver.initialsFromName(userName),
                    contentDescription = "آواتار کاربر",
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = greeting,
                    style = AppTypography.sectionTitle,
                    fontWeight = FontWeight.Bold,
                    color = DfThemeColors.textPrimary(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = dateLabel,
                    style = AppTypography.meta,
                    color = DfThemeColors.textSecondary(),
                    maxLines = 1,
                )
                if (!agencyName.isNullOrBlank()) {
                    // The agency entry remains available without adding a tall third header row.
                    Row(
                        modifier = Modifier
                            .clickable(onClick = onAgencyClick)
                            .defaultMinSize(minHeight = 48.dp)
                            .padding(vertical = AppSpacing.xxs),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xxs),
                    ) {
                        Icon(
                            imageVector = DfIcons.Building,
                            contentDescription = null,
                            tint = DfThemeColors.primary(),
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = agencyName,
                            style = AppTypography.labelSmall,
                            color = DfThemeColors.primary(),
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                HomeHeaderActions(agencyName, toggleTheme, onAgencyClick,
                    onContactsClick, onTodayClick, notificationCount, onNotificationsClick)
            }
        }
        }
    }
}

@Composable
private fun HomeHeaderActions(
    agencyName: String?,
    toggleTheme: () -> Unit,
    onAgencyClick: () -> Unit,
    onContactsClick: () -> Unit,
    onTodayClick: () -> Unit,
    notificationCount: Int,
    onNotificationsClick: () -> Unit,
) {
    HomeHeaderShortcut(
        if (DfThemeColors.isDark()) DfIcons.Sun else DfIcons.Moon,
        if (DfThemeColors.isDark()) "فعال‌کردن تم روشن" else "فعال‌کردن تم تاریک",
        toggleTheme,
    )
    if (!agencyName.isNullOrBlank()) {
        HomeHeaderShortcut(DfIcons.Building, "مدیریت آژانس", onAgencyClick)
    } else {
        HomeHeaderShortcut(DfIcons.Users, "مخاطبین", onContactsClick)
    }
    HomeHeaderShortcut(DfIcons.Calendar, "برنامه امروز", onTodayClick)
    HomeHeaderBellButton(notificationCount = notificationCount, onClick = onNotificationsClick)
}

@Composable
private fun HomeHeaderShortcut(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    IconButton(onClick = onClick, modifier = Modifier.size(40.dp)) {
        Icon(imageVector = icon, contentDescription = label,
            tint = DfThemeColors.textSecondary(), modifier = Modifier.size(21.dp))
    }
}

@Composable
private fun HomeHeaderBellButton(
    notificationCount: Int,
    onClick: () -> Unit,
) {
    Box {
        IconButton(
            onClick = onClick,
            modifier = Modifier.size(40.dp),
        ) {
            Icon(imageVector = DfIcons.Bell, contentDescription = "اعلان‌ها",
                tint = DfThemeColors.textSecondary(), modifier = Modifier.size(22.dp))
        }
        if (notificationCount > 0) {
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-2).dp, y = 6.dp)
                    .defaultMinSize(minWidth = 18.dp, minHeight = 18.dp),
                shape = CircleShape,
                color = DfThemeColors.error(),
            ) {
                Text(
                    text = if (notificationCount > 9) {
                        "۹+"
                    } else {
                        DateUtils.toPersianDigits(notificationCount.toString())
                    },
                    style = AppTypography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.Surface,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun HomeHeaderPreview() {
    DivarFilingTheme {
        HomeHeader(
            userName = "حسین قشقایی",
            agencyName = "آژانس نمونه",
            notificationCount = 9,
            onNotificationsClick = {},
            onMenuClick = {},
        )
    }
}
