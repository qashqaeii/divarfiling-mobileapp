package ir.divarfiling.mobile.feature.contracts

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.HorizontalDivider
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import ir.divarfiling.mobile.core.design.components.DfMaterialTextButton as TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.AppShapes
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.AppTypography
import ir.divarfiling.mobile.core.design.DfThemeColors
import ir.divarfiling.mobile.core.design.components.DfSecondaryButton
import ir.divarfiling.mobile.core.design.components.DfStatusBanner
import ir.divarfiling.mobile.core.design.components.DfStatusTone
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

private fun JsonObject.str(key: String): String =
    (get(key) as? JsonPrimitive)?.contentOrNull.orEmpty()

@Composable
fun WizardReviewStepRich(
    reviewContext: JsonObject?,
    validationErrors: List<String>,
    statusLabel: String,
    pdfAvailable: Boolean,
    onEditStep: (String) -> Unit,
    onOpenPdf: () -> Unit,
    onPrepareSend: (() -> Unit)?,
    prepareSendEnabled: Boolean,
    prepareSendLoading: Boolean,
    onFinalizeWithoutSms: (() -> Unit)? = null,
) {
    val ctx = reviewContext
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
        Text(
            "بازبینی نهایی قرارداد",
            style = AppTypography.sectionTitle,
            fontWeight = FontWeight.Bold,
            color = DfThemeColors.textPrimary(),
        )
        Text(
            "مشخصات طرفین و بندها را پیش از ثبت قرارداد بررسی کنید.",
            style = AppTypography.labelSmall,
            color = DfThemeColors.textSecondary(),
        )
        if (statusLabel.isNotBlank()) {
            Text("وضعیت: $statusLabel", color = DfThemeColors.textSecondary())
        }
        val readiness = ctx?.str("readiness").orEmpty()
        val readinessMsg = ctx?.str("readiness_message").orEmpty().ifBlank {
            "اعتبارسنجی قرارداد"
        }
        val readinessDetail = ctx?.str("readiness_detail").orEmpty()
        val tone = when (readiness) {
            "ready" -> DfStatusTone.Success
            "attention" -> DfStatusTone.Warning
            else -> DfStatusTone.Warning
        }
        DfStatusBanner(
            message = buildString {
                append(ContractDateDisplay.text(readinessMsg))
                readinessDetail.takeIf { it.isNotBlank() }?.let {
                    append('\n').append(ContractDateDisplay.text(it))
                }
            },
            tone = tone,
        )
        (ctx?.get("contract_meta") as? JsonObject)?.let { meta ->
            val internal = meta.str("internal_number")
            val version = meta.str("version_number")
            if (internal.isNotBlank() || version.isNotBlank()) {
                Text(
                    buildString {
                        if (internal.isNotBlank()) append("شماره: $internal")
                        if (version.isNotBlank()) {
                            if (isNotEmpty()) append(" · ")
                            append("نسخه $version")
                        }
                    },
                    style = AppTypography.labelSmall,
                    color = DfThemeColors.textMuted(),
                )
            }
        }
        (ctx?.get("issues") as? JsonArray)?.forEach { el ->
            val issue = el as? JsonObject ?: return@forEach
            val msg = issue.str("message")
            val step = issue.str("edit_step")
            if (msg.isNotBlank()) {
                Surface(
                    shape = AppShapes.CardSmall,
                    color = DfThemeColors.warningContainer().copy(alpha = 0.33f),
                ) {
                    Column(Modifier.padding(AppSpacing.sm)) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(ContractDateDisplay.text(msg), style = AppTypography.labelLarge,
                                color = DfThemeColors.textPrimary(), modifier = Modifier.weight(1f))
                            if (step.isNotBlank()) TextButton(onClick = { onEditStep(step) }) { Text("اصلاح") }
                        }
                    }
                }
            }
        }
        validationErrors.forEach { err ->
            Text("• ${ContractDateDisplay.text(err)}", color = DfThemeColors.warning(), style = AppTypography.labelSmall)
        }
        (ctx?.get("document_sections") as? JsonArray)?.forEach { secEl ->
            val sec = secEl as? JsonObject ?: return@forEach
            val title = sec.str("title")
            val body = sec.str("body")
            if (title.isNotBlank() || body.isNotBlank()) {
                Surface(
                    shape = AppShapes.CardSmall,
                    color = DfThemeColors.surface(),
                ) {
                    Column(Modifier.padding(AppSpacing.sm), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        RowWithEdit(title.ifBlank { "بخش قرارداد" }, sec.str("edit_step"), onEditStep)
                        if (body.isNotBlank()) {
                            Text(ContractDateDisplay.text(body), style = AppTypography.bodyDescription, color = DfThemeColors.textSecondary())
                        }
                    }
                }
            }
        }
        if (pdfAvailable) {
            DfSecondaryButton(
                text = "پیش‌نمایش PDF",
                onClick = onOpenPdf,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (onPrepareSend != null && prepareSendEnabled) {
            ContractPremiumButton(
                text = if (prepareSendLoading) "در حال ثبت…" else "ثبت با پیامک و تأیید طرفین",
                onClick = onPrepareSend,
                enabled = !prepareSendLoading && validationErrors.isEmpty() &&
                    readiness != "attention" && readiness != "blocked",
                loading = prepareSendLoading,
                modifier = Modifier.fillMaxWidth(),
            )
            if (onFinalizeWithoutSms != null) {
                DfSecondaryButton(
                    text = "ثبت و نهایی‌سازی بدون پیامک",
                    onClick = onFinalizeWithoutSms,
                    enabled = !prepareSendLoading && validationErrors.isEmpty() && readiness != "blocked",
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    "در روش بدون پیامک، تأیید دیجیتال طرفین ثبت نمی‌شود.",
                    style = AppTypography.labelSmall,
                    color = DfThemeColors.textSecondary(),
                )
            }
        }
    }
}

@Composable
private fun RowWithEdit(title: String, editStep: String, onEditStep: (String) -> Unit) {
    androidx.compose.foundation.layout.Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
    ) {
        Text(title, fontWeight = FontWeight.SemiBold, style = AppTypography.labelLarge, modifier = Modifier.weight(1f))
        if (editStep.isNotBlank()) {
            TextButton(onClick = { onEditStep(editStep) }) { Text("ویرایش") }
        }
    }
}
