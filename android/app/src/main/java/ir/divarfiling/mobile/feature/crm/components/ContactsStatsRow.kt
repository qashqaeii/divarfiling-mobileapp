package ir.divarfiling.mobile.feature.crm.components

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfAnimation
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.DivarFilingTheme
import ir.divarfiling.mobile.core.design.components.DfAdaptiveKpiRow
import ir.divarfiling.mobile.core.design.components.dfReveal
import ir.divarfiling.mobile.core.design.components.rememberDfReveal
import ir.divarfiling.mobile.feature.filing.components.FilingChrome
import kotlin.math.roundToInt

@Composable
fun ContactsStatsRow(
    todayCount: Int,
    newCount: Int,
    followUpCount: Int,
    totalCount: Int,
    selectedFilter: ContactsFilters.QuickFilter,
    onFilterSelect: (ContactsFilters.QuickFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = AppSpacing.screenHorizontal),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.cardGap),
    ) {
        ContactsKpiHeroCard(
            totalCount = totalCount,
            selected = selectedFilter == ContactsFilters.QuickFilter.ALL,
            onClick = { onFilterSelect(ContactsFilters.QuickFilter.ALL) },
            entranceIndex = 0,
        )
        DfAdaptiveKpiRow {
            ContactsStatMiniCard(
                label = "پیگیری",
                value = followUpCount,
                caption = "نیاز به اقدام",
                icon = DfIcons.RefreshCw,
                iconTint = DfThemeColors.success(),
                selected = selectedFilter == ContactsFilters.QuickFilter.FOLLOW_UP,
                onClick = {
                    onFilterSelect(
                        if (selectedFilter == ContactsFilters.QuickFilter.FOLLOW_UP) {
                            ContactsFilters.QuickFilter.ALL
                        } else {
                            ContactsFilters.QuickFilter.FOLLOW_UP
                        },
                    )
                },
                entranceIndex = 1,
                modifier = Modifier.weight(1f),
            )
            ContactsStatMiniCard(
                label = "جدید",
                value = newCount,
                caption = "سرنخ تازه",
                icon = DfIcons.UserPlus,
                iconTint = DfThemeColors.info(),
                selected = selectedFilter == ContactsFilters.QuickFilter.NEW,
                onClick = {
                    onFilterSelect(
                        if (selectedFilter == ContactsFilters.QuickFilter.NEW) {
                            ContactsFilters.QuickFilter.ALL
                        } else {
                            ContactsFilters.QuickFilter.NEW
                        },
                    )
                },
                entranceIndex = 2,
                modifier = Modifier.weight(1f),
            )
            ContactsStatMiniCard(
                label = "امروز",
                value = todayCount,
                caption = "به‌روز شده",
                icon = DfIcons.Calendar,
                iconTint = DfThemeColors.warning(),
                selected = selectedFilter == ContactsFilters.QuickFilter.TODAY,
                onClick = {
                    onFilterSelect(
                        if (selectedFilter == ContactsFilters.QuickFilter.TODAY) {
                            ContactsFilters.QuickFilter.ALL
                        } else {
                            ContactsFilters.QuickFilter.TODAY
                        },
                    )
                },
                entranceIndex = 3,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun rememberContactsCount(target: Int, play: Boolean): Int {
    val anim = remember { Animatable(0f) }
    var hasEntered by remember { mutableStateOf(false) }
    LaunchedEffect(play, target) {
        if (!play) {
            anim.snapTo(0f)
            return@LaunchedEffect
        }
        if (!hasEntered) {
            anim.snapTo(0f)
            anim.animateTo(target.toFloat(), DfAnimation.tweenCount)
            hasEntered = true
        } else {
            anim.animateTo(target.toFloat(), DfAnimation.tweenMedium)
        }
    }
    return anim.value.roundToInt()
}

@Composable
private fun ContactsKpiHeroCard(
    totalCount: Int,
    selected: Boolean,
    onClick: () -> Unit,
    entranceIndex: Int,
    modifier: Modifier = Modifier,
) {
    val entrance = rememberDfReveal(index = entranceIndex)
    val display = rememberContactsCount(totalCount, entrance.started)
    val gradient = Brush.linearGradient(
        colors = listOf(
            Color(0xFF6B5CE7),
            Color(0xFF4F3FC4),
            Color(0xFF2A1868),
        ),
    )
    Surface(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = 100.dp)
            .dfReveal(entrance)
            .semantics { this.selected = selected },
        shape = FilingChrome.shape,
        shadowElevation = 0.dp,
        color = Color.Transparent,
        border = if (selected) {
            BorderStroke(0.7.dp, Color.White.copy(alpha = 0.28f))
        } else {
            null
        },
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(gradient, FilingChrome.shape),
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 8.dp, bottom = 4.dp)
                    .size(96.dp)
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0x55C4B5FD),
                                Color.Transparent,
                            ),
                        ),
                        shape = CircleShape,
                    ),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(100.dp),
                            color = Color.White.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                        ) {
                            Text(
                                text = "دفترچه",
                                style = AppTypography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                        Text(
                            text = "کل مخاطبین",
                            style = AppTypography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White.copy(alpha = 0.9f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Text(
                        text = DateUtils.toPersianDigits(display.toString()),
                        style = AppTypography.statNumber.copy(fontSize = 30.sp, lineHeight = 34.sp),
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                    )
                    Text(
                        text = if (selected) {
                            "نمای کامل فهرست جاری"
                        } else {
                            "برای فیلتر سریع، کارت‌های پایین را لمس کنید"
                        },
                        style = AppTypography.meta,
                        color = Color.White.copy(alpha = 0.78f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
                    modifier = Modifier.size(42.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = DfIcons.Users,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.92f),
                            modifier = Modifier.size(21.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ContactsStatMiniCard(
    label: String,
    value: Int,
    caption: String,
    icon: ImageVector,
    iconTint: Color,
    selected: Boolean,
    onClick: () -> Unit,
    entranceIndex: Int,
    modifier: Modifier = Modifier,
) {
    val entrance = rememberDfReveal(index = entranceIndex)
    val display = rememberContactsCount(value, entrance.started)
    Surface(
        onClick = onClick,
        modifier = modifier
            .defaultMinSize(minHeight = 76.dp)
            .dfReveal(entrance)
            .semantics { this.selected = selected },
        shape = FilingChrome.shapeSmall,
        color = if (selected) {
            iconTint.copy(alpha = 0.10f)
        } else {
            FilingChrome.surface()
        },
        border = FilingChrome.border(emphasized = selected),
        shadowElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = iconTint.copy(alpha = 0.12f),
                    modifier = Modifier.size(28.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = iconTint,
                            modifier = Modifier.size(15.dp),
                        )
                    }
                }
                Text(
                    text = label,
                    style = AppTypography.labelSmall,
                    fontWeight = FontWeight.Medium,
                    color = DfThemeColors.textSecondary(),
                    modifier = Modifier.weight(1f, fill = false),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = DateUtils.toPersianDigits(display.toString()),
                style = AppTypography.statNumber.copy(fontSize = 21.sp, lineHeight = 25.sp),
                fontWeight = FontWeight.Bold,
                color = DfThemeColors.textPrimary(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = caption,
                style = AppTypography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = DfThemeColors.textSecondary(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun ContactsStatsRowPreview() {
    DivarFilingTheme {
        ContactsStatsRow(
            todayCount = 4,
            newCount = 12,
            followUpCount = 28,
            totalCount = 248,
            selectedFilter = ContactsFilters.QuickFilter.NEW,
            onFilterSelect = {},
            modifier = Modifier.padding(vertical = AppSpacing.sm),
        )
    }
}
