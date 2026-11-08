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
import androidx.compose.foundation.lazy.items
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
import ir.divarfiling.mobile.core.design.components.rememberDfPressScale
import ir.divarfiling.mobile.feature.home.RecentFileItem

private val RecentFileCardHeight = 128.dp
private val FolderVisualHeight = 58.dp
private val FolderBodyWidth = 100.dp

private fun transactionLabel(file: RecentFileItem): String = when {
    file.transactionType?.contains("اجاره", ignoreCase = true) == true -> "اجاره"
    file.transactionType?.contains("رهن", ignoreCase = true) == true -> "رهن"
    else -> "فروش"
}

private fun fileTitle(file: RecentFileItem): String {
    val district = file.district?.trim().orEmpty()
    val transaction = transactionLabel(file)
    return when {
        district.isNotBlank() -> "$district — $transaction"
        file.city?.isNotBlank() == true -> "${file.city} — $transaction"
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
    val cardWidth = (screenWidth * 0.48f).coerceIn(148.dp, 176.dp)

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
            items(files.take(6), key = { it.id }) { file ->
                PremiumFolderCard(
                    file = file,
                    cardWidth = cardWidth,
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
        file.district?.takeIf { it.isNotBlank() },
    ).joinToString(" · ").ifBlank { "بدون موقعیت" }
    val interaction = remember { MutableInteractionSource() }
    val pressScale = rememberDfPressScale(interaction)

    Surface(
        onClick = onClick,
        modifier = Modifier
            .width(cardWidth)
            .height(RecentFileCardHeight)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            },
        shape = HomeChrome.shape,
        shadowElevation = HomeChrome.elevation,
        color = HomeChrome.surface(),
        border = HomeChrome.border(),
        interactionSource = interaction,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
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
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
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
            Surface(
                shape = AppShapes.Chip,
                color = accent.copy(alpha = 0.12f),
            ) {
                Text(
                    text = "${DateUtils.toPersianDigits(file.itemCount.toString())} آگهی",
                    style = AppTypography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = accent,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
            }
        }
    }
}

/**
 * Compact folder glyph with fixed proportions — avoids stretched sheets on wide cards.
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
            accent.copy(alpha = if (isDark) 0.82f else 0.92f),
            accent.copy(alpha = if (isDark) 0.58f else 0.72f),
        ),
    )
    Box(
        modifier = modifier
            .clip(AppShapes.CardSmall)
            .background(DfThemeColors.surfaceVariant().copy(alpha = 0.55f)),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .width(FolderBodyWidth)
                .height(56.dp),
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 10.dp)
                    .width(36.dp)
                    .height(12.dp)
                    .clip(RoundedCornerShape(topStart = 7.dp, topEnd = 7.dp))
                    .background(accent.copy(alpha = if (isDark) 0.7f else 0.85f)),
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(body)
                    .padding(horizontal = 10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = DateUtils.toPersianDigits(itemCount.toString()),
                        style = AppTypography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                    )
                    Surface(
                        shape = AppShapes.Chip,
                        color = Color.White.copy(alpha = 0.22f),
                    ) {
                        Text(
                            text = badgeLabel,
                            style = AppTypography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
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
