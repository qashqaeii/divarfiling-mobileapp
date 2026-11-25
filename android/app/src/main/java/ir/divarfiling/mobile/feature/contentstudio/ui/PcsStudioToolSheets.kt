package ir.divarfiling.mobile.feature.contentstudio.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.imePadding
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.ui.Alignment
import ir.divarfiling.mobile.core.design.DfIcons
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import ir.divarfiling.mobile.core.design.components.DfMaterialTextButton as TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.AppTypography
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.components.DfPrimaryButton
import ir.divarfiling.mobile.core.design.components.DfSecondaryButton
import ir.divarfiling.mobile.feature.contentstudio.PcsStudioToolTab
import ir.divarfiling.mobile.feature.contentstudio.canvas.PcsContentResolver
import ir.divarfiling.mobile.feature.contentstudio.canvas.PcsLayer
import ir.divarfiling.mobile.feature.contentstudio.canvas.PcsSceneDocument
import ir.divarfiling.mobile.feature.contentstudio.canvas.PcsStudioBrand
import ir.divarfiling.mobile.feature.contentstudio.canvas.PcsStudioProperty
import ir.divarfiling.mobile.feature.contentstudio.canvas.PcsTextStyle
import ir.divarfiling.mobile.feature.contentstudio.editor.PcsCanvasInteractionMode
import ir.divarfiling.mobile.feature.contentstudio.canvas.PcsBrandColors
import ir.divarfiling.mobile.feature.contentstudio.canvas.PcsFontResolver
import ir.divarfiling.mobile.feature.contentstudio.draft.PcsBrandOverrideDraft
import ir.divarfiling.mobile.feature.contentstudio.editor.PcsLayerEditorRules
import ir.divarfiling.mobile.feature.contentstudio.editor.PcsLayerTreeBuilder

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PcsStudioToolSheets(
    activeTool: PcsStudioToolTab?,
    onDismiss: () -> Unit,
    property: PcsStudioProperty?,
    brand: PcsStudioBrand?,
    userBrandDefaults: PcsStudioBrand?,
    posterBrandOverride: PcsBrandOverrideDraft,
    expandedLayerGroups: Set<String>,
    editableScene: PcsSceneDocument?,
    layerOrder: List<String>,
    selectedLayerId: String?,
    selectedLayer: PcsLayer?,
    headline: String,
    aiLoading: Boolean,
    aiSuggestions: List<String>,
    canEdit: Boolean,
    snapEnabled: Boolean,
    baseScene: PcsSceneDocument?,
    onHeadlineChange: (String) -> Unit,
    onLayerSelect: (String) -> Unit,
    onToggleVisibility: (String) -> Unit,
    onToggleLock: (String) -> Unit,
    onReorder: (String, Int) -> Unit,
    onImageIndex: (Int) -> Unit,
    onRunAi: () -> Unit,
    onRunAiAction: (String) -> Unit,
    onApplyAi: (String) -> Unit,
    onOpenTemplates: () -> Unit,
    onInteractionMode: (PcsCanvasInteractionMode) -> Unit,
    onToggleSnap: () -> Unit,
    onRestoreLinkedText: () -> Unit,
    onResetLayer: () -> Unit,
    onLayerTextChange: (String) -> Unit,
    onLayerStyleChange: (PcsTextStyle) -> Unit,
    onLayerOpacityChange: (Float) -> Unit,
    onCropChange: (Float?, Float?, Float?) -> Unit,
    onObjectFitChange: (String) -> Unit,
    onEnterCrop: () -> Unit,
    onPosterBrandChange: ((PcsBrandOverrideDraft) -> PcsBrandOverrideDraft) -> Unit,
    onSaveUserBrandDefaults: () -> Unit,
    onClearPosterBrandOverride: () -> Unit,
    onToggleGroupExpanded: (String) -> Unit,
    onResetTextStyle: () -> Unit,
    layers: List<PcsLayer>,
) {
    if (activeTool == null || activeTool == PcsStudioToolTab.Templates) return
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DfThemeColors.surface(),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        tonalElevation = 0.dp,
    ) {
        val toolTitle = when (activeTool) {
            PcsStudioToolTab.Images -> "تصاویر و برش"
            PcsStudioToolTab.Text -> "تایپوگرافی و متن"
            PcsStudioToolTab.Layers -> "مدیریت لایه‌ها"
            PcsStudioToolTab.Brand -> "هویت بصری برند"
            PcsStudioToolTab.Ai -> "دستیار هوشمند محتوا"
            else -> "ابزارهای استودیو"
        }
        Column(
            modifier = Modifier.fillMaxWidth()
                .heightIn(max = (LocalConfiguration.current.screenHeightDp * 0.85f).dp)
                .navigationBarsPadding()
                .imePadding(),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = AppSpacing.screenHorizontal, vertical = AppSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = toolTitle,
                        style = AppTypography.sectionTitle,
                        color = DfThemeColors.textPrimary(),
                    )
                    Text(
                        text = when (activeTool) {
                            PcsStudioToolTab.Images -> "انتخاب تصویر، تنظیم قاب و برش"
                            PcsStudioToolTab.Text -> "متن را انتخاب و ظاهرش را تنظیم کنید"
                            PcsStudioToolTab.Layers -> "ترتیب، نمایش و قفل لایه‌ها"
                            PcsStudioToolTab.Brand -> "اطلاعات تماس و هویت بصری پوستر"
                            PcsStudioToolTab.Ai -> "ایده و متن پیشنهادی برای پوستر"
                            else -> ""
                        },
                        style = AppTypography.labelSmall,
                        color = DfThemeColors.textMuted(),
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(DfIcons.X, contentDescription = "بستن ابزار", tint = DfThemeColors.textSecondary())
                }
            }
            HorizontalDivider(color = DfThemeColors.outlineSubtle())
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
            ) {
            when (activeTool) {
            PcsStudioToolTab.Images -> ImageSheet(
                property = property,
                selectedLayer = selectedLayer,
                canEdit = canEdit,
                onImageIndex = onImageIndex,
                onCropChange = onCropChange,
                onObjectFitChange = onObjectFitChange,
                onLayerOpacityChange = onLayerOpacityChange,
                onLayerStyleChange = onLayerStyleChange,
                onEnterCrop = onEnterCrop,
            )
            PcsStudioToolTab.Text -> TextSheet(
                headline = headline,
                property = property,
                selectedLayer = selectedLayer,
                canEdit = canEdit,
                onHeadlineChange = onHeadlineChange,
                onInteractionMode = onInteractionMode,
                onLayerTextChange = onLayerTextChange,
                onLayerStyleChange = onLayerStyleChange,
                onRestoreLinkedText = onRestoreLinkedText,
                onResetTextStyle = onResetTextStyle,
            )
            PcsStudioToolTab.Layers -> LayersSheet(
                scene = editableScene,
                expandedGroupIds = expandedLayerGroups,
                selectedLayerId = selectedLayerId,
                canEdit = canEdit,
                snapEnabled = snapEnabled,
                onSelect = onLayerSelect,
                onToggleVisibility = onToggleVisibility,
                onToggleLock = onToggleLock,
                onReorder = onReorder,
                onToggleSnap = onToggleSnap,
                onResetLayer = onResetLayer,
                onToggleGroupExpanded = onToggleGroupExpanded,
            )
            PcsStudioToolTab.Brand -> BrandSheet(
                effective = brand,
                userDefaults = userBrandDefaults,
                override = posterBrandOverride,
                canEdit = canEdit,
                onPosterChange = onPosterBrandChange,
                onSaveUserDefaults = onSaveUserBrandDefaults,
                onClearOverride = onClearPosterBrandOverride,
            )
            PcsStudioToolTab.Ai -> AiSheet(aiLoading, aiSuggestions, canEdit, onRunAi, onRunAiAction, onApplyAi)
            else -> Unit
            }
            }
        }
    }
}

@Composable
private fun TextSheet(
    headline: String,
    property: PcsStudioProperty?,
    selectedLayer: PcsLayer?,
    canEdit: Boolean,
    onHeadlineChange: (String) -> Unit,
    onInteractionMode: (PcsCanvasInteractionMode) -> Unit,
    onLayerTextChange: (String) -> Unit,
    onLayerStyleChange: (PcsTextStyle) -> Unit,
    onRestoreLinkedText: () -> Unit,
    onResetTextStyle: () -> Unit,
) {
    Column(Modifier.padding(AppSpacing.screenHorizontal).padding(bottom = AppSpacing.lg)) {
        Text("محتوای نوشتاری", style = AppTypography.cardTitle, color = DfThemeColors.textPrimary())
        OutlinedTextField(
            value = headline,
            onValueChange = { if (canEdit) onHeadlineChange(it) },
            modifier = Modifier.fillMaxWidth().padding(top = AppSpacing.sm),
            label = { Text("عنوان پوستر") },
            enabled = canEdit,
        )
        selectedLayer?.takeIf { it.type in setOf("text", "bound_text") }?.let { layer ->
            val resolved = property?.let {
                PcsContentResolver.resolveLayerText(layer, it, headline, "")
            }.orEmpty()
            var layerText by remember(layer.id, layer.text, resolved) {
                mutableStateOf(layer.text ?: resolved)
            }
            OutlinedTextField(
                value = layerText,
                onValueChange = {
                    layerText = it
                    if (canEdit) onLayerTextChange(it)
                },
                modifier = Modifier.fillMaxWidth().padding(top = AppSpacing.sm),
                label = { Text(layer.name ?: "متن لایه") },
                enabled = canEdit,
            )
            Text(
                if (layer.binding?.mode == "linked" || layer.binding?.mode == null) "این متن به اطلاعات فایل متصل است" else "متن به‌صورت دستی ویرایش شده است",
                modifier = Modifier.padding(top = AppSpacing.xs),
            )
            DfSecondaryButton(
                text = "بازگشت به متن متصل",
                onClick = onRestoreLinkedText,
                enabled = canEdit,
                modifier = Modifier.fillMaxWidth().padding(top = AppSpacing.xs),
            )
            val style = layer.style
            var fontSize by remember(layer.id) { mutableFloatStateOf(style?.fontSize ?: 32f) }
            Text("اندازه نوشته: ${fontSize.toInt()}", style = AppTypography.labelLarge)
            Slider(
                value = fontSize,
                onValueChange = {
                    fontSize = it
                    if (canEdit) onLayerStyleChange(PcsTextStyle(fontSize = it))
                },
                valueRange = 12f..96f,
                enabled = canEdit,
            )
            Text("فونت: ${PcsFontResolver.resolvedFontLabel(style?.fontKey)}")
            var weight by remember(layer.id) { mutableFloatStateOf((style?.fontWeight ?: 400).toFloat()) }
            Text("ضخامت فونت: ${weight.toInt()}")
            Slider(
                value = weight,
                onValueChange = {
                    weight = it
                    if (canEdit) onLayerStyleChange(PcsTextStyle(fontWeight = it.toInt()))
                },
                valueRange = 400f..900f,
                enabled = canEdit,
            )
            var fill by remember(layer.id) { mutableStateOf(style?.fill.orEmpty()) }
            OutlinedTextField(
                value = fill,
                onValueChange = {
                    fill = it
                    if (canEdit) onLayerStyleChange(PcsTextStyle(fill = it))
                },
                label = { Text("رنگ متن") },
                modifier = Modifier.fillMaxWidth(),
                enabled = canEdit,
            )
            var lineH by remember(layer.id) { mutableFloatStateOf(style?.lineHeight ?: 1.2f) }
            Text("فاصله بین خطوط")
            Slider(
                value = lineH,
                onValueChange = {
                    lineH = it
                    if (canEdit) onLayerStyleChange(PcsTextStyle(lineHeight = it))
                },
                valueRange = 0.8f..3f,
                enabled = canEdit,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                DfSecondaryButton(
                    text = "Bold",
                    onClick = { if (canEdit) onLayerStyleChange(PcsTextStyle(fontWeight = 800)) },
                    modifier = Modifier.weight(1f),
                    enabled = canEdit,
                )
                DfSecondaryButton(
                    text = "Italic",
                    onClick = { if (canEdit) onLayerStyleChange(PcsTextStyle(fontStyle = "italic")) },
                    modifier = Modifier.weight(1f),
                    enabled = canEdit,
                )
                DfSecondaryButton(
                    text = "Underline",
                    onClick = { if (canEdit) onLayerStyleChange(PcsTextStyle(textDecoration = "underline")) },
                    modifier = Modifier.weight(1f),
                    enabled = canEdit,
                )
            }
            var bg by remember(layer.id) { mutableStateOf(style?.background.orEmpty()) }
            OutlinedTextField(
                value = bg,
                onValueChange = { bg = it; if (canEdit) onLayerStyleChange(PcsTextStyle(background = it)) },
                label = { Text("پس‌زمینه متن") },
                modifier = Modifier.fillMaxWidth(),
                enabled = canEdit,
            )
            DfSecondaryButton(
                text = "Reset Style",
                onClick = onResetTextStyle,
                modifier = Modifier.fillMaxWidth().padding(top = AppSpacing.xs),
                enabled = canEdit,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                DfSecondaryButton(
                    text = "RTL",
                    onClick = { if (canEdit) onLayerStyleChange(PcsTextStyle(direction = "rtl")) },
                    enabled = canEdit,
                    modifier = Modifier.weight(1f),
                )
                DfSecondaryButton(
                    text = "LTR",
                    onClick = { if (canEdit) onLayerStyleChange(PcsTextStyle(direction = "ltr")) },
                    enabled = canEdit,
                    modifier = Modifier.weight(1f),
                )
            }
        } ?: Text("یک لایه متن را روی بوم انتخاب کنید.", modifier = Modifier.padding(top = AppSpacing.sm))
        TextButton(onClick = { onInteractionMode(PcsCanvasInteractionMode.EditLayer) }) {
            Text("حالت ویرایش لایه")
        }
    }
}

@Composable
private fun ImageSheet(
    property: PcsStudioProperty?,
    selectedLayer: PcsLayer?,
    canEdit: Boolean,
    onImageIndex: (Int) -> Unit,
    onCropChange: (Float?, Float?, Float?) -> Unit,
    onObjectFitChange: (String) -> Unit,
    onLayerOpacityChange: (Float) -> Unit,
    onLayerStyleChange: (PcsTextStyle) -> Unit,
    onEnterCrop: () -> Unit,
) {
    val images = property?.images.orEmpty()
    Column(Modifier.padding(AppSpacing.screenHorizontal).padding(bottom = AppSpacing.lg)) {
        Text("تصاویر و Crop")
        DfPrimaryButton(
            text = "Crop تعاملی روی بوم",
            onClick = onEnterCrop,
            modifier = Modifier.fillMaxWidth(),
            enabled = canEdit && selectedLayer != null,
        )
        if (selectedLayer == null || selectedLayer.type !in setOf("image", "decor", "logo")) {
            Text("یک لایه تصویر را انتخاب کنید.")
            return@Column
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
            items(images.size) { index ->
                TextButton(onClick = { if (canEdit) onImageIndex(index) }, enabled = canEdit) {
                    AsyncImage(
                        model = images[index],
                        contentDescription = null,
                        modifier = Modifier.size(72.dp),
                        contentScale = ContentScale.Crop,
                    )
                }
            }
        }
        val style = selectedLayer.style
        var panX by remember(selectedLayer.id) { mutableFloatStateOf(style?.cropPanX ?: 50f) }
        var panY by remember(selectedLayer.id) { mutableFloatStateOf(style?.cropPanY ?: 50f) }
        var zoom by remember(selectedLayer.id) { mutableFloatStateOf(style?.cropZoom ?: 1f) }
        Text("Pan X")
        Slider(
            value = panX,
            onValueChange = {
                panX = it
                if (canEdit) onCropChange(it, null, null)
            },
            valueRange = 0f..100f,
            enabled = canEdit,
        )
        Text("Pan Y")
        Slider(
            value = panY,
            onValueChange = {
                panY = it
                if (canEdit) onCropChange(null, it, null)
            },
            valueRange = 0f..100f,
            enabled = canEdit,
        )
        Text("Zoom")
        Slider(
            value = zoom,
            onValueChange = {
                zoom = it
                if (canEdit) onCropChange(null, null, it)
            },
            valueRange = 0.5f..3f,
            enabled = canEdit,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
            DfSecondaryButton(
                text = "Cover",
                onClick = { if (canEdit) onObjectFitChange("cover") },
                modifier = Modifier.weight(1f),
                enabled = canEdit,
            )
            DfSecondaryButton(
                text = "Contain",
                onClick = { if (canEdit) onObjectFitChange("contain") },
                modifier = Modifier.weight(1f),
                enabled = canEdit,
            )
        }
        DfSecondaryButton(
            text = "Reset Crop",
            onClick = {
                panX = 50f
                panY = 50f
                zoom = 1f
                if (canEdit) onCropChange(50f, 50f, 1f)
            },
            enabled = canEdit,
            modifier = Modifier.fillMaxWidth().padding(top = AppSpacing.xs),
        )
        var brightness by remember(selectedLayer.id) { mutableFloatStateOf(style?.brightness ?: 100f) }
        Text("Brightness")
        Slider(
            value = brightness,
            onValueChange = {
                brightness = it
                if (canEdit) onLayerStyleChange(PcsTextStyle(brightness = it))
            },
            valueRange = 40f..160f,
            enabled = canEdit,
        )
        var opacity by remember(selectedLayer.id) { mutableFloatStateOf(selectedLayer.opacity) }
        Text("Opacity")
        Slider(
            value = opacity,
            onValueChange = {
                opacity = it
                if (canEdit) onLayerOpacityChange(it)
            },
            valueRange = 0f..1f,
            enabled = canEdit,
        )
    }
}

@Composable
private fun LayersSheet(
    scene: PcsSceneDocument?,
    expandedGroupIds: Set<String>,
    selectedLayerId: String?,
    canEdit: Boolean,
    snapEnabled: Boolean,
    onSelect: (String) -> Unit,
    onToggleVisibility: (String) -> Unit,
    onToggleLock: (String) -> Unit,
    onReorder: (String, Int) -> Unit,
    onToggleSnap: () -> Unit,
    onResetLayer: () -> Unit,
    onToggleGroupExpanded: (String) -> Unit,
) {
    val rows = scene?.let { PcsLayerTreeBuilder.buildRows(it, expandedGroupIds) }.orEmpty()
    Column(Modifier.padding(AppSpacing.screenHorizontal).padding(bottom = AppSpacing.lg)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("لایه‌ها")
            Row {
                Text("چسبندگی هوشمند")
                Switch(checked = snapEnabled, onCheckedChange = { onToggleSnap() })
            }
        }
        LazyColumn(modifier = Modifier.height(360.dp)) {
            items(rows, key = { it.layer.id }) { row ->
                val layer = row.layer
                val protected = PcsLayerEditorRules.isStructureProtected(layer)
                val pad = (row.depth * 16).dp
                Row(
                    modifier = Modifier.fillMaxWidth().padding(start = pad, top = AppSpacing.xs, bottom = AppSpacing.xs),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(modifier = Modifier.weight(1f)) {
                        if (row.isGroup) {
                            TextButton(onClick = { onToggleGroupExpanded(layer.id) }) {
                                Text(if (layer.id in expandedGroupIds) "▼" else "▶")
                            }
                        }
                        TextButton(onClick = { onSelect(layer.id) }) {
                            Text(
                                buildString {
                                    if (selectedLayerId == layer.id) append("● ")
                                    append(layer.name ?: layer.type)
                                    append(" · ")
                                    append(layer.type)
                                    if (protected) append(" · محافظت")
                                    if (!layer.visible) append(" · مخفی")
                                    if (layer.locked) append(" · قفل")
                                },
                            )
                        }
                    }
                    Row {
                        if (row.depth == 0) {
                            TextButton(onClick = { if (canEdit) onReorder(layer.id, 1) }, enabled = canEdit && PcsLayerEditorRules.canReorder(layer)) { Text("↑") }
                            TextButton(onClick = { if (canEdit) onReorder(layer.id, -1) }, enabled = canEdit && PcsLayerEditorRules.canReorder(layer)) { Text("↓") }
                        }
                        TextButton(onClick = { if (canEdit) onToggleVisibility(layer.id) }, enabled = canEdit && PcsLayerEditorRules.canToggleVisibility(layer)) {
                            Text(if (layer.visible) "مخفی" else "نمایش")
                        }
                        TextButton(onClick = { if (canEdit) onToggleLock(layer.id) }, enabled = canEdit && PcsLayerEditorRules.canToggleLock(layer) && !protected) {
                            Text(if (layer.locked) "باز" else "قفل")
                        }
                    }
                }
            }
        }
        DfSecondaryButton(
            text = "بازنشانی لایه به قالب",
            onClick = onResetLayer,
            enabled = canEdit && selectedLayerId != null,
            modifier = Modifier.fillMaxWidth().padding(top = AppSpacing.sm),
        )
    }
}

@Composable
private fun BrandSheet(
    effective: PcsStudioBrand?,
    userDefaults: PcsStudioBrand?,
    override: PcsBrandOverrideDraft,
    canEdit: Boolean,
    onPosterChange: ((PcsBrandOverrideDraft) -> PcsBrandOverrideDraft) -> Unit,
    onSaveUserDefaults: () -> Unit,
    onClearOverride: () -> Unit,
) {
    val e = effective ?: PcsStudioBrand()
    var brandName by remember(e.brandName) { mutableStateOf(e.brandName) }
    var consultant by remember(e.consultantName) { mutableStateOf(e.consultantName) }
    var phone by remember(e.contactPhone) { mutableStateOf(e.contactPhone) }
    var instagram by remember(e.instagram) { mutableStateOf(e.instagram) }
    var primary by remember(e.colors?.primary.orEmpty()) { mutableStateOf(e.colors?.primary.orEmpty()) }
    Column(Modifier.padding(AppSpacing.screenHorizontal).padding(bottom = AppSpacing.lg)) {
        Text("برند — فقط این پوستر (Draft Override)")
        Text("پیش‌فرض کاربر: ${userDefaults?.consultantName.orEmpty().ifBlank { userDefaults?.brandName.orEmpty() }}", style = androidx.compose.material3.MaterialTheme.typography.bodySmall)
        OutlinedTextField(brandName, { brandName = it; if (canEdit) onPosterChange { o -> o.copy(brandName = it) } }, label = { Text("نام برند") }, modifier = Modifier.fillMaxWidth(), enabled = canEdit)
        OutlinedTextField(consultant, { consultant = it; if (canEdit) onPosterChange { o -> o.copy(consultantName = it) } }, label = { Text("نام مشاور") }, modifier = Modifier.fillMaxWidth(), enabled = canEdit)
        OutlinedTextField(phone, { phone = it; if (canEdit) onPosterChange { o -> o.copy(contactPhone = it) } }, label = { Text("تماس") }, modifier = Modifier.fillMaxWidth(), enabled = canEdit)
        OutlinedTextField(instagram, { instagram = it; if (canEdit) onPosterChange { o -> o.copy(instagram = it) } }, label = { Text("Instagram") }, modifier = Modifier.fillMaxWidth(), enabled = canEdit)
        OutlinedTextField(primary, { primary = it; if (canEdit) onPosterChange { o -> o.copy(colors = PcsBrandColors(primary = it, accent = e.colors?.accent)) } }, label = { Text("رنگ primary (#RRGGBB)") }, modifier = Modifier.fillMaxWidth(), enabled = canEdit)
        DfSecondaryButton("ذخیره به‌عنوان پیش‌فرض حساب", onSaveUserDefaults, Modifier.fillMaxWidth().padding(top = AppSpacing.sm), canEdit)
        DfSecondaryButton("حذف Override پوستر", onClearOverride, Modifier.fillMaxWidth().padding(top = AppSpacing.xs), canEdit)
        Text("Override در draft ذخیره می‌شود و تنظیمات عمومی را عوض نمی‌کند.", modifier = Modifier.padding(top = AppSpacing.sm))
    }
}

@Composable
private fun AiSheet(
    loading: Boolean,
    suggestions: List<String>,
    canEdit: Boolean,
    onRunHeadlines: () -> Unit,
    onRunAction: (String) -> Unit,
    onApply: (String) -> Unit,
) {
    Column(Modifier.padding(AppSpacing.screenHorizontal).padding(bottom = AppSpacing.lg)) {
        Text("هوش مصنوعی")
        DfPrimaryButton(
            text = if (loading) "…" else "عناوین پوستر",
            onClick = onRunHeadlines,
            enabled = canEdit && !loading,
            modifier = Modifier.fillMaxWidth().padding(vertical = AppSpacing.xs),
        )
        listOf(
            "divar-titles" to "عناوین دیوار",
            "divar-body" to "متن دیوار",
            "social" to "بسته شبکه‌های اجتماعی",
        ).forEach { (action, label) ->
            DfPrimaryButton(
                text = label,
                onClick = { onRunAction(action) },
                enabled = canEdit && !loading,
                modifier = Modifier.fillMaxWidth().padding(vertical = AppSpacing.xs),
            )
        }
        suggestions.forEach { s ->
            TextButton(onClick = { onApply(s) }, modifier = Modifier.fillMaxWidth()) {
                Text(s)
            }
        }
    }
}
