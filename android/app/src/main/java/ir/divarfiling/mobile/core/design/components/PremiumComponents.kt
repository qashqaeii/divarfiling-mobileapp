package ir.divarfiling.mobile.core.design.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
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
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .shadow(
                elevation = AppElevations.navBar,
                shape = AppShapes.BottomNav,
                ambientColor = DfThemeColors.shadow(),
                spotColor = DfThemeColors.primary().copy(alpha = 0.08f),
            ),
        shape = AppShapes.BottomNav,
        color = DfThemeColors.surface().copy(alpha = 0.98f),
        tonalElevation = 0.dp,
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle().copy(alpha = 0.65f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(AppSpacing.bottomNavHeight)
                .padding(horizontal = AppSpacing.xxs, vertical = AppSpacing.xxs),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEach { item ->
                if (item.isCenter) {
                    DfCenterNavItem(
                        item = item,
                        isSelected = selectedRoute == item.route,
                        onClick = { onItemClick(item.route) },
                    )
                } else {
                    DfSideNavItem(
                        item = item,
                        isSelected = selectedRoute == item.route,
                        onClick = { onItemClick(item.route) },
                    )
                }
            }
        }
    }
}

@Composable
private fun DfCenterNavItem(
    item: DfNavItem,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.04f else 1f,
        animationSpec = DfAnimation.springSnappy(),
        label = "centerNavScale",
    )
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .widthIn(min = 56.dp, max = 72.dp)
            .defaultMinSize(minHeight = 56.dp),
    ) {
        Box(
            modifier = Modifier
                .scale(scale)
                .size(DfComponentSpec.MinTouchTargetDp.dp)
                .semantics {
                    role = Role.Tab
                    selected = isSelected
                    contentDescription = item.label
                }
                .shadow(
                    elevation = if (isSelected) AppElevations.raised else AppElevations.subtle,
                    shape = CircleShape,
                    ambientColor = DfThemeColors.primary().copy(alpha = 0.18f),
                )
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        listOf(AppColors.PurpleGradientStart, AppColors.PurpleGradientEnd),
                    ),
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(color = Color.White),
                    onClick = onClick,
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (item.iconRes != null) {
                DfDecorImage(
                    resId = item.iconRes,
                    size = DfDecorSize.NavCenter,
                    contentDescription = item.label,
                )
            } else {
                Icon(
                    imageVector = item.icon!!,
                    contentDescription = item.label,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
        Text(
            text = item.label,
            style = AppTypography.bottomNav,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
            color = if (isSelected) DfThemeColors.primary() else DfThemeColors.textMuted(),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .padding(top = AppSpacing.xxs)
                .fillMaxWidth(),
        )
    }
}

@Composable
private fun DfSideNavItem(
    item: DfNavItem,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val tint = if (isSelected) DfThemeColors.primary() else DfThemeColors.textMuted().copy(alpha = 0.72f)
    val tabLabel = item.badge?.takeIf { it > 0 }?.let { count ->
        "${item.label}، ${if (count > 9) "9+" else count} اعلان"
    } ?: item.label
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .widthIn(min = 52.dp, max = 72.dp)
            .defaultMinSize(minHeight = DfComponentSpec.MinTouchTargetDp.dp)
            .clip(AppShapes.Chip)
            .semantics {
                role = Role.Tab
                selected = isSelected
                contentDescription = tabLabel
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true),
                onClick = onClick,
            )
            .padding(horizontal = AppSpacing.xxs, vertical = AppSpacing.xxs),
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (isSelected) {
                Box(
                    modifier = Modifier
                        .size(width = 40.dp, height = 28.dp)
                        .clip(AppShapes.Chip)
                        .background(DfThemeColors.primaryContainer().copy(alpha = 0.85f)),
                )
            }
            if (item.iconRes != null) {
                DfDecorImage(
                    resId = item.iconRes,
                    size = DfDecorSize.NavSide,
                    contentDescription = item.label,
                    alpha = if (isSelected) 1f else 0.55f,
                )
            } else {
                Icon(
                    imageVector = item.icon!!,
                    contentDescription = item.label,
                    tint = tint,
                    modifier = Modifier.size(22.dp),
                )
            }
            item.badge?.takeIf { it > 0 }?.let { count ->
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 6.dp, y = (-4).dp)
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(AppColors.Rose),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (count > 9) "9+" else count.toString(),
                        style = AppTypography.labelSmall,
                        color = Color.White,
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
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .padding(top = AppSpacing.xxs)
                .fillMaxWidth(),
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
    val cardModifier = modifier
        .fillMaxWidth()
        .shadow(AppElevations.card, AppShapes.Card, ambientColor = DfThemeColors.shadow())
    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = cardModifier,
            shape = AppShapes.Card,
            color = containerColor,
            border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(AppSpacing.cardPadding),
                verticalArrangement = Arrangement.spacedBy(0.dp),
            ) {
                content()
            }
        }
    } else {
        Surface(
            modifier = cardModifier,
            shape = AppShapes.Card,
            color = containerColor,
            border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(AppSpacing.cardPadding),
                verticalArrangement = Arrangement.spacedBy(0.dp),
            ) {
                content()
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
        modifier = modifier.fillMaxWidth(),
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
                fontWeight = FontWeight.SemiBold,
                color = DfThemeColors.textPrimary(),
                maxLines = 1,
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
            Text(
                text = actionLabel,
                style = AppTypography.bodyDescription,
                color = DfThemeColors.primary(),
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .padding(start = AppSpacing.sm)
                    .clickable(onClick = onAction),
            )
        }
    }
}

@Composable
fun DfShimmerBox(
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val offset by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "shimmerOffset",
    )
    val brush = Brush.linearGradient(
        colors = listOf(
            DfThemeColors.surfaceVariant(),
            DfThemeColors.outlineSubtle(),
            DfThemeColors.surfaceVariant(),
        ),
        start = Offset(offset - 300f, 0f),
        end = Offset(offset, 0f),
    )
    Box(
        modifier = modifier
            .clip(AppShapes.CardSmall)
            .background(brush),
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
