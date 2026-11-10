package ir.divarfiling.mobile.core.design.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppElevations
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.network.ListingFeatureItemDto
import ir.divarfiling.mobile.core.network.ListingFeatureProfileDto

/**
 * پنل‌های گروه‌بندی مشخصات تفصیلی — فایلینگ، فایل شخصی و CRM.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FeatureProfilePanels(
    profile: ListingFeatureProfileDto?,
    highlights: List<String> = emptyList(),
    title: String = "مشخصات کامل ملک",
    subtitle: String = "جزئیات ساختمان، امکانات، سند و شرایط سکونت",
    modifier: Modifier = Modifier,
    emptyMessage: String? = null,
    applyHorizontalPadding: Boolean = true,
) {
    val hasProfile = profile?.hasDetails == true ||
        profile?.core?.any { !it.value.isNullOrBlank() && it.value != "—" } == true ||
        profile?.groups?.any { it.items.isNotEmpty() } == true
    val hasHighlights = highlights.isNotEmpty()
    val paddedModifier = if (applyHorizontalPadding) {
        modifier.padding(horizontal = AppSpacing.screenHorizontal)
    } else {
        modifier
    }

    if (!hasProfile && !hasHighlights) {
        if (emptyMessage != null) {
            Column(
                modifier = paddedModifier,
                verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            ) {
                FeatureProfileHeader(title = title, subtitle = subtitle)
                FeatureQuietCard {
                    Text(
                        text = emptyMessage,
                        modifier = Modifier.padding(AppSpacing.md),
                        style = AppTypography.bodyDescription,
                        color = DfThemeColors.textMuted(),
                    )
                }
            }
        }
        return
    }

    Column(
        modifier = paddedModifier,
        verticalArrangement = Arrangement.spacedBy(AppSpacing.cardGap),
    ) {
        FeatureProfileHeader(title = title, subtitle = subtitle)

        if (hasHighlights) {
            HighlightsShowcase(highlights = highlights)
        }

        profile?.core?.filter { !it.value.isNullOrBlank() && it.value != "—" }.orEmpty().let { core ->
            if (core.isNotEmpty()) {
                FeatureGroupPanel(
                    title = "مشخصات اصلی",
                    icon = DfIcons.Ruler,
                    items = core.map { item ->
                        FeatureRowItem(
                            label = item.label ?: item.key.orEmpty(),
                            value = item.value.orEmpty(),
                            state = item.state,
                        )
                    },
                )
            }
        }

        profile?.groups?.filter { group ->
            group.items.any { !it.value.isNullOrBlank() && it.value != "—" }
        }.orEmpty().forEach { group ->
            FeatureGroupPanel(
                title = group.title ?: "جزئیات",
                icon = featureGroupIcon(group.id, group.title),
                initiallyExpanded = false,
                items = group.items
                    .filter { !it.value.isNullOrBlank() && it.value != "—" }
                    .map { item ->
                        FeatureRowItem(
                            label = item.label ?: item.key.orEmpty(),
                            value = formatFeatureItemValue(item),
                            state = item.state,
                            chips = item.chips,
                        )
                    },
            )
        }
    }
}

@Composable
private fun HighlightsShowcase(
    highlights: List<String>,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    val visible = if (expanded) highlights else highlights.take(4)
    val hiddenCount = (highlights.size - visible.size).coerceAtLeast(0)
    val accent = DfThemeColors.primary()

    FeatureQuietCard(modifier = modifier) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        ) {
            Text(
                text = "نکات برجسته",
                style = AppTypography.cardTitle,
                fontWeight = FontWeight.SemiBold,
                color = DfThemeColors.textPrimary(),
            )
            visible.forEach { highlight ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Text("•", style = AppTypography.bodyDescription, color = accent)
                    Text(
                        text = highlight,
                        style = AppTypography.bodyDescription,
                        color = DfThemeColors.textPrimary(),
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            if (hiddenCount > 0 || expanded && highlights.size > 4) {
                Text(
                    text = if (expanded) "نمایش کمتر" else "مشاهده همه ($hiddenCount+)",
                    style = AppTypography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = accent,
                    modifier = Modifier
                        .clickable { expanded = !expanded }
                        .padding(vertical = 4.dp),
                )
            }
        }
    }
}

@Composable
fun DossierGroupPanel(
    title: String,
    rows: List<Pair<String, String>>,
    modifier: Modifier = Modifier,
    @DrawableRes iconRes: Int? = null,
    icon: ImageVector? = null,
    accent: Color = Color.Unspecified,
    initiallyExpanded: Boolean = true,
) {
    if (rows.isEmpty()) return
    val resolvedAccent = if (accent == Color.Unspecified) DfThemeColors.primary() else accent

    FeatureGroupPanel(
        title = title,
        iconRes = iconRes,
        icon = icon,
        accent = resolvedAccent,
        items = rows.map { (label, value) -> FeatureRowItem(label = label, value = value) },
        modifier = modifier,
        initiallyExpanded = initiallyExpanded,
    )
}

@Composable
private fun FeatureProfileHeader(
    title: String,
    subtitle: String,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = title,
            style = AppTypography.sectionTitle,
            fontWeight = FontWeight.Bold,
            color = DfThemeColors.textPrimary(),
        )
        Text(
            text = subtitle,
            style = AppTypography.bodyDescription,
            color = DfThemeColors.textMuted(),
        )
    }
}

private data class FeatureRowItem(
    val label: String,
    val value: String,
    val state: String? = null,
    val chips: List<String> = emptyList(),
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FeatureGroupPanel(
    title: String,
    items: List<FeatureRowItem>,
    modifier: Modifier = Modifier,
    @DrawableRes iconRes: Int? = null,
    icon: ImageVector? = null,
    accent: Color = Color.Unspecified,
    initiallyExpanded: Boolean = true,
) {
    if (items.isEmpty()) return
    var expanded by rememberSaveable(title) { mutableStateOf(initiallyExpanded) }
    val resolvedAccent = if (accent == Color.Unspecified) DfThemeColors.primary() else accent

    FeatureQuietCard(modifier = modifier) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .defaultMinSize(minHeight = 52.dp)
                    .padding(vertical = 9.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                when {
                    iconRes != null -> DfDecorImage(resId = iconRes, size = 16.dp)
                    icon != null -> Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = resolvedAccent,
                        modifier = Modifier.size(16.dp),
                    )
                }
                Text(
                    text = title,
                    style = AppTypography.cardTitle,
                    fontWeight = FontWeight.SemiBold,
                    color = DfThemeColors.textPrimary(),
                    modifier = Modifier.weight(1f),
                )
                if (!expanded) {
                    Text(
                        "${items.size} مشخصه",
                        style = AppTypography.labelSmall,
                        color = DfThemeColors.textMuted(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Icon(
                    imageVector = if (expanded) DfIcons.ChevronUp else DfIcons.ChevronDown,
                    contentDescription = if (expanded) "بستن" else "باز کردن",
                    tint = DfThemeColors.textMuted(),
                    modifier = Modifier.size(20.dp),
                )
            }

            if (expanded) {
                Column {
                    items.forEachIndexed { index, item ->
                        if (item.chips.isNotEmpty()) {
                            Column(
                                modifier = Modifier.padding(vertical = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = item.label,
                                    style = AppTypography.labelSmall,
                                    color = DfThemeColors.textMuted(),
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    item.chips.take(6).forEach { chip -> DfBadge(text = chip) }
                                    if (item.chips.size > 6) {
                                        DfBadge(text = "+${item.chips.size - 6}")
                                    }
                                }
                            }
                        } else {
                            FeatureSpecRow(
                                label = item.label,
                                value = item.value,
                                state = item.state,
                            )
                        }
                        if (index < items.lastIndex) {
                            HorizontalDivider(
                                color = DfThemeColors.outlineSubtle().copy(alpha = 0.55f),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FeatureQuietCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = AppShapes.Card,
        color = DfThemeColors.surface().copy(
            alpha = if (DfThemeColors.isDark()) 0.92f else 0.96f,
        ),
        border = BorderStroke(
            width = 0.7.dp,
            color = DfThemeColors.outlineSubtle().copy(
                alpha = if (DfThemeColors.isDark()) 0.55f else 0.72f,
            ),
        ),
        shadowElevation = 0.dp,
        content = content,
    )
}

/** Keep feature icons driven by labels, not server group ordering. */
private fun featureSpecIcon(label: String): ImageVector = when {
    "پارکینگ" in label -> DfIcons.Car
    "آسانسور" in label -> DfIcons.Building
    "انباری" in label -> DfIcons.Folder
    "بالکن" in label || "تراس" in label -> DfIcons.Home
    "سند" in label || "مجوز" in label -> DfIcons.File
    "کف" in label || "کاشی" in label || "سرامیک" in label -> DfIcons.Layers
    "سرویس" in label || "حمام" in label -> DfIcons.Bath
    "گرمایش" in label || "سرمایش" in label || "آب گرم" in label -> DfIcons.Wrench
    "آشپزخانه" in label || "کابینت" in label -> DfIcons.LayoutGrid
    "اتاق" in label || "خواب" in label -> DfIcons.Bed
    "طبقه" in label || "واحد" in label -> DfIcons.Building
    "متراژ" in label || "مساحت" in label || "ابعاد" in label -> DfIcons.Ruler
    "سال ساخت" in label || "سن بنا" in label -> DfIcons.Calendar
    "سونا" in label || "جکوزی" in label || "استخر" in label -> DfIcons.Sparkles
    "نما" in label || "پنجره" in label -> DfIcons.Home
    "تعداد" in label || "ظرفیت" in label -> DfIcons.List
    "تخلیه" in label || "سکونت" in label -> DfIcons.KeyRound
    else -> DfIcons.Info
}

@Composable
private fun FeatureSpecRow(
    label: String,
    value: String,
    state: String? = null,
    modifier: Modifier = Modifier,
) {
    val negative = state == "no" || value.trim() in setOf("ندارد", "خیر", "نیست")
    val positive = state == "yes" || value.trim() in setOf("دارد", "بله")
    val valueColor = when {
        negative -> DfThemeColors.error()
        positive -> DfThemeColors.success()
        else -> DfThemeColors.textPrimary()
    }
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            shape = AppShapes.IconContainer,
            color = DfThemeColors.primaryContainer().copy(alpha = 0.45f),
            modifier = Modifier.size(34.dp),
        ) {
            androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = featureSpecIcon(label),
                    contentDescription = null,
                    tint = DfThemeColors.primary(),
                    modifier = Modifier.size(17.dp),
                )
            }
        }
        Text(
            text = label,
            style = AppTypography.labelSmall,
            color = DfThemeColors.textSecondary(),
            modifier = Modifier.weight(0.43f),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = value,
            style = AppTypography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = valueColor,
            modifier = Modifier.weight(0.57f),
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private fun formatFeatureItemValue(item: ListingFeatureItemDto): String {
    if (item.chips.isNotEmpty()) return item.chips.joinToString("، ")
    return item.value.orEmpty()
}

private fun featureGroupIcon(groupId: String?, title: String?): ImageVector {
    val id = groupId?.lowercase().orEmpty()
    val t = title.orEmpty()
    return when {
        id == "building" || "ساختمان" in t -> DfIcons.Building
        id == "comfort" || "رفاهی" in t || "امکانات" in t -> DfIcons.LayoutGrid
        id == "lifestyle" || "سکونت" in t -> DfIcons.Users
        id == "legal" || "سند" in t -> DfIcons.File
        id == "counts" || "تعداد" in t -> DfIcons.List
        id == "luxury" || "لوکس" in t -> DfIcons.Sparkles
        id == "exterior" || "نما" in t || "ابعاد" in t -> DfIcons.Building
        else -> DfIcons.Layers
    }
}
