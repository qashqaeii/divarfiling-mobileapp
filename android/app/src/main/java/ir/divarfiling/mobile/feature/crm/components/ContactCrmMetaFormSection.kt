package ir.divarfiling.mobile.feature.crm.components

import ir.divarfiling.mobile.core.design.components.DfStableOutlinedTextField

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import ir.divarfiling.mobile.core.design.components.DfMaterialTextButton as TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfColors
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfSheetSection
import ir.divarfiling.mobile.feature.crm.CrmConstants
import ir.divarfiling.mobile.feature.filing.components.FilingChrome

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ContactCrmMetaFormSection(
    status: String,
    priority: String,
    source: String,
    tags: String,
    enabled: Boolean,
    statusEditable: Boolean = true,
    showStatus: Boolean = true,
    showPriority: Boolean = true,
    allowEmptySource: Boolean = false,
    onStatusChange: (String) -> Unit = {},
    onPriorityChange: (String) -> Unit = {},
    onSourceChange: (String) -> Unit,
    onTagsChange: (String) -> Unit,
) {
    CrmCompactFormSection(
        title = "مدیریت و دسته‌بندی",
        subtitle = "وضعیت، اولویت، منبع جذب و برچسب‌ها",
    ) {
        if (showStatus) {
            ContactMetaChoiceGroup(
                label = "وضعیت",
                hint = if (statusEditable) "وضعیت پیگیری فعلی مخاطب" else "مخاطب بایگانی‌شده — وضعیت قابل تغییر نیست",
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CrmConstants.COMMUNICATION_STATUSES.forEach { option ->
                        val selected = option == status.ifBlank { CrmConstants.COMMUNICATION_STATUSES.first() }
                        val colors = crmStatusAccent(option)
                        ContactMetaChoiceChip(
                            label = option,
                            selected = selected,
                            enabled = enabled && statusEditable,
                            accent = colors.first,
                            container = colors.second,
                            onClick = { onStatusChange(option) },
                        )
                    }
                }
            }
        }

        if (showPriority) {
            ContactMetaChoiceGroup(
                label = "اولویت",
                hint = "اهمیت پیگیری در صف کاری شما",
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CrmConstants.PRIORITIES.forEach { option ->
                        val selected = option == priority.ifBlank { CrmConstants.PRIORITIES[1] }
                        val colors = crmPriorityAccent(option)
                        ContactMetaChoiceChip(
                            label = option,
                            selected = selected,
                            enabled = enabled,
                            accent = colors.first,
                            container = colors.second,
                            onClick = { onPriorityChange(option) },
                            modifier = Modifier.weight(1f),
                            centered = true,
                        )
                    }
                }
            }
        }

        ContactMetaChoiceGroup(
            label = "منبع جذب",
            hint = "از کجا با شما آشنا شده است",
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (allowEmptySource) {
                    ContactSourceOptionChip(
                        label = "بدون منبع",
                        icon = DfIcons.X,
                        selected = source.isBlank(),
                        enabled = enabled,
                        onClick = { onSourceChange("") },
                    )
                }
                CrmConstants.SOURCES.forEach { option ->
                    ContactSourceOptionChip(
                        label = option,
                        icon = crmSourceIcon(option),
                        selected = option == source,
                        enabled = enabled,
                        onClick = { onSourceChange(option) },
                    )
                }
            }
        }

        ContactTagsPickerField(
            value = tags,
            enabled = enabled,
            onValueChange = onTagsChange,
        )
    }
}

@Composable
private fun ContactMetaChoiceGroup(
    label: String,
    hint: String,
    content: @Composable () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = label,
                style = AppTypography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = DfThemeColors.textPrimary(),
            )
            Text(
                text = hint,
                style = AppTypography.labelSmall,
                color = DfThemeColors.textMuted(),
            )
        }
        content()
    }
}

@Composable
private fun ContactMetaChoiceChip(
    label: String,
    selected: Boolean,
    enabled: Boolean,
    accent: Color,
    container: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    centered: Boolean = false,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        shape = AppShapes.Chip,
        color = if (selected) container else DfThemeColors.surfaceVariant().copy(alpha = 0.22f),
        border = BorderStroke(
            width = 0.7.dp,
            color = if (selected) accent.copy(alpha = 0.20f) else DfThemeColors.outlineSubtle().copy(alpha = 0.55f),
        ),
        shadowElevation = 0.dp,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 11.dp),
            contentAlignment = if (centered) Alignment.Center else Alignment.CenterStart,
        ) {
            Text(
                text = label,
                style = AppTypography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) accent else DfThemeColors.textSecondary(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ContactSourceOptionChip(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = AppShapes.Chip,
        color = if (selected) {
            DfThemeColors.primary().copy(alpha = 0.12f)
        } else {
            DfThemeColors.surface().copy(alpha = 0.72f)
        },
        border = BorderStroke(
            0.7.dp,
            if (selected) DfThemeColors.primary().copy(alpha = 0.16f)
            else DfThemeColors.outlineSubtle().copy(alpha = 0.35f),
        ),
        shadowElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = CircleShape,
                color = if (selected) {
                    DfThemeColors.primary().copy(alpha = 0.16f)
                } else {
                    DfThemeColors.surfaceVariant().copy(alpha = 0.55f)
                },
                modifier = Modifier.size(28.dp),
                shadowElevation = 0.dp,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (selected) DfThemeColors.primary() else DfThemeColors.textMuted(),
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
            Text(
                text = label,
                style = AppTypography.labelSmall,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) DfThemeColors.primary() else DfThemeColors.textSecondary(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Surface(
                shape = CircleShape,
                color = if (selected) DfThemeColors.primary() else Color.Transparent,
                border = if (selected) null else BorderStroke(0.7.dp, DfThemeColors.outlineSubtle().copy(alpha = 0.6f)),
                modifier = Modifier.size(18.dp),
                shadowElevation = 0.dp,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (selected) {
                        Icon(
                            imageVector = DfIcons.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(11.dp),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ContactTagsPickerField(
    value: String,
    enabled: Boolean,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val selected = remember(value) { parseContactAreas(value) }
    fun commit(next: Collection<String>) {
        onValueChange(serializeContactAreas(next))
    }
    var draft by remember { mutableStateOf("") }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = AppShapes.Card,
        color = DfThemeColors.surfaceVariant().copy(alpha = 0.35f),
        border = BorderStroke(0.7.dp, DfThemeColors.outlineSubtle().copy(alpha = 0.40f)),
        shadowElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier.padding(AppSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = DfIcons.Tag,
                        contentDescription = null,
                        tint = DfThemeColors.primary(),
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "برچسب‌ها",
                        style = AppTypography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = DfThemeColors.textPrimary(),
                    )
                }
                Text(
                    text = if (selected.isEmpty()) "بدون برچسب" else "${selected.size} برچسب",
                    style = AppTypography.labelSmall,
                    color = if (selected.isEmpty()) DfThemeColors.textMuted() else DfThemeColors.primary(),
                )
            }

            Text(
                text = "برچسب‌ها را با کاما جدا کنید یا یکی‌یکی اضافه کنید — برای فیلتر و دسته‌بندی سریع.",
                style = AppTypography.labelSmall,
                color = DfThemeColors.textMuted(),
            )

            if (selected.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    selected.forEach { tag ->
                        Surface(
                            shape = AppShapes.Chip,
                            color = DfThemeColors.primary().copy(alpha = 0.10f),
                            border = BorderStroke(0.7.dp, DfThemeColors.primary().copy(alpha = 0.16f)),
                        ) {
                            Row(
                                modifier = Modifier.padding(start = 10.dp, end = 4.dp, top = 5.dp, bottom = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = tag,
                                    style = AppTypography.labelSmall,
                                    color = DfThemeColors.primary(),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .clickable(enabled = enabled) {
                                            commit(selected.filterNot { it == tag })
                                        },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = DfIcons.X,
                                        contentDescription = "حذف برچسب",
                                        modifier = Modifier.size(12.dp),
                                        tint = DfThemeColors.primary(),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DfStableOutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    modifier = Modifier.weight(1f),
                    shape = AppShapes.Field,
                    singleLine = true,
                    enabled = enabled,
                    placeholder = { Text("برچسب جدید…") },
                    leadingIcon = {
                        Icon(
                            imageVector = DfIcons.Tag,
                            contentDescription = null,
                            tint = DfThemeColors.textMuted(),
                        )
                    },
                )
                TextButton(
                    onClick = {
                        val nextTags = draft
                            .split(",", "،", ";", "\n")
                            .map { it.trim() }
                            .filter { it.isNotBlank() }
                        if (nextTags.isEmpty() || !enabled) return@TextButton
                        commit(selected + nextTags)
                        draft = ""
                    },
                    enabled = enabled && draft.trim().isNotBlank(),
                ) {
                    Icon(
                        imageVector = DfIcons.Plus,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "افزودن",
                        modifier = Modifier.padding(start = 4.dp),
                        style = AppTypography.labelLarge,
                    )
                }
            }
        }
    }
}

private fun crmSourceIcon(source: String): ImageVector = when (source) {
    "دیوار" -> DfIcons.Home
    "معرف" -> DfIcons.UserPlus
    "ورود به املاک" -> DfIcons.Building
    "تماس ورودی" -> DfIcons.PhoneIncoming
    "اینستاگرام" -> DfIcons.Heart
    "سایت" -> DfIcons.Compass
    "تلگرام" -> DfIcons.Send
    "موبایل" -> DfIcons.Smartphone
    else -> DfIcons.Tag
}

@Composable
private fun crmStatusAccent(status: String): Pair<Color, Color> = when {
    status.contains("پیگیری") -> DfThemeColors.warning() to DfThemeColors.warningContainer()
    status.contains("بازدید") -> DfThemeColors.success() to DfThemeColors.successContainer()
    status == "جدید" -> DfThemeColors.info() to DfThemeColors.infoContainer()
    status.contains("قرارداد") -> DfThemeColors.onPrimaryContainer() to DfThemeColors.primaryContainer()
    else -> DfThemeColors.textSecondary() to DfThemeColors.surfaceVariant()
}

@Composable
private fun crmPriorityAccent(priority: String): Pair<Color, Color> = when (priority) {
    "بالا" -> DfThemeColors.error() to DfThemeColors.errorContainer()
    "پایین" -> DfThemeColors.info() to DfThemeColors.infoContainer()
    else -> DfThemeColors.warning() to DfThemeColors.warningContainer()
}
