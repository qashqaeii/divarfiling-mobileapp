package ir.divarfiling.mobile.feature.share

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.input.KeyboardType
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.network.AiShareCopyMode
import ir.divarfiling.mobile.core.share.DossierShareActions
import ir.divarfiling.mobile.core.design.components.DfDropdown
import ir.divarfiling.mobile.core.design.components.DfSheetActions
import ir.divarfiling.mobile.core.design.components.DfSheetNotice
import ir.divarfiling.mobile.core.design.components.DfStatusTone
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold
import ir.divarfiling.mobile.core.design.components.DfSheetSection
import ir.divarfiling.mobile.core.design.components.DfTextField
import ir.divarfiling.mobile.core.design.components.ShareToggleRow
import ir.divarfiling.mobile.feature.ai.voice.VoiceTextField

private val LOCATION_RADIUS_OPTIONS = listOf("10", "50", "100", "200", "300", "500")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PublicShareSettingsSheet(
    consultantName: String,
    consultantPhone: String,
    welcomeMessage: String,
    defaultShareMessage: String = "",
    propertyTitle: String = "",
    publicPageUrl: String = "",
    publicPageActive: Boolean = false,
    shareAi: PublicShareAiState = PublicShareAiState(),
    settingsLoading: Boolean = false,
    settingsError: String? = null,
    onRetrySettings: () -> Unit = {},
    showDescription: Boolean = true,
    saveDisplayAsDefault: Boolean = false,
    onShowDescriptionChange: (Boolean) -> Unit = {},
    onSaveDisplayAsDefaultChange: (Boolean) -> Unit = {},
    supportsPrivateDetails: Boolean = true,
    onGenerateShareCopy: (AiShareCopyMode) -> Unit = {},
    saveWelcomeAsDefault: Boolean = false,
    onSaveWelcomeAsDefaultChange: (Boolean) -> Unit = {},
    isActive: Boolean,
    showDivarLink: Boolean,
    showFullAddress: Boolean,
    showInternalNotes: Boolean,
    approximateLocation: Boolean = false,
    approximateLocationRadiusM: String = "500",
    showNearbyPois: Boolean = false,
    isSubmitting: Boolean,
    onConsultantNameChange: (String) -> Unit,
    onConsultantPhoneChange: (String) -> Unit,
    onWelcomeMessageChange: (String) -> Unit,
    onDefaultShareMessageChange: (String) -> Unit = {},
    onIsActiveChange: (Boolean) -> Unit,
    onShowDivarLinkChange: (Boolean) -> Unit,
    onShowFullAddressChange: (Boolean) -> Unit,
    onShowInternalNotesChange: (Boolean) -> Unit,
    onApproximateLocationChange: (Boolean) -> Unit = {},
    onApproximateLocationRadiusChange: (String) -> Unit = {},
    onShowNearbyPoisChange: (Boolean) -> Unit = {},
    onSave: () -> Unit,
    onDismiss: () -> Unit,
) {
    val radiusLabel = approximateLocationRadiusM.ifBlank { "500" }
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var showProfile by rememberSaveable { androidx.compose.runtime.mutableStateOf(false) }
    val profileViewModel: ShareContactProfileViewModel = hiltViewModel()
    val profileState by profileViewModel.state.collectAsStateWithLifecycle()
    val dismiss: () -> Unit = { profileViewModel.discard(); onDismiss() }

    DfSheetScaffold(
        title = "اشتراک با مشتری",
        subtitle = "پیام مشتری و تنظیمات صفحه عمومی",
        headerAction = { ir.divarfiling.mobile.feature.crm.components.CrmContextHelp("اشتراک با مشتری", listOf(
            "پیام و لینک" to "پیش‌نمایش پیام را بررسی کنید و از کانال دلخواه برای ارسال استفاده کنید. خاموش کردن صفحه عمومی، لینک مشتری را غیرفعال می‌کند.",
            "حریم خصوصی" to "موقعیت تقریبی، آدرس کامل، یادداشت داخلی و نمایش امکانات اطراف را پیش از ذخیره بررسی کنید. اطلاعات خصوصی را فقط در صورت مجاز بودن نمایش دهید.",
            "تنظیمات پیش‌فرض" to "در صورت انتخاب ذخیره به‌عنوان پیش‌فرض، تنظیمات نمایش برای لینک‌های عمومی جدید استفاده می‌شوند."
        )) },
        sectionLabel = "فایلینگ",
        icon = DfIcons.Settings,
        onClose = if (isSubmitting || profileState.busy) null else dismiss,
        bodyHeightFraction = 0.78f,
        footer = {
            DfSheetActions(
                primaryText = if (isSubmitting) "در حال ذخیره…" else "ذخیره تنظیمات",
                onPrimary = onSave,
                primaryEnabled = !isSubmitting && !profileState.busy && !profileState.dirty && shareAi.pendingMode == null && !settingsLoading && settingsError == null,
                isSubmitting = isSubmitting,
                onSecondary = { if (!profileState.busy) dismiss() },
            )
        },
    ) {
        if (settingsLoading) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                Text("در حال دریافت تنظیمات پیش‌فرض…")
            }
            return@DfSheetScaffold
        }
        if (settingsError != null) {
            DfSheetNotice(text = settingsError, tone = DfStatusTone.Warning, icon = DfIcons.CircleAlert)
            TextButton(onClick = onRetrySettings) { Text("تلاش مجدد") }
            return@DfSheetScaffold
        }
        TabRow(selectedTabIndex = selectedTab) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, enabled = !isSubmitting, text = { Text("ارسال") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, enabled = !isSubmitting, text = { Text("تنظیمات") })
        }
        if (profileState.dirty) {
            DfSheetNotice(text = "ابتدا تغییرات پروفایل مشترک را ذخیره یا لغو کنید.", tone = DfStatusTone.Warning, icon = DfIcons.CircleAlert)
            if (selectedTab == 0 || !showProfile) TextButton(onClick = { selectedTab = 1; showProfile = true }) { Text("بازگشت به پروفایل") }
        }
        if (selectedTab == 0) {
            PublicShareMessageComposer(
                template = defaultShareMessage,
                title = propertyTitle,
                url = publicPageUrl,
                canSend = publicPageActive && isActive,
                enabled = !isSubmitting,
                onTemplateChange = onDefaultShareMessageChange,
                shareAi = shareAi,
                onGenerateShareCopy = onGenerateShareCopy,
            )
        } else {
                ShareToggleRow(
                    title = "صفحه عمومی فعال باشد",
                    subtitle = "در صورت خاموش‌بودن، لینک مشتری غیرفعال می‌شود",
                    checked = isActive,
                    onCheckedChange = onIsActiveChange,
                    enabled = !isSubmitting,
                )
            ShareDisclosure(
                title = "تنظیمات نمایش",
                subtitle = "کنترل حریم و جزئیات قابل مشاهده برای مشتری",
            ) {
                if (supportsPrivateDetails && (showFullAddress || showInternalNotes)) {
                    DfSheetNotice(
                        text = when {
                            showFullAddress && showInternalNotes ->
                                "آدرس دقیق و یادداشت‌های داخلی برای بازدیدکننده صفحه عمومی قابل مشاهده خواهند بود. پیش از ذخیره، حریم اطلاعات را بررسی کنید."
                            showFullAddress ->
                                "با فعال‌بودن نمایش آدرس کامل، مکان دقیق ملک به مشتری نشان داده می‌شود."
                            else ->
                                "یادداشت‌های داخلی پرونده ممکن است حاوی اطلاعات خصوصی باشند و در صفحه عمومی نمایش داده می‌شوند."
                        },
                        tone = DfStatusTone.Warning,
                        icon = DfIcons.CircleAlert,
                    )
                }
                ShareToggleRow(
                    title = "نمایش لینک دیوار",
                    subtitle = "لینک آگهی اصلی هم در صفحه مشتری نمایش داده شود",
                    checked = showDivarLink,
                    onCheckedChange = onShowDivarLinkChange,
                    enabled = !isSubmitting,
                )
                ShareToggleRow(
                    title = "نمایش توضیحات ملک",
                    subtitle = "توضیحات ملک در صفحه عمومی قابل مشاهده باشد",
                    checked = showDescription,
                    onCheckedChange = onShowDescriptionChange,
                    enabled = !isSubmitting,
                )
                if (supportsPrivateDetails) {
                    ShareToggleRow(
                        title = "نمایش آدرس کامل",
                        subtitle = "آدرس دقیق ملک به مشتری نشان داده شود",
                        checked = showFullAddress,
                        onCheckedChange = onShowFullAddressChange,
                        enabled = !isSubmitting,
                    )
                    ShareToggleRow(
                        title = "نمایش یادداشت داخلی",
                        subtitle = "یادداشت داخلی پرونده هم برای مشتری قابل مشاهده باشد",
                        checked = showInternalNotes,
                        onCheckedChange = onShowInternalNotesChange,
                        enabled = !isSubmitting,
                    )
                }
                ShareToggleRow(
                    title = "موقعیت تقریبی",
                    subtitle = "به‌جای آدرس دقیق، محدوده تقریبی روی نقشه نمایش داده شود",
                    checked = approximateLocation,
                    onCheckedChange = onApproximateLocationChange,
                    enabled = !isSubmitting,
                )
                if (approximateLocation) {
                    DfDropdown(
                        label = "شعاع محدوده (متر)",
                        value = "$radiusLabel متر",
                        options = LOCATION_RADIUS_OPTIONS.map { "$it متر" },
                        enabled = !isSubmitting,
                        onSelect = { selected ->
                            LOCATION_RADIUS_OPTIONS
                                .firstOrNull { selected == "$it متر" }
                                ?.let(onApproximateLocationRadiusChange)
                        },
                    )
                }
                if (supportsPrivateDetails) {
                    ShareToggleRow(
                        title = "نمایش اماکن نزدیک",
                        subtitle = "مترو، مدرسه و مراکز مهم اطراف ملک در صفحه مشتری",
                        checked = showNearbyPois,
                        onCheckedChange = onShowNearbyPoisChange,
                        enabled = !isSubmitting,
                    )
                }
                ShareToggleRow(
                    title = "ذخیره تنظیمات نمایش به‌عنوان پیش‌فرض",
                    subtitle = "فقط روی لینک‌های عمومی جدید اعمال می‌شود",
                    checked = saveDisplayAsDefault,
                    onCheckedChange = onSaveDisplayAsDefaultChange,
                    enabled = !isSubmitting,
                )
            }
            ShareDisclosure(title = "پیام خوش‌آمدگویی", subtitle = "متن اختصاصی صفحه مشتری") {
                ShareAiVoiceField(
                    value = welcomeMessage,
                    onValueChange = onWelcomeMessageChange,
                    label = "پیام خوش‌آمد",
                    placeholder = "مثلاً برای بازدید با من هماهنگ کنید",
                    enabled = !isSubmitting,
                    mode = AiShareCopyMode.WELCOME,
                    shareAi = shareAi,
                    onGenerate = onGenerateShareCopy,
                )
                ShareToggleRow(
                    title = "ذخیره پیام خوش‌آمد به‌عنوان پیش‌فرض",
                    subtitle = "برای صفحه‌های عمومی بعدی نیز استفاده شود",
                    checked = saveWelcomeAsDefault,
                    onCheckedChange = onSaveWelcomeAsDefaultChange,
                    enabled = !isSubmitting,
                )
            }
            ShareDisclosure(
                title = "اطلاعات مشاور",
                subtitle = "هویت شما در صفحه اختصاصی مشتری",
            ) {
                DfTextField(
                    value = consultantName,
                    onValueChange = onConsultantNameChange,
                    label = "نام مشاور",
                    singleLine = true,
                    enabled = !isSubmitting,
                )
                DfTextField(
                    value = consultantPhone,
                    onValueChange = onConsultantPhoneChange,
                    label = "شماره تماس مشاور",
                    singleLine = true,
                    enabled = !isSubmitting,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                )
            }
            TextButton(onClick = { showProfile = !showProfile }, enabled = !isSubmitting) {
                Text(if (showProfile) "بستن پروفایل مشترک" else "ویرایش پروفایل مشاور و دفتر")
            }
            if (showProfile) ShareContactProfilePanel(enabled = !isSubmitting, viewModel = profileViewModel)

        }
    }
}

@Composable
private fun ShareDisclosure(title: String, subtitle: String, content: @Composable () -> Unit) {
    var expanded by rememberSaveable { androidx.compose.runtime.mutableStateOf(false) }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth().clickable { expanded = !expanded }.padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleSmall)
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(if (expanded) "⌃" else "⌄", style = MaterialTheme.typography.titleMedium)
            }
            if (expanded) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    content()
                }
            }
        }
    }
}

/** Public-link message composer; the detailed dossier share remains available separately. */
@Composable
private fun PublicShareMessageComposer(
    template: String,
    title: String,
    url: String,
    canSend: Boolean,
    enabled: Boolean,
    onTemplateChange: (String) -> Unit,
    shareAi: PublicShareAiState,
    onGenerateShareCopy: (AiShareCopyMode) -> Unit,
) {
    val context = LocalContext.current
    val preview = PublicShareMessageTemplate.render(template, title, url)
    val sendEnabled = enabled && canSend && url.isNotBlank() && shareAi.pendingMode == null
    if (url.isNotBlank()) {
        DfSheetSection(title = "لینک عمومی") {
            Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.small, color = MaterialTheme.colorScheme.surfaceVariant) {
                Text(url, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodySmall)
            }
            Text(if (canSend) "لینک فعال است" else "لینک غیرفعال است", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(enabled = enabled, onClick = {
                    DossierShareActions.copyToClipboard(context, url)
                    Toast.makeText(context, "لینک عمومی کپی شد", Toast.LENGTH_SHORT).show()
                }) { Text("کپی لینک") }
                TextButton(enabled = sendEnabled, onClick = {
                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                        .onFailure { Toast.makeText(context, "مرورگر در دسترس نیست", Toast.LENGTH_SHORT).show() }
                }) { Text("پیش‌نمایش") }
            }
        }
    }
    DfSheetSection(
        title = "متن پیام",
        subtitle = "تغییر و ذخیره این الگو برای اشتراک‌های بعدی نیز اعمال می‌شود",
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceVariant,
        ) {
            Text(preview, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodyMedium)
        }
        ShareDisclosure(title = "ویرایش متن پیام", subtitle = "تغییر قالب، ورودی صوتی و هوش مصنوعی") {
        ShareAiVoiceField(
            value = template,
            onValueChange = onTemplateChange,
            label = "پیام ارسالی به مشتری",
            placeholder = PublicShareMessageTemplate.DEFAULT,
            enabled = enabled,
            mode = AiShareCopyMode.MESSAGE,
            shareAi = shareAi,
            onGenerate = onGenerateShareCopy,
        )
        Text("درج متغیر در انتهای متن", style = MaterialTheme.typography.labelMedium)
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            TextButton(
                enabled = enabled,
                onClick = { onTemplateChange(PublicShareMessageTemplate.appendVariable(template, PublicShareMessageTemplate.TITLE)) },
            ) { Text("عنوان ملک {title}") }
            TextButton(
                enabled = enabled,
                onClick = { onTemplateChange(PublicShareMessageTemplate.appendVariable(template, PublicShareMessageTemplate.URL)) },
            ) { Text("لینک {url}") }
        }
        }
        if (!canSend || url.isBlank()) {
            Text(
                if (url.isBlank()) "برای ارسال، ابتدا لینک عمومی را ذخیره کنید." else "برای ارسال، لینک عمومی باید فعال باشد.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text("ارسال از طریق", style = MaterialTheme.typography.labelMedium)
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            TextButton(enabled = sendEnabled, onClick = {
                DossierShareActions.copyToClipboard(context, preview)
                Toast.makeText(context, "متن پیام کپی شد", Toast.LENGTH_SHORT).show()
            }) { Text("کپی متن") }
            TextButton(enabled = sendEnabled, onClick = {
                DossierShareActions.openWhatsApp(context, preview)
            }) { Text("واتساپ") }
            TextButton(enabled = sendEnabled, onClick = {
                runCatching { DossierShareActions.openTelegram(context, preview) }.onFailure {
                    Toast.makeText(context, "تلگرام در دسترس نیست", Toast.LENGTH_SHORT).show()
                }
            }) { Text("تلگرام") }
            TextButton(enabled = sendEnabled, onClick = {
                DossierShareActions.openBale(context, preview)
            }) { Text("بله") }
            TextButton(enabled = sendEnabled, onClick = {
                DossierShareActions.openSms(context, preview)
            }) { Text("پیامک") }
        }
    }
}

/** Keep the accepted shared editor untouched; AI is an independent action. */
@Composable
private fun ShareAiVoiceField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    enabled: Boolean,
    mode: AiShareCopyMode,
    shareAi: PublicShareAiState,
    onGenerate: (AiShareCopyMode) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.Top,
    ) {
        VoiceTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.weight(1f),
            label = label,
            placeholder = placeholder,
            enabled = enabled,
            singleLine = false,
            minLines = 3,
        )
        IconButton(
            enabled = enabled && shareAi.pendingMode == null,
            onClick = { onGenerate(mode) },
        ) {
            if (shareAi.pendingMode == mode) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp).semantics { contentDescription = "در حال تولید متن" },
                    strokeWidth = 2.dp,
                )
            } else {
                Icon(
                    imageVector = DfIcons.Sparkles,
                    contentDescription = "تولید متن $label با هوش مصنوعی",
                    tint = if (enabled && shareAi.pendingMode == null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
    if (shareAi.errorMode == mode && !shareAi.error.isNullOrBlank()) {
        Text(
            text = shareAi.error,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}
