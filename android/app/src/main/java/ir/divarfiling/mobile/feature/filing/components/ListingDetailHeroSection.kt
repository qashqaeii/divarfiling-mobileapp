package ir.divarfiling.mobile.feature.filing.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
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
import ir.divarfiling.mobile.core.design.AppElevations
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfColors
import ir.divarfiling.mobile.core.design.DfComponentSpec
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import androidx.compose.foundation.BorderStroke
import ir.divarfiling.mobile.core.design.components.DfDecorIcons
import ir.divarfiling.mobile.core.design.components.DfAdaptiveKpiRow
import ir.divarfiling.mobile.core.design.components.DfDecorImage

@Composable
fun ListingDetailHeroSection(
    images: List<String>,
    isFavorite: Boolean,
    onBack: () -> Unit,
    onFavoriteToggle: () -> Unit,
    onSaveAsPersonal: () -> Unit,
    onCopyLink: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(top = AppSpacing.xs),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.sm),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HeroIconButton(
                icon = DfIcons.ChevronLeft,
                contentDescription = "بازگشت",
                onClick = onBack,
            )
        }

        DfAdaptiveKpiRow(modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal)) {
            HeroActionChip(
                label = if (isFavorite) "ذخیره‌شده" else "علاقه‌مندی",
                icon = DfIcons.Heart,
                tint = if (isFavorite) DfThemeColors.onError() else DfThemeColors.onPrimaryContainer(),
                background = if (isFavorite) DfThemeColors.errorContainer() else DfThemeColors.primaryContainer(),
                onClick = onFavoriteToggle,
                modifier = Modifier.weight(1f),
            )
            HeroActionChip(
                label = "فایل شخصی",
                iconRes = DfDecorIcons.Building,
                tint = DfThemeColors.onWarning(),
                background = DfThemeColors.warningContainer(),
                onClick = onSaveAsPersonal,
                modifier = Modifier.weight(1f),
            )
            HeroActionChip(
                label = "کپی لینک",
                iconRes = DfDecorIcons.Copy,
                tint = DfThemeColors.onInfo(),
                background = DfThemeColors.infoContainer(),
                onClick = onCopyLink,
                modifier = Modifier.weight(1f),
            )
        }

        ListingMosaicGallery(
            images = images,
            modifier = Modifier.padding(top = AppSpacing.xxs),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HeroIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = AppShapes.IconContainer,
        color = DfThemeColors.surface(),
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
        shadowElevation = AppElevations.subtle,
        modifier = Modifier.size(DfComponentSpec.MinTouchTargetDp.dp),
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = DfThemeColors.textPrimary(),
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HeroActionChip(
    label: String,
    tint: Color,
    background: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    iconRes: Int? = null,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minHeight = 64.dp),
        shape = AppShapes.CardSmall,
        color = background,
        shadowElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            when {
                iconRes != null -> DfDecorImage(resId = iconRes, size = 18.dp)
                icon != null -> Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(18.dp),
                )
            }
            Text(
                text = label,
                style = AppTypography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = tint,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
