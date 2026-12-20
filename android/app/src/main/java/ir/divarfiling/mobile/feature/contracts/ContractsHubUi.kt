package ir.divarfiling.mobile.feature.contracts

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.network.ContractListItemDto
import ir.divarfiling.mobile.core.network.ContractListStatsDto

/** Compact, unframed header; the status count lives in the tabs below. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContractsPageHeader(
    stats: ContractListStatsDto,
    onBack: () -> Unit,
    onCreateContract: () -> Unit,
    modifier: Modifier = Modifier,
    canCreate: Boolean = true,
) {
    Row(modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = AppSpacing.xs),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
            Icon(DfIcons.ArrowRight, "بازگشت", tint = DfThemeColors.textPrimary())
        }
        Text("قراردادها", modifier = Modifier.weight(1f), style = AppTypography.pageTitle, color = DfThemeColors.textPrimary())
        if (canCreate) Surface(onClick = onCreateContract, shape = AppShapes.Button, color = DfThemeColors.primary()) {
            Row(Modifier.heightIn(min = 48.dp).padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Icon(DfIcons.Plus, null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(18.dp))
                Text("قرارداد جدید", style = AppTypography.labelLarge, color = MaterialTheme.colorScheme.onPrimary)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContractsKpiDashboard(
    stats: ContractListStatsDto,
    selectedTab: ContractSummaryTab,
    onTabSelected: (ContractSummaryTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth().padding(horizontal = AppSpacing.screenHorizontal)) {
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            ContractSummaryTab.entries.forEach { tab ->
                val (label, count) = when (tab) {
                    ContractSummaryTab.ALL -> "همه" to stats.all
                    ContractSummaryTab.DRAFT -> "پیش‌نویس" to stats.draft
                    ContractSummaryTab.NEEDS_ACTION -> "نیازمند اقدام" to stats.needsAction
                    ContractSummaryTab.AWAITING -> "در انتظار امضا" to stats.awaitingAcceptance
                    ContractSummaryTab.FINALIZED -> "نهایی" to stats.finalized
                }
                val active = tab == selectedTab
                Surface(onClick = { onTabSelected(tab) }, color = Color.Transparent,
                    modifier = Modifier.semantics { this.selected = active }) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.heightIn(min = 46.dp).padding(horizontal = 8.dp, vertical = 6.dp), contentAlignment = Alignment.Center) {
                            Text("$label ${DateUtils.toPersianDigits(count.toString())}", style = AppTypography.labelLarge,
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (active) DfThemeColors.primary() else DfThemeColors.textSecondary())
                        }
                        Box(Modifier.height(2.dp).width(28.dp).background(if (active) DfThemeColors.primary() else Color.Transparent))
                    }
                }
            }
        }
        HorizontalDivider(color = DfThemeColors.outlineSubtle())
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContractsResumeCard(item: ContractListItemDto, onContinue: () -> Unit, modifier: Modifier = Modifier) {
    Surface(onClick = onContinue, modifier = modifier.fillMaxWidth(), shape = AppShapes.CardSmall,
        color = DfThemeColors.surface()) {
        Row(Modifier.heightIn(min = 64.dp).padding(12.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(DfIcons.Pencil, null, tint = DfThemeColors.primary(), modifier = Modifier.size(20.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(item.nextAction.label.ifBlank { "ادامه تکمیل قرارداد" }, style = AppTypography.cardTitle,
                    color = DfThemeColors.textPrimary())
                val step = item.wizardStep.takeIf { it.isNotBlank() }?.let(::localizedContractStep)
                Text(listOfNotNull(item.internalNumber.ifBlank { item.title }.ifBlank { item.contractTypeLabel }.takeIf { it.isNotBlank() }, step)
                    .joinToString(" · "), style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
            }
            Icon(DfIcons.ChevronLeft, null, tint = DfThemeColors.textMuted(), modifier = Modifier.size(18.dp))
        }
    }
}
