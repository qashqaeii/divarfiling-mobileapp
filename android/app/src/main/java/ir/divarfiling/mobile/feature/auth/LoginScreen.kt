package ir.divarfiling.mobile.feature.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import ir.divarfiling.mobile.core.design.components.DfMaterialButton as Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Surface
import ir.divarfiling.mobile.core.design.components.DfMaterialTextButton as TextButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import compose.icons.LucideIcons
import compose.icons.lucideicons.Eye
import compose.icons.lucideicons.EyeOff
import ir.divarfiling.mobile.BuildConfig
import ir.divarfiling.mobile.R
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfHaptics
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfCard
import ir.divarfiling.mobile.core.design.components.DfScreenBackground
import ir.divarfiling.mobile.core.design.components.DfStatusBanner
import ir.divarfiling.mobile.core.design.components.DfStatusTone
import ir.divarfiling.mobile.core.design.components.DfTextField

@Composable
fun LoginScreen(
    onLoggedIn: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var passwordVisible by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()
    val haptics = DfHaptics.rememberPerformer()

    DfScreenBackground(modifier = Modifier.fillMaxSize()) {
        // Backdrop stays full-bleed; only interactive content consumes system insets.
        Box(
            modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().imePadding(),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 460.dp)
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
                    .padding(horizontal = AppSpacing.screenHorizontal, vertical = AppSpacing.md),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(AppSpacing.md),
            ) {
                LoginHeroSection()
                LoginFeatureChips()

                DfCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                    ) {
                    Text(
                        text = when (state.step) {
                            AuthStep.OtpCode -> "تأیید شماره موبایل"
                            AuthStep.NewPassword -> if (state.mode == AuthMode.Forgot)
                                "تعیین رمز جدید" else "تکمیل ثبت‌نام"
                            else -> when (state.mode) {
                                AuthMode.Register -> "ساخت حساب"
                                AuthMode.Forgot -> "بازیابی رمز عبور"
                                else -> "ورود به میزکار"
                            }
                        },
                        style = AppTypography.sectionTitle,
                        fontWeight = FontWeight.Bold,
                        color = DfThemeColors.textPrimary(),
                    )
                    Text(
                        text = when (state.step) {
                            AuthStep.OtpCode -> "کد ارسال‌شده به ${state.phoneDisplay.ifBlank { "شماره شما" }} را وارد کنید."
                            AuthStep.NewPassword -> "برای حساب خود یک رمز عبور امن انتخاب کنید."
                            else -> when (state.mode) {
                                AuthMode.Otp -> "کد ورود را برای شماره موبایل شما ارسال می‌کنیم."
                                AuthMode.Register -> "برای ساخت حساب، شماره موبایل را وارد کنید."
                                AuthMode.Forgot -> "برای بازیابی رمز، شماره موبایل را وارد کنید."
                                else -> "با شماره موبایل و رمز عبور خود وارد شوید."
                            }
                        },
                        style = AppTypography.bodyDescription,
                        color = DfThemeColors.textSecondary(),
                    )

                    if (state.step == AuthStep.Credentials) {
                        if (state.mode == AuthMode.Forgot) {
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.CenterStart,
                            ) {
                                TextButton(onClick = { viewModel.selectMode(AuthMode.Password) }) {
                                    Text(
                                        "بازگشت به ورود",
                                        style = AppTypography.labelSmall,
                                        color = DfThemeColors.primary(),
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }
                        } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                        ) {
                            AuthModeChip(
                                label = "رمز عبور",
                                selected = state.mode == AuthMode.Password,
                                onClick = { viewModel.selectMode(AuthMode.Password) },
                                modifier = Modifier.weight(1f),
                            )
                            AuthModeChip(
                                label = "کد پیامکی",
                                selected = state.mode == AuthMode.Otp,
                                onClick = { viewModel.selectMode(AuthMode.Otp) },
                                modifier = Modifier.weight(1.18f),
                            )
                            AuthModeChip(
                                label = "ثبت‌نام",
                                selected = state.mode == AuthMode.Register,
                                onClick = { viewModel.selectMode(AuthMode.Register) },
                                modifier = Modifier.weight(0.88f),
                            )
                        }
                        }
                    }

                    if (state.step == AuthStep.Credentials) {
                        DfTextField(
                            value = state.username,
                            onValueChange = viewModel::onUsernameChange,
                            label = "شماره موبایل",
                            placeholder = "مثلاً ۰۹۱۲۳۴۵۶۷۸۹",
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Phone,
                                imeAction = ImeAction.Next,
                            ),
                            leadingIcon = {
                                Icon(DfIcons.Smartphone, contentDescription = null, tint = DfThemeColors.primary(), modifier = Modifier.size(20.dp))
                            },
                        )
                    }

                    if (state.mode == AuthMode.Password && state.step == AuthStep.Credentials) {
                        PasswordField(
                            value = state.password,
                            visible = passwordVisible,
                            onVisibleChange = { passwordVisible = it },
                            onValueChange = viewModel::onPasswordChange,
                            onDone = {
                                haptics.confirm()
                                viewModel.login(onLoggedIn)
                            },
                        )
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            TextButton(onClick = { viewModel.selectMode(AuthMode.Forgot) }) {
                                Text(
                                    "فراموشی رمز عبور",
                                    style = AppTypography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = DfThemeColors.primary(),
                                )
                            }
                        }
                    }

                    if (state.step == AuthStep.OtpCode) {
                        DfTextField(
                            value = state.otpCode,
                            onValueChange = viewModel::onOtpChange,
                            label = "کد تأیید",
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Done,
                            ),
                            keyboardActions = KeyboardActions(onDone = {
                                haptics.confirm()
                                viewModel.verifyOtp(onLoggedIn)
                            }),
                        )
                        val resendLabel = if (state.resendIn > 0) {
                            "ارسال مجدد تا ${DateUtils.toPersianDigits(state.resendIn.toString())} ثانیه"
                        } else {
                            "ارسال مجدد کد"
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            TextButton(
                                onClick = viewModel::resendOtp,
                                enabled = state.resendIn <= 0 && !state.isLoading,
                            ) {
                                Text(
                                    resendLabel,
                                    style = AppTypography.labelSmall,
                                    color = if (state.resendIn <= 0 && !state.isLoading)
                                        DfThemeColors.primary() else DfThemeColors.textMuted(),
                                )
                            }
                            TextButton(onClick = viewModel::changePhone, enabled = !state.isLoading) {
                                Text(
                                    "تغییر شماره",
                                    style = AppTypography.labelSmall,
                                    color = DfThemeColors.primary(),
                                )
                            }
                        }
                    }

                    if (state.step == AuthStep.NewPassword) {
                        PasswordField(
                            value = state.password,
                            visible = passwordVisible,
                            onVisibleChange = { passwordVisible = it },
                            onValueChange = viewModel::onPasswordChange,
                            label = "رمز عبور جدید",
                        )
                        PasswordField(
                            value = state.passwordConfirm,
                            visible = passwordVisible,
                            onVisibleChange = { passwordVisible = it },
                            onValueChange = viewModel::onPasswordConfirmChange,
                            label = "تکرار رمز عبور",
                            onDone = {
                                haptics.confirm()
                                viewModel.submitNewPassword(onLoggedIn)
                            },
                        )
                    }

                    AnimatedVisibility(visible = state.error != null) {
                        state.error?.let { DfStatusBanner(message = it, tone = DfStatusTone.Error) }
                    }
                    AnimatedVisibility(visible = state.info != null && state.error == null) {
                        state.info?.let { DfStatusBanner(message = it, tone = DfStatusTone.Success) }
                    }

                    val cta = when {
                        state.step == AuthStep.OtpCode -> "تأیید کد"
                        state.step == AuthStep.NewPassword && state.mode == AuthMode.Forgot -> "ثبت رمز جدید"
                        state.step == AuthStep.NewPassword -> "ساخت حساب و ورود"
                        state.mode == AuthMode.Password -> "ورود به میزکار"
                        state.mode == AuthMode.Forgot -> "ارسال کد بازیابی"
                        state.mode == AuthMode.Register -> "ارسال کد ثبت‌نام"
                        else -> "ارسال کد ورود"
                    }
                    val canSubmit = when (state.step) {
                        AuthStep.Credentials -> state.username.isNotBlank() &&
                            (state.mode != AuthMode.Password || state.password.isNotBlank())
                        AuthStep.OtpCode -> state.otpCode.isNotBlank()
                        AuthStep.NewPassword -> state.password.isNotBlank() &&
                            state.passwordConfirm.isNotBlank()
                    }
                    LoginSolidPrimaryButton(
                        text = cta,
                        onClick = {
                            haptics.confirm()
                            when (state.step) {
                                AuthStep.Credentials -> if (state.mode == AuthMode.Password) {
                                    viewModel.login(onLoggedIn)
                                } else {
                                    viewModel.requestOtp()
                                }
                                AuthStep.OtpCode -> viewModel.verifyOtp(onLoggedIn)
                                AuthStep.NewPassword -> viewModel.submitNewPassword(onLoggedIn)
                            }
                        },
                        loading = state.isLoading,
                        enabled = !state.isLoading && canSubmit,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    }
                }

                Text(
                    text = "نسخه ${BuildConfig.VERSION_NAME}",
                    style = AppTypography.labelSmall,
                    color = DfThemeColors.textMuted(),
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AuthModeChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.heightIn(min = 46.dp).semantics {
            role = Role.Tab
            this.selected = selected
        },
        onClick = onClick,
        shape = AppShapes.CardSmall,
        color = if (selected) DfThemeColors.primaryContainer() else DfThemeColors.surfaceVariant().copy(alpha = 0.45f),
        border = BorderStroke(
            1.dp,
            if (selected) DfThemeColors.primary().copy(alpha = 0.36f) else DfThemeColors.outlineSubtle(),
        ),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = AppSpacing.xxs, vertical = AppSpacing.xs),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = AppTypography.labelSmall,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) DfThemeColors.primary() else DfThemeColors.textSecondary(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun PasswordField(
    value: String,
    visible: Boolean,
    onVisibleChange: (Boolean) -> Unit,
    onValueChange: (String) -> Unit,
    label: String = "رمز عبور",
    onDone: (() -> Unit)? = null,
) {
    DfTextField(
        value = value,
        onValueChange = onValueChange,
        label = label,
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Password,
            imeAction = if (onDone != null) ImeAction.Done else ImeAction.Next,
        ),
        keyboardActions = KeyboardActions(onDone = { onDone?.invoke() }),
        leadingIcon = {
            Icon(DfIcons.Lock, contentDescription = null, tint = DfThemeColors.primary(), modifier = Modifier.size(20.dp))
        },
        trailingIcon = {
            IconButton(onClick = { onVisibleChange(!visible) }) {
                Icon(
                    imageVector = if (visible) LucideIcons.EyeOff else LucideIcons.Eye,
                    contentDescription = if (visible) "مخفی کردن رمز" else "نمایش رمز",
                    tint = DfThemeColors.textMuted(),
                    modifier = Modifier.size(20.dp),
                )
            }
        },
    )
}

@Composable
private fun LoginHeroSection() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
    ) {
        // Brand artwork is the focal point: no heavy card, border, or shadow.
        // Keep the original asset uncropped and let the wallpaper breathe around it.
        Box(
            modifier = Modifier.size(104.dp),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(R.drawable.logo_divarfiling),
                contentDescription = "لوگوی فایلینگ دیوار",
                modifier = Modifier.size(96.dp),
                contentScale = ContentScale.Fit,
            )
        }
        Text(
            "فایلینگ دیوار",
            style = AppTypography.pageTitle,
            fontWeight = FontWeight.Bold,
            color = DfThemeColors.primary(),
            textAlign = TextAlign.Center,
        )
        Text(
            "همراه هوشمند مشاور املاک",
            style = AppTypography.bodyDescription,
            color = DfThemeColors.textSecondary(),
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun LoginFeatureChips() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LoginFeatureChip(icon = DfIcons.Folder, label = "فایلینگ")
        LoginFeatureChip(icon = DfIcons.Users, label = "مشتریان")
        LoginFeatureChip(icon = DfIcons.Zap, label = "استخراج")
    }
}

@Composable
private fun LoginFeatureChip(label: String, icon: ImageVector) {
    Surface(
        shape = AppShapes.Chip,
        color = DfThemeColors.surface().copy(alpha = 0.7f),
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = AppSpacing.sm, vertical = AppSpacing.xs),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, contentDescription = null, tint = DfThemeColors.primary(), modifier = Modifier.size(15.dp))
            Text(label, style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
        }
    }
}

@Composable
private fun LoginSolidPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
) {
    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        modifier = modifier.heightIn(min = 54.dp),
        shape = AppShapes.Button,
        colors = ButtonDefaults.buttonColors(
            containerColor = DfThemeColors.primary(),
            contentColor = Color.White,
            disabledContainerColor = DfThemeColors.surfaceVariant(),
            disabledContentColor = DfThemeColors.textMuted(),
        ),
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(21.dp),
                strokeWidth = 2.dp,
                color = DfThemeColors.primary(),
            )
        } else {
            Text(text, style = AppTypography.button, fontWeight = FontWeight.Bold, maxLines = 1)
        }
    }
}
