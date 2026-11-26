package ir.divarfiling.mobile.feature.crm.divarimport

import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfModalBottomSheet
import ir.divarfiling.mobile.core.design.components.DfPrimaryButton
import ir.divarfiling.mobile.core.design.components.DfSecondaryButton
import ir.divarfiling.mobile.core.design.components.DfErrorBanner
import kotlinx.serialization.json.JsonPrimitive

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DivarImportSheet(
    onDismiss: () -> Unit,
    onOpenProperty: (Long) -> Unit,
    viewModel: DivarImportViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    DfModalBottomSheet(onDismissRequest = {
        if (!state.loading) { viewModel.reset(); onDismiss() }
    }) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(horizontal = AppSpacing.screenHorizontal)
                .padding(bottom = AppSpacing.lg).navigationBarsPadding().imePadding(),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            Text("افزودن ملک از دیوار", style = AppTypography.sectionTitle, color = DfThemeColors.textPrimary())
            Text("لینک آگهی ملکی را وارد کنید تا مشخصات آن بدون ورود دستی دریافت شود.",
                style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary())
            if (state.preview == null) {
            OutlinedTextField(
                value = state.url,
                onValueChange = viewModel::editUrl,
                label = { Text("لینک آگهی") },
                placeholder = { Text("https://divar.ir/v/…") },
                singleLine = true,
                enabled = !state.loading,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                modifier = Modifier.fillMaxWidth(),
            )
            DfSecondaryButton(text = "جای‌گذاری لینک", enabled = !state.loading,
                onClick = {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                    val clip = clipboard?.primaryClip
                    if (clip != null && clip.itemCount > 0) viewModel.editUrl(clip.getItemAt(0).coerceToText(context).toString())
                }, modifier = Modifier.fillMaxWidth())
            }
            if (state.loading) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            state.error?.let { failure ->
                DfErrorBanner(failure.message)
                failure.existingPropertyId?.let { id ->
                    DfSecondaryButton(text = "مشاهده فایل موجود", onClick = {
                        viewModel.reset()
                        onOpenProperty(id)
                    }, modifier = Modifier.fillMaxWidth())
                }
            }
            state.preview?.let { preview ->
                DivarPropertyPreviewContent(preview = preview, selectedFolderId = state.folderId,
                    onFolderSelected = viewModel::selectFolder)
                DfSecondaryButton(text = "بررسی لینک دیگر", onClick = { viewModel.editUrl(state.url) },
                    modifier = Modifier.fillMaxWidth())
            }
            if (state.preview == null) DfPrimaryButton(text = if (state.loading) "در حال دریافت اطلاعات…" else "دریافت مشخصات ملک",
                onClick = viewModel::preview, enabled = !state.loading && state.url.isNotBlank(),
                modifier = Modifier.fillMaxWidth())
            DfSecondaryButton(text = "انصراف", enabled = !state.loading,
                onClick = { viewModel.reset(); onDismiss() }, modifier = Modifier.fillMaxWidth())
        }
    }
}
