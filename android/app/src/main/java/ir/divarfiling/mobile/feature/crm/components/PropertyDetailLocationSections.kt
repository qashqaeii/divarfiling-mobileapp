package ir.divarfiling.mobile.feature.crm.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import ir.divarfiling.mobile.core.design.components.DfFeatureAction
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

    val location = PropertyFilters.locationLabel(property).takeIf { it != "—" }
    val summary = listOfNotNull(location, if (hasCoords) "نقشه ثبت شده" else "بدون موقعیت دقیق").joinToString(" · ")
    PropertyDetailSection("موقعیت ملک", DfIcons.MapPin, modifier, summary = summary, identity = property.id) {
        propertyLocationDossierRows(property).forEach { (label, value) ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Text(label, Modifier.weight(0.3f), style = AppTypography.labelSmall, color = DfThemeColors.textMuted())
                Text(value, Modifier.weight(0.7f), style = AppTypography.bodyDescription, color = DfThemeColors.textPrimary())
            }
        }
        if (hasCoords) {
            ListingMiniMap(latitude = lat!!, longitude = lng!!, title = property.title,
                modifier = Modifier.fillMaxWidth())
        } else {
            Text("برای نمایش نقشه و مسیریابی، موقعیت ملک را ثبت کنید.",
                style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
        }
        if (canEdit) {
            PropertyDetailActionRow(
                label = if (hasCoords) "ویرایش موقعیت" else "ثبت موقعیت",
                icon = DfIcons.Pencil, onClick = onEditLocation, enabled = !isSubmitting)
        }
        if (hasCoords && mapNavigation != null) PropertyNavigationSection(mapNavigation = mapNavigation)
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
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                "مسیریابی",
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
                            modifier = Modifier.heightIn(min = 48.dp).padding(horizontal = 10.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(DfIcons.Compass, contentDescription = null, tint = DfThemeColors.textSecondary(), modifier = Modifier.size(16.dp))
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

    var showAllGroups by rememberSaveable(property.id.toString()) { mutableStateOf(false) }
    val score = (displayPayload?.accessScore ?: nearbyPoisCtx?.accessScore)?.score?.takeIf { it in 0..100 }
    val status = when {
        !hasCoords -> "نیاز به ثبت موقعیت"
        isLoading || processing -> "در حال محاسبه"
        failed -> "محاسبه ناموفق؛ تلاش مجدد"
        hasStored -> displayPayload?.foundCount?.takeIf { it > 0 }?.let { "$it مورد شناسایی‌شده" }
            ?: "اطلاعات امکانات اطراف ثبت شده"
        else -> "$categoryCount دسته امکانات"
    }
    val summary = DateUtils.toPersianDigits(listOfNotNull(score?.let { "امتیاز $it از ۱۰۰" }, status).joinToString(" · "))
    PropertyDetailSection("امکانات و دسترسی‌ها", DfIcons.Compass, modifier,
        summary = summary, identity = property.id) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
            CrmContextHelp("امکانات و دسترسی‌ها", listOf(
                "ثبت موقعیت" to "ابتدا موقعیت ملک را روی نقشه مشخص کنید تا امکانات اطراف قابل محاسبه باشند.",
                "امتیاز دسترسی" to "امتیاز از ۱۰۰، خلاصه‌ای از دسترسی به امکانات شناسایی‌شده اطراف ملک است؛ تضمین کیفیت یا زمان سفر نیست.",
                "به‌روزرسانی" to "در صورت تغییر موقعیت یا نیاز به اطلاعات تازه، محاسبه امکانات اطراف را دوباره انجام دهید. نبود داده به معنی نبود امکانات نیست."
            ))
            if (canEdit && hasCoords) {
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
                        color = DfThemeColors.textSecondary(),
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
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.dp,
                        color = DfThemeColors.textSecondary(),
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
                        if (canEdit) "داده‌ای یافت نشد. دوباره «محاسبه» را بزنید." else "داده‌ای یافت نشد.",
                        style = AppTypography.labelSmall,
                        color = DfThemeColors.textMuted(),
                    )
                }
            }
            if (displayPayload == null && !isLoading && !processing) {
                Text(
                    when {
                        !canEdit -> "اطلاعات امکانات اطراف هنوز در دسترس نیست."
                        failed -> "محاسبه انجام نشد. برای تلاش دوباره اقدام کنید."
                        else -> "برای نمایش مترو، بیمارستان، پارک و… دکمه «محاسبه» را بزنید."
                    },
                    style = AppTypography.labelSmall,
                    color = DfThemeColors.textMuted(),
                )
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
        DateUtils.toPersianDigits(parts.joinToString(" · ")),
        style = AppTypography.labelSmall,
        color = DfThemeColors.textSecondary(),
        fontWeight = FontWeight.Medium,
    )
}

@Composable
private fun NearbyPoiHighlightPill(item: NearbyPoiItemDto) {
    Surface(
        shape = AppShapes.Chip,
        color = DfThemeColors.surfaceVariant(),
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
    PropertyDetailSection(group.label, DfIcons.MapPin,
        summary = DateUtils.toPersianDigits("${group.foundCount} مورد"),
        identity = group.label) {
        group.items.forEachIndexed { index, item ->
            if (index > 0) HorizontalDivider(color = DfThemeColors.outlineSubtle())
            NearbyPoiRow(item)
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
                    Text(DateUtils.toPersianDigits(item.distanceLabel), style = AppTypography.labelSmall, fontWeight = FontWeight.Bold, color = DfThemeColors.textSecondary())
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
        color = DfThemeColors.surfaceVariant().copy(alpha = 0.45f),
    ) {
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("امتیاز دسترسی ملک", style = AppTypography.labelLarge,
                        color = DfThemeColors.textPrimary(), fontWeight = FontWeight.SemiBold)
                    access.gradeLabel?.takeIf { it.isNotBlank() }?.let {
                        Text(it, style = AppTypography.labelSmall, color = DfThemeColors.textPrimary())
                    }
                }
                Text(DateUtils.toPersianDigits("$score / ۱۰۰"), style = AppTypography.cardTitle,
                    color = DfThemeColors.textPrimary(), fontWeight = FontWeight.Bold)
            }
            LinearProgressIndicator(progress = { score / 100f }, modifier = Modifier.fillMaxWidth().height(4.dp),
                color = DfThemeColors.textPrimary(), trackColor = DfThemeColors.textPrimary().copy(alpha = 0.15f))
            val groups = access.groups.filter { it.score != null && it.score in 0..100 && it.label.isNotBlank() }
            val visible = if (groupsExpanded) groups else groups.take(3)
            visible.forEach { group ->
                val value = group.score ?: return@forEach
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(group.label, Modifier.weight(1f), style = AppTypography.labelSmall, color = DfThemeColors.textPrimary())
                    Text(DateUtils.toPersianDigits(value.toString()), style = AppTypography.labelSmall, color = DfThemeColors.textPrimary(), fontWeight = FontWeight.SemiBold)
                }
                LinearProgressIndicator(progress = { value / 100f }, modifier = Modifier.fillMaxWidth().height(3.dp),
                    color = DfThemeColors.textPrimary(), trackColor = DfThemeColors.textPrimary().copy(alpha = 0.15f))
            }
            if (groups.size > 3 || !access.methodNote.isNullOrBlank() || !access.walkDisclaimer.isNullOrBlank()) DfFeatureAction(if (groupsExpanded) "نمایش کمتر" else "جزئیات همه امتیازها",
                { groupsExpanded = !groupsExpanded }, Modifier.fillMaxWidth(), secondary = true,
                icon = if (groupsExpanded) DfIcons.ChevronUp else DfIcons.ChevronDown)
            if (groupsExpanded) access.methodNote?.takeIf { it.isNotBlank() }?.let { Text(it, style = AppTypography.labelSmall, color = DfThemeColors.textPrimary()) }
            if (groupsExpanded) access.walkDisclaimer?.takeIf { it.isNotBlank() }?.let { Text(it, style = AppTypography.labelSmall, color = DfThemeColors.textPrimary()) }
        }
    }
}
