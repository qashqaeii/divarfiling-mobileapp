package ir.divarfiling.mobile.core.design.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.*

enum class DfButtonKind { Primary, Secondary, Tonal, Success, Warning, Info, Destructive, DestructiveFilled, Text }

data class DfButtonPalette(val container: Color, val content: Color, val border: Color? = null)

/** Opaque, theme-aware colors; never blend action text into the workspace artwork. */
fun dfButtonPalette(kind: DfButtonKind, dark: Boolean, enabled: Boolean = true): DfButtonPalette {
    if (!enabled) return DfButtonPalette(
        if (kind == DfButtonKind.Text) Color.Transparent else if (dark) AppColors.Dark.SurfaceVariant else AppColors.SurfaceVariant,
        if (dark) AppColors.Dark.TextSecondary else AppColors.TextSecondary,
    )
    return when (kind) {
        DfButtonKind.Primary -> DfButtonPalette(
            if (dark) AppColors.Dark.Purple else AppColors.Purple,
            if (dark) Color(0xFF1E1B4B) else Color.White)
        DfButtonKind.Secondary -> DfButtonPalette(
            if (dark) AppColors.Dark.Surface else AppColors.Surface,
            if (dark) AppColors.Dark.TextPrimary else AppColors.TextPrimary,
            Color(0xFF64748B))
        DfButtonKind.Tonal -> DfButtonPalette(
            if (dark) AppColors.Dark.PurpleContainer else AppColors.PurpleContainer,
            if (dark) AppColors.Dark.OnPurpleContainer else AppColors.PurpleDark)
        DfButtonKind.Success -> DfButtonPalette(if (dark) AppColors.Dark.SuccessContainer else AppColors.SuccessContainer, if (dark) AppColors.Dark.OnSuccess else AppColors.OnSuccess)
        DfButtonKind.Warning -> DfButtonPalette(if (dark) AppColors.Dark.WarningContainer else AppColors.WarningContainer, if (dark) AppColors.Dark.OnWarning else AppColors.OnWarning)
        DfButtonKind.Info -> DfButtonPalette(if (dark) AppColors.Dark.InfoContainer else AppColors.InfoContainer, if (dark) AppColors.Dark.OnInfo else AppColors.OnInfo)
        DfButtonKind.Destructive -> DfButtonPalette(
            if (dark) AppColors.Dark.ErrorContainer else AppColors.ErrorContainer,
            if (dark) AppColors.Dark.OnError else AppColors.OnError)
        DfButtonKind.DestructiveFilled -> DfButtonPalette(
            if (dark) Color(0xFFFDA4AF) else Color(0xFFBE123C),
            if (dark) Color(0xFF450A0A) else Color.White)
        DfButtonKind.Text -> DfButtonPalette(Color.Transparent,
            if (dark) AppColors.Dark.Purple else AppColors.PurpleDark)
    }
}

@Composable
internal fun dfAccentButtonKind(accent: Color): DfButtonKind = when (accent) {
    AppColors.Rose, AppColors.Dark.Rose, AppColors.OnError, AppColors.Dark.OnError -> DfButtonKind.Destructive
    AppColors.Green, AppColors.Dark.Green, AppColors.OnSuccess, AppColors.Dark.OnSuccess -> DfButtonKind.Success
    AppColors.Amber, AppColors.Dark.Amber, AppColors.OnWarning, AppColors.Dark.OnWarning -> DfButtonKind.Warning
    AppColors.Blue, AppColors.Dark.Blue, AppColors.OnInfo, AppColors.Dark.OnInfo -> DfButtonKind.Info
    else -> DfButtonKind.Tonal
}

/** Shared implementation for text-bearing app actions. Native ripple, disabled semantics
 * and touch sizing are retained; legacy public component names delegate here. */
@Composable
fun DfUnifiedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    kind: DfButtonKind = DfButtonKind.Primary,
    enabled: Boolean = true,
    loading: Boolean = false,
    compact: Boolean = false,
    icon: ImageVector? = null,
    leading: (@Composable () -> Unit)? = null,
) {
    val palette = dfButtonPalette(kind, DfThemeColors.isDark(), enabled && !loading)
    val disabled = dfButtonPalette(kind, DfThemeColors.isDark(), false)
    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        modifier = modifier.heightIn(min = (if (compact) DfComponentSpec.CompactButtonMinHeightDp else DfComponentSpec.PrimaryButtonMinHeightDp).dp),
        shape = AppShapes.Button,
        colors = ButtonDefaults.buttonColors(
            containerColor = palette.container,
            contentColor = palette.content,
            disabledContainerColor = disabled.container,
            disabledContentColor = disabled.content,
        ),
        border = palette.border?.let { BorderStroke(1.dp, it) },
        elevation = null,
        contentPadding = PaddingValues(horizontal = if (compact) 12.dp else 16.dp, vertical = 10.dp),
    ) {
        if (loading) {
            CircularProgressIndicator(Modifier.size(18.dp), color = disabled.content, strokeWidth = 2.dp)
            Spacer(Modifier.width(8.dp))
        } else if (leading != null || icon != null) {
            if (leading != null) leading() else icon?.let { Icon(it, null, Modifier.size(18.dp)) }
            Spacer(Modifier.width(8.dp))
        }
        Text(if (loading) "در حال انجام…" else text, style = if (compact) AppTypography.labelLarge else AppTypography.button,
            fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
    }
}

@Composable
fun DfUnifiedSheetActions(
    primaryText: String,
    onPrimary: () -> Unit,
    modifier: Modifier = Modifier,
    primaryEnabled: Boolean = true,
    isSubmitting: Boolean = false,
    secondaryText: String = "انصراف",
    onSecondary: () -> Unit,
    destructive: Boolean = false,
) {
    BoxWithConstraints(modifier.fillMaxWidth()) {
        if (maxWidth < 280.dp || androidx.compose.ui.platform.LocalDensity.current.fontScale >= 1.5f) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                DfUnifiedButton(primaryText, onPrimary, Modifier.fillMaxWidth(), if (destructive) DfButtonKind.DestructiveFilled else DfButtonKind.Primary,
                    enabled = primaryEnabled, loading = isSubmitting)
                DfUnifiedButton(secondaryText, onSecondary, Modifier.fillMaxWidth(), DfButtonKind.Secondary, enabled = !isSubmitting)
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                DfUnifiedButton(primaryText, onPrimary, Modifier.weight(1.8f), if (destructive) DfButtonKind.DestructiveFilled else DfButtonKind.Primary,
                    enabled = primaryEnabled, loading = isSubmitting)
                DfUnifiedButton(secondaryText, onSecondary, Modifier.weight(1f), DfButtonKind.Secondary, enabled = !isSubmitting)
            }
        }
    }
}
