package ir.divarfiling.mobile.feature.filing.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.filing.ListingLocationUtils
import ir.divarfiling.mobile.core.network.ListingDetailDto

@Composable
fun ListingLocationSection(
    listing: ListingDetailDto,
    hasCoordinates: Boolean,
    onNavigate: () -> Unit,
    onCopyLink: () -> Unit,
    onOpenDivar: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val parts = remember(listing) { ListingLocationUtils.parts(listing) }
    val rows = remember(parts) { ListingLocationUtils.dossierRows(parts) }
    val headline = remember(parts) { ListingLocationUtils.headline(parts) }

    FilingSectionCard(modifier = modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
            FilingSectionTitle(
                title = "موقعیت ملک",
                icon = DfIcons.MapPin,
            )

            if (headline.isNotBlank()) {
                Surface(
                    shape = FilingChrome.shapeSmall,
                    color = DfThemeColors.primary().copy(alpha = 0.1f),
                    border = FilingChrome.border(emphasized = true),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = DfIcons.MapPin,
                            contentDescription = null,
                            tint = DfThemeColors.primary(),
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = headline,
                            style = AppTypography.bodyDescription,
                            fontWeight = FontWeight.Medium,
                            color = DfThemeColors.textPrimary(),
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            rows.forEach { (label, value) ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    Text(
                        text = label,
                        style = AppTypography.labelSmall,
                        color = DfThemeColors.textMuted(),
                        modifier = Modifier.weight(0.32f),
                    )
                    Text(
                        text = value,
                        style = AppTypography.bodyDescription,
                        fontWeight = FontWeight.Medium,
                        color = DfThemeColors.textPrimary(),
                        modifier = Modifier.weight(0.68f),
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            if (hasCoordinates && listing.latitude != null && listing.longitude != null) {
                ListingMiniMap(
                    latitude = listing.latitude,
                    longitude = listing.longitude,
                    title = headline.ifBlank { "موقعیت ملک" },
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            ) {
                if (hasCoordinates) {
                    LocationActionButton(
                        label = "مسیریابی",
                        icon = DfIcons.Compass,
                        tint = DfThemeColors.success(),
                        onClick = onNavigate,
                        modifier = Modifier.weight(1f),
                    )
                }
                LocationActionButton(
                    label = "کپی لینک",
                    icon = DfIcons.Copy,
                    tint = DfThemeColors.primary(),
                    onClick = onCopyLink,
                    modifier = Modifier.weight(1f),
                )
                onOpenDivar?.let { openDivar ->
                    LocationActionButton(
                        label = "دیوار",
                        icon = DfIcons.ExternalLink,
                        tint = DfThemeColors.info(),
                        onClick = openDivar,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LocationActionButton(
    label: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = FilingChrome.shapeSmall,
        color = FilingChrome.surface(),
        border = FilingChrome.border(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = label,
                modifier = Modifier.padding(start = 4.dp),
                style = AppTypography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = tint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
