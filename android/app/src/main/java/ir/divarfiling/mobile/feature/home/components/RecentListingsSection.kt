package ir.divarfiling.mobile.feature.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.divarfiling.mobile.core.design.AppColors
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.DivarFilingTheme
import ir.divarfiling.mobile.core.design.components.DfEmptyState
import ir.divarfiling.mobile.core.design.components.DfShimmerBox
import ir.divarfiling.mobile.core.design.components.dfReveal
import ir.divarfiling.mobile.core.design.components.rememberDfPressScale
import ir.divarfiling.mobile.core.design.components.rememberDfReveal
import ir.divarfiling.mobile.feature.home.RecentFileItem

private val RecentFileCardHeight = 156.dp
private val FolderVisualHeight = 78.dp
private val FolderBodyWidth = 118.dp

private fun transactionLabel(file: RecentFileItem): String = when {
    file.transactionType?.contains("اجاره", ignoreCase = true) == true -> "اجاره"
    file.transactionType?.contains("رهن", ignoreCase = true) == true -> "رهن"
    else -> "فروش"
}

private fun fileTitle(file: RecentFileItem): String {
    val district = file.district?.trim().orEmpty()
    return when {
        district.isNotBlank() -> district
        file.city?.isNotBlank() == true -> file.city.orEmpty()
        else -> "پوشه استخراج"
    }
}

@Composable
fun RecentListingsSection(
    files: List<RecentFileItem>,
    isLoading: Boolean,
    onFileClick: (String) -> Unit,
    onViewAll: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val screenWidth = LocalConfiguration.current.screenWidthDp.dp
    val cardWidth = (screenWidth * 0.50f).coerceIn(156.dp, 188.dp)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
    ) {
        HomeSectionTitle(
            title = "آخرین پوشه‌های استخراج",
            icon = DfIcons.Folder,
            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
        )

        if (isLoading) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = AppSpacing.screenHorizontal),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.cardGap),
            ) {
                items(3) {
                    DfShimmerBox(modifier = Modifier.width(cardWidth).height(RecentFileCardHeight))
                }
            }
            return
        }

        if (files.isEmpty()) {
            DfEmptyState(
                title = "هنوز پوشه‌ای ندارید",
                subtitle = "از استخراج یا ویندوز یک پوشه بسازید",
                modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
            )
            return
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = AppSpacing.screenHorizontal),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.cardGap),
        ) {
            itemsIndexed(files.take(6), key = { _, file -> file.id }) { index, file ->
                PremiumFolderCard(
                    file = file,
                    cardWidth = cardWidth,
                    entranceIndex = index,
                    onClick = { onFileClick(file.id) },
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onViewAll)
                .defaultMinSize(minHeight = 44.dp)
                .padding(vertical = AppSpacing.xxs),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "مشاهده همه پوشه‌ها",
                style = AppTypography.bodyDescription,
                fontWeight = FontWeight.SemiBold,
                color = DfThemeColors.primary(),
            )
            Icon(
                imageVector = DfIcons.ChevronLeft,
                contentDescription = null,
                tint = DfThemeColors.primary(),
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PremiumFolderCard(
    file: RecentFileItem,
    cardWidth: Dp,
    entranceIndex: Int,
    onClick: () -> Unit,
) {
    val badgeLabel = transactionLabel(file)
    val accent = when (badgeLabel) {
        "اجاره" -> AppColors.Blue
        "رهن" -> AppColors.Amber
        else -> AppColors.Purple
    }
    val displayDate = DateUtils.formatForDisplay(file.createdAt).takeIf { it != "—" }
    val location = listOfNotNull(
        file.city?.takeIf { it.isNotBlank() },
        file.district?.takeIf { it.isNotBlank() && it != fileTitle(file) },
    ).joinToString(" · ").ifBlank { "بدون موقعیت" }
    val interaction = remember { MutableInteractionSource() }
    val pressScale = rememberDfPressScale(interaction)
    val reveal = rememberDfReveal(index = entranceIndex.coerceIn(0, 4))

    Surface(
        onClick = onClick,
        modifier = Modifier
            .width(cardWidth)
            .height(RecentFileCardHeight)
            .dfReveal(reveal)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            },
        shape = HomeChrome.shape,
        shadowElevation = HomeChrome.elevationRaised,
        color = HomeChrome.surface(),
        border = HomeChrome.border(),
        interactionSource = interaction,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            PremiumFolderVisual(
                accent = accent,
                itemCount = file.itemCount,
                badgeLabel = badgeLabel,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(FolderVisualHeight),
            )
            Text(
                text = fileTitle(file),
                style = AppTypography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = DfThemeColors.textPrimary(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = DfIcons.MapPin,
                    contentDescription = null,
                    tint = DfThemeColors.primary(),
                    modifier = Modifier.size(12.dp),
                )
                Text(
                    text = location,
                    style = AppTypography.meta,
                    color = DfThemeColors.textSecondary(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                displayDate?.let {
                    Text(
                        text = it,
                        style = AppTypography.labelSmall,
                        color = DfThemeColors.textMuted(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

/**
 * Taller Quiet Luxury folder glyph — type badge + ad count read clearly.
 */
@Composable
private fun PremiumFolderVisual(
    accent: Color,
    itemCount: Int,
    badgeLabel: String,
    modifier: Modifier = Modifier,
) {
    val isDark = DfThemeColors.isDark()
    val body = Brush.linearGradient(
        listOf(
            accent.copy(alpha = if (isDark) 0.88f else 0.95f),
            accent.copy(alpha = if (isDark) 0.62f else 0.78f),
        ),
    )
    Box(
        modifier = modifier
            .clip(AppShapes.CardSmall)
            .background(
                Brush.verticalGradient(
                    listOf(
                        DfThemeColors.surfaceVariant().copy(alpha = if (isDark) 0.45f else 0.7f),
                        DfThemeColors.surfaceVariant().copy(alpha = if (isDark) 0.28f else 0.42f),
                    ),
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 6.dp)
                .size(72.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            accent.copy(alpha = 0.28f),
                            Color.Transparent,
                        ),
                    ),
                    shape = CircleShape,
                ),
        )
        Box(
            modifier = Modifier
                .width(FolderBodyWidth)
                .height(66.dp),
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 12.dp)
                    .width(42.dp)
                    .height(14.dp)
                    .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                    .background(accent.copy(alpha = if (isDark) 0.75f else 0.9f)),
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(body)
                    .padding(horizontal = 12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = DateUtils.toPersianDigits(itemCount.toString()),
                            style = AppTypography.statNumber.copy(fontSize = 20.sp, lineHeight = 24.sp),
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                        )
                        Text(
                            text = "آگهی",
                            style = AppTypography.labelSmall,
                            color = Color.White.copy(alpha = 0.82f),
                            maxLines = 1,
                        )
                    }
                    Surface(
                        shape = AppShapes.Chip,
                        color = Color.White.copy(alpha = 0.22f),
                    ) {
                        Text(
                            text = badgeLabel,
                            style = AppTypography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun RecentListingsSectionPreview() {
    DivarFilingTheme {
        RecentListingsSection(
            files = listOf(
                RecentFileItem("1", "تهران", "جردن", "فروش", 528, "1404/03/20"),
                RecentFileItem("2", "تهران", "ونک", "اجاره", 120, "1405/03/28"),
            ),
            isLoading = false,
            onFileClick = {},
        )
    }
}
