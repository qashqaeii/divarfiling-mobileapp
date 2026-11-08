package ir.divarfiling.mobile.feature.filing.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppColors
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfAnimation
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.DivarFilingTheme
import ir.divarfiling.mobile.core.design.components.dfReveal
import ir.divarfiling.mobile.core.design.components.rememberDfReveal

@Composable
fun FilingHubHeader(
    userName: String,
    notificationCount: Int,
    onNotificationsClick: () -> Unit,
    onMenuClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val firstName = userName.trim().substringBefore(' ').ifBlank { userName.trim() }
    val reveal = rememberDfReveal(index = 0, offsetY = 8f, initialScale = 0.985f)
    val badgePulse by animateFloatAsState(
        targetValue = if (notificationCount > 0) 1f else 0.92f,
        animationSpec = DfAnimation.springSnappy(),
        label = "filingBadgePulse",
    )
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = AppSpacing.screenHorizontal)
            .padding(top = AppSpacing.xs, bottom = AppSpacing.xxs)
            .dfReveal(reveal),
        shape = FilingChrome.shape,
        color = FilingChrome.surface(),
        shadowElevation = FilingChrome.elevation,
        border = FilingChrome.border(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.md, vertical = AppSpacing.sm),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = DfThemeColors.primary().copy(alpha = 0.12f),
                modifier = Modifier.size(36.dp),
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Icon(
                        imageVector = DfIcons.Folder,
                        contentDescription = null,
                        tint = DfThemeColors.primary(),
                        modifier = Modifier
                            .size(18.dp)
                            .graphicsLayer {
                                alpha = 0.55f + (reveal.alpha * 0.45f)
                                scaleX = 0.92f + (reveal.scale * 0.08f)
                                scaleY = 0.92f + (reveal.scale * 0.08f)
                            },
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = "فایلینگ دیوار",
                    style = AppTypography.sectionTitle,
                    fontWeight = FontWeight.Bold,
                    color = DfThemeColors.textPrimary(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (firstName.isNotBlank()) {
                        "پوشه‌های استخراج‌شده · $firstName"
                    } else {
                        "پوشه‌های استخراج‌شده"
                    },
                    style = AppTypography.meta,
                    color = DfThemeColors.textSecondary(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            FilingHeaderBellButton(
                notificationCount = notificationCount,
                badgeScale = badgePulse,
                onClick = onNotificationsClick,
            )
            IconButton(
                onClick = onMenuClick,
                modifier = Modifier.size(40.dp),
            ) {
                Icon(
                    imageVector = DfIcons.Menu,
                    contentDescription = "منو",
                    tint = DfThemeColors.textSecondary(),
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun FilingHeaderBellButton(
    notificationCount: Int,
    badgeScale: Float,
    onClick: () -> Unit,
) {
    Box {
        IconButton(
            onClick = onClick,
            modifier = Modifier.size(40.dp),
        ) {
            Icon(
                imageVector = DfIcons.Bell,
                contentDescription = "اعلان‌ها",
                tint = DfThemeColors.textSecondary(),
                modifier = Modifier.size(20.dp),
            )
        }
        if (notificationCount > 0) {
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-2).dp, y = 4.dp)
                    .defaultMinSize(minWidth = 16.dp, minHeight = 16.dp)
                    .scale(badgeScale),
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
private fun FilingHubHeaderPreview() {
    DivarFilingTheme {
        FilingHubHeader(
            userName = "حسین",
            notificationCount = 9,
            onNotificationsClick = {},
            onMenuClick = {},
        )
    }
}
