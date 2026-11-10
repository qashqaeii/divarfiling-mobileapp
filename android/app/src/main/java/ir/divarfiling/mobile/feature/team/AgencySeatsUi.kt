package ir.divarfiling.mobile.feature.team

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppElevations
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.PresentationLabels
import ir.divarfiling.mobile.core.design.components.DfBadge
import ir.divarfiling.mobile.core.network.AgencyAdvisorDto
import ir.divarfiling.mobile.core.network.AgencyAvailableLicenseDto
import ir.divarfiling.mobile.core.network.AgencySeatsSummaryDto
import ir.divarfiling.mobile.core.network.TeamMemberDto

fun AgencyAdvisorDto.toTeamMemberDto(): TeamMemberDto = TeamMemberDto(
    id = id,
    userId = userId,
    name = name,
    phone = phone,
    role = role,
    roleLabel = roleLabel,
    title = title,
    isActive = isActive,
)

/**
 * نمایش وضعیت فقط با enumهای شناخته‌شدهٔ API.
 * دادهٔ نامشخص به‌عنوان لایسنس فعال نمایش داده نمی‌شود.
 */
internal fun agencyLicenseStatusLabel(status: String): String? = when (status.trim().lowercase()) {
    "active", "valid" -> "فعال"
    "expired" -> "منقضی‌شده"
    "inactive", "revoked", "canceled", "cancelled" -> "غیرفعال"
    else -> null
}

@Composable
fun AgencySeatsDashboard(
    seats: AgencySeatsSummaryDto,
    eligibleCount: Int,
    modifier: Modifier = Modifier,
) {
    val primary = DfThemeColors.primary()
    val total = seats.total.coerceAtLeast(0)
    val assigned = seats.assigned.coerceAtLeast(0)
    val available = seats.available.coerceAtLeast(0)
    val fraction = if (total == 0) 0f else (assigned.toFloat() / total).coerceIn(0f, 1f)
    val expiry = formatAgencySeatExpiry(seats.expiresAt)
    val status = agencyLicenseStatusLabel(seats.status)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = AppShapes.Hero,
        color = DfThemeColors.surface(),
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
        shadowElevation = AppElevations.subtle,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(primary.copy(alpha = if (DfThemeColors.isDark()) 0.13f else 0.075f), Color.Transparent),
                    ),
                )
                .padding(AppSpacing.md),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.md),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = AppShapes.IconContainer,
                    color = DfThemeColors.primaryContainer(),
                    border = BorderStroke(1.dp, primary.copy(alpha = 0.12f)),
                ) {
                    Box(modifier = Modifier.size(46.dp), contentAlignment = Alignment.Center) {
                        Icon(DfIcons.Lock, contentDescription = null, tint = primary, modifier = Modifier.size(22.dp))
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "ظرفیت صندلی‌های آژانس",
                        style = AppTypography.cardTitle,
                        fontWeight = FontWeight.Bold,
                        color = DfThemeColors.textPrimary(),
                    )
                    Text(
                        "وضعیت تخصیص لایسنس‌های مشاوران",
                        style = AppTypography.labelSmall,
                        color = DfThemeColors.textSecondary(),
                    )
                }
                if (status != null) {
                    val (bg, fg) = when (status) {
                        "فعال" -> DfThemeColors.successContainer() to DfThemeColors.success()
                        "منقضی‌شده" -> DfThemeColors.errorContainer() to DfThemeColors.error()
                        else -> DfThemeColors.warningContainer() to DfThemeColors.warning()
                    }
                    DfBadge(text = status, color = bg, textColor = fg)
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "میزان استفاده از ظرفیت",
                    style = AppTypography.labelSmall,
                    color = DfThemeColors.textSecondary(),
                )
                Text(
                    "${DateUtils.toPersianDigits(assigned.toString())} از ${DateUtils.toPersianDigits(total.toString())}",
                    style = AppTypography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = primary,
                )
            }
            LinearProgressIndicator(
                progress = { fraction },
                modifier = Modifier.fillMaxWidth().height(7.dp).clip(AppShapes.CardSmall),
                color = primary,
                trackColor = DfThemeColors.surfaceVariant(),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            ) {
                AgencySeatMetricTile("کل", total, DfIcons.Layers, primary, Modifier.weight(1f))
                AgencySeatMetricTile("تخصیص", assigned, DfIcons.CircleCheck, DfThemeColors.success(), Modifier.weight(1f))
                AgencySeatMetricTile("آزاد", available, DfIcons.UserPlus, DfThemeColors.info(), Modifier.weight(1f))
            }
            if (!expiry.isNullOrBlank() || (available > 0 && eligibleCount > 0)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(DfIcons.Info, contentDescription = null, tint = DfThemeColors.textMuted(), modifier = Modifier.size(16.dp))
                    Text(
                        expiry ?: "برای ${DateUtils.toPersianDigits(eligibleCount.toString())} مشاور آماده، صندلی آزاد وجود دارد.",
                        style = AppTypography.labelSmall,
                        color = DfThemeColors.textSecondary(),
                        maxLines = 2,
                    )
                }
            }
        }
    }
}

@Composable
private fun AgencySeatMetricTile(
    label: String,
    value: Int,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    modifier: Modifier,
) {
    Surface(
        modifier = modifier,
        shape = AppShapes.CardSmall,
        color = tint.copy(alpha = if (DfThemeColors.isDark()) 0.12f else 0.065f),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.10f)),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = AppSpacing.xs, vertical = 11.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp), tint = tint)
            Text(
                DateUtils.toPersianDigits(value.toString()),
                style = AppTypography.sectionTitle,
                fontWeight = FontWeight.Bold,
                color = DfThemeColors.textPrimary(),
                maxLines = 1,
            )
            Text(label, style = AppTypography.labelSmall, color = DfThemeColors.textSecondary(), maxLines = 1)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgencySeatOccupiedRow(
    member: AgencyAdvisorDto,
    onRelease: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val accent = DfThemeColors.primary()
    val (statusBg, statusFg) = when (member.seatAssignmentState()) {
        AgencySeatAssignmentState.Active -> DfThemeColors.successContainer() to DfThemeColors.success()
        AgencySeatAssignmentState.Expired -> DfThemeColors.errorContainer() to DfThemeColors.error()
        AgencySeatAssignmentState.Unassigned -> DfThemeColors.warningContainer() to DfThemeColors.warning()
        AgencySeatAssignmentState.Unknown -> DfThemeColors.primaryContainer() to accent
    }
    val displayName = PresentationLabels.memberDisplayName(member.name, member.phone)
    val expiry = member.seatExpiryLabel()
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = AppShapes.Card,
        color = DfThemeColors.surface(),
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
        shadowElevation = AppElevations.subtle,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(AppSpacing.md),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AgencySeatSequenceChip(member.sequence?.let { DateUtils.toPersianDigits(it.toString()) } ?: "—", accent)
                DfBadge(text = member.seatStatusBadgeLabel(), color = statusBg, textColor = statusFg)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TeamAvatar(name = displayName, size = 46.dp, accent = roleAccent(member.role))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        displayName,
                        style = AppTypography.cardTitle,
                        fontWeight = FontWeight.Bold,
                        color = DfThemeColors.textPrimary(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        member.roleLabel.ifBlank { "مشاور آژانس" },
                        style = AppTypography.labelSmall,
                        color = DfThemeColors.textSecondary(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (member.phone.isNotBlank() && member.name.isNotBlank()) {
                        Text(
                            member.phone,
                            style = AppTypography.labelSmall.copy(textDirection = TextDirection.Ltr),
                            color = DfThemeColors.textMuted(),
                            maxLines = 1,
                        )
                    }
                }
            }
            if (member.plan.isNotBlank() || !expiry.isNullOrBlank()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (member.plan.isNotBlank()) {
                        DfBadge(
                            text = member.plan,
                            color = DfThemeColors.primaryContainer(),
                            textColor = accent,
                        )
                    }
                    if (!expiry.isNullOrBlank()) {
                        Text(
                            expiry,
                            style = AppTypography.labelSmall,
                            color = DfThemeColors.textSecondary(),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
            Surface(
                onClick = onRelease,
                enabled = enabled && member.licenseId != null && member.licenseId > 0L,
                modifier = Modifier.fillMaxWidth(),
                shape = AppShapes.CardSmall,
                color = DfThemeColors.surfaceVariant().copy(alpha = 0.35f),
                border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().heightIn(min = 46.dp).padding(horizontal = AppSpacing.sm),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(DfIcons.LogOut, contentDescription = null, tint = DfThemeColors.error(), modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(7.dp))
                    Text(
                        "آزادسازی صندلی",
                        style = AppTypography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = DfThemeColors.error(),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgencySeatFreeRow(
    license: AgencyAvailableLicenseDto,
    onAssign: () -> Unit,
    modifier: Modifier = Modifier,
    unassignedCount: Int = 0,
    enabled: Boolean = true,
) {
    val primary = DfThemeColors.primary()
    val canAssign = enabled && unassignedCount > 0
    Surface(
        onClick = onAssign,
        enabled = canAssign,
        modifier = modifier.fillMaxWidth(),
        shape = AppShapes.Card,
        color = DfThemeColors.surface(),
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
        shadowElevation = AppElevations.subtle,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(AppSpacing.md),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AgencySeatSequenceChip(DateUtils.toPersianDigits(license.sequence.toString()), primary)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    license.plan.ifBlank { "لایسنس آژانس" },
                    style = AppTypography.cardTitle,
                    fontWeight = FontWeight.Bold,
                    color = DfThemeColors.textPrimary(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    if (unassignedCount > 0) "${DateUtils.toPersianDigits(unassignedCount.toString())} مشاور آمادهٔ تخصیص"
                    else "فعلاً مشاوری آمادهٔ تخصیص نیست",
                    style = AppTypography.labelSmall,
                    color = DfThemeColors.textSecondary(),
                    maxLines = 2,
                )
            }
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                DfBadge(text = "آزاد", color = DfThemeColors.successContainer(), textColor = DfThemeColors.success())
                Text(
                    if (canAssign) "تخصیص" else "بدون مشاور",
                    style = AppTypography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = if (canAssign) primary else DfThemeColors.textMuted(),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgencySeatLicensePickCard(
    license: AgencyAvailableLicenseDto,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fillMaxWidth(),
        shape = AppShapes.CardSmall,
        color = DfThemeColors.surface(),
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = 68.dp).padding(horizontal = AppSpacing.sm, vertical = AppSpacing.sm),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AgencySeatSequenceChip(DateUtils.toPersianDigits(license.sequence.toString()), DfThemeColors.primary(), compact = true)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    license.plan.ifBlank { "لایسنس آژانس" },
                    style = AppTypography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = DfThemeColors.textPrimary(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text("صندلی آزاد · آماده تخصیص", style = AppTypography.labelSmall, color = DfThemeColors.textMuted())
            }
            Icon(DfIcons.ChevronLeft, contentDescription = null, tint = DfThemeColors.primary(), modifier = Modifier.size(18.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgencySeatMemberPickCard(
    member: AgencyAdvisorDto,
    onClick: () -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fillMaxWidth(),
        shape = AppShapes.CardSmall,
        color = DfThemeColors.surface(),
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = 70.dp).padding(AppSpacing.sm),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TeamAvatar(
                name = PresentationLabels.memberDisplayName(member.name, member.phone),
                size = 44.dp,
                accent = roleAccent(member.role),
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    PresentationLabels.memberDisplayName(member.name, member.phone),
                    style = AppTypography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = DfThemeColors.textPrimary(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text("مشاور · بدون صندلی", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
            }
            Icon(DfIcons.ChevronLeft, contentDescription = null, tint = DfThemeColors.primary(), modifier = Modifier.size(18.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgencyMemberWithoutSeatRow(
    member: AgencyAdvisorDto,
    onAssign: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val canAssign = enabled && member.eligibleForSeatAssignment()
    Surface(
        onClick = onAssign,
        enabled = canAssign,
        modifier = modifier.fillMaxWidth(),
        shape = AppShapes.Card,
        color = DfThemeColors.surface(),
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(AppSpacing.md),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TeamAvatar(
                name = PresentationLabels.memberDisplayName(member.name, member.phone),
                size = 44.dp,
                accent = roleAccent(member.role),
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    PresentationLabels.memberDisplayName(member.name, member.phone),
                    style = AppTypography.cardTitle,
                    fontWeight = FontWeight.SemiBold,
                    color = DfThemeColors.textPrimary(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text("مشاور فعال", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(5.dp)) {
                DfBadge(
                    text = "بدون صندلی",
                    color = DfThemeColors.warningContainer(),
                    textColor = DfThemeColors.warning(),
                )
                Text(
                    if (canAssign) "تخصیص صندلی" else "صندلی آزاد نیست",
                    style = AppTypography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = if (canAssign) DfThemeColors.primary() else DfThemeColors.textMuted(),
                )
            }
        }
    }
}

@Composable
private fun AgencySeatSequenceChip(
    sequence: String,
    tint: Color,
    compact: Boolean = false,
) {
    Column(
        modifier = Modifier
            .clip(AppShapes.CardSmall)
            .background(tint.copy(alpha = 0.09f))
            .padding(horizontal = AppSpacing.sm, vertical = if (compact) 7.dp else 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        if (!compact) Text("صندلی", style = AppTypography.labelSmall, color = tint)
        Text(
            sequence,
            style = if (compact) AppTypography.labelLarge else AppTypography.cardTitle,
            fontWeight = FontWeight.Bold,
            color = tint,
        )
    }
}
