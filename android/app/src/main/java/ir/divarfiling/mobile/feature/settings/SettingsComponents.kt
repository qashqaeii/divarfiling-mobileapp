package ir.divarfiling.mobile.feature.settings

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.style.TextAlign
import ir.divarfiling.mobile.core.design.AppColors
import ir.divarfiling.mobile.core.design.AppElevations
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.ProfileAvatarEditor
import ir.divarfiling.mobile.core.design.components.SettingsHeroAvatar
import ir.divarfiling.mobile.core.design.components.DfAsyncImage
import ir.divarfiling.mobile.core.design.components.DfBadge
import ir.divarfiling.mobile.core.design.components.DfCard
import ir.divarfiling.mobile.core.design.components.DfDecorImage
import ir.divarfiling.mobile.core.design.components.DfDestructiveButton
import ir.divarfiling.mobile.core.design.components.DfGlassTextButton
import ir.divarfiling.mobile.core.design.components.DfModalBottomSheet
import ir.divarfiling.mobile.core.design.components.DfPrimaryButton
import ir.divarfiling.mobile.core.design.components.DfSecondaryButton
import ir.divarfiling.mobile.core.design.components.DfSheetActions
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold
import ir.divarfiling.mobile.core.design.components.DfSheetSection
import ir.divarfiling.mobile.core.design.components.DfStatusBanner
import ir.divarfiling.mobile.core.design.components.DfStatusTone
import ir.divarfiling.mobile.core.design.components.DfTextField
import ir.divarfiling.mobile.core.license.LicenseState
import ir.divarfiling.mobile.core.network.UserDto

@Composable
fun SettingsHeroCard(
    user: UserDto?,
    onEditProfile: () -> Unit,
    onAvatarClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = AppShapes.Card,
        color = DfThemeColors.surface(),
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
        shadowElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SettingsHeroAvatar(
                user = user,
                onAvatarClick = onAvatarClick,
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.xxs),
            ) {
                Text(
                    user?.fullName?.ifBlank { "مشاور املاک" } ?: "مشاور املاک",
                    style = AppTypography.cardTitle,
                    fontWeight = FontWeight.Bold,
                    color = DfThemeColors.textPrimary(),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                user?.agencyName?.takeIf { it.isNotBlank() }?.let {
                    Text(it, style = AppTypography.labelSmall,
                        color = DfThemeColors.textSecondary(), maxLines = 2,
                        overflow = TextOverflow.Ellipsis)
                }
                user?.phone?.takeIf { it.isNotBlank() }?.let {
                    Text(DateUtils.toPersianDigits(it), style = AppTypography.labelSmall,
                        color = DfThemeColors.textSecondary(), maxLines = 2,
                        overflow = TextOverflow.Ellipsis)
                }
            }
            Surface(
                onClick = onEditProfile,
                modifier = Modifier.size(48.dp),
                shape = AppShapes.IconContainer,
                color = Color.Transparent,
            ) {
                Icon(
                    DfIcons.Pencil,
                    contentDescription = "ویرایش پروفایل",
                    tint = DfThemeColors.textSecondary(),
                    modifier = Modifier.padding(AppSpacing.sm).size(19.dp),
                )
            }
        }
    }
}

@Composable
fun LicenseInsightCard(
    license: LicenseState,
    onRenew: (() -> Unit)? = null,
    onOpenDashboard: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val progress by animateFloatAsState(
        targetValue = license.expiryProgress.coerceIn(0f, 1f),
        label = "licenseProgress",
    )
    val accent = when {
        !license.valid -> DfThemeColors.error()
        license.expiringSoon -> DfThemeColors.warning()
        else -> DfThemeColors.success()
    }
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = AppShapes.Card,
        color = DfThemeColors.surface(),
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
        shadowElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = AppShapes.IconContainer,
                    color = Color.Transparent,
                ) {
                    Icon(
                        DfIcons.Sparkles,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.padding(AppSpacing.sm).size(20.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("وضعیت لایسنس", style = AppTypography.labelSmall,
                        color = DfThemeColors.textSecondary())
                    Text(license.licenseLabel, style = AppTypography.cardTitle,
                        fontWeight = FontWeight.Bold, color = DfThemeColors.textPrimary(),
                        maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
                DfBadge(
                    text = when {
                        !license.valid -> "غیرفعال"
                        license.expiringSoon -> "رو به اتمام"
                        else -> "فعال"
                    },
                    color = Color.Transparent,
                    textColor = accent,
                )
            }
            Text(
                license.expiryHeadline,
                style = AppTypography.bodyDescription,
                fontWeight = FontWeight.Bold,
                color = accent,
            )
            license.expiresAt?.takeIf { it.isNotBlank() }?.let {
                Text(
                    "پایان اعتبار: ${DateUtils.formatForDisplay(it)}",
                    style = AppTypography.labelSmall,
                    color = DfThemeColors.textSecondary(),
                )
            }
            if (license.valid) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(3.dp).clip(AppShapes.Chip),
                    color = accent,
                    trackColor = DfThemeColors.surfaceVariant(),
                )
            } else {
                Text(
                    "برای استفاده از قابلیت‌های دارای لایسنس، یک پلن فعال کنید.",
                    style = AppTypography.labelSmall,
                    color = DfThemeColors.textSecondary(),
                )
            }
            if (onRenew != null) {
                DfSecondaryButton(
                    text = when {
                        !license.valid -> "خرید و فعال‌سازی"
                        license.expiringSoon -> "تمدید لایسنس"
                        else -> "مدیریت لایسنس"
                    },
                    onClick = onRenew,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (onOpenDashboard != null) {
                DfGlassTextButton(
                    text = "مشاهده کلید در داشبورد",
                    onClick = onOpenDashboard,
                    compact = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FeatureChips(license: LicenseState) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
    ) {
        FeatureChip("مدیریت مشتری", license.valid && license.crmEnabled)
        FeatureChip("فایلینگ", license.valid && license.filingEnabled)
        FeatureChip("استخراج فایل", license.canUseLightExtract)
        FeatureChip("Push", license.valid)
    }
}

@Composable
private fun FeatureChip(label: String, enabled: Boolean) {
    DfBadge(
        text = label,
        color = if (enabled) AppColors.GreenLight else DfThemeColors.surfaceVariant(),
        textColor = if (enabled) AppColors.Green else DfThemeColors.textMuted(),
    )
}

@Composable
fun SettingsSectionTitle(title: String, subtitle: String? = null, modifier: Modifier = Modifier) {
    ir.divarfiling.mobile.core.design.components.DfSectionHeader(
        title = title,
        subtitle = subtitle,
        modifier = modifier,
    )
}

@Composable
fun SettingsRowDivider() {
    HorizontalDivider(
        color = DfThemeColors.outlineSubtle(),
        modifier = Modifier.padding(start = 36.dp),
    )
}

@Composable
fun NotificationPrefRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    @DrawableRes iconRes: Int? = null,
    showDivider: Boolean = false,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        if (showDivider) SettingsRowDivider()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 52.dp)
                .toggleable(
                    value = checked,
                    enabled = enabled,
                    role = Role.Switch,
                    onValueChange = onCheckedChange,
                )
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.iconTextGap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp),
                contentAlignment = Alignment.Center,
            ) {
                when {
                    iconRes != null -> DfDecorImage(resId = iconRes, size = 20.dp)
                    icon != null -> Icon(
                        icon,
                        contentDescription = null,
                        tint = DfThemeColors.textSecondary(),
                        modifier = Modifier.size(21.dp),
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.xxs),
            ) {
                Text(
                    title,
                    style = AppTypography.bodyDescription,
                    fontWeight = FontWeight.Medium,
                    color = DfThemeColors.textPrimary(),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    subtitle,
                    style = AppTypography.labelSmall,
                    color = DfThemeColors.textSecondary(),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Switch(
                checked = checked,
                onCheckedChange = null,
                enabled = enabled,
                colors = androidx.compose.material3.SwitchDefaults.colors(
                    checkedTrackColor = DfThemeColors.textPrimary(),
                    checkedThumbColor = DfThemeColors.surface(),
                    uncheckedTrackColor = DfThemeColors.surfaceVariant(),
                    uncheckedBorderColor = DfThemeColors.outlineSubtle(),
                    uncheckedThumbColor = DfThemeColors.textSecondary(),
                ),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DigestHourPicker(
    hour: Int,
    onHourChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showPicker by remember { mutableStateOf(false) }
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
    ) {
        SettingsRowDivider()
        Surface(
            onClick = { showPicker = true },
            shape = AppShapes.CardSmall,
            color = Color.Transparent,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp).padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(DfIcons.Clock, null, tint = DfThemeColors.textSecondary(), modifier = Modifier.size(21.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("ساعت خلاصه روزانه", style = AppTypography.bodyDescription,
                        fontWeight = FontWeight.SemiBold, color = DfThemeColors.textPrimary())

                }
                Text(DateUtils.toPersianDigits(String.format("%02d:00", hour)), style = AppTypography.labelLarge, color = DfThemeColors.textPrimary())
                Icon(DfIcons.ChevronLeft, null, tint = DfThemeColors.textSecondary(), modifier = Modifier.size(16.dp))
            }
        }
        Text(
            "اعلان کارهای امروز و پیگیری معوق حدود این ساعت ارسال می‌شود.",
            style = AppTypography.labelSmall,
            color = DfThemeColors.textSecondary(),
        )
    }
    if (showPicker) {
        AlertDialog(
            onDismissRequest = { showPicker = false },
            title = { Text("انتخاب ساعت ارسال", style = AppTypography.sectionTitle,
                color = DfThemeColors.textPrimary()) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
                    Text("ساعت مناسب دریافت خلاصه روزانه را انتخاب کنید.",
                        style = AppTypography.bodyDescription,
                        color = DfThemeColors.textSecondary())
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                    ) {
                        (6..22).forEach { option ->
                            val selected = option == hour
                            Surface(
                                onClick = {
                                    onHourChange(option)
                                    showPicker = false
                                },
                                shape = AppShapes.Chip,
                                color = if (selected) DfThemeColors.surfaceVariant()
                                    else DfThemeColors.surface(),
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) DfThemeColors.textSecondary()
                                    else DfThemeColors.outlineSubtle(),
                                ),
                            ) {
                                Text(
                                    DateUtils.toPersianDigits(String.format("%02d:00", option)),
                                    modifier = Modifier.padding(horizontal = AppSpacing.sm, vertical = AppSpacing.sm),
                                    style = AppTypography.labelSmall,
                                    color = if (selected) DfThemeColors.textPrimary()
                                        else DfThemeColors.textPrimary(),
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                ir.divarfiling.mobile.core.design.components.DfMaterialTextButton(onClick = { showPicker = false }) {
                    Text("بستن")
                }
            },
            shape = AppShapes.Card,
            containerColor = DfThemeColors.surface(),
        )
    }
}

@Composable
fun SettingsInfoRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    trailing: String? = null,
    onClick: (() -> Unit)? = null,
    showDivider: Boolean = false,
) {
    val content: @Composable () -> Unit = {
        Column(modifier = Modifier.fillMaxWidth()) {
            if (showDivider) SettingsRowDivider()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 52.dp)
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.iconTextGap),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        icon,
                        contentDescription = null,
                        tint = DfThemeColors.textSecondary(),
                        modifier = Modifier.size(18.dp),
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.xxs),
                ) {
                    Text(
                        title,
                        style = AppTypography.bodyDescription,
                        fontWeight = FontWeight.Medium,
                        color = DfThemeColors.textPrimary(),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        subtitle,
                        style = AppTypography.labelSmall,
                        color = DfThemeColors.textSecondary(),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                when {
                    trailing != null -> Text(
                        trailing,
                        modifier = Modifier.widthIn(max = 100.dp),
                        style = AppTypography.labelSmall,
                        color = DfThemeColors.textSecondary(),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    onClick != null -> Icon(
                        DfIcons.ChevronLeft,
                        contentDescription = null,
                        tint = DfThemeColors.textMuted(),
                    )
                }
            }
        }
    }
    if (onClick != null) {
        Surface(onClick = onClick, color = Color.Transparent) { content() }
    } else {
        content()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileEditSheet(
    visible: Boolean,
    fullName: String,
    phone: String,
    user: UserDto?,
    isSaving: Boolean,
    isUploadingAvatar: Boolean,
    onFullNameChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onPickAvatar: () -> Unit,
    onPickGalleryAvatar: () -> Unit,
    onRemoveAvatar: () -> Unit,
    onDismiss: () -> Unit,
    onSave: () -> Unit,
) {
    if (!visible) return
    DfModalBottomSheet(onDismissRequest = { if (!isSaving && !isUploadingAvatar) onDismiss() }, dismissOnScrimOrSwipe = !isSaving && !isUploadingAvatar) {
        DfSheetScaffold(
            title = "ویرایش پروفایل",
            subtitle = "",
            compactContent = true,
            icon = DfIcons.Pencil,
            onClose = if (isSaving || isUploadingAvatar) null else onDismiss,
            footer = {
                DfSheetActions(
                    primaryText = if (isSaving) "در حال ذخیره…" else "ذخیره تغییرات",
                    onPrimary = onSave,
                    primaryEnabled = !isSaving && !isUploadingAvatar && fullName.isNotBlank(),
                    isSubmitting = isSaving,
                    onSecondary = { if (!isSaving && !isUploadingAvatar) onDismiss() },
                )
            },
        ) {
            DfSheetSection(title = "عکس پروفایل") {
                ProfileAvatarEditor(
                    user = user,
                    onChangeAvatar = onPickAvatar,
                    onGalleryPick = onPickGalleryAvatar,
                    onRemove = if (user?.hasCustomAvatar == true || !user?.avatarKey.isNullOrBlank()) {
                        onRemoveAvatar
                    } else {
                        null
                    },
                    isUploadingGallery = isUploadingAvatar,
                    onSurface = true,
                )
            }
            DfSheetSection(title = "اطلاعات کاربری") {
                DfTextField(
                    value = fullName,
                    onValueChange = onFullNameChange,
                    label = "نام کامل",
                    enabled = !isSaving,
                )
                DfTextField(
                    value = phone,
                    onValueChange = onPhoneChange,
                    label = "تلفن",
                    enabled = !isSaving,
                )
            }
        }
    }
}

@Composable
fun LogoutButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = AppShapes.CardSmall,
        color = DfThemeColors.surface(),
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                DfIcons.LogOut,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = DfThemeColors.error(),
            )
            androidx.compose.foundation.layout.Spacer(Modifier.size(AppSpacing.xs))
            Text(
                "خروج از حساب",
                style = AppTypography.bodyDescription,
                fontWeight = FontWeight.SemiBold,
                color = DfThemeColors.error(),
            )
        }
    }
}


@Composable
internal fun SettingsTabBar(selected: String, onSelect: (String) -> Unit, showPostCall: Boolean) {
    val tabs = listOf(Triple("account", "حساب و اشتراک", DfIcons.User),
        Triple("notifications", "اعلان‌ها", DfIcons.Bell),
        Triple("postcall", "دستیار تماس", DfIcons.PhoneIncoming),
        Triple("device", "دستگاه و راهنما", DfIcons.Smartphone)).filter { showPostCall || it.first != "postcall" }
    Surface(color = ir.divarfiling.mobile.core.design.components.DfScreenContainerColor) {
        androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxWidth().padding(horizontal = AppSpacing.screenHorizontal, vertical = 4.dp)) {
            val columns = if (maxWidth.value / androidx.compose.ui.platform.LocalDensity.current.fontScale.coerceAtLeast(1f) < 300f) 2 else tabs.size
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                tabs.chunked(columns).forEach { group ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        group.forEach { (key, label, icon) ->
                            val active = key == selected
                            Surface(onClick = { onSelect(key) }, modifier = Modifier.weight(1f).semantics { this.selected = active; role = Role.Tab },
                                shape = AppShapes.CardSmall, color = Color.Transparent) {
                                Column(Modifier.fillMaxWidth().defaultMinSize(minHeight = 56.dp).padding(vertical = 5.dp, horizontal = 2.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Icon(icon, null, tint = if (active) DfThemeColors.textPrimary() else DfThemeColors.textSecondary(), modifier = Modifier.size(19.dp))
                                    Text(label, style = AppTypography.labelSmall, textAlign = TextAlign.Center,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                        color = if (active) DfThemeColors.textPrimary() else DfThemeColors.textSecondary())
                                    Box(Modifier.fillMaxWidth(0.55f).height(2.dp).background(if (active) DfThemeColors.textPrimary() else Color.Transparent, CircleShape))
                                }
                            }
                        }
                        repeat(columns - group.size) { androidx.compose.foundation.layout.Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }
    }
}
