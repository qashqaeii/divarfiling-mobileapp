package ir.divarfiling.mobile.feature.team

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppElevations
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfBadge
import ir.divarfiling.mobile.core.design.components.DfPrimaryButton
import ir.divarfiling.mobile.core.network.AgencyContractListItemDto
import ir.divarfiling.mobile.core.network.ContractListStatsDto
import ir.divarfiling.mobile.feature.contracts.ContractSummaryTab
import ir.divarfiling.mobile.feature.contracts.ContractsKpiDashboard

@Composable
fun AgencyContractsStatsRow(
    stats: ContractListStatsDto,
    selectedTab: ContractSummaryTab,
    onTabSelected: (ContractSummaryTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    ContractsKpiDashboard(
        stats = stats,
        selectedTab = selectedTab,
        onTabSelected = onTabSelected,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AgencyContractListCard(
    item: AgencyContractListItemDto,
    onClick: () -> Unit,
    onPrimaryAction: () -> Unit = onClick,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val statusColors = agencyContractStatusColors(item.statusLabel)
    val headline = item.title.ifBlank { item.internalNumber }.ifBlank { item.contractTypeLabel }
    val typeIcon = agencyContractTypeIcon(item.contractType)
    val accent = statusColors.second
    val showCta = item.nextAction.label.isNotBlank() && item.nextAction.nativeTarget.isNotBlank()

    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = AppShapes.CardSmall,
        color = DfThemeColors.surface(),
        shadowElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(AppSpacing.sm),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                verticalAlignment = Alignment.Top,
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(typeIcon, contentDescription = null, tint = DfThemeColors.textSecondary(), modifier = Modifier.size(20.dp))
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(headline, style = AppTypography.cardTitle, color = DfThemeColors.textPrimary())
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (item.contractTypeLabel.isNotBlank()) Text(item.contractTypeLabel,
                            style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                        if (item.statusLabel.isNotBlank()) Row(verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Box(Modifier.size(6.dp).clip(CircleShape).background(accent))
                            Text(item.statusLabel, style = AppTypography.labelLarge, color = accent)
                        }
                    }
                    if (item.internalNumber.isNotBlank() && headline != item.internalNumber)
                        Text(item.internalNumber, style = AppTypography.meta, color = DfThemeColors.textSecondary())
                    if (item.advisorName.isNotBlank()) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            TeamAvatar(name = item.advisorName, size = 22.dp, accent = accent)
                            Text(
                                item.advisorName,
                                style = AppTypography.labelSmall,
                                color = DfThemeColors.textSecondary(),
                            )
                        }
                    }
                    if (!compact) {
                        if (item.primaryParty.isNotBlank()) {
                            Text(
                                "طرف: ${item.primaryParty}",
                                style = AppTypography.bodyDescription,
                                color = DfThemeColors.textSecondary(),
                            )
                        }
                        val meta = buildList {
                            if (item.signatureStatus.isNotBlank() && item.signatureStatus != "—") {
                                add(item.signatureStatus)
                            }
                            if (item.currentVersionNumber > 0) {
                                add("نسخه ${DateUtils.toPersianDigits(item.currentVersionNumber.toString())}")
                            }
                        }.joinToString(" · ")
                        if (meta.isNotBlank()) {
                            Text(
                                meta,
                                style = AppTypography.labelSmall,
                                color = DfThemeColors.textMuted(),
                            )
                        }
                    }
                }
            }
            if (showCta && !compact) {
                HorizontalDivider(color = DfThemeColors.outlineSubtle())
                androidx.compose.material3.TextButton(onClick = onPrimaryAction, modifier = Modifier.padding(horizontal = AppSpacing.sm)) { Text(item.nextAction.label) }
            }
        }
    }
}

private fun agencyContractTypeIcon(contractType: String): ImageVector = when (contractType) {
    "lease" -> DfIcons.Home
    "jv" -> DfIcons.Layers
    else -> DfIcons.Handshake
}

@Composable
@ReadOnlyComposable
private fun agencyContractStatusColors(
    statusLabel: String,
): Pair<Color, Color> {
    val label = statusLabel.trim()
    return when {
        label.contains("نهایی") -> DfThemeColors.successContainer() to DfThemeColors.success()
        label.contains("پیش") || label.contains("پیش‌نویس") -> DfThemeColors.warningContainer() to DfThemeColors.warning()
        label.contains("لغو") -> DfThemeColors.errorContainer() to DfThemeColors.error()
        label.contains("امضا") || label.contains("انتظار") || label.contains("ارسال") ->
            DfThemeColors.infoContainer() to DfThemeColors.info()
        else -> DfThemeColors.surfaceVariant() to DfThemeColors.textSecondary()
    }
}
