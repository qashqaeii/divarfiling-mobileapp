package ir.divarfiling.mobile

import android.app.Application
import ir.divarfiling.mobile.core.diagnostics.InputCrashDiagnostics
import coil.ImageLoader
import coil.ImageLoaderFactory
import dagger.hilt.android.HiltAndroidApp
import dagger.hilt.android.EntryPointAccessors
import ir.divarfiling.mobile.core.fcm.FcmEntryPoint
import ir.divarfiling.mobile.feature.postcall.PostCallEntryPoint
import ir.divarfiling.mobile.core.notifications.AppForegroundTracker
import ir.divarfiling.mobile.core.sync.BackgroundWorkManager
import ir.divarfiling.mobile.core.sync.WorkerSessionEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.osmdroid.config.Configuration
import java.io.File
import javax.inject.Inject

@HiltAndroidApp
class DivarFilingApp : Application(), ImageLoaderFactory {
    @Inject lateinit var imageLoader: ImageLoader

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onCreate() {
        super.onCreate()
        InputCrashDiagnostics.install()
        Configuration.getInstance().userAgentValue = packageName
        Configuration.getInstance().osmdroidBasePath = cacheDir
        Configuration.getInstance().osmdroidTileCache = File(cacheDir, "osmdroid/tiles")
        AppForegroundTracker.register(this)
        val postCallEntry = EntryPointAccessors.fromApplication(this, PostCallEntryPoint::class.java)
        postCallEntry.postCallBootstrap().bind()
        appScope.launch(Dispatchers.IO) {
            postCallEntry.postCallController().reconcileFromPersistedConfig()
        }
        appScope.launch(Dispatchers.IO) {
            val sessionStore = EntryPointAccessors.fromApplication(
                this@DivarFilingApp,
                WorkerSessionEntryPoint::class.java,
            ).sessionStore()
            val licenseRepository = EntryPointAccessors.fromApplication(
                this@DivarFilingApp,
                WorkerSessionEntryPoint::class.java,
            ).licenseRepository()
            BackgroundWorkManager.syncWithSession(this@DivarFilingApp, sessionStore)
            if (sessionStore.isLoggedIn.first()) {
                licenseRepository.syncDeviceAndRefresh()
                val fcmEntry = EntryPointAccessors.fromApplication(
                    this@DivarFilingApp,
                    FcmEntryPoint::class.java,
                )
                fcmEntry.fcmTokenSync().syncWithRetry()
                fcmEntry.reminderSyncManager().rescheduleFromCache()
            }
        }
    }

    override fun newImageLoader(): ImageLoader = imageLoader
}
