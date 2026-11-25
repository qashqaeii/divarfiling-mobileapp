package ir.divarfiling.mobile.feature.tools

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardOptions
import ir.divarfiling.mobile.core.design.components.DfMaterialButton as Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import ir.divarfiling.mobile.core.design.components.DfMaterialOutlinedButton as OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import ir.divarfiling.mobile.core.design.components.DfMaterialTextButton as TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DateUtils
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfMoneyField
import ir.divarfiling.mobile.core.design.components.DfScreenContainerColor
import ir.divarfiling.mobile.core.design.components.DfTextField

fun smartToolIdFromKey(key: String): SmartToolId? =
    SmartToolId.entries.firstOrNull { it.key == key }

/**
 * Native premium forms for all 8 arithmetic utilities. The five market tools
 * require real Django data; their catalog entries open the authenticated
 * workspace tool through the existing bridge instead of generating fake data.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmartToolCalculatorScreen(
    toolId: SmartToolId,
    onBack: () -> Unit,
    onAdvancedCompare: () -> Unit = {},
    advancedCompareLoading: Boolean = false,
    advancedCompareError: String? = null,
) {
    val tool = smartToolsCatalog.first { it.id == toolId }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    var isRentCompare by rememberSaveable(toolId.key) { mutableStateOf(false) }
    val fields = remember(toolId, isRentCompare) {
        ToolCalculations.fields(toolId, isRentCompare)
    }
    // Keep entered amounts across rotation/recreation without retaining
    // outdated calculation results. Compare modes have independent field sets.
    var values by rememberSaveable(toolId.key, isRentCompare) {
        mutableStateOf(fields.associate { it.key to it.default })
    }
    var computation by remember(toolId, isRentCompare) {
        mutableStateOf<ToolCalculation?>(null)
    }
    val listState = rememberLazyListState()
    LaunchedEffect(computation) {
        if (computation is ToolCalculation.Ready) {
            listState.animateScrollToItem(if (toolId == SmartToolId.Compare) 4 else 3)
        }
    }

    Scaffold(
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
        containerColor = DfScreenContainerColor,
    ) { padding ->
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().padding(padding).statusBarsPadding(),
            contentPadding = PaddingValues(bottom = AppSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.cardGap),
        ) {
            item(key = "header") {
                ToolPremiumHeader(
                    tool = tool,
                    onBack = onBack,
                )
            }
            item(key = "tip") {
                ToolGuideNote(tool)
            }
            if (toolId == SmartToolId.Compare) {
                item(key = "advanced-compare") {
                    if (advancedCompareError != null) {
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(
                                horizontal = AppSpacing.screenHorizontal,
                                vertical = AppSpacing.xs,
                            ),
                            shape = AppShapes.CardSmall,
                            color = DfThemeColors.errorContainer().copy(alpha = 0.65f),
                        ) {
                            Text(
                                advancedCompareError,
                                modifier = Modifier.padding(AppSpacing.sm),
                                style = AppTypography.labelSmall,
                                color = DfThemeColors.error(),
                            )
                        }
                    }
                    Surface(
                        onClick = { if (!advancedCompareLoading) onAdvancedCompare() },
                        modifier = Modifier.fillMaxWidth()
                            .padding(horizontal = AppSpacing.screenHorizontal),
                        shape = AppShapes.CardSmall,
                        color = DfThemeColors.primaryContainer().copy(alpha = 0.48f),
                        border = BorderStroke(
                            1.dp, DfThemeColors.primary().copy(alpha = 0.22f),
                        ),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(AppSpacing.sm),
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                DfIcons.Layers, contentDescription = null,
                                tint = DfThemeColors.primary(),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    if (advancedCompareLoading) "در حال اتصال امن…" else "مقایسه پیشرفته فایلینگ",
                                    style = AppTypography.labelLarge,
                                    color = DfThemeColors.textPrimary(),
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    "مقایسه مجموعه‌ها با ورود امن به جنگو",
                                    style = AppTypography.labelSmall,
                                    color = DfThemeColors.textSecondary(),
                                )
                            }
                            Icon(
                                DfIcons.ChevronLeft,
                                contentDescription = "باز کردن مقایسه پیشرفته",
                                tint = DfThemeColors.primary(),
                            )
                        }
                    }
                }
            }
            if (tool.requiresMarketData) {
                item(key = "market-info") {
                    Surface(
                        modifier = Modifier.fillMaxWidth()
                            .padding(horizontal = AppSpacing.screenHorizontal),
                        shape = AppShapes.Card,
                        color = DfThemeColors.surface(),
                        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
                    ) {
                        Column(
                            modifier = Modifier.padding(AppSpacing.md),
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                        ) {
                            Text(
                                "نیازمند داده زنده فایلینگ",
                                style = AppTypography.cardTitle,
                                fontWeight = FontWeight.Bold,
                                color = DfThemeColors.textPrimary(),
                            )
                            Text(
                                "این ابزار در فهرست ابزارها از طریق اتصال امن به میزکار جنگو اجرا می‌شود. برای شروع، به فهرست برگردید و ابزار را انتخاب کنید.",
                                style = AppTypography.bodyDescription,
                                color = DfThemeColors.textSecondary(),
                            )
                            ToolPrimaryButton(
                                label = "بازگشت به فهرست ابزارها",
                                onClick = onBack,
                            )
                        }
                    }
                }
            } else {
                item(key = "form") {
                    Surface(
                        modifier = Modifier.fillMaxWidth()
                            .padding(horizontal = AppSpacing.screenHorizontal),
                        shape = AppShapes.Hero,
                        color = DfThemeColors.surface(),
                        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
                        shadowElevation = 1.dp,
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(AppSpacing.md),
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                        ) {
                            Text(
                                "اطلاعات محاسبه",
                                style = AppTypography.cardTitle,
                                fontWeight = FontWeight.Bold,
                                color = DfThemeColors.textPrimary(),
                            )
                            Text(
                                "مبلغ‌ها به تومان هستند و درصدها قابل ویرایش‌اند.",
                                style = AppTypography.labelSmall,
                                color = DfThemeColors.textMuted(),
                            )
                            if (toolId == SmartToolId.Compare) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                                ) {
                                    ToolModeChip(
                                        text = "مقایسه فروش",
                                        selected = !isRentCompare,
                                        onClick = { isRentCompare = false },
                                        modifier = Modifier.weight(1f),
                                    )
                                    ToolModeChip(
                                        text = "مقایسه اجاره",
                                        selected = isRentCompare,
                                        onClick = { isRentCompare = true },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                            fields.forEach { field ->
                                // A/B comparison has two independent dossiers. Give each
                                // block its own label instead of one long undifferentiated form.
                                val compareGroup = if (toolId == SmartToolId.Compare) {
                                    when (field.key) {
                                        "a_price", "a_deposit" -> "آگهی اول"
                                        "b_price", "b_deposit" -> "آگهی دوم"
                                        else -> null
                                    }
                                } else null
                                if (compareGroup != null) {
                                    HorizontalDivider(color = DfThemeColors.outlineSubtle())
                                    Text(
                                        compareGroup,
                                        style = AppTypography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = DfThemeColors.primary(),
                                    )
                                }
                                val value = values[field.key].orEmpty()
                                if (field.money) {
                                    DfMoneyField(
                                        value = value,
                                        onValueChange = {
                                            values = values + (field.key to it)
                                            computation = null
                                        },
                                        label = field.label,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                } else {
                                    DfTextField(
                                        value = value,
                                        onValueChange = {
                                            values = values + (field.key to it)
                                            computation = null
                                        },
                                        label = field.label,
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(
                                            keyboardType = KeyboardType.Decimal,
                                        ),
                                    )
                                }
                            }
                            val error = computation as? ToolCalculation.Invalid
                            if (error != null) {
                                Surface(
                                    shape = AppShapes.CardSmall,
                                    color = DfThemeColors.errorContainer().copy(alpha = 0.65f),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(AppSpacing.sm),
                                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(
                                            DfIcons.CircleAlert, contentDescription = null,
                                            tint = DfThemeColors.error(),
                                        )
                                        Text(
                                            error.message,
                                            style = AppTypography.labelSmall,
                                            color = DfThemeColors.error(),
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                }
                            }
                            ToolPrimaryButton(
                                label = when (toolId) {
                                    SmartToolId.DepositConvert, SmartToolId.MixedRent -> "محاسبه معادل"
                                    SmartToolId.Compare -> "مقایسه دو آگهی"
                                    else -> "محاسبه نتیجه"
                                },
                                onClick = {
                                    focusManager.clearFocus()
                                    keyboardController?.hide()
                                    computation = ToolCalculations.calculate(
                                        toolId, values, isRentCompare,
                                    )
                                },
                            )
                            OutlinedButton(
                                onClick = {
                                    values = fields.associate { it.key to it.default }
                                    computation = null
                                },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                                shape = AppShapes.Button,
                                border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
                            ) {
                                Text(
                                    "پاک‌کردن و شروع دوباره",
                                    color = DfThemeColors.textSecondary(),
                                    style = AppTypography.labelSmall,
                                )
                            }
                        }
                    }
                }
            }
            val output = (computation as? ToolCalculation.Ready)?.value
            if (output != null) {
                item(key = "result") {
                    ToolResultCard(output)
                }
            }
        }
    }
}

@Composable
private fun ToolPremiumHeader(
    tool: SmartTool,
    onBack: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth()
            .padding(horizontal = AppSpacing.screenHorizontal),
        shape = AppShapes.Hero,
        color = DfThemeColors.surface().copy(alpha = 0.96f),
        border = BorderStroke(1.dp, DfThemeColors.outlineSubtle()),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(AppSpacing.md),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(shape = AppShapes.IconContainer, color = tool.background) {
                    Box(modifier = Modifier.size(46.dp), contentAlignment = Alignment.Center) {
                        Icon(
                            tool.icon, contentDescription = null,
                            tint = tool.tint,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        tool.group.label,
                        style = AppTypography.labelSmall,
                        color = DfThemeColors.primary(),
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        tool.title,
                        style = AppTypography.cardTitle,
                        fontWeight = FontWeight.Bold,
                        color = DfThemeColors.textPrimary(),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconButton(onClick = onBack, modifier = Modifier.size(44.dp)) {
                    Icon(
                        DfIcons.ArrowRight,
                        contentDescription = "بازگشت به ابزارها",
                        tint = DfThemeColors.textPrimary(),
                    )
                }
            }
            Text(
                tool.subtitle,
                style = AppTypography.labelSmall,
                color = DfThemeColors.textSecondary(),
                maxLines = 2,
            )
        }
    }
}

/** Short, actionable guidance specific to the selected tool, not a generic warning. */
internal fun toolGuideText(id: SmartToolId): String = when (id) {
    SmartToolId.RentCommission ->
        "اجاره ماهانه و درصد سهم هر طرف را وارد کنید. درصدها قابل ویرایش‌اند؛ نتیجه تعرفه رسمی نیست."
    SmartToolId.SalesCommission ->
        "مبلغ نهایی فروش و درصد کمیسیون خریدار و فروشنده را وارد کنید؛ مالیات در این برآورد نیست."
    SmartToolId.DepositConvert ->
        "فقط یکی از رهن کامل یا اجاره ماهانه را وارد کنید. نرخ تبدیل را مطابق بازار منطقه تغییر دهید."
    SmartToolId.MixedRent ->
        "ودیعه و اجاره ماهانه را وارد کنید تا معادل رهن کامل و اجاره کامل محاسبه شود."
    SmartToolId.Compare ->
        "مشخصات دو ملک را وارد کنید؛ مقایسه بر اساس قیمت هر متر انجام می‌شود."
    SmartToolId.AreaPrice ->
        "از بین متراژ، قیمت هر متر و قیمت کل، دو مقدار را وارد کنید تا سومی محاسبه شود."
    SmartToolId.Discount ->
        "قیمت پیشنهادی و درصد تخفیف را وارد کنید تا قیمت نهایی مذاکره مشخص شود."
    SmartToolId.Budget ->
        "بودجه مشتری و قیمت هر متر یا متراژ دلخواه را وارد کنید تا توان خرید برآورد شود."
    else ->
        "این تحلیل از داده واقعی فایلینگ در میزکار جنگو استفاده می‌کند و به اتصال اینترنت نیاز دارد."
}

@Composable
private fun ToolGuideNote(tool: SmartTool) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(horizontal = AppSpacing.screenHorizontal),
        shape = AppShapes.CardSmall,
        color = DfThemeColors.primaryContainer().copy(alpha = 0.42f),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(AppSpacing.sm),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                DfIcons.Info, contentDescription = null,
                tint = DfThemeColors.primary(), modifier = Modifier.size(19.dp),
            )
            Text(
                toolGuideText(tool.id),
                style = AppTypography.labelSmall,
                color = DfThemeColors.textSecondary(),
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun ToolPrimaryButton(
    label: String,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp),
        shape = AppShapes.Button,
        colors = ButtonDefaults.buttonColors(
            containerColor = DfThemeColors.primary(),
            contentColor = Color.White,
        ),
    ) {
        Text(
            label,
            style = AppTypography.button,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ToolModeChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        shape = AppShapes.CardSmall,
        color = if (selected) DfThemeColors.primaryContainer() else DfThemeColors.surfaceVariant(),
        border = BorderStroke(
            1.dp,
            if (selected) DfThemeColors.primary().copy(alpha = 0.4f)
            else DfThemeColors.outlineSubtle(),
        ),
    ) {
        Box(
            modifier = Modifier.fillMaxWidth().padding(AppSpacing.xs),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text,
                style = AppTypography.labelSmall,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) DfThemeColors.primary()
                    else DfThemeColors.textSecondary(),
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun ToolResultCard(result: ToolResult) {
    val clipboard = LocalClipboardManager.current
    var copied by remember(result) { mutableStateOf(false) }
    val textForSharing = buildString {
        append(result.title)
        result.rows.forEach { (label, value) ->
            append("\n")
            append(label)
            append(": ")
            append(DateUtils.toPersianDigits(value))
        }
        if (result.explanation.isNotBlank()) {
            append("\n")
            append(result.explanation)
        }
    }
    Surface(
        modifier = Modifier.fillMaxWidth().padding(horizontal = AppSpacing.screenHorizontal),
        shape = AppShapes.Hero,
        color = DfThemeColors.surface(),
        border = BorderStroke(1.dp, DfThemeColors.success().copy(alpha = 0.25f)),
        shadowElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(AppSpacing.md),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    DfIcons.CircleCheck,
                    contentDescription = null,
                    tint = DfThemeColors.success(),
                    modifier = Modifier.size(21.dp),
                )
                Text(
                    result.title,
                    modifier = Modifier.weight(1f),
                    style = AppTypography.cardTitle,
                    fontWeight = FontWeight.Bold,
                    color = DfThemeColors.textPrimary(),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                TextButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(textForSharing))
                        copied = true
                    },
                ) {
                    Icon(
                        if (copied) DfIcons.Check else DfIcons.Copy,
                        contentDescription = null,
                        tint = DfThemeColors.primary(),
                        modifier = Modifier.size(17.dp),
                    )
                    Text(
                        if (copied) "کپی شد" else "کپی نتیجه",
                        style = AppTypography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = DfThemeColors.primary(),
                    )
                }
            }
            result.rows.forEachIndexed { index, (label, rawValue) ->
                if (index == result.highlight) {
                    Surface(
                        shape = AppShapes.CardSmall,
                        color = DfThemeColors.successContainer().copy(alpha = 0.48f),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(AppSpacing.sm),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                label,
                                style = AppTypography.labelSmall,
                                color = DfThemeColors.textSecondary(),
                            )
                            Text(
                                DateUtils.toPersianDigits(rawValue),
                                style = AppTypography.cardTitle,
                                fontWeight = FontWeight.Bold,
                                color = DfThemeColors.textPrimary(),
                                maxLines = 3,
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            label,
                            style = AppTypography.labelSmall,
                            color = DfThemeColors.textSecondary(),
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            DateUtils.toPersianDigits(rawValue),
                            style = AppTypography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = DfThemeColors.textPrimary(),
                            maxLines = 3,
                            modifier = Modifier.weight(1.4f),
                        )
                    }
                    if (index < result.rows.lastIndex) {
                        HorizontalDivider(color = DfThemeColors.outlineSubtle())
                    }
                }
            }
            if (result.explanation.isNotBlank()) {
                Text(
                    result.explanation,
                    style = AppTypography.labelSmall,
                    color = DfThemeColors.textSecondary(),
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Preview(showBackground = true, widthDp = 412, heightDp = 850)
@Composable
private fun ToolCalculatorPreview() {
    ir.divarfiling.mobile.core.design.DivarFilingTheme {
        SmartToolCalculatorScreen(
            toolId = SmartToolId.RentCommission,
            onBack = {},
        )
    }
}
