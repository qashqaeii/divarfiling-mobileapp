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
import androidx.compose.ui.platform.LocalDensity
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

private val RecentFileCardHeight = 92.dp
private val WindowsFolderYellow = Color(0xFFF4B942)

private fun transactionLabel(file: RecentFileItem): String = when {
    file.transactionType?.contains("اجاره", ignoreCase = true) == true -> "رهن و اجاره"
    file.transactionType?.contains("رهن", ignoreCase = true) == true -> "رهن و اجاره"
    else -> "فروش"
}

private fun fileTitle(file: RecentFileItem): String {
    val city = file.city?.trim()?.takeIf { it.isNotBlank() }
    val district = file.district?.trim()?.takeIf { it.isNotBlank() }
    return when {
        city != null && district != null && city != district -> "$city · $district"
        district != null -> district
        city != null -> city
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
    val cardWidth = (screenWidth * 0.53f).coerceIn(168.dp, 208.dp)
    val largeText = LocalDensity.current.fontScale >= 1.3f

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.screenHorizontal),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        ) {
            Text(
                text = "آخرین پوشه‌های استخراج",
                style = AppTypography.sectionTitle,
                fontWeight = FontWeight.SemiBold,
                color = DfThemeColors.textPrimary(),
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!isLoading && files.isNotEmpty()) {
                Surface(
                    onClick = onViewAll,
                    shape = AppShapes.Chip,
                    color = Color.Transparent,
                ) {
                    Row(
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .padding(horizontal = AppSpacing.xs),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xxs),
                    ) {
                        Text("مشاهده همه", style = AppTypography.labelSmall, color = DfThemeColors.primary())
                        Icon(DfIcons.ChevronLeft, null, tint = DfThemeColors.primary(), modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
        when {
            isLoading -> LazyRow(
                contentPadding = PaddingValues(horizontal = AppSpacing.screenHorizontal),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            ) {
                items(3) {
                    DfShimmerBox(modifier = Modifier.width(cardWidth).height(RecentFileCardHeight))
                }
            }
            files.isEmpty() -> DfEmptyState(
                title = "هنوز پوشه‌ای ندارید",
                subtitle = "پوشه‌های استخراج شما اینجا نمایش داده می‌شوند.",
                modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
            )
            else -> LazyRow(
                contentPadding = PaddingValues(horizontal = AppSpacing.screenHorizontal),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            ) {
                itemsIndexed(files.take(6), key = { _, file -> file.id }) { _, file ->
                    RecentFolderCard(
                        file = file,
                        cardWidth = cardWidth,
                        largeText = largeText,
                        onClick = { onFileClick(file.id) },
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RecentFolderCard(
    file: RecentFileItem,
    cardWidth: Dp,
    largeText: Boolean,
    onClick: () -> Unit,
) {
    val transaction = transactionLabel(file)
    val isRental = transaction == "رهن و اجاره"
    val dark = DfThemeColors.isDark()
    val cardTint = if (isRental) {
        if (dark) Color(0xFF172C36) else Color(0xFFF0F8FB)
    } else {
        if (dark) Color(0xFF2B2438) else Color(0xFFF7F3FD)
    }
    val countTint = if (isRental) {
        if (dark) Color(0xFF82CDE1) else Color(0xFF276D86)
    } else {
        if (dark) Color(0xFFC8A9F6) else Color(0xFF6D4A9E)
    }
    val date = DateUtils.formatForDisplay(file.createdAt).takeIf { it != "—" }


    Surface(
        onClick = onClick,
        modifier = Modifier
            .width(cardWidth)
            .defaultMinSize(minHeight = if (largeText) 120.dp else RecentFileCardHeight),
        shape = AppShapes.Card,
        color = DfThemeColors.surface(),
        border = androidx.compose.foundation.BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
        shadowElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(AppSpacing.sm),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            ) {
                Icon(
                    imageVector = DfIcons.Folder,
                    contentDescription = null,
                    tint = WindowsFolderYellow,
                    modifier = Modifier.size(21.dp),
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = fileTitle(file),
                        style = AppTypography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = DfThemeColors.textPrimary(),
                        maxLines = if (largeText) 2 else 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = transaction,
                        style = AppTypography.labelSmall,
                        color = DfThemeColors.textSecondary(),
                        maxLines = 1,
                    )
                }

            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${DateUtils.toPersianDigits(file.itemCount.toString())} آگهی",
                    style = AppTypography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = countTint,
                )
                date?.let {
                    Text(
                        text = it,
                        style = AppTypography.labelSmall,
                        color = DfThemeColors.textMuted(),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 320, fontScale = 1.4f)
@Preview(showBackground = true, widthDp = 390, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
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
