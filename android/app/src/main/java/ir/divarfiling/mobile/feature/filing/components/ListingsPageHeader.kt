package ir.divarfiling.mobile.feature.filing.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.dfReveal
import ir.divarfiling.mobile.core.design.components.rememberDfReveal

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListingsPageHeader(
    title: String,
    subtitle: String,
    onBack: () -> Unit,
    canRename: Boolean,
    canDeleteConsultants: Boolean,
    canDeleteDisguised: Boolean,
    onRename: () -> Unit,
    onDeleteConsultants: () -> Unit,
    onDeleteDisguised: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showMenu by remember { mutableStateOf(false) }
    val hasMenuActions = canRename || canDeleteConsultants || canDeleteDisguised
    val reveal = rememberDfReveal(index = 0, offsetY = 8f, initialScale = 0.985f)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = AppSpacing.screenHorizontal)
            .padding(top = AppSpacing.xs, bottom = AppSpacing.xxs)
            .dfReveal(reveal),
        shape = FilingChrome.shape,
        color = FilingChrome.surface(),
        border = FilingChrome.border(),
        shadowElevation = FilingChrome.elevation,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.sm, vertical = AppSpacing.sm),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                onClick = onBack,
                shape = CircleShape,
                color = DfThemeColors.surfaceVariant().copy(alpha = 0.55f),
                modifier = Modifier.size(40.dp),
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "بازگشت",
                        tint = DfThemeColors.textSecondary(),
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = DfThemeColors.primary().copy(alpha = 0.12f),
                modifier = Modifier.size(36.dp),
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = DfIcons.Folder,
                        contentDescription = null,
                        tint = DfThemeColors.primary(),
                        modifier = Modifier
                            .size(18.dp)
                            .graphicsLayer {
                                alpha = 0.55f + (reveal.alpha * 0.45f)
                                scaleX = 0.92f + (reveal.scale * 0.08f)
                                scaleY = 0.92f + (reveal.scale * 0.08f)
                            },
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = title,
                    style = AppTypography.sectionTitle,
                    fontWeight = FontWeight.Bold,
                    color = DfThemeColors.textPrimary(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (subtitle.isNotBlank()) {
                    Text(
                        text = subtitle,
                        style = AppTypography.meta,
                        color = DfThemeColors.textSecondary(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (hasMenuActions) {
                Box {
                    IconButton(
                        onClick = { showMenu = true },
                        modifier = Modifier.size(40.dp),
                    ) {
                        Icon(
                            imageVector = DfIcons.MoreVertical,
                            contentDescription = "عملیات فایل",
                            tint = DfThemeColors.textSecondary(),
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false },
                    ) {
                        if (canRename) {
                            DropdownMenuItem(
                                text = { Text("تغییر نام") },
                                onClick = {
                                    showMenu = false
                                    onRename()
                                },
                            )
                        }
                        if (canDeleteConsultants) {
                            DropdownMenuItem(
                                text = { Text("حذف آگهی‌های مشاور") },
                                onClick = {
                                    showMenu = false
                                    onDeleteConsultants()
                                },
                            )
                        }
                        if (canDeleteDisguised) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "حذف آگهی‌های مشاور پنهان",
                                        color = DfThemeColors.error(),
                                    )
                                },
                                onClick = {
                                    showMenu = false
                                    onDeleteDisguised()
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}
