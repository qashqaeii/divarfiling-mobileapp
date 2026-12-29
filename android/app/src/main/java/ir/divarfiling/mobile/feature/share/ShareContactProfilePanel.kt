package ir.divarfiling.mobile.feature.share

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.divarfiling.mobile.core.design.components.*
import ir.divarfiling.mobile.core.network.ShareOfficeLocation
import ir.divarfiling.mobile.core.share.DossierShareActions
import ir.divarfiling.mobile.feature.crm.components.PropertyLocationMapPickerSheet

private val socialNetworks = listOf(
    "telegram" to "تلگرام", "bale" to "بله", "rubika" to "روبیکا",
    "eitaa" to "ایتا", "instagram" to "اینستاگرام", "soroush" to "سروش",
)

@Composable
internal fun ShareContactProfilePanel(
    enabled: Boolean,
    viewModel: ShareContactProfileViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val draft = state.draft
    val canEdit = enabled && !state.busy
    val context = LocalContext.current
    var showMap by remember { mutableStateOf(false) }
    var clearKind by remember { mutableStateOf<String?>(null) }
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) {
        it?.let { uri -> viewModel.upload("consultant", uri) }
    }
    val cardPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) {
        it?.let { uri -> viewModel.upload("card", uri) }
    }
    LaunchedEffect(Unit) { viewModel.load() }

    DfSheetSection(title = "پروفایل مشترک", subtitle = "این اطلاعات در صفحه‌های عمومی دیگر نیز استفاده می‌شود.") {
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
        state.message?.let { Text(it, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall) }
        if (state.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
        if (draft == null) {
            if (!state.busy) TextButton(onClick = viewModel::load, enabled = enabled) { Text("دریافت مجدد پروفایل") }
        } else {
            ProfileImageRow("عکس مشاور", draft.consultantPhotoUrl, draft.hasCustomPhoto, canEdit,
                { photoPicker.launch("image/*") }, { clearKind = "consultant" })
            ProfileImageRow("کارت ویزیت", draft.businessCardUrl, draft.businessCardUrl != null, canEdit,
                { cardPicker.launch("image/*") }, { clearKind = "card" })
            DfTextField(value = draft.agencyName, onValueChange = { value -> viewModel.edit { it.copy(agencyName = value) } }, label = "نام دفتر یا آژانس", enabled = canEdit)
            DfTextField(value = draft.agencyCity, onValueChange = { value -> viewModel.edit { it.copy(agencyCity = value) } }, label = "شهر دفتر", enabled = canEdit)
            DfTextField(value = draft.agencyAddress, onValueChange = { value -> viewModel.edit { it.copy(agencyAddress = value) } }, label = "آدرس دفتر", enabled = canEdit)
            DfTextField(value = draft.agencyLandline, onValueChange = { value -> viewModel.edit { it.copy(agencyLandline = value) } }, label = "تلفن ثابت", enabled = canEdit)
            DfTextField(value = draft.agencyLandlineAlt, onValueChange = { value -> viewModel.edit { it.copy(agencyLandlineAlt = value) } }, label = "تلفن ثابت دوم", enabled = canEdit)
            DfTextField(value = draft.agencyWebsite, onValueChange = { value -> viewModel.edit { it.copy(agencyWebsite = value) } }, label = "وب‌سایت دفتر", enabled = canEdit)
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { showMap = true }, enabled = canEdit) {
                    Text(if (draft.officeLocation.latitude != null) "ویرایش موقعیت دفتر" else "انتخاب دفتر روی نقشه")
                }
                if (draft.officeLocation.latitude != null) TextButton(
                    onClick = { viewModel.edit { it.copy(officeLocation = ShareOfficeLocation()) } }, enabled = canEdit,
                ) { Text("پاک کردن موقعیت") }
            }
            Text("شبکه‌های اجتماعی مشاور", style = MaterialTheme.typography.titleSmall)
            socialNetworks.forEach { (key, label) ->
                DfTextField(value = draft.socialLinks[key].orEmpty(), label = label,
                    onValueChange = { value -> viewModel.edit { it.copy(socialLinks = it.socialLinks + (key to value)) } },
                    enabled = canEdit)
            }
            Text("شبکه‌های اجتماعی دفتر", style = MaterialTheme.typography.titleSmall)
            socialNetworks.forEach { (key, label) ->
                DfTextField(value = draft.agencySocialLinks[key].orEmpty(), label = label,
                    onValueChange = { value -> viewModel.edit { it.copy(agencySocialLinks = it.agencySocialLinks + (key to value)) } },
                    enabled = canEdit)
            }
            Button(onClick = viewModel::save, enabled = canEdit && state.dirty, modifier = Modifier.fillMaxWidth()) {
                Text("ذخیره پروفایل مشترک")
            }
            if (state.dirty) TextButton(onClick = viewModel::discard, enabled = canEdit) {
                Text("لغو تغییرات پروفایل")
            }
            val storefronts = listOf("ویترین مشاور" to draft.consultantStorefrontUrl, "ویترین آژانس" to draft.agencyStorefrontUrl)
            storefronts.forEach { (label, url) ->
                if (!url.isNullOrBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text(label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                        TextButton(onClick = {
                            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                                .onFailure { Toast.makeText(context, "مرورگر در دسترس نیست", Toast.LENGTH_SHORT).show() }
                        }) { Text("نمایش") }
                        TextButton(onClick = {
                            DossierShareActions.copyToClipboard(context, url)
                            Toast.makeText(context, "لینک کپی شد", Toast.LENGTH_SHORT).show()
                        }) { Text("کپی") }
                    }
                }
            }
        }
    }

    if (showMap && draft != null) {
        PropertyLocationMapPickerSheet(
            initialLatitude = draft.officeLocation.latitude,
            initialLongitude = draft.officeLocation.longitude,
            onConfirm = { lat, lng ->
                viewModel.edit { it.copy(officeLocation = ShareOfficeLocation(lat, lng)) }
                showMap = false
            },
            onDismiss = { showMap = false },
        )
    }
    clearKind?.let { kind ->
        AlertDialog(
            onDismissRequest = { clearKind = null },
            title = { Text("حذف تصویر اختصاصی؟") },
            text = { Text("تصویر از پروفایل مشترک شما برداشته می‌شود.") },
            confirmButton = { TextButton(onClick = { clearKind = null; viewModel.clear(kind) }) { Text("حذف") } },
            dismissButton = { TextButton(onClick = { clearKind = null }) { Text("انصراف") } },
        )
    }
}

@Composable
private fun ProfileImageRow(label: String, url: String?, custom: Boolean, enabled: Boolean,
    onPick: () -> Unit, onClear: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        DfAsyncImage(url, modifier = Modifier.size(72.dp), contentScale = ContentScale.Fit,
            shape = MaterialTheme.shapes.small, contentDescription = label)
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyMedium)
            Row {
                TextButton(onClick = onPick, enabled = enabled) { Text("انتخاب") }
                if (custom) TextButton(onClick = onClear, enabled = enabled) { Text("حذف") }
            }
        }
    }
}
