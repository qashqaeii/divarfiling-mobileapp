package ir.divarfiling.mobile.feature.team

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.*
import ir.divarfiling.mobile.core.design.components.*
import ir.divarfiling.mobile.core.network.AgencyTeamMatchDto

@Composable
internal fun AgencyTeamMatchesEntry(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(onClick = onClick, modifier = modifier.fillMaxWidth(),
        shape = AppShapes.CardSmall, color = DfThemeColors.surface(),
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle())) {
        Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(DfIcons.Sparkles, null, tint = DfThemeColors.textSecondary(), modifier = Modifier.size(20.dp))
            Column(Modifier.weight(1f)) {
                Text("تطبیق هوشمند تیمی", style = AppTypography.cardTitle, fontWeight = FontWeight.Bold)
                Text("فرصت‌های مشترک فایل و مشتری", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
            }
            Text("مشاهده", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AgencyTeamMatchesSheet(state: AgencySpaceListUiState, onClose: () -> Unit,
    onLoad: (String, Int, Int) -> Unit, onOpenItem: (Long) -> Unit) {
    val result = state.teamMatches
    DfModalBottomSheet(onDismissRequest = onClose) {
        DfSheetScaffold(title = "فرصت‌های تیمی", subtitle = "تطبیق هوشمند انتشارهای عمومی",
            icon = DfIcons.Sparkles, onClose = onClose, bodyHeightFraction = .88f, compactContent = true) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("mine" to "فرصت‌های من", "all" to "تمام تیم").forEach { (key, label) ->
                    DfSoftChip(text = label, selected = state.matchScope == key,
                        onClick = { onLoad(key, state.matchMinScore, 1) })
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(0 to "همه", 70 to "۷۰ به بالا", 85 to "۸۵ به بالا").forEach { (score, label) ->
                    DfSoftChip(text = label, selected = state.matchMinScore == score,
                        onClick = { onLoad(state.matchScope, score, 1) })
                }
            }
            when {
                state.matchesLoading -> Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.Center) {
                    CircularProgressIndicator(modifier = Modifier.size(28.dp))
                }
                state.matchesError != null -> {
                    Text(state.matchesError, color = DfThemeColors.error(), style = AppTypography.labelSmall)
                    DfSecondaryButton(text = "تلاش مجدد", onClick = { onLoad(state.matchScope, state.matchMinScore, state.matchPage) })
                }
                result != null -> {
                    Text(DateUtils.toPersianDigits(result.total.toString()) + " فرصت منطبق", style = AppTypography.labelLarge)
                    if (result.truncated) Text("نتایج بخشی از انتشارهای عمومی را پوشش می‌دهد.", style = AppTypography.labelSmall, color = DfThemeColors.textMuted())
                    if (result.matches.isEmpty()) AgencyToolEmpty(DfIcons.Sparkles, "فرصت منطبق پیدا نشد", "فایل و نیاز مشتری را از سوی دو مشاور متفاوت به صورت عمومی منتشر کنید.")
                    result.matches.forEach { match -> AgencyTeamMatchCard(match, onOpenItem) }
                    if (result.numPages > 1) Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween) {
                        DfSecondaryButton(text = "قبلی", enabled = result.page > 1,
                            onClick = { onLoad(state.matchScope, state.matchMinScore, result.page - 1) })
                        Text(DateUtils.toPersianDigits("${result.page} / ${result.numPages}"), style = AppTypography.labelSmall)
                        DfSecondaryButton(text = "بعدی", enabled = result.page < result.numPages,
                            onClick = { onLoad(state.matchScope, state.matchMinScore, result.page + 1) })
                    }
                }
            }
        }
    }
}

@Composable
private fun AgencyTeamMatchCard(match: AgencyTeamMatchDto, onOpenItem: (Long) -> Unit) {
    Surface(shape = AppShapes.CardSmall, color = DfThemeColors.surface(),
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle())) {
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("امتیاز تطابق", style = AppTypography.labelSmall)
                Text(DateUtils.toPersianDigits(match.score.toString()) + "٪", color = DfThemeColors.primary(), fontWeight = FontWeight.Bold)
            }
            LinearProgressIndicator(progress = { match.score.coerceIn(0,100) / 100f }, modifier = Modifier.fillMaxWidth(), color = DfThemeColors.primary())
            AgencyMatchParty("فایل", match.propertyTitle, match.propertyPublisher) { onOpenItem(match.propertyItemId) }
            AgencyMatchParty("متقاضی", match.contactTitle, match.contactPublisher) { onOpenItem(match.contactItemId) }
            match.reasons.forEach { reason -> Text("• " + reason, style = AppTypography.labelSmall, color = DfThemeColors.textSecondary()) }
        }
    }
}

@Composable
private fun AgencyMatchParty(kind: String, title: String, publisher: String, onClick: () -> Unit) {
    Surface(onClick = onClick, shape = AppShapes.CardSmall, color = DfThemeColors.surface(), border = BorderStroke(1.dp, DfThemeColors.outlineSubtle())) {
        Row(Modifier.fillMaxWidth().padding(10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            AgencyToolIcon(if (kind == "فایل") DfIcons.Layers else DfIcons.Users)
            Column(Modifier.weight(1f)) {
                Text("$kind · $publisher", style = AppTypography.labelSmall, color = DfThemeColors.textMuted())
                Text(title, style = AppTypography.labelLarge, fontWeight = FontWeight.SemiBold)
            }
            Text("مشاهده", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
        }
    }
}
