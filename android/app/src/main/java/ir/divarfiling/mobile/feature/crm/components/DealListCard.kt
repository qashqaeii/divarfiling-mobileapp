package ir.divarfiling.mobile.feature.crm.components

import ir.divarfiling.mobile.core.design.components.DfRevealPattern
import ir.divarfiling.mobile.core.design.components.dfMotionReveal

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppElevations
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.components.DfAdaptiveKpiRow
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.DivarFilingTheme
import ir.divarfiling.mobile.core.design.FormatUtils
import ir.divarfiling.mobile.core.network.DealDto

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DealListCard(
    deal: DealDto,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    stageDef: ir.divarfiling.mobile.core.network.DealStageDefDto? = null,
) {
    val stage = deal.stage ?: "سرنخ"
    val stageColors = DealUiUtils.dealStageColors(stage, stageDef)
    val progress = DealsFilters.progressPercent(deal)
    val (jalaliDate, jalaliTime) = DealsFilters.splitDateTime(deal.updatedAt)
    val next = nextActionCompactLabel(deal)

    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().dfMotionReveal(DfRevealPattern.SoftScale),
        shape = AppShapes.Card,
        color = DfThemeColors.surface(),
        border = BorderStroke(1.dp, DfThemeColors.cardOutline()),
        shadowElevation = if (DfThemeColors.isDark()) AppElevations.none else AppElevations.subtle,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier.fillMaxWidth().height(3.dp).background(
                    Brush.horizontalGradient(
                        listOf(stageColors.first, stageColors.first.copy(alpha = 0.24f))
                    )
                ),
            )
            Column(
                modifier = Modifier.fillMaxWidth().padding(AppSpacing.md),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(
                            progress = { progress.coerceIn(0, 100) / 100f },
                            modifier = Modifier.size(56.dp),
                            color = stageColors.first,
                            trackColor = DfThemeColors.surfaceVariant(),
                            strokeWidth = 3.dp,
                            strokeCap = StrokeCap.Round,
                        )
                        ir.divarfiling.mobile.core.design.components.AppAvatar(
                            resolved = ir.divarfiling.mobile.core.avatar.AvatarResolver.resolveContact(
                                deal.customerName, null,
                            ),
                            size = ir.divarfiling.mobile.core.design.components.AppAvatarSize.Small,
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Text(
                            deal.title.ifBlank { "معامله بدون عنوان" },
                            style = AppTypography.cardTitle,
                            fontWeight = FontWeight.Bold,
                            color = DfThemeColors.textPrimary(),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        deal.customerName?.takeIf { it.isNotBlank() }?.let {
                            Text(
                                "مخاطب: $it",
                                style = AppTypography.labelSmall,
                                color = DfThemeColors.textSecondary(),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    Icon(
                        DfIcons.ChevronLeft, contentDescription = "مشاهده جزئیات معامله",
                        tint = DfThemeColors.textMuted(), modifier = Modifier.size(20.dp),
                    )
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                ) {
                    DealStageBadge(stage, stageColors)
                    if (deal.isStale) {
                        Surface(shape = AppShapes.Chip, color = DfThemeColors.warningContainer()) {
                            Row(
                                modifier = Modifier.padding(horizontal = AppSpacing.xs, vertical = 5.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    DfIcons.Clock, contentDescription = null,
                                    tint = DfThemeColors.warning(), modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    "نیاز به پیگیری · ${ir.divarfiling.mobile.core.design.DateUtils.toPersianDigits(deal.daysInStage.toString())} روز",
                                    style = AppTypography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = DfThemeColors.onWarning(),
                                )
                            }
                        }
                    }
                }
                deal.propertyTitle?.takeIf { it.isNotBlank() }?.let { property ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            DfIcons.Building, contentDescription = null,
                            tint = DfThemeColors.textMuted(), modifier = Modifier.size(15.dp),
                        )
                        Text(
                            property,
                            style = AppTypography.labelSmall,
                            color = DfThemeColors.textSecondary(),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                DfAdaptiveKpiRow(preferredColumns = 3) {
                    DealListMetric(
                        label = "ارزش معامله",
                        value = deal.amount?.let { FormatUtils.formatPriceShort(it) + " تومان" } ?: "تعیین نشده",
                        icon = DfIcons.Layers,
                        modifier = Modifier.weight(1f),
                    )
                    DealListMetric(
                        label = if (deal.advisorCommission?.takeIf { it > 0 } != null)
                            "سهم شما" else "کمیسیون",
                        value = if (deal.hasCommissionDisplay()) {
                            FormatUtils.formatPriceShort(
                                deal.advisorCommission?.takeIf { it > 0 }
                                    ?: deal.displayCommissionTotal()
                            ) + " تومان"
                        } else "تعیین نشده",
                        icon = DfIcons.Coins,
                        modifier = Modifier.weight(1f),
                    )
                    DealListMetric(
                        label = "احتمال بستن",
                        value = "${ir.divarfiling.mobile.core.design.DateUtils.toPersianDigits(progress.toString())}٪",
                        icon = DfIcons.Percent,
                        modifier = Modifier.weight(1f),
                    )
                }
                HorizontalDivider(color = DfThemeColors.outlineSubtle())
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        DfIcons.ListTodo, contentDescription = null,
                        tint = DfThemeColors.primary(), modifier = Modifier.size(16.dp),
                    )
                    Text(
                        next ?: "اقدام بعدی تعیین نشده",
                        style = AppTypography.labelSmall,
                        fontWeight = if (next != null) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (deal.nextAction?.isOverdue == true)
                            DfThemeColors.onWarning() else DfThemeColors.textSecondary(),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        listOf(jalaliDate, jalaliTime).filter { it != "—" }.joinToString(" · "),
                        style = AppTypography.labelSmall,
                        color = DfThemeColors.textMuted(),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun DealListMetric(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = AppShapes.CardSmall,
        color = DfThemeColors.surfaceVariant().copy(alpha = 0.48f),
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(
                horizontal = AppSpacing.xs, vertical = AppSpacing.sm,
            ),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    icon, contentDescription = null,
                    tint = DfThemeColors.primary(), modifier = Modifier.size(13.dp),
                )
                Text(
                    label, style = AppTypography.labelSmall,
                    color = DfThemeColors.textSecondary(),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                value,
                style = AppTypography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = DfThemeColors.textPrimary(),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun DealStageBadge(
    stage: String,
    colors: Pair<Color, Color>,
) {
    Surface(shape = AppShapes.Chip, color = colors.second) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(colors.first),
            )
            Text(
                text = stage,
                style = AppTypography.labelSmall,
                color = colors.first,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun DealListCardPreview() {
    DivarFilingTheme {
        DealListCard(
            deal = DealDto(
                id = 1,
                title = "فروش آپارتمان ۱۲۰ متری",
                stage = "مذاکره",
                amount = 12_500_000_000,
                customerName = "رضا محمدی",
                propertyTitle = "ولنجک — ۱۲۰ متر",
                probability = 40,
                commissionAmount = 125_000_000,
                updatedAt = "2026-06-28T14:30:00Z",
            ),
            onClick = {},
            modifier = Modifier.padding(AppSpacing.screenHorizontal),
        )
    }
}
