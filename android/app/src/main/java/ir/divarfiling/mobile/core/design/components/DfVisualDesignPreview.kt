package ir.divarfiling.mobile.core.design.components

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.DivarFilingTheme

@Preview(name = "Compact • 360", widthDp = 360, heightDp = 800, showBackground = true)
@Preview(name = "Visual system light", widthDp = 393, heightDp = 852, showBackground = true)
@Preview(name = "Visual system dark", widthDp = 393, heightDp = 852, uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Preview(name = "Visual system large text", widthDp = 360, heightDp = 1000, fontScale = 1.5f, showBackground = true)
@Preview(name = "Compact • tablet", widthDp = 600, heightDp = 900, showBackground = true)
@Preview(name = "Compact • 2x font", widthDp = 360, heightDp = 800, fontScale = 2f, showBackground = true)
@Composable
private fun DfVisualDesignPreview() {
    DivarFilingTheme {
        DfScreenBackground {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(AppSpacing.screenHorizontal),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.cardGap),
            ) {
                Text("میزکار حرفه‌ای", style = AppTypography.pageTitle, color = DfThemeColors.textPrimary())
                DfSectionHeader(
                    title = "املاک من و پیشنهادهای مشتریان",
                    count = 248,
                    subtitle = "آخرین وضعیت پیگیری‌ها و فرصت‌های فعال",
                )
                DfPremiumCard {
                    DfFeatureSection("ارزش پیشنهادی معاملات", detail = "به‌روزرسانی امروز", icon = DfIcons.Home)
                    Text("۱۲٬۵۰۰٬۰۰۰٬۰۰۰ تومان", style = AppTypography.statNumber, color = DfThemeColors.textPrimary())
                    Text("مبلغ پیشنهادی، نه قیمت قطعی معامله", style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary())
                }
                DfSearchField("ونک", {}, onSearch = {})
                DfUnifiedButton("ثبت مخاطب", {}, compact = true, icon = DfIcons.Home)
                DfStatusBanner("نمونه پیام خطا و تلاش مجدد", actionLabel = "تلاش مجدد", onAction = {})
                DfPillChip("فایل‌های فعال", true, {})
                DfConfidenceRing(86, "کیفیت تطبیق", "بر اساس اطلاعات ثبت‌شده")
                DfSheetHeader(
                    title = "ثبت و ویرایش اطلاعات ملک",
                    subtitle = "مشخصات دقیق ملک را وارد کنید.",
                    icon = DfIcons.Home,
                    onClose = {},
                )
                DfSheetNotice("محدوده قیمت و متراژ را بررسی کنید.", tone = DfStatusTone.Warning)
                DfAdaptiveFieldRow {
                    DfTextField("۱۲٬۵۰۰٬۰۰۰", {}, label = "حداقل قیمت", modifier = Modifier.weight(1f))
                    DfTextField("۱۸٬۰۰۰٬۰۰۰", {}, label = "حداکثر قیمت", modifier = Modifier.weight(1f))
                }
                DfSheetActions("ذخیره تغییرات", {}, onSecondary = {})
            }
        }
    }
}
