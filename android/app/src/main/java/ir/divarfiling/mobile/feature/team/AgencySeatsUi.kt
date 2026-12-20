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
        shape = AppShapes.CardSmall,
        color = DfThemeColors.surface(),
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
        shadowElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(DfIcons.Lock, contentDescription = null, tint = DfThemeColors.textSecondary(), modifier = Modifier.size(22.dp))
                Text("ظرفیت صندلی‌ها", style = AppTypography.labelLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                if (status != null) {
                    val (bg, fg) = when (status) {
                        "فعال" -> DfThemeColors.successContainer() to DfThemeColors.success()
                        "منقضی‌شده" -> DfThemeColors.errorContainer() to DfThemeColors.error()
                        else -> DfThemeColors.warningContainer() to DfThemeColors.warning()
                    }
                    DfBadge(text = status, color = bg, textColor = fg)
                }
            }
            LinearProgressIndicator(
                progress = { fraction },
                modifier = Modifier.fillMaxWidth().height(4.dp).clip(AppShapes.CardSmall),
                color = DfThemeColors.textSecondary(),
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
    Column(modifier = modifier.padding(vertical = 0.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(DateUtils.toPersianDigits(value.toString()), style = AppTypography.sectionTitle,
            fontWeight = FontWeight.Bold, color = DfThemeColors.textPrimary())
        Text(label, style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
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
        shape = AppShapes.CardSmall,
        color = DfThemeColors.surface(),
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
        shadowElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TeamAvatar(name = displayName, size = 36.dp, accent = DfThemeColors.textSecondary())
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        displayName,
                        style = AppTypography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = DfThemeColors.textPrimary(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        member.roleLabel.ifBlank { "مشاور" } + " · صندلی " + (member.sequence?.let { DateUtils.toPersianDigits(it.toString()) } ?: "—"),
                        style = AppTypography.labelSmall, color = DfThemeColors.textSecondary(),
                    )
                }
                DfBadge(text = member.seatStatusBadgeLabel(), color = statusBg, textColor = statusFg)
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    if (member.plan.isNotBlank()) Text(member.plan, style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                    if (!expiry.isNullOrBlank()) Text(expiry, style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                }
                androidx.compose.material3.TextButton(onClick = onRelease, enabled = enabled && member.licenseId != null && member.licenseId > 0L) {
                    Icon(DfIcons.LogOut, contentDescription = null, tint = DfThemeColors.textSecondary(), modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("آزادسازی", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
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
        shape = AppShapes.CardSmall,
        color = DfThemeColors.surface(),
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
        shadowElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AgencySeatSequenceChip(DateUtils.toPersianDigits(license.sequence.toString()), DfThemeColors.textSecondary())
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    license.plan.ifBlank { "لایسنس آژانس" },
                    style = AppTypography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = DfThemeColors.textPrimary(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    if (unassignedCount > 0) "${DateUtils.toPersianDigits(unassignedCount.toString())} مشاور آمادهٔ تخصیص"
                    else "بدون مشاور واجد شرایط",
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
                    if (canAssign) "تخصیص" else "",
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
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = AppSpacing.sm, vertical = AppSpacing.sm),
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
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(AppSpacing.sm),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TeamAvatar(
                name = PresentationLabels.memberDisplayName(member.name, member.phone),
                size = 36.dp,
                accent = DfThemeColors.textSecondary(),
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
        shape = AppShapes.CardSmall,
        color = DfThemeColors.surface(),
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TeamAvatar(
                name = PresentationLabels.memberDisplayName(member.name, member.phone),
                size = 36.dp,
                accent = DfThemeColors.textSecondary(),
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    PresentationLabels.memberDisplayName(member.name, member.phone),
                    style = AppTypography.labelLarge,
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
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        androidx.compose.foundation.Canvas(Modifier.size(24.dp)) {
            val c = tint
            val w = size.width
            val h = size.height
            val stroke = 1.7.dp.toPx()
            fun line(x1: Float, y1: Float, x2: Float, y2: Float) {
                drawLine(c, androidx.compose.ui.geometry.Offset(w*x1,h*y1), androidx.compose.ui.geometry.Offset(w*x2,h*y2), strokeWidth = stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round)
            }
            line(.25f,.12f,.75f,.12f); line(.25f,.12f,.25f,.58f); line(.75f,.12f,.75f,.58f)
            line(.18f,.58f,.82f,.58f); line(.18f,.58f,.18f,.88f); line(.82f,.58f,.82f,.88f)
            line(.18f,.72f,.82f,.72f)
        }
        Text(sequence, style = AppTypography.labelSmall, color = tint)
    }
}
