package ir.divarfiling.mobile.feature.crm.components

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import coil.imageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import ir.divarfiling.mobile.core.image.ImageUrlFormatter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

private data class PhotoAdjustments(
    val brightness: Float = 0f,
    val contrast: Float = 1f,
    val saturation: Float = 1f,
    val rotation: Int = 0,
)

private fun renderPhoto(source: Bitmap, edits: PhotoAdjustments, maxSide: Int): Bitmap {
    val scale = minOf(1f, maxSide.toFloat() / maxOf(source.width, source.height))
    val rotated = Bitmap.createBitmap(source, 0, 0, source.width, source.height,
        Matrix().apply { postScale(scale, scale); postRotate(edits.rotation.toFloat()) }, true)
    val color = ColorMatrix().apply { setSaturation(edits.saturation) }
    val c = edits.contrast
    val b = 128f * (1f - c) + edits.brightness * 100f
    color.postConcat(ColorMatrix(floatArrayOf(
        c, 0f, 0f, 0f, b, 0f, c, 0f, 0f, b, 0f, 0f, c, 0f, b, 0f, 0f, 0f, 1f, 0f,
    )))
    val output = Bitmap.createBitmap(rotated.width, rotated.height, Bitmap.Config.ARGB_8888)
    Canvas(output).apply {
        drawColor(android.graphics.Color.WHITE)
        drawBitmap(rotated, 0f, 0f, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            colorFilter = ColorMatrixColorFilter(color)
        })
    }
    if (rotated !== source) rotated.recycle()
    return output
}

@Composable
internal fun PropertyPhotoEditor(
    url: String,
    onSave: suspend (ByteArray) -> String?,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var source by remember(url) { mutableStateOf<Bitmap?>(null) }
    var edits by remember(url) { mutableStateOf(PhotoAdjustments()) }
    var loading by remember(url) { mutableStateOf(true) }
    var saving by remember(url) { mutableStateOf(false) }
    var error by remember(url) { mutableStateOf<String?>(null) }
    var retry by remember(url) { mutableIntStateOf(0) }

    LaunchedEffect(url, retry) {
        loading = true
        error = null
        try {
            val normalized = ImageUrlFormatter.normalize(url) ?: kotlin.error("Invalid image URL")
            val result = context.imageLoader.execute(ImageRequest.Builder(context).data(normalized)
                .size(2048).allowHardware(false).build()) as? SuccessResult
            source = result?.drawable?.toBitmap()?.takeIf { it.width > 0 && it.height > 0 } ?: kotlin.error("Image not available")
        } catch (e: CancellationException) { throw e }
        catch (e: Exception) { error = "دریافت تصویر ناموفق بود." }
        finally { loading = false }
    }
    val preview by produceState<Bitmap?>(null, source, edits) {
        val bitmap = source ?: return@produceState
        try {
            value = withContext(Dispatchers.Default) { renderPhoto(bitmap, edits, 720) }
        } catch (e: CancellationException) { throw e }
        catch (e: Exception) { error = "پیش‌نمایش تصویر قابل پردازش نیست." }
    }
    AlertDialog(
        onDismissRequest = { if (!saving) onDismiss() },
        title = { Text("ویرایش تصویر ملک") },
        text = {
            Column(modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(4.dp)) {
                if (loading || saving) LinearProgressIndicator(Modifier.fillMaxWidth())
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                if (!loading && source == null) TextButton(onClick = { retry++ }) { Text("تلاش مجدد") }
                preview?.let {
                    Image(it.asImageBitmap(), "پیش‌نمایش تصویر ویرایش‌شده",
                        modifier = Modifier.fillMaxWidth().height(260.dp), contentScale = ContentScale.Fit)
                }
                if (source != null) {
                    val enabled = !saving
                    Text("روشنایی", style = MaterialTheme.typography.labelMedium)
                    Slider(value = edits.brightness, onValueChange = { edits = edits.copy(brightness = it) },
                        valueRange = -0.5f..0.5f, enabled = enabled)
                    Text("کنتراست", style = MaterialTheme.typography.labelMedium)
                    Slider(value = edits.contrast, onValueChange = { edits = edits.copy(contrast = it) },
                        valueRange = 0.5f..1.6f, enabled = enabled)
                    Text("اشباع رنگ", style = MaterialTheme.typography.labelMedium)
                    Slider(value = edits.saturation, onValueChange = { edits = edits.copy(saturation = it) },
                        valueRange = 0f..1.6f, enabled = enabled)
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = { edits = edits.copy(rotation = (edits.rotation + 90) % 360) }, enabled = enabled) { Text("چرخش ۹۰°") }
                        TextButton(onClick = { edits = PhotoAdjustments() }, enabled = enabled) { Text("بازنشانی") }
                    }
                    Text("تغییرات فقط پس از ذخیره جایگزین تصویر فعلی می‌شوند.", style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(enabled = !loading && !saving && source != null && edits != PhotoAdjustments(), onClick = {
                val bitmap = source ?: return@TextButton
                val current = edits
                saving = true
                error = null
                scope.launch {
                    try {
                        val bytes = withContext(Dispatchers.Default) {
                            val rendered = renderPhoto(bitmap, current, 2048)
                            try { ByteArrayOutputStream().use { out ->
                                check(rendered.compress(Bitmap.CompressFormat.JPEG, 92, out))
                                out.toByteArray()
                            } } finally { rendered.recycle() }
                        }
                        val failure = onSave(bytes)
                        if (failure == null) onDismiss() else error = failure
                    } catch (e: CancellationException) { throw e }
                    catch (e: Exception) { error = "پردازش تصویر ناموفق بود." }
                    finally { saving = false }
                }
            }) { Text(if (saving) "در حال ذخیره…" else "ذخیره تصویر") }
        },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !saving) { Text("انصراف") } },
    )
}
