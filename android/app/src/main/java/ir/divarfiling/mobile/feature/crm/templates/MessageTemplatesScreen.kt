package ir.divarfiling.mobile.feature.crm.templates

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import ir.divarfiling.mobile.core.design.components.DfSnackbarHost as SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.components.DfTextField
import ir.divarfiling.mobile.feature.ai.message.ShareCopyAiViewModel
import ir.divarfiling.mobile.data.repository.ApiResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfBadge
import ir.divarfiling.mobile.core.design.components.DfCard
import ir.divarfiling.mobile.core.design.components.DfCardListSkeleton
import ir.divarfiling.mobile.core.design.components.DfDecorIcons
import ir.divarfiling.mobile.core.design.components.DfEmptyState
import ir.divarfiling.mobile.core.design.components.DfEmptyVariant
import ir.divarfiling.mobile.core.design.components.DfHeaderSections
import ir.divarfiling.mobile.core.design.components.DfHubPageHeader
import ir.divarfiling.mobile.core.design.components.DfPullRefresh
import ir.divarfiling.mobile.core.design.components.DfScreenContainerColor
import ir.divarfiling.mobile.core.design.components.DfSecondaryButton
import ir.divarfiling.mobile.core.design.components.DfStatusBanner
import ir.divarfiling.mobile.core.design.components.DfStatusTone
import ir.divarfiling.mobile.core.network.MessageTemplateDto

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessageTemplatesScreen(
    onBack: () -> Unit,
    viewModel: MessageTemplatesViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbar = remember { SnackbarHostState() }
    val aiViewModel: ShareCopyAiViewModel = hiltViewModel()
    val scope = rememberCoroutineScope()
    var activeTemplate by remember { mutableStateOf<MessageTemplateDto?>(null) }
    var editedMessage by remember { mutableStateOf("") }
    var previousMessage by remember { mutableStateOf<String?>(null) }
    var generating by remember { mutableStateOf(false) }
    var aiError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(state.copiedMessage, state.error) {
        state.copiedMessage?.let {
            snackbar.showSnackbar(it)
            viewModel.clearCopiedMessage()
        }
        state.error?.let {
            snackbar.showSnackbar(it)
        }
    }

    Scaffold(
        containerColor = DfScreenContainerColor,
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        DfPullRefresh(
            isRefreshing = state.isRefreshing,
            onRefresh = viewModel::refresh,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .statusBarsPadding(),
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = AppSpacing.xxxl),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.cardGap),
            ) {
                item {
                    DfHubPageHeader(
                        title = "قالب پیام",
                        subtitle = "پیام‌های آماده برای ارسال سریع",
                        sectionLabel = DfHeaderSections.CRM,
                        titleIconRes = DfDecorIcons.FileText,
                        onBack = onBack,
                    )
                }
                item {
                    DfStatusBanner(
                        message = "قالب‌ها از میزکار وب همگام می‌شوند؛ اینجا فقط برای کپی سریع در دسترس‌اند.",
                        tone = DfStatusTone.Info,
                        title = "همگام با Workspace",
                        modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                    )
                }
                state.error?.let { error ->
                    item {
                        DfStatusBanner(
                            message = error,
                            tone = DfStatusTone.Error,
                            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                        )
                    }
                }
                if (state.isLoading) {
                    item {
                        DfCardListSkeleton(
                            count = 4,
                            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                        )
                    }
                } else if (state.templates.isEmpty()) {
                    item {
                        DfEmptyState(
                            title = if (state.error != null) "دریافت قالب‌ها ناموفق بود" else "قالبی یافت نشد",
                            subtitle = if (state.error != null)
                                "اتصال را بررسی کنید و دوباره دریافت کنید."
                            else "قالب‌های پیام از میزکار وب همگام می‌شوند.",
                            variant = if (state.error != null) DfEmptyVariant.Error else DfEmptyVariant.Empty,
                            actionLabel = if (state.error != null) "تلاش مجدد" else null,
                            onAction = if (state.error != null) viewModel::refresh else null,
                            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                        )
                    }
                } else {
                    items(state.templates, key = { it.id }) { template ->
                        TemplateCard(
                            template = template,
                            onCopy = {
                                copyToClipboard(context, template.body)
                                viewModel.onCopied("متن کپی شد")
                            },
                            onAi = {
                                activeTemplate = template
                                editedMessage = template.body
                                previousMessage = null
                                aiError = null
                            },
                            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                        )
                    }
                }
            }
        }
    }
    activeTemplate?.let { template ->
        AlertDialog(
            onDismissRequest = { if (!generating) activeTemplate = null },
            title = { Text(template.title) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                    Row(modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically) {
                        if (previousMessage != null) {
                            IconButton(onClick = {
                                previousMessage?.let { editedMessage = it }
                                previousMessage = null
                            }, enabled = !generating) {
                                Icon(DfIcons.RotateCcw, contentDescription = "بازگردانی متن قبلی",
                                    modifier = Modifier.size(20.dp))
                            }
                        }
                        IconButton(onClick = {
                            val original = editedMessage
                            generating = true
                            aiError = null
                            scope.launch {
                                when (val result = aiViewModel.rewrite(original)) {
                                    is ApiResult.Success -> {
                                        if (activeTemplate?.id == template.id && editedMessage == original) {
                                            previousMessage = original
                                            editedMessage = result.data
                                        } else aiError = "متن تغییر کرده است؛ دوباره تلاش کنید."
                                    }
                                    is ApiResult.Error -> aiError = result.message
                                }
                                generating = false
                            }
                        }, enabled = !generating && editedMessage.isNotBlank()) {
                            if (generating) CircularProgressIndicator(
                                modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            else Icon(DfIcons.Sparkles, contentDescription = "بازنویسی قالب با هوش مصنوعی",
                                modifier = Modifier.size(20.dp))
                        }
                    }
                    aiError?.let { Text(it, color = androidx.compose.material3.MaterialTheme.colorScheme.error) }
                    DfTextField(value = editedMessage, onValueChange = { editedMessage = it },
                        label = "متن پیام", singleLine = false, minLines = 5, enabled = !generating)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    copyToClipboard(context, editedMessage)
                    viewModel.onCopied("متن کپی شد")
                    activeTemplate = null
                }, enabled = !generating && editedMessage.isNotBlank()) { Text("کپی متن") }
            },
            dismissButton = {
                TextButton(onClick = { activeTemplate = null }, enabled = !generating) { Text("بستن") }
            },
        )
    }
}

@Composable
private fun TemplateCard(
    template: MessageTemplateDto,
    onCopy: () -> Unit,
    onAi: () -> Unit,
    modifier: Modifier = Modifier,
) {
    DfCard(
        modifier = modifier.fillMaxWidth(),
        containerColor = DfThemeColors.surface(),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            Text(
                template.title,
                style = AppTypography.cardTitle,
                fontWeight = FontWeight.SemiBold,
                color = DfThemeColors.textPrimary(),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (template.category.isNotBlank()) {
                DfBadge(
                    text = template.category,
                    color = DfThemeColors.surfaceVariant(),
                    textColor = DfThemeColors.textSecondary(),
                )
            }
            Text(
                template.body,
                style = AppTypography.bodyDescription,
                color = DfThemeColors.textSecondary(),
                maxLines = 6,
                overflow = TextOverflow.Ellipsis,
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                IconButton(onClick = onAi, enabled = template.body.isNotBlank()) {
                    Icon(DfIcons.Sparkles, contentDescription = "بازنویسی قالب با هوش مصنوعی",
                        modifier = Modifier.size(20.dp))
                }
            }
            DfSecondaryButton(
                text = "کپی متن",
                onClick = onCopy,
                enabled = template.body.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

private fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("template", text))
}
