package ir.divarfiling.mobile.feature.crm.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.R
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfColors
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.FormatUtils
import ir.divarfiling.mobile.core.design.components.AppAvatarSize
import ir.divarfiling.mobile.core.design.components.AppContactAvatar
import ir.divarfiling.mobile.core.design.components.DfGlassIconButton
import ir.divarfiling.mobile.core.design.components.DfMoreAction
import ir.divarfiling.mobile.core.design.components.DfMoreActionsSheet
import ir.divarfiling.mobile.core.design.components.DfStatusTone
import ir.divarfiling.mobile.core.design.components.colors
import ir.divarfiling.mobile.core.design.components.defaultIcon
import ir.divarfiling.mobile.core.network.ContactDto
import ir.divarfiling.mobile.core.network.CustomerDocumentDto
import ir.divarfiling.mobile.core.network.DealDto
import ir.divarfiling.mobile.core.network.LinkedListingDto
import ir.divarfiling.mobile.core.network.ReminderDto
import ir.divarfiling.mobile.feature.crm.ContactTypeVisuals
import ir.divarfiling.mobile.feature.crm.CrmConstants
import ir.divarfiling.mobile.feature.crm.CrmTypeProfiles
import ir.divarfiling.mobile.feature.filing.components.FilingChrome
import kotlin.math.absoluteValue

data class ContactQuickActionItem(
    val label: String,
    val tint: Color,
    val icon: ImageVector? = null,
    @DrawableRes val iconRes: Int? = null,
    val onClick: () -> Unit,
)

private fun Modifier.contactDetailGutter(): Modifier =
    fillMaxWidth().padding(horizontal = AppSpacing.screenHorizontal)

@Composable
fun ContactDetailHero(
    contact: ContactDto,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier,
    showEdit: Boolean = true,
    visibleActions: List<ContactQuickActionItem> = emptyList(),
    moreActions: List<ContactQuickActionItem> = emptyList(),
) {
    val typeVisual = ContactTypeVisuals.visualFor(contact.customerType)
    val statusText = contact.displayStatus?.takeIf { it.isNotBlank() }
        ?: contact.status.orEmpty()
    val statusStyle = contactStatusColors(statusText)
    val followUpLabel = contact.nextFollowUpAt?.let { next ->
        DateUtils.formatRelativeTimeUntil(next)
            ?: DateUtils.formatJalaliDateTime(next)
            ?: DateUtils.formatJalaliDate(next)
    }?.let { "پیگیری $it" }
    val archived = contact.isArchived
    var showMore by remember { mutableStateOf(false) }
    val washTop = typeVisual.accent.copy(alpha = if (DfThemeColors.isDark()) 0.24f else 0.16f)
    val washMid = typeVisual.container.copy(alpha = if (DfThemeColors.isDark()) 0.30f else 0.58f)
    val typeLabel = contact.customerType?.takeIf { it.isNotBlank() }

    Surface(
        modifier = modifier.contactDetailGutter(),
        shape = FilingChrome.shape,
        color = FilingChrome.surface(),
        shadowElevation = 0.dp,
        border = BorderStroke(0.7.dp, DfThemeColors.outlineSubtle().copy(alpha = 0.65f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
        ) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .fillMaxHeight()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                typeVisual.accent.copy(alpha = 0.90f),
                                typeVisual.accent.copy(alpha = 0.20f),
                            ),
                        ),
                    ),
            )
            Box(modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    washTop,
                                    washMid,
                                    FilingChrome.surface().copy(alpha = 0f),
                                ),
                            ),
                        ),
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(top = 18.dp, start = 18.dp)
                        .size(84.dp)
                        .clip(CircleShape)
                        .background(typeVisual.accent.copy(alpha = 0.07f)),
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 8.dp, end = 8.dp)
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(typeVisual.accent.copy(alpha = 0.06f)),
                )
                Icon(
                    imageVector = typeVisual.icon,
                    contentDescription = null,
                    tint = typeVisual.accent.copy(alpha = 0.10f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 26.dp, end = 26.dp)
                        .size(48.dp),
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        DfGlassIconButton(
                            icon = DfIcons.ChevronLeft,
                            contentDescription = "بازگشت",
                            onClick = onBack,
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (archived) {
                                ContactSoftBadge(
                                    text = "بایگانی",
                                    color = DfThemeColors.textSecondary(),
                                    background = DfThemeColors.surface().copy(alpha = 0.78f),
                                )
                            }
                            if (statusText.isNotBlank()) {
                                ContactSoftBadge(
                                    text = statusText,
                                    color = statusStyle.second,
                                    background = DfThemeColors.surface().copy(alpha = 0.82f),
                                    showDot = true,
                                    dotColor = statusStyle.first,
                                )
                            }
                            if (showEdit) {
                                DfGlassIconButton(
                                    icon = DfIcons.Pencil,
                                    contentDescription = "ویرایش",
                                    onClick = onEdit,
                                )
                            }
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(contentAlignment = Alignment.BottomEnd) {
                            Surface(
                                shape = CircleShape,
                                color = Color.Transparent,
                                border = BorderStroke(0.8.dp, typeVisual.accent.copy(alpha = 0.25f)),
                                shadowElevation = 0.dp,
                            ) {
                                Box(modifier = Modifier.padding(3.dp)) {
                                    Surface(
                                        shape = CircleShape,
                                        color = Color.Transparent,
                                        border = BorderStroke(1.dp, typeVisual.accent.copy(alpha = 0.16f)),
                                        shadowElevation = 0.dp,
                                    ) {
                                        Box(modifier = Modifier.padding(2.dp)) {
                                            AppContactAvatar(contact = contact, size = AppAvatarSize.XLarge)
                                        }
                                    }
                                }
                            }
                            Surface(
                                shape = CircleShape,
                                color = typeVisual.container,
                                border = BorderStroke(0.8.dp, FilingChrome.surface()),
                                modifier = Modifier.size(26.dp),
                                shadowElevation = 0.dp,
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = typeVisual.icon,
                                        contentDescription = null,
                                        tint = typeVisual.accent,
                                        modifier = Modifier.size(13.dp),
                                    )
                                }
                            }
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            if (typeLabel != null) {
                                Text(
                                    text = typeLabel,
                                    style = AppTypography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = typeVisual.accent,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Text(
                                text = contact.fullName,
                                style = AppTypography.pageTitle,
                                fontWeight = FontWeight.Bold,
                                color = DfThemeColors.textPrimary(),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            contact.phone?.takeIf { it.isNotBlank() }?.let { phone ->
                                Text(
                                    text = phone,
                                    style = AppTypography.bodyDescription,
                                    fontWeight = FontWeight.SemiBold,
                                    color = DfThemeColors.textSecondary(),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            ContactDetailMetaFlow(
                                contact = contact,
                                typeAccent = typeVisual.accent,
                                typeContainer = typeVisual.container,
                                typeIcon = typeVisual.icon,
                                hideType = true,
                            )
                        }
                    }

                    if (followUpLabel != null || !contact.notes.isNullOrBlank()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (followUpLabel != null) {
                                Surface(
                                    shape = RoundedCornerShape(100.dp),
                                    color = DfThemeColors.warning().copy(alpha = 0.10f),
                                    border = BorderStroke(1.dp, DfThemeColors.warning().copy(alpha = 0.18f)),
                                    shadowElevation = 0.dp,
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(
                                            imageVector = DfIcons.Clock,
                                            contentDescription = null,
                                            tint = DfThemeColors.warning(),
                                            modifier = Modifier.size(13.dp),
                                        )
                                        Text(
                                            text = followUpLabel,
                                            style = AppTypography.meta,
                                            fontWeight = FontWeight.SemiBold,
                                            color = DfThemeColors.warning(),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                            contact.notes?.takeIf { it.isNotBlank() }?.let { notes ->
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = FilingChrome.shapeSmall,
                                    color = DfThemeColors.surface().copy(alpha = 0.72f),
                                    border = BorderStroke(0.7.dp, DfThemeColors.outlineSubtle().copy(alpha = 0.45f)),
                                    shadowElevation = 0.dp,
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .padding(top = 2.dp)
                                                .width(2.dp)
                                                .height(28.dp)
                                                .clip(RoundedCornerShape(100.dp))
                                                .background(typeVisual.accent.copy(alpha = 0.45f)),
                                        )
                                        Text(
                                            text = notes,
                                            style = AppTypography.bodyDescription,
                                            color = DfThemeColors.textSecondary(),
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (visibleActions.isNotEmpty() || moreActions.isNotEmpty()) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = FilingChrome.shapeSmall,
                            color = DfThemeColors.surface().copy(
                                alpha = if (DfThemeColors.isDark()) 0.55f else 0.84f,
                            ),
                            border = BorderStroke(0.7.dp, DfThemeColors.outlineSubtle().copy(alpha = 0.45f)),
                            shadowElevation = 0.dp,
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 6.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.Top,
                            ) {
                                visibleActions.forEachIndexed { index, action ->
                                    ContactDetailActionWell(
                                        action = action,
                                        emphasized = index == 0,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                if (moreActions.isNotEmpty()) {
                                    ContactDetailActionWell(
                                        action = ContactQuickActionItem(
                                            label = "بیشتر",
                                            tint = DfThemeColors.textSecondary(),
                                            icon = DfIcons.MoreVertical,
                                            onClick = { showMore = true },
                                        ),
                                        emphasized = false,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (moreActions.isNotEmpty()) {
        DfMoreActionsSheet(
            visible = showMore,
            onDismiss = { showMore = false },
            actions = moreActions.map { action ->
                DfMoreAction(label = action.label, onClick = action.onClick, icon = action.icon)
            },
        )
    }
}

@Composable
fun ContactDetailNextStepCard(
    title: String,
    subtitle: String,
    cta: String,
    tone: DfStatusTone,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = tone.colors()
    Surface(
        onClick = onClick,
        modifier = modifier.contactDetailGutter(),
        shape = FilingChrome.shape,
        color = FilingChrome.surface(),
        border = BorderStroke(0.7.dp, DfThemeColors.primary().copy(alpha = 0.25f)),
        shadowElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
        ) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .fillMaxHeight()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                colors.accent,
                                colors.accent.copy(alpha = 0.35f),
                            ),
                        ),
                    ),
            )
            Box(modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    colors.accent.copy(alpha = if (DfThemeColors.isDark()) 0.18f else 0.09f),
                                    colors.container.copy(alpha = if (DfThemeColors.isDark()) 0.10f else 0.35f),
                                    Color.Transparent,
                                ),
                            ),
                        ),
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 10.dp, end = 10.dp)
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(colors.accent.copy(alpha = 0.06f)),
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = colors.accent.copy(alpha = 0.14f),
                                modifier = Modifier.size(30.dp),
                                shadowElevation = 0.dp,
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = DfIcons.Sparkles,
                                        contentDescription = null,
                                        tint = colors.accent,
                                        modifier = Modifier.size(15.dp),
                                    )
                                }
                            }
                            Text(
                                text = "قدم بعدی",
                                style = AppTypography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = colors.accent,
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = colors.container.copy(alpha = 0.90f),
                            border = BorderStroke(1.dp, colors.accent.copy(alpha = 0.20f)),
                            modifier = Modifier.size(40.dp),
                            shadowElevation = 0.dp,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = tone.defaultIcon(),
                                    contentDescription = null,
                                    tint = colors.accent,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = title,
                            style = AppTypography.cardTitle,
                            fontWeight = FontWeight.Bold,
                            color = DfThemeColors.textPrimary(),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = subtitle,
                            style = AppTypography.bodyDescription,
                            color = DfThemeColors.textSecondary(),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = colors.accent,
                        shadowElevation = 0.dp,
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = cta,
                                style = AppTypography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                            )
                            Icon(
                                imageVector = DfIcons.ChevronLeft,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.92f),
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ContactDetailMetaFlow(
    contact: ContactDto,
    typeAccent: Color,
    typeContainer: Color,
    typeIcon: ImageVector,
    hideType: Boolean = false,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (!hideType) {
            contact.customerType?.takeIf { it.isNotBlank() }?.let { type ->
                ContactMetaChip(
                    text = type,
                    color = typeAccent,
                    background = typeContainer.copy(alpha = 0.55f),
                    icon = typeIcon,
                )
            }
        }
        contact.gender?.takeIf { it.isNotBlank() && contact.customerType != "اشخاص حقوقی" }?.let { gender ->
            val label = when (gender) {
                "female" -> "خانم"
                "male" -> "آقا"
                else -> null
            }
            if (label != null) {
                ContactMetaChip(
                    text = label,
                    color = DfThemeColors.textSecondary(),
                    background = DfThemeColors.surfaceVariant().copy(alpha = 0.55f),
                )
            }
        }
        contact.priority?.takeIf { it.isNotBlank() && it != "متوسط" }?.let { priority ->
            ContactMetaChip(
                text = priority,
                color = DfThemeColors.warning(),
                background = DfThemeColors.warningContainer().copy(alpha = 0.65f),
            )
        }
        contact.source?.takeIf { it.isNotBlank() }?.let { source ->
            ContactMetaChip(
                text = source,
                color = DfThemeColors.textSecondary(),
                background = DfThemeColors.surfaceVariant().copy(alpha = 0.55f),
            )
        }
        parseContactAreas(contact.tags.orEmpty()).take(3).forEach { tag ->
            ContactMetaChip(
                text = tag,
                color = DfThemeColors.onPrimaryContainer(),
                background = DfThemeColors.primaryContainer().copy(alpha = 0.65f),
            )
        }
    }
}

@Composable
fun ContactDetailInsightStrip(
    contact: ContactDto,
    modifier: Modifier = Modifier,
) {
    val followUp = contact.nextFollowUpAt?.let { due ->
        DateUtils.formatRelativeTimeUntil(due) ?: DateUtils.formatJalaliDateTime(due)
    }
    val profile = CrmTypeProfiles.profileFor(contact.customerType)
    val accentSuccess = DfThemeColors.success()
    val accentInfo = DfThemeColors.info()
    val accentWarning = DfThemeColors.warning()
    val financialTiles = buildList {
        if (contact.isBuilder || contact.customerType == "سازنده") {
            formatMoneyRange(contact.budgetMin, contact.budgetMax)?.let { range ->
                add(FinancialInsightTile("فروش آپارتمان", range, accentSuccess))
            }
            formatMoneyRange(contact.builderBuyBudgetMin, contact.builderBuyBudgetMax)?.let { range ->
                add(FinancialInsightTile("خرید پروژه", range, accentInfo))
            }
        } else if (CrmTypeProfiles.showsBudget(profile.moneyMode)) {
            formatMoneyRange(contact.budgetMin, contact.budgetMax)?.let { range ->
                add(FinancialInsightTile(profile.budgetLabels.first.substringBefore(' '), range, accentSuccess))
            }
        }
        if (CrmTypeProfiles.showsRent(profile.moneyMode)) {
            formatMoneyRange(contact.depositMin, contact.depositMax)?.let { range ->
                add(FinancialInsightTile("رهن", range, accentInfo))
            }
            formatMoneyRange(contact.rentMin, contact.rentMax)?.let { range ->
                add(FinancialInsightTile("اجاره", range, accentWarning))
            }
        }
        if (!followUp.isNullOrBlank()) {
            add(FinancialInsightTile("پیگیری", followUp, accentWarning))
        }
    }
    if (financialTiles.isEmpty()) return

    Surface(
        modifier = modifier.contactDetailGutter(),
        shape = FilingChrome.shape,
        color = FilingChrome.surface(),
        border = BorderStroke(0.7.dp, DfThemeColors.outlineSubtle().copy(alpha = 0.45f)),
        shadowElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            financialTiles.chunked(2).forEach { rowTiles ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    rowTiles.forEach { tile ->
                        ContactInsightTile(
                            label = tile.label,
                            value = tile.value,
                            accent = tile.accent,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (rowTiles.size == 1) Box(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

private data class FinancialInsightTile(
    val label: String,
    val value: String,
    val accent: Color,
)

private fun formatMoneyRange(min: Long?, max: Long?): String? {
    val lo = min?.takeIf { it > 0 }
    val hi = max?.takeIf { it > 0 }
    return when {
        lo != null && hi != null -> "${FormatUtils.formatPriceShort(lo)} — ${FormatUtils.formatPriceShort(hi)}"
        lo != null -> "از ${FormatUtils.formatPriceShort(lo)}"
        hi != null -> "تا ${FormatUtils.formatPriceShort(hi)}"
        else -> null
    }
}

@Composable
private fun ContactInsightTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = FilingChrome.shapeSmall,
        color = DfThemeColors.surfaceVariant().copy(
            alpha = if (DfThemeColors.isDark()) 0.28f else 0.42f,
        ),
        shadowElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 68.dp)
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Box(
                modifier = Modifier
                    .width(18.dp)
                    .height(3.dp)
                    .clip(AppShapes.Chip)
                    .background(accent),
            )
            Text(label, style = AppTypography.labelSmall, color = DfThemeColors.textMuted(), maxLines = 1)
            Text(
                value,
                style = AppTypography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = DfThemeColors.textPrimary(),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun ContactDetailQuickActionsPanel(
    visibleActions: List<ContactQuickActionItem>,
    moreActions: List<ContactQuickActionItem>,
    modifier: Modifier = Modifier,
) {
    if (visibleActions.isEmpty() && moreActions.isEmpty()) return

    var showMore by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.contactDetailGutter(),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
    ) {
        ContactDetailSectionLabel(text = "اقدامات سریع")
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = FilingChrome.shape,
            color = FilingChrome.surface(),
            border = BorderStroke(0.7.dp, DfThemeColors.outlineSubtle().copy(alpha = 0.45f)),
            shadowElevation = 0.dp,
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                shape = FilingChrome.shapeSmall,
                color = DfThemeColors.surfaceVariant().copy(
                    alpha = if (DfThemeColors.isDark()) 0.28f else 0.38f,
                ),
                shadowElevation = 0.dp,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Top,
                ) {
                    visibleActions.forEachIndexed { index, action ->
                        ContactDetailActionWell(
                            action = action,
                            emphasized = index == 0,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (moreActions.isNotEmpty()) {
                        ContactDetailActionWell(
                            action = ContactQuickActionItem(
                                label = "بیشتر",
                                tint = DfThemeColors.textSecondary(),
                                icon = DfIcons.MoreVertical,
                                onClick = { showMore = true },
                            ),
                            emphasized = false,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }

    if (moreActions.isNotEmpty()) {
        DfMoreActionsSheet(
            visible = showMore,
            onDismiss = { showMore = false },
            actions = moreActions.map { action ->
                DfMoreAction(label = action.label, onClick = action.onClick, icon = action.icon)
            },
        )
    }
}

@Composable
private fun ContactDetailActionWell(
    action: ContactQuickActionItem,
    emphasized: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp),
        modifier = modifier.padding(horizontal = 2.dp),
    ) {
        Surface(
            onClick = action.onClick,
            shape = CircleShape,
            color = if (emphasized) {
                action.tint.copy(alpha = 0.14f)
            } else {
                DfThemeColors.surface().copy(alpha = 0.72f)
            },
            shadowElevation = 0.dp,
            modifier = Modifier.size(42.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                ContactQuickActionIcon(action = action, size = 18.dp)
            }
        }
        Text(
            text = action.label,
            style = AppTypography.labelSmall,
            fontWeight = if (emphasized) FontWeight.Bold else FontWeight.Medium,
            color = if (emphasized) action.tint else DfThemeColors.textMuted(),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ContactQuickActionIcon(
    action: ContactQuickActionItem,
    size: androidx.compose.ui.unit.Dp,
) {
    when {
        action.iconRes != null -> Icon(
            painter = painterResource(action.iconRes),
            contentDescription = action.label,
            tint = action.tint,
            modifier = Modifier.size(size),
        )
        action.icon != null -> Icon(
            imageVector = action.icon,
            contentDescription = action.label,
            tint = action.tint,
            modifier = Modifier.size(size),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactDetailStatusBar(
    currentStatus: String?,
    onStatusChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Column(
        modifier = modifier.contactDetailGutter(),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
    ) {
        ContactDetailSectionLabel(text = "مرحله پیگیری")
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = FilingChrome.shape,
            color = FilingChrome.surface(),
            border = BorderStroke(0.7.dp, DfThemeColors.outlineSubtle().copy(alpha = 0.45f)),
            shadowElevation = 0.dp,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CrmConstants.COMMUNICATION_STATUSES.forEach { status ->
                    val selected = status == currentStatus
                    val colors = contactStatusColors(status)
                    Surface(
                        onClick = { if (enabled && !selected) onStatusChange(status) },
                        enabled = enabled,
                        shape = RoundedCornerShape(100.dp),
                        color = if (selected) {
                            colors.third.copy(alpha = 0.85f)
                        } else {
                            DfThemeColors.surfaceVariant().copy(alpha = 0.45f)
                        },
                        border = if (selected) {
                            BorderStroke(1.dp, colors.first.copy(alpha = 0.35f))
                        } else {
                            null
                        },
                        shadowElevation = 0.dp,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (selected) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(colors.first),
                                )
                            }
                            Text(
                                text = status,
                                style = AppTypography.labelSmall,
                                color = when {
                                    !enabled -> DfThemeColors.textMuted()
                                    selected -> colors.second
                                    else -> DfThemeColors.textSecondary()
                                },
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ContactDetailSectionLabel(text: String) {
    Text(
        text = text,
        style = AppTypography.labelSmall,
        color = DfThemeColors.textMuted(),
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(start = 2.dp),
    )
}

@Composable
fun ContactDetailEmptyActionCard(
    title: String,
    subtitle: String,
    cta: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector = DfIcons.Plus,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.contactDetailGutter(),
        shape = FilingChrome.shape,
        color = FilingChrome.surface(),
        border = BorderStroke(0.7.dp, DfThemeColors.outlineSubtle().copy(alpha = 0.45f)),
        shadowElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = CircleShape,
                color = DfThemeColors.primary().copy(alpha = 0.12f),
                modifier = Modifier.size(40.dp),
                shadowElevation = 0.dp,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = DfThemeColors.primary(),
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = title,
                    style = AppTypography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = DfThemeColors.textPrimary(),
                )
                Text(
                    text = subtitle,
                    style = AppTypography.meta,
                    color = DfThemeColors.textMuted(),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = cta,
                style = AppTypography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = DfThemeColors.primary(),
            )
        }
    }
}

@Composable
fun ContactDetailSectionHeader(
    title: String,
    count: Int? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .contactDetailGutter()
            .padding(top = 4.dp, bottom = 0.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(width = 3.dp, height = 16.dp)
                .clip(AppShapes.Chip)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            DfThemeColors.primary(),
                            DfThemeColors.primary().copy(alpha = 0.45f),
                        ),
                    ),
                ),
        )
        Text(
            text = title,
            style = AppTypography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = DfThemeColors.textPrimary(),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (count != null) {
            Surface(
                shape = RoundedCornerShape(100.dp),
                color = DfThemeColors.primary().copy(alpha = 0.10f),
                shadowElevation = 0.dp,
            ) {
                Text(
                    text = DateUtils.toPersianDigits(count.toString()),
                    style = AppTypography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = DfThemeColors.primary(),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
            }
        }
    }
}

@Composable
private fun ContactDetailChromeCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier.contactDetailGutter(),
            shape = FilingChrome.shape,
            color = FilingChrome.surface(),
            border = BorderStroke(0.7.dp, DfThemeColors.outlineSubtle().copy(alpha = 0.45f)),
            shadowElevation = 0.dp,
            content = { Box(modifier = Modifier.padding(14.dp)) { content() } },
        )
    } else {
        Surface(
            modifier = modifier.contactDetailGutter(),
            shape = FilingChrome.shape,
            color = FilingChrome.surface(),
            border = BorderStroke(0.7.dp, DfThemeColors.outlineSubtle().copy(alpha = 0.45f)),
            shadowElevation = 0.dp,
            content = { Box(modifier = Modifier.padding(14.dp)) { content() } },
        )
    }
}

@Composable
fun ContactReminderCard(
    reminder: ReminderDto,
    onComplete: () -> Unit,
    onPostpone: () -> Unit,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ContactDetailChromeCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Surface(
                shape = CircleShape,
                color = DfThemeColors.warning().copy(alpha = 0.12f),
                modifier = Modifier.size(40.dp),
                shadowElevation = 0.dp,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = DfIcons.AlarmClock,
                        contentDescription = null,
                        tint = DfThemeColors.warning(),
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    reminder.title.orEmpty(),
                    style = AppTypography.cardTitle,
                    fontWeight = FontWeight.SemiBold,
                    color = DfThemeColors.textPrimary(),
                )
                reminder.dueAt?.let { due ->
                    val label = DateUtils.formatJalaliDateTime(due)
                        ?: DateUtils.formatRelativeTimeUntil(due)
                        ?: due
                    ContactSoftBadge(
                        text = label,
                        color = DfThemeColors.warning(),
                        background = DfThemeColors.warningContainer().copy(alpha = 0.55f),
                        showDot = true,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = onComplete) {
                        Text("انجام شد", color = DfThemeColors.success(), style = AppTypography.labelSmall)
                    }
                    TextButton(onClick = onPostpone) {
                        Text("فردا", color = DfThemeColors.textMuted(), style = AppTypography.labelSmall)
                    }
                    TextButton(onClick = onEdit) {
                        Text("ویرایش", color = DfThemeColors.primary(), style = AppTypography.labelSmall)
                    }
                }
            }
        }
    }
}

@Composable
fun ContactDealCard(
    deal: DealDto,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ContactDetailChromeCard(modifier = modifier, onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    deal.title,
                    style = AppTypography.cardTitle,
                    fontWeight = FontWeight.SemiBold,
                    color = DfThemeColors.textPrimary(),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                deal.stage?.takeIf { it.isNotBlank() }?.let { stage ->
                    ContactMetaChip(
                        text = stage,
                        color = DfThemeColors.primary(),
                        background = DfThemeColors.primary().copy(alpha = 0.10f),
                    )
                }
            }
            deal.amount?.let {
                Text(
                    FormatUtils.formatPriceToman(it),
                    style = AppTypography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = DfThemeColors.primary(),
                )
            }
        }
    }
}

@Composable
fun ContactLinkedListingCard(
    listing: LinkedListingDto,
    onShareWhatsApp: () -> Unit,
    onOpenLink: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = FilingChrome.shape,
        color = FilingChrome.surface(),
        border = FilingChrome.border(),
        shadowElevation = FilingChrome.elevation,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Surface(
                    shape = FilingChrome.shapeSmall,
                    color = DfThemeColors.primary().copy(alpha = 0.08f),
                    modifier = Modifier.size(42.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            DfIcons.Share2,
                            contentDescription = null,
                            tint = DfThemeColors.primary(),
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        listing.title?.takeIf { it.isNotBlank() } ?: listing.token,
                        style = AppTypography.cardTitle,
                        fontWeight = FontWeight.Bold,
                        color = DfThemeColors.textPrimary(),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    listing.role?.takeIf { it.isNotBlank() }?.let { role ->
                        ContactMetaChip(
                            text = role,
                            color = DfThemeColors.primary(),
                            background = DfThemeColors.primary().copy(alpha = 0.08f),
                        )
                    }
                }
            }
            listing.price?.takeIf { it.isNotBlank() }?.let { price ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = FilingChrome.shapeSmall,
                    color = DfThemeColors.surfaceVariant().copy(alpha = 0.34f),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Text(
                            "قیمت فایل",
                            style = AppTypography.labelSmall,
                            color = DfThemeColors.textMuted(),
                        )
                        Text(
                            price,
                            style = AppTypography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = DfThemeColors.textPrimary(),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    onClick = onShareWhatsApp,
                    modifier = Modifier.weight(1f),
                    shape = FilingChrome.shapeSmall,
                    color = DfColors.Green.copy(alpha = 0.09f),
                    border = BorderStroke(0.5.dp, DfColors.Green.copy(alpha = 0.18f)),
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 11.dp, horizontal = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_whatsapp),
                            contentDescription = null,
                            tint = DfColors.Green,
                            modifier = Modifier.size(17.dp),
                        )
                        Text(
                            "ارسال واتساپ",
                            modifier = Modifier.padding(start = 6.dp),
                            style = AppTypography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = DfColors.Green,
                        )
                    }
                }
                listing.link?.takeIf { it.isNotBlank() }?.let { link ->
                    Surface(
                        onClick = { onOpenLink(link) },
                        modifier = Modifier.weight(1f),
                        shape = FilingChrome.shapeSmall,
                        color = DfThemeColors.surfaceVariant().copy(alpha = 0.38f),
                        border = BorderStroke(0.5.dp, DfThemeColors.outline().copy(alpha = 0.2f)),
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 11.dp, horizontal = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                "مشاهده فایل",
                                style = AppTypography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = DfThemeColors.textPrimary(),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ContactDocumentCard(
    document: CustomerDocumentDto,
    onOpen: (String) -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ContactDetailChromeCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = FilingChrome.shapeSmall,
                color = DfThemeColors.surfaceVariant().copy(alpha = 0.55f),
                modifier = Modifier.size(40.dp),
                shadowElevation = 0.dp,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        DfIcons.Paperclip,
                        contentDescription = null,
                        tint = DfThemeColors.textSecondary(),
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    document.title,
                    style = AppTypography.cardTitle,
                    color = DfThemeColors.textPrimary(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                document.uploadedAt?.let {
                    Text(
                        DateUtils.formatForDisplay(it),
                        style = AppTypography.labelSmall,
                        color = DfThemeColors.textMuted(),
                    )
                }
            }
            document.fileUrl?.takeIf { it.isNotBlank() }?.let { url ->
                TextButton(onClick = { onOpen(url) }) {
                    Text("باز", color = DfThemeColors.textSecondary(), style = AppTypography.labelSmall)
                }
            }
            TextButton(onClick = onDelete) {
                Text("حذف", color = DfThemeColors.error(), style = AppTypography.labelSmall)
            }
        }
    }
}

fun contactInitials(name: String): String {
    val parts = name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    return when {
        parts.isEmpty() -> "?"
        parts.size == 1 -> parts[0].take(1)
        else -> "${parts[0].take(1)}${parts[1].take(1)}"
    }
}

fun contactAccentColor(name: String): Color {
    val palette = listOf(DfColors.Purple, DfColors.Blue, DfColors.Green, DfColors.Amber, DfColors.Rose)
    return palette[name.hashCode().absoluteValue % palette.size]
}

fun contactStatusColors(status: String): Triple<Color, Color, Color> = when {
    status.contains("پیگیری") -> Triple(DfColors.Amber, DfColors.Amber, DfColors.AmberLight)
    status.contains("بازدید") -> Triple(DfColors.Green, DfColors.Green, DfColors.GreenLight)
    status == "جدید" -> Triple(DfColors.Blue, DfColors.Blue, DfColors.BlueLight)
    status.contains("قرارداد") -> Triple(DfColors.Purple, DfColors.Purple, DfColors.PurpleContainer)
    else -> Triple(DfColors.TextMuted, DfColors.TextSecondary, DfColors.SurfaceVariant)
}
