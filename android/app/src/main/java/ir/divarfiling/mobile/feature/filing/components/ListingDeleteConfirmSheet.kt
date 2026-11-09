package ir.divarfiling.mobile.feature.filing.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.FormatUtils
import ir.divarfiling.mobile.core.design.components.DfErrorBanner
import ir.divarfiling.mobile.core.design.components.DfModalBottomSheet
import ir.divarfiling.mobile.core.design.components.DfSheetActions
import ir.divarfiling.mobile.core.design.components.DfSheetScaffold
import ir.divarfiling.mobile.core.filing.ListingLocationUtils
import ir.divarfiling.mobile.core.network.ListingDetailDto

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListingDeleteConfirmSheet(
    listing: ListingDetailDto,
    isDeleting: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    errorMessage: String? = null,
) {
    var acknowledged by remember { mutableStateOf(false) }
    val location = remember(listing) {
        ListingLocationUtils.headline(ListingLocationUtils.parts(listing))
            .ifBlank { listing.locationSummary.orEmpty() }
    }
    val priceLabel = remember(listing.price, listing.deposit, listing.rent) {
        when {
            (listing.price ?: 0L) > 0L -> FormatUtils.formatPriceShort(listing.price!!)
            (listing.deposit ?: 0L) > 0L || (listing.rent ?: 0L) > 0L -> buildString {
                listing.deposit?.takeIf { it > 0 }?.let { append("ودیعه ${FormatUtils.formatPriceShort(it)}") }
                listing.rent?.takeIf { it > 0 }?.let {
                    if (isNotBlank()) append(" · ")
                    append("اجاره ${FormatUtils.formatPriceShort(it)}")
                }
            }
            else -> ""
        }
    }

    DfModalBottomSheet(
        onDismissRequest = { if (!isDeleting) onDismiss() },
    ) {
        DfSheetScaffold(
            title = "حذف آگهی",
            subtitle = "این عمل از فایلینگ شما برگشت‌پذیر نیست",
            sectionLabel = "فایلینگ",
            icon = DfIcons.Trash,
            iconContainerColor = DfThemeColors.errorContainer(),
            iconTint = DfThemeColors.error(),
            onClose = if (!isDeleting) onDismiss else null,
            bodyHeightFraction = 0.72f,
            footer = {
                DfSheetActions(
                    primaryText = if (isDeleting) "در حال حذف…" else "حذف قطعی آگهی",
                    onPrimary = onConfirm,
                    primaryEnabled = acknowledged && !isDeleting,
                    isSubmitting = isDeleting,
                    secondaryText = "انصراف",
                    onSecondary = onDismiss,
                    destructive = true,
                )
            },
        ) {
            DeleteTargetCard(
                title = listing.title?.takeIf { it.isNotBlank() } ?: "آگهی بدون عنوان",
                location = location,
                priceLabel = priceLabel,
                token = listing.token,
            )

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
                    FilingSectionTitle(
                        title = "چه اتفاقی می‌افتد؟",
                        subtitle = "قبل از تأیید، پیامدها را مرور کنید",
                    )
                    DeleteConsequenceRow(
                        icon = DfIcons.Trash,
                        title = "حذف از فایلینگ",
                        detail = "آگهی از این فایل و لیست‌های شما برداشته می‌شود.",
                        tone = ConsequenceTone.Danger,
                    )
                    DeleteConsequenceRow(
                        icon = DfIcons.RefreshCw,
                        title = "عدم بازگشت در استخراج بعدی",
                        detail = "در همگام‌سازی‌های بعدی دوباره نمایش داده نمی‌شود.",
                        tone = ConsequenceTone.Warning,
                    )
                    DeleteConsequenceRow(
                        icon = DfIcons.Building,
                        title = "فایل شخصی و CRM حفظ می‌شود",
                        detail = "مخاطب، یادآور و فایل شخصی مرتبط حذف نمی‌شوند.",
                        tone = ConsequenceTone.Safe,
                    )
                }
            }

            DeleteAcknowledgeRow(
                checked = acknowledged,
                enabled = !isDeleting,
                onCheckedChange = { acknowledged = it },
            )

            if (!errorMessage.isNullOrBlank()) {
                DfErrorBanner(errorMessage)
            }
        }
    }
}

@Composable
fun ListingDeleteDangerZone(
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = FilingChrome.shape,
        color = DfThemeColors.errorContainer().copy(alpha = if (DfThemeColors.isDark()) 0.28f else 0.45f),
        border = BorderStroke(1.dp, DfThemeColors.error().copy(alpha = 0.18f)),
        shadowElevation = FilingChrome.elevation,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(DfThemeColors.error().copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = DfIcons.Trash,
                    contentDescription = null,
                    tint = DfThemeColors.error(),
                    modifier = Modifier.size(18.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = "حذف آگهی",
                    style = AppTypography.cardTitle,
                    fontWeight = FontWeight.Bold,
                    color = DfThemeColors.error(),
                )
                Text(
                    text = "آگهی از فایلینگ حذف می‌شود؛ با تأیید نهایی",
                    style = AppTypography.meta,
                    color = DfThemeColors.textMuted(),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Surface(
                onClick = onDelete,
                shape = FilingChrome.shapeSmall,
                color = DfThemeColors.error().copy(alpha = 0.12f),
                border = BorderStroke(1.dp, DfThemeColors.error().copy(alpha = 0.22f)),
            ) {
                Text(
                    text = "حذف",
                    style = AppTypography.meta,
                    fontWeight = FontWeight.Bold,
                    color = DfThemeColors.error(),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                )
            }
        }
    }
}

@Composable
private fun DeleteTargetCard(
    title: String,
    location: String,
    priceLabel: String,
    token: String,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = FilingChrome.shape,
        color = DfThemeColors.errorContainer().copy(alpha = if (DfThemeColors.isDark()) 0.22f else 0.40f),
        border = BorderStroke(1.dp, DfThemeColors.error().copy(alpha = 0.16f)),
        shadowElevation = FilingChrome.elevation,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(DfThemeColors.error().copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = DfIcons.File,
                    contentDescription = null,
                    tint = DfThemeColors.error(),
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = title,
                    style = AppTypography.cardTitle,
                    fontWeight = FontWeight.Bold,
                    color = DfThemeColors.textPrimary(),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (location.isNotBlank()) {
                    Text(
                        text = location,
                        style = AppTypography.meta,
                        color = DfThemeColors.textSecondary(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (priceLabel.isNotBlank()) {
                        Text(
                            text = priceLabel,
                            style = AppTypography.meta,
                            fontWeight = FontWeight.SemiBold,
                            color = DfThemeColors.textPrimary(),
                            maxLines = 1,
                        )
                    }
                    Text(
                        text = "کد ${token.take(10)}",
                        style = AppTypography.meta,
                        color = DfThemeColors.textMuted(),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

private enum class ConsequenceTone { Danger, Warning, Safe }

@Composable
private fun DeleteConsequenceRow(
    icon: ImageVector,
    title: String,
    detail: String,
    tone: ConsequenceTone,
) {
    val accent = when (tone) {
        ConsequenceTone.Danger -> DfThemeColors.error()
        ConsequenceTone.Warning -> DfThemeColors.warning()
        ConsequenceTone.Safe -> DfThemeColors.success()
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(15.dp),
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = AppTypography.meta,
                fontWeight = FontWeight.Bold,
                color = DfThemeColors.textPrimary(),
            )
            Text(
                text = detail,
                style = AppTypography.meta,
                color = DfThemeColors.textMuted(),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DeleteAcknowledgeRow(
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Surface(
        onClick = { if (enabled) onCheckedChange(!checked) },
        enabled = enabled,
        modifier = Modifier.fillMaxWidth(),
        shape = FilingChrome.shape,
        color = if (checked) {
            DfThemeColors.error().copy(alpha = 0.08f)
        } else {
            FilingChrome.surface()
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (checked) {
                DfThemeColors.error().copy(alpha = 0.28f)
            } else {
                DfThemeColors.outlineSubtle().copy(alpha = 0.55f)
            },
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(
                        if (checked) DfThemeColors.error() else DfThemeColors.outlineSubtle().copy(alpha = 0.35f),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (checked) {
                    Icon(
                        imageVector = DfIcons.Check,
                        contentDescription = null,
                        tint = androidx.compose.ui.graphics.Color.White,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
            Text(
                text = "متوجه شدم؛ می‌خواهم این آگهی را از فایلینگ حذف کنم.",
                style = AppTypography.bodyDescription,
                fontWeight = FontWeight.SemiBold,
                color = DfThemeColors.textPrimary(),
                modifier = Modifier.weight(1f),
            )
        }
    }
}
