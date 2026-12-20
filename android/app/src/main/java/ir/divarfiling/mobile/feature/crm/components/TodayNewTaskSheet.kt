package ir.divarfiling.mobile.feature.crm.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.components.DfDateTimeSelector
import ir.divarfiling.mobile.core.design.components.DfDropdown
import ir.divarfiling.mobile.core.design.components.DfTextField
import ir.divarfiling.mobile.core.design.components.DfSheetActions
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold
import ir.divarfiling.mobile.core.design.components.DfSheetSection
import ir.divarfiling.mobile.core.network.ContactDto

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayNewTaskSheet(
    contacts: List<ContactDto>,
    selectedContactId: Long?,
    title: String,
    dueMillis: Long,
    isSubmitting: Boolean,
    onContactSelect: (Long) -> Unit,
    onTitleChange: (String) -> Unit,
    onDueChange: (Long) -> Unit,
    onSubmit: () -> Unit,
    onDismiss: () -> Unit,
) {
    // Names are not necessarily unique; show the phone to prevent choosing the wrong client.
    val contactChoices = contacts.map { contact ->
        contact to listOf(contact.fullName, contact.phone.orEmpty()).filter { it.isNotBlank() }.joinToString(" · ")
    }
    val selectedName = contactChoices.firstOrNull { it.first.id == selectedContactId }?.second.orEmpty()

    DfSheetScaffold(
        title = "کار جدید",
        subtitle = "یادآور یا پیگیری جدید برای مخاطب ثبت کنید",
        icon = DfIcons.ListTodo,
        sectionLabel = "میز کار",
        onClose = if (isSubmitting) null else onDismiss,
        bodyHeightFraction = 0.78f,
        compactContent = true,
        footer = {
            DfSheetActions(
                primaryText = if (isSubmitting) "در حال ثبت…" else "ثبت کار",
                onPrimary = onSubmit,
                primaryEnabled = !isSubmitting && selectedContactId != null && title.isNotBlank(),
                isSubmitting = isSubmitting,
                onSecondary = onDismiss,
            )
        },
    ) {
        DfSheetSection(title = "جزئیات کار") {
            if (contacts.isEmpty()) {
                Text(
                    text = "ابتدا یک مخاطب در CRM ثبت کنید",
                    style = AppTypography.labelSmall,
                    color = DfThemeColors.warning(),
                )
            } else {
                DfDropdown(
                    label = "مخاطب",
                    value = selectedName.ifBlank { "انتخاب مخاطب" },
                    options = contactChoices.map { it.second },
                    enabled = !isSubmitting,
                    onSelect = { name ->
                        contactChoices.firstOrNull { it.second == name }?.first?.id?.let(onContactSelect)
                    },
                )
            }
            DfTextField(
                value = title,
                onValueChange = onTitleChange,
                label = "عنوان کار",
                placeholder = "مثلاً پیگیری تماس",
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = !isSubmitting,
            )
            DfDateTimeSelector(
                millis = dueMillis,
                onChange = onDueChange,
                enabled = !isSubmitting,
            )
        }
    }
}
