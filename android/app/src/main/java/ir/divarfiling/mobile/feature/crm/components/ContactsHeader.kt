package ir.divarfiling.mobile.feature.crm.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppColors
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.DivarFilingTheme
import ir.divarfiling.mobile.core.design.components.dfReveal
import ir.divarfiling.mobile.core.design.components.rememberDfReveal
import ir.divarfiling.mobile.feature.filing.components.FilingChrome

@Composable
fun ContactsHeader(
    userName: String,
    notificationCount: Int,
    onNotificationsClick: () -> Unit,
    onMenuClick: () -> Unit,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    subtitle: String? = null,
    title: String = "مخاطبین",
    onAddContact: (() -> Unit)? = null,
    onVoiceAssistant: (() -> Unit)? = null,
) {
    val firstName = userName.trim().substringBefore(' ').ifBlank { userName.trim() }
    val reveal = rememberDfReveal(index = 0, offsetY = 8f, initialScale = 0.985f)
    val resolvedSubtitle = subtitle?.takeIf { it.isNotBlank() } ?: buildString {
        append("مدیریت مخاطب و پیگیری روزانه")
        if (firstName.isNotBlank()) append(" · $firstName")
    }
    val iconTint = DfThemeColors.textSecondary()

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = AppSpacing.screenHorizontal)
            .padding(top = AppSpacing.xs, bottom = AppSpacing.xxs)
            .dfReveal(reveal),
        shape = FilingChrome.shape,
        color = FilingChrome.surface(),
        shadowElevation = 0.dp,
        border = androidx.compose.foundation.BorderStroke(0.7.dp, DfThemeColors.outlineSubtle().copy(alpha = 0.45f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.md, vertical = AppSpacing.xxs),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (onBack != null) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .semantics { contentDescription = "بازگشت" },
                ) {
                    Icon(
                        imageVector = DfIcons.ChevronLeft,
                        contentDescription = "بازگشت",
                        tint = iconTint,
                        modifier = Modifier.size(20.dp),
                    )
                }
            } else {
                Icon(
                    imageVector = DfIcons.Users,
                    contentDescription = null,
                    tint = DfThemeColors.primary(),
                    modifier = Modifier
                        .size(22.dp)
                        .graphicsLayer {
                            alpha = 0.55f + (reveal.alpha * 0.45f)
                            scaleX = 0.92f + (reveal.scale * 0.08f)
                            scaleY = 0.92f + (reveal.scale * 0.08f)
                        },
                )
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
                Text(
                    text = resolvedSubtitle,
                    style = AppTypography.meta,
                    color = DfThemeColors.textSecondary(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (onAddContact != null) {
                IconButton(onClick = onAddContact, modifier = Modifier.size(40.dp)) {
                    Icon(DfIcons.UserPlus, contentDescription = "مخاطب جدید",
                        tint = DfThemeColors.primary(), modifier = Modifier.size(21.dp))
                }
            }
            if (onVoiceAssistant != null) {
                IconButton(onClick = onVoiceAssistant, modifier = Modifier.size(40.dp)) {
                    Icon(DfIcons.Mic, contentDescription = "دستیار صوتی مخاطبین",
                        tint = iconTint, modifier = Modifier.size(21.dp))
                }
            }
            ContactsHeaderBellButton(
                notificationCount = notificationCount,
                iconTint = iconTint,
                onClick = onNotificationsClick,
            )
            IconButton(
                onClick = onMenuClick,
                modifier = Modifier
                    .size(40.dp)
                    .semantics { contentDescription = "تنظیمات و گزینه‌ها" },
            ) {
                Icon(
                    imageVector = DfIcons.MoreVertical,
                    contentDescription = "گزینه‌ها",
                    tint = iconTint,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun ContactsHeaderBellButton(
    notificationCount: Int,
    iconTint: Color,
    onClick: () -> Unit,
) {
    Box {
        IconButton(
            onClick = onClick,
            modifier = Modifier.size(40.dp),
        ) {
            Icon(
                imageVector = DfIcons.Bell,
                contentDescription = "اعلان‌ها",
                tint = iconTint,
                modifier = Modifier.size(20.dp),
            )
        }
        if (notificationCount > 0) {
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-2).dp, y = 6.dp)
                    .defaultMinSize(minWidth = 18.dp, minHeight = 18.dp),
                shape = CircleShape,
                color = DfThemeColors.error(),
            ) {
                Text(
                    text = if (notificationCount > 9) {
                        "۹+"
                    } else {
                        DateUtils.toPersianDigits(notificationCount.toString())
                    },
                    style = AppTypography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.Surface,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun ContactsHeaderPreview() {
    DivarFilingTheme {
        ContactsHeader(
            userName = "حسین",
            notificationCount = 9,
            onNotificationsClick = {},
            onMenuClick = {},
            subtitle = "۲۴۸ مخاطب جاری",
        )
    }
}
