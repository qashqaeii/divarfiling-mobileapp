package ir.divarfiling.mobile.core.design.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.TextButton
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.style.TextOverflow
import ir.divarfiling.mobile.R
import ir.divarfiling.mobile.core.design.AppElevations
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfColors
import ir.divarfiling.mobile.core.design.DfComponentSpec
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfShapes
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.FormatUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DfTopBar(
    title: String,
    showLogo: Boolean = false,
    onBack: (() -> Unit)? = null,
    actions: @Composable () -> Unit = {},
) {
    TopAppBar(
        navigationIcon = {
            if (onBack != null) {
                DfGlassIconButton(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "بازگشت",
                    onClick = onBack,
                )
            }
        },
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (showLogo) {
                    Image(
                        painter = painterResource(R.drawable.logo_divarfiling),
                        contentDescription = null,
                        modifier = Modifier.size(32.dp),
                        contentScale = ContentScale.Fit,
                    )
                }
                Text(title, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        },
        actions = { actions() },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
            titleContentColor = DfThemeColors.textPrimary(),
            navigationIconContentColor = DfThemeColors.textPrimary(),
            actionIconContentColor = DfThemeColors.textPrimary(),
        ),
        modifier = Modifier
            .padding(horizontal = AppSpacing.xs, vertical = AppSpacing.xxs),
    )
}

@Composable
fun DfCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    containerColor: Color? = null,
    content: @Composable () -> Unit,
) {
    DfPremiumCard(
        modifier = modifier,
        onClick = onClick,
        containerColor = containerColor ?: DfThemeColors.surface(),
        content = content,
    )
}

@Composable
fun DfPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    compact: Boolean = false,
) {
    DfUnifiedButton(text, onClick, modifier.fillMaxWidth(), DfButtonKind.Primary, enabled, loading, compact)
}

@Composable
fun DfSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    compact: Boolean = false,
) {
    DfUnifiedButton(text, onClick, modifier.fillMaxWidth(), DfButtonKind.Secondary, enabled, loading, compact)
}

@Composable
fun DfDestructiveButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
) {
    DfUnifiedButton(text, onClick, modifier.fillMaxWidth(), DfButtonKind.Destructive, enabled, loading)
}

@Composable
fun DfTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accent: Color = DfColors.Purple,
    compact: Boolean = false,
) {
    DfGlassTextButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        accent = accent,
        compact = compact,
    )
}

@Composable
fun DfScreenGradient(): Brush = Brush.verticalGradient(
    colors = listOf(DfThemeColors.background(), DfThemeColors.background()),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DfDropdown(
    label: String,
    value: String,
    options: List<String>,
    enabled: Boolean,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    LaunchedEffect(enabled) { if (!enabled) expanded = false }
    ExposedDropdownMenuBox(
        expanded = expanded && enabled,
        onExpandedChange = { if (enabled) expanded = !expanded },
        modifier = modifier.fillMaxWidth(),
    ) {
        DfTextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            label = label,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded && enabled) },
            modifier = Modifier.menuAnchor().fillMaxWidth(),
            enabled = enabled,
        )
        ExposedDropdownMenu(expanded = expanded && enabled, onDismissRequest = { expanded = false },
            modifier = Modifier.heightIn(max = 280.dp),
            shape = DfShapes.Field, containerColor = DfThemeColors.surface(), tonalElevation = 0.dp) {
            options.forEach { option ->
                DfPremiumDropdownMenuItem(
                    text = option,
                    selected = option == value,
                    enabled = enabled,
                    onClick = {
                        expanded = false
                        onSelect(option)
                    },
                )
            }
        }
    }
}

@Composable
fun DfProgressBlock(
    current: Int,
    total: Int,
    label: String = "در حال استخراج…",
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = DfThemeColors.textSecondary())
        if (total > 0) {
            LinearProgressIndicator(
                progress = { current.toFloat() / total },
                modifier = Modifier.fillMaxWidth(),
                color = DfThemeColors.primary(),
            )
            Text(
                "$current / $total آگهی",
                style = MaterialTheme.typography.labelLarge,
                color = DfThemeColors.onPrimaryContainer(),
            )
        } else {
            CircularProgressIndicator(color = DfThemeColors.primary())
        }
    }
}

@Composable
fun DfStatChip(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = DfShapes.Chip,
        colors = CardDefaults.cardColors(containerColor = DfThemeColors.primaryContainer()),
    ) {
        Column(Modifier.padding(horizontal = AppSpacing.xs, vertical = AppSpacing.xxs)) {
            Text(
                value,
                fontWeight = FontWeight.Bold,
                color = DfThemeColors.onPrimaryContainer(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = DfThemeColors.textSecondary(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun DfSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String = "جستجو…",
    onSearch: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        placeholder = { Text(placeholder) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = DfThemeColors.textSecondary()) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = if (onSearch != null) KeyboardActions(onSearch = { onSearch() }) else KeyboardActions.Default,
        shape = DfShapes.Field,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = DfThemeColors.primary(),
            focusedLabelColor = DfThemeColors.primary(),
            unfocusedBorderColor = DfThemeColors.controlOutline(),
            focusedTextColor = DfThemeColors.textPrimary(),
            unfocusedTextColor = DfThemeColors.textPrimary(),
            focusedContainerColor = DfThemeColors.surface(),
            unfocusedContainerColor = DfThemeColors.surface(),
        ),
        trailingIcon = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (value.isNotBlank()) {
                    IconButton(onClick = { onValueChange("") }) {
                        Icon(Icons.Default.Close, contentDescription = "پاک کردن جستجو", tint = DfThemeColors.textSecondary())
                    }
                }
                onSearch?.let {
                    DfGlassTextButton(text = "اعمال", onClick = it, compact = true)
                }
            }
        },
    )
}

enum class DfEmptyVariant {
    Empty,
    NoResults,
    Offline,
    Locked,
    Error,
}

@Composable
fun DfEmptyVariant.defaultIcon(): ImageVector = when (this) {
    DfEmptyVariant.Empty -> DfIcons.Inbox
    DfEmptyVariant.NoResults -> DfIcons.SearchX
    DfEmptyVariant.Offline -> DfIcons.WifiOff
    DfEmptyVariant.Locked -> DfIcons.Lock
    DfEmptyVariant.Error -> DfIcons.CircleAlert
}

@Composable
fun DfEmptyState(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    variant: DfEmptyVariant = DfEmptyVariant.Empty,
    icon: ImageVector = variant.defaultIcon(),
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    val accent = when (variant) {
        DfEmptyVariant.Empty, DfEmptyVariant.NoResults -> DfThemeColors.primary()
        DfEmptyVariant.Offline -> DfThemeColors.warning()
        DfEmptyVariant.Locked -> DfThemeColors.locked()
        DfEmptyVariant.Error -> DfThemeColors.error()
    }
    val container = when (variant) {
        DfEmptyVariant.Empty, DfEmptyVariant.NoResults -> DfThemeColors.primaryContainer()
        DfEmptyVariant.Offline -> DfThemeColors.warningContainer()
        DfEmptyVariant.Locked -> DfThemeColors.lockedContainer()
        DfEmptyVariant.Error -> DfThemeColors.errorContainer()
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = AppSpacing.md, vertical = AppSpacing.md),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .dfMotionReveal(DfRevealPattern.SoftScale)
                .clip(CircleShape)
                .background(container),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                icon,
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = accent,
            )
        }
        Text(
            title,
            modifier = Modifier.dfMotionReveal(DfRevealPattern.Split, 0),
            style = AppTypography.cardTitle,
            fontWeight = FontWeight.SemiBold,
            color = DfThemeColors.textPrimary(),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
        if (subtitle.isNotBlank()) {
            Text(
                subtitle,
                modifier = Modifier.dfMotionReveal(DfRevealPattern.Split, 1),
                style = AppTypography.bodyDescription,
                color = DfThemeColors.textSecondary(),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
        }
        if (actionLabel != null && onAction != null) {
            DfPrimaryButton(
                text = actionLabel,
                onClick = onAction,
                modifier = Modifier
                    .padding(top = AppSpacing.xs)
                    .fillMaxWidth(0.72f)
                    .dfMotionReveal(DfRevealPattern.FinalCta, 2),
            )
        }
    }
}

@Composable
fun DfBadge(
    text: String,
    color: Color = DfThemeColors.primaryContainer(),
    textColor: Color = DfThemeColors.onPrimaryContainer(),
) {
    Surface(
        shape = DfShapes.Chip,
        color = color,
    ) {
        Text(
            text,
            modifier = Modifier.padding(horizontal = AppSpacing.xs, vertical = 2.dp),
            style = AppTypography.labelSmall,
            fontWeight = FontWeight.Medium,
            color = textColor,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun DfErrorBanner(
    message: String,
    modifier: Modifier = Modifier,
    onRetry: (() -> Unit)? = null,
) {
    DfStatusBanner(
        message = friendlyNetworkMessage(message),
        tone = DfStatusTone.Error,
        title = "بارگذاری ناموفق",
        modifier = modifier,
        actionLabel = if (onRetry != null) "تلاش مجدد" else null,
        onAction = onRetry,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DfPullRefresh(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    DfScreenBackground(modifier = modifier) {
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                content()
            }
        }
    }
}

@Composable
fun DfFab(
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    val palette = dfButtonPalette(DfButtonKind.Primary, DfThemeColors.isDark())
    FloatingActionButton(onClick = onClick, modifier = modifier.semantics { this.contentDescription = contentDescription },
        shape = AppShapes.Button, containerColor = palette.container, contentColor = palette.content,
        elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 2.dp, pressedElevation = 4.dp)) {
        icon()
    }
}

@Composable
fun DfExtendedFab(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String = text,
) {
    DfUnifiedButton(text, onClick, modifier.semantics { this.contentDescription = contentDescription }, icon = icon)
}

@Composable
fun DfActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    iconRes: Int? = null,
    containerColor: Color = DfColors.PurpleContainer,
    contentColor: Color = DfColors.Purple,
    filled: Boolean = false,
) {
    val leading: (@Composable () -> Unit)? = if (iconRes != null) ({ Icon(painterResource(iconRes), null, Modifier.size(18.dp)) }) else null
    DfUnifiedButton(text, onClick, modifier, if (filled) DfButtonKind.Primary else dfAccentButtonKind(contentColor).let { if (it == DfButtonKind.Tonal) DfButtonKind.Secondary else it },
        compact = true, icon = icon, leading = leading)
}

@Composable
fun DfListingRow(
    title: String,
    price: Long? = null,
    deposit: Long? = null,
    rent: Long? = null,
    area: Int? = null,
    rooms: Int? = null,
    district: String? = null,
    advertiserType: String? = null,
    onClick: (() -> Unit)? = null,
) {
    DfCard(onClick = onClick) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                price?.let {
                    DfBadge(
                        text = FormatUtils.formatPriceShort(it),
                        color = DfThemeColors.primaryContainer(),
                        textColor = DfThemeColors.onPrimaryContainer(),
                    )
                }
                deposit?.let {
                    DfBadge(
                        text = "ودیعه ${FormatUtils.formatPriceShort(it)}",
                        color = DfThemeColors.infoContainer(),
                        textColor = DfThemeColors.onInfo(),
                    )
                }
                rent?.let {
                    DfBadge(
                        text = "اجاره ${FormatUtils.formatPriceShort(it)}",
                        color = DfThemeColors.successContainer(),
                        textColor = DfThemeColors.onSuccess(),
                    )
                }
                area?.let {
                    DfBadge(
                        text = FormatUtils.formatArea(it),
                        color = DfThemeColors.surfaceVariant(),
                        textColor = DfThemeColors.textSecondary(),
                    )
                }
                rooms?.let {
                    DfBadge(
                        text = FormatUtils.formatRooms(it),
                        color = DfThemeColors.surfaceVariant(),
                        textColor = DfThemeColors.textSecondary(),
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                district?.let {
                    Text(
                        it,
                        style = MaterialTheme.typography.bodySmall,
                        color = DfThemeColors.textSecondary(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                } ?: Spacer(Modifier.weight(1f))
                advertiserType?.takeIf { it.isNotBlank() }?.let {
                    Spacer(Modifier.width(8.dp))
                    DfBadge(
                        text = it,
                        color = if (it.contains("مشاور")) DfThemeColors.infoContainer() else DfThemeColors.successContainer(),
                        textColor = if (it.contains("مشاور")) DfThemeColors.onInfo() else DfThemeColors.onSuccess(),
                    )
                }
            }
        }
    }
}

@Composable
fun DfContactRow(
    name: String,
    phone: String?,
    status: String?,
    customerType: String?,
    photoUrl: String? = null,
    avatarKey: String? = null,
    onClick: (() -> Unit)? = null,
) {
    DfCard(onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.iconTextGap),
        ) {
            AppAvatar(
                resolved = ir.divarfiling.mobile.core.avatar.AvatarResolver.resolveContact(name, photoUrl, avatarKey),
                placeholderInitials = ir.divarfiling.mobile.core.avatar.AvatarResolver.initialsFromName(name),
                size = AppAvatarSize.Medium,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                phone?.let {
                    Text(
                        it,
                        style = MaterialTheme.typography.bodySmall,
                        color = DfThemeColors.textSecondary(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    status?.let { DfBadge(text = it, color = DfThemeColors.primaryContainer(), textColor = DfThemeColors.onPrimaryContainer()) }
                    customerType?.let { DfBadge(text = it, color = DfThemeColors.surfaceVariant(), textColor = DfThemeColors.textSecondary()) }
                }
            }
        }
    }
}
