package ir.divarfiling.mobile.feature.home.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppColors
import ir.divarfiling.mobile.core.design.AppElevations
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.DivarFilingTheme
import ir.divarfiling.mobile.core.design.components.DfDecorIcons
import ir.divarfiling.mobile.core.design.components.DfDecorImage

@Composable
fun HomeHeader(
    userName: String,
    notificationCount: Int,
    onNotificationsClick: () -> Unit,
    onMenuClick: () -> Unit,
    modifier: Modifier = Modifier,
    agencyName: String? = null,
) {
    val firstName = userName.trim().substringBefore(' ').ifBlank { userName.trim() }
    val subtitle = agencyName?.takeIf { it.isNotBlank() } ?: "میزکار فایلینگ دیوار"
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

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = AppSpacing.screenHorizontal)
            .padding(top = AppSpacing.xs, bottom = AppSpacing.xxs),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = AppShapes.Hero,
            color = DfThemeColors.surface(),
            shadowElevation = AppElevations.subtle,
            border = BorderStroke(1.dp, DfThemeColors.primary().copy(alpha = 0.14f)),
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .width(3.dp)
                        .height(68.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(AppColors.PurpleGradientStart, AppColors.PurpleDark),
                            ),
                            AppShapes.Chip,
                        ),
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 6.dp, end = 6.dp)
                        .size(56.dp)
                        .background(
                            DfThemeColors.primary().copy(alpha = 0.05f),
                            CircleShape,
                        ),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = AppSpacing.md + 4.dp,
                            end = AppSpacing.sm,
                            top = AppSpacing.md,
                            bottom = AppSpacing.md,
                        ),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.xxs),
                    ) {
                        Text(
                            text = "میزکار",
                            style = AppTypography.meta,
                            fontWeight = FontWeight.SemiBold,
                            color = DfThemeColors.primary(),
                            maxLines = 1,
                        )
                        Text(
                            text = greeting,
                            style = AppTypography.pageTitle,
                            fontWeight = FontWeight.Bold,
                            color = DfThemeColors.textPrimary(),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = subtitle,
                                style = AppTypography.meta,
                                color = DfThemeColors.textSecondary(),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false),
                            )
                            Surface(
                                shape = AppShapes.Chip,
                                color = DfThemeColors.primaryContainer().copy(alpha = 0.55f),
                            ) {
                                Text(
                                    text = dateLabel,
                                    style = AppTypography.labelSmall,
                                    fontWeight = FontWeight.Medium,
                                    color = DfThemeColors.onPrimaryContainer(),
                                    maxLines = 1,
                                    modifier = Modifier.padding(
                                        horizontal = AppSpacing.xs,
                                        vertical = 3.dp,
                                    ),
                                )
                            }
                        }
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        HomeHeaderAvatar(userName = userName)
                        HomeHeaderActionButton(
                            iconRes = DfDecorIcons.Bell,
                            contentDescription = "اعلان‌ها",
                            onClick = onNotificationsClick,
                            badgeCount = notificationCount,
                        )
                        HomeHeaderActionButton(
                            icon = DfIcons.Menu,
                            contentDescription = "تنظیمات",
                            onClick = onMenuClick,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeHeaderAvatar(userName: String) {
    val initial = userName.trim().firstOrNull()?.toString().orEmpty().ifBlank { "؟" }
    Box(
        modifier = Modifier
            .size(40.dp)
            .defaultMinSize(minWidth = 40.dp, minHeight = 40.dp)
            .clip(CircleShape)
            .background(DfThemeColors.primaryContainer())
            .border(1.dp, DfThemeColors.primary().copy(alpha = 0.18f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = initial,
            style = AppTypography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = DfThemeColors.primary(),
        )
    }
}

@Composable
private fun HomeHeaderActionButton(
    contentDescription: String,
    onClick: () -> Unit,
    icon: ImageVector? = null,
    @DrawableRes iconRes: Int? = null,
    badgeCount: Int = 0,
) {
    Box {
        IconButton(
            onClick = onClick,
            modifier = Modifier.size(48.dp),
        ) {
            when {
                iconRes != null -> DfDecorImage(
                    resId = iconRes,
                    size = 22.dp,
                    contentDescription = contentDescription,
                )
                icon != null -> Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = DfThemeColors.textSecondary(),
                    modifier = Modifier.size(22.dp),
                )
            }
        }
        if (badgeCount > 0) {
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-4).dp, y = 6.dp)
                    .defaultMinSize(minWidth = 18.dp, minHeight = 18.dp),
                shape = CircleShape,
                color = DfThemeColors.error(),
            ) {
                Text(
                    text = if (badgeCount > 9) "۹+" else DateUtils.toPersianDigits(badgeCount.toString()),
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
