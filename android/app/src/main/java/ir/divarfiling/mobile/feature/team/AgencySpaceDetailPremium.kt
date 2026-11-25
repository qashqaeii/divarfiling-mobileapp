package ir.divarfiling.mobile.feature.team

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import ir.divarfiling.mobile.core.design.components.DfMaterialButton as Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfBadge
import ir.divarfiling.mobile.core.design.components.DfListingImage
import ir.divarfiling.mobile.core.design.components.DfSecondaryButton
import ir.divarfiling.mobile.core.design.components.DfDestructiveButton
import ir.divarfiling.mobile.core.network.AgencySpaceItemDto
import ir.divarfiling.mobile.core.network.AgencySpacePropertyPreviewDto

/** Presentation parity with the Django shared-space dossier.
 * Only renders fields supplied by the permission-filtered Django serializer.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AgencySpacePremiumHero(
    item: AgencySpaceItemDto,
    modifier: Modifier = Modifier,
) {
    val property = item.property
    val customer = item.customer
    val isProperty = property != null
    val title = property?.title?.takeIf { it.isNotBlank() }
        ?: customer?.name?.takeIf { it.isNotBlank() }
        ?: "انتشار فضای آژانس"
    val subtitle = property?.priceLabel?.takeIf { it.isNotBlank() }
        ?: customer?.budgetLabel?.takeIf { it.isNotBlank() }
        ?: customer?.financeLabel?.takeIf { it.isNotBlank() }
        ?: ""
    val tint = if (isProperty) DfThemeColors.info() else DfThemeColors.primary()
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = AppShapes.Hero,
        color = DfThemeColors.surface(),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.2f)),
        shadowElevation = 3.dp,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
                .background(Brush.verticalGradient(listOf(tint.copy(alpha = 0.13f),
                    DfThemeColors.surface())))
                .padding(AppSpacing.md),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.md),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                verticalAlignment = Alignment.Top,
            ) {
                if (property != null) {
                    DfListingImage(
                        thumbnailUrl = property.thumbnailUrl,
                        modifier = Modifier.size(82.dp),
                        shape = RoundedCornerShape(AppSpacing.sm),
                        contentDescription = title,
                    )
                } else {
                    AgencySpaceContactAvatar(
                        name = title, avatarUrl = customer?.avatarUrl, size = 64.dp,
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        if (isProperty) "پروندهٔ فایل اشتراکی" else "پروندهٔ مخاطب مشترک",
                        style = AppTypography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = tint,
                    )
                    Text(
                        title, style = AppTypography.sectionTitle,
                        fontWeight = FontWeight.Bold, color = DfThemeColors.textPrimary(),
                        maxLines = 3, overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (subtitle.isNotBlank()) {
                Text(
                    subtitle,
                    style = AppTypography.cardTitle,
                    fontWeight = FontWeight.Bold,
                    color = DfThemeColors.primary(),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            ) {
                AgencySpaceVisibilityBadge(
                    visibility = item.visibility,
                    label = item.visibilityLabel,
                )
                if (item.statusLabel.isNotBlank()) {
                    DfBadge(
                        text = item.statusLabel,
                        color = if (item.canRestore) DfThemeColors.warningContainer()
                        else DfThemeColors.surfaceVariant(),
                        textColor = if (item.canRestore) DfThemeColors.warning()
                        else DfThemeColors.textSecondary(),
                    )
                }
                if (item.isPublisher) {
                    DfBadge(
                        text = "انتشار من",
                        color = DfThemeColors.primaryContainer(),
                        textColor = DfThemeColors.primary(),
                    )
                }
                if (item.alreadyCopied) {
                    DfBadge(
                        text = "در CRM من",
                        color = DfThemeColors.successContainer(),
                        textColor = DfThemeColors.success(),
                    )
                }
            }
            if (!property?.region.isNullOrBlank() || !customer?.region.isNullOrBlank()) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        DfIcons.MapPin, contentDescription = null,
                        tint = DfThemeColors.textSecondary(), modifier = Modifier.size(16.dp),
                    )
                    Text(
                        property?.region?.takeIf { it.isNotBlank() }
                            ?: customer?.region.orEmpty(),
                        style = AppTypography.bodyDescription,
                        color = DfThemeColors.textSecondary(), maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
fun AgencySpacePublicationRecord(
    item: AgencySpaceItemDto,
    modifier: Modifier = Modifier,
) {
    AgencySpaceDetailSection(title = "اطلاعات انتشار و مالکیت", modifier = modifier) {
        AgencySpacePublisherRow(
            name = item.publisher.name,
            roleLabel = item.publisher.roleLabel.ifBlank { "منتشرکننده" },
        )
        if (item.publishedAtDisplay.isNotBlank() && item.updatedAtDisplay.isNotBlank()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            ) {
                AgencySpaceInfoTile(
                    "تاریخ انتشار", item.publishedAtDisplay, DfIcons.Clock,
                    modifier = Modifier.weight(1f), compact = true,
                )
                AgencySpaceInfoTile(
                    "آخرین به‌روزرسانی", item.updatedAtDisplay, DfIcons.Clock,
                    modifier = Modifier.weight(1f), compact = true,
                )
            }
        } else {
            AgencySpaceInfoTile("تاریخ انتشار", item.publishedAtDisplay, DfIcons.Clock)
            AgencySpaceInfoTile("آخرین به‌روزرسانی", item.updatedAtDisplay, DfIcons.Clock)
        }
        if (item.archivedAtDisplay.isNotBlank()) {
            AgencySpaceInfoTile("تاریخ بایگانی", item.archivedAtDisplay, DfIcons.Clock)
        }
        if (item.archivedReasonLabel.isNotBlank()) {
            AgencySpaceInfoTile("علت بایگانی", item.archivedReasonLabel, DfIcons.File)
        }
        // The Django serializer only supplies copy_count to the original publisher.
        item.copyCount?.let {
            AgencySpaceInfoTile("تعداد کپی در تیم",
                DateUtils.toPersianDigits(it.toString()), DfIcons.Sparkles)
        }
        if (item.copyCreatedAtDisplay.isNotBlank() && item.alreadyCopied) {
            AgencySpaceInfoTile("زمان ذخیره در CRM شما",
                item.copyCreatedAtDisplay, DfIcons.Check)
        }
    }
}

@Composable
fun AgencySpaceAccessSummary(
    item: AgencySpaceItemDto,
    modifier: Modifier = Modifier,
) {
    AgencySpaceDetailSection(title = "سطح دسترسی و حریم اطلاعات", modifier = modifier) {
        AgencySpaceVisibilityBadge(
            visibility = item.visibility,
            label = item.visibilityLabel,
        )
        if (item.visibility == "selected_members") {
            item.audienceCount?.let {
                AgencySpaceInfoTile(
                    "اعضای دارای دسترسی",
                    "${DateUtils.toPersianDigits(it.toString())} عضو",
                    DfIcons.Users,
                )
            }
        }
        if (item.customer != null) {
            val level = item.contactShareLevelLabel.ifBlank {
                item.customer.contactShareLevelLabel
            }
            if (level.isNotBlank()) {
                AgencySpaceInfoTile("سطح اشتراک اطلاعات تماس", level, DfIcons.Lock)
            }
            Text(
                if (item.customer.hasPhone || item.customer.phoneAlt.isNotBlank() || item.customer.email.isNotBlank()) {
                    "اطلاعات تماس بر اساس سطح دسترسی تعیین‌شده قابل مشاهده است."
                } else {
                    "شماره و راه‌های تماس در این سطح اشتراک برای شما نمایش داده نمی‌شوند."
                },
                style = AppTypography.labelSmall,
                color = DfThemeColors.textMuted(),
            )
        }
        if (item.note.isNotBlank()) {
            Surface(
                shape = AppShapes.CardSmall,
                color = DfThemeColors.primaryContainer().copy(alpha = 0.32f),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(AppSpacing.sm),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Text(
                        "یادداشت ناشر برای تیم", style = AppTypography.labelSmall,
                        fontWeight = FontWeight.Bold, color = DfThemeColors.primary(),
                    )
                    Text(item.note, style = AppTypography.bodyDescription,
                        color = DfThemeColors.textPrimary())
                }
            }
        }
    }
}

@Composable
fun AgencySpacePersonalCrmStatus(
    item: AgencySpaceItemDto,
    onOpenTarget: (String, Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isProperty = item.property != null
    val originalId = item.property?.id ?: item.customer?.id ?: 0L
    if (!item.alreadyCopied && !item.ownsSourceInCrm) return
    AgencySpaceDetailSection(title = "نسخهٔ شخصی شما", modifier = modifier) {
        Text(
            when {
                item.ownsSourceInCrm -> "شما مالک نسخهٔ اصلی این مورد در CRM شخصی هستید."
                isProperty -> "نسخه‌ای از این فایل در فایل‌های شخصی شما ذخیره شده است."
                else -> "نسخه‌ای از این مخاطب در CRM شخصی شما ذخیره شده است."
            },
            style = AppTypography.bodyDescription,
            color = DfThemeColors.textSecondary(),
        )
        val target = if (item.ownsSourceInCrm) originalId
            else item.copyTargetId ?: 0L
        if (target > 0L) {
            AgencySolidPrimaryButton(
                text = if (isProperty) "باز کردن پروندهٔ شخصی ملک" else "باز کردن مخاطب شخصی",
                onClick = { onOpenTarget(if (isProperty) "property" else "customer", target) },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
fun AgencySpaceDetailManagement(
    item: AgencySpaceItemDto,
    isSubmitting: Boolean,
    onEdit: () -> Unit,
    onUnpublish: () -> Unit,
    onHide: () -> Unit,
    onRestore: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (!item.canEdit && !item.canUnpublish && !item.canModerate && !item.canRestore) return
    AgencySpaceDetailSection(title = "مدیریت انتشار", modifier = modifier) {
        Text(
            "این اقدامات فقط انتشار مشترک را مدیریت می‌کنند؛ اطلاعات CRM شخصی حذف نمی‌شود.",
            style = AppTypography.labelSmall, color = DfThemeColors.textSecondary(),
        )
        if (item.canEdit) {
            AgencySolidPrimaryButton(
                text = "ویرایش انتشار و دسترسی‌ها",
                onClick = onEdit, enabled = !isSubmitting,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (item.canRestore) {
            AgencySolidPrimaryButton(
                text = "بازگردانی به فضای آژانس",
                onClick = onRestore, enabled = !isSubmitting,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (item.canModerate || item.canUnpublish) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            ) {
                if (item.canModerate) {
                    DfSecondaryButton(
                        text = "مخفی‌کردن",
                        onClick = onHide, enabled = !isSubmitting,
                        modifier = Modifier.weight(1f),
                    )
                }
                if (item.canUnpublish) {
                    DfDestructiveButton(
                        text = "لغو انتشار",
                        onClick = onUnpublish, enabled = !isSubmitting,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}


/**
 * Opaque agency CTA: the shared glass primary gradient fades close to white
 * on light wallpaper and made the white label illegible on narrow devices.
 * Keep this local to agency flows to avoid changing Home/Filing visuals.
 */
@Composable
fun AgencySolidPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
) {
    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        modifier = modifier.fillMaxWidth().heightIn(min = 52.dp),
        shape = AppShapes.Button,
        colors = ButtonDefaults.buttonColors(
            containerColor = DfThemeColors.primary(),
            contentColor = Color.White,
            disabledContainerColor = DfThemeColors.surfaceVariant(),
            disabledContentColor = DfThemeColors.textMuted(),
        ),
        contentPadding = PaddingValues(horizontal = AppSpacing.sm, vertical = AppSpacing.xs),
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = Color.White,
                strokeWidth = 2.dp,
            )
        } else {
            Text(
                text = text,
                style = AppTypography.button,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun AgencySpaceCopyActionBar(
    item: AgencySpaceItemDto,
    isSubmitting: Boolean,
    onCopy: () -> Unit,
    onOpenTarget: (String, Long) -> Unit,
) {
    // When a personal CRM record already exists, the dossier's own
    // "نسخهٔ شخصی شما" section provides the link. Avoid a duplicate sticky CTA.
    if (!item.canCopy || item.alreadyCopied || item.ownsSourceInCrm) return
    Surface(
        // Paint the whole navigation inset; only the content moves above the gesture bar.
        modifier = Modifier.fillMaxWidth(),
        color = DfThemeColors.surface(),
        shadowElevation = 9.dp,
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = AppSpacing.md, vertical = AppSpacing.sm),
        ) {
            AgencySolidPrimaryButton(
                text = if (item.property != null) "ذخیره در فایل‌های شخصی" else "ذخیره در مخاطبین من",
                onClick = onCopy,
                enabled = !isSubmitting,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
fun AgencySpaceMapAction(
    property: AgencySpacePropertyPreviewDto,
    modifier: Modifier = Modifier,
) {
    val lat = property.latitude
    val lon = property.longitude
    if (!property.hasMap || lat == null || lon == null ||
        !lat.isFinite() || !lon.isFinite() || lat !in -90.0..90.0 ||
        lon !in -180.0..180.0
    ) return
    val context = LocalContext.current
    DfSecondaryButton(
        text = "نمایش موقعیت ملک روی نقشه",
        onClick = {
            try {
                val uri = Uri.parse("geo:$lat,$lon?q=$lat,$lon")
                context.startActivity(Intent(Intent.ACTION_VIEW, uri))
            } catch (_: ActivityNotFoundException) {
                Toast.makeText(context, "برنامهٔ نقشه روی دستگاه پیدا نشد", Toast.LENGTH_SHORT).show()
            }
        },
        modifier = modifier.fillMaxWidth(),
        compact = true,
    )
}


@Composable
fun AgencySpaceSourceAction(
    property: AgencySpacePropertyPreviewDto,
    modifier: Modifier = Modifier,
) {
    val raw = property.link.trim()
    val uri = runCatching { Uri.parse(raw) }.getOrNull()
    // Never send arbitrary schemes (such as javascript:, file:, content:) to an external app.
    if (uri == null || uri.scheme?.lowercase() !in setOf("http", "https") ||
        uri.host.isNullOrBlank()
    ) return
    val context = LocalContext.current
    DfSecondaryButton(
        text = "مشاهدهٔ آگهی اصلی",
        onClick = {
            try {
                context.startActivity(Intent(Intent.ACTION_VIEW, uri))
            } catch (_: ActivityNotFoundException) {
                Toast.makeText(context, "برنامه‌ای برای بازکردن لینک پیدا نشد", Toast.LENGTH_SHORT).show()
            }
        },
        modifier = modifier.fillMaxWidth(),
        compact = true,
    )
}


/** Calling/email is explicitly user initiated and only uses serializer-supplied fields. */
@Composable
fun AgencySpaceCommunicationActions(
    primaryPhone: String,
    secondaryPhone: String = "",
    email: String = "",
    primaryLabel: String = "تماس",
    secondaryLabel: String = "شمارهٔ دوم",
    modifier: Modifier = Modifier,
) {
    val phone1 = primaryPhone.trim()
    val phone2 = secondaryPhone.trim()
    val mail = email.trim()
    if (phone1.isBlank() && phone2.isBlank() && mail.isBlank()) return
    val context = LocalContext.current
    AgencySpaceDetailSection(title = "ارتباط سریع", modifier = modifier) {
        if (phone1.isNotBlank()) {
            DfSecondaryButton(
                text = primaryLabel,
                onClick = {
                    try {
                        context.startActivity(Intent(Intent.ACTION_DIAL,
                            Uri.fromParts("tel", phone1, null)))
                    } catch (_: ActivityNotFoundException) {
                        Toast.makeText(context, "برنامهٔ تماس در دسترس نیست", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (phone2.isNotBlank()) {
            DfSecondaryButton(
                text = secondaryLabel,
                onClick = {
                    try {
                        context.startActivity(Intent(Intent.ACTION_DIAL,
                            Uri.fromParts("tel", phone2, null)))
                    } catch (_: ActivityNotFoundException) {
                        Toast.makeText(context, "برنامهٔ تماس در دسترس نیست", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (mail.isNotBlank()) {
            DfSecondaryButton(
                text = "ارسال ایمیل",
                onClick = {
                    try {
                        context.startActivity(Intent(Intent.ACTION_SENDTO,
                            Uri.fromParts("mailto", mail, null)))
                    } catch (_: ActivityNotFoundException) {
                        Toast.makeText(context, "برنامهٔ ایمیل در دسترس نیست", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Text(
            "تماس و ایمیل فقط برای اطلاعات مجازِ این سطح اشتراک در دسترس است.",
            style = AppTypography.labelSmall,
            color = DfThemeColors.textMuted(),
        )
    }
}
