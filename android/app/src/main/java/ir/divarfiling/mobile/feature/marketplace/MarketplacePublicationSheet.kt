package ir.divarfiling.mobile.feature.marketplace

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import ir.divarfiling.mobile.core.design.components.DfMaterialTextButton as TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.*
import ir.divarfiling.mobile.core.design.components.*

private fun digits(value: Any) = DateUtils.toPersianDigits(value.toString())

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarketplacePublicationSheet(state: PublisherUiState, viewModel: MarketplacePublisherViewModel, onEdit: (() -> Unit)? = null) {
    if (!state.sheetVisible) return
    val property = state.property
    val bulk = state.propertyId == null
    val result = state.bulkResult
    val choices = (property?.form?.dayChoices ?: state.preview?.dayChoices).orEmpty().filter { it in 7..180 }.distinct().sorted().ifEmpty { listOf(30, 60, 90) }
    var days by rememberSaveable(state.propertyId, state.selectedIds.joinToString(), property?.form?.defaultDays, state.preview?.defaultDays) {
        mutableStateOf((property?.form?.defaultDays ?: state.preview?.defaultDays)?.takeIf { it in choices } ?: choices.first())
    }
    var nearby by rememberSaveable(state.propertyId, state.selectedIds.joinToString(), property?.form?.showNearbyPois) {
        mutableStateOf(property?.form?.showNearbyPois ?: false)
    }
    var consent by rememberSaveable(state.propertyId, state.selectedIds.joinToString(), state.revision) { mutableStateOf(false) }
    var confirmPause by rememberSaveable(state.propertyId) { mutableStateOf(false) }
    var showPreview by rememberSaveable(state.propertyId) { mutableStateOf(false) }
    var showBatch by rememberSaveable(state.selectedIds.joinToString()) { mutableStateOf(false) }
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    val eligible = if (bulk) (state.preview?.eligibleCount ?: 0) > 0 else property?.eligible == true && !property.suspended
    var editOnly by rememberSaveable(state.propertyId, state.revision) { mutableStateOf(false) }
    val canEditOptions = property != null && property.listingId != null && !property.suspended
    val action = if (editOnly && canEditOptions) "update" else if (bulk || property?.listingId == null) "publish" else "renew"
    val primary = when {
        result != null -> "بستن"
        bulk -> "انتشار فایل‌های مجاز"
        property?.listingId == null -> "انتشار در بازار"
        editOnly -> "ذخیره تنظیمات"
        property.active -> "تمدید اعتبار"
        else -> "انتشار مجدد"
    }
    val canSubmit = result != null || ((eligible || (editOnly && canEditOptions)) && consent && !state.loading && !confirmPause)
    DfModalBottomSheet(onDismissRequest = { if (!state.submitting) viewModel.close() }, dismissOnScrimOrSwipe = !state.submitting) {
        DfSheetScaffold(
            title = if (bulk) "انتشار گروهی در بازار" else "مدیریت انتشار ملک",
            subtitle = "بازار عمومی فایلینگ دیوار",
            headerAction = { ir.divarfiling.mobile.feature.crm.components.CrmContextHelp("انتشار ملک", listOf(
                "انتشار عمومی" to "انتشار در بازار با ارسال لینک به یک مشتری متفاوت است. اطلاعات مجاز و تصاویر ملک برای بازدیدکنندگان بازار نمایش داده می‌شوند.",
                "حریم خصوصی" to "آدرس دقیق، یادداشت داخلی و لینک دیوار در بازار منتشر نمی‌شوند. موقعیت عمومی تقریبی است.",
                "مدیریت انتشار" to "مدت انتشار و پیش‌نمایش را بررسی کنید. برای فایل‌های منتشرشده، تمدید یا توقف انتشار از گزینه‌های موجود امکان‌پذیر است."
            )) },
            sectionLabel = "بازار املاک",
            icon = DfIcons.Building,
            onClose = if (state.submitting) null else viewModel::close,
            bodyHeightFraction = 0.86f,
            compactContent = true,
            footer = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (!canSubmit && !state.loading && !state.submitting && (eligible || (editOnly && canEditOptions)) && !confirmPause) {
                        Text("برای ادامه، تأیید انتشار عمومی را انتخاب کنید.", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                    }
                    DfFeatureSheetActions(
                    primaryText = primary,
                    primaryEnabled = canSubmit,
                    isSubmitting = state.submitting,
                    onPrimary = { if (result != null) viewModel.close() else viewModel.submit(action, days, nearby, consent) },
                    onSecondary = viewModel::close,
                )
                }
            },
        ) {
            if (state.loading) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            state.success?.let { message ->
                DfStatusBanner(message = message, tone = DfStatusTone.Success)
            }
            state.error?.let {
                Text(it, color = DfThemeColors.error())
                if (!state.submitting) TextButton(onClick = viewModel::retry) { Text("دریافت مجدد اطلاعات") }
            }
            if (property != null) {
                MarketplaceStatusCard(property)

                if (canEditOptions) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                        DfFeatureFilter(selected = !editOnly, onClick = { editOnly = false; consent = false }, label = if (property.active) "تمدید" else "انتشار مجدد", enabled = eligible && !state.submitting, modifier = Modifier.weight(1f))
                        DfFeatureFilter(selected = editOnly, onClick = { editOnly = true; consent = false }, label = "فقط تنظیمات", enabled = !state.submitting, modifier = Modifier.weight(1f))
                    }
                }
                property.eligibilityError?.takeIf { it.isNotBlank() }?.let {
                    Text(it, color = DfThemeColors.error(), style = AppTypography.bodyDescription)
                }
                DfAdaptiveFieldRow {
                    if (onEdit != null) DfFeatureAction("ویرایش فایل", { viewModel.close(); onEdit() }, Modifier.weight(1f), enabled = !state.submitting, secondary = true, icon = DfIcons.Pencil)
                    if (property.active && property.publicUrl.isNotBlank()) DfFeatureAction("کپی لینک", { clipboard.setText(AnnotatedString(property.publicUrl)) }, Modifier.weight(1f), secondary = true, icon = DfIcons.Copy)
                }
                if (property.active && !property.suspended && property.publicUrl.startsWith("https://")) {
                    DfFeatureAction("نمایش آگهی منتشرشده", {
                        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(property.publicUrl))) }
                            .onFailure { Toast.makeText(context, "مرورگر در دسترس نیست", Toast.LENGTH_SHORT).show() }
                    }, Modifier.fillMaxWidth(), secondary = true, enabled = !state.submitting, icon = DfIcons.ExternalLink)
                }
                if (property.active && !property.suspended) {
                    if (confirmPause) {
                        Text("آگهی از بازار خارج می‌شود؛ ملک ثبت‌شده در املاک من حذف نخواهد شد.", style = AppTypography.bodyDescription)
                        Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                            TextButton(onClick = { confirmPause = false; viewModel.submit("pause", days, nearby, false) }, enabled = !state.submitting) { Text("تأیید توقف", color = DfThemeColors.error()) }
                            TextButton(onClick = { confirmPause = false }) { Text("انصراف") }
                        }
                    } else TextButton(onClick = { confirmPause = true }, enabled = !state.submitting) { Text("توقف انتشار", color = DfThemeColors.error()) }
                }
            }
            if (result != null) {
                DfFeatureCard(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(AppSpacing.sm), verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                        DfFeatureSection("نتیجه انتشار", icon = DfIcons.CircleCheck)
                        DfAdaptiveFieldRow {
                            MarketplaceMetric("منتشر شد", result.publishedCount, Modifier.weight(1f))
                            MarketplaceMetric("ناموفق", result.failedCount, Modifier.weight(1f))
                        }
                        result.failed.forEach { Text("فایل ${digits(it.propertyId)}: ${it.error.orEmpty()}", color = DfThemeColors.error()) }
                    }
                }
            } else {
                state.preview?.let { preview ->
                    DfFeatureSection("بررسی فایل‌ها", "${digits(preview.total)} انتخاب", DfIcons.ClipboardList)
                    DfAdaptiveFieldRow {
                        MarketplaceMetric("مجاز به انتشار", preview.eligibleCount, Modifier.weight(1f))
                        MarketplaceMetric("نیازمند بررسی", preview.items.count { !it.eligible }, Modifier.weight(1f))
                    }
                    val sortedItems = preview.items.sortedBy { it.eligible }
                    (if (showBatch) sortedItems else sortedItems.take(4)).forEach { item ->
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                            Column(Modifier.weight(1f)) {
                                Text(item.title.ifBlank { "فایل ${digits(item.propertyId)}" }, fontWeight = FontWeight.Medium)
                                item.error?.takeIf { it.isNotBlank() }?.let { Text(it, style = AppTypography.labelSmall, color = DfThemeColors.textSecondary()) }
                            }
                            DfFeatureStatus(if (item.eligible) "مجاز" else "غیرمجاز", positive = item.eligible, danger = !item.eligible)
                        }
                    }
                    if (preview.items.size > 4) TextButton(onClick = { showBatch = !showBatch }) { Text(if (showBatch) "نمایش کمتر" else "نمایش همه فایل‌ها") }
                }
                if (eligible || (editOnly && canEditOptions)) {
                    if (!editOnly) {
                    DfFeatureSection("مدت انتشار", icon = DfIcons.Calendar)
                    DfAdaptiveKpiRow {
                            choices.forEach { value ->
                                DfFeatureFilter(selected = days == value, onClick = { days = value }, enabled = !state.submitting, modifier = Modifier.weight(1f), label = "${digits(value)} روز")
                            }
                    }
                    } else Text("تاریخ انقضا و وضعیت انتشار تغییر نمی‌کند.", style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary())
                    DfFeatureCard(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(AppSpacing.sm), verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                            Text("حریم خصوصی انتشار", style = AppTypography.cardTitle, color = DfThemeColors.primary())
                            Text("آدرس دقیق، یادداشت داخلی و لینک دیوار منتشر نمی‌شوند. موقعیت عمومی فقط تقریبی است.", style = AppTypography.bodyDescription)
                            property?.form?.approximateRadius?.let { Text("شعاع تقریبی: ${digits(it)} متر", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary()) }
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text("نمایش امکانات اطراف")
                                    Text("در صورت وجود اطلاعات معتبر ملک", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                                }
                                Switch(checked = nearby, onCheckedChange = { nearby = it }, enabled = !state.submitting)
                            }
                        }
                    }
                    Surface(shape = AppShapes.CardSmall, color = DfThemeColors.primaryContainer()) {
                        Row(Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = consent, onCheckedChange = { consent = it }, enabled = !state.submitting)
                            Text("انتشار عمومی اطلاعات مجاز و تصاویر ملک را تأیید می‌کنم.", modifier = Modifier.weight(1f), style = AppTypography.bodyDescription, color = DfThemeColors.onPrimaryContainer())
                        }
                    }
                }
            }
            property?.preview?.let { data ->
                DfFeatureAction(if (showPreview) "بستن پیش‌نمایش" else "پیش‌نمایش اطلاعات عمومی", { showPreview = !showPreview },
                    Modifier.fillMaxWidth(), secondary = true, icon = if (showPreview) DfIcons.ChevronUp else DfIcons.ChevronDown)
                if (showPreview) MarketplacePreviewCard(data)
            }
        }
    }
}

@Composable
fun MarketplaceStatusCard(state: ir.divarfiling.mobile.core.network.MarketplaceState) {
    DfFeatureCard {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("وضعیت انتشار", Modifier.weight(1f), style = AppTypography.cardTitle, fontWeight = FontWeight.Bold)
                DfFeatureStatus(state.statusLabel.ifBlank { "منتشر نشده" }, positive = state.active, danger = state.suspended)
            }
            state.statusReason.takeIf { it.isNotBlank() }?.let { Text(it, style = AppTypography.labelSmall, color = DfThemeColors.textSecondary()) }
            if (state.expiresLabel.isNotBlank()) Text("پایان اعتبار: " + digits(state.expiresLabel), style = AppTypography.bodyDescription)
            if (state.listingId != null) {
                DfAdaptiveFieldRow {
                    MarketplaceMetric("نمایش", state.impressions, Modifier.weight(1f))
                    MarketplaceMetric("بازدید", state.shareViews, Modifier.weight(1f))
                }
                DfAdaptiveFieldRow {
                    MarketplaceMetric("تماس", state.contacts, Modifier.weight(1f))
                    MarketplaceMetric("درخواست بازدید", state.visits, Modifier.weight(1f))
                }
                Text("تمدیدها: ${digits(state.renewalCount)}", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
            }
        }
    }
}

@Composable
internal fun MarketplaceMetric(label: String, value: Number, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, shape = AppShapes.CardSmall, color = DfThemeColors.surfaceVariant()) {
        Column(Modifier.fillMaxWidth().heightIn(min = 66.dp).padding(horizontal = 10.dp, vertical = 9.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(digits(value), style = AppTypography.cardTitle, fontWeight = FontWeight.Bold, color = DfThemeColors.primary(), maxLines = 1)
            Text(label, style = AppTypography.labelSmall, color = DfThemeColors.textSecondary(), maxLines = 2)
        }
    }
}

@Composable
fun MarketplaceEntryCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    title: String = "مدیریت بازار املاک",
    subtitle: String = "انتشار عمومی فایل‌ها، آمار و تمدید آگهی‌ها",
    icon: androidx.compose.ui.graphics.vector.ImageVector = DfIcons.Building,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = AppShapes.Card,
        color = DfThemeColors.surface(),
        border = null,
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Surface(shape = AppShapes.CardSmall, color = DfThemeColors.primaryContainer()) {
                Icon(icon, contentDescription = null, tint = DfThemeColors.onPrimaryContainer(), modifier = Modifier.padding(9.dp).size(21.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                Text(title, style = AppTypography.cardTitle, fontWeight = FontWeight.Bold, color = DfThemeColors.textPrimary())
                Text(subtitle, style = AppTypography.labelSmall, color = DfThemeColors.textSecondary(), maxLines = 2)
            }
            Icon(DfIcons.ChevronLeft, contentDescription = null, tint = DfThemeColors.primary())
        }
    }
}


@Composable
private fun MarketplacePreviewCard(preview: ir.divarfiling.mobile.core.network.MarketplacePublicPreview) {
    DfFeatureCard(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(AppSpacing.sm), verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
            Text("پیش‌نمایش اطلاعات عمومی", style = AppTypography.labelSmall, color = DfThemeColors.primary())
            if (preview.images.isNotEmpty()) DfListingImage(thumbnailUrl = preview.images.firstOrNull(), images = preview.images, modifier = Modifier.fillMaxWidth().height(156.dp), shape = AppShapes.CardSmall)
            Text(preview.title, style = AppTypography.cardTitle, fontWeight = FontWeight.Bold)
            Text(listOf(preview.location, preview.dealMode, preview.propertyType).filter { it.isNotBlank() }.joinToString(" · "), style = AppTypography.bodyDescription)
            preview.area?.let { Text("${digits(it)} مترمربع", style = AppTypography.labelSmall) }
            listOf("قیمت فروش" to preview.salePrice, "رهن" to preview.deposit, "اجاره" to preview.rent).forEach { (label, value) ->
                if (value != null && value > 0) Text("$label: ${digits(String.format(java.util.Locale.US, "%,d", value))} تومان", color = DfThemeColors.primary(), fontWeight = FontWeight.Medium)
            }
            Text("${digits(preview.images.size)} تصویر مجاز برای انتشار", style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
        }
    }
}
