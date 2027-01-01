package ir.divarfiling.mobile.feature.crm.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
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
        title = "یادآور جدید",
        subtitle = "زمان پیگیری مشتری را مشخص کنید تا فراموش نشود",
        icon = DfIcons.Bell,
        sectionLabel = "میز کار",
        onClose = if (isSubmitting) null else onDismiss,
        bodyHeightFraction = 0.78f,
        compactContent = true,
        footer = {
            DfSheetActions(
                primaryText = if (isSubmitting) "در حال ثبت…" else "ثبت یادآور",
                onPrimary = onSubmit,
                primaryEnabled = !isSubmitting && selectedContactId != null && title.isNotBlank(),
                isSubmitting = isSubmitting,
                onSecondary = onDismiss,
            )
        },
    ) {
        DfSheetSection(title = "اطلاعات یادآور") {
            Surface(shape = AppShapes.CardSmall, color = DfThemeColors.surface(),
                border = BorderStroke(1.dp, DfThemeColors.outlineSubtle())) {
                Column(Modifier.fillMaxWidth().padding(AppSpacing.md),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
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
                label = "موضوع یادآور",
                placeholder = "مثلاً تماس برای بازدید ملک",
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
    }
}
