package ir.divarfiling.mobile.feature.postcall.ui

import androidx.activity.compose.BackHandler
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.DfThemeColors
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.hilt.navigation.compose.hiltViewModel
import ir.divarfiling.mobile.feature.postcall.PostCallCallMetadata
import ir.divarfiling.mobile.feature.postcall.PostCallViewModel
import kotlinx.coroutines.launch

/**
 * مسیر واحد خروج کاربر: Back، Swipe، لمس بیرون و دکمه بستن همگی [onUserDismiss] را صدا می‌زنند.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostCallBottomSheetHost(
    metadata: PostCallCallMetadata,
    onDismissed: () -> Unit,
    onOpenContact: (Long) -> Unit,
    viewModel: PostCallViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isSaving = uiState.isSubmittingLead || uiState.isSubmittingSession ||
        uiState.isSubmittingNote || uiState.isSubmittingOutcome || uiState.isSubmittingReminder
    val currentIsSaving by rememberUpdatedState(isSaving)
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        confirmValueChange = { !currentIsSaving || it != SheetValue.Hidden },
    )
    val scope = rememberCoroutineScope()
    var dismissStarted by remember { mutableStateOf(false) }
    val dismissFromUser: () -> Unit = {
        if (!isSaving && !dismissStarted) {
            dismissStarted = true
            viewModel.onDismissWithoutSave()
            scope.launch {
                sheetState.hide()
                onDismissed()
            }
        }
    }

    BackHandler(enabled = !isSaving, onBack = dismissFromUser)

    ModalBottomSheet(
        onDismissRequest = dismissFromUser,
        sheetState = sheetState,
        shape = AppShapes.Sheet,
        containerColor = DfThemeColors.surface(),
        tonalElevation = 0.dp,
    ) {
        PostCallSheetContent(
            metadata = metadata,
            onDismiss = dismissFromUser,
            onOpenContact = onOpenContact,
            viewModel = viewModel,
        )
    }
}
