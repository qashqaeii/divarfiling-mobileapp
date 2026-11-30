package ir.divarfiling.mobile.core.design.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppElevations
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DivarFilingTheme

@Composable
fun DfDetailPageHeader(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    sectionLabel: String? = null,
    titleIcon: ImageVector? = null,
    @DrawableRes titleIconRes: Int? = null,
    titleIconBackground: Color? = null,
    showBottomDivider: Boolean = true,
    showSectionLabel: Boolean? = null,
    showTitleIcon: Boolean = false,
    framed: Boolean = true,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val theme = headerThemeForSection(sectionLabel)
    val resolvedIconBackground = titleIconBackground ?: theme.iconBackground

    val headerContent: @Composable ColumnScope.() -> Unit = {
        DfStandardPageHeader(
            title = title,
            subtitle = subtitle.orEmpty(),
            sectionLabel = sectionLabel,
            titleIcon = titleIcon,
            titleIconRes = titleIconRes,
            titleIconBackground = resolvedIconBackground,
            sectionAccent = theme.accent,
            onBack = onBack,
            variant = DfHeaderVariant.Detail,
            showSectionLabel = showSectionLabel,
            showTitleIcon = showTitleIcon,
            embeddedInFrame = framed,
            toolbarContent = actions,
        )
    }

    if (framed) {
        DfHeaderFrame(
            theme = theme,
            modifier = modifier,
            showBottomHairline = showBottomDivider,
            content = headerContent,
        )
    } else {
        Column(
            modifier = modifier.fillMaxWidth(),
            content = headerContent,
        )
    }
}

@Composable
fun DfPillChipRow(
    labels: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .selectableGroup()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = AppSpacing.screenHorizontal),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
    ) {
        labels.forEachIndexed { index, label ->
            DfGlassChip(
                text = label,
                selected = index == selectedIndex,
                onClick = { onSelected(index) },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DfPillChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minHeight = 48.dp).semantics { this.selected = selected },
        shape = AppShapes.ButtonPill,
        color = if (selected) DfThemeColors.primaryContainer() else DfThemeColors.surface(),
        border = BorderStroke(1.dp, if (selected) DfThemeColors.primary().copy(alpha = 0.35f) else DfThemeColors.outlineSubtle()),
        shadowElevation = 0.dp,
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = AppSpacing.sm, vertical = 8.dp),
            style = AppTypography.labelSmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) DfThemeColors.onPrimaryContainer() else DfThemeColors.textSecondary(),
            maxLines = 1,
        )
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun DfDetailPageHeaderPreview() {
    DivarFilingTheme {
        Column {
            DfDetailPageHeader(
                title = "علی محمدی",
                subtitle = "۰۹۱۲۱۲۳۴۵۶۷",
                sectionLabel = DfHeaderSections.CRM,
                onBack = {},
            )
            DfPillChipRow(
                labels = listOf("سطح ۱", "سطح ۲", "کارشناسی"),
                selectedIndex = 0,
                onSelected = {},
            )
        }
    }
}
