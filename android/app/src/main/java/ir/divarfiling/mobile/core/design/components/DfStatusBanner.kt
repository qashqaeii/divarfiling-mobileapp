package ir.divarfiling.mobile.core.design.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import ir.divarfiling.mobile.core.design.components.DfMaterialTextButton as TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors

enum class DfStatusTone {
    Success,
    Warning,
    Error,
    Info,
    Locked,
}

data class DfStatusColors(
    val container: Color,
    val content: Color,
    val accent: Color,
)

@Composable
fun DfStatusTone.colors(): DfStatusColors = when (this) {
    DfStatusTone.Success -> DfStatusColors(
        container = DfThemeColors.successContainer(),
        content = DfThemeColors.onSuccess(),
        accent = DfThemeColors.success(),
    )
    DfStatusTone.Warning -> DfStatusColors(
        container = DfThemeColors.warningContainer(),
        content = DfThemeColors.onWarning(),
        accent = DfThemeColors.warning(),
    )
    DfStatusTone.Error -> DfStatusColors(
        container = DfThemeColors.errorContainer(),
        content = DfThemeColors.onError(),
        accent = DfThemeColors.error(),
    )
    DfStatusTone.Info -> DfStatusColors(
        container = DfThemeColors.infoContainer(),
        content = DfThemeColors.onInfo(),
        accent = DfThemeColors.info(),
    )
    DfStatusTone.Locked -> DfStatusColors(
        container = DfThemeColors.lockedContainer(),
        content = DfThemeColors.onLocked(),
        accent = DfThemeColors.locked(),
    )
}

@Composable
fun DfStatusTone.defaultIcon(): ImageVector = when (this) {
    DfStatusTone.Success -> DfIcons.CircleCheck
    DfStatusTone.Warning -> DfIcons.TriangleAlert
    DfStatusTone.Error -> DfIcons.TriangleAlert
    DfStatusTone.Info -> DfIcons.Info
    DfStatusTone.Locked -> DfIcons.Lock
}

/**
 * Semantic status banner — Success / Warning / Error / Info / Locked.
 * Replaces ad-hoc error strips; [DfErrorBanner] delegates here.
 */
@Composable
fun DfStatusBanner(
    message: String,
    tone: DfStatusTone = DfStatusTone.Error,
    modifier: Modifier = Modifier,
    title: String? = null,
    icon: ImageVector? = tone.defaultIcon(),
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    val colors = tone.colors()
    Surface(
        modifier = modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
        shape = AppShapes.Banner,
        color = colors.container,
        border = BorderStroke(1.dp, colors.accent.copy(alpha = 0.18f)),
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .padding(horizontal = AppSpacing.sm, vertical = AppSpacing.xs),
        ) {
            val narrow = maxWidth.value / LocalDensity.current.fontScale.coerceAtLeast(1f) < 300f
            val action: @Composable () -> Unit = {
                if (actionLabel != null && onAction != null) {
                    TextButton(onClick = onAction) {
                        Text(
                            text = actionLabel,
                            style = AppTypography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.content,
                        )
                    }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    if (icon != null) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.padding(top = 2.dp).size(20.dp),
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        if (!title.isNullOrBlank()) {
                            Text(title, style = AppTypography.labelLarge, fontWeight = FontWeight.SemiBold, color = colors.content)
                        }
                        Text(message, style = AppTypography.bodyDescription, color = colors.content)
                    }
                    if (!narrow) action()
                }
                if (narrow && actionLabel != null && onAction != null) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) { action() }
                }
            }
        }
    }
}
