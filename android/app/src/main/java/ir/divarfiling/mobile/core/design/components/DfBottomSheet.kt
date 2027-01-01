package ir.divarfiling.mobile.core.design.components

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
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
private fun rememberDfModalSheetState(dismissible: Boolean): SheetState {
    val currentDismissible = rememberUpdatedState(dismissible)
    return rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        confirmValueChange = { target -> currentDismissible.value || target != SheetValue.Hidden },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DfModalBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    /** false = فقط با دکمه انصراف، ضربدر یا ثبت بسته می‌شود (بدون swipe یا لمس بیرون) */
    dismissOnScrimOrSwipe: Boolean = true,
    sheetState: SheetState = rememberDfModalSheetState(dismissOnScrimOrSwipe),
    content: @Composable ColumnScope.() -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = {
            if (dismissOnScrimOrSwipe) onDismissRequest()
        },
        sheetState = sheetState,
        modifier = modifier,
        sheetMaxWidth = 640.dp,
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
            .padding(top = AppSpacing.xxs, bottom = AppSpacing.xxs),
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
    bodyHeightFraction: Float = 0.82f,
    footer: @Composable (() -> Unit)? = null,
    compactContent: Boolean = false,
    contentScrollKey: Any? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val configuration = LocalConfiguration.current
    val density = LocalDensity.current
    val fontScale = density.fontScale
    val imeInsets = WindowInsets.ime
    val keyboardVisible by remember(imeInsets, density) {
        derivedStateOf { imeInsets.getBottom(density) > 0 }
    }
    val scrollState = rememberScrollState()
    LaunchedEffect(contentScrollKey) { if (contentScrollKey != null) scrollState.scrollTo(0) }

    // Use the modal's measured constraints, not just the physical display size:
    // keyboard, multi-window, display zoom and OEM insets can all shrink this space.
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val availableHeight = maxHeight
        val policy = resolveSheetViewport(
            availableHeightDp = availableHeight.value,
            fontScale = fontScale,
            keyboardVisible = keyboardVisible,
            scrollable = scrollable,
        )
        val compactHeader = compactContent || policy.compactHeader
        val horizontalInset = if (compactHeader || maxWidth < 360.dp) AppSpacing.sm else AppSpacing.md
        val maxSheetHeight = resolveSheetHeightDp(
            availableHeightDp = availableHeight.value,
            screenHeightDp = configuration.screenHeightDp.toFloat(),
            bodyHeightFraction = bodyHeightFraction,
            compactHeader = policy.compactHeader,
        ).dp
        val outerModifier = if (footer != null && !scrollable) {
            Modifier.fillMaxWidth().height(maxSheetHeight)
        } else {
            Modifier.fillMaxWidth().heightIn(max = maxSheetHeight)
        }
        val header: @Composable () -> Unit = {
            DfSheetHeader(
                title = title,
                subtitle = if (policy.compactHeader) null else subtitle,
                sectionLabel = if (policy.compactHeader) null else sectionLabel,
                icon = if (policy.compactHeader) null else icon,
                iconRes = if (policy.compactHeader) null else iconRes,
                iconContainerColor = iconContainerColor ?: DfThemeColors.primaryContainer(),
                iconTint = iconTint ?: DfThemeColors.primary(),
                onClose = onClose,
                compact = compactHeader,
            )
        }

        Column(modifier = outerModifier) {
            if (!policy.scrollEntireSheet) header()

            // Keep the SAME bounded scroll node and form subtree across keyboard
            // transitions. Moving verticalScroll between ancestors detaches the
            // old relocation target while the IME is trying to reveal its caret.
            // Only the stateless header/footer move, never the active editor.
            Column(
                modifier = Modifier
                    .weight(1f, fill = footer != null && !scrollable)
                    .fillMaxWidth()
                    .then(if (scrollable) Modifier.verticalScroll(scrollState) else Modifier),
            ) {
                if (policy.scrollEntireSheet) header()
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (!scrollable && footer != null) Modifier.weight(1f)
                            else if (!scrollable) Modifier.wrapContentHeight()
                            else Modifier,
                        )
                        .padding(horizontal = horizontalInset)
                        .padding(bottom = AppSpacing.sm),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                    content = content,
                )
                if (policy.scrollEntireSheet) footer?.let { DfSheetFooter(content = it) }
            }
            if (!policy.scrollEntireSheet) footer?.let { DfSheetFooter(content = it) }
        }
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
    bodyHeightFraction: Float = 0.82f,
    footer: @Composable (() -> Unit)? = null,
    compactContent: Boolean = false,
    contentScrollKey: Any? = null,
    headerAction: @Composable (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val configuration = LocalConfiguration.current
    val density = LocalDensity.current
    val fontScale = density.fontScale
    val imeInsets = WindowInsets.ime
    val keyboardVisible by remember(imeInsets, density) {
        derivedStateOf { imeInsets.getBottom(density) > 0 }
    }
    val scrollState = rememberScrollState()
    LaunchedEffect(contentScrollKey) { if (contentScrollKey != null) scrollState.scrollTo(0) }

    // Use the modal's measured constraints, not just the physical display size:
    // keyboard, multi-window, display zoom and OEM insets can all shrink this space.
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val availableHeight = maxHeight
        val policy = resolveSheetViewport(
            availableHeightDp = availableHeight.value,
            fontScale = fontScale,
            keyboardVisible = keyboardVisible,
            scrollable = scrollable,
        )
        val compactHeader = compactContent || policy.compactHeader
        val horizontalInset = if (compactHeader || maxWidth < 360.dp) AppSpacing.sm else AppSpacing.md
        val maxSheetHeight = resolveSheetHeightDp(
            availableHeightDp = availableHeight.value,
            screenHeightDp = configuration.screenHeightDp.toFloat(),
            bodyHeightFraction = bodyHeightFraction,
            compactHeader = policy.compactHeader,
        ).dp
        val outerModifier = if (footer != null && !scrollable) {
            Modifier.fillMaxWidth().height(maxSheetHeight)
        } else {
            Modifier.fillMaxWidth().heightIn(max = maxSheetHeight)
        }
        val header: @Composable () -> Unit = {
            DfSheetHeader(
                title = title,
                subtitle = if (policy.compactHeader) null else subtitle,
                sectionLabel = if (policy.compactHeader) null else sectionLabel,
                icon = if (policy.compactHeader) null else icon,
                iconRes = if (policy.compactHeader) null else iconRes,
                iconContainerColor = iconContainerColor ?: DfThemeColors.primaryContainer(),
                iconTint = iconTint ?: DfThemeColors.primary(),
                onClose = onClose,
                compact = compactHeader,
                headerAction = headerAction,
            )
        }

        Column(modifier = outerModifier) {
            if (!policy.scrollEntireSheet) header()

            // Keep the SAME bounded scroll node and form subtree across keyboard
            // transitions. Moving verticalScroll between ancestors detaches the
            // old relocation target while the IME is trying to reveal its caret.
            // Only the stateless header/footer move, never the active editor.
            Column(
                modifier = Modifier
                    .weight(1f, fill = footer != null && !scrollable)
                    .fillMaxWidth()
                    .then(if (scrollable) Modifier.verticalScroll(scrollState) else Modifier),
            ) {
                if (policy.scrollEntireSheet) header()
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (!scrollable && footer != null) Modifier.weight(1f)
                            else if (!scrollable) Modifier.wrapContentHeight()
                            else Modifier,
                        )
                        .padding(horizontal = horizontalInset)
                        .padding(bottom = AppSpacing.sm),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                    content = content,
                )
                if (policy.scrollEntireSheet) footer?.let { DfSheetFooter(content = it) }
            }
            if (!policy.scrollEntireSheet) footer?.let { DfSheetFooter(content = it) }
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
    val compactHeader = compact || LocalConfiguration.current.screenWidthDp < 360
    val hideDecoration = androidx.compose.ui.platform.LocalDensity.current.fontScale >= 1.5f
    Column(modifier = modifier.fillMaxWidth()) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = if (compact || LocalConfiguration.current.screenWidthDp < 360) AppSpacing.sm else AppSpacing.md)
                    .padding(bottom = AppSpacing.xs),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                verticalAlignment = if (compact) Alignment.CenterVertically else Alignment.Top,
            ) {
                when {
                    !hideDecoration && iconRes != null -> DfDecorIconBox(
                        resId = iconRes,
                        containerSize = if (compactHeader) 36.dp else 42.dp,
                        imageSize = if (compactHeader) 22.dp else 26.dp,
                        background = if (compactHeader) Color.Transparent else resolvedIconContainer,
                    )
                    !hideDecoration && icon != null -> Surface(
                        shape = AppShapes.IconContainer,
                        color = if (compactHeader) Color.Transparent else resolvedIconContainer,
                        border = if (compactHeader) null else BorderStroke(1.dp, resolvedIconTint.copy(alpha = 0.18f)),
                        shadowElevation = 0.dp,
                        modifier = Modifier.size(if (compactHeader) 36.dp else 42.dp),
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
                    sectionLabel?.takeIf { !compactHeader && it.isNotBlank() && !isRedundantSectionLabel(it, title) }?.let { label ->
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
                        modifier = Modifier.dfMotionReveal(DfRevealPattern.Split, 0),
                        style = AppTypography.sectionTitle,
                        fontWeight = FontWeight.Bold,
                        color = DfThemeColors.textPrimary(),
                    )
                    subtitle?.takeIf { it.isNotBlank() }?.let {
                        Text(
                            text = it,
                            modifier = Modifier.dfMotionReveal(DfRevealPattern.Split, 1),
                            style = AppTypography.bodyDescription,
                            color = DfThemeColors.textSecondary(),
                            )
                    }
                }
                if (onClose != null) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .size(48.dp),
                    ) {
                        Icon(
                            imageVector = DfIcons.X,
                            contentDescription = "بستن",
                            tint = DfThemeColors.textSecondary(),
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
                .background(DfThemeColors.outlineSubtle()),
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
        color = colors.container,
        border = BorderStroke(1.dp, colors.accent.copy(alpha = 0.20f)),
        shadowElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = AppSpacing.sm, vertical = AppSpacing.xs),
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
                color = colors.content,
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
    compact: Boolean = false,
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
            color = if (compact) Color.Transparent else DfThemeColors.surface(),
            border = if (compact) null else BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .padding(horizontal = if (compact) AppSpacing.xs else AppSpacing.md, vertical = if (compact) AppSpacing.xs else AppSpacing.sm),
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
                        color = DfThemeColors.textPrimary(),
                    )
                    subtitle?.takeIf { it.isNotBlank() }?.let {
                        Text(
                            text = it,
                            style = AppTypography.labelSmall,
                            color = DfThemeColors.textSecondary(),
                        )
                    }
                }
                Icon(
                    imageVector = if (expanded) DfIcons.ChevronUp else DfIcons.ChevronDown,
                    contentDescription = null,
                    tint = DfThemeColors.textSecondary(),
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
        modifier = modifier.fillMaxWidth().dfMotionReveal(DfRevealPattern.Progressive),
        shape = AppShapes.CardSmall,
        color = DfThemeColors.surface(),
        border = border,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppSpacing.cardPadding),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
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
                        .background(DfThemeColors.textSecondary()),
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
                            color = DfThemeColors.textSecondary(),
                        )
                    }
                }
            }
            DfRevealContent { content() }
        }
    }
}

/** Flat form group for compact operational sheets. No nested cards or decorative bars. */
@Composable
fun DfCompactSheetSection(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
        HorizontalDivider(color = DfThemeColors.outlineSubtle())
        Text(title, style = AppTypography.cardTitle, color = DfThemeColors.textPrimary())
        subtitle?.takeIf { it.isNotBlank() }?.let {
            Text(it, style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary())
        }
        content()
    }
}

/** Selected choices use a check and a restrained outline, not a colored tile. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DfCompactSheetChoice(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(onClick = onClick, modifier = modifier.semantics { this.selected = selected },
        shape = AppShapes.Chip, color = Color.Transparent,
        border = BorderStroke(1.dp, if (selected) DfThemeColors.primary() else DfThemeColors.outlineSubtle())) {
        Row(Modifier.defaultMinSize(minHeight = 48.dp).padding(horizontal = AppSpacing.sm),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            if (selected) Icon(DfIcons.Check, null, tint = DfThemeColors.primary(), modifier = Modifier.size(16.dp))
            Text(text, style = AppTypography.labelLarge, color = DfThemeColors.textPrimary())
        }
    }
}

@Composable
fun DfSheetFooter(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        HorizontalDivider(color = DfThemeColors.outlineSubtle())
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .background(DfThemeColors.surface())
                .padding(horizontal = if (LocalConfiguration.current.screenWidthDp < 360) AppSpacing.sm else AppSpacing.md)
                .padding(vertical = AppSpacing.xs)
                .dfMotionReveal(DfRevealPattern.FinalCta, 2),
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
    DfUnifiedSheetActions(primaryText, onPrimary, modifier, primaryEnabled, isSubmitting, secondaryText, onSecondary, destructive)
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
    compactContent: Boolean = false,
) {
    val safeDismiss: () -> Unit = { if (!isSubmitting) onDismiss() }
    DfModalBottomSheet(
        onDismissRequest = safeDismiss,
        modifier = modifier,
        dismissOnScrimOrSwipe = dismissOnScrimOrSwipe && !isSubmitting,
    ) {
        DfSheetScaffold(
            title = title,
            compactContent = compactContent,
            subtitle = if (compactContent) null else if (destructive) "این عملیات را با دقت تأیید کنید" else "تأیید برای ادامه",
            sectionLabel = sectionLabel,
            icon = icon,
            iconContainerColor = if (destructive) {
                DfThemeColors.errorContainer()
            } else {
                DfThemeColors.primaryContainer()
            },
            iconTint = if (destructive) DfThemeColors.error() else if (compactContent) DfThemeColors.textSecondary() else DfThemeColors.primary(),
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
            if (compactContent) {
                Text(message, style = AppTypography.body, color = DfThemeColors.textPrimary(),
                    modifier = Modifier.padding(vertical = AppSpacing.xs))
            } else {
                DfSheetNotice(
                    text = message,
                    tone = if (destructive) DfStatusTone.Error else DfStatusTone.Info,
                )
            }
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
    compact: Boolean = false,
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
        modifier = modifier.fillMaxWidth().semantics { this.selected = selected },
        shape = AppShapes.CardSmall,
        color = when {
            compact -> Color.Transparent
            destructive -> DfThemeColors.errorContainer().copy(alpha = 0.7f)
            selected -> DfThemeColors.primaryContainer().copy(alpha = 0.65f)
            else -> DfThemeColors.surfaceVariant().copy(alpha = 0.5f)
        },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = if (compact) 48.dp else 52.dp)
                .padding(horizontal = if (compact) AppSpacing.xs else AppSpacing.sm, vertical = if (compact) AppSpacing.xs else AppSpacing.sm),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier.weight(1f),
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
                    modifier = Modifier.weight(1f),
                    style = AppTypography.bodyDescription,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = accent,
                )
            }
            trailing?.let {
                Text(
                    text = it,
                    modifier = Modifier.widthIn(max = 104.dp),
                    style = AppTypography.labelSmall,
                    color = if (selected) DfThemeColors.primary() else DfThemeColors.textMuted(),
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.End,
                )
            }
            if (selected) {
                Icon(DfIcons.Check, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
            }
        }
    }
}

data class DfMoreAction(
    val label: String,
    val onClick: () -> Unit,
    val icon: ImageVector? = null,
    val destructive: Boolean = false,
    val group: String? = null,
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
            bodyHeightFraction = 0.88f,
            compactContent = true,
        ) {
            val groups = actions.groupBy { if (it.destructive) "عملیات حساس" else it.group }
            groups.forEach { (group, entries) ->
                if (group != null) Text(group, style = AppTypography.labelSmall, fontWeight = FontWeight.SemiBold,
                    color = DfThemeColors.textSecondary(), modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                Surface(shape = AppShapes.CardSmall, color = DfThemeColors.surface(),
                    border = BorderStroke(1.dp, DfThemeColors.outlineSubtle())) {
                    Column {
                        entries.forEachIndexed { index, action ->
                            if (index > 0) HorizontalDivider(color = DfThemeColors.outlineSubtle(), modifier = Modifier.padding(horizontal = 12.dp))
                            val tint = if (action.destructive) DfThemeColors.error() else DfThemeColors.textPrimary()
                            Surface(onClick = { onDismiss(); action.onClick() }, color = Color.Transparent) {
                                Row(Modifier.fillMaxWidth().defaultMinSize(minHeight = 52.dp).padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    action.icon?.let { Icon(it, null, tint = if(action.destructive) tint else DfThemeColors.primary(), modifier = Modifier.size(20.dp)) }
                                    Text(action.label, Modifier.weight(1f), style = AppTypography.labelLarge, fontWeight = FontWeight.Medium, color = tint)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

