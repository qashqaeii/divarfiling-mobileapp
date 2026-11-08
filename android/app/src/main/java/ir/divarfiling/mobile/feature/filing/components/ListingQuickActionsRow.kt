package ir.divarfiling.mobile.feature.filing.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfComponentSpec
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.DivarFilingTheme
import ir.divarfiling.mobile.core.design.components.DfMoreAction
import ir.divarfiling.mobile.core.design.components.DfMoreActionsSheet

@Composable
fun ListingQuickActionsRow(
    onSendToContact: () -> Unit,
    onShare: () -> Unit,
    onOwnerPhone: () -> Unit,
    onWhatsAppShare: () -> Unit,
    onOpenDivar: (() -> Unit)?,
    onSetReminder: () -> Unit,
    onSaveAsPersonal: () -> Unit,
    onOpenAi: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null,
    showSaveAsPersonal: Boolean = true,
    modifier: Modifier = Modifier,
    embedded: Boolean = false,
) {
    var showMore by remember { mutableStateOf(false) }
    val visible = listOf(
        QuickActionSpec(
            label = "ارسال",
            icon = DfIcons.UserPlus,
            tint = DfThemeColors.primary(),
            background = DfThemeColors.primary().copy(alpha = 0.12f),
            onClick = onSendToContact,
        ),
        QuickActionSpec(
            label = "اشتراک",
            icon = DfIcons.Share2,
            tint = DfThemeColors.textSecondary(),
            background = DfThemeColors.surfaceVariant().copy(alpha = 0.55f),
            onClick = onShare,
        ),
        QuickActionSpec(
            label = "تلفن مالک",
            icon = DfIcons.Phone,
            tint = DfThemeColors.success(),
            background = DfThemeColors.success().copy(alpha = 0.12f),
            onClick = onOwnerPhone,
        ),
        QuickActionSpec(
            label = "بیشتر",
            icon = DfIcons.MoreVertical,
            tint = DfThemeColors.textSecondary(),
            background = DfThemeColors.surfaceVariant().copy(alpha = 0.55f),
            onClick = { showMore = true },
        ),
    )
    val moreActions = buildList {
        add(DfMoreAction("واتساپ", onWhatsAppShare, DfIcons.MessageCircle))
        add(DfMoreAction("یادآور", onSetReminder, DfIcons.Bell))
        if (showSaveAsPersonal) add(DfMoreAction("ذخیره شخصی", onSaveAsPersonal, DfIcons.ClipboardList))
        onOpenAi?.let { add(DfMoreAction("دستیار AI", it, DfIcons.Sparkles)) }
        onOpenDivar?.let { add(DfMoreAction("مشاهده در دیوار", it, DfIcons.ExternalLink)) }
        onDelete?.let { add(DfMoreAction("حذف آگهی", it, DfIcons.Trash, destructive = true)) }
    }

    val rowContent: @Composable () -> Unit = {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = if (embedded) AppSpacing.xs else AppSpacing.sm,
                    vertical = if (embedded) AppSpacing.xs else AppSpacing.sm,
                ),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Top,
        ) {
            visible.forEach { action ->
                ListingQuickActionButton(
                    label = action.label,
                    icon = action.icon,
                    iconRes = action.iconRes,
                    tintIconRes = action.tintIconRes,
                    tint = action.tint,
                    background = action.background,
                    onClick = action.onClick,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
    if (embedded) {
        Box(modifier = modifier.fillMaxWidth()) { rowContent() }
    } else {
        Surface(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.screenHorizontal),
            shape = FilingChrome.shape,
            color = FilingChrome.surface(),
            border = FilingChrome.border(),
            shadowElevation = FilingChrome.elevation,
            content = { rowContent() },
        )
    }
    DfMoreActionsSheet(
        visible = showMore,
        onDismiss = { showMore = false },
        actions = moreActions,
    )
}

private data class QuickActionSpec(
    val label: String,
    val tint: Color,
    val background: Color,
    val onClick: () -> Unit,
    val icon: ImageVector? = null,
    val iconRes: Int? = null,
    val tintIconRes: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ListingQuickActionButton(
    label: String,
    tint: Color,
    background: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    iconRes: Int? = null,
    tintIconRes: Boolean = false,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(7.dp),
        modifier = modifier.padding(horizontal = 2.dp),
    ) {
        Surface(
            onClick = onClick,
            shape = CircleShape,
            color = background,
            shadowElevation = 0.dp,
            modifier = Modifier
                .size(48.dp)
                .defaultMinSize(
                    minWidth = DfComponentSpec.MinTouchTargetDp.dp,
                    minHeight = DfComponentSpec.MinTouchTargetDp.dp,
                ),
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                when {
                    icon != null -> Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = tint,
                        modifier = Modifier.size(20.dp),
                    )
                    iconRes != null && tintIconRes -> Icon(
                        painter = painterResource(iconRes),
                        contentDescription = label,
                        tint = tint,
                        modifier = Modifier.size(20.dp),
                    )
                    iconRes != null -> Image(
                        painter = painterResource(iconRes),
                        contentDescription = label,
                        modifier = Modifier.size(20.dp),
                        contentScale = ContentScale.Fit,
                    )
                }
            }
        }
        Text(
            text = label,
            style = AppTypography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = DfThemeColors.textPrimary(),
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun ListingQuickActionsRowPreview() {
    DivarFilingTheme {
        ListingQuickActionsRow(
            onSendToContact = {},
            onShare = {},
            onOwnerPhone = {},
            onWhatsAppShare = {},
            onOpenDivar = {},
            onSetReminder = {},
            onSaveAsPersonal = {},
        )
    }
}
