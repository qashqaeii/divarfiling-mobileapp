package ir.divarfiling.mobile.feature.postcall.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfCard
import ir.divarfiling.mobile.feature.postcall.permission.MiuiBackgroundPopupStatus
import ir.divarfiling.mobile.feature.postcall.permission.PostCallPermissionSnapshot
import ir.divarfiling.mobile.feature.settings.NotificationPrefRow
import ir.divarfiling.mobile.feature.settings.SettingsInfoRow
import ir.divarfiling.mobile.feature.settings.SettingsSectionTitle

@Composable
fun PostCallSettingsBlock(
    enabled: Boolean,
    permissions: PostCallPermissionSnapshot,
    isBusy: Boolean,
    statusLine: String?,
    onToggle: (Boolean) -> Unit,
    onOpenOverlaySettings: () -> Unit,
    onOpenMiuiBackgroundSettings: (() -> Unit)? = null,
    onOpenAppSettings: () -> Unit,
    onOpenSetup: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
        SettingsSectionTitle(
            title = "دستیار پس از تماس",
            subtitle = "ثبت سریع مخاطب یا یادداشت بعد از تماس",
            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
        )
        DfCard(modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal)) {
            Column {
                NotificationPrefRow(
                    title = "فعال‌سازی دستیار",
                    subtitle = "تشخیص پایان تماس و پیشنهاد ثبت مخاطب شما",
                    icon = DfIcons.PhoneIncoming,
                    checked = enabled,
                    onCheckedChange = onToggle,
                    enabled = !isBusy,
                )
                if (enabled) {
                    Text(
                        buildPermissionSummary(permissions),
                        style = AppTypography.labelSmall,
                        color = DfThemeColors.textSecondary(),
                        modifier = Modifier.padding(vertical = AppSpacing.xs),
                    )
                    statusLine?.let {
                        Text(
                            it,
                            style = AppTypography.labelSmall,
                            color = DfThemeColors.textSecondary(),
                            modifier = Modifier.padding(horizontal = AppSpacing.md, vertical = AppSpacing.xs),
                        )
                    }
                    SettingsInfoRow(
                        title = "پنجره روی سایر اپ‌ها",
                        subtitle = if (permissions.canShowOverlay) "فعال" else "برای نمایش روی شماره‌گیر نیاز است",
                        icon = DfIcons.Layers,
                        onClick = onOpenOverlaySettings,
                        showDivider = true,
                    )
                    if (permissions.isXiaomiFamilyDevice && onOpenMiuiBackgroundSettings != null) {
                        val miuiSubtitle = when (permissions.miuiBackgroundPopupStatus) {
                            MiuiBackgroundPopupStatus.UserAcknowledged -> "تأیید دستی ثبت شد"
                            else -> "نیازمند تأیید دستی (جدا از Overlay)"
                        }
                        SettingsInfoRow(
                            title = "پنجره پس‌زمینه MIUI",
                            subtitle = miuiSubtitle,
                            icon = DfIcons.ExternalLink,
                            onClick = onOpenMiuiBackgroundSettings,
                            showDivider = true,
                        )
                    }
                    SettingsInfoRow(
                        title = "مجوزهای تماس",
                        subtitle = if (permissions.phoneStateGranted) "دسترسی تشخیص تماس فعال است" else "نیاز به اجازه تشخیص تماس",
                        icon = DfIcons.Phone,
                        onClick = onOpenAppSettings,
                    )
                }
                onOpenSetup?.let { openSetup ->
                    SettingsInfoRow(
                        title = "راه‌اندازی و دسترسی‌ها",
                        subtitle = "بررسی و تکمیل مجوزهای دستیار",
                        icon = DfIcons.ListTodo,
                        onClick = openSetup,
                        showDivider = true,
                    )
                }
            }
        }
    }
}

private fun buildPermissionSummary(snap: PostCallPermissionSnapshot): String {
    if (!snap.phoneStateGranted || !snap.canShowOverlay) {
        return "برای عملکرد کامل دستیار، مجوزهای تماس و نمایش را از بخش زیر تکمیل کنید."
    }
    if (snap.isXiaomiFamilyDevice &&
        snap.miuiBackgroundPopupStatus != MiuiBackgroundPopupStatus.UserAcknowledged
    ) {
        return "مجوزهای اصلی آماده‌اند؛ پنجره پس‌زمینه MIUI هنوز نیازمند تأیید دستی است."
    }
    return "مجوزهای اصلی دستیار فعال‌اند. وضعیت جزئیات را در بخش سلامت بررسی کنید."
}
