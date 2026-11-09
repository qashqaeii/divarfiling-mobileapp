package ir.divarfiling.mobile.feature.filing.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfColors
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfErrorBanner
import ir.divarfiling.mobile.core.design.components.DfGlassTextButton
import ir.divarfiling.mobile.core.design.components.DfPrimaryButton
import ir.divarfiling.mobile.core.design.components.DfSecondaryButton
import ir.divarfiling.mobile.core.design.components.DfSheetActions
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold
import ir.divarfiling.mobile.core.design.components.DfTextField
import ir.divarfiling.mobile.core.util.PhoneNormalizer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListingOwnerPhoneSheet(
    name: String,
    phone: String,
    isSaving: Boolean,
    onNameChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onSave: () -> Unit,
    onCall: (String) -> Unit,
    onSms: (String) -> Unit = {},
    onWhatsApp: (String) -> Unit = {},
    onBale: (String) -> Unit = {},
    onDismiss: () -> Unit,
    divarEnabled: Boolean = false,
    divarStatusLoading: Boolean = false,
    divarButtonState: String = "connect",
    divarShowConnectedBadge: Boolean = false,
    divarPhoneMasked: String = "",
    divarConnectStep: String = "idle",
    divarConnectPhone: String = "",
    divarOtp: String = "",
    divarBusy: Boolean = false,
    divarError: String? = null,
    onDivarConnectPhoneChange: (String) -> Unit = {},
    onDivarOtpChange: (String) -> Unit = {},
    onDivarAction: () -> Unit = {},
    onDivarSendOtp: () -> Unit = {},
    onDivarVerifyOtp: () -> Unit = {},
    onDivarCancelConnect: () -> Unit = {},
    onDivarBackToPhone: () -> Unit = {},
    onDivarDisconnect: () -> Unit = {},
    onDivarOpenCaptcha: (() -> Unit)? = null,
    onDivarRetryAfterCaptcha: () -> Unit = {},
    divarUrl: String? = null,
    onOpenDivar: (() -> Unit)? = null,
) {
    val busy = isSaving || divarBusy
    val showConnectFlow = divarEnabled && divarConnectStep != "idle"
    val showCaptchaFlow = divarEnabled && divarButtonState == "captcha" && onDivarOpenCaptcha != null
    val previewName = name.trim().ifBlank { "مالک ثبت‌نشده" }
    val hasPhone = phone.isNotBlank()

    DfSheetScaffold(
        title = "مالک آگهی",
        subtitle = if (divarEnabled) {
            "ثبت سریع تماس یا دریافت مستقیم از دیوار"
        } else {
            "نام و شماره را برای پیگیری سریع نگه دارید"
        },
        sectionLabel = "فایلینگ",
        icon = DfIcons.User,
        iconContainerColor = DfThemeColors.primaryContainer(),
        iconTint = DfThemeColors.primary(),
        onClose = onDismiss,
        bodyHeightFraction = when {
            showConnectFlow || showCaptchaFlow -> 0.82f
            hasPhone -> 0.72f
            else -> 0.62f
        },
        footer = {
            DfSheetActions(
                primaryText = if (isSaving) "در حال ذخیره…" else "ذخیره مالک",
                onPrimary = onSave,
                primaryEnabled = !busy,
                isSubmitting = isSaving,
                onSecondary = onDismiss,
            )
        },
    ) {
        OwnerIdentityPreview(
            name = previewName,
            phone = phone,
            connectedToDivar = divarEnabled && divarShowConnectedBadge,
            maskedDivarPhone = divarPhoneMasked,
        )

        if (divarEnabled && divarShowConnectedBadge) {
            DivarSessionBar(
                maskedPhone = divarPhoneMasked,
                enabled = !busy,
                onDisconnect = onDivarDisconnect,
            )
        }

        OwnerContactFormCard(
            name = name,
            phone = phone,
            busy = busy,
            divarEnabled = divarEnabled,
            divarButtonState = divarButtonState,
            divarBusy = divarBusy || divarStatusLoading,
            connectStepIdle = divarConnectStep == "idle",
            onNameChange = onNameChange,
            onPhoneChange = onPhoneChange,
            onDivarAction = {
                when (divarButtonState) {
                    "captcha" -> {
                        if (onDivarOpenCaptcha != null) onDivarOpenCaptcha() else onDivarRetryAfterCaptcha()
                    }
                    else -> onDivarAction()
                }
            },
        )

        if (!divarError.isNullOrBlank()) {
            DfErrorBanner(divarError)
        }

        if (hasPhone) {
            OwnerQuickActionsCard(
                onCall = { onCall(phone) },
                onSms = { onSms(phone) },
                onWhatsApp = { onWhatsApp(phone) },
                onBale = { onBale(phone) },
            )
        }

        if (showConnectFlow) {
            DivarConnectPanel(
                step = divarConnectStep,
                phone = divarConnectPhone,
                otp = divarOtp,
                busy = divarBusy,
                onPhoneChange = onDivarConnectPhoneChange,
                onOtpChange = onDivarOtpChange,
                onSendOtp = onDivarSendOtp,
                onVerifyOtp = onDivarVerifyOtp,
                onCancel = onDivarCancelConnect,
                onBackToPhone = onDivarBackToPhone,
            )
        }

        if (showCaptchaFlow) {
            DivarCaptchaPanel(
                busy = divarBusy,
                onOpenCaptcha = onDivarOpenCaptcha!!,
                onRetry = onDivarRetryAfterCaptcha,
            )
        }

        if (onOpenDivar != null && !divarUrl.isNullOrBlank()) {
            DfGlassTextButton(
                text = "مشاهده آگهی در دیوار",
                onClick = onOpenDivar,
                modifier = Modifier.fillMaxWidth(),
                accent = DfThemeColors.primary(),
                compact = true,
            )
        }

        Text(
            text = if (divarEnabled) {
                "دریافت از دیوار فقط شماره را پر می‌کند؛ برای ثبت نهایی «ذخیره مالک» را بزنید."
            } else {
                "با ذخیره، اطلاعات مالک روی همین آگهی نگه داشته می‌شود."
            },
            style = AppTypography.meta,
            color = DfThemeColors.textMuted(),
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
        )
    }
}

@Composable
private fun OwnerIdentityPreview(
    name: String,
    phone: String,
    connectedToDivar: Boolean,
    maskedDivarPhone: String,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = FilingChrome.shape,
        color = DfThemeColors.primaryContainer().copy(alpha = if (DfThemeColors.isDark()) 0.35f else 0.55f),
        border = FilingChrome.border(emphasized = true),
        shadowElevation = FilingChrome.elevation,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(DfThemeColors.primary().copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = DfIcons.User,
                    contentDescription = null,
                    tint = DfThemeColors.primary(),
                    modifier = Modifier.size(22.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = name,
                    style = AppTypography.cardTitle,
                    fontWeight = FontWeight.Bold,
                    color = DfThemeColors.textPrimary(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (phone.isNotBlank()) phone else "شماره هنوز ثبت نشده",
                    style = AppTypography.bodyDescription,
                    color = if (phone.isNotBlank()) DfThemeColors.textSecondary() else DfThemeColors.textMuted(),
                    fontWeight = if (phone.isNotBlank()) FontWeight.SemiBold else FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (connectedToDivar) {
                    Text(
                        text = buildString {
                            append("متصل به دیوار")
                            if (maskedDivarPhone.isNotBlank()) append(" · $maskedDivarPhone")
                        },
                        style = AppTypography.meta,
                        color = DfColors.Green,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun DivarSessionBar(
    maskedPhone: String,
    enabled: Boolean,
    onDisconnect: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = FilingChrome.shapeSmall,
        color = DfColors.Green.copy(alpha = 0.10f),
        border = BorderStroke(1.dp, DfColors.Green.copy(alpha = 0.22f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(DfColors.Green.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = DfIcons.Check,
                    contentDescription = null,
                    tint = DfColors.Green,
                    modifier = Modifier.size(14.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "حساب دیوار متصل است",
                    style = AppTypography.meta,
                    fontWeight = FontWeight.Bold,
                    color = DfColors.Green,
                )
                if (maskedPhone.isNotBlank()) {
                    Text(
                        text = maskedPhone,
                        style = AppTypography.meta,
                        color = DfThemeColors.textMuted(),
                        maxLines = 1,
                    )
                }
            }
            Surface(
                onClick = onDisconnect,
                enabled = enabled,
                shape = FilingChrome.shapeSmall,
                color = Color.Transparent,
            ) {
                Text(
                    text = "قطع اتصال",
                    style = AppTypography.meta,
                    fontWeight = FontWeight.SemiBold,
                    color = DfThemeColors.error(),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                )
            }
        }
    }
}

@Composable
private fun OwnerContactFormCard(
    name: String,
    phone: String,
    busy: Boolean,
    divarEnabled: Boolean,
    divarButtonState: String,
    divarBusy: Boolean,
    connectStepIdle: Boolean,
    onNameChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onDivarAction: () -> Unit,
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
            verticalArrangement = Arrangement.spacedBy(AppSpacing.md),
        ) {
            FilingSectionTitle(
                title = "اطلاعات تماس",
                subtitle = "شماره را دستی وارد کنید یا از دیوار بگیرید",
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "شماره موبایل",
                    style = AppTypography.meta,
                    fontWeight = FontWeight.SemiBold,
                    color = DfThemeColors.textSecondary(),
                )
                DfTextField(
                    value = phone,
                    onValueChange = { onPhoneChange(PhoneNormalizer.normalize(it)) },
                    label = null,
                    placeholder = "۰۹۱۲۱۲۳۴۵۶۷",
                    enabled = !busy,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                )
                if (divarEnabled) {
                    DivarFetchButton(
                        state = divarButtonState,
                        loading = divarBusy,
                        enabled = !busy && connectStepIdle,
                        onClick = onDivarAction,
                    )
                }
            }

            HorizontalDivider(color = DfThemeColors.outlineSubtle().copy(alpha = 0.45f))

            DfTextField(
                value = name,
                onValueChange = onNameChange,
                label = "نام و نام خانوادگی",
                placeholder = "مثلاً علی رضایی",
                enabled = !busy,
            )
        }
    }
}

@Composable
private fun DivarFetchButton(
    state: String,
    loading: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val label = when {
        loading || state == "loading" -> "در حال دریافت…"
        state == "fetch" -> "دریافت شماره از دیوار"
        state == "captcha" -> "حل کپچا در دیوار"
        state == "reconnect" -> "اتصال مجدد به دیوار"
        else -> "اتصال به دیوار"
    }
    val icon: ImageVector = when (state) {
        "fetch" -> DfIcons.Download
        "captcha" -> DfIcons.ExternalLink
        "loading" -> DfIcons.Download
        else -> DfIcons.Lock
    }
    Surface(
        onClick = onClick,
        enabled = enabled && !loading && state != "loading",
        modifier = Modifier.fillMaxWidth(),
        shape = FilingChrome.shapeSmall,
        color = DfThemeColors.primary().copy(alpha = 0.08f),
        border = BorderStroke(1.dp, DfThemeColors.primary().copy(alpha = 0.20f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (loading || state == "loading") {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                    color = DfThemeColors.primary(),
                )
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = DfThemeColors.primary(),
                    modifier = Modifier.size(16.dp),
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = AppTypography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = DfThemeColors.primary(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun OwnerQuickActionsCard(
    onCall: () -> Unit,
    onSms: () -> Unit,
    onWhatsApp: () -> Unit,
    onBale: () -> Unit,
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
                title = "ارتباط سریع",
                subtitle = "تماس، پیامک یا پیام‌رسان",
            )
            ListingOwnerContactActions(
                onCall = onCall,
                onSms = onSms,
                onWhatsApp = onWhatsApp,
                onBale = onBale,
            )
        }
    }
}

@Composable
private fun DivarConnectPanel(
    step: String,
    phone: String,
    otp: String,
    busy: Boolean,
    onPhoneChange: (String) -> Unit,
    onOtpChange: (String) -> Unit,
    onSendOtp: () -> Unit,
    onVerifyOtp: () -> Unit,
    onCancel: () -> Unit,
    onBackToPhone: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = FilingChrome.shape,
        color = FilingChrome.surface(),
        border = FilingChrome.border(emphasized = true),
        shadowElevation = FilingChrome.elevationRaised,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            FilingSectionTitle(
                title = if (step == "otp") "تأیید اتصال دیوار" else "اتصال حساب دیوار",
                subtitle = if (step == "otp") {
                    "کد پیامک‌شده را وارد کنید"
                } else {
                    "شماره موبایل حساب دیوار خود را وارد کنید"
                },
                icon = DfIcons.Lock,
            )

            DivarStepIndicator(activeStep = if (step == "otp") 2 else 1)

            if (step == "phone") {
                DfTextField(
                    value = phone,
                    onValueChange = { onPhoneChange(PhoneNormalizer.normalize(it)) },
                    label = "شماره موبایل دیوار",
                    placeholder = "۰۹۱۲…",
                    enabled = !busy,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                )
                DfPrimaryButton(
                    text = if (busy) "در حال ارسال…" else "ارسال کد تأیید",
                    onClick = onSendOtp,
                    enabled = !busy,
                    loading = busy,
                    compact = true,
                )
                DfGlassTextButton(
                    text = "انصراف",
                    onClick = onCancel,
                    modifier = Modifier.fillMaxWidth(),
                    accent = DfThemeColors.textMuted(),
                    compact = true,
                )
            } else {
                DfTextField(
                    value = otp,
                    onValueChange = onOtpChange,
                    label = "کد تأیید",
                    placeholder = "کد پیامک",
                    enabled = !busy,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
                DfPrimaryButton(
                    text = if (busy) "در حال تأیید…" else "تأیید و اتصال",
                    onClick = onVerifyOtp,
                    enabled = !busy,
                    loading = busy,
                    compact = true,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                ) {
                    DfGlassTextButton(
                        text = "ارسال مجدد",
                        onClick = onBackToPhone,
                        modifier = Modifier.weight(1f),
                        accent = DfThemeColors.primary(),
                        compact = true,
                    )
                    DfGlassTextButton(
                        text = "انصراف",
                        onClick = onCancel,
                        modifier = Modifier.weight(1f),
                        accent = DfThemeColors.textMuted(),
                        compact = true,
                    )
                }
            }
        }
    }
}

@Composable
private fun DivarStepIndicator(activeStep: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DivarStepDot(index = 1, label = "شماره", active = activeStep >= 1, current = activeStep == 1)
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(DfThemeColors.outlineSubtle().copy(alpha = 0.55f)),
        )
        DivarStepDot(index = 2, label = "کد", active = activeStep >= 2, current = activeStep == 2)
    }
}

@Composable
private fun DivarStepDot(
    index: Int,
    label: String,
    active: Boolean,
    current: Boolean,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(
                    if (active) DfThemeColors.primary() else DfThemeColors.outlineSubtle().copy(alpha = 0.35f),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = index.toString(),
                style = AppTypography.meta,
                fontWeight = FontWeight.Bold,
                color = if (active) Color.White else DfThemeColors.textMuted(),
            )
        }
        Text(
            text = label,
            style = AppTypography.meta,
            fontWeight = if (current) FontWeight.Bold else FontWeight.Medium,
            color = if (current) DfThemeColors.textPrimary() else DfThemeColors.textMuted(),
        )
    }
}

@Composable
private fun DivarCaptchaPanel(
    busy: Boolean,
    onOpenCaptcha: () -> Unit,
    onRetry: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = FilingChrome.shape,
        color = DfThemeColors.warningContainer().copy(alpha = if (DfThemeColors.isDark()) 0.35f else 0.65f),
        border = BorderStroke(1.dp, DfThemeColors.warning().copy(alpha = 0.28f)),
        shadowElevation = FilingChrome.elevation,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            FilingSectionTitle(
                title = "نیاز به حل کپچا",
                subtitle = "کپچا را در دیوار حل کنید، سپس بررسی مجدد بزنید",
                icon = DfIcons.ExternalLink,
            )
            DfSecondaryButton(
                text = "باز کردن صفحه دیوار",
                onClick = onOpenCaptcha,
                enabled = !busy,
                compact = true,
            )
            DfPrimaryButton(
                text = if (busy) "در حال بررسی…" else "بررسی مجدد",
                onClick = onRetry,
                enabled = !busy,
                loading = busy,
                compact = true,
            )
        }
    }
}
