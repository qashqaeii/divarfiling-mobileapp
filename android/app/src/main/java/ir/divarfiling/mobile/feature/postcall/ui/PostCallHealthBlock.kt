package ir.divarfiling.mobile.feature.postcall.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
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
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
          ) {
            val miuiAcknowledged = health.miuiBackgroundPopupStatus ==
                MiuiBackgroundPopupStatus.UserAcknowledged
            val mustReview = !health.callDetectionReady ||
                (!health.overlayReady && !health.notificationsReady) ||
                (health.isXiaomiFamily && !miuiAcknowledged)
            Surface(
                shape = AppShapes.CardSmall,
                color = if (mustReview) DfThemeColors.warning().copy(alpha = 0.08f)
                    else DfThemeColors.success().copy(alpha = 0.08f),
                border = BorderStroke(1.dp, (if (mustReview) DfThemeColors.warning()
                    else DfThemeColors.success()).copy(alpha = 0.20f)),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(AppSpacing.sm),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = if (mustReview) DfIcons.CircleAlert else DfIcons.CircleCheck,
                        contentDescription = null,
                        tint = if (mustReview) DfThemeColors.warning() else DfThemeColors.success(),
                        modifier = Modifier.size(22.dp),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            if (mustReview) "بررسی تنظیمات لازم است" else "دستیار برای تماس آماده است",
                            style = AppTypography.bodyDescription,
                            fontWeight = FontWeight.Bold,
                            color = DfThemeColors.textPrimary(),
                        )
                        Text(
                            if (mustReview) "مجوزهای لازم را در فهرست زیر بررسی کنید."
                                else "مجوزهای اصلی تشخیص تماس فعال‌اند.",
                            style = AppTypography.labelSmall,
                            color = DfThemeColors.textSecondary(),
                        )
                    }
                }
            }
            HealthLine("تشخیص پایان تماس", health.callDetectionReady)
            HealthLine("خواندن تاریخچه تماس", health.callLogReady, unknown = health.callLogUnknown)
            HealthLine("نمایش پنجره روی برنامه‌ها", health.overlayReady)
            if (health.isXiaomiFamily) {
                HealthLine(
                    "نمایش در پس‌زمینه شیائومی",
                    miuiAcknowledged,
                    manual = miuiAcknowledged,
                )
            }
            HealthLine("اعلان‌های پشتیبان", health.notificationsReady)
            if (health.batteryRestrictionHint) {
                Surface(
                    shape = AppShapes.CardSmall,
                    color = DfThemeColors.surfaceVariant(),
                ) {
                    Text(
                        "برای نمایش مطمئن دستیار، محدودیت باتری و اجرای خودکار را در تنظیمات گوشی بررسی کنید.",
                        modifier = Modifier.padding(AppSpacing.sm),
                        style = AppTypography.labelSmall,
                        color = DfThemeColors.textSecondary(),
                    )
                }
            }
            Text(
                "تنظیمات و دسترسی‌ها",
                style = AppTypography.bodyDescription,
                fontWeight = FontWeight.Bold,
                color = DfThemeColors.textPrimary(),
                modifier = Modifier.padding(top = AppSpacing.sm),
            )
            SettingsInfoRow(
                title = "نمایش روی برنامه‌ها",
                subtitle = if (health.overlayReady) "مجوز استاندارد فعال است" else "برای نمایش پنجره شناور فعال کنید",
                icon = DfIcons.ExternalLink,
                onClick = onOpenOverlay,
                showDivider = true,
            )
            if (health.isXiaomiFamily) {
                SettingsInfoRow(
                    title = "پنجره پس‌زمینه شیائومی",
                    subtitle = if (miuiAcknowledged) "تأیید دستی شما؛ قابل بررسی خودکار نیست"
                        else "در تنظیمات شیائومی فعال و سپس تأیید کنید",
                    icon = DfIcons.Settings,
                    onClick = onOpenMiui,
                    showDivider = true,
                )
                SettingsInfoRow(
                    title = "اجرای خودکار برنامه",
                    subtitle = "Autostart در تنظیمات گوشی",
                    icon = DfIcons.ExternalLink,
                    onClick = onOpenAutostart,
                    showDivider = true,
                )
            }
            SettingsInfoRow(
                title = "محدودیت باتری",
                subtitle = "اجازه فعالیت برنامه در پس‌زمینه",
                icon = DfIcons.ExternalLink,
                onClick = onOpenBattery,
                showDivider = true,
            )
            SettingsInfoRow(
                title = "سایر مجوزها",
                subtitle = "تنظیمات برنامه در اندروید",
                icon = DfIcons.Settings,
                onClick = onOpenAppSettings,
            )
          }
        }
    }
}

@Composable
private fun HealthLine(
    label: String,
    ok: Boolean,
    unknown: Boolean = false,
    manual: Boolean = false,
) {
    val status = when {
        manual -> "تأیید دستی"
        unknown -> "نیازمند بررسی"
        ok -> "فعال"
        else -> "نیازمند اقدام"
    }
    val accent = when {
        manual || unknown -> DfThemeColors.warning()
        ok -> DfThemeColors.success()
        else -> DfThemeColors.warning()
    }
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = AppSpacing.xs),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = if (ok && !manual) DfIcons.CircleCheck else DfIcons.CircleAlert,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(17.dp),
        )
        Text(
            label, style = AppTypography.bodyDescription, fontWeight = FontWeight.Medium,
            color = DfThemeColors.textPrimary(), modifier = Modifier.weight(1f),
        )
        Surface(
            shape = AppShapes.Chip,
            color = accent.copy(alpha = 0.09f),
        ) {
            Text(
                status,
                modifier = Modifier.padding(horizontal = AppSpacing.sm, vertical = AppSpacing.xs),
                style = AppTypography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = accent,
            )
        }
    }
}
