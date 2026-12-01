package ir.divarfiling.mobile.feature.filing.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import ir.divarfiling.mobile.core.design.components.DfConfirmBottomSheet
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.components.DfFeatureCard
import ir.divarfiling.mobile.core.design.components.DfFeatureStatus
import ir.divarfiling.mobile.core.design.components.DfFeatureSection
import ir.divarfiling.mobile.core.design.components.DfUnifiedButton
import ir.divarfiling.mobile.core.design.components.DfButtonKind
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.runtime.remember
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfColors
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfErrorBanner
import ir.divarfiling.mobile.core.design.components.DfPrimaryButton
import ir.divarfiling.mobile.core.design.components.DfSecondaryButton
import ir.divarfiling.mobile.core.design.components.DfSheetActions
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold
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
    onDivarSendOtp: () -> Unit = {},
    onDivarVerifyOtp: () -> Unit = {},
    onDivarCancelConnect: () -> Unit = {},
    onDivarBackToPhone: () -> Unit = {},
    onDivarDisconnect: () -> Unit = {},
    onDivarAction: () -> Unit = {},
    onDivarOpenCaptcha: (() -> Unit)? = null,
    onDivarRetryAfterCaptcha: () -> Unit = {},
    divarUrl: String? = null,
    onOpenDivar: (() -> Unit)? = null,
    divarListingOutcome: String = "",
    divarStatusFailed: Boolean = false,
    divarOtpRemaining: Int = 0,
    divarResendRemaining: Int = 0,
    divarFetched: Boolean = false,
    divarConnectionLimited: Boolean = false,
    onDivarRefresh: () -> Unit = {},
    onDivarResendOtp: () -> Unit = {},
) {
    val busy = isSaving || divarBusy
    val showConnectFlow = divarEnabled && divarConnectStep != "idle"
    val showCaptchaFlow = divarEnabled && !divarStatusFailed && divarButtonState == "captcha" && onDivarOpenCaptcha != null
    val previewName = name.trim().ifBlank { "مالک ثبت‌نشده" }
    val hasPhone = phone.isNotBlank()
    val canSave = !busy && !showConnectFlow && (name.trim().isNotBlank() || phone.isNotBlank()) &&
        (phone.isBlank() || PhoneNormalizer.isValidIranContactPhone(phone))
    var confirmDisconnect by remember { mutableStateOf(false) }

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
        onClose = { if (!busy) onDismiss() },
        compactContent = true,
        contentScrollKey = divarConnectStep,
        bodyHeightFraction = when {
            showConnectFlow || showCaptchaFlow -> 0.88f
            hasPhone -> 0.74f
            else -> 0.79f
        },
        footer = if (showConnectFlow) null else ({
            DfSheetActions(
                primaryText = if (isSaving) "در حال ذخیره…" else "ذخیره مالک",
                onPrimary = onSave,
                primaryEnabled = canSave,
                isSubmitting = isSaving,
                onSecondary = { if (!busy) onDismiss() },
            )
        }),
    ) {
        OwnerIdentityPreview(
            name = previewName,
            phone = phone,
            connectedToDivar = divarEnabled && divarShowConnectedBadge,
            maskedDivarPhone = divarPhoneMasked,
        )

        if (divarStatusLoading) {
            androidx.compose.material3.LinearProgressIndicator(Modifier.fillMaxWidth())
            Text("در حال دریافت وضعیت ثبت‌شده نشست…", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
        } else if (divarStatusFailed) {
            DfFeatureCard {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("وضعیت اتصال در دسترس نیست", style = AppTypography.cardTitle)
                    DfUnifiedButton("بررسی مجدد", onDivarRefresh, Modifier.fillMaxWidth(), DfButtonKind.Secondary, enabled = !busy, compact = true)
                }
            }
        } else if (divarEnabled) {
            DfFeatureCard {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("حساب دیوار", Modifier.weight(1f), style = AppTypography.cardTitle, fontWeight = FontWeight.SemiBold)
                        DfFeatureStatus(when (divarButtonState) {
                            "fetch" -> "نشست ثبت‌شده"
                            "review" -> "نیازمند بررسی"
                            "reconnect" -> "ورود مجدد"
                            "captcha" -> "نیازمند تأیید تماس"
                            "provider_blocked" -> "محدود"
                            else -> "متصل نیست"
                        }, positive = false, warning = divarConnectionLimited || divarButtonState in setOf("review", "reconnect", "captcha", "provider_blocked"))
                    }
                    if (divarPhoneMasked.isNotBlank()) Text(DateUtils.toPersianDigits(divarPhoneMasked), style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                    val hint = when (divarButtonState) {
                        "fetch" -> "نشست ورود ثبت شده است؛ این وضعیت، مجوز فعلی تماس را تضمین نمی‌کند." 
                        "review" -> "اعتبار نشست نیاز به بررسی دارد؛ قطع اتصال هنوز قطعی نیست."
                        "reconnect" -> "برای دریافت شماره دوباره وارد حساب دیوار شوید."
                        "captcha" -> "آخرین وضعیت ثبت‌شده نیازمند تأیید تماس است. رفع محدودیت باید توسط دیوار تأیید شود."
                        "provider_blocked" -> "دریافت شماره در حال حاضر از سمت دیوار محدود است."
                        else -> ""
                    }
                    if (hint.isNotBlank()) Text(hint, style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary())
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DfUnifiedButton("وضعیت ثبت‌شده", onDivarRefresh, Modifier.weight(1f), DfButtonKind.Secondary, enabled = !busy && !showConnectFlow, compact = true)
                        if (divarShowConnectedBadge || divarPhoneMasked.isNotBlank()) DfUnifiedButton("قطع اتصال", { confirmDisconnect = true }, Modifier.weight(1f), DfButtonKind.Destructive, enabled = !busy && !showConnectFlow, compact = true)
                    }
                }
            }
        }

        if (divarListingOutcome == "chat_only") {
            DfFeatureCard {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    DfFeatureStatus("آگهی چت‌محور", warning = true)
                    Text("دیوار برای این آگهی شماره تماس عمومی ارائه نمی‌کند. ارتباط از طریق چت رسمی دیوار امکان‌پذیر است.", style = AppTypography.bodyDescription)
                    if (onOpenDivar != null) DfUnifiedButton("مشاهده و چت در دیوار", onOpenDivar, Modifier.fillMaxWidth(), DfButtonKind.Secondary, icon = DfIcons.ExternalLink)
                }
            }
        }
        if (divarFetched) {
            DfFeatureStatus("شماره دریافت شد؛ برای ثبت نهایی ذخیره کنید.", positive = true)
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
                otpRemaining = divarOtpRemaining, resendRemaining = divarResendRemaining,
                onResend = onDivarResendOtp,
            )
        }

        OwnerContactFormCard(
            name = name,
            phone = phone,
            busy = busy,
            divarEnabled = divarEnabled && !divarStatusFailed && divarListingOutcome != "chat_only" && !showCaptchaFlow && !showConnectFlow,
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

        if (hasPhone && !showConnectFlow) {
            OwnerQuickActionsCard(
                onCall = { onCall(phone) },
                onSms = { onSms(phone) },
                onWhatsApp = { onWhatsApp(phone) },
                onBale = { onBale(phone) },
            )
        }

        if (showCaptchaFlow && !showConnectFlow) {
            DivarCaptchaPanel(
                busy = divarBusy,
                onOpenCaptcha = onDivarOpenCaptcha!!,
                onRetry = onDivarRetryAfterCaptcha,
            )
        }

        if (onOpenDivar != null && !divarUrl.isNullOrBlank() && divarListingOutcome != "chat_only") {
            DfSecondaryButton(
                text = "مشاهده آگهی در دیوار",
                onClick = onOpenDivar,
                modifier = Modifier.fillMaxWidth(),
                compact = false,
            )
        }

        Text(
            text = if (divarEnabled) {
                "دریافت از دیوار فقط شماره را پر می‌کند؛ برای ثبت نهایی «ذخیره مالک» را بزنید."
            } else {
                "با ذخیره، اطلاعات مالک روی همین آگهی نگه داشته می‌شود."
            },
            style = AppTypography.meta,
            color = DfThemeColors.textSecondary(),
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
        )
    }
    if (confirmDisconnect) DfConfirmBottomSheet(
        title = "قطع اتصال حساب دیوار",
        message = "اتصال حساب دیوار در فایلینگ قطع می‌شود. برای دریافت شماره دوباره باید وارد شوید. اطلاعات مالک ذخیره‌شده حذف نمی‌شود.",
        onConfirm = { confirmDisconnect = false; onDivarDisconnect() },
        onDismiss = { confirmDisconnect = false },
        confirmText = "قطع اتصال",
        destructive = true,
    )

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
        color = DfThemeColors.primary().copy(alpha = if (DfThemeColors.isDark()) 0.12f else 0.06f),
        shadowElevation = 0.dp,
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
                    .background(DfThemeColors.primary().copy(alpha = 0.12f)),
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
                            append("نشست ورود ثبت شده")
                            if (maskedDivarPhone.isNotBlank()) append(" · $maskedDivarPhone")
                        },
                        style = AppTypography.meta,
                        color = DfThemeColors.textSecondary(),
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
        shadowElevation = 0.dp,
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
                    tint = DfThemeColors.success(),
                    modifier = Modifier.size(14.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "نشست ورود ثبت شده",
                    style = AppTypography.meta,
                    fontWeight = FontWeight.Bold,
                    color = DfThemeColors.success(),
                )
                if (maskedPhone.isNotBlank()) {
                    Text(
                        text = maskedPhone,
                        style = AppTypography.meta,
                        color = DfThemeColors.textSecondary(),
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
                SoftOwnerField(
                    value = phone,
                    onValueChange = { onPhoneChange(PhoneNormalizer.normalize(it)) },
                    label = "شماره تماس",
                    placeholder = "۰۹۱۲… یا ۰۲۱…",
                    enabled = !busy,
                    keyboardType = KeyboardType.Phone,
                    leadingIcon = DfIcons.Phone,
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

            HorizontalDivider(color = DfThemeColors.outlineSubtle().copy(alpha = 0.35f))

            SoftOwnerField(
                value = name,
                onValueChange = onNameChange,
                label = "نام و نام خانوادگی",
                placeholder = "مثلاً علی رضایی",
                enabled = !busy,
                leadingIcon = DfIcons.User,
            )
        }
    }
}

@Composable
private fun SoftOwnerField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    enabled: Boolean,
    leadingIcon: ImageVector,
    keyboardType: KeyboardType = KeyboardType.Text,
) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val bg by animateColorAsState(
        targetValue = if (focused) {
            DfThemeColors.surfaceVariant().copy(alpha = 0.62f)
        } else {
            DfThemeColors.surfaceVariant().copy(alpha = 0.42f)
        },
        animationSpec = tween(180, easing = FastOutSlowInEasing),
        label = "softOwnerFieldBg",
    )
    val hairline by animateColorAsState(
        targetValue = if (focused) {
            DfThemeColors.primary().copy(alpha = 0.22f)
        } else {
            DfThemeColors.outlineSubtle().copy(alpha = 0.28f)
        },
        animationSpec = tween(180, easing = FastOutSlowInEasing),
        label = "softOwnerFieldLine",
    )

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label,
            style = AppTypography.meta,
            fontWeight = FontWeight.SemiBold,
            color = DfThemeColors.textSecondary(),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 52.dp)
                .clip(AppShapes.Field)
                .background(bg, AppShapes.Field)
                .border(1.dp, hairline, AppShapes.Field)
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = if (focused || value.isNotBlank()) {
                    DfThemeColors.primary()
                } else {
                    DfThemeColors.textMuted()
                },
                modifier = Modifier.size(18.dp),
            )
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.weight(1f),
                enabled = enabled,
                singleLine = true,
                textStyle = AppTypography.bodyDescription.copy(color = DfThemeColors.textPrimary()),
                cursorBrush = SolidColor(DfThemeColors.primary()),
                keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                interactionSource = interaction,
                decorationBox = { inner ->
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = AppTypography.bodyDescription,
                            color = DfThemeColors.textSecondary(),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    inner()
                },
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
        state == "review" -> "بررسی اعتبار نشست"
        state == "provider_blocked" -> "بررسی وضعیت محدودیت"
        else -> "اتصال به دیوار"
    }
    val icon: ImageVector = when (state) {
        "fetch" -> DfIcons.Download
        "captcha" -> DfIcons.ExternalLink
        "loading" -> DfIcons.Download
        else -> DfIcons.Lock
    }
    ir.divarfiling.mobile.core.design.components.DfUnifiedButton(
        label, onClick, Modifier.fillMaxWidth(), ir.divarfiling.mobile.core.design.components.DfButtonKind.Tonal,
        enabled = enabled, loading = loading || state == "loading", icon = icon,
    )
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
    otpRemaining: Int,
    resendRemaining: Int,
    onResend: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = FilingChrome.shape,
        color = FilingChrome.surface(),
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

            Text("این اتصال برای استفاده شخصی شماست؛ دسترسی تماس تابع تأیید دیوار است.", style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary())

            DivarStepIndicator(activeStep = if (step == "otp") 2 else 1)

            if (step == "phone") {
                SoftOwnerField(
                    value = phone,
                    onValueChange = { onPhoneChange(PhoneNormalizer.normalize(it)) },
                    label = "شماره موبایل دیوار",
                    placeholder = "۰۹۱۲…",
                    enabled = !busy,
                    keyboardType = KeyboardType.Phone,
                    leadingIcon = DfIcons.Phone,
                )
                DfPrimaryButton(
                    text = if (busy) "در حال ارسال…" else "ارسال کد تأیید",
                    onClick = onSendOtp,
                    enabled = !busy && resendRemaining == 0 && PhoneNormalizer.isValidIranMobile(phone),
                    loading = busy,
                    compact = true,
                )
                if (resendRemaining > 0) Text(DateUtils.toPersianDigits("ارسال مجدد پس از $resendRemaining ثانیه"), style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                DfSecondaryButton(
                    text = "انصراف",
                    onClick = onCancel,
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth(),
                    compact = true,
                )
            } else {
                SoftOwnerField(
                    value = otp,
                    onValueChange = onOtpChange,
                    label = "کد تأیید",
                    placeholder = "کد پیامک",
                    enabled = !busy,
                    keyboardType = KeyboardType.Number,
                    leadingIcon = DfIcons.Lock,
                )
                Text(if (otpRemaining > 0) DateUtils.toPersianDigits("اعتبار کد: $otpRemaining ثانیه") else "مهلت کد تمام شده است.", style = AppTypography.labelLarge, color = if (otpRemaining > 0) DfThemeColors.textSecondary() else DfThemeColors.error())
                DfPrimaryButton(
                    text = if (busy) "در حال تأیید…" else "تأیید و اتصال",
                    onClick = onVerifyOtp,
                    enabled = !busy && otpRemaining > 0 && otp.length >= 4,
                    loading = busy,
                    compact = true,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                ) {
                    DfSecondaryButton(
                        text = if (resendRemaining > 0) DateUtils.toPersianDigits("$resendRemaining ثانیه") else "ارسال مجدد",
                        onClick = onResend,
                        enabled = !busy && resendRemaining == 0,
                        modifier = Modifier.weight(1f),
                        compact = true,
                    )
                    DfSecondaryButton(
                        text = "انصراف",
                        onClick = onCancel,
                        enabled = !busy,
                        modifier = Modifier.weight(1f),
                        compact = true,
                    )
                }
                DfUnifiedButton("تغییر شماره", onBackToPhone, Modifier.fillMaxWidth(), DfButtonKind.Text, enabled = !busy, compact = true)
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
                .background(DfThemeColors.outlineSubtle().copy(alpha = 0.45f)),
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
                color = if (active) androidx.compose.material3.MaterialTheme.colorScheme.onPrimary else DfThemeColors.textSecondary(),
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
        color = DfThemeColors.warningContainer().copy(alpha = if (DfThemeColors.isDark()) 0.35f else 0.55f),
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
                subtitle = "تأیید امنیتی فقط در صفحه رسمی دیوار انجام می‌شود؛ بازگشت از مرورگر نشانه رفع محدودیت نیست.",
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
