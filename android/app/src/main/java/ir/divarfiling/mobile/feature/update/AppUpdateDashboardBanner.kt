package ir.divarfiling.mobile.feature.update

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.BuildConfig
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfPrimaryButton
import ir.divarfiling.mobile.core.design.components.DfTextButton

@Composable
fun AppUpdateDashboardBanner(
    state: AppUpdateUiState,
    onDownloadClick: () -> Unit,
    onInAppUpdateClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    if (!state.updateRequired || state.version == null) return
    val version = state.version
    val accent = when {
        state.phase == AppUpdatePhase.Error -> DfThemeColors.error()
        state.forceUpdate -> DfThemeColors.warning()
        state.phase == AppUpdatePhase.ReadyToInstall -> DfThemeColors.success()
        else -> DfThemeColors.primary()
    }
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = AppShapes.CardSmall,
        color = DfThemeColors.surface(),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
    ) {
        Column(modifier = Modifier.padding(AppSpacing.md),
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Icon(if (state.phase == AppUpdatePhase.ReadyToInstall) DfIcons.CircleCheck else DfIcons.Download,
                    contentDescription = null, tint = accent, modifier = Modifier.size(26.dp))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(if (onInAppUpdateClick == null) "نسخه جدید منتشر شد" else updateTitle(state),
                        style = AppTypography.cardTitle, fontWeight = FontWeight.Bold, color = DfThemeColors.textPrimary())
                    Text("نسخه ${DateUtils.toPersianDigits(BuildConfig.VERSION_NAME)} ← ${DateUtils.toPersianDigits(version.versionName)}",
                        style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                    version.apkSizeLabel.takeIf { it.isNotBlank() }?.let {
                        Text(DateUtils.toPersianDigits(it), style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                    }
                }
            }
            AppUpdateProgress(state)
            DfPrimaryButton(
                text = if (onInAppUpdateClick == null) "دریافت نسخه جدید" else when (state.phase) {
                    AppUpdatePhase.Downloading -> "مشاهده پیشرفت دانلود"
                    AppUpdatePhase.ReadyToInstall -> "ادامه نصب"
                    AppUpdatePhase.Error -> "بررسی و تلاش دوباره"
                    AppUpdatePhase.AwaitingInstallPermission -> "ادامه تنظیمات نصب"
                    AppUpdatePhase.Installing -> "مشاهده وضعیت نصب"
                    else -> "مشاهده و به‌روزرسانی"
                },
                onClick = onInAppUpdateClick ?: onDownloadClick,
                modifier = Modifier.fillMaxWidth(),
            )
            if (onInAppUpdateClick != null && state.phase !in setOf(AppUpdatePhase.Downloading, AppUpdatePhase.Installing)) {
                DfTextButton(text = "دریافت از وب‌سایت", onClick = onDownloadClick)
            }
        }
    }
}
