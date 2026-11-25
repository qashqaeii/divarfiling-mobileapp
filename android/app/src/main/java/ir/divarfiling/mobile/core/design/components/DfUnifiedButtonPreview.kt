package ir.divarfiling.mobile.core.design.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.DivarFilingTheme

@Preview(name = "Light • standard phone", widthDp = 360, showBackground = true)
@Composable
private fun LightButtons() { ButtonMatrix(false) }

@Preview(name = "Dark • standard phone", widthDp = 360, showBackground = true)
@Composable
private fun DarkButtons() { ButtonMatrix(true) }

@Preview(name = "Narrow • large text", widthDp = 300, fontScale = 1.5f, showBackground = true)
@Composable
private fun AccessibleButtons() { ButtonMatrix(false) }

@Composable
private fun ButtonMatrix(dark: Boolean) {
    DivarFilingTheme(darkTheme = dark) {
        Column(Modifier.fillMaxWidth().background(DfThemeColors.background()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            DfUnifiedSheetActions("ذخیره تغییرات", {}, onSecondary = {})
            DfUnifiedSheetActions("ذخیره یادداشت", {}, primaryEnabled = false, onSecondary = {})
            DfUnifiedSheetActions("ثبت اطلاعات", {}, isSubmitting = true, onSecondary = {})
            DfUnifiedSheetActions("حذف فایل", {}, onSecondary = {}, destructive = true)
            DfUnifiedButton("اتصال به دیوار", {}, Modifier.fillMaxWidth(), DfButtonKind.Tonal, icon = DfIcons.Lock)
            DfUnifiedButton("مشاهده پرونده", {}, Modifier.fillMaxWidth(), DfButtonKind.Secondary)
            DfUnifiedButton("تلاش مجدد", {}, Modifier.fillMaxWidth(), DfButtonKind.Text)
        }
    }
}
