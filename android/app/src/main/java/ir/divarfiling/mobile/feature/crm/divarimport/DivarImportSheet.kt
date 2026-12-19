package ir.divarfiling.mobile.feature.crm.divarimport

import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.SystemClock
import kotlinx.coroutines.delay
import ir.divarfiling.mobile.core.design.DateUtils
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.BorderStroke
import ir.divarfiling.mobile.core.design.DfIcons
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
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold
import ir.divarfiling.mobile.core.design.components.DfSheetActions
import ir.divarfiling.mobile.core.design.components.DfTextField
import ir.divarfiling.mobile.core.design.components.DfUnifiedButton
import ir.divarfiling.mobile.core.design.components.DfButtonKind
import ir.divarfiling.mobile.core.design.components.DfPrimaryButton
import ir.divarfiling.mobile.core.design.components.DfSecondaryButton
import ir.divarfiling.mobile.core.design.components.DfErrorBanner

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
    var remaining by remember(state.expiresAt) {
        mutableStateOf(((state.expiresAt - SystemClock.elapsedRealtime() + 999L) / 1000L).coerceAtLeast(0L))
    }
    LaunchedEffect(state.expiresAt) {
        while (state.expiresAt > 0) {
            remaining = ((state.expiresAt - SystemClock.elapsedRealtime() + 999L) / 1000L).coerceAtLeast(0L)
            if (remaining == 0L) break
            delay(1000)
        }
    }
    val close: () -> Unit = { if (!state.loading) { viewModel.reset(); onDismiss() } }
    val preview = state.preview
    val canSave = preview?.canSave == true && state.error?.code != "LICENSE_REQUIRED"
    val previewValid = remaining > 0 && state.error?.code != "PREVIEW_EXPIRED"
    DfModalBottomSheet(onDismissRequest = close, dismissOnScrimOrSwipe = !state.loading) {
        DfSheetScaffold(
            title = "افزودن ملک از دیوار",
            onClose = if (state.loading) null else close,
            contentScrollKey = preview != null,
            footer = {
                when {
                    preview == null -> DfSheetActions(
                        primaryText = "دریافت مشخصات ملک", onPrimary = viewModel::preview,
                        primaryEnabled = state.url.isNotBlank(), isSubmitting = state.loading,
                        onSecondary = close,
                    )
                    canSave && previewValid -> DfSheetActions(
                        primaryText = "ثبت در املاک من", onPrimary = viewModel::save,
                        primaryEnabled = state.title.isNotBlank(), isSubmitting = state.loading,
                        onSecondary = close,
                    )
                    canSave -> DfSheetActions(
                        primaryText = "دریافت مجدد پیش‌نمایش", onPrimary = viewModel::preview,
                        isSubmitting = state.loading, onSecondary = close,
                    )
                    else -> DfUnifiedButton("بستن", close, Modifier.fillMaxWidth(),
                        kind = DfButtonKind.Secondary, enabled = !state.loading)
                }
            },
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = DfThemeColors.surface(),
                border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
            ) {
                Column(
                    Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            DfIcons.Building,
                            contentDescription = null,
                            tint = DfThemeColors.textSecondary(),
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            if (preview == null) "۱ از ۲ · دریافت اطلاعات" else "۲ از ۲ · بررسی فایل",
                            style = AppTypography.labelLarge,
                            color = DfThemeColors.textPrimary(),
                        )
                    }
                    Text(
                        if (preview == null) "لینک آگهی دیوار را وارد کنید تا اطلاعات ملک دریافت شود."
                        else "اطلاعات دریافت‌شده را بررسی و سپس در املاک من ثبت کنید.",
                        style = AppTypography.bodyDescription,
                        color = DfThemeColors.textSecondary(),
                    )
                    LinearProgressIndicator(
                        progress = { if (preview == null) .5f else 1f },
                        modifier = Modifier.fillMaxWidth().height(3.dp),
                        color = DfThemeColors.textPrimary(),
                        trackColor = DfThemeColors.outlineSubtle(),
                    )
                }
            }
            if (state.preview == null) {
                DfTextField(
                    value = state.url,
                    onValueChange = viewModel::editUrl,
                    label = "لینک آگهی",
                    placeholder = "https://divar.ir/v/…",
                    singleLine = true,
                    textStyle = AppTypography.body.copy(textDirection = TextDirection.Ltr),
                    enabled = !state.loading,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    modifier = Modifier.fillMaxWidth(),
                )
                DfSecondaryButton(text = "جای‌گذاری از کلیپ‌بورد", enabled = !state.loading,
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
                    DfSecondaryButton(text = "مشاهده فایل موجود", enabled = !state.loading, onClick = {
                        viewModel.reset()
                        onOpenProperty(id)
                    }, modifier = Modifier.fillMaxWidth())
                }
            }
            state.preview?.let { preview ->
                DivarPropertyPreviewContent(preview = preview, selectedFolderId = state.folderId, enabled = !state.loading,
                    onFolderSelected = viewModel::selectFolder)
                if (preview.canSave && state.error?.code != "LICENSE_REQUIRED") {
                    DfTextField(value = state.title, onValueChange = viewModel::editTitle,
                        label = "عنوان فایل", enabled = !state.loading, singleLine = true)
                    DfTextField(value = state.notes, onValueChange = viewModel::editNotes,
                        label = "یادداشت شخصی (اختیاری)", enabled = !state.loading,
                        singleLine = false, minLines = 2, maxLines = 4)
                    Text("فایل به‌صورت شخصی و پیش‌نویس ذخیره می‌شود.", style = AppTypography.meta,
                        color = DfThemeColors.textSecondary())
                    if (remaining > 0 && state.error?.code != "PREVIEW_EXPIRED") {
                        Text("مهلت ثبت: " + DateUtils.toPersianDigits((remaining / 60).toString()) + ":" +
                            DateUtils.toPersianDigits((remaining % 60).toString().padStart(2, '0')),
                            style = AppTypography.meta, color = DfThemeColors.textSecondary())
                    } else {
                        Text("اعتبار پیش‌نمایش پایان یافته؛ دوباره اطلاعات را دریافت کنید.",
                            style = AppTypography.meta, color = DfThemeColors.onWarning())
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
        }
    }
}
