package ir.divarfiling.mobile.feature.postcall.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfSheetExpandableSection
import ir.divarfiling.mobile.core.design.components.DfTextField

@Composable
fun PostCallQuickLeadExtras(
    expanded: Boolean,
    budgetMin: String,
    budgetMax: String,
    propertyType: String,
    areas: String,
    enabled: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onBudgetMinChange: (String) -> Unit,
    onBudgetMaxChange: (String) -> Unit,
    onPropertyTypeChange: (String) -> Unit,
    onAreasChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        DfSheetExpandableSection(
            title = "اطلاعات ملکی (اختیاری)",
            subtitle = "بودجه، نوع ملک و محله‌های مدنظر",
            expanded = expanded,
            onToggle = { if (enabled) onExpandedChange(!expanded) },
        ) {
                Text(
                    "نیاز ملکی — در صورت تمایل همین‌جا ثبت می‌شود.",
                    style = AppTypography.labelSmall,
                    color = DfThemeColors.textSecondary(),
                )
                DfTextField(
                    value = budgetMin,
                    onValueChange = onBudgetMinChange,
                    label = "بودجه از (تومان)",
                    enabled = enabled,
                    singleLine = true,
                )
                DfTextField(
                    value = budgetMax,
                    onValueChange = onBudgetMaxChange,
                    label = "بودجه تا (تومان)",
                    enabled = enabled,
                    singleLine = true,
                )
                DfTextField(
                    value = propertyType,
                    onValueChange = onPropertyTypeChange,
                    label = "نوع ملک",
                    placeholder = "آپارتمان، ویلا، …",
                    enabled = enabled,
                    singleLine = true,
                )
                DfTextField(
                    value = areas,
                    onValueChange = onAreasChange,
                    label = "محله‌های موردنظر",
                    enabled = enabled,
                    singleLine = false,
                    minLines = 2,
                    maxLines = 4,
                )
        }
    }
}
