package ir.divarfiling.mobile.core.design.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.Alignment
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.widthIn
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfIcons
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarDuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.DfThemeColors

@Composable
fun rememberDfSnackbarHostState(): SnackbarHostState = remember { SnackbarHostState() }

@Composable
fun DfSnackbarHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    // A Popup is positioned relative to the window, not the Scaffold snackbar slot.
    // This keeps operation feedback at the top on every screen using DfSnackbarHost.
    Box(modifier = modifier) {
        if (hostState.currentSnackbarData != null) {
            Popup(
                alignment = Alignment.TopCenter,
                properties = PopupProperties(focusable = false),
            ) {
                SnackbarHost(
                    hostState = hostState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()),
                ) { data ->
                    DfSnackbar(snackbarData = data)
                }
            }
        }
    }
}

@Composable
fun DfSnackbar(
    snackbarData: SnackbarData,
    modifier: Modifier = Modifier,
    containerColor: Color = DfThemeColors.surface(),
    contentColor: Color = DfThemeColors.textPrimary(),
    actionColor: Color = DfThemeColors.primary(),
) {
    Surface(
        modifier = modifier.fillMaxWidth().widthIn(max = 520.dp).padding(horizontal = 12.dp, vertical = 8.dp)
            .semantics { liveRegion = LiveRegionMode.Polite },
        shape = AppShapes.CardSmall,
        color = containerColor,
        contentColor = contentColor,
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
        shadowElevation = 8.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(DfIcons.Info, contentDescription = null, tint = actionColor, modifier = Modifier.size(20.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(snackbarData.visuals.message, style = AppTypography.bodyDescription,
                    fontWeight = FontWeight.Medium, color = contentColor)
                snackbarData.visuals.actionLabel?.let { label ->
                    TextButton(onClick = snackbarData::performAction) {
                        Text(label, color = actionColor, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            if (snackbarData.visuals.withDismissAction) {
                IconButton(onClick = snackbarData::dismiss, modifier = Modifier.size(48.dp)) {
                    Icon(DfIcons.X, contentDescription = "بستن اعلان",
                        tint = DfThemeColors.textSecondary(), modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

suspend fun SnackbarHostState.showDfMessage(
    message: String,
    actionLabel: String? = null,
) = showSnackbar(
    message = message,
    actionLabel = actionLabel,
    withDismissAction = true,
    duration = SnackbarDuration.Short,
)
