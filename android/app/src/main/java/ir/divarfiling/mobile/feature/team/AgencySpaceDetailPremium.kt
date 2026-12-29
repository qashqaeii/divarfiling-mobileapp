package ir.divarfiling.mobile.feature.team

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.material3.HorizontalDivider
import ir.divarfiling.mobile.core.image.ImageUrlFormatter
import ir.divarfiling.mobile.core.design.components.DfFullscreenImageViewer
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
import ir.divarfiling.mobile.core.design.components.DfMaterialButton as Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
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
    val title = property?.title?.takeIf { it.isNotBlank() }
        ?: customer?.name?.takeIf { it.isNotBlank() } ?: "انتشار فضای آژانس"
    val category = if (property != null) listOf(property.dealMode, property.propertyType)
        else listOf(customer?.customerType.orEmpty(), customer?.propertyType.orEmpty())
    val region = property?.region.orEmpty().ifBlank { customer?.region.orEmpty().ifBlank { customer?.areasDisplay.orEmpty() } }
    val extraPrices = property?.priceRows ?: customer?.budgetRows.orEmpty()
    val summaryPrice = property?.priceLabel.orEmpty().ifBlank {
        customer?.budgetLabel.orEmpty().ifBlank { customer?.financeLabel.orEmpty() }
    }
    val firstPrice = extraPrices.firstOrNull { it.value.isNotBlank() }
    val price = summaryPrice.ifBlank { firstPrice?.value.orEmpty() }
    Column(modifier.fillMaxWidth().padding(vertical = AppSpacing.xs),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
        Row(verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
            if (customer != null) AgencySpaceContactAvatar(name = title, avatarUrl = customer.avatarUrl, size = 42.dp)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                val kind = category.filter { it.isNotBlank() }.distinct().joinToString(" · ")
                if (kind.isNotBlank()) Text(kind, style = AppTypography.labelLarge, color = DfThemeColors.textSecondary())
                Text(title, style = AppTypography.sectionTitle, fontWeight = FontWeight.Bold, color = DfThemeColors.textPrimary())
                if (region.isNotBlank()) Text(region, style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary())
            }
        }
        val statuses = listOf(item.statusLabel, item.visibilityLabel, property?.transactionStatus.orEmpty(),
            customer?.status.orEmpty(), if (item.isPublisher) "انتشار من" else "",
            if (item.alreadyCopied) "ذخیره شده" else "").filter { it.isNotBlank() }.distinct()
        if (statuses.isNotEmpty()) Text(statuses.joinToString(" · "), style = AppTypography.labelLarge,
            color = if (item.canRestore) DfThemeColors.warning() else DfThemeColors.textSecondary())
        if (price.isNotBlank()) {
            Text(if (summaryPrice.isBlank() && !firstPrice?.label.isNullOrBlank()) firstPrice!!.label
                else if (property != null) "قیمت" else "بودجه", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
            Text(price, style = AppTypography.sectionTitle, fontWeight = FontWeight.Bold, color = DfThemeColors.textPrimary())
        }
        extraPrices.filter { it.value.isNotBlank() && (it.value != price ||
                (summaryPrice.isNotBlank() && it.label.isNotBlank()) || it.label != firstPrice?.label) }
            .distinctBy { it.label to it.value }.forEach {
            Text(listOf(it.label, it.value).filter { part -> part.isNotBlank() }.joinToString(" · "),
                style = AppTypography.bodyDescription, color = DfThemeColors.textPrimary())
        }
        property?.pricePerMeterLabel?.takeIf { it.isNotBlank() }?.let {
            Text("قیمت هر متر · $it", style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary())
        }
        listOf(customer?.rentDepositLabel.orEmpty(), customer?.financeLabel.orEmpty())
            .filter { it.isNotBlank() && it != price && extraPrices.none { row -> row.value == it } }
            .distinct().forEach { Text(it, style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary()) }
    }
}

/** Only serializer-provided facts, including valid zero values. */
internal fun agencySpacePropertyCoreFacts(property: AgencySpacePropertyPreviewDto): List<Pair<String, String>> =
    listOf("متراژ" to property.areaLabel, "خواب" to property.rooms,
        "طبقه" to property.floor?.let { DateUtils.toPersianDigits(it.toString()) }.orEmpty(),
        "سال ساخت" to property.buildYear?.let { DateUtils.toPersianDigits(it.toString()) }.orEmpty())
        .filter { it.second.isNotBlank() }

@Composable
internal fun AgencySpaceCoreFacts(facts: List<Pair<String, String>>, modifier: Modifier = Modifier) {
    if (facts.isEmpty()) return
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val columns = if (maxWidth < 300.dp || LocalDensity.current.fontScale > 1.3f) 2 else 4
        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
            facts.chunked(columns).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                    row.forEach { (label, value) ->
                        Column(Modifier.weight(1f).padding(vertical = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(value, style = AppTypography.labelLarge, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                            Text(label, style = AppTypography.labelSmall, color = DfThemeColors.textSecondary(), textAlign = TextAlign.Center)
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun AgencySpaceCompactGallery(images: List<String>, modifier: Modifier = Modifier) {
    val urls = remember(images) { images.mapNotNull { ImageUrlFormatter.normalize(it) }.distinct() }
    if (urls.isEmpty()) return
    var selected by remember(urls) { mutableIntStateOf(-1) }
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        urls.take(3).forEachIndexed { index, url ->
            Box(Modifier.weight(1f).height(96.dp).clip(AppShapes.CardSmall)
                .clickable(role = Role.Button, onClickLabel = "نمایش تصویر ملک") { selected = index }) {
                DfListingImage(thumbnailUrl = url, modifier = Modifier.matchParentSize(),
                    contentDescription = "تصویر ملک ${DateUtils.toPersianDigits((index + 1).toString())}")
                if (index == 2 && urls.size > 3) {
                    Surface(modifier = Modifier.align(Alignment.BottomEnd), color = DfThemeColors.surface()) {
                        Text("+${DateUtils.toPersianDigits((urls.size - 3).toString())}",
                            modifier = Modifier.padding(6.dp), style = AppTypography.labelLarge)
                    }
                }
            }
        }
    }
    if (selected in urls.indices) {
        DfFullscreenImageViewer(
            urls = urls,
            initialIndex = selected,
            onDismiss = { selected = -1 },
        )
    }
}

@Composable
internal fun AgencySpaceDetailLink(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth()) {
        HorizontalDivider(color = DfThemeColors.outlineSubtle())
        Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = AppSpacing.xs), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
            Icon(icon, null, tint = DfThemeColors.textSecondary(), modifier = Modifier.size(20.dp))
            Text(title, Modifier.weight(1f), style = AppTypography.labelLarge, color = DfThemeColors.textPrimary())
            Icon(DfIcons.ChevronLeft, null, tint = DfThemeColors.textSecondary(), modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
fun AgencySpacePublicationRecord(
    item: AgencySpaceItemDto,
    modifier: Modifier = Modifier,
) {
    AgencySpaceDetailSection(title = "", modifier = modifier) {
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
            AgencySpaceInfoTile("زمان ذخیره در پرونده‌های شما",
                item.copyCreatedAtDisplay, DfIcons.Check)
        }
    }
}

@Composable
fun AgencySpaceAccessSummary(
    item: AgencySpaceItemDto,
    modifier: Modifier = Modifier,
) {
    AgencySpaceDetailSection(title = "", modifier = modifier) {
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
            Text("یادداشت ناشر برای تیم", style = AppTypography.labelSmall,
                fontWeight = FontWeight.Bold, color = DfThemeColors.textSecondary())
            Text(item.note, style = AppTypography.bodyDescription, color = DfThemeColors.textPrimary())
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
                item.ownsSourceInCrm -> "شما مالک نسخهٔ اصلی این مورد در پرونده‌های شخصی هستید."
                isProperty -> "نسخه‌ای از این فایل در املاک من ذخیره شده است."
                else -> "نسخه‌ای از این مخاطب در پرونده‌های شخصی شما ذخیره شده است."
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
    AgencySpaceDetailSection(title = "", modifier = modifier) {
        Text(
            "این اقدامات فقط انتشار مشترک را مدیریت می‌کنند؛ اطلاعات پرونده‌های شخصی حذف نمی‌شود.",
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
        contentPadding = PaddingValues(horizontal = AppSpacing.sm, vertical = AppSpacing.xs),
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = DfThemeColors.textSecondary(),
                strokeWidth = 2.dp,
            )
        } else {
            Text(
                text = text,
                style = AppTypography.button,
                fontWeight = FontWeight.SemiBold,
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
        shadowElevation = 0.dp,
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = AppSpacing.md, vertical = AppSpacing.sm),
        ) {
            AgencySolidPrimaryButton(
                text = if (item.property != null) "ذخیره در املاک من" else "ذخیره در مخاطبین من",
                onClick = onCopy,
                enabled = !isSubmitting,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

internal fun agencySpaceHasMap(property: AgencySpacePropertyPreviewDto): Boolean {
    val lat = property.latitude
    val lon = property.longitude
    return property.hasMap && lat != null && lon != null &&
        lat.isFinite() && lon.isFinite() && lat in -90.0..90.0 && lon in -180.0..180.0
}

internal data class AgencySpaceContactAction(val value: String, val label: String, val scheme: String)

internal fun agencySpaceContactActions(item: AgencySpaceItemDto): List<AgencySpaceContactAction> =
    (item.property?.let { listOf(AgencySpaceContactAction(it.phone, "تماس مالک", "tel"),
        AgencySpaceContactAction(it.tenantPhone, "تماس مستأجر", "tel")) }
        ?: item.customer?.let { listOf(AgencySpaceContactAction(it.phone, "تماس", "tel"),
            AgencySpaceContactAction(it.phoneAlt, "شماره دوم", "tel"),
            AgencySpaceContactAction(it.email, "ایمیل", "mailto")) }.orEmpty())
        .filter { it.value.isNotBlank() }

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun AgencySpaceQuickActions(item: AgencySpaceItemDto, isSubmitting: Boolean,
    onCollaboration: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val property = item.property
    val uri = property?.link?.trim()?.let { runCatching { Uri.parse(it) }.getOrNull() }
        ?.takeIf { it.scheme?.lowercase() in setOf("http", "https") && !it.host.isNullOrBlank() }
    val map = property?.takeIf(::agencySpaceHasMap)
    val contacts = agencySpaceContactActions(item)
    if (uri == null && map == null && contacts.isEmpty() && !item.canRequestCollaboration) return
    fun launch(intent: Intent) {
        try { context.startActivity(intent) }
        catch (_: ActivityNotFoundException) {
            Toast.makeText(context, "برنامه مناسب در دسترس نیست", Toast.LENGTH_SHORT).show()
        }
    }
    Column(modifier.fillMaxWidth()) {
        HorizontalDivider(color = DfThemeColors.outlineSubtle())
        FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly,
            verticalArrangement = Arrangement.spacedBy(4.dp), maxItemsInEachRow = 4) {
            contacts.forEach { action ->
                AgencySpaceQuickAction(action.label, if (action.scheme == "tel") DfIcons.Phone else DfIcons.MessageCircle) {
                    launch(Intent(if (action.scheme == "tel") Intent.ACTION_DIAL else Intent.ACTION_SENDTO,
                        Uri.fromParts(action.scheme, action.value.trim(), null)))
                }
            }
            if (map != null) AgencySpaceQuickAction("نقشه", DfIcons.MapPin) {
                launch(Intent(Intent.ACTION_VIEW, Uri.parse("geo:${map.latitude},${map.longitude}?q=${map.latitude},${map.longitude}")))
            }
            if (item.canRequestCollaboration) AgencySpaceQuickAction("همکاری", DfIcons.Handshake, !isSubmitting, onCollaboration)
            if (uri != null) AgencySpaceQuickAction("آگهی اصلی", DfIcons.ExternalLink) {
                launch(Intent(Intent.ACTION_VIEW, uri))
            }
        }
        HorizontalDivider(color = DfThemeColors.outlineSubtle())
    }
}

@Composable
private fun AgencySpaceQuickAction(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector,
    enabled: Boolean = true, onClick: () -> Unit) {
    val tint = if (enabled) DfThemeColors.textPrimary() else DfThemeColors.textMuted()
    Column(Modifier.widthIn(min = 64.dp).heightIn(min = 48.dp)
        .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
        .padding(horizontal = 4.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(22.dp))
        Text(label, style = AppTypography.labelSmall, color = tint, textAlign = TextAlign.Center)
    }
}
