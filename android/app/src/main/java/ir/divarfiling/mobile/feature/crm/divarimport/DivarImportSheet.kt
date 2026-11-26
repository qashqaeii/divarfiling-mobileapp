package ir.divarfiling.mobile.feature.crm.divarimport

import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.SystemClock
import kotlinx.coroutines.delay
import ir.divarfiling.mobile.core.design.DateUtils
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
    LaunchedEffect(state.savedId) {
        state.savedId?.let { id -> viewModel.reset(); onOpenProperty(id) }
    }
    var remaining by remember(state.expiresAt) { mutableStateOf(0L) }
    LaunchedEffect(state.expiresAt) {
        while (state.expiresAt > 0) {
            remaining = ((state.expiresAt - SystemClock.elapsedRealtime() + 999L) / 1000L).coerceAtLeast(0L)
            if (remaining == 0L) break
            delay(1000)
        }
    }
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
                if (preview.canSave && state.error?.code != "LICENSE_REQUIRED") {
                    OutlinedTextField(value = state.title, onValueChange = viewModel::editTitle,
                        label = { Text("عنوان فایل") }, enabled = !state.loading, singleLine = true,
                        modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = state.notes, onValueChange = viewModel::editNotes,
                        label = { Text("یادداشت شخصی (اختیاری)") }, enabled = !state.loading,
                        minLines = 2, maxLines = 4, modifier = Modifier.fillMaxWidth())
                    Text("فایل به‌صورت شخصی و پیش‌نویس ذخیره می‌شود.", style = AppTypography.meta,
                        color = DfThemeColors.textSecondary())
                    if (remaining > 0 && state.error?.code != "PREVIEW_EXPIRED") {
                        Text("مهلت ثبت: " + DateUtils.toPersianDigits((remaining / 60).toString()) + ":" +
                            DateUtils.toPersianDigits((remaining % 60).toString().padStart(2, '0')),
                            style = AppTypography.meta, color = DfThemeColors.textSecondary())
                        DfPrimaryButton(text = if (state.loading) "در حال ثبت ملک…" else "ثبت در فایل‌های شخصی",
                            enabled = !state.loading && state.title.isNotBlank(), onClick = viewModel::save,
                            modifier = Modifier.fillMaxWidth())
                    } else {
                        DfSecondaryButton(text = "دریافت مجدد پیش‌نمایش", enabled = !state.loading,
                            onClick = viewModel::preview, modifier = Modifier.fillMaxWidth())
                    }
                } else {
                    Text("پیش‌نمایش رایگان است؛ برای ثبت ملک به اشتراک فعال نیاز دارید.",
                        style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary())
                    val purchaseUrl = state.error?.licensePurchaseUrl ?: preview.licensePurchaseUrl
                    val uri = Uri.parse(purchaseUrl)
                    var purchaseError by remember(purchaseUrl) { mutableStateOf(false) }
                    if (uri.scheme == "https" && uri.host in listOf("divarfiling.ir", "www.divarfiling.ir")) {
                        DfPrimaryButton(text = "مشاهده اشتراک‌ها", enabled = !state.loading, onClick = {
                            purchaseError = runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, uri)) }.isFailure
                        }, modifier = Modifier.fillMaxWidth())
                    }
                    if (purchaseError) DfErrorBanner("باز کردن صفحه خرید ممکن نشد.")
                    DfSecondaryButton(text = "بررسی مجدد اشتراک", enabled = !state.loading,
                        onClick = viewModel::preview, modifier = Modifier.fillMaxWidth())
                }
                DfSecondaryButton(text = "بررسی لینک دیگر", enabled = !state.loading, onClick = { viewModel.editUrl(state.url) },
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
