package ir.divarfiling.mobile.feature.settings

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.DfIcons
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.divarfiling.mobile.core.AppLinks
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfCard
import ir.divarfiling.mobile.core.design.components.DfDecorIcons
import ir.divarfiling.mobile.core.design.components.DfHeaderSections
import ir.divarfiling.mobile.core.design.components.DfHubPageHeader
import ir.divarfiling.mobile.core.design.components.DfPrimaryButton
import ir.divarfiling.mobile.core.design.components.DfPullRefresh
import ir.divarfiling.mobile.core.design.components.DfScreenContainerColor
import ir.divarfiling.mobile.core.design.components.DfSecondaryButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InstallHelpScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val state = viewModel.uiState.collectAsStateWithLifecycle().value
    val context = LocalContext.current

    fun openWeb(url: String) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (_: android.content.ActivityNotFoundException) {
            Toast.makeText(context, "مرورگر در دسترس نیست", Toast.LENGTH_SHORT).show()
        }
    }

    DfPullRefresh(
        isRefreshing = state.isRefreshing,
        onRefresh = viewModel::refreshAll,
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = AppSpacing.xxxl),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.cardGap),
        ) {
            item {
                DfHubPageHeader(
                    title = "راهنمای نصب و آپدیت",
                    subtitle = "نصب امن و به‌روزرسانی برنامه",
                    sectionLabel = DfHeaderSections.SETTINGS,
                    titleIconRes = DfDecorIcons.Download,
                    userName = state.user?.fullName?.substringBefore(" ") ?: "کاربر",
                    onBack = onBack,
                )
            }
            item {
                HelpCard(
                    title = "روش نصب APK",
                    body = "آخرین نسخه را از سایت رسمی فایلینگ دیوار دانلود کنید. فایل دانلودشده را باز کنید و مراحل نصب گوشی را دنبال کنید.",
                )
            }
            item {
                HelpCard(
                    title = "اگر نصب مسدود شد",
                    body = "اگر گوشی اجازه نصب نمی‌دهد، در تنظیمات همان برنامه‌ای که فایل را باز کرده‌اید، مجوز نصب برنامه‌های ناشناس را بررسی کنید. پس از نصب می‌توانید این مجوز را دوباره ببندید. اگر Play Protect هشدار امنیتی می‌دهد، نصب را متوقف کنید و با پشتیبانی تماس بگیرید.",
                )
            }
            item {
                HelpCard(
                    title = "نسخه مناسب برای نصب",
                    body = "نسخه رسمی و امضاشده فایلینگ دیوار را نصب کنید. فایل‌هایی که از منابع ناشناس دریافت کرده‌اید قابل تأیید نیستند.",
                )
            }
            item {
                HelpCard(
                    title = "آپدیت داخلی اپ",
                    body = "وقتی نسخه جدید در برنامه اعلام شد، گزینه به‌روزرسانی را انتخاب کنید و مراحل دانلود و نصب را دنبال کنید. در بعضی نسخه‌های قدیمی، به‌روزرسانی برای ادامه استفاده ضروری است.",
                )
            }
            item {
                DfCard(modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal)) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                    ) {
                        Text(
                            text = "لینک‌های لازم",
                            style = AppTypography.cardTitle,
                            fontWeight = FontWeight.Bold,
                            color = DfThemeColors.textPrimary(),
                        )
                        DfPrimaryButton(
                            text = "باز کردن سایت اصلی",
                            onClick = { openWeb(AppLinks.SITE) },
                        )
                        DfSecondaryButton(
                            text = "حریم خصوصی",
                            onClick = { openWeb(AppLinks.PRIVACY) },
                        )
                        DfSecondaryButton(
                            text = "قوانین استفاده",
                            onClick = { openWeb(AppLinks.TERMS) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HelpCard(
    title: String,
    body: String,
) {
    var expanded by rememberSaveable(title) { mutableStateOf(false) }
    DfCard(modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal)) {
        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
            Row(
                modifier = Modifier.fillMaxWidth().clickable { expanded = !expanded }.padding(vertical = AppSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            ) {
                Text(title, modifier = Modifier.weight(1f), style = AppTypography.cardTitle,
                    color = DfThemeColors.textPrimary())
                Icon(DfIcons.ChevronDown, contentDescription = if (expanded) "بستن توضیحات" else "نمایش توضیحات",
                    modifier = Modifier.size(18.dp), tint = DfThemeColors.textSecondary())
            }
            if (expanded) Text(body, style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary())
        }
    }
}
