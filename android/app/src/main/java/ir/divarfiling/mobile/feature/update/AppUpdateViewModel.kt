package ir.divarfiling.mobile.feature.update

import android.content.Context
import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import ir.divarfiling.mobile.BuildConfig
import ir.divarfiling.mobile.core.AppLinks
import ir.divarfiling.mobile.core.network.AppVersionData
import ir.divarfiling.mobile.core.update.ApkInstaller
import ir.divarfiling.mobile.core.update.AppUpdatePreferences
import ir.divarfiling.mobile.data.repository.ApiResult
import ir.divarfiling.mobile.data.repository.AppUpdateRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

enum class AppUpdatePhase {
    Idle,
    Checking,
    Available,
    AwaitingInstallPermission,
    Downloading,
    ReadyToInstall,
    Installing,
    UpToDate,
    Error,
}

data class AppUpdateUiState(
    val phase: AppUpdatePhase = AppUpdatePhase.Idle,
    val visible: Boolean = false,
    val updateRequired: Boolean = false,
    val forceUpdate: Boolean = false,
    val version: AppVersionData? = null,
    val progress: Float = 0f,
    val progressLabel: String = "",
    val downloadedBytes: Long = 0,
    val totalBytes: Long = 0,
    val message: String? = null,
    val error: String? = null,
    val manualCheck: Boolean = false,
)

@HiltViewModel
class AppUpdateViewModel @Inject constructor(
    private val repository: AppUpdateRepository,
    private val preferences: AppUpdatePreferences,
    private val apkInstaller: ApkInstaller,
    @ApplicationContext private val appContext: Context,
) : ViewModel() {
    private val _uiState = MutableStateFlow(AppUpdateUiState())
    val uiState: StateFlow<AppUpdateUiState> = _uiState.asStateFlow()

    private var downloadJob: Job? = null
    private var downloadedFile: File? = null
    private var pendingInstallAfterPermission = false
    private var permissionSettingsOpened = false
    private var checking = false
    private var downloadedVersionCode: Int? = null

    fun checkOnLaunch() {
        viewModelScope.launch {
            val lastCheck = try {
                preferences.getLastCheckAt()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                0L
            }
            val due = System.currentTimeMillis() - lastCheck >= AppUpdatePreferences.SOFT_CHECK_INTERVAL_MS
            if (!due && _uiState.value.phase != AppUpdatePhase.Idle) return@launch
            checkInternal(manual = false, ignoreDismiss = false, suppressModal = false)
        }
    }

    /** بررسی نسخه برای بنر میزکار — بدون نمایش مودال، حتی اگر قبلاً رد شده باشد. */
    fun refreshForDashboard() {
        viewModelScope.launch {
            checkInternal(manual = false, ignoreDismiss = true, suppressModal = true)
        }
    }

    fun checkManually() {
        viewModelScope.launch {
            checkInternal(manual = true, ignoreDismiss = true, suppressModal = false)
        }
    }

    private suspend fun checkInternal(
        manual: Boolean,
        ignoreDismiss: Boolean,
        suppressModal: Boolean = false,
    ) {
        val current = _uiState.value
        if (checking || current.phase in setOf(
                AppUpdatePhase.Downloading, AppUpdatePhase.Installing,
                AppUpdatePhase.ReadyToInstall, AppUpdatePhase.AwaitingInstallPermission,
            )) {
            if (manual) _uiState.update { it.copy(visible = true) }
            return
        }
        if (suppressModal && current.visible) return
        checking = true
        try {
        _uiState.update {
            it.copy(
                phase = AppUpdatePhase.Checking,
                manualCheck = manual,
                error = null,
                message = if (manual) "در حال بررسی نسخه…" else it.message,
                visible = manual || it.visible,
            )
        }
        when (val result = repository.checkForUpdate()) {
            is ApiResult.Success -> {
                preferences.markCheckedNow()
                val data = result.data
                val localNeedsUpdate = data.versionCode > BuildConfig.VERSION_CODE && data.available
                val updateAvailable = data.versionCode > BuildConfig.VERSION_CODE && (data.updateAvailable || localNeedsUpdate)
                if (!updateAvailable) {
                    _uiState.update {
                        it.copy(
                            phase = if (manual) AppUpdatePhase.UpToDate else AppUpdatePhase.Idle,
                            visible = manual,
                            updateRequired = false,
                            version = data,
                            forceUpdate = false,
                            message = "شما آخرین نسخه را دارید (v${BuildConfig.VERSION_NAME})",
                        )
                    }
                    return
                }
                val dismissed = preferences.getDismissedVersionCode()
                val forceEffective = data.forceUpdate ||
                    BuildConfig.VERSION_CODE < data.minSupportedVersionCode
                if (!ignoreDismiss && !forceEffective && dismissed >= data.versionCode) {
                    _uiState.update {
                        it.copy(
                            phase = AppUpdatePhase.Idle,
                            visible = false,
                            updateRequired = true,
                            version = data,
                            forceUpdate = forceEffective,
                        )
                    }
                    return
                }
                val showModal = forceEffective || _uiState.value.visible || (!suppressModal && (manual || dismissed < data.versionCode))
                _uiState.update {
                    it.copy(
                        phase = AppUpdatePhase.Available,
                        visible = showModal,
                        updateRequired = true,
                        version = data,
                        forceUpdate = forceEffective,
                        message = null,
                        error = null,
                        progress = 0f,
                        downloadedBytes = 0,
                        totalBytes = 0,
                    )
                }
            }
            is ApiResult.Error -> {
                _uiState.update {
                    it.copy(
                        phase = AppUpdatePhase.Error,
                        visible = manual || it.visible || it.forceUpdate,
                        error = "بررسی نسخه انجام نشد. اتصال اینترنت را بررسی کنید و دوباره تلاش کنید.",
                        message = null,
                    )
                }
            }
        }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            _uiState.update { it.copy(phase = AppUpdatePhase.Error, visible = manual || it.visible || it.forceUpdate,
                error = "بررسی نسخه انجام نشد. لطفاً دوباره تلاش کنید.", message = null) }
        } finally {
            checking = false
        }
    }

    fun dismissSoftUpdate() {
        val state = _uiState.value
        if (state.forceUpdate || state.phase == AppUpdatePhase.Installing) return
        if (state.phase == AppUpdatePhase.Downloading) {
            _uiState.update { it.copy(visible = false) }
            return
        }
        if (state.phase == AppUpdatePhase.ReadyToInstall || state.phase == AppUpdatePhase.AwaitingInstallPermission) {
            _uiState.update { it.copy(visible = false) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(visible = false) }
            try {
                state.version?.takeIf { state.updateRequired }?.let { preferences.dismissVersion(it.versionCode) }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // The update remains available from the dashboard even if preferences cannot be saved.
            }
        }
    }

    fun openDownloadPage(): Intent =
        Intent(Intent.ACTION_VIEW, android.net.Uri.parse(AppLinks.ANDROID_DOWNLOAD))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    /** All entry points open the same state machine, including a hidden active download. */
    fun showUpdate() {
        val state = _uiState.value
        if (state.updateRequired && state.phase == AppUpdatePhase.Idle) {
            _uiState.update { it.copy(phase = AppUpdatePhase.Available, visible = true, error = null) }
        } else if (state.phase == AppUpdatePhase.Idle) {
            checkManually()
        } else {
            _uiState.update { it.copy(visible = true) }
        }
    }

    fun startUpdate() {
        val state = _uiState.value
        if (state.phase in setOf(AppUpdatePhase.Downloading, AppUpdatePhase.Installing, AppUpdatePhase.Checking) ||
            downloadJob?.isActive == true) return
        val version = state.version
        if (version == null || !state.updateRequired) {
            checkManually()
            return
        }
        if (downloadedVersionCode == version.versionCode && downloadedFile?.exists() == true) {
            _uiState.update { it.copy(phase = AppUpdatePhase.ReadyToInstall, visible = true, error = null) }
            return
        }
        if (version.apkUrl.isBlank() && state.phase == AppUpdatePhase.Error) {
            checkManually()
            return
        }
        if (version.apkUrl.isBlank()) {
            _uiState.update { it.copy(phase = AppUpdatePhase.Error, visible = true,
                error = "لینک دریافت نسخه جدید هنوز آماده نیست. دوباره بررسی کنید یا از سایت اقدام کنید.") }
            return
        }
        beginDownload(version)
    }

    fun onPermissionSettingsOpened() {
        permissionSettingsOpened = true
        pendingInstallAfterPermission = true
    }

    fun onInstallPermissionResult(granted: Boolean) {
        if (!permissionSettingsOpened || !pendingInstallAfterPermission) return
        permissionSettingsOpened = false
        pendingInstallAfterPermission = false
        if (!granted) {
            _uiState.update { it.copy(
                phase = AppUpdatePhase.AwaitingInstallPermission, visible = true,
                error = "برای نصب نسخه جدید، اجازه نصب از این برنامه را در تنظیمات گوشی فعال کنید.",
            ) }
            return
        }
        _uiState.update { it.copy(phase = AppUpdatePhase.ReadyToInstall, visible = true, error = null) }
    }

    fun openInstallPermissionSettings(): Intent = apkInstaller.installPermissionSettingsIntent()

    fun onExternalActionFailed() {
        permissionSettingsOpened = false
        _uiState.update { it.copy(error = "باز کردن این صفحه ممکن نشد. دوباره تلاش کنید.", visible = true) }
    }

    fun installNow() {
        val file = downloadedFile
        if (file == null || !file.exists() || downloadedVersionCode != _uiState.value.version?.versionCode) {
            _uiState.update { it.copy(phase = AppUpdatePhase.Error, error = "فایل نسخه جدید در دسترس نیست. دوباره دانلود کنید.", visible = true) }
            return
        }
        if (!apkInstaller.canInstallPackages()) {
            pendingInstallAfterPermission = true
            _uiState.update { it.copy(phase = AppUpdatePhase.AwaitingInstallPermission, visible = true, error = null) }
            return
        }
        launchInstaller()
    }

    fun onInstallerReturned() {
        if (_uiState.value.phase == AppUpdatePhase.Installing) {
            _uiState.update { it.copy(phase = AppUpdatePhase.ReadyToInstall, visible = true,
                message = "اگر نصب انجام نشده، می‌توانید دوباره نصب را آغاز کنید.") }
        }
    }

    fun clearManualMessage() {
        if (_uiState.value.forceUpdate) return
        _uiState.update { it.copy(visible = false, message = null, error = null) }
    }

    private fun beginDownload(version: AppVersionData) {
        if (downloadJob?.isActive == true) return
        downloadedFile = null
        downloadedVersionCode = null
        _uiState.update { it.copy(phase = AppUpdatePhase.Downloading, visible = true,
            progress = 0f, downloadedBytes = 0, totalBytes = 0, error = null, message = null) }
        downloadJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    phase = AppUpdatePhase.Downloading,
                    progress = 0f,
                    progressLabel = "۰٪",
                    error = null,
                    visible = true,
                )
            }
            when (
                val result = repository.downloadApk(
                    url = version.apkUrl,
                    filename = version.apkFilename.ifBlank { "divar-filing-update.apk" },
                    expectedSha256 = version.apkSha256,
                    expectedVersionCode = version.versionCode,
                    expectedSizeBytes = version.apkSizeBytes,
                ) { progress ->
                    val pct = (progress.fraction * 100).toInt().coerceIn(0, 100)
                    _uiState.update { state ->
                        state.copy(
                            progress = progress.fraction,
                            progressLabel = "$pct٪",
                            downloadedBytes = progress.bytesRead,
                            totalBytes = progress.contentLength,
                        )
                    }
                }
            ) {
                is ApiResult.Success -> {
                    downloadedFile = result.data
                    downloadedVersionCode = version.versionCode
                    _uiState.update {
                        it.copy(
                            phase = AppUpdatePhase.ReadyToInstall,
                            progress = 1f,
                            progressLabel = "۱۰۰٪",
                        )
                    }
                    // Installation requires an explicit user action.
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            phase = AppUpdatePhase.Error,
                            error = result.message,
                            visible = true,
                        )
                    }
                }
            }
        }
    }

    private fun launchInstaller() {
        val file = downloadedFile ?: return
        if (!file.exists()) {
            _uiState.update {
                it.copy(phase = AppUpdatePhase.Error, error = "فایل آپدیت پیدا نشد؛ دوباره دانلود کنید.")
            }
            return
        }
        _uiState.update { it.copy(phase = AppUpdatePhase.Installing, error = null, message = null) }
        try {
            appContext.startActivity(apkInstaller.installApk(file))
        } catch (e: Exception) {
            _uiState.update {
                it.copy(
                    phase = AppUpdatePhase.Error,
                    error = "نصب‌کننده باز نشد. دوباره نصب را امتحان کنید.",
                    visible = true,
                )
            }
        }
    }
}
