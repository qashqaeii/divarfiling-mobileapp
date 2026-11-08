package ir.divarfiling.mobile.feature.filing.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfAnimation
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.dfReveal
import ir.divarfiling.mobile.core.design.components.rememberDfPressScale
import ir.divarfiling.mobile.core.design.components.rememberDfReveal

data class FilingCategoryTab(
    val id: String,
    val label: String,
    val icon: ImageVector,
)

val FilingCategoryTabs = listOf(
    FilingCategoryTab("all", "همه فایل‌ها", DfIcons.Layers),
    FilingCategoryTab("residential", "املاک مسکونی", DfIcons.Home),
    FilingCategoryTab("commercial", "املاک تجاری", DfIcons.Building),
    FilingCategoryTab("land", "زمین و ویلا", DfIcons.Map),
    FilingCategoryTab("favorites", "مورد علاقه", DfIcons.Star),
)

@Composable
fun FilingCategoryTabsRow(
    selectedTabId: String,
    onTabSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val reveal = rememberDfReveal(index = 6)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = AppSpacing.screenHorizontal)
            .dfReveal(reveal),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FilingCategoryTabs.forEach { tab ->
            FilingCategoryChip(
                tab = tab,
                selected = tab.id == selectedTabId,
                onClick = { onTabSelected(tab.id) },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FilingCategoryChip(
    tab: FilingCategoryTab,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressScale = rememberDfPressScale(interaction)
    val selectedScale by animateFloatAsState(
        targetValue = if (selected) 1.02f else 1f,
        animationSpec = DfAnimation.springSnappy(),
        label = "filingTabScale",
    )
    val bg by animateColorAsState(
        targetValue = if (selected) {
            DfThemeColors.primary().copy(alpha = 0.14f)
        } else {
            FilingChrome.surface()
        },
        animationSpec = tween(200, easing = FastOutSlowInEasing),
        label = "filingTabBg",
    )
    val border by animateColorAsState(
        targetValue = if (selected) {
            DfThemeColors.primary().copy(alpha = 0.32f)
        } else {
            DfThemeColors.outlineSubtle().copy(
                alpha = if (DfThemeColors.isDark()) 0.55f else 0.72f,
            )
        },
        animationSpec = tween(200, easing = FastOutSlowInEasing),
        label = "filingTabBorder",
    )
    val content by animateColorAsState(
        targetValue = if (selected) DfThemeColors.primary() else DfThemeColors.textSecondary(),
        animationSpec = tween(200, easing = FastOutSlowInEasing),
        label = "filingTabContent",
    )
    Surface(
        onClick = onClick,
        shape = AppShapes.Chip,
        color = bg,
        border = BorderStroke(1.dp, border),
        shadowElevation = if (selected) FilingChrome.elevation else 0.dp,
        interactionSource = interaction,
        modifier = Modifier.graphicsLayer {
            val s = pressScale * selectedScale
            scaleX = s
            scaleY = s
        },
    ) {
        Row(
            modifier = Modifier
                .defaultMinSize(minHeight = 40.dp)
                .padding(horizontal = 12.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = tab.icon,
                contentDescription = null,
                tint = content,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = tab.label,
                style = AppTypography.labelSmall,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = content,
                maxLines = 1,
            )
        }
    }
}
