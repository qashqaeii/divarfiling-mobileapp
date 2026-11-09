package ir.divarfiling.mobile.feature.crm.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfConfirmBottomSheet
import ir.divarfiling.mobile.core.design.components.DfDropdown
import ir.divarfiling.mobile.core.design.components.DfModalBottomSheet
import ir.divarfiling.mobile.core.design.components.DfSheetActions
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold
import ir.divarfiling.mobile.core.design.components.DfTextField
import ir.divarfiling.mobile.feature.crm.CrmConstants
import ir.divarfiling.mobile.feature.filing.components.FilingChrome
import ir.divarfiling.mobile.feature.filing.components.FilingSectionTitle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactBulkRestoreSheet(
    eligibleCount: Int,
    legacyCount: Int,
    restoreStatus: String,
    isSubmitting: Boolean,
    onStatusChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val countLabel = DateUtils.toPersianDigits(eligibleCount.toString())
    if (legacyCount <= 0) {
        DfConfirmBottomSheet(
            title = "بازیابی مخاطبین انتخاب‌شده",
            message = "$countLabel مخاطب بایگانی‌شده به فهرست جاری بازگردانده می‌شود.",
            confirmText = "بازیابی",
            isSubmitting = isSubmitting,
            onConfirm = onConfirm,
            onDismiss = onDismiss,
            sectionLabel = "CRM",
            icon = DfIcons.RefreshCw,
        )
        return
    }

    val legacyLabel = DateUtils.toPersianDigits(legacyCount.toString())
    DfModalBottomSheet(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
    ) {
        DfSheetScaffold(
            title = "بازیابی $countLabel مخاطب",
            subtitle = "برای مخاطبین Legacy مرحله ارتباط جدید لازم است",
            sectionLabel = "CRM",
            icon = DfIcons.RefreshCw,
            iconContainerColor = DfThemeColors.primaryContainer(),
            iconTint = DfThemeColors.primary(),
            onClose = if (!isSubmitting) onDismiss else null,
            bodyHeightFraction = 0.52f,
            footer = {
                DfSheetActions(
                    primaryText = if (isSubmitting) "در حال بازیابی…" else "بازیابی",
                    onPrimary = onConfirm,
                    primaryEnabled = !isSubmitting && restoreStatus.isNotBlank(),
                    isSubmitting = isSubmitting,
                    secondaryText = "انصراف",
                    onSecondary = onDismiss,
                )
            },
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = FilingChrome.shape,
                color = FilingChrome.surface(),
                border = FilingChrome.border(),
                shadowElevation = FilingChrome.elevation,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                ) {
                    FilingSectionTitle(
                        title = "وضعیت پس از بازیابی",
                        subtitle = "$legacyLabel مخاطب نیاز به انتخاب مرحله ارتباط دارند",
                    )
                    DfDropdown(
                        label = "مرحله ارتباط",
                        value = restoreStatus,
                        options = CrmConstants.COMMUNICATION_STATUSES,
                        enabled = !isSubmitting,
                        onSelect = onStatusChange,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactBulkArchiveSheet(
    eligibleCount: Int,
    reason: String,
    scopeHint: String,
    isSubmitting: Boolean,
    onReasonChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val countLabel = DateUtils.toPersianDigits(eligibleCount.toString())
    DfModalBottomSheet(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
    ) {
        DfSheetScaffold(
            title = "بایگانی $countLabel مخاطب",
            subtitle = "از فهرست جاری خارج می‌شوند؛ اطلاعات حفظ می‌شود",
            sectionLabel = "CRM",
            icon = DfIcons.Inbox,
            iconContainerColor = DfThemeColors.warning().copy(alpha = 0.14f),
            iconTint = DfThemeColors.warning(),
            onClose = if (!isSubmitting) onDismiss else null,
            bodyHeightFraction = 0.55f,
            footer = {
                DfSheetActions(
                    primaryText = if (isSubmitting) "در حال انتقال…" else "انتقال به بایگانی",
                    onPrimary = onConfirm,
                    primaryEnabled = !isSubmitting,
                    isSubmitting = isSubmitting,
                    secondaryText = "انصراف",
                    onSecondary = onDismiss,
                )
            },
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = FilingChrome.shape,
                color = FilingChrome.surface(),
                border = FilingChrome.border(),
                shadowElevation = FilingChrome.elevation,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                ) {
                    FilingSectionTitle(
                        title = "جزئیات بایگانی",
                        subtitle = scopeHint,
                    )
                    DfTextField(
                        value = reason,
                        onValueChange = onReasonChange,
                        label = "دلیل بایگانی",
                        placeholder = "اختیاری — مثلاً عدم پاسخگویی",
                        enabled = !isSubmitting,
                        singleLine = true,
                        leadingIcon = {
                            Icon(
                                imageVector = DfIcons.File,
                                contentDescription = null,
                                tint = DfThemeColors.textMuted(),
                                modifier = Modifier.size(18.dp),
                            )
                        },
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = DfIcons.Info,
                            contentDescription = null,
                            tint = DfThemeColors.info(),
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = "هر زمان می‌توانید مخاطب را از بایگانی بازیابی کنید.",
                            style = AppTypography.meta,
                            color = DfThemeColors.textMuted(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ContactsSelectionBar(
    selectedCount: Int,
    primaryText: String,
    onPrimary: () -> Unit,
    secondaryText: String? = null,
    onSecondary: (() -> Unit)? = null,
    onCancel: () -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val countLabel = DateUtils.toPersianDigits(selectedCount.toString())
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = FilingChrome.shape,
        color = FilingChrome.surface(),
        border = FilingChrome.border(emphasized = true),
        shadowElevation = FilingChrome.elevationRaised,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "$countLabel مخاطب انتخاب شده",
                        style = AppTypography.cardTitle,
                        fontWeight = FontWeight.Bold,
                        color = DfThemeColors.textPrimary(),
                    )
                    Text(
                        text = "اقدام گروهی روی فهرست",
                        style = AppTypography.meta,
                        color = DfThemeColors.textMuted(),
                    )
                }
                Surface(
                    onClick = onCancel,
                    enabled = enabled,
                    shape = FilingChrome.shapeSmall,
                    color = DfThemeColors.error().copy(alpha = 0.10f),
                ) {
                    Text(
                        text = "لغو",
                        style = AppTypography.meta,
                        fontWeight = FontWeight.Bold,
                        color = DfThemeColors.error(),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (secondaryText != null && onSecondary != null) {
                    Surface(
                        onClick = onSecondary,
                        enabled = enabled,
                        modifier = Modifier.weight(1f),
                        shape = FilingChrome.shapeSmall,
                        color = DfThemeColors.primary().copy(alpha = 0.08f),
                        border = FilingChrome.border(emphasized = true),
                    ) {
                        Text(
                            text = secondaryText,
                            style = AppTypography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = DfThemeColors.primary(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 13.dp),
                            textAlign = TextAlign.Center,
                        )
                    }
                }
                Surface(
                    onClick = onPrimary,
                    enabled = enabled,
                    modifier = Modifier.weight(1f),
                    shape = FilingChrome.shapeSmall,
                    color = DfThemeColors.primary(),
                ) {
                    Text(
                        text = primaryText,
                        style = AppTypography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 13.dp),
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}
