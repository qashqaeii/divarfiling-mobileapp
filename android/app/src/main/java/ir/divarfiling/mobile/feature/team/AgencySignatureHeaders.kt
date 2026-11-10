package ir.divarfiling.mobile.feature.team

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppElevations
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfBadge
import ir.divarfiling.mobile.core.design.components.DfHubBackButton

enum class AgencyHeaderAccent {
    Dashboard,
    Management,
    Detail,
    Conversation,
}

@Composable
private fun AgencyHeaderAccent.tint(): Color = when (this) {
    AgencyHeaderAccent.Dashboard -> DfThemeColors.primary()
    AgencyHeaderAccent.Management -> DfThemeColors.info()
    AgencyHeaderAccent.Detail -> DfThemeColors.success()
    AgencyHeaderAccent.Conversation -> DfThemeColors.primary()
}

@Composable
fun AgencySectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    icon: ImageVector = DfIcons.Layers,
    accent: AgencyHeaderAccent = AgencyHeaderAccent.Management,
    action: @Composable (() -> Unit)? = null,
) {
    val tint = accent.tint()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = AppSpacing.xs),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f),
        ) {
            AgencyHeaderIconContainer(icon = icon, tint = tint)
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    title,
                    style = AppTypography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = DfThemeColors.textPrimary(),
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        subtitle,
                        style = AppTypography.labelSmall,
                        color = DfThemeColors.textMuted(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        action?.invoke()
    }
}

@Composable
private fun AgencyHeaderIconContainer(
    icon: ImageVector,
    tint: Color,
    size: Dp = 40.dp,
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(AppShapes.IconContainer)
            .background(tint.copy(alpha = 0.12f))
            .border(BorderStroke(1.dp, tint.copy(alpha = 0.2f)), AppShapes.IconContainer),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
    }
}

@Composable
fun AgencyDashboardHeader(
    title: String,
    roleLabel: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    logoUrl: String? = null,
    statusChips: List<String> = emptyList(),
    trailingBadge: String? = null,
) {
    val accent = teamAccentFor(title)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = teamHorizontalPadding())
            .padding(top = AppSpacing.xs, bottom = AppSpacing.sm),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = AppShapes.Hero,
            color = DfThemeColors.surface(),
            border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
            shadowElevation = AppElevations.subtle,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(accent.copy(alpha = 0.1f), Color.Transparent),
                        ),
                    )
                    .padding(AppSpacing.md),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DfHubBackButton(onClick = onBack, compact = true)
                TeamAgencyLogo(agencyName = title, logoUrl = logoUrl, size = 52.dp, accent = accent)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        title,
                        style = AppTypography.pageTitle,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        roleLabel.ifBlank { "عضو آژانس" },
                        style = AppTypography.bodyDescription,
                        color = DfThemeColors.textSecondary(),
                        maxLines = 1,
                    )
                    if (statusChips.isNotEmpty()) {
                        Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                            statusChips.take(3).forEach { chip ->
                                DfBadge(
                                    text = chip,
                                    color = DfThemeColors.primaryContainer(),
                                    textColor = DfThemeColors.primary(),
                                )
                            }
                        }
                    }
                }
                trailingBadge?.let {
                    DfBadge(
                        text = it,
                        color = DfThemeColors.errorContainer(),
                        textColor = DfThemeColors.error(),
                    )
                }
            }
        }
    }
}

@Composable
fun AgencyManagementHeader(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    icon: ImageVector = DfIcons.Users,
    accent: AgencyHeaderAccent = AgencyHeaderAccent.Management,
    dense: Boolean = false,
    actions: @Composable () -> Unit = {},
) {
    val tint = accent.tint()
    val compactWidth = LocalConfiguration.current.screenWidthDp < 380
    Column(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = teamHorizontalPadding())
            .padding(top = AppSpacing.xs, bottom = if (dense) AppSpacing.xs else AppSpacing.sm),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = AppShapes.Hero,
            color = DfThemeColors.surface(),
            border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
            shadowElevation = AppElevations.subtle,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(tint.copy(alpha = 0.11f), Color.Transparent),
                        ),
                    )
                    .padding(
                        horizontal = if (compactWidth) AppSpacing.xs else AppSpacing.sm,
                        vertical = if (dense) AppSpacing.sm else AppSpacing.md,
                    ),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                ) {
                    DfHubBackButton(onClick = onBack, compact = true)
                    AgencyHeaderIconContainer(
                        icon = icon,
                        tint = tint,
                        size = if (compactWidth || dense) 38.dp else 44.dp,
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Text(
                            title,
                            style = if (compactWidth || dense) AppTypography.sectionTitle else AppTypography.pageTitle,
                            fontWeight = FontWeight.Bold,
                            color = DfThemeColors.textPrimary(),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (!subtitle.isNullOrBlank()) {
                            Text(
                                subtitle,
                                style = if (dense) AppTypography.labelLarge else AppTypography.bodyDescription,
                                color = DfThemeColors.textSecondary(),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    if (!compactWidth) actions()
                }
                if (compactWidth) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.CenterEnd,
                    ) {
                        actions()
                    }
                }
            }
        }
    }
}

@Composable
fun AgencyConversationHeader(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onClose: (() -> Unit)? = null,
    actions: @Composable () -> Unit = {},
) {
    AgencyManagementHeader(
        title = title,
        subtitle = subtitle,
        onBack = onClose ?: onBack,
        modifier = modifier,
        icon = DfIcons.MessageCircle,
        accent = AgencyHeaderAccent.Conversation,
        actions = actions,
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AgencyDetailProfileHeader(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    avatarName: String = title,
    avatarUrl: String? = null,
    metadataChips: List<String> = emptyList(),
    subtitle: String? = null,
) {
    val accent = teamAccentFor(avatarName)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = teamHorizontalPadding())
            .padding(top = AppSpacing.xs, bottom = AppSpacing.sm),
    ) {
        Surface(
            shape = AppShapes.Hero,
            color = DfThemeColors.surface(),
            border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
            shadowElevation = AppElevations.subtle,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(accent.copy(alpha = 0.1f), Color.Transparent),
                        ),
                    )
                    .padding(AppSpacing.md),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DfHubBackButton(onClick = onBack, compact = true)
                TeamAvatar(name = avatarName, size = 56.dp, accent = accent)
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        title,
                        style = AppTypography.pageTitle,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            subtitle,
                            style = AppTypography.bodyDescription,
                            color = DfThemeColors.textSecondary(),
                        )
                    }
                    if (metadataChips.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                        ) {
                            metadataChips.take(4).forEach { chip ->
                                DfBadge(
                                    text = chip,
                                    color = DfThemeColors.surfaceVariant(),
                                    textColor = DfThemeColors.textSecondary(),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
