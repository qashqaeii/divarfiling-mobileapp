package ir.divarfiling.mobile.feature.contracts

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import ir.divarfiling.mobile.core.design.components.DfMaterialTextButton as TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfCard
import ir.divarfiling.mobile.core.design.components.DfSecondaryButton
import ir.divarfiling.mobile.core.design.components.DfSoftChip
import ir.divarfiling.mobile.core.design.components.DfStatusBanner
import ir.divarfiling.mobile.core.design.components.DfStatusTone
import ir.divarfiling.mobile.core.design.components.DfTextField
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

@Composable
fun HandoverWizardStepper(
    wizard: JsonObject?,
    currentStep: String,
    onStepClick: (String) -> Unit,
) {
    val steps = wizard.handoverSteps()
    val currentIndex = steps.indexOfFirst { it.key == currentStep }.coerceAtLeast(0)
    val percent = handoverCompletionPercent(wizard, currentStep)
    HandoverHeroSurface {
        HandoverSectionHeading(
            title = "صورت‌جلسه تحویل",
            subtitle = "ثبت دقیق وضعیت ملک هنگام تحویل",
            icon = DfIcons.ClipboardList,
            accessory = {
                Surface(
                    shape = AppShapes.Chip,
                    color = DfThemeColors.primaryContainer(),
                ) {
                    Text(
                        "${DateUtils.toPersianDigits(percent.toString())}٪",
                        modifier = Modifier.padding(horizontal = AppSpacing.sm, vertical = AppSpacing.xs),
                        style = AppTypography.labelLarge,
                        color = DfThemeColors.primary(),
                        fontWeight = FontWeight.Bold,
                    )
                }
            },
        )
        LinearProgressIndicator(
            progress = { percent / 100f },
            modifier = Modifier.fillMaxWidth(),
            color = DfThemeColors.primary(),
            trackColor = DfThemeColors.primaryContainer(),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                steps.getOrNull(currentIndex)?.title ?: handoverStepTitle(currentStep),
                style = AppTypography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = DfThemeColors.textPrimary(),
            )
            if (steps.isNotEmpty()) {
                Text(
                    "مرحله ${DateUtils.toPersianDigits((currentIndex + 1).toString())} از " +
                        DateUtils.toPersianDigits(steps.size.toString()),
                    style = AppTypography.labelSmall,
                    color = DfThemeColors.textSecondary(),
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        ) {
            steps.forEach { info ->
                DfSoftChip(
                    text = info.title,
                    selected = info.key == currentStep,
                    onClick = { onStepClick(info.key) },
                )
            }
        }
    }
}

@Composable
fun HandoverBasicStepContent(
    state: HandoverWizardUiState,
    enabled: Boolean,
    onChange: (String?, String?, Int?, Int?, String?) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
        HandoverPanel {
            HandoverSectionHeading(
                title = "زمان و مکان تحویل",
                subtitle = "تاریخ و ساعت دقیق تحویل را مطابق صورت‌جلسه وارد کنید.",
                icon = DfIcons.Calendar,
            )
            DfTextField(
                value = ContractDateDisplay.date(state.handoverDate) ?: state.handoverDate,
                onValueChange = { onChange(it, null, null, null, null) },
                label = "تاریخ تحویل (شمسی)",
                placeholder = "۱۴۰۵/۰۸/۲۰",
                enabled = enabled,
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            DfTextField(
                value = state.handoverTime,
                onValueChange = { onChange(null, it, null, null, null) },
                label = "ساعت تحویل",
                placeholder = "۱۴:۳۰",
                enabled = enabled,
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        HandoverPanel {
            HandoverSectionHeading(
                title = "طرفین تحویل",
                subtitle = "تحویل‌دهنده و تحویل‌گیرنده باید مطابق اطلاعات قرارداد باشند.",
                icon = DfIcons.Users,
            )
            PartyPickSection("تحویل‌دهنده", state.delivererCards, state.deliveredIdx, enabled) {
                onChange(null, null, it, null, null)
            }
            PartyPickSection("تحویل‌گیرنده", state.receiverCards, state.receivedIdx, enabled) {
                onChange(null, null, null, it, null)
            }
            val sameParty = state.delivererCards.firstOrNull { it.index == state.deliveredIdx }
                ?.name?.let { name ->
                    state.receiverCards.firstOrNull { it.index == state.receivedIdx }?.name == name &&
                        name.isNotBlank()
                } ?: false
            if (sameParty) {
                DfStatusBanner(
                    title = "طرفین یکسان",
                    message = "تحویل‌دهنده و تحویل‌گیرنده یک نفر انتخاب شده‌اند؛ مشخصات را بررسی کنید.",
                    tone = DfStatusTone.Warning,
                )
            }
        }
        HandoverPanel {
            HandoverSectionHeading(
                title = "توضیحات تحویل",
                subtitle = "موارد قابل توجه، توافق‌های شفاهی و توضیحات تکمیلی.",
                icon = DfIcons.StickyNote,
            )
            DfTextField(
                value = state.notes,
                onValueChange = { onChange(null, null, null, null, it) },
                label = "توضیحات (اختیاری)",
                placeholder = "شرایط تحویل را بنویسید…",
                enabled = enabled,
                minLines = 3,
                singleLine = false,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun PartyPickSection(
    title: String,
    cards: List<HandoverPartyCard>,
    selectedIdx: Int,
    enabled: Boolean,
    onSelect: (Int) -> Unit,
) {
    Text(
        title,
        style = AppTypography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = DfThemeColors.textPrimary(),
    )
    if (cards.isEmpty()) {
        DfStatusBanner(
            message = "طرف قابل انتخابی در اطلاعات قرارداد یافت نشد. ابتدا اطلاعات قرارداد را تکمیل کنید.",
            tone = DfStatusTone.Warning,
        )
    }
    cards.forEach { card ->
        val selected = card.index == selectedIdx
        Surface(
            onClick = { onSelect(card.index) },
            enabled = enabled,
            modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp),
            shape = AppShapes.CardSmall,
            color = if (selected) DfThemeColors.primaryContainer().copy(alpha = 0.48f)
                else DfThemeColors.surfaceVariant().copy(alpha = 0.35f),
            border = BorderStroke(
                if (selected) 1.5.dp else 1.dp,
                if (selected) DfThemeColors.primary().copy(alpha = 0.5f)
                else DfThemeColors.outlineSubtle(),
            ),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(AppSpacing.sm),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = AppShapes.IconContainer,
                    color = if (selected) DfThemeColors.primaryContainer()
                    else DfThemeColors.surfaceVariant(),
                ) {
                    Box(modifier = Modifier.size(38.dp), contentAlignment = Alignment.Center) {
                        Icon(DfIcons.User, contentDescription = null,
                            tint = if (selected) DfThemeColors.primary()
                            else DfThemeColors.textSecondary())
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        card.name.ifBlank { "نام ثبت نشده" },
                        style = AppTypography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = DfThemeColors.textPrimary(),
                    )
                    Text(card.roleLabel, style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
                }
                if (selected) {
                    Icon(DfIcons.CircleCheck, contentDescription = "انتخاب‌شده",
                        tint = DfThemeColors.primary(), modifier = Modifier.size(21.dp))
                }
            }
        }
    }
}

@Composable
fun HandoverKeysStepContent(
    state: HandoverWizardUiState,
    enabled: Boolean,
    onCountDelta: (Int, Int) -> Unit,
    onNotes: (Int, String) -> Unit,
    onCustomTypeChange: (String) -> Unit,
    onAddCustom: () -> Unit,
    onKeyTypeChange: (Int, String) -> Unit,
    onRemoveCustom: (Int) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
        HandoverSectionHeading(
            title = "کلیدها و دسترسی‌ها",
            subtitle = "تعداد کلیدهای تحویل‌شده را برای هر محل به‌صورت جداگانه ثبت کنید.",
            icon = DfIcons.KeyRound,
        )
        if (state.keys.isEmpty()) {
            DfStatusBanner(
                title = "فهرست کلیدها خالی است",
                message = "در صورت وجود کلید یا ریموت، آن را به فهرست اضافه کنید.",
                tone = DfStatusTone.Info,
            )
        }
        state.keys.forEachIndexed { index, key ->
            HandoverPanel {
                HandoverSectionHeading(
                    title = if (key.isCustom) "کلید سفارشی" else key.type,
                    subtitle = "تعداد تحویل‌شده و توضیحات",
                    icon = DfIcons.KeyRound,
                )
                if (key.isCustom && enabled) {
                    TextButton(onClick = { onRemoveCustom(index) }) {
                        Text(
                            "حذف کلید سفارشی",
                            style = AppTypography.labelSmall,
                            color = DfThemeColors.error(),
                        )
                    }
                }
                if (key.isCustom) {
                    DfTextField(
                        value = key.type,
                        onValueChange = { onKeyTypeChange(index, it) },
                        label = "عنوان کلید",
                        enabled = enabled,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("تعداد", style = AppTypography.labelLarge, color = DfThemeColors.textSecondary())
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            onClick = { onCountDelta(index, -1) },
                            enabled = enabled && (key.count.toIntOrNull() ?: 0) > 0,
                            modifier = Modifier.size(44.dp),
                            shape = AppShapes.IconContainer,
                            color = DfThemeColors.surfaceVariant(),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("−", style = AppTypography.cardTitle, color = DfThemeColors.textPrimary())
                            }
                        }
                        Text(
                            DateUtils.toPersianDigits(key.count),
                            style = AppTypography.sectionTitle,
                            fontWeight = FontWeight.Bold,
                            color = DfThemeColors.textPrimary(),
                        )
                        Surface(
                            onClick = { onCountDelta(index, 1) },
                            enabled = enabled,
                            modifier = Modifier.size(44.dp),
                            shape = AppShapes.IconContainer,
                            color = DfThemeColors.primaryContainer(),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(DfIcons.Plus, contentDescription = "افزایش تعداد",
                                    tint = DfThemeColors.primary())
                            }
                        }
                    }
                }
                DfTextField(
                    value = key.notes,
                    onValueChange = { onNotes(index, it) },
                    label = "یادداشت یا محل استفاده (اختیاری)",
                    enabled = enabled,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        if (enabled) {
            HandoverPanel {
                HandoverSectionHeading(
                    title = "افزودن کلید دیگر",
                    subtitle = "برای کلیدهای اختصاصی، ریموت یا دسترسی‌های خاص",
                    icon = DfIcons.Plus,
                )
                DfTextField(
                    value = state.customKeyType,
                    onValueChange = onCustomTypeChange,
                    label = "عنوان کلید یا ریموت",
                    placeholder = "مثلاً ریموت پارکینگ",
                    modifier = Modifier.fillMaxWidth(),
                )
                DfSecondaryButton(
                    text = "افزودن به فهرست",
                    onClick = onAddCustom,
                    enabled = state.customKeyType.isNotBlank(),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
fun HandoverMetersStepContent(
    state: HandoverWizardUiState,
    enabled: Boolean,
    onUpdate: (Int, String?, String?, String?) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
        HandoverSectionHeading(
            title = "قرائت کنتورها",
            subtitle = "شماره و میزان مصرف هر کنتور را در لحظه تحویل ثبت کنید.",
            icon = DfIcons.Zap,
        )
        if (state.meters.isEmpty()) {
            DfStatusBanner(
                title = "کنتوری برای ثبت وجود ندارد",
                message = "فهرست کنتورها از اطلاعات قرارداد تهیه می‌شود.",
                tone = DfStatusTone.Info,
            )
        }
        state.meters.forEachIndexed { index, meter ->
            HandoverPanel {
                HandoverSectionHeading(
                    title = meter.label.ifBlank { meter.utility.ifBlank { "کنتور" } },
                    subtitle = "اطلاعات قرائت و شناسه کنتور",
                    icon = DfIcons.Zap,
                    accent = DfThemeColors.info(),
                )
                DfTextField(
                    value = meter.reading,
                    onValueChange = { onUpdate(index, null, it, null) },
                    label = "عدد فعلی کنتور",
                    placeholder = "مقدار ثبت‌شده روی کنتور",
                    enabled = enabled,
                    modifier = Modifier.fillMaxWidth(),
                )
                DfTextField(
                    value = meter.number,
                    onValueChange = { onUpdate(index, it, null, null) },
                    label = "شماره یا شناسه کنتور",
                    enabled = enabled,
                    modifier = Modifier.fillMaxWidth(),
                )
                DfTextField(
                    value = meter.notes,
                    onValueChange = { onUpdate(index, null, null, it) },
                    label = "توضیح (اختیاری)",
                    enabled = enabled,
                    singleLine = false,
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        DfStatusBanner(
            message = "برای جلوگیری از اختلاف، عدد ثبت‌شده را با کنتور واقعی تطبیق دهید.",
            tone = DfStatusTone.Info,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HandoverConditionsStepContent(
    state: HandoverWizardUiState,
    enabled: Boolean,
    onStatus: (Int, String) -> Unit,
    onNote: (Int, String) -> Unit,
    onMarkAllOk: () -> Unit,
    onReset: () -> Unit,
    onUploadPhoto: () -> Unit,
    photoCaption: String,
    onPhotoCaption: (String) -> Unit,
) {
    val checked = state.conditions.count { it.status != "unchecked" && it.status.isNotBlank() }
    val attention = state.conditions.count { handoverStatusTone(it.status) == "error" }
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
        HandoverHeroSurface {
            HandoverSectionHeading(
                title = "بررسی وضعیت ملک",
                subtitle = "هر قسمت را مطابق شرایط واقعی ملک در لحظه تحویل بررسی کنید.",
                icon = DfIcons.Building,
                accent = DfThemeColors.info(),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    "${DateUtils.toPersianDigits(checked.toString())} از " +
                        DateUtils.toPersianDigits(state.conditions.size.toString()) + " مورد بررسی‌شده",
                    style = AppTypography.labelLarge,
                    color = DfThemeColors.textPrimary(),
                    fontWeight = FontWeight.SemiBold,
                )
                if (attention > 0) {
                    Text(
                        "${DateUtils.toPersianDigits(attention.toString())} مورد نیازمند رسیدگی",
                        style = AppTypography.labelSmall,
                        color = DfThemeColors.error(),
                    )
                }
            }
            if (enabled) {
                Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                    DfSecondaryButton(
                        text = "همه سالم",
                        onClick = onMarkAllOk,
                        enabled = state.conditions.isNotEmpty(),
                        modifier = Modifier.weight(1f),
                    )
                    DfSecondaryButton(
                        text = "بازنشانی",
                        onClick = onReset,
                        enabled = checked > 0,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
        val statuses = state.conditionStatuses.ifEmpty {
            listOf(
                "ok" to "سالم",
                "minor" to "ایراد جزئی",
                "repair" to "نیازمند تعمیر",
                "damaged" to "آسیب‌دیده",
                "unchecked" to "بررسی نشده",
            )
        }
        state.conditions.forEachIndexed { index, item ->
            val accent = when (handoverStatusTone(item.status)) {
                "success" -> DfThemeColors.success()
                "error" -> DfThemeColors.error()
                "warning" -> DfThemeColors.warning()
                else -> DfThemeColors.primary()
            }
            HandoverPanel(accent = accent) {
                HandoverSectionHeading(
                    title = item.item,
                    subtitle = statuses.firstOrNull { it.first == item.status }?.second ?: "انتخاب وضعیت",
                    icon = if (item.status == "ok") DfIcons.CircleCheck
                    else if (item.status in setOf("damaged", "repair")) DfIcons.TriangleAlert
                    else DfIcons.ClipboardList,
                    accent = accent,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                ) {
                    statuses.forEach { (value, label) ->
                        FilterChip(
                            selected = item.status == value,
                            onClick = { onStatus(index, value) },
                            label = { Text(label, style = AppTypography.labelSmall) },
                            enabled = enabled,
                            shape = AppShapes.Chip,
                        )
                    }
                }
                DfTextField(
                    value = item.note,
                    onValueChange = { onNote(index, it) },
                    label = "شرح وضعیت و آسیب احتمالی",
                    placeholder = "مشاهدات خود را ثبت کنید…",
                    enabled = enabled,
                    singleLine = false,
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        HandoverPanel {
            HandoverSectionHeading(
                title = "مستندات تصویری",
                subtitle = "تصاویر ثبت‌شده، وضعیت واقعی ملک هنگام تحویل را مستند می‌کنند.",
                icon = DfIcons.Upload,
            )
            if (state.isDirty && enabled) {
                DfStatusBanner(
                    message = "برای افزودن عکس، ابتدا تغییرات همین مرحله را با دکمه «ذخیره و ادامه» ثبت کنید.",
                    tone = DfStatusTone.Warning,
                )
            }
            if (enabled) {
                DfTextField(
                    value = photoCaption,
                    onValueChange = onPhotoCaption,
                    label = "عنوان تصویر (اختیاری)",
                    placeholder = "مثلاً کنتور آب یا دیوار پذیرایی",
                    enabled = !state.isUploadingPhoto,
                    modifier = Modifier.fillMaxWidth(),
                )
                ContractPremiumButton(
                    text = if (state.isUploadingPhoto) "در حال بارگذاری تصویر…" else "افزودن تصویر ملک",
                    onClick = onUploadPhoto,
                    enabled = !state.isUploadingPhoto && !state.isDirty,
                    loading = state.isUploadingPhoto,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HandoverEquipmentStepContent(
    state: HandoverWizardUiState,
    enabled: Boolean,
    onChip: (String) -> Unit,
    onUpdate: (Int, String?, String?, String?, String?) -> Unit,
    onAddRow: () -> Unit,
    onRemove: (Int) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
        HandoverSectionHeading(
            title = "تجهیزات و ملحقات تحویلی",
            subtitle = "اقلام و تجهیزات موجود را با تعداد و وضعیت دقیق آن‌ها ثبت کنید.",
            icon = DfIcons.Wrench,
        )
        if (state.commonEquipment.isNotEmpty() && enabled) {
            HandoverPanel {
                Text(
                    "افزودن سریع اقلام رایج",
                    style = AppTypography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = DfThemeColors.textPrimary(),
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                ) {
                    state.commonEquipment.forEach { name ->
                        FilterChip(
                            selected = state.equipment.any { it.name == name },
                            onClick = { onChip(name) },
                            label = { Text(name, style = AppTypography.labelSmall) },
                            enabled = enabled,
                            shape = AppShapes.Chip,
                        )
                    }
                }
            }
        }
        val options = state.conditionStatuses.filter { it.first != "unchecked" }.ifEmpty {
            listOf("ok" to "سالم", "minor" to "ایراد جزئی",
                "repair" to "نیازمند تعمیر", "damaged" to "آسیب‌دیده")
        }
        state.equipment.forEachIndexed { index, equipment ->
            HandoverPanel {
                HandoverSectionHeading(
                    title = equipment.name.ifBlank { "تجهیز جدید" },
                    subtitle = "تعداد، سلامت و توضیحات",
                    icon = DfIcons.Wrench,
                    accessory = {
                        if (enabled) {
                            TextButton(onClick = { onRemove(index) }) {
                                Text("حذف", color = DfThemeColors.error(),
                                    style = AppTypography.labelSmall)
                            }
                        }
                    },
                )
                DfTextField(
                    value = equipment.name,
                    onValueChange = { onUpdate(index, it, null, null, null) },
                    label = "نام تجهیز",
                    enabled = enabled,
                    modifier = Modifier.fillMaxWidth(),
                )
                DfTextField(
                    value = equipment.count,
                    onValueChange = { onUpdate(index, null, it, null, null) },
                    label = "تعداد",
                    enabled = enabled,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text("وضعیت هنگام تحویل", style = AppTypography.labelLarge,
                    fontWeight = FontWeight.SemiBold)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                ) {
                    options.forEach { (value, label) ->
                        FilterChip(
                            selected = equipment.status == value,
                            onClick = { onUpdate(index, null, null, value, null) },
                            label = { Text(label, style = AppTypography.labelSmall) },
                            enabled = enabled,
                            shape = AppShapes.Chip,
                        )
                    }
                }
                DfTextField(
                    value = equipment.notes,
                    onValueChange = { onUpdate(index, null, null, null, it) },
                    label = "یادداشت وضعیت",
                    singleLine = false,
                    minLines = 2,
                    enabled = enabled,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        if (enabled) {
            DfSecondaryButton(
                text = "افزودن تجهیز جدید",
                onClick = onAddRow,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

private fun JsonObject.reviewString(key: String): String =
    (get(key) as? kotlinx.serialization.json.JsonPrimitive)?.contentOrNull.orEmpty()

@Composable
fun HandoverReviewStepContent(
    state: HandoverWizardUiState,
    enabled: Boolean,
    onEditStep: (String) -> Unit,
    onOpenPdf: () -> Unit,
    onAckChange: (Boolean) -> Unit,
) {
    val review = state.wizard?.get("review") as? JsonObject
    val readiness = review?.reviewString("readiness").orEmpty()
    val issues = (review?.get("issues") as? kotlinx.serialization.json.JsonArray)
        ?.mapNotNull { it as? JsonObject }.orEmpty()
    val issueCount = issues.count { it.reviewString("message").isNotBlank() }
    val inspectCount = state.conditions.count { it.status.isNotBlank() && it.status != "unchecked" }
    val damagedCount = state.conditions.count { handoverStatusTone(it.status) == "error" }
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
        HandoverHeroSurface {
            HandoverSectionHeading(
                title = "بازبینی نهایی",
                subtitle = "پیش از ارسال، تمام بخش‌های صورت‌جلسه را با شرایط تحویل مطابقت دهید.",
                icon = DfIcons.ClipboardList,
            )
            if (state.statusLabel.isNotBlank()) {
                HandoverLabelValue("وضعیت پرونده", state.statusLabel)
            }
            DfStatusBanner(
                title = when {
                    readiness == "ready" -> "آماده ارسال"
                    readiness == "blocked" || state.sendDisabled -> "نیازمند تکمیل"
                    else -> "بازبینی اطلاعات"
                },
                message = review?.reviewString("readiness_message").orEmpty()
                    .ifBlank { "اطلاعات مراحل را بررسی کنید و پس از اطمینان تأیید کنید." } +
                    review?.reviewString("readiness_detail")?.takeIf { it.isNotBlank() }
                        ?.let { "\n$it" }.orEmpty(),
                tone = when {
                    readiness == "ready" -> DfStatusTone.Success
                    readiness == "blocked" || state.sendDisabled -> DfStatusTone.Error
                    else -> DfStatusTone.Warning
                },
            )
            if (issueCount > 0) {
                Text(
                    "${DateUtils.toPersianDigits(issueCount.toString())} مورد نیازمند اصلاح",
                    style = AppTypography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = DfThemeColors.error(),
                )
            }
        }
        issues.forEach { issue ->
            val message = issue.reviewString("message")
            if (message.isNotBlank()) {
                HandoverPanel(accent = DfThemeColors.warning()) {
                    Text(message, style = AppTypography.bodyDescription,
                        color = DfThemeColors.textPrimary())
                    val editStep = issue.reviewString("edit_step")
                    if (editStep.isNotBlank() && enabled) {
                        DfSecondaryButton(
                            text = "اصلاح این مورد",
                            onClick = { onEditStep(editStep) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
        HandoverReviewSection("تحویل و طرفین", "basic", enabled, onEditStep) {
            val deliveryDate = review?.reviewString("date_display")
                .orEmpty().ifBlank { state.handoverDate }
            HandoverLabelValue(
                "تاریخ تحویل",
                ContractDateDisplay.date(deliveryDate)
                    ?: ContractDateDisplay.dateTime(deliveryDate)
                    ?: if (deliveryDate.isBlank()) "" else "تاریخ نامعتبر",
            )
            HandoverLabelValue(
                "ساعت تحویل",
                DateUtils.toPersianDigits(review?.reviewString("time_display")
                    .orEmpty().ifBlank { state.handoverTime }),
            )
            val delivered = (review?.get("delivered") as? JsonObject)?.reviewString("name")
                .orEmpty().ifBlank {
                    state.delivererCards.firstOrNull { it.index == state.deliveredIdx }?.name.orEmpty()
                }
            val received = (review?.get("received") as? JsonObject)?.reviewString("name")
                .orEmpty().ifBlank {
                    state.receiverCards.firstOrNull { it.index == state.receivedIdx }?.name.orEmpty()
                }
            HandoverLabelValue("تحویل‌دهنده", delivered)
            HandoverLabelValue("تحویل‌گیرنده", received)
        }
        HandoverReviewSection("کلیدها و دسترسی‌ها", "keys", enabled, onEditStep) {
            val keys = (review?.get("keys") as? kotlinx.serialization.json.JsonArray)
                ?.mapNotNull { it as? JsonObject }.orEmpty()
            if (keys.isEmpty()) {
                state.keys.filter { (it.count.toIntOrNull() ?: 0) > 0 }.forEach { key ->
                    HandoverLabelValue(key.type, DateUtils.toPersianDigits(key.count))
                }
            } else {
                keys.forEach { key ->
                    HandoverLabelValue(key.reviewString("type"),
                        DateUtils.toPersianDigits(key.reviewString("count")))
                }
            }
            if (keys.isEmpty() && state.keys.all { (it.count.toIntOrNull() ?: 0) == 0 }) {
                Text("کلیدی برای تحویل ثبت نشده است.",
                    style = AppTypography.labelSmall, color = DfThemeColors.textSecondary())
            }
        }
        HandoverReviewSection("اطلاعات کنتورها", "meters", enabled, onEditStep) {
            val meters = (review?.get("meters") as? kotlinx.serialization.json.JsonArray)
                ?.mapNotNull { it as? JsonObject }.orEmpty()
            if (meters.isEmpty()) {
                state.meters.forEach { meter ->
                    HandoverLabelValue(meter.label, meter.reading)
                }
            } else {
                meters.forEach { meter ->
                    HandoverLabelValue(meter.reviewString("label"), meter.reviewString("reading"))
                }
            }
        }
        HandoverReviewSection("بررسی ملک و مستندات", "conditions", enabled, onEditStep) {
            HandoverLabelValue(
                "موارد بررسی‌شده",
                "${DateUtils.toPersianDigits(inspectCount.toString())} از " +
                    DateUtils.toPersianDigits(state.conditions.size.toString()),
            )
            if (damagedCount > 0) {
                HandoverLabelValue("موارد نیازمند رسیدگی",
                    DateUtils.toPersianDigits(damagedCount.toString()))
            }
            HandoverLabelValue("تصاویر پیوست",
                DateUtils.toPersianDigits(state.photos.size.toString()))
        }
        HandoverReviewSection("تجهیزات تحویلی", "equipment", enabled, onEditStep) {
            val items = (review?.get("equipment") as? kotlinx.serialization.json.JsonArray)
                ?.mapNotNull { it as? JsonObject }.orEmpty()
            if (items.isEmpty()) {
                state.equipment.filter { it.name.isNotBlank() }.forEach { equipment ->
                    HandoverLabelValue(equipment.name, DateUtils.toPersianDigits(equipment.count))
                }
            } else {
                items.forEach { equipment ->
                    HandoverLabelValue(equipment.reviewString("name"),
                        DateUtils.toPersianDigits(equipment.reviewString("count")))
                }
            }
        }
        if (state.pdfAvailable) {
            DfSecondaryButton(
                text = "مشاهده پیش‌نمایش PDF",
                onClick = onOpenPdf,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (enabled) {
            HandoverPanel {
                HandoverSectionHeading(
                    title = "تأیید صحت اطلاعات",
                    subtitle = "پیش از ارسال به طرفین قرارداد، اطلاعات را یک بار دیگر مرور کنید.",
                    icon = DfIcons.CircleCheck,
                    accent = DfThemeColors.success(),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(
                        checked = state.creatorAck,
                        onCheckedChange = onAckChange,
                        enabled = !state.sendDisabled && readiness != "blocked",
                    )
                    Text(
                        "اطلاعات صورت‌جلسه را در محل تحویل بررسی کرده‌ام و صحت آن را تأیید می‌کنم.",
                        style = AppTypography.bodyDescription,
                        color = DfThemeColors.textPrimary(),
                        modifier = Modifier.weight(1f),
                    )
                }
                Text(
                    "پس از تأیید این گزینه، دکمه ارسال در پایین صفحه فعال می‌شود.",
                    style = AppTypography.labelSmall,
                    color = DfThemeColors.textSecondary(),
                )
            }
        }
    }
}

@Composable
private fun HandoverReviewSection(
    title: String,
    step: String,
    editable: Boolean,
    onEdit: (String) -> Unit,
    content: @Composable () -> Unit,
) {
    HandoverPanel {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                title,
                style = AppTypography.cardTitle,
                fontWeight = FontWeight.Bold,
                color = DfThemeColors.textPrimary(),
                modifier = Modifier.weight(1f),
            )
            if (editable) {
                TextButton(onClick = { onEdit(step) }) {
                    Text("ویرایش", color = DfThemeColors.primary())
                }
            }
        }
        content()
    }
}
