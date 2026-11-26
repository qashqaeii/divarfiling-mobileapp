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
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
            verticalArrangement = Arrangement.spacedBy(AppSpacing.md),
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(if (state.preview == null) "مرحله ۱ از ۲ · ورود لینک" else "مرحله ۲ از ۲ · بررسی و ثبت",
                        style = AppTypography.meta)
                    Text("افزودن ملک از دیوار", style = AppTypography.sectionTitle)
                    Text(if (state.preview == null) "لینک آگهی را کپی کنید؛ مشخصات ملک به‌صورت خودکار دریافت می‌شود."
                        else "مشخصات را بررسی کنید و فایل را در زونکن دلخواه ذخیره کنید.",
                        style = AppTypography.bodyDescription)
                    LinearProgressIndicator(progress = { if (state.preview == null) .5f else 1f },
                        modifier = Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.onPrimaryContainer,
                        trackColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = .15f))
                }
            }
            if (state.preview == null) {
            OutlinedTextField(
                value = state.url,
                onValueChange = viewModel::editUrl,
                label = { Text("لینک آگهی") },
                placeholder = { Text("https://divar.ir/v/…") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                textStyle = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr),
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
            AnimatedVisibility(visible = state.loading, enter = fadeIn(), exit = fadeOut()) {
                Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
                    Text(if (state.preview == null) "در حال دریافت مشخصات آگهی…" else "در حال پردازش درخواست…",
                        style = AppTypography.bodyDescription, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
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
                DivarPropertyPreviewContent(preview = preview, selectedFolderId = state.folderId, enabled = !state.loading,
                    onFolderSelected = viewModel::selectFolder)
                if (preview.canSave && state.error?.code != "LICENSE_REQUIRED") {
                    OutlinedTextField(value = state.title, onValueChange = viewModel::editTitle,
                        shape = RoundedCornerShape(14.dp), label = { Text("عنوان فایل") }, enabled = !state.loading, singleLine = true,
                        modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = state.notes, onValueChange = viewModel::editNotes,
                        shape = RoundedCornerShape(14.dp), label = { Text("یادداشت شخصی (اختیاری)") }, enabled = !state.loading,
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
            TextButton(onClick = { viewModel.reset(); onDismiss() }, enabled = !state.loading, modifier = Modifier.fillMaxWidth()) {
                Text("انصراف", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
