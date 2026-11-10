package ir.divarfiling.mobile.feature.home.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import ir.divarfiling.mobile.core.avatar.AvatarResolver
import ir.divarfiling.mobile.core.design.AppColors
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.DivarFilingTheme
import ir.divarfiling.mobile.core.design.components.AppAvatar
import ir.divarfiling.mobile.core.design.components.AppAvatarSize
import ir.divarfiling.mobile.core.design.components.DfDecorIcons
import ir.divarfiling.mobile.core.design.components.DfDecorImage
import ir.divarfiling.mobile.core.design.components.dfReveal
import ir.divarfiling.mobile.core.design.components.rememberDfReveal
import ir.divarfiling.mobile.core.network.UserDto

@Composable
fun HomeHeader(
    userName: String,
    notificationCount: Int,
    onNotificationsClick: () -> Unit,
    onMenuClick: () -> Unit,
    onAgencyClick: () -> Unit = {},
    modifier: Modifier = Modifier,
    agencyName: String? = null,
    avatarUrl: String? = null,
    avatarKey: String? = null,
    hasCustomAvatar: Boolean = false,
) {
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
    val subtitle = buildString {
        append(dateLabel)
        agencyName?.takeIf { it.isNotBlank() }?.let { agency ->
            append(" · ")
            append(agency)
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

    val reveal = rememberDfReveal(index = 0, offsetY = 8f, initialScale = 0.985f)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = AppSpacing.screenHorizontal)
            .padding(top = AppSpacing.xs, bottom = AppSpacing.xxs)
            .dfReveal(reveal),
        shape = HomeChrome.shape,
        color = HomeChrome.surface(),
        shadowElevation = HomeChrome.elevation,
        border = HomeChrome.border(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.md, vertical = AppSpacing.sm),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .semantics { contentDescription = "پروفایل و تنظیمات" }
                    .clickable(onClick = onMenuClick),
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
                    Surface(
                        onClick = onAgencyClick,
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(10.dp),
                        color = DfThemeColors.primaryContainer(),
                        modifier = Modifier.defaultMinSize(minHeight = 36.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = DfIcons.Building,
                                contentDescription = null,
                                tint = DfThemeColors.primary(),
                                modifier = Modifier.size(16.dp),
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
            }
            HomeHeaderBellButton(
                notificationCount = notificationCount,
                onClick = onNotificationsClick,
            )
        }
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
            modifier = Modifier.size(44.dp),
        ) {
            DfDecorImage(
                resId = DfDecorIcons.Bell,
                size = 22.dp,
                contentDescription = "اعلان‌ها",
            )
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
