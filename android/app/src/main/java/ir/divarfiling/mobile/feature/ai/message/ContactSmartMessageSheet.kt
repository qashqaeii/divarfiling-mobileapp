package ir.divarfiling.mobile.feature.ai.message



import android.content.ClipData

import android.content.ClipboardManager

import android.content.Context

import android.content.Intent

import androidx.compose.foundation.layout.Arrangement

import androidx.compose.foundation.layout.Column

import androidx.compose.foundation.layout.ExperimentalLayoutApi

import androidx.compose.foundation.layout.FlowRow

import androidx.compose.foundation.layout.fillMaxWidth

import androidx.compose.foundation.layout.padding

import androidx.compose.material3.CircularProgressIndicator

import androidx.compose.material3.ExperimentalMaterial3Api

import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size

import androidx.compose.runtime.Composable

import androidx.compose.runtime.LaunchedEffect

import androidx.compose.runtime.getValue

import androidx.compose.ui.Alignment

import androidx.compose.ui.Modifier

import androidx.compose.ui.platform.LocalContext

import androidx.compose.ui.text.font.FontWeight

import androidx.compose.ui.unit.dp

import androidx.hilt.navigation.compose.hiltViewModel

import androidx.lifecycle.compose.collectAsStateWithLifecycle

import ir.divarfiling.mobile.core.design.AppSpacing

import ir.divarfiling.mobile.core.design.AppTypography

import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors

import ir.divarfiling.mobile.core.design.components.DfCard
import ir.divarfiling.mobile.core.design.components.DfErrorBanner
import ir.divarfiling.mobile.core.design.components.DfModalBottomSheet

import ir.divarfiling.mobile.core.design.components.DfSecondaryButton

import ir.divarfiling.mobile.core.design.components.DfSheetActions

import ir.divarfiling.mobile.core.design.components.DfSheetScaffold

import ir.divarfiling.mobile.core.design.components.DfSheetSection

import ir.divarfiling.mobile.core.design.components.DfSoftChip

import ir.divarfiling.mobile.feature.ai.voice.VoiceTextField



@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

@Composable

fun ContactSmartMessageSheet(

    contactId: Long,

    contactName: String,

    visible: Boolean,

    onDismiss: () -> Unit,

    viewModel: ContactSmartMessageViewModel = hiltViewModel(

        key = "crm_msg_$contactId",

    ),

) {

    if (!visible) return

    LaunchedEffect(contactId, contactName) {

        viewModel.bind(contactId, contactName)

    }

    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val context = LocalContext.current



    DfModalBottomSheet(
        onDismissRequest = { if (!state.isGenerating) onDismiss() },
        dismissOnScrimOrSwipe = !state.isGenerating,
    ) {

        DfSheetScaffold(

            title = "ساخت پیام با دستیار هوشمند",

            subtitle = contactName.ifBlank { "پیش‌نویس برای مخاطب" },

            sectionLabel = "CRM",

            icon = DfIcons.WandSparkles,

            iconContainerColor = DfThemeColors.primaryContainer(),

            iconTint = DfThemeColors.primary(),

            onClose = if (state.isGenerating) null else onDismiss,
            bodyHeightFraction = 0.84f,
            compactContent = true,

            footer = {

                DfSheetActions(

                    primaryText = if (state.isGenerating) "در حال ساخت…" else "ساخت پیام",

                    onPrimary = viewModel::generate,

                    primaryEnabled = state.canUse && !state.isGenerating,

                    isSubmitting = state.isGenerating,

                    secondaryText = "انصراف",

                    onSecondary = { if (!state.isGenerating) onDismiss() },

                )

            },

        ) {

            state.quotaHint?.let {

                Text(it, style = AppTypography.labelSmall, color = DfThemeColors.textMuted(), modifier = Modifier.padding(bottom = AppSpacing.xs))

            }

            state.blockMessage?.let {

                DfCard(modifier = Modifier.fillMaxWidth().padding(bottom = AppSpacing.sm)) {

                    Text(

                        it,

                        style = AppTypography.bodyDescription,

                        color = DfThemeColors.textSecondary(),

                        modifier = Modifier.padding(AppSpacing.cardPadding),

                    )

                }

            }

            state.error?.let { raw ->
                val message = ContactSmartMessageLogic.humanizeError(raw)
                DfErrorBanner(message, modifier = Modifier.fillMaxWidth().padding(bottom = AppSpacing.sm))
                DfSecondaryButton(
                    text = if (state.draftText.isBlank() && state.tones.isEmpty()) "بارگذاری دوباره" else "تلاش دوباره",
                    onClick = {
                        if (state.draftText.isBlank() && state.tones.isEmpty()) {
                            viewModel.loadCapabilities()
                        } else {
                            viewModel.generate()
                        }
                    },
                    enabled = state.canUse && !state.isGenerating && !state.isLoading,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            if (state.tones.isNotEmpty()) {

                DfSheetSection(title = "لحن پیام") {

                    FlowRow(horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {

                        state.tones.forEach { tone ->

                            DfSoftChip(

                                text = tone.label.ifBlank { tone.id },

                                selected = tone.id == state.selectedToneId,

                                onClick = { viewModel.onToneSelected(tone.id) },

                            )

                        }

                    }

                }

            }

            DfSheetSection(title = "نکته (اختیاری)") {

                VoiceTextField(

                    value = state.notes,

                    onValueChange = viewModel::onNotesChange,

                    placeholder = "مثلاً: پیگیری بازدید دیروز",

                    singleLine = false,

                    minLines = 2,

                )

            }

            DfSheetSection(title = "پیش‌نمایش") {
                Row(modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = viewModel::generate,
                        enabled = state.canUse && !state.isGenerating && !state.isLoading) {
                        Icon(DfIcons.Sparkles, contentDescription = "تولید مجدد پیام با هوش مصنوعی",
                            tint = DfThemeColors.primary(), modifier = Modifier.size(20.dp))
                    }
                }

                if (state.isGenerating) {

                    Column(

                        modifier = Modifier.fillMaxWidth().padding(vertical = AppSpacing.lg),

                        horizontalAlignment = Alignment.CenterHorizontally,

                        verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),

                    ) {

                        CircularProgressIndicator(strokeWidth = 2.dp)

                        Text("در حال ساخت پیام…", style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary())

                    }

                } else if (state.draftText.isNotBlank()) {

                    VoiceTextField(
                        value = state.draftText,
                        onValueChange = viewModel::onDraftChange,
                        placeholder = "متن پیام را ویرایش کنید",
                        singleLine = false,
                        minLines = 4,
                    )

                    DfSecondaryButton(

                        text = "کپی",

                        onClick = { copyToClipboard(context, state.draftText) },

                        modifier = Modifier.fillMaxWidth().padding(top = AppSpacing.sm),

                    )

                    DfSecondaryButton(

                        text = "اشتراک‌گذاری",

                        onClick = { shareText(context, state.draftText) },

                        modifier = Modifier.fillMaxWidth(),

                    )

                } else {

                    Text(

                        "پس از «ساخت پیام»، متن اینجا نمایش داده می‌شود.",

                        style = AppTypography.bodyDescription,

                        color = DfThemeColors.textMuted(),

                    )

                }

            }

        }

    }

}



private fun copyToClipboard(context: Context, text: String) {

    if (text.isBlank()) return

    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager

    cm.setPrimaryClip(ClipData.newPlainText("crm_message", text))

}



private fun shareText(context: Context, text: String) {

    if (text.isBlank()) return

    val intent = Intent(Intent.ACTION_SEND).apply {

        type = "text/plain"

        putExtra(Intent.EXTRA_TEXT, text)

    }

    context.startActivity(Intent.createChooser(intent, "اشتراک پیام"))

}


