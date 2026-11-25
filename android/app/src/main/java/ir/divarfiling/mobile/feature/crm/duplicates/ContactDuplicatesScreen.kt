package ir.divarfiling.mobile.feature.crm.duplicates

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.divarfiling.mobile.core.design.*
import ir.divarfiling.mobile.core.design.components.*
import ir.divarfiling.mobile.core.network.ContactDuplicateGroupDto
import ir.divarfiling.mobile.core.network.ContactDuplicateContactDto

private data class MergeTarget(
    val primaryId: Long,
    val secondaryId: Long,
    val primaryName: String,
    val secondaryName: String,
    val sharedPhone: String,
)

@Composable
fun ContactDuplicatesScreen(
    onBack: () -> Unit,
    viewModel: ContactDuplicatesViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var pending by remember { mutableStateOf<MergeTarget?>(null) }

    Scaffold(
        containerColor = DfScreenContainerColor,
        topBar = { DfFeatureHeader("مخاطبین تکراری", "شناسایی و ادغام امن پرونده‌ها", onBack, viewModel::refresh, state.isLoading) },
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                DfFeatureCard {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(DfIcons.Copy, null, tint = DfThemeColors.primary(), modifier = Modifier.size(24.dp))
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text("پاک‌سازی هوشمند مخاطبین", style = AppTypography.sectionTitle, color = DfThemeColors.textPrimary())
                                Text("فقط شماره‌های یکسان بررسی می‌شوند؛ ادغام بدون حدس‌زدن انجام می‌شود.", style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary())
                            }
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(DateUtils.toPersianDigits(state.groups.size.toString()), style = AppTypography.sectionTitle, color = DfThemeColors.primary())
                                Text("گروه تکراری", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(DateUtils.toPersianDigits(state.duplicateContacts.toString()), style = AppTypography.sectionTitle, color = DfThemeColors.primary())
                                Text("پرونده درگیر", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                            }
                        }
                    }
                }
            }
            state.error?.let { item { DfErrorBanner(it) } }
            state.message?.let { item { DfFeatureStatus(it, positive = true) } }
            if (state.isLoading) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
            if (!state.isLoading && state.groups.isEmpty()) item {
                DfFeatureCard {
                    Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(DfIcons.CircleCheck, null, tint = DfThemeColors.success(), modifier = Modifier.size(34.dp))
                        Text("مخاطب تکراری پیدا نشد", style = AppTypography.sectionTitle, color = DfThemeColors.textPrimary())
                        Text("شماره اصلی و شماره دوم تمام پرونده‌های شما بررسی شدند.", style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary())
                    }
                }
            }
            items(state.groups, key = { it.phone }) { group ->
                DuplicateGroupCard(group, state.isMerging) { target -> pending = target }
            }
        }
    }

    pending?.let { target ->
        DfConfirmBottomSheet(
            title = "تأیید ادغام مخاطبین",
            message = "پرونده «${target.secondaryName}» حذف می‌شود و سوابق، یادآورها، معاملات، فایل‌های مرتبط و اطلاعات تکمیلی آن به «${target.primaryName}» منتقل می‌شوند. این عملیات قابل بازگشت مستقیم نیست. شماره مشترک: ${target.sharedPhone}",
            confirmText = "ادغام و حفظ سوابق",
            destructive = true,
            isSubmitting = state.isMerging,
            dismissOnScrimOrSwipe = false,
            onConfirm = {
                val current = target
                pending = null
                viewModel.merge(current.primaryId, current.secondaryId)
            },
            onDismiss = { if (!state.isMerging) pending = null },
        )
    }
}

@Composable
private fun DuplicateGroupCard(
    group: ContactDuplicateGroupDto,
    isMerging: Boolean,
    onMerge: (MergeTarget) -> Unit,
) {
    val contacts = group.contacts
    var primaryId by remember(group.phone, contacts) { mutableLongStateOf(contacts.firstOrNull()?.id ?: 0L) }
    var secondaryId by remember(group.phone, contacts) { mutableLongStateOf(contacts.getOrNull(1)?.id ?: 0L) }

    DfFeatureCard {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("شماره مشترک", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                    Text(group.phone, style = AppTypography.sectionTitle, color = DfThemeColors.textPrimary())
                }
                DfFeatureStatus("${DateUtils.toPersianDigits(group.count.toString())} پرونده", warning = true)
            }
            Text("پرونده اصلی را نگه دارید و پرونده‌ای را که باید در آن ادغام شود انتخاب کنید.",
                style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary())
            contacts.forEach { contact ->
                DuplicateContactRow(
                    contact = contact,
                    isPrimary = contact.id == primaryId,
                    isSecondary = contact.id == secondaryId,
                    enabled = !isMerging,
                    onPrimary = {
                        primaryId = contact.id
                        if (secondaryId == contact.id) secondaryId = contacts.firstOrNull { it.id != contact.id }?.id ?: 0L
                    },
                    onSecondary = {
                        secondaryId = contact.id
                        if (primaryId == contact.id) primaryId = contacts.firstOrNull { it.id != contact.id }?.id ?: 0L
                    },
                )
            }
            DfFeatureAction(
                "ادغام پرونده انتخاب‌شده",
                {
                    val primary = contacts.firstOrNull { it.id == primaryId }
                    val secondary = contacts.firstOrNull { it.id == secondaryId }
                    if (primary != null && secondary != null) {
                        onMerge(MergeTarget(primary.id, secondary.id, primary.name, secondary.name, group.phone))
                    }
                },
                Modifier.fillMaxWidth(),
                enabled = primaryId > 0L && secondaryId > 0L && primaryId != secondaryId && !isMerging,
                secondary = false,
                loading = isMerging,
            )
        }
    }
}

@Composable
private fun DuplicateContactRow(
    contact: ContactDuplicateContactDto,
    isPrimary: Boolean,
    isSecondary: Boolean,
    enabled: Boolean,
    onPrimary: () -> Unit,
    onSecondary: () -> Unit,
) {
    Surface(
        color = DfThemeColors.surfaceVariant().copy(alpha = if (DfThemeColors.isDark()) 0.30f else 0.42f),
        shape = AppShapes.CardSmall,
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
    ) {
        Column(Modifier.fillMaxWidth().padding(11.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(contact.name, style = AppTypography.labelLarge, color = DfThemeColors.textPrimary())
                    Text(listOf(contact.phone, contact.phoneAlt).filter { it.isNotBlank() }.distinct().joinToString(" · "),
                        style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                    Text("${contact.customerType} · ${contact.status}", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                }
                if (contact.isArchived) DfFeatureStatus("بایگانی", warning = true)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DfFeatureFilter(isPrimary, onPrimary, "پرونده اصلی", Modifier.weight(1f), enabled)
                DfFeatureFilter(isSecondary, onSecondary, "ادغام شود", Modifier.weight(1f), enabled)
            }
        }
    }
}
