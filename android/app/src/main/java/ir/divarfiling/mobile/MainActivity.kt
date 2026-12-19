package ir.divarfiling.mobile

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.compose.foundation.isSystemInDarkTheme
import ir.divarfiling.mobile.core.design.LocalToggleAppTheme
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dagger.hilt.android.AndroidEntryPoint
import ir.divarfiling.mobile.core.datastore.SessionStore
import ir.divarfiling.mobile.core.design.DivarFilingTheme
import ir.divarfiling.mobile.feature.onboarding.NotificationPermissionGate
import ir.divarfiling.mobile.feature.postcall.PostCallAssistantActivity
import ir.divarfiling.mobile.feature.update.AppUpdateGate
import ir.divarfiling.mobile.navigation.DeepLinkParser
import ir.divarfiling.mobile.navigation.DeepLinkTarget
import ir.divarfiling.mobile.navigation.DivarFilingNavHost
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject lateinit var sessionStore: SessionStore

    private var pendingDeepLink by mutableStateOf<DeepLinkTarget?>(null)
    private var pendingPostCallContactId by mutableStateOf<Long?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        consumeIntent(intent)
        val appearancePrefs = getSharedPreferences("divarfiling_appearance", MODE_PRIVATE)
        setContent {
            val systemDark = isSystemInDarkTheme()
            var darkOverride by androidx.compose.runtime.remember {
                mutableStateOf(
                    if (appearancePrefs.contains("dark_mode")) appearancePrefs.getBoolean("dark_mode", false)
                    else null
                )
            }
            val darkMode = darkOverride ?: systemDark
            val view = LocalView.current
            SideEffect {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !darkMode
                    isAppearanceLightNavigationBars = !darkMode
                }
            }
            DivarFilingTheme(darkTheme = darkMode) {
                CompositionLocalProvider(LocalToggleAppTheme provides {
                    val next = !(darkOverride ?: systemDark)
                    darkOverride = next
                    appearancePrefs.edit().putBoolean("dark_mode", next).apply()
                }) {
                NotificationPermissionGate(sessionStore = sessionStore) {
                    AppUpdateGate {
                        DivarFilingNavHost(
                            deepLink = pendingDeepLink,
                            onDeepLinkHandled = { pendingDeepLink = null },
                            pendingPostCallContactId = pendingPostCallContactId,
                            onPostCallContactHandled = { pendingPostCallContactId = null },
                        )
                    }
                }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        consumeIntent(intent)
    }

    private fun consumeIntent(intent: Intent?) {
        pendingDeepLink = parseDeepLink(intent)
        val contactId = intent?.getLongExtra(PostCallAssistantActivity.EXTRA_OPEN_CONTACT_ID, 0L) ?: 0L
        pendingPostCallContactId = contactId.takeIf { it > 0L }
    }

    private fun parseDeepLink(intent: Intent?): DeepLinkTarget? {
        val uri: Uri? = intent?.data
        return DeepLinkParser.parse(uri)
    }
}
