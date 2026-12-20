package ir.divarfiling.mobile.feature.postcall.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import ir.divarfiling.mobile.core.design.components.DfMaterialTextButton as TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfPrimaryButton
import ir.divarfiling.mobile.core.network.PostCallContactBriefDto
import ir.divarfiling.mobile.feature.postcall.PostCallCallMetadata
import ir.divarfiling.mobile.feature.postcall.PostCallUiCopy
import ir.divarfiling.mobile.feature.postcall.PostCallUiMode

@Composable
fun PostCallCompactCard(
    metadata: PostCallCallMetadata,
    mode: PostCallUiMode,
    contact: PostCallContactBriefDto?,
    displayName: String?,
    onDismiss: () -> Unit,
    onPrimaryAction: () -> Unit,
    onRetryResolve: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val visual = PostCallCallKindVisuals.forKind(metadata.callEndKind)
    val phone = metadata.phone
    val title = displayName?.takeIf { it.isNotBlank() } ?: phone
    val showPhoneSubtitle = displayName != null && displayName.isNotBlank()
    val statusLabel = PostCallUiCopy.crmStatusLabel(mode)
    // The call type is already shown in the prominent chip; do not repeat it.
    val contextLine = PostCallUiCopy.formatCallContextLine(metadata)
        .removePrefix(PostCallUiCopy.callKindShort(metadata.callEndKind))
        .trimStart(' ', '·')
    val primaryText = PostCallUiCopy.compactPrimaryCta(mode, metadata.callEndKind)
    val isLoading = mode == PostCallUiMode.Loading
    val primaryEnabled = !isLoading
    val onPrimary = when (mode) {
        PostCallUiMode.Error -> onRetryResolve
        PostCallUiMode.Invalid -> onDismiss
        else -> onPrimaryAction
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(18.dp), clip = false),
        shape = RoundedCornerShape(18.dp),
        color = DfThemeColors.surface(),
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            ) {
                Text(
                    "دستیار پس از تماس · ${visual.kindLabel}",
                    style = AppTypography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = visual.accent,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        modifier = Modifier.size(26.dp),
                        color = androidx.compose.ui.graphics.Color.Transparent,
                    ) {
                        Icon(
                            visual.icon,
                            contentDescription = null,
                            tint = visual.accent,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = AppSpacing.sm),
                    ) {
                        Text(
                            title,
                            style = AppTypography.cardTitle.copy(textDirection = if (showPhoneSubtitle) TextDirection.Content else TextDirection.Ltr),
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (showPhoneSubtitle) {
                            Text(
                                phone,
                                style = AppTypography.labelSmall.copy(textDirection = TextDirection.Ltr),
                                fontWeight = FontWeight.Bold,
                                color = DfThemeColors.textPrimary(),
                                maxLines = 1,
                            )
                        }
                        if (contextLine.isNotBlank()) {
                            Text(
                                contextLine,
                                style = AppTypography.labelSmall,
                                fontWeight = FontWeight.Medium,
                                color = DfThemeColors.textSecondary(),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(top = AppSpacing.xxs),
                            )
                        }
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                        Icon(DfIcons.X, contentDescription = "بستن پیشنهاد پس از تماس",
                            tint = DfThemeColors.textSecondary())
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = androidx.compose.ui.graphics.Color.Transparent,
                    ) {
                        Text(
                            statusLabel,
                            modifier = Modifier.padding(horizontal = 0.dp, vertical = 2.dp),
                            style = AppTypography.labelSmall,
                            color = statusBadgeTextColor(mode),
                        )
                    }
                    contact?.customerType?.takeIf { it.isNotBlank() }?.let {
                        Text(
                            it,
                            style = AppTypography.labelSmall,
                            color = DfThemeColors.textSecondary(),
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (isLoading) {
                        Row(
                            modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 1.5.dp, color = DfThemeColors.textSecondary())
                            Text("در حال بررسی مخاطب…", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                        }
                    } else {
                        DfPrimaryButton(
                            text = primaryText,
                            onClick = onPrimary,
                            enabled = primaryEnabled,
                            compact = false,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (mode != PostCallUiMode.Invalid && mode != PostCallUiMode.Error) {
                        TextButton(onClick = onDismiss) {
                            Text("بعداً", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun statusBadgeColor(mode: PostCallUiMode, visual: PostCallCallKindVisual) = when (mode) {
    PostCallUiMode.Existing -> visual.container
    PostCallUiMode.New -> DfThemeColors.surfaceVariant().copy(alpha = 0.7f)
    PostCallUiMode.Ambiguous -> DfThemeColors.surfaceVariant().copy(alpha = 0.7f)
    PostCallUiMode.Error -> DfThemeColors.errorContainer()
    PostCallUiMode.Invalid -> DfThemeColors.errorContainer()
    PostCallUiMode.Loading -> DfThemeColors.surfaceVariant().copy(alpha = 0.5f)
}

@Composable
private fun statusBadgeTextColor(mode: PostCallUiMode) = when (mode) {
    PostCallUiMode.Existing -> DfThemeColors.success()
    PostCallUiMode.Error, PostCallUiMode.Invalid -> DfThemeColors.onError()
    else -> DfThemeColors.textSecondary()
}
