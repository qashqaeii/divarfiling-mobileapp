package ir.divarfiling.mobile.core.design.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.annotation.DrawableRes
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppColors
import ir.divarfiling.mobile.core.design.DfComponentSpec
import ir.divarfiling.mobile.core.design.AppElevations
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import androidx.compose.ui.tooling.preview.Preview
import ir.divarfiling.mobile.core.design.DfAnimation
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.DivarFilingTheme

data class DfNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector? = null,
    @DrawableRes val iconRes: Int? = null,
    val isCenter: Boolean = false,
    val badge: Int? = null,
)

@Composable
fun DfBottomNavigation(
    items: List<DfNavItem>,
    selectedRoute: String,
    onItemClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    // The system navigation inset belongs to the bar, not each tab. Keep the
    // five real destinations evenly sized even when labels have different widths.
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding(),
        color = DfThemeColors.surface(),
        tonalElevation = 0.dp,
    ) {
        Column {
            androidx.compose.material3.HorizontalDivider(
                thickness = 0.5.dp,
                color = DfThemeColors.outlineSubtle(),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = AppSpacing.bottomNavHeight)
                    .padding(horizontal = AppSpacing.xxs, vertical = AppSpacing.xxs),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items.forEach { item ->
                    DfSideNavItem(
                        item = item,
                        isSelected = selectedRoute == item.route,
                        onClick = { onItemClick(item.route) },
                        isCenter = item.isCenter,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun DfSideNavItem(
    item: DfNavItem,
    isSelected: Boolean,
    onClick: () -> Unit,
    isCenter: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val tint = if (isSelected) DfThemeColors.primary() else DfThemeColors.textSecondary()
    val tabLabel = item.badge?.takeIf { it > 0 }?.let { count ->
        "${item.label}، ${if (count > 9) "۹+" else DateUtils.toPersianDigits(count.toString())} اعلان"
    } ?: item.label
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .defaultMinSize(minHeight = AppSpacing.bottomNavItemMinHeight)
            .clip(AppShapes.Chip)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true),
                role = Role.Tab,
                onClick = onClick,
            )
            .semantics(mergeDescendants = true) {
                selected = isSelected
                contentDescription = tabLabel
            }
            .padding(horizontal = 2.dp, vertical = 2.dp),
    ) {
        Box(modifier = Modifier.size(32.dp), contentAlignment = Alignment.Center) {
            if (item.iconRes != null) {
                DfDecorImage(
                    resId = item.iconRes,
                    size = if (isCenter) DfDecorSize.NavCenter else DfDecorSize.NavSide,
                    contentDescription = null,
                    alpha = if (isSelected) 1f else 0.72f,
                )
            } else if (item.icon != null) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(if (isCenter) 26.dp else 22.dp),
                )
            }
            item.badge?.takeIf { it > 0 }?.let { count ->
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 4.dp, y = (-3).dp)
                        .defaultMinSize(minWidth = 18.dp, minHeight = 18.dp)
                        .clip(CircleShape)
                        .background(DfThemeColors.errorContainer()),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (count > 9) "۹+" else DateUtils.toPersianDigits(count.toString()),
                        style = AppTypography.labelSmall,
                        color = DfThemeColors.onErrorContainer(),
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                    )
                }
            }
        }
        Text(
            text = item.label,
            style = AppTypography.bottomNav,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
            color = tint,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .padding(top = 1.dp)
                .fillMaxWidth(),
        )
        Box(
            modifier = Modifier
                .padding(top = 3.dp)
                .size(
                    width = AppSpacing.bottomNavIndicatorWidth,
                    height = AppSpacing.bottomNavIndicatorHeight,
                )
                .clip(CircleShape)
                .background(if (isSelected) tint else Color.Transparent),
        )
    }
}

@Composable
fun DfAnimatedCounter(
    target: Int,
    modifier: Modifier = Modifier,
    style: androidx.compose.ui.text.TextStyle = AppTypography.statNumber,
    color: Color = DfThemeColors.textPrimary(),
) {
    val animated by animateIntAsState(
        targetValue = target,
        animationSpec = DfAnimation.springSnappy(),
        label = "counter",
    )
    Text(
        text = animated.toString(),
        style = style,
        color = color,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DfPremiumCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    containerColor: Color = DfThemeColors.surface(),
    content: @Composable () -> Unit,
) {
    // Cards can be repeated in long lists; avoid per-item reveal transforms.
    val cardModifier = modifier.fillMaxWidth()
    val elevation = AppElevations.none
    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = cardModifier,
            shape = AppShapes.Card,
            color = containerColor,
            border = BorderStroke(1.dp, DfThemeColors.cardOutline()),
            shadowElevation = elevation,
            tonalElevation = 0.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(AppSpacing.cardPadding),
                verticalArrangement = Arrangement.spacedBy(0.dp),
            ) {
                DfRevealContent(content)
            }
        }
    } else {
        Surface(
            modifier = cardModifier,
            shape = AppShapes.Card,
            color = containerColor,
            border = BorderStroke(1.dp, DfThemeColors.cardOutline()),
            shadowElevation = elevation,
            tonalElevation = 0.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(AppSpacing.cardPadding),
                verticalArrangement = Arrangement.spacedBy(0.dp),
            ) {
                DfRevealContent(content)
            }
        }
    }
}

@Composable
fun DfSectionTitle(
    title: String,
    badge: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth().dfMotionReveal(DfRevealPattern.Progressive),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier.weight(1f, fill = false),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                style = AppTypography.sectionTitle,
                fontWeight = FontWeight.Bold,
                color = DfThemeColors.textPrimary(),
                modifier = Modifier.weight(1f, fill = false),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            badge?.let {
                Surface(
                    shape = AppShapes.Chip,
                    color = DfThemeColors.primaryContainer(),
                ) {
                    Text(
                        text = it,
                        modifier = Modifier.padding(horizontal = AppSpacing.xs, vertical = 2.dp),
                        style = AppTypography.labelSmall,
                        color = DfThemeColors.onPrimaryContainer(),
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                    )
                }
            }
        }
        if (actionLabel != null && onAction != null) {
            Surface(
                onClick = onAction,
                shape = AppShapes.Chip,
                color = DfThemeColors.primaryContainer(),
                modifier = Modifier.widthIn(max = 128.dp).defaultMinSize(minHeight = 48.dp),
            ) {
                Box(Modifier.padding(horizontal = 10.dp, vertical = 6.dp), contentAlignment = Alignment.Center) {
                    Text(
                        text = actionLabel,
                        style = AppTypography.labelSmall,
                        color = DfThemeColors.onPrimaryContainer(),
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
fun DfShimmerBox(
    modifier: Modifier = Modifier,
) {
    // Static skeleton: loading remains explicit, with no per-item infinite animation.
    // Legacy name retained for callers; reduced-motion users see the same calm placeholder.
    Box(
        modifier = modifier
            .clip(AppShapes.CardSmall)
            .background(DfThemeColors.surfaceVariant()),
    )
}

@Preview(showBackground = true, widthDp = 360, name = "BottomNav 360")
@Preview(showBackground = true, widthDp = 390, name = "BottomNav 390")
@Preview(showBackground = true, widthDp = 412, name = "BottomNav 412")
@Composable
private fun DfBottomNavigationPreview() {
    DivarFilingTheme {
        DfBottomNavigation(
            items = listOf(
                DfNavItem("filing", "فایلینگ", iconRes = DfDecorIcons.Folder),
                DfNavItem("contacts", "مخاطبین", iconRes = DfDecorIcons.Users),
                DfNavItem("home", "میزکار", iconRes = DfDecorIcons.House, isCenter = true),
                DfNavItem("today", "امروز", iconRes = DfDecorIcons.Handshake),
                DfNavItem("more", "بیشتر", iconRes = DfDecorIcons.Layers),
            ),
            selectedRoute = "home",
            onItemClick = {},
        )
    }
}
