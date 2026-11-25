package ir.divarfiling.mobile.core.design.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.SheetState
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppElevations
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DfModalBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    /** false = فقط با دکمه انصراف، ضربدر یا ثبت بسته می‌شود (بدون swipe یا لمس بیرون) */
    dismissOnScrimOrSwipe: Boolean = true,
    sheetState: SheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        confirmValueChange = { target ->
            dismissOnScrimOrSwipe || target != SheetValue.Hidden
        },
    ),
    content: @Composable ColumnScope.() -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = {
            if (dismissOnScrimOrSwipe) onDismissRequest()
        },
        sheetState = sheetState,
        modifier = modifier,
        containerColor = DfThemeColors.surface(),
        shape = AppShapes.Sheet,
        dragHandle = if (dismissOnScrimOrSwipe) {
            { DfSheetDragHandle() }
        } else {
            { DfSheetTopSpacer() }
        },
        properties = ModalBottomSheetProperties(
            shouldDismissOnBackPress = dismissOnScrimOrSwipe,
        ),
        tonalElevation = 0.dp,
        scrimColor = Color.Black.copy(alpha = if (DfThemeColors.isDark()) 0.55f else 0.45f),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding(),
            content = content,
        )
    }
}

/** فاصله بالای sheet وقتی handle کشیدن غیرفعال است */
@Composable
private fun DfSheetTopSpacer(modifier: Modifier = Modifier) {
    Spacer(
        modifier = modifier
            .fillMaxWidth()
            .height(AppSpacing.sm),
    )
}

@Composable
fun DfSheetDragHandle(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = AppSpacing.sm, bottom = AppSpacing.xs),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
    ) {
        Box(
            modifier = Modifier
                .width(40.dp)
                .height(4.dp)
                .clip(CircleShape)
                .background(DfThemeColors.outline().copy(alpha = 0.55f)),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color.Transparent,
                            DfThemeColors.primary().copy(alpha = 0.35f),
                            Color.Transparent,
                        ),
                    ),
                ),
        )
    }
}

@Composable
fun DfSheetScaffold(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    sectionLabel: String? = null,
    icon: ImageVector? = null,
    @DrawableRes iconRes: Int? = null,
    iconContainerColor: Color? = null,
    iconTint: Color? = null,
    onClose: (() -> Unit)? = null,
    scrollable: Boolean = true,
    // Short dialogs wrap their content; longer forms get a more usable scroll viewport.
    bodyHeightFraction: Float = 0.70f,
    footer: @Composable (() -> Unit)? = null,
    compactContent: Boolean = false,
    contentScrollKey: Any? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val configuration = LocalConfiguration.current
    val maxSheetHeight = (configuration.screenHeightDp * bodyHeightFraction.coerceIn(0.35f, 0.92f)).dp
    val scrollState = rememberScrollState()
    LaunchedEffect(contentScrollKey) { if (contentScrollKey != null) scrollState.scrollTo(0) }
    val outerModifier = if (footer != null) {
        modifier.fillMaxWidth().height(maxSheetHeight)
    } else {
        modifier.fillMaxWidth().heightIn(max = maxSheetHeight)
    }
    Column(modifier = outerModifier) {
        DfSheetHeader(
            title = title,
            subtitle = subtitle,
            sectionLabel = sectionLabel,
            icon = icon,
            iconRes = iconRes,
            iconContainerColor = iconContainerColor ?: DfThemeColors.primaryContainer(),
            iconTint = iconTint ?: DfThemeColors.primary(),
            onClose = onClose,
            compact = compactContent,
        )
        val bodyModifier = Modifier
            .weight(1f, fill = footer != null)
            .fillMaxWidth()
            .then(
                if (scrollable) {
                    Modifier.verticalScroll(scrollState)
                } else if (footer != null) {
                    Modifier.fillMaxWidth()
                } else {
                    Modifier.wrapContentHeight()
                },
            )
            .imePadding()
            .padding(horizontal = if (compactContent) AppSpacing.md else AppSpacing.lg)
            .padding(bottom = if (compactContent) AppSpacing.md else if (footer == null) AppSpacing.xl else AppSpacing.stickyBarClearance)
        Column(
            modifier = bodyModifier,
            verticalArrangement = Arrangement.spacedBy(if (compactContent) AppSpacing.sm else AppSpacing.md),
            content = content,
        )
        footer?.let {
            DfSheetFooter(content = it)
        }
    }
}

@Composable
fun DfSheetHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    sectionLabel: String? = null,
    icon: ImageVector? = null,
    @DrawableRes iconRes: Int? = null,
    iconContainerColor: Color? = null,
    iconTint: Color? = null,
    onClose: (() -> Unit)? = null,
    compact: Boolean = false,
) {
    val resolvedIconContainer = iconContainerColor ?: DfThemeColors.primaryContainer()
    val resolvedIconTint = iconTint ?: DfThemeColors.primary()
    Column(modifier = modifier.fillMaxWidth()) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (compact) 52.dp else 76.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                resolvedIconTint.copy(
                                    alpha = if (DfThemeColors.isDark()) 0.14f else 0.07f,
                                ),
                                Color.Transparent,
                            ),
                        ),
                    ),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = if (compact) AppSpacing.md else AppSpacing.lg)
                    .padding(bottom = if (compact) AppSpacing.sm else AppSpacing.md),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                verticalAlignment = if (compact) Alignment.CenterVertically else Alignment.Top,
            ) {
                when {
                    iconRes != null -> DfDecorIconBox(
                        resId = iconRes,
                        containerSize = if (compact) 40.dp else 46.dp,
                        imageSize = 28.dp,
                        background = resolvedIconContainer,
                    )
                    icon != null -> Surface(
                        shape = AppShapes.IconContainer,
                        color = resolvedIconContainer,
                        border = BorderStroke(1.dp, resolvedIconTint.copy(alpha = 0.18f)),
                        shadowElevation = 0.dp,
                        modifier = Modifier.size(if (compact) 40.dp else 46.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = resolvedIconTint,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    sectionLabel?.takeIf { !compact && it.isNotBlank() }?.let { label ->
                        Text(
                            text = label,
                            style = AppTypography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = resolvedIconTint,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Text(
                        text = title,
                        style = AppTypography.sectionTitle,
                        fontWeight = FontWeight.Bold,
                        color = DfThemeColors.textPrimary(),
                    )
                    subtitle?.takeIf { it.isNotBlank() }?.let {
                        Text(
                            text = it,
                            style = AppTypography.bodyDescription,
                            color = if (compact) DfThemeColors.textSecondary() else DfThemeColors.textMuted(),
                        )
                    }
                }
                if (onClose != null) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(
                                DfThemeColors.surface().copy(
                                    alpha = if (DfThemeColors.isDark()) 0.55f else 0.82f,
                                ),
                            ),
                    ) {
                        Icon(
                            imageVector = DfIcons.X,
                            contentDescription = "بستن",
                            tint = DfThemeColors.textMuted(),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = if (compact) AppSpacing.md else AppSpacing.lg)
                .padding(bottom = AppSpacing.sm)
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            resolvedIconTint.copy(alpha = 0.28f),
                            DfThemeColors.outline().copy(alpha = 0.12f),
                            Color.Transparent,
                        ),
                    ),
                ),
        )
    }
}

@Composable
fun DfSheetNotice(
    text: String,
    modifier: Modifier = Modifier,
    tone: DfStatusTone = DfStatusTone.Info,
    icon: ImageVector? = null,
) {
    val colors = tone.colors()
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = AppShapes.CardSmall,
        color = colors.accent.copy(alpha = if (DfThemeColors.isDark()) 0.12f else 0.08f),
        border = BorderStroke(1.dp, colors.accent.copy(alpha = 0.20f)),
        shadowElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Surface(
                shape = CircleShape,
                color = colors.accent.copy(alpha = 0.14f),
                modifier = Modifier.size(28.dp),
                shadowElevation = 0.dp,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon ?: tone.defaultIcon(),
                        contentDescription = null,
                        tint = colors.accent,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
            Text(
                text = text,
                style = AppTypography.bodyDescription,
                color = DfThemeColors.textSecondary(),
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
fun DfSheetExpandableSection(
    title: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
    ) {
        Surface(
            onClick = onToggle,
            modifier = Modifier.fillMaxWidth().semantics {
                role = Role.Button
                stateDescription = if (expanded) "باز" else "بسته"
            },
            shape = AppShapes.Chip,
            color = DfThemeColors.primaryContainer().copy(alpha = if (expanded) 0.55f else 0.35f),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AppSpacing.md, vertical = AppSpacing.sm),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = title,
                        style = AppTypography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = DfThemeColors.primary(),
                    )
                    subtitle?.takeIf { it.isNotBlank() }?.let {
                        Text(
                            text = it,
                            style = AppTypography.labelSmall,
                            color = DfThemeColors.textMuted(),
                        )
                    }
                }
                Icon(
                    imageVector = if (expanded) DfIcons.ChevronUp else DfIcons.ChevronDown,
                    contentDescription = null,
                    tint = DfThemeColors.primary(),
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        if (expanded) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                content = content,
            )
        }
    }
}

@Composable
fun DfSheetSection(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val border = BorderStroke(
        width = 0.7.dp,
        color = DfThemeColors.outlineSubtle(),
    )
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = AppShapes.CardSmall,
        color = DfThemeColors.surface(),
        border = border,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Box(
                    modifier = Modifier
                        .padding(top = 3.dp)
                        .width(3.dp)
                        .height(if (subtitle.isNullOrBlank()) 14.dp else 28.dp)
                        .clip(AppShapes.Chip)
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    DfThemeColors.primary(),
                                    DfThemeColors.primary().copy(alpha = 0.35f),
                                ),
                            ),
                        ),
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = title,
                        style = AppTypography.cardTitle,
                        fontWeight = FontWeight.Bold,
                        color = DfThemeColors.textPrimary(),
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            style = AppTypography.meta,
                            color = DfThemeColors.textMuted(),
                        )
                    }
                }
            }
            content()
        }
    }
}

@Composable
fun DfSheetFooter(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        HorizontalDivider(color = DfThemeColors.outline().copy(alpha = 0.25f))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .background(DfThemeColors.surface().copy(alpha = 0.98f))
                .padding(horizontal = AppSpacing.lg)
                .padding(top = AppSpacing.sm, bottom = AppSpacing.md),
        ) {
            content()
        }
    }
}

@Composable
fun DfSheetActions(
    primaryText: String,
    onPrimary: () -> Unit,
    modifier: Modifier = Modifier,
    primaryEnabled: Boolean = true,
    isSubmitting: Boolean = false,
    secondaryText: String = "انصراف",
    onSecondary: () -> Unit,
    destructive: Boolean = false,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (destructive) {
            Surface(
                onClick = onPrimary,
                enabled = primaryEnabled && !isSubmitting,
                modifier = Modifier.weight(1f),
                shape = AppShapes.Button,
                color = DfThemeColors.error(),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 14.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (isSubmitting) "لطفاً صبر کنید…" else primaryText,
                        style = AppTypography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                }
            }
        } else {
            DfPrimaryButton(
                text = if (isSubmitting) "لطفاً صبر کنید…" else primaryText,
                onClick = onPrimary,
                enabled = primaryEnabled && !isSubmitting,
                loading = isSubmitting,
                modifier = Modifier.weight(1f),
            )
        }
        DfGlassTextButton(
            text = secondaryText,
            onClick = onSecondary,
            enabled = !isSubmitting,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DfConfirmBottomSheet(
    title: String,
    message: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    confirmText: String = "تأیید",
    cancelText: String = "انصراف",
    destructive: Boolean = false,
    isSubmitting: Boolean = false,
    sectionLabel: String? = "فایلینگ",
    icon: ImageVector? = if (destructive) DfIcons.X else DfIcons.CircleCheck,
    /** Allows critical confirmations to require an explicit cancel action. */
    dismissOnScrimOrSwipe: Boolean = true,
) {
    val safeDismiss: () -> Unit = { if (!isSubmitting) onDismiss() }
    DfModalBottomSheet(
        onDismissRequest = safeDismiss,
        modifier = modifier,
        dismissOnScrimOrSwipe = dismissOnScrimOrSwipe && !isSubmitting,
    ) {
        DfSheetScaffold(
            title = title,
            subtitle = if (destructive) "این عملیات را با دقت تأیید کنید" else "تأیید برای ادامه",
            sectionLabel = sectionLabel,
            icon = icon,
            iconContainerColor = if (destructive) {
                DfThemeColors.errorContainer()
            } else {
                DfThemeColors.primaryContainer()
            },
            iconTint = if (destructive) DfThemeColors.error() else DfThemeColors.primary(),
            onClose = if (isSubmitting) null else safeDismiss,
            // Allow longer Persian messages and large-font layouts to scroll above the actions.
            scrollable = true,
            bodyHeightFraction = 0.52f,
            footer = {
                DfSheetActions(
                    primaryText = confirmText,
                    onPrimary = onConfirm,
                    primaryEnabled = !isSubmitting,
                    isSubmitting = isSubmitting,
                    secondaryText = cancelText,
                    onSecondary = safeDismiss,
                    destructive = destructive,
                )
            },
        ) {
            DfSheetNotice(
                text = message,
                tone = if (destructive) DfStatusTone.Error else DfStatusTone.Info,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DfSheetOptionRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    trailing: String? = null,
    destructive: Boolean = false,
) {
    val accent = when {
        destructive -> DfThemeColors.error()
        selected -> DfThemeColors.primary()
        else -> DfThemeColors.textPrimary()
    }
    val resolvedIconTint = when {
        destructive -> DfThemeColors.error()
        selected -> DfThemeColors.primary()
        else -> DfThemeColors.textMuted()
    }
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = AppShapes.Chip,
        color = when {
            destructive -> DfThemeColors.errorContainer().copy(alpha = 0.7f)
            selected -> DfThemeColors.primaryContainer().copy(alpha = 0.65f)
            else -> DfThemeColors.surfaceVariant().copy(alpha = 0.5f)
        },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.sm, vertical = AppSpacing.sm),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = resolvedIconTint,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Text(
                    text = label,
                    style = AppTypography.bodyDescription,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = accent,
                )
            }
            trailing?.let {
                Text(
                    text = it,
                    style = AppTypography.labelSmall,
                    color = if (selected) DfThemeColors.primary() else DfThemeColors.textMuted(),
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.End,
                )
            }
        }
    }
}

data class DfMoreAction(
    val label: String,
    val onClick: () -> Unit,
    val icon: ImageVector? = null,
    val destructive: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DfMoreActionsSheet(
    visible: Boolean,
    onDismiss: () -> Unit,
    actions: List<DfMoreAction>,
    title: String = "اقدامات بیشتر",
    subtitle: String? = null,
    sectionLabel: String? = null,
    icon: ImageVector? = null,
) {
    if (!visible || actions.isEmpty()) return
    DfModalBottomSheet(onDismissRequest = onDismiss) {
        DfSheetScaffold(
            title = title,
            subtitle = subtitle,
            sectionLabel = sectionLabel,
            icon = icon,
            iconContainerColor = if (icon != null) DfThemeColors.primaryContainer() else null,
            iconTint = if (icon != null) DfThemeColors.primary() else null,
            onClose = onDismiss,
            scrollable = true,
            bodyHeightFraction = 0.72f,
        ) {
            actions.forEach { action ->
                DfSheetOptionRow(
                    label = action.label,
                    selected = false,
                    onClick = {
                        onDismiss()
                        action.onClick()
                    },
                    icon = action.icon,
                    destructive = action.destructive,
                )
            }
        }
    }
}

