package ir.divarfiling.mobile.core.design.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import ir.divarfiling.mobile.core.design.components.DfMaterialButton as Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.CircularProgressIndicator
import ir.divarfiling.mobile.core.design.components.DfMaterialOutlinedButton as OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.hilt.navigation.compose.hiltViewModel
import kotlinx.coroutines.launch
import ir.divarfiling.mobile.data.repository.ApiResult
import ir.divarfiling.mobile.feature.ai.message.ShareCopyAiViewModel
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.DossierShareKind
import ir.divarfiling.mobile.core.design.DossierShareOptions

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DossierShareSheet(
    previewText: String,
    kind: DossierShareKind,
    note: String,
    includeDivarLink: Boolean,
    publicShareUrl: String? = null,
    publicShareViewCount: Int = 0,
    includePublicPageLink: Boolean = true,
    onIncludePublicPageLinkChange: ((Boolean) -> Unit)? = null,
    includeAddress: Boolean,
    includeInternalNotes: Boolean,
    includeAmenities: Boolean,
    onNoteChange: (String) -> Unit,
    onIncludeDivarLinkChange: (Boolean) -> Unit,
    onIncludeAddressChange: (Boolean) -> Unit,
    onIncludeInternalNotesChange: (Boolean) -> Unit,
    onIncludeAmenitiesChange: (Boolean) -> Unit,
    onShare: (String) -> Unit,
    onWhatsApp: (String) -> Unit,
    onBale: ((String) -> Unit)? = null,
    onTelegram: ((String) -> Unit)? = null,
    onSms: ((String) -> Unit)? = null,
    onCopy: (String) -> Unit,
    onCopyPublicLink: (() -> Unit)? = null,
    onOpenPublicPreview: (() -> Unit)? = null,
    onManagePublicShare: (() -> Unit)? = null,
    onSendToContact: (() -> Unit)? = null,
    onDismiss: () -> Unit,
    aiViewModel: ShareCopyAiViewModel = hiltViewModel(),
) {
    var editedText by remember { mutableStateOf(previewText) }
    var previousText by remember { mutableStateOf<String?>(null) }
    var aiLoading by remember { mutableStateOf(false) }
    var aiError by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(previewText) {
        editedText = previewText
        previousText = null
        aiError = null
    }
    val subtitle = when (kind) {
        DossierShareKind.FILING -> "انتخاب مسیر ارسال، پیش‌نمایش و تنظیم محتوای پیام"
        DossierShareKind.PERSONAL -> "ارسال ملک به مشتری با کنترل اطلاعات قابل‌نمایش"
    }

    DfSheetScaffold(
        title = "اشتراک با مشتری",
        subtitle = subtitle,
        headerAction = { DfContextHelp("ارسال پیام", listOf(
            "پیش‌نمایش" to "متن پیام را قبل از انتخاب پیام‌رسان بررسی کنید.",
            "اطلاعات قابل ارسال" to "از تنظیمات پیام برای انتخاب جزئیات و لینک‌ها استفاده کنید. آدرس دقیق و یادداشت داخلی ممکن است خصوصی باشند.",
            "ارسال" to "کانال مورد نظر را انتخاب کنید و ارسال را در برنامه مقصد تکمیل کنید."
        )) },
        sectionLabel = if (kind == DossierShareKind.PERSONAL) "املاک من" else "فایلینگ",
        icon = DfIcons.Share2,
        iconContainerColor = DfThemeColors.infoContainer(),
        iconTint = DfThemeColors.info(),
        onClose = onDismiss,
        bodyHeightFraction = 0.82f,
        footer = {
            DossierShareFooter(
                onSystemShare = { onShare(editedText) },
                onCopy = { onCopy(editedText) },
            )
        },
    ) {
        DfSheetSection(
            title = "ارسال سریع",
            subtitle = "کانال دلخواه را انتخاب کنید؛ هر گزینه پیام را همان‌جا آماده می‌کند.",
        ) {
            DossierWhatsAppAction(onClick = { onWhatsApp(editedText) })

            val channels = buildList {
                onBale?.let { add(DossierShareChannel("بله", "ارسال در پیام‌رسان بله", DfIcons.MessageCircle, { it(editedText) })) }
                onTelegram?.let { add(DossierShareChannel("تلگرام", "ارسال در تلگرام", DfIcons.Send, { it(editedText) })) }
                onSms?.let { add(DossierShareChannel("پیامک", "ارسال از طریق SMS", DfIcons.Smartphone, { it(editedText) })) }
                onSendToContact?.let {
                    add(DossierShareChannel("مخاطب CRM", "ارسال و ثبت در پرونده", DfIcons.UserPlus, it))
                }
            }
            if (channels.isNotEmpty()) {
                channels.chunked(2).forEach { rowChannels ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                    ) {
                        rowChannels.forEach { channel ->
                            DossierShareChannelCard(
                                channel = channel,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
            Text(
                text = "پیش از ارسال، متن پیام و اطلاعات قابل‌نمایش را بررسی کنید.",
                style = AppTypography.labelSmall,
                color = DfThemeColors.textMuted(),
            )
        }

        DfSheetSection(
            title = "پیش‌نمایش پیام",
            subtitle = "همان متنی که برای مشتری ارسال می‌شود",
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically) {
                if (previousText != null) {
                    IconButton(onClick = {
                        previousText?.let { editedText = it }
                        previousText = null
                    }, enabled = !aiLoading) {
                        Icon(DfIcons.RotateCcw, contentDescription = "بازگردانی متن قبلی",
                            modifier = Modifier.size(20.dp))
                    }
                }
                IconButton(onClick = {
                    val original = editedText
                    aiLoading = true
                    aiError = null
                    scope.launch {
                        when (val result = aiViewModel.rewrite(original)) {
                            is ApiResult.Success -> {
                                if (editedText == original) {
                                    previousText = original
                                    editedText = result.data
                                } else aiError = "متن در حین تولید تغییر کرد؛ دوباره تلاش کنید."
                            }
                            is ApiResult.Error -> aiError = result.message
                        }
                        aiLoading = false
                    }
                }, enabled = !aiLoading && editedText.isNotBlank()) {
                    if (aiLoading) CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    else Icon(DfIcons.Sparkles, contentDescription = "بازنویسی متن با هوش مصنوعی",
                        tint = DfThemeColors.primary(), modifier = Modifier.size(20.dp))
                }
            }
            aiError?.let { Text(it, style = AppTypography.labelSmall, color = DfThemeColors.error()) }
            DfTextField(
                value = editedText,
                onValueChange = { editedText = it },
                label = "متن پیام",
                singleLine = false,
                minLines = 5,
                enabled = !aiLoading,
            )
        }

        DfSheetSection(
            title = "تنظیمات پیام",
            subtitle = "محتوا و لینک‌های قابل نمایش برای مشتری",
        ) {
            if (!publicShareUrl.isNullOrBlank()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = AppShapes.CardSmall,
                    color = DfThemeColors.info().copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, DfThemeColors.info().copy(alpha = 0.2f)),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            "صفحه اختصاصی مشتری",
                            style = AppTypography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            "مشتری بدون نیاز به اپ، جزئیات و عکس‌ها را در مرورگر می‌بیند.",
                            style = AppTypography.labelSmall,
                            color = DfThemeColors.textSecondary(),
                        )
                        Text(
                            publicShareUrl,
                            style = AppTypography.labelSmall,
                            color = DfThemeColors.textMuted(),
                        )
                        if (publicShareViewCount > 0) {
                            Text(
                                "$publicShareViewCount بازدید",
                                style = AppTypography.labelSmall,
                                color = DfThemeColors.textMuted(),
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            onCopyPublicLink?.let { copyLink ->
                                DfGlassButton(
                                    text = "کپی لینک",
                                    onClick = copyLink,
                                    icon = DfIcons.Copy,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            onOpenPublicPreview?.let { openPreview ->
                                DfGlassButton(
                                    text = "پیش‌نمایش",
                                    onClick = openPreview,
                                    icon = DfIcons.ExternalLink,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                        onManagePublicShare?.let { managePublicShare ->
                            DfGlassButton(
                                text = "تنظیمات صفحه عمومی",
                                onClick = managePublicShare,
                                icon = DfIcons.Settings,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
                onIncludePublicPageLinkChange?.let { onChange ->
                    ShareToggleRow(
                        title = "لینک صفحه عمومی در پیام",
                        subtitle = "صفحه حرفه‌ای با اطلاعات شما برای مشتری",
                        checked = includePublicPageLink,
                        onCheckedChange = onChange,
                    )
                }
            }

            if (publicShareUrl.isNullOrBlank()) {
                onManagePublicShare?.let { managePublicShare ->
                    DfGlassButton(
                        text = "ساخت لینک عمومی",
                        onClick = managePublicShare,
                        icon = DfIcons.Plus,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            DfTextField(
                value = note,
                onValueChange = onNoteChange,
                label = "یادداشت شخصی (اختیاری)",
                placeholder = "مثلاً: مناسب خانواده، طبقه میانی، بازدید با هماهنگی",
                singleLine = false,
                minLines = 2,
            )

            ShareToggleRow(
                title = "امکانات ملک",
                subtitle = "پارکینگ، انباری و ویژگی‌های کلیدی",
                checked = includeAmenities,
                onCheckedChange = onIncludeAmenitiesChange,
            )

            if (kind == DossierShareKind.FILING) {
                ShareToggleRow(
                    title = "لینک دیوار",
                    subtitle = "افزودن لینک آگهی به انتهای پیام",
                    checked = includeDivarLink,
                    onCheckedChange = onIncludeDivarLinkChange,
                )
            }

            if (kind == DossierShareKind.PERSONAL) {
                ShareToggleRow(
                    title = "آدرس دقیق",
                    subtitle = "نمایش آدرس کامل در پیام",
                    checked = includeAddress,
                    onCheckedChange = onIncludeAddressChange,
                )
                ShareToggleRow(
                    title = "یادداشت داخلی",
                    subtitle = "حاوی اطلاعات خصوصی پرونده؛ فقط با رضایت مالک ارسال کنید",
                    checked = includeInternalNotes,
                    onCheckedChange = onIncludeInternalNotesChange,
                )
                if (includeInternalNotes || includeAddress) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = AppShapes.CardSmall,
                        color = DfThemeColors.warning().copy(alpha = 0.09f),
                        border = BorderStroke(1.dp, DfThemeColors.warning().copy(alpha = 0.28f)),
                    ) {
                        Text(
                            text = "توجه: آدرس دقیق یا یادداشت داخلی در پیام ارسالی قابل مشاهده خواهد بود. پیش‌نمایش را قبل از ارسال بررسی کنید.",
                            modifier = Modifier.padding(12.dp),
                            style = AppTypography.labelSmall,
                            color = DfThemeColors.textPrimary(),
                        )
                    }
                }
                ShareToggleRow(
                    title = "لینک آگهی",
                    subtitle = "اگر لینک دیوار ثبت شده باشد",
                    checked = includeDivarLink,
                    onCheckedChange = onIncludeDivarLinkChange,
                )
            }
        }


    }
}

@Composable
fun ShareToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = AppShapes.CardSmall,
        color = DfThemeColors.surfaceVariant().copy(alpha = 0.35f),
        border = BorderStroke(
            1.dp,
            DfThemeColors.outlineSubtle().copy(
                alpha = if (DfThemeColors.isDark()) 0.45f else 0.6f,
            ),
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = AppTypography.labelLarge, fontWeight = FontWeight.SemiBold)
                Text(subtitle, style = AppTypography.meta, color = DfThemeColors.textMuted())
            }
            Switch(checked = checked, onCheckedChange = onCheckedChange, enabled = enabled)
        }
    }
}

private data class DossierShareChannel(
    val title: String,
    val detail: String,
    val icon: ImageVector,
    val onClick: () -> Unit,
)

/** The main send route stays prominent. Every tile executes its existing action directly. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DossierWhatsAppAction(onClick: () -> Unit) {
    val accent = DfThemeColors.success()
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().heightIn(min = 82.dp),
        shape = AppShapes.CardSmall,
        color = DfThemeColors.successContainer().copy(alpha = 0.52f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.28f)),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(AppSpacing.sm),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = AppShapes.IconContainer,
                color = accent.copy(alpha = 0.12f),
            ) {
                Box(modifier = Modifier.size(46.dp), contentAlignment = Alignment.Center) {
                    Icon(
                        DfIcons.MessageCircle,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(23.dp),
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "ارسال با واتساپ",
                    style = AppTypography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = DfThemeColors.textPrimary(),
                )
                Text(
                    text = "انتقال مستقیم پیام آماده به واتساپ",
                    style = AppTypography.labelSmall,
                    color = DfThemeColors.textSecondary(),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                DfIcons.ChevronLeft,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

/** Compact two-column channel cards replace the oversized glass text buttons. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DossierShareChannelCard(
    channel: DossierShareChannel,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = channel.onClick,
        modifier = modifier.heightIn(min = 112.dp),
        shape = AppShapes.CardSmall,
        color = DfThemeColors.surface(),
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(AppSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        ) {
            Surface(
                shape = AppShapes.IconContainer,
                color = DfThemeColors.primaryContainer().copy(alpha = 0.6f),
            ) {
                Box(modifier = Modifier.size(38.dp), contentAlignment = Alignment.Center) {
                    Icon(
                        channel.icon,
                        contentDescription = null,
                        tint = DfThemeColors.primary(),
                        modifier = Modifier.size(19.dp),
                    )
                }
            }
            Text(
                text = channel.title,
                style = AppTypography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = DfThemeColors.textPrimary(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = channel.detail,
                style = AppTypography.labelSmall,
                color = DfThemeColors.textSecondary(),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** Sticky utility actions; no repeated WhatsApp CTA and no washed-out gradient text. */
@Composable
private fun DossierShareFooter(onSystemShare: () -> Unit, onCopy: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
    ) {
        Button(
            onClick = onSystemShare,
            modifier = Modifier.weight(1f).heightIn(min = 52.dp),
            shape = AppShapes.Button,
            contentPadding = PaddingValues(horizontal = AppSpacing.sm),
        ) {
            Text(
                "اشتراک سیستم",
                style = AppTypography.labelLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
        }
        OutlinedButton(
            onClick = onCopy,
            modifier = Modifier.weight(0.8f).heightIn(min = 52.dp),
            shape = AppShapes.Button,
            border = BorderStroke(1.dp, DfThemeColors.primary().copy(alpha = 0.32f)),
            contentPadding = PaddingValues(horizontal = AppSpacing.xs),
        ) {
            Icon(DfIcons.Copy, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.size(5.dp))
            Text(
                "کپی پیام",
                style = AppTypography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = DfThemeColors.primary(),
                maxLines = 1,
            )
        }
    }
}
