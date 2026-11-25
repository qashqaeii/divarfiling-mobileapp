package ir.divarfiling.mobile.feature.onboarding

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import ir.divarfiling.mobile.core.design.components.DfMaterialButton as Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import ir.divarfiling.mobile.core.design.components.DfMaterialTextButton as TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dagger.hilt.android.EntryPointAccessors
import ir.divarfiling.mobile.core.datastore.SessionStore
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.DivarFilingTheme
import ir.divarfiling.mobile.core.design.components.DfPremiumCard
import ir.divarfiling.mobile.core.design.components.DfScreenBackground
import ir.divarfiling.mobile.core.fcm.FcmEntryPoint
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

@Composable
fun NotificationPermissionGate(
    sessionStore: SessionStore,
    content: @Composable () -> Unit,
) {
    val isLoggedIn by sessionStore.isLoggedIn.collectAsStateWithLifecycle(initialValue = false)
    var showOnboarding by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    LaunchedEffect(isLoggedIn) {
        if (!isLoggedIn || sessionStore.hasSeenNotificationOnboarding()) {
            showOnboarding = false
        } else if (NotificationManagerCompat.from(context).areNotificationsEnabled()) {
            // Do not interrupt sign-in with a permission prompt that is already satisfied.
            sessionStore.setNotificationOnboardingSeen()
            showOnboarding = false
        } else {
            showOnboarding = true
        }
    }

    when {
        !isLoggedIn -> content()
        showOnboarding -> NotificationOnboardingScreen(
            onFinished = {
                scope.launch {
                    sessionStore.setNotificationOnboardingSeen()
                    showOnboarding = false
                }
            },
        )
        else -> content()
    }
}

@Composable
private fun NotificationOnboardingScreen(
    onFinished: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var requesting by remember { mutableStateOf(false) }
    val fcmTokenSync = remember {
        EntryPointAccessors.fromApplication(context, FcmEntryPoint::class.java).fcmTokenSync()
    }

    suspend fun finishOnboarding() {
        try {
            // FCM retries may otherwise block entry for ~30 seconds when offline.
            // Startup sync also handles later token registration.
            withTimeoutOrNull(4_000L) {
                fcmTokenSync.syncWithRetry(maxAttempts = 1)
            }
        } finally {
            onFinished()
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) {
        scope.launch { finishOnboarding() }
    }

    fun requestPermission() {
        if (requesting) return
        requesting = true
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            // Android 12 and earlier do not offer the POST_NOTIFICATIONS runtime prompt.
            // Open application settings if notifications were manually disabled.
            if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) {
                runCatching {
                    context.startActivity(
                        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                        },
                    )
                }
            }
            scope.launch { finishOnboarding() }
            return
        }
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            scope.launch { finishOnboarding() }
        } else {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    NotificationOnboardingContent(
        busy = requesting,
        onEnable = ::requestPermission,
        onSkip = { if (!requesting) onFinished() },
    )
}

/** Premium opt-in, fully responsive and without clipping the wallpaper at the edges. */
@Composable
private fun NotificationOnboardingContent(
    busy: Boolean,
    onEnable: () -> Unit,
    onSkip: () -> Unit,
) {
    DfScreenBackground(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier.fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = AppSpacing.screenHorizontal),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier.widthIn(max = 440.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = AppSpacing.md),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(AppSpacing.md),
            ) {
                Surface(
                    shape = AppShapes.Card,
                    color = DfThemeColors.primaryContainer().copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, DfThemeColors.primary().copy(alpha = 0.2f)),
                    shadowElevation = 2.dp,
                ) {
                    Box(modifier = Modifier.size(88.dp), contentAlignment = Alignment.Center) {
                        Icon(
                            DfIcons.Bell,
                            contentDescription = null,
                            tint = DfThemeColors.primary(),
                            modifier = Modifier.size(44.dp),
                        )
                    }
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                ) {
                    Text(
                        "هیچ پیگیری‌ای را از دست ندهید",
                        style = AppTypography.pageTitle,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = DfThemeColors.textPrimary(),
                    )
                    Text(
                        "یادآوری کارهای مهم و نتیجه استخراج را، حتی خارج از برنامه دریافت کنید.",
                        style = AppTypography.bodyDescription,
                        textAlign = TextAlign.Center,
                        color = DfThemeColors.textSecondary(),
                    )
                }
                DfPremiumCard {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.md),
                    ) {
                        NotificationBenefit(
                            DfIcons.Phone,
                            "تماس و بازدید",
                            "زمان قرارها و پیگیری مخاطبان",
                        )
                        NotificationBenefit(
                            DfIcons.Clock,
                            "کارهای امروز",
                            "یادآورهای سررسید و پیگیری‌های عقب‌افتاده",
                        )
                        NotificationBenefit(
                            DfIcons.Folder,
                            "وضعیت استخراج",
                            "پایان یا خطای استخراج فایل‌ها",
                        )
                    }
                }
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                ) {
                    Button(
                        onClick = onEnable,
                        enabled = !busy,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp),
                        shape = AppShapes.Button,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DfThemeColors.primary(),
                            contentColor = Color.White,
                            disabledContainerColor = DfThemeColors.surfaceVariant(),
                            disabledContentColor = DfThemeColors.textMuted(),
                        ),
                    ) {
                        if (busy) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = DfThemeColors.primary(),
                            )
                        } else {
                            Text(
                                "فعال‌کردن اعلان‌ها",
                                style = AppTypography.button,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                    TextButton(onClick = onSkip, enabled = !busy) {
                        Text(
                            "فعلاً نه، ورود به میزکار",
                            style = AppTypography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = if (busy) DfThemeColors.textMuted() else DfThemeColors.textSecondary(),
                        )
                    }
                    Text(
                        "می‌توانید بعداً از تنظیمات گوشی اعلان‌ها را فعال کنید.",
                        style = AppTypography.labelSmall,
                        color = DfThemeColors.textMuted(),
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Composable
private fun NotificationBenefit(icon: ImageVector, title: String, description: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            shape = AppShapes.IconContainer,
            color = DfThemeColors.primaryContainer().copy(alpha = 0.6f),
        ) {
            Box(modifier = Modifier.size(42.dp), contentAlignment = Alignment.Center) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = DfThemeColors.primary(),
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                title,
                style = AppTypography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = DfThemeColors.textPrimary(),
            )
            Text(
                description,
                style = AppTypography.labelSmall,
                color = DfThemeColors.textSecondary(),
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 780)
@Composable
private fun NotificationOnboardingPreview() {
    DivarFilingTheme {
        NotificationOnboardingContent(
            busy = false,
            onEnable = {},
            onSkip = {},
        )
    }
}
