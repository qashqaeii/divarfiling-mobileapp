package ir.divarfiling.mobile.feature.team

import ir.divarfiling.mobile.core.design.components.dfMotionReveal

import ir.divarfiling.mobile.core.design.components.DfRevealPattern

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfAsyncImage
import ir.divarfiling.mobile.core.design.components.DfBadge
import ir.divarfiling.mobile.core.design.components.DfHubBackButton
import ir.divarfiling.mobile.core.image.ImageUrlFormatter

@Composable
fun AgencyHubHeader(
    agencyName: String,
    logoUrl: String?,
    roleLabel: String,
    unreadTotal: Int,
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val accent = teamAccentFor(agencyName)
    val role = roleLabel.trim().ifBlank { "عضو آژانس" }
    val isManager = role.contains("مدیر") || role.contains("مالک") || role.contains("admin", ignoreCase = true) || role.contains("owner", ignoreCase = true)
    val roleContext = if (isManager) "مدیریت و هماهنگی تیم" else "فضای همکاری آژانس"
    Column(
        modifier = modifier
            .fillMaxWidth()
            .dfMotionReveal(DfRevealPattern.Split)
            .statusBarsPadding()
            .padding(horizontal = teamHorizontalPadding())
            .padding(top = AppSpacing.xs, bottom = AppSpacing.xs),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(AppShapes.Hero)
                .background(
                    Brush.linearGradient(
                        listOf(
                            accent.copy(alpha = 0.13f),
                            DfThemeColors.surface().copy(alpha = 0.98f),
                            DfThemeColors.surface(),
                        ),
                    ),
                )
                .border(BorderStroke(1.dp, accent.copy(alpha = 0.15f)), AppShapes.Hero)
                .padding(AppSpacing.md),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (onBack != null) {
                    DfHubBackButton(onClick = onBack, compact = true)
                }
                TeamAgencyLogo(
                    agencyName = agencyName,
                    logoUrl = logoUrl,
                    size = 52.dp,
                    accent = accent,
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        text = "فضای آژانس",
                        style = AppTypography.labelSmall,
                        color = accent,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = agencyName,
                        style = AppTypography.pageTitle,
                        fontWeight = FontWeight.Bold,
                        color = DfThemeColors.textPrimary(),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DfBadge(
                    text = role,
                    color = accent.copy(alpha = 0.13f),
                    textColor = accent,
                )
                Text(
                    text = roleContext,
                    style = AppTypography.labelSmall,
                    color = DfThemeColors.textSecondary(),
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (unreadTotal > 0) {
                    DfBadge(
                        text = "${ir.divarfiling.mobile.core.design.DateUtils.toPersianDigits(unreadTotal.coerceAtMost(99).toString())}${if (unreadTotal > 99) "+" else ""} جدید",
                        color = DfThemeColors.errorContainer(),
                        textColor = DfThemeColors.error(),
                    )
                }
            }
        }
    }
}

@Composable
fun TeamAgencyLogo(
    agencyName: String,
    logoUrl: String?,
    size: androidx.compose.ui.unit.Dp,
    accent: androidx.compose.ui.graphics.Color = teamAccentFor(agencyName),
    modifier: Modifier = Modifier,
) {
    val resolvedUrl = remember(logoUrl) { ImageUrlFormatter.normalize(logoUrl) }
    val shape = RoundedCornerShape(14.dp)
    if (resolvedUrl != null) {
        DfAsyncImage(
            url = resolvedUrl,
            modifier = modifier
                .size(size)
                .border(BorderStroke(1.dp, DfThemeColors.outlineSubtle()), shape),
            shape = shape,
            contentDescription = agencyName,
        )
    } else {
        TeamAvatar(
            name = agencyName,
            size = size,
            accent = accent,
            modifier = modifier,
        )
    }
}
