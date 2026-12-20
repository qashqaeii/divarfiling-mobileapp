package ir.divarfiling.mobile.feature.contracts

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.RowScope
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.DivarFilingTheme

/** Flat options for legal forms: selected and disabled are real accessibility states. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ContractChoice(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.semantics { this.selected = selected },
        shape = AppShapes.CardSmall,
        color = if (selected) DfThemeColors.surfaceVariant().copy(alpha = 0.5f) else Color.Transparent,
    ) {
        Row(Modifier.heightIn(min = 48.dp).padding(horizontal = AppSpacing.sm, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
            if (selected) Icon(DfIcons.Check, null, tint = if (enabled) DfThemeColors.primary() else DfThemeColors.textMuted(),
                modifier = Modifier.size(16.dp))
            Text(text, style = AppTypography.labelLarge,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                color = if (!enabled) DfThemeColors.textMuted() else DfThemeColors.textPrimary())
        }
    }
}

/** Keep all three wizard actions on one line at normal scale; expand when text needs room. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ContractFooterActions(modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) {
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val effectiveWidth = maxWidth.value / LocalDensity.current.fontScale.coerceAtLeast(1f)
        FlowRow(Modifier.fillMaxWidth(), maxItemsInEachRow = if (effectiveWidth < 300f) 1 else 3,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) { content() }
    }
}

@Preview(name = "Contracts · light", widthDp = 360, heightDp = 800, locale = "fa", showBackground = true)
@Preview(name = "Contracts · dark", widthDp = 393, heightDp = 852, locale = "fa", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Preview(name = "Contracts · large font", widthDp = 360, heightDp = 800, locale = "fa", fontScale = 1.5f, showBackground = true)
@Composable
private fun CompactContractPreview() {
    DivarFilingTheme {
        Surface(color = DfThemeColors.background()) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                HandoverPanel {
                    HandoverSectionHeading("طرفین قرارداد", "انتخاب نوع شخصیت", DfIcons.Users)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        ContractChoice("حقیقی", true, {})
                        ContractChoice("حقوقی", false, {})
                    }
                    HandoverLabelValue("شماره قرارداد", "۱۴۰۵/۱۰۲")
                    HandoverLabelValue("مبلغ قرارداد", "۱۸٬۵۰۰٬۰۰۰٬۰۰۰ تومان")
                    HandoverLabelValue("تاریخ تحویل", "۱۴۰۵/۱۰/۱۲")
                }
                ContractPremiumButton(text = "ذخیره و ادامه", onClick = {}, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}
