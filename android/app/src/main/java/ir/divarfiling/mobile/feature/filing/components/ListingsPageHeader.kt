package ir.divarfiling.mobile.feature.filing.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfPremiumDropdownMenu
import ir.divarfiling.mobile.core.design.components.DfPremiumDropdownMenuItem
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
    val iconTint = DfThemeColors.textSecondary()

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
                .padding(start = 4.dp, end = 4.dp, top = 10.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(44.dp)
                    .semantics { contentDescription = "بازگشت" },
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "بازگشت",
                    tint = iconTint,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = "فایلینگ",
                    style = AppTypography.labelSmall.copy(letterSpacing = 0.4.sp),
                    fontWeight = FontWeight.SemiBold,
                    color = DfThemeColors.primary(),
                    maxLines = 1,
                )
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
                        modifier = Modifier
                            .size(44.dp)
                            .semantics { contentDescription = "عملیات فایل" },
                    ) {
                        Icon(
                            imageVector = DfIcons.MoreVertical,
                            contentDescription = "عملیات فایل",
                            tint = iconTint,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    DfPremiumDropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false },
                    ) {
                        if (canRename) {
                            DfPremiumDropdownMenuItem(
                                text = "تغییر نام",
                                leadingIcon = DfIcons.Pencil,
                                onClick = {
                                    showMenu = false
                                    onRename()
                                },
                            )
                        }
                        if (canDeleteConsultants) {
                            DfPremiumDropdownMenuItem(
                                text = "حذف آگهی‌های مشاور",
                                leadingIcon = DfIcons.Trash,
                                destructive = true,
                                onClick = {
                                    showMenu = false
                                    onDeleteConsultants()
                                },
                            )
                        }
                        if (canDeleteDisguised) {
                            DfPremiumDropdownMenuItem(
                                text = "حذف آگهی‌های مشاور پنهان",
                                leadingIcon = DfIcons.Trash,
                                destructive = true,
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
