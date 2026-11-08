package ir.divarfiling.mobile.feature.filing.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.components.DfGlassTextButton
import ir.divarfiling.mobile.core.design.components.DfSheetActions
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold
import ir.divarfiling.mobile.core.design.components.DfTextField
import ir.divarfiling.mobile.core.util.PhoneNormalizer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListingOwnerPhoneSheet(
    name: String,
    phone: String,
    isSaving: Boolean,
    onNameChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onSave: () -> Unit,
    onCall: (String) -> Unit,
    onSms: (String) -> Unit = {},
    onWhatsApp: (String) -> Unit = {},
    onBale: (String) -> Unit = {},
    onDismiss: () -> Unit,
    divarUrl: String? = null,
    onOpenDivar: (() -> Unit)? = null,
) {
    DfSheetScaffold(
        title = "مالک آگهی",
        subtitle = "نام و شماره تماس مالک را برای پیگیری سریع نگه دارید",
        sectionLabel = "فایلینگ",
        icon = DfIcons.Phone,
        onClose = onDismiss,
        bodyHeightFraction = 0.52f,
        footer = {
            DfSheetActions(
                primaryText = if (isSaving) "در حال ذخیره…" else "ذخیره شماره",
                onPrimary = onSave,
                primaryEnabled = !isSaving,
                isSubmitting = isSaving,
                onSecondary = onDismiss,
            )
        },
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = FilingChrome.shape,
            color = FilingChrome.surface(),
            border = FilingChrome.border(),
            shadowElevation = FilingChrome.elevation,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            ) {
                DfTextField(
                    value = name,
                    onValueChange = onNameChange,
                    label = "نام مالک",
                    placeholder = "مثلاً علی رضایی",
                    enabled = !isSaving,
                )
                DfTextField(
                    value = phone,
                    onValueChange = { onPhoneChange(PhoneNormalizer.normalize(it)) },
                    label = "شماره موبایل مالک",
                    placeholder = "مثلاً ۰۹۱۲۱۲۳۴۵۶۷",
                    enabled = !isSaving,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                )
                if (onOpenDivar != null && !divarUrl.isNullOrBlank()) {
                    DfGlassTextButton(
                        text = "از دیوار ببین",
                        onClick = onOpenDivar,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                if (phone.isNotBlank()) {
                    ListingOwnerContactActions(
                        onCall = { onCall(phone) },
                        onSms = { onSms(phone) },
                        onWhatsApp = { onWhatsApp(phone) },
                        onBale = { onBale(phone) },
                    )
                }
            }
        }
    }
}
