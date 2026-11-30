package ir.divarfiling.mobile.feature.filing.components

import androidx.compose.material3.IconButton
import androidx.compose.foundation.layout.heightIn
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppElevations
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfComponentSpec
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors

private val FavoriteRose = Color(0xFFE11D48)
private val FavoriteRoseSoft = Color(0xFFFFF1F2)
private val PhotoGlassDark = Color(0xCC1C1917)
private val PhotoGlassLight = Color(0xE6FFFFFF)

@Composable
fun ListingDetailGallerySection(
    images: List<String>,
    isFavorite: Boolean,
    onBack: () -> Unit,
    onFavoriteToggle: () -> Unit,
    modifier: Modifier = Modifier,
    title: String = "جزئیات آگهی",
    showImages: Boolean = true,
) {
    if(!showImages) {
        Surface(modifier.fillMaxWidth().padding(horizontal = AppSpacing.screenHorizontal), shape = FilingChrome.shapeSmall, color = FilingChrome.surface(), border = FilingChrome.border()) {
            Row(Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) { Icon(DfIcons.ChevronLeft, "بازگشت", tint = DfThemeColors.textSecondary()) }
                Text(title.ifBlank { "جزئیات آگهی" }, modifier = Modifier.weight(1f), style = AppTypography.labelLarge, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                ListingFavoriteOverlayButton(isFavorite, onFavoriteToggle)
            }
        }
        return
    }
    Box(
        modifier = modifier.fillMaxWidth(),
    ) {
        ListingMosaicGallery(
            images = images,
            height = 168.dp,
            modifier = Modifier.fillMaxWidth(),
        )
        ListingDetailOverlayButton(
            onClick = onBack,
            contentDescription = "بازگشت",
            icon = DfIcons.ChevronLeft,
            tint = if (DfThemeColors.isDark()) {
                Color.White.copy(alpha = 0.92f)
            } else {
                Color(0xFF44403C)
            },
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(start = AppSpacing.screenHorizontal, top = AppSpacing.sm),
        )
        ListingFavoriteOverlayButton(
            isFavorite = isFavorite,
            onClick = onFavoriteToggle,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = AppSpacing.screenHorizontal, bottom = AppSpacing.md),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ListingFavoriteOverlayButton(
    isFavorite: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scale by animateFloatAsState(
        targetValue = if (isFavorite) 1.06f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "favoriteScale",
    )
    val surfaceColor = if (isFavorite) {
        FavoriteRoseSoft.copy(alpha = if (DfThemeColors.isDark()) 0.92f else 0.96f)
    } else if (DfThemeColors.isDark()) {
        PhotoGlassDark
    } else {
        PhotoGlassLight
    }
    val borderColor = if (isFavorite) {
        FavoriteRose.copy(alpha = 0.28f)
    } else {
        Color.White.copy(alpha = if (DfThemeColors.isDark()) 0.18f else 0.55f)
    }
    val iconTint = if (isFavorite) FavoriteRose else {
        if (DfThemeColors.isDark()) Color.White.copy(alpha = 0.92f) else Color(0xFF44403C)
    }

    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = surfaceColor,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = AppElevations.raised,
        tonalElevation = 0.dp,
        modifier = modifier
            .size(48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                contentDescription = if (isFavorite) "حذف از علاقه‌مندی" else "افزودن به علاقه‌مندی",
                tint = iconTint,
                modifier = Modifier.size(20.dp),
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
    modifier: Modifier = Modifier,
    tint: Color = DfThemeColors.textSecondary(),
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (DfThemeColors.isDark()) PhotoGlassDark else PhotoGlassLight,
        border = BorderStroke(
            width = 1.dp,
            color = Color.White.copy(alpha = if (DfThemeColors.isDark()) 0.18f else 0.55f),
        ),
        shadowElevation = AppElevations.subtle,
        tonalElevation = 0.dp,
        modifier = modifier.size(DfComponentSpec.MinTouchTargetDp.dp),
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
