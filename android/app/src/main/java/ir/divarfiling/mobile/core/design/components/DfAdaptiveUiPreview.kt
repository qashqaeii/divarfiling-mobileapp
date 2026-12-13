package ir.divarfiling.mobile.core.design.components

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.DivarFilingTheme

/** Visual regression fixtures for Android Studio / device QA; no network or ViewModel required. */
@OptIn(ExperimentalMaterial3Api::class)
@Preview(name = "Compact RTL 320", widthDp = 320, heightDp = 780, showBackground = true)
@Preview(name = "RTL dark 360", widthDp = 360, heightDp = 800, uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Preview(name = "RTL large text", widthDp = 360, heightDp = 920, fontScale = 1.5f, showBackground = true)
@Preview(name = "RTL wide", widthDp = 600, heightDp = 850, showBackground = true)
@Composable
private fun DfAdaptiveUiPreview() {
    DivarFilingTheme {
        Surface(color = DfThemeColors.background()) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                DfStandardPageHeader(
                    title = "مدیریت املاک من",
                    subtitle = "آخرین وضعیت و پیگیری مشتریان",
                    titleIcon = DfIcons.Home,
                    onBack = {},
                    onMenuClick = {},
                    variant = DfHeaderVariant.Detail,
                )
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    DfPanelSearchField("فرهنگ‌شهر", {}, "جستجوی محله", onSearch = {})
                    DfTextField("", {}, label = "عنوان فایل", errorText = "عنوان ملک را وارد کنید.")
                    DfDropdown("نوع معامله", "فروش", listOf("فروش", "رهن و اجاره"), true, {})
                    DfSheetOptionRow("ملک‌های دارای شرایط موردنظر مشتری", true, {}, trailing = "۱۲ مورد")
                    DfSheetOptionRow("حذف فایل", false, {}, destructive = true, icon = DfIcons.X)
                    DfSheetActions("ذخیره تغییرات", {}, onSecondary = {})
                }
                DfBottomNavigation(
                    items = listOf(
                        DfNavItem("filing", "فایلینگ", icon = DfIcons.Folder),
                        DfNavItem("contacts", "مخاطبین", icon = DfIcons.Users),
                        DfNavItem("home", "میزکار", icon = DfIcons.Home, isCenter = true),
                        DfNavItem("today", "امروز", icon = DfIcons.Calendar, badge = 12),
                        DfNavItem("more", "بیشتر", icon = DfIcons.Menu),
                    ),
                    selectedRoute = "home",
                    onItemClick = {},
                )
            }
        }
    }
}

/** Simulate the short measured space left above an OEM keyboard, including large Persian text. */
@Preview(name = "Short sheet above keyboard", widthDp = 360, heightDp = 330, fontScale = 1.5f, showBackground = true, locale = "fa")
@Preview(name = "Very short large text sheet", widthDp = 320, heightDp = 240, fontScale = 2f, showBackground = true, locale = "fa")
@Composable
private fun DfShortFormSheetPreview() {
    DivarFilingTheme {
        Surface(color = DfThemeColors.surface()) {
            DfSheetScaffold(
                title = "مخاطب جدید",
                subtitle = "نقش، هویت و نیاز را در یک ثبت حرفه‌ای کامل کنید",
                onClose = {},
                icon = DfIcons.Users,
                footer = { DfSheetActions("ثبت مخاطب", {}, onSecondary = {}) },
            ) {
                DfSheetSection("اطلاعات پایه") {
                    DfTextField("نجاتی", {}, label = "نام و نام خانوادگی")
                    DfTextField("", {}, label = "شماره تلفن")
                    DfTextField("", {}, label = "بودجه")
                    DfTextField("", {}, label = "یادداشت")
                }
            }
        }
    }
}
