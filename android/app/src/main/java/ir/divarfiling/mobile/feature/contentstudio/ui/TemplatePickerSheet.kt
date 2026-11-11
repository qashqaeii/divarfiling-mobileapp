package ir.divarfiling.mobile.feature.contentstudio.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Alignment
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfModalBottomSheet
import ir.divarfiling.mobile.core.design.components.DfPremiumCard
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold
import ir.divarfiling.mobile.core.network.ContentStudioTemplateCatalogItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TemplatePickerSheet(
    visible: Boolean,
    templates: List<ContentStudioTemplateCatalogItem>,
    selectedTemplateId: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    if (!visible) return
    DfModalBottomSheet(onDismissRequest = onDismiss) {
        DfSheetScaffold(
            title = "انتخاب قالب",
            subtitle = "پوستر حرفه‌ای برای شبکه‌های اجتماعی",
            icon = DfIcons.LayoutGrid,
            sectionLabel = "استودیوی محتوا",
            bodyHeightFraction = 0.84f,
            onClose = onDismiss,
        ) {
            if (templates.isEmpty()) {
                Text(
                    "فعلاً قالبی برای نمایش وجود ندارد.",
                    modifier = Modifier.fillMaxWidth().padding(AppSpacing.md),
                    style = AppTypography.labelLarge,
                    color = DfThemeColors.textSecondary(),
                )
            } else {
                // DfSheetScaffold already owns vertical scrolling. A nested lazy grid
                // receives unbounded height and crashes Compose measurement on Android.
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                ) {
                    templates.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                        ) {
                            pair.forEach { item ->
                                val selected = item.templateId == selectedTemplateId
                                DfPremiumCard(
                                    modifier = Modifier
                                        .weight(1f)
                                        .then(
                                            if (selected) Modifier.border(2.dp, DfThemeColors.primary(), AppShapes.Card)
                                            else Modifier,
                                        ),
                                    onClick = {
                                        onSelect(item.templateId)
                                        onDismiss()
                                    },
                                ) {
                                    Column(
                                        modifier = Modifier.padding(AppSpacing.sm),
                                        verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                                    ) {
                                        Box {
                                            AsyncImage(
                                                model = item.overlayUrl,
                                                contentDescription = item.label,
                                                contentScale = ContentScale.Fit,
                                                modifier = Modifier.fillMaxWidth().height(142.dp),
                                            )
                                            if (selected) {
                                                Surface(
                                                    modifier = Modifier.align(Alignment.TopEnd).padding(6.dp),
                                                    shape = AppShapes.Chip,
                                                    color = DfThemeColors.primary(),
                                                ) {
                                                    Icon(
                                                        DfIcons.Check,
                                                        contentDescription = "قالب انتخاب‌شده",
                                                        tint = androidx.compose.ui.graphics.Color.White,
                                                        modifier = Modifier.padding(5.dp),
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            item.label.ifBlank { item.templateId },
                                            style = AppTypography.labelLarge,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 2,
                                        )
                                        if (item.description.isNotBlank()) {
                                            Text(
                                                item.description,
                                                style = AppTypography.meta,
                                                color = DfThemeColors.textSecondary(),
                                                maxLines = 2,
                                            )
                                        }
                                    }
                                }
                            }
                            if (pair.size == 1) {
                                Box(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}
