package ir.divarfiling.mobile.feature.crm.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfDecorIcons
import ir.divarfiling.mobile.core.design.components.DfDecorImage
import ir.divarfiling.mobile.core.design.components.DfFeatureCard
import ir.divarfiling.mobile.core.design.components.DfFeatureAction
import ir.divarfiling.mobile.core.design.components.DfFeatureStatus
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.network.MapNavigationDto
import ir.divarfiling.mobile.core.network.NearbyPoiGroupDto
import ir.divarfiling.mobile.core.network.NearbyPoiItemDto
import ir.divarfiling.mobile.core.network.NearbyPoisPayloadDto
import ir.divarfiling.mobile.core.network.PropertyDto
import ir.divarfiling.mobile.core.network.PropertyAccessScoreDto
import ir.divarfiling.mobile.feature.filing.components.ListingMiniMap

@Composable
fun PropertyLocationSection(
    property: PropertyDto,
    canEdit: Boolean,
    isSubmitting: Boolean,
    onEditLocation: () -> Unit,
    mapNavigation: MapNavigationDto? = null,
    modifier: Modifier = Modifier,
) {
    val lat = property.latitude
    val lng = property.longitude
    val hasCoords = lat != null && lng != null &&
        lat in -90.0..90.0 && lng in -180.0..180.0 &&
        !(lat == 0.0 && lng == 0.0)

    DfFeatureCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(AppSpacing.md),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = AppShapes.CardSmall,
                    color = DfThemeColors.primaryContainer(),
                ) {
                    Icon(
                        DfIcons.MapPin,
                        contentDescription = null,
                        tint = DfThemeColors.primary(),
                        modifier = Modifier.padding(9.dp).size(20.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "موقعیت ملک",
                        style = AppTypography.cardTitle,
                        fontWeight = FontWeight.Bold,
                        color = DfThemeColors.textPrimary(),
                    )
                    Text(
                        if (hasCoords) "موقعیت روی نقشه ثبت شده" else "موقعیت دقیق ثبت نشده",
                        style = AppTypography.labelSmall,
                        color = DfThemeColors.textMuted(),
                    )
                }
                if (canEdit) {
                    Surface(
                        onClick = onEditLocation,
                        enabled = !isSubmitting,
                        shape = AppShapes.Chip,
                        color = DfThemeColors.primaryContainer(),
                        border = BorderStroke(1.dp, DfThemeColors.primary().copy(alpha = 0.18f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(DfIcons.Pencil, contentDescription = null, tint = DfThemeColors.primary(), modifier = Modifier.size(16.dp))
                            Text(
                                if (hasCoords) "ویرایش" else "ثبت موقعیت",
                                style = AppTypography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = DfThemeColors.primary(),
                            )
                        }
                    }
                }
            }
            Text(
                PropertyFilters.locationLabel(property),
                style = AppTypography.bodyDescription,
                color = DfThemeColors.textPrimary(),
            )
            property.address?.takeIf { it.isNotBlank() }?.let { address ->
                Text(address, style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
            }
            property.postalCode?.takeIf { it.isNotBlank() }?.let { postal ->
                Text("کد پستی: $postal", style = AppTypography.labelSmall, color = DfThemeColors.textMuted())
            }
            if (hasCoords) {
                ListingMiniMap(
                    latitude = lat!!,
                    longitude = lng!!,
                    title = property.title,
                    modifier = Modifier.fillMaxWidth(),
                )
            } else {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = AppShapes.CardSmall,
                    color = DfThemeColors.surfaceVariant(),
                    border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(AppSpacing.md),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(DfIcons.MapPin, contentDescription = null, tint = DfThemeColors.textMuted(), modifier = Modifier.size(20.dp))
                        Text(
                            "برای نمایش نقشه و مسیریابی، موقعیت ملک را ثبت کنید.",
                            style = AppTypography.labelSmall,
                            color = DfThemeColors.textSecondary(),
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
            if (hasCoords && mapNavigation != null) {
                HorizontalDivider(color = DfThemeColors.outlineSubtle().copy(alpha = 0.55f))
                PropertyNavigationSection(mapNavigation = mapNavigation)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PropertyNavigationSection(
    mapNavigation: MapNavigationDto?,
    modifier: Modifier = Modifier,
) {
    if (mapNavigation == null) return
    val context = LocalContext.current
    val apps = buildList {
        if (mapNavigation.googleUrl.isNotBlank()) add(NavApp("گوگل مپ", mapNavigation.googleUrl))
        if (mapNavigation.neshanUrl.isNotBlank()) add(NavApp("نشان", mapNavigation.neshanUrl))
        if (mapNavigation.wazeUrl.isNotBlank()) add(NavApp("ویز", mapNavigation.wazeUrl))
        if (mapNavigation.baladUrl.isNotBlank()) add(NavApp("بلد", mapNavigation.baladUrl))
    }
    if (apps.isEmpty()) return

    Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            Text(
                "مسیریابی با برنامه دلخواه",
                style = AppTypography.labelSmall,
                color = DfThemeColors.textMuted(),
            )
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                apps.forEach { app ->
                    Surface(
                        onClick = {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(app.url))
                            if (intent.resolveActivity(context.packageManager) != null) {
                                context.startActivity(intent)
                            }
                        },
                        shape = AppShapes.CardSmall,
                        color = DfThemeColors.surfaceVariant(),
                        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(DfIcons.Compass, contentDescription = null, tint = DfThemeColors.primary(), modifier = Modifier.size(16.dp))
                            Text(app.label, style = AppTypography.labelSmall, fontWeight = FontWeight.SemiBold, color = DfThemeColors.textPrimary())
                        }
                    }
                }
            }
    }
}

private data class NavApp(val label: String, val url: String)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PropertyNearbyPoisSection(
    property: PropertyDto,
    nearbyPoisCtx: ir.divarfiling.mobile.core.network.NearbyPoisContextDto?,
    payload: NearbyPoisPayloadDto?,
    isLoading: Boolean,
    canEdit: Boolean,
    onFetch: (refresh: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val hasCoords = nearbyPoisCtx?.hasCoords ?: (property.latitude?.let { it in -90.0..90.0 } == true &&
        property.longitude?.let { it in -180.0..180.0 } == true &&
        !(property.latitude == 0.0 && property.longitude == 0.0))
    val hasStored = nearbyPoisCtx?.hasStored == true || payload?.let {
        it.accessScore?.score != null || it.groups.isNotEmpty() || it.foundCount > 0
    } == true
    val processing = nearbyPoisCtx?.pending == true || nearbyPoisCtx?.processing == true ||
        nearbyPoisCtx?.backgroundRefresh == true
    val failed = nearbyPoisCtx?.failed == true
    val categoryCount = nearbyPoisCtx?.categoryCount ?: 22
    val displayPayload = payload ?: nearbyPoisCtx?.initialPayload

    var expanded by rememberSaveable(property.id.toString()) { mutableStateOf(true) }
    var showAllGroups by rememberSaveable(property.id.toString()) { mutableStateOf(false) }
    DfFeatureCard(modifier = modifier.fillMaxWidth()) {
    Column(
        modifier = Modifier.padding(AppSpacing.md),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
    ) {
        Surface(
            onClick = { expanded = !expanded },
            modifier = Modifier.fillMaxWidth(),
            color = androidx.compose.ui.graphics.Color.Transparent,
            shape = AppShapes.CardSmall,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(shape = AppShapes.CardSmall, color = DfThemeColors.primaryContainer()) {
                    Icon(
                        DfIcons.MapPin, null,
                        tint = DfThemeColors.primary(),
                        modifier = Modifier.padding(9.dp).size(20.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "امکانات و دسترسی‌ها",
                        style = AppTypography.cardTitle,
                        fontWeight = FontWeight.Bold,
                        color = DfThemeColors.textPrimary(),
                    )
                    Text(
                        when {
                            processing && hasStored -> "در حال به‌روزرسانی اطلاعات"
                            processing -> "پردازش خودکار امکانات"
                            failed -> "محاسبه ناموفق؛ امکان تلاش مجدد"
                            hasStored -> "اطلاعات امکانات اطراف ثبت شده"
                            else -> "$categoryCount دسته‌بندی امکانات اطراف"
                        },
                        style = AppTypography.labelSmall,
                        color = DfThemeColors.textMuted(),
                    )
                }
                Icon(
                    if (expanded) DfIcons.ChevronUp else DfIcons.ChevronDown,
                    contentDescription = if (expanded) "بستن امکانات و دسترسی‌ها" else "باز کردن امکانات و دسترسی‌ها",
                    tint = DfThemeColors.primary(),
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        if (expanded) {
            HorizontalDivider(color = DfThemeColors.outlineSubtle().copy(alpha = 0.6f))
            if (canEdit && hasCoords) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    ir.divarfiling.mobile.core.design.components.DfMaterialTextButton(
                        onClick = { onFetch(hasStored || failed || processing) },
                        enabled = !isLoading,
                    ) {
                        Text(
                            when {
                                isLoading -> "در حال محاسبه…"
                                failed -> "تلاش مجدد"
                                processing -> "محاسبه مجدد"
                                hasStored -> "به‌روزرسانی اطلاعات"
                                else -> "محاسبه امکانات اطراف"
                            },
                            color = DfThemeColors.primary(),
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }

        if (!hasCoords) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = AppShapes.CardSmall,
                color = DfThemeColors.surfaceVariant(),
            ) {
                Text(
                    "برای محاسبه امکانات اطراف، ابتدا موقعیت ملک را روی نقشه ثبت کنید.",
                    modifier = Modifier.padding(AppSpacing.sm),
                    style = AppTypography.labelSmall,
                    color = DfThemeColors.textSecondary(),
                )
            }
        } else {

        if (isLoading || processing) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = AppSpacing.md),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    strokeWidth = 2.dp,
                    color = DfThemeColors.primary(),
                )
                Text(
                    "در حال دریافت امکانات اطراف…",
                    modifier = Modifier.padding(start = AppSpacing.sm),
                    style = AppTypography.labelSmall,
                    color = DfThemeColors.textMuted(),
                )
            }
        }

        (displayPayload?.accessScore ?: nearbyPoisCtx?.accessScore)?.let { score ->
            PropertyAccessScoreCard(score)
        }

        displayPayload?.let { data ->
            if (data.foundCount > 0 || data.groups.isNotEmpty()) {
                NearbyPoisMetaRow(payload = data)
                data.highlights.takeIf { it.isNotEmpty() }?.let { highlights ->
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        highlights.forEach { item ->
                            NearbyPoiHighlightPill(item)
                        }
                    }
                }
                val visibleGroups = if (showAllGroups) data.groups else data.groups.take(2)
                visibleGroups.forEach { group -> NearbyPoiGroupCard(group) }
                if (data.groups.size > 2) DfFeatureAction(
                    text = if (showAllGroups) "نمایش کمتر" else DateUtils.toPersianDigits("همه ${data.groups.size} دسته امکانات"),
                    onClick = { showAllGroups = !showAllGroups }, modifier = Modifier.fillMaxWidth(), secondary = true,
                    icon = if (showAllGroups) DfIcons.ChevronUp else DfIcons.ChevronDown,
                )
            } else if (!isLoading) {
                Text(
                    "داده‌ای یافت نشد. دوباره «محاسبه» را بزنید.",
                    style = AppTypography.labelSmall,
                    color = DfThemeColors.textMuted(),
                )
            }
        }
        if (displayPayload == null && !isLoading && !processing) {
            Text(
                if (failed) "محاسبه انجام نشد. برای تلاش دوباره اقدام کنید." else "برای نمایش مترو، بیمارستان، پارک و… دکمه «محاسبه» را بزنید.",
                style = AppTypography.labelSmall,
                color = DfThemeColors.textMuted(),
            )
        }
        }
    }
    }
}
}

@Composable
private fun NearbyPoisMetaRow(payload: NearbyPoisPayloadDto) {
    val radiusKm = payload.radiusM?.let { if (it >= 1000) "${it / 1000} کیلومتر" else "$it متر" }
    val parts = buildList {
        if (payload.foundCount > 0) add("${payload.foundCount} مورد یافت شد")
        radiusKm?.let { add("شعاع $it") }
        payload.fetchedAtLabel?.takeIf { it.isNotBlank() }?.let { add("بروز $it") }
    }
    if (parts.isEmpty()) return
    Text(
        parts.joinToString(" · "),
        style = AppTypography.labelSmall,
        color = DfThemeColors.primary(),
        fontWeight = FontWeight.Medium,
    )
}

@Composable
private fun NearbyPoiHighlightPill(item: NearbyPoiItemDto) {
    Surface(
        shape = AppShapes.Chip,
        color = DfThemeColors.primaryContainer(),
    ) {
        Text(
            "${item.label}: ${item.name.ifBlank { item.distanceLabel }}",
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            style = AppTypography.labelSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun NearbyPoiGroupCard(group: NearbyPoiGroupDto) {
    DfFeatureCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(AppSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                DateUtils.toPersianDigits("${group.label} (${group.foundCount})"),
                style = AppTypography.labelLarge,
                fontWeight = FontWeight.SemiBold,
            )
            group.items.forEachIndexed { index, item ->
                if (index > 0) {
                    HorizontalDivider(color = DfThemeColors.outlineSubtle().copy(alpha = 0.35f))
                }
                NearbyPoiRow(item)
            }
        }
    }
}

@Composable
private fun NearbyPoiRow(item: NearbyPoiItemDto) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(item.label, style = AppTypography.labelSmall, color = DfThemeColors.textMuted())
            Text(
                when {
                    item.found && item.name.isNotBlank() -> item.name
                    item.found -> item.distanceLabel
                    else -> item.emptyLabel.ifBlank { "یافت نشد" }
                },
                style = AppTypography.bodyDescription,
                color = if (item.found) DfThemeColors.textPrimary() else DfThemeColors.textMuted(),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (item.found) {
            Column(horizontalAlignment = Alignment.End) {
                if (item.distanceLabel.isNotBlank()) {
                    Text(DateUtils.toPersianDigits(item.distanceLabel), style = AppTypography.labelSmall, fontWeight = FontWeight.Bold, color = DfThemeColors.primary())
                }
                if (item.walkLabel.isNotBlank()) {
                    Text(item.walkLabel + " (تخمینی)", style = AppTypography.labelSmall, color = DfThemeColors.textMuted())
                }
            }
        }
    }
}


@Composable
private fun PropertyAccessScoreCard(access: PropertyAccessScoreDto) {
    val score = access.score?.takeIf { it in 0..100 } ?: return
    var groupsExpanded by rememberSaveable { mutableStateOf(false) }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = AppShapes.CardSmall,
        color = DfThemeColors.primaryContainer(),
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Box(Modifier.size(86.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(progress = { score / 100f }, modifier = Modifier.size(80.dp),
                        color = DfThemeColors.onPrimaryContainer(), trackColor = DfThemeColors.onPrimaryContainer().copy(alpha = 0.15f), strokeWidth = 6.dp)
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(DateUtils.toPersianDigits(score.toString()), style = AppTypography.statNumber,
                            color = DfThemeColors.onPrimaryContainer(), fontWeight = FontWeight.Bold)
                        Text("از ۱۰۰", style = AppTypography.labelSmall, color = DfThemeColors.onPrimaryContainer())
                    }
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("امتیاز دسترسی ملک", style = AppTypography.cardTitle, color = DfThemeColors.onPrimaryContainer(), fontWeight = FontWeight.Bold)
                    access.gradeLabel?.takeIf { it.isNotBlank() }?.let {
                        Text(it, style = AppTypography.bodyDescription, color = DfThemeColors.onPrimaryContainer())
                    }
                    Text("بر اساس امکانات شناسایی‌شده اطراف", style = AppTypography.labelSmall, color = DfThemeColors.onPrimaryContainer())
                }
            }
            val groups = access.groups.filter { it.score != null && it.score in 0..100 && it.label.isNotBlank() }
            val visible = if (groupsExpanded) groups else groups.take(3)
            visible.forEach { group ->
                val value = group.score ?: return@forEach
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(group.label, Modifier.weight(1f), style = AppTypography.labelSmall, color = DfThemeColors.onPrimaryContainer())
                    Text(DateUtils.toPersianDigits(value.toString()), style = AppTypography.labelSmall, color = DfThemeColors.onPrimaryContainer(), fontWeight = FontWeight.SemiBold)
                }
                LinearProgressIndicator(progress = { value / 100f }, modifier = Modifier.fillMaxWidth().height(5.dp),
                    color = DfThemeColors.onPrimaryContainer(), trackColor = DfThemeColors.onPrimaryContainer().copy(alpha = 0.15f))
            }
            if (groups.size > 3) DfFeatureAction(if (groupsExpanded) "نمایش کمتر" else "جزئیات همه امتیازها",
                { groupsExpanded = !groupsExpanded }, Modifier.fillMaxWidth(), secondary = true,
                icon = if (groupsExpanded) DfIcons.ChevronUp else DfIcons.ChevronDown)
            access.methodNote?.takeIf { it.isNotBlank() }?.let { Text(it, style = AppTypography.labelSmall, color = DfThemeColors.onPrimaryContainer()) }
            access.walkDisclaimer?.takeIf { it.isNotBlank() }?.let { Text(it, style = AppTypography.labelSmall, color = DfThemeColors.onPrimaryContainer()) }
        }
    }
}
