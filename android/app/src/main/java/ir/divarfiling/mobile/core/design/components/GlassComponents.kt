package ir.divarfiling.mobile.core.design.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.R
import ir.divarfiling.mobile.core.design.AppElevations
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfColors
import ir.divarfiling.mobile.core.design.DfComponentSpec
import ir.divarfiling.mobile.core.design.DfThemeColors

enum class DfGlassButtonVariant {
    Secondary,
    Primary,
    Accent,
}

@Composable
private fun liquidGlassBrush(
    variant: DfGlassButtonVariant,
    accent: Color,
): Brush {
    val isDark = DfThemeColors.isDark()
    return when (variant) {
        DfGlassButtonVariant.Secondary -> {
            if (isDark) {
                Brush.verticalGradient(
                    colors = listOf(
                        DfThemeColors.surfaceVariant().copy(alpha = 0.95f),
                        DfThemeColors.surface().copy(alpha = 0.88f),
                        DfThemeColors.surface().copy(alpha = 0.82f),
                    ),
                )
            } else {
                Brush.verticalGradient(
                    colors = listOf(
                        DfColors.GlassHighlight.copy(alpha = 0.88f),
                        Color.White.copy(alpha = 0.52f),
                        Color.White.copy(alpha = 0.38f),
                    ),
                )
            }
        }
        DfGlassButtonVariant.Primary -> androidx.compose.ui.graphics.SolidColor(DfThemeColors.primary())
        DfGlassButtonVariant.Accent -> androidx.compose.ui.graphics.SolidColor(
            dfButtonPalette(dfAccentButtonKind(accent), isDark).container
        )
    }
}

@Composable
private fun liquidGlassBorderColor(
    variant: DfGlassButtonVariant,
    accent: Color,
): Color = when (variant) {
    DfGlassButtonVariant.Secondary -> {
        if (DfThemeColors.isDark()) DfThemeColors.outlineSubtle() else DfColors.GlassBorder
    }
    DfGlassButtonVariant.Primary -> Color.White.copy(alpha = if (DfThemeColors.isDark()) 0.28f else 0.52f)
    DfGlassButtonVariant.Accent -> accent.copy(alpha = if (DfThemeColors.isDark()) 0.35f else 0.42f)
}

@Composable
fun Modifier.liquidGlassSurface(
    shape: Shape,
    variant: DfGlassButtonVariant = DfGlassButtonVariant.Secondary,
    accent: Color = DfColors.Purple,
    elevation: Dp = AppElevations.subtle,
    enabled: Boolean = true,
): Modifier {
    val shadowColor = when (variant) {
        DfGlassButtonVariant.Primary -> DfThemeColors.primary().copy(alpha = 0.28f)
        DfGlassButtonVariant.Accent -> accent.copy(alpha = 0.2f)
        DfGlassButtonVariant.Secondary -> DfThemeColors.shadow()
    }
    val disabledBrush = androidx.compose.ui.graphics.SolidColor(DfThemeColors.surfaceVariant())
    return this
        .shadow(
            elevation = if (enabled) elevation else AppElevations.none,
            shape = shape,
            ambientColor = shadowColor,
            spotColor = shadowColor,
        )
        .clip(shape)
        .background(
            if (enabled) {
                liquidGlassBrush(variant = variant, accent = accent)
            } else {
                disabledBrush
            },
        )
        .border(
            width = 1.dp,
            color = if (enabled) {
                liquidGlassBorderColor(variant = variant, accent = accent)
            } else {
                DfThemeColors.outlineSubtle().copy(alpha = 0.35f)
            },
            shape = shape,
        )
}

/**
 * Fixed mobile workspace canvas — portrait assets from
 * `androidBG.webp` / `androidBG-DARK.webp` (Quiet Luxury, clear center for UI).
 */
@Composable
fun DfLiquidBackground(modifier: Modifier = Modifier) {
    val isDark = DfThemeColors.isDark()
    val bg = DfThemeColors.background()
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bg),
    ) {
        Image(
            painter = painterResource(
                if (isDark) R.drawable.bg_workspace_dark else R.drawable.bg_workspace_light,
            ),
            contentDescription = null,
            // Portrait assets — Crop preserves framing without stretch
            contentScale = ContentScale.Crop,
            alignment = Alignment.Center,
            modifier = Modifier.fillMaxSize(),
        )
        // Whisper scrub so cards stay readable; art stays visible in corners
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = if (isDark) {
                            listOf(
                                bg.copy(alpha = 0.28f),
                                bg.copy(alpha = 0.18f),
                                bg.copy(alpha = 0.36f),
                            )
                        } else {
                            listOf(
                                bg.copy(alpha = 0.06f),
                                Color.Transparent,
                                bg.copy(alpha = 0.10f),
                            )
                        },
                    ),
                ),
        )
    }
}

@Composable
fun DfGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .liquidGlassSurface(shape = shape, elevation = AppElevations.floating)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onClick,
                    )
                } else {
                    Modifier
                },
            )
            .padding(AppSpacing.cardPadding),
    ) {
        content()
    }
}

@Composable
fun DfGlassButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    selected: Boolean = false,
    accent: Color = DfColors.Purple,
    variant: DfGlassButtonVariant = DfGlassButtonVariant.Secondary,
    enabled: Boolean = true,
) {
    val kind = when {
        variant == DfGlassButtonVariant.Primary -> DfButtonKind.Primary
        selected || variant == DfGlassButtonVariant.Accent -> dfAccentButtonKind(accent)
        else -> DfButtonKind.Secondary
    }
    DfUnifiedButton(text, onClick, modifier, kind, enabled = enabled, compact = true, icon = icon)
}

@Composable
fun DfGlassIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: DfGlassButtonVariant = DfGlassButtonVariant.Secondary,
    accent: Color = DfColors.Purple,
    size: Dp = 40.dp,
    iconSize: Dp = 20.dp,
) {
    val kind = when (variant) {
        DfGlassButtonVariant.Primary -> DfButtonKind.Primary
        DfGlassButtonVariant.Accent -> dfAccentButtonKind(accent)
        DfGlassButtonVariant.Secondary -> DfButtonKind.Secondary
    }
    val palette = dfButtonPalette(kind, DfThemeColors.isDark())
    androidx.compose.material3.Surface(
        onClick = onClick, modifier = modifier.size(size.coerceAtLeast(48.dp)),
        shape = AppShapes.Button, color = palette.container, contentColor = palette.content,
        border = palette.border?.let { androidx.compose.foundation.BorderStroke(1.dp, it) },
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription, Modifier.size(iconSize))
        }
    }
}

@Composable
fun DfGlassTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accent: Color = DfColors.Purple,
    compact: Boolean = false,
    enabled: Boolean = true,
) {
    DfUnifiedButton(text, onClick, modifier, if (dfAccentButtonKind(accent) == DfButtonKind.Destructive) DfButtonKind.Destructive else DfButtonKind.Secondary,
        enabled = enabled, compact = compact)
}

@Composable
fun DfGlassChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = dfButtonPalette(if (selected) DfButtonKind.Tonal else DfButtonKind.Secondary, DfThemeColors.isDark())
    androidx.compose.material3.Surface(
        onClick = onClick, modifier = modifier.defaultMinSize(minHeight = 48.dp),
        shape = AppShapes.Chip, color = palette.container, contentColor = palette.content,
        border = palette.border?.let { androidx.compose.foundation.BorderStroke(1.dp, it) },
    ) {
        Box(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
            Text(text, style = AppTypography.labelLarge, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium)
        }
    }
}

@Composable
fun DfGlassTopBar(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    action: @Composable (() -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .liquidGlassSurface(shape = AppShapes.GlassSmall, elevation = AppElevations.raised)
            .padding(horizontal = 4.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        DfGlassButton(text = "بازگشت", onClick = onBack, icon = null)
        Text(
            title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp),
            maxLines = 1,
        )
        if (action != null) {
            action()
        } else {
            Box(Modifier.padding(end = 8.dp))
        }
    }
}

@Composable
fun DfConfidenceRing(
    score: Int,
    label: String,
    hint: String?,
    modifier: Modifier = Modifier,
) {
    val progress = (score.coerceIn(0, 100)) / 100f
    DfGlassCard(modifier = modifier) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .padding(4.dp)
                    .height(88.dp)
                    .width(88.dp),
            ) {
                androidx.compose.foundation.Canvas(Modifier.matchParentSize()) {
                    val stroke = 10.dp.toPx()
                    drawArc(
                        color = DfColors.SurfaceVariant,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(
                            width = stroke,
                            cap = androidx.compose.ui.graphics.StrokeCap.Round,
                        ),
                    )
                    drawArc(
                        brush = Brush.sweepGradient(listOf(DfColors.Purple, DfColors.Blue, DfColors.Purple)),
                        startAngle = -90f,
                        sweepAngle = 360f * progress,
                        useCenter = false,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(
                            width = stroke,
                            cap = androidx.compose.ui.graphics.StrokeCap.Round,
                        ),
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("$score%", fontWeight = FontWeight.Bold, color = DfColors.PurpleDark)
                    Text("امتیاز", style = MaterialTheme.typography.labelSmall, color = DfColors.TextMuted)
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(label, fontWeight = FontWeight.SemiBold)
                hint?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = DfColors.TextSecondary)
                }
            }
        }
    }
}
