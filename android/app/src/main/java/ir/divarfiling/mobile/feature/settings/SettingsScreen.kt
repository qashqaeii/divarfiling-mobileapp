package ir.divarfiling.mobile.feature.settings

import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.lazy.rememberLazyListState
import ir.divarfiling.mobile.core.design.components.DfDetailSectionSelector
import androidx.compose.foundation.layout.consumeWindowInsets
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import ir.divarfiling.mobile.core.design.components.DfSnackbarHost as SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.divarfiling.mobile.BuildConfig
import ir.divarfiling.mobile.core.AppLinks
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfCard
import ir.divarfiling.mobile.core.design.components.DfDecorIcons
import ir.divarfiling.mobile.core.design.components.DfDetailSkeleton
import ir.divarfiling.mobile.core.design.components.DfHeaderSections
import ir.divarfiling.mobile.core.design.components.DfHubPageHeader
import ir.divarfiling.mobile.core.design.components.DfPullRefresh
import ir.divarfiling.mobile.core.design.components.AvatarPickerSheet
import ir.divarfiling.mobile.core.design.components.DfScreenContainerColor
import ir.divarfiling.mobile.core.share.DossierShareActions
import dagger.hilt.android.EntryPointAccessors
import ir.divarfiling.mobile.feature.postcall.PostCallEntryPoint
import ir.divarfiling.mobile.feature.postcall.PostCallFeatureFlags
import ir.divarfiling.mobile.feature.postcall.ui.PostCallHealthBlock
import ir.divarfiling.mobile.feature.postcall.ui.PostCallSettingsBlock
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope

@OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun SettingsScreen(
    onLoggedOut: () -> Unit,
    onNavigateNotifications: () -> Unit = {},
    onNavigateTools: () -> Unit = {},
    onNavigateSupport: () -> Unit = {},
    onNavigateInstallHelp: () -> Unit = {},
    onNavigatePlans: () -> Unit = {},
    onNavigatePostCallSetup: () -> Unit = {},
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var confirmLogout by rememberSaveable { mutableStateOf(false) }
    var settingsSection by rememberSaveable { mutableStateOf("account") }
    val settingsList = rememberLazyListState()
    LaunchedEffect(settingsSection) {
        if(settingsSection == "postcall" && !PostCallFeatureFlags.ENABLED) settingsSection = "account"
        else settingsList.scrollToItem(0)
    }
    val snackbar = remember { SnackbarHostState() }
    val context = LocalContext.current

    fun openWeb(url: String) {
        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
            .onFailure { android.widget.Toast.makeText(context, "امکان باز کردن لینک وجود ندارد", android.widget.Toast.LENGTH_SHORT).show() }
    }

    LaunchedEffect(state.successMessage, state.error, state.showAvatarPicker) {
        state.successMessage?.let {
            snackbar.showSnackbar(it)
            viewModel.clearMessage()
        }
        // Keep avatar save failures visible inside the open picker.
        if (!state.showAvatarPicker) {
            state.error?.let {
                snackbar.showSnackbar(it)
                viewModel.clearMessage()
            }
        }
    }

    val avatarPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let(viewModel::uploadAvatar)
    }
    val scope = rememberCoroutineScope()
    val postCallEntry = remember(context) {
        EntryPointAccessors.fromApplication(context, PostCallEntryPoint::class.java)
    }
    AvatarPickerSheet(
        visible = state.showAvatarPicker,
        selectedKey = state.pendingAvatarKey,
        canSave = state.canSaveAvatarPicker,
        isSaving = state.isSavingAvatarKey,
        error = state.error,
        onSelect = viewModel::onPendingAvatarKeyChange,
        onDismiss = viewModel::dismissAvatarPicker,
        onSave = viewModel::saveAvatarKey,
    )

    ProfileEditSheet(
        visible = state.showProfileSheet && !state.showAvatarPicker,
        fullName = state.editFullName,
        phone = state.editPhone,
        user = state.user,
        isSaving = state.isSavingProfile,
        isUploadingAvatar = state.isUploadingAvatar,
        onFullNameChange = viewModel::onEditFullNameChange,
        onPhoneChange = viewModel::onEditPhoneChange,
        onPickAvatar = { viewModel.openAvatarPicker(fromProfileEdit = true) },
        onPickGalleryAvatar = { avatarPicker.launch("image/*") },
        onRemoveAvatar = viewModel::removeAvatar,
        onDismiss = { viewModel.toggleProfileSheet(false) },
        onSave = viewModel::saveProfile,
    )

    if (confirmLogout) androidx.compose.material3.AlertDialog(
        onDismissRequest = { confirmLogout = false },
        title = { Text("خروج از حساب") },
        text = { Text("آیا می‌خواهید از حساب کاربری خارج شوید؟") },
        confirmButton = { androidx.compose.material3.TextButton(onClick = { confirmLogout = false; viewModel.logout(onLoggedOut) }) { Text("خروج", color = DfThemeColors.error()) } },
        dismissButton = { androidx.compose.material3.TextButton(onClick = { confirmLogout = false }) { Text("انصراف") } },
        containerColor = DfThemeColors.surface(),
    )
    Scaffold(
        containerColor = DfScreenContainerColor,
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        DfPullRefresh(
            isRefreshing = state.isRefreshing,
            onRefresh = viewModel::refreshAll,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding).consumeWindowInsets(padding)
                .statusBarsPadding(),
        ) {
            if (state.isLoading && state.user == null) {
                DfDetailSkeleton()
                return@DfPullRefresh
            }

            LazyColumn(
                state = settingsList,
                contentPadding = PaddingValues(bottom = AppSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            ) {
                item {
                    DfHubPageHeader(
                        title = "تنظیمات",
                        subtitle = "",
                        framed = false,
                        toolbarContent = {
                            ir.divarfiling.mobile.feature.crm.components.CrmContextHelp("تنظیمات", listOf(
                                "حساب و دستگاه" to "اطلاعات حساب و دستگاه را بررسی کنید و در صورت نیاز از پشتیبانی کمک بگیرید.",
                                "اعلان‌ها" to "یادآوری مشتریان، پیگیری‌ها، استخراج و انقضای اشتراک را مطابق نیاز تنظیم کنید.",
                                "نصب و پشتیبانی" to "برای نصب نسخه جدید از راهنمای نصب امن و منابع رسمی استفاده کنید."
                            ))
                            ir.divarfiling.mobile.core.design.components.DfHubHeaderIconButton(
                                icon = DfIcons.Bell, contentDescription = "اعلان‌ها",
                                onClick = onNavigateNotifications, badgeCount = state.notificationBadgeCount,
                            )
                        },
                    )
                }

                stickyHeader(key = "settings-sections") {
                    SettingsTabBar(settingsSection, { settingsSection = it }, PostCallFeatureFlags.ENABLED)
                }
                if(settingsSection == "account") {
                item {
                    SettingsHeroCard(
                        user = state.user,
                        onEditProfile = { viewModel.toggleProfileSheet(true) },
                        onAvatarClick = { viewModel.openAvatarPicker() },
                        modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                    )
                }

                item {
                    LicenseInsightCard(
                        license = state.license,
                        onRenew = onNavigatePlans,
                        onOpenDashboard = { openWeb(AppLinks.DASHBOARD_LICENSES) },
                        modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                    )
                }

                item(key = "divar-account") {
                    DivarAccountSettingsCard(Modifier.padding(horizontal = AppSpacing.screenHorizontal))
                }

                item {
                    SettingsSectionTitle(
                        title = "خدمات و پشتیبانی",
                        modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                    )
                }

                item {
                    DfCard(modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal)) {
                        Column {
                            SettingsInfoRow(
                                title = "ابزارهای هوشمند",
                                subtitle = "محاسبه‌گرها و ابزار مشاور",
                                icon = DfIcons.Sparkles,
                                onClick = onNavigateTools,
                            )
                            SettingsInfoRow(
                                title = "پشتیبانی",
                                subtitle = "تیکت و درخواست کمک",
                                icon = DfIcons.Phone,
                                onClick = onNavigateSupport,
                                showDivider = true,
                            )
                            SettingsInfoRow(
                                title = "حریم خصوصی",
                                subtitle = "سیاست حفظ حریم",
                                icon = DfIcons.Lock,
                                onClick = { openWeb(AppLinks.PRIVACY) },
                                showDivider = true,
                            )
                            SettingsInfoRow(
                                title = "آکادمی",
                                subtitle = "آموزش و راهنما",
                                icon = DfIcons.ExternalLink,
                                onClick = { openWeb(AppLinks.ACADEMY) },
                                showDivider = true,
                            )
                        }
                    }
                }


                item {
                    LogoutButton(
                        onClick = { confirmLogout = true },
                        modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                    )
                }


                }
                if(settingsSection == "postcall") {
                if (PostCallFeatureFlags.ENABLED && state.postCallPermissions != null) {
                    item {
                        PostCallSettingsBlock(
                            enabled = state.postCallEnabled,
                            permissions = state.postCallPermissions!!,
                            isBusy = state.postCallBusy,
                            statusLine = state.postCallStatus,
                            onToggle = { checked ->
                                if (checked) {
                                    onNavigatePostCallSetup()
                                } else {
                                    viewModel.disablePostCall()
                                }
                            },
                            onOpenSetup = onNavigatePostCallSetup,
                            onOpenOverlaySettings = {
                                context.startActivity(postCallEntry.postCallPermissionManager().overlaySettingsIntent())
                            },
                            onOpenMiuiBackgroundSettings = {
                                val pm = postCallEntry.postCallPermissionManager()
                                val intent = pm.miuiBackgroundPopupSettingsIntentOrNull() ?: pm.appDetailsIntent()
                                context.startActivity(intent)
                            },
                            onOpenAppSettings = {
                                context.startActivity(postCallEntry.postCallPermissionManager().appDetailsIntent())
                            },
                        )
                    }
                    if (state.postCallEnabled && state.postCallHealth != null) {
                        item {
                            PostCallHealthBlock(
                                health = state.postCallHealth!!,
                                onOpenOverlay = {
                                    context.startActivity(postCallEntry.postCallPermissionManager().overlaySettingsIntent())
                                },
                                onOpenMiui = {
                                    val pm = postCallEntry.postCallPermissionManager()
                                    val intent = pm.miuiBackgroundPopupSettingsIntentOrNull() ?: pm.appDetailsIntent()
                                    context.startActivity(intent)
                                },
                                onOpenBattery = {
                                    runCatching {
                                        context.startActivity(postCallEntry.postCallPermissionManager().batteryOptimizationIntent())
                                    }
                                },
                                onOpenAutostart = {
                                    val pm = postCallEntry.postCallPermissionManager()
                                    val intent = pm.xiaomiAutostartIntentOrNull() ?: pm.appDetailsIntent()
                                    context.startActivity(intent)
                                },
                                onOpenAppSettings = {
                                    context.startActivity(postCallEntry.postCallPermissionManager().appDetailsIntent())
                                },
                            )
                        }
                    }
                }


                    if(state.postCallPermissions == null) item {
                        Text("اطلاعات دستیار تماس هنوز دریافت نشده است.", modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal), style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary())
                    }
                }
                if(settingsSection == "notifications") {
                item {
                    SettingsSectionTitle(
                        title = "مشتریان و برنامه کاری",
                        subtitle = if (state.isSavingPrefs) {
                            "در حال ذخیره…"
                        } else {
                            "انتخاب کنید چه اعلان‌هایی روی گوشی‌تان نمایش داده شود"
                        },
                        modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                    )
                }

                item {
                    DfCard(modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal)) {
                        Column {
                            NotificationPrefRow(
                                title = "یادآوری مشتریان",
                                subtitle = "تماس، بازدید و پیگیری",
                                icon = DfIcons.AlarmClock,
                                checked = state.notificationPrefs.crmReminders,
                                onCheckedChange = { v ->
                                    viewModel.updatePref { it.copy(crmReminders = v) }
                                },
                                enabled = !state.isSavingPrefs,
                            )
                            NotificationPrefRow(
                                title = "کارهای امروز",
                                subtitle = "خلاصه صبحگاهی کارهای روز",
                                icon = DfIcons.Calendar,
                                checked = state.notificationPrefs.todayDigest,
                                onCheckedChange = { v ->
                                    viewModel.updatePref { it.copy(todayDigest = v) }
                                },
                                enabled = !state.isSavingPrefs,
                                showDivider = true,
                            )
                            NotificationPrefRow(
                                title = "پیگیری معوق",
                                subtitle = "پیگیری‌های انجام‌نشده",
                                icon = DfIcons.PhoneMissed,
                                checked = state.notificationPrefs.overdueFollowup,
                                onCheckedChange = { v ->
                                    viewModel.updatePref { it.copy(overdueFollowup = v) }
                                },
                                enabled = !state.isSavingPrefs,
                                showDivider = true,
                            )
                            NotificationPrefRow(
                                title = "فایل مناسب مشتری",
                                subtitle = "فایل‌های پیشنهادی برای مخاطب",
                                icon = DfIcons.Star,
                                checked = state.notificationPrefs.customerMatch,
                                onCheckedChange = { v ->
                                    viewModel.updatePref { it.copy(customerMatch = v) }
                                },
                                enabled = !state.isSavingPrefs,
                                showDivider = true,
                            )
                            if (state.notificationPrefs.todayDigest || state.notificationPrefs.overdueFollowup) {
                                DigestHourPicker(hour = state.notificationPrefs.digestHour, onHourChange = viewModel::onDigestHourChange)
                            }
                        }
                    }
                }
                item { SettingsSectionTitle("استخراج و اشتراک", modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal)) }
                item {
                    DfCard(modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal)) {
                        Column {
                            NotificationPrefRow(
                                title = "پایان استخراج",
                                subtitle = "پس از پایان بارگذاری فایل",
                                icon = DfIcons.Download,
                                checked = state.notificationPrefs.extractComplete,
                                onCheckedChange = { v ->
                                    viewModel.updatePref { it.copy(extractComplete = v) }
                                },
                                enabled = !state.isSavingPrefs,
                                showDivider = true,
                            )
                            NotificationPrefRow(
                                title = "زمان‌بندی استخراج",
                                subtitle = "یادآوری اجرای استخراج",
                                icon = DfIcons.Clock,
                                checked = state.notificationPrefs.extractScheduleDue,
                                onCheckedChange = { v ->
                                    viewModel.updatePref { it.copy(extractScheduleDue = v) }
                                },
                                enabled = !state.isSavingPrefs,
                                showDivider = true,
                            )
                            NotificationPrefRow(
                                title = "انقضای لایسنس",
                                subtitle = "۱۴، ۷، ۳ و ۱ روز قبل از پایان",
                                icon = DfIcons.KeyRound,
                                checked = state.notificationPrefs.licenseAlerts,
                                onCheckedChange = { v ->
                                    viewModel.updatePref { it.copy(licenseAlerts = v) }
                                },
                                enabled = !state.isSavingPrefs,
                                showDivider = true,
                            )
                            NotificationPrefRow(
                                title = "اطلاعیه‌ها و پشتیبانی",
                                subtitle = "پیام‌های مدیریتی و پشتیبانی",
                                icon = DfIcons.MessageCircle,
                                checked = state.notificationPrefs.announcements,
                                onCheckedChange = { v ->
                                    viewModel.updatePref { it.copy(announcements = v) }
                                },
                                enabled = !state.isSavingPrefs,
                                showDivider = true,
                            )
                        }
                    }
                }


                }
                if(settingsSection == "device") {
                item {
                    SettingsSectionTitle(
                        title = "دستگاه و نشست",
                        subtitle = "اطلاعات این دستگاه برای پشتیبانی و اتصال به حساب",
                        modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                    )
                }

                item {
                    DfCard(modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal)) {
                        Column {
                            SettingsInfoRow(
                                title = "شناسه دستگاه",
                                subtitle = if (state.deviceId.isBlank()) {
                                    "هنوز ثبت نشده"
                                } else if (state.deviceId.length > 20) {
                                    state.deviceId.take(9) + "… " + state.deviceId.takeLast(8)
                                } else {
                                    state.deviceId
                                },
                                icon = DfIcons.Phone,
                                trailing = if (state.deviceId.isBlank()) null else "کپی",
                                onClick = state.deviceId.takeIf { it.isNotBlank() }?.let { deviceId ->
                                    {
                                        DossierShareActions.copyToClipboard(context, deviceId, "device_id")
                                        android.widget.Toast.makeText(
                                            context,
                                            "شناسه دستگاه کپی شد",
                                            android.widget.Toast.LENGTH_SHORT,
                                        ).show()
                                    }
                                },
                            )
                        }
                    }
                }

                item {
                    SettingsSectionTitle(
                        title = "درباره اپ",
                        modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                    )
                }

                item {
                    DfCard(modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal)) {
                        Column {
                            SettingsInfoRow(
                                title = "نسخه اپ",
                                subtitle = "Divar Filing Companion",
                                icon = DfIcons.CircleAlert,
                                trailing = "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                            )
                            SettingsInfoRow(
                                title = "میزکار وب",
                                subtitle = "استخراج حرفه‌ای، Excel و مدیریت کامل",
                                icon = DfIcons.ExternalLink,
                                trailing = "divarfiling.ir",
                                onClick = { openWeb("https://divarfiling.ir/") },
                                showDivider = true,
                            )
                            SettingsInfoRow(
                                title = "نصب امن",
                                subtitle = "راهنمای نصب و بررسی هشدارهای امنیتی",
                                icon = DfIcons.Lock,
                                onClick = onNavigateInstallHelp,
                                trailing = "راهنما",
                                showDivider = true,
                            )
                        }
                    }
                }


                }

            }
        }
    }
}
