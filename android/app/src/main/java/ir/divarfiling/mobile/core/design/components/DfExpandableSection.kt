package ir.divarfiling.mobile.core.design.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.semantics.Role
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfIcons

@Composable
fun DfExpandableSection(
    title: String,
    badge: String? = null,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val motion = LocalDfMotionAllowed.current
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(if (motion) 250 else 0),
        label = "chevronRotation",
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.screenHorizontal),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    .clickable(role = Role.Button, onClick = onToggle)
                    .semantics { stateDescription = if (expanded) "باز" else "بسته" },
            ) {
                Text(
                    title,
                    style = AppTypography.sectionTitle,
                    color = DfThemeColors.textPrimary(),
                    modifier = Modifier.weight(1f, fill = false),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                badge?.let {
                    DfBadge(text = it, color = DfThemeColors.primaryContainer(), textColor = DfThemeColors.onPrimaryContainer())
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (actionLabel != null && onAction != null) {
                    ir.divarfiling.mobile.core.design.components.DfMaterialTextButton(onClick = onAction) {
                        Text(actionLabel, color = DfThemeColors.primary(), modifier = Modifier.widthIn(max = 100.dp), maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                }
                androidx.compose.material3.IconButton(onClick = onToggle, modifier = Modifier.semantics { stateDescription = if (expanded) "باز" else "بسته" }) {
                    Icon(
                        DfIcons.ChevronDown,
                        contentDescription = if (expanded) "بستن" else "باز کردن",
                        modifier = Modifier
                            .size(22.dp)
                            .rotate(rotation),
                        tint = DfThemeColors.textSecondary(),
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = expanded,
            enter = if (motion) expandVertically() + fadeIn(tween(250)) else EnterTransition.None,
            exit = if (motion) shrinkVertically() + fadeOut(tween(200)) else ExitTransition.None,
        ) {
            Column(
                modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
            ) {
                DfPremiumCard { content() }
            }
        }
    }
}
