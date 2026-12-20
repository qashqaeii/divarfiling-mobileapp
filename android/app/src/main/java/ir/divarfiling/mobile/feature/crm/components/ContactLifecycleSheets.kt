package ir.divarfiling.mobile.feature.crm.components

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfDropdown
import ir.divarfiling.mobile.core.design.components.DfFilterChipRow
import ir.divarfiling.mobile.core.design.components.DfFilterOption
import ir.divarfiling.mobile.core.design.components.DfJalaliDateField
import ir.divarfiling.mobile.core.design.components.DfSheetActions
import ir.divarfiling.mobile.core.design.components.DfSheetNotice
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold
import ir.divarfiling.mobile.core.design.components.DfSheetSection
import ir.divarfiling.mobile.core.design.components.DfStatusTone
import ir.divarfiling.mobile.core.design.components.DfTextField
import ir.divarfiling.mobile.core.network.TeamMemberDto
import ir.divarfiling.mobile.feature.crm.CrmConstants
import ir.divarfiling.mobile.feature.team.TeamMemberSelectList

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactArchiveSheet(
    archiveReason: String,
    archiveNote: String,
    reactivationDueJalali: String,
    isSubmitting: Boolean,
    onReasonChange: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    onReactivationDueChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onDismiss: () -> Unit,
) {
    DfSheetScaffold(
        title = "بایگانی مخاطب",
        subtitle = "سوابق، معاملات و یادداشت‌ها حفظ می‌شوند",
        sectionLabel = "CRM",
        icon = DfIcons.Inbox,
        iconContainerColor = DfThemeColors.warningContainer(),
        iconTint = DfThemeColors.warning(),
        onClose = { if (!isSubmitting) onDismiss() },
        bodyHeightFraction = 0.74f,
        compactContent = true,
        footer = {
            DfSheetActions(
                primaryText = if (isSubmitting) "در حال ثبت…" else "انتقال به بایگانی",
                onPrimary = onSubmit,
                primaryEnabled = !isSubmitting,
                isSubmitting = isSubmitting,
                secondaryText = "انصراف",
                onSecondary = { if (!isSubmitting) onDismiss() },
            )
        },
    ) {
        DfSheetNotice(
            text = "مخاطب از فهرست جاری خارج می‌شود؛ هر زمان بخواهید قابل بازیابی است.",
            tone = DfStatusTone.Warning,
            icon = DfIcons.Inbox,
        )
        DfSheetSection(
            title = "دلیل بایگانی",
            subtitle = "برای گزارش‌گیری و پیگیری مجدد ثبت می‌شود",
        ) {
            DfFilterChipRow(
                options = CrmConstants.ARCHIVE_REASONS.map { DfFilterOption(it, it) },
                selected = archiveReason,
                onSelect = onReasonChange,
            )
        }
        CrmCompactFormSection(
            title = "جزئیات اختیاری",
            subtitle = "یادداشت داخلی و زمان پیگیری مجدد",
        ) {
            DfTextField(
                value = archiveNote,
                onValueChange = onNoteChange,
                label = "یادداشت",
                placeholder = "اختیاری",
                enabled = !isSubmitting,
                singleLine = false,
                minLines = 2,
            )
            DfJalaliDateField(
                value = reactivationDueJalali,
                onValueChange = onReactivationDueChange,
                label = "پیگیری مجدد",
                placeholder = "اختیاری — تقویم شمسی",
                enabled = !isSubmitting,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactRestoreSheet(
    needsLegacyStatus: Boolean,
    restoreStatus: String,
    isSubmitting: Boolean,
    onStatusChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onDismiss: () -> Unit,
) {
    DfSheetScaffold(
        title = "بازیابی مخاطب",
        subtitle = "مخاطب دوباره در فهرست جاری نمایش داده می‌شود",
        sectionLabel = "CRM",
        icon = DfIcons.RotateCcw,
        iconContainerColor = DfThemeColors.successContainer(),
        iconTint = DfThemeColors.success(),
        onClose = { if (!isSubmitting) onDismiss() },
        bodyHeightFraction = 0.58f,
        compactContent = true,
        footer = {
            DfSheetActions(
                primaryText = if (isSubmitting) "در حال ثبت…" else "بازیابی مخاطب",
                onPrimary = onSubmit,
                primaryEnabled = !isSubmitting,
                isSubmitting = isSubmitting,
                secondaryText = "انصراف",
                onSecondary = { if (!isSubmitting) onDismiss() },
            )
        },
    ) {
        DfSheetNotice(
            text = "سوابق، یادآورها و معاملات قبلی حفظ می‌شوند و پرونده دوباره فعال می‌شود.",
            tone = DfStatusTone.Success,
            icon = DfIcons.RotateCcw,
        )
        if (needsLegacyStatus) {
            DfSheetSection(
                title = "مرحله ارتباط",
                subtitle = "وضعیت پیگیری پس از بازگشت به فهرست جاری",
            ) {
                DfDropdown(
                    label = "مرحله ارتباط جدید",
                    value = restoreStatus,
                    options = CrmConstants.COMMUNICATION_STATUSES,
                    enabled = !isSubmitting,
                    onSelect = onStatusChange,
                )
            }
        } else {
            DfSheetSection(
                title = "تأیید بازیابی",
                subtitle = "پرونده با همان وضعیت قبلی بازمی‌گردد",
            ) {
                Text(
                    text = "مخاطب با همان سوابق قبلی به فهرست جاری بازمی‌گردد.",
                    style = AppTypography.bodyDescription,
                    color = DfThemeColors.textSecondary(),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactTeamAssignSheet(
    mode: String,
    members: List<TeamMemberDto>,
    selectedMemberId: Long?,
    transferNote: String,
    membersLoading: Boolean,
    isSubmitting: Boolean,
    onMemberSelect: (Long) -> Unit,
    onTransferNoteChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onDismiss: () -> Unit,
) {
    val isTransfer = mode == "transfer"
    DfSheetScaffold(
        title = if (isTransfer) "انتقال پرونده" else "تخصیص به تیم",
        subtitle = if (isTransfer) {
            "مالکیت مخاطب به عضو دیگر منتقل می‌شود"
        } else {
            "مخاطب با مشاور هم‌رسانی و تخصیص می‌شود"
        },
        sectionLabel = "تیم",
        icon = DfIcons.Users,
        iconContainerColor = DfThemeColors.primaryContainer(),
        iconTint = DfThemeColors.primary(),
        onClose = if (isSubmitting) null else onDismiss,
        bodyHeightFraction = 0.72f,
        compactContent = true,
        footer = {
            DfSheetActions(
                primaryText = when {
                    isSubmitting -> "در حال ثبت…"
                    isTransfer -> "انتقال"
                    else -> "تخصیص"
                },
                onPrimary = onSubmit,
                primaryEnabled = !isSubmitting && !membersLoading && selectedMemberId != null,
                isSubmitting = isSubmitting,
                secondaryText = "انصراف",
                onSecondary = onDismiss,
            )
        },
    ) {
        DfSheetNotice(
            text = if (isTransfer) {
                "پس از انتقال، مالکیت و دسترسی پرونده به عضو انتخاب‌شده منتقل می‌شود."
            } else {
                "عضو تیم به پرونده دسترسی پیدا می‌کند و می‌تواند پیگیری را ادامه دهد."
            },
            tone = if (isTransfer) DfStatusTone.Warning else DfStatusTone.Info,
            icon = DfIcons.Users,
        )
        DfSheetSection(
            title = "عضو تیم",
            subtitle = if (isTransfer) "گیرندهٔ مالکیت پرونده" else "مشاور مسئول پیگیری",
        ) {
            if (membersLoading) {
                Text(
                    text = "در حال بارگذاری اعضا…",
                    style = AppTypography.bodyDescription,
                    fontWeight = FontWeight.Medium,
                    color = DfThemeColors.textSecondary(),
                )
            } else {
                TeamMemberSelectList(
                    members = members,
                    selectedId = selectedMemberId,
                    onSelect = onMemberSelect,
                    emptyLabel = "عضوی برای تخصیص یافت نشد",
                )
            }
        }
        if (isTransfer) {
            DfSheetSection(
                title = "یادداشت انتقال",
                subtitle = "اختیاری — برای شفافیت تیم ثبت می‌شود",
            ) {
                DfTextField(
                    value = transferNote,
                    onValueChange = onTransferNoteChange,
                    label = "توضیح اختیاری",
                    singleLine = false,
                    minLines = 2,
                )
            }
        }
    }
}
