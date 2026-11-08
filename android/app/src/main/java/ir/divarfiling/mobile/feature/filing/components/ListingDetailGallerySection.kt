package ir.divarfiling.mobile.feature.filing.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfComponentSpec
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors

@Composable
fun ListingDetailGallerySection(
    images: List<String>,
    isFavorite: Boolean,
    onBack: () -> Unit,
    onFavoriteToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxWidth(),
    ) {
        ListingMosaicGallery(
            images = images,
            height = 248.dp,
            modifier = Modifier.fillMaxWidth(),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = AppSpacing.screenHorizontal, vertical = AppSpacing.sm)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ListingDetailOverlayButton(
                onClick = onBack,
                contentDescription = "بازگشت",
                icon = DfIcons.ChevronLeft,
            )
            ListingDetailOverlayButton(
                onClick = onFavoriteToggle,
                contentDescription = if (isFavorite) "حذف از علاقه‌مندی" else "افزودن به علاقه‌مندی",
                icon = DfIcons.Heart,
                tint = if (isFavorite) DfThemeColors.error() else DfThemeColors.textSecondary(),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ListingDetailOverlayButton(
    onClick: () -> Unit,
    contentDescription: String,
    icon: ImageVector,
    tint: Color = DfThemeColors.textSecondary(),
) {
    Surface(
        onClick = onClick,
        shape = AppShapes.IconContainer,
        color = FilingChrome.surface(),
        border = FilingChrome.border(),
        shadowElevation = FilingChrome.elevation,
        modifier = Modifier.size(DfComponentSpec.MinTouchTargetDp.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
fun ListingGalleryActionsRow(
    onEdit: () -> Unit,
    onSaveAsPersonal: () -> Unit,
    onOpenDivar: (() -> Unit)?,
    onNavigate: (() -> Unit)?,
    isAddedToPersonal: Boolean = false,
    onViewPersonalProperty: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    embedded: Boolean = false,
) {
    val content: @Composable () -> Unit = {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = if (embedded) 4.dp else 6.dp, vertical = if (embedded) 2.dp else 6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            GalleryActionChip(
                label = "ویرایش",
                icon = DfIcons.Pencil,
                tint = DfThemeColors.primary(),
                enabled = true,
                onClick = onEdit,
                modifier = Modifier.weight(1f),
            )
            GalleryActionChip(
                label = if (isAddedToPersonal) "فایل شخصی" else "ذخیره شخصی",
                icon = DfIcons.Building,
                tint = DfThemeColors.warning(),
                enabled = !isAddedToPersonal || onViewPersonalProperty != null,
                onClick = {
                    if (isAddedToPersonal) {
                        onViewPersonalProperty?.invoke()
                    } else {
                        onSaveAsPersonal()
                    }
                },
                modifier = Modifier.weight(1f),
            )
            GalleryActionChip(
                label = "دیوار",
                icon = DfIcons.ExternalLink,
                tint = DfThemeColors.info(),
                enabled = onOpenDivar != null,
                onClick = { onOpenDivar?.invoke() },
                modifier = Modifier.weight(1f),
            )
            GalleryActionChip(
                label = "مسیریابی",
                icon = DfIcons.Compass,
                tint = DfThemeColors.success(),
                enabled = onNavigate != null,
                onClick = { onNavigate?.invoke() },
                modifier = Modifier.weight(1f),
            )
        }
    }
    if (embedded) {
        Box(modifier = modifier.fillMaxWidth()) { content() }
    } else {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = FilingChrome.shape,
            color = FilingChrome.surface(),
            border = FilingChrome.border(),
            shadowElevation = FilingChrome.elevation,
            content = { content() },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GalleryActionChip(
    label: String,
    icon: ImageVector,
    tint: Color,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val resolvedTint = if (enabled) tint else DfThemeColors.textMuted()
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        shape = FilingChrome.shapeSmall,
        color = Color.Transparent,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = DfComponentSpec.MinTouchTargetDp.dp)
                .padding(vertical = 12.dp, horizontal = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = resolvedTint,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = label,
                style = AppTypography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = if (enabled) DfThemeColors.textPrimary() else DfThemeColors.textMuted(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
