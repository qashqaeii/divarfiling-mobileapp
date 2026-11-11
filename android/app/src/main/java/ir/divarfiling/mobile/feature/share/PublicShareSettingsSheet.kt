package ir.divarfiling.mobile.feature.share

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.components.DfDropdown
import ir.divarfiling.mobile.core.design.components.DfSheetActions
import ir.divarfiling.mobile.core.design.components.DfSheetNotice
import ir.divarfiling.mobile.core.design.components.DfStatusTone
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold
import ir.divarfiling.mobile.core.design.components.DfSheetSection
import ir.divarfiling.mobile.core.design.components.DfTextField
import ir.divarfiling.mobile.core.design.components.ShareToggleRow
import ir.divarfiling.mobile.feature.ai.voice.VoiceTextField

private val LOCATION_RADIUS_OPTIONS = listOf("300", "500", "750", "1000", "1500")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PublicShareSettingsSheet(
    consultantName: String,
    consultantPhone: String,
    welcomeMessage: String,
    defaultShareMessage: String = "",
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

    DfSheetScaffold(
        title = "تنظیمات صفحه عمومی",
        subtitle = "اطلاعات مشاور، حریم نمایش و پیام پیش‌فرض برای مشتری",
        sectionLabel = "فایلینگ",
        icon = DfIcons.Settings,
        onClose = if (isSubmitting) null else onDismiss,
        bodyHeightFraction = 0.78f,
        footer = {
            DfSheetActions(
                primaryText = if (isSubmitting) "در حال ذخیره…" else "ذخیره تنظیمات",
                onPrimary = onSave,
                primaryEnabled = !isSubmitting,
                isSubmitting = isSubmitting,
                onSecondary = onDismiss,
            )
        },
    ) {
        DfSheetSection(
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
            VoiceTextField(
                value = welcomeMessage,
                onValueChange = onWelcomeMessageChange,
                label = "پیام خوش‌آمد",
                placeholder = "مثلاً برای بازدید با من هماهنگ کنید",
                enabled = !isSubmitting,
                singleLine = false,
                minLines = 3,
            )
            VoiceTextField(
                value = defaultShareMessage,
                onValueChange = onDefaultShareMessageChange,
                label = "پیام پیش‌فرض اشتراک",
                placeholder = "متن آماده برای ارسال سریع به مشتری",
                enabled = !isSubmitting,
                singleLine = false,
                minLines = 3,
            )
        }
        DfSheetSection(
            title = "تنظیمات نمایش",
            subtitle = "کنترل حریم و جزئیات قابل مشاهده برای مشتری",
        ) {
            if (showFullAddress || showInternalNotes) {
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
                title = "صفحه عمومی فعال باشد",
                subtitle = "در صورت خاموش‌بودن، لینک مشتری غیرفعال می‌شود",
                checked = isActive,
                onCheckedChange = onIsActiveChange,
                enabled = !isSubmitting,
            )
            ShareToggleRow(
                title = "نمایش لینک دیوار",
                subtitle = "لینک آگهی اصلی هم در صفحه مشتری نمایش داده شود",
                checked = showDivarLink,
                onCheckedChange = onShowDivarLinkChange,
                enabled = !isSubmitting,
            )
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
                            .firstOrNull { selected.startsWith(it) }
                            ?.let(onApproximateLocationRadiusChange)
                    },
                )
            }
            ShareToggleRow(
                title = "نمایش اماکن نزدیک",
                subtitle = "مترو، مدرسه و مراکز مهم اطراف ملک در صفحه مشتری",
                checked = showNearbyPois,
                onCheckedChange = onShowNearbyPoisChange,
                enabled = !isSubmitting,
            )
        }
    }
}
