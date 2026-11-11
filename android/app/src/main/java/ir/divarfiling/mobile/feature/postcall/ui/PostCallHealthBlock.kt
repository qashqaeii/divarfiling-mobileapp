package ir.divarfiling.mobile.feature.postcall.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfColors
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.feature.postcall.permission.MiuiBackgroundPopupStatus
import ir.divarfiling.mobile.feature.postcall.permission.PostCallHealthSnapshot
import ir.divarfiling.mobile.feature.settings.SettingsInfoRow
import ir.divarfiling.mobile.feature.settings.SettingsSectionTitle

@Composable
fun PostCallHealthBlock(
    health: PostCallHealthSnapshot,
    onOpenOverlay: () -> Unit,
    onOpenMiui: () -> Unit,
    onOpenBattery: () -> Unit,
    onOpenAutostart: () -> Unit,
    onOpenAppSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        SettingsSectionTitle(
            title = "بررسی سلامت دستیار",
            subtitle = "وضعیت تشخیص تماس و نمایش پس از تماس",
            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
        )
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.screenHorizontal),
            shape = AppShapes.Card,
            color = DfThemeColors.surface(),
            border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(AppSpacing.md),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
          ) {
            HealthLine("تشخیص تماس", health.callDetectionReady)
            HealthLine("گزارش تماس", health.callLogReady, unknown = health.callLogUnknown)
            HealthLine("Overlay استاندارد", health.overlayReady)
            if (health.isXiaomiFamily) {
                Text(
                    when (health.miuiBackgroundPopupStatus) {
                        MiuiBackgroundPopupStatus.UserAcknowledged -> "پنجره پس‌زمینه MIUI: تأیید دستی"
                        else -> "پنجره پس‌زمینه MIUI: نیازمند تأیید دستی"
                    },
                    style = AppTypography.labelSmall,
                    color = DfColors.Purple,
                    modifier = Modifier.padding(vertical = AppSpacing.xxs),
                )
            }
            HealthLine("اعلان‌ها", health.notificationsReady)
            if (health.batteryRestrictionHint) {
                Text(
                    "محدودیت باتری/Autostart: احتمالاً نیازمند بررسی دستی",
                    style = AppTypography.labelSmall,
                    color = DfThemeColors.textSecondary(),
                    modifier = Modifier.padding(vertical = AppSpacing.xxs),
                )
            }
            SettingsInfoRow(
                title = "مجوز Overlay",
                subtitle = "تنظیمات سیستم",
                icon = DfIcons.ExternalLink,
                onClick = onOpenOverlay,
                showDivider = true,
            )
            if (health.isXiaomiFamily) {
                SettingsInfoRow(
                    title = "مجوزهای MIUI",
                    subtitle = "پنجره پس‌زمینه و محدودیت‌ها",
                    icon = DfIcons.Settings,
                    onClick = onOpenMiui,
                    showDivider = true,
                )
                SettingsInfoRow(
                    title = "Autostart",
                    subtitle = "در صورت وجود در تنظیمات سازنده",
                    icon = DfIcons.ExternalLink,
                    onClick = onOpenAutostart,
                    showDivider = true,
                )
            }
            SettingsInfoRow(
                title = "بهینه‌سازی باتری",
                subtitle = "غیرفعال‌کردن محدودیت برای فایلینگ دیوار",
                icon = DfIcons.ExternalLink,
                onClick = onOpenBattery,
                showDivider = true,
            )
            SettingsInfoRow(
                title = "تنظیمات برنامه",
                subtitle = "سایر مجوزها",
                icon = DfIcons.Settings,
                onClick = onOpenAppSettings,
            )
          }
        }
    }
}

@Composable
private fun HealthLine(label: String, ok: Boolean, unknown: Boolean = false) {
    val status = when {
        unknown -> "نامشخص"
        ok -> "آماده"
        else -> "نیازمند اقدام"
    }
    val accent = when {
        unknown -> DfThemeColors.textSecondary()
        ok -> DfThemeColors.success()
        else -> DfThemeColors.warning()
    }
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = AppSpacing.xs),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = AppTypography.bodyDescription,
            fontWeight = FontWeight.Medium, color = DfThemeColors.textPrimary(),
            modifier = Modifier.weight(1f))
        Surface(
            shape = AppShapes.Chip,
            color = accent.copy(alpha = 0.10f),
        ) {
            Text(status, modifier = Modifier.padding(horizontal = AppSpacing.sm, vertical = AppSpacing.xs),
                style = AppTypography.labelSmall, fontWeight = FontWeight.SemiBold, color = accent)
        }
    }
}
