package ir.divarfiling.mobile.feature.crm.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfThemeColors

@Composable
fun ContactsListSectionHeader(
    count: Int,
    selectMode: Boolean,
    onToggleSelectMode: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = AppSpacing.screenHorizontal)
            .padding(top = 2.dp, bottom = 0.dp),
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
            text = "لیست مخاطبین",
            style = AppTypography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = DfThemeColors.textPrimary(),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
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
        Surface(
            onClick = onToggleSelectMode,
            shape = RoundedCornerShape(100.dp),
            color = if (selectMode) {
                DfThemeColors.error().copy(alpha = 0.10f)
            } else {
                DfThemeColors.surfaceVariant().copy(alpha = 0.55f)
            },
            shadowElevation = 0.dp,
        ) {
            Text(
                text = if (selectMode) "لغو" else "انتخاب",
                style = AppTypography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (selectMode) {
                    DfThemeColors.error()
                } else {
                    DfThemeColors.textSecondary()
                },
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                maxLines = 1,
            )
        }
    }
}
